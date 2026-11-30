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

package cn.shopex.ecshopx.community.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.dispatch.CommunityNormalOrderActivityExportFileJobDispatchPublisher;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityOrderDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityOrderExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityOrderListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.community.service.admin.CommunityActivityAdminListQuerySupport;
import cn.shopex.ecshopx.community.service.admin.CommunityAdminOrderDetailService;
import cn.shopex.ecshopx.community.service.admin.CommunityAdminOrderListService;
import cn.shopex.ecshopx.community.dto.CommunityActivityAdminListQuery;
import cn.shopex.ecshopx.goods.web.DatapassBlockResolver;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Community 团购订单（管理端）", description = "团购订单列表、导出与详情")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("communityAdminV1Order")
@RequestMapping("/api/v1/community")
public class CommunityOrderController {

	private final CommunityAdminOrderDetailService communityAdminOrderDetailService;
	private final CommunityAdminOrderListService communityAdminOrderListService;
	private final CommunityNormalOrderActivityExportFileJobDispatchPublisher
			communityNormalOrderActivityExportFileJobDispatchPublisher;

	public CommunityOrderController(
			CommunityAdminOrderDetailService communityAdminOrderDetailService,
			CommunityAdminOrderListService communityAdminOrderListService,
			CommunityNormalOrderActivityExportFileJobDispatchPublisher
					communityNormalOrderActivityExportFileJobDispatchPublisher) {
		this.communityAdminOrderDetailService = communityAdminOrderDetailService;
		this.communityAdminOrderListService = communityAdminOrderListService;
		this.communityNormalOrderActivityExportFileJobDispatchPublisher =
				communityNormalOrderActivityExportFileJobDispatchPublisher;
	}

