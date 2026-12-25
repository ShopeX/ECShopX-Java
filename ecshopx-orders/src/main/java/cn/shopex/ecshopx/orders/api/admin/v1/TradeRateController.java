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

package cn.shopex.ecshopx.orders.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.espier.api.admin.v1.EspierAdminJwtControllerSupport;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeRateDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeRateDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeRateDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeRateDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeRateDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeRateDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeRateListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeRateListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeRateReplyActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeRateReplyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeRateReplyBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersTradeRateReplySuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.admin.TradeRateAdminDeleteService;
import cn.shopex.ecshopx.orders.service.admin.TradeRateAdminDetailService;
import cn.shopex.ecshopx.orders.service.admin.TradeRateAdminListService;
import cn.shopex.ecshopx.orders.service.admin.TradeRateAdminReplyService;
import cn.shopex.ecshopx.orders.service.admin.TradeRateAdminReviewService;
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
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-交易评价", description = "评价列表/详情/回复/删除（orders trade rate）")
@RestController("ordersAdminV1TradeRate")
@RequestMapping("/api/v1/trade")
public class TradeRateController {

	private final TradeRateAdminReplyService tradeRateAdminReplyService;
	private final TradeRateAdminListService tradeRateAdminListService;
	private final TradeRateAdminDetailService tradeRateAdminDetailService;
	private final TradeRateAdminDeleteService tradeRateAdminDeleteService;
	private final TradeRateAdminReviewService tradeRateAdminReviewService;

	public TradeRateController(
			TradeRateAdminReplyService tradeRateAdminReplyService,
			TradeRateAdminListService tradeRateAdminListService,
			TradeRateAdminDetailService tradeRateAdminDetailService,
			TradeRateAdminDeleteService tradeRateAdminDeleteService,
			TradeRateAdminReviewService tradeRateAdminReviewService) {
		this.tradeRateAdminReplyService = tradeRateAdminReplyService;
		this.tradeRateAdminListService = tradeRateAdminListService;
		this.tradeRateAdminDetailService = tradeRateAdminDetailService;
		this.tradeRateAdminDeleteService = tradeRateAdminDeleteService;
		this.tradeRateAdminReviewService = tradeRateAdminReviewService;
	}

