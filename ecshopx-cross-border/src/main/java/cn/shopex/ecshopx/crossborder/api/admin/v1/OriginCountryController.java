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

package cn.shopex.ecshopx.crossborder.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.crossborder.service.CrossBorderShopRoutePermissionService;
import cn.shopex.ecshopx.crossborder.service.OriginCountryAddService;
import cn.shopex.ecshopx.crossborder.service.OriginCountryDeleteService;
import cn.shopex.ecshopx.crossborder.service.OriginCountryListService;
import cn.shopex.ecshopx.crossborder.service.OriginCountryUpdateService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderOriginCountryAddActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderOriginCountryAddBodyDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderOriginCountryAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderOriginCountryDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderOriginCountryDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderOriginCountryListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderOriginCountryListForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderOriginCountryListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderOriginCountryListUnauthorizedPlainEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderOriginCountryUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.crossborder.api.admin.v1.doc.CrossborderOriginCountryUpdateSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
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

@AdminAuth
@ShopLog
@Tag(name = "管理端-跨境产地国", description = "跨境产地国（crossborder_origincountry）增删改查")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422
)
@RestController("crossborderOriginCountryAdminV1")
@RequestMapping("/api/v1")
public class OriginCountryController {

	private static final String MSG_NAME_INVALID = "国家名称不能为空,且长度不大于20个字。";
	private static final String MSG_IMG_REQUIRED = "国旗图片不能为空";