	@Operation(
			summary = "获取订单列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非数字经 unauthorized=true"
							+ " 包装为 401001）。过滤/分页从 query 读取：page 缺省/非法/＜1 归 1；pageSize 缺省/非法/0 归 20"
							+ "（**负数透传**）；order_by=asc（忽略大小写）升序否则 create_time 倒序。"
							+ " 固定 order_class=community；distributor_id 缺省 0（distributor JWT 可传，宽松解析）；"
							+ "merchant JWT 附 merchant_id。时间对 time_start_begin/end、delivery_time_begin/end"
							+ "（含 \"-\" 取前 10 位日期→当日 00:00:00/23:59:59，否则整型秒；**日期非法 → HTTP 500**）。"
							+ " order_status 别名展开：ordercancel→CANCEL_WAIT_PROCESS+cancel_status=WAIT_PROCESS、"
							+ "refundprocess/refundsuccess→CANCEL+cancel_status、notship→PAYED+logistics、cancelapply、"
							+ "ziti→PAYED+ziti PENDING、shipping→WAIT_BUYER_CONFIRM+DONE/PARTAIL、payed_partial、finish→DONE、"
							+ "reviewpass、done_noinvoice/done_invoice→DONE+invoice 条件；其他值转大写精确；"
							+ "NOTPAY 附加 auto_cancel_time>now。order_id <16 位模糊否则精确；receiver_name/item_name/mobile/"
							+ "user_id/source_id/shop_id/receipt_type/is_invoiced 精确；title 模糊；"
							+ "activity_name 模糊/activity_status 精确预查活动 → act_id IN(0,命中 ids)。"
							+ " data 四键：list（行 163 键上限，含 trade/cancelData/member/community_info/distributor_info/"
							+ "处方问诊/POS 账号等装饰）、pager{count,page_no,page_size}、filter（筛选回显恒含 order_type=normal）、"
							+ "datapass_block（query x-datapass-block 真值=1：行脱敏+buttons 剔除 contact 前插 mark 备注）。"
							+ "只读无副作用。",
			operationId = "community.order.list.get",
			parameters = {
				@Parameter(name = "page", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "页码（缺省/非法/＜1 归 1）", example = "1"),
				@Parameter(name = "pageSize", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "每页条数（缺省/非法/0 归 20；负数透传）", example = "20"),
				@Parameter(name = "order_by", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "排序（asc 忽略大小写=create_time 升序；其余倒序）", example = "desc"),
				@Parameter(name = "time_start_begin", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "下单时间下界（yyyy-MM-dd 当日 0 点或 Unix 秒；日期非法 HTTP 500）", example = "2026-11-01"),
				@Parameter(name = "time_start_end", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "下单时间上界（日期当日 23:59:59 或 Unix 秒）", example = "2026-11-28"),
				@Parameter(name = "delivery_time_begin", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "发货时间下界（解析同下单时间）", example = "1700000000"),
				@Parameter(name = "delivery_time_end", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "发货时间上界", example = "1700086400"),
				@Parameter(name = "order_status", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "订单状态（别名 ordercancel/refundprocess/refundsuccess/notship/cancelapply/ziti/shipping/"
								+ "payed_partial/finish/reviewpass/done_noinvoice/done_invoice 展开组合条件；其他转大写精确）",
						example = "ziti"),
				@Parameter(name = "order_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "订单号（<16 位模糊 LIKE；≥16 位精确）", example = "1001"),
				@Parameter(name = "receiver_name", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "收货人（trim 精确）", example = "张三"),
				@Parameter(name = "item_name", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "商品名称（trim 精确）", example = "示例商品"),
				@Parameter(name = "title", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "订单标题（trim 模糊 LIKE）", example = "团购"),
				@Parameter(name = "mobile", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "下单手机号（trim 精确）", example = "13800138000"),
				@Parameter(name = "user_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "会员 id（trim 精确）", example = "5"),
				@Parameter(name = "source_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "来源 id（trim 精确）", example = "1"),
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（仅 distributor JWT；宽松解析缺省 0；非 distributor 恒 0）", example = "12"),
				@Parameter(name = "shop_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "门店 id（trim 精确）", example = "0"),
				@Parameter(name = "receipt_type", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "收货方式（trim 精确；order_status 别名可覆盖）", example = "ziti"),
				@Parameter(name = "is_invoiced", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "是否开票（trim 精确；done_*invoice 别名覆盖）", example = "1"),
				@Parameter(name = "activity_name", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "活动名称（模糊预查活动 → act_id IN(0,ids)）", example = "团购"),
				@Parameter(name = "activity_status", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "活动状态（精确预查活动；private/public/protected/success/fail）", example = "public"),
				@Parameter(name = "x-datapass-block", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "DataPass 遮罩开关（真值=1：行脱敏+按钮改写；非空非\"0\"非 false 即真）", example = "0")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={list,pager,filter,datapass_block}"
								+ "（行 163 键上限见 CommunityOrderListRow）；本方法无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityOrderListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 条团购订单（行展示代表键，全量 163 键见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"order_id\":\"1001\",\"company_id\":1,\"user_id\":5,"
															+ "\"distributor_id\":0,\"order_status\":\"PAYED\","
															+ "\"order_class\":\"community\",\"receipt_type\":\"ziti\","
															+ "\"create_time\":1700000000,\"items\":[],\"total_num\":0,"
															+ "\"trade\":{},\"cancelData\":{},\"can_apply_cancel\":0,"
															+ "\"can_apply_aftersales\":1,\"order_status_msg\":\"待自提\","
															+ "\"order_status_des\":\"PAYED_PENDING\",\"community_info\":{},"
															+ "\"member\":{},\"source_name\":\"-\","
															+ "\"distributor_info\":{\"distributor_id\":0,\"name\":\"平台自营\"},"
															+ "\"distributor_name\":\"平台自营\",\"orders_purchase_info\":null,"
															+ "\"user_delete\":false,\"prescription_data\":[],\"diagnosis_data\":[],"
															+ "\"pos_store_account_info\":{},\"subdistrict_parent\":\"\","
															+ "\"subdistrict\":\"\"}],"
															+ "\"pager\":{\"count\":1,\"page_no\":1,\"page_size\":20},"
															+ "\"filter\":{\"company_id\":1,\"order_type\":\"normal\","
															+ "\"order_class\":\"community\",\"distributor_id\":0},"
															+ "\"datapass_block\":0}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],"
															+ "\"pager\":{\"count\":0,\"page_no\":1,\"page_size\":20},"
															+ "\"filter\":{\"company_id\":1,\"order_type\":\"normal\","
															+ "\"order_class\":\"community\",\"distributor_id\":0},"
															+ "\"datapass_block\":0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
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
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.order.list.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含时间参数日期格式非法（LocalDate.parse DateTimeParseException）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "community.order.list.get")
	@GetMapping(value = "/orders", name = "获取订单列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getOrderList(
			@io.swagger.v3.oas.annotations.Parameter(hidden = true) HttpServletRequest request) {
		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) rawUd;
		Object cid = jwtMap.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = parseCompanyId(cid);
		Map<String, Object> data = communityAdminOrderListService.getOrderList(companyId, jwtMap, request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "导出团购订单",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非数字经 unauthorized=true"
							+ " 包装为 401001；operator_id 非数字宽松按 0）。"
							+ " 过滤与活动列表共用 CommunityActivityAdminListQuerySupport：distributor_id"
							+ "（distributor JWT 缺失/非法 → IS NULL，非 distributor 固定 0）、time_start_begin/end"
							+ "（日期模式止缺省今天 23:59:59、数字模式止缺省 created_at<=NULL 恒不匹配、日期非法静默忽略）、"
							+ "activity_status（waiting/ongoing/end 时间窗）、is_success（非 0/false/no/off 即真）、"
							+ "activity_name 模糊；activity_id 键出现且 >0 整数时限定活动（非法忽略）。"
							+ " datapass_allowed = query x-datapass-block **非真值**（仅 query，不看头）。"
							+ " **无条数守卫**（与 bspay/chinaums 导出不同，不查计数直接入队）。"
							+ " 副作用：dispatch EXPORT_FILE_JOB（job:10:EspierBundle\\Jobs\\ExportFileJob，"
							+ "type=normal_community_order；默认 ASYNC Redis slow 队列；**local profile 为 SYNC 同步生成**）。"
							+ "文件不在本响应返回。成功 data={status:true}。",
			operationId = "community.order.list.export",
			parameters = {
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（仅 distributor JWT；缺失/非法 → IS NULL；非 distributor 固定 0）", example = "12"),
				@Parameter(name = "time_start_begin", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "活动创建时间下界（yyyy-MM-dd 或 Unix 秒；日期非法静默忽略）", example = "2026-11-01"),
				@Parameter(name = "time_start_end", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "活动创建时间上界（日期模式缺省今天 23:59:59；数字模式缺省恒不匹配）", example = "2026-11-28"),
				@Parameter(name = "activity_status", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "活动进程过滤（waiting/ongoing/end；其他值不过滤）", example = "ongoing"),
				@Parameter(name = "is_success", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "仅已成团（键出现且非 0/false/no/off → success）", example = "1"),
				@Parameter(name = "activity_name", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "活动名称（trim 模糊）", example = "团购"),
				@Parameter(name = "activity_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "活动 id（键出现且 >0 整数时限定；空/非法忽略）", example = "1"),
				@Parameter(name = "x-datapass-block", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "DataPass 遮罩（真值 → datapass_allowed=false，导出脱敏）", example = "0")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；本方法无业务失败分支"
								+ "（无条数守卫，受理即成功）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityOrderExportSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "导出任务受理成功",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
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
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.order.list.export】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "community.order.list.export")
	@GetMapping(value = "/orders/export", name = "导出团购订单")
	public ResponseEntity<ApiResult<Map<String, Object>>> exportActivityOrderData(
			@io.swagger.v3.oas.annotations.Parameter(hidden = true) HttpServletRequest request) {
		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) ud;
		Object cid = jwtMap.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = parseCompanyId(cid);
		long operatorId = parseOperatorIdOrZero(jwtMap.get("operator_id"));
		CommunityActivityAdminListQuery query = CommunityActivityAdminListQuerySupport.buildQuery(jwtMap, request);
		Long optionalActivityId = CommunityActivityAdminListQuerySupport.parseOptionalActivityId(request);
		boolean datapassAllowed = !DatapassBlockResolver.isBlockedFromQueryParameter(request);
		communityNormalOrderActivityExportFileJobDispatchPublisher.publish(
				companyId, operatorId, datapassAllowed, query, optionalActivityId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	/**
	 * 兼容管理端网关对「订单详情」路径末尾无 {@code order_id} 段的请求：返回与既有客户端约定的 404 语义（{@link ResourceException}），
	 * 避免仅注册 {@code /order/{order_id}} 时落到框架默认的未匹配资源处理。
	 */
	@Operation(
			summary = "获取订单详情（路径缺失 order_id）",
			description =
					"鉴权面 admin：AdminAuth 拦截器（方法体不读 JWT、无入参）。**兼容占位路由**："
							+ "管理端网关请求 /order/ 末尾缺 order_id 段时命中本映射，方法体**恒抛"
							+ " ResourceException(\"404 Not Found\", 404)** → HTTP 200 + Dingo 信封"
							+ " data.status_code=404（嵌入码覆盖 422），避免落入框架默认未匹配处理。"
							+ "本方法无 @Activated 路由别名。无成功形态、无副作用。",
			operationId = "community.order.detail.missing")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 恒失败：Dingo 信封 {data:{message:\"404 Not Found\",status_code:404}}（无成功形态）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityBizFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-404",
												summary = "路径缺 order_id（HTTP 仍 200，data.status_code=404）",
												value = "{\"data\":{\"message\":\"404 Not Found\",\"status_code\":404}}"))),
		@ApiResponse(
				responseCode = "401",
				description = "鉴权失败（拦截器阶段）：401 Dingo 信封（方法体无 JWT 校验）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "auth-missing",
												summary = "缺失/非法 Authorization（拦截器 Dingo）",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
																+ " or an invalid authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-activation",
												summary = "激活校验失败（拦截器；本方法无路由别名权限校验）",
												value = "{\"code\":403,\"msg\":\"未激活\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（理论形态）：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@GetMapping(value = "/order/", name = "获取订单详情（路径缺失 order_id）")
	public ResponseEntity<ApiResult<Map<String, Object>>> getOrderDetailMissingOrderIdSegment() {
		throw new ResourceException("404 Not Found", 404);
	}

	@Operation(
			summary = "获取订单详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非数字经 unauthorized=true"
							+ " 包装为 401001）。路径 order_id：空白报「参数错误」（HTTP 200+422）；"
							+ "trim 解析 Long 非数字亦报「参数错误」；company+order_id 查无报"
							+ "「订单号为{id}的订单不存在」（**HTTP 200 + data.status_code=500 嵌入码**）。"
							+ " 复用 orders 域 buildOrderBundle(checkaftersales=false)：afterSaleInfo 恒 []、"
							+ "can_apply_aftersales 恒 0、refund_freight 恒 0；NOTPAY 超时未付合成 CANCEL；"
							+ "tradeInfo=最新交易（50 键含渠道原始报文）、tradeList=SUCCESS 子集。"
							+ " 社区装饰：distributor（店铺 75 键或平台自营元信息；平台退运费=0 覆盖）、"
							+ "community_info（团购关联 18 键或 {}）、community_activity 恒 null、"
							+ "profit（分润数组：27 列 + distributor_info + 导购 seller_info/popularize_seller_info 5 键）、"
							+ "user_delete（会员查无 true）、latest_aftersale_time（非 DONE=0/设置缺失=-1/否则剩余秒）、"
							+ "街道标签、app_info.delivery_log 时间线（{time,msg,level,delivery_remark,pics}）。"
							+ " **DataPass 遮罩**（X-Datapass-Block 头/属性/query 真值）：mobile/receiver_name/"
							+ "receiver_mobile/receiver_address 脱敏、app_info.buttons 剔除 contact。只读无副作用。"
							+ " data 8 键，orderInfo 159 键上限（条件键见 schema）。",
			operationId = "community.order.detail.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=详情 8 键（orderInfo 159 键上限见"
								+ " CommunityOrderDetailOrderInfo）；业务失败也走 HTTP 200：data.status_code=422（参数错误）"
								+ "或 500（订单号为{id}的订单不存在，嵌入码）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityOrderDetailSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（orderInfo 展示代表键，全量 159 键见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"orderInfo\":{\"order_id\":\"1001\",\"company_id\":1,"
															+ "\"user_id\":5,\"distributor_id\":0,\"order_status\":\"PAYED\","
															+ "\"order_class\":\"community\",\"receipt_type\":\"ziti\","
															+ "\"pay_status\":\"PAYED\",\"create_time\":1700000000,"
															+ "\"items\":[],\"can_apply_cancel\":0,\"can_apply_aftersales\":0,"
															+ "\"refund_freight\":0,\"refund_freight_amount\":0,\"dada\":{},"
															+ "\"order_status_msg\":\"待自提\",\"order_status_des\":\"PAYED_PENDING\","
															+ "\"estimate_get_points\":0,\"delivery_type\":\"new\","
															+ "\"latest_aftersale_time\":0,\"distributor_name\":\"平台自营\","
															+ "\"distributor_info\":{\"distributor_id\":0,\"company_id\":1,"
															+ "\"name\":\"平台自营\",\"store_name\":\"平台自营\",\"store_address\":\"\"},"
															+ "\"community_info\":{\"order_id\":1001,\"company_id\":1,"
															+ "\"chief_id\":5,\"chief_name\":\"张三\",\"activity_id\":1,"
															+ "\"activity_name\":\"示例社区团购活动\",\"rebate_ratio\":5},"
															+ "\"user_delete\":false,\"orders_purchase_info\":null},"
															+ "\"tradeInfo\":{},\"tradeList\":[],\"cancelData\":{},"
															+ "\"afterSaleInfo\":[],\"distributor\":{\"distributor_id\":0,"
															+ "\"company_id\":1,\"name\":\"平台自营\"},"
															+ "\"community_activity\":null,\"profit\":[]}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "订单不存在（HTTP 仍 200，data.status_code=500 嵌入码）",
											value =
													"{\"data\":{\"message\":\"订单号为9999的订单不存在\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "order_id 空白/非数字（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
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
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.order.detail.get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "community.order.detail.get")
	@GetMapping(value = "/order/{order_id}", name = "获取订单详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getOrderDetail(
			@io.swagger.v3.oas.annotations.Parameter(
							description = "订单 id（trim 解析 Long；空白/非数字报「参数错误」200+422；查无报「订单号为{id}的订单不存在」200+500 嵌入码）",
							required = true, example = "1001")
					@PathVariable("order_id") String orderId,
			@io.swagger.v3.oas.annotations.Parameter(hidden = true) HttpServletRequest request) {
		if (!StringUtils.hasText(orderId) || orderId.trim().isEmpty()) {
			throw new BadRequestException("参数错误");
		}
		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = parseCompanyId(cid);
		Map<String, Object> data = communityAdminOrderDetailService.getDetail(companyId, orderId.trim(), request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseCompanyId(Object cid) {
		if (cid instanceof Number n) {
			return n.longValue();
		}
		String s = String.valueOf(cid).trim();
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}

	private static long parseOperatorIdOrZero(Object raw) {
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
