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

package cn.shopex.ecshopx.pointsmall.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsCreateBodyDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsDeleteValidationFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsDetailValidationFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsListValidationFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsSetCategoryActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsSetCategoryBizFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsSetCategoryBodyDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsSetCategorySuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsSetSortActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsSetSortBizFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsSetSortBodyDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsSetSortSuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsSetTemplateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsSetTemplateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsSetTemplateBodyDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsSetTemplateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsStatusUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsStatusUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsStatusUpdateBodyDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsStatusUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsStoreUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsStoreUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsStoreUpdateBodyDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsStoreUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsUpdateBodyDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.service.PointsmallItemsAdminDetailAttributeEnricher;
import cn.shopex.ecshopx.pointsmall.service.PointsmallItemsAdminDetailService;
import cn.shopex.ecshopx.pointsmall.service.PointsmallItemsAdminListService;
import cn.shopex.ecshopx.pointsmall.service.PointsmallItemsBatchStatusUpdateService;
import cn.shopex.ecshopx.pointsmall.service.PointsmallItemsBatchStoreUpdateService;
import cn.shopex.ecshopx.pointsmall.service.PointsmallItemsCreateService;
import cn.shopex.ecshopx.pointsmall.service.PointsmallItemsDeleteService;
import cn.shopex.ecshopx.pointsmall.service.PointsmallItemsRelCatsWriteService;
import cn.shopex.ecshopx.pointsmall.service.PointsmallItemsSortUpdateService;
import cn.shopex.ecshopx.pointsmall.service.PointsmallItemsTemplateWriteService;
import cn.shopex.ecshopx.pointsmall.validation.PointsmallItemsCreateParamValidator;
import cn.shopex.ecshopx.pointsmall.web.PointsmallAdminRequestMerge;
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
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-点商城商品", description = "积分商品列表/详情/创建/更新/删除/批量操作（pointsmall items）")
@RestController("pointsmallItemsAdminV1")
@RequestMapping("/api/v1/pointsmall")
public class ItemsController {

	private final PointsmallItemsCreateParamValidator pointsmallItemsCreateParamValidator;
	private final PointsmallItemsCreateService pointsmallItemsCreateService;
	private final PointsmallItemsRelCatsWriteService pointsmallItemsRelCatsWriteService;
	private final PointsmallItemsSortUpdateService pointsmallItemsSortUpdateService;
	private final PointsmallItemsTemplateWriteService pointsmallItemsTemplateWriteService;
	private final PointsmallItemsBatchStatusUpdateService pointsmallItemsBatchStatusUpdateService;
	private final PointsmallItemsBatchStoreUpdateService pointsmallItemsBatchStoreUpdateService;
	private final PointsmallItemsAdminListService pointsmallItemsAdminListService;
	private final PointsmallItemsAdminDetailService pointsmallItemsAdminDetailService;
	private final PointsmallItemsAdminDetailAttributeEnricher pointsmallItemsAdminDetailAttributeEnricher;
	private final PointsmallItemsDeleteService pointsmallItemsDeleteService;

