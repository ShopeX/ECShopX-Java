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

package cn.shopex.ecshopx.distribution.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.companys.language.CompanyLanguageResolver;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.locale.RequestMessageLocale;
import cn.shopex.ecshopx.distribution.service.CashWithdrawalApplyService;
import cn.shopex.ecshopx.distribution.service.CashWithdrawalWxappListService;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionCashWithdrawalBodyDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionCashWithdrawalListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionCashWithdrawalPage400EnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionCashWithdrawalApplySuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionCashWithdrawalApplyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionCashWithdrawalMoney400EnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-分销佣金提现", description = "分销商佣金提现申请/列表（distribution front）")
@RestController("distributionFrontV1CashWithdrawal")
@RequestMapping("/api/v1/h5app")
public class CashWithdrawalController {

	private final CashWithdrawalApplyService cashWithdrawalApplyService;
	private final CashWithdrawalWxappListService cashWithdrawalWxappListService;
	private final MessageSource messageSource;
	private final LangueProperties langueProperties;
	private final CompanyLanguageResolver companyLanguageResolver;

	public CashWithdrawalController(
			CashWithdrawalApplyService cashWithdrawalApplyService,
			CashWithdrawalWxappListService cashWithdrawalWxappListService,
			MessageSource messageSource,
			LangueProperties langueProperties,
			CompanyLanguageResolver companyLanguageResolver) {
		this.cashWithdrawalApplyService = cashWithdrawalApplyService;
		this.cashWithdrawalWxappListService = cashWithdrawalWxappListService;
		this.messageSource = messageSource;
		this.langueProperties = langueProperties;
		this.companyLanguageResolver = companyLanguageResolver;
	}

