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

package cn.shopex.ecshopx.kaquan.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.companys.domain.CurrencyExchangeRate;
import cn.shopex.ecshopx.companys.service.currency.CompanyDefaultCurrencyService;
import cn.shopex.ecshopx.kaquan.service.membercard.MemberCardGradeQueryService;
import cn.shopex.ecshopx.kaquan.service.vipgrade.VipGradeBuyDistributorShopResolveService;
import cn.shopex.ecshopx.kaquan.service.vipgrade.VipGradeListQueryService;
import cn.shopex.ecshopx.kaquan.service.vipgrade.VipGradeOrderBuyCreateService;
import cn.shopex.ecshopx.kaquan.service.vipgrade.VipGradeUserVipGradeGetService;
import cn.shopex.ecshopx.kaquan.service.vipgrade.pay.VipGradeMembercardPaymentOrchestratorService;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.members.service.stats.MemberTotalConsumptionReadService;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontMembercardGradesSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontVipBuyBodyDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontVipBuySuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontVipBuyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontVipBuyParam400EnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontVipGradeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontVipGradeNewlistSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontUserVipSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.front.v1.doc.KaquanFrontUserVipBizFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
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
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-会员卡等级", description = "会员卡/付费会员等级与购买（kaquan vip grade front）")
@RestController("kaquanVipGradeFrontV1")
@RequestMapping("/api/v1/h5app")
public class VipGradeController {

	private static final Set<String> ADAPAY_BSPAY = Set.of("adapay", "bspay");

	private static final String MSG_H5_COMPANY_UNAUTHORIZED = "无权访问该API,非法访问！";

	private final VipGradeOrderBuyCreateService vipGradeOrderBuyCreateService;
	private final VipGradeBuyDistributorShopResolveService vipGradeBuyDistributorShopResolveService;
	private final VipGradeMembercardPaymentOrchestratorService vipGradeMembercardPaymentOrchestratorService;
	private final MemberAccountService memberAccountService;
	private final MemberCardGradeQueryService memberCardGradeQueryService;
	private final VipGradeListQueryService vipGradeListQueryService;
	private final MemberTotalConsumptionReadService memberTotalConsumptionReadService;
	private final CompanyDefaultCurrencyService companyDefaultCurrencyService;
	private final VipGradeUserVipGradeGetService vipGradeUserVipGradeGetService;

	public VipGradeController(
			VipGradeOrderBuyCreateService vipGradeOrderBuyCreateService,
			VipGradeBuyDistributorShopResolveService vipGradeBuyDistributorShopResolveService,
			VipGradeMembercardPaymentOrchestratorService vipGradeMembercardPaymentOrchestratorService,
			MemberAccountService memberAccountService,
			MemberCardGradeQueryService memberCardGradeQueryService,
			VipGradeListQueryService vipGradeListQueryService,
			MemberTotalConsumptionReadService memberTotalConsumptionReadService,
			CompanyDefaultCurrencyService companyDefaultCurrencyService,
			VipGradeUserVipGradeGetService vipGradeUserVipGradeGetService) {
		this.vipGradeOrderBuyCreateService = vipGradeOrderBuyCreateService;
		this.vipGradeBuyDistributorShopResolveService = vipGradeBuyDistributorShopResolveService;
		this.vipGradeMembercardPaymentOrchestratorService = vipGradeMembercardPaymentOrchestratorService;
		this.memberAccountService = memberAccountService;
		this.memberCardGradeQueryService = memberCardGradeQueryService;
		this.vipGradeListQueryService = vipGradeListQueryService;
		this.memberTotalConsumptionReadService = memberTotalConsumptionReadService;
		this.companyDefaultCurrencyService = companyDefaultCurrencyService;
		this.vipGradeUserVipGradeGetService = vipGradeUserVipGradeGetService;
	}

