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

package cn.shopex.ecshopx.espier.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierExportLogFileDownActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierExportLogFileDownSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierExportLogListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierExportLogListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.espier.service.ExportLogFileDownResult;
import cn.shopex.ecshopx.espier.service.ExportLogFileDownService;
import cn.shopex.ecshopx.espier.service.ExportLogListService;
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
		unauthorized = false,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-导出记录", description = "文件导出记录列表与导出文件下载（espier export log）")
@RestController("espierAdminV1ExportLog")
@RequestMapping("/api/v1/espier/exportlog")
public class ExportLogController {

	private final ExportLogFileDownService exportLogFileDownService;
	private final ExportLogListService exportLogListService;

	public ExportLogController(
			ExportLogFileDownService exportLogFileDownService, ExportLogListService exportLogListService) {
		this.exportLogFileDownService = exportLogFileDownService;
		this.exportLogListService = exportLogListService;
	}

	@Operation(
			summary = "获取文件导出列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException（类级 unauthorized=false），故无包装 401001 形态。"
							+ "company_id/operator_id/operator_type 由 JWT 注入（company_id 缺失 → 422「未登录」/「无法获取公司ID」；"
							+ "operator_type=supplier 时按 supplier_id=operator_id 过滤，否则 supplier_id=0）。"
							+ "query 参数：page 页码（严格整数字面量，可带 +，禁小数/科学计数；缺失/非法/<1 → 422「分页参数错误」）；"
							+ "pageSize 每页条数（同严格解析；缺失/非法/<1/>50 → 422「每页最多查询50条数据」）；"
							+ "export_type 导出类型过滤（**缺失 → 仅查 export_type IS NULL 的记录**；传入则精确匹配，如 items/member/order/right/bspay_withdraw）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count + list（记录行 15 键，按 created DESC；"
							+ "finish_date 按 Asia/Shanghai 格式化，未完成为 null）。"
							+ "副作用：只读分页查询。"
							+ "@Activated(espier.export.loglist) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.export.loglist")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count + list（记录行 15 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 分页参数错误 / 每页最多查询50条数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierExportLogListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierExportLogListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（data.total_count + list）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"log_id\":1,\"company_id\":1,\"file_name\":\"items_20261201_1234.csv\","
															+ "\"file_url\":\"export/csv/items_20261201_1234.csv\",\"export_type\":\"items\","
															+ "\"handle_status\":\"finish\",\"error_msg\":null,\"finish_time\":1700000000,"
															+ "\"finish_date\":\"2023-11-15 06:13:20\",\"distributor_id\":0,\"operator_id\":1,"
															+ "\"created\":1700000000,\"updated\":1700000000,\"merchant_id\":0,\"supplier_id\":0}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无记录（list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "分页参数错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.export.loglist】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException（类级 unauthorized=false），无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
	@Parameter(in = ParameterIn.QUERY, name = "export_type", required = false,
			description = "导出类型过滤（经 request 读取；**缺失 → 仅查 export_type IS NULL 的记录**；传入则精确匹配，如 items/member/order/right/bspay_withdraw）",
			schema = @Schema(type = "string"), example = "items")
	@Activated(routeAlias = "espier.export.loglist")
	@GetMapping(value = "/list", name = "获取文件导出列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getExportLogList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（严格整数字面量，可带 +，禁小数/科学计数；缺失/非法/<1 → 422「分页参数错误」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(description = "每页条数（严格整数字面量；1-50；缺失/非法/<1/>50 → 422「每页最多查询50条数据」）",
					required = true, example = "10", schema = @Schema(type = "string"))
					@RequestParam(value = "pageSize", required = false) String pageSizeRaw) {
		@SuppressWarnings("unchecked")
		Map<String, Object> user =
				(Map<String, Object>) request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		int page = parsePageIndex(pageRaw);
		int pageSize = parsePageSize(pageSizeRaw);
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		Long parsedOpId = EspierAdminJwtControllerSupport.parseLongOrNull(user == null ? null : user.get("operator_id"));
		long operatorId = parsedOpId == null ? 0L : parsedOpId;
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(user.get("operator_type"));
		String exportTypeRaw = request.getParameter("export_type");
		Map<String, Object> data =
				exportLogListService.getExportLogList(companyId, operatorId, operatorType, exportTypeRaw, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parsePageIndex(String raw) {
		long v = parseStrictLongIntLiteral(raw, "分页参数错误");
		if (v < 1L || v > Integer.MAX_VALUE) {
			throw new ResourceException("分页参数错误");
		}
		return (int) v;
	}

	private static int parsePageSize(String raw) {
		long v = parseStrictLongIntLiteral(raw, "每页最多查询50条数据");
		if (v > Integer.MAX_VALUE || v < 1L || v > 50L) {
			throw new ResourceException("每页最多查询50条数据");
		}
		return (int) v;
	}

	private static long parseStrictLongIntLiteral(String raw, String errorMsg) {
		if (raw == null || raw.trim().isEmpty()) {
			throw new ResourceException(errorMsg);
		}
		String t = raw.trim();
		if (t.charAt(0) == '+') {
			t = t.substring(1).trim();
			if (t.isEmpty()) {
				throw new ResourceException(errorMsg);
			}
		}
		if (t.contains(".") || t.toLowerCase().contains("e")) {
			throw new ResourceException(errorMsg);
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new ResourceException(errorMsg);
		}
	}

	/**
	 * 注意：JVM 无按请求粒度的独立内存上限；将完整文件读入内存时，大体积载荷依赖节点堆大小与部署/运维约束，
	 * 超大场景需配合堆、超时与网关限制调优，后续可评估改为流式传输以降低峰值内存。
	 */
	@Operation(
			summary = "文件导出下载",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException（类级 unauthorized=false），故无包装 401001 形态。"
							+ "company_id/operator_id/operator_type 由 JWT 注入（company_id 缺失 → 422「未登录」/「无法获取公司ID」；"
							+ "operator_type=supplier 时按 supplier_id=operator_id 匹配导出记录，否则 supplier_id=0）。"
							+ "query 参数：log_id 导出记录主键（缺失/空白 → 422「缺少文件资源id」；非整数字面量 → 422「资源文件不存在」）。"
							+ "记录按 log_id+company_id+operator_id+supplier_id 匹配，不存在 → 422「资源文件不存在」；"
							+ "file_url 缺失/非法/下载失败/本地读取失败 → 422「文件下载错误，请重新导出」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 csv_data（完整文件 UTF-8 文本）+"
							+ "file_name（yyyyMMddHHmmss + export_type + .csv）。"
							+ "副作用：只读 DB + 远程 HTTPS 下载（默认 TLS + 当前 storage.driver 域名白名单，连接 10s/读取 120s）或本地相对路径读文件；无写库；"
							+ "大文件整体读入内存，超大载荷依赖节点堆与网关限制。"
							+ "@Activated(espier.export.file.down) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。"
							+ "operationId 用路径派生 espier.exportlog.file.down（与 /exportCsvData 的 @Activated alias 同名，避免全量 spec 重复）。",
			operationId = "espier.exportlog.file.down")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 csv_data + file_name。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 缺少文件资源id /"
								+ " 资源文件不存在 / 文件下载错误，请重新导出）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierExportLogFileDownSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierExportLogFileDownActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "下载成功（data.csv_data + file_name）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"csv_data\":\"管理分类,商品名称,SPU编码\\n默认分类,测试商品,SPU001\\n\","
															+ "\"file_name\":\"20261201085500items.csv\"}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "导出记录不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"资源文件不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-download",
											summary = "文件下载失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"文件下载错误，请重新导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.export.file.down】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException（类级 unauthorized=false），无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/存储异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.export.file.down")
	@GetMapping(value = "/file/down", name = "文件导出下载")
	public ResponseEntity<ApiResult<Map<String, Object>>> fileDown(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "导出记录主键 log_id（整数字面量；缺失/空白 → 422「缺少文件资源id」；非整数 → 422「资源文件不存在」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@RequestParam(value = "log_id", required = false) String logIdRaw) {
		@SuppressWarnings("unchecked")
		Map<String, Object> user =
				(Map<String, Object>) request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		Long parsedOpId = EspierAdminJwtControllerSupport.parseLongOrNull(user == null ? null : user.get("operator_id"));
		long operatorId = parsedOpId == null ? 0L : parsedOpId;
		String operatorType =
				user == null ? "" : EspierAdminJwtControllerSupport.optionalTrimmedString(user.get("operator_type"));
		ExportLogFileDownResult result =
				exportLogFileDownService.fileDown(logIdRaw, companyId, operatorId, operatorType);
		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("csv_data", result.csvData());
		payload.put("file_name", result.fileName());
		return ResponseEntity.ok(ApiResult.ok(payload));
	}
}