	@Operation(
			summary = "评价列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。入参仅 query（GET 不读 body）。"
							+ "过滤：company_id + order_id 精确（trim）+ item_id（parseLong，非法忽略）+ order_type 精确"
							+ "+ rate_status（**键存在且非空白才生效，字符串原样 eq is_reply**，如 true/false/1/0）"
							+ "+ is_top（true/1 只看置顶、false/0 只看未置顶；缺失/空白/非法忽略；前端勾选「只看置顶」时传 is_top=true、不勾选不传）"
							+ "+ time_start_begin/time_start_end（parseInt → created ≥/≤；**begin 非法/缺失则整组忽略**）。"
							+ "产品模式 platform（companys.menu_type 映射，缺省 platform）且 JWT distributor_id 可解析 → JOIN 订单表限定店铺"
							+ "并追加行键 distributor_id；否则 Simple 查询无该键。"
							+ "分页：page 缺省 1（<1 归 1）；pageSize 缺省 20（**parseInt 原样，无 <1 归一、无上限**）；排序 created DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Long）/list"
							+ "（行 19 基础键 + 条件 distributor_id + username〔查无「匿名」〕+ item_name〔请求 order_type=pointsmall 选积分商品表；"
							+ "查无空串〕；rate_pic 存储字符串原样**不拆分数组**；is_reply/disabled/anonymous 布尔化，见 OrdersTradeRateListRow）。"
							+ "副作用：**无**（只读 + 会员/商品名 lookup）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径（过滤全宽松）。"
							+ "@Activated(traderate.list.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "traderate.list.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 21/22 键）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersTradeRateListSuccessEnvelopeDoc.class,
													OrdersTradeRateListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "评价列表（Simple 查询 21 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"rate_id\":1,"
															+ "\"company_id\":1,\"item_id\":1,\"goods_id\":1,\"order_id\":\"202311010001\",\"user_id\":1,"
															+ "\"rate_pic\":\"https://example.com/r.jpg\",\"rate_pic_num\":1,\"content\":\"很好\","
															+ "\"content_len\":2,\"is_reply\":false,\"disabled\":false,\"anonymous\":false,\"star\":5,"
															+ "\"created\":1700000000,\"updated\":1700000000,\"unionid\":\"\",\"item_spec_desc\":\"红色 L\","
															+ "\"order_type\":\"normal\",\"username\":\"示例会员\",\"item_name\":\"示例商品\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无评价（total_count=0，list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【traderate.list.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（含 pageSize 负数 LIMIT）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1；<1 归 1；非法归缺省；无上限）", schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（缺省 20；**parseInt 原样，无 <1 归一、无上限**；0 → 空页，负数 → SQL 错误 500）",
			schema = @Schema(type = "integer"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "order_id", required = false,
			description = "订单号（trim → order_id 精确）", schema = @Schema(type = "string"), example = "202311010001")
	@Parameter(in = ParameterIn.QUERY, name = "item_id", required = false,
			description = "商品 ID（parseLong 成功才精确匹配；非法忽略）", schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "order_type", required = false,
			description = "订单类型（trim 精确匹配，如 normal/pointsmall；**并决定 item_name 查积分商品表还是 items 表**）",
			schema = @Schema(type = "string"), example = "normal")
	@Parameter(in = ParameterIn.QUERY, name = "rate_status", required = false,
			description = "回复状态（**键存在且非空白才生效；字符串原样 eq is_reply**，如 true/false/1/0）",
			schema = @Schema(type = "string"), example = "false")
	@Parameter(in = ParameterIn.QUERY, name = "is_top", required = false,
			description = "是否置顶（true/1 只看置顶，false/0 只看未置顶；不传/非法不过滤。勾选只看置顶传 true，不勾选不传）",
			schema = @Schema(type = "string"), example = "true")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_begin", required = false,
			description = "创建时间起（Unix 秒；parseInt → created ≥ 值；非法/缺失则整组时间过滤忽略）",
			schema = @Schema(type = "string"), example = "1698768000")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_end", required = false,
			description = "创建时间止（Unix 秒；仅 time_start_begin 有效时生效；created ≤ 值；非法忽略）",
			schema = @Schema(type = "string"), example = "1701360000")
	@Activated(routeAlias = "traderate.list.get")
	@GetMapping(value = "/rate", name = "评价列表")
	public ApiResult<Map<String, Object>> getTradeRateList(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		return ApiResult.ok(tradeRateAdminListService.getTradeRateList(companyId, jwt, request));
	}

	@Operation(
			summary = "回复评价",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参双通道：merged=query/form + @FlexibleBody body（**body 覆盖**）；仅读 2 键（均必填）："
							+ "content（trim 非空白，否则 BadRequest「回复必填」）、rate_id（null/空白/非数字 → BadRequest「评价ID异常」）。"
							+ "校验顺序 content → rate_id → JWT company_id（401）→ JWT operator_id（缺失/非数字 → BadRequest「操作员信息异常」）；"
							+ "**全部 BadRequest/Resource 经 OrdersAdminV1ExceptionAdvice → HTTP 200 + data.status_code=422**。"
							+ "rate_id+company_id UPDATE 0 行 → Resource「未查询到更新数据」（事务回滚）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 10 键（新 seller 回复行回显；"
							+ "user_id 恒 null；unionid null；role 恒 seller；content_len=UTF-8 字节数；created=当前秒；**无 updated 键**）。"
							+ "副作用（@Transactional）：UPDATE trade_rate SET is_reply=true + INSERT trade_rate_reply；"
							+ "**重复回复不拦截**（每次追加新 seller 行）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(traderate.reply.put) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "traderate.reply.put",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "回复评价请求体（content/rate_id 必填；同名 query/form 等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersTradeRateReplyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"rate_id\":1,\"content\":\"感谢支持\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 10 键 seller 回复行。"
								+ "业务失败：data.status_code=422（回复必填 / 评价ID异常 / 操作员信息异常 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersTradeRateReplySuccessEnvelopeDoc.class,
													OrdersTradeRateReplyBizFailEnvelopeDoc.class,
													OrdersTradeRateReplyActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "回复成功（data 10 键，user_id/unionid null）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"reply_id\":1,\"rate_id\":1,\"company_id\":1,"
															+ "\"user_id\":null,\"operator_id\":1,\"content\":\"感谢支持\",\"content_len\":12,"
															+ "\"role\":\"seller\",\"created\":1700000000,\"unionid\":null}}"),
									@ExampleObject(
											name = "fail-content",
											summary = "回复必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"回复必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "评价查无/公司不符（嵌入 422，事务回滚）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【traderate.reply.put】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "traderate.reply.put")
	@PutMapping(value = "/rate", name = "回复评价", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> replyTradeRate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		String content = EspierAdminJwtControllerSupport.optionalTrimmedString(merged.get("content"));
		if (!StringUtils.hasText(content)) {
			throw new BadRequestException("回复必填");
		}

		Object rateRaw = merged.get("rate_id");
		if (rateRaw == null || EspierAdminJwtControllerSupport.optionalTrimmedString(rateRaw) == null) {
			throw new BadRequestException("评价ID异常");
		}
		Long parsedRateId = EspierAdminJwtControllerSupport.parseLongOrNull(rateRaw);
		if (parsedRateId == null) {
			throw new BadRequestException("评价ID异常");
		}
		long rateId = parsedRateId;

		long companyId = readCompanyIdFromJwt(request);

		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		Long operatorIdObj = EspierAdminJwtControllerSupport.parseLongOrNull(jwt.get("operator_id"));
		if (operatorIdObj == null) {
			throw new BadRequestException("操作员信息异常");
		}

		Map<String, Object> data =
				tradeRateAdminReplyService.replyTradeRate(companyId, operatorIdObj, rateId, content);
		return ApiResult.ok(data);
	}

	@Operation(
			summary = "评价审核通过",
			description = "待审核（PENDING）→ 已发布（PUBLISHED），前台开始展示。状态不符/查无 → 嵌入 422。",
			operationId = "traderate.review.approve.put")
	@Activated(routeAlias = "traderate.review.approve.put")
	@PutMapping(value = "/rate/{rate_id}/approve", name = "评价审核通过", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> approveTradeRate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("rate_id") String rateId) {
		return ApiResult.ok(
				tradeRateAdminReviewService.approve(readCompanyIdFromJwt(request), parseRateId(rateId)));
	}

	@Operation(
			summary = "评价驳回",
			description = "待审核（PENDING）→ 已驳回（REJECTED）。驳回理由必填（reject_reason，兼容 reason），"
					+ "展示给用户；用户前台修改后可重新提交，最多 3 次，第 3 次重提后再驳回为终态。",
			operationId = "traderate.review.reject.put")
	@Activated(routeAlias = "traderate.review.reject.put")
	@PutMapping(value = "/rate/{rate_id}/reject", name = "评价驳回", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> rejectTradeRate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("rate_id") String rateId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		String reason = EspierAdminJwtControllerSupport.optionalTrimmedString(merged.get("reject_reason"));
		if (reason == null) {
			reason = EspierAdminJwtControllerSupport.optionalTrimmedString(merged.get("reason"));
		}
		return ApiResult.ok(
				tradeRateAdminReviewService.reject(readCompanyIdFromJwt(request), parseRateId(rateId), reason));
	}

	@Operation(
			summary = "评价下架",
			description = "已发布（PUBLISHED）→ 已下架（OFFLINE），前台停止展示并取消置顶。状态不符/查无 → 嵌入 422。",
			operationId = "traderate.review.offline.put")
	@Activated(routeAlias = "traderate.review.offline.put")
	@PutMapping(value = "/rate/{rate_id}/offline", name = "评价下架", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> offlineTradeRate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("rate_id") String rateId) {
		return ApiResult.ok(
				tradeRateAdminReviewService.offline(readCompanyIdFromJwt(request), parseRateId(rateId)));
	}

	@Operation(
			summary = "评价重新发布",
			description = "已下架（OFFLINE）→ 已发布（PUBLISHED），直接发布，不重新审核。状态不符/查无 → 嵌入 422。",
			operationId = "traderate.review.republish.put")
	@Activated(routeAlias = "traderate.review.republish.put")
	@PutMapping(value = "/rate/{rate_id}/republish", name = "评价重新发布", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> republishTradeRate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("rate_id") String rateId) {
		return ApiResult.ok(
				tradeRateAdminReviewService.republish(readCompanyIdFromJwt(request), parseRateId(rateId)));
	}

	@Operation(
			summary = "评价置顶/取消置顶",
			description = "仅已发布评价；置顶（is_top=true）须带图片（rate_pic_num>0），前台列表置顶优先展示。",
			operationId = "traderate.review.top.put")
	@Activated(routeAlias = "traderate.review.top.put")
	@PutMapping(value = "/rate/{rate_id}/top", name = "评价置顶", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> topTradeRate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("rate_id") String rateId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object topRaw = merged.containsKey("is_top") ? merged.get("is_top") : merged.get("top");
		boolean top = parseBooleanLoose(topRaw, true);
		return ApiResult.ok(
				tradeRateAdminReviewService.setTop(readCompanyIdFromJwt(request), parseRateId(rateId), top));
	}

	private static long parseRateId(String rateId) {
		String trimmed = EspierAdminJwtControllerSupport.optionalTrimmedString(rateId);
		if (trimmed == null) {
			throw new ResourceException("参数缺失");
		}
		Long parsed = EspierAdminJwtControllerSupport.parseLongOrNull(trimmed);
		if (parsed == null) {
			throw new BadRequestException("参数格式错误");
		}
		return parsed;
	}

	private static boolean parseBooleanLoose(Object raw, boolean defaultValue) {
		if (raw == null) {
			return defaultValue;
		}
		if (raw instanceof Boolean b) {
			return b;
		}
		if (raw instanceof Number n) {
			return n.longValue() != 0L;
		}
		String s = String.valueOf(raw).trim();
		if ("true".equalsIgnoreCase(s) || "1".equals(s)) {
			return true;
		}
		if ("false".equalsIgnoreCase(s) || "0".equals(s)) {
			return false;
		}
		return defaultValue;
	}

	@Operation(
			summary = "评价详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。入参仅 path rate_id（trim；空白 → Resource「参数缺失」；"
							+ "非数字 → BadRequest「参数格式错误」；**方法级 DINGO_400 被 OrdersAdminV1ExceptionAdvice 抢先接管，两者均 HTTP 200 + data.status_code=422**）。"
							+ "查询 rate_id+company_id，查无 → Resource「评价不存在或无权限」（200 嵌入 422）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键 rateInfo（20 键；rate_pic 逗号拆分数组；"
							+ "is_reply/disabled/anonymous 布尔化；username 查无「匿名」）/itemInfo（恒单元素数组：order_type=pointsmall → "
							+ "pointsmall_items 原始行 58 列 + total_fee/total_point = 60 键；否则 items 原始行 84 列 + total_fee = 85 键；"
							+ "**SELECT * resultType=map 键保持 snake_case**；item_id null/查无 → 空行仅覆盖键 null）/userReply（buyer 追评 created ASC LIMIT 100，"
							+ "每行 12 键）+ 条件 replyInfo（is_reply=true 且 seller 回复查有，12 键含 operator_name）。"
							+ "副作用：**无**（只读 + 会员/操作员/订单行 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(traderate.details.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "traderate.details.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 + 条件 replyInfo。"
								+ "业务失败：data.status_code=422（评价不存在或无权限 / 参数缺失 / 参数格式错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersTradeRateDetailSuccessEnvelopeDoc.class,
													OrdersTradeRateDetailBizFailEnvelopeDoc.class,
													OrdersTradeRateDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "评价详情（普通商品行 85 键 + seller 回复 + 买家追评）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"rateInfo\":{\"rate_id\":1,\"company_id\":1,\"item_id\":1,\"goods"
																				+ "_id\":1,\"order_id\":\"202311010001\",\"user_id\":1,\"rate_pic_num\":1,\"content\":\"很好\",\"content_len\":2,\""
																				+ "created\":1700000000,\"updated\":1700000000,\"unionid\":\"\",\"item_spec_desc\":\"红色 L\",\"order_type\":\"norm"
																				+ "al\",\"rate_pic\":[\"https://example.com/r.jpg\"],\"is_reply\":true,\"disabled\":false,\"anonymous\":false,\"s"
																				+ "tar\":5,\"username\":\"示例会员\"},\"itemInfo\":[{\"item_id\":1,\"item_type\":\"normal\",\"item_category\":\"\",\""
																				+ "consume_type\":\"\",\"item_name\":\"示例商品\",\"item_bn\":\"BN001\",\"barcode\":\"\",\"brief\":\"\",\"company_id"
																				+ "\":1,\"price\":9900,\"cost_price\":0,\"item_unit\":\"\",\"special_type\":\"\",\"item_address_province\":\"\","
																				+ "\"item_address_city\":\"\",\"regions_id\":\"\",\"regions\":\"\",\"store\":100,\"sales\":10,\"rebate_conf\":\""
																				+ "\",\"rebate\":0,\"rebate_type\":\"\",\"approve_status\":\"onsale\",\"audit_status\":\"\",\"audit_reason\":\"\""
																				+ ",\"market_price\":9900,\"goods_function\":\"\",\"goods_series\":\"\",\"goods_color\":\"\",\"goods_brand\":\"\""
																				+ ",\"is_default\":false,\"default_item_id\":0,\"goods_id\":1,\"nospec\":\"\",\"weight\":0.0,\"sort\":0,\"is_epid"
																				+ "emic\":0,\"templates_id\":0,\"pics\":\"[\\\"https://example.com/p.jpg\\\"]\",\"other_product_materials\":\"\","
																				+ "\"pics_create_qrcode\":\"\",\"video_type\":\"\",\"videos\":\"\",\"video_pic_url\":\"\",\"intro\":\"\",\"purcha"
																				+ "se_agreement\":\"\",\"is_show_specimg\":false,\"enable_agreement\":false,\"date_type\":\"\",\"begin_date\":0,"
																				+ "\"end_date\":0,\"fixed_term\":0,\"brand_logo\":\"\",\"is_point\":false,\"point\":100,\"distributor_id\":0,\"vo"
																				+ "lume\":0.0,\"item_source\":\"\",\"brand_id\":0,\"tax_rate\":0,\"crossborder_tax_rate\":\"\",\"profit_type\":0,"
																				+ "\"origincountry_id\":0,\"taxstrategy_id\":0,\"taxation_num\":0,\"profit_fee\":0,\"type\":0,\"is_profit\":false"
																				+ ",\"is_medicine\":0,\"is_prescription\":0,\"created\":1700000000,\"updated\":1700000000,\"is_gift\":false,\"is_"
																				+ "package\":false,\"tdk_content\":\"\",\"supplier_id\":0,\"supplier_item_id\":0,\"is_market\":0,\"goods_bn\":\""
																				+ "\",\"supplier_goods_bn\":\"\",\"audit_date\":0,\"start_num\":0,\"delivery_time\":0,\"is_taobao\":0,\"total_fee"
																				+ "\":9900}],\"replyInfo\":{\"reply_id\":1,\"rate_id\":1,\"company_id\":1,\"user_id\":0,\"operator_id\":1,\"conte"
																				+ "nt\":\"感谢支持\",\"content_len\":4,\"role\":\"seller\",\"created\":1700000000,\"updated\":1700000000,\"unionid\":"
																				+ "\"\",\"operator_name\":\"admin\"},\"userReply\":[{\"reply_id\":2,\"rate_id\":1,\"company_id\":1,\"user_id\":1,"
																				+ "\"operator_id\":0,\"content\":\"用了几天不错\",\"content_len\":7,\"role\":\"buyer\",\"created\":1700003600,\"updated"
																				+ "\":1700003600,\"unionid\":\"\",\"username\":\"示例会员\"}]}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "评价查无/公司不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"评价不存在或无权限\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-bad-rate-id",
											summary = "rate_id 非数字（DINGO_400 被 Advice 覆盖，仍嵌入 422）",
											value = "{\"data\":{\"message\":\"参数格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【traderate.details.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "rate_id", required = true,
			description = "评价 ID（trim；空白 → 嵌入 422「参数缺失」；非数字 → 嵌入 422「参数格式错误」；查无/公司不符 → 嵌入 422「评价不存在或无权限」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "traderate.details.get")
	@GetMapping(value = "/{rate_id}/rate", name = "评价详情")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = true)
	public ApiResult<Map<String, Object>> getTradeRateInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("rate_id") String rateId) {
		String trimmed = EspierAdminJwtControllerSupport.optionalTrimmedString(rateId);
		if (rateId != null && trimmed == null) {
			throw new ResourceException("参数缺失");
		}
		if (trimmed == null && rateId == null) {
			throw new BadRequestException("参数格式错误");
		}
		Long parsed = EspierAdminJwtControllerSupport.parseLongOrNull(trimmed);
		if (parsed == null) {
			throw new BadRequestException("参数格式错误");
		}
		long companyId = readCompanyIdFromJwt(request);
		return ApiResult.ok(tradeRateAdminDetailService.getTradeRateInfo(companyId, parsed.longValue()));
	}

	@Operation(
			summary = "删除评价",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）。"
							+ "**方法不读 JWT company_id**（无方法级 401 路径）。入参仅 path rate_id（trim；空白 → Resource「参数缺失」；"
							+ "**非数字不做格式校验**，字符串原样 eq 查询）。"
							+ "实为**软删除**（@Transactional）：按 rate_id（**无 company_id 过滤**）查无 → Resource「未查询到更新数据」；"
							+ "UPDATE trade_rate SET disabled=true（0 行同文案）；**不删除回复行，不物理 DELETE**。"
							+ "业务失败经 OrdersAdminV1ExceptionAdvice → HTTP 200 + data.status_code=422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（**Integer 固定 1，非布尔**）。"
							+ "副作用：UPDATE disabled=true；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(traderate.rate.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "traderate.rate.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=1（Integer）。"
								+ "业务失败：data.status_code=422（参数缺失 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersTradeRateDeleteSuccessEnvelopeDoc.class,
													OrdersTradeRateDeleteBizFailEnvelopeDoc.class,
													OrdersTradeRateDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "软删除成功（data status=1）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":1}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "评价查无（含非数字 rate_id；嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【traderate.rate.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器）：缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）。"
								+ "本方法不读 JWT company_id，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "rate_id", required = true,
			description = "评价 ID（trim；空白 → 嵌入 422「参数缺失」；**非数字不校验格式**，字符串原样查询 → 查无「未查询到更新数据」；无公司过滤）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "traderate.rate.delete")
	@DeleteMapping(value = "/rate/{rate_id}", name = "删除评价")
	public ApiResult<Map<String, Object>> tradeRateDelete(@Parameter(hidden = true) @PathVariable("rate_id") String rateId) {
		String trimmed = EspierAdminJwtControllerSupport.optionalTrimmedString(rateId);
		if (rateId != null && trimmed == null) {
			throw new ResourceException("参数缺失");
		}
		if (trimmed == null && rateId == null) {
			throw new BadRequestException("参数格式错误");
		}

		tradeRateAdminDeleteService.tradeRateDelete(trimmed);

		Map<String, Object> body = new LinkedHashMap<>();
		body.put("status", 1);
		return ApiResult.ok(body);
	}

	private static long readCompanyIdFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		try {
			return Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}
}
