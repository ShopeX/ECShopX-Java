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

package cn.shopex.ecshopx.deposit.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.deposit.service.DepositWxappMemberRechargeService;
import cn.shopex.ecshopx.deposit.service.RechargeAgreementReadService;
import cn.shopex.ecshopx.deposit.service.RechargeRuleListService;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositRechargeBodyDoc;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositRechargeNewBodyDoc;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositRechargeAgreementSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositRechargeRuleListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositRechargeCompany400EnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositRechargeNewSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositRechargeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositRechargeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositRechargePayFailEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositFrontServerErrorEnvelopeDoc;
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
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@FrontAuth
@DingoResponse(
    resource = DingoResponse.ResourceStyle.DINGO,
    badRequest = DingoResponse.BadRequestStyle.DINGO_400,
    unauthorized = true
)
@Tag(name = "H5-预存款充值", description = "会员预存款充值下单/充值规则/充值协议（deposit recharge front）")
@RestController("depositRechargeFrontV1")
@RequestMapping("/api/v1/h5app")
public class RechargeController {

	private final DepositWxappMemberRechargeService depositWxappMemberRechargeService;
	private final H5BearerJwtClaimsService h5BearerJwtClaimsService;
	private final RechargeAgreementReadService rechargeAgreementReadService;
	private final RechargeRuleListService rechargeRuleListService;

	public RechargeController(
			DepositWxappMemberRechargeService depositWxappMemberRechargeService,
			H5BearerJwtClaimsService h5BearerJwtClaimsService,
			RechargeAgreementReadService rechargeAgreementReadService,
			RechargeRuleListService rechargeRuleListService) {
		this.depositWxappMemberRechargeService = depositWxappMemberRechargeService;
		this.h5BearerJwtClaimsService = h5BearerJwtClaimsService;
		this.rechargeAgreementReadService = rechargeAgreementReadService;
		this.rechargeRuleListService = rechargeRuleListService;
	}

