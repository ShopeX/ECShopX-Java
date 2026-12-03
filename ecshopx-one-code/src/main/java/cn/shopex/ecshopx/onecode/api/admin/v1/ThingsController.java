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
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeBizFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeThingsCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeThingsCreateBodyDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeThingsCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeThingsDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeThingsDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeThingsDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeThingsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeThingsListRowDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeThingsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeThingsListValidationPlainEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeThingsUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeThingsUpdateBodyDoc;
import cn.shopex.ecshopx.onecode.api.admin.v1.doc.OneCodeThingsUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.onecode.service.OneCodeShopOperatorContextGate;
import cn.shopex.ecshopx.onecode.service.ThingsAddService;
import cn.shopex.ecshopx.onecode.service.ThingsDeleteService;
import cn.shopex.ecshopx.onecode.service.ThingsDetailService;
import cn.shopex.ecshopx.onecode.service.ThingsListService;
import cn.shopex.ecshopx.onecode.service.ThingsUpdateService;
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
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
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
@Tag(name = "管理端-一物一码物品", description = "物品添加/列表/详情/更新/删除（onecode things admin）")
@RestController("onecodeThingsAdminV1")
@RequestMapping("/api/v1")
public class ThingsController {

	private static final String THINGS_LIST_VALIDATION_MESSAGE = "获取商品列表出错.";

	private static final String THINGS_DETAIL_VALIDATION_MESSAGE = "获取物品详情出错.";

	private static final String THINGS_DELETE_VALIDATION_MESSAGE = "删除物品出错.";

	private static final Pattern SIGNED_INTEGER_STRING = Pattern.compile("^-?\\d+$");

