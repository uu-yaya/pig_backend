package com.pig4cloud.pig.admin.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 自定义权限表。
 */
@Data
@TableName("permissions")
@Schema(description = "自定义权限")
public class AdminPermission implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	@TableId(value = "permission_id", type = IdType.AUTO)
	private Long permissionId;

	@TableField("permission_code")
	private String permissionCode;

	@TableField("permission_name")
	private String permissionName;

	@TableField("module")
	private String module;

	@TableField("parent_id")
	private Long parentId;

	@TableField("ancestor_ids")
	private String ancestorIds;

	@TableLogic(value = "0", delval = "1")
	@TableField("is_deleted")
	private Integer isDeleted;

	@TableField("deleted_at")
	private LocalDateTime deletedAt;

}
