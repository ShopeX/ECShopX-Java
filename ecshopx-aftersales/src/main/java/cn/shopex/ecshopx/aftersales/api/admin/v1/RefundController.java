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

package cn.shopex.ecshopx.aftersales.api.admin.v1;

import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesListAuthFailEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesListForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesListServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.RefundAbnormalSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.RefundDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.RefundLogExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.RefundOfflineBankSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.RefundOfflineSaveBodyDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.RefundListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.dto.RefundAdminListQuery;
import cn.shopex.ecshopx.aftersales.dto.RefundLogExportQuery;
import cn.shopex.ecshopx.aftersales.domain.AftersalesRefund;
import cn.shopex.ecshopx.aftersales.service.AftersalesOfflineRefundSaveService;
import cn.shopex.ecshopx.aftersales.service.AftersalesRefundListService;
import cn.shopex.ecshopx.aftersales.service.AftersalesRefundService;
import cn.shopex.ecshopx.aftersales.service.AftersalesRefundLogExportService;
import cn.shopex.ecshopx.aftersales.service.AftersalesRefundOfflineBankService;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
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
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Tag(name = "Aftersales 退款单（管理端）", description = "退款单列表/详情/导出、线下退款与银行信息、支付完结异常退款")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("refundAdminV1")
@RequestMapping("/api/v1")
public class RefundController {

	private final AftersalesOfflineRefundSaveService aftersalesOfflineRefundSaveService;
	private final AftersalesRefundListService aftersalesRefundListService;
	private final AftersalesRefundLogExportService aftersalesRefundLogExportService;
	private final AftersalesRefundOfflineBankService aftersalesRefundOfflineBankService;
	private final AftersalesRefundService aftersalesRefundService;

	public RefundController(
			AftersalesOfflineRefundSaveService aftersalesOfflineRefundSaveService,
			AftersalesRefundListService aftersalesRefundListService,
			AftersalesRefundLogExportService aftersalesRefundLogExportService,
			AftersalesRefundOfflineBankService aftersalesRefundOfflineBankService,
			AftersalesRefundService aftersalesRefundService) {
		this.aftersalesOfflineRefundSaveService = aftersalesOfflineRefundSaveService;
		this.aftersalesRefundListService = aftersalesRefundListService;
		this.aftersalesRefundLogExportService = aftersalesRefundLogExportService;
		this.aftersalesRefundOfflineBankService = aftersalesRefundOfflineBankService;
		this.aftersalesRefundService = aftersalesRefundService;
	}

