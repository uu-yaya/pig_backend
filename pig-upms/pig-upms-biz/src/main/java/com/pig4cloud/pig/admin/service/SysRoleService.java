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

package com.pig4cloud.pig.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pig4cloud.pig.admin.api.entity.SysRole;
import com.pig4cloud.pig.admin.api.vo.RoleExcelVO;
import com.pig4cloud.pig.admin.api.vo.RoleVO;
import com.pig4cloud.pig.common.core.util.R;
import org.springframework.validation.BindingResult;

import java.util.List;

/**
 * 系统角色服务接口
 * <p>
 * 提供角色相关的业务功能，包括角色查询、删除、更新菜单及导入导出等操作
 * </p>
 *
 * @author lengleng
 * @since 2017-10-29
 */
public interface SysRoleService extends IService<SysRole> {

	/**
	 * 通过用户ID查询角色信息
	 * @param userId 用户ID
	 * @return 角色信息列表
	 */
	List<SysRole> listRolesByUserId(Long userId);

	/**
	 * 根据角色ID列表查询角色信息
	 * @param roleIdList 角色ID列表，不能为空
	 * @param key 缓存键值
	 * @return 查询到的角色列表
	 */
	List<SysRole> listRolesByRoleIds(List<Long> roleIdList, String key);

	/**
	 * 通过ID查询角色
	 * @param id 角色ID
	 * @return 角色信息
	 */
	SysRole getRoleById(Long id);

	/**
	 * 查询角色详情
	 * @param query 查询条件
	 * @return 角色详情
	 */
	SysRole getRoleDetails(SysRole query);

	/**
	 * 获取角色列表
	 * @return 角色列表
	 */
	List<SysRole> listRoleOptions();

	/**
	 * 角色分页
	 * @param page 分页参数
	 * @param role 查询条件
	 * @return 分页结果
	 */
	IPage<SysRole> getRolePage(Page page, SysRole role);

	/**
	 * 添加角色
	 * @param sysRole 角色信息
	 * @return 添加结果
	 */
	R<Boolean> saveRole(SysRole sysRole);

	/**
	 * 更新角色
	 * @param sysRole 角色信息
	 * @return 更新结果
	 */
	R<Boolean> updateRole(SysRole sysRole);

	/**
	 * 通过角色ID数组删除角色
	 * @param ids 要删除的角色ID数组
	 * @return 删除是否成功
	 */
	R<Boolean> removeRoleByIds(Long[] ids);

	/**
	 * 更新角色菜单列表
	 * @param roleVo 包含角色和菜单列表信息的VO对象
	 * @return 更新是否成功
	 */
	R<Boolean> updateRoleMenus(RoleVO roleVo);

	/**
	 * 重置角色默认权限
	 * @param roleId 角色ID
	 * @return 重置结果
	 */
	R<Boolean> resetRoleMenus(Long roleId);

	/**
	 * 导入角色
	 * @param excelVOList 角色列表
	 * @param bindingResult 错误信息列表
	 * @return 导入结果
	 */
	R importRole(List<RoleExcelVO> excelVOList, BindingResult bindingResult);

	/**
	 * 查询全部角色列表
	 * @return 角色列表，包含角色Excel视图对象
	 */
	List<RoleExcelVO> listRoles();

}
