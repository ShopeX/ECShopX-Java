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

package cn.shopex.ecshopx.onecode.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.util.ValuePresence;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeAuthFailEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeAuthForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeBatchsCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeBatchsCreateBodyDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeBatchsCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeBatchsDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeBatchsDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeBatchsDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeBatchsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeBatchsListRowDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeBatchsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeBatchsListValidationPlainEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeBatchsUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeBatchsUpdateBodyDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeBatchsUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeBatchsWxaCodeActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeBizFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.onecode.service.BatchsAddService;
import cn.shopex.ecshopx.onecode.service.BatchsDeleteService;
import cn.shopex.ecshopx.onecode.service.BatchsDetailService;
import cn.shopex.ecshopx.onecode.service.BatchsListService;
import cn.shopex.ecshopx.onecode.service.BatchsUpdateService;
import cn.shopex.ecshopx.onecode.service.OneCodeBatchsWxaQrcodeService;
import cn.shopex.ecshopx.onecode.service.OneCodeShopOperatorContextGate;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.http.MediaType;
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
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422
)
@Tag(name = "管理端-一物一码批次", description = "物品批次添加/列表/详情/更新/删除/小程序码（onecode batchs admin）")
@RestController("onecodeBatchsAdminV1")
@RequestMapping("/api/v1")
public class BatchsController {

	private static final String BATCHS_LIST_VALIDATION_MESSAGE = "获取批次列表出错.";

	private static final String BATCHS_DETAIL_VALIDATION_MESSAGE = "获取物品详情出错.";

	private static final String BATCHS_DELETE_VALIDATION_MESSAGE = "删除物品批次出错.";

	private static final String WXA_STREAM_VALIDATION_MESSAGE = "获取小程序码参数出错，请检查.";

	private static final Pattern SIGNED_INTEGER_STRING = Pattern.compile("^-?\\d+$");

