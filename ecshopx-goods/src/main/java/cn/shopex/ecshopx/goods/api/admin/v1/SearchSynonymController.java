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

package cn.shopex.ecshopx.goods.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.SearchSynonymDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.SearchSynonymDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.SearchSynonymListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.SearchSynonymListPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.SearchSynonymListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.SearchSynonymSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.SearchSynonymSaveBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.SearchSynonymSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.search.synonym.SearchSynonymService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@Tag(name = "管理端-搜索同义词", description = "商品搜索同义词组列表/保存/删除（goods search synonyms）")
@RestController("goodsAdminV1SearchSynonym")
@RequestMapping("/api/v1/goods")
public class SearchSynonymController {

	private final SearchSynonymService searchSynonymService;

	public SearchSynonymController(SearchSynonymService searchSynonymService) {
		this.searchSynonymService = searchSynonymService;
	}

	@Operation(
			summary = "商品搜索同义词列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 真实 401 plain {code:401,msg}（本 Controller 无 @DingoResponse）；"
							+ "company_id 经 readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "**本方法无 @Activated**，无 Activated 包装 500 形态；业务失败经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 400/422。"
							+ "查询 goods_search_synonym 本公司分组（按公司缓存）；行 {id,group_key,words}，words 为存储编码解码后的词列表。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:[行]}**（无分组 []）。只读，无写库。",
			operationId = "goods.search.synonyms.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data=[{id,group_key,words}]（无分组 []）；"
								+ "company_id 缺失/非数字（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SearchSynonymListSuccessEnvelopeDoc.class,
													SearchSynonymListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有同义词组",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":1,\"group_key\":\"口罩\","
															+ "\"words\":[\"口罩\",\"面罩\"]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无同义词组",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "biz-company-missing",
											summary = "JWT company_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data，本 Controller 无 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													SearchSynonymListPlainFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/search/synonyms", name = "商品搜索同义词列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> list(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyId(request);
		List<Map<String, Object>> data = new ArrayList<>();
		for (SearchSynonymService.SynonymGroupView group : searchSynonymService.list(companyId)) {
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("id", group.id());
			row.put("group_key", group.groupKey());
			row.put("words", group.words());
			data.add(row);
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "保存商品搜索同义词组",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 真实 401 plain {code:401,msg}（本 Controller 无 @DingoResponse）；"
							+ "company_id 经 readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden；**body 直传，不与 query 合并**）。"
							+ "group_key 必填非空白 String（缺省回落驼峰键 groupKey；否则 → 包装 422「group_key 必填」；trim 后 >64 → 包装 422「group_key 过长」）；"
							+ "words 必填（字符串数组（非 null 元素 toString）或单个非空白字符串；null → 包装 422「words 必填」；其他类型 → 包装 422「words 格式无效」；"
							+ "trim/去重/跳空白规范化后空 → 包装 422「words 不能为空」）。"
							+ "按 company_id+group_key upsert（更新行数 0 → 包装 422「更新同义词失败」）。"
							+ "**本方法无 @Activated**；业务失败经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{id,group_key,words}}**（words 为规范化后词列表）。"
							+ "副作用：goods_search_synonym upsert + 公司缓存失效 + ES 同义词热更新（IOException → SearchSynonymEsReloadException → 真实 500）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.search.synonyms.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "保存商品搜索同义词组入参（@FlexibleBody；group_key/words 必填；body 直传，不与 query 合并）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SearchSynonymSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "array",
														summary = "词数组",
														value = "{\"group_key\":\"口罩\",\"words\":[\"口罩\",\"面罩\"]}"),
												@ExampleObject(
														name = "single-word",
														summary = "单词字符串",
														value = "{\"group_key\":\"口罩\",\"words\":\"面罩\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={id,group_key,words}；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SearchSynonymSaveSuccessEnvelopeDoc.class,
													SearchSynonymSaveBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"group_key\":\"口罩\","
															+ "\"words\":[\"口罩\",\"面罩\"]}}"),
									@ExampleObject(
											name = "biz-group-key",
											summary = "group_key 缺省/空白（包装 422）",
											value = "{\"data\":{\"message\":\"group_key 必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-words-required",
											summary = "words 缺省（包装 422）",
											value = "{\"data\":{\"message\":\"words 必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-words-empty",
											summary = "words 规范化后空（包装 422）",
											value = "{\"data\":{\"message\":\"words 不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-missing",
											summary = "JWT company_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data，本 Controller 无 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													SearchSynonymListPlainFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；ES 同义词热更新 IOException（SearchSynonymEsReloadException「同义词 ES 热更新失败」）亦走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping(value = "/search/synonyms", name = "保存商品搜索同义词组")
	public ResponseEntity<ApiResult<Map<String, Object>>> replace(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		long companyId = readCompanyId(request);
		Map<String, Object> merged = body != null ? body : Map.of();
		Object groupKeyObj = merged.get("group_key");
		if (groupKeyObj == null) {
			groupKeyObj = merged.get("groupKey");
		}
		if (!(groupKeyObj instanceof String groupKey) || !StringUtils.hasText(groupKey)) {
			throw new BadRequestException("group_key 必填");
		}
		List<String> words = readWordsList(merged.get("words"));
		SearchSynonymService.SynonymGroupView saved =
				searchSynonymService.replaceGroup(companyId, groupKey, words);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("id", saved.id());
		data.put("group_key", saved.groupKey());
		data.put("words", saved.words());
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除商品搜索同义词组",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 真实 401 plain {code:401,msg}（本 Controller 无 @DingoResponse）；"
							+ "company_id 经 readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "路径 id：空白/非数字/≤0 → 包装 422「id 无效」；删除行数 0（不存在/他公司）→ 包装 422「同义词组不存在」。"
							+ "**本方法无 @Activated**；业务失败经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用：DELETE goods_search_synonym（company_id+id）+ 公司缓存失效 + ES 同义词热更新（IOException → SearchSynonymEsReloadException → 真实 500）；"
							+ "类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.search.synonyms.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={status:true}；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SearchSynonymDeleteSuccessEnvelopeDoc.class,
													SearchSynonymDeleteBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-id-invalid",
											summary = "id 空白/非数字/≤0（包装 422）",
											value = "{\"data\":{\"message\":\"id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-not-found",
											summary = "同义词组不存在/他公司（包装 422）",
											value = "{\"data\":{\"message\":\"同义词组不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-missing",
											summary = "JWT company_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 标准 ApiResult {code:401,msg}（无 data，本 Controller 无 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													SearchSynonymListPlainFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；ES 同义词热更新 IOException（SearchSynonymEsReloadException「同义词 ES 热更新失败」）亦走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DeleteMapping(value = "/search/synonyms/{id}", name = "删除商品搜索同义词组")
	public ResponseEntity<ApiResult<Map<String, Object>>> delete(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "同义词组 ID（必填；≥1 整数；空白/非数字/≤0 → 包装 422「id 无效」；不存在/他公司 → 包装 422「同义词组不存在」）", example = "1")
					@PathVariable("id") String idStr) {
		long companyId = readCompanyId(request);
		long id = parsePositiveId(idStr);
		searchSynonymService.deleteGroup(companyId, id);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static long readCompanyId(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		return readRequiredLong(ud, "company_id");
	}

	private static long readRequiredLong(Map<?, ?> ud, String key) {
		Object v = ud.get(key);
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

	private static long parsePositiveId(String idStr) {
		if (!StringUtils.hasText(idStr)) {
			throw new BadRequestException("id 无效");
		}
		try {
			long id = Long.parseLong(idStr.trim());
			if (id <= 0L) {
				throw new BadRequestException("id 无效");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new BadRequestException("id 无效");
		}
	}

	@SuppressWarnings("unchecked")
	private static List<String> readWordsList(Object raw) {
		if (raw == null) {
			throw new BadRequestException("words 必填");
		}
		if (raw instanceof List<?> list) {
			List<String> out = new ArrayList<>();
			for (Object item : list) {
				if (item != null) {
					out.add(item.toString());
				}
			}
			return out;
		}
		if (raw instanceof String s && StringUtils.hasText(s)) {
			return List.of(s);
		}
		throw new BadRequestException("words 格式无效");
	}
}
