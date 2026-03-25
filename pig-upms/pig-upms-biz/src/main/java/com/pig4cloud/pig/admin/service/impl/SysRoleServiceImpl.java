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

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pig4cloud.pig.admin.api.entity.AdminPermission;
import com.pig4cloud.pig.admin.api.entity.AdminRole;
import com.pig4cloud.pig.admin.api.entity.AdminRolePermission;
import com.pig4cloud.pig.admin.api.entity.AdminUserRole;
import com.pig4cloud.pig.admin.api.entity.SysRole;
import com.pig4cloud.pig.admin.api.vo.RoleExcelVO;
import com.pig4cloud.pig.admin.api.vo.RoleVO;
import com.pig4cloud.pig.admin.mapper.AdminPermissionMapper;
import com.pig4cloud.pig.admin.mapper.AdminRoleMapper;
import com.pig4cloud.pig.admin.mapper.AdminRolePermissionMapper;
import com.pig4cloud.pig.admin.mapper.AdminUserRoleMapper;
import com.pig4cloud.pig.admin.mapper.SysRoleMapper;
import com.pig4cloud.pig.admin.service.SysRoleService;
import com.pig4cloud.pig.common.core.constant.CacheConstants;
import com.pig4cloud.pig.common.core.constant.SystemRoleConstants;
import com.pig4cloud.pig.common.core.exception.ErrorCodes;
import com.pig4cloud.pig.common.core.util.MsgUtils;
import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.plugin.excel.vo.ErrorMessage;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;

import java.util.*;

/**
 * 系统角色服务实现类
 *
 * @author lengleng
 * @since 2017-10-29
 */
