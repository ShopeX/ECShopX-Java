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

package cn.shopex.ecshopx.chinaumspay.api.admin.v1;

import cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc.ChinaumsAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc.ChinaumsAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc.ChinaumsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc.ChinaumsDivisionDetailExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc.ChinaumsDivisionDetailListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc.ChinaumsDivisionErrorLogListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc.ChinaumsDivisionExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc.ChinaumsDivisionListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc.ChinaumsDivisionResubmitSuccessEnvelopeDoc;
import cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc.ChinaumsForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc.ChinaumsServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.chinaumspay.service.DivisionErrorLogListService;
import cn.shopex.ecshopx.chinaumspay.service.DivisionErrorLogResubmitService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.chinaumspay.service.divisiondetail.DivisionDetailExportFilter;
import cn.shopex.ecshopx.chinaumspay.service.divisiondetail.DivisionDetailExportFilterBuilder;
import cn.shopex.ecshopx.chinaumspay.service.divisiondetail.DivisionDetailExportSubmitService;
import cn.shopex.ecshopx.chinaumspay.service.divisiondetail.DivisionDetailListService;
import cn.shopex.ecshopx.chinaumspay.service.divisionlist.DivisionListExportFilter;
import cn.shopex.ecshopx.chinaumspay.service.divisionlist.DivisionListExportFilterBuilder;
import cn.shopex.ecshopx.chinaumspay.service.divisionlist.DivisionListExportSubmitService;
import cn.shopex.ecshopx.chinaumspay.service.divisionlist.DivisionListService;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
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
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Chinaums 银联商务分账（管理端）", description = "银联商务分账单/明细/失败日志的查询、导出与重试")
@AdminAuth
@ShopLog
@RestController("chinaumsDivisionAdminV1")
@RequestMapping("/api/v1")
public class DivisionController {

	private final CompanysActivationService companysActivationService;
	private final DivisionErrorLogResubmitService divisionErrorLogResubmitService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;
	private final DivisionDetailExportFilterBuilder divisionDetailExportFilterBuilder;
	private final DivisionDetailExportSubmitService divisionDetailExportSubmitService;
	private final DivisionDetailListService divisionDetailListService;
	private final DivisionListExportFilterBuilder divisionListExportFilterBuilder;
	private final DivisionListExportSubmitService divisionListExportSubmitService;
	private final DivisionListService divisionListService;
	private final DivisionErrorLogListService divisionErrorLogListService;

	public DivisionController(
			CompanysActivationService companysActivationService,
			DivisionErrorLogResubmitService divisionErrorLogResubmitService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper,
			DivisionDetailExportFilterBuilder divisionDetailExportFilterBuilder,
			DivisionDetailExportSubmitService divisionDetailExportSubmitService,
			DivisionDetailListService divisionDetailListService,
			DivisionListExportFilterBuilder divisionListExportFilterBuilder,
			DivisionListExportSubmitService divisionListExportSubmitService,
			DivisionListService divisionListService,
			DivisionErrorLogListService divisionErrorLogListService) {
		this.companysActivationService = companysActivationService;
		this.divisionErrorLogResubmitService = divisionErrorLogResubmitService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
		this.divisionDetailExportFilterBuilder = divisionDetailExportFilterBuilder;
		this.divisionDetailExportSubmitService = divisionDetailExportSubmitService;
		this.divisionDetailListService = divisionDetailListService;
		this.divisionListExportFilterBuilder = divisionListExportFilterBuilder;
		this.divisionListExportSubmitService = divisionListExportSubmitService;
		this.divisionListService = divisionListService;
		this.divisionErrorLogListService = divisionErrorLogListService;
	}