	private final ThingsAddService thingsAddService;
	private final ThingsDeleteService thingsDeleteService;
	private final ThingsUpdateService thingsUpdateService;
	private final ThingsListService thingsListService;
	private final ThingsDetailService thingsDetailService;
	private final OneCodeShopOperatorContextGate oneCodeShopOperatorContextGate;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public ThingsController(
			ThingsAddService thingsAddService,
			ThingsDeleteService thingsDeleteService,
			ThingsUpdateService thingsUpdateService,
			ThingsListService thingsListService,
			ThingsDetailService thingsDetailService,
			OneCodeShopOperatorContextGate oneCodeShopOperatorContextGate,
			OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.thingsAddService = thingsAddService;
		this.thingsDeleteService = thingsDeleteService;
		this.thingsUpdateService = thingsUpdateService;
		this.thingsListService = thingsListService;
		this.thingsDetailService = thingsDetailService;
		this.oneCodeShopOperatorContextGate = oneCodeShopOperatorContextGate;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "添加物品",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（gate/方法内属性缺失 → UnauthorizedException「未登录」，unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）。"
							+ "**gate（assertCreateThings）**：company_id≤0 → Forbidden「未激活」、公司查无/禁用（source≠salesperson）→「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "operator_type 空白 → BadRequest「operator_type 不能为空」→ **HTTP 200 嵌入 422**；distributor 类型无店铺 →「权限信息有误」、JWT 选中店铺越权 →「您没有权限管理此店铺」；"
							+ "staff 带店铺列表时校验 **merged distributor_id**（query/body）范围，越权 →「您没有权限管理此店铺」（HTTP 200 Dingo 403）；"
							+ "路由权限（onecode.things.create）：salesperson_workwechat 豁免、check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免，"
							+ "失败 →「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "**@FlexibleBody(required=false) Map 双通道**：application/json 时 query 参数 + body 合并（**body 覆盖 query**）；非 JSON 时仅 body（form 经解析器）。"
							+ "校验（均嵌入 422）：thing_name 必填非空「请填写物品名称」；pic 必填非空「请上传物品图片」；intro 必填非空「请填写图文详情」；"
							+ "**price 输入单位为元**（BigDecimal ≥0.01；null/空白/非数字/<0.01/×100 HALF_UP 转分 int 溢出 →「价格必填,且要大于0」）；distributor_id 仅 gate 读取不落库。"
							+ "服务（@Transactional）：INSERT onecode_things（**无重名检查**；batch_total_count/quantity 域缺省 0）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为新建物品行（恒 10 键，复用列表行结构；**price 输出单位为分**）。"
							+ "副作用：INSERT + 操作日志 addLogs（异常吞掉）。"
							+ "@Activated(onecode.things.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014；类级 DINGO，无方法级覆盖）。",
			operationId = "onecode.things.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "添加物品请求体（thing_name/pic/price/intro 必填，distributor_id 可选；price 单位元；application/json 时同名 query 参数等价，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OneCodeThingsCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"thing_name\":\"示例物品\",\"pic\":\"https://example.com/thing.jpg\","
																			+ "\"price\":99.00,\"intro\":\"<p>示例详情</p>\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为新建物品行（恒 10 键，price 单位分）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 权限信息有误 /"
								+ " 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）、"
								+ "422（请填写物品名称 / 请上传物品图片 / 价格必填,且要大于0 / 请填写图文详情 / operator_type 不能为空）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OneCodeThingsCreateSuccessEnvelopeDoc.class,
													OneCodeBizFailDingoEnvelopeDoc.class,
													OneCodeForbiddenDingoEnvelopeDoc.class,
													OneCodeThingsCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data 恒 10 键；price 单位分）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"thing_id\":1,\"thing_name\":\"示例物品\",\"company_id\":1,"
															+ "\"price\":9900,\"pic\":\"https://example.com/thing.jpg\",\"intro\":\"<p>示例详情</p>\","
															+ "\"batch_total_count\":0,\"batch_total_quantity\":0,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "thing_name 缺失/空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写物品名称\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-price",
											summary = "price 缺失/非数字/<0.01 元（嵌入 422）",
											value = "{\"data\":{\"message\":\"价格必填,且要大于0\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【onecode.things.create】\","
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
	@Activated(routeAlias = "onecode.things.create")
	@PostMapping(value = "/onecode/things", name = "添加物品")
	public ResponseEntity<ApiResult<Map<String, Object>>> createThings(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		oneCodeShopOperatorContextGate.assertCreateThings(request, merged);

		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}

		long companyId = toLong(ud.get("company_id"));

		String thingName = requiredNonEmptyString(merged.get("thing_name"), "请填写物品名称");
		String pic = requiredNonEmptyString(merged.get("pic"), "请上传物品图片");
		BigDecimal priceYuan = parseRequiredPriceYuan(merged.get("price"));
		int priceInCents;
		try {
			priceInCents =
					priceYuan.multiply(new BigDecimal("100")).setScale(0, RoundingMode.HALF_UP).intValueExact();
		} catch (ArithmeticException e) {
			throw new BadRequestException("价格必填,且要大于0");
		}
		String intro = requiredNonEmptyString(merged.get("intro"), "请填写图文详情");

		Map<String, Object> data = thingsAddService.addThings(companyId, thingName, pic, priceInCents, intro);

		Map<String, Object> logParams = new LinkedHashMap<>(merged);
		logParams.put("company_id", companyId);
		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/onecode/things");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(logParams));
		} catch (Exception e) {
			logCtx.put("params", logParams.toString());
		}
		logCtx.put("operator_name", "添加物品");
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