	private final BatchsAddService batchsAddService;
	private final BatchsDeleteService batchsDeleteService;
	private final BatchsUpdateService batchsUpdateService;
	private final BatchsListService batchsListService;
	private final BatchsDetailService batchsDetailService;
	private final OneCodeShopOperatorContextGate oneCodeShopOperatorContextGate;
	private final OneCodeBatchsWxaQrcodeService oneCodeBatchsWxaQrcodeService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public BatchsController(
			BatchsAddService batchsAddService,
			BatchsDeleteService batchsDeleteService,
			BatchsUpdateService batchsUpdateService,
			BatchsListService batchsListService,
			BatchsDetailService batchsDetailService,
			OneCodeShopOperatorContextGate oneCodeShopOperatorContextGate,
			OneCodeBatchsWxaQrcodeService oneCodeBatchsWxaQrcodeService,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.batchsAddService = batchsAddService;
		this.batchsDeleteService = batchsDeleteService;
		this.batchsUpdateService = batchsUpdateService;
		this.batchsListService = batchsListService;
		this.batchsDetailService = batchsDetailService;
		this.oneCodeShopOperatorContextGate = oneCodeShopOperatorContextGate;
		this.oneCodeBatchsWxaQrcodeService = oneCodeBatchsWxaQrcodeService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "添加物品批次",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（gate/方法内属性缺失 → UnauthorizedException「未登录」，unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）。"
							+ "**gate（assertCreateBatchs）**：company_id≤0 → Forbidden「未激活」、公司查无/禁用（source≠salesperson）→「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "operator_type 空白 → BadRequest「operator_type 不能为空」→ **HTTP 200 嵌入 422**；distributor 类型无店铺 →「权限信息有误」、JWT 选中店铺越权 →「您没有权限管理此店铺」；"
							+ "staff 带店铺列表时校验 **merged distributor_id**（query/body）范围，越权 →「您没有权限管理此店铺」（HTTP 200 Dingo 403）；"
							+ "路由权限（onecode.batchs.create）：salesperson_workwechat 豁免、check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免，"
							+ "失败 →「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "**@FlexibleBody(required=false) Map 双通道**：application/json 时 query 参数 + body 合并（**body 覆盖 query**）；非 JSON 时仅 body（form 经解析器）。"
							+ "校验（均嵌入 422）：thing_id 必填正整数「物品id必填」；batch_number/batch_name 必填非空「请填写批次编号/名称」；batch_quantity 必填正整数「请填写批次件数」；"
							+ "show_trace **键必填**（缺失/null/空白串 →「是否显示流通信息」），仅有效真值显式置 true，**false/\"0\"/0 不改域缺省 true（响应恒 true）**；"
							+ "trace_info 键存在且有效值才写库（否则响应 []）；distributor_id 仅 gate 读取不落库。"
							+ "服务（@Transactional）：INSERT onecode_batchs；Things selectOne thing_id（**无 company 过滤**）查无 → 422「关联的码类型不存在」；"
							+ "UPDATE things 批次计数/件数累加 WHERE thing_id AND company_id，0 行 → 422「未查询到更新数据」（回滚）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为新建批次行（恒 10 键，复用列表行结构）。"
							+ "副作用：INSERT/UPDATE + 操作日志 addLogs（异常吞掉）。"
							+ "@Activated(onecode.batchs.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014；类级 DINGO，无方法级覆盖）。",
			operationId = "onecode.batchs.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "添加物品批次请求体（thing_id/batch_number/batch_name/batch_quantity/show_trace 必填，trace_info/distributor_id 可选；application/json 时同名 query 参数等价，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OneCodeBatchsCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"thing_id\":1,\"batch_number\":\"B20231101001\",\"batch_name\":\"示例批次\","
																			+ "\"batch_quantity\":100,\"show_trace\":true,\"trace_info\":[]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为新建批次行（恒 10 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 权限信息有误 /"
								+ " 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）、"
								+ "422（物品id必填 / 请填写批次编号 / 请填写批次名称 / 请填写批次件数 / 是否显示流通信息 / operator_type 不能为空 /"
								+ " 关联的码类型不存在 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OneCodeBatchsCreateSuccessEnvelopeDoc.class,
													OneCodeBizFailDingoEnvelopeDoc.class,
													OneCodeForbiddenDingoEnvelopeDoc.class,
													OneCodeBatchsCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data 恒 10 键；show_trace 恒 true；trace_info 未写时 []）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"batch_id\":1,\"company_id\":1,\"thing_id\":1,"
															+ "\"batch_number\":\"B20231101001\",\"batch_name\":\"示例批次\",\"batch_quantity\":100,"
															+ "\"show_trace\":true,\"trace_info\":[],\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-thingid",
											summary = "thing_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"物品id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-showtrace",
											summary = "show_trace 键缺失/null（嵌入 422）",
											value = "{\"data\":{\"message\":\"是否显示流通信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-things",
											summary = "关联码类型查无（嵌入 422，回滚）",
											value = "{\"data\":{\"message\":\"关联的码类型不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【onecode.batchs.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "gate/方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（gate）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id/operator_id/merchant_id 非数字"
								+ "（NumberFormatException）、DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "onecode.batchs.create")
	@PostMapping(value = "/onecode/batchs", name = "添加物品批次")
	public ResponseEntity<ApiResult<Map<String, Object>>> createBatchs(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		oneCodeShopOperatorContextGate.assertCreateBatchs(request, merged);

		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}

		long companyId = toLong(ud.get("company_id"));

		long thingId = parseRequiredPositiveLong(merged.get("thing_id"), "物品id必填");
		String batchNumber = requiredNonEmptyString(merged.get("batch_number"), "请填写批次编号");
		String batchName = requiredNonEmptyString(merged.get("batch_name"), "请填写批次名称");
		int batchQuantity = parseRequiredPositiveInt(merged.get("batch_quantity"), "请填写批次件数");
		validateShowTracePresent(merged);

		boolean showTraceForData = ValuePresence.hasEffectiveValue(merged.get("show_trace"));
		Object traceInfoRaw = merged.get("trace_info");
		boolean setTraceInfo = merged.containsKey("trace_info") && ValuePresence.hasEffectiveValue(traceInfoRaw);

		Map<String, Object> data =
				batchsAddService.addBatchs(
						companyId, thingId, batchNumber, batchName, batchQuantity, showTraceForData, traceInfoRaw, setTraceInfo);

		Map<String, Object> logParams = new LinkedHashMap<>(merged);
		logParams.put("company_id", companyId);
		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/onecode/batchs");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(logParams));
		} catch (Exception e) {
			logCtx.put("params", logParams.toString());
		}
		logCtx.put("operator_name", "添加物品批次");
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

		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static void validateShowTracePresent(Map<String, Object> merged) {
		if (!merged.containsKey("show_trace") || merged.get("show_trace") == null) {
			throw new BadRequestException("是否显示流通信息");
		}
		Object v = merged.get("show_trace");
		if (v instanceof String s && !StringUtils.hasText(s)) {
			throw new BadRequestException("是否显示流通信息");
		}
	}

	private static long parseRequiredPositiveLong(Object raw, String message) {
		if (raw == null) {
			throw new BadRequestException(message);
		}
		long v;
		try {
			if (raw instanceof Number n) {
				v = n.longValue();
			} else {
				String t = raw.toString().trim();
				if (!StringUtils.hasText(t)) {
					throw new BadRequestException(message);
				}
				v = Long.parseLong(t);
			}
		} catch (NumberFormatException e) {
			throw new BadRequestException(message);
		}
		if (v < 1) {
			throw new BadRequestException(message);
		}
		return v;
	}

