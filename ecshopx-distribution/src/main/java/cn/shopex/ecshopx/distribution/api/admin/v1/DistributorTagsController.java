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
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.common.web.locale.RequestCountryCode;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDelTagActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDelTagBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionDelTagSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionRelTagActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionRelTagBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionRelTagSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionTagCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionTagCreateBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionTagCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionTagDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionTagDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionTagGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionTagGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionTagListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionTagListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionTagUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionTagUpdateBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionTagUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.service.DistributorMenuPermissionService;
import cn.shopex.ecshopx.distribution.service.DistributorTagsCreateParamValidator;
import cn.shopex.ecshopx.distribution.service.DistributorTagsCreateService;
import cn.shopex.ecshopx.distribution.service.DistributorTagsDelInputNormalizer;
import cn.shopex.ecshopx.distribution.service.DistributorTagsDeleteService;
import cn.shopex.ecshopx.distribution.service.DistributorTagsGetInfoService;
import cn.shopex.ecshopx.distribution.service.DistributorTagsListCoreService;
import cn.shopex.ecshopx.distribution.service.DistributorTagsListRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorTagsRelInputNormalizer;
import cn.shopex.ecshopx.distribution.service.DistributorTagsRelRequestGate;
import cn.shopex.ecshopx.distribution.service.DistributorTagsRelWriteService;
import cn.shopex.ecshopx.distribution.service.DistributorTagsUpdateService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@Tag(name = "管理端-店铺标签", description = "店铺标签增删改查与店铺-标签关联/解绑（distribution distributor tags）")
@AdminAuth
@ShopLog
@RestController("distributionAdminV1DistributorTags")
@RequestMapping("/api/v1/distributor")
public class DistributorTagsController {

	private static final String NO_UPDATE_DATA_FOUND_MSG = "未查询到更新数据";

	private static final String TAG_LIST_PAGE_REQUIRED = "page 必填";
	private static final String TAG_LIST_PAGESIZE_REQUIRED = "pageSize 必填";
	private static final String TAG_LIST_PAGE_ERROR = "分页参数错误";
	private static final String TAG_LIST_OFFSET_PREFIX = "TAG_LIST_OFFSET:";

	private final CompanysActivationService companysActivationService;
	private final DistributorMenuPermissionService distributorMenuPermissionService;
	private final DistributorTagsCreateService distributorTagsCreateService;
	private final DistributorTagsDeleteService distributorTagsDeleteService;
	private final DistributorTagsUpdateService distributorTagsUpdateService;
	private final DistributorTagsListRequestGate distributorTagsListRequestGate;
	private final DistributorTagsListCoreService distributorTagsListCoreService;
	private final DistributorTagsGetInfoService distributorTagsGetInfoService;
	private final DistributorTagsRelWriteService distributorTagsRelWriteService;
	private final DistributorTagsRelRequestGate distributorTagsRelRequestGate;
	private final DistributorTagsRelInputNormalizer distributorTagsRelInputNormalizer;
	private final DistributorTagsDelInputNormalizer distributorTagsDelInputNormalizer;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;
	private final LangueProperties langueProperties;

