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

package cn.shopex.ecshopx.members.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontTrustLoginListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontTrustLoginParamsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontTrustLoginParamsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.front.v1.doc.MembersFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.members.service.admin.AdminTrustLoginListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.members.service.front.TrustLoginParamsService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = true)
@FrontNoAuth
@Tag(name = "H5-第三方登录", description = "信任登录列表/参数（members front trustlogin）")
@RestController("membersFrontV1TrustLogin")
@RequestMapping("/api/v1/h5app/wxapp")
public class TrustLoginController {

	private final AdminTrustLoginListService adminTrustLoginListService;
	private final TrustLoginParamsService trustLoginParamsService;

	public TrustLoginController(
			AdminTrustLoginListService adminTrustLoginListService,
			TrustLoginParamsService trustLoginParamsService) {
		this.adminTrustLoginListService = adminTrustLoginListService;
		this.trustLoginParamsService = trustLoginParamsService;
	}

	@Operation(
			summary = "信任登录参数",
			description =
					"鉴权面公开：**类级 @FrontNoAuth**（security=[]；拦截器租户解析失败 → 真实 401 Dingo 401001）。"
							+ "company_id 解析：属性 → claims → query company_id 回退（全缺 → 401 固定文案）。"
							+ "Origin 头作 h5_host（resolveH5Host 恒返回 common.h5_base_url 配置值，Origin 仅比较不生效）。"
							+ "**data 四形态（version_tag × trustlogin_tag）**：standard+weixin → {config_info:脱敏 5 键行或 [], redirect_url:微信扫码授权 URL}；"
							+ "touch+weixin → {oauth_url:公众号 snsapi_userinfo URL，拼链不足 → \"\"}（授权方/直连配置均缺 → 422 公众号信息有误！）；"
							+ "touch+apple/google/facebook/line → {oauth_url:第三方授权 URL}（未开启 → 422 该登录方式未开启；h5 配置空 → 422 缺少 H5 域名配置；apple 携 form_post+state 并写 Redis state→host 绑定）；"
							+ "其他组合 → []；未知 version_tag → {}。"
							+ "副作用：配置 merge 回写 Redis；apple state 绑定写 Redis；无第三方网络调用（仅拼 URL）。",
			operationId = "h5app.wxapp.trustlogin.params",
			parameters = {
				@Parameter(name = "trustlogin_tag", in = ParameterIn.QUERY, required = false,
						description = "登录渠道（缺省 weixin；touch 下支持 apple/google/facebook/line）",
						schema = @Schema(type = "string", defaultValue = "weixin"), example = "weixin"),
				@Parameter(name = "version_tag", in = ParameterIn.QUERY, required = false,
						description = "版本（缺省 standard；枚举 standard/touch；未知 → data={}）",
						schema = @Schema(type = "string", defaultValue = "standard"), example = "standard"),
				@Parameter(name = "redirect_url", in = ParameterIn.QUERY, required = false,
						description = "登录完成回跳地址（standard 拼入扫码 redirect_uri；touch weixin 拼 ?redi_url=）",
						schema = @Schema(type = "string"), example = "https://h5.example.com/pages/index"),
				@Parameter(name = "company_id", in = ParameterIn.QUERY, required = false,
						description = "公司 ID 回退（属性/claims 优先）",
						schema = @Schema(type = "string"), example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 多形态：standard+weixin {config_info,redirect_url}；touch {oauth_url}；其他组合 []；未知版本 {}；"
								+ "业务失败 → {data:{message,status_code:422}}（该登录方式未开启/缺少 H5 域名配置/公众号信息有误！/信任登录配置初始化失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersFrontTrustLoginParamsSuccessEnvelopeDoc.class,
													MembersFrontTrustLoginParamsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-standard-weixin",
											summary = "standard+weixin（扫码）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"config_info\":{\"type\":\"weixin\",\"app_id\":\"wx123\",\"name\":\"微信\",\"status\":\"false\",\"extra_config\":\"\"},"
													+ "\"redirect_url\":\"https://open.weixin.qq.com/connect/qrconnect?appid=wx123&redirect_uri=https%3A%2F%2Fh5.example.com\"}}"),
									@ExampleObject(
											name = "success-touch-apple",
											summary = "touch+apple（第三方授权）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"oauth_url\":\"https://appleid.apple.com/auth/authorize?client_id=com.example.app&response_type=code&response_mode=form_post\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "其他组合（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "渠道未开启（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"该登录方式未开启\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：拦截器租户解析失败直写，或 company_id 三级回退全缺（固定 Unable to authenticate user. / 401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@SecurityRequirements
	@GetMapping(value = "/trustlogin/params", name = "信任登录参数", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getTrustLoginParams(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "trustlogin_tag", required = false, defaultValue = "weixin") String trustloginTag,
			@Parameter(hidden = true) @RequestParam(name = "version_tag", required = false, defaultValue = "standard") String versionTag,
			@Parameter(hidden = true) @RequestParam(name = "redirect_url", required = false, defaultValue = "") String redirectUrl) {
		long companyId = requireCompanyId(request);
		String origin = request.getHeader("Origin");
		String h5Host = (origin != null && !origin.isBlank()) ? origin : "";
		Object data = trustLoginParamsService.getTrustLoginParams(companyId, trustloginTag, versionTag, h5Host, redirectUrl);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "信任登录列表C端",
			description =
					"鉴权面公开：**类级 @FrontNoAuth**（security=[]；拦截器租户解析失败 → 真实 401 Dingo 401001）。"
							+ "company_id 解析：属性 → claims → query company_id 回退（均正 Long；全缺 → 401 固定文案）。"
							+ "query version_tag 缺省 standard（枚举 standard/touch；未知 → data=[]）。"
							+ "Redis trustlogin_config_{companyId} merge 默认 → **front 脱敏**（行移除 secret；extra_config 移除 private_key/team_id/key_id）→ 取版本切片。"
							+ "**data 直接为行数组（恒 5 键 type/app_id/name/status/extra_config，无 secret）**；"
							+ "默认模板 standard=[weixin]、touch=[weixin,apple,google,facebook,line]。"
							+ "副作用：配置 merge 回写 Redis（空/解析失败物化默认）；序列化失败 → 嵌入 422 信任登录配置初始化失败。",
			operationId = "h5app.wxapp.trustlogin.list",
			parameters = {
				@Parameter(name = "version_tag", in = ParameterIn.QUERY, required = false,
						description = "版本切片（缺省 standard；枚举 standard/touch；未知 → []）",
						schema = @Schema(type = "string", defaultValue = "standard"), example = "standard"),
				@Parameter(name = "company_id", in = ParameterIn.QUERY, required = false,
						description = "公司 ID 回退（属性/claims 优先；均缺时读本参数）",
						schema = @Schema(type = "string"), example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult **data=行数组**（5 键，无 secret；未知版本 []）；"
								+ "配置序列化失败 → {data:{message:信任登录配置初始化失败,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontTrustLoginListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-standard",
											summary = "standard 切片（默认 weixin）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"type\":\"weixin\",\"app_id\":\"\",\"name\":\"微信\",\"status\":\"false\",\"extra_config\":\"\"}]}"),
									@ExampleObject(
											name = "success-unknown-version",
											summary = "未知版本（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：拦截器租户解析失败直写，或 company_id 三级回退全缺（固定 Unable to authenticate user. / 401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@SecurityRequirements
	@GetMapping(value = "/trustlogin/list", name = "信任登录列表C端", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getTrustLoginList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "version_tag", required = false, defaultValue = "standard") String versionTag) {
		long companyId = requireCompanyId(request);
		List<Map<String, Object>> list = adminTrustLoginListService.getTrustLoginListForFront(companyId, versionTag);
		return ResponseEntity.ok(ApiResult.ok(list));
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	private static long requireCompanyId(HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long fromAttr = parsePositiveLongOrZero(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		if (fromAttr > 0L) {
			return fromAttr;
		}
		long fromClaims = parsePositiveLongOrZero(claims != null ? claims.get("company_id") : null);
		if (fromClaims > 0L) {
			return fromClaims;
		}
		long fromQuery = parsePositiveLongOrZero(FlexibleHttpServletParameterMap.toObjectMap(request).get("company_id"));
		if (fromQuery > 0L) {
			return fromQuery;
		}
		throw new UnauthorizedException("无权访问该API,非法访问！");
	}

	private static long parsePositiveLongOrZero(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		if (v instanceof String s && StringUtils.hasText(s)) {
			try {
				return Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		try {
			return Long.parseLong(String.valueOf(v).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
