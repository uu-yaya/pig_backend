/*
 *
 *      Copyright (c) 2018-2025, lengleng All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the pig4cloud.com developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: lengleng (wangiegie@gmail.com)
 *
 */

package com.pig4cloud.pig.admin.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pig4cloud.pig.admin.api.dto.RegisterUserDTO;
import com.pig4cloud.pig.admin.api.dto.UserDTO;
import com.pig4cloud.pig.admin.api.dto.UserInfo;
import com.pig4cloud.pig.admin.api.dto.UserRoleUpdateDTO;
import com.pig4cloud.pig.admin.api.entity.*;
import com.pig4cloud.pig.admin.api.util.ParamResolver;
import com.pig4cloud.pig.admin.api.vo.UserExcelVO;
import com.pig4cloud.pig.admin.api.vo.UserVO;
import com.pig4cloud.pig.admin.mapper.AdminPermissionMapper;
import com.pig4cloud.pig.admin.mapper.AdminRoleMapper;
import com.pig4cloud.pig.admin.mapper.AdminRolePermissionMapper;
import com.pig4cloud.pig.admin.mapper.AdminUserMapper;
import com.pig4cloud.pig.admin.mapper.AdminUserRoleMapper;
import com.pig4cloud.pig.admin.mapper.SysUserMapper;
import com.pig4cloud.pig.admin.mapper.SysUserPostMapper;
import com.pig4cloud.pig.admin.mapper.SysUserRoleMapper;
import com.pig4cloud.pig.admin.service.*;
import com.pig4cloud.pig.common.core.constant.CacheConstants;
import com.pig4cloud.pig.common.core.constant.CommonConstants;
import com.pig4cloud.pig.common.core.constant.SystemRoleConstants;
import com.pig4cloud.pig.common.core.exception.ErrorCodes;
import com.pig4cloud.pig.common.core.util.MsgUtils;
import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.common.security.util.SecurityUtils;
import com.pig4cloud.plugin.excel.vo.ErrorMessage;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统用户服务实现类
 *
 * @author lengleng
 * @date 2025/05/30
 */
