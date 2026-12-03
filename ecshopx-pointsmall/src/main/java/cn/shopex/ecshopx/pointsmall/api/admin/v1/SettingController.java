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
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallSettingSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallSettingSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallSettingSaveBodyDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallTemplateSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallTemplateSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallTemplateSettingSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallTemplateSettingSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallTemplateSettingSaveBodyDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallTemplateSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.service.PointsmallBaseSettingWriteService;
import cn.shopex.ecshopx.pointsmall.service.PointsmallFrontSettingReadService;
import cn.shopex.ecshopx.pointsmall.service.PointsmallTemplateSettingWriteService;
import cn.shopex.ecshopx.pointsmall.validation.PointsmallBaseSettingSaveParamValidator;
import cn.shopex.ecshopx.pointsmall.web.PointsmallAdminRequestMerge;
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
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-点商城设置", description = "基础设置/模板设置读写（pointsmall setting）")
@RestController("pointsmallSettingAdminV1")
@RequestMapping("/api/v1/pointsmall")
public class SettingController {

	private static final String ENTRANCE_DOT_PREFIX = "entrance.";
	private static final String SCREEN_DOT_PREFIX = "screen.";

	private final PointsmallBaseSettingSaveParamValidator baseSettingSaveParamValidator;
	private final PointsmallBaseSettingWriteService baseSettingWriteService;
	private final PointsmallTemplateSettingWriteService templateSettingWriteService;
	private final PointsmallFrontSettingReadService frontSettingReadService;

	public SettingController(
			PointsmallBaseSettingSaveParamValidator baseSettingSaveParamValidator,
			PointsmallBaseSettingWriteService baseSettingWriteService,
			PointsmallTemplateSettingWriteService templateSettingWriteService,
			PointsmallFrontSettingReadService frontSettingReadService) {
		this.baseSettingSaveParamValidator = baseSettingSaveParamValidator;
		this.baseSettingWriteService = baseSettingWriteService;
		this.templateSettingWriteService = templateSettingWriteService;
		this.frontSettingReadService = frontSettingReadService;
	}

	private void collapseEntranceDotKeys(Map<String, Object> merged) {
		ArrayList<String> dotKeys = new ArrayList<>();
		for (String k : merged.keySet()) {
			if (k != null && k.startsWith(ENTRANCE_DOT_PREFIX)) {
				dotKeys.add(k);
			}
		}
		LinkedHashMap<String, Object> inner = new LinkedHashMap<>();
		Object existing = merged.get("entrance");
		if (existing instanceof Map<?, ?> em) {
			for (Map.Entry<?, ?> e : em.entrySet()) {
				if (e.getKey() instanceof String sk) {
					inner.put(sk, e.getValue());
				}
			}
		}
		for (String k : dotKeys) {
			String suffix = k.substring(ENTRANCE_DOT_PREFIX.length());
			inner.put(suffix, merged.get(k));
			merged.remove(k);
		}
		merged.put("entrance", inner);
	}

	private void collapseScreenDotKeys(Map<String, Object> merged) {
		ArrayList<String> dotKeys = new ArrayList<>();
		for (String k : merged.keySet()) {
			if (k != null && k.startsWith(SCREEN_DOT_PREFIX)) {
				dotKeys.add(k);
			}
		}
		LinkedHashMap<String, Object> inner = new LinkedHashMap<>();
		Object existing = merged.get("screen");
		if (existing instanceof Map<?, ?> em) {
			for (Map.Entry<?, ?> e : em.entrySet()) {
				if (e.getKey() instanceof String sk) {
					inner.put(sk, e.getValue());
				}
			}
		}
		for (String k : dotKeys) {
			String suffix = k.substring(SCREEN_DOT_PREFIX.length());
			inner.put(suffix, merged.get(k));
			merged.remove(k);
		}
		merged.put("screen", inner);
	}

