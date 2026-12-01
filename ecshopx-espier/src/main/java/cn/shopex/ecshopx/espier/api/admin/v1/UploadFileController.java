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
import cn.shopex.ecshopx.common.web.ActivatedRequestAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierUploadErrorFileExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierUploadErrorFileExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierUploadFileActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierUploadFileBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierUploadFileSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierUploadFilesListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierUploadFilesListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierUploadTemplateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierUploadTemplateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.espier.service.UploadFileService;
import cn.shopex.ecshopx.espier.service.upload.EspierUploadShouldQueueParser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-上传文件管理", description = "批量上传/上传记录列表/模板与错误文件导出（espier upload file）")
@RestController("espierAdminV1UploadFile")
@RequestMapping("/api/v1/espier")
public class UploadFileController {

	private final UploadFileService uploadFileService;
	private final Environment environment;

	public UploadFileController(UploadFileService uploadFileService, Environment environment) {
		this.uploadFileService = uploadFileService;
		this.environment = environment;
	}

	@Operation(
			summary = "上传文件",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id/operator_id/operator_type 由 JWT 注入"
							+ "（company_id 缺失 → 422「未登录」/「无法获取公司ID」）；supplier 操作员的 supplier_id=operator_id。"
							+ "multipart/form-data：file 文件 part + 字段 file_type（必填，30 个注册类型）/distributor_id（缺省 0，Activated 选店属性优先）/"
							+ "should_queue（缺省 1，仅 \"0\" 为 false，local profile 强制 false）/relation_id（缺省 0）；字段亦可以 query 传递。"
							+ "employee_purchase_activity_items/_sort：relation_id 必填 >0（否则 400「关联id不能为空」；活动不存在 → 「内购活动不存在」），"
							+ "distributor_id 改用 JWT 值。distributor_id 非法 → 400「distributor_id 格式错误」。"
							+ "校验失败均 BadRequestException（类级 DINGO_400 → **HTTP 仍 200** + data.status_code=400）：file_type 必填 / 上传文件内容必填 /"
							+ " 不支持的 file_type: {t} / 上传文件大小超出限制 / 文件读取失败 / 各处理器扩展名校验（如「活动商品信息上传只支持Excel文件格式(xlsx)」）/ "
							+ "头部标题或Excel解析错误 / 每次最多上传500个商品...请减少后再提交 / 货号不能为空...请检查数据；存储写入失败 → 422「上传失败」。"
							+ "**成功响应非标准 ApiResult：直接 {\"data\":result}，无 code/msg 键**，data 双形态："
							+ "purchase_goods/discount_goods/marketing_goods 同步解析 {succ,invalid,fail}（不落上传记录；succ=模板列+DB 富化键，fail={item_bn,item_name}，invalid 恒 []）；"
							+ "其余类型落上传记录行（handle_status=wait 等 21 键 + operator_type），should_queue=true 提交后置异步任务，否则内联异步执行。"
							+ "副作用（事务）：同步形态只读解析 + 商品查询；异步形态写导入文件到对象存储 + INSERT 上传记录（+relation_id 回写）+ 异步任务/内联处理。"
							+ "@Activated(espier.upload) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.upload",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "上传文件 multipart 入参（file 文件 part 与 file_type 必填；distributor_id/should_queue/relation_id 可选；字段亦可以 query 传递）",
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema = @Schema(implementation = EspierUploadFileBodyDoc.class))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":result}（**无 code/msg 外层**）——同步形态 {succ,invalid,fail} 或上传记录行（handle_status=wait）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：400（file_type 必填 / 关联id不能为空 / 内购活动不存在 /"
								+ " 上传文件内容必填 / 不支持的 file_type: {t} / distributor_id 格式错误 / 上传文件大小超出限制 / 文件读取失败 / 处理器扩展名校验 /"
								+ " 头部标题或Excel解析错误 / 每次最多上传500个商品...请减少后再提交 / 货号不能为空...请检查数据）、422（未登录 / 无法获取公司ID / 上传失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierUploadFileSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierUploadFileActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-async-row",
											summary = "异步/内联形态：上传记录行（normal_goods 等）",
											value =
													"{\"data\":{\"id\":\"1\",\"company_id\":\"1\",\"operator_id\":\"1\",\"supplier_id\":0,"
															+ "\"file_name\":\"goods.xlsx\",\"file_type\":\"normal_goods\",\"file_size\":10240,"
															+ "\"file_size_format\":\"10KB\",\"handle_status\":\"wait\",\"handle_line_num\":0,"
															+ "\"finish_time\":null,\"finish_date\":null,\"handle_message\":null,"
															+ "\"created\":1764500000,\"created_date\":\"2026-12-01 12:00:00\",\"updated\":1764500000,"
															+ "\"distributor_id\":0,\"relation_id\":0,\"left_job_num\":1,\"merchant_id\":\"0\","
															+ "\"operator_type\":\"admin\"}}"),
									@ExampleObject(
											name = "success-sync",
											summary = "同步形态：purchase_goods/discount_goods/marketing_goods 解析结果",
											value =
													"{\"data\":{\"succ\":[{\"item_bn\":\"BN001\",\"item_name\":\"示例商品\",\"limit_num\":\"2\","
															+ "\"limit_fee\":\"100\",\"sort\":0,\"item_id\":\"1001\",\"itemId\":\"1001\","
															+ "\"default_item_id\":\"1001\",\"pics\":[],\"market_price\":\"1990\",\"itemName\":\"示例商品\","
															+ "\"item_type\":\"normal\",\"nospec\":true,\"store\":100,\"price\":990}],"
															+ "\"invalid\":[],\"fail\":[{\"item_bn\":\"BN404\",\"item_name\":\"未知商品\"}]}}"),
									@ExampleObject(
											name = "fail-file-type",
											summary = "file_type 缺失（嵌入 400，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"file_type 必填\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-relation",
											summary = "内购类型缺 relation_id（嵌入 400）",
											value = "{\"data\":{\"message\":\"关联id不能为空\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-row-limit",
											summary = "同步解析超 500 行（嵌入 400）",
											value = "{\"data\":{\"message\":\"每次最多上传500个商品...请减少后再提交\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-storage",
											summary = "导入文件存储写入失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"上传失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.upload】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；其它未捕获运行时异常也走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.upload")
	@PostMapping(
			value = "/upload_file",
			produces = MediaType.APPLICATION_JSON_VALUE,
			name = "上传文件")
	public ResponseEntity<Map<String, Object>> handleUploadFile(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "file", required = false) MultipartFile file,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "file_type", required = false) String fileType,
			@Parameter(hidden = true) @RequestParam(value = "should_queue", required = false, defaultValue = "1") String shouldQueueRaw,
			@Parameter(hidden = true) @RequestParam(value = "relation_id", required = false, defaultValue = "0") String relationIdRaw) {
		@SuppressWarnings("unchecked")
		Map<String, Object> user =
				(Map<String, Object>) request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		long operatorId = EspierAdminJwtControllerSupport.parseLongOrNull(user.get("operator_id")) == null
				? 0L
				: EspierAdminJwtControllerSupport.parseLongOrNull(user.get("operator_id"));
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(user.get("operator_type"));
		if (operatorType == null) {
			operatorType = "";
		}
		long supplierId = "supplier".equalsIgnoreCase(operatorType) ? operatorId : 0L;
		long distributorId =
				EspierAdminJwtControllerSupport.parseDistributorId(
						resolveDistributorIdRaw(request, distributorIdRaw));
		long relationId = parseRelationIdOrZero(relationIdRaw);
			if (isEmployeePurchaseUploadFileType(fileType)) {
			if (relationId <= 0) {
				throw new cn.shopex.ecshopx.common.exception.BadRequestException("关联id不能为空");
			}
			// 对齐 PHP：门店 ID 取自当前登录用户，不再依赖请求参数
			Long jwtDistributorId = EspierAdminJwtControllerSupport.parseLongOrNull(user.get("distributor_id"));
			distributorId = jwtDistributorId == null ? 0L : Math.max(0L, jwtDistributorId);
		}
		boolean shouldQueue = EspierUploadShouldQueueParser.parseShouldQueue(shouldQueueRaw);
		if (environment.acceptsProfiles(Profiles.of("local"))) {
			shouldQueue = false;
		}
		Map<String, Object> result = uploadFileService.handleUploadFile(
				companyId,
				operatorId,
				operatorType,
				supplierId,
				distributorId,
				relationId,
				fileType,
				file,
				shouldQueue);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("data", result));
	}

	@Operation(
			summary = "获取上传文件列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id/operator_id/operator_type/merchant_id 由 JWT 注入"
							+ "（company_id 缺失 → 422「未登录」/「无法获取公司ID」）。"
							+ "过滤：file_type（缺省 member_info）+ supplier_id（supplier 操作员=operator_id，否则 0）+ merchant_id（merchant 操作员 JWT 值）"
							+ "+ distributor_id/relation_id（非 0 时过滤；Activated 选店属性优先于 distributor_id 参数）；created 倒序。"
							+ "**page/pageSize 实际必填**（签名 required=false 但缺失/空白/非法即报错，类级 DINGO_400 → HTTP 仍 200 + 嵌入 400）："
							+ "严格整数 ^(?:\\+|[-])?(?:0|[1-9]\\d*)$、≤31 位；page≥1 否则「分页参数错误」；pageSize 1..50 否则「每页最多查询50条数据」。"
							+ "distributor_id/relation_id 非数字 → 400「distributor_id 格式错误」/「relation_id 格式错误」（\"\"/\"0\" 视为不过滤）。"
							+ "**成功响应非标准 ApiResult：直接 {\"data\":{total_count,list}}，无 code/msg 键**。"
							+ "行 20 键（id/company_id/operator_id/merchant_id 转 Long；handle_message 移除 errorlog 键，剩 successLine/errorLine）。"
							+ "副作用：无（只读查询上传记录表）。"
							+ "@Activated(espier.upload.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.upload.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{total_count,list}}（**无 code/msg 外层**；行 20 键，handle_message 已移除 errorlog）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：400（分页参数错误 / 每页最多查询50条数据 /"
								+ " distributor_id 格式错误 / relation_id 格式错误）、422（未登录 / 无法获取公司ID）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierUploadFilesListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierUploadFilesListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（total_count + list，行 20 键）",
											value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"company_id\":1,\"operator_id\":1,"
															+ "\"supplier_id\":0,\"file_name\":\"members.xlsx\",\"file_type\":\"member_info\","
															+ "\"file_size\":10240,\"file_size_format\":\"10KB\",\"handle_status\":\"finish\","
															+ "\"handle_line_num\":100,\"finish_time\":1764500100,\"finish_date\":\"2026-12-01 12:01:40\","
															+ "\"handle_message\":{\"successLine\":98,\"errorLine\":2},\"created\":1764500000,"
															+ "\"created_date\":\"2026-12-01 12:00:00\",\"updated\":1764500100,\"distributor_id\":0,"
															+ "\"relation_id\":0,\"left_job_num\":0,\"merchant_id\":0}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无记录（total_count=0，list 空数组）",
											value = "{\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 缺失/非法（嵌入 400，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-pagesize",
											summary = "pageSize 缺失/超 50（嵌入 400）",
											value = "{\"data\":{\"message\":\"每页最多查询50条数据\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.upload.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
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
	@Activated(routeAlias = "espier.upload.list")
	@GetMapping(value = "/upload_files", name = "获取上传文件列表")
	public ResponseEntity<Map<String, Object>> getUploadLists(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（**实际必填**，≥1；缺失/空白/非严格整数/超 31 位 → 嵌入 400「分页参数错误」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(description = "每页条数（**实际必填**，1..50；缺失/空白/非法/超界 → 嵌入 400「每页最多查询50条数据」）",
					required = true, example = "20", schema = @Schema(type = "string"))
					@RequestParam(value = "pageSize", required = false) String pageSizeRaw,
			@Parameter(description = "上传文件类型（可选；trim 后空白缺省 member_info；作为等值过滤条件）",
					required = false, example = "member_info", schema = @Schema(type = "string"))
					@RequestParam(value = "file_type", required = false) String fileType,
			@Parameter(description = "门店 ID 过滤（可选，缺省 \"0\"；Activated 选店属性优先；\"\"/\"0\" 不过滤；非数字 → 嵌入 400「distributor_id 格式错误」）",
					required = false, example = "0", schema = @Schema(type = "string"))
					@RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw,
			@Parameter(description = "关联 ID 过滤（可选，缺省 \"0\"；\"\"/\"0\" 不过滤；非数字 → 嵌入 400「relation_id 格式错误」；列存在时才生效）",
					required = false, example = "0", schema = @Schema(type = "string"))
					@RequestParam(value = "relation_id", required = false, defaultValue = "0") String relationIdRaw) {
		@SuppressWarnings("unchecked")
		Map<String, Object> user =
				(Map<String, Object>) request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		Long merchantId = EspierAdminJwtControllerSupport.parseLongOrNull(user.get("merchant_id"));
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(user.get("operator_type"));
		if (operatorType == null) {
			operatorType = "";
		}
		long operatorId = EspierAdminJwtControllerSupport.parseLongOrNull(user.get("operator_id")) == null
				? 0L
				: EspierAdminJwtControllerSupport.parseLongOrNull(user.get("operator_id"));
		Map<String, Object> data = uploadFileService.getUploadLists(
				companyId,
				merchantId,
				operatorType,
				operatorId,
				fileType,
				resolveDistributorIdRaw(request, distributorIdRaw),
				relationIdRaw,
				pageRaw,
				pageSizeRaw);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("data", data));
	}

	/**
	 * Prefer Activated-injected distributor_id when present (selected store for distributor accounts).
	 */
	private static String resolveDistributorIdRaw(HttpServletRequest request, String distributorIdRaw) {
		Object activated = request.getAttribute(ActivatedRequestAttributes.DISTRIBUTOR_ID);
		if (activated != null) {
			String text = String.valueOf(activated).trim();
			if (!text.isEmpty() && !"0".equals(text)) {
				return text;
			}
		}
		return distributorIdRaw == null || distributorIdRaw.isEmpty() ? "0" : distributorIdRaw;
	}

	private static long parseRelationIdOrZero(String relationIdRaw) {
		if (relationIdRaw == null || relationIdRaw.isBlank()) {
			return 0L;
		}
		try {
			return Long.parseLong(relationIdRaw.trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static boolean isEmployeePurchaseUploadFileType(String fileType) {
		if (fileType == null) {
			return false;
		}
		return "employee_purchase_activity_items".equals(fileType)
				|| "employee_purchase_activity_items_sort".equals(fileType);
	}

	@Operation(
			summary = "上传文件执行后错误信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」），限定租户查询。"
							+ "path 参数 id 为上传记录 routeId（trim 后按 routeId + company_id 查记录，未命中 → 422「上传记录不存在」）。"
							+ "query 参数 file_type 必填（trim 后空白 → BadRequestException「file_type 必填」；不在注册处理器集合 → 「不支持的 file_type: {t}」；"
							+ "类级 badRequest=DINGO_400 → **HTTP 仍 200** + data.status_code=400）。"
							+ "**成功响应非标准 ApiResult：直接 {\"data\":{name,file}}，无 code/msg 键**。name 固定 error.xlsx；"
							+ "file 为 data URL（xlsx MIME 前缀 + base64）：handle_message.errorlog 非空时重建 xlsx 并 best-effort 写入 "
							+ "uploadFileError/{routeId}/error.xlsx 后读取；**存储读取失败/内容为空 → file 为固定 HTML 404 占位内容的 base64（前缀不变，仍 HTTP 200）**。"
							+ "副作用：读上传记录；可能重建并 PUT 错误 xlsx 到对象存储（失败仅告警不中断）；无写库。"
							+ "@Activated(espier.upload.error.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.upload.error.export")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{name:\"error.xlsx\",file:\"data:...;base64,...\"}}（**无 code/msg 外层**）；"
								+ "存储读取失败/内容为空时 file 为 HTML 404 占位 base64（形态不变）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：400（file_type 必填 / 不支持的 file_type: {t}，DINGO_400 嵌入码）、"
								+ "422（未登录 / 无法获取公司ID / 上传记录不存在）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierUploadErrorFileExportSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierUploadErrorFileExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "错误 xlsx data URL（base64 截断示意）",
											value =
													"{\"data\":{\"name\":\"error.xlsx\",\"file\":"
															+ "\"data:application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;base64,UEsDBBQ...\"}}"),
									@ExampleObject(
											name = "success-fallback",
											summary = "存储读取失败/内容为空（file 为固定 HTML 404 占位 base64，前缀不变）",
											value =
													"{\"data\":{\"name\":\"error.xlsx\",\"file\":"
															+ "\"data:application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;base64,"
															+ "PCFET0NUWVBFIGh0bWw+PGh0bWw+PGJvZHk+NDA0IE5vdCBGb3VuZDwvYm9keT48L2h0bWw+\"}}"),
									@ExampleObject(
											name = "fail-file-type",
											summary = "file_type 缺失（嵌入 400，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"file_type 必填\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "上传记录不存在/跨租户（嵌入 422）",
											value = "{\"data\":{\"message\":\"上传记录不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.upload.error.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；其它未捕获运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.upload.error.export")
	@GetMapping(value = "/upload_error_file_export/{id}", name = "上传文件执行后错误信息")
	public ResponseEntity<Map<String, Object>> exportUploadErrorFile(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "上传记录 routeId（trim 后按 routeId + company_id 查询；未命中 → 嵌入 422「上传记录不存在」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("id") String id,
			@Parameter(description = "上传文件类型（必填；须为已注册上传处理器的 supportedFileType 之一，否则嵌入 400）",
					required = true, example = "normal_goods",
					schema = @Schema(type = "string", allowableValues = {
						"adapay_tradedata", "community_chief", "discount_goods", "distributor_info",
						"employee_purchase_activity_items", "employee_purchase_activity_items_sort",
						"employee_purchase_employees", "limit_sale_item", "marketing_goods", "member_consume",
						"member_info", "member_update", "normal_epidemic_goods", "normal_goods",
						"normal_goods_profit", "normal_goods_store", "normal_goods_tag", "normal_orders",
						"normal_orders_cancel", "normal_pointsmall_goods", "normal_pointsmall_goods_store",
						"pos_store_account", "purchase_goods", "search_synonym", "selform_registration_record",
						"supplier_goods", "update_distribution_item", "upload_distributor_white",
						"upload_tb_items", "whitelist_create"}))
					@RequestParam(value = "file_type", required = false) String fileType) {
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		Map<String, String> payload = uploadFileService.exportUploadErrorFile(companyId, id, fileType);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("data", payload));
	}

	@Operation(
			summary = "获取上传文件模版",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id/operator_type 由 JWT 注入"
							+ "（company_id 缺失 → 422「未登录」/「无法获取公司ID」）。"
							+ "query 参数 file_type/file_name **实际必填**（null/空串/\"0\" 均视为未设置 → ResourceException，HTTP 仍 200 + 嵌入 422："
							+ "「文件类型不能为空！」/「文件名称不能为空！」）；relation_id 缺省 \"0\"（非数字按 0）。"
							+ "supplier 操作员请求 normal_goods 归一为 supplier_goods；file_type 须为注册的表格类处理器（EspierUploadTableHandler），"
							+ "否则 BadRequestException「不支持的文件类型」（类级 DINGO_400 → 嵌入 400）；"
							+ "employee_purchase 两类型 relation_id 必填 >0（「关联id不能为空」/「内购活动不存在」，400），表头随活动 if_share_store 动态。"
							+ "模板按处理器表头/必填列 + 可选示例行/文本列内存生成（distributor_info 缺省文本列「经营开始时间/经营结束时间」）；"
							+ "生成失败 → 422「模板生成失败」。"
							+ "**成功响应非标准 ApiResult：直接 {\"data\":{name,file}}，无 code/msg 键**：name=file_name+\".xlsx\"；file 为 xlsx data URL（base64）。"
							+ "副作用：无写库（只读处理器表头/活动信息；xlsx 内存生成）。"
							+ "@Activated(espier.upload.template.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.upload.template.export")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{name,file}}（**无 code/msg 外层**；name=file_name+\".xlsx\"，file 为 xlsx data URL）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（文件类型不能为空！ / 文件名称不能为空！ /"
								+ " 未登录 / 无法获取公司ID / 模板生成失败）、400（不支持的文件类型 / 关联id不能为空 / 内购活动不存在）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierUploadTemplateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierUploadTemplateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "模板生成成功（base64 截断示意）",
											value =
													"{\"data\":{\"name\":\"goods_template.xlsx\",\"file\":"
															+ "\"data:application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;base64,UEsDBBQ...\"}}"),
									@ExampleObject(
											name = "fail-file-type",
											summary = "file_type 缺失/\"0\"（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"文件类型不能为空！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unsupported",
											summary = "非表格类处理器（嵌入 400）",
											value = "{\"data\":{\"message\":\"不支持的文件类型\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-build",
											summary = "模板生成失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"模板生成失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.upload.template.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；其它未捕获运行时异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.upload.template.export")
	@GetMapping(value = "/upload_template", name = "获取上传文件模版")
	public ResponseEntity<Map<String, Object>> exportUploadTemplate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "上传文件类型（**实际必填**；null/空串/\"0\" → 嵌入 422「文件类型不能为空！」；"
					+ "supplier 操作员 normal_goods 归一为 supplier_goods；须为表格类处理器，否则嵌入 400「不支持的文件类型」）",
					required = true, example = "normal_goods", schema = @Schema(type = "string"))
					@RequestParam(value = "file_type", required = false) String fileTypeRaw,
			@Parameter(description = "模板文件名（**实际必填**；null/空串/\"0\" → 嵌入 422「文件名称不能为空！」；响应 name 为本值 + \".xlsx\"）",
					required = true, example = "goods_template", schema = @Schema(type = "string"))
					@RequestParam(value = "file_name", required = false) String fileNameRaw,
			@Parameter(description = "关联 ID（可选，缺省 \"0\"；非数字按 0；employee_purchase 两类型必填 >0 且活动须存在；影响动态表头）",
					required = false, example = "0", schema = @Schema(type = "string"))
					@RequestParam(value = "relation_id", required = false, defaultValue = "0") String relationIdRaw) {
		@SuppressWarnings("unchecked")
		Map<String, Object> user =
				(Map<String, Object>) request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		long companyId = EspierAdminJwtControllerSupport.extractCompanyId(request);
		String operatorType = EspierAdminJwtControllerSupport.optionalTrimmedString(user.get("operator_type"));
		if (operatorType == null) {
			operatorType = "";
		}
		Map<String, String> inner =
				uploadFileService.exportUploadTemplate(
						companyId, operatorType, fileTypeRaw, fileNameRaw, parseRelationIdOrZero(relationIdRaw));
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("data", inner));
	}
}
