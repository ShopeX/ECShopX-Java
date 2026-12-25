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

package cn.shopex.ecshopx.orders.api.front.v1;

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
import cn.shopex.ecshopx.common.web.WxappMemberAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRateCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRateCreateBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRateCreateIdleEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRateCreateParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRateCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRateDetailParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRateDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRateListParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRateListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRatePraiseBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRatePraiseCheckBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRatePraiseCheckSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRatePraiseNumBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRatePraiseNumSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRatePraiseStatusBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRatePraiseStatusParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRatePraiseStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontReplyRateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontReplyRateBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontReplyRateParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontReplyRateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontReplyRateListParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontReplyRateListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontRatePraiseSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRateAddRateService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRateDetailService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRateListService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRateMyListService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRatePraiseCheckService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRatePraiseNumService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRatePraiseService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRatePraiseStatusService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRateReplyListService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRateReplyRateService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRateResubmitService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-评价", description = "H5/wxapp 订单商品评价创建、回复、点赞与查询")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@RestController("ordersFrontV1WxappTradeRate")
@RequestMapping("/api/v1/h5app/wxapp/order")
public class WxappTradeRateController {

	private final WxappTradeRateAddRateService wxappTradeRateAddRateService;
	private final WxappTradeRateDetailService wxappTradeRateDetailService;
	private final WxappTradeRateListService wxappTradeRateListService;
	private final WxappTradeRatePraiseService wxappTradeRatePraiseService;
	private final WxappTradeRatePraiseCheckService wxappTradeRatePraiseCheckService;
	private final WxappTradeRatePraiseNumService wxappTradeRatePraiseNumService;
	private final WxappTradeRatePraiseStatusService wxappTradeRatePraiseStatusService;
	private final WxappTradeRateReplyRateService wxappTradeRateReplyRateService;
	private final WxappTradeRateReplyListService wxappTradeRateReplyListService;
	private final WxappTradeRateResubmitService wxappTradeRateResubmitService;
	private final WxappTradeRateMyListService wxappTradeRateMyListService;
	private final ObjectMapper objectMapper;

	public WxappTradeRateController(
			WxappTradeRateAddRateService wxappTradeRateAddRateService,
			WxappTradeRateDetailService wxappTradeRateDetailService,
			WxappTradeRateListService wxappTradeRateListService,
			WxappTradeRatePraiseService wxappTradeRatePraiseService,
			WxappTradeRatePraiseCheckService wxappTradeRatePraiseCheckService,
			WxappTradeRatePraiseNumService wxappTradeRatePraiseNumService,
			WxappTradeRatePraiseStatusService wxappTradeRatePraiseStatusService,
			WxappTradeRateReplyRateService wxappTradeRateReplyRateService,
			WxappTradeRateReplyListService wxappTradeRateReplyListService,
			ObjectMapper objectMapper) {
		this(
				wxappTradeRateAddRateService,
				wxappTradeRateDetailService,
				wxappTradeRateListService,
				wxappTradeRatePraiseService,
				wxappTradeRatePraiseCheckService,
				wxappTradeRatePraiseNumService,
				wxappTradeRatePraiseStatusService,
				wxappTradeRateReplyRateService,
				wxappTradeRateReplyListService,
				null,
				null,
				objectMapper);
	}

	public WxappTradeRateController(
			WxappTradeRateAddRateService wxappTradeRateAddRateService,
			WxappTradeRateDetailService wxappTradeRateDetailService,
			WxappTradeRateListService wxappTradeRateListService,
			WxappTradeRatePraiseService wxappTradeRatePraiseService,
			WxappTradeRatePraiseCheckService wxappTradeRatePraiseCheckService,
			WxappTradeRatePraiseNumService wxappTradeRatePraiseNumService,
			WxappTradeRatePraiseStatusService wxappTradeRatePraiseStatusService,
			WxappTradeRateReplyRateService wxappTradeRateReplyRateService,
			WxappTradeRateReplyListService wxappTradeRateReplyListService,
			WxappTradeRateResubmitService wxappTradeRateResubmitService,
			ObjectMapper objectMapper) {
		this(
				wxappTradeRateAddRateService,
				wxappTradeRateDetailService,
				wxappTradeRateListService,
				wxappTradeRatePraiseService,
				wxappTradeRatePraiseCheckService,
				wxappTradeRatePraiseNumService,
				wxappTradeRatePraiseStatusService,
				wxappTradeRateReplyRateService,
				wxappTradeRateReplyListService,
				wxappTradeRateResubmitService,
				null,
				objectMapper);
	}