	private static BigDecimal parseRequiredPriceYuan(Object raw) {
		if (raw == null) {
			throw new BadRequestException("价格必填,且要大于0");
		}
		BigDecimal bd;
		try {
			if (raw instanceof Number n) {
				bd = new BigDecimal(n.toString());
			} else {
				String t = raw.toString().trim();
				if (!StringUtils.hasText(t)) {
					throw new BadRequestException("价格必填,且要大于0");
				}
				bd = new BigDecimal(t);
			}
		} catch (NumberFormatException e) {
			throw new BadRequestException("价格必填,且要大于0");
		}
		if (bd.compareTo(new BigDecimal("0.01")) < 0) {
			throw new BadRequestException("价格必填,且要大于0");
		}
		return bd;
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
			summary = "获取物品列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（gate/方法内属性缺失 → UnauthorizedException「未登录」，unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）。"
							+ "**方法级 @DingoResponse resource=PLAIN 覆盖类级 DINGO**：ResourceException → **真实 HTTP 422 标准 ApiResult**（嵌入码不透出）。"
							+ "**gate（assertThingsList）**：company_id≤0 → Forbidden「未激活」、公司查无/禁用（source≠salesperson）→「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "operator_type 空白 → BadRequest「operator_type 不能为空」→ **HTTP 200 嵌入 422**（badRequest=DINGO_422）；"
							+ "distributor 类型无店铺 →「权限信息有误」、JWT 选中店铺越权 →「您没有权限管理此店铺」（HTTP 200 Dingo 403）；"
							+ "路由权限（onecode.things.lists）：salesperson_workwechat 豁免、check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免，"
							+ "失败 →「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "**分页校验**：page/pageSize 必填、签名整数、≥1，pageSize≤**50**；任一违反 → ResourceException「获取商品列表出错.」→ **真实 422**（逐字段 errors 收集后仅抛统一文案）。"
							+ "**thing_name**：query 键存在且 trim 非空 → **精确匹配 eq**（非 LIKE）；键缺省/空白 → 不过滤。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 list/total_count（int）；行恒 10 键（**price 单位分**；batch_total_count/quantity null→0）；company_id 过滤；created DESC。"
							+ "副作用：无（只读）。"
							+ "@Activated(onecode.things.lists) 失败 → ActivatedInterceptor 抛 ResourceException，方法级 PLAIN → **真实 422 {code:422,msg}**（嵌入 500/业务码不透出）。",
			operationId = "onecode.things.lists")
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
													OneCodeThingsListSuccessEnvelopeDoc.class,
													OneCodeForbiddenDingoEnvelopeDoc.class,
													OneCodeBizFailDingoEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（行恒 10 键；price 单位分）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"thing_id\":1,\"thing_name\":\"示例物品\",\"company_id\":1,"
															+ "\"price\":9900,\"pic\":\"https://example.com/thing.jpg\",\"intro\":\"\","
															+ "\"batch_total_count\":1,\"batch_total_quantity\":100,\"created\":1700000000,\"updated\":1700000000}],\"total_count\":1}}"),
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
						"真实 HTTP 422 标准 ApiResult（方法级 resource=PLAIN，NON_NULL，data 省略）：① 分页校验失败 →「获取商品列表出错.」"
								+ "（page/pageSize 缺失/非整数/<1，pageSize>50）；② @Activated 失败 → 中间件文案（您没有操作权限【onecode.things.lists】/ 未激活 /"
								+ " 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 / 帐号没有绑定角色，请联系管理员添加；嵌入 500/业务码不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OneCodeThingsListValidationPlainEnvelopeDoc.class,
													OneCodeThingsListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-pagination",
											summary = "分页校验失败（真实 422）",
											value = "{\"code\":422,\"msg\":\"获取商品列表出错.\"}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（真实 422，PLAIN 分支）",
											value = "{\"code\":422,\"msg\":\"您没有操作权限【onecode.things.lists】\"}"),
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
			description = "页码（**必填**；签名整数且 ≥1，超 int 上限截断为 int 上限；缺失/空白/非整数/<1 → 真实 422「获取商品列表出错.」）",
			schema = @Schema(type = "integer", minimum = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
			description = "每页条数（**必填**；签名整数 1～50；缺失/空白/非整数/<1/>50 → 真实 422「获取商品列表出错.」）",
			schema = @Schema(type = "integer", minimum = "1", maximum = "50"), example = "10")
	@Parameter(in = ParameterIn.QUERY, name = "thing_name", required = false,
			description = "物品名称筛选（可选；键存在且 trim 非空 → **精确匹配 eq**〔非 LIKE〕；键缺省/空白 → 不过滤）",
			schema = @Schema(type = "string"), example = "示例物品")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.PLAIN,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422
	)
	@Activated(routeAlias = "onecode.things.lists")
	@GetMapping(value = "/onecode/things", name = "获取物品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getThingsList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false) String pageParam,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false) String pageSizeParam,
			@Parameter(hidden = true) @RequestParam(name = "thing_name", required = false) String thingNameParam) {
		Map<String, Object> merged = RequestParamToMapResolver.toMergedMap(request);

		oneCodeShopOperatorContextGate.assertThingsList(request, merged);

		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}

		assertThingsListPagination(pageParam, pageSizeParam);

		long companyId = toLong(ud.get("company_id"));
		long pageVal = Long.parseLong(pageParam.trim());
		int page = pageVal > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) pageVal;
		int pageSize = Integer.parseInt(pageSizeParam.trim());

		String nameFilter = resolveThingNameFilterFromMerged(merged);
		Map<String, Object> data = thingsListService.list(companyId, nameFilter, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static void assertThingsListPagination(String pageParam, String pageSizeParam) {
		Map<String, List<String>> errors = new LinkedHashMap<>();
		appendThingsListPageErrors("page", pageParam, errors);
		appendThingsListPageSizeErrors("pageSize", pageSizeParam, errors);
		if (!errors.isEmpty()) {
			throw new ResourceException(THINGS_LIST_VALIDATION_MESSAGE);
		}
	}

	private static void appendThingsListPageErrors(String field, String param, Map<String, List<String>> errors) {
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

	private static void appendThingsListPageSizeErrors(String field, String param, Map<String, List<String>> errors) {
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
		if (v > 50) {
			errors.computeIfAbsent(field, k -> new ArrayList<>()).add(field + "不能大于50。");
		}
	}

	private static String resolveThingNameFilterFromMerged(Map<String, Object> merged) {
		if (!merged.containsKey("thing_name")) {
			return null;
		}
		Object raw = merged.get("thing_name");
		String s = raw == null ? "" : raw.toString().trim();
		return StringUtils.hasText(s) ? s : null;
	}

	@Operation(
			summary = "获取物品详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（gate/方法内属性缺失 → UnauthorizedException「未登录」，unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）。"
							+ "**gate（assertThingsDetail）**：company_id≤0 → Forbidden「未激活」、公司查无/禁用（source≠salesperson）→「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "operator_type 空白 → BadRequest「operator_type 不能为空」→ **HTTP 200 嵌入 422**；distributor 类型无店铺 →「权限信息有误」、JWT 选中店铺越权 →「您没有权限管理此店铺」；"
							+ "路由权限（onecode.things.detail）：salesperson_workwechat 豁免、check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免，"
							+ "失败 →「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "入参仅 path thing_id：null/空白/非签名整数/<1 → ResourceException「获取物品详情出错.」→ **HTTP 200 嵌入 422**（方法级 resource=DINGO；逐字段 errors 收集后仅抛统一文案）。"
							+ "服务（ThingsDetailService）：selectById 查无 → 422「数据不存在」；company_id 不符 → 422「获取物品信息有误，请确认商品ID.」（显式嵌入 422）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为物品行（恒 10 键，复用列表行结构；**price 单位分**）。"
							+ "副作用：无（只读；**无操作日志**）。"
							+ "@Activated(onecode.things.detail) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "onecode.things.detail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为物品行（恒 10 键，price 单位分）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 权限信息有误 /"
								+ " 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）、"
								+ "422（获取物品详情出错. / 数据不存在 / 获取物品信息有误，请确认商品ID. / operator_type 不能为空）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OneCodeThingsDetailSuccessEnvelopeDoc.class,
													OneCodeBizFailDingoEnvelopeDoc.class,
													OneCodeForbiddenDingoEnvelopeDoc.class,
													OneCodeThingsDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情成功（data 恒 10 键；price 单位分）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"thing_id\":1,\"thing_name\":\"示例物品\",\"company_id\":1,"
															+ "\"price\":9900,\"pic\":\"https://example.com/thing.jpg\",\"intro\":\"<p>示例详情</p>\","
															+ "\"batch_total_count\":1,\"batch_total_quantity\":100,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-path",
											summary = "thing_id 缺失/非整数/<1（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取物品详情出错.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "物品查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"数据不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company 不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取物品信息有误，请确认商品ID.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【onecode.things.detail】\","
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
	@Parameter(in = ParameterIn.PATH, name = "thing_id", required = true,
			description = "物品 ID（trim 后签名整数且 ≥1，否则嵌入 422「获取物品详情出错.」；查无 → 422「数据不存在」；company 不符 → 422「获取物品信息有误，请确认商品ID.」）",
			schema = @Schema(type = "string"), example = "1")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422
	)
	@Activated(routeAlias = "onecode.things.detail")
	@GetMapping(value = "/onecode/things/{thing_id}", name = "获取物品详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getThingsDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("thing_id") String thingId) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.put("thing_id", thingId);

		oneCodeShopOperatorContextGate.assertThingsDetail(request, merged);

		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}

		long companyId = toLong(ud.get("company_id"));
		assertThingsDetailPathThingId(thingId);
		long id = Long.parseLong(thingId.trim());
		Map<String, Object> data = thingsDetailService.getDetail(companyId, id);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static void assertThingsDetailPathThingId(String thingId) {
		Map<String, List<String>> errors = new LinkedHashMap<>();
		appendThingsDetailThingIdErrors("thing_id", thingId, errors);
		if (!errors.isEmpty()) {
			throw new ResourceException(THINGS_DETAIL_VALIDATION_MESSAGE);
		}
	}

	private static void appendThingsDetailThingIdErrors(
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

	@Operation(
			summary = "删除物品",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（gate/方法内属性缺失 → UnauthorizedException「未登录」，unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）。"
							+ "**gate（assertDeleteThings）**：company_id≤0 → Forbidden「未激活」、公司查无/禁用（source≠salesperson）→「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "operator_type 空白 → BadRequest「operator_type 不能为空」→ **HTTP 200 嵌入 422**；distributor 类型无店铺 →「权限信息有误」、JWT 选中店铺越权 →「您没有权限管理此店铺」；"
							+ "路由权限（onecode.things.delete）：salesperson_workwechat 豁免、check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免，"
							+ "失败 →「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "入参仅 path thing_id：null/空白/非签名整数/<1 → ResourceException「删除物品出错.」→ **HTTP 200 嵌入 422**（方法级 resource=DINGO）。"
							+ "服务（@Transactional，ThingsDeleteService）：selectById 查无 → 422「数据不存在」；company 不符 → 422「删除物品信息有误.」；"
							+ "DELETE WHERE thing_id AND company_id 0 行 → 422「删除的数据不存在」（「物品id不能为空.」为控制器校验后的理论路径）。"
							+ "**不级联删除批次**（仅删 onecode_things 行）。"
							+ "**成功为 HTTP 200 空 body**（ResponseEntity<Void>，ResponseEntity.ok().build()，无 ApiResult 包装）。"
							+ "副作用：DELETE onecode_things（公司范围）+ 操作日志 addLogs（log_type=operator；异常吞掉）。"
							+ "@Activated(onecode.things.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "onecode.things.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**成功：空 body**（ResponseEntity<Void>，无 ApiResult 包装，无 content schema）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 权限信息有误 /"
								+ " 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）、"
								+ "422（删除物品出错. / 数据不存在 / 删除物品信息有误. / 删除的数据不存在 / 物品id不能为空.〔理论路径〕 / operator_type 不能为空）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OneCodeBizFailDingoEnvelopeDoc.class,
													OneCodeForbiddenDingoEnvelopeDoc.class,
													OneCodeThingsDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "fail-path",
											summary = "thing_id 缺失/非整数/<1（嵌入 422）",
											value = "{\"data\":{\"message\":\"删除物品出错.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "物品查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"数据不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company 不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"删除物品信息有误.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【onecode.things.delete】\","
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
	@Parameter(in = ParameterIn.PATH, name = "thing_id", required = true,
			description = "物品 ID（trim 后签名整数且 ≥1，否则嵌入 422「删除物品出错.」；查无 → 422「数据不存在」；company 不符 → 422「删除物品信息有误.」）",
			schema = @Schema(type = "string"), example = "1")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422
	)
	@Activated(routeAlias = "onecode.things.delete")
	@DeleteMapping(value = "/onecode/things/{thing_id}", name = "删除物品")
	public ResponseEntity<Void> deleteThings(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("thing_id") String thingId) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.put("thing_id", thingId);
		oneCodeShopOperatorContextGate.assertDeleteThings(request, merged);

		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}

		long companyId = toLong(ud.get("company_id"));
		assertDeleteThingsPathThingId(thingId);
		thingsDeleteService.deleteThings(companyId, Long.parseLong(thingId.trim()));

		Map<String, Object> logParams = new LinkedHashMap<>();
		logParams.put("thing_id", thingId);
		logParams.put("company_id", companyId);
		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/onecode/things/" + thingId);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(logParams));
		} catch (Exception e) {
			logCtx.put("params", logParams.toString());
		}
		logCtx.put("operator_name", "删除物品");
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

	private static void assertDeleteThingsPathThingId(String thingId) {
		Map<String, List<String>> errors = new LinkedHashMap<>();
		appendThingsDetailThingIdErrors("thing_id", thingId, errors);
		if (!errors.isEmpty()) {
			throw new ResourceException(THINGS_DELETE_VALIDATION_MESSAGE);
		}
	}

	@Operation(
			summary = "更新物品",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（gate/方法内属性缺失 → UnauthorizedException「未登录」，unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）。"
							+ "**gate（assertUpdateThings）**：company_id≤0 → Forbidden「未激活」、公司查无/禁用（source≠salesperson）→「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "operator_type 空白 → BadRequest「operator_type 不能为空」→ **HTTP 200 嵌入 422**；distributor 类型无店铺 →「权限信息有误」、JWT 选中店铺越权 →「您没有权限管理此店铺」；"
							+ "staff 带店铺列表时校验 **merged distributor_id**（query/body）范围，越权 →「您没有权限管理此店铺」（HTTP 200 Dingo 403）；"
							+ "路由权限（onecode.things.update）：salesperson_workwechat 豁免、check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免，"
							+ "失败 →「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "path thing_id：null/空白/非数字/<1 → BadRequest「请确认您所编辑的物品是否存在」→ **HTTP 200 嵌入 422**。"
							+ "**@FlexibleBody(required=false) Map 双通道**：application/json 时 query 参数 + body 合并（**body 覆盖 query**）；非 JSON 时仅 body（form 经解析器）。"
							+ "校验（均嵌入 422）：thing_name 必填非空「物品名称必填」；pic 必填非空「请上传物品图片」；"
							+ "**price 输入单位为元**（BigDecimal ≥0.01；null/空白/非数字/<0.01/×100 HALF_UP 转分 int 溢出 →「价格必填,且要大于0」）；"
							+ "**intro 键必填**（服务层缺失 →「缺少必填字段: intro」；键存在但 null/空白 → 不更新该列〔保留原值〕；非空白 → 更新）；distributor_id 仅 gate 读取不落库。"
							+ "服务（TransactionTemplate）：selectById 查无 → 422「数据不存在」；company 不符 → 422「请确认您的物品信息后再提交.」；"
							+ "UPDATE thing_name/pic/price/updated（+intro 仅非空白）WHERE thing_id AND company_id，0 行/重载查无 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为更新后重载的物品行（恒 10 键，复用列表行结构；**price 输出单位为分**）。"
							+ "副作用：UPDATE + 操作日志 addLogs（异常吞掉）。"
							+ "@Activated(onecode.things.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014；类级 DINGO，无方法级覆盖）。",
			operationId = "onecode.things.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新物品请求体（thing_name/pic/price/intro 键必填，distributor_id 可选；price 单位元；intro null/空白保留原值；application/json 时同名 query 参数等价，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OneCodeThingsUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"thing_name\":\"示例物品\",\"pic\":\"https://example.com/thing.jpg\","
																			+ "\"price\":99.00,\"intro\":\"<p>示例详情</p>\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为更新后重载的物品行（恒 10 键，price 单位分）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 权限信息有误 /"
								+ " 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加）、"
								+ "422（请确认您所编辑的物品是否存在 / 物品名称必填 / 请上传物品图片 / 价格必填,且要大于0 / 缺少必填字段: intro /"
								+ " operator_type 不能为空 / 数据不存在 / 请确认您的物品信息后再提交. / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OneCodeThingsUpdateSuccessEnvelopeDoc.class,
													OneCodeBizFailDingoEnvelopeDoc.class,
													OneCodeForbiddenDingoEnvelopeDoc.class,
													OneCodeThingsUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 恒 10 键，重载库内实际值；price 单位分）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"thing_id\":1,\"thing_name\":\"示例物品\",\"company_id\":1,"
															+ "\"price\":9900,\"pic\":\"https://example.com/thing.jpg\",\"intro\":\"<p>示例详情</p>\","
															+ "\"batch_total_count\":1,\"batch_total_quantity\":100,\"created\":1700000000,\"updated\":1700000001}}"),
									@ExampleObject(
											name = "fail-path",
											summary = "thing_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"请确认您所编辑的物品是否存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-intro",
											summary = "intro 键缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少必填字段: intro\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company 不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"请确认您的物品信息后再提交.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【onecode.things.update】\","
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
	@Parameter(in = ParameterIn.PATH, name = "thing_id", required = true,
			description = "物品 ID（正整数或数字字符串；null/空白/非数字/<1 → 嵌入 422「请确认您所编辑的物品是否存在」；查无 → 422「数据不存在」；company 不符 → 422「请确认您的物品信息后再提交.」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "onecode.things.update")
	@PutMapping(value = "/onecode/things/{thing_id}", name = "更新物品")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateThings(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("thing_id") String thingId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		merged.put("thing_id", thingId);
		oneCodeShopOperatorContextGate.assertUpdateThings(request, merged);

		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}

		long companyId = toLong(ud.get("company_id"));

		long pathThingIdLong = parseRequiredPositiveLong(thingId, "请确认您所编辑的物品是否存在");

		String thingName = requiredNonEmptyString(merged.get("thing_name"), "物品名称必填");
		String pic = requiredNonEmptyString(merged.get("pic"), "请上传物品图片");
		BigDecimal priceYuan = parseRequiredPriceYuan(merged.get("price"));
		int priceInCents;
		try {
			priceInCents =
					priceYuan.multiply(new BigDecimal("100")).setScale(0, RoundingMode.HALF_UP).intValueExact();
		} catch (ArithmeticException e) {
			throw new BadRequestException("价格必填,且要大于0");
		}

		boolean introKeyPresent = merged.containsKey("intro");
		boolean introColumnUpdateRequested = false;
		String introValueIfUpdating = null;
		if (merged.containsKey("intro") && merged.get("intro") != null) {
			Object introRaw = merged.get("intro");
			String s = introRaw instanceof String str ? str : introRaw.toString();
			if (StringUtils.hasText(s)) {
				introColumnUpdateRequested = true;
				introValueIfUpdating = s;
			}
		}

		Map<String, Object> data =
				thingsUpdateService.updateThings(
						companyId,
						pathThingIdLong,
						thingName,
						pic,
						priceInCents,
						introKeyPresent,
						introColumnUpdateRequested,
						introValueIfUpdating);

		Map<String, Object> logParams = new LinkedHashMap<>(merged);
		logParams.put("company_id", companyId);
		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/onecode/things/" + thingId);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(logParams));
		} catch (Exception e) {
			logCtx.put("params", logParams.toString());
		}
		logCtx.put("operator_name", "更新物品");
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
}
