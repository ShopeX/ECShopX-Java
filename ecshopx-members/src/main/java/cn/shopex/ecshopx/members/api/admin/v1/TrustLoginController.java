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
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersTrustLoginListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersTrustLoginListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersTrustLoginSettingActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersTrustLoginSettingBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersTrustLoginSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.service.admin.AdminTrustLoginListService;
import cn.shopex.ecshopx.members.service.trustlogin.TrustLoginConfigSupport;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-信任登录", description = "信任登录配置列表/保存（members trust login）")
@RestController("membersAdminV1TrustLogin")
@RequestMapping("/api/v1/members/trustlogin")
public class TrustLoginController {

	private final AdminTrustLoginListService adminTrustLoginListService;

	public TrustLoginController(AdminTrustLoginListService adminTrustLoginListService) {
		this.adminTrustLoginListService = adminTrustLoginListService;
	}

	@Operation(
			summary = "信任登录列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + **仅 Operator JWT**（OPERATOR_JWT_USER_DATA 属性缺失/非 Map，或 company_id null/非数字/≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "POST 但**不读 body/query**（无请求参数）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 standard/touch（行数组，行恒 6 键 "
							+ "type/app_id/secret/name/status/extra_config）；默认 standard=[weixin]、touch=[weixin,apple,google,facebook,line]；"
							+ "缺 type 行自动补默认、extra_config 缺省 \"\"；admin 脱敏：extra_config.private_key → \"***\"，secret 保留原值。"
							+ "序列化失败 → 422「信任登录配置初始化失败」；Redis 读写失败容忍（回落默认）。"
							+ "副作用：**读触发写**——Redis trustlogin_config_{companyId} 空 → 写默认模板；非空 → merge 后写回。"
							+ "@Activated(member.trustlogin.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.trustlogin.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 standard/touch（行 6 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（信任登录配置初始化失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersTrustLoginListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersTrustLoginListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（默认模板节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"standard\":[{\"type\":\"weixin\",\"app_id\":\"\","
															+ "\"secret\":\"\",\"name\":\"微信\",\"status\":\"false\",\"extra_config\":\"\"}],"
															+ "\"touch\":[{\"type\":\"weixin\",\"app_id\":\"\",\"secret\":\"\",\"name\":\"微信\","
															+ "\"status\":\"false\",\"extra_config\":\"\"},{\"type\":\"apple\",\"app_id\":\"\","
															+ "\"secret\":\"\",\"name\":\"Apple\",\"status\":\"false\",\"extra_config\":\"\"}]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.trustlogin.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id null/非数字/≤0 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.trustlogin.list")
	@PostMapping(value = "/list", name = "信任登录列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getTrustLoginList(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requireOperatorCompanyId(request);
		Map<String, Object> data = adminTrustLoginListService.getTrustLoginList(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "保存信任登录状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + **仅 Operator JWT**（OPERATOR_JWT_USER_DATA 属性缺失/非 Map，或 company_id null/非数字/≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "**PUT/POST 共享同一方法**（@RequestMapping method={PUT,POST}）。"
							+ "6 个可选 query 参数（type/name/app_id/secret/loginversion/status）+ @FlexibleBody body 覆盖同名 query；"
							+ "appId→app_id、loginVersion→loginversion 别名仅 snake 键缺省时生效；extra_config 仅 body 可读。"
							+ "status 归一：Boolean true/数字 1/\"true\"/\"1\" → true，其余 false。"
							+ "loginversion（standard/touch）选版本段、type 选行；**缺失/非法/行查无 → data=false（仍 200 成功信封）**。"
							+ "extra_config：JSON 对象/字符串 merge（incoming 非法保留既有；private_key/team_id/key_id 值 \"***\" 保留既有）；"
							+ "apple 行校验失败 → 422（Apple extra_config 格式错误 / Apple 保存失败：请填写完整 private_key（.p8 PEM）/"
							+ " Apple 保存失败：extra_config 需包含 team_id 与 key_id）；序列化失败 → 422「信任登录配置初始化失败」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为布尔（true=已保存）。"
							+ "副作用：Redis loadMergeAndPersist + 配置写回。"
							+ "@Activated(member.trustlogin.setting) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.trustlogin.setting",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存信任登录状态请求体（9 键均可选；覆盖同名 query；loginversion+type 有效才保存）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersTrustLoginSettingBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"loginversion\":\"standard\",\"type\":\"weixin\",\"app_id\":\"wx1234567890\","
																			+ "\"secret\":\"\",\"name\":\"微信\",\"status\":true,\"extra_config\":\"\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 布尔（true=已保存；false=loginversion/type 缺失或行查无）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（Apple extra_config 格式错误 /"
								+ " Apple 保存失败：请填写完整 private_key（.p8 PEM）/ Apple 保存失败：extra_config 需包含 team_id 与 key_id /"
								+ " 信任登录配置初始化失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersTrustLoginSettingSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersTrustLoginSettingActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":true}"),
									@ExampleObject(
											name = "success-false",
											summary = "loginversion/type 缺失或行查无（data=false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":false}"),
									@ExampleObject(
											name = "fail-apple",
											summary = "Apple extra_config 校验失败（嵌入 422）",
											value =
													"{\"data\":{\"message\":\"Apple 保存失败：extra_config 需包含 team_id 与 key_id\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.trustlogin.setting】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id null/非数字/≤0 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.trustlogin.setting")
	@RequestMapping(
			value = "/setting",
			method = {RequestMethod.PUT, RequestMethod.POST},
			name = "保存信任登录状态",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Boolean>> saveStatusSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "登录渠道类型（行选择；缺失/查无 → data=false）", example = "weixin",
					schema = @Schema(type = "string"))
					@RequestParam(name = "type", required = false) String type,
			@Parameter(description = "渠道显示名", example = "微信", schema = @Schema(type = "string"))
					@RequestParam(name = "name", required = false) String name,
			@Parameter(description = "应用 app_id（body appId 别名仅本键缺省时生效）", example = "wx1234567890",
					schema = @Schema(type = "string"))
					@RequestParam(name = "app_id", required = false) String appId,
			@Parameter(description = "应用 secret", example = "", schema = @Schema(type = "string"))
					@RequestParam(name = "secret", required = false) String secret,
			@Parameter(description = "版本段（standard/touch；缺失/非法 → data=false；body loginVersion 别名仅本键缺省时生效）",
					example = "standard", schema = @Schema(type = "string"))
					@RequestParam(name = "loginversion", required = false) String loginVersion,
			@Parameter(description = "启用状态（true/1/\"true\"/\"1\" → true，其余 false）", example = "true",
					schema = @Schema(type = "string"))
					@RequestParam(name = "status", required = false) String statusQuery,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> trustLoginPutBody) {
		long companyId = requireOperatorCompanyId(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		if (type != null) {
			merged.put("type", type);
		}
		if (name != null) {
			merged.put("name", name);
		}
		if (appId != null) {
			merged.put("app_id", appId);
		}
		if (secret != null) {
			merged.put("secret", secret);
		}
		if (loginVersion != null) {
			merged.put("loginversion", loginVersion);
		}
		if (statusQuery != null) {
			merged.put("status", statusQuery);
		}
		if (trustLoginPutBody != null) {
			for (Map.Entry<String, Object> e : trustLoginPutBody.entrySet()) {
				merged.put(e.getKey(), e.getValue());
			}
		}
		if (!merged.containsKey("app_id")
				&& trustLoginPutBody != null
				&& trustLoginPutBody.containsKey("appId")) {
			merged.put("app_id", trustLoginPutBody.get("appId"));
		}
		if (!merged.containsKey("loginversion")
				&& trustLoginPutBody != null
				&& trustLoginPutBody.containsKey("loginVersion")) {
			merged.put("loginversion", trustLoginPutBody.get("loginVersion"));
		}
		Object rawStatus = merged.get("status");
		boolean statusNormalized = TrustLoginConfigSupport.normalizeStatus(rawStatus);
		merged.put("status", statusNormalized);
		boolean ok = adminTrustLoginListService.saveStatusSetting(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(ok));
	}

	private static long requireOperatorCompanyId(HttpServletRequest request) {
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
		return companyId;
	}
}
