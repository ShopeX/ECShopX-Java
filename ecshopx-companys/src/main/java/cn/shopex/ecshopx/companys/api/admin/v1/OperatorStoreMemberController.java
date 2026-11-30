/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.companys.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.auth.DualJwtSupport;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.web.CompanysAdminRequestMerge;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorMemberReadyActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorMemberReadyBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorMemberReadySuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.shuyun.service.openplatform.OperatorStoreMemberReadinessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 店务移动收银：开单前会员 OPEN 线下登记。对齐 PHP {@code OperatorStoreMemberController}。 */
@Tag(name = "管理端-门店会员就绪", description = "店务移动收银开单前会员开放平台（数云）线下登记")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@RestController("companysAdminV1OperatorStoreMember")
@RequestMapping("/api/v1/operator")
public class OperatorStoreMemberController {

	private final OperatorStoreMemberReadinessService operatorStoreMemberReadinessService;

	public OperatorStoreMemberController(OperatorStoreMemberReadinessService operatorStoreMemberReadinessService) {
		this.operatorStoreMemberReadinessService = operatorStoreMemberReadinessService;
	}

	@Operation(
			summary = "门店会员就绪（开单前）",
			description =
					"鉴权面 admin（类级 @AdminAuth，分组默认 AdminBearer）：代码经 DualJwtSupport.requireCompanyId，"
							+ "但本路径不在 PosJwtPathWhitelist，POS token 不可达，实际仅 Operator JWT。"
							+ " company_id 取自 JWT，缺失/≤0 → 401（固定英文句 + code=401001）。"
							+ " 入参 2 键：user_id/distributor_id 弱类型 long（非数值/空串归 0），≤0 分别报"
							+ "「请指定会员」「请选择门店」；query 与 JSON body 双通道合并，同名键 body 覆盖 query。"
							+ " @FlexibleBody required=false：空体/非法 JSON/非对象根静默忽略，仅 query 生效。"
							+ " 跳过登记（data.skipped=true）：数云开放平台配置未启用（isEnabled≠1）或不合格"
							+ "（authValue/appId/appSecret/accessToken 缺失或 isOverDue=1），或会员已注册"
							+ "（shuyun_open_online_wxapp_sync_at>0 或 offline_reg_distributor>0）。"
							+ " 登记：members 无匹配行/跨租户报「未找到该会员」；手机号缺失报「会员手机号缺失，无法完成门店登记」；"
							+ "调用数云 shuyun.loyalty.member.register（platCode=OFFLINE，shopId=distributorId+offlinePlatIdSuffix"
							+ " 缺省 -off），失败报「门店会员登记失败：数云 member.register 未成功」或「门店会员登记失败：{原因}」。"
							+ " 成功 data 恒 3 键 ok=true/synced/skipped（互补）。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；@Activated 失败 HTTP 200 +"
							+ " data.status_code=500 + data.code（400500/400002/42014）。"
							+ " 副作用：登记成功 UPDATE members.offline_reg_distributor + 增强卡号同步"
							+ "（syncUserCardCodeAfterRegister）+ 数云网关第三方调用；跳过路径仅读取；无异步。",
			operationId = "companys.operator.member.ready",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "门店会员就绪请求体（2 键；可整体省略改走 query；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorMemberReadyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "ready-general",
															summary = "会员 501 在门店 129 开单前就绪",
															value = "{\"user_id\":501,\"distributor_id\":129}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 3 键 ok=true/synced/skipped。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（请指定会员 / 请选择门店 / 未找到该会员 / 会员手机号缺失，无法完成门店登记 /"
								+ " 门店会员登记失败：数云 member.register 未成功 / 门店会员登记失败：{原因}）。"
								+ "@Activated 失败：data.status_code=500 + data.code"
								+ "（您没有操作权限【companys.operator.member.ready】400500 / 未激活・未激活或者被禁止登入・"
								+ "权限信息有误・您没有权限管理此店铺 400002 / 帐号没有绑定角色，请联系管理员添加 42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorMemberReadySuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													CompanysOperatorMemberReadyActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-synced",
											summary = "本次完成数云线下登记",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"ok\":true,\"synced\":true,"
															+ "\"skipped\":false}}"),
									@ExampleObject(
											name = "success-skipped",
											summary = "跳过（配置未启用/不合格/已注册）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"ok\":true,\"synced\":false,"
															+ "\"skipped\":true}}"),
									@ExampleObject(
											name = "fail-no-member",
											summary = "user_id 缺失/≤0（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"请指定会员\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-store",
											summary = "distributor_id 缺失/≤0",
											value = "{\"data\":{\"message\":\"请选择门店\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-member-not-found",
											summary = "members 无匹配行/跨租户",
											value = "{\"data\":{\"message\":\"未找到该会员\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-mobile-missing",
											summary = "会员手机号缺失",
											value =
													"{\"data\":{\"message\":\"会员手机号缺失，无法完成门店登记\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-register",
											summary = "数云 member.register 未成功",
											value =
													"{\"data\":{\"message\":\"门店会员登记失败：数云 member.register 未成功\","
															+ "\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated-permission",
											summary = "@Activated 菜单权限失败（HTTP 200，status_code=500 + code=400500）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【companys.operator.member.ready】\","
															+ "\"code\":400500,\"status_code\":500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时经 unauthorized=true 包装为固定英文句 + code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "missing-company-claim",
											summary = "JWT 缺 company_id（控制器包装，code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\","
															+ "\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"鉴权拦截器会话/激活校验失败（AdminAuthInterceptor 捕获 enrichment/checkUserAuth 的"
								+ " ResourceException → ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"登录验证错误\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "companys.operator.member.ready")
	@PostMapping(value = "/member/ready", name = "门店会员就绪（开单前）")
	public ResponseEntity<ApiResult<Object>> postReady(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		long companyId = DualJwtSupport.requireCompanyId(request);
		long userId = longVal(input.get("user_id"), 0L);
		long distributorId = longVal(input.get("distributor_id"), 0L);
		Map<String, Object> result =
				operatorStoreMemberReadinessService.ensureOfflineMemberAtStore(
						companyId, distributorId, userId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("ok", true);
		data.putAll(result);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long longVal(Object raw, long defaultValue) {
		if (raw == null) {
			return defaultValue;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		String s = String.valueOf(raw).trim();
		if (s.isEmpty()) {
			return defaultValue;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return defaultValue;
		}
	}
}
