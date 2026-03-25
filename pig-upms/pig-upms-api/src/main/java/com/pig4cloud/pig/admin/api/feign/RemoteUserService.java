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

package com.pig4cloud.pig.admin.api.feign;

import com.pig4cloud.pig.admin.api.dto.UserDTO;
import com.pig4cloud.pig.admin.api.dto.UserInfo;
import com.pig4cloud.pig.common.core.constant.ServiceNameConstants;
import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.common.feign.annotation.NoToken;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

/**
 * 远程用户服务接口：提供用户信息查询功能
 *
 * @author lengleng
 * @date 2025/05/30
 */
@FeignClient(contextId = "remoteUserService", value = ServiceNameConstants.UPMS_SERVICE)
public interface RemoteUserService {

	/**
	 * (未登录状态调用，需要加 @NoToken) 通过用户名查询用户、角色信息
	 * @param user 用户查询对象
	 * @return R
	 */
	@NoToken
	@GetMapping("/user/info/query")
	R<UserInfo> info(@SpringQueryMap UserDTO user);

	/**
	 * 检查后台账号临时锁定状态
	 * @param username 登录账号
	 * @return 检查结果
	 */
	@NoToken
	@GetMapping("/user/login/lock/{username}")
	R<Boolean> checkLoginLock(@PathVariable("username") String username);

	/**
	 * 记录后台账号登录失败
	 * @param username 登录账号
	 * @return 记录结果
	 */
	@NoToken
	@PutMapping("/user/login/failure/{username}")
	R<Boolean> recordLoginFailure(@PathVariable("username") String username);

	/**
	 * 记录后台账号登录成功
	 * @param username 登录账号
	 * @return 记录结果
	 */
	@NoToken
	@PutMapping("/user/login/success/{username}")
	R<Boolean> recordLoginSuccess(@PathVariable("username") String username);

}
