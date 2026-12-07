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
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.companys.language.CompanyLanguageResolver;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.common.web.locale.RequestMessageLocale;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSeckillCancelTicketSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSeckillItemTicketBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSeckillItemTicketParamFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSeckillItemTicketSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.wxapp.WxappSeckillActivityInfoService;
import cn.shopex.ecshopx.promotions.service.wxapp.WxappSeckillActivityListService;
import cn.shopex.ecshopx.promotions.service.wxapp.WxappSeckillItemTicketService;
import cn.shopex.ecshopx.promotions.service.wxapp.WxappSeckillStoreTicketService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-秒杀", description = "H5/wxapp 秒杀活动列表、详情、资格票据与取消")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("promotionsFrontV1SeckillActivity")
@RequestMapping("/api/v1/h5app/wxapp/promotion/seckillactivity")
public class SeckillActivityController {

	private final WxappSeckillItemTicketService wxappSeckillItemTicketService;
	private final WxappSeckillActivityInfoService wxappSeckillActivityInfoService;
	private final WxappSeckillActivityListService wxappSeckillActivityListService;
	private final WxappSeckillStoreTicketService wxappSeckillStoreTicketService;
	private final MessageSource messageSource;
	private final LangueProperties langueProperties;
	private final CompanyLanguageResolver companyLanguageResolver;

	public SeckillActivityController(
			WxappSeckillItemTicketService wxappSeckillItemTicketService,
			WxappSeckillActivityInfoService wxappSeckillActivityInfoService,
			WxappSeckillActivityListService wxappSeckillActivityListService,
			WxappSeckillStoreTicketService wxappSeckillStoreTicketService,
			MessageSource messageSource,
			LangueProperties langueProperties,
			CompanyLanguageResolver companyLanguageResolver) {
		this.wxappSeckillItemTicketService = wxappSeckillItemTicketService;
		this.wxappSeckillActivityInfoService = wxappSeckillActivityInfoService;
		this.wxappSeckillActivityListService = wxappSeckillActivityListService;
		this.wxappSeckillStoreTicketService = wxappSeckillStoreTicketService;
		this.messageSource = messageSource;
		this.langueProperties = langueProperties;
		this.companyLanguageResolver = companyLanguageResolver;
	}