	@org.springframework.beans.factory.annotation.Autowired
	public WxappTradeRateController(
			WxappTradeRateAddRateService wxappTradeRateAddRateService,
			WxappTradeRateDetailService wxappTradeRateDetailService,
			WxappTradeRateListService wxappTradeRateListService,
			WxappTradeRatePraiseService wxappTradeRatePraiseService,
			WxappTradeRatePraiseCheckService wxappTradeRatePraiseCheckService,
			WxappTradeRatePraiseNumService wxappTradeRatePraiseNumService,
			WxappTradeRatePraiseStatusService wxappTradeRatePraiseStatusService,
			WxappTradeRateReplyRateService wxappTradeRateReplyRateService,
			WxappTradeRateReplyListService wxappTradeRateReplyListService,
			WxappTradeRateResubmitService wxappTradeRateResubmitService,
			WxappTradeRateMyListService wxappTradeRateMyListService,
			ObjectMapper objectMapper) {
		this.wxappTradeRateAddRateService = wxappTradeRateAddRateService;
		this.wxappTradeRateDetailService = wxappTradeRateDetailService;
		this.wxappTradeRateListService = wxappTradeRateListService;
		this.wxappTradeRatePraiseService = wxappTradeRatePraiseService;
		this.wxappTradeRatePraiseCheckService = wxappTradeRatePraiseCheckService;
		this.wxappTradeRatePraiseNumService = wxappTradeRatePraiseNumService;
		this.wxappTradeRatePraiseStatusService = wxappTradeRatePraiseStatusService;
		this.wxappTradeRateReplyRateService = wxappTradeRateReplyRateService;
		this.wxappTradeRateReplyListService = wxappTradeRateReplyListService;
		this.wxappTradeRateResubmitService = wxappTradeRateResubmitService;
		this.wxappTradeRateMyListService = wxappTradeRateMyListService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "我的评价列表",
			description = "鉴权面 front：@FrontAuth。按当前登录 user_id 分页返回本人未删除评价（含 PENDING/PUBLISHED/REJECTED/OFFLINE）；"
					+ "卡片带审核状态、驳回理由、重提次数，以及最近一条商家回复 latest_seller_reply（无则为 null）。"
					+ "完整回复线程仍走 GET /replyRate/list。",
			operationId = "h5app.wxapp.order.rate.mine.list")
	@FrontAuth
	@GetMapping(value = "/rate/mine", name = "我的评价列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> listMyRates(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "20") String pageSizeRaw) {
		Map<String, Object> auth = readFrontAuth(request);
		long companyId = longVal(auth.get("company_id"));
		long userId = longVal(auth.get("user_id"));
		if (companyId <= 0L || userId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		int page = parsePositiveIntWithDefault(pageRaw, 1);
		int pageSize = parsePositiveIntWithDefault(pageSizeRaw, 20);
		page = Math.max(1, page);
		pageSize = Math.max(1, pageSize);
		return ResponseEntity.ok(
				ApiResult.ok(wxappTradeRateMyListService.listMyRates(companyId, userId, page, pageSize)));
	}

	@Operation(
			summary = "本人评价详情",
			description = "鉴权面 front：@FrontAuth。仅本人评价，返回审核状态/驳回理由/重提次数供修改重提页使用；"
					+ "查无/非本人 → 嵌入 422 评价不存在或无权限。",
			operationId = "h5app.wxapp.order.rate.mine.detail")
	@FrontAuth
	@GetMapping(value = "/rate/mine/{rate_id}", name = "本人评价详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getMyRate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("rate_id") String rateId) {
		Map<String, Object> auth = readFrontAuth(request);
		long companyId = longVal(auth.get("company_id"));
		long userId = longVal(auth.get("user_id"));
		if (companyId <= 0L || userId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long parsedRateId;
		try {
			parsedRateId = Long.parseLong(rateId == null ? "" : rateId.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("rate_id 无效");
		}
		return ResponseEntity.ok(
				ApiResult.ok(wxappTradeRateResubmitService.getMyRate(companyId, userId, parsedRateId)));
	}

	@Operation(
			summary = "已驳回评价修改后重新提交",
			description = "鉴权面 front：@FrontAuth。仅本人已驳回（REJECTED）评价，content 必填，pics/star 可选修改；"
					+ "重新提交后回到待审核（PENDING），resubmit_count+1，最多 3 次，第 3 次重提后再驳回为终态。",
			operationId = "h5app.wxapp.order.rate.resubmit")
	@FrontAuth
	@PostMapping(
			value = "/rate/resubmit",
			name = "已驳回评价重新提交",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> resubmitRate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> auth = readFrontAuth(request);
		long companyId = longVal(auth.get("company_id"));
		long userId = longVal(auth.get("user_id"));
		if (companyId <= 0L || userId <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		return ResponseEntity.ok(
				ApiResult.ok(wxappTradeRateResubmitService.resubmit(companyId, userId, merged)));
	}

	private Map<String, Object> readFrontAuth(HttpServletRequest request) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		return toStringKeyMap(authRaw);
	}

	@Operation(
			summary = "用户评价",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id/user_id≤0 → 真实 401 固定文案。company_id/user_id/unionid 取自 claims。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "order_id 必填（空白 → 嵌入 400 order_id 必填；非 Long → 400 order_id 格式错误；查无 → 嵌入 422 订单不存在）；"
							+ "rates 必填（数组或数字键 Map〔form 通道 rates[0][item_id] 展开〕，元素 item_id/content/star 必填、pics 可选；"
							+ "star 须精确整数，0 落 NULL；参数校验失败均 **嵌入 400**）。anonymous 可选宽松布尔。"
							+ "**幂等语义**：同单同 item 已有评价的行静默跳过；全部跳过 → data={status:0}（不写库）。"
							+ "pointsmall 订单查积分商城商品表，order_type=pointsmall。"
							+ "**副作用（@Transactional）**：逐行 INSERT trade_rate + UPDATE normal_orders_items.is_rate=true（非 1 行 → 422 订单商品不存在）；"
							+ "末尾 UPDATE normal_orders.is_rate=true（非 1 行 → 422 订单不存在）；无异步/第三方。"
							+ "data=新建评价行数组（每行 19 键）。",
			operationId = "h5app.wxapp.order.rate.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "用户评价入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontRateCreateBodyDoc.class),
										examples =
												@ExampleObject(
														name = "body",
														value = "{\"order_id\":\"202612070001\",\"anonymous\":false,"
																+ "\"rates\":[{\"item_id\":1001,\"content\":\"质量很好，物流快\",\"star\":5,"
																+ "\"pics\":[\"https://example.com/rate/1.jpg\"]}]}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontRateCreateBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontRateCreateBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data=新建评价行数组（19 键/行）；全部行重复跳过 data={status:0}。"
								+ "失败同 200：**嵌入 400**（order_id/rates/元素校验 8 条文案）或嵌入 422（订单/商品/回写/兜底）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontRateCreateSuccessEnvelopeDoc.class,
									OrdersFrontRateCreateIdleEnvelopeDoc.class,
									OrdersFrontRateCreateParam400EnvelopeDoc.class,
									OrdersFrontRateCreateBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新建评价行数组（19 键/行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"rate_id\":1,\"company_id\":38,\"item_id\":1001,"
															+ "\"goods_id\":501,\"order_id\":\"202612070001\",\"user_id\":101,"
															+ "\"rate_pic\":\"https://example.com/rate/1.jpg\",\"rate_pic_num\":1,"
															+ "\"content\":\"质量很好，物流快\",\"content_len\":27,\"is_reply\":0,\"disabled\":0,"
															+ "\"anonymous\":0,\"star\":5,\"created\":1765123200,\"updated\":1765123200,"
															+ "\"unionid\":\"oX1234567890\",\"item_spec_desc\":\"红色\",\"order_type\":\"normal\"}]}"),
									@ExampleObject(
											name = "success-idle",
											summary = "全部行重复跳过（status:0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":0}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "rates 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"rates 不能为空\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-item",
											summary = "商品查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id/user_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；事务内异常已被兜底为嵌入 422。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(
			value = "/rate/create",
			name = "用户评价",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> addRate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object data = wxappTradeRateAddRateService.addRate(merged, auth);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "评价回复",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺或 company_id/user_id≤0 → 真实 401 固定文案。company_id/user_id/unionid 由 claims 覆写。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "rate_id 必填（缺失/空白/非 Long → **嵌入 400** 参数异常）；content 必填非空（→ 400 评论不能为空！）。"
							+ "**双分支**：operator_id 键存在且非 null → **seller 分支**（UPDATE trade_rate.is_reply=true〔0 行 → 嵌入 422 未查询到更新数据〕"
							+ "+ role=seller 回复，user_id/unionid=null；operator_id 非 Long → 400 参数异常）；"
							+ "缺省 → buyer 分支（role=buyer，user_id/unionid=claims，**不更新 is_reply、不校验评价存在性**）。"
							+ "**副作用（@Transactional）**：INSERT trade_rate_reply；seller 分支 UPDATE trade_rate.is_reply。"
							+ "data 恒 10 键新建回复行。",
			operationId = "h5app.wxapp.order.replyRate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "评价回复入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontReplyRateBodyDoc.class),
										examples = {
											@ExampleObject(
													name = "buyer",
													summary = "买家回复",
													value = "{\"rate_id\":1,\"content\":\"感谢支持！\"}"),
											@ExampleObject(
													name = "seller",
													summary = "卖家回复（operator_id 出现）",
													value = "{\"rate_id\":1,\"content\":\"感谢惠顾\",\"operator_id\":1}")
										}),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontReplyRateBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontReplyRateBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data 恒 10 键新建回复行（role=seller/buyer）。失败同 200：**嵌入 400**（参数异常/评论不能为空！）"
								+ "或嵌入 422 未查询到更新数据（seller 分支评价查无）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontReplyRateSuccessEnvelopeDoc.class,
									OrdersFrontReplyRateParam400EnvelopeDoc.class,
									OrdersFrontReplyRateBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-buyer",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"reply_id\":1,\"rate_id\":1,\"company_id\":38,"
															+ "\"user_id\":101,\"operator_id\":null,\"content\":\"感谢支持！\",\"content_len\":15,"
															+ "\"role\":\"buyer\",\"created\":1765123200,\"unionid\":\"oX1234567890\"}}"),
									@ExampleObject(
											name = "success-seller",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"reply_id\":2,\"rate_id\":1,\"company_id\":38,"
															+ "\"user_id\":null,\"operator_id\":1,\"content\":\"感谢惠顾\",\"content_len\":12,"
															+ "\"role\":\"seller\",\"created\":1765123200,\"unionid\":null}}"),
									@ExampleObject(
											name = "fail-content",
											summary = "content 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"评论不能为空！\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-rate",
											summary = "seller 分支评价查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 全缺/company_id/user_id≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
	@FrontAuth
	@PostMapping(
			value = "/replyRate",
			name = "评价回复",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> replyRate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		merged.put("company_id", auth.get("company_id"));
		merged.put("user_id", auth.get("user_id"));
		merged.put("unionid", auth.get("unionid"));
		Object data = wxappTradeRateReplyRateService.replyRate(merged, auth);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "评价点赞",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案；user_id/company_id 优先 claims，≤0 时回退 query 同名键，仍≤0 → 嵌入 422 参数错误。"
							+ "path rate_id 必填（空白/\"0\" → 422 参数错误；非 Long/负数 → 422 评价不存在；company_id+rate_id 查无 → 422 评价不存在）。"
							+ "**切换语义**：已赞 → 取消赞（Redis ratePraise -1 + ratePraiseUser 删除）；未赞 → +1 并记用户时间戳；"
							+ "计数超 Integer.MAX_VALUE → 422 参数错误。data 恒 {count}（切换后总数）。"
							+ "**副作用（GET 有写）**：Redis Hash ratePraise ±1、ratePraiseUser:{company}:{rate} 记录/删除；无 DB 写入。",
			operationId = "h5app.wxapp.order.rate.praise",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH,
						name = "rate_id",
						required = true,
						description = "评价自增 ID（**必填**；空白/\"0\" → 422 参数错误；非 Long/负数/查无 → 422 评价不存在）",
						schema = @Schema(type = "string"),
						example = "1"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "user_id",
						required = false,
						description = "用户 ID 回退（可选；仅 claims.user_id≤0 时读取；正 Long）",
						schema = @Schema(type = "string"),
						example = "101"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "company_id",
						required = false,
						description = "公司 ID 回退（可选；仅 claims.company_id≤0 时读取；正 Long）",
						schema = @Schema(type = "string"),
						example = "38")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功 data 恒 {count}（切换后点赞总数）。失败同 200：嵌入 422（参数错误 / 评价不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontRatePraiseSuccessEnvelopeDoc.class,
									OrdersFrontRatePraiseBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"count\":4}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "评价查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"评价不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
	@FrontAuth
	@GetMapping(
			value = "/rate/praise/{rate_id}",
			name = "评价点赞",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Integer>>> ratePraise(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("rate_id") String rateIdRaw) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		long userId = longVal(auth.get("user_id"));
		if (userId <= 0L) {
			userId = longVal(merged.get("user_id"));
		}
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			companyId = longVal(merged.get("company_id"));
		}
		if (userId <= 0L || companyId <= 0L) {
			throw new ResourceException("参数错误");
		}
		validatePositiveRateIdFromPath(rateIdRaw);
		String trimmed = rateIdRaw.trim();
		Map<String, Integer> data = wxappTradeRatePraiseService.ratePraise(companyId, userId, trimmed);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "评价点赞验证",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案；user_id/company_id 优先 claims，≤0 时回退 query 同名键，仍≤0 → 嵌入 422 参数错误。"
							+ "path rate_id 必填（空白/非 Long/≤0 → 422 参数错误）。"
							+ "data 恒 {status}（布尔）：Redis ratePraiseUser:{company}:{rate}[user] 存在且非 0/非空/非 false → true。"
							+ "**不校验评价存在性**（仅查 Redis）。副作用：无（只读 Redis）。",
			operationId = "h5app.wxapp.order.rate.praise.check",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH,
						name = "rate_id",
						required = true,
						description = "评价自增 ID（**必填**；空白/非 Long/≤0 → 嵌入 422 参数错误）",
						schema = @Schema(type = "string"),
						example = "1"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "user_id",
						required = false,
						description = "用户 ID 回退（可选；仅 claims.user_id≤0 时读取；正 Long）",
						schema = @Schema(type = "string"),
						example = "101"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "company_id",
						required = false,
						description = "公司 ID 回退（可选；仅 claims.company_id≤0 时读取；正 Long）",
						schema = @Schema(type = "string"),
						example = "38")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功 data 恒 {status}（是否已赞）。失败同 200：嵌入 422 参数错误。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontRatePraiseCheckSuccessEnvelopeDoc.class,
									OrdersFrontRatePraiseCheckBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-params",
											summary = "参数异常（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
	@FrontAuth
	@GetMapping(
			value = "/rate/praise/check/{rate_id}",
			name = "评价点赞验证",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Boolean>>> ratePraiseCheck(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("rate_id") String rateIdRaw) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		long userId = longVal(auth.get("user_id"));
		if (userId <= 0L) {
			userId = longVal(merged.get("user_id"));
		}
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			companyId = longVal(merged.get("company_id"));
		}
		if (userId <= 0L || companyId <= 0L) {
			throw new ResourceException("参数错误");
		}
		if (rateIdRaw == null || !StringUtils.hasText(rateIdRaw.trim())) {
			throw new ResourceException("参数错误");
		}
		String trimmed = rateIdRaw.trim();
		long rateId;
		try {
			rateId = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("参数错误");
		}
		if (rateId <= 0L) {
			throw new ResourceException("参数错误");
		}
		boolean status = wxappTradeRatePraiseCheckService.ratePraiseCheck(companyId, userId, rateId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", status)));
	}