	private final OriginCountryAddService originCountryAddService;
	private final OriginCountryListService originCountryListService;
	private final OriginCountryUpdateService originCountryUpdateService;
	private final OriginCountryDeleteService originCountryDeleteService;
	private final CompanysActivationService companysActivationService;
	private final CrossBorderShopRoutePermissionService crossBorderShopRoutePermissionService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public OriginCountryController(
			OriginCountryAddService originCountryAddService,
			OriginCountryListService originCountryListService,
			OriginCountryUpdateService originCountryUpdateService,
			OriginCountryDeleteService originCountryDeleteService,
			CompanysActivationService companysActivationService,
			CrossBorderShopRoutePermissionService crossBorderShopRoutePermissionService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.originCountryAddService = originCountryAddService;
		this.originCountryListService = originCountryListService;
		this.originCountryUpdateService = originCountryUpdateService;
		this.originCountryDeleteService = originCountryDeleteService;
		this.companysActivationService = companysActivationService;
		this.crossBorderShopRoutePermissionService = crossBorderShopRoutePermissionService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "获取产地国列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）。"
							+ "类级 @DingoResponse **unauthorized 缺省 false**：控制器 JWT 属性非 Map →"
							+ " UnauthorizedException「未登录」→ 真实 HTTP 401 ApiResult {code:401,msg:未登录}"
							+ "（原文透出，非 Dingo/非 401001 包装）。company_id 非数值 → 500。"
							+ "公司不存在/禁用 → HTTP 200 + data.status_code=403「未激活或者被禁止登入」；"
							+ "路由权限（check-superadmin-permission=false 缺省时 admin/空类型豁免，"
							+ "source=salesperson_workwechat 豁免）：staff 无角色 → 403「帐号没有绑定角色，请联系管理员添加」；"
							+ "菜单无权限 → 403「您没有此操作的权限」。"
							+ "page/pageSize 为 String：空白/0/负数/非数值归 1/10（不报错）；keywords 非空白时"
							+ " origincountry_name LIKE %keywords%（未转义）。只读，无副作用。"
							+ "data 恒 2 键 list（行 5 键，state=1，created 倒序）+ total_count（Integer）。"
							+ "@Activated(crossborder.origincountry.getlist) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "crossborder.origincountry.getlist")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 2 键 list + total_count。"
								+ "失败也走 HTTP 200：data.status_code=403（公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CrossborderOriginCountryListSuccessEnvelopeDoc.class,
													CrossborderOriginCountryListActivatedFailEnvelopeDoc.class,
													CrossborderOriginCountryListForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表（行 5 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"origincountry_id\":1,\"origincountry_name\":\"日本\","
															+ "\"origincountry_img_url\":\"https://example.com/flag-jp.png\","
															+ "\"created\":1700000000,\"updated\":1700086400}],"
															+ "\"total_count\":1}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "路由无权限（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-disabled",
											summary = "公司未激活/禁用（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活或者被禁止登入\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【crossborder.origincountry.getlist】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CrossborderOriginCountryListUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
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
	@Activated(routeAlias = "crossborder.origincountry.getlist")
	@GetMapping(value = "/crossborder/origincountry", name = "获取产地国列表")
	public ResponseEntity<?> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "页码（可选；String，空白/0/负数/非数值归 1）",
					example = "1",
					schema = @Schema(type = "string"))
			@RequestParam(name = "page", required = false) String pageParam,
			@Parameter(
					description = "每页条数（可选；String，空白/0/负数/非数值归 10）",
					example = "10",
					schema = @Schema(type = "string"))
			@RequestParam(name = "pageSize", required = false) String pageSizeParam,
			@Parameter(
					description = "产地国名称模糊过滤（可选；非空白时 LIKE %keywords%，未转义）",
					example = "日本",
					schema = @Schema(type = "string"))
			@RequestParam(name = "keywords", required = false) String keywords) {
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
		crossBorderShopRoutePermissionService.assertRouteAllowed(
				user, CrossBorderShopRoutePermissionService.ROUTE_ALIAS_ORIGINCOUNTRY_GETLIST);
		int page = normalizePageParam(pageParam);
		int pageSize = normalizePageSizeParam(pageSizeParam);
		return ResponseEntity.ok(
				ApiResult.ok(originCountryListService.list(companyId, page, pageSize, keywords)));
	}

	@Operation(
			summary = "产地国添加&修改",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}"
							+ "（类级 unauthorized 缺省 false，原文透出）。company_id 非数值 → 500。"
							+ "公司不存在/禁用 → HTTP 200 + data.status_code=403「未激活或者被禁止登入」；"
							+ "路由权限（crossborder.origincountry.isadd）失败 → 403 嵌入。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；"
							+ "其他 Content-Type → 仅 body。仅读 origincountry_name/origincountry_img_url 两键："
							+ "name 须 String、trim 非空、码点数 ≤20（否则 422 国家名称不能为空,且长度不大于20个字。）；"
							+ "img 须 String、trim 非空（否则 422 国旗图片不能为空）。"
							+ "副作用：公司内 state=1 重名 → 422 该国家已经存在；插入 crossborder_origincountry"
							+ "（state=1，created/updated 当前秒）；回填 id 无效 → 422 操作失败；"
							+ "操作日志写库失败吞掉，merchant_id 非数值 → 500。"
							+ "成功 data 恒 2 键 status=true + origincountry_id。"
							+ "@Activated(crossborder.origincountry.isadd) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "crossborder.origincountry.isadd",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CrossborderOriginCountryAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "add",
															summary = "添加产地国（2 键必填）",
															value =
																	"{\"origincountry_name\":\"日本\","
																			+ "\"origincountry_img_url\":\"https://example.com/flag-jp.png\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 2 键 status + origincountry_id。"
								+ "失败也走 HTTP 200：data.status_code=422（国家名称不能为空,且长度不大于20个字。 /"
								+ " 国旗图片不能为空 / 该国家已经存在 / 操作失败）/ 403（公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CrossborderOriginCountryAddSuccessEnvelopeDoc.class,
													CrossborderOriginCountryAddActivatedFailEnvelopeDoc.class,
													CrossborderOriginCountryListForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "添加成功（恒 2 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"origincountry_id\":1}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "名称缺失/非 String/超长（422）",
											value =
													"{\"data\":{\"message\":\"国家名称不能为空,且长度不大于20个字。\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "公司内重名（422）",
											value = "{\"data\":{\"message\":\"该国家已经存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "路由无权限（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【crossborder.origincountry.isadd】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CrossborderOriginCountryListUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id/merchant_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "crossborder.origincountry.isadd")
	@PostMapping(value = "/crossborder/origincountry", name = "产地国添加&修改")
	public ResponseEntity<?> isAdd(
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
		crossBorderShopRoutePermissionService.assertRouteAllowed(
				user, CrossBorderShopRoutePermissionService.ROUTE_ALIAS_ORIGINCOUNTRY_ISADD);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		String nameRaw = validatedOriginCountryName(merged);
		String imgUrlRaw = validatedOriginCountryImgUrl(merged);

		long id = originCountryAddService.add(companyId, nameRaw, imgUrlRaw);

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("status", Boolean.TRUE);
		payload.put("origincountry_id", id);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/crossborder/origincountry");
		logCtx.put("ip", clientIp(request));
		Map<String, Object> logParams = new LinkedHashMap<>();
		logParams.put("origincountry_name", nameRaw);
		logParams.put("origincountry_img_url", imgUrlRaw);
		try {
			logCtx.put("params", objectMapper.writeValueAsString(logParams));
		} catch (Exception e) {
			logCtx.put("params", logParams.toString());
		}
		logCtx.put("operator_name", "产地国添加&修改");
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

		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "产地国修改",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}"
							+ "（类级 unauthorized 缺省 false，原文透出）。company_id 非数值 → 500。"
							+ "公司不存在/禁用 → HTTP 200 + data.status_code=403「未激活或者被禁止登入」；"
							+ "路由权限（crossborder.origincountry.isupdate）失败 → 403 嵌入。"
							+ "路径 origincountry_id：trim 空白/非整数/≤0 → 422「操作失败」。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；"
							+ "其他 Content-Type → 仅 body。仅读 origincountry_name/origincountry_img_url 两键"
							+ "（校验同添加：name 须 String、trim 非空、码点数 ≤20；img 须 String、trim 非空）。"
							+ "副作用：公司内 state=1 重名（排除自身）→ 422 该国家已经存在；"
							+ "按 id + company_id + state=1 更新 name/img_url/updated；"
							+ "**更新 0 行（不存在/已删除/跨公司）→ 422 操作失败**；操作日志写库失败吞掉，"
							+ "merchant_id 非数值 → 500。成功 data 恒 1 键 status=true。"
							+ "@Activated(crossborder.origincountry.isupdate) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "crossborder.origincountry.isupdate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	CrossborderOriginCountryAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update",
															summary = "修改名称与国旗（2 键必填，校验同添加）",
															value =
																	"{\"origincountry_name\":\"日本\",\"origincountry_img_url\":"
																			+ "\"https://example.com/flag-jp-new.png\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200：data.status_code=422（国家名称不能为空,且长度不大于20个字。 /"
								+ " 国旗图片不能为空 / 该国家已经存在 / 操作失败）/ 403（公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CrossborderOriginCountryUpdateSuccessEnvelopeDoc.class,
													CrossborderOriginCountryUpdateActivatedFailEnvelopeDoc.class,
													CrossborderOriginCountryListForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "公司内重名（排除自身，422）",
											value = "{\"data\":{\"message\":\"该国家已经存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "路径无效/不存在/已删除/跨公司（422）",
											value = "{\"data\":{\"message\":\"操作失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "路由无权限（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【crossborder.origincountry.isupdate】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CrossborderOriginCountryListUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id/merchant_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "crossborder.origincountry.isupdate")
	@PutMapping(value = "/crossborder/origincountry/{origincountry_id}", name = "产地国修改")
	public ResponseEntity<?> isUpdate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description =
							"产地国 id（String；服务内 trim + Long.parseLong，须整数 >0；"
									+ "空白/非整数/≤0 → 422 操作失败）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("origincountry_id") String origincountryId,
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
		crossBorderShopRoutePermissionService.assertRouteAllowed(
				user, CrossBorderShopRoutePermissionService.ROUTE_ALIAS_ORIGINCOUNTRY_ISUPDATE);

		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		String nameRaw = validatedOriginCountryName(merged);
		String imgUrlRaw = validatedOriginCountryImgUrl(merged);
		long id = parseOrigincountryIdPath(origincountryId);
		originCountryUpdateService.update(companyId, id, nameRaw, imgUrlRaw);

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("status", Boolean.TRUE);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/crossborder/origincountry/" + id);
		logCtx.put("ip", clientIp(request));
		Map<String, Object> logParams = new LinkedHashMap<>();
		logParams.put("origincountry_name", nameRaw);
		logParams.put("origincountry_img_url", imgUrlRaw);
		try {
			logCtx.put("params", objectMapper.writeValueAsString(logParams));
		} catch (Exception e) {
			logCtx.put("params", logParams.toString());
		}
		logCtx.put("operator_name", "产地国修改");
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

		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "产地国删除",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}"
							+ "（类级 unauthorized 缺省 false，原文透出）。company_id 非数值 → 500。"
							+ "公司不存在/禁用 → HTTP 200 + data.status_code=403「未激活或者被禁止登入」；"
							+ "路由权限（crossborder.origincountry.isdel）失败 → 403 嵌入。"
							+ "路径 origincountry_id：trim 空白/非整数/≤0 → 422「操作失败」。"
							+ "副作用：商品引用计数 >0 → 422「有商品正在使用该国家，不可删除」；"
							+ "按 id + company_id + state=1 软删除（state→-1，updated 当前秒）；"
							+ "**更新 0 行（不存在/已删除/跨公司）→ 422「操作失败」**；操作日志写库失败吞掉，"
							+ "merchant_id 非数值 → 500。成功 data 恒 1 键 status=true。"
							+ "@Activated(crossborder.origincountry.isdel) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "crossborder.origincountry.isdel")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200：data.status_code=422（操作失败 / 有商品正在使用该国家，不可删除）/"
								+ " 403（公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CrossborderOriginCountryDeleteSuccessEnvelopeDoc.class,
													CrossborderOriginCountryDeleteActivatedFailEnvelopeDoc.class,
													CrossborderOriginCountryListForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-in-use",
											summary = "商品引用中（422）",
											value =
													"{\"data\":{\"message\":\"有商品正在使用该国家，不可删除\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "路径无效/不存在/已删除/跨公司（422）",
											value = "{\"data\":{\"message\":\"操作失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "路由无权限（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【crossborder.origincountry.isdel】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CrossborderOriginCountryListUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id/merchant_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "crossborder.origincountry.isdel")
	@DeleteMapping(value = "/crossborder/origincountry/{origincountry_id}", name = "产地国删除")
	public ResponseEntity<?> isDel(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description =
							"产地国 id（String；服务内 trim + Long.parseLong，须整数 >0；"
									+ "空白/非整数/≤0 → 422 操作失败）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("origincountry_id") String origincountryId) {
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
		crossBorderShopRoutePermissionService.assertRouteAllowed(
				user, CrossBorderShopRoutePermissionService.ROUTE_ALIAS_ORIGINCOUNTRY_ISDEL);

		long id = parseOrigincountryIdPath(origincountryId);
		originCountryDeleteService.softDelete(companyId, id);

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("status", Boolean.TRUE);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/crossborder/origincountry/" + id);
		logCtx.put("ip", clientIp(request));
		Map<String, Object> logParams = new LinkedHashMap<>();
		try {
			logCtx.put("params", objectMapper.writeValueAsString(logParams));
		} catch (Exception e) {
			logCtx.put("params", logParams.toString());
		}
		logCtx.put("operator_name", "产地国删除");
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

		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	private static String validatedOriginCountryName(Map<String, Object> merged) {
		Object v = merged.get("origincountry_name");
		if (v == null) {
			throw new BadRequestException(MSG_NAME_INVALID);
		}
		if (!(v instanceof String s)) {
			throw new BadRequestException(MSG_NAME_INVALID);
		}
		if (s.trim().isEmpty()) {
			throw new BadRequestException(MSG_NAME_INVALID);
		}
		if (s.codePointCount(0, s.length()) > 20) {
			throw new BadRequestException(MSG_NAME_INVALID);
		}
		return s;
	}

	private static String validatedOriginCountryImgUrl(Map<String, Object> merged) {
		Object v = merged.get("origincountry_img_url");
		if (v == null) {
			throw new BadRequestException(MSG_IMG_REQUIRED);
		}
		if (!(v instanceof String s)) {
			throw new BadRequestException(MSG_IMG_REQUIRED);
		}
		if (s.trim().isEmpty()) {
			throw new BadRequestException(MSG_IMG_REQUIRED);
		}
		return s;
	}

	private static long parseOrigincountryIdPath(String raw) {
		if (raw == null) {
			throw new ResourceException("操作失败");
		}
		String trimmed = raw.trim();
		if (trimmed.isEmpty()) {
			throw new ResourceException("操作失败");
		}
		try {
			long v = Long.parseLong(trimmed);
			if (v <= 0) {
				throw new ResourceException("操作失败");
			}
			return v;
		} catch (NumberFormatException ex) {
			throw new ResourceException("操作失败");
		}
	}

	private static int normalizePageParam(String raw) {
		if (!StringUtils.hasText(raw)) {
			return 1;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return 1;
		}
		try {
			int v = Integer.parseInt(t);
			if (v == 0 || v < 1) {
				return 1;
			}
			return v;
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	private static int normalizePageSizeParam(String raw) {
		if (!StringUtils.hasText(raw)) {
			return 10;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return 10;
		}
		try {
			int v = Integer.parseInt(t);
			if (v == 0 || v < 1) {
				return 10;
			}
			return v;
		} catch (NumberFormatException e) {
			return 10;
		}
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
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMap(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}
}