	@Operation(
			summary = "预存款充值",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / disabled 403 Dingo "
					+ "403001）；方法内再次 verify（含 token 黑名单/company_id 正整数校验）失败 → 401 Dingo 401001；claims.d"
					+ "isabled → **真实 401 Dingo 401002**。**双通道**：JSON CT → query 非空首值 + body putAll 覆盖；"
					+ "非 JSON CT → resolver 已折叠的 query/form（required=false 非法 JSON/空体被吞）。client_ip 由 X-"
					+ "Forwarded-For 首段/RemoteAddr 强制覆写。**total_fee 分**（BigDecimal 截断；缺失/非法/≤0 → 嵌入 422"
					+ "）。pay_type 缺省 wxpay：wxpay* → 微信统一下单（wxpayh5→MWEB 返回 mweb_url / wxpaypc→NATIVE 返回"
					+ " code_url / 其他→JSAPI 客户端参数 7 键；wxpayapp 亦走 JSAPI 形态）；alipaymini 需 claims.alipay_"
					+ "user_id 否则嵌入 400；其余值仅落库返回 trade_info。身份/金额/货币/落库校验失败 → 嵌入 422（五种文案）；支付配置缺失/微信下单失"
					+ "败 → 嵌入 400（DINGO_400，**微信 err_code_des/return_msg 原文透传**）。**副作用**：插入 deposit_tra"
					+ "de（NOTPAY，money=金额×默认货币汇率四舍五入；getCur 无默认货币时 INSERT 初始化）；微信通道出站 unifiedorder。金额按 "
					+ "company+money 匹配充值规则落 recharge_rule_id。",
			operationId = "h5app.wxapp.deposit.recharge",
			parameters = {
				@Parameter(name = "total_fee", in = ParameterIn.QUERY,
						description = "充值金额分（双通道：JSON body 同名键优先；缺失/非法/≤0 → 嵌入 422）", example = "2000", schema = @Schema(type = "string")),
				@Parameter(name = "pay_type", in = ParameterIn.QUERY,
						description = "支付方式（双通道；缺省 wxpay；wxpayh5/wxpaypc/wxpayapp/alipaymini 等见描述）", example = "wxpay", schema = @Schema(type = "string")),
				@Parameter(name = "shop_id", in = ParameterIn.QUERY,
						description = "门店 id（双通道；缺省/空白 → 0）", example = "10", schema = @Schema(type = "string")),
				@Parameter(name = "shop_name", in = ParameterIn.QUERY,
						description = "门店名称（双通道；拼进微信下单 body）", example = "示例门店", schema = @Schema(type = "string")),
				@Parameter(name = "detail", in = ParameterIn.QUERY,
						description = "交易详情（双通道；透传微信 detail）", example = "预存款充值", schema = @Schema(type = "string")),
				@Parameter(name = "X-Forwarded-For", in = ParameterIn.HEADER,
						description = "鉴权隐含：客户端 IP 来源（首段；无则 RemoteAddr；覆写 merged.client_ip）", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "JSON body 可选（required=false，非法 JSON/空体被吞回落 query/form）；五键与 query 等价、body 优先",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DepositRechargeBodyDoc.class),
											examples =
													@ExampleObject(
															name = "recharge-body",
															summary = "微信小程序充值 20 元",
															value = "{\"total_fee\":\"2000\",\"pay_type\":\"wxpay\",\"shop_id\":\"10\",\"shop_name\":\"示例门店\""
											+ ",\"detail\":\"预存款充值\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 四分支（JSAPI/APP 7 键 / MWEB mweb_url / NATIVE code_url / 非微信仅 trade_info）。业务失败：data.status_code=422（商户ID必填 / 用户ID必填 / 请填写正确的充值金额 / 默认货币初始化失败 / 添加失败）或 400（请在支付宝小程序授权登录 / 不支持支付服务，请联系商家 / 支付失败 / 微信 err_code_des/return_msg 原文）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositRechargeSuccessEnvelopeDoc.class,
													DepositRechargeBizFailEnvelopeDoc.class,
													DepositRechargePayFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-jsapi",
											summary = "微信 JSAPI/APP（7 键客户端参数）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"appId\":\"wxmini_appid\",\"timeStamp\":\"1"
											+ "767157200\",\"nonceStr\":\"aB3dE5fG7hI9jK1lM3nO5pQ7rS9tU1vW\",\"package\":\"prepay_id=pr"
											+ "epay_abc\",\"signType\":\"MD5\",\"paySign\":\"C380BEC2BFD727A4B6845133519F3AD6\",\"trade"
											+ "_info\":{\"order_id\":\"CZ123\",\"trade_id\":\"CZ123\"}}}"),
									@ExampleObject(
											name = "success-mweb",
											summary = "微信 H5（wxpayh5）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"mweb_url\":\"https://wx.tenpay.com/cgi-bin"
											+ "/mweb?t=1\",\"trade_info\":{\"order_id\":\"CZ123\",\"trade_id\":\"CZ123\"}}}"),
									@ExampleObject(
											name = "success-native",
											summary = "微信扫码（wxpaypc）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"code_url\":\"weixin://wxpay/bizpayurl?pr=a"
											+ "bc\",\"trade_info\":{\"order_id\":\"CZ123\",\"trade_id\":\"CZ123\"}}}"),
									@ExampleObject(
											name = "success-trade-only",
											summary = "非微信通道（仅落库）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"trade_info\":{\"order_id\":\"CZ123\",\"tra"
											+ "de_id\":\"CZ123\"}}}"),
									@ExampleObject(
											name = "fail-money",
											summary = "total_fee 缺失/非法/≤0（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写正确的充值金额\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-user",
											summary = "claims.user_id 缺失/非 Long（嵌入 422）",
											value = "{\"data\":{\"message\":\"用户ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-alipay-auth",
											summary = "alipaymini 未授权（嵌入 400）",
											value = "{\"data\":{\"message\":\"请在支付宝小程序授权登录\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-pay-config",
											summary = "微信支付配置缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"不支持支付服务，请联系商家\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-wx-err",
											summary = "微信下单失败（err_code_des 原文透传，测试样例）",
											value = "{\"data\":{\"message\":\"商户订单号重复，但下单参数 notify_url 不一致。请检查并确保使用唯一的商户订单号以及一致的下单参数，避免重复提交。"
											+ "\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify 失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DepositFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002，真实 401 非 403）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DepositFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis/微信 HTTP 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DepositFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping("/wxapp/deposit/recharge")
	public ResponseEntity<ApiResult<Map<String, Object>>> recharge(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("Unable to authenticate user."));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		merged.put("client_ip", clientIp(request));
		Map<String, Object> data = depositWxappMemberRechargeService.recharge(claims, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "预存款充值（新）",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / disabled 403 Dingo "
					+ "403001）；方法内再次 verify 失败 → 401 Dingo 401001；claims.disabled → **真实 401 Dingo 4010"
					+ "02**。双通道同 recharge（JSON CT query+body 覆盖；非 JSON CT resolver 折叠；required=false 非法"
					+ " JSON/空体被吞）。**与 recharge 差异**：pay_type/detail 按 containsKey 判缺省（pay_type 缺键 → wx"
					+ "payh5、键在值 null → null、任意 JSON 类型原样回显；detail 缺键 → 充值储值）；**不覆写 client_ip、不调用微信下单、无"
					+ " alipaymini 校验、无支付嵌入 400 面**。total_fee 分（BigDecimal 截断；缺键/null/非法/≤0 → 嵌入 422）。身"
					+ "份/金额/货币/落库失败 → 嵌入 422（五种文案同 recharge）。data 恒 3 键（order_id/pay_type 原始回显/order_ty"
					+ "pe=recharge）。**副作用**：插入 deposit_trade（NOTPAY，money=金额×默认货币汇率；getCur 无默认货币时 INSER"
					+ "T 初始化）。",
			operationId = "h5app.wxapp.deposit.recharge_new",
			parameters = {
				@Parameter(name = "total_fee", in = ParameterIn.QUERY,
						description = "充值金额分（双通道：JSON body 同名键优先；缺键/null/非法/≤0 → 嵌入 422）", example = "2000", schema = @Schema(type = "string")),
				@Parameter(name = "pay_type", in = ParameterIn.QUERY,
						description = "支付方式（双通道；仅落库+原样回显不下单；缺键 → wxpayh5；JSON body 可传 null/任意类型）", example = "wxpayh5", schema = @Schema(type = "string")),
				@Parameter(name = "shop_id", in = ParameterIn.QUERY,
						description = "门店 id（双通道；缺省/空白 → 0）", example = "10", schema = @Schema(type = "string")),
				@Parameter(name = "shop_name", in = ParameterIn.QUERY,
						description = "门店名称（双通道；空白落库 null）", example = "示例门店", schema = @Schema(type = "string")),
				@Parameter(name = "detail", in = ParameterIn.QUERY,
						description = "交易详情（双通道；缺键 → 充值储值）", example = "充值储值", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "JSON body 可选（required=false，非法 JSON/空体被吞回落 query/form）；五键与 query 等价、body 优先；pay_type 支持 null/任意 JSON 类型",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DepositRechargeNewBodyDoc.class),
											examples =
													@ExampleObject(
															name = "recharge-new-body",
															summary = "H5 充值 20 元",
															value = "{\"total_fee\":\"2000\",\"pay_type\":\"wxpayh5\",\"shop_id\":\"10\",\"shop_name\":\"示例门店"
											+ "\",\"detail\":\"充值储值\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 3 键（order_id/pay_type 原始回显/order_type=recharge）。业务失败：data.status_code=422（商户ID必填 / 用户ID必填 / 请填写正确的充值金额 / 默认货币初始化失败 / 添加失败）。无支付 400 面。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositRechargeNewSuccessEnvelopeDoc.class,
													DepositRechargeBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "落库成功（缺省 pay_type=wxpayh5）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":\"CZ123\",\"pay_type\":\"wxpayh"
											+ "5\",\"order_type\":\"recharge\"}}"),
									@ExampleObject(
											name = "success-paytype-null",
											summary = "body pay_type:null（原样回显 null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":\"CZ123\",\"pay_type\":null,\"o"
											+ "rder_type\":\"recharge\"}}"),
									@ExampleObject(
											name = "fail-money",
											summary = "total_fee 缺键/null/非法/≤0（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写正确的充值金额\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-user",
											summary = "claims.user_id 缺失/非 Long（嵌入 422）",
											value = "{\"data\":{\"message\":\"用户ID必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify 失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DepositFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002，真实 401 非 403）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DepositFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DepositFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping("/wxapp/deposit/recharge_new")
	public ResponseEntity<ApiResult<Map<String, Object>>> rechargeNew(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("Unable to authenticate user."));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = depositWxappMemberRechargeService.rechargeNew(claims, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取充值规则列表",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / disabled 403 Dingo "
					+ "403001）；方法内再次 verify 失败 → 401 Dingo 401001；claims.disabled → **真实 401 Dingo 4010"
					+ "02**。claims.company_id 缺失/空白/非 Long/≤0 → HTTP 200 嵌入 400「缺少企业信息」（DINGO_400）。查询固定"
					+ " JWT company_id，create_time DESC；page 缺省 1、pageSize 缺省 20（非正整数/非法 → 缺省，**无上限**）。"
					+ "data={total_count,list}，行恒 6 键 **camelCase**（id Integer；**money 分→元 2 位小数 HALF_U"
					+ "P**，DB null/空白 → null；ruleType gift/money/point；ruleData money/point 非负整数字符串）。只读"
					+ "无副作用。",
			operationId = "h5app.wxapp.deposit.rechargerules",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（正整数；缺省/非法/≤0 → 1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（正整数；缺省/非法/≤0 → 20；无上限）", example = "20", schema = @Schema(type = "integer", defaultValue = "20"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行 6 键 camelCase，money 元）。业务失败：data.status_code=400（缺少企业信息，DINGO_400）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositRechargeRuleListSuccessEnvelopeDoc.class,
													DepositRechargeCompany400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "规则一页（6 键行，money 元）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":3,\"comp"
											+ "anyId\":\"11\",\"money\":\"100.00\",\"ruleType\":\"money\",\"ruleData\":\"1000\",\"creat"
											+ "eTime\":\"2026-01-01 12:00:00\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无规则（空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "claims.company_id 缺陷（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少企业信息\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify 失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DepositFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002，真实 401 非 403）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DepositFrontDisabled403EnvelopeDoc.class),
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
								schema = @Schema(implementation = DepositFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/deposit/rechargerules")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRechargeRuleList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("Unable to authenticate user."));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}
		long companyId = requireCompanyIdFromClaims(claims);
		int pageSize = parsePositiveIntQuery(request, "pageSize", 20);
		int page = parsePositiveIntQuery(request, "page", 1);
		Map<String, Object> payload =
				rechargeRuleListService.getRechargeRuleListPageForWxapp(String.valueOf(companyId), pageSize, page);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "获取充值协议",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / disabled 403 Dingo "
					+ "403001）；方法内再次 verify 失败 → 401 Dingo 401001；claims.disabled → **真实 401 Dingo 4010"
					+ "02**。claims.company_id 缺失/空白/非 Long/≤0 → BadRequestException → HTTP 200 嵌入 400「缺"
					+ "少企业信息」（DINGO_400）。**无业务入参**。**data 二态**：deposit_recharge_agreement 按 company_id "
					+ "主键命中 → {company_id,content} 2 键字符串；无行 → **空数组 []**。只读无副作用。",
			operationId = "h5app.wxapp.deposit.recharge.agreement")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 二态（命中 {company_id,content} / 无行 []）。业务失败：data.status_code=400（缺少企业信息，DINGO_400）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositRechargeAgreementSuccessEnvelopeDoc.class,
													DepositRechargeCompany400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中协议（2 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":\"11\",\"content\":\"<p>充值协议内"
											+ "容</p>\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无协议（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-company",
											summary = "claims.company_id 缺陷（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少企业信息\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify 失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DepositFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002，真实 401 非 403）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DepositFrontDisabled403EnvelopeDoc.class),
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
								schema = @Schema(implementation = DepositFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/deposit/recharge/agreement")
	public ResponseEntity<ApiResult<Object>> getRechargeAgreementByCompanyId(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("Unable to authenticate user."));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}
		long companyId = requireCompanyIdFromClaims(claims);
		Object payload = rechargeAgreementReadService.getAgreementPayload(companyId);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	private long requireCompanyIdFromClaims(Map<String, Object> claims) {
		Object raw = claims.get("company_id");
		if (raw == null) {
			throw new BadRequestException("缺少企业信息");
		}
		String trimmed = raw.toString().trim();
		if (!StringUtils.hasText(trimmed)) {
			throw new BadRequestException("缺少企业信息");
		}
		try {
			long id = Long.parseLong(trimmed);
			if (id <= 0) {
				throw new BadRequestException("缺少企业信息");
			}
			return id;
		} catch (NumberFormatException ex) {
			throw new BadRequestException("缺少企业信息");
		}
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMap(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			int comma = xff.indexOf(',');
			return comma > 0 ? xff.substring(0, comma).trim() : xff.trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}

	private static boolean isAccountDisabled(Object v) {
		if (v == null) {
			return false;
		}
		if (Boolean.TRUE.equals(v)) {
			return true;
		}
		String s = v.toString().trim();
		return "1".equals(s) || "true".equalsIgnoreCase(s);
	}

	private static int parsePositiveIntQuery(HttpServletRequest request, String name, int defaultValue) {
		String v = request.getParameter(name);
		if (v == null || v.isEmpty()) {
			return defaultValue;
		}
		try {
			int n = Integer.parseInt(String.valueOf(v).trim());
			return n > 0 ? n : defaultValue;
		} catch (NumberFormatException e) {
			return defaultValue;
		}
	}
}
