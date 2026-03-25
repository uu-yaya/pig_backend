package com.pig4cloud.pig.admin.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 自定义角色权限关联。
 */
@Data
@TableName("role_permissions")
public class AdminRolePermission implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	@TableField("role_id")
	private Long roleId;

	@TableField("permission_id")
	private Long permissionId;

	@TableLogic(value = "0", delval = "1")
	@TableField("is_deleted")
	private Integer isDeleted;

	@TableField("deleted_at")
	private LocalDateTime deletedAt;

}
