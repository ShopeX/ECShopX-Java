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

package cn.shopex.ecshopx.community.api.front.v1.chief;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.community.api.admin.v1.CommunityAdminRequestMerge;
import cn.shopex.ecshopx.community.service.CommunityChiefService;
import cn.shopex.ecshopx.community.service.chief.CommunityBuyerWriteoffService;
import cn.shopex.ecshopx.community.service.chief.CommunityChiefBatchWriteoffService;
import cn.shopex.ecshopx.community.service.chief.CommunityChiefQrWriteoffService;
import cn.shopex.ecshopx.community.service.front.CommunityFrontOrderListService;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityWriteoffSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityWriteoffBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityOrderListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityBatchWriteoffBodyDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityBatchWriteoffSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityBatchWriteoffBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityBatchWriteoffDenied403EnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityQrWriteoffBodyDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityQrWriteoffSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityQrWriteoffBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityFrontServerErrorEnvelopeDoc;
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
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-社区团购订单", description = "团长订单与核销（community chief front）")
@RestController("communityFrontChiefV1Order")
@RequestMapping("/api/v1/h5app")
public class CommunityOrderController {

	private final CommunityChiefService communityChiefService;
	private final CommunityChiefBatchWriteoffService communityChiefBatchWriteoffService;
	private final CommunityChiefQrWriteoffService communityChiefQrWriteoffService;
	private final CommunityBuyerWriteoffService communityBuyerWriteoffService;
	private final CommunityFrontOrderListService communityFrontOrderListService;

	public CommunityOrderController(
			CommunityChiefService communityChiefService,
			CommunityChiefBatchWriteoffService communityChiefBatchWriteoffService,
			CommunityChiefQrWriteoffService communityChiefQrWriteoffService,
			CommunityBuyerWriteoffService communityBuyerWriteoffService,
			CommunityFrontOrderListService communityFrontOrderListService) {
		this.communityChiefService = communityChiefService;
		this.communityChiefBatchWriteoffService = communityChiefBatchWriteoffService;
		this.communityChiefQrWriteoffService = communityChiefQrWriteoffService;
		this.communityBuyerWriteoffService = communityBuyerWriteoffService;
		this.communityFrontOrderListService = communityFrontOrderListService;
	}

