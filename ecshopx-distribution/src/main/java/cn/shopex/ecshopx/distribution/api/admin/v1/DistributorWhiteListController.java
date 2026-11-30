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

package cn.shopex.ecshopx.distribution.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.distribution.service.DistributorWhiteListAddService;
import cn.shopex.ecshopx.distribution.service.DistributorWhiteListDeleteService;
import cn.shopex.ecshopx.distribution.service.DistributorWhiteListListService;
import cn.shopex.ecshopx.distribution.service.export.DistributorWhiteListExportService;
import cn.shopex.ecshopx.distribution.service.dto.DistributorWhiteListAddCommand;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionWhiteListAddBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionWhiteListAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionWhiteListDeleteBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionWhiteListDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionWhiteListExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionWhiteListGetSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@Tag(name = "管理端-分销白名单", description = "分销白名单新增/查询/删除/导出（distribution whitelist）")
@AdminAuth
@ShopLog
@RestController("distributionAdminV1DistributorWhiteList")
@RequestMapping("/api/v1/distributor/whitelist")
public class DistributorWhiteListController {

	private final DistributorWhiteListAddService distributorWhiteListAddService;
	private final DistributorWhiteListExportService distributorWhiteListExportService;
	private final DistributorWhiteListListService distributorWhiteListListService;
	private final DistributorWhiteListDeleteService distributorWhiteListDeleteService;
	private final LangueProperties langueProperties;