	@Operation(
			summary = "点赞状态",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案；claims company_id/user_id≤0 → 嵌入 422 参数错误（无 query 回退）。"
							+ "rate_ids query 必填（**JSON 数组字符串**；缺失/空串/\"0\" → **嵌入 400** 参数异常；"
							+ "解析失败/非数组/元素 null/嵌套/布尔/浮点/整数 0/文本 \"0\"/空数组 → 嵌入 422 参数错误；"
							+ "整数元素规范化 String.valueOf(long)，文本原样，保持顺序）。"
							+ "data 恒 {list}：动态键 Map（键=规范化 rate 键，值恒 {praise_status} 布尔，Redis ratePraiseUser 判定）。"
							+ "副作用：无（只读 Redis）。",
			operationId = "h5app.wxapp.order.ratePraise.status",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "rate_ids",
						required = true,
						description = "评价 ID 集合（**必填**；JSON 数组字符串，元素整数（非 0）或非 \"0\" 文本；"
								+ "缺失/空串/\"0\" → 嵌入 400 参数异常；其余非法形态 → 嵌入 422 参数错误）",
						schema = @Schema(type = "string"),
						example = "[1,2]")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data 恒 {list}（动态键 → {praise_status}）。失败同 200：**嵌入 400** 参数异常或嵌入 422 参数错误。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontRatePraiseStatusSuccessEnvelopeDoc.class,
									OrdersFrontRatePraiseStatusParam400EnvelopeDoc.class,
									OrdersFrontRatePraiseStatusBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":{\"1\":{\"praise_status\":true},\"2\":{\"praise_status\":false}}}}"),
									@ExampleObject(
											name = "fail-missing",
											summary = "rate_ids 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数异常\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-json",
											summary = "JSON 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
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
	@FrontAuth
	@GetMapping(
			value = "/ratePraise/status",
			name = "点赞状态",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> ratePraiseStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "rate_ids", required = false) String rateIdsRaw) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = longVal(auth.get("company_id"));
		long userId = longVal(auth.get("user_id"));
		if (companyId <= 0L || userId <= 0L) {
			throw new ResourceException("参数错误");
		}

		if (rateIdsRaw == null || rateIdsRaw.isEmpty() || "0".equals(rateIdsRaw)) {
			throw new BadRequestException("参数异常");
		}
		JsonNode root;
		try {
			root = objectMapper.readTree(rateIdsRaw);
		} catch (JsonProcessingException e) {
			throw new ResourceException("参数错误");
		}
		if (!root.isArray()) {
			throw new ResourceException("参数错误");
		}
		List<String> orderedKeys = new ArrayList<>();
		for (JsonNode node : root) {
			if (node == null || node.isNull()) {
				throw new ResourceException("参数错误");
			}
			if (node.isArray() || node.isObject()) {
				throw new ResourceException("参数错误");
			}
			if (node.isBoolean()) {
				throw new ResourceException("参数错误");
			}
			if (node.isNumber()) {
				if (node.isFloatingPointNumber()) {
					throw new ResourceException("参数错误");
				}
				if (!node.isIntegralNumber()) {
					throw new ResourceException("参数错误");
				}
				long lv = node.longValue();
				if (lv == 0L) {
					throw new ResourceException("参数错误");
				}
				orderedKeys.add(String.valueOf(lv));
				continue;
			}
			if (node.isTextual()) {
				String t = node.asText();
				if ("0".equals(t)) {
					throw new ResourceException("参数错误");
				}
				orderedKeys.add(t);
				continue;
			}
			throw new ResourceException("参数错误");
		}
		if (orderedKeys.isEmpty()) {
			throw new ResourceException("参数错误");
		}

		Map<String, Object> data =
				wxappTradeRatePraiseStatusService.ratePraiseStatus(companyId, userId, orderedKeys);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "点赞数量",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 解析：claims → H5_COMPANY_ID 属性（FrontNoAuth 匿名链：query appid → header authorizer-appid → "
							+ "固定租户配置 → query company_id → Origin 域名），全缺/≤0 → 真实 401 Dingo 401001 固定文案（「无权访问该API,非法访问！」不透出）；禁用 JWT → 401002。"
							+ "path rate_id 必填（空白/\"0\" → 嵌入 422 参数错误；非 Long/负数 → 422 评价不存在）。"
							+ "data 恒 {count}：Redis ratePraise[rate_id]，缺失/空白/\"0\"/非数字 → 0。"
							+ "**不校验评价存在性**（仅查 Redis）。副作用：无（只读 Redis）。",
			operationId = "h5app.wxapp.order.rate.praise.num",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH,
						name = "rate_id",
						required = true,
						description = "评价自增 ID（**必填**；空白/\"0\" → 422 参数错误；非 Long/负数 → 422 评价不存在）",
						schema = @Schema(type = "string"),
						example = "1"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "appid",
						required = false,
						description = "匿名公司 appid（可选；优先于 header authorizer-appid；查无 → 真实 401）",
						schema = @Schema(type = "string"),
						example = "wx1234567890"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER,
						name = "authorizer-appid",
						required = false,
						description = "匿名公司 appid（可选；query appid 缺失时读取）",
						schema = @Schema(type = "string"),
						example = "wx1234567890"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "company_id",
						required = false,
						description = "匿名公司 ID（可选；仅 appid 缺失且无固定租户配置时回退读取；再回退 Origin 域名）",
						schema = @Schema(type = "string"),
						example = "38"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER,
						name = "Authorization",
						required = false,
						description = "可选会员 JWT（Bearer <token>；验签通过 → claims company；缺失/非法 → 匿名链路；禁用 → 401002）",
						schema = @Schema(type = "string"),
						example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功 data 恒 {count}（缺失 → 0）。失败同 200：嵌入 422（参数错误 / 评价不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontRatePraiseNumSuccessEnvelopeDoc.class,
									OrdersFrontRatePraiseNumBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"count\":3}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "rate_id 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"评价不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 company 回退全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002（HTTP 仍 401）。",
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
	@FrontNoAuth
	@GetMapping(
			value = "/rate/praise/num/{rate_id}",
			name = "点赞数量",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Integer>>> ratePraiseNum(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("rate_id") String rateIdRaw) {
		Map<String, Object> auth = resolveFrontNoAuthClaims(request);
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			companyId = longVal(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}

		validatePositiveRateIdFromPath(rateIdRaw);
		long rateId = Long.parseLong(rateIdRaw.trim());

		int count = wxappTradeRatePraiseNumService.ratePraiseNum(String.valueOf(rateId));
		return ResponseEntity.ok(ApiResult.ok(Map.of("count", count)));
	}

	@Operation(
			summary = "评价列表",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 解析：claims → H5_COMPANY_ID 属性（FrontNoAuth 匿名链：query appid → header authorizer-appid → "
							+ "固定租户配置 → query company_id → Origin 域名），全缺/≤0 → 真实 401 Dingo 401001 固定文案；禁用 JWT → 401002。"
							+ "item_id 必填（缺失/空白/非 Long/<1 → **嵌入 400** 商品ID异常）；page 默认 1、pageSize 默认 20（≤0/非数字回退默认，无上限）；"
							+ "order_type 可选（=pointsmall 查积分商城商品表，其余走普通表）。"
							+ "item_id → goods_id 后按 goods_id+company_id+disabled=false+PUBLISHED 查询。"
							+ "sort=recommend（默认，非法回退）/latest/star_desc/star_asc，均先 is_top DESC, top_time DESC。"
							+ "has_pic=1/true/yes 只看 rate_pic_num>0；lexicon_id 正整数按 trade_rate_tag_rel 过滤，非法当没传。"
							+ "data 恒 {total_count,list}（行 24 键：原 23 键 + is_top；布尔归一 + avatar/username〔脱敏 (n-1)*+末字符，缺失→匿名用户〕/praise_num/reply{total_count}）；"
							+ "**商品查无/goods_id 异常 → data=[]**。副作用：无（只读）。",
			operationId = "h5app.wxapp.order.rate.list",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "item_id",
						required = true,
						description = "商品 item ID（**必填**；缺失/空白/非 Long/<1 → 嵌入 400 商品ID异常；商品查无 → data=[]）",
						schema = @Schema(type = "string"),
						example = "1001"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "page",
						required = false,
						description = "页码（可选；默认 1；≤0/非数字回退 1）",
						schema = @Schema(type = "integer", defaultValue = "1"),
						example = "1"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "pageSize",
						required = false,
						description = "每页条数（可选；默认 20；≤0/非数字回退 20；无上限校验）",
						schema = @Schema(type = "integer", defaultValue = "20"),
						example = "20"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "order_type",
						required = false,
						description = "订单类型（可选；=pointsmall 查积分商城商品表；其余值走普通商品表）",
						schema = @Schema(type = "string"),
						example = "normal"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "sort",
						required = false,
						description = "排序（可选；recommend/latest/star_desc/star_asc；不传或非法回退 recommend）",
						schema = @Schema(type = "string", defaultValue = "recommend"),
						example = "recommend"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "has_pic",
						required = false,
						description = "只看有图（可选；1/true/yes 过滤 rate_pic_num>0；其它当未勾选）",
						schema = @Schema(type = "string"),
						example = "1"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "lexicon_id",
						required = false,
						description = "标签词 ID（可选；正整数按已打标关联过滤；非法当没传）",
						schema = @Schema(type = "string"),
						example = "9"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "appid",
						required = false,
						description = "匿名公司 appid（可选；优先于 header authorizer-appid；查无 → 真实 401）",
						schema = @Schema(type = "string"),
						example = "wx1234567890"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER,
						name = "authorizer-appid",
						required = false,
						description = "匿名公司 appid（可选；query appid 缺失时读取）",
						schema = @Schema(type = "string"),
						example = "wx1234567890"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "company_id",
						required = false,
						description = "匿名公司 ID（可选；仅 appid 缺失且无固定租户配置时回退读取；再回退 Origin 域名）",
						schema = @Schema(type = "string"),
						example = "38"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER,
						name = "Authorization",
						required = false,
						description = "可选会员 JWT（Bearer <token>；验签通过 → claims company；缺失/非法 → 匿名链路；禁用 → 401002）",
						schema = @Schema(type = "string"),
						example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。data 恒 {total_count,list}（行 24 键，含 is_top）；商品查无/goods_id 异常 data=[]。失败同 200：**嵌入 400** 商品ID异常。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontRateListSuccessEnvelopeDoc.class,
									OrdersFrontRateListSuccessEnvelopeDoc.OrdersFrontRateListEmptyEnvelopeDoc.class,
									OrdersFrontRateListParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "评价分页（行 24 键，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":12,\"list\":[{\"rate_id\":1,\"company_id\":38,"
															+ "\"item_id\":1001,\"goods_id\":501,\"order_id\":\"202612070001\",\"user_id\":101,"
															+ "\"rate_pic\":\"https://example.com/rate/1.jpg\",\"rate_pic_num\":1,\"content\":\"质量很好，物流快\","
															+ "\"content_len\":27,\"is_reply\":false,\"disabled\":false,\"anonymous\":false,\"star\":5,"
															+ "\"created\":1765123200,\"updated\":1765123200,\"unionid\":\"oX1234567890\",\"item_spec_desc\":\"红色\","
															+ "\"order_type\":\"normal\",\"is_top\":false,\"avatar\":\"https://cdn.example.com/h.jpg\",\"username\":\"**三\","
															+ "\"praise_num\":3,\"reply\":{\"total_count\":1}}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "商品查无（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-param",
											summary = "item_id 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"商品ID异常\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 company 回退全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002（HTTP 仍 401）。",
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
	@FrontNoAuth
	@GetMapping(value = "/rate/list", name = "评价列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getRateList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "item_id", required = false) String itemIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "20") String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(value = "order_type", required = false) String orderType,
			@Parameter(hidden = true) @RequestParam(value = "sort", required = false) String sort,
			@Parameter(hidden = true) @RequestParam(value = "has_pic", required = false) String hasPic,
			@Parameter(hidden = true) @RequestParam(value = "lexicon_id", required = false) String lexiconId) {
		if (itemIdRaw == null || !StringUtils.hasText(itemIdRaw.trim())) {
			throw new BadRequestException("商品ID异常");
		}
		String trimmedItem = itemIdRaw.trim();
		long itemId;
		try {
			itemId = Long.parseLong(trimmedItem);
		} catch (NumberFormatException e) {
			throw new BadRequestException("商品ID异常");
		}
		if (itemId < 1L) {
			throw new BadRequestException("商品ID异常");
		}

		int page = parsePositiveIntWithDefault(pageRaw, 1);
		int pageSize = parsePositiveIntWithDefault(pageSizeRaw, 20);
		page = Math.max(1, page);
		pageSize = Math.max(1, pageSize);

		Map<String, Object> auth = resolveFrontNoAuthClaims(request);
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			companyId = longVal(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}

		Object data =
				wxappTradeRateListService.getRateList(
						companyId, itemId, page, pageSize, orderType, sort, hasPic, lexiconId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "评价汇总",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth。item_id 必填（缺失/空白/非 Long/<1 → **嵌入 400** 商品ID异常）；"
							+ "order_type 可选（=pointsmall 查积分商城商品表）。"
							+ "按 SPU 已发布评价返回 avg_star、total_count、stars（5～1 档 count/percent）、tags（当前绑定 TAG 词及数量）。"
							+ "商品查无/goods_id 异常 → 零值对象。副作用：无（只读）。",
			operationId = "h5app.wxapp.order.rate.summary",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "item_id",
						required = true,
						description = "商品 item ID（必填；缺失/空白/非 Long/<1 → 嵌入 400 商品ID异常）",
						schema = @Schema(type = "string"),
						example = "1001"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "order_type",
						required = false,
						description = "订单类型（可选；=pointsmall 查积分商城商品表）",
						schema = @Schema(type = "string"),
						example = "normal")
			})
	@io.swagger.v3.oas.annotations.security.SecurityRequirements
	@FrontNoAuth
	@GetMapping(value = "/rate/summary", name = "评价汇总", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getRateSummary(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "item_id", required = false) String itemIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "order_type", required = false) String orderType) {
		if (itemIdRaw == null || !StringUtils.hasText(itemIdRaw.trim())) {
			throw new BadRequestException("商品ID异常");
		}
		long itemId;
		try {
			itemId = Long.parseLong(itemIdRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("商品ID异常");
		}
		if (itemId < 1L) {
			throw new BadRequestException("商品ID异常");
		}

		Map<String, Object> auth = resolveFrontNoAuthClaims(request);
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			companyId = longVal(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}

		Object data = wxappTradeRateListService.getRateSummary(companyId, itemId, orderType);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "评价详情",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 解析：claims → H5_COMPANY_ID 属性（FrontNoAuth 匿名链：query appid → header authorizer-appid → "
							+ "固定租户配置 → query company_id → Origin 域名），全缺/≤0 → 真实 401 Dingo 401001 固定文案；禁用 JWT → 401002。"
							+ "path rate_id 必填（空白/非 Long → **嵌入 400** 评价id参数异常）。无 query/body 业务入参。"
							+ "data 恒 23 键：评价行 19 键（item_spec_desc 同键去重；is_reply/disabled/anonymous 布尔）+ avatar/username（微信信息，昵称>4 码点脱敏前 4+***）"
							+ "+ praise_num（Redis ratePraise）+ reply_count（回复计数）；star 可 null。"
							+ "**查无兜底**：selectById 查无 → data 恒 5 键 {avatar:\"\",username:\"\",praise_num:0,reply_count:0,item_spec_desc:\"\"}"
							+ "（selectById 不带 company_id 条件，跨租户可读——代码现状）。"
							+ "副作用：无（只读 SELECT + Redis 读 + 会员微信信息读）。",
			operationId = "h5app.wxapp.order.rate.detail",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH,
						name = "rate_id",
						required = true,
						description = "评价自增 ID（**必填**；空白/非 Long → 嵌入 400 评价id参数异常；查无 → 5 键兜底）",
						schema = @Schema(type = "string"),
						example = "1"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "appid",
						required = false,
						description = "匿名公司 appid（可选；优先于 header authorizer-appid；查无 → 真实 401）",
						schema = @Schema(type = "string"),
						example = "wx1234567890"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER,
						name = "authorizer-appid",
						required = false,
						description = "匿名公司 appid（可选；query appid 缺失时读取）",
						schema = @Schema(type = "string"),
						example = "wx1234567890"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "company_id",
						required = false,
						description = "匿名公司 ID（可选；仅 appid 缺失且无固定租户配置时回退读取；再回退 Origin 域名）",
						schema = @Schema(type = "string"),
						example = "38"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER,
						name = "Authorization",
						required = false,
						description = "可选会员 JWT（Bearer <token>；验签通过 → claims company；缺失/非法 → 匿名链路；禁用 → 401002）",
						schema = @Schema(type = "string"),
						example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。命中 data 恒 23 键评价详情；查无 data 恒 5 键空值兜底。失败同 200：**嵌入 400** 评价id参数异常。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontRateDetailSuccessEnvelopeDoc.class,
									OrdersFrontRateDetailSuccessEnvelopeDoc.OrdersFrontRateDetailEmptyEnvelopeDoc.class,
									OrdersFrontRateDetailParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "评价详情（23 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"rate_id\":1,\"company_id\":38,\"item_id\":1001,"
															+ "\"goods_id\":501,\"order_id\":\"202612070001\",\"user_id\":101,"
															+ "\"rate_pic\":\"https://example.com/rate/1.jpg\",\"rate_pic_num\":1,"
															+ "\"content\":\"质量很好，物流快\",\"content_len\":27,\"created\":1765123200,\"updated\":1765123200,"
															+ "\"unionid\":\"oX1234567890\",\"item_spec_desc\":\"红色\",\"order_type\":\"normal\","
															+ "\"is_reply\":false,\"disabled\":false,\"anonymous\":false,\"star\":5,"
															+ "\"avatar\":\"https://cdn.example.com/h.jpg\",\"username\":\"微信用户***\",\"praise_num\":3,\"reply_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无兜底（5 键空值）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"avatar\":\"\",\"username\":\"\",\"praise_num\":0,\"reply_count\":0,\"item_spec_desc\":\"\"}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "rate_id 非 Long（嵌入 400）",
											value = "{\"data\":{\"message\":\"评价id参数异常\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 company 回退全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002（HTTP 仍 401）。",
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
	@FrontNoAuth
	@GetMapping(
			value = "/rate/detail/{rate_id}",
			name = "评价详情",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getRateDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("rate_id") String rateId) {
		if (rateId == null || rateId.isBlank()) {
			throw new BadRequestException("评价id参数异常");
		}
		String trimmed = rateId.trim();
		long rateIdLong;
		try {
			rateIdLong = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			throw new BadRequestException("评价id参数异常");
		}

		Map<String, Object> auth = resolveFrontNoAuthClaims(request);
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			companyId = longVal(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}

		Map<String, Object> data = wxappTradeRateDetailService.getRateDetail(companyId, rateIdLong);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private Map<String, Object> resolveFrontNoAuthClaims(HttpServletRequest request) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth instanceof Map<?, ?> authRaw) {
			return toStringKeyMap(authRaw);
		}
		rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (rawAuth instanceof Map<?, ?> authRaw2) {
			return toStringKeyMap(authRaw2);
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		auth.put("company_id", request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		auth.put("user_id", 0L);
		return auth;
	}

	private static void validatePositiveRateIdFromPath(String rateIdRaw) {
		if (rateIdRaw == null || !StringUtils.hasText(rateIdRaw.trim())) {
			throw new ResourceException("参数错误");
		}
		String trimmed = rateIdRaw.trim();
		if ("0".equals(trimmed)) {
			throw new ResourceException("参数错误");
		}
		long rateId;
		try {
			rateId = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("评价不存在");
		}
		if (rateId < 0L) {
			throw new ResourceException("评价不存在");
		}
		if (rateId == 0L) {
			throw new ResourceException("参数错误");
		}
	}

	private static Map<String, Object> toStringKeyMap(Map<?, ?> raw) {
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : raw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		return auth;
	}

	private static long longVal(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static int parsePositiveIntWithDefault(String raw, int defaultValue) {
		if (raw == null) {
			return defaultValue;
		}
		String trimmed = raw.trim();
		try {
			int v = Integer.parseInt(trimmed);
			return v <= 0 ? defaultValue : v;
		} catch (NumberFormatException e) {
			return defaultValue;
		}
	}

	@Operation(
			summary = "回复列表",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 解析：claims → query company_id → H5_COMPANY_ID 属性（FrontNoAuth 匿名链：query appid → "
							+ "header authorizer-appid → 固定租户配置 → query company_id → Origin 域名），全缺/≤0 → 真实 401 Dingo 401001 固定文案；禁用 JWT → 401002。"
							+ "rate_id 必填（缺失/空白/\"0\" → **嵌入 400** 参数异常；纯数字 Long 精确匹配，其余字符串比较）；"
							+ "page 默认 1（≤0/非数字回退）；pageSize 默认 20（负数/非数字回退；**0 合法 → 只回计数 {total_count,list:[]}**）。"
							+ "ORDER BY operator_id DESC, created DESC。data 恒 {total_count,list}（行 11 键：回复 10 键 + username——"
							+ "buyer 微信昵称脱敏〔>4 码点前 4+***〕/seller 固定 管理员回复/其余空串）。副作用：无（只读）。",
			operationId = "h5app.wxapp.order.replyRate.list",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "rate_id",
						required = true,
						description = "评价 ID（**必填**；缺失/空白/\"0\" → 嵌入 400 参数异常；纯数字精确匹配，其余字符串比较）",
						schema = @Schema(type = "string"),
						example = "1"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "page",
						required = false,
						description = "页码（可选；默认 1；≤0/非数字回退 1）",
						schema = @Schema(type = "integer", defaultValue = "1"),
						example = "1"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "pageSize",
						required = false,
						description = "每页条数（可选；默认 20；负数/非数字回退 20；**0 → 只回计数 list=[]**）",
						schema = @Schema(type = "integer", defaultValue = "20"),
						example = "20"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "appid",
						required = false,
						description = "匿名公司 appid（可选；优先于 header authorizer-appid；查无 → 真实 401）",
						schema = @Schema(type = "string"),
						example = "wx1234567890"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER,
						name = "authorizer-appid",
						required = false,
						description = "匿名公司 appid（可选；query appid 缺失时读取）",
						schema = @Schema(type = "string"),
						example = "wx1234567890"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "company_id",
						required = false,
						description = "匿名公司 ID（可选；claims 缺失时优先于属性回退读取；再回退匿名链）",
						schema = @Schema(type = "string"),
						example = "38"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER,
						name = "Authorization",
						required = false,
						description = "可选会员 JWT（Bearer <token>；验签通过 → claims company；缺失/非法 → 匿名链路；禁用 → 401002）",
						schema = @Schema(type = "string"),
						example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。data 恒 {total_count,list}（行 11 键；pageSize=0 → list=[]）。失败同 200：**嵌入 400** 参数异常。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontReplyRateListSuccessEnvelopeDoc.class,
									OrdersFrontReplyRateListParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "回复分页（行 11 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":[{\"reply_id\":2,\"rate_id\":1,"
															+ "\"company_id\":38,\"user_id\":null,\"operator_id\":1,\"content\":\"感谢惠顾\",\"content_len\":12,"
															+ "\"role\":\"seller\",\"created\":1765123200,\"unionid\":null,\"username\":\"管理员回复\"},"
															+ "{\"reply_id\":1,\"rate_id\":1,\"company_id\":38,\"user_id\":101,\"operator_id\":null,"
															+ "\"content\":\"感谢支持！\",\"content_len\":15,\"role\":\"buyer\",\"created\":1765123100,"
															+ "\"unionid\":\"oX1234567890\",\"username\":\"微信用户***\"}]}}"),
									@ExampleObject(
											name = "success-count-only",
											summary = "pageSize=0（只回计数）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "rate_id 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数异常\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或 company 回退全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）；禁用 JWT → 401002（HTTP 仍 401）。",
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
	@FrontNoAuth
	@GetMapping(
			value = "/replyRate/list",
			name = "回复列表",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getReplyRateList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "rate_id", required = false) String rateIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "20") String pageSizeRaw) {
		if (rateIdRaw == null) {
			throw new BadRequestException("参数异常");
		}
		String t = rateIdRaw.trim();
		if (t.isEmpty() || "0".equals(t)) {
			throw new BadRequestException("参数异常");
		}

		int page = parsePositiveIntWithDefault(pageRaw, 1);
		page = Math.max(1, page);
		int pageSize = parseReplyListPageSize(pageSizeRaw);

		Map<String, Object> auth = resolveFrontNoAuthClaims(request);
		Map<String, Object> query = FlexibleHttpServletParameterMap.toObjectMap(request);
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			companyId = longVal(query.get("company_id"));
		}
		if (companyId <= 0L) {
			companyId = longVal(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}

		Map<String, Object> data = wxappTradeRateReplyListService.getReplyRateList(companyId, t, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parseReplyListPageSize(String raw) {
		if (raw == null || raw.isBlank()) {
			return 20;
		}
		try {
			int v = Integer.parseInt(raw.trim());
			if (v < 0) {
				return 20;
			}
			return v;
		} catch (NumberFormatException e) {
			return 20;
		}
	}
}
