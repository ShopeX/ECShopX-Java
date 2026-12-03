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

package cn.shopex.ecshopx.merchant.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantAuthFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantAuthForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantBizFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantSettlementApplyDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantSettlementApplyDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.port.MerchantShopRoutePermissionPort;
import cn.shopex.ecshopx.merchant.port.ShopOperatorCompanyActivation;
import cn.shopex.ecshopx.merchant.port.ShopOperatorDatapassApplyPort;
import cn.shopex.ecshopx.merchant.port.ShopOperatorLogsWrite;
import cn.shopex.ecshopx.merchant.service.MerchantDataMasking;
import cn.shopex.ecshopx.merchant.service.MerchantSettlementApplyDetailQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantSettlementApplyListParamValidator;
import cn.shopex.ecshopx.merchant.service.MerchantSettlementApplyListQueryInput;
import cn.shopex.ecshopx.merchant.service.MerchantSettlementApplyListQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantSettlementApplyListRequestParamsResolver;
import cn.shopex.ecshopx.merchant.service.MerchantSettlementApplyAuditParamValidator;
import cn.shopex.ecshopx.merchant.service.MerchantSettlementApplyAuditService;
import cn.shopex.ecshopx.merchant.web.MerchantDatapassBlockSupport;
import com.fasterxml.jackson.core.type.TypeReference;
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
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO)
@Tag(name = "管理端-商户入驻申请", description = "商户入驻申请列表/详情/审核（merchant settlement apply admin）")
@RestController("merchantAdminV1MerchantSettlementApply")
@RequestMapping("/api/v1/merchant/settlement/apply")
public class MerchantSettlementApplyController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private static final List<String> AUDIT_PARAM_KEYS =
			List.of("id", "audit_status", "audit_memo", "audit_goods");

	private final ObjectMapper objectMapper;
	private final ShopOperatorCompanyActivation shopOperatorCompanyActivation;
	private final ShopOperatorLogsWrite shopOperatorLogsWrite;
	private final MerchantShopRoutePermissionPort merchantShopRoutePermissionPort;
	private final MerchantSettlementApplyListRequestParamsResolver merchantSettlementApplyListRequestParamsResolver;
	private final MerchantSettlementApplyListParamValidator merchantSettlementApplyListParamValidator;
	private final MerchantSettlementApplyListQueryService merchantSettlementApplyListQueryService;
	private final MerchantSettlementApplyAuditParamValidator merchantSettlementApplyAuditParamValidator;
	private final MerchantSettlementApplyAuditService merchantSettlementApplyAuditService;
	private final ShopOperatorDatapassApplyPort shopOperatorDatapassApplyPort;
	private final MerchantSettlementApplyDetailQueryService merchantSettlementApplyDetailQueryService;

	public MerchantSettlementApplyController(
			ObjectMapper objectMapper,
			ShopOperatorCompanyActivation shopOperatorCompanyActivation,
			ShopOperatorLogsWrite shopOperatorLogsWrite,
			MerchantShopRoutePermissionPort merchantShopRoutePermissionPort,
			MerchantSettlementApplyListRequestParamsResolver merchantSettlementApplyListRequestParamsResolver,
			MerchantSettlementApplyListParamValidator merchantSettlementApplyListParamValidator,
			MerchantSettlementApplyListQueryService merchantSettlementApplyListQueryService,
			MerchantSettlementApplyAuditParamValidator merchantSettlementApplyAuditParamValidator,
			MerchantSettlementApplyAuditService merchantSettlementApplyAuditService,
			ShopOperatorDatapassApplyPort shopOperatorDatapassApplyPort,
			MerchantSettlementApplyDetailQueryService merchantSettlementApplyDetailQueryService) {
		this.objectMapper = objectMapper;
		this.shopOperatorCompanyActivation = shopOperatorCompanyActivation;
		this.shopOperatorLogsWrite = shopOperatorLogsWrite;
		this.merchantShopRoutePermissionPort = merchantShopRoutePermissionPort;
		this.merchantSettlementApplyListRequestParamsResolver = merchantSettlementApplyListRequestParamsResolver;
		this.merchantSettlementApplyListParamValidator = merchantSettlementApplyListParamValidator;
		this.merchantSettlementApplyListQueryService = merchantSettlementApplyListQueryService;
		this.merchantSettlementApplyAuditParamValidator = merchantSettlementApplyAuditParamValidator;
		this.merchantSettlementApplyAuditService = merchantSettlementApplyAuditService;
		this.shopOperatorDatapassApplyPort = shopOperatorDatapassApplyPort;
		this.merchantSettlementApplyDetailQueryService = merchantSettlementApplyDetailQueryService;
	}

	@Activated(routeAlias = "merchant.settlement.apply.list")
	@GetMapping(value = "/list", name = "商户入驻申请列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getList(HttpServletRequest request) {
		Object rawJwt = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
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
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);
		merchantShopRoutePermissionPort.assertMerchantSettlementApplyListAllowed(user);

		Map<String, Object> params = merchantSettlementApplyListRequestParamsResolver.resolve(request);
		MerchantSettlementApplyListQueryInput input = merchantSettlementApplyListParamValidator.validateAndExtract(params);
		Map<String, Object> body = merchantSettlementApplyListQueryService.query(companyId, input);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "商户入驻申请详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "company_id 非数字 → NumberFormatException 未捕获 → 真实 500。"
							+ "path id：trim 后 parseLong 失败或 ≤0 → **嵌入 422「入驻申请查询失败」**（ResourceException，非真实 400）。"
							+ "**路由权限**（assertMerchantSettlementApplyDetailAllowed）：source=salesperson_workwechat 豁免；check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免；"
							+ "其余按角色菜单别名校验，失败 → ForbiddenException「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "Accept-Language 声明并传入服务但**未使用**（本端点无多语言覆盖）。"
							+ "**@DataPass 敏感数据审计**：admin/商户主号/自配送员工豁免；其余账号 datapass 校验未通过 → request 属性 x-datapass-block=1，"
							+ "通过 → INSERT operator_data_pass_log（副作用）。datapass_block 回显优先级：query x-datapass-block → request 属性 →"
							+ " header X-Datapass-Block → 缺省 0；非 0/非空触发 7 键脱敏（legal_cert_id/contact_mobile/bank_mobile/card_id_mask/"
							+ "legal_certid_front_url/legal_cert_id_back_url/bank_card_front_url；**mobile 键不脱敏**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为详情行 31 属性（27 基础 + 类目 3 键 + datapass_block）；"
							+ "mobile/contact_mobile 均为申请 mobile 列原值（不解密）；legal_cert_id/card_id_mask/bank_mobile 库内密文先解密；"
							+ "**selectById 无 company 范围过滤**（按申请 ID 全局查）。申请查无 → 嵌入 422「入驻申请查询失败」；"
							+ "存储类目 JSON 非法 → 嵌入 422（商户类目格式不正确/商户类目必填/商户类目级别不正确）。"
							+ "副作用：仅 datapass 审计日志（其余只读）。"
							+ "@Activated(merchant.settlement.apply.detail) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.settlement.apply.detail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为详情行（31 属性）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 您没有此操作的权限 /"
								+ " 帐号没有绑定角色，请联系管理员添加）、422（入驻申请查询失败 / 商户类目格式不正确 / 商户类目必填 / 商户类目级别不正确）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantSettlementApplyDetailSuccessEnvelopeDoc.class,
													MerchantBizFailEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantSettlementApplyDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情成功（键节选，datapass_block=0 未脱敏）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"mobile\":\"13800000000\","
															+ "\"contact_mobile\":\"13800000000\",\"contact_name\":\"张三\",\"is_agree_agreement\":true,"
															+ "\"settled_type\":\"enterprise\",\"merchant_name\":\"示例商户\",\"legal_cert_id\":\"310000199001010000\","
															+ "\"bank_acct_type\":\"1\",\"card_id_mask\":\"6222020000000000000\",\"bank_mobile\":\"13800000000\","
															+ "\"audit_status\":\"1\",\"audit_memo\":\"\",\"source\":\"h5\",\"audit_goods\":true,\"disabled\":false,"
															+ "\"created\":1700000000,\"updated\":1700000000,"
															+ "\"main_category_selection\":[{\"category_id\":100,\"level\":3,\"name\":\"示例类目\",\"parent_id\":0,\"path\":\"0,100\"}],"
															+ "\"main_category_names\":[\"示例类目\"],\"main_category_resolved_level3_ids\":[100],\"datapass_block\":0}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "path id 非法或申请查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"入驻申请查询失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-category",
											summary = "存储类目 JSON 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"商户类目格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-route",
											summary = "路由权限不足（嵌入 403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.settlement.apply.detail】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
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
								+ "业务层 ForbiddenException（未激活/路由权限）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "入驻申请 ID（trim 后 parseLong 且 >0，否则嵌入 422「入驻申请查询失败」；查无同文案；无 company 范围过滤）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "datapass 屏蔽标记回显（可选；原样字符串回显，优先级最高；非 0/非空触发 7 键脱敏）",
			schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.HEADER, name = "X-Datapass-Block", required = false,
			description = "datapass 屏蔽标记回退通道（可选；trim 字符串；query x-datapass-block 与 request 属性均无时生效）",
			schema = @Schema(type = "string"), example = "0")
	@DataPass
	@Activated(routeAlias = "merchant.settlement.apply.detail")
	@GetMapping(value = "/{id}", name = "商户入驻申请详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id,
			@Parameter(hidden = true) @RequestHeader(value = HttpHeaders.ACCEPT_LANGUAGE, required = false) String acceptLanguage) {
		Object rawJwt = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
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
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		String tid = id == null ? "" : id.trim();
		long applyId;
		try {
			applyId = Long.parseLong(tid);
		} catch (NumberFormatException ex) {
			throw new ResourceException("入驻申请查询失败");
		}
		if (applyId <= 0) {
			throw new ResourceException("入驻申请查询失败");
		}

		merchantShopRoutePermissionPort.assertMerchantSettlementApplyDetailAllowed(user);
		shopOperatorDatapassApplyPort.apply(request, user, "merchant.settlement.apply.detail");
		Map<String, Object> result =
				merchantSettlementApplyDetailQueryService.getDetail(applyId, acceptLanguage);
		Object datapassEcho = MerchantDatapassBlockSupport.resolveEchoValue(request);
		result.put("datapass_block", datapassEcho);
		if (MerchantDatapassBlockSupport.shouldMask(datapassEcho)) {
			MerchantDataMasking.applyDetail(result);
		}
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Activated(routeAlias = "merchant.settlement.apply.audit")
	@PostMapping(value = "/audit", name = "审核商户入驻申请")
	public ResponseEntity<ApiResult<Map<String, Object>>> auditData(
			HttpServletRequest request,
			@RequestHeader(value = HttpHeaders.ACCEPT_LANGUAGE, required = false) String acceptLanguage)
			throws IOException {
		Map<String, Object> merged = collectAuditParams(request);

		Object rawJwt = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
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
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, Object> params = merchantSettlementApplyAuditParamValidator.validate(merged);
		params.put("company_id", companyId);

		merchantSettlementApplyAuditService.settlementApplyAudit(params, acceptLanguage);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/merchant/settlement/apply/audit");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(params));
		} catch (Exception e) {
			logCtx.put("params", params.toString());
		}
		logCtx.put("operator_name", "审核商户入驻申请");
		logCtx.put("log_type", "operator");
		Object merchantId = ud.get("merchant_id");
		if (merchantId != null) {
			logCtx.put(
					"merchant_id",
					merchantId instanceof Number n ? n.longValue() : Long.parseLong(merchantId.toString()));
		}
		try {
			shopOperatorLogsWrite.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private Map<String, Object> collectAuditParams(HttpServletRequest request) throws IOException {
		Map<String, Object> merged = new LinkedHashMap<>();
		for (String key : AUDIT_PARAM_KEYS) {
			String[] vals = request.getParameterValues(key);
			if (vals == null || vals.length == 0) {
				vals = request.getParameterValues(key + "[]");
			}
			if (vals != null && vals.length > 0) {
				if (vals.length == 1) {
					merged.put(key, vals[0]);
				} else {
					merged.put(key, new ArrayList<>(Arrays.asList(vals)));
				}
			}
		}
		String ct = request.getContentType();
		if (ct != null) {
			String ctl = ct.toLowerCase(Locale.ROOT);
			if (ctl.contains("application/json")) {
				byte[] buf = StreamUtils.copyToByteArray(request.getInputStream());
				if (buf.length > 0) {
					Map<String, Object> jsonMap = objectMapper.readValue(buf, new TypeReference<Map<String, Object>>() {});
					for (String k : AUDIT_PARAM_KEYS) {
						if (jsonMap.containsKey(k)) {
							merged.put(k, jsonMap.get(k));
						}
					}
				}
			}
		}
		return merged;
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