	public DistributorWhiteListController(
			DistributorWhiteListAddService distributorWhiteListAddService,
			DistributorWhiteListExportService distributorWhiteListExportService,
			DistributorWhiteListListService distributorWhiteListListService,
			DistributorWhiteListDeleteService distributorWhiteListDeleteService,
			LangueProperties langueProperties) {
		this.distributorWhiteListAddService = distributorWhiteListAddService;
		this.distributorWhiteListExportService = distributorWhiteListExportService;
		this.distributorWhiteListListService = distributorWhiteListListService;
		this.distributorWhiteListDeleteService = distributorWhiteListDeleteService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "新增白名单",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → parseCompanyIdStrict 抛 UnauthorizedException → 真实 401 包装（同上）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：distributor_id 必填（数组或单个数字）、mobile 必填 trim 非空、id 可选（编辑既有记录）、username 可选。"
							+ "校验失败 → 200 嵌入 422（distributor_id 不能为空 / distributor_id 无效 / mobile 不能为空 / id 无效 / 请求参数格式错误 / 白名单记录不存在）；越权 → 200 嵌入 403（无权操作该白名单记录）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：id 存在时先删旧 mobile 行；按 distributor_id 逐个插入 distributor_white_list（mobile trim、username、created/updated）+ 多语言；空数组仅删旧不插入仍成功。"
							+ "本方法无 @Activated。",
			operationId = "distribution.whitelist.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "新增白名单入参（@FlexibleBody；distributor_id、mobile 必填，id/username 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionWhiteListAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"distributor_id\":[1],\"mobile\":\"13800000000\",\"username\":\"张三\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（distributor_id 不能为空 / distributor_id 无效 / mobile 不能为空 / id 无效 / 请求参数格式错误 / 白名单记录不存在）/"
								+ " 403（无权操作该白名单记录）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionWhiteListAddSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "mobile 空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"mobile 不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "越权操作白名单记录（嵌入 403）",
											value = "{\"data\":{\"message\":\"无权操作该白名单记录\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空 或 company_id 无效（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 非 Map/company_id 无效（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意越权操作白名单走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@PostMapping(
			value = "/add",
			name = "新增白名单",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> addWhiteList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> jwtMap = readOperatorJwtMap(request);
		long companyId = parseCompanyIdStrict(jwtMap);
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		DistributorWhiteListAddCommand command = buildAddCommand(merged);
		distributorWhiteListAddService.addWhiteList(companyId, command, RequestLangTag.current(langueProperties));
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "获取店铺白名单",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 或 company_id 缺失/空白/非数值/≤0 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "GET query 入参（控制器从 request 手动读取）：page（默认 1）、page_size（默认 10，上限 100，驼峰别名 pageSize）、"
							+ "search_mobile/mobile（手机号精确过滤，search_mobile 优先）、username（用户名前缀 LIKE）、shop_code（店铺编码→解析 distributor_id，未命中则返回空列表）、distributor_id（数组/单值，优先于 shop_code，非法忽略）。"
							+ "page/page_size 非法（非数字/越界/非字符串非数字）→ 200 嵌入 422「请求参数格式错误」。operator_type=distributor 时默认限定 JWT 自身 distributor_id。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键：list（按 mobile 分组行数组，每行 7 键）、total_count（**字符串**）。"
							+ "只读查询，无副作用。本方法无 @Activated，无 ResourceException/ForbiddenException（无嵌入 403/422-资源）。",
			operationId = "distribution.whitelist.get",
			parameters = {
				@Parameter(
						name = "page",
						in = ParameterIn.QUERY,
						required = false,
						description = "页码（默认 1；非数字/越界 → 422）",
						schema = @Schema(type = "integer", format = "int32", defaultValue = "1"),
						example = "1"),
				@Parameter(
						name = "page_size",
						in = ParameterIn.QUERY,
						required = false,
						description = "每页条数（默认 10，上限 100；非数字/越界 → 422）",
						schema = @Schema(type = "integer", format = "int32", defaultValue = "10"),
						example = "10"),
				@Parameter(
						name = "pageSize",
						in = ParameterIn.QUERY,
						required = false,
						description = "page_size 的驼峰别名（page_size 缺省时生效）",
						schema = @Schema(type = "integer", format = "int32")),
				@Parameter(
						name = "search_mobile",
						in = ParameterIn.QUERY,
						required = false,
						description = "手机号精确过滤（优先于 mobile）",
						schema = @Schema(type = "string"),
						example = "13800000000"),
				@Parameter(
						name = "mobile",
						in = ParameterIn.QUERY,
						required = false,
						description = "手机号精确过滤（search_mobile 缺省时生效）",
						schema = @Schema(type = "string"),
						example = "13800000000"),
				@Parameter(
						name = "username",
						in = ParameterIn.QUERY,
						required = false,
						description = "用户名前缀过滤（LIKE prefix%）",
						schema = @Schema(type = "string"),
						example = "张"),
				@Parameter(
						name = "shop_code",
						in = ParameterIn.QUERY,
						required = false,
						description = "店铺编码 → 解析 distributor_id；未命中 → 返回空列表",
						schema = @Schema(type = "string"),
						example = "SHOP001"),
				@Parameter(
						name = "distributor_id",
						in = ParameterIn.QUERY,
						required = false,
						description = "店铺 ID 过滤（数组/单值，优先于 shop_code；非法值忽略）",
						array = @ArraySchema(schema = @Schema(type = "integer", format = "int64")))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list（按 mobile 分组行数组，每行 7 键 id/company_id/created/updated/mobile/username/distributor_info）、"
								+ "total_count（字符串）。失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请求参数格式错误，page/page_size 非法）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionWhiteListGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（data.list + total_count 字符串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":1,\"company_id\":1,\"created\":1700000000,"
															+ "\"updated\":1700000000,\"mobile\":\"13800000000\",\"username\":\"张三\","
															+ "\"distributor_info\":[{\"name\":\"示例店铺\",\"shop_code\":\"SHOP001\",\"distributor_id\":1}]}],\"total_count\":\"1\"}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 格式错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"请求参数格式错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空 或 company_id 无效（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 非 Map/company_id 无效（包装 code=401001）",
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
	@GetMapping(
			value = "/get",
			name = "获取店铺白名单",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getWhiteList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> jwtMap = readOperatorJwtMap(request);
		long companyId = parseCompanyIdStrict(jwtMap);
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		String operatorType = jwtMap.get("operator_type") == null ? "" : jwtMap.get("operator_type").toString();
		Long jwtDistributorId = parseNullablePositiveLong(jwtMap.get("distributor_id"));
		int page = parseListPage(merged);
		int pageSize = parseListPageSize(merged);
		Map<String, Object> data = distributorWhiteListListService.getWhiteList(
				companyId, operatorType, jwtDistributorId, merged, page, pageSize);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除白名单",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → parseCompanyIdStrict 抛 UnauthorizedException → 真实 401 包装（同上）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden），两键均可选："
							+ "type 为精确字符串 \"id\" → 按白名单主键删除（id 宽松解析，非数字/≤0 元素忽略；命中行按 mobile 同租户批量删除，distributor 操作员再限定自身 distributor_id）；"
							+ "type 缺省/非字符串/其他值 → 按店铺 distributor_id 删除（id 严格解析，null/空白/非数字元素 → 200 嵌入 422「请求参数格式错误」）。"
							+ "id 缺省/空数组 → 不删除仍成功。id 运行时接受数组或单个数字/数字字符串。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用（@Transactional）：按上述模式删除 distributor_white_list 行；无第三方/异步。本方法无 @Activated，无 ResourceException/ForbiddenException（无嵌入 403/422-资源）。",
			operationId = "distribution.whitelist.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "删除白名单入参（@FlexibleBody；type、id 均可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionWhiteListDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"type\":\"id\",\"id\":[1,2]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（id 空也成功）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请求参数格式错误，仅按店铺删除的严格 id 解析或非法标量/顶层类型触发）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionWhiteListDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-format",
											summary = "id 格式错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"请求参数格式错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空 或 company_id 无效（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 非 Map/company_id 无效（包装 code=401001）",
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
	@PostMapping(
			value = "/delete",
			name = "删除白名单",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteWhiteList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> jwtMap = readOperatorJwtMap(request);
		long companyId = parseCompanyIdStrict(jwtMap);
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object typeValue = merged.get("type");
		boolean deleteByWhiteListId =
				typeValue != null
						&& typeValue.getClass() == String.class
						&& "id".equals((String) typeValue);
		Object idRaw = merged.get("id");
		String operatorType = jwtMap.get("operator_type") == null ? "" : jwtMap.get("operator_type").toString();
		Long jwtDistributorId = parseNullablePositiveLong(jwtMap.get("distributor_id"));
		distributorWhiteListDeleteService.deleteWhiteList(
				companyId, deleteByWhiteListId, idRaw, operatorType, jwtDistributorId);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "导出白名单",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 或 company_id 缺失/空白/非数值/≤0 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "**GET 双通道**：@FlexibleBody Map 与 query 等价合并（OAS3 不输出 GET requestBody，过滤键以等价 query 参数表达）；"
							+ "过滤键 search_mobile/mobile（手机号过滤，search_mobile 优先）、username（用户名前缀）、shop_code（店铺编码→解析 distributor_id，未命中则导出空）、distributor_id（数组/单值，优先于 shop_code，非法忽略）。"
							+ "可选请求头 x-datapass-block 透传至导出任务。operator_type=distributor 时默认限定 JWT 自身 distributor_id。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：构建过滤后**异步派发**导出文件任务（DistributorWhiteListExportFileJobDispatchPublisher.publish）；服务体 try/catch(Exception) 吞异常仅 log.warn，"
							+ "故过滤解析/派发失败均不改变响应——本端点恒 status:true，**无 Dingo 业务失败形态（无嵌入 422/403）**。本方法无 @Activated。",
			operationId = "distribution.whitelist.export",
			parameters = {
				@Parameter(
						name = "search_mobile",
						in = ParameterIn.QUERY,
						required = false,
						description = "手机号过滤（优先于 mobile；与 body 等价）",
						schema = @Schema(type = "string"),
						example = "138"),
				@Parameter(
						name = "mobile",
						in = ParameterIn.QUERY,
						required = false,
						description = "手机号过滤（search_mobile 缺省时生效；与 body 等价）",
						schema = @Schema(type = "string"),
						example = "13800000000"),
				@Parameter(
						name = "username",
						in = ParameterIn.QUERY,
						required = false,
						description = "用户名前缀过滤（trim 非空；与 body 等价）",
						schema = @Schema(type = "string"),
						example = "张"),
				@Parameter(
						name = "shop_code",
						in = ParameterIn.QUERY,
						required = false,
						description = "店铺编码 → 解析 distributor_id；未命中 → 导出空（与 body 等价）",
						schema = @Schema(type = "string"),
						example = "SHOP001"),
				@Parameter(
						name = "distributor_id",
						in = ParameterIn.QUERY,
						required = false,
						description = "店铺 ID 过滤（数组/单值，优先于 shop_code；非法值忽略；与 body 等价）",
						array = @ArraySchema(schema = @Schema(type = "integer", format = "int64"))),
				@Parameter(
						name = "x-datapass-block",
						in = ParameterIn.HEADER,
						required = false,
						description = "数据通行证拦截标识（透传至异步导出任务）",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（任务已受理）。"
								+ "服务体吞异常，过滤解析/异步派发失败也返回 status:true，无 Dingo 业务失败形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(implementation = DistributionWhiteListExportSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "导出受理成功（data.status=true）",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空 或 company_id 无效（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 非 Map/company_id 无效（包装 code=401001）",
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
						"未处理异常（GlobalExceptionHandler.handleException）固定文案兜底；导出服务体已吞业务异常，此形态仅覆盖控制器级意外。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(
			value = "/export",
			name = "导出白名单",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> exportWhiteList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> jwtMap = readOperatorJwtMap(request);
		long companyId = parseCompanyIdStrict(jwtMap);
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long operatorId = parseLongDefault(jwtMap.get("operator_id"), 0L);
		String operatorType = jwtMap.get("operator_type") == null ? "" : jwtMap.get("operator_type").toString();
		long merchantId =
				"merchant".equalsIgnoreCase(operatorType.trim()) ? parseLongDefault(jwtMap.get("merchant_id"), 0L) : 0L;
		Long jwtDistributorId = parseNullablePositiveLong(jwtMap.get("distributor_id"));
		String datapass = request.getHeader("x-datapass-block");
		distributorWhiteListExportService.exportWhiteList(
				companyId, operatorId, merchantId, operatorType, jwtDistributorId, merged, datapass);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private static long parseLongDefault(Object o, long def) {
		if (o == null) {
			return def;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		try {
			String s = o.toString().trim();
			if (!StringUtils.hasText(s)) {
				return def;
			}
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static Long parseNullablePositiveLong(Object o) {
		if (o == null) {
			return null;
		}
		try {
			long v;
			if (o instanceof Number n) {
				v = n.longValue();
			} else {
				String s = o.toString().trim();
				if (!StringUtils.hasText(s)) {
					return null;
				}
				v = Long.parseLong(s);
			}
			return v > 0L ? v : null;
		} catch (NumberFormatException ex) {
			return null;
		}
	}

	private static int parseListPage(Map<String, Object> merged) {
		Object raw = merged != null ? merged.get("page") : null;
		if (raw == null) {
			return 1;
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				return 1;
			}
			return parsePageIntAtLeastOne(t);
		}
		if (raw instanceof Number n) {
			long v = n.longValue();
			if (v < 1L || v > Integer.MAX_VALUE) {
				throw new BadRequestException("请求参数格式错误");
			}
			return (int) v;
		}
		throw new BadRequestException("请求参数格式错误");
	}

	private static int parseListPageSize(Map<String, Object> merged) {
		Object raw = merged != null ? merged.get("page_size") : null;
		if (raw == null && merged != null) {
			raw = merged.get("pageSize");
		}
		if (raw == null) {
			return 10;
		}
		int v;
		if (raw instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				return 10;
			}
			v = parsePageIntAtLeastOne(t);
		} else if (raw instanceof Number n) {
			long lv = n.longValue();
			if (lv < 1L || lv > Integer.MAX_VALUE) {
				throw new BadRequestException("请求参数格式错误");
			}
			v = (int) lv;
		} else {
			throw new BadRequestException("请求参数格式错误");
		}
		return Math.min(v, 100);
	}

	private static int parsePageIntAtLeastOne(String t) {
		try {
			long v = Long.parseLong(t);
			if (v < 1L || v > Integer.MAX_VALUE) {
				throw new BadRequestException("请求参数格式错误");
			}
			return (int) v;
		} catch (NumberFormatException ex) {
			throw new BadRequestException("请求参数格式错误");
		}
	}

	private static Map<String, Object> readOperatorJwtMap(HttpServletRequest request) {
		Object rawJwt = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : m.entrySet()) {
			out.put(String.valueOf(e.getKey()), e.getValue());
		}
		return out;
	}

	private static long parseCompanyIdStrict(Map<String, Object> jwt) {
		Object cid = jwt.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		try {
			long result;
			if (cid instanceof Number n) {
				result = n.longValue();
			} else if (cid instanceof String s) {
				if (!StringUtils.hasText(s)) {
					throw new UnauthorizedException(
							"Failed to authenticate because of bad credentials or an invalid authorization header.");
				}
				result = Long.parseLong(s.trim());
			} else {
				result = Long.parseLong(String.valueOf(cid).trim());
			}
			if (result <= 0L) {
				throw new UnauthorizedException(
						"Failed to authenticate because of bad credentials or an invalid authorization header.");
			}
			return result;
		} catch (NumberFormatException ex) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
	}

	private static DistributorWhiteListAddCommand buildAddCommand(Map<String, Object> merged) {
		try {
			Long idVal = parseIdValue(merged.get("id"));
			List<Long> distIds = parseDistributorIdField(merged);
			String mobileVal = Objects.toString(merged.get("mobile"), null);
			Object un = merged.get("username");
			String usernameVal = un instanceof String s ? s : null;
			return new DistributorWhiteListAddCommand(idVal, distIds, mobileVal, usernameVal);
		} catch (NumberFormatException ex) {
			throw new BadRequestException("请求参数格式错误");
		}
	}

	private static Long parseIdValue(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		if (raw instanceof String s) {
			return Long.parseLong(s.trim());
		}
		return Long.parseLong(raw.toString());
	}

	private static List<Long> parseDistributorIdField(Map<String, Object> merged) {
		if (!merged.containsKey("distributor_id")) {
			return null;
		}
		Object rawDist = merged.get("distributor_id");
		if (rawDist == null) {
			return null;
		}
		if (rawDist instanceof List<?> list) {
			if (list.isEmpty()) {
				return List.of();
			}
			List<Long> out = new ArrayList<>(list.size());
			for (Object o : list) {
				if (o == null) {
					out.add(null);
				} else if (o instanceof Number n) {
					out.add(n.longValue());
				} else if (o instanceof String s) {
					out.add(Long.parseLong(s.trim()));
				} else {
					throw new BadRequestException("请求参数格式错误");
				}
			}
			return out;
		}
		if (rawDist instanceof Number n) {
			return List.of(n.longValue());
		}
		throw new BadRequestException("请求参数格式错误");
	}
}
