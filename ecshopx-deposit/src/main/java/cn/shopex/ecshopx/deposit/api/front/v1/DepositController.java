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
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.deposit.service.DepositTradeListService;
import cn.shopex.ecshopx.deposit.service.UserDepositBalanceReadService;
import cn.shopex.ecshopx.deposit.service.WxappDepositToPointService;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositTradeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositToPointBodyDoc;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositToPointSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositToPointBizFailEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.front.v1.doc.DepositClaimsFailEnvelopeDoc;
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

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-预存款", description = "会员预存款余额/流水/转积分（deposit front）")
@RestController("depositDepositFrontV1")
@RequestMapping("/api/v1/h5app")
public class DepositController {

	private final WxappDepositToPointService wxappDepositToPointService;
	private final H5BearerJwtClaimsService h5BearerJwtClaimsService;
	private final UserDepositBalanceReadService userDepositBalanceReadService;
	private final DepositTradeListService depositTradeListService;

	public DepositController(
			WxappDepositToPointService wxappDepositToPointService,
			H5BearerJwtClaimsService h5BearerJwtClaimsService,
			UserDepositBalanceReadService userDepositBalanceReadService,
			DepositTradeListService depositTradeListService) {
		this.wxappDepositToPointService = wxappDepositToPointService;
		this.h5BearerJwtClaimsService = h5BearerJwtClaimsService;
		this.userDepositBalanceReadService = userDepositBalanceReadService;
		this.depositTradeListService = depositTradeListService;
	}

