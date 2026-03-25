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
 * 自定义后台角色表。
 */
@Data
@TableName("roles")
@Schema(description = "自定义后台角色")
public class AdminRole implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	@TableId(value = "role_id", type = IdType.AUTO)
	private Long roleId;

	@TableField("role_name")
	private String roleName;

	@TableField("description")
	private String description;

	@TableField("is_system")
	private Integer isSystem;

	@TableField("created_time")
	private LocalDateTime createdTime;

	@TableLogic(value = "0", delval = "1")
	@TableField("is_deleted")
	private Integer isDeleted;

	@TableField("deleted_at")
	private LocalDateTime deletedAt;

}