	private static int parseRequiredPositiveInt(Object raw, String message) {
		if (raw == null) {
			throw new BadRequestException(message);
		}
		int v;
		try {
			if (raw instanceof Number n) {
				v = n.intValue();
			} else {
				String t = raw.toString().trim();
				if (!StringUtils.hasText(t)) {
					throw new BadRequestException(message);
				}
				v = Integer.parseInt(t);
			}
		} catch (NumberFormatException e) {
			throw new BadRequestException(message);
		}
		if (v < 1) {
			throw new BadRequestException(message);
		}
		return v;
	}

	private static String requiredNonEmptyString(Object raw, String message) {
		if (raw == null) {
			throw new BadRequestException(message);
		}
		String s = raw instanceof String str ? str : raw.toString();
		if (!StringUtils.hasText(s)) {
			throw new BadRequestException(message);
		}
		return s;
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

	@Operation(
			summary = "获取物品批次列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（gate/方法内属性缺失 → UnauthorizedException「未登录」，unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）。"
							+ "**方法级 @DingoResponse resource=PLAIN 覆盖类级 DINGO**：ResourceException → **真实 HTTP 422 标准 ApiResult**（嵌入码不透出）。"
							+ "**gate（assertBatchsList）**：company_id≤0 → Forbidden「未激活」、公司查无/禁用（source≠salesperson）→「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "operator_type 空白 → BadRequest「operator_type 不能为空」→ **HTTP 200 嵌入 422**（badRequest=DINGO_422）；"
							+ "distributor 类型无店铺 →「权限信息有误」、JWT 选中店铺越权 →「您没有权限管理此店铺」（HTTP 200 Dingo 403）；"
							+ "路由权限（onecode.batchs.lists）：salesperson_workwechat 豁免、check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免，"
							+ "失败 →「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "**分页校验**：page/pageSize 必填、签名整数、≥1，pageSize≤100；任一违反 → ResourceException「获取批次列表出错.」→ **真实 422**（逐字段 errors 收集后仅抛统一文案）。"
							+ "**thing_id 三态**：query 键缺省 → 过滤 thing_id IS NULL；键存在但空白/非数字 → =0；数字 → =值。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 list/total_count（int）；行恒 10 键（trace_info DB null → []）；company_id 过滤；created DESC。"
							+ "副作用：无（只读）。"
							+ "@Activated(onecode.batchs.lists) 失败 → ActivatedInterceptor 抛 ResourceException，方法级 PLAIN → **真实 422 {code:422,msg}**（嵌入 500/业务码不透出）。",
			operationId = "onecode.batchs.lists")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list/total_count（行恒 10 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 权限信息有误 /"
								+ " 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）、422（operator_type 不能为空）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OneCodeBatchsListSuccessEnvelopeDoc.class,
													OneCodeForbiddenDingoEnvelopeDoc.class,
													OneCodeBizFailDingoEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（行恒 10 键节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"batch_id\":1,\"company_id\":1,\"thing_id\":1,"
															+ "\"batch_number\":\"B20231101001\",\"batch_name\":\"示例批次\",\"batch_quantity\":100,"
															+ "\"show_trace\":true,\"trace_info\":[],\"created\":1700000000,\"updated\":1700000000}],\"total_count\":1}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-route",
											summary = "路由权限不足（嵌入 403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-operatortype",
											summary = "operator_type 空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"operator_type 不能为空\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "gate/方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（gate）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422 标准 ApiResult（方法级 resource=PLAIN，NON_NULL，data 省略）：① 分页校验失败 →「获取批次列表出错.」"
								+ "（page/pageSize 缺失/非整数/<1，pageSize>100）；② @Activated 失败 → 中间件文案（您没有操作权限【onecode.batchs.lists】/ 未激活 /"
								+ " 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 / 帐号没有绑定角色，请联系管理员添加；嵌入 500/业务码不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OneCodeBatchsListValidationPlainEnvelopeDoc.class,
													OneCodeBatchsListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-pagination",
											summary = "分页校验失败（真实 422）",
											value = "{\"code\":422,\"msg\":\"获取批次列表出错.\"}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（真实 422，PLAIN 分支）",
											value = "{\"code\":422,\"msg\":\"您没有操作权限【onecode.batchs.lists】\"}"),
									@ExampleObject(
											name = "fail-activated-inactive",
											summary = "@Activated 未激活（真实 422）",
											value = "{\"code\":422,\"msg\":\"未激活\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = true,
			description = "页码（**必填**；签名整数且 ≥1，超 int 上限截断为 int 上限；缺失/空白/非整数/<1 → 真实 422「获取批次列表出错.」）",
			schema = @Schema(type = "integer", minimum = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
			description = "每页条数（**必填**；签名整数 1～100；缺失/空白/非整数/<1/>100 → 真实 422「获取批次列表出错.」）",
			schema = @Schema(type = "integer", minimum = "1", maximum = "100"), example = "10")
	@Parameter(in = ParameterIn.QUERY, name = "thing_id", required = false,
			description = "物品 ID 筛选（可选；**三态**：query 键缺省 → 过滤 thing_id IS NULL；键存在但空白/非数字 → =0；数字 → =值）",
			schema = @Schema(type = "string"), example = "1")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.PLAIN,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422
	)
	@Activated(routeAlias = "onecode.batchs.lists")
	@GetMapping(value = "/onecode/batchs", name = "获取物品批次列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getBatchsList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false) String pageParam,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false) String pageSizeParam,
			@Parameter(hidden = true) @RequestParam(name = "thing_id", required = false) String thingIdParam) {
		Map<String, Object> merged = RequestParamToMapResolver.toMergedMap(request);

		oneCodeShopOperatorContextGate.assertBatchsList(request, merged);

		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}

