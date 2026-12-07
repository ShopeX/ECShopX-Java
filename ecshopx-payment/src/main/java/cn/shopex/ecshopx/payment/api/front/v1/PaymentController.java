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

package cn.shopex.ecshopx.payment.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.payment.FrontWithdrawPayTypeListPort;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.front.v1.doc.PaymentFrontAlipayResultBizFailEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.front.v1.doc.PaymentFrontAlipayResultParam400EnvelopeDoc;
import cn.shopex.ecshopx.payment.api.front.v1.doc.PaymentFrontAlipayResultSuccessEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.front.v1.doc.PaymentFrontGetSettingParam400EnvelopeDoc;
import cn.shopex.ecshopx.payment.api.front.v1.doc.PaymentFrontGetSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.front.v1.doc.PaymentFrontHfpayVersionStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.front.v1.doc.PaymentFrontListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.front.v1.doc.PaymentFrontListInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.front.v1.doc.PaymentFrontWithdrawListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.payment.service.AlipayH5SyncReturnService;
import cn.shopex.ecshopx.payment.service.admin.HfpayVersionStatusService;
import cn.shopex.ecshopx.payment.service.admin.PaymentSettingInputResolver;
import cn.shopex.ecshopx.payment.service.front.FrontPaymentSettingReadService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-支付方式", description = "H5/wxapp 支付方式列表、支付配置、提现方式、汇付状态与支付宝结果页")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = true)
@FrontNoAuth
@RestController("paymentFrontV1Payment")
@RequestMapping("/api/v1/h5app/wxapp/trade")
public class PaymentController {

	private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

	private final AlipayH5SyncReturnService alipayH5SyncReturnService;
	private final FrontPaymentSettingReadService frontPaymentSettingReadService;
	private final HfpayVersionStatusService hfpayVersionStatusService;
	private final PaymentSettingInputResolver paymentSettingInputResolver;
	private final ObjectMapper objectMapper;
	private final FrontWithdrawPayTypeListPort frontWithdrawPayTypeListPort;

	public PaymentController(
			AlipayH5SyncReturnService alipayH5SyncReturnService,
			FrontPaymentSettingReadService frontPaymentSettingReadService,
			HfpayVersionStatusService hfpayVersionStatusService,
			PaymentSettingInputResolver paymentSettingInputResolver,
			ObjectMapper objectMapper,
			FrontWithdrawPayTypeListPort frontWithdrawPayTypeListPort) {
		this.alipayH5SyncReturnService = alipayH5SyncReturnService;
		this.frontPaymentSettingReadService = frontPaymentSettingReadService;
		this.hfpayVersionStatusService = hfpayVersionStatusService;
		this.paymentSettingInputResolver = paymentSettingInputResolver;
		this.objectMapper = objectMapper;
		this.frontWithdrawPayTypeListPort = frontWithdrawPayTypeListPort;
	}

