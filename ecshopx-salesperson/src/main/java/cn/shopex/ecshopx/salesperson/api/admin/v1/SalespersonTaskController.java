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
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.salesperson.service.SalespersonTaskCreateService;
import cn.shopex.ecshopx.salesperson.service.SalespersonTaskInfoService;
import cn.shopex.ecshopx.salesperson.service.SalespersonTaskListService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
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
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonTaskCancelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonTaskInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonTaskInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonTaskInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonTaskUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonTaskUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonTaskUpdateBodyDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonTaskUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonTaskStatisticsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonTaskStatisticsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonTaskCancelBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonTaskCancelActivatedFailEnvelopeDoc;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true
)
@AdminAuth
@ShopLog
@Tag(name = "管理端-导购任务", description = "导购任务列表/统计/详情/创建/编辑/取消（salesperson task）")
@RestController("salespersonAdminV1SalespersonTask")
@RequestMapping("/api/v1/salesperson/task")
public class SalespersonTaskController {

	private final SalespersonTaskCreateService salespersonTaskCreateService;
	private final SalespersonTaskListService salespersonTaskListService;
	private final SalespersonTaskInfoService salespersonTaskInfoService;

	public SalespersonTaskController(SalespersonTaskCreateService salespersonTaskCreateService,
			SalespersonTaskListService salespersonTaskListService,
			SalespersonTaskInfoService salespersonTaskInfoService) {
		this.salespersonTaskCreateService = salespersonTaskCreateService;
		this.salespersonTaskListService = salespersonTaskListService;
		this.salespersonTaskInfoService = salespersonTaskInfoService;
	}

