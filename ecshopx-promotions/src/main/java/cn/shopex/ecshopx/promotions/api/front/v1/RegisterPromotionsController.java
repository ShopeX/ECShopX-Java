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

package cn.shopex.ecshopx.promotions.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.promotions.service.RegisterPromotionsConfigReadService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontMembercardPromotionSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontRegisterPromotionsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.register.RegisterPromotionsMembercardPromotionService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Collections;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-注册营销", description = "H5/wxapp 注册营销配置与付费会员卡赠送")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = true)
@FrontAuth
@RestController("promotionsFrontV1RegisterPromotions")
@RequestMapping("/api/v1/h5app/wxapp/promotion")
public class RegisterPromotionsController {

	private final RegisterPromotionsMembercardPromotionService registerPromotionsMembercardPromotionService;
	private final RegisterPromotionsConfigReadService registerPromotionsConfigReadService;
	private final LangueProperties langueProperties;

	public RegisterPromotionsController(
			RegisterPromotionsMembercardPromotionService registerPromotionsMembercardPromotionService,
			RegisterPromotionsConfigReadService registerPromotionsConfigReadService,
			LangueProperties langueProperties) {
		this.registerPromotionsMembercardPromotionService = registerPromotionsMembercardPromotionService;
		this.registerPromotionsConfigReadService = registerPromotionsConfigReadService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "注册引导营销",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth 覆盖类级 @FrontAuth**（security=[]；匿名可访问但须能解析 company_id）。"
							+ "公司解析链失败或 company 属性非正 → 真实 401 Dingo 401001（固定英文文案）。**不校验 claims.user_id**。无 body。"
							+ "**register_type 决定 data 形态**：缺省/空白 → general；"
							+ "**=all** → 公司无任何配置返回 **[]**，否则 {general,membercard}（**缺失侧用占位行补齐**，"
							+ "占位行 7 键、值多为空串、is_open=\"false\"、**无 register_jump_path**）；"
							+ "**其他值** → 按该类型取 id ASC LIMIT 1，查无 → **[]**，命中 → 8 键配置行。"
							+ "ad_title/ad_pic 按请求语言多语言覆盖（**distributor 类型不覆盖**；all 分支只覆盖真实 DB 行）。"
							+ "promotions_value / register_jump_path 由 DB JSON 解析（空/非法 → []）。"
							+ "副作用：无（只读 SELECT）。无业务 400/422 分支。",
			operationId = "h5app.wxapp.promotion.register",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "register_type", required = false,
						description = "注册类型（可选；缺省 general；**all 返回 general+membercard 双键对象**；其他值按该类型单行查询）",
						example = "general", schema = @Schema(type = "string", defaultValue = "general")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "匿名公司解析①：小程序授权方 appid（缺省读 header authorizer-appid）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数）", example = "38", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult；data 为 []（无配置）/ 8 键配置行 / {general,membercard}（register_type=all）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontRegisterPromotionsSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-single",
											summary = "缺省 general（单行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":5,\"company_id\":38,"
															+ "\"is_open\":\"true\",\"register_type\":\"general\",\"ad_title\":\"新人有礼\","
															+ "\"ad_pic\":\"https://cdn.example.com/ad.jpg\","
															+ "\"promotions_value\":{\"coupons\":[20]},\"register_jump_path\":[]}}"),
									@ExampleObject(
											name = "success-all",
											summary = "register_type=all（membercard 缺失 → 占位行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"general\":{\"id\":5,\"company_id\":38,\"is_open\":\"true\","
															+ "\"register_type\":\"general\",\"ad_title\":\"新人有礼\",\"ad_pic\":\"\","
															+ "\"promotions_value\":[],\"register_jump_path\":[]},"
															+ "\"membercard\":{\"ad_pic\":\"\",\"ad_title\":\"\",\"company_id\":\"\","
															+ "\"id\":\"\",\"is_open\":\"false\",\"promotions_value\":[],\"register_type\":\"\"}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无配置（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析全失败直写，或 company 属性缺失/非正 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontNoAuth
	@GetMapping(value = "/register", name = "注册引导营销", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getRegisterPromotionsConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "register_type", required = false) String registerType) {
		long companyId = parseCompanyIdFromRequest(request);
		String typeParam = registerType == null ? "" : registerType.trim();
		String effectiveRegisterType = StringUtils.hasText(typeParam) ? typeParam : "general";
		String requestLangTag = RequestLangTag.current(langueProperties);
		Object data =
				registerPromotionsConfigReadService.getRegisterPromotionsConfig(
						companyId, effectiveRegisterType, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "付费会员卡",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。**无入参**（无 query/body 业务键；手机号取自 claims）。"
							+ "**GET 但有写副作用**：读取 register_type=membercard 的注册营销配置（id ASC LIMIT 1，is_open 须字面 \"true\"），"
							+ "配置含 items/coupons 时**分别发放商品权益与优惠券**；membercard.vip_grade_id>0 时"
							+ "**INSERT vip_grade_order（order_status=DONE、source_type=receive、price=0）**、建立会员-等级关系、"
							+ "并写 Redis 集合 MemberCard:{companyId}:{vip_type}:{yyyyMMdd}。"
							+ "**内部任何异常都被 catch 降级**（只写 DEBUG 日志），因此**无业务 400/422 分支**。"
							+ "data 恒 1 键 status：**布尔 false**（未配置/未开启/配置无效/异常降级）或 **18 键会员卡订单对象**（领取成功）。",
			operationId = "h5app.wxapp.promotion.getMemberCard")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。恒成功：标准 ApiResult data={status}，status 为 false 或 18 键订单对象。无业务失败分支（内部异常降级为 false）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontMembercardPromotionSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-received",
											summary = "领取成功（custom 赠送 30 天）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{"
															+ "\"order_id\":\"2026120712345678\",\"vip_grade_id\":3,\"lv_type\":\"vip\","
															+ "\"mobile\":\"13800000000\",\"title\":\"黄金会员\",\"price\":0,"
															+ "\"card_type\":{\"day\":30,\"desc\":\"后台手动赠送30天\",\"name\":\"custom\",\"price\":0},"
															+ "\"discount\":10,\"distributor_id\":0,\"source_id\":\"\",\"source_type\":\"receive\","
															+ "\"monitor_id\":\"\",\"order_status\":\"DONE\",\"created\":1765123200,"
															+ "\"updated\":1765123200,\"fee_type\":null,\"fee_rate\":0,\"fee_symbol\":null}}}"),
									@ExampleObject(
											name = "success-not-configured",
											summary = "未配置/未开启/异常降级",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 属性缺失/非正、claims.user_id 缺失/非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；服务已把业务异常归一为 status=false。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/getMemberCard", name = "付费会员卡", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getMembercardPromotions(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parseAuthUserIdFromClaims(claims);
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		String mobile = parseMobileFromClaims(claims);
		Map<String, Object> body =
				registerPromotionsMembercardPromotionService.getMembercardPromotions(companyId, userId, mobile);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return companyId;
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	private static long parseAuthUserIdFromClaims(Map<String, Object> claims) {
		Object v = claims == null ? null : claims.get("user_id");
		if (v == null) {
			return 0L;
		}
		try {
			long parsed = (v instanceof Number n) ? n.longValue() : Long.parseLong(String.valueOf(v).trim());
			return parsed > 0L ? parsed : 0L;
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static String parseMobileFromClaims(Map<String, Object> claims) {
		Object v = claims == null ? null : claims.get("mobile");
		if (v == null) {
			return "";
		}
		return String.valueOf(v).trim();
	}
}
