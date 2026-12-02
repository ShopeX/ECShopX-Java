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

package cn.shopex.ecshopx.members.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersSmsSendActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersSmsSendBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersSmsSendSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.service.admin.AdminMemberSmsSendService;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-会员群发短信", description = "会员群发短信（members mass sms）")
@RestController("membersAdminV1Sms")
@RequestMapping("/api/v1/member")
public class SmsController {

	private final AdminMemberSmsSendService adminMemberSmsSendService;

	public SmsController(AdminMemberSmsSendService adminMemberSmsSendService) {
		this.adminMemberSmsSendService = adminMemberSmsSendService;
	}

	@Operation(
			summary = "会员群发短信",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 Authorization → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法抛 UnauthorizedException（JWT attr 非 Map / company_id 缺失 / 非数字 / ≤0），类级 unauthorized=true → 另有真实 401 包装形态"
							+ " {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（原文案不透出）。"
							+ "body 为 @FlexibleBody Map，service 内 merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体仅 2 键：mobile（**必填非空字符串数组**；缺失/null/字符串/字符串数组/非 List/逐元素 trim 后为空 → 422「mobile 必须为非空数组」）、"
							+ "sms_content（可选；null/空白 → 不写入，响应回显空串）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 8 键 log_id/company_id/send_to_phones（手机号数组）/sms_content/operator（固定管理员）/status（固定 1）/created/updated。"
							+ "日志写入失败（log_id null/≤0）→ 422「写入短信日志失败」。"
							+ "副作用：INSERT members_msmsend_log + dispatchFanOutAfterPersist 异步群发扇出（第三方短信）。"
							+ "@Activated(member.smssend) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.smssend",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "会员群发短信请求体（mobile 必填非空字符串数组；sms_content 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersSmsSendBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"mobile\":[\"13800138000\",\"13900139000\"],\"sms_content\":\"您好，这是一条群发短信\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键群发短信日志。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（mobile 必须为非空数组 / 写入短信日志失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersSmsSendSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersSmsSendActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "群发短信成功",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"log_id\":1,\"company_id\":1,"
															+ "\"send_to_phones\":[\"13800138000\",\"13900139000\"],\"sms_content\":\"您好，这是一条群发短信\","
															+ "\"operator\":\"管理员\",\"status\":1,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "mobile 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"mobile 必须为非空数组\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-log",
											summary = "写入短信日志失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"写入短信日志失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.smssend】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：① AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized（缺失/非法 Authorization）→ Dingo 信封"
								+ " {data:{message,status_code:401}}（无 code 键）；② 本方法抛 UnauthorizedException（JWT attr 非 Map / company_id 缺失 / 非数字 / ≤0），"
								+ "类级 unauthorized=true → 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（原文案不透出）。",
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
											name = "unauthorized-dingo",
											summary = "过滤器/拦截器 401（Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 UnauthorizedException 包装 401（code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/异步扇出异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.smssend")
	@PostMapping(value = "/smssend", name = "会员群发短信", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> smsSends(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> map = (Map<?, ?>) attr;
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
		if (companyId <= 0) {
			throw new UnauthorizedException("未登录");
		}
		return ResponseEntity.ok(ApiResult.ok(adminMemberSmsSendService.smsSends(companyId, request, body)));
	}
}
