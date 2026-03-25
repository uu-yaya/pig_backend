package com.pig4cloud.pig.common.core.constant;

import java.util.Set;

/**
 * 系统内置角色与账号常量。
 */
public interface SystemRoleConstants {

	Long SUPER_ADMIN_ROLE_ID = 1L;

	Long SUPER_ADMIN_USER_ID = 1L;

	String SUPER_ADMIN_ROLE_CODE = "ROLE_ADMIN";

	String SUPER_ADMIN_USERNAME = "admin";

	String OPERATOR_ROLE_CODE = "ROLE_OPERATOR";

	String LEGACY_OPERATOR_ROLE_CODE = "GENERAL_USER";

	String CUSTOMER_SERVICE_ROLE_CODE = "ROLE_CUSTOMER_SERVICE";

	Set<String> OPERATOR_ROLE_CODES = Set.of(OPERATOR_ROLE_CODE, LEGACY_OPERATOR_ROLE_CODE);

}
