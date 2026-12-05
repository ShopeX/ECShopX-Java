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

package cn.shopex.ecshopx.espier.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.service.front.FrontWxappNewLoginService;
import cn.shopex.ecshopx.members.service.h5.H5LoginRequestAssembler;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontNewLoginBodyDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontNewLoginSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontBizFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * H5 app login endpoints. When a request path creates a new member record, follow-on work is
 * coordinated from the member account layer after the surrounding transaction commits; this
 * controller forwards to application services and does not publish dispatch messages itself.
 */
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@Tag(name = "H5-登录", description = "C端新登录（espier login front）")
@RestController("espierFrontV1Login")
@RequestMapping("/api/v1/h5app")
public class LoginController {

	private final H5LoginRequestAssembler h5LoginRequestAssembler;

	private final FrontWxappNewLoginService frontWxappNewLoginService;

	public LoginController(
			H5LoginRequestAssembler h5LoginRequestAssembler,
			FrontWxappNewLoginService frontWxappNewLoginService) {
		this.h5LoginRequestAssembler = h5LoginRequestAssembler;
		this.frontWxappNewLoginService = frontWxappNewLoginService;
	}

	@Operation(
			summary = "C端新登录",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company_id 取拦截器匿名解析属性（不可由请求覆盖；缺失/≤0 → 真实 401 Dingo 401001）。"
					+ "@FlexibleBody Map + query/form 双通道（首值合并后 JSON body 优先；Origin 头存在时覆写 origin）。"
					+ "auth_type 五分支：local（username/password/vcode/check_type 缺省 password/auto_register）/ wx_offiaccount（全量透传）/ wxapp（appid/code/iv/encryptedData 必填 + 23 键白名单）/ aliapp（code + 21 键白名单）/ social_oauth（全量透传 + version_tag 缺省 touch）；其余 → 嵌入 422 缺少参数，登录失败！。"
					+ "**返回非标准 ApiResult：恒仅 {data:{token,pre_login_data,status,error_message}}，无 code/msg**。"
					+ "silent（纯数字解析缺省 0）：0 → 失败上抛（preLogin 文案：用户登录失败！/小程序授权错误，请联系供应商！/授权手机号失败/该手机号已注册为会员，请更换手机号！等 → 嵌入 422）；非 0 → status=0 + error_message（原文或 error!），HTTP 仍 200。"
					+ "pre_login_data：local {mobile}；wxapp {user_id,open_id,unionid}；其余 null。"
					+ "副作用：wxapp code2Session/解密手机号（微信第三方）、新会员注册/关联、导购绑定、粉丝同步、老会员补同步；成功签发 H5 JWT。",
			operationId = "h5app.wxapp.new.login",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "登录入参（@FlexibleBody；query/form 同名键等价，JSON 时 body 优先；auth_type 必填分支键集见 schema）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierFrontNewLoginBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-wxapp",
														summary = "小程序登录",
														value = "{\"auth_type\":\"wxapp\",\"appid\":\"wx1234567890abcdef\",\"code\":\"081abc\",\"iv\":\"abcIV\",\"encryptedData\":\"encData\",\"silent\":0}"),
												@ExampleObject(
														name = "body-local",
														summary = "手机号密码登录",
														value = "{\"auth_type\":\"local\",\"username\":\"13800000000\",\"password\":\"secret123\",\"check_type\":\"password\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：裸信封 {data:{token,pre_login_data,status:1,error_message:null}}。silent≠0 失败：status=0+error_message。silent=0 失败：嵌入 422 {data:{message,status_code}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierFrontNewLoginSuccessEnvelopeDoc.class,
													EspierFrontBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-wxapp",
											summary = "wxapp 登录成功",
											value = "{\"data\":{\"token\":\"eyJhbGciOiJIUzI1NiJ9.example.token\",\"pre_login_data\":{\"user_id\":101,\"open_id\":\"oABC\",\"unionid\":\"oABC\"},\"status\":1,\"error_message\":null}}"),
									@ExampleObject(
											name = "success-silent-fail",
											summary = "silent=1 凭证拒绝（status=0）",
											value = "{\"data\":{\"token\":null,\"pre_login_data\":{\"mobile\":\"13800000000\"},\"status\":0,\"error_message\":\"error!\"}}"),
									@ExampleObject(
											name = "fail-auth-type",
											summary = "auth_type 非法（silent=0，嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少参数，登录失败！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；携带禁用 JWT → 401002。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；silent=0 时非 ResourceException 异常（含 JWT 签发 IllegalStateException）走此形态。",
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
	@PostMapping(value = "/wxapp/new_login", name = "C端新登录")
	public ResponseEntity<Map<String, Object>> login(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = h5LoginRequestAssembler.merge(request, body);
		return ResponseEntity.ok(Map.of("data", frontWxappNewLoginService.login(request, merged)));
	}
}