	@Operation(
			summary = "获取退款单列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器；服务层仅认 Operator JWT 请求属性（POS-only 会话按「未登录」包装为 401）。"
							+ "只读查询，无写库/异步/第三方副作用。按 JWT company_id 过滤；merchant JWT 限本商户 merchant_id，"
							+ "supplier JWT 限 supplier_id=operator_id。"
							+ " 分页容错：page 缺省/非法/＜1 按 1；pageSize 缺省/非法/≤0 按 20（无上限校验，不报分页错误）。"
							+ " 过滤：refund_bn/aftersales_bn/order_id/shop_id/user_id 精确（非数字忽略）；"
							+ "refund_status/refund_channel 精确；refund_type 以「键出现」生效（空串也参与精确匹配）；"
							+ "time_start_begin 有效（非空非\"0\"）时启用 create_time 区间，上界独立判效；"
							+ "时间支持 Unix 秒/@秒、yyyy-MM-dd[ HH:mm[:ss]]、yyyy/MM/dd 变体、ISO 时间、"
							+ "now/today/yesterday/tomorrow/midnight 及 ±N days/hours 等相对表达式（系统时区，解析失败按 0）；"
							+ "mobile 明文查会员 id 收敛（查无恒 {total_count:0,list:[]}，命中则覆盖 user_id 过滤）。"
							+ " 店铺：Activated 请求属性 > distributor_id（\"0\" 忽略）；JWT distributor_ids 非空时收束"
							+ "（越权标量/空交集回退 JWT 集合，ECX-10886）。排序 create_time DESC, refund_bn DESC。"
							+ " 行结构：33 键（refund_bn 字符串化，金额分/时间 Unix 秒原样）+ distributor_info"
							+ "（自营或查无 {name:平台自营}，否则原始 73 键）。"
							+ " 失败：JWT 缺失 401（code 401001）；company_id 缺失 HTTP 200 + data.status_code=422「企业id必填」。",
			operationId = "refund.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list}；"
								+ "company_id 缺失也走 HTTP 200：Dingo 信封 data.message + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													RefundListSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（1 条平台自营退款成功单）",
											value =
																											"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"refund_bn\":\"2"
																+ "02311270000001\",\"aftersales_bn\":202311270000001,\"order_id\":1001,\"company_id\":1,\"us"
																+ "er_id\":5,\"shop_id\":0,\"distributor_id\":0,\"refund_type\":\"0\",\"refund_channel\":\"or"
																+ "iginal\",\"refund_status\":\"SUCCESS\",\"refund_fee\":100,\"refunded_fee\":100,\"refund_po"
																+ "int\":0,\"refunded_point\":0,\"return_point\":0,\"return_freight\":0,\"pay_type\":\"offlin"
																+ "e_pay\",\"currency\":\"CNY\",\"refunds_memo\":null,\"refund_success_time\":1700000000,\"re"
																+ "fund_id\":null,\"create_time\":1700000000,\"update_time\":1700000000,\"cur_pay_fee\":null,"
																+ "\"cur_fee_symbol\":null,\"cur_fee_rate\":null,\"cur_fee_type\":null,\"hf_order_id\":null,"
																+ "\"merchant_id\":0,\"freight\":0,\"freight_type\":\"cash\",\"supplier_id\":0,\"trade_id\":"
																+ "\"tx1\",\"distributor_info\":{\"name\":\"平台自营\"}}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配 / mobile 查无会员",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 缺 company_id（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"企业id必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "服务层 Operator JWT 属性缺失（含 POS-only 会话）经 unauthorized=true 包装为"
								+ "「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "服务层未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【refund.list】」；NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【refund.list】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "refund.list")
	@GetMapping(value = "/refund", name = "获取退款单列表")
	public ApiResult<Map<String, Object>> getRefundList(
			@Parameter(description = "页码（容错：缺省/非法/＜1 按 1，不报错）", example = "1")
					@RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(description = "每页条数（容错：缺省/非法/≤0 按 20；无上限校验）", example = "20")
					@RequestParam(value = "pageSize", required = false) String pageSizeRaw,
			@Parameter(
							description = "会员手机号（明文查会员 id 收敛；查无恒返回空列表；命中则覆盖 user_id 过滤）",
							example = "13800138000")
					@RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(description = "退款单号（精确；非数字忽略）", example = "202311270000001")
					@RequestParam(value = "refund_bn", required = false) String refundBn,
			@Parameter(description = "售后单号（精确；非数字忽略）", example = "202311270000001")
					@RequestParam(value = "aftersales_bn", required = false) String aftersalesBn,
			@Parameter(description = "订单 id（精确；非数字忽略）", example = "1001")
					@RequestParam(value = "order_id", required = false) String orderId,
			@Parameter(description = "门店 id（精确；非数字忽略）", example = "0")
					@RequestParam(value = "shop_id", required = false) String shopId,
			@Parameter(
							description = "退款类型（以「键出现」生效：0 售后退款 / 1 无售后单直接退款；空串也参与精确匹配）",
							example = "0")
					@RequestParam(value = "refund_type", required = false) String refundType,
			@Parameter(description = "退款渠道精确过滤：original 原路退回 / offline 线下", example = "original")
					@RequestParam(value = "refund_channel", required = false) String refundChannel,
			@Parameter(
							description = "退款状态精确过滤：READY 待审核 / AUDIT_SUCCESS 审核成功待退款 / SUCCESS 退款成功 / REFUSE 退款驳回",
							example = "SUCCESS")
					@RequestParam(value = "refund_status", required = false) String refundStatus,
			@Parameter(
							description =
									"创建时间下界（有效值非空非\"0\"才启用；支持 Unix 秒/@秒、yyyy-MM-dd[ HH:mm[:ss]]、"
											+ "yyyy/MM/dd 变体、ISO、now/today/yesterday 等关键词与 ±N days 相对表达式；解析失败按 0）",
							example = "1700000000")
					@RequestParam(value = "time_start_begin", required = false) String timeStartBegin,
			@Parameter(description = "创建时间上界（独立判效，格式同下界；与下界构成闭区间）", example = "1700086400")
					@RequestParam(value = "time_start_end", required = false) String timeStartEnd,
			@Parameter(description = "会员 id（精确；非数字忽略；mobile 命中时被覆盖）", example = "5")
					@RequestParam(value = "user_id", required = false) String userId,
			@Parameter(
							description = "店铺 id（\"0\"/空白忽略；优先级低于 Activated 请求属性；JWT 门店集合非空时收束，越权回退 JWT 集合）",
							example = "1")
					@RequestParam(value = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) HttpServletRequest request) {
		RefundAdminListQuery query = new RefundAdminListQuery();
		query.setRefundTypeParameterPresent(request.getParameterMap().containsKey("refund_type"));
		query.setPageRaw(pageRaw);
		query.setPageSizeRaw(pageSizeRaw);
		query.setMobile(mobile);
		query.setRefundBn(refundBn);
		query.setAftersalesBn(aftersalesBn);
		query.setOrderId(orderId);
		query.setShopId(shopId);
		query.setRefundType(refundType);
		query.setRefundChannel(refundChannel);
		query.setRefundStatus(refundStatus);
		query.setTimeStartBegin(timeStartBegin);
		query.setTimeStartEnd(timeStartEnd);
		query.setUserId(userId);
		query.setDistributorIdRaw(distributorIdRaw);
		return ApiResult.ok(aftersalesRefundListService.getRefundList(query, request));
	}

