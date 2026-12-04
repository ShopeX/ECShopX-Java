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

package cn.shopex.ecshopx.thirdparty.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyMapSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyMapSettingGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyMapSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyMapSettingSetBodyDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyMapSettingSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyMapSettingSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyMapSettingSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.thirdparty.service.map.MapConfigAdminService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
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
		notFound = false
)
@AdminAuth
@ShopLog
@Tag(name = "管理端-第三方地图", description = "第三方地图定位配置（third-party map）")
@RestController("thirdPartyMapAdminV1")
@RequestMapping("/api/v1")
public class MapController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final MapConfigAdminService mapConfigAdminService;

	public MapController(MapConfigAdminService mapConfigAdminService) {
		this.mapConfigAdminService = mapConfigAdminService;
	}

	@Operation(
			summary = "更新第三方地图定位的类型",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **真实 401 固定文案 code=401001**；≤0 不拦截；校验通过后才读取）。**@FlexibleBody(required=false) "
					+ "Map + mergeInputLikeFlexibleResolver**：jsonLike → query/表单与 body 合并（body 覆盖）；否则 body 优先；"
					+ "JSON body 非法 → 真实 400「请求体格式错误」。map_type trim 必填（「地图配置类型必填！」；**无枚举校验**，惯例 amap/tencent）；a"
					+ "pp_key trim 必填（「key必填！」）；is_default 必填且仅 Boolean/整数0/1（含 0.0/1.0）/字符串「0」「1」（「参数有误」）；app_"
					+ "secret 可选 toString 不 trim（null→空串）。副作用（事务）：is_default=1 → 本公司全部行置非默认；=0 → **对侧类型行置默认**（t"
					+ "encent↔amap 互换）；同 company+type 计数>0 → UPDATE（回读无行 → 422「未查询到更新数据」）否则 INSERT；回读行返回。**事务内非"
					+ " Resource 异常 → 回滚且返回 200 {data:[]}**。成功为**裸 {data:行} 信封（无 code/msg，恒 8 键）**。POST 触发类级 @S"
					+ "hopLog。@Activated(third.map.setting.set) 失败 → HTTP 200 + data.status_code=500 + data.cod"
					+ "e（400500/400002/42014）。",
			operationId = "third.map.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "jsonLike 时 query/表单参数与 body 合并（body 覆盖）；非 jsonLike body 优先",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThirdPartyMapSettingSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-body",
															summary = "设 amap 为默认",
															value = "{\"map_type\":\"amap\",\"app_key\":\"amap-demo-key\",\"app_secret\":\"amap-demo-secret\",\"is_default\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：裸 {data:行}（恒 8 键）；内部异常回滚 → {data:[]}。参数/业务失败：data.status_code=422（地图配置类型必填！/"
						+ " key必填！/ 参数有误 / 未查询到更新数据）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）"
						+ "。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThirdPartyMapSettingSetSuccessEnvelopeDoc.class,
													ThirdPartyMapSettingSetBizFailEnvelopeDoc.class,
													ThirdPartyMapSettingSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（8 键行）",
											value =
													"{\"data\":{\"id\":9,\"company_id\":1,\"type\":\"amap\",\"app_key\":\"amap-demo-key\",\"a"
													+ "pp_secret\":\"amap-demo-secret\",\"is_default\":1,\"created\":1764892800,\"updated\":176"
													+ "4979200}}"),
									@ExampleObject(
											name = "success-rollback-empty",
											summary = "内部异常回滚（data=[]，仍 200）",
											value = "{\"data\":[]}"),
									@ExampleObject(
											name = "fail-is-default",
											summary = "is_default 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【third.map.setting.set】\",\"status_code\":500,\"code\":4"
													+ "00500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map / company_id 缺失或非数字 → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（「未登录」原文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThirdPartyAuthFailDingoEnvelopeDoc.class,
													ThirdPartyAuthFailWrappedEnvelopeDoc.class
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
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（服务内非 Resource 异常已被捕获转 data=[]）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "third.map.setting.set")
	@PostMapping(value = "/third/map/setting", name = "更新第三方地图定位的类型")
	public ResponseEntity<Map<String, Object>> set(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		String mt = firstString(merged.get("map_type"));
		if (!StringUtils.hasText(mt)) {
			throw new BadRequestException("地图配置类型必填！");
		}
		String appKey = firstString(merged.get("app_key"));
		if (!StringUtils.hasText(appKey)) {
			throw new BadRequestException("key必填！");
		}
		if (merged.get("is_default") == null) {
			throw new BadRequestException("参数有误");
		}
		if (!isValidIsDefaultInput(merged.get("is_default"))) {
			throw new BadRequestException("参数有误");
		}
		String secret = merged.get("app_secret") == null ? "" : merged.get("app_secret").toString();
		int isDef = normalizeIsDefault(merged.get("is_default"));
		long companyId = readRequiredLong(ud, "company_id");

		Optional<Map<String, Object>> result =
				mapConfigAdminService.set(companyId, mt, appKey, secret, isDef);
		if (result.isEmpty()) {
			Map<String, Object> out = new LinkedHashMap<>();
			out.put("data", Collections.emptyList());
			return ResponseEntity.ok(out);
		}
		return ResponseEntity.ok(Map.of("data", result.get()));
	}

	@Operation(
			summary = "获取第三方地图定位的类型",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **UnauthorizedException「未登录」→ unauthorized=true 包装 → 真实 401 固定文案 code=401001*"
					+ "*；≤0 不拦截）。无 query/path/body 入参。查询 map_config WHERE company_id：有行 → {total_count:行数,list:"
					+ "全部行 ORDER BY id DESC}（行恒 8 键，type/app_key/app_secret null→空串，is_default 0/1）。**无行 → tota"
					+ "l_count 恒 1，list=[默认行 或 []]**：默认行取 is_default=true LIMIT 1；无默认且平台 amap key/secret 均非空 → "
					+ "**INSERT amap 默认行（GET 写副作用）**并返回；否则元素为 []。无行分支经防击穿缓存 prevention:map_default_info:{sha1(c"
					+ "ompanyId)}（TTL 60s）；缓存 Redis 异常 → 422「地图配置缓存服务异常，请稍后重试」。成功为**裸 {data:{total_count,list}}"
					+ " 信封（无 code/msg）**。@Activated(third.map.setting.get) 失败 → HTTP 200 + data.status_code=500"
					+ " + data.code（400500/400002/42014）。类级 @ShopLog。",
			operationId = "third.map.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：裸 {data:{total_count,list}}（有行=全部行；无行=单元素 [默认行 或 []]，total_count 恒 1）。业务失败：d"
						+ "ata.status_code=422（地图配置缓存服务异常，请稍后重试）。@Activated 失败：data.status_code=500 + code（400500/4"
						+ "00002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThirdPartyMapSettingGetSuccessEnvelopeDoc.class,
													ThirdPartyMapSettingGetBizFailEnvelopeDoc.class,
													ThirdPartyMapSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一行 amap 默认配置（8 键）",
											value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"id\":9,\"company_id\":1,\"type\":\"amap\",\"ap"
													+ "p_key\":\"amap-demo-key\",\"app_secret\":\"amap-demo-secret\",\"is_default\":1,\"created"
													+ "\":1764892800,\"updated\":1764892800}]}}"),
									@ExampleObject(
											name = "success-no-config",
											summary = "无配置且平台 amap 未配（list=[[]]，total_count=1）",
											value = "{\"data\":{\"total_count\":1,\"list\":[[]]}}"),
									@ExampleObject(
											name = "fail-cache",
											summary = "缓存 Redis 异常（嵌入 422）",
											value = "{\"data\":{\"message\":\"地图配置缓存服务异常，请稍后重试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【third.map.setting.get】\",\"status_code\":500,\"code\":4"
													+ "00500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map / company_id 缺失或非数字 → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（「未登录」原文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThirdPartyAuthFailDingoEnvelopeDoc.class,
													ThirdPartyAuthFailWrappedEnvelopeDoc.class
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
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "third.map.setting.get")
	@GetMapping(value = "/third/map/setting", name = "获取第三方地图定位的类型")
	public ResponseEntity<Map<String, Object>> get(@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> payload = mapConfigAdminService.get(companyId);
		return ResponseEntity.ok(Map.of("data", payload));
	}

	private static Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		if (body != null) {
			return new LinkedHashMap<>(body);
		}
		return new LinkedHashMap<>(parameterMapToMap(request));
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

	private static long readRequiredLong(Map<?, ?> ud, String key) {
		Object v = ud.get(key);
		if (v == null) {
			throw new UnauthorizedException("未登录");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}

	private static String firstString(Object raw) {
		if (raw == null) {
			return null;
		}
		String t = raw.toString().trim();
		return StringUtils.hasText(t) ? t : null;
	}

	private static boolean isValidIsDefaultInput(Object v) {
		if (v instanceof Boolean) {
			return true;
		}
		if (v instanceof Number n) {
			int i = n.intValue();
			if (i != 0 && i != 1) {
				return false;
			}
			return n.doubleValue() == i;
		}
		if (v instanceof String s) {
			String t = s.trim();
			return "0".equals(t) || "1".equals(t);
		}
		return false;
	}

	private static int normalizeIsDefault(Object v) {
		if (v instanceof Boolean b) {
			return b ? 1 : 0;
		}
		if (v instanceof Number n) {
			return n.intValue();
		}
		if (v instanceof String s) {
			String t = s.trim();
			if ("1".equals(t)) {
				return 1;
			}
			if ("0".equals(t)) {
				return 0;
			}
		}
		throw new IllegalStateException("normalizeIsDefault: unreachable after validation");
	}
}