	@Operation(
			summary = "秒杀资格",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。无 body。"
							+ "**seckill_id / item_id 必填语义**（缺失/非 long/<1 → 嵌入 **400**「秒杀活动 ID 必填」/「商品id参数缺失」）；"
							+ "num 缺省 1，非整数或 <1 → 嵌入 400「购买数量参数无效」。"
							+ "业务校验（嵌入 **422**）：活动或商品不存在 / 您不在该活动适用人群内 / 购买数量超过限购 / "
							+ "活动已关闭·未开始·已结束 / 每人限购{N}件 / 库存不足 / 已售罄。"
							+ "**data 恒 1 键 ticket**：普通秒杀为 **Hashids 字符串**（编码 num/seckillId/itemId/ts）；"
							+ "**seckill_type=limited_time_sale 时为布尔 true**。"
							+ "**副作用（GET 但有写）**：普通秒杀写 Redis 票据哈希、扣减库存哈希（为负则回滚并 422），"
							+ "并**派发延迟取消票据 Job**；已有旧票据先回补旧数量。",
			operationId = "h5app.wxapp.promotion.seckillactivity.geticket",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "seckill_id", required = true,
						description = "秒杀活动 ID（**必填语义**；正 long，否则嵌入 400「秒杀活动 ID 必填」）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "item_id", required = true,
						description = "商品 ID（**必填语义**；正 long，否则嵌入 400「商品id参数缺失」）",
						example = "1001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "num", required = false,
						description = "购买数量（可选；缺省 1；空白按 1；非整数或 <1 → 嵌入 400「购买数量参数无效」）",
						schema = @Schema(type = "string", defaultValue = "1"), example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={ticket}（Hashids 串或布尔 true）。"
								+ "失败同 200：{data:{message,status_code}} —— 400（秒杀活动 ID 必填 / 商品id参数缺失 / 购买数量参数无效）、"
								+ "422（活动或商品不存在 / 您不在该活动适用人群内 / 购买数量超过限购 / 活动已关闭 / 活动未开始 / 活动已结束 / "
								+ "每人限购{N}件 / 库存不足 / 已售罄）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontSeckillItemTicketSuccessEnvelopeDoc.class,
									PromotionsFrontSeckillItemTicketParamFailEnvelopeDoc.class,
									PromotionsFrontSeckillItemTicketBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-ticket",
											summary = "普通秒杀（Hashids 票据）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"ticket\":\"Ab3xY9kZ\"}}"),
									@ExampleObject(
											name = "success-limited-time-sale",
											summary = "限时特惠（布尔 true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"ticket\":true}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "seckill_id 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"秒杀活动 ID 必填\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-sold-out",
											summary = "已售罄（嵌入 422）",
											value = "{\"data\":{\"message\":\"已售罄\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-stock",
											summary = "库存不足（嵌入 422，回滚票据与库存）",
											value = "{\"data\":{\"message\":\"库存不足\",\"status_code\":422}}")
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/geticket", name = "秒杀资格", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getSeckillItemTicket(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "seckill_id", required = false) String seckillIdRaw,
			@RequestParam(value = "item_id", required = false) String itemIdRaw,
			@RequestParam(value = "num", required = false, defaultValue = "1") String numRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		Locale locale = RequestMessageLocale.messageLocale(
				langueProperties, request, null, companyLanguageResolver.getDefaultLanguage(companyId));
		long userId = parseAuthUserIdFromClaims(readH5AuthClaimsMap(request));
		if (userId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		long seckillId = parseRequiredPositiveLong(seckillIdRaw, "promotions.seckill.seckill_id_required", locale);
		long itemId = parseRequiredPositiveLong(itemIdRaw, "promotions.seckill.item_id_param_missing", locale);
		int num = parseTicketNum(numRaw, locale);
		Object ticket = wxappSeckillItemTicketService.getSeckillItemTicket(userId, companyId, seckillId, itemId, num, locale);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("ticket", ticket);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	private long parseRequiredPositiveLong(String raw, String messageKey, Locale locale) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			throw new BadRequestException(messageSource.getMessage(messageKey, null, locale));
		}
		try {
			long v = Long.parseLong(raw.trim());
			if (v < 1L) {
				throw new BadRequestException(messageSource.getMessage(messageKey, null, locale));
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException(messageSource.getMessage(messageKey, null, locale));
		}
	}

