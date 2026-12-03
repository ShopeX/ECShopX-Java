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

package cn.shopex.ecshopx.promotions.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.promotions.service.LimitPromotionCancelService;
import cn.shopex.ecshopx.promotions.service.LimitPromotionCreateService;
import cn.shopex.ecshopx.promotions.service.LimitPromotionLimitItemDeleteService;
import cn.shopex.ecshopx.promotions.service.LimitPromotionLimitItemUpdateService;
import cn.shopex.ecshopx.promotions.service.LimitPromotionLimitItemsListService;
import cn.shopex.ecshopx.promotions.service.LimitPromotionUpdateService;
import cn.shopex.ecshopx.promotions.service.LimitPromotionsInfoService;
import cn.shopex.ecshopx.promotions.service.LimitPromotionsListService;
import cn.shopex.ecshopx.promotions.service.LimitSaleItemUploadService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitCreateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitCancelActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitCancelBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitCancelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitErrorDescActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitErrorDescBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitErrorDescSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemsSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemsSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemsSaveBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemsSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemUpdateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitUpdateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemsUploadActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemsUploadBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemsUploadBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemsUploadSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemDeleteBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitItemDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLimitListSuccessEnvelopeDoc;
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
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-商品限购", description = "限购活动列表/详情/创建/更新/取消与限购商品导入/列表/数量维护（promotions limit）")
@RestController("promotionsAdminV1LimitPromotions")
@RequestMapping("/api/v1/promotions")
public class LimitPromotionsController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final LimitPromotionCreateService limitPromotionCreateService;
	private final LimitPromotionUpdateService limitPromotionUpdateService;
	private final LimitSaleItemUploadService limitSaleItemUploadService;
	private final LimitPromotionLimitItemUpdateService limitPromotionLimitItemUpdateService;
	private final LimitPromotionLimitItemDeleteService limitPromotionLimitItemDeleteService;
	private final LimitPromotionsListService limitPromotionsListService;
	private final LimitPromotionsInfoService limitPromotionsInfoService;
	private final LimitPromotionLimitItemsListService limitPromotionLimitItemsListService;
	private final LimitPromotionCancelService limitPromotionCancelService;
	private final MessageSource messageSource;
	private final LangueProperties langueProperties;

	public LimitPromotionsController(
			LimitPromotionCreateService limitPromotionCreateService,
			LimitPromotionUpdateService limitPromotionUpdateService,
			LimitSaleItemUploadService limitSaleItemUploadService,
			LimitPromotionLimitItemUpdateService limitPromotionLimitItemUpdateService,
			LimitPromotionLimitItemDeleteService limitPromotionLimitItemDeleteService,
			LimitPromotionsListService limitPromotionsListService,
			LimitPromotionsInfoService limitPromotionsInfoService,
			LimitPromotionLimitItemsListService limitPromotionLimitItemsListService,
			LimitPromotionCancelService limitPromotionCancelService,
			MessageSource messageSource,
			LangueProperties langueProperties) {
		this.limitPromotionCreateService = limitPromotionCreateService;
		this.limitPromotionUpdateService = limitPromotionUpdateService;
		this.limitSaleItemUploadService = limitSaleItemUploadService;
		this.limitPromotionLimitItemUpdateService = limitPromotionLimitItemUpdateService;
		this.limitPromotionLimitItemDeleteService = limitPromotionLimitItemDeleteService;
		this.limitPromotionsListService = limitPromotionsListService;
		this.limitPromotionsInfoService = limitPromotionsInfoService;
		this.limitPromotionLimitItemsListService = limitPromotionLimitItemsListService;
		this.limitPromotionCancelService = limitPromotionCancelService;
		this.messageSource = messageSource;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "限购列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 5 query 全可选：status（waiting=start>now / ongoing=start<now<end / end=end<now，**严格不等**；其他值忽略）、"
							+ "page（缺省 1）/pageSize（缺省 20；**前导数字解析**，非数字 → 0，超 int 钳制）、"
							+ "distributor_id（前导数字；缺省/0 → **回退 JWT distributor_id**；operator_type=distributor 且 >0 → 仅本店铺 distributor 行）、"
							+ "country_code（经 CountryCodeLocaleFilter 设置请求语种：limit_name 与店铺名多语言覆盖）。"
							+ "operator_type 取自 JWT（缺省 admin）。**本端点无业务 422**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list；行恒 21 键："
							+ "**rule/tag_ids/brand_ids 为原始 DB 字符串**（rule={day,limit} JSON、tag/brand=JSON 数组串，null → \"[]\"）；"
							+ "error_desc 为 \"{n}个错误\" 摘要（分号分段计数）非原文；status/edit_btn 为计算键"
							+ "（edit_btn：行 source_id==请求 source_id → Y，否则 staff 行且请求 0 → Y，其余 N）；created DESC。"
							+ "副作用：无（只读 + 多语言/分销员名 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.limit.list.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.limit.list.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键（行 21 键）。"
								+ "**无业务 422**。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsLimitListSuccessEnvelopeDoc.class,
													PromotionsLimitListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "限购列表（21 键行；rule/tag_ids 为原始 JSON 字符串）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"limit_id\":1,"
																	+ "\"company_id\":1,\"limit_name\":\"双12限购\",\"total_item_num\":10,\"valid_item_num\":8,\"e"
																	+ "rror_desc\":\"2个错误\",\"limit_type\":\"global\",\"valid_grade\":\"1,2\",\"rule\":\"{\\\"d"
																	+ "ay\\\":1,\\\"limit\\\":2}\",\"start_time\":1765296000,\"end_time\":1765555200,\"use_boun"
																	+ "d\":1,\"tag_ids\":\"[1,2]\",\"brand_ids\":\"[]\",\"created\":1764806400,\"updated\":1764"
																	+ "806400,\"source_type\":\"admin\",\"source_id\":0,\"source_name\":\"\",\"status\":\"ongoi"
																	+ "ng\",\"edit_btn\":\"Y\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.limit.list.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "status",
			description = "生命周期筛选：waiting 未开始（start>now）/ ongoing 进行中（start<now<end）/ end 已结束（end<now）；**严格不等**；其他值忽略",
			schema = @Schema(type = "string", allowableValues = {"waiting", "ongoing", "end"}), example = "ongoing")
	@Parameter(in = ParameterIn.QUERY, name = "page",
			description = "页码（缺省 1；前导数字解析，非数字 → 0；超 int 钳制）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize",
			description = "每页条数（缺省 20；前导数字解析，非数字 → 0 → LIMIT 0；超 int 钳制）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id",
			description = "店铺/来源 ID（前导数字；缺省/0 → 回退 JWT distributor_id；operator_type=distributor 且 >0 → 仅本店铺 distributor 行；亦决定 edit_btn）",
			schema = @Schema(type = "string", defaultValue = "0"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "country_code",
			description = "多语言语言标签（CountryCodeLocaleFilter：query 优先于 Accept-Language；limit_name 与店铺名非空翻译覆盖）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "promotions.limit.list.get")
	@GetMapping(value = "/limit", name = "限购列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> lists(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "status", required = false) String status,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", defaultValue = "0") String distributorIdRaw) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		String sourceType = readOperatorTypeFromOperatorJwtMap(jwt);
		long sourceIdFromQuery = parseLeadingLongQueryParam(distributorIdRaw, 0L);
		if (sourceIdFromQuery == 0L) {
			sourceIdFromQuery = readSourceIdFromOperatorJwtMap(jwt);
		}
		int page = parseLeadingIntQueryParam(pageRaw, 1);
		int pageSize = parseLeadingIntQueryParam(pageSizeRaw, 20);
		String langTag = RequestLangTag.current(langueProperties);
		Map<String, Object> result =
				limitPromotionsListService.lists(
						companyId, sourceType, sourceIdFromQuery, status, page, pageSize, langTag);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static int parseLeadingIntQueryParam(String raw, int defaultWhenBlank) {
		if (raw == null || raw.trim().isEmpty()) {
			return defaultWhenBlank;
		}
		long v = LeadingNumberParser.parseAsLong(raw.trim());
		if (v > Integer.MAX_VALUE) {
			return Integer.MAX_VALUE;
		}
		if (v < Integer.MIN_VALUE) {
			return Integer.MIN_VALUE;
		}
		return (int) v;
	}

	private static long parseLeadingLongQueryParam(String raw, long defaultWhenBlank) {
		if (raw == null || raw.trim().isEmpty()) {
			return defaultWhenBlank;
		}
		return LeadingNumberParser.parseAsLong(raw.trim());
	}

	@Operation(
			summary = "限购错误下载",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 2 query：file_name **必填非空**（空白 → 嵌入 422「文件名称不能为空！」，硬编码中文；作为 xlsx Sheet 名与下载文件名前缀）；"
							+ "limit_id（可选；非空 → **前导数字解析**精确匹配 limit_id+company LIMIT 1；**空白 → WHERE limit_id IS NULL → 恒查无 → 空表**）。"
							+ "**成功为手工构建 JSON {\"data\":{name,file}}（非 ApiResult，无 code/msg）**：name=file_name+\".xlsx\"；"
							+ "file=xlsx base64 data URL（单列「错误描述」表头 + error_desc 按分号分段，空白段跳过，**最多 100 行**，超出追加「错误行数过多，系统仅显示前100行。」；"
							+ "查无/无错误 → 仅表头空表）。xlsx 生成异常 → 422 原始 message。"
							+ "副作用：无（只读 + 内存生成 xlsx）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.limit.error_desc.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.limit.error_desc.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{name,file}}（**无 code/msg**；file 为 xlsx base64 data URL）。"
								+ "业务失败：data.status_code=422（文件名称不能为空！/ xlsx 生成异常 message）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsLimitErrorDescSuccessEnvelopeDoc.class,
													PromotionsLimitErrorDescBizFailEnvelopeDoc.class,
													PromotionsLimitErrorDescActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "下载成功（data.name/file；base64 为截断示意）",
											value =
													"{\"data\":{\"name\":\"限购错误.xlsx\",\"file\":"
															+ "\"data:application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;base64,UEsDBBQAAAAIAA==\"}}"),
									@ExampleObject(
											name = "fail-file-name",
											summary = "file_name 空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"文件名称不能为空！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.limit.error_desc.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "limit_id",
			description = "限购活动 ID（非空 → 前导数字解析精确匹配 company+limit_id LIMIT 1；**空白 → limit_id IS NULL 恒查无 → 空表**）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "file_name", required = true,
			description = "下载文件名前缀（**必填非空**；空白 → 嵌入 422「文件名称不能为空！」；返回 name=值+\".xlsx\"，亦为 Sheet 名）",
			schema = @Schema(type = "string"), example = "限购错误")
	@Activated(routeAlias = "promotions.limit.error_desc.get")
	@GetMapping(
			value = "/limit_error_desc",
			name = "限购错误下载",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Map<String, Object>> exportErrorDesc(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "limit_id", required = false) String limitIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "file_name", required = false) String fileNameRaw) {
		Locale loc =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		if (fileNameRaw == null || !StringUtils.hasText(fileNameRaw.trim())) {
			throw new ResourceException("文件名称不能为空！");
		}
		String fileName = fileNameRaw.trim();
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		byte[] xlsxBytes = limitSaleItemUploadService.exportErrorDesc(companyId, limitIdRaw, fileName, loc);
		Map<String, String> dataPayload = new LinkedHashMap<>();
		dataPayload.put("name", fileName + ".xlsx");
		dataPayload.put(
				"file",
				"data:application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;base64,"
						+ Base64.getEncoder().encodeToString(xlsxBytes));
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("data", dataPayload);
		return ResponseEntity.ok(body);
	}

	@Operation(
			summary = "限购详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：limitId（**必填正整数**；空白/非数字/≤0 → 嵌入 422「未查询到更新数据」；id+company 查无同文案）。"
							+ "country_code query 经 CountryCodeLocaleFilter 决定 limit_name 多语言覆盖。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 26 键：id 类字符串化、valid_grade/tag_ids/brand_ids 已解析数组、"
							+ "rule 原始 JSON 串、error_desc 原文（空白 null）；**start_time/end_time 覆盖为 yyyy-MM-dd HH:mm:ss 字符串（固定 Asia/Shanghai）**；"
							+ "items=平台限购 SKU 行（item_type=normal 且 distributor_id=0，created DESC LIMIT 1000 → 去富化 SKU 行，复用 PromotionsMarketingInfoSkuRow）；"
							+ "itemTreeLists=多规格树（同 SKU 行 + spec_items 嵌套）；rel_category_ids/item_category 按 category_level 拆分；"
							+ "rel_tag_ids=tag_ids、rel_brand_ids=brand_ids 别名；tag_list 13 键/brand_list 7 键（复用 marketing 标签/品牌行）。"
							+ "副作用：无（只读 + SKU/标签/品牌/多语言 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.limit.info.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.limit.info.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 26 键。"
								+ "业务失败：data.status_code=422「未查询到更新数据」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsLimitInfoSuccessEnvelopeDoc.class,
													PromotionsLimitInfoBizFailEnvelopeDoc.class,
													PromotionsLimitInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（26 键；items/itemTreeLists 仅示意部分键，全量见 PromotionsMarketingInfoSkuRow）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"limit_id\":\"1\",\"company_id\":\"1\",\"li"
																	+ "mit_name\":\"双12限购\",\"limit_type\":\"global\",\"total_item_num\":10,\"valid_item_num\":"
																	+ "8,\"error_desc\":null,\"valid_grade\":[\"1\",\"2\"],\"rule\":\"{\\\"day\\\":1,\\\"limit"
																	+ "\\\":2}\",\"start_time\":\"2026-12-10 00:00:00\",\"end_time\":\"2026-12-13 00:00:00\",\""
																	+ "use_bound\":1,\"tag_ids\":[],\"brand_ids\":[],\"created\":1764806400,\"updated\":1764806"
																	+ "400,\"source_type\":\"admin\",\"source_id\":\"0\",\"items\":[{\"item_id\":101,\"goods_id"
																	+ "\":11,\"item_name\":\"口罩\",\"price\":10000}],\"itemTreeLists\":[{\"item_id\":101,\"goods"
																	+ "_id\":11,\"item_name\":\"口罩\"}],\"rel_category_ids\":[],\"item_category\":[],\"rel_tag_i"
																	+ "ds\":[],\"tag_list\":[],\"rel_brand_ids\":[],\"brand_list\":[]}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "limitId 非法/查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.limit.info.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "limitId", required = true,
			description = "限购活动 ID（**必填正整数**；空白/非数字/≤0 → 嵌入 422「未查询到更新数据」；id+company 查无同文案）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "country_code",
			description = "多语言语言标签（CountryCodeLocaleFilter：query 优先于 Accept-Language；仅非空翻译覆盖 limit_name）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "promotions.limit.info.get")
	@GetMapping(value = "/limit/{limitId}", name = "限购详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> info(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("limitId") String limitId) {
		Locale loc =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		long parsedLimitId;
		try {
			if (!StringUtils.hasText(limitId == null ? "" : limitId.trim())) {
				throw new NumberFormatException();
			}
			parsedLimitId = Long.parseLong(limitId.trim());
			if (parsedLimitId <= 0L) {
				throw new NumberFormatException();
			}
		} catch (NumberFormatException e) {
			throw new ResourceException(
					messageSource.getMessage("promotions.limit.no_update_data_found", null, loc));
		}
		String langTag = RequestLangTag.current(langueProperties);
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		return ResponseEntity.ok(
				ApiResult.ok(limitPromotionsInfoService.info(companyId, parsedLimitId, langTag)));
	}

	@Operation(
			summary = "创建限购",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "**company_id/source_id/source_type 以 JWT 覆盖（operator_type 缺省 admin、distributor_id 缺省 0），客户端传值无效**。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）；列表键支持数组或逗号分隔字符串。"
							+ "**shop 限购强制 day=0/limit=1/use_bound=goods_import 且 total_count≥1**；global 缺省。"
							+ "start_time/end_time：epoch 秒/毫秒（≥1e12 ÷1000）、yyyy-MM-dd、datetime（**均系统时区**）；"
							+ "**start≤now → 422「活动生效时间必须大于当前时间」**；is_long 仅类型校验（存在时跳过非空预检，不影响落库）。"
							+ "use_bound：goods/category/tag/brand/goods_import → 1/2/3/4/1（其他 → 1）；对应列表必填；goods 赠品/重叠限购校验。"
							+ "跨活动冲突（团购/秒杀 normal/砍价/既有限购四路矩阵）→ 422 各自文案。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 19 键（**id 类字符串化、valid_grade/tag_ids/brand_ids 已解析数组、"
							+ "rule 仍 JSON 字符串、items 为写入的限购商品关系行 14 键**；goods_import/未知 use_bound → items []）。"
							+ "副作用（@Transactional）：INSERT promotions_limit + 多语言 limit_name + category 行（use_bound=2）+ 逐商品/维度 promotions_limit_item"
							+ "（distributor_id=0）；失败回滚；**无异步任务**。POST 触发 @ShopLog。"
							+ "@Activated(promotions.limit.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.limit.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsLimitCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "global 指定商品限购（datetime 系统时区）",
													value =
															"{\"limit_type\":\"global\",\"limit_name\":\"双12限购\",\"day\":1,\"limit\":2,\"start_time\""
																	+ ":\"2026-12-10 00:00:00\",\"end_time\":\"2026-12-13 00:00:00\",\"valid_grade\":[\"1\",\"2"
																	+ "\"],\"use_bound\":\"goods\",\"items\":[101,102],\"country_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 19 键。"
								+ "业务/参数失败：data.status_code=422（文案清单见 PromotionsLimitCreateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsLimitCreateSuccessEnvelopeDoc.class,
													PromotionsLimitCreateBizFailEnvelopeDoc.class,
													PromotionsLimitCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（19 键；id 字符串化、数组已解析、items 14 键）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"limit_id\":\"1\",\"company_id\":\"1\",\"li"
																	+ "mit_name\":\"双12限购\",\"limit_type\":\"global\",\"total_item_num\":0,\"valid_item_num\":0"
																	+ ",\"error_desc\":null,\"valid_grade\":[\"1\",\"2\"],\"rule\":\"{\\\"day\\\":1,\\\"limit\\"
																	+ "\":2}\",\"start_time\":1765296000,\"end_time\":1765555200,\"use_bound\":1,\"tag_ids\":[]"
																	+ ",\"brand_ids\":[],\"created\":1764892800,\"updated\":1764892800,\"source_type\":\"admin"
																	+ "\",\"source_id\":\"0\",\"items\":[{\"limit_id\":\"1\",\"distributor_id\":\"0\",\"item_id"
																	+ "\":\"101\",\"item_type\":\"normal\",\"limit_num\":2,\"company_id\":\"1\",\"item_name\":"
																	+ "\"口罩\",\"pics\":\"https://cdn.example.com/item.jpg\",\"price\":10000,\"item_spec_desc\":"
																	+ "\"红色 L\",\"start_time\":1765296000,\"end_time\":1765555200,\"created\":1764892800,\"upda"
																	+ "ted\":1764892800}]}}"),
									@ExampleObject(
											name = "fail-start-past",
											summary = "开始时间不大于当前（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动生效时间必须大于当前时间\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "名称缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-grade",
											summary = "适用会员未选（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择适用会员\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-item-overlap",
											summary = "商品已在限购（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品已在限购口罩\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-cross-limit",
											summary = "同时段限购冲突（嵌入 422，硬编码中文）",
											value = "{\"data\":{\"message\":\"相同时间内不能重复商品限购活动:双11限购\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-shop-upload",
											summary = "shop 未传商品总数（嵌入 422）",
											value = "{\"data\":{\"message\":\"请上传活动商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.limit.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "promotions.limit.create")
	@PostMapping(value = "/limit", name = "创建限购")
	public ResponseEntity<ApiResult<Map<String, Object>>> create(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		merged.put("company_id", readCompanyIdFromOperatorJwtMap(jwt));
		merged.put("source_id", readSourceIdFromOperatorJwtMap(jwt));
		merged.put("source_type", readOperatorTypeFromOperatorJwtMap(jwt));
		String countryCodeTrimmed = Objects.toString(merged.get("country_code"), "").trim();
		String resolved = RequestLangTag.current(langueProperties);
		String langTag = StringUtils.hasText(countryCodeTrimmed) ? countryCodeTrimmed : resolved;
		Map<String, Object> row = limitPromotionCreateService.createLimitPromotion(merged, langTag);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "更新限购",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "**company_id/source_id/source_type 以 JWT 覆盖；limit_id 以 path 解析值覆盖**（空白/非数字/≤0 → 422「未查询到更新数据」）。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）；limit_type 空白控制器兜底 global；total_count parseIntDefault(0)。"
							+ "**start≤now → 422「活动生效时间必须大于当前时间」（已开始活动不可改）**；时间格式/is_long/列表键语义同创建。"
							+ "shop：强制 day=0/limit=1/goods_import，total_count+既有商品行数=0 → 422「请上传活动商品」；另 DELETE 平台行 + UPDATE 全部商品行起止时间。"
							+ "**global：error_desc/total_item_num/valid_item_num 清零 + 商品行全删重建**（items 返回新行）；"
							+ "**goods_import：保留 DB use_bound/tag_ids/brand_ids 列**、不清零不重建（items []）。"
							+ "跨活动冲突校验（团购/秒杀 normal/砍价/既有限购，排除自身）→ 422 各自文案。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=重查行恒 19 键（同创建形态：id 字符串化、数组已解析、rule JSON 串）。"
							+ "副作用（writes @Transactional）：UPDATE 主列 + 多语言 limit_name + DELETE/INSERT limit_category + global 商品行重建；无异步任务。PUT 触发 @ShopLog。"
							+ "@Activated(promotions.limit.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.limit.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsLimitUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "global 改限购数量为 3（商品行全删重建）",
															value =
																	"{\"limit_type\":\"global\",\"limit_name\":\"双12限购改\",\"day\":1,\"limit\":3,"
																			+ "\"start_time\":\"2026-12-10 00:00:00\",\"end_time\":\"2026-12-13 00:00:00\","
																			+ "\"valid_grade\":[\"1\",\"2\"],\"use_bound\":\"goods\",\"items\":[101],\"country_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 19 键（global items 重建行；shop/goods_import items []）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 PromotionsLimitUpdateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsLimitUpdateSuccessEnvelopeDoc.class,
													PromotionsLimitUpdateBizFailEnvelopeDoc.class,
													PromotionsLimitUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（global：计数清零、items 重建、rule 新值）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"limit_id\":\"1\",\"company_id\":\"1\",\"li"
																	+ "mit_name\":\"双12限购改\",\"limit_type\":\"global\",\"total_item_num\":0,\"valid_item_num\":"
																	+ "0,\"error_desc\":null,\"valid_grade\":[\"1\",\"2\"],\"rule\":\"{\\\"day\\\":1,\\\"limit"
																	+ "\\\":3}\",\"start_time\":1765296000,\"end_time\":1765555200,\"use_bound\":1,\"tag_ids\":"
																	+ "[],\"brand_ids\":[],\"created\":1764806400,\"updated\":1764896400,\"source_type\":\"admi"
																	+ "n\",\"source_id\":\"0\",\"items\":[{\"limit_id\":\"1\",\"distributor_id\":\"0\",\"item_i"
																	+ "d\":\"101\",\"item_type\":\"normal\",\"limit_num\":3,\"company_id\":\"1\",\"item_name\":"
																	+ "\"口罩\",\"pics\":\"https://cdn.example.com/item.jpg\",\"price\":10000,\"item_spec_desc\":"
																	+ "\"红色 L\",\"start_time\":1765296000,\"end_time\":1765555200,\"created\":1764896400,\"upda"
																	+ "ted\":1764896400}]}}"),
									@ExampleObject(
											name = "fail-start-past",
											summary = "已开始活动（start≤now，嵌入 422）",
											value = "{\"data\":{\"message\":\"活动生效时间必须大于当前时间\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "limitId 非法/查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-item-overlap",
											summary = "重建时商品已在其他限购（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品已在限购口罩\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.limit.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "limitId", required = true,
			description = "限购活动 ID（**必填正整数**；空白/非数字/≤0 → 嵌入 422「未查询到更新数据」；覆盖 body limit_id）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.limit.update")
	@PutMapping(
			value = "/limit/{limitId}",
			name = "更新限购",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> update(
			@Parameter(hidden = true) @PathVariable("limitId") String limitId,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body,
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> merged = mergeInput(request, body);
		Locale loc =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		long parsedLimitId;
		try {
			if (!StringUtils.hasText(limitId == null ? "" : limitId.trim())) {
				throw new NumberFormatException();
			}
			parsedLimitId = Long.parseLong(limitId.trim());
			if (parsedLimitId <= 0L) {
				throw new NumberFormatException();
			}
		} catch (NumberFormatException e) {
			throw new ResourceException(
					messageSource.getMessage("promotions.limit.no_update_data_found", null, loc));
		}
		merged.put("limit_id", parsedLimitId);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		merged.put("company_id", readCompanyIdFromOperatorJwtMap(jwt));
		merged.put("source_id", readSourceIdFromOperatorJwtMap(jwt));
		merged.put("source_type", readOperatorTypeFromOperatorJwtMap(jwt));
		Object lt = merged.get("limit_type");
		if (lt == null || !StringUtils.hasText(Objects.toString(lt, "").trim())) {
			merged.put("limit_type", "global");
		}
		merged.put("total_count", parseIntDefault(merged.get("total_count"), 0));
		String countryCodeTrimmed = Objects.toString(merged.get("country_code"), "").trim();
		String resolved = RequestLangTag.current(langueProperties);
		String langTag = StringUtils.hasText(countryCodeTrimmed) ? countryCodeTrimmed : resolved;
		Map<String, Object> row = limitPromotionUpdateService.updateLimitPromotion(merged, langTag);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "上传限购商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：**multipart/form-data 文件 part file**（无 @RequestPart，控制器 MultipartHttpServletRequest.getFile 手工取；"
							+ "非 multipart 请求 → file=null → 422「请上传 xlsx 文件」；空文件/扩展名非小写 xlsx 同文案）。"
							+ "解析首个 Sheet：首行表头跳过；含表头＜2 行 → 422「导入文件无法识别」；＞20001 行 → 422「一次最多导入 20000 行」；"
							+ "单元格：字符串/布尔/整数（int/long）/小数（double）/日期（ISO LocalDateTime 字符串）/空白 \"\"；ERROR 单元格 → 422 错误码字符串。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（数据行数）/list（二维数组，空行 []）。"
							+ "**本端点只解析回显、零落库**（保存走 /limit_items_save）。POST 触发 @ShopLog。"
							+ "@Activated(promotions.limit_items.upload) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.limit_items.upload",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "multipart/form-data",
											schema = @Schema(implementation = PromotionsLimitItemsUploadBodyDoc.class))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（二维数组）。"
								+ "业务/参数失败：data.status_code=422（请上传 xlsx 文件 / 导入文件无法识别 / 一次最多导入 20000 行 / ERROR 单元格字符串 / 解析异常 message）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsLimitItemsUploadSuccessEnvelopeDoc.class,
													PromotionsLimitItemsUploadBizFailEnvelopeDoc.class,
													PromotionsLimitItemsUploadActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "解析成功（表头已跳过；2 数据行）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":[[\"S001\",\"BN10"
																	+ "01\",2],[\"S002\",\"BN1002\",5]]}}"),
									@ExampleObject(
											name = "fail-no-file",
											summary = "file 缺失/空/非 xlsx（嵌入 422）",
											value = "{\"data\":{\"message\":\"请上传 xlsx 文件\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unrecognizable",
											summary = "仅表头无数据行（嵌入 422）",
											value = "{\"data\":{\"message\":\"导入文件无法识别\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-max-rows",
											summary = "超 20000 数据行（嵌入 422）",
											value = "{\"data\":{\"message\":\"一次最多导入 20000 行\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.limit_items.upload】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "promotions.limit_items.upload")
	@PostMapping(value = "/limit_items/upload", name = "上传限购商品", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> uploadLimitItems(
			@Parameter(hidden = true) HttpServletRequest request) {
		MultipartFile file = extractOptionalMultipartFile(request, "file");
		Map<String, Object> data = limitSaleItemUploadService.uploadLimitItems(file);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "限购商品列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：path limitId（**前导数字解析**，非数字 → 0 → 查无空结果）+ 3 query 全可选："
							+ "item_bn（货号模糊筛选：items LIKE %值%（%/_/\\ 转义）取 item_id ASC **前 100 个** → IN 过滤；无命中恒空）、"
							+ "page（缺省 1，**＜1 钳制为 1**；前导数字）、pageSize（缺省 20，**≤0 回退 20**；前导数字）。"
							+ "**仅返回 item_type=normal 且 distributor_id>0 的店铺行**（平台 distributor_id=0 行不出现）；item_id ASC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list；行恒 9 键："
							+ "item_name 空白/查无 →「未知商品」（本地化）；no=倒序序号 total_count-(page-1)*pageSize-i；"
							+ "shop_code/shop_name 分销员 lookup（查无 \"\"，不做多语言覆盖）。"
							+ "副作用：无（只读 + 商品/分销员 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.limit_items.list.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.limit_items.list.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键（行 9 键）。"
								+ "**无业务 422**。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsLimitItemsListSuccessEnvelopeDoc.class,
													PromotionsLimitItemsListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "店铺限购行（9 键；no 倒序；第 2 行商品名查无 → 未知商品）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":[{\"limit_id\":1,"
																	+ "\"item_id\":101,\"limit_num\":2,\"distributor_id\":5,\"no\":2,\"item_name\":\"口罩\",\"ite"
																	+ "m_bn\":\"BN1001\",\"shop_code\":\"S001\",\"shop_name\":\"旗舰店\"},{\"limit_id\":1,\"item_i"
																	+ "d\":102,\"limit_num\":5,\"distributor_id\":6,\"no\":1,\"item_name\":\"未知商品\",\"item_bn\""
																	+ ":\"BN1002\",\"shop_code\":\"S002\",\"shop_name\":\"\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据/货号无命中（list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.limit_items.list.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "limitId", required = true,
			description = "限购活动 ID（前导数字解析；非数字 → 0 → 空结果不报错）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "item_bn",
			description = "商品货号模糊筛选（LIKE %值%，%/_/\\ 转义；命中 item_id ASC 前 100 个 → IN；无命中恒空结果）",
			schema = @Schema(type = "string"), example = "BN1001")
	@Parameter(in = ParameterIn.QUERY, name = "page",
			description = "页码（缺省 1；前导数字解析；＜1 钳制为 1）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize",
			description = "每页条数（缺省 20；前导数字解析；≤0 回退 20）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@Activated(routeAlias = "promotions.limit_items.list.get")
	@GetMapping(value = "/limit_items/{limitId}", name = "限购商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getLimitItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("limitId") String limitId,
			@Parameter(hidden = true) @RequestParam(value = "item_bn", required = false) String itemBn,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeRaw) {
		Locale loc =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		long parsedLimitId = LeadingNumberParser.parseAsLong(limitId != null ? limitId : "");
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		int page = parseLeadingIntQueryParam(pageRaw, 1);
		int pageSize = parseLeadingIntQueryParam(pageSizeRaw, 20);
		return ResponseEntity.ok(
				ApiResult.ok(
						limitPromotionLimitItemsListService.getLimitItems(
								companyId, parsedLimitId, itemBn, page, pageSize, loc)));
	}

	@Operation(
			summary = "删除限购商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 以 JWT 覆盖。"
							+ "入参：path limitId（**声明但完全未使用**，删除不按活动过滤）+ body（@FlexibleBody(required=false)，query 同名键等价合并，body 覆盖 query）："
							+ "item_id/distributor_id **均必填正整数**（缺失/空白/＜1/非数字 → 422「商品ID错误」/「店铺ID错误」，本地化）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}，data 恒 [true]（List<Boolean>）**——DELETE 幂等，无匹配行也 [true]。"
							+ "副作用：DELETE promotions_limit_item WHERE company_id+distributor_id+item_id（**不含 limit_id**，同店铺同商品的跨活动行会一并删除）；"
							+ "无事务注解、无异步任务。DELETE 触发 @ShopLog。"
							+ "@Activated(promotions.limit_item.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.limit_item.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsLimitItemDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "delete-body",
															summary = "按店铺+商品删除（limitId 路径值不影响删除范围）",
															value = "{\"item_id\":101,\"distributor_id\":5}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，**data 恒 [true]**（无匹配行亦然）。"
								+ "业务失败：data.status_code=422（商品ID错误 / 店铺ID错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsLimitItemDeleteSuccessEnvelopeDoc.class,
													PromotionsLimitItemDeleteBizFailEnvelopeDoc.class,
													PromotionsLimitItemDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data 恒 [true]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[true]}"),
									@ExampleObject(
											name = "fail-item-id",
											summary = "item_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品ID错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-distributor-id",
											summary = "distributor_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺ID错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.limit_item.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "limitId", required = true,
			description = "限购活动 ID（**声明但完全未使用**：删除仅按 company+distributor_id+item_id，不按活动过滤）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.limit_item.delete")
	@DeleteMapping(
			value = "/limit_items/{limitId}",
			name = "删除限购商品",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<List<Boolean>>> deleteLimitItem(
			@Parameter(hidden = true) @PathVariable("limitId") String limitId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body,
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> merged = mergeInput(request, body == null ? Map.of() : body);
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		merged.put("company_id", companyId);
		Locale loc =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		long itemId = parseDeleteLimitItemPositiveId(merged, "item_id", loc, "promotions.limit.delete_limit_item_product_id_error");
		long distributorId =
				parseDeleteLimitItemPositiveId(
						merged, "distributor_id", loc, "promotions.limit.delete_limit_item_store_id_error");
		limitPromotionLimitItemDeleteService.deleteLimitItem(companyId, distributorId, itemId);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(ApiResult.ok(List.of(true)));
	}

	@Operation(
			summary = "更新限购数量",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 以 JWT 覆盖。"
							+ "入参：path limitId（**必填正整数**；空白/非数字/≤0 → 嵌入 422「未查询到更新数据」；覆盖 body limit_id）"
							+ "+ body（query 同名键等价合并，body 覆盖 query）：limit_num/item_id/distributor_id 三键必填"
							+ "（先非空校验各自文案，再 ≥1 整数校验各自文案；**limit_num 无上限**，与导入 1-9999 不同）。"
							+ "四键（company+distributor+item+limit）查无 / UPDATE 0 行 / 重查消失 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=更新后限购商品行恒 14 键（id 类字符串化；导入行 item_name/pics/spec 恒空、price=0）。"
							+ "副作用：UPDATE promotions_limit_item SET limit_num/updated=now（四键 WHERE）；无事务注解、无异步任务。PUT 触发 @ShopLog。"
							+ "@Activated(promotions.limit_item.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.limit_item.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsLimitItemUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改店铺限购数量为 3",
															value = "{\"limit_num\":3,\"item_id\":101,\"distributor_id\":5}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 14 键（limit_num/updated 新值）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 PromotionsLimitItemUpdateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsLimitItemUpdateSuccessEnvelopeDoc.class,
													PromotionsLimitItemUpdateBizFailEnvelopeDoc.class,
													PromotionsLimitItemUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（14 键行；导入行名称/图片/规格为空、price=0）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"limit_id\":\"1\",\"distributor_id\":\"5\","
																	+ "\"item_id\":\"101\",\"item_type\":\"normal\",\"limit_num\":3,\"company_id\":\"1\",\"item"
																	+ "_name\":\"\",\"pics\":\"\",\"price\":0,\"item_spec_desc\":\"\",\"start_time\":1765296000"
																	+ ",\"end_time\":1765555200,\"created\":1764892800,\"updated\":1764896400}}"),
									@ExampleObject(
											name = "fail-limit-num",
											summary = "limit_num 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"限购数量不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit-num-invalid",
											summary = "limit_num ＜1/非整数（嵌入 422）",
											value = "{\"data\":{\"message\":\"限购数量格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-item-id",
											summary = "item_id ＜1/非整数（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品ID必须为大于等于1的整数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "四键查无/UPDATE 0 行（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.limit_item.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "limitId", required = true,
			description = "限购活动 ID（**必填正整数**；空白/非数字/≤0 → 嵌入 422「未查询到更新数据」；覆盖 body limit_id）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.limit_item.update")
	@PutMapping(
			value = "/limit_items/{limitId}",
			name = "更新限购数量",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateLimitItem(
			@Parameter(hidden = true) @PathVariable("limitId") String limitId,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body,
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> merged = mergeInput(request, body);
		Locale loc =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		long parsedLimitId;
		try {
			if (!StringUtils.hasText(limitId == null ? "" : limitId.trim())) {
				throw new NumberFormatException();
			}
			parsedLimitId = Long.parseLong(limitId.trim());
			if (parsedLimitId <= 0L) {
				throw new NumberFormatException();
			}
		} catch (NumberFormatException e) {
			throw new ResourceException(
					messageSource.getMessage("promotions.limit.no_update_data_found", null, loc));
		}
		merged.put("limit_id", parsedLimitId);
		merged.put("company_id", readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request)));
		Map<String, Object> row = limitPromotionLimitItemUpdateService.updateLimitItem(merged);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "保存限购商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "**company_id 以 JWT 覆盖；use_bound 强制 \"normal\"（客户端传值无效，落库 item_type 恒 normal）**。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：limit_id/item_data/total_count/page/page_size 全必填（各自 422 文案）。"
							+ "item_data 二维数组 [[店铺码,商品货号,限购数量],...]（JSON 字符串或数组均可）；去重店铺码>300 → 422。"
							+ "**行级软校验不中断**：店铺码/货号无法识别、数量非 1-9999、同时段商品已限购 → 第{n}行错误文案记入 error_desc（≤101 条）跳过；"
							+ "行号 n=k+(page-1)*page_size+1。**成功恒 data=[\"success\"]（List<String>）**，部分行失败亦然（错误见错误下载端点）。"
							+ "副作用（@Transactional）：逐有效行 DELETE 同 limit+distributor+item 旧行 → 跨活动同时段重叠检查 → INSERT promotions_limit_item"
							+ "（distributor_id=店铺、时间=活动起止、name/pics/spec 空、price=0）；UPDATE promotions_limit："
							+ "error_desc 分号 join（page=1 重置，page>1 追加既有）、valid_item_num=(page-1)*page_size+本批行数、updated=now、page=1 写 total_item_num=total_count。"
							+ "无异步任务。POST 触发 @ShopLog。"
							+ "@Activated(promotions.limit_items.save) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.limit_items.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsLimitItemsSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-body",
															summary = "首批导入 2 行（店铺码/货号/限购数量）",
															value =
																	"{\"limit_id\":1,\"item_data\":[[\"S001\",\"BN1001\",2],[\"S002\",\"BN1002\",5]],"
																			+ "\"total_count\":2,\"page\":1,\"page_size\":100}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，**data 恒 [\"success\"]**（行级软失败不改变）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 PromotionsLimitItemsSaveBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsLimitItemsSaveSuccessEnvelopeDoc.class,
													PromotionsLimitItemsSaveBizFailEnvelopeDoc.class,
													PromotionsLimitItemsSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 恒 [\"success\"]，含部分行软失败情形）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[\"success\"]}"),
									@ExampleObject(
											name = "fail-limit-id",
											summary = "limit_id 缺失/非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动ID不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-item-data",
											summary = "item_data 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"限购数量数据不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-parse",
											summary = "item_data 解析失败/空数组（嵌入 422，硬编码）",
											value = "{\"data\":{\"message\":\"限购数量解析错误！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-stores-300",
											summary = "去重店铺码超 300（嵌入 422）",
											value = "{\"data\":{\"message\":\"一次最多导入300个店铺\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "活动查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.limit_items.save】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "promotions.limit_items.save")
	@PostMapping(value = "/limit_items_save", name = "保存限购商品", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<List<String>>> saveLimitItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		merged.put("company_id", readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request)));
		merged.put("use_bound", "normal");
		List<String> ok = limitSaleItemUploadService.saveLimitItems(merged);
		return ResponseEntity.ok(ApiResult.ok(ok));
	}

	@Operation(
			summary = "取消限购",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：limitId（**必填正整数**；空白/非数字/≤0 → 嵌入 422「取消失败」）。"
							+ "**不校验活动状态（未开始/进行中/已结束均可取消，可重复）**；查无/UPDATE 0 行/重查消失/任何异常 → **统一 422「取消失败」**（服务 catch-all，本地化）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=取消后活动行恒 18 键（**无 items**；id 字符串化、数组已解析、"
							+ "rule JSON 串、start_time/end_time 为 Unix 秒整数，end_time=now-1）。"
							+ "副作用（@Transactional）：UPDATE promotions_limit end_time=now-1/updated=now + UPDATE 全部 promotions_limit_item 行同值；"
							+ "不删行、不清计数、无异步任务。DELETE 触发 @ShopLog。"
							+ "@Activated(promotions.limit.cancel) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.limit.cancel")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 18 键（end_time=now-1）。"
								+ "业务失败：data.status_code=422「取消失败」（**所有失败统一文案**）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsLimitCancelSuccessEnvelopeDoc.class,
													PromotionsLimitCancelBizFailEnvelopeDoc.class,
													PromotionsLimitCancelActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "取消成功（18 键；end_time=now-1，时间为 Unix 秒整数）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"limit_id\":\"1\",\"company_id\":\"1\",\"li"
																	+ "mit_name\":\"双12限购\",\"limit_type\":\"global\",\"total_item_num\":10,\"valid_item_num\":"
																	+ "8,\"error_desc\":null,\"valid_grade\":[\"1\",\"2\"],\"rule\":\"{\\\"day\\\":1,\\\"limit"
																	+ "\\\":2}\",\"start_time\":1765296000,\"end_time\":1764892799,\"use_bound\":1,\"tag_ids\":"
																	+ "[],\"brand_ids\":[],\"created\":1764806400,\"updated\":1764892800,\"source_type\":\"admi"
																	+ "n\",\"source_id\":\"0\"}}"),
									@ExampleObject(
											name = "fail-cancel",
											summary = "limitId 非法/查无/任何异常（嵌入 422，统一文案）",
											value = "{\"data\":{\"message\":\"取消失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.limit.cancel】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（本端点服务内 catch-all，业务异常均转 422「取消失败」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "limitId", required = true,
			description = "限购活动 ID（**必填正整数**；空白/非数字/≤0 → 嵌入 422「取消失败」；查无同文案；可重复取消）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.limit.cancel")
	@DeleteMapping(value = "/limit/cancel/{limitId}", name = "取消限购")
	public ResponseEntity<ApiResult<Map<String, Object>>> cancel(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("limitId") String limitId) {
		Locale loc =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		long parsedLimitId;
		try {
			if (!StringUtils.hasText(limitId == null ? "" : limitId.trim())) {
				throw new NumberFormatException();
			}
			parsedLimitId = Long.parseLong(limitId.trim());
			if (parsedLimitId <= 0L) {
				throw new NumberFormatException();
			}
		} catch (NumberFormatException e) {
			throw new ResourceException(messageSource.getMessage("promotions.limit.cancel_failed", null, loc));
		}
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		Map<String, Object> data = limitPromotionCancelService.cancel(parsedLimitId, companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parseIntDefault(Object v, int dft) {
		if (v == null) {
			return dft;
		}
		try {
			if (v instanceof Number n) {
				return n.intValue();
			}
			return Integer.parseInt(String.valueOf(v).trim());
		} catch (NumberFormatException e) {
			return dft;
		}
	}

	private static MultipartFile extractOptionalMultipartFile(HttpServletRequest request, String partName) {
		if (request instanceof MultipartHttpServletRequest mp) {
			return mp.getFile(partName);
		}
		return null;
	}

	private long parseDeleteLimitItemPositiveId(
			Map<String, Object> merged, String fieldKey, Locale loc, String messageKey) {
		if (merged.get(fieldKey) == null
				|| !StringUtils.hasText(Objects.toString(merged.get(fieldKey), "").trim())) {
			throw new ResourceException(messageSource.getMessage(messageKey, null, loc));
		}
		Object v = merged.get(fieldKey);
		try {
			long n = v instanceof Number ? ((Number) v).longValue() : Long.parseLong(String.valueOf(v).trim());
			if (n < 1L) {
				throw new ResourceException(messageSource.getMessage(messageKey, null, loc));
			}
			return n;
		} catch (NumberFormatException e) {
			throw new ResourceException(messageSource.getMessage(messageKey, null, loc));
		}
	}

	private static Map<String, Object> mergeInput(HttpServletRequest request, Map<String, Object> body) {
		LinkedHashMap<String, Object> input = new LinkedHashMap<>();
		request.getParameterMap()
				.forEach(
						(k, v) -> {
							if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
								input.put(k, v[0]);
							}
						});
		if (body != null) {
			input.putAll(body);
		}
		return input;
	}

	private static Map<String, Object> readOperatorJwtMap(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		LinkedHashMap<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			Object k = e.getKey();
			if (k != null) {
				out.put(k.toString(), e.getValue());
			}
		}
		return out;
	}

	private static long readCompanyIdFromOperatorJwtMap(Map<String, Object> ud) {
		Object v = ud.get("company_id");
		if (v == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
			if (id <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
	}

	private static long readSourceIdFromOperatorJwtMap(Map<String, Object> ud) {
		Object v = ud.get("distributor_id");
		if (v == null) {
			return 0L;
		}
		try {
			return v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static String readOperatorTypeFromOperatorJwtMap(Map<String, Object> ud) {
		Object v = ud.get("operator_type");
		if (v == null) {
			return "admin";
		}
		String s = v.toString().trim();
		return StringUtils.hasText(s) ? s : "admin";
	}
}
