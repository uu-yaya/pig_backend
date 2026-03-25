package com.pig4cloud.pig.admin.controller;

import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNode;
import cn.hutool.core.lang.tree.TreeUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.pig4cloud.pig.admin.api.entity.AdminPermission;
import com.pig4cloud.pig.admin.api.entity.AdminRolePermission;
import com.pig4cloud.pig.admin.mapper.AdminPermissionMapper;
import com.pig4cloud.pig.admin.mapper.AdminRolePermissionMapper;
import com.pig4cloud.pig.common.core.constant.CommonConstants;
import com.pig4cloud.pig.common.core.util.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 自定义权限树控制器。
 */
@RestController
@AllArgsConstructor
@RequestMapping("/permission")
@Tag(description = "permission", name = "自定义权限模块")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class AdminPermissionController {

	private final AdminPermissionMapper adminPermissionMapper;

	private final AdminRolePermissionMapper adminRolePermissionMapper;

	@GetMapping("/tree")
	@Operation(summary = "获取权限树", description = "获取权限树")
	public R getPermissionTree() {
		List<TreeNode<Long>> nodes = adminPermissionMapper.selectList(Wrappers.<AdminPermission>lambdaQuery()
			.orderByAsc(AdminPermission::getParentId, AdminPermission::getPermissionId))
			.stream()
			.map(permission -> {
				TreeNode<Long> node = new TreeNode<>();
				node.setId(permission.getPermissionId());
				node.setParentId(permission.getParentId() == null ? CommonConstants.MENU_TREE_ROOT_ID : permission.getParentId());
				node.setName(permission.getPermissionName());
				node.setWeight(permission.getPermissionId().intValue());
				Map<String, Object> extra = new HashMap<>();
				extra.put("code", permission.getPermissionCode());
				extra.put("module", permission.getModule());
				node.setExtra(extra);
				return node;
			})
			.toList();
		List<Tree<Long>> trees = TreeUtil.build(nodes, CommonConstants.MENU_TREE_ROOT_ID);
		return R.ok(trees);
	}

	@GetMapping("/tree/{roleId}")
	@Operation(summary = "获取角色权限树勾选结果", description = "获取角色权限树勾选结果")
	public R getRolePermissionTree(@PathVariable Long roleId) {
		return R.ok(adminRolePermissionMapper
			.selectList(Wrappers.<AdminRolePermission>lambdaQuery().eq(AdminRolePermission::getRoleId, roleId))
			.stream()
			.map(AdminRolePermission::getPermissionId)
			.toList());
	}

}