	@Operation(
			summary = "保存基础设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」→ 真实 401 包装信封 code=401001）。"
							+ "入参双通道：JSON CT → merged=query+body（body 覆盖）；非 JSON 有 body 仅 body，无 body 仅 query。"
							+ "**entrance.* 点键折叠进 entrance 对象**（dot 键覆盖对象同名键）。仅消费 4 键（其余忽略）："
							+ "freight_type（**必填** trim 后 cash/point，空白允许；null/其他 → 422「物流费用必选」）、"
							+ "proportion（**键必须存在且非 null**否则 422「积分商城汇率设置必填」；空白允许；"
							+ "**freight_type=point 且非空白须 BigDecimal ≥1**）、rounding_mode（可选透传）、"
							+ "entrance（mobile_openstatus/pc_openstatus **toString 严格 \"true\" 才 true**，其余键原样保留）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status"
							+ "（**Long：Redis HSET 返回值——新建 field 1 / 覆盖已有 0**，非布尔）。"
							+ "副作用：Redis Lua HSET pointsmall_setting field=companyId（4 键 payload）；"
							+ "序列化失败/HSET null → IllegalStateException 真实 500；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(pointsmall.setting.save) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pointsmall.setting.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "保存基础设置请求体（freight_type/proportion 必填；entrance 支持点键折叠）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PointsmallSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"freight_type\":\"point\",\"proportion\":\"10\",\"rounding_mode\":\"up\","
																			+ "\"entrance\":{\"mobile_openstatus\":\"true\",\"pc_openstatus\":\"false\"}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status（Long HSET 返回值 0/1）。"
								+ "业务失败：data.status_code=422（物流费用必选 / 积分商城汇率设置必填）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointsmallSettingSaveSuccessEnvelopeDoc.class,
													PointsmallSettingSaveBizFailEnvelopeDoc.class,
													PointsmallSettingSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-new",
											summary = "首次保存（HSET 新建 field → status=1）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":1}}"),
									@ExampleObject(
											name = "success-overwrite",
											summary = "覆盖保存（HSET 已有 field → status=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":0}}"),
									@ExampleObject(
											name = "fail-freight",
											summary = "freight_type 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"物流费用必选\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pointsmall.setting.save】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；序列化失败/HSET null → IllegalStateException 也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pointsmall.setting.save")
	@PostMapping(value = "/setting", name = "保存基础设置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> saveSetting(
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
		collapseEntranceDotKeys(merged);

		Map<String, Object> mergedSubset = new LinkedHashMap<>();
		mergedSubset.put("freight_type", merged.get("freight_type"));
		if (merged.containsKey("proportion")) {
			mergedSubset.put("proportion", merged.get("proportion"));
		}
		if (merged.containsKey("rounding_mode")) {
			mergedSubset.put("rounding_mode", merged.get("rounding_mode"));
		}
		mergedSubset.put("entrance", merged.get("entrance"));

		baseSettingSaveParamValidator.validate(mergedSubset);
		long status = baseSettingWriteService.save(companyId, mergedSubset);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", status)));
	}

	@Operation(
			summary = "获取基础设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」→ 真实 401 包装信封 code=401001）。"
							+ "**无 query/body 入参**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data = 缺省模板 + Redis pointsmall_setting hash"
							+ "（field=companyId）JSON putAll 覆盖：freight_type（缺省 cash）/proportion（缺省字符串 \"1\"）/rounding_mode（缺省 down）"
							+ "/entrance（缺省 {mobileterminal_openstatus:false,pc_openstatus:false}；**保存端归一 mobile_openstatus/pc_openstatus**，"
							+ "存储原样透出不做 H5 normalize）；Redis 覆盖可含额外键（不列契约）。"
							+ "副作用：**无**（Redis 读）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(pointsmall.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pointsmall.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 基础设置（缺省 + Redis 覆盖）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointsmallSettingGetSuccessEnvelopeDoc.class,
													PointsmallSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "未配置（缺省模板）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"freight_type\":\"cash\",\"proportion\":\"1\","
															+ "\"rounding_mode\":\"down\",\"entrance\":{\"mobileterminal_openstatus\":false,"
															+ "\"pc_openstatus\":false}}}"),
									@ExampleObject(
											name = "success-saved",
											summary = "已保存（entrance 归一键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"freight_type\":\"point\",\"proportion\":\"10\","
															+ "\"rounding_mode\":\"up\",\"entrance\":{\"mobile_openstatus\":true,"
															+ "\"pc_openstatus\":false}}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pointsmall.setting.get】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pointsmall.setting.get")
	@GetMapping(value = "/setting", name = "获取基础设置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getSetting(@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = new LinkedHashMap<>((Map<String, Object>) jwtMap);
		long companyId = PointsmallAdminRequestMerge.readRequiredLong(ud, "company_id");

		Map<String, Object> data = frontSettingReadService.getAdminBaseSetting(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "保存模板设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」→ 真实 401 包装信封 code=401001）。"
							+ "入参双通道：JSON CT → merged=query+body（body 覆盖）；非 JSON 有 body 仅 body，无 body 仅 query。"
							+ "**screen.* 点键折叠进 screen 对象**。仅消费 2 键（其余忽略）："
							+ "pc_banner（可选集合，**>4 张 → 422「PC端Banner轮播图最多可设置4张」**；非集合归 []）、"
							+ "screen（3 开关 toString 严格 \"true\" 归一 Boolean；point_section 归一二元组数组；"
							+ "**归一后 point_openstatus=true 时 point_section 须 1-5 组且每组两槽非空白**，"
							+ "否则 422「积分区间最少设置1组」/「积分区间最多可设置5组」/「请设置完整的积分区间」；其余键原样保留）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status"
							+ "（**Long：Redis HSET 返回值——新建 field 1 / 覆盖已有 0**，非布尔）。"
							+ "副作用：Redis Lua HSET pointsmall_template_setting field=companyId；"
							+ "序列化失败/HSET null → IllegalStateException 真实 500；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(pointsmall.template.setting.save) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pointsmall.template.setting.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存模板设置请求体（pc_banner/screen 可选；screen 支持点键折叠）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PointsmallTemplateSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"pc_banner\":[\"https://example.com/banner.jpg\"],"
																			+ "\"screen\":{\"brand_openstatus\":\"true\",\"cat_openstatus\":\"true\","
																			+ "\"point_openstatus\":\"true\",\"point_section\":[[0,100]]}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status（Long HSET 返回值 0/1）。"
								+ "业务失败：data.status_code=422（Banner 最多 4 张 / 积分区间 1-5 组・完整校验）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointsmallTemplateSettingSaveSuccessEnvelopeDoc.class,
													PointsmallTemplateSettingSaveBizFailEnvelopeDoc.class,
													PointsmallTemplateSettingSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-new",
											summary = "首次保存（HSET 新建 field → status=1）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":1}}"),
									@ExampleObject(
											name = "success-overwrite",
											summary = "覆盖保存（HSET 已有 field → status=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":0}}"),
									@ExampleObject(
											name = "fail-section",
											summary = "积分区间缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"积分区间最少设置1组\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pointsmall.template.setting.save】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；序列化失败/HSET null → IllegalStateException 也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pointsmall.template.setting.save")
	@PostMapping(value = "/template/setting", name = "保存模板设置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> saveTemplateSetting(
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
		collapseScreenDotKeys(merged);

		Map<String, Object> subset = new LinkedHashMap<>();
		subset.put("pc_banner", merged.get("pc_banner"));
		subset.put("screen", merged.get("screen"));

		long status = templateSettingWriteService.saveTemplateSetting(companyId, subset);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", status)));
	}

	@Operation(
			summary = "获取模板设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」→ 真实 401 包装信封 code=401001）。"
							+ "**无 query/body 入参**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data = 缺省模板 + Redis pointsmall_template_setting hash"
							+ "（field=companyId）JSON putAll 覆盖：pc_banner（缺省 3 个官方 CDN 图 URL 数组）/screen"
							+ "（缺省 brand_openstatus true/cat_openstatus true/point_openstatus false/point_section []；"
							+ "保存端 3 开关严格 \"true\" 归一 Boolean、point_section 归一二元组数组）；Redis 覆盖可含额外键（不列契约）。"
							+ "副作用：**无**（Redis 读）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(pointsmall.template.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pointsmall.template.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 模板设置（pc_banner + screen 4 键）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointsmallTemplateSettingGetSuccessEnvelopeDoc.class,
													PointsmallTemplateSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "未配置（缺省模板，banner 节选 1 个）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pc_banner\":[\"https://b-img-cdn.yuanyuanke.cn/image/21/2021/03/05/f9d2d5928c7c9ec97f4b1e2a473f44078PjR2ONSsqs5xTza01jT53e437T35ILB\"],"
															+ "\"screen\":{\"brand_openstatus\":true,\"cat_openstatus\":true,"
															+ "\"point_openstatus\":false,\"point_section\":[]}}}"),
									@ExampleObject(
											name = "success-saved",
											summary = "已保存（积分栏目开启 + 区间）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pc_banner\":[],"
															+ "\"screen\":{\"brand_openstatus\":false,\"cat_openstatus\":true,"
															+ "\"point_openstatus\":true,\"point_section\":[[0,100]]}}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pointsmall.template.setting.get】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pointsmall.template.setting.get")
	@GetMapping(value = "/template/setting", name = "获取模板设置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getTemplateSetting(@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = new LinkedHashMap<>((Map<String, Object>) jwtMap);
		long companyId = PointsmallAdminRequestMerge.readRequiredLong(ud, "company_id");

		Map<String, Object> data = frontSettingReadService.getAdminTemplateSetting(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
