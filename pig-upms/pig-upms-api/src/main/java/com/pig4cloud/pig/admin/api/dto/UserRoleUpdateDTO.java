package com.pig4cloud.pig.admin.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 员工角色修改对象。
 */
@Data
@Schema(description = "员工角色修改对象")
public class UserRoleUpdateDTO implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	@NotNull(message = "用户ID不能为空")
	@Schema(description = "用户ID")
	private Long userId;

	@NotNull(message = "角色ID不能为空")
	@Schema(description = "角色ID")
	private Long roleId;

}
