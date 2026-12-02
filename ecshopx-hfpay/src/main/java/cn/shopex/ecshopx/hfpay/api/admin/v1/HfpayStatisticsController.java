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

package cn.shopex.ecshopx.hfpay.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.dispatch.HfpayTradeRecordExportFileJobDispatchPublisher;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayStatisticsCompanyActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayStatisticsCompanyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayStatisticsCompanyPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayStatisticsCompanySuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayStatisticsDistributorActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayStatisticsDistributorSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayStatisticsExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayStatisticsExportBizFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayStatisticsExportPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayStatisticsExportSuccessDoc;
import cn.shopex.ecshopx.hfpay.service.statistics.HfpayCompanyStatisticsFacadeService;
import cn.shopex.ecshopx.hfpay.service.statistics.HfpayDistributorDayTotalStatisticsService;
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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-汇付统计", description = "汇付天下分账交易统计与报表导出（hfpay statistics）")
@RestController("hfpayStatisticsAdminV1")
@RequestMapping("/api/v1")
public class HfpayStatisticsController {

	private final HfpayCompanyStatisticsFacadeService companyStatisticsFacadeService;
	private final HfpayDistributorDayTotalStatisticsService distributorDayTotalStatisticsService;
	private final HfpayTradeRecordExportFileJobDispatchPublisher hfpayTradeRecordExportFileJobDispatchPublisher;

	public HfpayStatisticsController(
			HfpayCompanyStatisticsFacadeService companyStatisticsFacadeService,
			HfpayDistributorDayTotalStatisticsService distributorDayTotalStatisticsService,
			HfpayTradeRecordExportFileJobDispatchPublisher hfpayTradeRecordExportFileJobDispatchPublisher) {
		this.companyStatisticsFacadeService = companyStatisticsFacadeService;
		this.distributorDayTotalStatisticsService = distributorDayTotalStatisticsService;
		this.hfpayTradeRecordExportFileJobDispatchPublisher = hfpayTradeRecordExportFileJobDispatchPublisher;
	}

