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
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSeckillInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSeckillInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSeckillItemTicketBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSeckillItemTicketParamFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSeckillItemTicketSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSeckillListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSeckillListSuccessEnvelopeDoc;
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
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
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

	@Operation(
			summary = "秒杀列表",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth 覆盖类级 @FrontAuth（security=[]）。"
							+ "携带合法 Bearer JWT 时按 claims 解析公司与 user_id；否则走匿名公司解析"
							+ "（appid 或 header authorizer-appid → 固定系统公司配置 → query company_id → Origin 域名），"
							+ "全失败 → 真实 401 Dingo 401001（固定英文文案）；company 请求属性非正同样 401。"
							+ "**匿名 user_id=0**，限时特惠且 member_tag_ids 非空的活动会被人群过滤剔除。无 body。"
							+ "**本端点不做参数校验**：status 只识别 notice / valid，其余值（含缺省）走默认时间窗；"
							+ "item_type / seckill_type 空白 → normal，其他值原样作等值条件（无匹配 → list=[]）；"
							+ "page/pageSize 非整数或 <1 **静默保留默认 1/20**，不报错。"
							+ "时间窗：notice → release≤now<start；valid → start≤now<end；默认 → release≤now 且 end>now；"
							+ "三者均限定 disabled=false，按 activity_start_time **ASC** 分页。"
							+ "**人群过滤在分页之后**：total_count 是过滤前的库内总数，list 可能短于 pageSize 甚至为空。"
							+ "data 恒 3 键 {total_count,list,cur}；行 = 26 基础键 + status（+条件 last_seconds）+ 5 个 *_date，"
							+ "共 32/33 键，**行内无 total_count**；"
							+ "**distributor_id → 字符串数组、otherext → JSON 对象、is_activity_rebate/is_free_shipping → 字符串 \"true\"/\"false\"**；"
							+ "activity_name/ad_pic/description 按请求语言批量覆盖。"
							+ "行内 items 为该活动**全部**关联商品（**不过滤 is_show、不分页**，sort DESC → item_id DESC → activity_start_time DESC），"
							+ "每行 = 关联配置 21 键**再叠加** C 端商品列表行（同名以列表行为准，**activity_price 被覆盖为 null**）；"
							+ "富化按本页去重 item_id 一次取回，内部固定第 1 页、**上限 50**，超出部分只保留关联侧字段。"
							+ "副作用：只读 SELECT；**默认币种缺失时会 INSERT 一条 CNY 默认币种**，"
							+ "初始化后仍查不到 → 嵌入 422「默认货币初始化失败」。",
			operationId = "h5app.wxapp.promotion.seckillactivity.getlist",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "status", required = false,
						description = "时间窗筛选（**只识别 notice / valid**；其余值或缺省 → release≤now 且 end>now）",
						example = "valid", schema = @Schema(type = "string", allowableValues = {"notice", "valid"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "item_type", required = false,
						description = "活动商品类型等值条件（空白 → normal；其他值原样匹配，无枚举校验）",
						example = "normal", schema = @Schema(type = "string", defaultValue = "normal")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "seckill_type", required = false,
						description = "秒杀类型等值条件（空白 → normal；limited_time_sale 时叠加人群过滤）",
						example = "normal", schema = @Schema(type = "string", defaultValue = "normal")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "活动页码（缺省 1；非整数或 <1 **静默按 1**）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "活动每页条数（缺省 20；非整数或 <1 **静默按 20**；无上限校验，但商品富化内部上限 50）",
						example = "20", schema = @Schema(type = "string", defaultValue = "20")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序/生活号 appid（**仅匿名分支**参与公司解析；wx 前缀走微信授权方表，否则走支付宝小程序表；解析不到 → 401）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数；排在固定系统公司配置之后、Origin 域名之前）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "open_id", required = false,
						description = "匿名 claims 的 open_id/openid（**本端点不读取**，仅写入匿名 claims）",
						example = "oX1234567890", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "union_id", required = false,
						description = "匿名 claims 的 unionid（**本端点不读取**，仅写入匿名 claims）",
						example = "uX1234567890", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "appid 的 header 等价来源（query appid 优先；仅匿名分支）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Accept-Language", required = false,
						description = "请求语言（经支持语言归一后决定活动多语言表分片与商品多语言覆盖；缺省取配置默认语言）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 恒 {total_count,list,cur}（list 元素 32/33 键，含 items）。"
								+ "失败同 200：{data:{message,status_code:422}}（默认货币初始化失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontSeckillListSuccessEnvelopeDoc.class,
									PromotionsFrontSeckillListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"seckill_id\":12,\"company_id\":38,\"activity_name\":\"双十二秒杀\","
															+ "\"activity_start_time\":1764806400,\"activity_end_time\":1764892800,"
															+ "\"activity_release_time\":1764720000,\"distributor_id\":[\"1\",\"2\"],"
															+ "\"seckill_type\":\"normal\",\"member_tag_ids\":[],\"member_tag_mode\":null,"
															+ "\"limit_total_money\":0,\"limit_money\":0,\"validity_period\":0,"
															+ "\"ad_pic\":\"https://cdn.example.com/ad.jpg\",\"description\":\"限时秒杀\","
															+ "\"is_activity_rebate\":\"false\",\"is_free_shipping\":\"true\","
															+ "\"item_type\":\"normal\",\"use_bound\":1,\"otherext\":null,"
															+ "\"source_type\":\"admin\",\"source_id\":0,\"created\":1764720000,"
															+ "\"updated\":1764720000,\"disabled\":false,\"items\":[{"
															+ "\"id\":801,\"seckill_id\":12,\"seckill_type\":\"normal\",\"is_show\":true,"
															+ "\"item_spec_desc\":\"红色 M\",\"activity_start_time\":1764806400,"
															+ "\"activity_end_time\":1764892800,\"activity_release_time\":1764720000,"
															+ "\"item_title\":\"秒杀商品\",\"item_pic\":\"https://cdn.example.com/i.jpg\","
															+ "\"activity_store\":100,\"limit_num\":1,\"sales_store\":0,\"disabled\":false,"
															+ "\"item_id\":1001,\"goods_id\":2001,\"item_name\":\"示例商品\",\"price\":9900,"
															+ "\"store\":100,\"logistics_store\":0,\"nospec\":true,\"item_category\":\"1\","
															+ "\"item_main_cat_id\":1,\"item_cat_id\":[],\"item_type\":\"normal\","
															+ "\"consume_type\":\"every\",\"pics\":[\"https://cdn.example.com/1.jpg\"],"
															+ "\"other_product_materials\":[],\"type_labels\":[],\"brand_logo\":\"\","
															+ "\"goods_brand\":\"\",\"promotion_activity\":[],\"activity_price\":null,"
															+ "\"tagList\":[],\"operator_name\":\"\",\"distributor_name\":[],"
															+ "\"item_holder\":\"self\",\"supplier_name\":\"\",\"gross_profit_rate\":\"50.00%\","
															+ "\"commission_ratio\":0,\"itemMainCatName\":\"\",\"itemCatName\":[],"
															+ "\"supplier_id\":0,\"distributor_id\":0,\"brand_id\":1,"
															+ "\"approve_status\":\"onsale\",\"audit_status\":\"approved\",\"audit_reason\":null,"
															+ "\"item_bn\":\"BN1001\",\"barcode\":\"\",\"brief\":\"\",\"is_default\":true,"
															+ "\"default_item_id\":1001,\"supplier_item_id\":0,\"market_price\":19900,"
															+ "\"cost_price\":4950,\"goods_bn\":\"\",\"templates_id\":1,\"sort\":0,"
															+ "\"weight\":\"0\",\"volume\":0,\"rebate\":\"0\",\"rebate_conf\":null,"
															+ "\"rebate_type\":\"default\",\"is_gift\":false,\"is_market\":1,"
															+ "\"pics_create_qrcode\":[],\"video_type\":\"local\",\"videos\":\"\","
															+ "\"video_pic_url\":\"\",\"intro\":\"\",\"purchase_agreement\":\"\","
															+ "\"enable_agreement\":false,\"is_show_specimg\":false,\"date_type\":\"\","
															+ "\"begin_date\":null,\"end_date\":null,\"fixed_term\":null,\"is_point\":false,"
															+ "\"point\":0,\"item_source\":\"mall\",\"data_source\":\"\",\"tax_rate\":0,"
															+ "\"crossborder_tax_rate\":\"\",\"origincountry_id\":0,\"taxstrategy_id\":0,"
															+ "\"taxation_num\":0,\"regions_id\":\"\",\"regions\":\"\",\"special_type\":\"normal\","
															+ "\"item_address_province\":\"\",\"item_address_city\":\"\",\"profit_type\":0,"
															+ "\"profit_fee\":0,\"is_profit\":false,\"is_package\":false,\"type\":0,"
															+ "\"start_num\":1,\"delivery_time\":0,\"item_unit\":\"个\",\"goods_function\":\"\","
															+ "\"goods_series\":\"\",\"goods_color\":\"\",\"sales\":0,\"created\":1764720000,"
															+ "\"updated\":1764720000,\"is_medicine\":0,\"is_prescription\":0,"
															+ "\"tdk_content\":\"\",\"is_epidemic\":0,\"company_id\":38,\"audit_date\":null,"
															+ "\"is_taobao\":0,\"itemId\":1001,\"consumeType\":\"every\","
															+ "\"itemName\":\"示例商品\",\"itemBn\":\"BN1001\",\"companyId\":38}],"
															+ "\"status\":\"in_sale\",\"last_seconds\":3600,"
															+ "\"activity_start_date\":\"2025-12-04 08:00:00\","
															+ "\"activity_end_date\":\"2025-12-05 08:00:00\","
															+ "\"activity_release_date\":\"2025-12-03 08:00:00\","
															+ "\"created_date\":\"2025-12-03 08:00:00\","
															+ "\"updated_date\":\"2025-12-03 08:00:00\"}],"
															+ "\"cur\":{\"id\":1,\"company_id\":38,\"currency\":\"CNY\","
															+ "\"title\":\"中国人民币\",\"symbol\":\"￥\",\"rate\":1,"
															+ "\"is_default\":true,\"use_platform\":\"normal\"}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配活动（或全部被人群过滤剔除）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[],"
													+ "\"cur\":{\"id\":1,\"company_id\":38,\"currency\":\"CNY\","
													+ "\"title\":\"中国人民币\",\"symbol\":\"￥\",\"rate\":1,"
													+ "\"is_default\":true,\"use_platform\":\"normal\"}}}"),
									@ExampleObject(
											name = "success-crowd-filtered",
											summary = "人群过滤发生在分页之后：total_count 仍为库内总数，list 为空",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":3,\"list\":[],"
													+ "\"cur\":{\"id\":1,\"company_id\":38,\"currency\":\"CNY\","
													+ "\"title\":\"中国人民币\",\"symbol\":\"￥\",\"rate\":1,"
													+ "\"is_default\":true,\"use_platform\":\"normal\"}}}"),
									@ExampleObject(
											name = "fail-currency-init",
											summary = "默认币种初始化失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"默认货币初始化失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名公司解析全失败（appid 查无 / 无固定系统公司 / 无 company_id / Origin 未绑定）直写，"
								+ "或 company 请求属性缺失/非正 → 类级 unauthorized=true → Dingo "
								+ "{data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@FrontNoAuth
	@GetMapping(value = "/getlist", name = "秒杀列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getSeckillList(
			@Parameter(hidden = true) HttpServletRequest request,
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

	@Operation(
			summary = "秒杀详情",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth 覆盖类级 @FrontAuth（security=[]）。"
							+ "携带合法 Bearer JWT 时按 claims 解析公司与 user_id；否则走匿名公司解析"
							+ "（appid 或 header authorizer-appid → 固定系统公司配置 → query company_id → Origin 域名），"
							+ "全失败 → 真实 401 Dingo 401001（固定英文文案）；company 请求属性非正同样 401。"
							+ "**匿名 user_id=0**，限时特惠人群校验必然不通过。无 body。"
							+ "**本端点不做参数校验**：seckill_id 缺失/空白/非 long/<1、活动查无、"
							+ "或 seckill_type=limited_time_sale 且人群不匹配（member_tag_ids 非空且 user_id≤0 或标签不命中，"
							+ "mode=exclude 时取反）→ **仍返回 200/code 200，data 只有 cur 一键**。"
							+ "page/pageSize 宽松解析：非整数或 <1 **静默保留默认 1/20**，不报错。"
							+ "成功 data 为**扁平活动对象**（非 {activity:…} 包装）：26 基础键 + status（in_sale/in_the_notice 时另加 last_seconds）"
							+ "+ 5 个 *_date + total_count + cur，共 33/34 键；"
							+ "**distributor_id → 字符串数组、otherext → JSON 对象、is_activity_rebate/is_free_shipping → 字符串 \"true\"/\"false\"**；"
							+ "activity_name/ad_pic/description 按请求语言覆盖。"
							+ "items 按 is_show=true 分页（sort DESC → item_id DESC → activity_start_time DESC），"
							+ "每行 = 关联配置 21 键**再叠加** C 端商品列表行（同名以列表行为准，**activity_price 被覆盖为 null**）；"
							+ "富化内部固定第 1 页、**上限 50**，超出部分只保留关联侧字段。"
							+ "副作用：只读 SELECT；**默认币种缺失时会 INSERT 一条 CNY 默认币种**，"
							+ "初始化后仍查不到 → 嵌入 422「默认货币初始化失败」。",
			operationId = "h5app.wxapp.promotion.seckillactivity.getinfo",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "seckill_id", required = false,
						description = "秒杀活动 ID（**非必填且不校验**；缺失/非正 long/查无 → 200 且 data 只有 cur）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "关联商品页码（缺省 1；非整数或 <1 **静默按 1**）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "关联商品每页条数（缺省 20；非整数或 <1 **静默按 20**；无上限校验，但商品富化内部上限 50）",
						example = "20", schema = @Schema(type = "string", defaultValue = "20")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序/生活号 appid（**仅匿名分支**参与公司解析；wx 前缀走微信授权方表，否则走支付宝小程序表；解析不到 → 401）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数；排在固定系统公司配置之后、Origin 域名之前）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "open_id", required = false,
						description = "匿名 claims 的 open_id/openid（**本端点不读取**，仅写入匿名 claims）",
						example = "oX1234567890", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "union_id", required = false,
						description = "匿名 claims 的 unionid（**本端点不读取**，仅写入匿名 claims）",
						example = "uX1234567890", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "appid 的 header 等价来源（query appid 优先；仅匿名分支）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Accept-Language", required = false,
						description = "请求语言（经支持语言归一后决定活动多语言表分片与商品多语言覆盖；缺省取配置默认语言）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 为扁平活动对象（33/34 键，含 items 与 cur）；"
								+ "活动未命中时 data 只有 cur。失败同 200：{data:{message,status_code:422}}（默认货币初始化失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontSeckillInfoSuccessEnvelopeDoc.class,
									PromotionsFrontSeckillInfoBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"seckill_id\":12,\"company_id\":38,\"activity_name\":\"双十二秒杀\","
															+ "\"activity_start_time\":1764806400,\"activity_end_time\":1764892800,"
															+ "\"activity_release_time\":1764720000,\"distributor_id\":[\"1\",\"2\"],"
															+ "\"seckill_type\":\"normal\",\"member_tag_ids\":[],\"member_tag_mode\":null,"
															+ "\"limit_total_money\":0,\"limit_money\":0,\"validity_period\":0,"
															+ "\"ad_pic\":\"https://cdn.example.com/ad.jpg\",\"description\":\"限时秒杀\","
															+ "\"is_activity_rebate\":\"false\",\"is_free_shipping\":\"true\","
															+ "\"item_type\":\"normal\",\"use_bound\":1,\"otherext\":null,"
															+ "\"source_type\":\"admin\",\"source_id\":0,\"created\":1764720000,"
															+ "\"updated\":1764720000,\"disabled\":false,\"items\":[{"
															+ "\"id\":801,\"seckill_id\":12,\"seckill_type\":\"normal\",\"is_show\":true,"
															+ "\"item_spec_desc\":\"红色 M\",\"activity_start_time\":1764806400,"
															+ "\"activity_end_time\":1764892800,\"activity_release_time\":1764720000,"
															+ "\"item_title\":\"秒杀商品\",\"item_pic\":\"https://cdn.example.com/i.jpg\","
															+ "\"activity_store\":100,\"limit_num\":1,\"sales_store\":0,\"disabled\":false,"
															+ "\"item_id\":1001,\"goods_id\":2001,\"item_name\":\"示例商品\",\"price\":9900,"
															+ "\"store\":100,\"logistics_store\":0,\"nospec\":true,\"item_category\":\"1\","
															+ "\"item_main_cat_id\":1,\"item_cat_id\":[],\"item_type\":\"normal\","
															+ "\"consume_type\":\"every\",\"pics\":[\"https://cdn.example.com/1.jpg\"],"
															+ "\"other_product_materials\":[],\"type_labels\":[],\"brand_logo\":\"\","
															+ "\"goods_brand\":\"\",\"promotion_activity\":[],\"activity_price\":null,"
															+ "\"tagList\":[],\"operator_name\":\"\",\"distributor_name\":[],"
															+ "\"item_holder\":\"self\",\"supplier_name\":\"\",\"gross_profit_rate\":\"50.00%\","
															+ "\"commission_ratio\":0,\"itemMainCatName\":\"\",\"itemCatName\":[],"
															+ "\"supplier_id\":0,\"distributor_id\":0,\"brand_id\":1,"
															+ "\"approve_status\":\"onsale\",\"audit_status\":\"approved\",\"audit_reason\":null,"
															+ "\"item_bn\":\"BN1001\",\"barcode\":\"\",\"brief\":\"\",\"is_default\":true,"
															+ "\"default_item_id\":1001,\"supplier_item_id\":0,\"market_price\":19900,"
															+ "\"cost_price\":4950,\"goods_bn\":\"\",\"templates_id\":1,\"sort\":0,"
															+ "\"weight\":\"0\",\"volume\":0,\"rebate\":\"0\",\"rebate_conf\":null,"
															+ "\"rebate_type\":\"default\",\"is_gift\":false,\"is_market\":1,"
															+ "\"pics_create_qrcode\":[],\"video_type\":\"local\",\"videos\":\"\","
															+ "\"video_pic_url\":\"\",\"intro\":\"\",\"purchase_agreement\":\"\","
															+ "\"enable_agreement\":false,\"is_show_specimg\":false,\"date_type\":\"\","
															+ "\"begin_date\":null,\"end_date\":null,\"fixed_term\":null,\"is_point\":false,"
															+ "\"point\":0,\"item_source\":\"mall\",\"data_source\":\"\",\"tax_rate\":0,"
															+ "\"crossborder_tax_rate\":\"\",\"origincountry_id\":0,\"taxstrategy_id\":0,"
															+ "\"taxation_num\":0,\"regions_id\":\"\",\"regions\":\"\",\"special_type\":\"normal\","
															+ "\"item_address_province\":\"\",\"item_address_city\":\"\",\"profit_type\":0,"
															+ "\"profit_fee\":0,\"is_profit\":false,\"is_package\":false,\"type\":0,"
															+ "\"start_num\":1,\"delivery_time\":0,\"item_unit\":\"个\",\"goods_function\":\"\","
															+ "\"goods_series\":\"\",\"goods_color\":\"\",\"sales\":0,\"created\":1764720000,"
															+ "\"updated\":1764720000,\"is_medicine\":0,\"is_prescription\":0,"
															+ "\"tdk_content\":\"\",\"is_epidemic\":0,\"company_id\":38,\"audit_date\":null,"
															+ "\"is_taobao\":0,\"itemId\":1001,\"consumeType\":\"every\","
															+ "\"itemName\":\"示例商品\",\"itemBn\":\"BN1001\",\"companyId\":38}],"
															+ "\"status\":\"in_sale\",\"last_seconds\":3600,"
															+ "\"activity_start_date\":\"2025-12-04 08:00:00\","
															+ "\"activity_end_date\":\"2025-12-05 08:00:00\","
															+ "\"activity_release_date\":\"2025-12-03 08:00:00\","
															+ "\"created_date\":\"2025-12-03 08:00:00\","
															+ "\"updated_date\":\"2025-12-03 08:00:00\",\"total_count\":1,"
															+ "\"cur\":{\"id\":1,\"company_id\":38,\"currency\":\"CNY\","
															+ "\"title\":\"中国人民币\",\"symbol\":\"￥\",\"rate\":1,"
															+ "\"is_default\":true,\"use_platform\":\"normal\"}}}"),
									@ExampleObject(
											name = "success-activity-missing",
											summary = "seckill_id 非法/查无/人群不匹配（仍 200，data 只有 cur）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"cur\":{"
													+ "\"id\":1,\"company_id\":38,\"currency\":\"CNY\",\"title\":\"中国人民币\","
													+ "\"symbol\":\"￥\",\"rate\":1,\"is_default\":true,\"use_platform\":\"normal\"}}}"),
									@ExampleObject(
											name = "success-no-items",
											summary = "活动存在但无展示中的关联商品（items=[]，total_count=0，无 last_seconds）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{"
													+ "\"seckill_id\":12,\"company_id\":38,\"activity_name\":\"双十二秒杀\","
													+ "\"activity_start_time\":1764806400,\"activity_end_time\":1764892800,"
													+ "\"activity_release_time\":1764720000,\"distributor_id\":null,"
													+ "\"seckill_type\":\"normal\",\"member_tag_ids\":[],\"member_tag_mode\":null,"
													+ "\"limit_total_money\":0,\"limit_money\":0,\"validity_period\":0,"
													+ "\"ad_pic\":\"\",\"description\":\"\",\"is_activity_rebate\":\"false\","
													+ "\"is_free_shipping\":\"false\",\"item_type\":\"normal\",\"use_bound\":1,"
													+ "\"otherext\":null,\"source_type\":\"admin\",\"source_id\":0,"
													+ "\"created\":1764720000,\"updated\":1764720000,\"disabled\":true,"
													+ "\"items\":[],\"status\":\"it_has_ended\","
													+ "\"activity_start_date\":\"2025-12-04 08:00:00\","
													+ "\"activity_end_date\":\"2025-12-05 08:00:00\","
													+ "\"activity_release_date\":\"2025-12-03 08:00:00\","
													+ "\"created_date\":\"2025-12-03 08:00:00\","
													+ "\"updated_date\":\"2025-12-03 08:00:00\",\"total_count\":0,"
													+ "\"cur\":{\"id\":1,\"company_id\":38,\"currency\":\"CNY\","
													+ "\"title\":\"中国人民币\",\"symbol\":\"￥\",\"rate\":1,"
													+ "\"is_default\":true,\"use_platform\":\"normal\"}}}"),
									@ExampleObject(
											name = "fail-currency-init",
											summary = "默认币种初始化失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"默认货币初始化失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名公司解析全失败（appid 查无 / 无固定系统公司 / 无 company_id / Origin 未绑定）直写，"
								+ "或 company 请求属性缺失/非正 → 类级 unauthorized=true → Dingo "
								+ "{data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@FrontNoAuth
	@GetMapping(value = "/getinfo", name = "秒杀详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getSeckillInfo(
			@Parameter(hidden = true) HttpServletRequest request,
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
