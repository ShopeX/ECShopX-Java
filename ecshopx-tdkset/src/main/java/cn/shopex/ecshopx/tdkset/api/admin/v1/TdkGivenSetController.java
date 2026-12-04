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

package cn.shopex.ecshopx.tdkset.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.tdkset.service.TdkGivenSaveService;
import cn.shopex.ecshopx.tdkset.service.TdkGivenSetMenuPermissionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.tdkset.api.admin.v1.doc.TdksetForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.tdkset.api.admin.v1.doc.TdkGivenInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.tdkset.api.admin.v1.doc.TdkGivenInfoTypeFailEnvelopeDoc;
import cn.shopex.ecshopx.tdkset.api.admin.v1.doc.TdkGivenInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.tdkset.api.admin.v1.doc.TdkGivenInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.tdkset.api.admin.v1.doc.TdkGivenSaveBodyDoc;
import cn.shopex.ecshopx.tdkset.api.admin.v1.doc.TdkGivenSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.tdkset.api.admin.v1.doc.TdkGivenSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.tdkset.api.admin.v1.doc.TdkGivenSaveActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-TDK特定页面", description = "TDK 特定页面（details/list）配置获取/保存（tdkset）")
@RestController("tdkGivenSetAdminV1")
@RequestMapping("/api/v1")
public class TdkGivenSetController {

	private final CompanysActivationService companysActivationService;
	private final TdkGivenSetMenuPermissionService tdkGivenSetMenuPermissionService;
	private final TdkGivenSaveService tdkGivenSaveService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public TdkGivenSetController(
			CompanysActivationService companysActivationService,
			TdkGivenSetMenuPermissionService tdkGivenSetMenuPermissionService,
			TdkGivenSaveService tdkGivenSaveService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.companysActivationService = companysActivationService;
		this.tdkGivenSetMenuPermissionService = tdkGivenSetMenuPermissionService;
		this.tdkGivenSaveService = tdkGivenSaveService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "获取TDK特定页面配置信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **unaut"
					+ "horized=true → 真实 401 包装 code=401001**）。**company_id 缺失/≤0 → ForbiddenException（未激活）→ HT"
					+ "TP 200 {data:{message,status_code:403}}**；公司不存在/禁用 → 200 嵌入 403「未激活或者被禁止登入」；服务内菜单权限二次校验（"
					+ "source=salesperson_workwechat 或 admin 直通；否则按角色菜单 apis 判定，失败 → 200 嵌入 403「您没有此操作的权限」/「帐号没"
					+ "有绑定角色，请联系管理员添加」）。**type 仅 details/list**（其他 → 控制器直接 200 {data:{message:类型错误,status_code:"
					+ "422}}）。数据源 Redis 键 TdkGiven_{type}_{company_id}，按 country_code（缺省 zh-CN）取语言切片；缺失/非法/切片空 "
					+ "→ 默认 {title:\"\",mate_description:\"\",mate_keywords:\"\"}；命中 → 切片透传（保存端 4 键含 update_tim"
					+ "e）。成功为标准 ApiResult {code:200,msg:success,data}。@Activated(pcdecoration.tdkgivenset.info)"
					+ " 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。类级 @ShopLog。",
			operationId = "pcdecoration.tdkgivenset.info",
			parameters = {
				@Parameter(name = "type", in = ParameterIn.PATH, required = true,
						description = "页面类型（**仅 details/list**；其他 → 200 嵌入 422「类型错误」）",
						example = "details", schema = @Schema(type = "string", allowableValues = {"details", "list"})),
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语言标签（Redis 外层键；缺省/空白 → zh-CN；不做支持语言 clamp）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=配置（默认 3 键空串 / 保存切片 4 键）。"
								+ "type 非法：{data:{message:类型错误,status_code:422}}；"
								+ "激活/权限失败：data.status_code=403；多语言配置缺失：data.status_code=422；"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													TdkGivenInfoSuccessEnvelopeDoc.class,
													TdkGivenInfoTypeFailEnvelopeDoc.class,
													TdksetForbiddenDingoEnvelopeDoc.class,
													TdkGivenInfoBizFailEnvelopeDoc.class,
													TdkGivenInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已保存配置（4 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"title\":\"商品详情页\",\"mate_description\":\"精"
													+ "选好物\",\"mate_keywords\":\"好物,精选\",\"update_time\":1764892800}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置（3 键空串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"title\":\"\",\"mate_description\":\"\",\"m"
											+ "ate_keywords\":\"\"}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "type 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"类型错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-permission",
											summary = "菜单权限不足（嵌入 403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pcdecoration.tdkgivenset.info】\",\"status_code\":500,\""
													+ "code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map → unauthorized=true 包装 "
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略）。"
								+ "**服务内激活/权限失败走 200 嵌入 403（见 200 示例），非本形态**。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pcdecoration.tdkgivenset.info")
	@GetMapping(value = "/pcdecoration/tdkgivenset/{type}", name = "获取TDK特定页面配置信息")
	public ResponseEntity<?> getInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("type") String type,
			@Parameter(hidden = true) @RequestParam(value = "country_code", required = false) String countryCode) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		tdkGivenSetMenuPermissionService.assertTdkGivenInfo(user);

		if (!"details".equals(type) && !"list".equals(type)) {
			Map<String, Object> data = new LinkedHashMap<>();
			data.put("message", "类型错误");
			data.put("status_code", 422);
			Map<String, Object> root = new LinkedHashMap<>();
			root.put("data", data);
			return ResponseEntity.ok(root);
		}