	@Operation(
			summary = "支付列表",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 取 H5_COMPANY_ID 属性（FrontNoAuth 匿名链：query appid → header authorizer-appid → "
							+ "固定租户配置 → query company_id → Origin 域名），缺失/≤0 → 真实 401 Dingo 401001 固定文案；禁用 JWT → 401002。"
							+ "platform 分支：alipaymini/wxPlatform/h5/app/pc/其余 default；paypal/doumen_intl 仅 international/h5/pc；"
							+ "distributor_id 宽松前导数字解析（收款主体回退平台配置）；country_code 空白/\"0\" → zh-CN（en-CN 英文名称）。"
							+ "order_type=normal_employee_purchase 时不出 deposit；point 仅数云 OEM 且积分开（可置顶）。"
							+ "data=支付方式行数组（2 固定键 pay_type_code/pay_type_name + **条件 pay_channel**〔adapay/bspay 行〕；"
							+ "offline_pay 名称取配置 pay_name〔h5 语言覆盖〕；无可用通道 → []）。副作用：无（只读）。",
			operationId = "h5app.wxapp.trade.payment.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "platform", required = false,
						description = "平台分支（可选；alipaymini/wxPlatform/h5/app/pc/international/其余 default）",
						schema = @Schema(type = "string"), example = "h5"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "order_type", required = false,
						description = "订单类型（可选；normal_employee_purchase 时不出余额支付）",
						schema = @Schema(type = "string"), example = "normal"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（可选；空白/\"0\" → zh-CN；en-CN 英文名称与配置语言切片）",
						schema = @Schema(type = "string", defaultValue = "zh-CN"), example = "zh-CN"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "店铺 ID（可选；前导数字宽松解析；店铺配置缺失回退平台配置）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "匿名公司 appid（可选；优先于 header authorizer-appid；查无 → 真实 401）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "匿名公司 appid（可选；query appid 缺失时读取）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司 ID（可选；仅 appid 缺失且无固定租户配置时回退读取；再回退 Origin 域名）",
						schema = @Schema(type = "string"), example = "38"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Authorization", required = false,
						description = "可选会员 JWT（Bearer <token>；验签通过 → claims company；缺失/非法 → 匿名链路；禁用 → 401002）",
						schema = @Schema(type = "string"), example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。data=支付方式行数组（2 固定键 + 条件 pay_channel；无可用通道 → []）。无业务失败信封。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PaymentFrontListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"pay_type_code\":\"adapay\",\"pay_channel\":\"wx_lite\","
															+ "\"pay_type_name\":\"微信支付\"},{\"pay_type_code\":\"alipayh5\",\"pay_type_name\":\"支付宝\"},"
															+ "{\"pay_type_code\":\"offline_pay\",\"pay_type_name\":\"线下支付\"},"
															+ "{\"pay_type_code\":\"deposit\",\"pay_type_name\":\"余额支付\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无可用通道（[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 H5_COMPANY_ID 缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002（HTTP 仍 401）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "disabled",
											value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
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
	@io.swagger.v3.oas.annotations.security.SecurityRequirements
	@GetMapping(value = "/payment/list", name = "支付列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getPaymentSettingList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "platform", required = false, defaultValue = "") String platform,
			@Parameter(hidden = true) @RequestParam(value = "order_type", required = false, defaultValue = "") String orderType,
			@Parameter(hidden = true) @RequestParam(value = "country_code", required = false, defaultValue = "zh-CN") String countryCodeRaw) {
		try {
			String json = objectMapper.writeValueAsString(FlexibleHttpServletParameterMap.toObjectMap(request));
			log.info("payment::getPaymentSettingList::request====>{}", json);
		} catch (JsonProcessingException e) {
			log.warn("payment::getPaymentSettingList::request====>{}", e.toString());
		}

		Object rawCompany = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (rawCompany instanceof Number) {
			companyId = ((Number) rawCompany).longValue();
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}

		long distributorId = paymentSettingInputResolver.parseDistributorIdForPaymentList(request.getParameter("distributor_id"));
		String countryCodeNormalized = normalizeMagicLang(countryCodeRaw);

		List<Map<String, Object>> list = frontPaymentSettingReadService.getPaymentSettingList(
				request, companyId, distributorId, platform, orderType, countryCodeNormalized);
		return ResponseEntity.ok(ApiResult.ok(list));
	}

	private static String normalizeMagicLang(String countryCodeRaw) {
		String s = countryCodeRaw == null ? "" : countryCodeRaw.trim();
		if (s.isEmpty() || "0".equals(s)) {
			return "zh-CN";
		}
		return s;
	}

	@Operation(
			summary = "支付列表详情",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 取 H5_COMPANY_ID 属性（FrontNoAuth 匿名链：query appid → header authorizer-appid → "
							+ "固定租户配置 → query company_id → Origin 域名），缺失/≤0 → 真实 401 Dingo 401001 固定文案；禁用 JWT → 401002。"
							+ "platform/country_code/distributor_id 语义与 /payment/list 一致（order_type 固定空串——deposit 恒可出现）。"
							+ "data 恒 5 键 {list,is_adapay,is_wxpay,is_paypal,is_doumen_intl}：list 与 /payment/list 同构；"
							+ "布尔按 pay_type_code **精确等值**判在（wxpayjs/wxpayh5 等变体不命中 is_wxpay）。副作用：无（只读）。",
			operationId = "h5app.wxapp.trade.payment.listInfo",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "platform", required = false,
						description = "平台分支（可选；alipaymini/wxPlatform/h5/app/pc/international/其余 default）",
						schema = @Schema(type = "string"), example = "h5"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（可选；空白/\"0\" → zh-CN；en-CN 英文切片）",
						schema = @Schema(type = "string", defaultValue = "zh-CN"), example = "zh-CN"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "店铺 ID（可选；前导数字宽松解析；店铺配置缺失回退平台配置）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "匿名公司 appid（可选；优先于 header authorizer-appid；查无 → 真实 401）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "匿名公司 appid（可选；query appid 缺失时读取）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司 ID（可选；仅 appid 缺失且无固定租户配置时回退读取；再回退 Origin 域名）",
						schema = @Schema(type = "string"), example = "38"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Authorization", required = false,
						description = "可选会员 JWT（Bearer <token>；验签通过 → claims company；缺失/非法 → 匿名链路；禁用 → 401002）",
						schema = @Schema(type = "string"), example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。data 恒 5 键（list + 4 布尔判在）。无业务失败信封。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PaymentFrontListInfoSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"pay_type_code\":\"adapay\","
															+ "\"pay_channel\":\"wx_lite\",\"pay_type_name\":\"微信支付\"},"
															+ "{\"pay_type_code\":\"offline_pay\",\"pay_type_name\":\"线下支付\"}],"
															+ "\"is_adapay\":true,\"is_wxpay\":false,\"is_paypal\":false,\"is_doumen_intl\":false}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无可用通道",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"is_adapay\":false,\"is_wxpay\":false,\"is_paypal\":false,\"is_doumen_intl\":false}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 H5_COMPANY_ID 缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002（HTTP 仍 401）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "disabled",
											value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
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
	@io.swagger.v3.oas.annotations.security.SecurityRequirements
	@GetMapping(value = "/payment/listInfo", name = "支付列表详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPaymentSettingListInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "platform", required = false, defaultValue = "") String platform,
			@Parameter(hidden = true) @RequestParam(value = "country_code", required = false, defaultValue = "zh-CN") String countryCodeRaw) {
		Object rawCompany = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (rawCompany instanceof Number) {
			companyId = ((Number) rawCompany).longValue();
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}

		String p = platform == null ? "" : platform;
		long distributorId = paymentSettingInputResolver.parseDistributorIdForPaymentList(request.getParameter("distributor_id"));
		String countryCodeNormalized = normalizeMagicLang(countryCodeRaw);

		List<Map<String, Object>> list = frontPaymentSettingReadService.getPaymentSettingList(
				request, companyId, distributorId, p, "", countryCodeNormalized);
		return ResponseEntity.ok(ApiResult.ok(buildListInfoPayload(list)));
	}

	private static Map<String, Object> buildListInfoPayload(List<Map<String, Object>> result) {
		List<Map<String, Object>> rows = result == null ? List.of() : result;
		Map<String, Map<String, Object>> byPayType = rows.stream()
				.filter(Objects::nonNull)
				.collect(Collectors.toMap(
						m -> String.valueOf(m.get("pay_type_code")),
						m -> m,
						(a, b) -> b,
						LinkedHashMap::new));
		boolean isAdapay = byPayType.containsKey("adapay");
		boolean isWxpay = byPayType.containsKey("wxpay");
		boolean isPaypal = byPayType.containsKey("paypal");
		boolean isDoumenIntl = byPayType.containsKey("doumen_intl");
		LinkedHashMap<String, Object> data = new LinkedHashMap<>();
		data.put("list", result);
		data.put("is_adapay", isAdapay);
		data.put("is_wxpay", isWxpay);
		data.put("is_paypal", isPaypal);
		data.put("is_doumen_intl", isDoumenIntl);
		return data;
	}

	@Operation(
			summary = "支付配置",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 取 H5_COMPANY_ID 属性（FrontNoAuth 匿名链：query appid → header authorizer-appid → "
							+ "固定租户配置 → query company_id → Origin 域名），缺失/≤0 → 真实 401 Dingo 401001 固定文案；禁用 JWT → 401002。"
							+ "pay_type **仅支持 offline_pay**（其余含缺失 → **嵌入 400** 暂时不支持 {pay_type}）；"
							+ "country_code 可选（缺省/空白 → zh-CN，语言切片）。"
							+ "**data 双形态**：配置对象 5 键（pay_name 语言覆盖，复用后台 PaymentSettingOfflineData）或 **[] 空数组**（未配置）。"
							+ "副作用：无（只读 Redis）。",
			operationId = "h5app.wxapp.trade.payment.get_setting",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pay_type", required = true,
						description = "支付类型（**必填 offline_pay**；其余含缺失 → 嵌入 400 暂时不支持 {pay_type}）",
						schema = @Schema(type = "string", allowableValues = {"offline_pay"}), example = "offline_pay"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（可选；缺省/空白 → zh-CN；配置语言切片与 pay_name 覆盖）",
						schema = @Schema(type = "string", defaultValue = "zh-CN"), example = "zh-CN"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "匿名公司 appid（可选；优先于 header authorizer-appid；查无 → 真实 401）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "匿名公司 appid（可选；query appid 缺失时读取）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司 ID（可选；仅 appid 缺失且无固定租户配置时回退读取；再回退 Origin 域名）",
						schema = @Schema(type = "string"), example = "38"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Authorization", required = false,
						description = "可选会员 JWT（Bearer <token>；验签通过 → claims company；缺失/非法 → 匿名链路；禁用 → 401002）",
						schema = @Schema(type = "string"), example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。data：offline_pay 配置 5 键或 []（未配置）。失败同 200：**嵌入 400** 暂时不支持 {pay_type}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PaymentFrontGetSettingSuccessEnvelopeDoc.class,
									PaymentFrontGetSettingSuccessEnvelopeDoc.PaymentFrontGetSettingEmptyEnvelopeDoc.class,
									PaymentFrontGetSettingParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"pay_name\":\"线下支付\",\"pay_tips\":\"\","
													+ "\"pay_desc\":\"请转账至以下账户\",\"auto_cancel_time\":24,\"is_open\":\"true\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未配置（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-type",
											summary = "类型不支持（嵌入 400）",
											value = "{\"data\":{\"message\":\"暂时不支持 wxpay\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 H5_COMPANY_ID 缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002（HTTP 仍 401）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "disabled",
											value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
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
	@io.swagger.v3.oas.annotations.security.SecurityRequirements
	@GetMapping(value = "/payment/get_setting", name = "支付配置")
	public ResponseEntity<ApiResult<Object>> getPaymentSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "pay_type", required = false) String payType,
			@Parameter(hidden = true) @RequestParam(value = "country_code", required = false, defaultValue = "zh-CN") String countryCode) {
		Object rawCompany = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (rawCompany instanceof Number) {
			companyId = ((Number) rawCompany).longValue();
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}

		String normalizedPayType = payType == null ? "" : payType;
		String cc = countryCode == null ? "" : countryCode.trim();
		if (!StringUtils.hasText(cc)) {
			cc = "zh-CN";
		}

		Object data = frontPaymentSettingReadService.getPaymentSetting(companyId, normalizedPayType, cc);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "提现方式",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 取 H5_COMPANY_ID 属性（FrontNoAuth 匿名链：query appid → header authorizer-appid → "
							+ "固定租户配置 → query company_id → Origin 域名），缺失/≤0 → 真实 401 Dingo 401001 固定文案；禁用 JWT → 401002。"
							+ "country_code 空白/\"0\" → zh-CN（en-CN → en-US i18n 名称）。"
							+ "data=提现方式行数组（2 键）：**alipay 恒首位**；bankcard 仅 adapay 配置非空且开户 step=4；"
							+ "wechat 仅平台微信支付配置非空；hfpay 仅汇付配置非空。副作用：无（只读）。",
			operationId = "h5app.wxapp.trade.withdraw.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（可选；空白/\"0\" → zh-CN；en-CN 英文名称）",
						schema = @Schema(type = "string", defaultValue = "zh-CN"), example = "zh-CN"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "匿名公司 appid（可选；优先于 header authorizer-appid；查无 → 真实 401）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "匿名公司 appid（可选；query appid 缺失时读取）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司 ID（可选；仅 appid 缺失且无固定租户配置时回退读取；再回退 Origin 域名）",
						schema = @Schema(type = "string"), example = "38"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Authorization", required = false,
						description = "可选会员 JWT（Bearer <token>；验签通过 → claims company；缺失/非法 → 匿名链路；禁用 → 401002）",
						schema = @Schema(type = "string"), example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。data=提现方式行数组（alipay 恒在；其余条件行）。无业务失败信封。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PaymentFrontWithdrawListSuccessEnvelopeDoc.class),
								examples = @ExampleObject(
										name = "success",
										value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"pay_type_code\":\"alipay\",\"pay_type_name\":\"支付宝\"},"
												+ "{\"pay_type_code\":\"bankcard\",\"pay_type_name\":\"银行卡\"},"
												+ "{\"pay_type_code\":\"wechat\",\"pay_type_name\":\"微信支付\"}]}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 H5_COMPANY_ID 缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002（HTTP 仍 401）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "disabled",
											value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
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
	@io.swagger.v3.oas.annotations.security.SecurityRequirements
	@GetMapping(value = "/withdraw/list", name = "提现方式")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getWithDrawList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "country_code", required = false, defaultValue = "zh-CN") String countryCodeRaw) {
		Object rawCompany = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (rawCompany instanceof Number) {
			companyId = ((Number) rawCompany).longValue();
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}

		String countryCodeNormalized = normalizeMagicLang(countryCodeRaw);
		List<Map<String, Object>> list =
				frontWithdrawPayTypeListPort.getWithDrawList(companyId, request, countryCodeNormalized);
		return ResponseEntity.ok(ApiResult.ok(list));
	}

