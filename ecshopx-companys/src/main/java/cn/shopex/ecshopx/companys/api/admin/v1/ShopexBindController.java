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

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.service.shopex.ShopexAdminBindService;
import cn.shopex.ecshopx.companys.web.CompanysAdminRequestMerge;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShopexBindBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShopexBindSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysShopexBindStatusSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理端-Shopex账号绑定", description = "本地 admin 绑定 Shopex 通行证（Prism 密码模式）与绑定状态")
@RestController("companysAdminV1ShopexBind")
@RequestMapping("/api/v1")
public class ShopexBindController {

	private final ShopexAdminBindService shopexAdminBindService;

	public ShopexBindController(ShopexAdminBindService shopexAdminBindService) {
		this.shopexAdminBindService = shopexAdminBindService;
	}

	@Operation(
			summary = "Shopex绑定状态",
			description =
					"鉴权面 admin（方法级 @AdminAuth，分组默认 AdminBearer）：仅 Operator JWT"
							+ "（直接读 OperatorJwtRequestAttributes claims；本路径不在 PosJwtPathWhitelist，POS 不可达）。"
							+ " claims 缺失/operator_id≤0 → 401「未登录」（包装固定英文句 + code=401001）；"
							+ "operator_type≠admin → HTTP 200 + data.status_code=403「仅商家超级管理员可查看绑定状态」。"
							+ " 无显式入参。操作员不存在报「操作员不存在」（HTTP 200 + 422）。"
							+ " 成功 data 恒 1 键 bound（operators 三列 passport_uid/eid/shopex_bind_account 非空"
							+ "且 prism SaasCert JSON 三键 cert_id/node_id/token 非空）。"
							+ " 副作用：只读（selectById + Redis SaasCert 读取）；@ShopLog 对 GET 跳过，不写日志；无写库/异步/第三方。",
			operationId = "companys.operator.shopex.bind.status")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 bound。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422（操作员不存在）；"
								+ "非 admin：data.status_code=403（仅商家超级管理员可查看绑定状态）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysShopexBindStatusSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-bound",
											summary = "已绑定（data.bound=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"bound\":true}}"),
									@ExampleObject(
											name = "success-unbound",
											summary = "未绑定（data.bound=false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"bound\":false}}"),
									@ExampleObject(
											name = "fail-non-admin",
											summary = "非 admin 账号（HTTP 200，data.status_code=403）",
											value =
													"{\"data\":{\"message\":\"仅商家超级管理员可查看绑定状态\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-no-operator",
											summary = "操作员不存在（HTTP 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"操作员不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封；claims 缺失/operator_id≤0 经 unauthorized=true"
								+ " 包装为固定英文句 + code=401001。",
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
											name = "missing-claim",
											summary = "claims 缺失（控制器包装，code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\","
															+ "\"code\":401001,\"status_code\":401}}")
								})),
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@ShopLog
	@AdminAuth
	@GetMapping(value = "/operator/shopex-bind/status", name = "Shopex绑定状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> status(
			@Parameter(hidden = true) HttpServletRequest request) {
		long operatorId = requireAdminOperatorId(request, "仅商家超级管理员可查看绑定状态");
		return ResponseEntity.ok(ApiResult.ok(shopexAdminBindService.getStatusForOperatorId(operatorId)));
	}

	@Operation(
			summary = "Shopex账号绑定",
			description =
					"鉴权面 admin（方法级 @AdminAuth，分组默认 AdminBearer）：仅 Operator JWT"
							+ "（直接读 OperatorJwtRequestAttributes claims；本路径不在 PosJwtPathWhitelist，POS 不可达）。"
							+ " claims 缺失/operator_id≤0 → 401「未登录」（包装固定英文句 + code=401001）；"
							+ "operator_type≠admin → HTTP 200 + data.status_code=403「仅商家超级管理员可绑定 Shopex」。"
							+ " 入参 2 键 username/password（Prism 密码模式，trim 后空白报「请填写 Shopex 账号与密码」）；"
							+ "query 与 JSON body 双通道合并，同名键 body 覆盖 query。"
							+ " @FlexibleBody required=false：空体/非法 JSON/非对象根静默忽略，仅 query 生效。"
							+ " 前置：操作员不存在报「操作员不存在」；已绑定报 HTTP 409「已绑定 Shopex，无需重复绑定」；"
							+ "限流键 admin_shopex_bind_failed_times:{operatorId}（INCR/EXPIRE 1800s）>5 →"
							+ " HTTP 429「绑定失败次数过多，请30分钟后再试」。"
							+ " Prism 换票失败原样抛出；返回 passport_uid/eid/shopexid 不完整报「Prism 返回数据不完整，绑定失败」；"
							+ "通行证被其他管理员占用报「该 Shopex 通行证已被其他管理员账号占用」。"
							+ " 成功 data 恒 1 键 bound（重读账号 + SaasCert 三字段判定）。"
							+ " 副作用（@Transactional）：UPDATE operators（passport_uid/eid/shopex_bind_account/updated）"
							+ "+ UPDATE companys（passport_uid/eid/updated）；Redis 限流键成功即 DEL、prism access/refresh 令牌 SET；"
							+ "Prism 密码换票 + 证书同步（第三方）；@ShopLog POST 成功写审计；无异步。",
			operationId = "companys.operator.shopex.bind",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "Shopex 绑定请求体（2 键；可整体省略改走 query；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysShopexBindBodyDoc.class),
											examples =
													@ExampleObject(
															name = "bind-general",
															summary = "Shopex 账号密码绑定",
															value = "{\"username\":\"shopex_admin\",\"password\":\"ShopexPwd123\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 bound。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（操作员不存在 / 请填写 Shopex 账号与密码 / Prism 返回数据不完整，绑定失败 /"
								+ " 该 Shopex 通行证已被其他管理员账号占用）；非 admin：data.status_code=403"
								+ "（仅商家超级管理员可绑定 Shopex）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysShopexBindSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "绑定成功（data 恒 1 键 bound=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"bound\":true}}"),
									@ExampleObject(
											name = "fail-credentials",
											summary = "username/password 空白（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"请填写 Shopex 账号与密码\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-non-admin",
											summary = "非 admin 账号（HTTP 200，data.status_code=403）",
											value =
													"{\"data\":{\"message\":\"仅商家超级管理员可绑定 Shopex\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封；claims 缺失/operator_id≤0 经 unauthorized=true"
								+ " 包装为固定英文句 + code=401001。",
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
											name = "missing-claim",
											summary = "claims 缺失（控制器包装，code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\","
															+ "\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "409",
				description = "已绑定 Shopex（ConflictException，真实 HTTP 409 + Dingo 信封）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysBizFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "already-bound",
												value =
														"{\"data\":{\"message\":\"已绑定 Shopex，无需重复绑定\",\"status_code\":409}}"))),
		@ApiResponse(
				responseCode = "429",
				description = "绑定失败次数过多（>5，TooManyRequestsException，真实 HTTP 429 + Dingo 信封，30 分钟窗口）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysBizFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "rate-limited",
												value =
														"{\"data\":{\"message\":\"绑定失败次数过多，请30分钟后再试\",\"status_code\":429}}"))),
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@ShopLog
	@AdminAuth
	@PostMapping(value = "/operator/shopex-bind", name = "Shopex账号绑定")
	public ResponseEntity<ApiResult<Map<String, Object>>> bind(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long operatorId = requireAdminOperatorId(request, "仅商家超级管理员可绑定 Shopex");
		Map<String, Object> credentials =
				CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body == null ? Map.of() : body);
		return ResponseEntity.ok(ApiResult.ok(shopexAdminBindService.bindForAdminOperator(operatorId, credentials)));
	}

	private static long requireAdminOperatorId(HttpServletRequest request, String nonAdminMessage) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		if (!"admin".equals(String.valueOf(jwt.get("operator_type")))) {
			throw new ForbiddenException(nonAdminMessage);
		}
		Long operatorId = toLong(jwt.get("operator_id"));
		if (operatorId == null || operatorId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		return operatorId;
	}

	private static Long toLong(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		String text = String.valueOf(raw).trim();
		if (text.isEmpty()) {
			return null;
		}
		try {
			return Long.parseLong(text);
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