	public ItemsController(
			PointsmallItemsCreateParamValidator pointsmallItemsCreateParamValidator,
			PointsmallItemsCreateService pointsmallItemsCreateService,
			PointsmallItemsRelCatsWriteService pointsmallItemsRelCatsWriteService,
			PointsmallItemsSortUpdateService pointsmallItemsSortUpdateService,
			PointsmallItemsTemplateWriteService pointsmallItemsTemplateWriteService,
			PointsmallItemsBatchStatusUpdateService pointsmallItemsBatchStatusUpdateService,
			PointsmallItemsBatchStoreUpdateService pointsmallItemsBatchStoreUpdateService,
			PointsmallItemsAdminListService pointsmallItemsAdminListService,
			PointsmallItemsAdminDetailService pointsmallItemsAdminDetailService,
			PointsmallItemsAdminDetailAttributeEnricher pointsmallItemsAdminDetailAttributeEnricher,
			PointsmallItemsDeleteService pointsmallItemsDeleteService) {
		this.pointsmallItemsCreateParamValidator = pointsmallItemsCreateParamValidator;
		this.pointsmallItemsCreateService = pointsmallItemsCreateService;
		this.pointsmallItemsRelCatsWriteService = pointsmallItemsRelCatsWriteService;
		this.pointsmallItemsSortUpdateService = pointsmallItemsSortUpdateService;
		this.pointsmallItemsTemplateWriteService = pointsmallItemsTemplateWriteService;
		this.pointsmallItemsBatchStatusUpdateService = pointsmallItemsBatchStatusUpdateService;
		this.pointsmallItemsBatchStoreUpdateService = pointsmallItemsBatchStoreUpdateService;
		this.pointsmallItemsAdminListService = pointsmallItemsAdminListService;
		this.pointsmallItemsAdminDetailService = pointsmallItemsAdminDetailService;
		this.pointsmallItemsAdminDetailAttributeEnricher = pointsmallItemsAdminDetailAttributeEnricher;
		this.pointsmallItemsDeleteService = pointsmallItemsDeleteService;
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<?> handleBadRequest(BadRequestException ex) {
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
			summary = "添加商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」→ 真实 401 包装信封 code=401001）。"
							+ "入参双通道：JSON CT → merged=query+body（body 覆盖）；非 JSON 有 body 仅 body，无 body 仅 query。"
							+ "控制器强制：company_id=JWT、operator_type 透传、origincountry_id 缺省 0、**item_id 移除（恒新建）**。"
							+ "校验（422）：item_name/pics/sort（整数）/templates_id/brand_id/item_category 必填；consume_type ∈ every/all/notconsume；"
							+ "**item_type 归一缺省 normal 且仅 normal 有效**；goods_id 真值须正整数；多规格（nospec 非 true）spec_items 必填数组；"
							+ "pics/spec_images 格式校验；is_medicine=1 药品设置校验。服务层异常统一转 Resource 原文 422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true，**不返回 item_id**）。"
							+ "副作用：INSERT pointsmall_items（多规格逐 spec_items 建 SKU，最低价/首个 onsale/首个为默认）"
							+ "+ 统一回写 default_item_id/goods_id/is_default + Redis 库存（store>0）+ 规格/参数/品牌/分类关联"
							+ "（isCreateRelData 仅显式 false 跳过）+ 多语言写入 + 药品数据；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(pointsmall.goods.items.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pointsmall.goods.items.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "添加商品请求体（6 必填键 + 可选键；多规格须 spec_items；同名 query 等价被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PointsmallItemsCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"item_name\":\"示例商品\",\"pics\":[\"https://example.com/p.jpg\"],\"sort\":1,"
																			+ "\"item_type\":\"normal\",\"templates_id\":1,\"brand_id\":1,"
																			+ "\"item_category\":[1],\"nospec\":\"true\",\"point\":100,\"store\":100}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422（必填/枚举/格式/药品校验/服务层异常原文）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointsmallItemsCreateSuccessEnvelopeDoc.class,
													PointsmallItemsCreateBizFailEnvelopeDoc.class,
													PointsmallItemsCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "商品名缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-spec",
											summary = "多规格缺 spec_items（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写规格商品数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pointsmall.goods.items.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map/company_id 非法抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（服务层异常已统一转 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pointsmall.goods.items.create")
	@PostMapping(value = "/goods/items", name = "添加商品", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> createItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = new LinkedHashMap<>((Map<String, Object>) jwtMap);
		long companyId = PointsmallAdminRequestMerge.readRequiredLong(ud, "company_id");

		Map<String, Object> merged = PointsmallAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		if (!merged.containsKey("origincountry_id") || merged.get("origincountry_id") == null) {
			merged.put("origincountry_id", 0);
		}
		merged.put("company_id", companyId);
		if (ud.get("operator_type") != null) {
			merged.put("operator_type", ud.get("operator_type"));
		}
		merged.remove("item_id");

		pointsmallItemsCreateParamValidator.validate(merged);
		pointsmallItemsCreateService.addItems(merged);
		return ApiResult.ok(Map.of("status", true));
	}

	@Operation(
			summary = "更新商品运费模板",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」→ 真实 401 包装信封 code=401001）。"
							+ "入参双通道：JSON CT → merged=query+body（body 覆盖）；非 JSON 有 body 仅 body，无 body 仅 query。仅读 2 键（均必填）："
							+ "templates_id（**1 ≤ 整数 ≤ Integer.MAX_VALUE**；违规 → 422「请选择运费模板」）、"
							+ "item_id（Number/数字串单值或非空集合；违规 → 422「请选择商品」）。"
							+ "逐 item_id 查商品：查无 → 422「商品不存在」；公司不符 → 422「请确认您的商品信息后再提交.」；"
							+ "按 **default_item_id=item_id 更新全部 SKU templates_id**；持久化异常 → 422「运费模板更新失败，请稍后重试」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用：UPDATE pointsmall_items templates_id/updated（default_item_id+company_id 全 SKU）；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(pointsmall.goods.items.templates_change) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pointsmall.goods.items.templates_change",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新商品运费模板请求体（templates_id/item_id 必填；同名 query 等价被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PointsmallItemsSetTemplateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"templates_id\":1,\"item_id\":[1]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422（请选择运费模板 / 请选择商品 / 商品不存在 / 请确认您的商品信息后再提交. /"
								+ " 运费模板更新失败，请稍后重试）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointsmallItemsSetTemplateSuccessEnvelopeDoc.class,
													PointsmallItemsSetTemplateBizFailEnvelopeDoc.class,
													PointsmallItemsSetTemplateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "运费模板更新成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-template",
											summary = "templates_id 缺失/越界（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择运费模板\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-item",
											summary = "商品查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pointsmall.goods.items.templates_change】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map/company_id 非法抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（持久化异常已转 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pointsmall.goods.items.templates_change")
	@PostMapping(value = "/goods/setItemsTemplate", name = "更新商品运费模板", produces = MediaType.APPLICATION_JSON_VALUE)
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	public ResponseEntity<ApiResult<Map<String, Object>>> setItemsTemplate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = new LinkedHashMap<>((Map<String, Object>) jwtMap);
		Map<String, Object> merged = PointsmallAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		long companyId = PointsmallAdminRequestMerge.readRequiredLong(ud, "company_id");
		int templatesId = parseRequiredTemplatesIdForPointsmallSetItemsTemplate(merged.get("templates_id"));
		List<Long> itemIds = parseRequiredItemIdsForPointsmallSetItemsTemplate(merged.get("item_id"));
		pointsmallItemsTemplateWriteService.setItemsTemplate(companyId, templatesId, itemIds);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static int parseRequiredTemplatesIdForPointsmallSetItemsTemplate(Object raw) {
		if (raw == null) {
			throw new BadRequestException("请选择运费模板");
		}
		if (raw instanceof Number n) {
			long l = n.longValue();
			if (l < 1L || l > (long) Integer.MAX_VALUE) {
				throw new BadRequestException("请选择运费模板");
			}
			return (int) l;
		}
		if (raw instanceof String s) {
			if (!StringUtils.hasText(s.trim())) {
				throw new BadRequestException("请选择运费模板");
			}
			long l;
			try {
				l = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new BadRequestException("请选择运费模板");
			}
			if (l < 1L || l > (long) Integer.MAX_VALUE) {
				throw new BadRequestException("请选择运费模板");
			}
			return (int) l;
		}
		throw new BadRequestException("请选择运费模板");
	}

	private static List<Long> parseRequiredItemIdsForPointsmallSetItemsTemplate(Object raw) {
		if (raw == null) {
			throw new BadRequestException("请选择商品");
		}
		if (raw instanceof Number n) {
			return List.of(n.longValue());
		}
		if (raw instanceof String s) {
			if (!StringUtils.hasText(s.trim())) {
				throw new BadRequestException("请选择商品");
			}
			try {
				return List.of(Long.parseLong(s.trim()));
			} catch (NumberFormatException e) {
				throw new BadRequestException("请选择商品");
			}
		}
		if (raw instanceof Collection<?> col) {
			if (col.isEmpty()) {
				throw new BadRequestException("请选择商品");
			}
			List<Long> out = new ArrayList<>();
			for (Object el : col) {
				if (el instanceof Number num) {
					out.add(num.longValue());
				} else if (el instanceof String es) {
					if (!StringUtils.hasText(es.trim())) {
						throw new BadRequestException("请选择商品");
					}
					try {
						out.add(Long.parseLong(es.trim()));
					} catch (NumberFormatException e) {
						throw new BadRequestException("请选择商品");
					}
				} else {
					throw new BadRequestException("请选择商品");
				}
			}
			if (out.isEmpty()) {
				throw new BadRequestException("请选择商品");
			}
			return out;
		}
		throw new BadRequestException("请选择商品");
	}

	@Operation(
			summary = "更新商品分类",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」→ 真实 401 包装信封 code=401001）。"
							+ "入参双通道：JSON CT → merged=query+body（body 覆盖）；非 JSON 有 body 仅 body，无 body 仅 query。仅读 2 键（均必填）："
							+ "item_id / category_id——Number 单值 / 数字字符串单值 / 非空集合（元素 Number 或数字字符串）；"
							+ "null/空白/空集合/非数字元素/其他类型 → 422「请选择商品和分类的数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用（@Transactional）：**先删 itemIds 全部旧分类关联，再逐 item×category 插入**（catId≤0 跳过）；"
							+ "插入 0 行/持久化异常 → Resource「商品关联分类出错，请检查后重试」嵌入 422（事务回滚）；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(pointsmall.goods.items.category_change) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pointsmall.goods.items.category_change",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新商品分类请求体（item_id/category_id 必填；同名 query 等价被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PointsmallItemsSetCategoryBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"item_id\":[1],\"category_id\":[1,2]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422（请选择商品和分类的数据 / 商品关联分类出错，请检查后重试）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointsmallItemsSetCategorySuccessEnvelopeDoc.class,
													PointsmallItemsSetCategoryBizFailEnvelopeDoc.class,
													PointsmallItemsSetCategoryActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "分类关联重写成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-params",
											summary = "item_id/category_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择商品和分类的数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-persist",
											summary = "持久化失败（嵌入 422，事务回滚）",
											value = "{\"data\":{\"message\":\"商品关联分类出错，请检查后重试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pointsmall.goods.items.category_change】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map/company_id 非法抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（持久化异常已转 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pointsmall.goods.items.category_change")
	@PostMapping(value = "/goods/setItemsCategory", name = "更新商品分类", produces = MediaType.APPLICATION_JSON_VALUE)
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	public ResponseEntity<ApiResult<Map<String, Object>>> setItemsCategory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = new LinkedHashMap<>((Map<String, Object>) jwtMap);
		Map<String, Object> merged = PointsmallAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		long companyId = PointsmallAdminRequestMerge.readRequiredLong(ud, "company_id");
		List<Long> itemIds = parseRequiredItemOrCategoryIdsForSetItemsCategory(merged.get("item_id"));
		List<Long> categoryIds = parseRequiredItemOrCategoryIdsForSetItemsCategory(merged.get("category_id"));
		pointsmallItemsRelCatsWriteService.setItemsCategoryTransactional(companyId, itemIds, categoryIds);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static List<Long> parseRequiredItemOrCategoryIdsForSetItemsCategory(Object raw) {
		if (raw == null) {
			throw new BadRequestException("请选择商品和分类的数据");
		}
		if (raw instanceof Number n) {
			return List.of(n.longValue());
		}
		if (raw instanceof String s) {
			if (!StringUtils.hasText(s.trim())) {
				throw new BadRequestException("请选择商品和分类的数据");
			}
			try {
				return List.of(Long.parseLong(s.trim()));
			} catch (NumberFormatException e) {
				throw new BadRequestException("请选择商品和分类的数据");
			}
		}
		if (raw instanceof Collection<?> col) {
			if (col.isEmpty()) {
				throw new BadRequestException("请选择商品和分类的数据");
			}
			List<Long> out = new ArrayList<>();
			for (Object el : col) {
				if (el instanceof Number num) {
					out.add(num.longValue());
				} else if (el instanceof String es) {
					if (!StringUtils.hasText(es.trim())) {
						throw new BadRequestException("请选择商品和分类的数据");
					}
					try {
						out.add(Long.parseLong(es.trim()));
					} catch (NumberFormatException e) {
						throw new BadRequestException("请选择商品和分类的数据");
					}
				} else {
					throw new BadRequestException("请选择商品和分类的数据");
				}
			}
			if (out.isEmpty()) {
				throw new BadRequestException("请选择商品和分类的数据");
			}
			return out;
		}
		throw new BadRequestException("请选择商品和分类的数据");
	}

	@Operation(
			summary = "获取商品列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」→ 真实 401 包装信封 code=401001）。"
							+ "入参仅 query。**page/pageSize 前置校验必填**（缺失/非整数/page<1/超 int → BadRequest「获取商品列表出错.」"
							+ "+ errors 字段错误〔局部 @ExceptionHandler 透出〕→ HTTP 200 嵌入 422）。"
							+ "过滤（与导出端点同源）：templates_id/regions_id（多值逗号拼接）/keywords（item_name 模糊）/nospec（键存在即透传）/"
							+ "approve_status（processing・rejected → audit_status 分流）/item_id（多值）/main_cat_id（类目展开）/"
							+ "category（类目树 item_id，**空/交集空 → 空结果**）/item_type（**缺省 services**）/store_gt・lt（≠0）/"
							+ "price_gt・lt（数值非 0 → point 比较）/brand_id（≠0）/item_bn（预查 default_item_id，**查无 → 空结果**）。"
							+ "is_sku=true（任一值 trim \"true\"）→ **SKU 分支 69 键行**（item_id 过滤非空转 default_item_id 且不分页全量）；"
							+ "否则主分支 66 键行（is_default=true；pageSize≤0 归 10，上限 2000）。排序 item_id DESC。"
							+ "country_code：query → RequestLangTag（非 zh-CN）→ JWT country_code → zh-CN（item_name/brief/intro/类目名多语言切片）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Long）/list（双分支行 oneOf）。"
							+ "副作用：**无**（只读 SELECT + 多语言查询）；GET 不触发 @ShopLog。"
							+ "@Activated(pointsmall.goods.items.lists) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pointsmall.goods.items.lists")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（主分支 66 键 / SKU 69 键）。"
								+ "业务失败：data.status_code=422「获取商品列表出错.」+ errors（page/pageSize 校验）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointsmallItemsListSuccessEnvelopeDoc.class,
													PointsmallItemsListValidationFailEnvelopeDoc.class,
													PointsmallItemsListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-normal",
											summary = "主分支（66 键行，节选示意完整字段见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"item_id\":1,"
															+ "\"item_name\":\"示例商品\",\"itemName\":\"示例商品\",\"point\":100,\"store\":100,"
															+ "\"is_default\":true,\"nospec\":true,\"item_cat_id\":[1],\"type_labels\":[],"
															+ "\"itemMainCatName\":\"示例类目\",\"itemCatName\":[\"[示例类目]\"]}]}}"),
									@ExampleObject(
											name = "success-sku",
											summary = "SKU 分支（69 键行，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"item_id\":2,"
															+ "\"default_item_id\":1,\"is_gift\":0,\"goods_store\":100,\"item_spec\":[],"
															+ "\"item_spec_desc\":\"\",\"type_labels\":[],\"itemCatName\":[]}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "类目树空/货号查无（total_count=0，list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 缺失（嵌入 422 + errors）",
											value =
													"{\"data\":{\"message\":\"获取商品列表出错.\",\"status_code\":422,"
															+ "\"errors\":{\"page\":[\"validation.required\"]}}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pointsmall.goods.items.lists】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map/company_id 非法抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；过滤参数强转 NumberFormatException 也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = true,
			description = "页码（**前置校验必填**：正整数 ≤ Integer.MAX_VALUE；缺失 → validation.required；非整数 → validation.integer；<1 → validation.min.numeric）",
			schema = @Schema(type = "integer"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
			description = "每页条数（**前置校验必填整数**；服务层 ≤0 归 10，上限 2000；SKU 全量分支忽略）",
			schema = @Schema(type = "integer"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "country_code", required = false,
			description = "语言切片（query 优先 → RequestLangTag → JWT country_code → zh-CN）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Parameter(in = ParameterIn.QUERY, name = "templates_id", required = false,
			description = "运费模板 ID（真值 → int 精确）", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "regions_id", required = false,
			description = "产地地区 ID（多值 regions_id[] 逗号拼接）", schema = @Schema(type = "string"), example = "")
	@Parameter(in = ParameterIn.QUERY, name = "keywords", required = false,
			description = "商品名关键词（真值 → item_name contains）", schema = @Schema(type = "string"), example = "")
	@Parameter(in = ParameterIn.QUERY, name = "nospec", required = false,
			description = "是否单规格（键存在即透传过滤）", schema = @Schema(type = "string"), example = "true")
	@Parameter(in = ParameterIn.QUERY, name = "approve_status", required = false,
			description = "状态（processing/rejected → audit_status；其他 → approve_status 精确）",
			schema = @Schema(type = "string"), example = "onsale")
	@Parameter(in = ParameterIn.QUERY, name = "item_id", required = false,
			description = "商品 ID（多值 item_id[]；与 category 树交集；SKU 分支转 default_item_id）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "main_cat_id", required = false,
			description = "主类目 ID（展开点商城类目集合 → item_category IN）", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "category", required = false,
			description = "类目 ID（类目树 item_id 集合；空/与 item_id 交集空 → 空结果）", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "item_type", required = false,
			description = "商品类型（缺省 services）", schema = @Schema(type = "string", defaultValue = "services"), example = "services")
	@Parameter(in = ParameterIn.QUERY, name = "store_gt", required = false,
			description = "库存下限（int ≠0 → store > 值；解析失败忽略）", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "store_lt", required = false,
			description = "库存上限（≠0 → store < 值）", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "price_gt", required = false,
			description = "积分下限（数值非 0 → point > int 值）", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "price_lt", required = false,
			description = "积分上限（数值非 0 → point < int 值）", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "brand_id", required = false,
			description = "品牌 ID（数值非 0 才精确）", schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "item_bn", required = false,
			description = "默认商品货号（预查 default_item_id 集合；查无 → 空结果）", schema = @Schema(type = "string"), example = "")
	@Parameter(in = ParameterIn.QUERY, name = "is_sku", required = false,
			description = "SKU 分支开关（任一值 trim 严格 \"true\" → SKU 行 69 键；item_id 过滤非空时不分页全量）",
			schema = @Schema(type = "string"), example = "false")
	@Activated(routeAlias = "pointsmall.goods.items.lists")
	@GetMapping(value = "/goods/items", name = "获取商品列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsList(@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = new LinkedHashMap<>((Map<String, Object>) jwtMap);
		long companyId = PointsmallAdminRequestMerge.readRequiredLong(ud, "company_id");

		Map<String, List<String>> fieldErrors = validatePointsmallItemsListPageParams(request);
		if (!fieldErrors.isEmpty()) {
			throw new BadRequestException("获取商品列表出错.", fieldErrors);
		}

		Map<String, Object> data = pointsmallItemsAdminListService.list(request, companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static final Pattern INTEGER_STRING = Pattern.compile("^-?\\d+$");
	private static final Pattern POSITIVE_INTEGER_STRING = Pattern.compile("^\\d+$");

	private static Map<String, List<String>> validatePointsmallItemsListPageParams(HttpServletRequest request) {
		Map<String, List<String>> fieldErrors = new LinkedHashMap<>();
		validatePointsmallListPage(request.getParameter("page"), fieldErrors);
		validatePointsmallListPageSize(request.getParameter("pageSize"), fieldErrors);
		return fieldErrors;
	}

	private static void validatePointsmallListPage(String raw, Map<String, List<String>> fieldErrors) {
		if (raw == null || raw.trim().isEmpty()) {
			fieldErrors.put("page", List.of("validation.required"));
			return;
		}
		String s = raw.trim();
		if (!POSITIVE_INTEGER_STRING.matcher(s).matches()) {
			fieldErrors.put("page", List.of("validation.integer"));
			return;
		}
		long v;
		try {
			v = Long.parseLong(s);
		} catch (NumberFormatException e) {
			fieldErrors.put("page", List.of("validation.integer"));
			return;
		}
		if (v < 1L) {
			fieldErrors.put("page", List.of("validation.min.numeric"));
			return;
		}
		if (v > Integer.MAX_VALUE) {
			fieldErrors.put("page", List.of("validation.integer"));
		}
	}

	private static void validatePointsmallListPageSize(String raw, Map<String, List<String>> fieldErrors) {
		if (raw == null || raw.trim().isEmpty()) {
			fieldErrors.put("pageSize", List.of("validation.required"));
			return;
		}
		String s = raw.trim();
		if (!INTEGER_STRING.matcher(s).matches()) {
			fieldErrors.put("pageSize", List.of("validation.integer"));
			return;
		}
		try {
			Long.parseLong(s);
		} catch (NumberFormatException e) {
			fieldErrors.put("pageSize", List.of("validation.integer"));
		}
	}

	@Operation(
			summary = "获取商品详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」→ 真实 401 包装信封 code=401001）；"
							+ "authorizer_appid 宽松读（intro 组件补全/videos_url 判定）。"
							+ "入参仅 path item_id（前置校验：空白/非 ^\\\\d+$/<1 → BadRequest「获取商品详情出错.」+ errors〔局部 Advice 透出〕→ 嵌入 422）。"
							+ "查无/公司不符/**item_type 非 normal・services** → Resource「获取商品信息有误，请确认商品ID.」嵌入 422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 商品详情对象"
							+ "（**normal 79 键上限 / services 73 键上限**，见 PointsmallItemsDetailData）："
							+ "62 基础键（6 camel 别名；regions_id 拆数组/brand_logo 恒数组/nospec 布尔/pics/intro JSON 解码）"
							+ "+ 主类目路径树（27 键节点）/videos_url/条件 tencent_vid/distributor_sale_status/item_total_store（多规格 ΣSKU）"
							+ "/产地国 2 键/**tax_rate・cross_border_tax 恒 0**"
							+ "+ normal 分支规格 6 键（spec_items 元素 15 键；approve_status 多规格聚合 onsale>only_show>offline_sale>instock）"
							+ "+ enricher item_params_list 恒在/item_spec_list 条件（attribute_ids/attr_values_custom 临时键移除）。"
							+ "副作用：**无**（只读 + intro 组件补全查询）；GET 不触发 @ShopLog。"
							+ "@Activated(pointsmall.goods.items.detail) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pointsmall.goods.items.detail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 详情对象（normal 79 / services 73 键上限）。"
								+ "失败也走 HTTP 200：422「获取商品详情出错.」+ errors（ID 校验）/ 422「获取商品信息有误，请确认商品ID.」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointsmallItemsDetailSuccessEnvelopeDoc.class,
													PointsmallItemsDetailValidationFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													PointsmallItemsDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "商品详情（节选示意完整字段见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"item_id\":1,\"item_type\":\"normal\","
															+ "\"item_name\":\"示例商品\",\"nospec\":false,\"approve_status\":\"onsale\","
															+ "\"item_total_store\":100,\"spec_items\":[{\"item_id\":2,\"price\":9900,\"store\":50,"
															+ "\"is_default\":false,\"item_spec\":[]}],\"item_category\":[1],"
															+ "\"item_category_main\":[],\"item_params_list\":[],\"tax_rate\":0,"
															+ "\"distributor_sale_status\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "item_id 非整数（嵌入 422 + errors）",
											value =
													"{\"data\":{\"message\":\"获取商品详情出错.\",\"status_code\":422,"
															+ "\"errors\":{\"item_id\":[\"validation.integer\"]}}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无/公司不符/类型非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取商品信息有误，请确认商品ID.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pointsmall.goods.items.detail】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map/company_id 非法抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Parameter(in = ParameterIn.PATH, name = "item_id", required = true,
			description = "商品 ID（前置校验：正整数 ≤ long；空白 → validation.required；非整数 → validation.integer；<1 → validation.min.numeric）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "pointsmall.goods.items.detail")
	@GetMapping(value = "/goods/items/{item_id}", name = "获取商品详情", produces = MediaType.APPLICATION_JSON_VALUE)
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("item_id") String itemId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = new LinkedHashMap<>((Map<String, Object>) jwtMap);
		long companyId = PointsmallAdminRequestMerge.readRequiredLong(ud, "company_id");

		Map<String, List<String>> fieldErrors = validatePointsmallItemDetailId(itemId);
		if (!fieldErrors.isEmpty()) {
			throw new BadRequestException("获取商品详情出错.", fieldErrors);
		}
		long itemIdLong = Long.parseLong(itemId.trim());
		String authorizerAppid = ud.get("authorizer_appid") != null ? ud.get("authorizer_appid").toString() : null;

		Map<String, Object> result = pointsmallItemsAdminDetailService.getDetail(itemIdLong, companyId, authorizerAppid);
		if (result.isEmpty()) {
			throw new ResourceException("获取商品信息有误，请确认商品ID.");
		}
		Object co = result.get("company_id");
		long rowCompany = co instanceof Number n ? n.longValue() : 0L;
		if (rowCompany != companyId) {
			throw new ResourceException("获取商品信息有误，请确认商品ID.");
		}

		pointsmallItemsAdminDetailAttributeEnricher.enrichAttributeLists(companyId, result);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static Map<String, List<String>> validatePointsmallItemDetailId(String raw) {
		Map<String, List<String>> fieldErrors = new LinkedHashMap<>();
		if (raw == null || raw.trim().isEmpty()) {
			fieldErrors.put("item_id", List.of("validation.required"));
			return fieldErrors;
		}
		String s = raw.trim();
		if (!POSITIVE_INTEGER_STRING.matcher(s).matches()) {
			fieldErrors.put("item_id", List.of("validation.integer"));
			return fieldErrors;
		}
		try {
			long v = Long.parseLong(s);
			if (v < 1L) {
				fieldErrors.put("item_id", List.of("validation.min.numeric"));
			}
		} catch (NumberFormatException e) {
			fieldErrors.put("item_id", List.of("validation.integer"));
		}
		return fieldErrors;
	}

	@Operation(
			summary = "删除商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」→ 真实 401 包装信封 code=401001）。"
							+ "入参仅 path item_id（前置校验：空白 → validation.required；非 ^\\\\d+$ /超 long → validation.integer；<1 → validation.min.numeric；"
							+ "违规 → BadRequest「删除商品出错.」+ errors〔局部 @ExceptionHandler 透出〕→ HTTP 200 嵌入 422）。"
							+ "商品查无/company_id 不符 → Resource「删除商品信息有误」嵌入 422。"
							+ "**成功为 HTTP 200 空响应体（ResponseEntity<Void>，无 body，非 ApiResult）**。"
							+ "副作用（@Transactional）：**多规格商品按 default_item_id 级联删除全部 SKU**（单规格仅自身）——"
							+ "逐 SKU DELETE pointsmall_items + Redis 库存删除 + item_rel_attributes 删除；默认商品 rel_cats 删除；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(pointsmall.goods.items.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pointsmall.goods.items.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**成功：空响应体（ResponseEntity<Void>，无 body）**；oneOf 仅描述失败信封。"
								+ "失败也走 HTTP 200：422「删除商品出错.」+ errors（ID 校验）/ 422「删除商品信息有误」（查无/公司不符）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointsmallItemsDeleteValidationFailEnvelopeDoc.class,
													PointsmallItemsDeleteBizFailEnvelopeDoc.class,
													PointsmallItemsDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-id",
											summary = "item_id 非整数（嵌入 422 + errors）",
											value =
													"{\"data\":{\"message\":\"删除商品出错.\",\"status_code\":422,"
															+ "\"errors\":{\"item_id\":[\"validation.integer\"]}}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "商品查无/公司不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"删除商品信息有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pointsmall.goods.items.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map/company_id 非法抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Parameter(in = ParameterIn.PATH, name = "item_id", required = true,
			description = "商品 ID（前置校验：正整数 ≤ long；空白 → validation.required；非整数 → validation.integer；<1 → validation.min.numeric）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "pointsmall.goods.items.delete")
	@DeleteMapping(value = "/goods/items/{item_id}", name = "删除商品")
	public ResponseEntity<Void> deleteItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("item_id") String itemId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = new LinkedHashMap<>((Map<String, Object>) jwtMap);
		long companyId = PointsmallAdminRequestMerge.readRequiredLong(ud, "company_id");

		Map<String, List<String>> fieldErrors = validatePointsmallItemDetailId(itemId);
		if (!fieldErrors.isEmpty()) {
			throw new BadRequestException("删除商品出错.", fieldErrors);
		}
		long id = Long.parseLong(itemId.trim());
		pointsmallItemsDeleteService.deleteByItemId(companyId, id);
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "更新商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」→ 真实 401 包装信封 code=401001）。"
							+ "入参：path item_id（**强制覆盖 merged.item_id**）+ 双通道 body（JSON CT → query+body 覆盖，否则 body 优先）；"
							+ "company_id=JWT、operator_type 透传、origincountry_id 缺省 0。"
							+ "校验（422）：item_id 正整数（小数/科学计数须整值，否则「请确认您所编辑的商品是否存在」）"
							+ "+ item_name/pics/sort（整数）必填 + consume_type 枚举 + **item_type 仅 normal**"
							+ "（**不校验 templates_id/brand_id/item_category 必填**——区别于创建）。"
							+ "商品查无/非本公司 → 422「更新的商品无效」；**多规格逐 spec_items upsert（行 item_id>0 更新，缺失 SKU 删除 + Redis 库存删除）**；"
							+ "单规格按 path item_id 更新；SKU 非本公司/UPDATE 0 行 → 422「更新的商品无效」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true，不返回 item_id）。"
							+ "副作用：UPDATE pointsmall_items + 缺失 SKU DELETE + 统一回写 default_item_id/goods_id/is_default + Redis 库存"
							+ "+ 规格/参数/品牌/分类关联重写（isCreateRelData 非 false）+ 多语言 + 药品数据；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(pointsmall.goods.items.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pointsmall.goods.items.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新商品请求体（item_name/pics/sort 必填；多规格须 spec_items；消费键与创建同源）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PointsmallItemsUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"item_name\":\"示例商品\",\"pics\":[\"https://example.com/p.jpg\"],\"sort\":1,"
																			+ "\"item_type\":\"normal\",\"nospec\":\"true\",\"point\":100,\"store\":100}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422（请确认您所编辑的商品是否存在 / 更新的商品无效 / 必填・枚举・格式校验 / 服务层异常原文）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointsmallItemsUpdateSuccessEnvelopeDoc.class,
													PointsmallItemsUpdateBizFailEnvelopeDoc.class,
													PointsmallItemsUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-invalid-item",
											summary = "商品查无/非本公司（嵌入 422）",
											value = "{\"data\":{\"message\":\"更新的商品无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "path item_id 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"请确认您所编辑的商品是否存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pointsmall.goods.items.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map/company_id 非法抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（服务层异常已统一转 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "item_id", required = true,
			description = "商品 ID（**强制覆盖 body item_id**；正整数，小数/科学计数须整值，否则嵌入 422「请确认您所编辑的商品是否存在」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "pointsmall.goods.items.update")
	@PutMapping(value = "/goods/items/{item_id}", name = "更新商品", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> updateItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("item_id") String itemId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = new LinkedHashMap<>((Map<String, Object>) jwtMap);
		long companyId = PointsmallAdminRequestMerge.readRequiredLong(ud, "company_id");

		Map<String, Object> merged = PointsmallAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		merged.put("item_id", itemId);
		if (!merged.containsKey("origincountry_id") || merged.get("origincountry_id") == null) {
			merged.put("origincountry_id", 0);
		}
		merged.put("company_id", companyId);
		if (ud.get("operator_type") != null) {
			merged.put("operator_type", ud.get("operator_type"));
		}

		pointsmallItemsCreateParamValidator.validateForUpdate(merged);
		pointsmallItemsCreateService.addItems(merged);
		return ApiResult.ok(Map.of("status", true));
	}

	@Operation(
			summary = "更新商品排序",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」→ 真实 401 包装信封 code=401001）。"
							+ "入参双通道：JSON CT → merged=query+body（body 覆盖）；非 JSON 有 body 仅 body，无 body 仅 query。仅读 2 键（均必填）："
							+ "item_id（Number/parseLong；null/非数字 → 422「item_id 缺失或无效」）、"
							+ "sort（**0 ≤ 整数 ≤ Integer.MAX_VALUE**，小数须整值；违规 → 422「请填写排序编号」）。"
							+ "商品查无/公司不符 → Resource「请确认您的商品信息后再提交。」嵌入 422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用：UPDATE pointsmall_items SET sort/updated（item_id）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(pointsmall.goods.items.sort) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pointsmall.goods.items.sort",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新商品排序请求体（item_id/sort 必填；同名 query 等价被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PointsmallItemsSetSortBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"item_id\":1,\"sort\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422（item_id 缺失或无效 / 请填写排序编号 / 请确认您的商品信息后再提交。）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointsmallItemsSetSortSuccessEnvelopeDoc.class,
													PointsmallItemsSetSortBizFailEnvelopeDoc.class,
													PointsmallItemsSetSortActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "排序更新成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-sort",
											summary = "sort 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写排序编号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-item",
											summary = "商品查无/公司不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"请确认您的商品信息后再提交。\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pointsmall.goods.items.sort】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map/company_id 非法抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Activated(routeAlias = "pointsmall.goods.items.sort")
	@PostMapping(value = "/goods/setItemsSort", name = "更新商品排序", produces = MediaType.APPLICATION_JSON_VALUE)
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	public ResponseEntity<ApiResult<Map<String, Object>>> setItemsSort(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = new LinkedHashMap<>((Map<String, Object>) jwtMap);
		Map<String, Object> merged = PointsmallAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		long companyId = PointsmallAdminRequestMerge.readRequiredLong(ud, "company_id");
		long itemId = readRequiredLongFromMerged(merged, "item_id");
		int sort = parseRequiredSort(merged.get("sort"));
		pointsmallItemsSortUpdateService.setItemsSort(companyId, itemId, sort);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static long readRequiredLongFromMerged(Map<?, ?> merged, String key) {
		Object v = merged.get(key);
		if (v == null) {
			throw new BadRequestException(key + " 缺失或无效");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			throw new BadRequestException(key + " 缺失或无效");
		}
	}

	private static int parseRequiredSort(Object sortRaw) {
		if (sortRaw == null) {
			throw new BadRequestException("请填写排序编号");
		}
		if (sortRaw instanceof Number n) {
			long sv = n.longValue();
			if (sv != (long) (int) sv || sv < 0) {
				throw new BadRequestException("请填写排序编号");
			}
			if (n instanceof Double d && d != sv) {
				throw new BadRequestException("请填写排序编号");
			}
			if (n instanceof Float f && f != sv) {
				throw new BadRequestException("请填写排序编号");
			}
			return (int) sv;
		}
		if (sortRaw instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				throw new BadRequestException("请填写排序编号");
			}
			long v;
			try {
				v = Long.parseLong(t);
			} catch (NumberFormatException e) {
				throw new BadRequestException("请填写排序编号");
			}
			if (v < 0 || v > (long) Integer.MAX_VALUE) {
				throw new BadRequestException("请填写排序编号");
			}
			return (int) v;
		}
		throw new BadRequestException("请填写排序编号");
	}

	@Operation(
			summary = "设置商品库存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」→ 真实 401 包装信封 code=401001）。"
							+ "入参双通道：JSON CT → merged=query+body（body 覆盖）；非 JSON 有 body 仅 body，无 body 仅 query。仅读 1 键 items："
							+ "**必填** List 或 JSON 数组字符串（null/false/数值 0/空白/空集合 → 422「未指定商品」；非数组/解析失败 → 422「items 格式错误」）。"
							+ "元素 3 键：item_id（**必填正整数**，小数须整值，否则 422「商品id必填」）、"
							+ "store（**必填 0-999999999 整数**，小数须整值，否则 422「库存为0-999999999的整数」）、"
							+ "is_default（可选；Boolean true 或 \"true\" 忽略大小写 → **SPU 分支：item_id 作 default_item_id 更新全部 SKU + 逐 SKU 写 Redis**；"
							+ "否则单商品 selectById 更新〔查无静默〕+ 写 Redis）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用：UPDATE pointsmall_items store/updated（SPU 全 SKU / 单商品）+ Redis 库存写入；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(pointsmall.goods.store.upate〔别名原文拼写〕) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pointsmall.goods.store.upate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "设置商品库存请求体（items 必填；元素 item_id/store 必填、is_default 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PointsmallItemsStoreUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"items\":[{\"item_id\":1,\"store\":100,\"is_default\":true}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422（未指定商品 / items 格式错误 / 商品id必填 / 库存为0-999999999的整数）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointsmallItemsStoreUpdateSuccessEnvelopeDoc.class,
													PointsmallItemsStoreUpdateBizFailEnvelopeDoc.class,
													PointsmallItemsStoreUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "批量库存更新成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-store",
											summary = "store 越界（嵌入 422）",
											value = "{\"data\":{\"message\":\"库存为0-999999999的整数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-items",
											summary = "items 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"未指定商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pointsmall.goods.store.upate】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map/company_id 非法抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pointsmall.goods.store.upate")
	@PutMapping(value = "/goods/itemstoreupdate", name = "设置商品库存", produces = MediaType.APPLICATION_JSON_VALUE)
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	public ResponseEntity<ApiResult<Map<String, Object>>> batchUpdateItemStore(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = new LinkedHashMap<>((Map<String, Object>) jwtMap);
		Map<String, Object> merged = PointsmallAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		long companyId = PointsmallAdminRequestMerge.readRequiredLong(ud, "company_id");
		pointsmallItemsBatchStoreUpdateService.updateFromMerged(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "设置商品状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」→ 真实 401 包装信封 code=401001）。"
							+ "入参双通道：JSON CT → merged=query+body（body 覆盖）；非 JSON 有 body 仅 body，无 body 仅 query。仅读 2 键："
							+ "items（**必填**：List 或 JSON 数组字符串；null/空白/空集合 → 422「未指定商品」；非数组/解析失败 → 422「items 格式错误」；"
							+ "元素非对象/goods_id 缺失・非数字 → 422「商品id必填」；**JSON \"[]\" 空数组 → 无操作成功**）、"
							+ "status（**必填** trim 后仅 onsale/instock，否则 422「状态必填,且必须是 onsale 或 instock 」〔尾部空格原文〕）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true；查无 0 行也成功）。"
							+ "副作用：逐 goods_id UPDATE pointsmall_items SET approve_status/updated"
							+ "（company_id+goods_id，**商品组维度覆盖全部 SKU**）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(pointsmall.goods.status.upate〔别名原文拼写〕) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pointsmall.goods.status.upate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "设置商品状态请求体（items/status 必填；同名 query 等价被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PointsmallItemsStatusUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"items\":[{\"goods_id\":1}],\"status\":\"onsale\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422（未指定商品 / items 格式错误 / 商品id必填 / 状态必填,且必须是 onsale 或 instock ）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointsmallItemsStatusUpdateSuccessEnvelopeDoc.class,
													PointsmallItemsStatusUpdateBizFailEnvelopeDoc.class,
													PointsmallItemsStatusUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "批量更新成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-items",
											summary = "items 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"未指定商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "status 非法（嵌入 422，文案尾部空格原文）",
											value = "{\"data\":{\"message\":\"状态必填,且必须是 onsale 或 instock \",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pointsmall.goods.status.upate】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map/company_id 非法抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Activated(routeAlias = "pointsmall.goods.status.upate")
	@PutMapping(value = "/goods/itemstatusupdate", name = "设置商品状态", produces = MediaType.APPLICATION_JSON_VALUE)
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	public ResponseEntity<ApiResult<Map<String, Object>>> batchUpdateItemStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = new LinkedHashMap<>((Map<String, Object>) jwtMap);
		Map<String, Object> merged = PointsmallAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		long companyId = PointsmallAdminRequestMerge.readRequiredLong(ud, "company_id");
		pointsmallItemsBatchStatusUpdateService.updateFromMerged(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}
}