@Slf4j
@Service
@AllArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

	private static final PasswordEncoder ENCODER = new BCryptPasswordEncoder();

	private final SysMenuService sysMenuService;

	private final SysRoleService sysRoleService;

	private final SysPostService sysPostService;

	private final SysDeptService sysDeptService;

	private final SysUserRoleMapper sysUserRoleMapper;

	private final SysUserPostMapper sysUserPostMapper;

	private final AdminUserMapper adminUserMapper;

	private final AdminRoleMapper adminRoleMapper;

	private final AdminUserRoleMapper adminUserRoleMapper;

	private final AdminRolePermissionMapper adminRolePermissionMapper;

	private final AdminPermissionMapper adminPermissionMapper;

	private final CacheManager cacheManager;

	/**
	 * 保存用户信息
	 * @param userDto 用户数据传输对象
	 * @return 操作是否成功
	 * @throws Exception 事务回滚时抛出异常
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean saveUser(UserDTO userDto) {
		AdminUser adminUser = new AdminUser();
		adminUser.setUsername(userDto.getUsername());
		adminUser.setPasswordHash(ENCODER.encode(userDto.getPassword()));
		adminUser.setRealName(userDto.getName());
		adminUser.setPosition(userDto.getNickname());
		adminUser.setStatus(toAdminStatus(userDto.getLockFlag()));
		adminUser.setLoginFailCount(0);
		adminUserMapper.insert(adminUser);
		saveAdminUserRoles(adminUser.getAdminId(), resolveAdminRoleIds(userDto.getRole()));
		return Boolean.TRUE;
	}

	/**
	 * 查询用户全部信息，包括角色和权限
	 * @param query 用户查询条件
	 * @return 包含用户角色和权限的用户信息对象
	 */
	@Override
	public R<UserInfo> getUserInfo(UserDTO query) {
		AdminUser adminUser = adminUserMapper.selectOne(Wrappers.<AdminUser>lambdaQuery()
			.eq(AdminUser::getUsername, query.getUsername())
			.last("LIMIT 1"));
		if (adminUser == null) {
			return R.failed(MsgUtils.getMessage(ErrorCodes.SYS_USER_USERINFO_EMPTY, query.getUsername()));
		}

		UserInfo userInfo = new UserInfo();
		userInfo.setUserId(adminUser.getAdminId());
		userInfo.setUsername(adminUser.getUsername());
		userInfo.setPassword(adminUser.getPasswordHash());
		userInfo.setName(adminUser.getRealName());
		userInfo.setNickname(adminUser.getRealName());
		userInfo.setLockFlag(toLockFlag(adminUser));
		userInfo.setPhone(null);
		userInfo.setRoleList(listAdminRolesByAdminId(adminUser.getAdminId()).stream().map(this::toSysRole).toList());
		userInfo.setPermissions(listPermissionCodesByRoleIds(
				userInfo.getRoleList().stream().map(SysRole::getRoleId).toList()));
		return R.ok(userInfo);
	}

	/**
	 * 分页查询用户信息（包含角色信息）
	 * @param page 分页对象
	 * @param userDTO 查询参数
	 * @return 包含用户和角色信息的分页结果
	 */
	@Override
	public IPage getUsersWithRolePage(Page page, UserDTO userDTO) {
		Page<AdminUser> adminPage = new Page<>(page.getCurrent(), page.getSize());
		List<Long> adminIds = resolveAdminIdsByRole(userDTO.getRoleId());
		if (Objects.nonNull(userDTO.getRoleId()) && CollUtil.isEmpty(adminIds)) {
			return new Page<UserVO>(page.getCurrent(), page.getSize(), 0);
		}
		adminPage = adminUserMapper.selectPage(adminPage, Wrappers.<AdminUser>lambdaQuery()
			.like(StrUtil.isNotBlank(userDTO.getUsername()), AdminUser::getUsername, userDTO.getUsername())
			.in(CollUtil.isNotEmpty(adminIds), AdminUser::getAdminId, adminIds)
			.orderByDesc(AdminUser::getAdminId));
		Page<UserVO> result = new Page<>(adminPage.getCurrent(), adminPage.getSize(), adminPage.getTotal());
		result.setRecords(adminPage.getRecords().stream().map(this::toUserVO).toList());
		return result;
	}

	/**
	 * 通过ID查询用户信息
	 * @param id 用户ID
	 * @return 用户信息VO对象
	 */
	@Override
	public UserVO getUserById(Long id) {
		AdminUser adminUser = adminUserMapper.selectById(id);
		return adminUser == null ? null : toUserVO(adminUser);
	}

	/**
	 * 根据用户ID列表删除用户及相关缓存
	 * @param ids 用户ID数组
	 * @return 删除成功返回true
	 * @throws Exception 事务回滚时抛出异常
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean removeUserByIds(Long[] ids) {
		List<Long> idList = CollUtil.toList(ids);
		// 删除 spring cache
		Cache cache = cacheManager.getCache(CacheConstants.USER_DETAILS);
		adminUserMapper.selectByIds(idList).forEach(user -> {
			if (cache != null) {
				cache.evictIfPresent(user.getUsername());
			}
		});
		adminUserRoleMapper.delete(Wrappers.<AdminUserRole>lambdaQuery().in(AdminUserRole::getAdminId, idList));
		idList.forEach(adminUserMapper::deleteById);
		return Boolean.TRUE;
	}

	/**
	 * 更新用户信息
	 * @param userDto 用户数据传输对象
	 * @return 操作结果，包含更新是否成功
	 */
	@Override
	@CacheEvict(value = CacheConstants.USER_DETAILS, key = "#userDto.username")
	public R<Boolean> updateUserInfo(UserDTO userDto) {
		AdminUser adminUser = new AdminUser();
		adminUser.setAdminId(SecurityUtils.getUser().getId());
		adminUser.setRealName(userDto.getName());
		adminUser.setPosition(userDto.getNickname());
		return R.ok(adminUserMapper.updateById(adminUser) > 0);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<Boolean> updateUserRole(UserRoleUpdateDTO userRoleUpdateDTO) {
		AdminUser dbUser = adminUserMapper.selectById(userRoleUpdateDTO.getUserId());
		if (dbUser == null) {
			return R.failed("员工账号不存在");
		}
		if (isSuperAdminAdminUser(dbUser)) {
			return R.failed("超级管理员账号不可修改角色");
		}
		saveAdminUserRoles(dbUser.getAdminId(), Collections.singletonList(userRoleUpdateDTO.getRoleId()));
		evictUserDetailsCache(dbUser.getUsername());
		return R.ok(Boolean.TRUE);
	}

	/**
	 * 更新用户信息
	 * @param userDto 用户数据传输对象，包含需要更新的用户信息
	 * @return 更新成功返回true
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	@CacheEvict(value = CacheConstants.USER_DETAILS, key = "#userDto.username")
	public Boolean updateUser(UserDTO userDto) {
		AdminUser dbUser = adminUserMapper.selectById(userDto.getUserId());
		if (dbUser == null) {
			throw new IllegalArgumentException("员工账号不存在");
		}
		if (isSuperAdminAdminUser(dbUser) && Objects.nonNull(userDto.getRole())
				&& !Collections.singletonList(SystemRoleConstants.SUPER_ADMIN_ROLE_ID)
					.equals(resolveAdminRoleIds(userDto.getRole()))) {
			throw new IllegalArgumentException("超级管理员账号不可修改角色");
		}

		AdminUser adminUser = new AdminUser();
		adminUser.setAdminId(dbUser.getAdminId());
		adminUser.setRealName(userDto.getName());
		adminUser.setPosition(userDto.getNickname());
		if (StrUtil.isNotBlank(userDto.getPassword())) {
			adminUser.setPasswordHash(ENCODER.encode(userDto.getPassword()));
		}
		if (StrUtil.isNotBlank(userDto.getLockFlag())) {
			adminUser.setStatus(toAdminStatus(userDto.getLockFlag()));
		}
		adminUserMapper.updateById(adminUser);

		if (Objects.nonNull(userDto.getRole())) {
			List<Long> roleIds = resolveAdminRoleIds(userDto.getRole());
			if (CollUtil.isNotEmpty(roleIds)) {
				saveAdminUserRoles(dbUser.getAdminId(), roleIds);
			}
		}
		evictUserDetailsCache(dbUser.getUsername());
		return Boolean.TRUE;
	}

	private List<Long> resolveAdminRoleIds(List<Long> roleIds) {
		List<Long> normalizedRoleIds = Optional.ofNullable(roleIds)
			.orElse(Collections.emptyList())
			.stream()
			.filter(Objects::nonNull)
			.distinct()
			.limit(1)
			.toList();

		if (CollUtil.isNotEmpty(normalizedRoleIds)) {
			return normalizedRoleIds;
		}

		return normalizedRoleIds;
	}

	private void saveAdminUserRoles(Long adminId, List<Long> roleIds) {
		adminUserRoleMapper.delete(Wrappers.<AdminUserRole>lambdaQuery().eq(AdminUserRole::getAdminId, adminId));
		roleIds.forEach(roleId -> {
			AdminUserRole userRole = new AdminUserRole();
			userRole.setAdminId(adminId);
			userRole.setRoleId(roleId);
			adminUserRoleMapper.insert(userRole);
		});
	}

	private boolean isSuperAdminAdminUser(AdminUser user) {
		return Objects.equals(user.getAdminId(), SystemRoleConstants.SUPER_ADMIN_USER_ID)
				|| StrUtil.equals(user.getUsername(), SystemRoleConstants.SUPER_ADMIN_USERNAME);
	}

	private void evictUserDetailsCache(String username) {
		Cache cache = cacheManager.getCache(CacheConstants.USER_DETAILS);
		if (cache != null) {
			cache.evictIfPresent(username);
		}
	}

	private UserVO toUserVO(AdminUser adminUser) {
		UserVO userVO = new UserVO();
		userVO.setUserId(adminUser.getAdminId());
		userVO.setUsername(adminUser.getUsername());
		userVO.setName(adminUser.getRealName());
		userVO.setNickname(adminUser.getRealName());
		userVO.setPassword(adminUser.getPasswordHash());
		userVO.setLockFlag(toLockFlag(adminUser));
		userVO.setCreateTime(adminUser.getLastLoginTime());
		userVO.setUpdateTime(adminUser.getLastLoginTime());
		userVO.setRoleList(listAdminRolesByAdminId(adminUser.getAdminId()).stream().map(this::toSysRole).toList());
		userVO.setPostList(Collections.emptyList());
		return userVO;
	}

	private List<AdminRole> listAdminRolesByAdminId(Long adminId) {
		List<Long> roleIds = adminUserRoleMapper
			.selectList(Wrappers.<AdminUserRole>lambdaQuery().eq(AdminUserRole::getAdminId, adminId))
			.stream()
			.map(AdminUserRole::getRoleId)
			.distinct()
			.toList();
		if (CollUtil.isEmpty(roleIds)) {
			return Collections.emptyList();
		}
		return adminRoleMapper.selectByIds(roleIds);
	}

	private SysRole toSysRole(AdminRole role) {
		SysRole sysRole = new SysRole();
		sysRole.setRoleId(role.getRoleId());
		sysRole.setRoleName(role.getRoleName());
		sysRole.setRoleCode(StrUtil.format("ROLE_{}", role.getRoleId()));
		sysRole.setRoleDesc(role.getDescription());
		sysRole.setCreateTime(role.getCreatedTime());
		return sysRole;
	}

	private List<String> listPermissionCodesByRoleIds(List<Long> roleIds) {
		if (CollUtil.isEmpty(roleIds)) {
			return Collections.emptyList();
		}
		List<Long> permissionIds = adminRolePermissionMapper
			.selectList(Wrappers.<AdminRolePermission>lambdaQuery().in(AdminRolePermission::getRoleId, roleIds))
			.stream()
			.map(AdminRolePermission::getPermissionId)
			.distinct()
			.toList();
		if (CollUtil.isEmpty(permissionIds)) {
			return Collections.emptyList();
		}
		return adminPermissionMapper.selectByIds(permissionIds)
			.stream()
			.map(AdminPermission::getPermissionCode)
			.filter(StrUtil::isNotBlank)
			.distinct()
			.toList();
	}

	private List<Long> resolveAdminIdsByRole(Long roleId) {
		if (roleId == null) {
			return Collections.emptyList();
		}
		return adminUserRoleMapper.selectList(Wrappers.<AdminUserRole>lambdaQuery().eq(AdminUserRole::getRoleId, roleId))
			.stream()
			.map(AdminUserRole::getAdminId)
			.distinct()
			.toList();
	}

	private String toLockFlag(AdminUser adminUser) {
		return Objects.equals(adminUser.getStatus(), 1) ? CommonConstants.STATUS_NORMAL : CommonConstants.STATUS_LOCK;
	}

	private Integer toAdminStatus(String lockFlag) {
		return StrUtil.equals(lockFlag, CommonConstants.STATUS_LOCK) ? 0 : 1;
	}

	/**
	 * 查询用户列表并转换为Excel导出格式
	 * @param userDTO 用户查询条件
	 * @return 用户Excel视图对象列表
	 */
	@Override
	public List<UserExcelVO> listUsers(UserDTO userDTO) {
		// 根据数据权限查询全部的用户信息
		List<UserVO> voList = baseMapper.listUsers(userDTO);
		// 转换成execl 对象输出
		return voList.stream().map(userVO -> {
			UserExcelVO excelVO = new UserExcelVO();
			BeanUtils.copyProperties(userVO, excelVO);
			excelVO.setRoleNameList(
					userVO.getRoleList().stream().map(SysRole::getRoleName).collect(Collectors.joining(StrUtil.COMMA)));
			excelVO.setPostNameList(
					userVO.getPostList().stream().map(SysPost::getPostName).collect(Collectors.joining(StrUtil.COMMA)));

			if (Objects.nonNull(userVO.getDept())) {
				excelVO.setDeptName(userVO.getDept().getName());
			}
			return excelVO;
		}).toList();
	}

	/**
	 * 导入用户数据
	 * @param excelVOList Excel数据列表
	 * @param bindingResult 校验结果
	 * @return 导入结果，包含成功或失败信息
	 */
	@Override
	public R importUsers(List<UserExcelVO> excelVOList, BindingResult bindingResult) {
		// 通用校验获取失败的数据
		List<ErrorMessage> errorMessageList = (List<ErrorMessage>) bindingResult.getTarget();
		List<SysDept> deptList = sysDeptService.list();
		List<SysRole> roleList = sysRoleService.list();
		List<SysPost> postList = sysPostService.list();

		// 执行数据插入操作 组装 UserDto
		for (UserExcelVO excel : excelVOList) {
			// 个性化校验逻辑
			List<SysUser> userList = this.list();

			Set<String> errorMsg = new HashSet<>();
			// 校验用户名是否存在
			if (userList.stream().anyMatch(sysUser -> excel.getUsername().equals(sysUser.getUsername()))) {
				errorMsg.add(MsgUtils.getMessage(ErrorCodes.SYS_USER_USERNAME_EXISTING, excel.getUsername()));
			}

			// 判断输入的部门名称列表是否合法
			Optional<SysDept> deptOptional = deptList.stream()
				.filter(dept -> excel.getDeptName().equals(dept.getName()))
				.findFirst();
			if (deptOptional.isEmpty()) {
				errorMsg.add(MsgUtils.getMessage(ErrorCodes.SYS_DEPT_DEPTNAME_INEXISTENCE, excel.getDeptName()));
			}

			// 判断输入的角色名称列表是否合法
			List<String> roleNameList = StrUtil.split(excel.getRoleNameList(), StrUtil.COMMA);
			List<SysRole> roleCollList = roleList.stream()
				.filter(role -> roleNameList.stream().anyMatch(name -> role.getRoleName().equals(name)))
				.toList();

			if (roleCollList.size() != roleNameList.size()) {
				errorMsg.add(MsgUtils.getMessage(ErrorCodes.SYS_ROLE_ROLENAME_INEXISTENCE, excel.getRoleNameList()));
			}

			// 判断输入的部门名称列表是否合法
			List<String> postNameList = StrUtil.split(excel.getPostNameList(), StrUtil.COMMA);
			List<SysPost> postCollList = postList.stream()
				.filter(post -> postNameList.stream().anyMatch(name -> post.getPostName().equals(name)))
				.toList();

			if (postCollList.size() != postNameList.size()) {
				errorMsg.add(MsgUtils.getMessage(ErrorCodes.SYS_POST_POSTNAME_INEXISTENCE, excel.getPostNameList()));
			}

			// 数据合法情况
			if (CollUtil.isEmpty(errorMsg)) {
				insertExcelUser(excel, deptOptional, roleCollList, postCollList);
			}
			else {
				// 数据不合法情况
				errorMessageList.add(new ErrorMessage(excel.getLineNum(), errorMsg));
			}

		}

		if (CollUtil.isNotEmpty(errorMessageList)) {
			return R.failed(errorMessageList);
		}
		return R.ok();
	}

	/**
	 * 插入Excel导入的用户信息
	 * @param excel Excel用户数据对象
	 * @param deptOptional 部门信息Optional对象
	 * @param roleCollList 角色列表
	 * @param postCollList 岗位列表
	 */
	private void insertExcelUser(UserExcelVO excel, Optional<SysDept> deptOptional, List<SysRole> roleCollList,
			List<SysPost> postCollList) {
		UserDTO userDTO = new UserDTO();
		userDTO.setUsername(excel.getUsername());
		userDTO.setPhone(excel.getPhone());
		userDTO.setNickname(excel.getNickname());
		userDTO.setName(excel.getName());
		userDTO.setEmail(excel.getEmail());
		// 批量导入初始密码为手机号
		userDTO.setPassword(userDTO.getPhone());
		// 根据部门名称查询部门ID
		userDTO.setDeptId(deptOptional.get().getDeptId());
		// 插入岗位名称
		List<Long> postIdList = postCollList.stream().map(SysPost::getPostId).toList();
		userDTO.setPost(postIdList);
		// 根据角色名称查询角色ID
		List<Long> roleIdList = roleCollList.stream().map(SysRole::getRoleId).toList();
		userDTO.setRole(roleIdList);
		// 插入用户
		this.saveUser(userDTO);
	}

	/**
	 * 注册用户并赋予默认角色
	 * @param userDto 用户注册信息DTO
	 * @return 注册结果，包含成功或失败状态
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<Boolean> registerUser(RegisterUserDTO userDto) {
		// 判断用户名是否存在
		SysUser sysUser = this.getOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, userDto.getUsername()));
		if (sysUser != null) {
			String message = MsgUtils.getMessage(ErrorCodes.SYS_USER_USERNAME_EXISTING, userDto.getUsername());
			return R.failed(message);
		}

		UserDTO user = new UserDTO();
		BeanUtils.copyProperties(userDto, user);
		return R.ok(saveUser(user));
	}

	/**
	 * 锁定用户
	 * @param username 用户名
	 * @return 操作结果，包含是否成功的信息
	 */
	@Override
	@CacheEvict(value = CacheConstants.USER_DETAILS, key = "#username")
	public R<Boolean> lockUser(String username) {
		AdminUser adminUser = adminUserMapper
			.selectOne(Wrappers.<AdminUser>lambdaQuery().eq(AdminUser::getUsername, username).last("LIMIT 1"));
		if (Objects.nonNull(adminUser)) {
			adminUser.setStatus(0);
			adminUserMapper.updateById(adminUser);
		}
		return R.ok();
	}

	/**
	 * 修改用户密码
	 * @param userDto 用户信息传输对象，包含用户名、原密码和新密码
	 * @return 操作结果，成功返回R.ok()，失败返回错误信息
	 * @CacheEvict 清除用户详情缓存
	 */
	@Override
	@CacheEvict(value = CacheConstants.USER_DETAILS, key = "#userDto.username")
	public R changePassword(UserDTO userDto) {
		AdminUser adminUser = adminUserMapper.selectById(SecurityUtils.getUser().getId());
		if (Objects.isNull(adminUser)) {
			return R.failed("用户不存在");
		}

		if (StrUtil.isEmpty(userDto.getPassword())) {
			return R.failed("原密码不能为空");
		}

		if (!ENCODER.matches(userDto.getPassword(), adminUser.getPasswordHash())) {
			log.info("原密码错误，修改个人信息失败:{}", userDto.getUsername());
			return R.failed(MsgUtils.getMessage(ErrorCodes.SYS_USER_UPDATE_PASSWORDERROR));
		}

		if (StrUtil.isEmpty(userDto.getNewpassword1())) {
			return R.failed("新密码不能为空");
		}
		String password = ENCODER.encode(userDto.getNewpassword1());

		adminUserMapper.update(null, Wrappers.<AdminUser>lambdaUpdate()
			.set(AdminUser::getPasswordHash, password)
			.eq(AdminUser::getAdminId, adminUser.getAdminId()));
		return R.ok();
	}

	/**
	 * 校验用户密码是否正确
	 * @param password 待校验的密码
	 * @return 校验结果，成功返回R.ok()，失败返回R.failed()
	 */
	@Override
	public R checkPassword(String password) {
		AdminUser adminUser = adminUserMapper.selectById(SecurityUtils.getUser().getId());

		if (!ENCODER.matches(password, adminUser.getPasswordHash())) {
			log.info("原密码错误");
			return R.failed("密码输入错误");
		}
		else {
			return R.ok();
		}
	}

	@Override
	public R<Boolean> checkLoginLock(String username) {
		AdminUser adminUser = adminUserMapper
			.selectOne(Wrappers.<AdminUser>lambdaQuery().eq(AdminUser::getUsername, username).last("LIMIT 1"));
		if (adminUser == null) {
			return R.ok(Boolean.FALSE);
		}
		boolean locked = adminUser.getLockUntil() != null && adminUser.getLockUntil().isAfter(LocalDateTime.now());
		return locked ? R.ok(Boolean.TRUE, "账号已锁定，请15分钟后重试") : R.ok(Boolean.FALSE);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<Boolean> recordLoginFailure(String username) {
		AdminUser adminUser = adminUserMapper
			.selectOne(Wrappers.<AdminUser>lambdaQuery().eq(AdminUser::getUsername, username).last("LIMIT 1"));
		if (adminUser == null) {
			return R.ok(Boolean.FALSE);
		}

		int failCount = Optional.ofNullable(adminUser.getLoginFailCount()).orElse(0) + 1;
		adminUser.setLoginFailCount(failCount);
		if (failCount >= 5) {
			adminUser.setLockUntil(LocalDateTime.now().plusMinutes(15));
			adminUser.setLoginFailCount(0);
			adminUserMapper.updateById(adminUser);
			evictUserDetailsCache(username);
			return R.ok(Boolean.TRUE, "账号已锁定，请15分钟后重试");
		}
		adminUserMapper.updateById(adminUser);
		return R.ok(Boolean.FALSE);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<Boolean> recordLoginSuccess(String username) {
		AdminUser adminUser = adminUserMapper
			.selectOne(Wrappers.<AdminUser>lambdaQuery().eq(AdminUser::getUsername, username).last("LIMIT 1"));
		if (adminUser == null) {
			return R.ok(Boolean.FALSE);
		}
		adminUser.setLoginFailCount(0);
		adminUser.setLockUntil(null);
		adminUser.setLastLoginTime(LocalDateTime.now());
		adminUserMapper.updateById(adminUser);
		evictUserDetailsCache(username);
		return R.ok(Boolean.TRUE);
	}

}