	@Operation(
			summary = "获取预存款流水列表",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / disabled 403 Dingo "
					+ "403001）；方法内再次 verify（含 token 黑名单/company_id 正整数校验）失败 → 401 Dingo 401001；claims.d"
					+ "isabled → **真实 401 Dingo 401002「该账号已被禁用.」**。claims.company_id/user_id 缺陷 → HTTP "
					+ "200 嵌入 422（商户ID必填 / 用户ID必填）。查询固定 JWT company_id+user_id + trade_status=SUCCESS；*"
					+ "*outin_type 非枚举校验**：outcome → trade_type=consume，其他非空值 → trade_type!=consume，空白 "
					+ "→ 不过滤。page 缺省 1、pageSize 缺省 20（非正整数/非法 → 缺省，**无上限**）。time_start DESC。data={total"
					+ "_count,list}，行恒 25 键 **camelCase**（money/curPayFee 字符串分；curFeeRate Double；**mobi"
					+ "le 解密后明文**）。只读无副作用。",
			operationId = "h5app.wxapp.deposit.list",
			parameters = {
				@Parameter(name = "outin_type", in = ParameterIn.QUERY,
						description = "收支过滤（outcome → 仅消费 consume；其他非空值 → 排除消费；空白 → 全部；无枚举校验）", example = "outcome", schema = @Schema(type = "string")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（正整数；缺省/非法/≤0 → 1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（正整数；缺省/非法/≤0 → 20；无上限）", example = "20", schema = @Schema(type = "integer", defaultValue = "20"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行 25 键 camelCase）。业务失败：data.status_code=422（商户ID必填 / 用户ID必填）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositTradeListSuccessEnvelopeDoc.class,
													DepositClaimsFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "流水一页（25 键行）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"depositTradeI"
											+ "d\":\"DT202601010001\",\"companyId\":\"11\",\"memberCardCode\":\"M17356896000001234\",\""
											+ "shopId\":\"10\",\"shopName\":\"示例门店\",\"userId\":\"101\",\"mobile\":\"13800138000\",\"op"
											+ "enId\":\"open-1\",\"money\":\"5000\",\"tradeType\":\"recharge\",\"authorizerAppid\":\"wx"
											+ "1234567890abcdef\",\"wxaAppid\":\"wxabcdef1234567890\",\"detail\":\"预存款充值\",\"timeStart"
											+ "\":\"2026-01-01 12:00:00\",\"timeExpire\":\"2026-01-01 12:05:00\",\"tradeStatus\":\"SUCC"
											+ "ESS\",\"transactionId\":\"4200001234202601010001\",\"bankType\":\"CMB_CREDIT\",\"recharg"
											+ "eRuleId\":\"3\",\"payType\":\"wxpay\",\"feeType\":\"CNY\",\"curFeeType\":\"CNY\",\"curFe"
											+ "eRate\":1,\"curFeeSymbol\":\"￥\",\"curPayFee\":\"5000\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无流水（空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-user",
											summary = "claims.user_id 缺失/非 Long（嵌入 422）",
											value = "{\"data\":{\"message\":\"用户ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "claims.company_id 空白/非 Long（嵌入 422）",
											value = "{\"data\":{\"message\":\"商户ID必填\",\"status_code\":422}}")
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
	@GetMapping("/wxapp/deposit/list")
	public ResponseEntity<ApiResult<Map<String, Object>>> lists(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("Unable to authenticate user."));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}
		long companyId = parseCompanyIdFromClaims(claims);
		long userId = parseUserIdFromClaims(claims);
		String outinType = request.getParameter("outin_type");
		int pageSize = parsePositiveIntQuery(request, "pageSize", 20);
		int page = parsePositiveIntQuery(request, "page", 1);
		Map<String, Object> payload =
				depositTradeListService.getWxappMemberDepositTradeListPage(
						String.valueOf(companyId),
						String.valueOf(userId),
						outinType,
						pageSize,
						page);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "获取预存款余额",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；方法内再次 ve"
					+ "rify（含 token 黑名单/company_id 正整数校验）失败 → 401 Dingo 401001；claims.disabled（true/1/true 串）→ Unauthorize"
					+ "dException → **真实 401 Dingo 401002「该账号已被禁用.」**（方法内路径非 403）。claims.company_id 空白/非 Long → HTTP 2"
					+ "00 嵌入 422「商户ID必填」；user_id 缺失/空白/非 Long → 嵌入 422「用户ID必填」（ResourceException → DINGO）。**无业务"
					+ "入参**（身份全部来自 JWT claims）。data 恒 3 键全字符串（company_id/user_id/deposit 分）：Redis hash userDepositTotal_"
					+ "{companyId} field={userId} 命中 → BigDecimal.longValue()（≤0 归 0/非法 → 0）；miss → user_deposit.money（无行 → 0），"
					+ "**DB 路径负值原样**。只读，无回填/无副作用；类级 DINGO_400 本方法无 BadRequest 路径。",
			operationId = "h5app.wxapp.deposit.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=余额恒 3 键全字符串（deposit 单位分）。业务失败：data.status_code=422（商户ID必填 / 用户ID必填）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositInfoSuccessEnvelopeDoc.class,
													DepositClaimsFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "余额（分，字符串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":\"11\",\"user_id\":\"101\",\"deposit\":\"5000\"}}"),
									@ExampleObject(
											name = "success-zero",
											summary = "无余额记录（0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":\"11\",\"user_id\":\"101\",\"deposit\":\"0\"}}"),
									@ExampleObject(
											name = "fail-user",
											summary = "claims.user_id 缺失/非 Long（嵌入 422）",
											value = "{\"data\":{\"message\":\"用户ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "claims.company_id 空白/非 Long（嵌入 422）",
											value = "{\"data\":{\"message\":\"商户ID必填\",\"status_code\":422}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/DB 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DepositFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/deposit/info")
	public ResponseEntity<ApiResult<Map<String, Object>>> info(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("Unable to authenticate user."));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}
		long companyId = parseCompanyIdFromClaims(claims);
		long userId = parseUserIdFromClaims(claims);
		long depositFen = userDepositBalanceReadService.getUserDepositTotal(companyId, userId);
		LinkedHashMap<String, Object> data = new LinkedHashMap<>();
		data.put("company_id", String.valueOf(companyId));
		data.put("user_id", String.valueOf(userId));
		data.put("deposit", String.valueOf(depositFen));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "预存款兑换积分",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / disabled 403 Dingo "
					+ "403001）；方法内再次 verify 失败 → 401 Dingo 401001；claims.disabled → **真实 401 Dingo 4010"
					+ "02**。双通道：JSON CT → query 非空首值 + body putAll 覆盖；非 JSON CT → resolver 折叠 query/for"
					+ "m（required=false 非法 JSON/空体被吞）。唯一业务键 **money 分**：null → 0；**Long.parseLong 严格整数，"
					+ "小数/非法 → 真实 500**（NumberFormatException 未捕获）；0/负数可通过（仅 >余额拒绝）。校验：money>余额 → 嵌入 42"
					+ "2「储值金额不足请充值」；积分规则未开启 → 嵌入 422「{name}支付未开启」（名称动态，缺省 积分）；换算 point=ceil(元×deduct_po"
					+ "int)。**@Transactional 副作用**：point_member 加分（无行 INSERT）+ point_member_log（journal"
					+ "_type=16）+ INSERT deposit_trade（consume/SUCCESS）+ 扣 user_deposit 余额 + Redis shop"
					+ "DepositTotal 减/dayConsumeTotal{yyyy-MM-dd} 增；consume 内部异常归一「支付失败」（余额不足除外）。claims"
					+ " 缺陷 → 嵌入 422（商户ID必填/用户ID必填）。data 恒 4 键全字符串（company_id/user_id/deposit/point 兑换后余"
					+ "额）。",
			operationId = "h5app.wxapp.deposit.to.point",
			parameters = {
				@Parameter(name = "money", in = ParameterIn.QUERY,
						description = "兑换金额分（双通道：JSON body 同名键优先；严格整数；缺省 0；小数/非法 → 真实 500）", example = "100", schema = @Schema(type = "string"))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "JSON body 可选（required=false，非法 JSON/空体被吞回落 query/form）；唯一键 money 与 query 等价、body 优先",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DepositToPointBodyDoc.class),
											examples =
													@ExampleObject(
															name = "to-point-body",
															summary = "兑换 1 元",
															value = "{\"money\":\"100\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=兑换后余额恒 4 键全字符串。业务失败：data.status_code=422（商户ID必填 / 用户ID必填 / 储值金额不足请充值 / {积分名}支付未开启 / 余额不足，支付失败 / 支付失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositToPointSuccessEnvelopeDoc.class,
													DepositToPointBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "兑换后余额（4 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":\"11\",\"user_id\":\"101\",\""
											+ "deposit\":\"4900\",\"point\":\"100\"}}"),
									@ExampleObject(
											name = "fail-balance",
											summary = "money 大于余额（嵌入 422）",
											value = "{\"data\":{\"message\":\"储值金额不足请充值\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-point-disabled",
											summary = "积分规则未开启（嵌入 422，名称动态缺省 积分）",
											value = "{\"data\":{\"message\":\"积分支付未开启\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pay",
											summary = "consume 内部异常归一（嵌入 422）",
											value = "{\"data\":{\"message\":\"支付失败\",\"status_code\":422}}")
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
						"真实 HTTP 500 两来源：money 非严格整数（小数/非法文本 → parseMoneyFen Long.parseLong NumberFormatException 未捕获）；其余未处理异常（GlobalExceptionHandler.handleException）。均固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DepositFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping("/wxapp/deposit/to/point")
	public ResponseEntity<ApiResult<Map<String, Object>>> depositToPoint(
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
		long moneyFen = parseMoneyFen(merged.get("money"));
		Map<String, Object> data = wxappDepositToPointService.execute(claims, moneyFen);
		return ResponseEntity.ok(ApiResult.ok(data));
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

	private static long parseMoneyFen(Object o) {
		if (o == null) {
			return 0L;
		}
		return Long.parseLong(o.toString().trim());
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

	private static long parseCompanyIdFromClaims(Map<String, Object> claims) {
		Object o = claims.get("company_id");
		if (o == null) {
			throw new ResourceException("商户ID必填");
		}
		String t = o.toString().trim();
		if (t.isEmpty()) {
			throw new ResourceException("商户ID必填");
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new ResourceException("商户ID必填");
		}
	}

	private static long parseUserIdFromClaims(Map<String, Object> claims) {
		Object o = claims.get("user_id");
		if (o == null) {
			throw new ResourceException("用户ID必填");
		}
		String t = o.toString().trim();
		if (t.isEmpty()) {
			throw new ResourceException("用户ID必填");
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new ResourceException("用户ID必填");
		}
	}
}
