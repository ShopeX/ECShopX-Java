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

package cn.shopex.ecshopx.members.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.DualJwtSupport;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagCategoryDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagCategoryDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagCategoryDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagCategoryDetailEmptyEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagCategoryDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagCategoryUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagCategoryUpdateBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MemberTagCategoryUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.service.TagsCategoryCreateService;
import cn.shopex.ecshopx.members.service.TagsCategoryListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@Tag(name = "管理端-会员标签分类", description = "会员标签分类增删改查（members member tag category）")
@RestController("membersAdminV1TagsCategory")
@RequestMapping("/api/v1/member/tagcategory")
public class TagsCategoryController {

	private final TagsCategoryCreateService tagsCategoryCreateService;
	private final TagsCategoryListService tagsCategoryListService;

	public TagsCategoryController(
			TagsCategoryCreateService tagsCategoryCreateService,
			TagsCategoryListService tagsCategoryListService) {
		this.tagsCategoryCreateService = tagsCategoryCreateService;
		this.tagsCategoryListService = tagsCategoryListService;
	}

	@Activated(routeAlias = "member.tagcategory.add")
	@PostMapping(name = "新增标签分类", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> createTagsCategory(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long[] ctx = readCompanyAndDistributorFromJwt(request);
		long companyId = ctx[0];

		String categoryName =
				merged.get("category_name") == null ? "" : merged.get("category_name").toString().trim();

		Long sortResolved = null;
		if (merged.containsKey("sort") && merged.get("sort") != null) {
			String sortStr = String.valueOf(merged.get("sort")).trim();
			if (StringUtils.hasText(sortStr)) {
				try {
					sortResolved = Long.parseLong(sortStr);
				} catch (NumberFormatException e) {
					sortResolved = null;
				}
			}
		}

		expandRelTagIdsCommaSeparatedInMerged(merged);
		Object relRaw = merged.get("relTagIds");
		List<Long> relTagIds = tagsCategoryCreateService.normalizeRelTagIds(relRaw);

		if (companyId <= 0L) {
			throw new ResourceException("缺少企业id");
		}
		if (!StringUtils.hasText(categoryName)) {
			throw new ResourceException("分类名称必填");
		}

		Map<String, Object> row =
				tagsCategoryCreateService.createTagsCategory(companyId, categoryName, sortResolved, relTagIds);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	private long[] readCompanyAndDistributorFromJwt(HttpServletRequest request) {
		Map<String, Object> jwt = DualJwtSupport.claims(request);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = DualJwtSupport.requireCompanyId(request);
		Long distributorId = DualJwtSupport.longClaim(jwt, "distributor_id");
		return new long[] {companyId, distributorId == null ? 0L : distributorId};
	}

	private static boolean isTagIdsCommaSplitCandidate(Object v) {
		if (v == null) {
			return false;
		}
		if (v instanceof Collection<?> c) {
			return !c.isEmpty();
		}
		if (v instanceof Object[] arr) {
			return arr.length > 0;
		}
		if (v instanceof long[] arr) {
			return arr.length > 0;
		}
		if (v instanceof int[] arr) {
			return arr.length > 0;
		}
		if (v instanceof Number) {
			return true;
		}
		if (v instanceof String s) {
			return StringUtils.hasText(s.trim());
		}
		return false;
	}

	private static boolean isListCollectionOrArray(Object v) {
		if (v == null) {
			return false;
		}
		if (v instanceof Collection<?>) {
			return true;
		}
		return v.getClass().isArray();
	}

	private static void expandRelTagIdsCommaSeparatedInMerged(Map<String, Object> merged) {
		if (!merged.containsKey("relTagIds")) {
			return;
		}
		Object tagIdsVal = merged.get("relTagIds");
		if (tagIdsVal != null
				&& isTagIdsCommaSplitCandidate(tagIdsVal)
				&& !isListCollectionOrArray(tagIdsVal)) {
			String raw = tagIdsVal.toString();
			merged.put(
					"relTagIds",
					Arrays.stream(raw.split(","))
							.map(String::trim)
							.filter(StringUtils::hasText)
							.toList());
		}
	}

	private static boolean relTagIdsLookPresent(Object relRaw) {
		if (relRaw == null) {
			return false;
		}
		if (relRaw instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				return false;
			}
			return true;
		}
		if (relRaw instanceof Collection<?> c) {
			return !c.isEmpty();
		}
		if (relRaw.getClass().isArray()) {
			if (relRaw instanceof Object[] arr) {
				return arr.length > 0;
			}
			if (relRaw instanceof long[] arr) {
				return arr.length > 0;
			}
			if (relRaw instanceof int[] arr) {
				return arr.length > 0;
			}
			if (relRaw instanceof short[] arr) {
				return arr.length > 0;
			}
			if (relRaw instanceof byte[] arr) {
				return arr.length > 0;
			}
			if (relRaw instanceof char[] arr) {
				return arr.length > 0;
			}
			if (relRaw instanceof double[] arr) {
				return arr.length > 0;
			}
			if (relRaw instanceof float[] arr) {
				return arr.length > 0;
			}
			if (relRaw instanceof boolean[] arr) {
				return arr.length > 0;
			}
			return true;
		}
		if (relRaw instanceof Number) {
			return true;
		}
		return true;
	}

	@Operation(
			summary = "删除标签分类",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（readCompanyAndDistributorFromJwt：jwt 缺失/空 或 company_id 缺失/≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "path 参数 category_id（trim 空白 → 422「分类Id必填」；LeadingNumberParser.parseAsLong 取前导数字段：无数字 → 0，超 long → MAX/MIN）。无 body/query。"
							+ "方法内另有 company_id≤0 → 422「缺少企业id」防御分支（requireCompanyId 已先行抛 401）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true；分类不存在亦幂等成功）。"
							+ "服务层 @Transactional **先删后查**：DELETE tags_category（company_id+category_id）后，分类下已有标签（members_tags count>0）"
							+ " → 422「删除失败,该分类下已有标签」并回滚（分类保留）；categoryId 超 int 范围（Math.toIntExact）→ 422「未查询到更新数据」并回滚。"
							+ "DB 异常未捕获 → 真实 500。副作用：DELETE tags_category；不修改 members_tags。"
							+ "@Activated(member.tagcategory.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.tagcategory.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（分类不存在亦幂等成功）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（分类Id必填 / 缺少企业id〔防御分支〕/"
								+ " 未查询到更新数据〔超 int 范围〕/ 删除失败,该分类下已有标签〔回滚〕）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberTagCategoryDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MemberTagCategoryDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（幂等）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-has-tags",
											summary = "分类下已有标签（嵌入 422，事务回滚）",
											value = "{\"data\":{\"message\":\"删除失败,该分类下已有标签\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.tagcategory.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 readCompanyAndDistributorFromJwt 抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Activated(routeAlias = "member.tagcategory.delete")
	@DeleteMapping(
			value = "/{category_id}",
			name = "删除标签分类",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteTagsCategory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "标签分类主键 ID（trim 空白 → 422「分类Id必填」；LeadingNumberParser 取前导数字段，无数字 → 0）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("category_id") String categoryId) {
		long companyId = readCompanyAndDistributorFromJwt(request)[0];
		if (companyId <= 0L) {
			throw new ResourceException("缺少企业id");
		}
		if (!StringUtils.hasText(categoryId == null ? "" : categoryId.trim())) {
			throw new ResourceException("分类Id必填");
		}
		long categoryIdLong = LeadingNumberParser.parseAsLong(categoryId);
		tagsCategoryCreateService.deleteTagsCategory(companyId, categoryIdLong);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "更新标签分类",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（readCompanyAndDistributorFromJwt：jwt 缺失/空 或 company_id 缺失/≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "path 参数 category_id（trim 空白 → 422「分类Id必填」；严格 Long.parseLong 非数字 → 422「未查询到更新数据」）。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体 3 键：category_name（**必填**，空白 → 422「分类名称必填」）、"
							+ "sort（可选，键存在且非 null 才解析：空白/非数字 → 不更新 sort 列）、"
							+ "relTagIds（可选，数组/逗号串/数字 → 去重 long>0；显式存在且非空 → 将本公司这些标签的 category_id 批量改为当前分类，不校验标签原分类）。"
							+ "分类查无 → 422「未查询到更新数据」；company_id≤0 → 422「缺少企业id」（防御分支，requireCompanyId 已先行抛 401）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为更新后回读行（恒 6 键，category_id/company_id 为**字符串**）。"
							+ "relTagIds 超 int 范围 → 422「未查询到更新数据」；relink DB 异常 → 422（具体原因或缺省「未查询到更新数据」）；回读缺失 → 422 同文案。"
							+ "副作用：UPDATE members_tags_category（category_name/updated[/sort]）+ 条件 UPDATE members_tags.category_id；"
							+ "**方法无 @Transactional（两步更新非原子）**；主更新 DB 异常未捕获 → 真实 500。"
							+ "@Activated(member.tagcategory.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.tagcategory.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新标签分类请求体（category_name 必填；sort/relTagIds 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MemberTagCategoryUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"category_name\":\"高价值分类\",\"sort\":1,\"relTagIds\":[1,2]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为更新后回读行（恒 6 键，category_id/company_id 字符串）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（分类名称必填 / 分类Id必填 / 未查询到更新数据"
								+ "〔非数字 path/查无/超 int/relink DB 缺省/回读缺失〕/ 缺少企业id〔防御分支〕/ relink DB 具体原因）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberTagCategoryUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MemberTagCategoryUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 回读行 6 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"category_id\":\"1\",\"category_name\":\"高价值分类\","
															+ "\"sort\":1,\"company_id\":\"1\",\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "分类名称为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"分类名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "分类查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.tagcategory.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 readCompanyAndDistributorFromJwt 抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；主更新 DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "member.tagcategory.update")
	@PutMapping(value = "/{category_id}", name = "更新标签分类", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateTagsCategory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "标签分类主键 ID（trim 空白 → 422「分类Id必填」；严格 Long.parseLong 非数字 → 422「未查询到更新数据」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("category_id") String categoryId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		expandRelTagIdsCommaSeparatedInMerged(merged);
		Object relRaw = merged.get("relTagIds");
		List<Long> relTagIds = tagsCategoryCreateService.normalizeRelTagIds(relRaw);

		long companyId = readCompanyAndDistributorFromJwt(request)[0];
		if (companyId <= 0L) {
			throw new ResourceException("缺少企业id");
		}

		String categoryName =
				merged.get("category_name") == null ? "" : merged.get("category_name").toString().trim();
		if (!StringUtils.hasText(categoryName)) {
			throw new ResourceException("分类名称必填");
		}

		if (!StringUtils.hasText(categoryId == null ? "" : categoryId.trim())) {
			throw new ResourceException("分类Id必填");
		}
		long categoryIdLong;
		try {
			categoryIdLong = Long.parseLong(categoryId.trim());
		} catch (NumberFormatException e) {
			throw new ResourceException("未查询到更新数据");
		}

		boolean sortColumnRequested = merged.containsKey("sort") && merged.get("sort") != null;
		Long sortResolved = null;
		if (sortColumnRequested) {
			String sortStr = String.valueOf(merged.get("sort")).trim();
			if (StringUtils.hasText(sortStr)) {
				try {
					sortResolved = Long.parseLong(sortStr);
				} catch (NumberFormatException e) {
					sortResolved = null;
				}
			}
		}

		boolean relExplicitPresent = relTagIdsLookPresent(relRaw);
		Map<String, Object> row =
				tagsCategoryCreateService.updateTagsCategory(
						companyId,
						categoryIdLong,
						categoryName,
						sortColumnRequested,
						sortResolved,
						relExplicitPresent,
						relTagIds);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Activated(routeAlias = "member.tagcategory.list")
	@GetMapping(name = "标签分类列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getTagsCategoryList(HttpServletRequest request) {
		int page = parseTagCategoryListPage(request.getParameter("page"));
		int pageSize = parseTagCategoryListPageSize(request.getParameter("pageSize"));
		long companyId = readCompanyAndDistributorFromJwt(request)[0];
		Map<String, Object> data = tagsCategoryListService.getTagsCategoryList(companyId, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parseTagCategoryListPage(String raw) {
		if (!StringUtils.hasText(raw)) {
			return Math.max(1, 1);
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return Math.max(1, 1);
		}
		if (t.matches("^-?\\d+$")) {
			try {
				return Math.max(1, Integer.parseInt(t));
			} catch (NumberFormatException e) {
				return 1;
			}
		}
		return 1;
	}

	private static int parseTagCategoryListPageSize(String raw) {
		if (!StringUtils.hasText(raw)) {
			return -1;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return -1;
		}
		if (t.matches("^-?\\d+$")) {
			try {
				return Integer.parseInt(t);
			} catch (NumberFormatException e) {
				return -1;
			}
		}
		return -1;
	}

	@Operation(
			summary = "标签分类详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（readCompanyAndDistributorFromJwt：jwt 缺失/空 或 company_id 缺失/≤0 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "path 参数 category_id（trim 后**严格** Long.parseLong；空白/非数字 → 查无 → data=[]）。无 body/query。"
							+ "查询范围：company_id + category_id（表 members_tags_category）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**：命中 → data 为分类行（恒 6 键：category_id/company_id 为 **JSON number**，"
							+ "sort null→1，created/updated Unix 秒）；查无（含空白/非数字/他公司）→ data 恒 []（空数组，不报错）。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；DB 异常未捕获 → 真实 500。副作用：无（只读，无多语言切片）。"
							+ "@Activated(member.tagcategory.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.tagcategory.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为分类行（恒 6 键）或空数组 []（空白/非数字/查无/他公司）。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberTagCategoryDetailSuccessEnvelopeDoc.class,
													MemberTagCategoryDetailEmptyEnvelopeDoc.class,
													MemberTagCategoryDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情成功（data 分类行 6 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"category_id\":1,\"category_name\":\"高价值分类\","
															+ "\"sort\":1,\"company_id\":1,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "空白/非数字/查无（data 恒 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.tagcategory.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 readCompanyAndDistributorFromJwt 抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
	@Activated(routeAlias = "member.tagcategory.get")
	@GetMapping(
			value = "/{category_id}",
			name = "标签分类详情",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getTagsCategoryInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "标签分类主键 ID（trim 后严格 Long.parseLong；空白/非数字 → 查无 → data=[]）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("category_id") String categoryId) {
		long companyId = readCompanyAndDistributorFromJwt(request)[0];
		Object payload = tagsCategoryListService.getTagsCategoryInfo(companyId, categoryId);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}
}
