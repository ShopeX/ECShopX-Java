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

package cn.shopex.ecshopx.wsugc.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPointSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPointSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPointSettingSaveBodyDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPointSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcPointSettingSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wsugc.api.admin.v1.doc.WsugcServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.wsugc.service.setting.UgcSettingListReadService;
import cn.shopex.ecshopx.wsugc.service.setting.UgcSettingSaveService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422)
@Tag(name = "管理端-UGC积分设置", description = "UGC 积分设置管理（ugc setting point）")
@RestController("wsugcAdminV1Setting")
@RequestMapping("/api/v1/ugc/setting/point")
public class SettingController {

	private final UgcSettingSaveService ugcSettingSaveService;
	private final UgcSettingListReadService ugcSettingListReadService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public SettingController(
			UgcSettingSaveService ugcSettingSaveService,
			UgcSettingListReadService ugcSettingListReadService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.ugcSettingSaveService = ugcSettingSaveService;
		this.ugcSettingListReadService = ugcSettingListReadService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "保存积分设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 标准"
					+ " ApiResult {code:401,msg:未登录}；company_id 宽松解析缺省 0）。**无 @Activated**。@FlexibleBody(required=false) M"
					+ "ap：JSON CT 时 query 先入（保留空串）、body 覆盖；否则仅 body；**query type=/setting= 空串显式保留**；JSON body 非法 → 真实 400。"
					+ "type null → point（文案分支 point/official/video/contentCheck）。setting 必填 JSON 对象或等价字符串（null/空白/空对象 → 422「setti"
					+ "ng 不能为空」；非法 JSON → 422「setting 不是合法的 JSON」；其他类型 → 422「setting 须为 JSON 对象」）；键=keyname（固定可证键见获取端点），值 String 化（Map/Li"
					+ "st JSON 序列化；null → 空串）。**contentCheck_url SSRF 守卫：非空仅允许 https://api.weixin.qq.com**（422 专属文案；尾斜杠归一化）。"
					+ "副作用：逐键 upsert setting（0 行 → 422「未查询到更新数据」）+ Redis hash ugc_setting:{companyId} + 操作日志（失败忽略）；无事务注解。"
					+ "成功 data=**最后处理键的行 5 键 + message**（按 type：official 官方账号设置成功；point/video/contentCheck 开启・关闭文案（*_enable==1）；其他 保存设置成功）。POST 触"
					+ "发类级 @ShopLog。",
			operationId = "ugc.setting.point.saveSetting",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "type 可选（null → point）；setting 必填非空 JSON 对象/等价字符串",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WsugcPointSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "setting-save-body",
															summary = "开启积分并设每日上限",
															value = "{\"type\": \"point\", \"setting\": {\"point_enable\": \"1\", \"point_max_day\": \"100\"}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=最后处理行 5 键+message（恒 6 键）。失败：data.status_code=422（setting 系文案 / contentCheck_url 守卫 / 未查询到更新数据）。无 @Activated 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcPointSettingSaveSuccessEnvelopeDoc.class,
													WsugcPointSettingSaveBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（最后键 point_max_day；message 按 point_enable）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":2,\"type\":\"point\",\"keyname\":\"po"
													+ "int_max_day\",\"value\":\"100\",\"company_id\":1,\"message\":\"积分行为已开启\"}}"),
									@ExampleObject(
											name = "fail-setting",
											summary = "setting 不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"setting 不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-ssrf",
											summary = "contentCheck_url 守卫（嵌入 422）",
											value =
													"{\"data\":{\"message\":\"contentCheck_url 仅允许 https://api.weixin.qq.com\",\"status_code"
													+ "\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}；方法内 JWT 属性非 Map → 标准 ApiResult {code:401,msg:未登录}。",
				content = {
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												summary = "AdminAuth 拦截器（Dingo 形态）",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}")),
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcAuthFailPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-plain",
												summary = "方法内 JWT 缺陷（标准 ApiResult 形态）",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))
						}),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态（操作日志异常已忽略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/saveSetting", name = "保存积分设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> savePointSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body, jsonLike);
		// FlexibleBody 的 toObjectMap 会丢弃空串；query 中 type= 时仍保留空串以与表单合并行为一致
		if (request.getParameterMap().containsKey("type")) {
			String[] tv = request.getParameterMap().get("type");
			merged.put("type", tv != null && tv.length > 0 && tv[0] != null ? tv[0] : "");
		}
		// toObjectMap 丢弃空串；当 setting= 为空值时仍需走 JSON 解析/遍历逻辑，须保留空串以对齐
		if (request.getParameterMap().containsKey("setting")) {
			String[] sv = request.getParameterMap().get("setting");
			merged.put("setting", sv != null && sv.length > 0 && sv[0] != null ? sv[0] : "");
		}
		Object typeObj = merged.get("type");
		String typeString = typeObj != null ? typeObj.toString() : null;
		Object settingObj = merged.get("setting");

		long companyId = readLong(ud, "company_id", 0L);
		Map<String, Object> data =
				ugcSettingSaveService.savePointSettings(companyId, typeString, settingObj, jsonLike);

		long operatorId = readLong(ud, "operator_id", 0L);
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/ugc/setting/point/saveSetting");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "保存积分设置");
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
			// 操作日志失败不影响主流程
		}

		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long readLong(Map<?, ?> ud, String key, long defaultVal) {
		Object v = ud.get(key);
		if (v == null) {
			return defaultVal;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(
			HttpServletRequest request, Map<String, Object> body, boolean jsonLike) {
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
			if (v != null && v.length > 0) {
				// 单值参数保留原始空串，避免被当作「无该键」处理
				m.put(k, v[0] != null ? v[0] : "");
			}
		});
		return m;
	}

	@Operation(
			summary = "获取积分设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → 真实 401 标准"
					+ " ApiResult {code:401,msg:未登录}；company_id 宽松解析缺省 0）。query type：缺省空串参与查询（**保存端缺省 point，本端不补默认**，代码原样）。"
					+ "查询 setting 表 company_id+type（id 倒序，同 keyname 后者覆盖）；**data 多态：无行 → []**；命中 → 键值 Map<String,String>（value "
					+ "null → 空串）。固定可证键（UgcPostPointService/保存端证据）：point_enable/point_max_day/point_post_{create|like|comment|fav"
					+ "orite|share}_get_once・_get_max_times_day/**point.{post|like|comment}.refuse.get_once・.get_max_times_day（点号键名原样）**/co"
					+ "ntentCheck_url；其余键随保存端写入原样返回。只读；GET 不触发类级 @ShopLog。"
					+ "@Activated(ugc.setting.point.getSetting) 失败 → HTTP 200 + data.status_code=500 + data.code"
					+ "（400500/400002/42014）。",
			operationId = "ugc.setting.point.getSetting",
			parameters = {
				@Parameter(name = "type", in = ParameterIn.QUERY,
						description = "设置类型（缺省空串参与查询；保存端缺省 point）",
						example = "point", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=键值 Map（固定可证键见描述）或 []（无行）。无业务失败形态。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WsugcPointSettingGetSuccessEnvelopeDoc.class,
													WsugcPointSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（示例截选固定键；点号键名原样）",
											value =
													"{\"code\": 200, \"msg\": \"success\", \"data\": {\"point_enable\": \"1\", \"point_max_da"
													+ "y\": \"100\", \"point_post_create_get_once\": \"20\", \"point_post_create_get_max_times_"
													+ "day\": \"1\", \"point.post.refuse.get_once\": \"9920\", \"point.post.refuse.get_max_time"
													+ "s_day\": \"1\", \"contentCheck_url\": \"\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无行（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【ugc.setting.point.getSetting】\",\"status_code\":500,\"c"
													+ "ode\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}；方法内 JWT 属性非 Map → 标准 ApiResult {code:401,msg:未登录}。",
				content = {
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												summary = "AdminAuth 拦截器（Dingo 形态）",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}")),
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcAuthFailPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-plain",
												summary = "方法内 JWT 缺陷（标准 ApiResult 形态）",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))
						}),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WsugcForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = WsugcServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "ugc.setting.point.getSetting")
	@GetMapping(value = "/getSetting", name = "获取积分设置")
	public ResponseEntity<ApiResult<Object>> getPointSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "type", required = false) String type) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readLong(ud, "company_id", 0L);
		String typeStr = type != null ? type : "";
		Map<String, String> map = ugcSettingListReadService.loadKeyValueByCompanyAndType(companyId, typeStr);
		if (map.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(map));
	}
}
