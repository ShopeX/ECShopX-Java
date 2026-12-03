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
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsLogListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsLogListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.admin.RightsLogsListService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-权益核销记录", description = "权益核销记录列表（orders rights logs）")
@RestController("ordersAdminV1RightsLogs")
@RequestMapping("/api/v1")
public class RightsLogsController {

	private final RightsLogsListService rightsLogsListService;

	public RightsLogsController(RightsLogsListService rightsLogsListService) {
		this.rightsLogsListService = rightsLogsListService;
	}

	@Operation(
			summary = "权益核销列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。入参仅 query/form（GET 不读 body）。"
							+ "分页：page 缺省 1（<1 归 1）；pageSize 缺省 20（≤0 归 20，上限 1000）。"
							+ "过滤：mobile（核销员手机号 → 加密 salesperson_mobile 列）/name（→ attendant 列）/shop_id/user_id "
							+ "**前导数字宽松解析**（0/无前导数字 → 忽略）；time_start_begin/time_start_end → **end_time ≥/< 原串**"
							+ "（非空非 \"0\" 才生效；**非数字 token → 嵌入 422「导出有误，日期时间参数有误」**）。created DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 list/total_count（行恒 19 键，见 OrdersRightsLogListRow："
							+ "12 存储键 + shop_name/name/user_name/user_sex/user_mobile 富化〔查无 → 「未知」〕）。"
							+ "**DataPass 遮罩**（属性/query x-datapass-block 真值）：salesperson_mobile 恒脱敏；"
							+ "user_name≠「未知」时 user_name/user_mobile 脱敏。"
							+ "副作用：**无**（只读 rights_log + 店铺/导购/会员 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(rights.log.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "rights.log.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list/total_count（行 19 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：导出有误，日期时间参数有误。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersRightsLogListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersRightsLogListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "核销列表（行 19 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"rights_log_id\":1,\"rights_id\":1,"
															+ "\"company_id\":1,\"user_id\":1,\"shop_id\":\"1\",\"rights_name\":\"示例服务\","
															+ "\"rights_subname\":\"\",\"consum_num\":1,\"attendant\":\"13800000000\","
															+ "\"salesperson_mobile\":\"13800000000\",\"end_time\":\"1700000000\",\"created\":1700000000,"
															+ "\"shop_name\":\"示例门店\",\"name\":\"张三\",\"user_name\":\"user1\",\"user_sex\":\"1\","
															+ "\"user_mobile\":\"13900000000\"}],\"total_count\":25}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无记录（list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-date",
											summary = "时间参数非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误，日期时间参数有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【rights.log.list】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1；宽松 parseInt，<1 归 1）", schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（缺省 20；≤0 归 20；上限 1000）", schema = @Schema(type = "integer"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "核销员手机号（前导数字宽松解析 → 加密 salesperson_mobile 列精确；0/无前导数字忽略）",
			schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = ParameterIn.QUERY, name = "name", required = false,
			description = "核销员标识（前导数字宽松解析 → attendant 列精确匹配；0/无前导数字忽略）",
			schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
			description = "用户 ID（前导数字宽松解析；0/无前导数字忽略）", schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "shop_id", required = false,
			description = "店铺 ID（前导数字宽松解析 → 字符串列精确；0/无前导数字忽略）", schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_begin", required = false,
			description = "核销时间起（**end_time ≥ 原串**；非空非 \"0\" 才生效；**须数字（Unix 秒），否则 422「导出有误，日期时间参数有误」**）",
			schema = @Schema(type = "string"), example = "1700000000")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_end", required = false,
			description = "核销时间止（end_time < 原串；同 begin 数字校验）", schema = @Schema(type = "string"), example = "1735660800")
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "DataPass 遮罩开关（真值 → salesperson_mobile 恒脱敏；user_name 非未知时 user_name/user_mobile 脱敏）",
			schema = @Schema(type = "string"), example = "1")
	@DataPass
	@Activated(routeAlias = "rights.log.list")
	@GetMapping(value = "/rights/log", name = "权益核销列表")
	public ApiResult<Map<String, Object>> getLogsList(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		return ApiResult.ok(rightsLogsListService.getLogsList(companyId, request));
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