@Service
@AllArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

	private static final Set<String> OPERATOR_DEFAULT_MENU_CODES = Set.of("biz_dashboard_view", "biz_user_view",
			"biz_user_detail", "biz_pet_persona_edit", "biz_preset_question_manage", "biz_inspiration_publish",
			"biz_inspiration_unpublish", "biz_feedback_reply", "biz_points_rule_edit", "biz_points_adjust");

	private static final Set<String> CUSTOMER_SERVICE_DEFAULT_MENU_CODES = Set.of("biz_dashboard_view",
			"biz_user_view", "biz_user_detail", "biz_chat_audit_review", "biz_feedback_reply");

	private final AdminRoleMapper adminRoleMapper;

	private final AdminUserRoleMapper adminUserRoleMapper;

	private final AdminRolePermissionMapper adminRolePermissionMapper;

	private final AdminPermissionMapper adminPermissionMapper;

	/**
	 * 通过用户ID查询角色信息
	 * @param userId 用户ID
	 * @return 角色信息列表
	 */
	@Override
	public List listRolesByUserId(Long userId) {
		List<Long> roleIds = adminUserRoleMapper
			.selectList(Wrappers.<AdminUserRole>lambdaQuery().eq(AdminUserRole::getAdminId, userId))
			.stream()
			.map(AdminUserRole::getRoleId)
			.toList();
		return roleIds.stream()
			.map(adminRoleMapper::selectById)
			.filter(Objects::nonNull)
			.map(this::toSysRole)
			.toList();
	}

	/**
	 * 根据角色ID查询角色列表
	 * @param roleIdList 角色ID列表
	 * @param key 缓存key
	 * @return 角色列表
	 */
	@Override
	@Cacheable(value = CacheConstants.ROLE_DETAILS, key = "#key", unless = "#result.isEmpty()")
	public List<SysRole> listRolesByRoleIds(List<Long> roleIdList, String key) {
		return adminRoleMapper.selectByIds(roleIdList).stream().map(this::toSysRole).toList();
	}

	@Override
	public SysRole getRoleById(Long id) {
		AdminRole role = adminRoleMapper.selectById(id);
		return role == null ? null : toSysRole(role);
	}

	@Override
	public SysRole getRoleDetails(SysRole query) {
		AdminRole role = adminRoleMapper.selectOne(Wrappers.<AdminRole>lambdaQuery()
			.eq(StrUtil.isNotBlank(query.getRoleName()), AdminRole::getRoleName, query.getRoleName())
			.eq(query.getRoleId() != null, AdminRole::getRoleId, query.getRoleId())
			.last("LIMIT 1"));
		return role == null ? null : toSysRole(role);
	}

	@Override
	public List<SysRole> listRoleOptions() {
		return adminRoleMapper.selectList(Wrappers.<AdminRole>lambdaQuery().orderByAsc(AdminRole::getRoleId))
			.stream()
			.map(this::toSysRole)
			.toList();
	}

	@Override
	public IPage<SysRole> getRolePage(Page page, SysRole role) {
		Page<AdminRole> adminPage = new Page<>(page.getCurrent(), page.getSize());
		adminPage = adminRoleMapper.selectPage(adminPage, Wrappers.<AdminRole>lambdaQuery()
			.like(StrUtil.isNotBlank(role.getRoleName()), AdminRole::getRoleName, role.getRoleName())
			.orderByDesc(AdminRole::getRoleId));
		Page<SysRole> result = new Page<>(adminPage.getCurrent(), adminPage.getSize(), adminPage.getTotal());
		result.setRecords(adminPage.getRecords().stream().map(this::toSysRole).toList());
		return result;
	}

	@Override
	public R<Boolean> saveRole(SysRole sysRole) {
		R<Boolean> validation = validateRole(sysRole);
		if (validation != null) {
			return validation;
		}
		AdminRole role = new AdminRole();
		role.setRoleName(sysRole.getRoleName());
		role.setDescription(sysRole.getRoleDesc());
		role.setIsSystem(0);
		return R.ok(adminRoleMapper.insert(role) > 0);
	}

	@Override
	public R<Boolean> updateRole(SysRole sysRole) {
		R<Boolean> validation = validateRole(sysRole);
		if (validation != null) {
			return validation;
		}
		AdminRole role = new AdminRole();
		role.setRoleId(sysRole.getRoleId());
		role.setRoleName(sysRole.getRoleName());
		role.setDescription(sysRole.getRoleDesc());
		return R.ok(adminRoleMapper.updateById(role) > 0);
	}

	/**
	 * 通过角色ID删除角色并清空角色菜单缓存
	 * @param ids 角色ID数组
	 * @return 删除是否成功
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<Boolean> removeRoleByIds(Long[] ids) {
		List<Long> roleIds = CollUtil.toList(ids);
		if (roleIds.contains(SystemRoleConstants.SUPER_ADMIN_ROLE_ID)) {
			return R.failed("超级管理员角色不可删除");
		}
		long bindCount = adminUserRoleMapper
			.selectCount(Wrappers.<AdminUserRole>lambdaQuery().in(AdminUserRole::getRoleId, roleIds));
		if (bindCount > 0) {
			return R.failed("该角色下有员工账号，无法删除");
		}
		adminRolePermissionMapper
			.delete(Wrappers.<AdminRolePermission>lambdaQuery().in(AdminRolePermission::getRoleId, roleIds));
		roleIds.forEach(adminRoleMapper::deleteById);
		return R.ok(Boolean.TRUE);
	}

	/**
	 * 更新角色菜单列表
	 * @param roleVo 包含角色ID和菜单ID列表的角色对象
	 * @return 更新是否成功
	 */
	@Override
	public R<Boolean> updateRoleMenus(RoleVO roleVo) {
		if (isSuperAdminRole(roleVo.getRoleId())) {
			return R.failed("超级管理员角色权限不可修改");
		}
		System.out.println("updateRoleMenus hard delete roleId = " + roleVo.getRoleId() + ", menuIds = " + roleVo.getMenuIds());
		adminRolePermissionMapper.hardDeleteByRoleId(roleVo.getRoleId());
		if (StrUtil.isBlank(roleVo.getMenuIds())) {
			return R.ok(Boolean.TRUE);
		}
		Set<Long> permissionIds = Arrays.stream(roleVo.getMenuIds().split(StrUtil.COMMA))
			.map(String::trim)
			.filter(StrUtil::isNotBlank)
			.map(Long::valueOf)
			.collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));

		permissionIds.forEach(permissionId -> {
			AdminRolePermission rolePermission = new AdminRolePermission();
			rolePermission.setRoleId(roleVo.getRoleId());
			rolePermission.setPermissionId(permissionId);
			adminRolePermissionMapper.insert(rolePermission);
		});
		return R.ok(Boolean.TRUE);
	}

	@Override
	public R<Boolean> resetRoleMenus(Long roleId) {
		if (isSuperAdminRole(roleId)) {
			return R.failed("超级管理员角色权限不可重置");
		}
		AdminRole role = adminRoleMapper.selectById(roleId);
		if (role == null) {
			return R.failed("角色不存在");
		}
		String permissionIds = resolveDefaultPermissionIds(role);
		RoleVO roleVO = new RoleVO();
		roleVO.setRoleId(roleId);
		roleVO.setMenuIds(permissionIds);
		return updateRoleMenus(roleVO);
	}

	/**
	 * 导入角色
	 * @param excelVOList 角色列表
	 * @param bindingResult 错误信息列表
	 * @return ok fail
	 */
	@Override
	public R importRole(List<RoleExcelVO> excelVOList, BindingResult bindingResult) {
		// 通用校验获取失败的数据
		List<ErrorMessage> errorMessageList = (List<ErrorMessage>) bindingResult.getTarget();

		// 个性化校验逻辑
		List<AdminRole> roleList = adminRoleMapper.selectList(Wrappers.emptyWrapper());

		// 执行数据插入操作 组装 RoleDto
		for (RoleExcelVO excel : excelVOList) {
			Set<String> errorMsg = new HashSet<>();
			boolean existRole = roleList.stream().anyMatch(role -> excel.getRoleName().equals(role.getRoleName()));

			if (existRole) {
				errorMsg.add(MsgUtils.getMessage(ErrorCodes.SYS_ROLE_NAMEORCODE_EXISTING, excel.getRoleName(),
						excel.getRoleCode()));
			}

			// 数据合法情况
			if (CollUtil.isEmpty(errorMsg)) {
				insertExcelRole(excel);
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
	 * 查询全部角色列表并转换为Excel视图对象
	 * @return 角色Excel视图对象列表
	 */
	@Override
	public List<RoleExcelVO> listRoles() {
		List<AdminRole> roleList = adminRoleMapper.selectList(Wrappers.emptyWrapper());
		// 转换成execl 对象输出
		return roleList.stream().map(role -> {
			RoleExcelVO roleExcelVO = new RoleExcelVO();
			roleExcelVO.setRoleName(role.getRoleName());
			roleExcelVO.setRoleDesc(role.getDescription());
			roleExcelVO.setRoleCode(StrUtil.format("ROLE_{}", role.getRoleId()));
			return roleExcelVO;
		}).toList();
	}

	/**
	 * 插入Excel中的角色数据
	 * @param excel 包含角色信息的Excel数据对象
	 */
	private void insertExcelRole(RoleExcelVO excel) {
		AdminRole role = new AdminRole();
		role.setRoleName(excel.getRoleName());
		role.setDescription(excel.getRoleDesc());
		role.setIsSystem(0);
		adminRoleMapper.insert(role);
	}

	private R<Boolean> validateRole(SysRole sysRole) {
		long duplicateNameCount = adminRoleMapper.selectCount(Wrappers.<AdminRole>lambdaQuery()
			.eq(AdminRole::getRoleName, sysRole.getRoleName())
			.ne(Objects.nonNull(sysRole.getRoleId()), AdminRole::getRoleId, sysRole.getRoleId()));
		if (duplicateNameCount > 0) {
			return R.failed("角色名称已存在");
		}
		return null;
	}

	private boolean isSuperAdminRole(Long roleId) {
		if (Objects.equals(roleId, SystemRoleConstants.SUPER_ADMIN_ROLE_ID)) {
			return true;
		}
		AdminRole role = adminRoleMapper.selectById(roleId);
		return role != null && Objects.equals(role.getIsSystem(), 1) && StrUtil.equals(role.getRoleName(), "超级管理员");
	}

	private String resolveDefaultPermissionIds(AdminRole role) {
		if (StrUtil.equalsAny(role.getRoleName(), "运营人员", "普通用户")) {
			return joinIds(resolvePermissionIdsByCode(OPERATOR_DEFAULT_MENU_CODES));
		}
		if (StrUtil.equals(role.getRoleName(), "客服")) {
			return joinIds(resolvePermissionIdsByCode(CUSTOMER_SERVICE_DEFAULT_MENU_CODES));
		}
		return StrUtil.EMPTY;
	}

	private List<Long> resolvePermissionIdsByCode(Set<String> permissionCodes) {
		return adminPermissionMapper.selectList(Wrappers.<AdminPermission>lambdaQuery()
			.in(AdminPermission::getPermissionCode, permissionCodes))
			.stream()
			.map(AdminPermission::getPermissionId)
			.toList();
	}

	private String joinIds(List<Long> ids) {
		return ids.stream().map(String::valueOf).collect(java.util.stream.Collectors.joining(","));
	}

	private SysRole toSysRole(AdminRole role) {
		SysRole sysRole = new SysRole();
		sysRole.setRoleId(role.getRoleId());
		sysRole.setRoleName(role.getRoleName());
		sysRole.setRoleDesc(role.getDescription());
		sysRole.setRoleCode(StrUtil.format("ROLE_{}", role.getRoleId()));
		sysRole.setCreateTime(role.getCreatedTime());
		return sysRole;
	}

}