	@Operation(
			summary = "汇付状态",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[] 覆盖分组默认）。**方法体不读 claims/租户配置**——"
							+ "仅返回全局环境开关 ecshopx.payment.hfpay-is-open（缺省 false；1/true/yes/on 忽略大小写 → true）。"
							+ "FrontNoAuth 拦截器匿名公司解析失败仍可能直写真实 401（401001）；禁用 JWT → 401002。"
							+ "无入参。data 恒 {hfpay_version_status}。副作用：无。",
			operationId = "h5app.wxapp.trade.payment.hfpayversionstatus")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。data 恒 {hfpay_version_status}（布尔）。无业务失败信封。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PaymentFrontHfpayVersionStatusSuccessEnvelopeDoc.class),
								examples = @ExampleObject(
										name = "success",
										value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"hfpay_version_status\":false}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002（HTTP 仍 401）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "disabled",
											value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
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
	@io.swagger.v3.oas.annotations.security.SecurityRequirements
	@GetMapping(value = "/payment/hfpayversionstatus", name = "汇付状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> getHfpayVersionStatus() {
		return ResponseEntity.ok(ApiResult.ok(hfpayVersionStatusService.getHfpayVersionStatus()));
	}

	@Operation(
			summary = "支付宝结果页",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[] 覆盖分组默认）。支付宝 H5 同步回跳携带签名参数；"
							+ "company_id 取 H5_COMPANY_ID 属性（FrontNoAuth 匿名链：query appid → header authorizer-appid → "
							+ "固定租户配置 → query company_id → Origin 域名），缺失/≤0 → 真实 401 Dingo 401001 固定文案；禁用 JWT → 401002。"
							+ "入参为支付宝回跳 query 参数集（经 FlexibleParameterMap 平铺）：out_trade_no 必填（缺失 → **嵌入 400** 缺少 out_trade_no）、"
							+ "charset 可选（缺省 gb2312，值按源编码转 UTF-8）、sign/sign_type 验签必需（缺失 → 400 支付宝通知缺少签名字段）、"
							+ "其余支付宝通知参数参与验签。"
							+ "流程：配置校验（不完整 → 嵌入 422）→ 验签（失败 → 400）→ 支付宝查单（失败 → 400）→ "
							+ "trade_status 归一（TRADE_SUCCESS/TRADE_FINISHED → SUCCESS）→ passback attach=depositRecharge 分流储值回调，"
							+ "否则订单回调（企业比对不一致 → 400）。data 恒 {status}。"
							+ "**副作用（GET 有写）**：储值充值回调 / 订单支付回调 applyTradePaymentAfterAlipay（trade 完结 + dispatch 管线）。",
			operationId = "h5app.wxapp.trade.payment.alipay.result",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "out_trade_no", required = true,
						description = "商户订单号/支付单号（**必填**；缺失 → 嵌入 400 缺少 out_trade_no）",
						schema = @Schema(type = "string"), example = "202612070001T1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "charset", required = false,
						description = "回跳参数编码（可选；缺省 gb2312；非法回退 GB2312；值按源编码转 UTF-8 后验签）",
						schema = @Schema(type = "string"), example = "utf-8"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "sign", required = true,
						description = "支付宝签名（**验签必需**；缺失 → 400 支付宝通知缺少签名字段）",
						schema = @Schema(type = "string"), example = "base64sign=="),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "sign_type", required = true,
						description = "签名类型（**验签必需**；RSA2 等）",
						schema = @Schema(type = "string"), example = "RSA2"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "匿名公司 appid（可选；FrontNoAuth 匿名链，优先于 header authorizer-appid）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "匿名公司 appid（可选；query appid 缺失时读取）",
						schema = @Schema(type = "string"), example = "wx1234567890"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司 ID（可选；匿名链回退；须与支付单/储值单企业一致，否则 400）",
						schema = @Schema(type = "string"), example = "38")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data 恒 {status}（SUCCESS/查单原样）。失败同 200：**嵌入 400**（参数/验签/查单/企业比对系列）"
								+ "或嵌入 422（店铺/平台支付宝配置不完整）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PaymentFrontAlipayResultSuccessEnvelopeDoc.class,
									PaymentFrontAlipayResultParam400EnvelopeDoc.class,
									PaymentFrontAlipayResultBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":\"SUCCESS\"}}"),
									@ExampleObject(
											name = "success-paying",
											summary = "查单原样（未支付）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":\"WAIT_BUYER_PAY\"}}"),
									@ExampleObject(
											name = "fail-sign",
											summary = "验签失败（嵌入 400）",
											value = "{\"data\":{\"message\":\"支付宝异步通知验签失败\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-config",
											summary = "配置不完整（嵌入 422）",
											value = "{\"data\":{\"message\":\"平台支付宝配置不完整，请先完成配置后再切换收款主体\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 H5_COMPANY_ID 缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002（HTTP 仍 401）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "disabled",
											value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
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
	@io.swagger.v3.oas.annotations.security.SecurityRequirements
	@GetMapping(
			value = "/payment/alipay/result",
			name = "支付宝结果页",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> alipayResult(
			@Parameter(hidden = true) HttpServletRequest request) {
		String status = alipayH5SyncReturnService.alipayResult(request);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", status);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
