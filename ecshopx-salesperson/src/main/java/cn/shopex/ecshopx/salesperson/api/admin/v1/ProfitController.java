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

package cn.shopex.ecshopx.salesperson.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.common.dispatch.ProfitExportFileJobDispatchPublisher;
import cn.shopex.ecshopx.salesperson.service.ProfitWithdrawalListService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.ProfitExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.ProfitStatisticsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.ProfitStatisticsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.ProfitStatisticsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.ProfitExportActivatedFailEnvelopeDoc;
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
@Tag(name = "管理端-分润", description = "分润统计/导出（salesperson profit）")
@RestController("salespersonAdminV1Profit")
@RequestMapping("/api/v1/profit")
public class ProfitController {

	private final ProfitExportFileJobDispatchPublisher profitExportFileJobDispatchPublisher;
	private final ProfitWithdrawalListService profitWithdrawalListService;

	public ProfitController(
			ProfitExportFileJobDispatchPublisher profitExportFileJobDispatchPublisher,
			ProfitWithdrawalListService profitWithdrawalListService) {
		this.profitExportFileJobDispatchPublisher = profitExportFileJobDispatchPublisher;
		this.profitWithdrawalListService = profitWithdrawalListService;
	}

	@Operation(
			summary = "获取分润统计",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null/非数字 →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。"
							+ "入参 7 query 全可选：profitType（**空白/缺省 → profit_user_type IS NULL 筛选（非忽略）**；传值须整数否则 422「分润成员类型必填」；"
							+ "1=导购员取 salesperson、2=店铺取 distributor、3=经销商取 dealer 作姓名 like）、distributor/salesperson/dealer（按类型择一 like，值内 % 双重包裹）、"
							+ "date（yyyyMM；**空白/0 → 上月（固定 Asia/Shanghai）**）、page/pageSize（**类型化 Integer：非数字 → 真实 400「参数类型错误」**；"
							+ "pageSize null/≤0 → 全量；page null → 0 归一第 1 页）。"
							+ "**查询无 company_id 条件（跨公司数据可见，实现怪癖）**。"
							+ "**成功为 HTTP 200 {\"data\":{total_count,list}}（直接 Map，无 code/msg 信封键）**，行恒 8 键（params 解析对象，非法 → {}）。只读；GET 不触发 @ShopLog。"
							+ "@Activated(profit.statistics.list.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "profit.statistics.list.get")
	@Parameter(name = "profitType", in = ParameterIn.QUERY, required = false,
			description = "分润成员类型（**缺省/空白 → IS NULL 筛选**；传值须整数否则 422；1 导购员/2 店铺/3 经销商）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(name = "distributor", in = ParameterIn.QUERY, required = false,
			description = "店铺名模糊（仅 profitType=2 时作 name like）",
			schema = @Schema(type = "string"), example = "示例门店")
	@Parameter(name = "salesperson", in = ParameterIn.QUERY, required = false,
			description = "导购员名模糊（仅 profitType=1 时作 name like）",
			schema = @Schema(type = "string"), example = "李四")
	@Parameter(name = "dealer", in = ParameterIn.QUERY, required = false,
			description = "经销商名模糊（仅 profitType=3 时作 name like）",
			schema = @Schema(type = "string"), example = "王经销")
	@Parameter(name = "date", in = ParameterIn.QUERY, required = false,
			description = "月份 yyyyMM（**空白/0 → 上月（固定 Asia/Shanghai）**；精确 eq）",
			schema = @Schema(type = "string"), example = "202611")
	@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
			description = "页码（类型化 Integer；**非数字 → 真实 400「参数类型错误: page」**；null → 0 归一第 1 页；仅 pageSize>0 生效）",
			schema = @Schema(type = "integer"), example = "1")
	@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
			description = "每页条数（类型化 Integer；非数字 → 真实 400；**null/≤0 → 全量返回**）",
			schema = @Schema(type = "integer"), example = "20")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{total_count,list}}（**无 code/msg 信封键**；行 8 键）。"
								+ "参数失败：data.status_code=422（分润成员类型必填）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ProfitStatisticsSuccessEnvelopeDoc.class,
													ProfitStatisticsBizFailEnvelopeDoc.class,
													ProfitStatisticsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 行（params 解析对象）",
													value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"date\":\"202611\",\"company_id\":1,\""
															+ "profit_user_id\":12,\"profit_user_type\":1,\"withdrawals_fee\":1000,\"name\":\"李四\",\"pa"
															+ "rams\":{\"commissions\":1000,\"commissions_num\":5,\"order_num\":10,\"goods_amount\":100"
															+ "000}}]}}"),
									@ExampleObject(
											name = "empty",
											summary = "无统计",
											value = "{\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "profitType 非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"分润成员类型必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【profit.statistics.list.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（handleTypeMismatch）：page/pageSize 非数字 → Dingo {data:{message:\"参数类型错误: {name}\",status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"data\":{\"message\":\"参数类型错误: page\",\"status_code\":400}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null/非数字 → unauthorized=true 包装 "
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
	@Activated(routeAlias = "profit.statistics.list.get")
	@GetMapping(value = "/statistics", name = "获取分润统计")
	public ResponseEntity<Map<String, Object>> lists(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "profitType", required = false) String profitType,
			@Parameter(hidden = true) @RequestParam(value = "distributor", required = false) String distributor,
			@Parameter(hidden = true) @RequestParam(value = "salesperson", required = false) String salesperson,
			@Parameter(hidden = true) @RequestParam(value = "dealer", required = false) String dealer,
			@Parameter(hidden = true) @RequestParam(value = "date", required = false) String date,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) Integer page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) Integer pageSize) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) raw;
		requireCompanyId(userData);

		return ResponseEntity.ok(
				Map.of("data", profitWithdrawalListService.lists(profitType, distributor, salesperson, dealer, date,
						page, pageSize)));
	}

	@Operation(
			summary = "导出分润信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null/非数字 →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "入参 4 query：type（可选，trim 小写进 payload）、date（可选 yyyyMM；**缺省当月，固定 Asia/Shanghai**）、"
							+ "profit_user_type（可选原样进 filter）、distributor_id（**类型化 long 缺省 0：非数字 → 真实 HTTP 400「参数类型错误: distributor_id」**；"
							+ "**实现将其作为 payload.operator_id 入队**）。"
							+ "**成功为 HTTP 200 {\"data\":{\"status\":true}}（直接 Map，无 code/msg 信封键；任务已受理）**。"
							+ "副作用：**job:10 ExportFileJob**（非 local → ASYNC Redis slow；local → SYNC 同步导出）；结果见导出记录。GET 不触发 @ShopLog。"
							+ "@Activated(profit.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "profit.export")
	@Parameter(name = "type", in = ParameterIn.QUERY, required = false,
			description = "导出类型（可选；trim 转小写进任务 payload；空白 → null）",
			schema = @Schema(type = "string"), example = "profit")
	@Parameter(name = "date", in = ParameterIn.QUERY, required = false,
			description = "月份（yyyyMM；**缺省当月（固定 Asia/Shanghai）**；原样进 filter 不校验格式）",
			schema = @Schema(type = "string"), example = "202612")
	@Parameter(name = "profit_user_type", in = ParameterIn.QUERY, required = false,
			description = "分润用户类型（可选；原样进 filter，可 null）",
			schema = @Schema(type = "string"), example = "salesperson")
	@Parameter(name = "distributor_id", in = ParameterIn.QUERY, required = false,
			description = "店铺 ID（类型化 long 缺省 0；**非数字 → 真实 400「参数类型错误: distributor_id」**；实现作为 payload.operator_id 入队）",
			schema = @Schema(type = "integer", format = "int64", defaultValue = "0"), example = "5")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{\"status\":true}}（任务已受理，**无 code/msg 信封键**）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。无业务 422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ProfitExportSuccessEnvelopeDoc.class,
													ProfitExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "任务已受理",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【profit.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（handleTypeMismatch）：distributor_id 非数字 → Dingo {data:{message:\"参数类型错误: distributor_id\",status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"data\":{\"message\":\"参数类型错误: distributor_id\",\"status_code\":400}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null/非数字 → unauthorized=true 包装 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；local SYNC 导出异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "profit.export")
	@GetMapping(value = "/export", name = "导出分润信息")
	public ResponseEntity<Map<String, Object>> exportProfitData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "type", required = false) String type,
			@Parameter(hidden = true) @RequestParam(value = "date", required = false) String date,
			@Parameter(hidden = true) @RequestParam(value = "profit_user_type", required = false) String profitUserType,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false, defaultValue = "0") long distributorId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) raw;
		long companyId = requireCompanyId(userData);

		String dateYm = date;
		if (!StringUtils.hasText(dateYm)) {
			dateYm = YearMonth.now(ZoneId.of("Asia/Shanghai")).format(DateTimeFormatter.ofPattern("yyyyMM"));
		}

		LinkedHashMap<String, Object> filter = new LinkedHashMap<>();
		filter.put("date", dateYm);
		filter.put("profit_user_type", profitUserType);
		String normalizedType =
				StringUtils.hasText(type) ? type.trim().toLowerCase(Locale.ROOT) : null;
		profitExportFileJobDispatchPublisher.publish(
				normalizedType, companyId, distributorId, new LinkedHashMap<>(filter));
		return ResponseEntity.ok(Map.of("data", Map.of("status", Boolean.TRUE)));
	}

	private static long requireCompanyId(Map<String, Object> userData) {
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		if (cid instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(cid.toString().trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}
}
