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

package cn.shopex.ecshopx.popularize.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentityDefaultActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentityDefaultBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentityDefaultBodyDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentityDefaultSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentityDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentityDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentityDeleteBodyDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentityDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentityInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentityInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentityInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentityListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentityListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentitySaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentitySaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentitySaveBodyDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterIdentitySaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.service.PromoterIdentityQueryService;
import cn.shopex.ecshopx.popularize.service.PromoterIdentitySaveService;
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
import java.util.Collections;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-推广员身份", description = "推广员身份列表/详情/保存/删除/默认（popularize promoter identity）")
@RestController("popularizePromoterIdentityAdminV1")
@RequestMapping("/api/v1")
public class PromoterIdentityController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final PromoterIdentitySaveService promoterIdentitySaveService;
	private final PromoterIdentityQueryService promoterIdentityQueryService;

	public PromoterIdentityController(
			PromoterIdentitySaveService promoterIdentitySaveService,
			PromoterIdentityQueryService promoterIdentityQueryService) {
		this.promoterIdentitySaveService = promoterIdentitySaveService;
		this.promoterIdentityQueryService = promoterIdentityQueryService;
	}

	@Operation(
			summary = "获取推广员身份列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 2（经 request.getParameter 读取，query 或 form 参数均可）：page/pageSize——"
							+ "LeadingNumberParser 前导数字解析（缺失→1/20；无前导数字→0）；"
							+ "**pageSize≤0 → 不分页返回全量**；否则 LIMIT pageSize OFFSET (page-1)*pageSize"
							+ "（page≤0 产生负 OFFSET → DB 异常真实 500）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Long，全公司 COUNT）/list"
							+ "（行恒 7 键，与详情同形）；过滤仅 company_id，无显式排序。"
							+ "副作用：无（只读）；GET 不触发 @ShopLog；方法有 @DataPass 但本方法不做响应掩码。"
							+ "@Activated(popularize.promoter.identity.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.identity.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行恒 7 键）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。本方法自身无参数校验失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterIdentityListSuccessEnvelopeDoc.class,
													PopularizePromoterIdentityListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "身份列表（行恒 7 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1,\"company_id\":1,\"name\":\"普通推广员\",\"is_subordinates\":0,"
															+ "\"is_default\":1,\"created\":1700000000,\"updated\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无身份（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.identity.list】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；**page 解析后 ≤0 且 pageSize>0 时负 OFFSET SQL 异常也走此形态**。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺失→1；前导数字解析，无前导数字→0；≤0 且 pageSize>0 → 负 OFFSET DB 异常真实 500）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（缺失→20；前导数字解析；**≤0 → 不分页返回全量**）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@DataPass
	@Activated(routeAlias = "popularize.promoter.identity.list")
	@GetMapping(value = "/popularize/promoter/identity/list", name = "获取推广员身份列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPromoteridentityList(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		String pageQuery = request.getParameter("page");
		String pageSizeQuery = request.getParameter("pageSize");
		Map<String, Object> data =
				promoterIdentityQueryService.getPromoteridentityList(companyId, pageQuery, pageSizeQuery);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取推广员身份详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：id 双通道（**query 非空白优先于 body**，GET body 键按等价 query 表达）——均空白/非数字/<1 → 嵌入 422「ID错误」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态："
							+ "查有 → 对象恒 7 键（id/company_id/name/is_subordinates/is_default/created/updated）；"
							+ "**查无（company_id+id LIMIT 1 无行）→ 空数组 []**，不报错。"
							+ "副作用：无（只读）；GET 不触发 @ShopLog；方法有 @DataPass 但本方法不做响应掩码。"
							+ "@Activated(popularize.promoter.identity.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.identity.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data 查有为对象（恒 7 键），查无为空数组 []。"
								+ "业务失败：data.status_code=422「ID错误」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterIdentityInfoSuccessEnvelopeDoc.class,
													PopularizePromoterIdentityInfoBizFailEnvelopeDoc.class,
													PopularizePromoterIdentityInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查有（data 对象恒 7 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"name\":\"普通推广员\",\"is_subordinates\":0,\"is_default\":1,"
															+ "\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "success-not-found",
											summary = "查无（data 为空数组 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"ID错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.identity.info】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 查询异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "id", required = true,
			description = "推广员身份 ID（**query 非空白优先于 body 同名字段**；均空白/非数字/<1 → 嵌入 422「ID错误」；查无返回 data=[]）",
			schema = @Schema(type = "string"), example = "1")
	@DataPass
	@Activated(routeAlias = "popularize.promoter.identity.info")
	@GetMapping(value = "/popularize/promoter/identity/info", name = "获取推广员身份详情")
	public ResponseEntity<ApiResult<Object>> getPromoteridentityInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "id", required = false) String idQuery,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		String idRaw = mergeWhitelistField(idQuery, body, "id");
		if (idRaw == null || !StringUtils.hasText(idRaw.trim())) {
			throw new BadRequestException("ID错误");
		}
		long idParsed;
		try {
			idParsed = Long.parseLong(idRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("ID错误");
		}
		if (idParsed < 1L) {
			throw new BadRequestException("ID错误");
		}
		Map<String, Object> data = promoterIdentityQueryService.getPromoteridentityInfo(companyId, idParsed);
		if (data == null) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "保存推广员身份",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：id/name/is_subordinates 双通道（**query 非空白优先于 body**）——name 均空白 → 422「推广员身份名称错误」。"
							+ "**分支判定**：id 空白或 ≤0 → 新建；非数字 → 422「id 格式错误」；>0 → 更新"
							+ "（按 id+company_id 查无 → 422「未查询到更新数据」；仅更新 name+updated，is_subordinates 不改）。"
							+ "新建：is_subordinates 空白→0，非整数 → 422「is_subordinates 格式错误」，整数值原样存储（不校验 0/1）；"
							+ "值==0 且公司尚无 is_default=1 且 is_subordinates=0 的行 → 自动 is_default=1。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用（类级 @Transactional）：INSERT 或 UPDATE popularize_promoter_identity（created/updated=当前 Unix 秒）；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(popularize.promoter.identity.save) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.identity.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存身份请求体（id/name/is_subordinates；query 同名非空白值优先；id>0 更新否则新建）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizePromoterIdentitySaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-create",
														value = "{\"name\":\"普通推广员\",\"is_subordinates\":\"0\"}"),
												@ExampleObject(name = "body-update", value = "{\"id\":1,\"name\":\"高级推广员\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（新建/更新同形）。"
								+ "业务失败：data.status_code=422（推广员身份名称错误 / id 格式错误 / is_subordinates 格式错误 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterIdentitySaveSuccessEnvelopeDoc.class,
													PopularizePromoterIdentitySaveBizFailEnvelopeDoc.class,
													PopularizePromoterIdentitySaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "name 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"推广员身份名称错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-update-missing",
											summary = "更新目标查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.identity.save】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "id", required = false,
			description = "推广员身份 ID（query 非空白优先于 body；空白或 ≤0 → 新建；非数字 → 嵌入 422「id 格式错误」；>0 → 更新）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "name", required = true,
			description = "身份名称（**必填非空白**，query 优先 body 兜底；均空白 → 嵌入 422「推广员身份名称错误」）",
			schema = @Schema(type = "string"), example = "普通推广员")
	@Parameter(in = ParameterIn.QUERY, name = "is_subordinates", required = false,
			description = "是否可发展下级（仅新建分支读取；空白→0；非整数 → 嵌入 422「is_subordinates 格式错误」；==0 且公司无默认非一级身份时自动设默认；更新分支忽略）",
			schema = @Schema(type = "string"), example = "0")
	@DataPass
	@Activated(routeAlias = "popularize.promoter.identity.save")
	@PostMapping(value = "/popularize/promoter/identity", name = "保存推广员身份")
	public ResponseEntity<ApiResult<Map<String, Object>>> savePromoteridentity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "id", required = false) String idQuery,
			@Parameter(hidden = true) @RequestParam(value = "name", required = false) String nameQuery,
			@Parameter(hidden = true) @RequestParam(value = "is_subordinates", required = false) String isSubordinatesQuery,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		String idRaw = mergeWhitelistField(idQuery, body, "id");
		String nameTrimmed = mergeWhitelistField(nameQuery, body, "name");
		String subRaw = mergeWhitelistField(isSubordinatesQuery, body, "is_subordinates");
		if (!StringUtils.hasText(nameTrimmed)) {
			throw new BadRequestException("推广员身份名称错误");
		}
		promoterIdentitySaveService.savePromoteridentity(companyId, idRaw, nameTrimmed, subRaw);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "删除推广员身份",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：id 双通道（**query 非空白优先于 body**）——均空白/非数字/<1 → 嵌入 422「ID错误」。"
							+ "占用校验：本公司仍有推广员引用该身份（COUNT company_id+identity_id>0）→ 422「不能删除」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）；"
							+ "**DELETE 影响 0 行（身份不存在）也返回成功**，不校验存在性。"
							+ "副作用（类级 @Transactional）：DELETE popularize_promoter_identity WHERE id+company_id；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(popularize.promoter.identity.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.identity.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "删除身份请求体（id；query 同名非空白值优先）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizePromoterIdentityDeleteBodyDoc.class),
											examples = @ExampleObject(name = "body", value = "{\"id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（影响 0 行同样成功）。"
								+ "业务失败：data.status_code=422（ID错误 / 不能删除）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterIdentityDeleteSuccessEnvelopeDoc.class,
													PopularizePromoterIdentityDeleteBizFailEnvelopeDoc.class,
													PopularizePromoterIdentityDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-occupied",
											summary = "身份仍被推广员引用（嵌入 422）",
											value = "{\"data\":{\"message\":\"不能删除\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"ID错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.identity.delete】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "id", required = false,
			description = "推广员身份 ID（**query 非空白优先于 body**；均空白/非数字/<1 → 嵌入 422「ID错误」）",
			schema = @Schema(type = "string"), example = "1")
	@DataPass
	@Activated(routeAlias = "popularize.promoter.identity.delete")
	@DeleteMapping(value = "/popularize/promoter/identity", name = "删除推广员身份")
	public ResponseEntity<ApiResult<Map<String, Object>>> deletePromoteridentity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "id", required = false) String idQuery,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		String idRaw = mergeWhitelistField(idQuery, body, "id");
		if (idRaw == null || !StringUtils.hasText(idRaw.trim())) {
			throw new BadRequestException("ID错误");
		}
		long idParsed;
		try {
			idParsed = Long.parseLong(idRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("ID错误");
		}
		if (idParsed < 1L) {
			throw new BadRequestException("ID错误");
		}
		promoterIdentitySaveService.deletePromoteridentity(companyId, idParsed);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "默认推广员身份",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：id 双通道（**query 非空白优先于 body**）——均空白/非数字/<1 → 嵌入 422「ID错误」。"
							+ "前置校验：按 id+company_id 查身份，查无 → 422「未查询到信息」；is_subordinates==1（一级身份）→ 422「不能设置默认」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用（类级 @Transactional）：UPDATE 全公司 is_default=0，再 UPDATE 目标行 is_default=1（两步同事务）；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(popularize.promoter.identity.default) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.identity.default",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "设默认身份请求体（id；query 同名非空白值优先）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizePromoterIdentityDefaultBodyDoc.class),
											examples = @ExampleObject(name = "body", value = "{\"id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422（ID错误 / 未查询到信息 / 不能设置默认）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterIdentityDefaultSuccessEnvelopeDoc.class,
													PopularizePromoterIdentityDefaultBizFailEnvelopeDoc.class,
													PopularizePromoterIdentityDefaultActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设默认成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-first-identity",
											summary = "一级身份不可设默认（嵌入 422）",
											value = "{\"data\":{\"message\":\"不能设置默认\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "身份查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.identity.default】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "id", required = false,
			description = "推广员身份 ID（**query 非空白优先于 body**；均空白/非数字/<1 → 嵌入 422「ID错误」）",
			schema = @Schema(type = "string"), example = "1")
	@DataPass
	@Activated(routeAlias = "popularize.promoter.identity.default")
	@PostMapping(value = "/popularize/promoter/identity/default", name = "默认推广员身份")
	public ResponseEntity<ApiResult<Map<String, Object>>> defaultPromoteridentity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "id", required = false) String idQuery,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		String idRaw = mergeWhitelistField(idQuery, body, "id");
		if (idRaw == null || !StringUtils.hasText(idRaw.trim())) {
			throw new BadRequestException("ID错误");
		}
		long idParsed;
		try {
			idParsed = Long.parseLong(idRaw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("ID错误");
		}
		if (idParsed < 1L) {
			throw new BadRequestException("ID错误");
		}
		promoterIdentitySaveService.defaultPromoteridentity(companyId, idParsed);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static String mergeWhitelistField(String requestParam, Map<String, Object> body, String key) {
		if (requestParam != null && StringUtils.hasText(requestParam.trim())) {
			return requestParam.trim();
		}
		if (body != null && body.get(key) != null) {
			return String.valueOf(body.get(key)).trim();
		}
		return null;
	}

	private static long readCompanyIdFromOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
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
}