		Map<String, Object> payload = tdkGivenSaveService.getGivenSetInfo(type, companyId, countryCode);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "TDK特定页面信息添加&修改",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **unaut"
					+ "horized=true → 真实 401 包装 code=401001**）。company_id 缺失/≤0 / 公司不存在或禁用 / 菜单权限不足 → **HTTP 20"
					+ "0 嵌入 403**（文案同获取端点）。**type 仅 details/list**（其他 → 控制器直接 200 {data:{message:类型错误,status_co"
					+ "de:422}}）。**@FlexibleBody(required=false) Map，读取 title/mate_description/mate_keywords/co"
					+ "untry_code**；JSON 请求扁平参数+body 合并（body 覆盖），非 JSON 仅 body。三文本键 toString（null → 空串，**无必填校验*"
					+ "*）；mate_keywords 中文逗号转英文。**副作用：Redis 整键覆盖写 TdkGiven_{type}_{company_id}={语言:{title,mate_"
					+ "description,mate_keywords,update_time=now}}——其他语言切片丢失（实现如此）**；成功后写操作员日志（四键 params 快照）。成功"
					+ "为标准 ApiResult {code:200,msg:success,data:[]}（**恒空数组**）。POST 触发 @ShopLog。@Activated(pcdec"
					+ "oration.tdkgivenset.save) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002"
					+ "/42014）。",
			operationId = "pcdecoration.tdkgivenset.save",
			parameters = {
				@Parameter(name = "type", in = ParameterIn.PATH, required = true,
						description = "页面类型（**仅 details/list**；其他 → 200 嵌入 422「类型错误」）",
						example = "details", schema = @Schema(type = "string", allowableValues = {"details", "list"}))
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = TdkGivenSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-body",
															summary = "保存中文切片（中文逗号将转英文；键亦可走 query）",
													value =
													"{\"title\":\"商品详情页\",\"mate_description\":\"精选好物\",\"mate_keywords\":\"好物，精选\",\"country"
													+ "_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，**data=[] 空数组**。"
								+ "type 非法：{data:{message:类型错误,status_code:422}}；激活/权限失败：data.status_code=403；"
								+ "保存失败/多语言配置缺失：data.status_code=422；"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													TdkGivenSaveSuccessEnvelopeDoc.class,
													TdkGivenInfoTypeFailEnvelopeDoc.class,
													TdksetForbiddenDingoEnvelopeDoc.class,
													TdkGivenSaveBizFailEnvelopeDoc.class,
													TdkGivenSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data=[]）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-type",
											summary = "type 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"类型错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-save",
											summary = "Redis 写入失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"保存失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pcdecoration.tdkgivenset.save】\",\"status_code\":500,\""
													+ "code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map → unauthorized=true 包装 "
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略）。"
								+ "**服务内激活/权限失败走 200 嵌入 403，非本形态**。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；操作员日志写入异常未捕获走此形态（Redis 写入异常已包装 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pcdecoration.tdkgivenset.save")
	@PostMapping(value = "/pcdecoration/tdkgivenset/{type}", name = "TDK特定页面信息添加&修改")
	public ResponseEntity<?> save(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("type") String type,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		tdkGivenSetMenuPermissionService.assertTdkGivenSave(user);

		if (!"details".equals(type) && !"list".equals(type)) {
			// 兼容历史行为：类型错误时返回 HTTP 200 + data.message / data.status_code 422
			Map<String, Object> data = new LinkedHashMap<>();
			data.put("message", "类型错误");
			data.put("status_code", 422);
			Map<String, Object> root = new LinkedHashMap<>();
			root.put("data", data);
			return ResponseEntity.ok(root);
		}

		Map<String, Object> merged = mergeInput(request, body);
		Object titleRaw = merged.get("title");
		Object descRaw = merged.get("mate_description");
		Object mkRaw = merged.get("mate_keywords");
		Object countryObj = merged.get("country_code");
		String countryCodeRaw = countryObj == null ? null : String.valueOf(countryObj);

		String title = titleRaw == null ? "" : String.valueOf(titleRaw);
		String mateDescription = descRaw == null ? "" : String.valueOf(descRaw);
		String mk = mkRaw == null ? "" : String.valueOf(mkRaw);
		mk = mk.replace("，", ",");

		Map<String, Object> reason = new LinkedHashMap<>();
		reason.put("title", title);
		reason.put("mate_description", mateDescription);
		reason.put("mate_keywords", mk);
		reason.put("update_time", (int) (System.currentTimeMillis() / 1000L));

		tdkGivenSaveService.saveSet(type, companyId, reason, countryCodeRaw);

		long operatorId = toLong(user.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/pcdecoration/tdkgivenset/" + type);
		logCtx.put("ip", clientIp(request));
		Map<String, Object> logParams = new LinkedHashMap<>();
		logParams.put("title", title);
		logParams.put("mate_description", mateDescription);
		logParams.put("mate_keywords", mk);
		logParams.put("country_code", countryCodeRaw);
		try {
			logCtx.put("params", objectMapper.writeValueAsString(logParams));
		} catch (Exception e) {
			logCtx.put("params", logParams.toString());
		}
		logCtx.put("operator_name", "TDK特定页面信息添加&修改");
		logCtx.put("log_type", "operator");
		Object merchantId = user.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		operatorLogsWriteService.addLogs(logCtx);

		return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
	}

	private Map<String, Object> mergeInput(HttpServletRequest request, Map<String, Object> body) {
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
}