	@Operation(
			summary = "店铺分账交易统计",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "仅 query 入参（GET，无 body）。**start_date/end_date/order_id/page/page_size 仅兼容接收，不参与查询**（方法 @SuppressWarnings(\"unused\")）；"
							+ "distributor_id/page/page_size 仍经 Spring 数值绑定（非数字/越界 → 真实 400「参数类型错误: {name}」）。"
							+ "distributor_id 可选（Integer；0/null → totle 5 键全 \"0.00\"）。"
							+ "**data 恒 2 键 totle/list（注意拼写 totle）**：totle 为店铺汇总 5 键元字符串（income/refund/withdrawal_balance/unsettled_funds/settlement_funds；"
							+ "最新店铺日统计 + 当日分账后订单指标合成；withdrawal_balance 调汇付 qry001，需入驻行 status=3 且 apply_type 1/2、user_cust_id+acct_id 非空，否则 \"0.00\"）；"
							+ "**list 恒 {total_count:0,data:[]}**（固定空包装，本端点不返回明细行）。"
							+ "本方法不抛 BadRequest/Resource，无包装 422 业务失败形态；**ecshopx-hfpay 无包级 ExceptionAdvice**，"
							+ "@Activated(hfpay.statistics.distributor) 失败 → GlobalExceptionHandler 类级 Dingo(resource=DINGO) 分支包装为 HTTP 200 {data:{message,status_code:500,code}}"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{totle,list}}**。只读 + 汇付余额第三方查询，无写库（GET 不触发 @ShopLog 写入）。",
			operationId = "hfpay.statistics.distributor",
			parameters = {
				@Parameter(name = "start_date", in = ParameterIn.QUERY, description = "起始日期（可选；**仅兼容接收，不参与查询**）"),
				@Parameter(name = "end_date", in = ParameterIn.QUERY, description = "结束日期（可选；**仅兼容接收，不参与查询**）"),
				@Parameter(name = "order_id", in = ParameterIn.QUERY, description = "订单号（可选；**仅兼容接收，不参与查询**）"),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, description = "店铺 ID（可选；Integer 绑定，非数字/越界 → 真实 400；0/null → totle 全 \"0.00\"）", example = "1"),
				@Parameter(name = "page", in = ParameterIn.QUERY, description = "页码（可选，缺省 1；int 绑定，非数字 → 真实 400；**仅兼容接收，不参与查询**）"),
				@Parameter(name = "page_size", in = ParameterIn.QUERY, description = "每页条数（可选，缺省 20；int 绑定，非数字 → 真实 400；**仅兼容接收，不参与查询**）")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={totle,list}（list 恒空包装，见 HfpayStatisticsDistributorSuccessEnvelope）；"
								+ "@Activated 失败（类级 Dingo 包装）→ {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayStatisticsDistributorSuccessEnvelopeDoc.class,
													HfpayStatisticsDistributorActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "指定店铺汇总（list 恒空）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"totle\":{\"income\":\"100.00\",\"refund\":\"10.00\","
															+ "\"withdrawal_balance\":\"500.00\",\"unsettled_funds\":\"20.00\",\"settlement_funds\":\"80.00\"},"
															+ "\"list\":{\"total_count\":0,\"data\":[]}}}"),
									@ExampleObject(
											name = "success-zero",
											summary = "distributor_id 缺省/0（totle 全 0.00）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"totle\":{\"income\":\"0.00\",\"refund\":\"0.00\","
															+ "\"withdrawal_balance\":\"0.00\",\"unsettled_funds\":\"0.00\",\"settlement_funds\":\"0.00\"},"
															+ "\"list\":{\"total_count\":0,\"data\":[]}}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.statistics.distributor】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——query distributor_id/page/page_size 非数字/越界"
								+ "（MethodArgumentTypeMismatchException，先于方法体执行）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = HfpayStatisticsCompanyPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: distributor_id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
	@Activated(routeAlias = "hfpay.statistics.distributor")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@GetMapping(value = "/hfpay/statistics/distributor", name = "店铺分账交易统计")
	@SuppressWarnings("unused")
	public ResponseEntity<ApiResult<Map<String, Object>>> distributor(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "start_date", required = false) String startDate,
			@RequestParam(value = "end_date", required = false) String endDate,
			@RequestParam(value = "order_id", required = false) String orderId,
			@RequestParam(value = "distributor_id", required = false) Integer distributorId,
			@RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@RequestParam(value = "page_size", required = false, defaultValue = "20") int pageSize) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		Long dist =
				(distributorId != null && distributorId != 0) ? distributorId.longValue() : null;
		Map<String, Object> totle = distributorDayTotalStatisticsService.countTotals(companyId, dist);

		Map<String, Object> listWrapper = new LinkedHashMap<>();
		listWrapper.put("total_count", 0);
		listWrapper.put("data", Collections.emptyList());

		Map<String, Object> body = new LinkedHashMap<>();
		body.put("totle", totle);
		body.put("list", listWrapper);

		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "平台分账交易统计",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "仅 query 入参（GET，无 body）。start_date/end_date 必填（trim，ISO yyyy-MM-dd；缺失/空白 → 包装 422「请选择对应的日期范围」；"
							+ "格式非法 → 包装 422「日期格式有误」）；窗口拼接 start 00:00:00 / end 23:59:59（业务时区 ecshopx.hfpay.business-zone-id，缺省系统时区）。"
							+ "distributor_id 可选（Integer；0/null → 不过滤；非数字/越界 → 真实 400「参数类型错误: distributor_id」）；"
							+ "page 缺省 1、page_size 缺省 20（int 绑定，非数字 → 真实 400；**无分页范围校验**，page<1 产生负 OFFSET 可致数据库异常 → 真实 500）。"
							+ "**data 恒 2 键 totle/list（注意拼写 totle）**：totle 为平台汇总 5 键元字符串（income/refund/withdrawal_balance/unsettled_funds/settlement_funds；"
							+ "最新 type=2 日统计 + 当日订单指标合成；withdrawal_balance 调汇付 qry001，配置缺失/异常被捕获 → \"0.00\"）；"
							+ "list={total_count（入驻行 apply_type IN 1/2 且 status=3 计数，可选店铺过滤；空页 → 0）,data:店铺行数组（12 键；"
							+ "order_*_fee/charge 分字符串；withdrawal_balance 分数值 long，汇付 qry001 按入驻账户查询，无有效账户 → 0）}。"
							+ "**业务失败统一经 GlobalExceptionHandler 类级 Dingo（resource=DINGO/badRequest=DINGO_422）包装为 HTTP 200，无真实 422**（hfpay 无包级 Advice）；"
							+ "@Activated(hfpay.statistics.company) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{totle,list}}**。只读 + 汇付余额第三方查询，无写库（GET 不触发 @ShopLog 写入）。",
			operationId = "hfpay.statistics.company",
			parameters = {
				@Parameter(name = "start_date", in = ParameterIn.QUERY, description = "起始日期（必填；ISO yyyy-MM-dd；缺失/空白 → 包装 422「请选择对应的日期范围」；格式非法 → 包装 422「日期格式有误」）", required = true, example = "2026-01-01"),
				@Parameter(name = "end_date", in = ParameterIn.QUERY, description = "结束日期（必填；ISO yyyy-MM-dd；校验同 start_date；窗口含当日 23:59:59）", required = true, example = "2026-01-31"),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, description = "店铺 ID（可选；Integer 绑定，非数字/越界 → 真实 400；0/null → 不过滤）", example = "1"),
				@Parameter(name = "page", in = ParameterIn.QUERY, description = "页码（可选，缺省 1；int 绑定，非数字 → 真实 400；无范围校验，<1 产生负 OFFSET 可致数据库异常）", example = "1"),
				@Parameter(name = "page_size", in = ParameterIn.QUERY, description = "每页条数（可选，缺省 20；int 绑定，非数字 → 真实 400；无范围校验）", example = "20")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={totle,list}（见 HfpayStatisticsCompanySuccessEnvelope）；"
								+ "业务/参数失败（类级 Dingo 包装）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayStatisticsCompanySuccessEnvelopeDoc.class,
													HfpayStatisticsCompanyBizFailEnvelopeDoc.class,
													HfpayStatisticsCompanyActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有命中（行仅示意部分键，全量 12 键见 HfpayStatisticsCompanyRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"totle\":{\"income\":\"100.00\",\"refund\":\"10.00\","
															+ "\"withdrawal_balance\":\"500.00\",\"unsettled_funds\":\"20.00\",\"settlement_funds\":\"80.00\"},"
															+ "\"list\":{\"total_count\":1,\"data\":[{\"company_id\":1,\"distributor_id\":1,"
															+ "\"distributor_name\":\"示例店铺\",\"order_count\":10,\"order_total_fee\":\"10000\","
															+ "\"order_refund_count\":1,\"order_refund_total_fee\":\"1000\","
															+ "\"order_refunding_count\":0,\"order_refunding_total_fee\":\"0\","
															+ "\"order_profit_sharing_charge\":\"100\",\"order_un_profit_sharing_charge\":\"0\","
															+ "\"withdrawal_balance\":50000}]}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无入驻行（空列表）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"totle\":{\"income\":\"0.00\",\"refund\":\"0.00\","
															+ "\"withdrawal_balance\":\"0.00\",\"unsettled_funds\":\"0.00\",\"settlement_funds\":\"0.00\"},"
															+ "\"list\":{\"total_count\":0,\"data\":[]}}}"),
									@ExampleObject(
											name = "biz-date-missing",
											summary = "日期范围缺失（包装 422）",
											value = "{\"data\":{\"message\":\"请选择对应的日期范围\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-date-format",
											summary = "日期格式非法（包装 422）",
											value = "{\"data\":{\"message\":\"日期格式有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.statistics.company】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——query distributor_id/page/page_size 非数字/越界"
								+ "（MethodArgumentTypeMismatchException，先于方法体执行）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = HfpayStatisticsCompanyPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；page<1 负 OFFSET 等数据库异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "hfpay.statistics.company")
	@GetMapping(value = "/hfpay/statistics/company", name = "平台分账交易统计")
	public ResponseEntity<ApiResult<Map<String, Object>>> company(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "start_date", required = false) String startDate,
			@RequestParam(value = "end_date", required = false) String endDate,
			@RequestParam(value = "distributor_id", required = false) Integer distributorId,
			@RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@RequestParam(value = "page_size", required = false, defaultValue = "20") int pageSize) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		String sd = startDate == null ? "" : startDate.trim();
		String ed = endDate == null ? "" : endDate.trim();
		if (sd.isEmpty() || ed.isEmpty()) {
			throw new BadRequestException("请选择对应的日期范围");
		}
		try {
			LocalDate.parse(sd);
			LocalDate.parse(ed);
		} catch (DateTimeParseException e) {
			throw new BadRequestException("日期格式有误");
		}

		Integer distributorFilter = distributorId != null && distributorId != 0 ? distributorId : null;
		String startDateTime = sd + " 00:00:00";
		String endDateTime = ed + " 23:59:59";

		Map<String, Object> data =
				companyStatisticsFacadeService.getCompanyStatistics(
						companyId, startDateTime, endDateTime, distributorFilter, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "导出报表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "仅 query 入参（GET，无 body）。start_date/end_date 必填（trim，ISO yyyy-MM-dd；缺失/空白 → 包装 422「请选择对应的日期范围」；"
							+ "格式非法 → 包装 422「日期格式有误」）；窗口拼接 start 00:00:00 / end 23:59:59。"
							+ "distributor_id 可选（int 缺省 0；非数字/越界 → 真实 400「参数类型错误: distributor_id」；≠0 → 加入导出过滤）。"
							+ "operator_id 取 JWT（缺失/非数字宽松回落 0）。"
							+ "**业务失败统一经 GlobalExceptionHandler 类级 Dingo（resource=DINGO/badRequest=DINGO_422）包装为 HTTP 200，无真实 422**（hfpay 无包级 Advice）；"
							+ "@Activated(hfpay.statistics.exportData) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功响应恒 {\"data\":{\"status\":true}}（非标准 ApiResult，无 code/msg）**，表示导出任务已派发，文件异步生成。"
							+ "副作用（异步）：EXPORT_FILE_JOB 任务 {type=TYPE_HFPAY_TRADE_RECORD,company_id,operator_id,"
							+ "filter={company_id,start_date,end_date[,distributor_id]}} → local profile SYNC，否则 Redis slow 队列（ASYNC、平台默认重试）；"
							+ "无同步写库；GET 不触发 @ShopLog 写入。",
			operationId = "hfpay.statistics.exportData",
			parameters = {
				@Parameter(name = "start_date", in = ParameterIn.QUERY, description = "起始日期（必填；ISO yyyy-MM-dd；缺失/空白 → 包装 422「请选择对应的日期范围」；格式非法 → 包装 422「日期格式有误」）", required = true, example = "2026-01-01"),
				@Parameter(name = "end_date", in = ParameterIn.QUERY, description = "结束日期（必填；ISO yyyy-MM-dd；校验同 start_date；窗口含当日 23:59:59）", required = true, example = "2026-01-31"),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, description = "店铺 ID（可选，缺省 0；int 绑定，非数字/越界 → 真实 400；≠0 → 加入导出过滤）", example = "0")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → {data:{status:true}}（无 code/msg；任务已派发）；"
								+ "业务/参数失败（类级 Dingo 包装）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayStatisticsExportSuccessDoc.class,
													HfpayStatisticsExportBizFailEnvelopeDoc.class,
													HfpayStatisticsExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务已派发",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-date-missing",
											summary = "日期范围缺失（包装 422）",
											value = "{\"data\":{\"message\":\"请选择对应的日期范围\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-date-format",
											summary = "日期格式非法（包装 422）",
											value = "{\"data\":{\"message\":\"日期格式有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.statistics.exportData】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（无 Dingo 包装）：标准 ApiResult（无 data）——query distributor_id 非数字/超 int 范围"
								+ "（MethodArgumentTypeMismatchException，先于方法体执行）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = HfpayStatisticsExportPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: distributor_id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；任务派发失败（Redis 不可用等）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "hfpay.statistics.exportData")
	@GetMapping(value = "/hfpay/statistics/exportData", name = "导出报表")
	public ResponseEntity<Map<String, Object>> exportData(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "start_date", required = false) String startDate,
			@RequestParam(value = "end_date", required = false) String endDate,
			@RequestParam(value = "distributor_id", required = false, defaultValue = "0") int distributorId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		long operatorId = parseOperatorId(operatorJwt.get("operator_id"));

		String sd = startDate == null ? "" : startDate.trim();
		String ed = endDate == null ? "" : endDate.trim();
		if (sd.isEmpty() || ed.isEmpty()) {
			throw new ResourceException("请选择对应的日期范围");
		}
		try {
			LocalDate.parse(sd);
			LocalDate.parse(ed);
		} catch (DateTimeParseException e) {
			throw new BadRequestException("日期格式有误");
		}

		String startDateTime = sd + " 00:00:00";
		String endDateTime = ed + " 23:59:59";

		LinkedHashMap<String, Object> filter = new LinkedHashMap<>();
		filter.put("company_id", companyId);
		filter.put("start_date", startDateTime);
		filter.put("end_date", endDateTime);
		if (distributorId != 0) {
			filter.put("distributor_id", distributorId);
		}
		hfpayTradeRecordExportFileJobDispatchPublisher.publish(companyId, operatorId, new LinkedHashMap<>(filter));

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("status", Boolean.TRUE);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("data", payload);
		return ResponseEntity.ok(body);
	}

	private static long parseOperatorId(Object raw) {
		if (raw instanceof Number n) {
			return n.longValue();
		}
		if (raw == null) {
			return 0L;
		}
		try {
			return Long.parseLong(String.valueOf(raw).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