	@Operation(
			summary = "获取分账单列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失按「未登录」**HTTP 401 plain**——"
							+ "本方法无 Dingo 注解，原文案透出）；JWT company_id 缺失/≤0 报「未激活」、"
							+ "公司查无/被禁用报「未激活或者被禁止登入」（均 **HTTP 403 plain**）。"
							+ " 过滤（@RequestParam 全可选）：back_status 非空即精确匹配（字符串列：0 未处理 / 1 处理中 /"
							+ " 2 成功 / 3 部分成功 / 4 失败；原样不 trim）；time_start_begin/time_start_end"
							+ " 须同时非空才生效，trim 后原样与 create_time（Unix 秒整型列）比较，无格式校验；"
							+ "distributor JWT 自动限定 distributor_id=JWT 值（其余类型公司维度全量）。"
							+ " 分页：page 缺省/＜1 归 1；pageSize 缺省/＜1 归 20（无上限）；page_size 优先于 pageSize；"
							+ "非整数绑定失败 → HTTP 400「参数类型错误: {name}」。"
							+ " data={total_count,list:[行 12 键]}（顶层无 code/msg 包装）；id 倒序；"
							+ "total_fee/actual_fee 为字符串列原样输出；无匹配 {total_count:0,list:[]}。只读无副作用。",
			operationId = "division.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：顶层 {data:{total_count,list}}（无 code/msg）；行 12 键见"
								+ " ChinaumsDivisionListRow；本方法业务失败不走 200（无 Dingo 注解）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsDivisionListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 条回盘成功流水（行 12 键全量）",
											value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"company_id\":1,"
															+ "\"distributor_id\":0,\"total_fee\":\"100\",\"actual_fee\":\"100\","
															+ "\"commission_rate_fee\":1,\"division_fee\":10,"
															+ "\"backsucc_fee\":10,\"rate_fee\":0,\"back_status\":\"2\","
															+ "\"create_time\":1700000000,\"update_time\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配",
											value = "{\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"分页参数类型绑定失败（MethodArgumentTypeMismatchException）：HTTP 400"
								+ " ApiResult.fail(400, \"参数类型错误: {name}\")（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-page",
												summary = "page 非整数（code 为 400，schema 同 plain code/msg 形态）",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失（无 Dingo 注解）"
								+ " → HTTP 401 plain ApiResult.fail(401, \"未登录\")（原文案透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ChinaumsAuthFailDingoEnvelopeDoc.class,
													ChinaumsAuthFailPlainEnvelopeDoc.class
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
											summary = "控制器未登录（plain，原文案）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"HTTP 403 plain 两来源：拦截器激活/权限校验失败；业务「未激活」/「未激活或者被禁止登入」"
								+ "（ForbiddenException 无 Dingo 注解 → ApiResult.fail(403, msg)，NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsForbiddenPlainEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "forbidden-inactive",
											summary = "JWT company_id 缺失/≤0（业务）",
											value = "{\"code\":403,\"msg\":\"未激活\"}"),
									@ExampleObject(
											name = "forbidden-disabled",
											summary = "公司查无/被禁用（业务）",
											value = "{\"code\":403,\"msg\":\"未激活或者被禁止登入\"}"),
									@ExampleObject(
											name = "forbidden-route",
											summary = "路由权限不足（拦截器）",
											value = "{\"code\":403,\"msg\":\"您没有操作权限【division.list】\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JWT company_id/distributor_id 非数字（toLong 抛 NumberFormatException）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "division.list")
	@GetMapping(value = "/division/list", name = "获取分账单列表")
	public ResponseEntity<Map<String, Object>> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "回盘状态（非空即精确匹配，原样不 trim：0 未处理 / 1 处理中 / 2 成功 / 3 部分成功 / 4 失败）",
					example = "2")
					@RequestParam(required = false) String back_status,
			@Parameter(description = "创建时间下界（Unix 秒字符串；须与 time_start_end 同时非空才生效；原样与 create_time 整型列比较）",
					example = "1700000000")
					@RequestParam(required = false) String time_start_begin,
			@Parameter(description = "创建时间上界（Unix 秒字符串；须与 time_start_begin 同时非空才生效）", example = "1700086400")
					@RequestParam(required = false) String time_start_end,
			@Parameter(description = "页码（缺省/＜1 归 1；非整数 HTTP 400）", example = "1")
					@RequestParam(required = false) Integer page,
			@Parameter(description = "每页条数（缺省/＜1 归 20，无上限；page_size 优先于本参数；非整数 HTTP 400）", example = "20")
					@RequestParam(name = "pageSize", required = false) Integer pageSize,
			@Parameter(description = "每页条数别名（**优先于 pageSize**；缺省/＜1 归 20；非整数 HTTP 400）", example = "20")
					@RequestParam(name = "page_size", required = false) Integer page_size) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);

		Integer effectivePageSize = page_size != null ? page_size : pageSize;
		Map<String, Object> body = divisionListService.query(user, back_status, time_start_begin, time_start_end, page,
				effectivePageSize);
		return ResponseEntity.ok(Map.of("data", body));
	}

	@Operation(
			summary = "获取分账单详情列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失按「未登录」**HTTP 401 plain**——"
							+ "本方法无 Dingo 注解，原文案透出）；JWT company_id 缺失/≤0 报「未激活」、"
							+ "公司查无/被禁用报「未激活或者被禁止登入」（ForbiddenException 无 Dingo 注解 → "
							+ "**HTTP 403 plain** ApiResult.fail(403, msg)，与导出方法的 200+403 不同）。"
							+ " 过滤（@RequestParam 全可选）：division_id/order_id trim 后解析 Long，非数字静默忽略；"
							+ "time_start_begin/time_start_end 须同时非空才生效，trim 后原样与 create_time"
							+ "（Unix 秒整型列）比较，无格式校验；distributor JWT 自动限定 distributor_id=JWT 值。"
							+ " 分页：page 缺省/＜1 归 1；pageSize 缺省/＜1 归 20（**无上限**）；"
							+ "page_size 与 pageSize 双别名，**page_size 优先**；非整数绑定失败 → HTTP 400"
							+ "「参数类型错误: {name}」。"
							+ " data={total_count,list:[行 12 键]}（顶层无 code/msg 包装）；id 倒序；"
							+ "total_fee/actual_fee 为字符串列原样输出；无匹配 {total_count:0,list:[]}。只读无副作用。",
			operationId = "division.detail.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：顶层 {data:{total_count,list}}（无 code/msg）；行 12 键见"
								+ " ChinaumsDivisionDetailListRow；本方法业务失败不走 200（无 Dingo 注解）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsDivisionDetailListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 条明细（行 12 键全量）",
											value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"company_id\":1,"
															+ "\"division_id\":1,\"order_id\":1001,\"distributor_id\":0,"
															+ "\"total_fee\":\"100\",\"actual_fee\":\"100\","
															+ "\"commission_rate\":0.006,\"commission_rate_fee\":1,"
															+ "\"division_fee\":10,\"create_time\":1700000000,"
															+ "\"update_time\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配",
											value = "{\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"分页参数类型绑定失败（MethodArgumentTypeMismatchException）：HTTP 400"
								+ " ApiResult.fail(400, \"参数类型错误: {name}\")（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-page",
												summary = "page 非整数（code 为 400，schema 同 plain code/msg 形态）",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失（无 Dingo 注解）"
								+ " → HTTP 401 plain ApiResult.fail(401, \"未登录\")（原文案透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ChinaumsAuthFailDingoEnvelopeDoc.class,
													ChinaumsAuthFailPlainEnvelopeDoc.class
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
											summary = "控制器未登录（plain，原文案）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"HTTP 403 plain 两来源：拦截器激活/权限校验失败；业务「未激活」/「未激活或者被禁止登入」"
								+ "（ForbiddenException 无 Dingo 注解 → ApiResult.fail(403, msg)，NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsForbiddenPlainEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "forbidden-inactive",
											summary = "JWT company_id 缺失/≤0（业务）",
											value = "{\"code\":403,\"msg\":\"未激活\"}"),
									@ExampleObject(
											name = "forbidden-disabled",
											summary = "公司查无/被禁用（业务）",
											value = "{\"code\":403,\"msg\":\"未激活或者被禁止登入\"}"),
									@ExampleObject(
											name = "forbidden-route",
											summary = "路由权限不足（拦截器）",
											value = "{\"code\":403,\"msg\":\"您没有操作权限【division.detail.list】\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JWT company_id/distributor_id 非数字（toLong 抛 NumberFormatException）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "division.detail.list")
	@GetMapping(value = "/division/detail/list", name = "获取分账单详情列表")
	public ResponseEntity<Map<String, Object>> getDetailList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "分账单 id（trim 后解析 Long 精确匹配；非数字静默忽略）", example = "1")
					@RequestParam(required = false) String division_id,
			@Parameter(description = "订单 id（trim 后解析 Long 精确匹配；非数字静默忽略）", example = "1001")
					@RequestParam(required = false) String order_id,
			@Parameter(description = "创建时间下界（Unix 秒字符串；须与 time_start_end 同时非空才生效；原样与 create_time 整型列比较）",
					example = "1700000000")
					@RequestParam(required = false) String time_start_begin,
			@Parameter(description = "创建时间上界（Unix 秒字符串；须与 time_start_begin 同时非空才生效）", example = "1700086400")
					@RequestParam(required = false) String time_start_end,
			@Parameter(description = "页码（缺省/＜1 归 1；非整数 HTTP 400）", example = "1")
					@RequestParam(required = false) Integer page,
			@Parameter(description = "每页条数（缺省/＜1 归 20，无上限；page_size 优先于本参数；非整数 HTTP 400）", example = "20")
					@RequestParam(name = "pageSize", required = false) Integer pageSize,
			@Parameter(description = "每页条数别名（**优先于 pageSize**；缺省/＜1 归 20；非整数 HTTP 400）", example = "20")
					@RequestParam(name = "page_size", required = false) Integer page_size) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);

		Integer effectivePageSize = page_size != null ? page_size : pageSize;
		Map<String, Object> body = divisionDetailListService.query(user, division_id, order_id, time_start_begin,
				time_start_end, page, effectivePageSize);
		return ResponseEntity.ok(Map.of("data", body));
	}

	@Operation(
			summary = "获取分账失败列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失按「未登录」**HTTP 401 plain**——"
							+ "本方法无 Dingo 注解，原文案透出）；JWT company_id 缺失/≤0 报「未激活」、"
							+ "公司查无/被禁用报「未激活或者被禁止登入」（均 **HTTP 403 plain**）。"
							+ " 过滤（@RequestParam 全可选）：status **精确字面匹配** waiting→is_resubmit=2 等待执行 /"
							+ " is_resubmit→1 已提交 / not→0 未提交（其他值不过滤）；order_id trim 后非空非\"0\"才生效"
							+ "（原样字符串与 order_id 列比较，不解析）；time_start_begin/time_start_end 须同时非空才生效，"
							+ "各自解析整数 Unix 秒（**非数字静默忽略该边界**）比对 create_time；"
							+ "distributor JWT 自动限定 distributor_id=JWT 值。"
							+ " 分页：page 缺省/＜1 归 1；pageSize 缺省/＜1 归 20（无上限）；page_size 优先于 pageSize；"
							+ "非整数绑定失败 → HTTP 400「参数类型错误: {name}」。"
							+ " data={total_count,list:[行 12 键]}（顶层无 code/msg 包装）；id 倒序；"
							+ "error_code=库 error_desc 原值，error_desc=11 个已知错误码的中文映射（未命中原样）。只读无副作用。",
			operationId = "division.errorlog.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：顶层 {data:{total_count,list}}（无 code/msg）；行 12 键见"
								+ " ChinaumsDivisionErrorLogListRow；本方法业务失败不走 200（无 Dingo 注解）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsDivisionErrorLogListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 条失败日志（行 12 键全量；NOT_ENOUGH → 余额不足）",
											value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"company_id\":1,"
															+ "\"division_id\":1,\"upload_detail_id\":1,\"type\":\"division\","
															+ "\"distributor_id\":0,\"status\":\"4\",\"is_resubmit\":0,"
															+ "\"create_time\":1700000000,\"update_time\":1700000000,"
															+ "\"error_code\":\"NOT_ENOUGH\",\"error_desc\":\"余额不足\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配",
											value = "{\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"分页参数类型绑定失败（MethodArgumentTypeMismatchException）：HTTP 400"
								+ " ApiResult.fail(400, \"参数类型错误: {name}\")（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-page",
												summary = "page 非整数（code 为 400，schema 同 plain code/msg 形态）",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失（无 Dingo 注解）"
								+ " → HTTP 401 plain ApiResult.fail(401, \"未登录\")（原文案透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ChinaumsAuthFailDingoEnvelopeDoc.class,
													ChinaumsAuthFailPlainEnvelopeDoc.class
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
											summary = "控制器未登录（plain，原文案）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"HTTP 403 plain 两来源：拦截器激活/权限校验失败；业务「未激活」/「未激活或者被禁止登入」"
								+ "（ForbiddenException 无 Dingo 注解 → ApiResult.fail(403, msg)，NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsForbiddenPlainEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "forbidden-inactive",
											summary = "JWT company_id 缺失/≤0（业务）",
											value = "{\"code\":403,\"msg\":\"未激活\"}"),
									@ExampleObject(
											name = "forbidden-disabled",
											summary = "公司查无/被禁用（业务）",
											value = "{\"code\":403,\"msg\":\"未激活或者被禁止登入\"}"),
									@ExampleObject(
											name = "forbidden-route",
											summary = "路由权限不足（拦截器）",
											value = "{\"code\":403,\"msg\":\"您没有操作权限【division.errorlog.list】\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JWT company_id/distributor_id 非数字（toLong 抛 NumberFormatException）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "division.errorlog.list")
	@GetMapping(value = "/division/errorlog/list", name = "获取分账失败列表")
	public ResponseEntity<Map<String, Object>> errorlogList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "重提状态过滤（精确字面：waiting=2 等待执行 / is_resubmit=1 已提交 / not=0 未提交；其他值不过滤）",
					example = "waiting")
					@RequestParam(required = false) String status,
			@Parameter(description = "订单 id（trim 后非空非\"0\"才生效；原样字符串精确匹配，不解析数字）", example = "1001")
					@RequestParam(required = false) String order_id,
			@Parameter(description = "创建时间下界（Unix 秒整数字符串；须与 time_start_end 同时非空才生效；非数字静默忽略该边界）",
					example = "1700000000")
					@RequestParam(required = false) String time_start_begin,
			@Parameter(description = "创建时间上界（Unix 秒整数字符串；须与 time_start_begin 同时非空才生效；非数字静默忽略该边界）",
					example = "1700086400")
					@RequestParam(required = false) String time_start_end,
			@Parameter(description = "页码（缺省/＜1 归 1；非整数 HTTP 400）", example = "1")
					@RequestParam(required = false) Integer page,
			@Parameter(description = "每页条数（缺省/＜1 归 20，无上限；page_size 优先于本参数；非整数 HTTP 400）", example = "20")
					@RequestParam(name = "pageSize", required = false) Integer pageSize,
			@Parameter(description = "每页条数别名（**优先于 pageSize**；缺省/＜1 归 20；非整数 HTTP 400）", example = "20")
					@RequestParam(name = "page_size", required = false) Integer page_size) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);

		Integer effectivePageSize = page_size != null ? page_size : pageSize;
		Map<String, Object> body = divisionErrorLogListService.query(user, status, order_id, time_start_begin,
				time_start_end, page, effectivePageSize);
		return ResponseEntity.ok(Map.of("data", body));
	}

	@Operation(
			summary = "分账失败重试",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失按「未登录」**HTTP 401 plain**——"
							+ "本方法 Dingo 注解未开 unauthorized，原文案透出）；JWT company_id 缺失/≤0 报「未激活」、"
							+ "公司查无/被禁用报「未激活或者被禁止登入」（均 **HTTP 200 + data.status_code=403**）。"
							+ " 路径 id：trim 后解析 Long（**非数字/空按 -1 处理** → 查无记录，不报参数错误）；"
							+ "按 company_id+id 查 chinaumspay_division_error_log，查无报「查询数据失败，请稍后重试」；"
							+ "is_resubmit 非 0（已提交/等待执行）报「不需要重新提交，请稍后重试」（均 HTTP 200+422，"
							+ "由 bundle 内 DivisionControllerResourceExceptionAdvice 写出）。"
							+ " 副作用：置 is_resubmit=2 等待执行（实际重提由定时任务异步执行，本请求不调银联）；"
							+ "写操作日志 operator_logs（log_type=operator，operator_name=分账失败日志重新提交，"
							+ "含 X-Forwarded-For 首段 IP；写日志失败静默忽略）。"
							+ " 成功 ApiResult data={status:更新行数}（正常 1，并发下可 0）。",
			operationId = "division.errorlog.resubmit")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:更新行数}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（查询数据失败，请稍后重试 /"
								+ " 不需要重新提交，请稍后重试）或 403（未激活 / 未激活或者被禁止登入）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ChinaumsDivisionResubmitSuccessEnvelopeDoc.class,
													ChinaumsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "重试受理成功（is_resubmit 0→2）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":1}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "记录不存在/id 非数字（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"查询数据失败，请稍后重试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-repeat",
											summary = "已提交/等待执行（不可重复重试）",
											value = "{\"data\":{\"message\":\"不需要重新提交，请稍后重试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-inactive",
											summary = "公司未激活/被禁用（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失（unauthorized 默认 false）"
								+ " → HTTP 401 plain ApiResult.fail(401, \"未登录\")（原文案透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ChinaumsAuthFailDingoEnvelopeDoc.class,
													ChinaumsAuthFailPlainEnvelopeDoc.class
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
											summary = "控制器未登录（plain，原文案）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。业务「未激活」不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【division.errorlog.resubmit】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JWT company_id/operator_id/merchant_id 非数字（toLong/Long.parseLong 抛 NumberFormatException）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO_FIXED)
	@Activated(routeAlias = "division.errorlog.resubmit")
	@PutMapping(value = "/division/errorlog/resubmit/{id}", name = "分账失败重试")
	public ResponseEntity<ApiResult<Map<String, Object>>> errrorlogResubmit(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "错误日志 id（trim 后解析 Long；非数字/空按 -1 → 查无记录报「查询数据失败，请稍后重试」）",
					required = true, example = "1")
					@PathVariable("id") String id) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);

		Map<String, Object> data = divisionErrorLogResubmitService.resubmit(companyId, id);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/division/errorlog/resubmit/" + id);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(Map.of("id", id)));
		} catch (Exception e) {
			logCtx.put("params", Map.of("id", id).toString());
		}
		logCtx.put("operator_name", "分账失败日志重新提交");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			operatorLogsWriteService.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "分账单导出",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失按「未登录」**HTTP 401 plain**——"
							+ "本方法 Dingo 注解未开 unauthorized，原文案透出）；JWT company_id 缺失/≤0 报「未激活」、"
							+ "公司查无/被禁用报「未激活或者被禁止登入」（均 **HTTP 200 + data.status_code=403**）。"
							+ " 过滤（@RequestParam 全可选）：back_status 非空即精确匹配（字符串列：0 未处理 / 1 处理中 /"
							+ " 2 成功 / 3 部分成功 / 4 失败；**原样不 trim**）；time_start_begin/time_start_end"
							+ " 须同时非空才生效，trim 后原样与 create_time（Unix 秒整型列）比较，无格式校验；"
							+ "distributor JWT 自动限定 distributor_id=JWT 值（其余类型公司维度全量）。"
							+ " 匹配数 0 报「导出有误,暂无数据导出」（HTTP 200+422，由 bundle 内"
							+ " DivisionControllerResourceExceptionAdvice 写出）；无条数上限。"
							+ " 副作用：默认异步 dispatch EXPORT_FILE_JOB_CHINAUMS_DIVISION"
							+ "（job:166:EspierBundle\\Jobs\\ExportFileJob，ASYNC，Redis slow 队列，与明细导出共用 job 名、"
							+ "payload type 区分）；配置 chinaums.cron.division-list-export.sync-inline=true 时改为同步生成 CSV。"
							+ "文件不在本响应返回。成功顶层仅 {data:{status:true}}（**无 code/msg 包装**）。",
			operationId = "division.exportdata")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：顶层 {data:{status:true}}（无 code/msg）；业务失败也走 HTTP 200："
								+ "data.status_code=422（导出有误,暂无数据导出）或 403（未激活 / 未激活或者被禁止登入）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ChinaumsDivisionExportSuccessEnvelopeDoc.class,
													ChinaumsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务受理成功",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "无匹配数据（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-inactive",
											summary = "公司未激活/被禁用（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失（unauthorized 默认 false）"
								+ " → HTTP 401 plain ApiResult.fail(401, \"未登录\")（原文案透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ChinaumsAuthFailDingoEnvelopeDoc.class,
													ChinaumsAuthFailPlainEnvelopeDoc.class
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
											summary = "控制器未登录（plain，原文案）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。业务「未激活」不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【division.exportdata】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JWT company_id/operator_id/distributor_id 非数字（toLong 抛 NumberFormatException）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO_FIXED)
	@Activated(routeAlias = "division.exportdata")
	@GetMapping(value = "/division/exportdata", name = "分账单导出")
	public ResponseEntity<Map<String, Object>> exportDivisionData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "回盘状态（非空即精确匹配，原样不 trim：0 未处理 / 1 处理中 / 2 成功 / 3 部分成功 / 4 失败）",
					example = "2")
					@RequestParam(required = false) String back_status,
			@Parameter(description = "创建时间下界（Unix 秒字符串；须与 time_start_end 同时非空才生效；原样与 create_time 整型列比较）",
					example = "1700000000")
					@RequestParam(required = false) String time_start_begin,
			@Parameter(description = "创建时间上界（Unix 秒字符串；须与 time_start_begin 同时非空才生效）", example = "1700086400")
					@RequestParam(required = false) String time_start_end) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);

		DivisionListExportFilter filter = divisionListExportFilterBuilder.build(user, back_status, time_start_begin,
				time_start_end);
		long operatorId = toLong(user.get("operator_id"));
		divisionListExportSubmitService.submit(filter, operatorId);

		return ResponseEntity.ok(Map.of("data", Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "分账单明细导出",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失按「未登录」**HTTP 401 plain**——"
							+ "本方法 Dingo 注解未开 unauthorized，原文案透出）；JWT company_id 缺失/≤0 报「未激活」、"
							+ "公司查无/被禁用报「未激活或者被禁止登入」（均 ForbiddenException → **HTTP 200 + "
							+ "data.status_code=403**）。"
							+ " 过滤（@RequestParam 全可选）：division_id/order_id trim 后解析 Long，"
							+ "**非数字静默忽略**（不报错、不过滤）；time_start_begin/time_start_end **须同时非空才生效**，"
							+ "trim 后原样与 create_time（Unix 秒整型列）比较，无格式校验；"
							+ "distributor JWT 自动限定 distributor_id=JWT 值（其余类型公司维度全量）。"
							+ " 匹配数 0 报「导出有误,暂无数据导出」（HTTP 200+422，由 bundle 内"
							+ " DivisionControllerResourceExceptionAdvice 最高优先级写出）；无条数上限。"
							+ " 副作用：默认异步 dispatch EXPORT_FILE_JOB_CHINAUMS_DIVISION"
							+ "（job:166:EspierBundle\\Jobs\\ExportFileJob，ASYNC，Redis slow 队列）；"
							+ "配置 chinaums.cron.division-detail-export.sync-inline=true 时改为同步生成 CSV。"
							+ "文件不在本响应返回。成功顶层仅 {data:{status:true}}（**无 code/msg 包装**）。",
			operationId = "division.detail.exportdata")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：顶层 {data:{status:true}}（无 code/msg）；业务失败也走 HTTP 200："
								+ "data.status_code=422（导出有误,暂无数据导出）或 403（未激活 / 未激活或者被禁止登入）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ChinaumsDivisionDetailExportSuccessEnvelopeDoc.class,
													ChinaumsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务受理成功",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "无匹配数据（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-inactive",
											summary = "公司未激活/被禁用（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失（unauthorized 默认 false）"
								+ " → HTTP 401 plain ApiResult.fail(401, \"未登录\")（原文案透出，无 401001 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ChinaumsAuthFailDingoEnvelopeDoc.class,
													ChinaumsAuthFailPlainEnvelopeDoc.class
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
											summary = "控制器未登录（plain，原文案）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。业务「未激活」不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【division.detail.exportdata】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JWT company_id/operator_id/distributor_id 非数字（toLong 抛 NumberFormatException）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ChinaumsServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO_FIXED)
	@Activated(routeAlias = "division.detail.exportdata")
	@GetMapping(value = "/division/detail/exportdata", name = "分账单明细导出")
	public ResponseEntity<Map<String, Object>> exportDivisionDetailData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "分账单 id（trim 后解析 Long 精确匹配；非数字静默忽略）", example = "1")
					@RequestParam(required = false) String division_id,
			@Parameter(description = "订单 id（trim 后解析 Long 精确匹配；非数字静默忽略）", example = "1001")
					@RequestParam(required = false) String order_id,
			@Parameter(description = "创建时间下界（Unix 秒字符串；须与 time_start_end 同时非空才生效；原样与 create_time 整型列比较）",
					example = "1700000000")
					@RequestParam(required = false) String time_start_begin,
			@Parameter(description = "创建时间上界（Unix 秒字符串；须与 time_start_begin 同时非空才生效）", example = "1700086400")
					@RequestParam(required = false) String time_start_end) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);

		DivisionDetailExportFilter filter = divisionDetailExportFilterBuilder.build(user, division_id, order_id,
				time_start_begin, time_start_end);
		long operatorId = toLong(ud.get("operator_id"));
		divisionDetailExportSubmitService.submit(filter, operatorId);

		return ResponseEntity.ok(Map.of("data", Map.of("status", Boolean.TRUE)));
	}

	private static long toLong(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}
}