	@Operation(
			summary = "获取退款单详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器；服务层仅认 Operator JWT 请求属性（POS-only 会话按「未登录」包装为 401）。"
							+ "只读查询，无写库/异步/第三方副作用。"
							+ " 校验：路径 refund_bn 空/空白/\"0\" 报「没有填写售后单号」（沿用售后文案）；"
							+ "按 JWT company_id + 单号查退款单，查无返回 data=[]（HTTP 200 成功空数组，非报错）。"
							+ " 店铺守卫（ECX-10922）：JWT distributor_ids 非空且不含本单店铺时报「无权操作该售后单」"
							+ "（HTTP 200 + data.status_code=422）。"
							+ " data 命中时为 33 键（refund_bn 字符串化，金额分/时间 Unix 秒原样，无列表的 distributor_info）；"
							+ "refund_channel=offline 时追加 offline_refund（线下退款银行信息 13 键对象，线下记录查无为 []）。"
							+ " 失败：JWT 缺失 401（code 401001）；company_id 缺失/单号未填 HTTP 200 + data.status_code=422。",
			operationId = "refund.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=详情对象或空数组 []；"
								+ "参数/业务失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													RefundDetailSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-offline",
											summary = "线下退款单详情（含 offline_refund 银行信息）",
											value =
																											"{\"code\":200,\"msg\":\"success\",\"data\":{\"refund_bn\":\"202311270000001\",\"aftersales"
																+ "_bn\":202311270000001,\"order_id\":1001,\"company_id\":1,\"user_id\":5,\"shop_id\":0,\"dis"
																+ "tributor_id\":0,\"refund_type\":\"0\",\"refund_channel\":\"offline\",\"refund_status\":\"S"
																+ "UCCESS\",\"refund_fee\":100,\"refunded_fee\":100,\"refund_point\":0,\"refunded_point\":0,"
																+ "\"return_point\":0,\"return_freight\":0,\"pay_type\":\"offline_pay\",\"currency\":\"CNY\","
																+ "\"refunds_memo\":null,\"refund_success_time\":1700000000,\"refund_id\":null,\"create_time"
																+ "\":1700000000,\"update_time\":1700000000,\"cur_pay_fee\":null,\"cur_fee_symbol\":null,\"cu"
																+ "r_fee_rate\":null,\"cur_fee_type\":null,\"hf_order_id\":null,\"merchant_id\":0,\"freight\""
																+ ":0,\"freight_type\":\"cash\",\"supplier_id\":0,\"trade_id\":\"tx1\",\"offline_refund\":{\""
																+ "id\":1,\"refund_bn\":\"202311270000001\",\"order_id\":1001,\"company_id\":1,\"refund_fee\""
																+ ":100,\"bank_account_name\":\"张三\",\"bank_account_no\":\"6222000000000000\",\"bank_name\":"
																+ "\"中国工商银行\",\"refund_account_name\":\"\",\"refund_account_bank\":\"\",\"refund_account_no\""
																+ ":\"\",\"create_time\":1700000000,\"update_time\":null}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无退款单（data 为空数组，非报错）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-bn",
											summary = "单号空/0（沿用售后文案，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"没有填写售后单号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "JWT 门店范围不含本单店铺（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"无权操作该售后单\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 缺 company_id",
											value = "{\"data\":{\"message\":\"企业id必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "服务层 Operator JWT 属性缺失（含 POS-only 会话）经 unauthorized=true 包装为"
								+ "「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "服务层未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【refund.info】」；NON_NULL，data 省略）。"
								+ "店铺守卫拒绝不走本形态（HTTP 200 + data.status_code=422，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【refund.info】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "refund.info")
	@GetMapping(value = "/refund/detail/{refund_bn}", name = "获取退款单详情")
	public ApiResult<Object> getRefundsDetail(
			@Parameter(
							description = "退款单号（路径参数；空/空白/\"0\" 报「没有填写售后单号」；查无返回 data=[]）",
							required = true,
							example = "202311270000001")
					@PathVariable("refund_bn") String refundBn,
			@Parameter(hidden = true) HttpServletRequest request) {
		return ApiResult.ok(aftersalesRefundListService.getRefundsDetail(refundBn, request));
	}

	@Operation(
			summary = "导出退款单列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器；服务层仅认 Operator JWT 请求属性（POS-only 会话按「未登录」包装为 401）。"
							+ "按 JWT company_id 过滤；merchant JWT 限本商户、supplier JWT 限 supplier_id=operator_id。"
							+ " 过滤：refund_bn/order_id 精确（非数字忽略）；refund_status/refund_channel 精确；"
							+ "refund_type 以「键出现」生效（空串也参与精确匹配）；"
							+ "time_start_begin 与 time_start_end 须同时有效（非空非\"0\"）才启用 create_time 闭区间"
							+ "（与列表的独立判效不同；支持 Unix 秒/@秒、日期时间格式、ISO、now/today 等关键词与相对表达式）；"
							+ "mobile 有效时明文查会员 id 写入 user_id 过滤（查无按 0，导出报无数据）。"
							+ " 店铺：Activated 请求属性 > distributor_id（\"0\" 忽略）；JWT 门店集合非空时收束"
							+ "（越权/空交集回退 JWT 集合，ECX-10879）。无分页参数（导出全量匹配，上限 15000）。"
							+ " 匹配数 0 报「导出有误,暂无数据导出」、超 15000 报「导出有误，最高导出15000条数据」（均 HTTP 200 + 422）。"
							+ " 副作用：投递异步导出文件任务（dispatch EXPORT_FILE_JOB，类型 refund_record_count；"
							+ "非 local 环境 Redis slow 队列异步，local profile 同步执行）；文件不在本响应返回。"
							+ " 成功 data 固定 {status:true}。company_id 缺失「企业id必填」422。",
			operationId = "refund.logexport")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													RefundLogExportSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务受理成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "无匹配数据（含 mobile 查无会员，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "超过导出上限",
											value = "{\"data\":{\"message\":\"导出有误，最高导出15000条数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 缺 company_id",
											value = "{\"data\":{\"message\":\"企业id必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "服务层 Operator JWT 属性缺失（含 POS-only 会话）经 unauthorized=true 包装为"
								+ "「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "服务层未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【refund.logexport】」；NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【refund.logexport】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "refund.logexport")
	@GetMapping(value = "/refund/logExport", name = "导出退款单列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> logExport(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "会员手机号（有效值非空非\"0\"；明文查会员 id 写入 user_id 过滤，查无按 0 导出报无数据）",
							example = "13800138000")
					@RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(description = "退款单号（精确；非数字忽略）", example = "202311270000001")
					@RequestParam(value = "refund_bn", required = false) String refundBn,
			@Parameter(description = "订单 id（精确；非数字忽略）", example = "1001")
					@RequestParam(value = "order_id", required = false) String orderId,
			@Parameter(
							description = "退款类型（以「键出现」生效：0 售后申请退款 / 1 取消订单退款 / 2 拒收订单退款；空串也参与精确匹配）",
							example = "0")
					@RequestParam(value = "refund_type", required = false) String refundType,
			@Parameter(description = "退款渠道精确过滤：original 原路退回 / offline 线下", example = "original")
					@RequestParam(value = "refund_channel", required = false) String refundChannel,
			@Parameter(
							description = "退款状态精确过滤：READY / AUDIT_SUCCESS / SUCCESS / REFUSE / CANCEL / REFUNDCLOSE / PROCESSING / CHANGE / PAY_AFTER_CANCEL / DUP_PAY",
							example = "SUCCESS")
					@RequestParam(value = "refund_status", required = false) String refundStatus,
			@Parameter(
							description = "创建时间下界（须与 time_start_end 同时有效才启用；格式同退款单列表：Unix 秒/@秒/日期时间/ISO/关键词/相对表达式）",
							example = "1700000000")
					@RequestParam(value = "time_start_begin", required = false) String timeStartBegin,
			@Parameter(description = "创建时间上界（须与下界同时有效，构成闭区间）", example = "1700086400")
					@RequestParam(value = "time_start_end", required = false) String timeStartEnd,
			@Parameter(
							description = "店铺 id（\"0\"/空白忽略；优先级低于 Activated 请求属性；JWT 门店集合非空时收束，越权回退 JWT 集合）",
							example = "1")
					@RequestParam(value = "distributor_id", required = false) String distributorIdRaw) {
		RefundLogExportQuery q = new RefundLogExportQuery();
		q.setRefundTypeParameterPresent(request.getParameterMap().containsKey("refund_type"));
		q.setMobile(mobile);
		q.setRefundBn(refundBn);
		q.setOrderId(orderId);
		q.setRefundType(refundType);
		q.setRefundChannel(refundChannel);
		q.setRefundStatus(refundStatus);
		q.setTimeStartBegin(timeStartBegin);
		q.setTimeStartEnd(timeStartEnd);
		q.setDistributorIdRaw(distributorIdRaw);
		aftersalesRefundLogExportService.logExport(request, q);
		return ApiResult.ok(Map.of("status", true));
	}

	@Operation(
			summary = "获取线下退款银行信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器；服务层仅认 Operator JWT 请求属性（POS-only 会话按「未登录」包装为 401）。"
							+ "只读查询，无写库/异步/第三方副作用。"
							+ " 校验：order_id 缺失/空白报「订单编号必填」；非整数不报错、直接返回 data=[]。"
							+ " 按 JWT company_id + order_id 查 check_status=1（已审核）的线下转账支付记录（LIMIT 1），"
							+ "查无返回 data=[]（HTTP 200 成功空数组）。"
							+ " data 命中时为 OfflinePayment 实体 SNAKE_CASE 全字段 24 键（收付款账户/银行/流水/审核信息，"
							+ "voucher_pic 为解析后的凭证图数组，空/非法 []），供线下退款打款参考。"
							+ " 失败：JWT 缺失 401（code 401001）；company_id 缺失/订单号未填 HTTP 200 + data.status_code=422。",
			operationId = "refund.offline.bank")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=24 键对象或空数组 []；"
								+ "参数失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													RefundOfflineBankSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已审核线下支付记录（收付款银行信息）",
											value =
																											"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"order_id\":1001,\"company_id\":1,\""
																+ "user_id\":5,\"shop_id\":0,\"distributor_id\":0,\"total_fee\":100,\"pay_fee\":100,\"check_s"
																+ "tatus\":1,\"bank_account_id\":1,\"bank_account_name\":\"示例商户\",\"bank_account_no\":\"62220"
																+ "00000000000\",\"bank_name\":\"中国工商银行\",\"china_ums_no\":null,\"pay_account_name\":\"张三\","
																+ "\"pay_account_bank\":\"中国建设银行\",\"pay_account_no\":\"6217000000000000\",\"pay_sn\":null,\""
																+ "voucher_pic\":[],\"transfer_remark\":null,\"operator_name\":null,\"remark\":null,\"create_"
																+ "time\":1700000000,\"update_time\":null}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无已审核记录 / 订单号非数字（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-order-id",
											summary = "订单号缺失/空白（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"订单编号必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 缺 company_id",
											value = "{\"data\":{\"message\":\"企业id必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "服务层 Operator JWT 属性缺失（含 POS-only 会话）经 unauthorized=true 包装为"
								+ "「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "服务层未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【refund.offline】」；NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【refund.offline】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "refund.offline")
	@GetMapping(value = "/refund/offline/bank", name = "获取线下退款银行信息")
	public ApiResult<Object> getOfflineBank(
			@Parameter(
							description = "订单 id（必填非空白，否则「订单编号必填」；非整数不报错、返回 data=[]）",
							required = true,
							example = "1001")
					@RequestParam(value = "order_id", required = false) String orderIdRaw,
			@Parameter(hidden = true) HttpServletRequest request) {
		return ApiResult.ok(aftersalesRefundOfflineBankService.getOfflineBank(orderIdRaw, request));
	}

	@Operation(
			summary = "支付完结异常退款",
			description =
					"鉴权面 admin：AdminAuth 拦截器；控制器仅认 Operator JWT 请求属性（POS-only 会话按「未登录」包装为 401）。"
							+ "对支付完结（TradeFinish）产生的逾期支付（PAY_AFTER_CANCEL）/重复支付（DUP_PAY）待人工审批退款单"
							+ "执行实退打款。"
							+ " 校验：路径 refund_bn 空白报「退款单号不能为空」、非整数/≤0 报「退款单号无效」；"
							+ "company_id 缺失/≤0 报「企业id必填」；查无报「退款单不存在」。"
							+ " 状态机：已 SUCCESS 幂等返回原行；PROCESSING 报「该退款单处理中」；"
							+ "非 PAY_AFTER_CANCEL/DUP_PAY 报「退款单状态不支持异常实退」；CAS 抢占失败重读"
							+ "（SUCCESS 幂等 / PROCESSING 处理中 / 其他「退款单状态已变化，请重试」）。"
							+ " 副作用：CAS 置 PROCESSING → 调支付渠道实退（第三方同步调用）→ 渠道 SUCCESS/PROCESSING 时"
							+ "写 refund_id、refund_status=SUCCESS、refunded_fee/refunded_point=应退值、refund_success_time；"
							+ "渠道失败/异常回滚原状态并抛渠道 error_desc/error_msg（缺省「退款失败」）；全程结构化日志。无订单收尾。"
							+ " 成功 data 为退款单实体（Jackson camelCase 33 字段原样，见 RefundAbnormalEntity）。"
							+ " 失败：参数/业务 HTTP 200 + data.status_code=422。",
			operationId = "refund.abnormal")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=退款单实体；"
								+ "参数/业务失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													RefundAbnormalSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "异常实退成功（渠道打款完成）",
											value =
																											"{\"code\":200,\"msg\":\"success\",\"data\":{\"refundBn\":202311270000001,\"aftersalesBn\":"
																+ "null,\"orderId\":1001,\"tradeId\":\"tx1\",\"companyId\":1,\"supplierId\":0,\"userId\":5,\""
																+ "shopId\":0,\"distributorId\":0,\"refundType\":\"1\",\"refundChannel\":\"original\",\"refun"
																+ "dStatus\":\"SUCCESS\",\"refundFee\":100,\"refundedFee\":100,\"refundPoint\":0,\"refundedPo"
																+ "int\":0,\"returnPoint\":0,\"returnFreight\":0,\"payType\":\"\",\"currency\":\"CNY\",\"refu"
																+ "ndsMemo\":null,\"refundSuccessTime\":1700000000,\"refundId\":\"\",\"createTime\":170000000"
																+ "0,\"updateTime\":1700000000,\"curFeeType\":\"CNY\",\"curFeeRate\":1.0,\"curFeeSymbol\":\"￥"
																+ "\",\"curPayFee\":\"100\",\"hfOrderId\":null,\"merchantId\":0,\"freight\":0,\"freightType\""
																+ ":\"cash\"}}"),
									@ExampleObject(
											name = "fail-bn-invalid",
											summary = "退款单号非整数/≤0（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"退款单号无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无退款单",
											value = "{\"data\":{\"message\":\"退款单不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-processing",
											summary = "并发处理中",
											value = "{\"data\":{\"message\":\"该退款单处理中\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "状态不支持异常实退",
											value = "{\"data\":{\"message\":\"退款单状态不支持异常实退\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-cas",
											summary = "CAS 抢占失败且状态已变",
											value = "{\"data\":{\"message\":\"退款单状态已变化，请重试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-channel",
											summary = "渠道打款失败（回滚原状态）",
											value = "{\"data\":{\"message\":\"退款失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 Operator JWT 属性缺失（含 POS-only 会话）经 unauthorized=true 包装为"
								+ "「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【refund.abnormal】」；NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【refund.abnormal】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "refund.abnormal")
	@PostMapping(
			value = "/refund/{refund_bn}/abnormal-refund",
			name = "支付完结异常退款",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<AftersalesRefund> abnormalRefund(
			@Parameter(
							description = "退款单号（路径参数；空白报「退款单号不能为空」，非整数/≤0 报「退款单号无效」）",
							required = true,
							example = "202311270000001")
					@PathVariable("refund_bn") String refundBnRaw,
			@Parameter(hidden = true) HttpServletRequest request) {
		if (refundBnRaw == null || refundBnRaw.isBlank()) {
			throw new ResourceException("退款单号不能为空");
		}
		String trimmed = refundBnRaw.trim();
		long refundBn;
		try {
			refundBn = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			throw new BadRequestException("退款单号无效");
		}
		if (refundBn <= 0L) {
			throw new BadRequestException("退款单号无效");
		}

		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> jwt)) {
			throw new UnauthorizedException("未登录");
		}
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("企业id必填");
		}
		long companyId = longVal(companyIdObj);
		if (companyId <= 0L) {
			throw new BadRequestException("企业id必填");
		}

		return ApiResult.ok(aftersalesRefundService.refundAbnormalTrade(companyId, refundBn));
	}

	@Operation(
			summary = "线下退款",
			description =
					"鉴权面 admin：AdminAuth 拦截器；控制器仅认 Operator JWT 请求属性（POS-only 会话按「未登录」包装为 401）。"
							+ "入参 7 键全必填（见 RefundOfflineSaveBody；query/form 与 JSON body 合并，body 优先）。"
							+ " **响应为裸布尔 true（HTTP 200，非 ApiResult 信封）**；失败仍走 Dingo 信封。"
							+ " 校验：refund_bn 整数化查退款单（查无「未查询到退款单」）；银行字段缺失文案见 body schema"
							+ "（refund_account_bank/no 文案互换、refund_bn 沿用「售后单号必填」，按代码原样）。"
							+ " 副作用（单事务）：插入 aftersales_offline_refund（order_id/company_id/refund_fee 取退款单/操作 JWT）；"
							+ "组合支付（pay_type≠point 且 refund_point>0）走在线退款管线 executeRefund（offline 渠道成功+退积分）；"
							+ "否则 CAS 退款单非 SUCCESS→SUCCESS（已处理报「退款单已处理或不存在」）、投递退款统计任务、"
							+ "prepaid_point 支付回补员工内购预存款（含运费折算）；退款单关联售后单时主行/明细置 2/4"
							+ "（查无报「售后主表不存在」/「未查询到更新数据」）。"
							+ " 失败：业务 HTTP 200 + data.status_code=422；company_id 缺失「企业id必填」422。",
			operationId = "refund.offline.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "线下退款银行信息（JSON body 或 query/form 双通道，body 优先；7 键全必填）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = RefundOfflineSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "offline-save",
															summary = "登记线下退款银行账户",
															value =
																	"{\"refund_bn\":\"202311270000001\",\"bank_account_name\":\"张三\","
																			+ "\"bank_account_no\":\"6222000000000000\",\"bank_name\":\"中国工商银行\","
																			+ "\"refund_account_name\":\"示例商户\",\"refund_account_bank\":\"中国建设银行\","
																			+ "\"refund_account_no\":\"6217000000000000\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：裸布尔 true（无 code/msg/data 包装）；"
								+ "业务失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												type = "boolean",
												description = "成功固定 true（裸布尔，非 ApiResult 信封）",
												example = "true"),
								examples = {
									@ExampleObject(name = "success", summary = "线下退款登记成功（裸 true）", value = "true"),
									@ExampleObject(
											name = "fail-required",
											summary = "退款单号缺失/非整数（沿用售后文案，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"售后单号必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-bank",
											summary = "收款人户名缺失",
											value = "{\"data\":{\"message\":\"收款人户名必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无退款单",
											value = "{\"data\":{\"message\":\"未查询到退款单\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-processed",
											summary = "退款单已 SUCCESS（CAS 失败）",
											value = "{\"data\":{\"message\":\"退款单已处理或不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 缺 company_id",
											value = "{\"data\":{\"message\":\"企业id必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 Operator JWT 属性缺失（含 POS-only 会话）经 unauthorized=true 包装为"
								+ "「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【refund.offline】」；NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【refund.offline】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "refund.offline")
	@PostMapping(value = "/refund/offline", name = "线下退款", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Boolean> saveOfflineRefund(
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> jwt)) {
			throw new UnauthorizedException("未登录");
		}
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("企业id必填");
		}
		long companyId = longVal(companyIdObj);

		aftersalesOfflineRefundSaveService.saveOfflineRefund(merged, companyId);
		return ResponseEntity.ok(Boolean.TRUE);
	}

	private static long longVal(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(String.valueOf(o).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