	private int parseTicketNum(String numRaw, Locale locale) {
		String t = numRaw == null ? "" : numRaw.trim();
		try {
			int n = Integer.parseInt(t.isEmpty() ? "1" : t);
			if (n < 1) {
				throw new BadRequestException(
						messageSource.getMessage("promotions.seckill.ticket_num_invalid", null, locale));
			}
			return n;
		} catch (NumberFormatException e) {
			throw new BadRequestException(messageSource.getMessage("promotions.seckill.ticket_num_invalid", null, locale));
		}
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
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

	@Operation(
			summary = "取消秒杀资格",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。无 body。"
							+ "**seckill_ticket 为 Hashids 串**（解码得 [buyNum, seckillId, itemId, ts]）；"
							+ "**解码不足 3 段、或 Redis 中该用户票据与入参不一致 → 不做任何改动但仍返回 status=true**。"
							+ "**副作用（条件写 Redis）**：匹配时删除 seckillTicketCompany{companyId}:actid{seckillId}:itemid{itemId} 的用户字段，"
							+ "并把 seckillActivityItemStore:{companyId}:{seckillId} 的 store_{itemId} **回补 buyNum**（为负则置 0）。无写库。"
							+ "data 恒 {status:true}（**不代表一定取消成功**）。无业务 400/422 分支。",
			operationId = "h5app.wxapp.promotion.seckillactivity.cancelTicket",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "seckill_ticket", required = false,
						description = "秒杀资格票据（Hashids 串；缺失/解码不足 3 段/与 Redis 记录不一致 → 静默忽略，仍返回 true）",
						example = "Ab3xY9kZ", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。恒成功：标准 ApiResult data={status:true}。无业务失败分支（票据无效静默忽略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontSeckillCancelTicketSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DeleteMapping(value = "/cancelTicket", name = "取消秒杀资格")
	public ResponseEntity<ApiResult<Map<String, Object>>> cancelSeckillTicket(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "seckill_ticket", required = false) String seckillTicket) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseAuthUserIdFromClaims(readH5AuthClaimsMap(request));
		if (userId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		wxappSeckillStoreTicketService.cancelSeckillTicket(seckillTicket, userId, companyId);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@FrontNoAuth
	@GetMapping(value = "/getlist", name = "秒杀列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getSeckillList(
			HttpServletRequest request,
			@RequestParam(value = "status", required = false) String status,
			@RequestParam(value = "item_type", required = false, defaultValue = "normal") String itemTypeRaw,
			@RequestParam(value = "seckill_type", required = false, defaultValue = "normal") String seckillTypeRaw,
			@RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@RequestParam(value = "pageSize", required = false, defaultValue = "20") String pageSizeRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseAuthUserIdFromClaims(readH5AuthClaimsMap(request));
		int page = 1;
		if (pageRaw != null) {
			String trimmedPage = pageRaw.trim();
			if (!trimmedPage.isEmpty()) {
				try {
					int parsedPage = Integer.parseInt(trimmedPage);
					if (parsedPage >= 1) {
						page = parsedPage;
					}
				} catch (NumberFormatException ignored) {
				}
			}
		}
		int pageSize = 20;
		if (pageSizeRaw != null) {
			String trimmedSize = pageSizeRaw.trim();
			if (!trimmedSize.isEmpty()) {
				try {
					int parsedSize = Integer.parseInt(trimmedSize);
					if (parsedSize >= 1) {
						pageSize = parsedSize;
					}
				} catch (NumberFormatException ignored) {
				}
			}
		}
		String acceptLang = RequestLangTag.current(langueProperties);
		String langTag = resolveLangTag(request, Map.of());
		Map<String, Object> data =
				wxappSeckillActivityListService.getSeckillList(
						companyId, userId, status, itemTypeRaw, seckillTypeRaw, page, pageSize, acceptLang, langTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@FrontNoAuth
	@GetMapping(value = "/getinfo", name = "秒杀详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getSeckillInfo(
			HttpServletRequest request,
			@RequestParam(value = "seckill_id", required = false) String seckillIdRaw,
			@RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@RequestParam(value = "pageSize", required = false, defaultValue = "20") String pageSizeRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseAuthUserIdFromClaims(readH5AuthClaimsMap(request));
		int page = 1;
		if (pageRaw != null) {
			String trimmedPage = pageRaw.trim();
			if (!trimmedPage.isEmpty()) {
				try {
					int parsedPage = Integer.parseInt(trimmedPage);
					if (parsedPage >= 1) {
						page = parsedPage;
					}
				} catch (NumberFormatException ignored) {
				}
			}
		}
		int pageSize = 20;
		if (pageSizeRaw != null) {
			String trimmedSize = pageSizeRaw.trim();
			if (!trimmedSize.isEmpty()) {
				try {
					int parsedSize = Integer.parseInt(trimmedSize);
					if (parsedSize >= 1) {
						pageSize = parsedSize;
					}
				} catch (NumberFormatException ignored) {
				}
			}
		}
		String acceptLang = RequestLangTag.current(langueProperties);
		String langTag = resolveLangTag(request, Map.of());
		Map<String, Object> data =
				wxappSeckillActivityInfoService.getSeckillInfo(
						companyId, userId, seckillIdRaw, page, pageSize, acceptLang, langTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private String resolveLangTag(HttpServletRequest request, Map<String, Object> merged) {
		String countryCodeTrimmed = Objects.toString(merged.get("country_code"), "").trim();
		String resolved = RequestLangTag.current(langueProperties);
		return StringUtils.hasText(countryCodeTrimmed) ? countryCodeTrimmed : resolved;
	}
}
