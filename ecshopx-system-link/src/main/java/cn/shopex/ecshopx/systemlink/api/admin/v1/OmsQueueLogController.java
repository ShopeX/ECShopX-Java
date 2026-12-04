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

package cn.shopex.ecshopx.systemlink.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.systemlink.service.omsqueuelog.OmsQueueLogAdminService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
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
import cn.shopex.ecshopx.systemlink.api.admin.v1.doc.SystemLinkTypeMismatchEnvelopeDoc;
import cn.shopex.ecshopx.systemlink.api.admin.v1.doc.SystemLinkOmsQueueLogSuccessEnvelopeDoc;
import cn.shopex.ecshopx.systemlink.api.admin.v1.doc.SystemLinkOmsQueueLogActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false
)
@AdminAuth
@ShopLog
@Tag(name = "管理端-OMS通信日志", description = "OMS 队列通信日志查询（system-link omsqueuelog）")
@RestController("systemLinkOmsQueueLogAdminV1")
@RequestMapping("/api/v1")
public class OmsQueueLogController {

	private final OmsQueueLogAdminService omsQueueLogAdminService;

	public OmsQueueLogController(OmsQueueLogAdminService omsQueueLogAdminService) {
		this.omsQueueLogAdminService = omsQueueLogAdminService;
	}

	@Operation(
			summary = "获取oms通信日志列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map / company"
					+ "_id 缺失/非数字/≤0 → UnauthorizedException（未登录）→ **unauthorized=true → 真实 401 包装 code=401001*"
					+ "*）。只读，无写副作用。**page/pageSize 为 typed int：非整数 → 真实 HTTP 400「参数类型错误: page/pageSize」**；page "
					+ "缺省 1（<1 钳位 1）；pageSize 缺省 20（**≤0 返回全部满足条件行**）。api_type/status 精确匹配（request/response；suc"
					+ "cess/fail，实体默认 running）；content 对 params 原文 LIKE 模糊；updated 双值日期区间（updated=a&updated=b 或"
					+ " updated[]；yyyy-MM-dd，起 00:00:00 止 23:59:59，服务器时区；**非法/缺失端点按 0 处理使区间失效**）过滤 updated。crea"
					+ "ted 倒序。成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}；行恒 13 键（params/res"
					+ "ult JSON 解析为对象，失败/非对象 → null；runtime 字符串秒；created_date/updated_date 服务器时区格式化）。@Activated"
					+ "(omsqueuelog.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。"
					+ "类级 @ShopLog。",
			operationId = "omsqueuelog.get",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（**typed int**；非整数 → 真实 400「参数类型错误: page」；<1 钳位 1）",
						example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（typed int；非整数 → 真实 400；**≤0 返回全部**）",
						example = "20", schema = @Schema(type = "integer", defaultValue = "20")),
				@Parameter(name = "api_type", in = ParameterIn.QUERY,
						description = "接口方向精确匹配（request=出站请求 / response=入站回调失败记录；空忽略）",
						example = "request", schema = @Schema(type = "string")),
				@Parameter(name = "status", in = ParameterIn.QUERY,
						description = "状态精确匹配（success/fail；实体默认 running；空忽略）",
						example = "success", schema = @Schema(type = "string")),
				@Parameter(name = "content", in = ParameterIn.QUERY,
						description = "内容模糊搜索（对 params 原文 LIKE %值%）",
						example = "trade.create", schema = @Schema(type = "string")),
				@Parameter(name = "updated", in = ParameterIn.QUERY,
						description = "更新时间区间（**双值**：updated=起&updated=止（或 updated[]）；yyyy-MM-dd（起 00:00:00 止 23:59:59，服务器时区）；非法/缺失端点按 0 使区间失效）",
						example = "2026-12-01", schema = @Schema(type = "string")),
				@Parameter(name = "updated[]", in = ParameterIn.QUERY,
						description = "同 updated（数组后缀形态，Spring 绑定到同一 List）",
						example = "2026-12-04", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}（行恒 13 键）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SystemLinkOmsQueueLogSuccessEnvelopeDoc.class,
													SystemLinkOmsQueueLogActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一条出站请求日志（params 系统键+tid）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1001,\"c"
													+ "ompany_id\":1,\"api_type\":\"request\",\"worker\":\"trade.create\",\"params\":{\"tid\":"
													+ "\"7001\",\"method\":\"trade.create\",\"certi_id\":\"cert-001\",\"from_node_id\":\"node-s"
													+ "hop-01\",\"from_api_v\":\"1.0\",\"to_node_id\":\"node-erp-01\",\"timestamp\":\"2026-12-0"
													+ "4 10:00:00\",\"format\":\"json\",\"date\":\"2026-12-04 10:00:00\",\"refresh_time\":\"202"
													+ "6-12-04 10:00:00\",\"v\":\"1.0\",\"app_id\":\"app-001\",\"node_type\":\"ecos.ome\",\"tas"
													+ "k\":\"task-20261204-0001\",\"_id\":\"rel_node-shop-01_trade.create_node-erp-01\",\"sign"
													+ "\":\"A1B2C3D4E5F6\"},\"result\":{\"data\":{\"rsp\":\"succ\"},\"msg_id\":\"msg-20261204-0"
													+ "001\"},\"status\":\"success\",\"runtime\":\"0.125\",\"msg_id\":\"msg-20261204-0001\",\"c"
													+ "reated\":1764892800,\"updated\":1764892800,\"created_date\":\"2026-12-05 08:00:00\",\"up"
													+ "dated_date\":\"2026-12-05 08:00:00\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无日志",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【omsqueuelog.get】\",\"status_code\":500,\"code\":400500}"
													+ "}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400（typed int 绑定失败）：{code:400,msg:\"参数类型错误: page\"} 或 pageSize。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SystemLinkTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map/company_id 无效 → unauthorized=true 包装 "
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "omsqueuelog.get")
	@GetMapping(value = "/omsqueuelog", name = "获取oms通信日志列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getLogList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false, defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false, defaultValue = "20") int pageSize,
			@Parameter(hidden = true) @RequestParam(name = "api_type", required = false) String apiType,
			@Parameter(hidden = true) @RequestParam(name = "status", required = false) String status,
			@Parameter(hidden = true) @RequestParam(name = "content", required = false) String content,
			@Parameter(hidden = true) @RequestParam(name = "updated", required = false) List<String> updated) {
		long companyId = resolveCompanyIdForOmsQueueLog(request);
		int effectivePage = Math.max(1, page);
		Map<String, Object> body = omsQueueLogAdminService.getLogList(
				companyId, effectivePage, pageSize, apiType, status, content, updated);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	private static Map<String, Object> readOperatorClaimsMapOrEmpty(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> map)) {
			return Collections.emptyMap();
		}
		Map<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : map.entrySet()) {
			Object k = e.getKey();
			out.put(k == null ? "" : k.toString(), e.getValue());
		}
		return out;
	}

	private static long parseRequiredPositiveLongClaim(Map<String, Object> claims, String key) {
		Object v = claims.get(key);
		if (v == null) {
			throw new UnauthorizedException("未登录");
		}
		long value;
		if (v instanceof Number n) {
			value = n.longValue();
		} else {
			try {
				value = Long.parseLong(v.toString());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("未登录");
			}
		}
		if (value <= 0) {
			throw new UnauthorizedException("未登录");
		}
		return value;
	}

	private static long resolveCompanyIdForOmsQueueLog(HttpServletRequest request) {
		return parseRequiredPositiveLongClaim(readOperatorClaimsMapOrEmpty(request), "company_id");
	}
}