		assertBatchsListPagination(pageParam, pageSizeParam);

		long companyId = toLong(ud.get("company_id"));
		long pageVal = Long.parseLong(pageParam.trim());
		int page = pageVal > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) pageVal;
		int pageSize = Integer.parseInt(pageSizeParam.trim());

		Long thingId = resolveThingIdForBatchsListFilter(request, thingIdParam);
		Map<String, Object> data = batchsListService.list(companyId, thingId, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static void assertBatchsListPagination(String pageParam, String pageSizeParam) {
		Map<String, List<String>> errors = new LinkedHashMap<>();
		appendBatchsListPageErrors("page", pageParam, errors);
		appendBatchsListPageSizeErrors("pageSize", pageSizeParam, errors);
		if (!errors.isEmpty()) {
			throw new ResourceException(BATCHS_LIST_VALIDATION_MESSAGE);
		}
	}

	private static void appendBatchsListPageErrors(String field, String param, Map<String, List<String>> errors) {
		if (param == null || param.trim().isEmpty()) {
			errors.computeIfAbsent(field, k -> new ArrayList<>()).add(field + "不能为空。");
			return;
		}
		String p = param.trim();
		if (!SIGNED_INTEGER_STRING.matcher(p).matches()) {
			errors.computeIfAbsent(field, k -> new ArrayList<>()).add(field + "必须是整数。");
			return;
		}
		long v = Long.parseLong(p);
		if (v < 1) {
			errors.computeIfAbsent(field, k -> new ArrayList<>()).add(field + "必须大于或等于1。");
		}
	}

	private static void appendBatchsListPageSizeErrors(String field, String param, Map<String, List<String>> errors) {
		if (param == null || param.trim().isEmpty()) {
			errors.computeIfAbsent(field, k -> new ArrayList<>()).add(field + "不能为空。");
			return;
		}
		String p = param.trim();
		if (!SIGNED_INTEGER_STRING.matcher(p).matches()) {
			errors.computeIfAbsent(field, k -> new ArrayList<>()).add(field + "必须是整数。");
			return;
		}
		long v = Long.parseLong(p);
		if (v < 1) {
			errors.computeIfAbsent(field, k -> new ArrayList<>()).add(field + "必须大于或等于1。");
		}
		if (v > 100) {
			errors.computeIfAbsent(field, k -> new ArrayList<>()).add(field + "不能大于100。");
		}
	}

	private static Long resolveThingIdForBatchsListFilter(HttpServletRequest request, String thingIdParam) {
		if (!request.getParameterMap().containsKey("thing_id")) {
			return null;
		}
		if (thingIdParam == null || thingIdParam.trim().isEmpty()) {
			return 0L;
		}
		String t = thingIdParam.trim();
		if (!SIGNED_INTEGER_STRING.matcher(t).matches()) {
			return 0L;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	@Operation(
			summary = "获取物品批次详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（gate/方法内属性缺失 → UnauthorizedException「未登录」，unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）。"
							+ "**gate（assertBatchsDetail）**：company_id≤0 → Forbidden「未激活」、公司查无/禁用（source≠salesperson）→「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "operator_type 空白 → BadRequest「operator_type 不能为空」→ **HTTP 200 嵌入 422**；distributor 类型无店铺 →「权限信息有误」、JWT 选中店铺越权 →「您没有权限管理此店铺」；"
							+ "路由权限（onecode.batchs.detail）：salesperson_workwechat 豁免、check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免，"
							+ "失败 →「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "入参仅 path batch_id：null/空白/非签名整数/<1 → ResourceException「获取物品详情出错.」→ **HTTP 200 嵌入 422**（方法级 resource=DINGO；逐字段 errors 收集后仅抛统一文案）。"
							+ "服务（BatchsDetailService）：selectById 查无 → 422「数据不存在」；company_id 不符 → 422「获取物品批次信息有误，请确认物品批次ID.」（显式嵌入 422）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为批次行（恒 10 键，复用列表行结构；trace_info DB null → []）。"
							+ "副作用：无（只读；**无操作日志**）。"
							+ "@Activated(onecode.batchs.detail) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "onecode.batchs.detail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为批次行（恒 10 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 权限信息有误 /"
								+ " 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）、"
								+ "422（获取物品详情出错. / 数据不存在 / 获取物品批次信息有误，请确认物品批次ID. / operator_type 不能为空）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OneCodeBatchsDetailSuccessEnvelopeDoc.class,
													OneCodeBizFailDingoEnvelopeDoc.class,
													OneCodeForbiddenDingoEnvelopeDoc.class,
													OneCodeBatchsDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情成功（data 恒 10 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"batch_id\":1,\"company_id\":1,\"thing_id\":1,"
															+ "\"batch_number\":\"B20231101001\",\"batch_name\":\"示例批次\",\"batch_quantity\":100,"
															+ "\"show_trace\":true,\"trace_info\":[],\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-path",
											summary = "batch_id 缺失/非整数/<1（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取物品详情出错.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "批次查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"数据不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company 不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取物品批次信息有误，请确认物品批次ID.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【onecode.batchs.detail】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "gate/方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（gate）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 非数字（NumberFormatException）、"
								+ "DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "batch_id", required = true,
			description = "批次 ID（trim 后签名整数且 ≥1，否则嵌入 422「获取物品详情出错.」；查无 → 422「数据不存在」；company 不符 → 422「获取物品批次信息有误，请确认物品批次ID.」）",
			schema = @Schema(type = "string"), example = "1")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422
	)
	@Activated(routeAlias = "onecode.batchs.detail")
	@GetMapping(value = "/onecode/batchs/{batch_id}", name = "获取物品批次详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getBatchsDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("batch_id") String batchId) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.put("batch_id", batchId);

		oneCodeShopOperatorContextGate.assertBatchsDetail(request, merged);

		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}

		long companyId = toLong(ud.get("company_id"));
		assertBatchsDetailPathBatchId(batchId);
		long id = Long.parseLong(batchId.trim());
		Map<String, Object> data = batchsDetailService.getDetail(companyId, id);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static void assertBatchsDetailPathBatchId(String batchId) {
		Map<String, List<String>> errors = new LinkedHashMap<>();
		appendBatchsPathBatchIdErrors("batch_id", batchId, errors);
		if (!errors.isEmpty()) {
			throw new ResourceException(BATCHS_DETAIL_VALIDATION_MESSAGE);
		}
	}

	private static void assertDeleteBatchsPathBatchId(String batchId) {
		Map<String, List<String>> errors = new LinkedHashMap<>();
		appendBatchsPathBatchIdErrors("batch_id", batchId, errors);
		if (!errors.isEmpty()) {
			throw new ResourceException(BATCHS_DELETE_VALIDATION_MESSAGE);
		}
	}

	private static void appendBatchsPathBatchIdErrors(
			String field, String param, Map<String, List<String>> errors) {
		if (param == null || param.trim().isEmpty()) {
			errors.computeIfAbsent(field, k -> new ArrayList<>()).add(field + "不能为空。");
			return;
		}
		String p = param.trim();
		if (!SIGNED_INTEGER_STRING.matcher(p).matches()) {
			errors.computeIfAbsent(field, k -> new ArrayList<>()).add(field + "必须是整数。");
			return;
		}
		long v = Long.parseLong(p);
		if (v < 1) {
			errors.computeIfAbsent(field, k -> new ArrayList<>()).add(field + "必须大于或等于1。");
		}
	}

	/**
	 * Query params for wxaOneCodeStream: require present non-blank integer string only.
	 * 校验层不拒绝 {@code batch_id}/{@code num} 为 {@code 0} 的情况（查询 + {@code min:1} 历史行为）;
	 * those values must reach {@link OneCodeBatchsWxaQrcodeService} for parity.
	 */
	private static void appendWxaOneCodeStreamQueryIntErrors(
			String field, String param, Map<String, List<String>> errors) {
		if (param == null || param.trim().isEmpty()) {
			errors.computeIfAbsent(field, k -> new ArrayList<>()).add(field + "不能为空。");
			return;
		}
		String p = param.trim();
		if (!SIGNED_INTEGER_STRING.matcher(p).matches()) {
			errors.computeIfAbsent(field, k -> new ArrayList<>()).add(field + "必须是整数。");
			return;
		}
	}

	@Operation(
			summary = "删除物品批次",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（gate/方法内属性缺失 → UnauthorizedException「未登录」，unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）。"
							+ "**gate（assertDeleteBatchs）**：company_id≤0 → Forbidden「未激活」、公司查无/禁用（source≠salesperson）→「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "operator_type 空白 → BadRequest「operator_type 不能为空」→ **HTTP 200 嵌入 422**；distributor 类型无店铺 →「权限信息有误」、JWT 选中店铺越权 →「您没有权限管理此店铺」；"
							+ "路由权限（onecode.batchs.delete）：salesperson_workwechat 豁免、check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免，"
							+ "失败 →「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "入参仅 path batch_id：null/空白/非签名整数/<1 → ResourceException「删除物品批次出错.」→ **HTTP 200 嵌入 422**（方法级 resource=DINGO）。"
							+ "服务（@Transactional，BatchsDeleteService）：selectById 查无 → 422「数据不存在」；company 不符 → 422「删除物品批次信息有误.」；"
							+ "DELETE WHERE batch_id AND company_id 0 行 → 422「删除的数据不存在」（「物品批次id不能为空.」为控制器校验后的理论路径）。"
							+ "**成功为 HTTP 200 空 body**（ResponseEntity<Void>，ResponseEntity.ok().build()，无 ApiResult 包装）。"
							+ "副作用：DELETE onecode_batchs（公司范围）+ 操作日志 addLogs（log_type=operator；异常吞掉）。"
							+ "@Activated(onecode.batchs.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "onecode.batchs.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**成功：空 body**（ResponseEntity<Void>，无 ApiResult 包装，无 content schema）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 权限信息有误 /"
								+ " 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）、"
								+ "422（删除物品批次出错. / 数据不存在 / 删除物品批次信息有误. / 删除的数据不存在 / 物品批次id不能为空.〔理论路径〕 / operator_type 不能为空）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OneCodeBizFailDingoEnvelopeDoc.class,
													OneCodeForbiddenDingoEnvelopeDoc.class,
													OneCodeBatchsDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-path",
											summary = "batch_id 缺失/非整数/<1（嵌入 422）",
											value = "{\"data\":{\"message\":\"删除物品批次出错.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "批次查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"数据不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company 不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"删除物品批次信息有误.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【onecode.batchs.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "gate/方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（gate）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id/operator_id/merchant_id 非数字"
								+ "（NumberFormatException）、DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "batch_id", required = true,
			description = "批次 ID（trim 后签名整数且 ≥1，否则嵌入 422「删除物品批次出错.」；查无 → 422「数据不存在」；company 不符 → 422「删除物品批次信息有误.」）",
			schema = @Schema(type = "string"), example = "1")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422
	)
	@Activated(routeAlias = "onecode.batchs.delete")
	@DeleteMapping(value = "/onecode/batchs/{batch_id}", name = "删除物品批次")
	public ResponseEntity<Void> deleteBatchs(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("batch_id") String batchId) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.put("batch_id", batchId);
		oneCodeShopOperatorContextGate.assertDeleteBatchs(request, merged);

		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}

		long companyId = toLong(ud.get("company_id"));
		assertDeleteBatchsPathBatchId(batchId);
		batchsDeleteService.deleteBatchs(companyId, Long.parseLong(batchId.trim()));

		Map<String, Object> logParams = new LinkedHashMap<>();
		logParams.put("batch_id", batchId);
		logParams.put("company_id", companyId);
		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/onecode/batchs/" + batchId);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(logParams));
		} catch (Exception e) {
			logCtx.put("params", logParams.toString());
		}
		logCtx.put("operator_name", "删除物品批次");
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

		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "更新物品批次",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（gate/方法内属性缺失 → UnauthorizedException「未登录」，unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）。"
							+ "**gate（assertUpdateBatchs）**：company_id≤0 → Forbidden「未激活」、公司查无/禁用（source≠salesperson）→「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "operator_type 空白 → BadRequest「operator_type 不能为空」→ **HTTP 200 嵌入 422**；distributor 类型无店铺 →「权限信息有误」、JWT 选中店铺越权 →「您没有权限管理此店铺」；"
							+ "staff 带店铺列表时校验 **merged distributor_id**（query/body）范围，越权 →「您没有权限管理此店铺」（HTTP 200 Dingo 403）；"
							+ "路由权限（onecode.batchs.update）：salesperson_workwechat 豁免、check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免，"
							+ "失败 →「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "path batch_id：null/空白/非数字/<1 → BadRequest「请确认您所编辑的物品批次是否存在」→ **HTTP 200 嵌入 422**。"
							+ "**@FlexibleBody(required=false) Map 双通道**：application/json 时 query 参数 + body 合并（**body 覆盖 query**）；非 JSON 时仅 body（form 经解析器）。"
							+ "校验（均嵌入 422）：thing_id 必填正整数「物品id必填」；batch_number/batch_name 必填非空「请填写批次编号/名称」；batch_quantity 必填正整数「请填写批次件数」；"
							+ "show_trace **键必填**（缺失/null/空白串 →「是否显示流通信息」），仅有效真值 SET true，**false/\"0\"/0 不更新该列（保留原值）**；"
							+ "trace_info 键存在且有效值才写库（否则保留原值）；distributor_id 仅 gate 读取不落库。"
							+ "服务（@Transactional）：selectById 查无 → 422「数据不存在」；company 不符 → 422「请确认您的物品批次信息后再提交.」；"
							+ "UPDATE WHERE batch_id AND company_id，0 行/重载查无 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为更新后重载的批次行（恒 10 键，复用列表行结构）。"
							+ "副作用：UPDATE + 操作日志 addLogs（异常吞掉）。"
							+ "@Activated(onecode.batchs.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014；类级 DINGO，无方法级覆盖）。",
			operationId = "onecode.batchs.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新物品批次请求体（thing_id/batch_number/batch_name/batch_quantity/show_trace 必填，trace_info/distributor_id 可选；application/json 时同名 query 参数等价，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OneCodeBatchsUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"thing_id\":1,\"batch_number\":\"B20231101001\",\"batch_name\":\"示例批次\","
																			+ "\"batch_quantity\":100,\"show_trace\":true,\"trace_info\":[]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为更新后重载的批次行（恒 10 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 权限信息有误 /"
								+ " 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）、"
								+ "422（请确认您所编辑的物品批次是否存在 / 物品id必填 / 请填写批次编号 / 请填写批次名称 / 请填写批次件数 / 是否显示流通信息 /"
								+ " operator_type 不能为空 / 数据不存在 / 请确认您的物品批次信息后再提交. / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OneCodeBatchsUpdateSuccessEnvelopeDoc.class,
													OneCodeBizFailDingoEnvelopeDoc.class,
													OneCodeForbiddenDingoEnvelopeDoc.class,
													OneCodeBatchsUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 恒 10 键，重载库内实际值）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"batch_id\":1,\"company_id\":1,\"thing_id\":1,"
															+ "\"batch_number\":\"B20231101001\",\"batch_name\":\"示例批次\",\"batch_quantity\":100,"
															+ "\"show_trace\":true,\"trace_info\":[],\"created\":1700000000,\"updated\":1700000001}}"),
									@ExampleObject(
											name = "fail-path",
											summary = "batch_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"请确认您所编辑的物品批次是否存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company 不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"请确认您的物品批次信息后再提交.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "批次查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"数据不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【onecode.batchs.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "gate/方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（gate）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id/operator_id/merchant_id 非数字"
								+ "（NumberFormatException）、DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "batch_id", required = true,
			description = "批次 ID（正整数或数字字符串；null/空白/非数字/<1 → 嵌入 422「请确认您所编辑的物品批次是否存在」；查无 → 422「数据不存在」；company 不符 → 422「请确认您的物品批次信息后再提交.」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "onecode.batchs.update")
	@PutMapping(value = "/onecode/batchs/{batch_id}", name = "更新物品批次")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateBatchs(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("batch_id") String batchId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		merged.put("batch_id", batchId);
		oneCodeShopOperatorContextGate.assertUpdateBatchs(request, merged);

		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}

		long companyId = toLong(ud.get("company_id"));
		long pathBatchIdLong =
				parseRequiredPositiveLong(batchId, "请确认您所编辑的物品批次是否存在");

		long thingId = parseRequiredPositiveLong(merged.get("thing_id"), "物品id必填");
		String batchNumber = requiredNonEmptyString(merged.get("batch_number"), "请填写批次编号");
		String batchName = requiredNonEmptyString(merged.get("batch_name"), "请填写批次名称");
		int batchQuantity = parseRequiredPositiveInt(merged.get("batch_quantity"), "请填写批次件数");
		validateShowTracePresent(merged);

		boolean persistShowTraceColumn = ValuePresence.hasEffectiveValue(merged.get("show_trace"));
		Object traceInfoRaw = merged.get("trace_info");
		boolean traceInfoKeyPresent = merged.containsKey("trace_info");

		Map<String, Object> data =
				batchsUpdateService.updateBatchs(
						companyId,
						pathBatchIdLong,
						thingId,
						batchNumber,
						batchName,
						batchQuantity,
						persistShowTraceColumn,
						traceInfoRaw,
						traceInfoKeyPresent);

		Map<String, Object> logParams = new LinkedHashMap<>(merged);
		logParams.put("company_id", companyId);
		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/onecode/batchs/" + batchId);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(logParams));
		} catch (Exception e) {
			logCtx.put("params", logParams.toString());
		}
		logCtx.put("operator_name", "更新物品批次");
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

		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取物品批次小程序码",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（gate/方法内属性缺失 → UnauthorizedException「未登录」，unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）。"
							+ "**gate（assertWxaOneCodeStream）**：company_id≤0 → Forbidden「未激活」、公司查无/禁用（source≠salesperson）→「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "operator_type 空白 → BadRequest「operator_type 不能为空」→ **HTTP 200 嵌入 422**；distributor 类型无店铺 →「权限信息有误」、JWT 选中店铺越权 →「您没有权限管理此店铺」；"
							+ "路由权限（onecode.batchs.wxacode）：salesperson_workwechat 豁免、check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免，"
							+ "失败 →「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "query 2 键 batch_id/num：**必填存在且为签名整数串**（null/空白 →「<字段>不能为空。」、非整数 →「<字段>必须是整数。」→ 统一抛「获取小程序码参数出错，请检查.」嵌入 422）；"
							+ "**0 合法**（校验层不拒绝 0，历史 parity 行为）；Long.parseLong→toString 归一化后拼 scene=\"id=<batch_id>&num=<num>\"。"
							+ "服务：公司 yykweishop 模板 appid 查无 → 422「没有开通此小程序，不能下载.」；微信 createWxaCodeUnlimitBytes（page=pages/onecode，width 430，auto_color，release）："
							+ "WxError 41030 / JSON errcode 41030 → 422「小程序页面尚未发布或未通过审核」；响应空 → 422「获取小程序码失败：响应为空」；"
							+ "JSON 错误载荷 → 422（errmsg 动态或「获取小程序码失败」）；其他 WxError → 422（微信文案动态）。"
							+ "**成功为 HTTP 200 image/jpeg 二进制流**（ResponseEntity<byte[]>，无 ApiResult 包装）。"
							+ "副作用：第三方微信生成调用（无本地写库；请求/响应日志）；**无操作日志**。"
							+ "@Activated(onecode.batchs.wxacode) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "onecode.batchs.wxacode")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**成功：image/jpeg 二进制流**（小程序码 JPEG，无 ApiResult 包装）。"
								+ "失败走 HTTP 200 application/json（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 权限信息有误 /"
								+ " 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）、"
								+ "422（获取小程序码参数出错，请检查. / 没有开通此小程序，不能下载. / 小程序页面尚未发布或未通过审核 /"
								+ " 获取小程序码失败：响应为空 / 获取小程序码失败 / 微信 errmsg〔动态〕 / operator_type 不能为空）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content = {
					@Content(
							mediaType = "image/jpeg",
							schema = @Schema(type = "string", format = "binary", description = "小程序码 JPEG 二进制")),
					@Content(
							mediaType = "application/json",
							schema =
									@Schema(
											oneOf = {
												OneCodeBizFailDingoEnvelopeDoc.class,
												OneCodeForbiddenDingoEnvelopeDoc.class,
												OneCodeBatchsWxaCodeActivatedFailEnvelopeDoc.class
											}),
							examples = {
								@ExampleObject(
										name = "fail-params",
										summary = "batch_id/num 缺失/非整数（嵌入 422）",
										value = "{\"data\":{\"message\":\"获取小程序码参数出错，请检查.\",\"status_code\":422}}"),
								@ExampleObject(
										name = "fail-appid",
										summary = "公司未开通 yykweishop 小程序（嵌入 422）",
										value = "{\"data\":{\"message\":\"没有开通此小程序，不能下载.\",\"status_code\":422}}"),
								@ExampleObject(
										name = "fail-page",
										summary = "微信 41030 页面未发布（嵌入 422）",
										value = "{\"data\":{\"message\":\"小程序页面尚未发布或未通过审核\",\"status_code\":422}}"),
								@ExampleObject(
										name = "fail-forbidden",
										summary = "未激活（嵌入 403）",
										value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
								@ExampleObject(
										name = "fail-activated",
										summary = "@Activated 菜单权限失败（status_code=500 + code）",
										value =
												"{\"data\":{\"message\":\"您没有操作权限【onecode.batchs.wxacode】\","
														+ "\"status_code\":500,\"code\":400500}}")
							})
				}),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "gate/方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（gate）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 非数字（NumberFormatException）、"
								+ "微信 SDK 运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OneCodeServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "batch_id", required = true,
			description = "批次 ID（**必填存在且为签名整数串**；**0 合法**〔parity〕；null/空白/非整数 → 嵌入 422「获取小程序码参数出错，请检查.」；归一化后拼 scene id=<值>）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "num", required = true,
			description = "码数量（**必填存在且为签名整数串**；**0 合法**〔parity〕；null/空白/非整数 → 嵌入 422「获取小程序码参数出错，请检查.」；归一化后拼 scene num=<值>）",
			schema = @Schema(type = "string"), example = "1")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422
	)
	@Activated(routeAlias = "onecode.batchs.wxacode")
	@GetMapping(value = "/onecode/wxaOneCodeStream", name = "获取物品批次小程序码")
	public ResponseEntity<byte[]> getWxaOneCodeStream(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "batch_id", required = false) String batchIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "num", required = false) String numRaw) {
		Map<String, Object> merged = RequestParamToMapResolver.toMergedMap(request);
		oneCodeShopOperatorContextGate.assertWxaOneCodeStream(request, merged);

		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}

		Map<String, List<String>> errors = new LinkedHashMap<>();
		appendWxaOneCodeStreamQueryIntErrors("batch_id", batchIdRaw, errors);
		appendWxaOneCodeStreamQueryIntErrors("num", numRaw, errors);
		if (!errors.isEmpty()) {
			throw new ResourceException(WXA_STREAM_VALIDATION_MESSAGE);
		}

		long companyId = toLong(ud.get("company_id"));
		String batchIdForScene = Long.toString(Long.parseLong(batchIdRaw.trim()));
		String numForScene = Long.toString(Long.parseLong(numRaw.trim()));
		byte[] body = oneCodeBatchsWxaQrcodeService.buildJpegBytes(companyId, batchIdForScene, numForScene);
		return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(body);
	}
}
