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

package cn.shopex.ecshopx.espier.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminLog;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOperatorGetLevelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOperatorLoginBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOperatorLoginSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOperatorLoginValidationFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.dto.OperatorLoginRequest;
import cn.shopex.ecshopx.espier.service.OperatorLoginFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理端-登录认证", description = "运营端登录与登录验证等级（operator auth）")
@RestController("espierAdminV1Auth")
@RequestMapping("/api/v1/operator")
public class AuthController {

	private final OperatorLoginFacade operatorLoginFacade;

	public AuthController(OperatorLoginFacade operatorLoginFacade) {
		this.operatorLoginFacade = operatorLoginFacade;
	}

	@Operation(
			summary = "登录",
			description =
					"**鉴权面：公开/匿名**（登录入口）：无 @AdminAuth/@Activated，OperatorJwtAuthenticationFilter 与 AdminAuth exclude 均豁免本路径，无需 Authorization。"
							+ "security 置空覆盖 admin 分组默认 AdminBearer（仅文档，不改运行期鉴权）。"
							+ "请求体 @FlexibleBody @Valid OperatorLoginRequest（操作级 requestBody 声明，参数 hidden）：application/json 或 form/query 双通道"
							+ "（logintype JSON 别名 login_type/logintype；未知 JSON 键忽略）；username/password @NotBlank；体缺失 → 422「请求体不能为空」。"
							+ "logintype 缺省 localadmin（15 分支：localadmin/dealer/staff/distributor/supplier/oauthadmin/shuyunadmin/oauthworkwechat/"
							+ "workwechatbind/oauthwechat/wechatbinddistributor*/merchant/admin，未知值按 localadmin）；oauthadmin 无 code 时用 username 作 Prism code。"
							+ "ADMIN_LOGIN_CHECK_LEVEL=img_code 时须 token/yzm（「请输入token」/「请输入vcode」/「图形验证码错误」）。"
							+ "**失败形态**：@Valid 失败 → **真实 HTTP 422** 标准 ApiResult {code:422,msg:\"字段: 消息; ...\"}；"
							+ "其余业务失败 HTTP 仍 200（Dingo {data:{message,status_code}}）：422（请求体不能为空 / 请输入token / 请输入vcode / 图形验证码错误 /"
							+ " 登录账号异常 / 请使用授权的账号登录）、403（账号不存在 / 账号密码错误，请重新登录【localadmin 嵌入 403】/ 失败次数过多，请30分钟后重试【>5 次/30 分钟】/ "
							+ "merchant 等分支 UnauthorizedException 因 unauthorizedHttpOk=true 亦转嵌入 403，**无 401001 包装形态**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 token（运营端 JWT）。"
							+ "副作用：Redis 失败计数（INCR/EXPIRE/成功 DEL）+ select_distributor 键写入 + JWT 签发 + @AdminLog 日志；"
							+ "oauth/shuyun/wechat 分支含第三方调用；按 logintype 读操作员/员工/商户表。",
			operationId = "espier.operator.login",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "登录入参（@FlexibleBody DTO；username/password 必填；logintype 缺省 localadmin；img_code 等级须 token/yzm；form/query 亦可）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierOperatorLoginBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "localadmin",
														summary = "本地管理员登录",
														value = "{\"username\":\"admin\",\"password\":\"******\",\"logintype\":\"localadmin\"}"),
												@ExampleObject(
														name = "img-code",
														summary = "img_code 等级（带图形验证码）",
														value =
																"{\"username\":\"admin\",\"password\":\"******\",\"logintype\":\"localadmin\","
																		+ "\"token\":\"vcode-token\",\"yzm\":\"1234\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 token（JWT）。"
								+ "业务失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请求体不能为空 / 请输入token / 请输入vcode /"
								+ " 图形验证码错误 / 登录账号异常 / 请使用授权的账号登录）、403（账号不存在 / 账号密码错误，请重新登录 / 失败次数过多，请30分钟后重试 /"
								+ " UnauthorizedException 经 unauthorizedHttpOk 转嵌入 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierOperatorLoginSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "登录成功（data.token 为 JWT）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"token\":\"eyJhbGciOiJIUzUxMiJ9...\"}}"),
									@ExampleObject(
											name = "fail-credentials",
											summary = "账号不存在/密码错误（localadmin 嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"账号密码错误，请重新登录\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-rate-limit",
											summary = "失败次数过多（>5 次/30 分钟，嵌入 403）",
											value = "{\"data\":{\"message\":\"失败次数过多，请30分钟后重试\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-img-code",
											summary = "图形验证码错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"图形验证码错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-body",
											summary = "请求体缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请求体不能为空\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（@Valid 校验失败，MethodArgumentNotValidException → handleValidation）：标准 ApiResult（无 data），"
								+ "msg 为「字段: 校验消息」以 \"; \" 连接（文案随校验 locale）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierOperatorLoginValidationFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "validation",
												value = "{\"code\":422,\"msg\":\"username: 不能为空; password: 不能为空\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；其它未捕获运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@AdminLog
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			unauthorizedHttpOk = true,
			notFound = true)
	@PostMapping(value = "/login", name = "登录")
	public ResponseEntity<ApiResult<Map<String, String>>> login(
			@Parameter(hidden = true) @FlexibleBody @Valid OperatorLoginRequest body) {
		String jwt = operatorLoginFacade.login(body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("token", jwt)));
	}

	@Operation(
			summary = "获取登录验证等级",
			description =
					"**鉴权面：公开/匿名**（登录前调用）：方法/类均无 @AdminAuth（AdminAuthInterceptor 无注解即放行），"
							+ "OperatorJwtAuthenticationFilter.shouldNotFilter 显式豁免 POST /api/v1/operator/getLevel，无需 Authorization；无 @Activated 菜单校验。"
							+ "security 置空覆盖 admin 分组默认 AdminBearer（仅文档，不改运行期鉴权）。"
							+ "无请求字段。副作用：无（仅读配置 ADMIN_LOGIN_CHECK_LEVEL）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 level（string）："
							+ "配置 ADMIN_LOGIN_CHECK_LEVEL 值（缺省空串）；\"img_code\" → 登录须图形验证码（前端各登录页据此拉取验证码）；空串/其它值 → 不要求。"
							+ "本路径不抛业务异常；未捕获异常 → 真实 500 标准 ApiResult。",
			operationId = "espier.operator.getLevel")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 level"
								+ "（\"img_code\" 登录须图形验证码；空串/其它值不要求）。本端点匿名，无鉴权失败形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierOperatorGetLevelSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-img-code",
											summary = "配置为图形验证码等级",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"level\":\"img_code\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未配置（缺省空串，不要求验证码）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"level\":\"\"}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；其它未捕获运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@AdminLog
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@PostMapping(value = "/getLevel", name = "获取登录验证等级")
	public ResponseEntity<ApiResult<Map<String, String>>> getLevel() {
		return ResponseEntity.ok(ApiResult.ok(Map.of("level", operatorLoginFacade.getLoginCheckLevel())));
	}
}