	@Operation(
			summary = "团长订单列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id 缺陷/claims"
					+ " 非 Map/user_id 与 sub 均 0 → 401。**双分支**：is_seller=1（宽松 int）且 JWT chief_id>0 → 团长分支（本团长关联单"
					+ " order_id IN，activity_id>0 附加过滤；statistics 实算：totalFee 分/appliedTotalNum=CANCEL 数/applie"
					+ "dTotalRefundFee，统计去除状态类过滤）；否则会员分支（user_id 过滤 + act_id；statistics 恒 0）。query：page/pageSiz"
					+ "e（缺省 1/20；≤0/非数字 → 缺省）；time_start_begin/time_start_end（create_time 区间）；mobile；order_type"
					+ " 缺省 normal；order_class 缺省 community；status 枚举 switch（1 待发货 PAYED/WAIT_BUYER_CONFIRM+NOTZ"
					+ "ITI；3 已完成 DONE×3；4 待自提 PAYED+PENDING；5 待付款 NOTPAY+auto_cancel>now；6 PAYED+NOTZITI；7 DONE"
					+ "+is_rate 缺省 0；其他无附加）；is_rate（status=7 时）。data 恒 3 键 {list,pager,statistics}；行=orders nor"
					+ "mal 族订单行（**schema 复用 OrdersListNormalRow**）+ 社区 enrich（community_info 19 键/member 47 键/s"
					+ "ource_name/distributor_info/self_delivery_*/orders_purchase_info/total_num/auto_cancel_s"
					+ "econds/items[].sale_price）+ 售后块（can_apply_aftersales/appliedTotalRefundFee/items[].left_"
					+ "aftersales_num/show_aftersales；ziti+DONE 覆盖 delivery_item_num）。只读。",
			operationId = "h5app.wxapp.community.orders.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；≤0/非数字 → 1）", example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 20；≤0/非数字 → 20）", example = "20", schema = @Schema(type = "string", defaultValue = "20")),
				@Parameter(name = "is_seller", in = ParameterIn.QUERY,
						description = "团长视角（=1 且 JWT chief_id>0 → 团长分支；否则会员分支）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "activity_id", in = ParameterIn.QUERY,
						description = "活动 id（>0 才生效；团长分支过滤关联/会员分支 act_id）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "time_start_begin", in = ParameterIn.QUERY,
						description = "创建时间起（非空白才生效；与 time_start_end 成对）", schema = @Schema(type = "string")),
				@Parameter(name = "time_start_end", in = ParameterIn.QUERY,
						description = "创建时间止", schema = @Schema(type = "string")),
				@Parameter(name = "mobile", in = ParameterIn.QUERY,
						description = "手机号过滤（trim 非空才生效）", schema = @Schema(type = "string")),
				@Parameter(name = "order_type", in = ParameterIn.QUERY,
						description = "订单类型（缺省 normal）", example = "normal", schema = @Schema(type = "string", defaultValue = "normal")),
				@Parameter(name = "order_class", in = ParameterIn.QUERY,
						description = "订单族（缺省 community）", example = "community", schema = @Schema(type = "string", defaultValue = "community")),
				@Parameter(name = "status", in = ParameterIn.QUERY,
						description = "状态标签（1/3/4/5/6/7 映射见描述；其他无附加条件）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "is_rate", in = ParameterIn.QUERY,
						description = "评价过滤（status=7 时生效；缺省 0）", example = "0", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={list,pager,statistics}（行=orders normal 行 + 社区 enrich + 售后块，键集见 schema）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityOrderListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（list=[]；statistics 会员分支恒 0；行键集见 OrdersListNormalRow + CommunityOrderListData 描述）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"pager\":{\"count\":0,\"page_no\":1,\"page_size\":20},\"statistics\":{\"totalFee\":0,\"appliedTotalNum\":0,\"appliedTotalRefundFee\":0}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id/claims/user_id 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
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
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/community/orders", name = "团长订单列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getOrderList(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long userId = CommunityChiefService.parseUserIdLoose(claims.get("user_id"));
		if (userId == 0L) {
			userId = CommunityChiefService.parseUserIdLoose(claims.get("sub"));
		}
		if (userId == 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		long chiefIdFromJwt = CommunityChiefService.parseUserIdLoose(claims.get("chief_id"));
		Map<String, Object> data =
				communityFrontOrderListService.loadOrderList(companyId, userId, chiefIdFromJwt, request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "导出团购订单",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（缺失/无效 → 真实 401 Dingo {code:401001}；claims.disabled → 真实 403 Dingo {code:403001}）。"
					+ "**桩端点**：方法体仅返回 HTTP 200 空响应体（ResponseEntity<Void>），无入参、不读取 JWT 属性、无任何业务逻辑/副作用。"
					+ "类级 DINGO/DINGO_400/unauthorized=true（本方法不触发）。",
			operationId = "h5app.wxapp.community.orders.export"
			)
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200 **空响应体**（桩端点，无 JSON）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：H5 Bearer JWT 缺失/无效/过期 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案「服务器内部错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/community/orders/export", name = "导出团购订单")
	public ResponseEntity<Void> exportActivityOrderData() {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "一键核销",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id/claims 缺陷"
					+ " → 401；非团长 → ForbiddenException 被捕获重抛 → **嵌入 403 只有团长可以核销订单**（与通用「只有团长才能操作」文案不同）。@Flexib"
					+ "leBody(required=false)：JSON CT query 非空白先入 + body putAll；activity_id 宽松解析（null/非数字 → 0 →"
					+ " 422 活动ID必填）。守卫（422）：活动无行/他租户/**chief 不匹配** → 活动不存在（同文案）；delivery_status≠SUCCESS → 未确认收货"
					+ "不能核销；逐单核销守卫：此订单不存在！/核销操作无效/订单类型不允许核销/订单未支付，无法核销/订单取消状态不允许核销/订单状态已变更，无法核销（CAS PENDING）。副作"
					+ "用：待核销社区单逐单独立事务核销（三状态 DONE + 售后窗口 + 过程日志 + 提交后 dispatch）；**中途失败已核销单不回滚**；无待核销单仍返回 true。成功"
					+ " data 恒 {status:true}。",
			operationId = "h5app.wxapp.community.orders.batch_writeoff",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "activity_id 必填（宽松解析 >0）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunityBatchWriteoffBodyDoc.class),
											examples =
													@ExampleObject(
															name = "batch-writeoff-body",
															summary = "按活动一键核销",
															value = "{\"activity_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={status:true}。失败：data.status_code=422（九种文案）或 403（只有团长可以核销订单）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityBatchWriteoffSuccessEnvelopeDoc.class,
													CommunityBatchWriteoffBizFailEnvelopeDoc.class,
													CommunityBatchWriteoffDenied403EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "核销完成（status=true；无待核销单也 true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-activity-id",
											summary = "activity_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-received",
											summary = "未确认收货（嵌入 422）",
											value = "{\"data\":{\"message\":\"未确认收货不能核销\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-chief",
											summary = "非团长（嵌入 403，专属文案）",
											value = "{\"data\":{\"message\":\"只有团长可以核销订单\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id/claims 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；已核销单不回滚。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/community/orders/batch_writeoff", name = "一键核销")
	public ResponseEntity<ApiResult<Map<String, Object>>> batchWriteoff(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long chiefId;
		try {
			chiefId = communityChiefService.resolveChiefIdForH5(companyId, claims);
		} catch (ForbiddenException ex) {
			throw new ForbiddenException("只有团长可以核销订单");
		}
		Map<String, Object> merged = CommunityAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		long activityId = parseLongLoose(merged.get("activity_id"));
		if (chiefId <= 0L) {
			throw new ForbiddenException("只有团长可以核销订单");
		}
		communityChiefBatchWriteoffService.executeBatchWriteoff(companyId, chiefId, activityId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "扫码核销",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id/claims 缺陷"
					+ " → 401；非团长 → 嵌入 403 只有团长可以核销订单（捕获重抛专属文案）。code 必填（trim 空白 → controller Resource → **嵌入 42"
					+ "2 code参数必填**，类级 DINGO_400 但 Resource 走 422）。解析链（422）：Redis orderziticode:{code} 无映射/非法 →"
					+ " 核销码已过期；订单无行 → 订单不存在；关联无行/chief 不匹配 → 只能核销自己开团的订单；**code 前 6 位前导数字 ≠ 订单 ziti_code → 核销自提"
					+ "订单有误**；已完成自提/未处理取消申请 → 对应文案；chief 核销守卫（订单类型/支付/取消状态/CAS）同批量核销。副作用：事务核销三状态 DONE + 售后窗口 + "
					+ "过程日志 + 提交后 dispatch。成功 data=核销后重查订单行 125 键原样（复用 CommunityWriteoffOrderData）。",
			operationId = "h5app.wxapp.community.orders.qr_writeoff",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "code 必填",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunityQrWriteoffBodyDoc.class),
											examples =
													@ExampleObject(
															name = "qr-writeoff-body",
															summary = "扫会员自提码",
															value = "{\"code\":\"123456abcdef\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=核销后订单行 125 键（schema 复用）。失败：data.status_code=422（十三种文案）或 403（只有团长可以核销订单）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityQrWriteoffSuccessEnvelopeDoc.class,
													CommunityQrWriteoffBizFailEnvelopeDoc.class,
													CommunityBatchWriteoffDenied403EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "核销成功（125 键订单行；关键字段截选，完整键集见 CommunityWriteoffOrderData）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":202601010001,\"order_status\":\"DONE\",\"ziti_status\":\"DONE\",\"delivery_status\":\"DONE\"}}"),
									@ExampleObject(
											name = "fail-code",
											summary = "code 空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"code参数必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-expired",
											summary = "核销码无映射（嵌入 422）",
											value = "{\"data\":{\"message\":\"核销码已过期\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-prefix",
											summary = "前缀与 ziti_code 不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"核销自提订单有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-chief",
											summary = "非团长（嵌入 403）",
											value = "{\"data\":{\"message\":\"只有团长可以核销订单\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id/claims 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常事务回滚后走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/community/orders/qr_writeoff", name = "扫码核销")
	public ResponseEntity<ApiResult<Map<String, Object>>> writeoffQR(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long chiefId;
		try {
			chiefId = communityChiefService.resolveChiefIdForH5(companyId, claims);
		} catch (ForbiddenException ex) {
			throw new ForbiddenException("只有团长可以核销订单");
		}
		Map<String, Object> merged = CommunityAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Object codeRaw = merged.get("code");
		String codeString = codeRaw == null ? "" : codeRaw.toString().trim();
		if (!StringUtils.hasText(codeString)) {
			throw new ResourceException("code参数必填");
		}
		Map<String, Object> data =
				communityChiefQrWriteoffService.executeQrWriteoff(companyId, chiefId, codeString);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "自助核销",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / 403 disabled 403001）；方法内 H5"
					+ "_COMPANY_ID 缺失/非数字/≤0、claims 非 Map、user_id 与 sub 均解析 0 → 真实 401 Dingo 401001（unauthorize"
					+ "d=true 原文不透传）。path order_id：**前导数字解析**（^[+-]?\\\\d+；无前导数字 → 0；超 long → ±MAX）≤0 → 嵌入 422「"
					+ "订单不存在」。无 body。守卫（422）：本租户无行 → 订单不存在；order.user_id ≠ JWT 会员 → 只能核销自己跟团的订单；ziti+order 均 DO"
					+ "NE → 该订单已完成自提，请重新确认；cancel_status=WAIT_PROCESS → 订单有未处理的取消申请，不能核销；核销服务重查无行 → 此订单不存在！；CAS"
					+ " ziti_status=PENDING 更新 0 行 → 订单状态已变更，无法核销。副作用（事务）：订单 ziti/order/delivery_status=DONE + "
					+ "delivery_time/end_time/update_time=now + left_aftersales_num=行数量和 + 售后关闭时间=now+latest_af"
					+ "tersale_time 天 + 订单行 DONE + 过程日志「会员自提核销成功」；提交后 ERP/trade 同步 dispatch。成功 data=核销后重查订单行 **"
					+ "125 键原样（toServiceOrderData，无 PHP parity）**。",
			operationId = "h5app.writeoff.buyer",
			parameters = {
				@Parameter(name = "order_id", in = ParameterIn.PATH, required = true,
						description = "订单号（前导数字解析；≤0 → 422 订单不存在）", example = "202601010001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=核销后订单行 125 键（ziti/order/delivery_status=DONE；完整键集见 CommunityWriteoffOrderData）。业务失败：data.status_code=422（六种文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityWriteoffSuccessEnvelopeDoc.class,
													CommunityWriteoffBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "核销成功（125 键订单行；本例关键字段截选示意，完整键集见 schema）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"order_id\":202601010001,\"order_status\":\"DONE\",\"ziti_status\":\"DONE\",\"delivery_status\":\"DONE\"}}"),
									@ExampleObject(
											name = "fail-not-owner",
											summary = "非本人订单（嵌入 422）",
											value = "{\"data\":{\"message\":\"只能核销自己跟团的订单\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-done",
											summary = "已完成自提（嵌入 422）",
											value = "{\"data\":{\"message\":\"该订单已完成自提，请重新确认\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-cancel",
											summary = "有未处理取消申请（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单有未处理的取消申请，不能核销\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-cas",
											summary = "并发状态变更（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单状态已变更，无法核销\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器（JWT 缺失/无效）或方法内 company_id/claims/user_id 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常事务回滚后走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/writeoff/{order_id}", name = "自助核销")
	public ResponseEntity<ApiResult<Map<String, Object>>> writeoff(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("order_id") String orderIdRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long memberUserId = CommunityChiefService.parseUserIdLoose(claims.get("user_id"));
		if (memberUserId == 0L) {
			memberUserId = CommunityChiefService.parseUserIdLoose(claims.get("sub"));
		}
		if (memberUserId == 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		long orderId = LeadingNumberParser.parseAsLong(orderIdRaw);
		if (orderId <= 0L) {
			throw new ResourceException("订单不存在");
		}
		Map<String, Object> data =
				communityBuyerWriteoffService.executeBuyerWriteoff(companyId, memberUserId, orderId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long cid;
		if (companyAttr instanceof Number n) {
			cid = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				cid = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (cid <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return cid;
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> requireClaims(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> m)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return (Map<String, Object>) m;
	}

	private static long parseLongLoose(Object raw) {
		if (raw == null) {
			return 0L;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(raw.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