	public DistributorTagsController(
			CompanysActivationService companysActivationService,
			DistributorMenuPermissionService distributorMenuPermissionService,
			DistributorTagsCreateService distributorTagsCreateService,
			DistributorTagsDeleteService distributorTagsDeleteService,
			DistributorTagsUpdateService distributorTagsUpdateService,
			DistributorTagsListRequestGate distributorTagsListRequestGate,
			DistributorTagsListCoreService distributorTagsListCoreService,
			DistributorTagsGetInfoService distributorTagsGetInfoService,
			DistributorTagsRelWriteService distributorTagsRelWriteService,
			DistributorTagsRelRequestGate distributorTagsRelRequestGate,
			DistributorTagsRelInputNormalizer distributorTagsRelInputNormalizer,
			DistributorTagsDelInputNormalizer distributorTagsDelInputNormalizer,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper,
			LangueProperties langueProperties) {
		this.companysActivationService = companysActivationService;
		this.distributorMenuPermissionService = distributorMenuPermissionService;
		this.distributorTagsCreateService = distributorTagsCreateService;
		this.distributorTagsDeleteService = distributorTagsDeleteService;
		this.distributorTagsUpdateService = distributorTagsUpdateService;
		this.distributorTagsListRequestGate = distributorTagsListRequestGate;
		this.distributorTagsListCoreService = distributorTagsListCoreService;
		this.distributorTagsGetInfoService = distributorTagsGetInfoService;
		this.distributorTagsRelWriteService = distributorTagsRelWriteService;
		this.distributorTagsRelRequestGate = distributorTagsRelRequestGate;
		this.distributorTagsRelInputNormalizer = distributorTagsRelInputNormalizer;
		this.distributorTagsDelInputNormalizer = distributorTagsDelInputNormalizer;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "添加店铺标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 公司不存在/禁用 → 200 嵌入 403；路由（distributor.tag.add）/越权 → 403/422。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：tag_name/tag_color/font_color 必填 trim 非空、front_show 必填 0/1、description 可选；"
							+ "校验失败 → 200 {data:{message:标签名称不能为空/标签颜色/标签字体颜色/前台显示类型错误,status_code:422}}。"
							+ "create DataIntegrityViolationException → ResourceException「数据保存失败」→ 200 嵌入 422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为新建标签行（恒 10 键）。"
							+ "副作用：插入 distributor_tags（trim、created/updated=当前 Unix 秒）+ 多语言写入；写操作日志（log_type=operator）。"
							+ "@Activated(distributor.tag.add) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.tag.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "添加标签入参（@FlexibleBody；tag_name/tag_color/font_color/front_show 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionTagCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"tag_name\":\"优质\",\"tag_color\":\"#ff1939\",\"font_color\":\"#ffffff\","
																			+ "\"front_show\":0,\"description\":\"优质店铺\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为新建标签行（10 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（标签名称不能为空 / 标签颜色 / 标签字体颜色 / 前台显示类型错误 / 数据保存失败）/"
								+ " 403（未激活或者被禁止登入・您没有此操作的权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionTagCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionTagCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新建标签行（10 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"tag_id\":3,"
															+ "\"tag_name\":\"优质\",\"tag_color\":\"#ff1939\",\"font_color\":\"#ffffff\","
															+ "\"description\":\"优质店铺\",\"tag_icon\":null,\"front_show\":0,"
															+ "\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "tag_name 空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"标签名称不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-front-show",
											summary = "front_show 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"前台显示类型错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.tag.add】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "distributor.tag.add")
	@PostMapping(value = "/tag", name = "添加店铺标签")
	public ResponseEntity<?> createTags(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorMenuPermissionService.assertRouteAllowed(user, DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTOR_TAG_ADD);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		merged.put("company_id", companyId);
		String validationMessage = DistributorTagsCreateParamValidator.firstValidationErrorOrNull(merged);
		if (validationMessage != null) {
			return ResponseEntity.ok(dingoValidation422(validationMessage));
		}
		String requestLang = RequestCountryCode.resolve(langueProperties, merged);
		Map<String, Object> row = distributorTagsCreateService.create(merged, companyId, requestLang);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/distributor/tag");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "添加店铺标签");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(row));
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

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input =
					new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	@Operation(
			summary = "删除店铺标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 公司不存在/禁用 → 200 嵌入 403；路由（distributor.tag.delete）/越权 → 403/422。"
							+ "路径 tagId（String，tryParseTagId）：无效 → no-op 仍 status:true；有效 → 按 company_id + tag_id 删除 distributor_tags 行。"
							+ "delete DataIntegrityViolationException → ResourceException「数据保存失败」→ 200 嵌入 422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：删除标签行；写操作日志（log_type=operator）。@Activated(distributor.tag.delete) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.tag.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（路径 id 无效亦 no-op 成功）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（数据保存失败）/ 403（未激活或者被禁止登入・您没有此操作的权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionTagDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionTagDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-save",
											summary = "数据完整性冲突（嵌入 422）",
											value = "{\"data\":{\"message\":\"数据保存失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司不存在/禁用（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.tag.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "distributor.tag.delete")
	@DeleteMapping(value = "/tag/{tagId}", name = "删除店铺标签")
	public ResponseEntity<?> deleteTag(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "tagId",
							required = true,
							description = "标签 ID（数字字符串；无效 → no-op 仍 status:true）",
							example = "3",
							schema = @Schema(type = "string"))
					@PathVariable("tagId") String tagId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		distributorMenuPermissionService.assertRouteAllowed(
				user, DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTOR_TAG_DELETE);
		tryParseTagId(tagId)
				.ifPresent(id -> distributorTagsDeleteService.deleteByCompanyAndTagId(companyId, id));

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/distributor/tag/" + tagId);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(Map.of("tag_id", tagId)));
		} catch (Exception e) {
			logCtx.put("params", tagId);
		}
		logCtx.put("operator_name", "删除店铺标签");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private static Optional<Long> tryParseTagId(String tagId) {
		if (tagId == null) {
			return Optional.empty();
		}
		String trimmed = tagId.trim();
		if (!StringUtils.hasText(trimmed)) {
			return Optional.empty();
		}
		try {
			return Optional.of(Long.parseLong(trimmed));
		} catch (NumberFormatException e) {
			return Optional.empty();
		}
	}

	@Operation(
			summary = "更新店铺标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 公司不存在/禁用 → 200 嵌入 403；路由（distributor.tag.update）/越权 → 403/422。"
							+ "路径 tagId（String，tryParseTagId）：无效 → ResourceException「未查询到更新数据」→ 200 嵌入 422。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：tag_name/tag_color/font_color 必填 trim 非空、front_show 可选（存在时 0/1）、description 可选；"
							+ "校验失败 → 200 {data:{message:标签名称不能为空/标签颜色/标签字体颜色/前台显示类型错误,status_code:422}}。"
							+ "标签不存在 → 「未查询到更新数据」422；DataIntegrityViolationException → 「数据保存失败」422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为更新后标签行（恒 10 键）。"
							+ "副作用：条件更新 tag_name/tag_color/font_color/description/front_show、updated=当前 Unix 秒 + 多语言写入；写操作日志（log_type=operator）。"
							+ "@Activated(distributor.tag.update) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.tag.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新标签入参（@FlexibleBody；tag_name/tag_color/font_color 必填，front_show/description 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionTagUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"tag_name\":\"优质\",\"tag_color\":\"#ff1939\",\"font_color\":\"#ffffff\","
																			+ "\"front_show\":0,\"description\":\"优质店铺\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为更新后标签行（10 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（标签名称不能为空 / 标签颜色 / 标签字体颜色 / 前台显示类型错误 / 未查询到更新数据 / 数据保存失败）/"
								+ " 403（未激活或者被禁止登入・您没有此操作的权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionTagUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionTagUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新后标签行（10 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"tag_id\":3,"
															+ "\"tag_name\":\"优质\",\"tag_color\":\"#ff1939\",\"font_color\":\"#ffffff\","
															+ "\"description\":\"优质店铺\",\"tag_icon\":null,\"front_show\":0,"
															+ "\"created\":1700000000,\"updated\":1700086400}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "tag_name 空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"标签名称不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "tagId 无效/标签不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.tag.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "distributor.tag.update")
	@PutMapping(value = "/tag/{tagId}", name = "更新店铺标签")
	public ResponseEntity<?> updateTags(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "tagId",
							required = true,
							description = "标签 ID（数字字符串；无效/标签不存在 → 200 嵌入 422「未查询到更新数据」）",
							example = "3",
							schema = @Schema(type = "string"))
					@PathVariable("tagId") String tagId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		distributorMenuPermissionService.assertRouteAllowed(
				user, DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTOR_TAG_UPDATE);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		String validationMessage = DistributorTagsCreateParamValidator.firstValidationErrorOrNullForUpdate(merged);
		if (validationMessage != null) {
			return ResponseEntity.ok(dingoValidation422(validationMessage));
		}
		try {
			Optional<Long> idOpt = tryParseTagId(tagId);
			if (idOpt.isEmpty()) {
				throw new ResourceException(NO_UPDATE_DATA_FOUND_MSG);
			}
			String requestLang = RequestCountryCode.resolve(langueProperties, merged);
			Map<String, Object> row =
					distributorTagsUpdateService.updateOneByCompanyAndTagId(idOpt.get(), companyId, merged, requestLang);

			long operatorId = toLong(ud.get("operator_id"));
			Map<String, Object> logCtx = new LinkedHashMap<>();
			logCtx.put("company_id", companyId);
			logCtx.put("operator_id", (int) operatorId);
			logCtx.put("request_uri", "/api/v1/distributor/tag/" + tagId);
			logCtx.put("ip", clientIp(request));
			try {
				logCtx.put("params", objectMapper.writeValueAsString(merged));
			} catch (Exception e) {
				logCtx.put("params", merged.toString());
			}
			logCtx.put("operator_name", "更新店铺标签");
			logCtx.put("log_type", "operator");
			Object merchantId = ud.get("merchant_id");
			if (merchantId != null) {
				logCtx.put(
						"merchant_id",
						merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
			}
			operatorLogsWriteService.addLogs(logCtx);

			return ResponseEntity.ok(ApiResult.ok(row));
		} catch (ResourceException e) {
			if (NO_UPDATE_DATA_FOUND_MSG.equals(e.getMessage())) {
				return ResponseEntity.ok(dingoValidation422(NO_UPDATE_DATA_FOUND_MSG));
			}
			throw e;
		}
	}

	private static Map<String, Object> dingoValidation422(String message) {
		Map<String, Object> inner = new LinkedHashMap<>();
		inner.put("message", message);
		inner.put("status_code", 422);
		Map<String, Object> dingoStyle = new LinkedHashMap<>();
		dingoStyle.put("data", inner);
		return dingoStyle;
	}

	@Operation(
			summary = "获取店铺标签列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 公司不存在/禁用 → 200 嵌入 403；路由（distributor.tag.list）/越权 → 403/422。"
							+ "page/pageSize query **必填键**（手动从 parameterMap 读取；缺键 → 200 {data:{message:page 必填/pageSize 必填,status_code:422}}）；"
							+ "值空/「0」/非数值 → 缺省 page=1、pageSize=20；(page-1)*pageSize<0 → 200 嵌入 422「Offset must be a positive integer or zero, X given」。"
							+ "tag_name 可选 LIKE 模糊；front_show 可选 eq（query 存在时生效，非数值→0）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Integer）+ list（行恒 10 键，created 倒序）；applyTagFields 按语言覆盖。"
							+ "只读无副作用（ShopLogInterceptor 跳过 GET）。@Activated(distributor.tag.list) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.tag.list",
			parameters = {
				@Parameter(in = ParameterIn.QUERY, name = "page", required = true, description = "页码（必填键；缺键 → 422「page 必填」；空/0/非数值→1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true, description = "每页长度（必填键；缺键 → 422「pageSize 必填」；空/0/非数值→20）", example = "20", schema = @Schema(type = "integer", defaultValue = "20"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count（Integer）+ list（行 10 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（page 必填 / pageSize 必填 / Offset must be a positive integer or zero, X given）/"
								+ " 403（未激活或者被禁止登入・您没有此操作的权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionTagListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionTagListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "标签列表（行 10 键 + total_count）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"company_id\":1,\"tag_id\":3,\"tag_name\":\"优质\",\"tag_color\":\"#ff1939\","
															+ "\"font_color\":\"#ffffff\",\"description\":null,\"tag_icon\":null,"
															+ "\"front_show\":0,\"created\":1700000000,\"updated\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（list=[]，total_count=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "缺 page 键（嵌入 422）",
											value = "{\"data\":{\"message\":\"page 必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司不存在/禁用（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.tag.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "distributor.tag.list")
	@GetMapping(value = "/tag", name = "获取店铺标签列表")
	public ResponseEntity<?> getTagsList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "tag_name",
							description = "标签名称（可选，LIKE 模糊匹配）",
							example = "优质",
							schema = @Schema(type = "string"))
					@RequestParam(value = "tag_name", required = false) String tagName,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "front_show",
							description = "前端展示（可选，query 存在时 eq 过滤；非数值→0）",
							example = "0",
							schema = @Schema(type = "string"))
					@RequestParam(value = "front_show", required = false) String frontShowRaw) {
		Map<String, Object> merged = new LinkedHashMap<>();
		if (tagName != null) {
			merged.put("tag_name", tagName);
		}
		merged.put("front_show_query_present", request.getParameterMap().containsKey("front_show"));
		if (request.getParameterMap().containsKey("front_show")) {
			merged.put("front_show_raw", frontShowRaw != null ? frontShowRaw : "");
		}
		String requestLang = RequestLangTag.current(langueProperties);
		try {
			Map<String, Object> user = distributorTagsListRequestGate.validateBeforeList(request, merged);
			Map<String, Object> data = distributorTagsListCoreService.buildList(user, merged, requestLang);
			return ResponseEntity.ok(ApiResult.ok(data));
		} catch (ResourceException ex) {
			String msg = ex.getMessage();
			if (msg != null && msg.startsWith(TAG_LIST_OFFSET_PREFIX)) {
				int offset = Integer.parseInt(msg.substring(TAG_LIST_OFFSET_PREFIX.length()));
				throw new BadRequestException(
						"Offset must be a positive integer or zero, " + offset + " given");
			}
			if (TAG_LIST_PAGE_REQUIRED.equals(msg)
					|| TAG_LIST_PAGESIZE_REQUIRED.equals(msg)
					|| TAG_LIST_PAGE_ERROR.equals(msg)) {
				return ResponseEntity.ok(dingoValidation422(msg));
			}
			throw ex;
		}
	}

	@Operation(
			summary = "获取店铺标签详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 公司不存在/禁用 → 200 嵌入 403；路由（distributor.tag.get）/越权 → 403/422。"
							+ "路径 tagId（String，tryParseTagId）：无效 → data=[]；标签不存在 → data=[]；命中 → data=标签行（恒 10 键，applyTagFields 按语言覆盖）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 两形态：10 键标签行 或 []（空数组）。"
							+ "只读无副作用（ShopLogInterceptor 跳过 GET）。@Activated(distributor.tag.get) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.tag.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为 10 键标签行（命中）或 []（路径 id 无效/标签不存在）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活或者被禁止登入・您没有此操作的权限）/ 422（路由 ResourceException）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionTagGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionTagGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-row",
											summary = "命中标签（data 10 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"tag_id\":3,"
															+ "\"tag_name\":\"优质\",\"tag_color\":\"#ff1939\",\"font_color\":\"#ffffff\","
															+ "\"description\":null,\"tag_icon\":null,\"front_show\":0,"
															+ "\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "路径 id 无效/标签不存在（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司不存在/禁用（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.tag.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "distributor.tag.get")
	@GetMapping(value = "/tag/{tagId}", name = "获取店铺标签详情")
	public ResponseEntity<?> getTagsInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "tagId",
							required = true,
							description = "标签 ID（数字字符串；无效或标签不存在 → data=[]）",
							example = "3",
							schema = @Schema(type = "string"))
					@PathVariable("tagId") String tagId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		distributorMenuPermissionService.assertRouteAllowed(
				user, DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTOR_TAG_GET);
		Optional<Long> idOpt = tryParseTagId(tagId);
		if (idOpt.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		String requestLang = RequestLangTag.current(langueProperties);
		Map<String, Object> row =
				distributorTagsGetInfoService.getOneRowWithLang(companyId, idOpt.get(), requestLang);
		if (row == null) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "店铺关联标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失（toLong→0）/公司不存在/禁用 → 200 嵌入 403；company_id 非数值 → 500；assertRouteAllowed(distributor.tag.rel) 越权 → 403/422。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：distributor_id、tag_ids 必填（**单值 Long 或数组**）；"
							+ "无店铺选择 → 200 {data:{message:请选择店铺,status_code:422}}；无标签选择 →「请选择标签」；非法元素 →「distributor_id/tag_ids 含非法元素」；JSON 解析失败 →「X 格式错误」（均 200 嵌入 422）。"
							+ "assertCallerMayUseDistributors：operator_type 空 → 422「operator_type 不能为空」；越权 → 403「您没有权限管理此店铺」/「权限信息有误」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：事务内按公司收窄写入 distributor_rel_tags（店铺数组×标签数组笛卡尔积去重插入；单店铺替换其标签；单标签替换其店铺）；写操作日志（log_type=operator）。"
							+ "@Activated(distributor.tag.rel) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.reltag",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "关联入参（@FlexibleBody；distributor_id、tag_ids 必填，单值或数组）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionRelTagBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"distributor_id\":[1,2],\"tag_ids\":[3]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请选择店铺 / 请选择标签 / X 含非法元素 / X 格式错误 / operator_type 不能为空）/"
								+ " 403（未激活・您没有权限管理此店铺・权限信息有误）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionRelTagSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionRelTagActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "关联成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-store",
											summary = "无店铺选择（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择店铺\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-tag",
											summary = "无标签选择（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择标签\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "越权（嵌入 403）",
											value = "{\"data\":{\"message\":\"您没有权限管理此店铺\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.tag.rel】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distributor.tag.rel")
	@PostMapping(value = "/reltag", name = "店铺关联标签")
	public ResponseEntity<?> tagsRelDistributor(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorMenuPermissionService.assertRouteAllowed(
				user, DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTOR_TAG_REL);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		DistributorTagsRelInputNormalizer.NormalizedRelTagInput normalized =
				distributorTagsRelInputNormalizer.normalize(merged);
		if (!normalized.hasDistributorSelection()) {
			return ResponseEntity.ok(dingoValidation422("请选择店铺"));
		}
		if (!normalized.hasTagSelection()) {
			return ResponseEntity.ok(dingoValidation422("请选择标签"));
		}

		List<Long> touchBase =
				normalized.distributorIdIsArray()
						? normalized.distributorIds()
						: List.of(normalized.scalarDistributorId());
		List<Long> distributorIdsToTouch = new ArrayList<>(new LinkedHashSet<>(touchBase));

		distributorTagsRelRequestGate.assertCallerMayUseDistributors(
				request, user, companyId, distributorIdsToTouch);

		distributorTagsRelWriteService.applyRelTags(companyId, normalized);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/distributor/reltag");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "关联店铺标签");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "店铺与店铺标签解绑",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失（toLong→0）/公司不存在/禁用 → ForbiddenException → 200 嵌入 403；company_id 非数值 → 500。"
							+ "路由权限（distributor.tag.del）失败 → 200 嵌入 403/422。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：distributor_ids、tag_ids 必填**数组语义**"
							+ "（List/数组/Collection/JSON 数组字符串），各最多 50 个、元素 Long（去重）；非数组 → 200 嵌入 422「店铺参数有误！」/「店铺标签参数有误！」；"
							+ ">50 →「店铺最多只能选择50个！」/「店铺标签最多只能选择50个！」；非法元素 →「X 含非法元素」；JSON 解析失败 →「X 格式错误」。"
							+ "assertCallerMayUseDistributors：operator_type 空 → 422「operator_type 不能为空」；越权 → 403「您没有权限管理此店铺」/「权限信息有误」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=1（Integer）。"
							+ "副作用：事务内按公司收窄店铺/标签 id 后删除 distributor_rel_tags 所有 (distributorId,tagId) 组合（任一侧空/无有效行则不启事务）；写操作日志（log_type=operator）。"
							+ "@Activated(distributor.tag.del) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "distribution.deltag",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "解绑入参（@FlexibleBody；distributor_ids、tag_ids 必填数组，各 ≤50）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionDelTagBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"distributor_ids\":[1,2],\"tag_ids\":[3]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=1（Integer）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（店铺参数有误！/ 店铺标签参数有误！/ 店铺最多只能选择50个！/"
								+ " 店铺标签最多只能选择50个！/ X 含非法元素 / X 格式错误 / operator_type 不能为空）/ 403（未激活・您没有权限管理此店铺・权限信息有误）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionDelTagSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													DistributionDelTagActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "解绑成功（data.status=1）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":1}}"),
									@ExampleObject(
											name = "fail-dist-param",
											summary = "distributor_ids 非数组（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺参数有误！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "店铺超过 50 个（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺最多只能选择50个！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "越权（嵌入 403）",
											value = "{\"data\":{\"message\":\"您没有权限管理此店铺\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distributor.tag.del】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/越权走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distributor.tag.del")
	@PostMapping(value = "/deltag", name = "店铺与店铺标签解绑")
	public ResponseEntity<?> tagsRemoveDistributor(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		long companyId = toLong(ud.get("company_id"));
		companysActivationService.assertShopOperatorCompanyActive(companyId);
		distributorMenuPermissionService.assertRouteAllowed(
				user, DistributorMenuPermissionService.ROUTE_ALIAS_DISTRIBUTOR_TAG_DEL);
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		final DistributorTagsDelInputNormalizer.NormalizedDelTagInput in;
		try {
			in = distributorTagsDelInputNormalizer.normalize(merged);
		} catch (BadRequestException e) {
			throw e;
		}

		List<Long> touch = new ArrayList<>(new LinkedHashSet<>(in.distributorIds()));
		distributorTagsRelRequestGate.assertCallerMayUseDistributors(request, user, companyId, touch);

		distributorTagsRelWriteService.deleteRelTags(companyId, in.distributorIds(), in.tagIds());

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/distributor/deltag");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "店铺与店铺标签解绑");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", 1)));
	}
}