	@Activated(routeAlias = "salesperson.task.list")
	@GetMapping(name = "获取导购任务列表")
	public ResponseEntity<Map<String, Object>> lists(HttpServletRequest request,
			@RequestParam(name = "status", required = false) String status,
			@RequestParam(name = "page", defaultValue = "1") int page,
			@RequestParam(name = "page_size", defaultValue = "10") int pageSize) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		Map<String, Object> payload = salespersonTaskListService.lists(companyId, status, page, pageSize);
		return ResponseEntity.ok(Map.of("data", payload));
	}

	@Operation(
			summary = "获取导购任务统计列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "入参 3 query：task_id（**缺失/空白/非数字 → {total_count:0,list:[],task:[]} 不报错**）、"
							+ "page/page_size（**下划线命名，类型化 int 缺省 1/10：非数字 → 真实 400「参数类型错误」**）。"
							+ "**成功为 HTTP 200 {\"data\":{total_count,list,task}}（直接 Map，无 code/msg 信封键）**："
							+ "list 行恒 9 键（times DESC；salesperson_name **加密原样未解密**；percentage=ceil(times/quota*100)%）；"
							+ "task=任务 13 键对象（查无 → []）。只读；GET 不触发 @ShopLog。"
							+ "@Activated(salesperson.task.statistics) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "salesperson.task.statistics")
	@Parameter(name = "task_id", in = ParameterIn.QUERY, required = false,
			description = "任务 ID（缺失/空白/非数字 → 空结果不报错）",
			schema = @Schema(type = "string"), example = "6")
	@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
			description = "页码（类型化 int 缺省 1；非数字 → 真实 400「参数类型错误: page」）",
			schema = @Schema(type = "integer", defaultValue = "1"), example = "1")
	@Parameter(name = "page_size", in = ParameterIn.QUERY, required = false,
			description = "每页条数（**下划线命名**；类型化 int 缺省 10；非数字 → 真实 400）",
			schema = @Schema(type = "integer", defaultValue = "10"), example = "10")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{total_count,list,task}}（**无 code/msg 信封键**；行 9 键，task 13 键或 []）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。无业务 422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonTaskStatisticsSuccessEnvelopeDoc.class,
													SalespersonTaskStatisticsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 行 50%（task 13 键）",
													value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"company_id\":1,\"task_id\":6,\"distri"
															+ "butor_id\":5,\"salesperson_id\":12,\"times\":5,\"task_quota\":10,\"salesperson_name\":\""
															+ "\",\"percentage\":\"50%\"}],\"task\":{\"task_id\":6,\"company_id\":1,\"start_time\":1765"
															+ "332000,\"end_time\":1765418400,\"task_name\":\"双12推广任务\",\"task_type\":1,\"task_quota\":"
															+ "10,\"pics\":[],\"task_content\":\"推广商品\",\"use_all_distributor\":false,\"disabled\":\"AC"
															+ "TIVE\",\"created\":1764892800,\"updated\":null}}}"),
									@ExampleObject(
											name = "empty",
											summary = "task_id 无效/无记录",
											value = "{\"data\":{\"total_count\":0,\"list\":[],\"task\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【salesperson.task.statistics】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（handleTypeMismatch）：page/page_size 非数字 → Dingo {data:{message:\"参数类型错误: {name}\",status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"data\":{\"message\":\"参数类型错误: page_size\",\"status_code\":400}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "salesperson.task.statistics")
	@GetMapping(value = "/statistics", name = "获取导购任务统计列表")
	public ResponseEntity<Map<String, Object>> statistics(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "task_id", required = false) String taskIdParam,
			@Parameter(hidden = true) @RequestParam(name = "page", defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(name = "page_size", defaultValue = "10") int pageSize) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		Long taskId = parseStatisticsTaskId(taskIdParam);

		Map<String, Object> payload = salespersonTaskListService.statistics(companyId, taskId, page, pageSize);
		return ResponseEntity.ok(Map.of("data", payload));
	}

	private static Long parseStatisticsTaskId(String taskIdParam) {
		if (taskIdParam == null) {
			return null;
		}
		String trimmed = taskIdParam.trim();
		if (!StringUtils.hasText(trimmed)) {
			return null;
		}
		try {
			return Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	@Operation(
			summary = "获取导购任务详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "入参 1 path：taskId（非数字 → 422「无效的任务ID」，先于 JWT 校验）。"
							+ "**成功为 HTTP 200 {\"data\":payload}（直接 Map，无 code/msg 信封键）**：任务命中 → 15 键"
							+ "（13 基础 + distributor_info（关联店铺 formatStoreRow=DistributionAdminListRow 81 键+selfDeliveryRule，前 1000 关联 created DESC）"
							+ "/distributor_id 平行数组；pics JSON 解析，非法 → 原样字符串）；**查无 → 仅 {distributor_info:[],distributor_id:[]}（不报错）**。只读；GET 不触发 @ShopLog。"
							+ "@Activated(salesperson.task.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "salesperson.task.info")
	@Parameter(
			name = "taskId",
			in = ParameterIn.PATH,
			required = true,
			description = "任务 ID（非数字 → 422「无效的任务ID」；查无 → 空键形态不报错）",
			schema = @Schema(type = "string"),
			example = "6")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":payload}（命中 15 键 / 查无 2 空数组键；**无 code/msg 信封键**）。"
								+ "参数失败：data.status_code=422（无效的任务ID）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonTaskInfoSuccessEnvelopeDoc.class,
													SalespersonTaskInfoBizFailEnvelopeDoc.class,
													SalespersonTaskInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（15 键；无关联店铺 → 两空数组）",
													value =
													"{\"data\":{\"task_id\":6,\"company_id\":1,\"start_time\":1765332000,\"end_time\":1765418"
															+ "400,\"task_name\":\"双12推广任务\",\"task_type\":1,\"task_quota\":10,\"pics\":[],\"task_conte"
															+ "nt\":\"推广商品\",\"use_all_distributor\":false,\"disabled\":null,\"created\":1764892800,\"u"
															+ "pdated\":null,\"distributor_info\":[],\"distributor_id\":[]}}"),
									@ExampleObject(
											name = "not-found",
											summary = "任务查无（仅 2 空数组键）",
											value = "{\"data\":{\"distributor_info\":[],\"distributor_id\":[]}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "taskId 非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"无效的任务ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【salesperson.task.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "salesperson.task.info")
	@GetMapping(value = "/{taskId}", name = "获取导购任务详情")
	public ResponseEntity<Map<String, Object>> info(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("taskId") String taskId) {
		long parsedTaskId;
		try {
			parsedTaskId = Long.parseLong(taskId.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("无效的任务ID", 422);
		}
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		Map<String, Object> payload = salespersonTaskInfoService.info(companyId, parsedTaskId);
		return ResponseEntity.ok(Map.of("data", payload));
	}

	@Activated(routeAlias = "salesperson.task.create")
	@PostMapping(name = "创建导购任务")
	public ResponseEntity<Map<String, Object>> create(HttpServletRequest request,
			@FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		salespersonTaskCreateService.create(companyId, merged);
		return ResponseEntity.ok(Map.of("data", Map.of("status", true)));
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<?> handleBadRequest(BadRequestException ex) {
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
		return dingo422(ex.getMessage(), ex.getFieldErrors(), statusCode);
	}

	@ExceptionHandler(ResourceException.class)
	public ResponseEntity<?> handleResource(ResourceException ex) {
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
		return dingo422(ex.getMessage(), ex.getFieldErrors(), statusCode);
	}

	private static ResponseEntity<?> dingo422(String message, Map<String, List<String>> errors, int statusCode) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", statusCode);
		if (errors != null && !errors.isEmpty()) {
			data.put("errors", errors);
		}
		return ResponseEntity.ok(Map.of("data", data));
	}

	@Operation(
			summary = "修改导购任务",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "path：taskId（非数字 → 422「无效的任务ID」，先于 JWT 校验）。JSON body（query 同名键合并，body 覆盖）："
							+ "start_time/end_time（**Unix 秒整数**，无毫秒/日期支持）、task_name、task_quota(≥1)、task_type(1..4) 必填；"
							+ "start>end → 422；同类型时段重叠 guard（排除自身）→ 422「此时间段存在该类型任务」；"
							+ "**任务进行中（start<now<end）→ 422「任务开始之后不允许编辑」**；use_all_distributor 宽松 bool（true 清空关联）；"
							+ "distributor_id 宽松数组；pics null → []。**selectById 不带 company 条件（跨公司可改，实现怪癖）**。"
							+ "**成功为 HTTP 200 {\"data\":{\"status\":true}}（直接 Map，无 code/msg 信封键）**。"
							+ "副作用（@Transactional）：UPDATE（**disabled 重置 ACTIVE**、updated=now）+ 关联全删重建。PUT 触发 @ShopLog。"
							+ "@Activated(salesperson.task.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "salesperson.task.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonTaskUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改时段与指标（未开始任务）",
													value =
													"{\"start_time\":1765332000,\"end_time\":1765418400,\"task_name\":\"双12推广任务\",\"task_quot"
															+ "a\":10,\"task_type\":1,\"use_all_distributor\":false,\"distributor_id\":[5,6],\"pics\":["
															+ "],\"task_content\":\"推广商品\"}"))))
	@Parameter(
			name = "taskId",
			in = ParameterIn.PATH,
			required = true,
			description = "任务 ID（非数字 → 422「无效的任务ID」；查无 → 422「未查询到更新数据」）",
			schema = @Schema(type = "string"),
			example = "6")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{\"status\":true}}（**无 code/msg 信封键**）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 SalespersonTaskUpdateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonTaskUpdateSuccessEnvelopeDoc.class,
													SalespersonTaskUpdateBizFailEnvelopeDoc.class,
													SalespersonTaskUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-in-progress",
											summary = "任务进行中（嵌入 422）",
											value = "{\"data\":{\"message\":\"任务开始之后不允许编辑\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-overlap",
											summary = "同类型时段重叠（嵌入 422）",
											value = "{\"data\":{\"message\":\"此时间段存在该类型任务\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【salesperson.task.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "salesperson.task.update")
	@PutMapping(value = "/{taskId}", name = "修改导购任务")
	public ResponseEntity<Map<String, Object>> update(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("taskId") String taskId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long parsedTaskId;
		try {
			parsedTaskId = Long.parseLong(taskId.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("无效的任务ID", 422);
		}
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		salespersonTaskCreateService.update(companyId, parsedTaskId, merged);
		return ResponseEntity.ok(Map.of("data", Map.of("status", true)));
	}

	@Operation(
			summary = "取消导购任务",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "入参 1 path：taskId（**非数字 → 422「未查询到更新数据」（先于 JWT 校验）**）。"
							+ "**成功为 HTTP 200 {\"data\":{\"status\":true}}（直接 Map，无 code/msg 信封键）**。"
							+ "副作用（@Transactional）：UPDATE salesperson_task SET disabled=DISABLED、updated=now（task_id+company；"
							+ "0 行 → 422「未查询到更新数据」；>1 行 → 422「数据异常」回滚）。DELETE 触发 @ShopLog。"
							+ "@Activated(salesperson.task.cancel) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "salesperson.task.cancel")
	@Parameter(
			name = "taskId",
			in = ParameterIn.PATH,
			required = true,
			description = "任务 ID（非数字 → 422「未查询到更新数据」；查无/0 行同文案）",
			schema = @Schema(type = "string"),
			example = "6")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{\"status\":true}}（**无 code/msg 信封键**）。"
								+ "业务失败：data.status_code=422（未查询到更新数据 / 数据异常）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonTaskCancelSuccessEnvelopeDoc.class,
													SalespersonTaskCancelBizFailEnvelopeDoc.class,
													SalespersonTaskCancelActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "取消成功",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "任务查无/id 非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【salesperson.task.cancel】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常（回滚后）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "salesperson.task.cancel")
	@DeleteMapping(value = "/{taskId}", name = "取消导购任务")
	public ResponseEntity<Map<String, Object>> cancel(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("taskId") String taskId) {
		long parsedTaskId;
		try {
			parsedTaskId = Long.parseLong(taskId.trim());
		} catch (NumberFormatException e) {
			throw new ResourceException("未查询到更新数据");
		}
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		salespersonTaskCreateService.cancel(companyId, parsedTaskId);
		return ResponseEntity.ok(Map.of("data", Map.of("status", true)));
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
}