	@Operation(
			summary = "获取用户付费会员状态",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "claims 缺失/claims.user_id 非正/company 属性缺陷/手机号三级解析（claims.mobile → region_mobile → mobile）全空"
							+ "→ 嵌入 422 获取会员信息失败，信息有误（四处校验共用文案）。**无业务入参**。"
							+ "查询：kaquan_vip_grade_rel_user（user+company，CAST(end_date)>now）+ 全部等级配置。"
							+ "**data 多形态**：①无配置无持有 → {is_open:false,is_vip:false,is_had_vip:false}；"
							+ "②有配置未持有 → 首个启用等级配置行（vip_grade_id/lv_type/grade_name/guide_title/background_pic_url/discount）+ is_open=true+is_vip/is_had_vip=false"
							+ "（无启用等级 → {is_open:false,discount:0,is_vip:false,is_had_vip:false}）；"
							+ "③持有 → **优先 svip 行否则首行**（vip_grade_id/vip_type/end_date epoch/end_time yyyy-MM-dd/day 剩余天数向上取整/valid/"
							+ "lv_type/is_had_vip=true/is_vip/is_open；模板命中补 discount/grade_name/guide_title/background_pic_url，缺失 → valid=false）；"
							+ "④**is_open 非 true/1 → 控制器改写 data={grade_name:\"\"}（单键）**。只读，无副作用。",
			operationId = "h5app.wxapp.kaquan.vipgrades.uservip")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data=会员状态（四种分支形态，键集见 KaquanFrontUserVipData）；"
								+ "会话/手机号失败 → {data:{message:获取会员信息失败，信息有误,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontUserVipSuccessEnvelopeDoc.class,
													KaquanFrontUserVipBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-holder",
											summary = "持有有效 svip（14 键形态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"vip_grade_id\":2,\"vip_type\":\"svip\","
															+ "\"end_date\":1783526400,\"end_time\":\"2026-07-08\",\"day\":30,\"valid\":true,"
															+ "\"lv_type\":\"svip\",\"is_had_vip\":true,\"is_vip\":true,\"is_open\":true,"
															+ "\"discount\":15,\"grade_name\":\"钻石会员\",\"guide_title\":\"升级享8.5折\","
															+ "\"background_pic_url\":\"https://cdn.example.com/vip.png\"}}"),
									@ExampleObject(
											name = "success-config-only",
											summary = "有配置未持有（9 键形态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"vip_grade_id\":1,\"lv_type\":\"vip\","
															+ "\"grade_name\":\"黄金会员\",\"guide_title\":null,\"background_pic_url\":null,"
															+ "\"discount\":0,\"is_open\":true,\"is_vip\":false,\"is_had_vip\":false}}"),
									@ExampleObject(
											name = "success-no-config",
											summary = "无配置无持有（3 键形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":false,\"is_vip\":false,\"is_had_vip\":false}}"),
									@ExampleObject(
											name = "success-closed",
											summary = "is_open 关闭改写（单键形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"grade_name\":\"\"}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "会话/手机号缺陷（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取会员信息失败，信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/vipgrades/uservip")
	public ResponseEntity<ApiResult<Map<String, Object>>> getUserVipGrade(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawClaims instanceof Map<?, ?>)) {
			throw new ResourceException("获取会员信息失败，信息有误");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = (Map<String, Object>) rawClaims;
		long userId = parsePositiveUserIdFromClaimsForMemberOrThrow(claims);
		long companyId = parsePositiveCompanyIdFromRequestOrThrow(request);
		String mobileStr = resolveH5BuyerMobile(claims, userId, companyId);
		if (!StringUtils.hasText(mobileStr)) {
			throw new ResourceException("获取会员信息失败，信息有误");
		}
		Map<String, Object> vipgrade = vipGradeUserVipGradeGetService.userVipGradeGet(companyId, userId, false);
		if (vipgrade != null && vipgrade.containsKey("is_open")) {
			Object v = vipgrade.get("is_open");
			if (!isVipGradeOpenForUserVipResponse(v)) {
				Map<String, Object> payload = new LinkedHashMap<>();
				payload.put("grade_name", "");
				return ResponseEntity.ok(ApiResult.ok(payload));
			}
		}
		return ResponseEntity.ok(ApiResult.ok(vipgrade));
	}

	@Operation(
			summary = "购买付费会员卡",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 真实 403 Dingo 403001）；"
							+ "claims 缺失/user_id 非正/company 缺陷/手机号三级解析全空 → 嵌入 422 购买信息有误。"
							+ "@FlexibleBody Map + @RequestParam Map：JSON 时 query 铺底、body 同名覆盖，随后 query 逐键 putIfAbsent（**合并值优先，query 仅补缺**）；非 JSON 仅 body。"
							+ "vip_grade_id/card_type 必填（空白 → 422 会员卡购买失败.）；校验链（422）：非 Long/超 Int/查无 → 没有该会员卡；"
							+ "is_disabled → 会员卡已禁用；已 svip 购非 svip → 已购买更高等级会员卡；price_list 无匹配 card_type 档 → 购买失败。"
							+ "副作用（@Transactional）：INSERT kaquan_vip_grade_order（NOTPAY，source_type=sale，price=档 price 元*100 分，手机号加密存储）"
							+ "+ INSERT order_associations（order_class/order_type=memberCard）+ Redis 订单号日序号 + 创建/复用交易单 + **第三方支付统单**。"
							+ "pay_type 缺省 wxpay（小写化）：wxpay → JSAPI 参数（appId/timeStamp/nonceStr/package/signType=MD5/paySign）；"
							+ "adapay/bspay 必传 pay_channel（缺 → 嵌入 400）；alipaymini 需 claims.alipay_user_id（缺 → 400 请在支付宝小程序授权登录）；"
							+ "**其余 17 种支付方式显式拒绝 → 嵌入 400 不支持该支付方式：{pay_type}**；未知 → 不支持该支付方式。"
							+ "adapay/bspay/alipaymini 成功 data=**渠道 SDK 支付参数透传**（payment_params JSON 动态键）+trade_info；"
							+ "0 元单任意通道 → pay_status=true+trade_info。控制器统一追加 pay_fee/total_fee（分）。"
							+ "trade_info 恒 3 键（order_id 字符串/trade_id/trade_source_type=membercard）。",
			operationId = "h5app.wxapp.kaquan.vipgrades.buy",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "购买入参（@FlexibleBody；vip_grade_id/card_type 必填；合并值优先、query putIfAbsent 补缺）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = KaquanFrontVipBuyBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-wxpay",
														summary = "微信 JSAPI（缺省）",
														value = "{\"vip_grade_id\":1,\"card_type\":\"month\"}"),
												@ExampleObject(
														name = "body-adapay",
														summary = "adapay（必传 pay_channel）",
														value = "{\"vip_grade_id\":1,\"card_type\":\"month\",\"pay_type\":\"adapay\",\"pay_channel\":\"wx_lite\",\"distributor_id\":0}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data=支付参数（wxpay JSAPI 9 键 / 0 元 4 键 / 渠道 SDK 动态键+trade_info；均含 pay_fee/total_fee）；"
								+ "支付通道失败 → {data:{message,status_code:400}}；业务失败 → {data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													KaquanFrontVipBuySuccessEnvelopeDoc.class,
													KaquanFrontVipBuyParam400EnvelopeDoc.class,
													KaquanFrontVipBuyBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-wxpay",
											summary = "wxpay JSAPI 支付参数",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"appId\":\"wx1234567890abcdef\",\"timeStamp\":\"1780848000\",\"nonceStr\":\"abc123def456\","
															+ "\"package\":\"prepay_id=wx20261206abc\",\"signType\":\"MD5\",\"paySign\":\"A1B2C3D4E5F6\","
															+ "\"trade_info\":{\"order_id\":\"261206001000010101\",\"trade_id\":\"T2612060001\",\"trade_source_type\":\"membercard\"},"
															+ "\"pay_fee\":990,\"total_fee\":990}}"),
									@ExampleObject(
											name = "success-zero-fee",
											summary = "0 元单（任意通道）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pay_status\":true,"
															+ "\"trade_info\":{\"order_id\":\"261206001000010102\",\"trade_id\":\"T2612060002\",\"trade_source_type\":\"membercard\"},"
															+ "\"pay_fee\":0,\"total_fee\":0}}"),
									@ExampleObject(
											name = "fail-pay-type",
											summary = "不支持的支付方式（嵌入 400）",
											value = "{\"data\":{\"message\":\"不支持该支付方式：alipay\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-channel",
											summary = "adapay 缺渠道（嵌入 400）",
											value = "{\"data\":{\"message\":\"adapay请选择支付渠道\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-higher",
											summary = "已购更高等级（嵌入 422）",
											value = "{\"data\":{\"message\":\"已购买更高等级会员卡\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "必填缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"会员卡购买失败.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "会话/手机号缺陷（嵌入 422）",
											value = "{\"data\":{\"message\":\"购买信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis/第三方网络异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping("/wxapp/vipgrades/buy")
	public ResponseEntity<ApiResult<Map<String, Object>>> buyDataVipGrade(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body,
			@Parameter(hidden = true) @RequestParam Map<String, String> queryParams) {
		Map<String, Object> merged = mergeBuyDataVipGradeInput(request, body);
		queryParams.forEach((k, v) -> merged.putIfAbsent(k, v));

		String vipGradeId = stringTrimmed(merged.get("vip_grade_id"));
		if (!StringUtils.hasText(vipGradeId)) {
			throw new ResourceException("会员卡购买失败.");
		}
		String cardType = stringTrimmed(merged.get("card_type"));
		if (!StringUtils.hasText(cardType)) {
			throw new ResourceException("会员卡购买失败.");
		}

		Map<String, Object> claims = readH5ClaimsOrThrow(request);
		long userId = parsePositiveUserIdFromClaimsOrThrow(claims);
		long companyId = parsePositiveCompanyIdFromRequestOrThrow(request);
		String mobileStr = resolveH5BuyerMobile(claims, userId, companyId);
		if (!StringUtils.hasText(mobileStr)) {
			throw new ResourceException("购买信息有误");
		}

		long distributorId = parseLongFlexible(merged.get("distributor_id"), 0L);

		Map<String, Object> result = vipGradeOrderBuyCreateService.createDataForBuy(
				companyId, userId, mobileStr, vipGradeId, cardType, distributorId);
		if (result == null || result.isEmpty()) {
			throw new ResourceException("购买失败");
		}

		long shopIdFromInput = readShopIdDefaultZero(merged);
		long finalShopId =
				distributorId != 0L
						? vipGradeBuyDistributorShopResolveService.resolveShopId(companyId, distributorId, shopIdFromInput)
						: shopIdFromInput;

		String openId = claims.get("open_id") == null ? "" : String.valueOf(claims.get("open_id")).trim();
		String wxaAppidClaim =
				claims.get("wxapp_appid") == null ? "" : String.valueOf(claims.get("wxapp_appid")).trim();
		String woaAppId = claims.get("woa_appid") == null ? "" : String.valueOf(claims.get("woa_appid")).trim();
		String wxaAppIdForPayment = wxaAppidClaim;

		Object payTypeRaw = merged.get("pay_type");
		String payType =
				payTypeRaw == null || payTypeRaw.toString().trim().isEmpty()
						? "wxpay"
						: payTypeRaw.toString().trim();
		String payTypeLc = payType.toLowerCase(Locale.ROOT);

		int priceFen = intFromResult(result.get("price"));
		int payFeeFen = intFromResult(result.get("total_fee"));
		Object orderIdObj = result.get("order_id");
		if (orderIdObj == null) {
			throw new ResourceException("购买失败");
		}
		String orderId = orderIdObj.toString().trim();

		String title = result.get("title") == null ? "" : String.valueOf(result.get("title")).trim();

		Map<String, Object> data = new LinkedHashMap<>();
		data.put("company_id", companyId);
		data.put("user_id", userId);
		data.put("total_fee", priceFen);
		data.put("pay_fee", payFeeFen);
		data.put("detail", title);
		data.put("body", title);
		data.put("order_id", orderId);
		data.put("mobile", mobileStr);
		data.put("pay_type", payTypeLc);
		data.put("fee_type", result.get("fee_type"));
		data.put("fee_rate", result.get("fee_rate"));
		data.put("fee_symbol", result.get("fee_symbol"));
		data.put("distributor_id", distributorId);
		data.put("shop_id", finalShopId);
		data.put("trade_source_type", "membercard");
		Object returnUrl = merged.get("return_url");
		data.put("return_url", returnUrl == null ? "" : String.valueOf(returnUrl).trim());
		data.put("open_id", openId);
		data.put("wxa_appid", wxaAppIdForPayment);
		data.put("authorizer_appid", woaAppId);

		if (ADAPAY_BSPAY.contains(payTypeLc)) {
			Object payChannelRaw = merged.get("pay_channel");
			String payChannel = payChannelRaw == null ? "" : payChannelRaw.toString().trim();
			if (!StringUtils.hasText(payChannel)) {
				throw new BadRequestException(payTypeLc + "请选择支付渠道");
			}
			data.put("pay_channel", payChannel);
		}

		if ("alipaymini".equals(payTypeLc)) {
			Object ali = claims.get("alipay_user_id");
			if (ali == null || ali.toString().trim().isEmpty()) {
				throw new BadRequestException("请在支付宝小程序授权登录");
			}
			data.put("alipay_user_id", ali.toString().trim());
		}

		Map<String, Object> payResult =
				vipGradeMembercardPaymentOrchestratorService.pay(woaAppId, wxaAppIdForPayment, data, false);
		payResult.put("pay_fee", data.get("pay_fee"));
		payResult.put("total_fee", data.get("total_fee"));
		return ResponseEntity.ok(ApiResult.ok(payResult));
	}

	@Operation(
			summary = "会员等级列表",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth 覆盖类级 @FrontAuth**（security=[]；匿名可访问但须解析 company_id）。公司解析链（FrontNoAuthInterceptor）："
							+ "Bearer H5 JWT（不检查 disabled，无效静默降级匿名）→ query appid / header authorizer-appid → 固定系统公司 → query company_id → Origin 域名；"
							+ "全失败或 company 属性非正 → 类级 unauthorized=true → **真实 401 Dingo 401001**（固定文案）。"
							+ "**无业务入参**；查询：仅 is_disabled=false 付费等级，created 升序前 100 条（toRowMap 15 键，无券包摘要）。"
							+ "**price_list 过滤**：非空列表时仅保留 price 真值项（Boolean true/数值非 0 非 NaN/字符串非空非 0；其余剔除）——区别 /wxapp/membercard/grades 不过滤。"
							+ "**data 直接为行数组**（无包裹对象；无等级 → []）。只读，无副作用；无业务 400/422 分支。",
			operationId = "h5app.wxapp.kaquan.vipgrades.list",
			parameters = {
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "匿名公司解析①：小程序授权方 appid（缺省读 header authorizer-appid；有值查不到公司 → 401）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "匿名公司解析③：公司 id 兜底（正整数；appid 与固定系统公司均未命中时读取）", example = "38",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult **data=行数组**（15 键行，example 节选；price_list 已过滤零价格项；无等级 → []）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = KaquanFrontVipGradeListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"vip_grade_id\":1,\"company_id\":38,"
															+ "\"grade_name\":\"黄金会员\",\"lv_type\":\"vip\",\"default_grade\":false,\"is_disabled\":false,"
															+ "\"background_pic_url\":null,\"description\":null,"
															+ "\"price_list\":[{\"name\":\"month\",\"price\":9.9,\"day\":30,\"desc\":\"月度卡\"}],"
															+ "\"privileges\":{\"discount\":0,\"discount_desc\":\"10\"},"
															+ "\"created\":1780848000,\"updated\":1780848000,\"guide_title\":null,\"is_default\":false,\"external_id\":\"\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无等级（空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析全失败直写，或方法内 company 属性缺陷 → 类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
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
	@FrontNoAuth
	@GetMapping(value = "/wxapp/vipgrades/list", name = "会员等级列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> listDataVipGrade(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parsePositiveCompanyIdForH5FrontNoAuthList(request);
		List<Map<String, Object>> rows = loadWxappVipGradeRows(companyId);
		return ResponseEntity.ok(ApiResult.ok(rows));
	}

	@Operation(
			summary = "会员等级列表(newlist)",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth 覆盖类级 @FrontAuth**（security=[]）。公司解析链同 /wxapp/vipgrades/list"
							+ "（Bearer JWT 不检查 disabled → appid/authorizer-appid → 固定系统公司 → query company_id → Origin；全失败 → 真实 401 Dingo 401001）。"
							+ "**无业务入参**；行查询与过滤同 list（仅未禁用 created 升序前 100，15 键行，price_list 真值过滤）。"
							+ "**区别 list：data={list,cur} 包裹**——cur=公司默认币种（toCurResponseMap snake_case 8 键，null 省略，rate 整数值输出 JSON 整数；无币种行 → {}）。"
							+ "无等级 → list=[]（cur 仍返回）。只读，无副作用；无业务 400/422 分支。",
			operationId = "h5app.wxapp.kaquan.vipgrades.newlist",
			parameters = {
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "匿名公司解析①：小程序授权方 appid（缺省读 header authorizer-appid；有值查不到公司 → 401）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "匿名公司解析③：公司 id 兜底（正整数；appid 与固定系统公司均未命中时读取）", example = "38",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={list,cur}（15 键行 example 节选；无等级 list=[]、cur 仍返回）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = KaquanFrontVipGradeNewlistSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"vip_grade_id\":1,\"company_id\":38,"
															+ "\"grade_name\":\"黄金会员\",\"lv_type\":\"vip\",\"default_grade\":false,\"is_disabled\":false,"
															+ "\"price_list\":[{\"name\":\"month\",\"price\":9.9,\"day\":30,\"desc\":\"月度卡\"}],"
															+ "\"privileges\":{\"discount\":0,\"discount_desc\":\"10\"},"
															+ "\"created\":1780848000,\"updated\":1780848000,\"is_default\":false,\"external_id\":\"\"}],"
															+ "\"cur\":{\"id\":1,\"company_id\":38,\"currency\":\"CNY\",\"title\":\"中国人民币\","
															+ "\"symbol\":\"￥\",\"rate\":1,\"is_default\":true,\"use_platform\":\"normal\"}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无等级（list=[]，cur 仍返回）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],"
															+ "\"cur\":{\"company_id\":38,\"currency\":\"CNY\",\"symbol\":\"￥\",\"rate\":1,\"is_default\":true}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析全失败直写，或方法内 company 属性缺陷 → 类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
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
	@FrontNoAuth
	@GetMapping(value = "/wxapp/vipgrades/newlist", name = "会员等级列表(newlist)")
	public ResponseEntity<ApiResult<Map<String, Object>>> listDataVipGradeNewlist(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parsePositiveCompanyIdForH5FrontNoAuthList(request);
		List<Map<String, Object>> rows = loadWxappVipGradeRows(companyId);
		CurrencyExchangeRate curEntity = companyDefaultCurrencyService.getCur(companyId);
		Map<String, Object> curMap = companyDefaultCurrencyService.toCurResponseMap(curEntity);
		LinkedHashMap<String, Object> payload = new LinkedHashMap<>();
		payload.put("list", rows);
		payload.put("cur", curMap);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	private List<Map<String, Object>> loadWxappVipGradeRows(long companyId) {
		List<Map<String, Object>> rows = vipGradeListQueryService.listVipGradesForWxappMembercardGrades(companyId);
		applyVipGradePriceListFilter(rows);
		return rows;
	}

	@Operation(
			summary = "获取会员卡等级聚合",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth 覆盖类级 @FrontAuth**（security=[]；匿名可访问但须解析 company_id）。公司解析链（FrontNoAuthInterceptor）："
							+ "Bearer H5 JWT（不检查 disabled，无效静默降级匿名）→ query appid / header authorizer-appid → 固定系统公司 → query company_id → Origin 域名；"
							+ "全失败或 company 属性非正 → 类级 unauthorized=true → **真实 401 Dingo 401001**（固定文案）。"
							+ "**无业务入参**；登录态可选：claims.user_id>0 → data 追加 total_consumption（Redis totalConsumption:sha1(userId)，**分** BigDecimal，无值/非法 → 0）；匿名无本键。"
							+ "member_card_list：全部等级（buildBaseGradeRow 13 键 + default_grade 布尔/crm_open 恒 \"false\"/voucher_package 券包摘要 5 键；"
							+ "**isMemberCount=false 无 member_count**；promotion_condition/privileges JSON 解析 null/空白/非法 → null；zh-CN 多语言覆盖；按 total_consumption 升序）。"
							+ "vip_grade_list：仅未禁用付费等级（created 升序前 100 条，toRowMap 15 键**无券包摘要**；price_list/privileges JSON 解析；"
							+ "**不做零价格过滤**，区别 /wxapp/vipgrades/list、/newlist）。只读 DB+Redis，无副作用；无业务 400/422 分支。",
			operationId = "h5app.wxapp.kaquan.membercard.grades.get",
			parameters = {
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "匿名公司解析①：小程序授权方 appid（缺省读 header authorizer-appid；有值查不到公司 → 401）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "匿名公司解析③：公司 id 兜底（正整数；appid 与固定系统公司均未命中时读取）", example = "38",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={member_card_list,vip_grade_list[,total_consumption]}（行键集见 KaquanFrontMemberCardGradeRow/KaquanFrontVipGradeRow；example 节选）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = KaquanFrontMembercardGradesSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-anonymous",
											summary = "匿名（无 total_consumption 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"member_card_list\":[{\"company_id\":\"38\",\"grade_id\":1,\"grade_name\":\"普通会员\","
															+ "\"background_pic_url\":null,\"grade_background\":null,"
															+ "\"promotion_condition\":{\"total_consumption\":0},"
															+ "\"privileges\":{\"discount\":0,\"discount_desc\":\"10\"},"
															+ "\"created\":1780848000,\"updated\":1780848000,\"third_data\":null,\"external_id\":null,"
															+ "\"description\":null,\"dm_grade_code\":null,\"default_grade\":true,\"crm_open\":\"false\","
															+ "\"voucher_package\":[{\"package_id\":5,\"title\":\"新人券包\",\"package_describe\":\"注册礼\",\"limit_count\":1,\"get_num\":10}]}],"
															+ "\"vip_grade_list\":[{\"vip_grade_id\":1,\"company_id\":38,\"grade_name\":\"黄金会员\",\"lv_type\":\"vip\","
															+ "\"default_grade\":false,\"is_disabled\":false,\"background_pic_url\":null,\"description\":null,"
															+ "\"price_list\":[{\"name\":\"month\",\"price\":9.9}],"
															+ "\"privileges\":{\"discount\":0,\"discount_desc\":\"10\"},"
															+ "\"created\":1780848000,\"updated\":1780848000,\"guide_title\":null,\"is_default\":false,\"external_id\":\"\"}]}}"),
									@ExampleObject(
											name = "success-logged-in",
											summary = "登录态（追加累计消费，分；列表节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"member_card_list\":[],\"vip_grade_list\":[],\"total_consumption\":10000}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无等级配置（匿名）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"member_card_list\":[],\"vip_grade_list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析全失败直写，或方法内 company 属性缺陷 → 类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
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
	@FrontNoAuth
	@GetMapping("/wxapp/membercard/grades")
	public ResponseEntity<ApiResult<Map<String, Object>>> getGradeList(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parsePositiveCompanyIdForH5FrontNoAuthList(request);
		LinkedHashMap<String, Object> result = new LinkedHashMap<>();
		result.put("member_card_list", memberCardGradeQueryService.getGradeListByCompanyId(companyId, false));
		result.put("vip_grade_list", vipGradeListQueryService.listVipGradesForWxappMembercardGrades(companyId));
		Long uid = parseOptionalPositiveUserIdFromRequest(request);
		if (uid != null) {
			result.put("total_consumption", memberTotalConsumptionReadService.getTotalConsumption(uid));
		}
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static void applyVipGradePriceListFilter(List<Map<String, Object>> rows) {
		if (rows == null) {
			return;
		}
		for (Map<String, Object> list : rows) {
			if (list == null) {
				continue;
			}
			Object pl = list.get("price_list");
			if (pl == null) {
				continue;
			}
			if (!(pl instanceof List<?> priceListRaw)) {
				continue;
			}
			if (priceListRaw.isEmpty()) {
				continue;
			}
			List<Map<String, Object>> pricelist = new ArrayList<>();
			for (Object elem : priceListRaw) {
				if (!(elem instanceof Map<?, ?> em)) {
					continue;
				}
				@SuppressWarnings("unchecked")
				Map<String, Object> item = (Map<String, Object>) em;
				if (isTruthyPriceListPriceValue(item.get("price"))) {
					pricelist.add(item);
				}
			}
			list.put("price_list", pricelist);
		}
	}

	private static boolean isTruthyPriceListPriceValue(Object price) {
		if (price == null) {
			return false;
		}
		if (price instanceof Boolean b) {
			return b;
		}
		if (price instanceof Number n) {
			double d = n.doubleValue();
			return d != 0.0d && !Double.isNaN(d);
		}
		if (price instanceof String s) {
			if (s.isEmpty()) {
				return false;
			}
			return !"0".equals(s);
		}
		return true;
	}

	private static long parsePositiveCompanyIdForH5FrontNoAuthList(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
			}
		} else {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		return companyId;
	}

	private static Long parseOptionalPositiveUserIdFromRequest(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawClaims instanceof Map<?, ?> cm)) {
			return null;
		}
		Object raw = cm.get("user_id");
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			long v = n.longValue();
			return v > 0L ? v : null;
		}
		String s = raw.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			return null;
		}
		try {
			long v = Long.parseLong(s);
			return v > 0L ? v : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static Map<String, Object> mergeBuyDataVipGradeInput(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static long readShopIdDefaultZero(Map<String, Object> merged) {
		if (!merged.containsKey("shop_id")) {
			return 0L;
		}
		Object v = merged.get("shop_id");
		if (v == null) {
			return 0L;
		}
		return parseLongFlexible(v, 0L);
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5ClaimsOrThrow(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawClaims instanceof Map<?, ?>)) {
			throw new ResourceException("购买信息有误");
		}
		return (Map<String, Object>) rawClaims;
	}

	private static long parsePositiveUserIdFromClaimsOrThrow(Map<String, Object> claims) {
		Object claimUid = claims.get("user_id");
		if (claimUid == null || !h5UserIdTruthy(claimUid)) {
			throw new ResourceException("购买信息有误");
		}
		long userId = parseLongFlexible(claimUid, 0L);
		if (userId <= 0L) {
			throw new ResourceException("购买信息有误");
		}
		return userId;
	}

	private static long parsePositiveUserIdFromClaimsForMemberOrThrow(Map<String, Object> claims) {
		Object claimUid = claims.get("user_id");
		if (claimUid == null || !h5UserIdTruthy(claimUid)) {
			throw new ResourceException("获取会员信息失败，信息有误");
		}
		long userId = parseLongFlexible(claimUid, 0L);
		if (userId <= 0L) {
			throw new ResourceException("获取会员信息失败，信息有误");
		}
		return userId;
	}

	private static boolean isVipGradeOpenForUserVipResponse(Object v) {
		if (Boolean.TRUE.equals(v)) {
			return true;
		}
		return v instanceof Number n && n.intValue() == 1;
	}

	private static long parsePositiveCompanyIdFromRequestOrThrow(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && !s.isBlank()) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new ResourceException("购买信息有误");
			}
		} else {
			throw new ResourceException("购买信息有误");
		}
		if (companyId <= 0L) {
			throw new ResourceException("购买信息有误");
		}
		return companyId;
	}

	private static boolean h5UserIdTruthy(Object raw) {
		if (raw == null) {
			return false;
		}
		if (raw instanceof Number n) {
			return n.longValue() > 0L;
		}
		String s = raw.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			return false;
		}
		try {
			return Long.parseLong(s) > 0L;
		} catch (NumberFormatException e) {
			return true;
		}
	}

	private static long parseLongFlexible(Object raw, long defaultVal) {
		if (raw == null) {
			return defaultVal;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(raw.toString().trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	private static String stringTrimmed(Object o) {
		return o == null ? "" : o.toString().trim();
	}

	private static int intFromResult(Object o) {
		if (o == null) {
			return 0;
		}
		if (o instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(o.toString().trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private String resolveH5BuyerMobile(Map<String, Object> claims, long userId, long companyId) {
		Object mobileClaim = claims.get("mobile");
		if (mobileClaim != null) {
			String fromClaim = String.valueOf(mobileClaim).trim();
			if (StringUtils.hasText(fromClaim)) {
				return fromClaim;
			}
		}
		Map<String, Object> info = memberAccountService.getMemberInfo(userId, companyId);
		Object region = info.get("region_mobile");
		if (region != null) {
			String s = String.valueOf(region).trim();
			if (StringUtils.hasText(s)) {
				return s;
			}
		}
		Object storedMobile = info.get("mobile");
		if (storedMobile != null) {
			String s = String.valueOf(storedMobile).trim();
			if (StringUtils.hasText(s)) {
				return s;
			}
		}
		return "";
	}
}
