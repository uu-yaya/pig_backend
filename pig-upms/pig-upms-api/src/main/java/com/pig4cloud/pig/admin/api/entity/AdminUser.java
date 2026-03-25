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
 * 自定义后台管理员表。
 */
@Data
@TableName("admin_users")
@Schema(description = "自定义后台管理员")
public class AdminUser implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	@TableId(value = "admin_id", type = IdType.AUTO)
	private Long adminId;

	@TableField("username")
	private String username;

	@TableField("password_hash")
	private String passwordHash;

	@TableField("real_name")
	private String realName;

	@TableField("position")
	private String position;

	@TableField("status")
	private Integer status;

	@TableField("last_login_time")
	private LocalDateTime lastLoginTime;

	@TableField("login_fail_count")
	private Integer loginFailCount;

	@TableField("lock_until")
	private LocalDateTime lockUntil;

	@TableLogic(value = "0", delval = "1")
	@TableField("is_deleted")
	private Integer isDeleted;

	@TableField("deleted_at")
	private LocalDateTime deletedAt;

}
