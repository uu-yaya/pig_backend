package com.pig4cloud.pig.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pig4cloud.pig.admin.api.entity.AdminRolePermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AdminRolePermissionMapper extends BaseMapper<AdminRolePermission> {

	@Delete("DELETE FROM role_permissions WHERE role_id = #{roleId}")
	int hardDeleteByRoleId(@Param("roleId") Long roleId);

}
