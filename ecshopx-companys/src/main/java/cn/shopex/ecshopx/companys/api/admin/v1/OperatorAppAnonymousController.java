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

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorAppSmsCodeBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorAppSmsCodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.operator.OperatorAppSmsCodeService;
import cn.shopex.ecshopx.companys.web.CompanysAdminRequestMerge;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Companys 运营账号 App 匿名接口（管理端）", description = "App 登录前短信验证码等匿名能力")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = false,
		notFound = false)
@RestController("companysAdminV1OperatorAppAnonymous")
@RequestMapping("/api/v1")
public class OperatorAppAnonymousController {

	private final OperatorAppSmsCodeService operatorAppSmsCodeService;

	public OperatorAppAnonymousController(OperatorAppSmsCodeService operatorAppSmsCodeService) {
		this.operatorAppSmsCodeService = operatorAppSmsCodeService;
	}

	@Operation(
			summary = "App短信验证码",
			description =
					"**公开匿名接口**：无 @AdminAuth/@Activated，不读 Operator JWT（unauthorized=false）。"
							+ "双通道：query 首个非空白值并入、body 覆盖；请求体必需（@FlexibleBody required 缺省 true，"
							+ "缺失/空 →「请求体不能为空」200+422）。仅读 mobile/type（toString+trim、空串归 null）："
							+ "mobile 必填且 ^1\\d{10}$（否则「手机号码错误」）；type 缺省 login 且**仅接受 login**"
							+ "（否则「错误的短信验证类型」）。业务校验（均 HTTP 200+422）：手机号须关联 staff 云店账号"
							+ "（company_id/operator_id 缺失/≤0/非法同文案「该手机号尚未关联云店账号」）；"
							+ "未在企业微信店务端绑定（否则「该手机号已在店务端绑定」）；当日发送 <5 次"
							+ "（否则「验证码发送过于频繁」）；60 秒发送锁（占用 →「请N秒后重试发送验证码」，N=剩余 TTL≥1）。"
							+ "副作用：生成 6 位数字验证码，按通道路由发送（企业凭据 → Shopex 网关；否则阿里云/数云/Shopex 企业通道），"
							+ "成功后当日计数 +1（TTL 至当日末）、SET Redis operator-sms:verify:login:{mobile} TTL 180 秒。"
							+ "**通道返回 false 时控制器忽略返回值，仍响应 {status:true}（静默发送失败）**；"
							+ "通道抛出异常（如「发送阿里云短信失败」「模板未启用,不能发送」等）才走失败信封。",
			operationId = "companys.operator.app.sms.code.send",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "手机号与验证类型（mobile 必填 ^1\\d{10}$；type 仅 login；query 同名键并入）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorAppSmsCodeBodyDoc.class),
											examples =
													@ExampleObject(
															name = "send-login",
															summary = "登录验证码",
															value = "{\"mobile\":\"13800138000\",\"type\":\"login\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}"
								+ "（通道返回 false 亦同形）；业务失败也走 HTTP 200：data.status_code=422"
								+ "（请求体不能为空/手机号码错误/错误的短信验证类型/该手机号尚未关联云店账号/"
								+ "该手机号已在店务端绑定/验证码发送过于频繁/请N秒后重试发送验证码/通道异常文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorAppSmsCodeSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-send",
											summary = "受理成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号格式错误（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"手机号码错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-rate",
											summary = "当日已达 5 次（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"验证码发送过于频繁\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-lock",
											summary = "60 秒锁占用（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"请45秒后重试发送验证码\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（Redis 读写等意外异常未捕获；业务/通道异常已走 200+422）。"
								+ "本接口公开匿名，无 401/403 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@PostMapping(value = "/operator/app/sms/code", name = "App短信验证码")
	public ResponseEntity<ApiResult<Map<String, Object>>> getAppSmsCode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody Map<String, Object> body) {
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		String mobile = stringVal(input.get("mobile"));
		String type = stringVal(input.get("type"));
		operatorAppSmsCodeService.sendAppSmsCode(mobile, type);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static String stringVal(Object o) {
		if (o == null) {
			return null;
		}
		String s = o.toString().trim();
		return s.isEmpty() ? null : s;
	}
}
