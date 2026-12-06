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
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.WxappMemberAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontInvoiceDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontInvoiceListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontInvoiceProtocolSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontInvoiceResendBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontInvoiceResendBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontInvoiceResendSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontInvoiceSettingBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontInvoiceUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontInvoiceUpdateBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontInvoiceUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontInvoiceApplyBizFail500EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontInvoiceApplyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontInvoiceApplyBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontInvoiceApplySuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.front.userinvoice.UserInvoiceCreateService;
import cn.shopex.ecshopx.orders.service.front.userinvoice.UserInvoiceProtocolService;
import cn.shopex.ecshopx.orders.service.front.userinvoice.UserInvoiceResendEmailService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceDetailService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceListService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceSettingService;
import cn.shopex.ecshopx.orders.service.invoice.OrderInvoiceUpdateService;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-发票", description = "H5/wxapp 会员发票申请、更新、列表、详情、重发邮箱、开票配置与协议")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@RestController("ordersFrontV1UserInvoice")
@RequestMapping("/api/v1/h5app/wxapp/order/invoice")
public class UserInvoiceController {

	private final UserInvoiceCreateService userInvoiceCreateService;
	private final UserInvoiceResendEmailService userInvoiceResendEmailService;
	private final OrderInvoiceSettingService orderInvoiceSettingService;
	private final OrderInvoiceUpdateService orderInvoiceUpdateService;
	private final OrderInvoiceDetailService orderInvoiceDetailService;
	private final OrderInvoiceListService orderInvoiceListService;
	private final UserInvoiceProtocolService userInvoiceProtocolService;

	public UserInvoiceController(
			UserInvoiceCreateService userInvoiceCreateService,
			UserInvoiceResendEmailService userInvoiceResendEmailService,
			OrderInvoiceSettingService orderInvoiceSettingService,
			OrderInvoiceUpdateService orderInvoiceUpdateService,
			OrderInvoiceDetailService orderInvoiceDetailService,
			OrderInvoiceListService orderInvoiceListService,
			UserInvoiceProtocolService userInvoiceProtocolService) {
		this.userInvoiceCreateService = userInvoiceCreateService;
		this.userInvoiceResendEmailService = userInvoiceResendEmailService;
		this.orderInvoiceSettingService = orderInvoiceSettingService;
		this.orderInvoiceUpdateService = orderInvoiceUpdateService;
		this.orderInvoiceDetailService = orderInvoiceDetailService;
		this.orderInvoiceListService = orderInvoiceListService;
		this.userInvoiceProtocolService = userInvoiceProtocolService;
	}