	@Operation(
			summary = "佣金提现申请",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / disabled 403 Dingo "
					+ "403001）；方法内 H5_COMPANY_ID 属性与 claims.company_id 均无效 → 401 Dingo 401001（unauthori"
					+ "zed=true）。**双通道**：恒 query+form 折叠（toObjectMap）+ body putAll 覆盖（required=false 非法"
					+ " JSON/空体被吞）。money 分：Number.longValue 截断/字符串纯整数正则（小数/非法/超 long/超 int → 嵌入 400 参数错"
					+ "误）；<100 分 → 422 提现金额不能少于1元；>80000 分 → 422 单次提现金额不能超过800元（**三种文案走 MessageSource 多"
					+ "语言**，country_code query 优先 body，缺省公司默认语言）。店铺无效（默认店需切总店但总店缺失/店铺信息空）→ 422；basic_co"
					+ "nfig.limit_rebate 纯整数分生效 → 422「最低提现金额为{X}元」（动态）。**副作用（事务）**：INSERT distribution_"
					+ "cash_withdrawal（status=apply，user_id/open_id/wxa_appid 取 claims）+ Redis promoter"
					+ "PopularizeCount/companyPopularizeCount 分片 hash：可提现佣金减、冻结加；扣减后 <0 回滚 → 422 申请提现金额"
					+ "额度超出限制；事务其余 RuntimeException → 422 系统错误，请稍后再试。data=新提现单恒 14 键（remarks 恒 null）。",
			operationId = "h5app.wxapp.cash_withdrawal",
			parameters = {
				@Parameter(name = "money", in = ParameterIn.QUERY, required = true,
						description = "提现金额分（双通道：JSON body 同名键优先；100~80000；纯整数；非法 → 嵌入 400 参数错误）", example = "100", schema = @Schema(type = "string")),
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语言标签（错误文案多语言；**query 优先于 body 同名键**；缺省公司默认语言）", example = "zh-CN", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "JSON body 可选（required=false，非法 JSON/空体被吞回落 query/form）；money 与 query 等价 body 优先；country_code query 优先",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionCashWithdrawalBodyDoc.class),
											examples =
													@ExampleObject(
															name = "withdrawal-body",
															summary = "提现 1 元",
															value = "{\"money\":\"100\",\"country_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=新提现单恒 14 键（status=apply，remarks=null）。业务失败：data.status_code=422（提现金额不能少于1元 / 单次提现金额不能超过800元 / 店铺无效 / 最低提现金额为{X}元 / 申请提现金额额度超出限制 / 系统错误，请稍后再试）或 400（参数错误，DINGO_400）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionCashWithdrawalApplySuccessEnvelopeDoc.class,
													DistributionCashWithdrawalApplyBizFailEnvelopeDoc.class,
													DistributionCashWithdrawalMoney400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新提现单（14 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":11,\"distributor_id"
											+ "\":\"1\",\"shop_id\":0,\"distributor_name\":\"示例店铺\",\"open_id\":\"open-1\",\"user_id\":"
											+ "\"101\",\"distributor_mobile\":\"13800138000\",\"money\":100,\"status\":\"apply\",\"rema"
											+ "rks\":null,\"wxa_appid\":\"wx1234567890abcdef\",\"created\":1767225600,\"updated\":17672"
											+ "25600}}"),
									@ExampleObject(
											name = "fail-min",
											summary = "低于 1 元（嵌入 422，多语言）",
											value = "{\"data\":{\"message\":\"提现金额不能少于1元\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-max",
											summary = "超 800 元（嵌入 422，多语言）",
											value = "{\"data\":{\"message\":\"单次提现金额不能超过800元\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "低于商家最低提现额（嵌入 422，动态金额）",
											value = "{\"data\":{\"message\":\"最低提现金额为10元\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-balance",
											summary = "可提现佣金不足（嵌入 422）",
											value = "{\"data\":{\"message\":\"申请提现金额额度超出限制\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-money-format",
											summary = "money 非纯整数（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id 解析失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = DistributionFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；事务外 DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/cash_withdrawal", name = "佣金提现申请", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> applyCashWithdrawal(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object moneyRaw = merged.get("money");
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		Locale locale = messageLocale(request, body, companyId);
		Map<String, Object> row =
				cashWithdrawalApplyService.applyCashWithdrawal(companyId, claims, moneyRaw, locale);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "提现申请列表",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / disabled 403 Dingo "
					+ "403001）；方法内 company_id 解析失败或 **claims.user_id 空白 → 401 Dingo 401001**。**page/pag"
					+ "eSize 均必填无缺省**：纯数字正则 ^\\d+$（负号/小数/空白/超 int 均拒），page≥1、pageSize 1~50，违反 → 嵌入 400（分"
					+ "页参数错误 / 每页最多查询50条数据，**MessageSource 多语言**，country_code query，缺省公司默认语言）。查询固定 JWT "
					+ "company_id+user_id，created DESC。data={total_count(int),list}，行恒 14 键 snake（**键序与"
					+ "申请返回不同：shop_id 在 wxa_appid 后**；无 created_date）。只读无副作用。",
			operationId = "h5app.wxapp.cash_withdrawals",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, required = true,
						description = "页码（必填；纯数字 ≥1；缺失/非法 → 嵌入 400 分页参数错误）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = true,
						description = "每页条数（必填；纯数字 1~50；缺失/非法/超限 → 嵌入 400 每页最多查询50条数据）", example = "20", schema = @Schema(type = "string")),
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语言标签（分页错误文案多语言；缺省公司默认语言）", example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count(int),list}（行 14 键）。业务失败：data.status_code=400（分页参数错误 / 每页最多查询50条数据，DINGO_400 多语言）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionCashWithdrawalListSuccessEnvelopeDoc.class,
													DistributionCashWithdrawalPage400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "提现单一页（14 键行）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"comp"
											+ "any_id\":11,\"distributor_id\":\"1\",\"distributor_name\":\"示例店铺\",\"open_id\":\"open-1"
											+ "\",\"user_id\":\"101\",\"distributor_mobile\":\"13800138000\",\"money\":100,\"status\":"
											+ "\"apply\",\"remarks\":null,\"wxa_appid\":\"wx1234567890abcdef\",\"shop_id\":0,\"created"
											+ "\":1767225600,\"updated\":1767225600}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无记录（空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 缺失/非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-pagesize",
											summary = "pageSize 缺失/超 50（嵌入 400）",
											value = "{\"data\":{\"message\":\"每页最多查询50条数据\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器、方法内 company_id 解析失败或 claims.user_id 空白 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = DistributionFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/cash_withdrawals", name = "提现申请列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCashWithdrawalList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> merged = FlexibleHttpServletParameterMap.toObjectMap(request);
		Object pageObj = merged.get("page");
		Object pageSizeObj = merged.get("pageSize");
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		String userId = Objects.toString(claims.get("user_id"), "").trim();
		if (!StringUtils.hasText(userId)) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		Locale locale = messageLocale(request, null, companyId);
		Map<String, Object> data =
				cashWithdrawalWxappListService.getCashWithdrawalList(companyId, userId, pageObj, pageSizeObj, locale);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private Locale messageLocale(HttpServletRequest request, Map<String, Object> body, long companyId) {
		return RequestMessageLocale.messageLocale(
				langueProperties, request, body, companyLanguageResolver.getDefaultLanguage(companyId));
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	private static long resolveCompanyId(HttpServletRequest request, Map<String, Object> claims) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long fromAttr = parsePositiveLongOrZero(companyAttr);
		if (fromAttr > 0L) {
			return fromAttr;
		}
		long fromClaims = parsePositiveLongOrZero(claims != null ? claims.get("company_id") : null);
		if (fromClaims > 0L) {
			return fromClaims;
		}
		throw new UnauthorizedException("Unable to authenticate user.");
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