	@Operation(
			summary = "申请发票",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案；claims company_id/user_id 缺失或非数字 → 嵌入 422 参数错误。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "**两种模式**：order_id 非空白 → 单订单模式（Redis 防重锁 10s；订单须本人，非 Long/查无/非本人 → **嵌入 500** 订单号为{N}的订单不存在；"
							+ "已有 success/pending/fail/inProgress 申请 → 422 您有发票申请正在处理；invoice_item 入参被忽略，取订单全部净额>0 商品行）；"
							+ "无 order_id → 多订单模式（invoice_item 必填 [{order_id,id}]；按租户 invoice_limit=order 每订单一行 / item 合并一行）。"
							+ "校验：invoice_type 仅 enterprise/individual；company_title 必填；enterprise 需 company_tax_number；email/mobile 至少其一；"
							+ "失败文案前缀「开票申请有误：」。租户配置闸门：invoice_status 关闭 / NOTPAY+apply_type=2 / 全部售后 / 售后处理中 / try_times≥5。"
							+ "**副作用（@Transactional）**：INSERT order_invoice/order_invoice_items（含条件运费行）/order_invoice_log；"
							+ "UPDATE 商品行 is_invoice=1、订单 invoice_status=pending、发票金额回写；多订单模式 publish InvoicePushOmsJob（OMS 推送）。"
							+ "data：单订单=36 列申请行对象；多订单=36 列行数组（invoice_status=pending）。",
			operationId = "h5app.wxapp.order.invoice.apply",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "申请发票入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontInvoiceApplyBodyDoc.class),
										examples = {
											@ExampleObject(
													name = "single-order",
													summary = "单订单模式",
													value = "{\"order_id\":\"202612070001\",\"invoice_type\":\"enterprise\","
															+ "\"company_title\":\"示例科技有限公司\",\"company_tax_number\":\"91330100MA27X88888\","
															+ "\"email\":\"user@example.com\"}"),
											@ExampleObject(
													name = "multi-order",
													summary = "多订单模式（invoice_item 选择商品行）",
													value = "{\"invoice_type\":\"individual\",\"company_title\":\"张三\","
															+ "\"mobile\":\"13800000000\","
															+ "\"invoice_item\":[{\"order_id\":\"202612070001\",\"id\":1}]}")
										}),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontInvoiceApplyBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontInvoiceApplyBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：单订单模式 data=36 列申请行对象；多订单模式 data=36 列行数组（invoice_status=pending）。"
								+ "失败同 200：嵌入 422（校验/防重/租户闸门等文案）或**嵌入 500 订单号为{N}的订单不存在**（单订单模式非 Long/查无/非本人）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontInvoiceApplySuccessEnvelopeDoc.class,
									OrdersFrontInvoiceApplySuccessEnvelopeDoc.OrdersFrontInvoiceApplySuccessListEnvelopeDoc.class,
									OrdersFrontInvoiceApplyBizFailEnvelopeDoc.class,
									OrdersFrontInvoiceApplyBizFail500EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-single",
											summary = "单订单模式（36 列行对象，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"invoice_apply_bn\":\"I38000000000000010001\","
															+ "\"user_id\":101,\"company_id\":38,\"order_id\":\"202612070001\",\"invoice_type\":\"enterprise\","
															+ "\"company_title\":\"示例科技有限公司\",\"company_tax_number\":\"91330100MA27X88888\","
															+ "\"email\":\"user@example.com\",\"invoice_status\":\"pending\",\"try_times\":0,\"invoice_amount\":20500,"
															+ "\"invoice_method\":\"online\",\"invoice_source\":\"user\",\"is_oms\":0,\"create_time\":1765123200,"
															+ "\"update_time\":1765123200,\"order_shop_id\":\"1\"}}"),
									@ExampleObject(
											name = "success-multi",
											summary = "多订单模式（36 列行数组，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":2,\"invoice_apply_bn\":\"I38000000000000020002\","
															+ "\"user_id\":101,\"company_id\":38,\"order_id\":\"202612070001\",\"invoice_type\":\"individual\","
															+ "\"company_title\":\"张三\",\"mobile\":\"13800000000\",\"invoice_status\":\"pending\","
															+ "\"try_times\":0,\"invoice_amount\":9900,\"invoice_method\":\"online\",\"invoice_source\":\"user\"}]}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "同单在途申请（嵌入 422）",
											value = "{\"data\":{\"message\":\"您有发票申请正在处理\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "校验失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"开票申请有误：发票抬头不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-order-500",
											summary = "单订单模式订单不存在/非本人（嵌入 500）",
											value = "{\"data\":{\"message\":\"订单号为202612070001的订单不存在\",\"status_code\":500}}")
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；业务性订单不存在走 HTTP 200 嵌入 500（见 200 examples）。",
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
			value = "/apply",
			name = "申请发票",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> createInvoice(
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
		Object payload = userInvoiceCreateService.createInvoice(request, merged, auth);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "更新发票申请",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案；claims company_id/user_id 缺失或非数字 → 嵌入 422 参数错误。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "**两种分支**：invoice_id+invoice_status 均非 null 且 invoice_status=cancel → 取消分支（行状态已 cancel → 422 发票已取消；"
							+ "非 pending/fail → 422 发票当前状态不能取消；跳过常规校验，user_id 不被 claims 覆写）；"
							+ "否则常规更新（invoice_id/invoice_type/company_title 必填，invoice_type 仅 enterprise/individual，"
							+ "失败文案「发票信息更新失败：」+「；」拼接；user_id 被 claims 覆写）。"
							+ "invoice_id 本人限定（id+company_id+user_id），查无 → 422 OrdersBundle/Order.invoice_not_found。"
							+ "订单校验：发票 order_id 首段非 Long/查无 → 422 订单号为{N}的订单不存在；CANCEL（含 NOTPAY 合成取消）→ 422 订单已取消，无法修改发票信息。"
							+ "**部分更新**：36 列除 id/update_time 外 34 列均可选（仅出现且非 null 的键生效，与后台白名单一致）；数字列非数字 → 422 参数类型错误。"
							+ "**副作用**：UPDATE order_invoice（白名单键+update_time，0 行 → 422 未查询到更新数据）；"
							+ "UPDATE normal_orders.invoice_status=生效开票状态（0 行 → 422 订单不存在）；INSERT order_invoice_log（更新发票，operator_type=user，12 键差异日志）。"
							+ "data=更新后重读发票行（36 列）。",
			operationId = "h5app.wxapp.order.invoice.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新发票申请入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema；allOf 基底 34 列见 OrdersInvoiceUpdateBody）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontInvoiceUpdateBodyDoc.class),
										examples = {
											@ExampleObject(
													name = "update",
													summary = "常规更新",
													value = "{\"invoice_id\":1,\"invoice_type\":\"enterprise\",\"company_title\":\"示例科技有限公司\","
															+ "\"company_tax_number\":\"91330100MA27X88888\",\"email\":\"user@example.com\"}"),
											@ExampleObject(
													name = "cancel",
													summary = "取消分支",
													value = "{\"invoice_id\":1,\"invoice_status\":\"cancel\"}")
										}),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontInvoiceUpdateBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontInvoiceUpdateBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data=更新后发票行（36 列，update_time 本次写入；取消分支 invoice_status=cancel）。"
								+ "失败同 200：嵌入 422（参数错误/取消状态/常规校验/订单校验/参数类型错误/更新 0 行/日志失败等 11 条文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontInvoiceUpdateSuccessEnvelopeDoc.class,
									OrdersFrontInvoiceUpdateBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新后发票行（36 列，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"invoice_apply_bn\":\"I38000000000000010001\","
															+ "\"user_id\":101,\"company_id\":38,\"order_id\":\"202612070001\",\"invoice_type\":\"enterprise\","
															+ "\"company_title\":\"示例科技有限公司\",\"company_tax_number\":\"91330100MA27X88888\","
															+ "\"email\":\"user@example.com\",\"invoice_status\":\"pending\",\"try_times\":0,\"invoice_amount\":20500,"
															+ "\"invoice_method\":\"online\",\"invoice_source\":\"user\",\"is_oms\":0,\"update_time\":1765123200}}"),
									@ExampleObject(
											name = "fail-cancel-status",
											summary = "状态不可取消（嵌入 422）",
											value = "{\"data\":{\"message\":\"发票当前状态不能取消\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "常规校验失败（嵌入 422，多条「；」拼接）",
											value = "{\"data\":{\"message\":\"发票信息更新失败：发票类型必填；抬头必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-order-cancel",
											summary = "订单已取消（嵌入 422）",
											value = "{\"data\":{\"message\":\"订单已取消，无法修改发票信息\",\"status_code\":422}}")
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
	@PostMapping(
			value = "/update",
			name = "更新发票申请",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> updateInvoice(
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
		AuthIds ids = readAuthIds(auth);
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object payload = orderInvoiceUpdateService.updateInvoiceForFrontMember(ids.userId(), ids.companyId(), merged);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "发票申请列表",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案；claims company_id/user_id 缺失或非数字 → 嵌入 422 参数错误。"
							+ "查询范围强制 company_id+user_id（仅本人申请），ORDER BY id DESC，MyBatis-Plus 分页；"
							+ "可选过滤仅 regionauth_id（键存在即生效，空串亦参与比较；数字精确/非数字字符串比较）。"
							+ "page 默认 1（<1/非数字回退 1）；page_size 默认 10（<1/非数字回退 10，上限 200）。"
							+ "data 恒 2 键 {list,total_count}：total_count=过滤后全量计数；list 元素恒 41 键"
							+ "（36 列 + invoice_items/regionauth_name/user_mobile/distributor_name/order_holder，user_card_code 会员行覆写；"
							+ "invoice_items 行 19 键；distributor_name：店铺名/0 或空白→自营/其余→-；order_holder 取首个可解析订单行）。"
							+ "空页 {list:[],total_count:0}。行结构与后台订单发票列表共用 OrdersInvoiceListData。"
							+ "副作用：无（只读 SELECT；无异步/第三方）。",
			operationId = "h5app.wxapp.order.invoice.list",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "page",
						required = false,
						description = "页码（可选；默认 1；<1/非数字回退 1）",
						schema = @Schema(type = "integer", defaultValue = "1"),
						example = "1"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "page_size",
						required = false,
						description = "每页条数（可选；默认 10；<1/非数字回退 10；上限 200）",
						schema = @Schema(type = "integer", defaultValue = "10", maximum = "200"),
						example = "10"),
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "regionauth_id",
						required = false,
						description = "区域授权 ID 过滤（可选；**键存在即生效**，空串亦参与比较；数字精确匹配，非数字按字符串比较）",
						schema = @Schema(type = "string"),
						example = "0")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data 恒 {list,total_count}（list 元素 41 键，invoice_items 行 19 键）。"
								+ "失败同 200：嵌入 422 参数错误（claims company_id/user_id 缺失或非数字）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersInvoiceListSuccessEnvelopeDoc.class,
									OrdersFrontInvoiceListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "本人申请列表（41 键行，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":1,\"invoice_apply_bn\":\"I38000000000000010001\","
															+ "\"user_id\":101,\"company_id\":38,\"order_id\":\"202612070001\",\"invoice_type\":\"enterprise\","
															+ "\"company_title\":\"示例科技有限公司\",\"invoice_status\":\"pending\",\"invoice_amount\":20500,"
															+ "\"user_mobile\":\"13800000000\",\"user_card_code\":\"\",\"regionauth_name\":\"\",\"distributor_name\":\"自营\","
															+ "\"order_holder\":\"张三\",\"invoice_items\":[{\"id\":1,\"invoice_id\":1,\"order_id\":\"202612070001\","
															+ "\"item_name\":\"示例商品\",\"item_bn\":\"BN001\",\"num\":2,\"amount\":20500,\"invoice_tax_rate\":\"13%\"}]}],"
															+ "\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "空页",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-params",
											summary = "claims 异常（嵌入 422）",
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
	@GetMapping(value = "/list", name = "发票申请列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getUserInvoiceList(
			@Parameter(hidden = true) HttpServletRequest request) {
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
		AuthIds ids = readAuthIds(auth);
		Map<String, Object> payload =
				orderInvoiceListService.getUserInvoiceList(ids.companyId(), ids.userId(), request);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "发票申请详情",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案；claims company_id/user_id 缺失或非数字 → 嵌入 422 参数错误。"
							+ "入参仅 path id：trim 非空白 + Long.parseLong，空白/非数字/发票查无（id+company_id）→ 嵌入 422 OrdersBundle/Order.invoice_not_found（i18n 键文案）。"
							+ "**不校验发票 user_id 归属**（按 id+company_id 查询，代码现状）。无 query/body。"
							+ "编排（与后台订单发票详情共用 OrderInvoiceDetailService.getInvoiceDetail）：发票行 36 列视图 → 会员 mobile/card_code 覆写 → "
							+ "发票商品行（invoice_id+company_id，id 升序）→ order_id 空白/非数字/订单 bundle 失败/orderInfo 缺失 → 422 OrdersBundle/Order.order_not_found → "
							+ "行富化 item_id/main_img/item_spec_desc（运费行 shippingFeeLine/shippingFeeLine888 主图换运费图）→ "
							+ "refundDetail（order_id 空白/\"0\" → []；否则 itemRefundFee/itemsAftersales 按 item_id 聚合，各自空 → []）→ "
							+ "invoice_status=pending 时重算行 amount/num 并覆写顶层 invoice_amount/refund_fee；非 pending 行/顶层退款恒 0 → "
							+ "invoices 蓝票/红票各至多 1 条 4 键。"
							+ "data 恒 41 键（36 列 + user_mobile/refundDetail/refund_fee/invoices/invoice_items；invoice_items 行恒 22 键）。"
							+ "副作用：无（只读 SELECT；无异步/第三方）。",
			operationId = "h5app.wxapp.order.invoice.info.get",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH,
						name = "id",
						required = true,
						description = "发票申请自增 ID（**必填**；trim 空白/非 Long/查无 → 嵌入 422 OrdersBundle/Order.invoice_not_found）",
						schema = @Schema(type = "string"),
						example = "1")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data 恒 41 键发票详情（invoice_items 行 22 键）。"
								+ "失败同 200：嵌入 422（参数错误 / OrdersBundle/Order.invoice_not_found / OrdersBundle/Order.order_not_found）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersInvoiceDetailSuccessEnvelopeDoc.class,
									OrdersFrontInvoiceDetailBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "发票详情（41 键，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"invoice_apply_bn\":\"I38000000000000010001\","
															+ "\"user_id\":101,\"company_id\":38,\"order_id\":\"202612070001\",\"invoice_type\":\"enterprise\","
															+ "\"company_title\":\"示例科技有限公司\",\"invoice_status\":\"pending\",\"try_times\":0,\"invoice_amount\":20500,"
															+ "\"user_mobile\":\"13800000000\",\"user_card_code\":\"\",\"refund_fee\":0,\"refundDetail\":[],"
															+ "\"invoices\":[],\"invoice_items\":[{\"id\":1,\"invoice_id\":1,\"order_id\":\"202612070001\",\"oid\":\"1\","
															+ "\"item_name\":\"示例商品\",\"item_bn\":\"BN001\",\"num\":2,\"amount\":20500,\"invoice_tax_rate\":\"13%\","
															+ "\"item_id\":11,\"main_img\":\"https://example.com/item.jpg\",\"item_spec_desc\":\"红色\",\"refund_fee\":0,\"refund_num\":0}]}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "发票查无（嵌入 422，i18n 键）",
											value = "{\"data\":{\"message\":\"OrdersBundle/Order.invoice_not_found\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-order",
											summary = "关联订单缺失（嵌入 422，i18n 键）",
											value = "{\"data\":{\"message\":\"OrdersBundle/Order.order_not_found\",\"status_code\":422}}")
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
	@GetMapping(value = "/info/{id}", name = "发票申请详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getUserInvoiceDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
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
		AuthIds ids = readAuthIds(auth);
		Map<String, Object> payload = orderInvoiceDetailService.getUserInvoiceDetail(ids.companyId(), id);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "重发邮箱",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案；claims company_id/user_id 缺失或非数字 → 嵌入 422 参数错误。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "confirm_email 键必填（缺失 → 422 请输入电子邮箱；空白/邮箱格式非法 → 422 邮箱格式不正确）；"
							+ "id 必填（发票申请 ID，**本人限定** id+user_id+company_id；非 Long/查无 → 422 重发发票失败；"
							+ "invoice_file_url 空白/\"0\"（未开票）→ 422 重发发票失败）。文案走 i18n（缺省简体中文）。"
							+ "**副作用**：confirm_email≠行 email 时（事务）UPDATE order_invoice.email/update_time + INSERT order_invoice_log"
							+ "（更新发票邮箱，operator_type=admin/operator_id=1）；SendInvoiceEmailJob dispatch（发布失败仅记日志，仍返回成功）。"
							+ "data 恒 {message:\"发票已重新发送到您的邮箱\"}（i18n）。",
			operationId = "h5app.wxapp.order.invoice.resend",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "重发发票邮箱入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontInvoiceResendBodyDoc.class),
										examples =
												@ExampleObject(
														name = "body",
														value = "{\"id\":1,\"confirm_email\":\"user@example.com\"}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontInvoiceResendBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontInvoiceResendBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data 恒 {message}（发票已重新发送到您的邮箱）。"
								+ "失败同 200：嵌入 422（参数错误/请输入电子邮箱/邮箱格式不正确/重发发票失败/记录发票日志失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontInvoiceResendSuccessEnvelopeDoc.class,
									OrdersFrontInvoiceResendBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"message\":\"发票已重新发送到您的邮箱\"}}"),
									@ExampleObject(
											name = "fail-email",
											summary = "邮箱格式非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"邮箱格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-resend",
											summary = "发票查无/未开票（嵌入 422）",
											value = "{\"data\":{\"message\":\"重发发票失败\",\"status_code\":422}}")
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
	@PostMapping(
			value = "/resend",
			name = "重发邮箱",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> resendInvoiceEmail(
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
		AuthIds ids = readAuthIds(auth);
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Map<String, Object> serviceResult =
				userInvoiceResendEmailService.resendInvoiceEmail(ids.userId(), ids.companyId(), merged);
		return ResponseEntity.ok(ApiResult.ok(serviceResult));
	}

	private static Long parseLongOrNull(Object v) {
		if (v == null) {
			return null;
		}
		try {
			if (v instanceof Number n) {
				return n.longValue();
			}
			String s = String.valueOf(v).trim();
			if (s.isEmpty()) {
				return null;
			}
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private record AuthIds(long userId, long companyId) {}

	private static AuthIds readAuthIds(Map<String, Object> auth) {
		Long companyId = parseLongOrNull(auth.get("company_id"));
		Long userId = parseLongOrNull(auth.get("user_id"));
		if (companyId == null || userId == null) {
			throw new ResourceException("参数错误");
		}
		return new AuthIds(userId, companyId);
	}

	@Operation(
			summary = "开票配置",
			description =
					"鉴权面 front：方法级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案；claims company_id 缺失或非数字 → 嵌入 422 参数错误。无 query/body/path 业务入参。"
							+ "读取 Redis InvoiceSetting:{company_id}（companys 共读）：**data 两形态**——"
							+ "非空 JSON 对象 → 配置 Map 原样透传（写侧 11 键白名单：invoice_status/invoice_limit/invoice_method/freight_invoice/"
							+ "freight_name/apply_type/invoice_open_term/special_invoice/apply_node/invoice_seller_type/freight_tax_rate，"
							+ "与后台开票配置查询共用 CompanysInvoiceSettingGetData）；"
							+ "未设置/空白/非对象/空对象/读取或解析异常 → **[] 空数组**。"
							+ "副作用：无（只读 Redis；无 DB/异步/第三方）。",
			operationId = "h5app.wxapp.order.invoice.setting")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。data 两形态：配置对象（11 键上限）或 [] 空数组（未设置/异常兜底）。"
								+ "失败同 200：嵌入 422 参数错误（claims company_id 缺失或非数字）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersInvoiceSettingGetSuccessEnvelopeDoc.class,
									OrdersFrontInvoiceSettingBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "开票配置对象（11 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"invoice_status\":\"1\",\"invoice_limit\":\"order\","
													+ "\"invoice_method\":\"online\",\"freight_invoice\":\"2\",\"freight_name\":\"运费\",\"apply_type\":\"1\","
													+ "\"invoice_open_term\":30,\"special_invoice\":\"1\",\"apply_node\":\"1\",\"invoice_seller_type\":\"1\","
													+ "\"freight_tax_rate\":13}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未设置/异常兜底（[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-params",
											summary = "claims 异常（嵌入 422）",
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
	@GetMapping(value = "/setting", name = "开票配置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getInvoiceSetting(
			@Parameter(hidden = true) HttpServletRequest request) {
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
		Long companyId = parseLongOrNull(auth.get("company_id"));
		if (companyId == null) {
			throw new ResourceException("参数错误");
		}
		Object payload = orderInvoiceSettingService.getInvoiceSetting(companyId);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "发票协议",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT；"
							+ "company_id 解析：claims → H5_COMPANY_ID 属性（FrontNoAuth 匿名链：query appid → header authorizer-appid → "
							+ "固定租户配置 → query company_id → Origin 域名），全缺/≤0 → 真实 401 Dingo 401001 固定文案（「未授权」不透出）；"
							+ "匿名 appid 查无公司 → 拦截器直写 401001；禁用 JWT → 401002（HTTP 仍 401）。**无 body**。"
							+ "读取 Redis invoice_protocol_{company_id} 整包 JSON：**三种 data 形态**——"
							+ "根对象 → 协议字段 Map（固定键 special_invoice_confirm_open/title/content + 设置端透传键，单键 data 包装解包）；"
							+ "根数组 → 原样 List（空数组 → []）；未缓存/空串/解析失败/根 null 或标量 → 兜底 {protocol:[]}。"
							+ "副作用：无（只读 Redis；无 DB/异步/第三方）。",
			operationId = "h5app.wxapp.order.invoice.protocol",
			parameters = {
				@Parameter(
						in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						name = "appid",
						required = false,
						description = "匿名公司 appid（可选；优先于 header authorizer-appid；wx 前缀查微信授权表，其余查支付宝小程序；查无 → 真实 401）",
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
						description = "匿名公司 ID（可选；仅 appid 缺失且无固定租户配置时回退读取；正整数；再回退 Origin 域名）",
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
						"HTTP 200。data 三形态：协议字段对象（special_invoice_confirm_open/title/content）/ 存储根数组原样 List / 兜底 {protocol:[]}。无业务失败信封。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontInvoiceProtocolSuccessEnvelopeDoc.class,
									OrdersFrontInvoiceProtocolSuccessEnvelopeDoc.OrdersFrontInvoiceProtocolSuccessArrayEnvelopeDoc.class,
									OrdersFrontInvoiceProtocolSuccessEnvelopeDoc.OrdersFrontInvoiceProtocolFallbackEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-object",
											summary = "协议字段对象",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"special_invoice_confirm_open\":1,"
													+ "\"title\":\"发票协议\",\"content\":\"<p>示例协议内容</p>\"}}"),
									@ExampleObject(
											name = "success-array",
											summary = "存储根为数组（原样透传）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "success-fallback",
											summary = "未缓存/解析失败（兜底 protocol:[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"protocol\":[]}}")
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
	@GetMapping(value = "/protocol", name = "发票协议", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getInvoiceProtocol(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> auth = resolveFrontNoAuthClaims(request);
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			companyId = longVal(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("未授权");
		}
		Object payload = userInvoiceProtocolService.getInvoiceProtocol(companyId);
		if (payload instanceof Map<?, ?>) {
			return ResponseEntity.ok(ApiResult.ok(payload));
		}
		if (payload instanceof List<?>) {
			return ResponseEntity.ok(ApiResult.ok(payload));
		}
		return ResponseEntity.ok(ApiResult.ok(Map.of("protocol", List.of())));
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
}
