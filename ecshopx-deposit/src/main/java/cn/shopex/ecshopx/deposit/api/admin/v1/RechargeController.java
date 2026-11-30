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

package cn.shopex.ecshopx.deposit.api.admin.v1;

import cn.shopex.ecshopx.common.util.DataMasking;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.DateExpressionParser;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.service.OperatorLogsWriteService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.deposit.service.DepositAdminRechargeService;
import cn.shopex.ecshopx.deposit.service.DepositCountIndexReadService;
import cn.shopex.ecshopx.deposit.service.DepositShopRoutePermissionService;
import cn.shopex.ecshopx.deposit.service.DepositTradeListDatapassService;
import cn.shopex.ecshopx.deposit.service.DepositTradeListQuery;
import cn.shopex.ecshopx.deposit.service.DepositTradeListService;
import cn.shopex.ecshopx.deposit.service.RechargeAgreementReadService;
import cn.shopex.ecshopx.deposit.service.RechargeAgreementWriteService;
import cn.shopex.ecshopx.deposit.service.RechargeMultipleWriteService;
import cn.shopex.ecshopx.deposit.service.RechargeRuleCreateService;
import cn.shopex.ecshopx.deposit.service.RechargeRuleDeleteService;
import cn.shopex.ecshopx.deposit.service.RechargeRuleListService;
import cn.shopex.ecshopx.deposit.service.RechargeRuleUpdateService;
import cn.shopex.ecshopx.deposit.web.DepositAdminFlexibleInputMerge;
import cn.shopex.ecshopx.deposit.web.DepositDatapassBlockResolver;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositCountIndexActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositCountIndexSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeAgreementGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeAgreementGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeAgreementSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeAgreementSetBodyDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeAgreementSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeBodyDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeMultipleGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeMultipleGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeMultipleSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeMultipleSetBodyDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeMultipleSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeRuleCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeRuleCreateBodyDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeRuleCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeRuleDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeRuleDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeRuleListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeRuleListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeRuleUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeRuleUpdateBodyDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeRuleUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositTradeListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositTradeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.deposit.api.admin.v1.doc.DepositRechargeUnauthorizedPlainEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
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
import org.springframework.web.bind.annotation.RestController;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.ShopLog;

@AdminAuth
@ShopLog
@Tag(name = "管理端-储值充值", description = "储值统计、充值面额规则、储值协议、充值送积分、后台充值与交易流水（deposit recharge）")
@DingoResponse(
    resource = DingoResponse.ResourceStyle.DINGO,
    badRequest = DingoResponse.BadRequestStyle.DINGO_422
)
@RestController("depositRechargeAdminV1")
@RequestMapping("/api/v1")
public class RechargeController {


	private final CompanysActivationService companysActivationService;
	private final DepositShopRoutePermissionService depositShopRoutePermissionService;
	private final RechargeRuleCreateService rechargeRuleCreateService;
	private final RechargeRuleUpdateService rechargeRuleUpdateService;
	private final RechargeRuleDeleteService rechargeRuleDeleteService;
	private final RechargeAgreementReadService rechargeAgreementReadService;
	private final RechargeAgreementWriteService rechargeAgreementWriteService;
	private final DepositAdminRechargeService depositAdminRechargeService;
	private final RechargeMultipleWriteService rechargeMultipleWriteService;
	private final DepositCountIndexReadService depositCountIndexReadService;
	private final RechargeRuleListService rechargeRuleListService;
	private final DepositTradeListService depositTradeListService;
	private final DepositTradeListDatapassService depositTradeListDatapassService;
	private final OperatorLogsWriteService operatorLogsWriteService;
	private final ObjectMapper objectMapper;

	public RechargeController(
			CompanysActivationService companysActivationService,
			DepositShopRoutePermissionService depositShopRoutePermissionService,
			RechargeRuleCreateService rechargeRuleCreateService,
			RechargeRuleUpdateService rechargeRuleUpdateService,
			RechargeRuleDeleteService rechargeRuleDeleteService,
			RechargeAgreementReadService rechargeAgreementReadService,
			RechargeAgreementWriteService rechargeAgreementWriteService,
			DepositAdminRechargeService depositAdminRechargeService,
			RechargeMultipleWriteService rechargeMultipleWriteService,
			DepositCountIndexReadService depositCountIndexReadService,
			RechargeRuleListService rechargeRuleListService,
			DepositTradeListService depositTradeListService,
			DepositTradeListDatapassService depositTradeListDatapassService,
				OperatorLogsWriteService operatorLogsWriteService,
			ObjectMapper objectMapper) {
		this.companysActivationService = companysActivationService;
		this.depositShopRoutePermissionService = depositShopRoutePermissionService;
		this.rechargeRuleCreateService = rechargeRuleCreateService;
		this.rechargeRuleUpdateService = rechargeRuleUpdateService;
		this.rechargeRuleDeleteService = rechargeRuleDeleteService;
		this.rechargeAgreementReadService = rechargeAgreementReadService;
		this.rechargeAgreementWriteService = rechargeAgreementWriteService;
		this.depositAdminRechargeService = depositAdminRechargeService;
		this.rechargeMultipleWriteService = rechargeMultipleWriteService;
		this.depositCountIndexReadService = depositCountIndexReadService;
		this.rechargeRuleListService = rechargeRuleListService;
		this.depositTradeListService = depositTradeListService;
		this.depositTradeListDatapassService = depositTradeListDatapassService;
		this.operatorLogsWriteService = operatorLogsWriteService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "deposit.rule.create",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（deposit.rule.create）失败 → 403 嵌入。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body。"
							+ "fixed_money 必填（元 ≤2 位小数 → 分；非法/<1 分/>10000000 分 → 嵌入 400 请填写正确的充值金额）；"
							+ "rule_type 必填（gift/money/point；非法 → 嵌入 400 请选择正确的充值赠送类型）；"
							+ "rule_data 可选（money/point 非负整数，非法 → 嵌入 400 请输入正确的赠送金额/积分）。"
							+ "面额重复 → 嵌入 400 当前面额数已存在，不能重复添加；公司 ≥14 个 → 嵌入 400 最多添加14个面额。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：插入 RechargeRule（money 分字符串、rule_type、rule_data、create_time 当前秒）；操作日志写库失败吞掉，merchant_id 非数值 → 500。"
							+ "**业务失败均嵌入 400（HTTP 仍 200），无真实 400**。"
							+ "@Activated(deposit.rule.create) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "deposit.rule.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	DepositRechargeRuleCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create",
															summary = "创建面额规则（fixed_money/rule_type 必填）",
															value =
																	"{\"fixed_money\":100,\"rule_type\":\"money\",\"rule_data\":10}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200：data.status_code=400（请填写正确的充值金额 / 请选择正确的充值赠送类型 /"
								+ " 请输入正确的赠送金额 / 请输入正确的赠送积分 / 当前面额数已存在，不能重复添加 / 最多添加14个面额）/"
								+ " 403（未激活・公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositRechargeRuleCreateSuccessEnvelopeDoc.class,
													DepositRechargeRuleCreateActivatedFailEnvelopeDoc.class,
													DepositRechargeForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-money",
											summary = "金额非法（嵌入 400，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"请填写正确的充值金额\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "面额重复（嵌入 400）",
											value = "{\"data\":{\"message\":\"当前面额数已存在，不能重复添加\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【deposit.rule.create】\","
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
													DepositRechargeUnauthorizedPlainEnvelopeDoc.class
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
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "deposit.rule.create")
	@PostMapping(value = "/deposit/rechargerule", name = "deposit.rule.create")
	public ResponseEntity<ApiResult<Map<String, Object>>> createRechargeRule(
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

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		depositShopRoutePermissionService.assertRechargeRuleCreate(user);

		Map<String, Object> merged = DepositAdminFlexibleInputMerge.merge(request, body);
		rechargeRuleCreateService.create(companyId, merged);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/deposit/rechargerule");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "创建充值面额规则");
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

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "deposit.rule.list",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（deposit.rule.list）失败 → 403 嵌入。"
							+ "page/pageSize 隐式 query（parsePositiveIntQuery：缺省 1/20；非数值/≤0 → 缺省，不报错）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Long）+ list"
							+ "（RechargeRule 实体直接序列化，行恒 6 键驼峰 id/companyId/money/ruleType/ruleData/createTime，createTime 倒序）。"
							+ "只读，无副作用（ShopLogInterceptor 跳过 GET）。无 422/400 业务分支。"
							+ "@Activated(deposit.rule.list) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "deposit.rule.list",
			parameters = {
				@Parameter(
						in = ParameterIn.QUERY,
						name = "page",
						description = "页码（可选；缺省 1；非数值/≤0 → 缺省）",
						schema = @Schema(type = "string", example = "1")),
				@Parameter(
						in = ParameterIn.QUERY,
						name = "pageSize",
						description = "每页条数（可选；缺省 20；非数值/≤0 → 缺省）",
						schema = @Schema(type = "string", example = "20"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count（Long）+ list（行 6 键驼峰）。"
								+ "失败也走 HTTP 200：data.status_code=403（未激活・公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositRechargeRuleListSuccessEnvelopeDoc.class,
													DepositRechargeRuleListActivatedFailEnvelopeDoc.class,
													DepositRechargeForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表（行 6 键驼峰）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,"
															+ "\"companyId\":\"1\",\"money\":\"10000\",\"ruleType\":\"money\","
															+ "\"ruleData\":\"10\",\"createTime\":\"1700000000\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【deposit.rule.list】\","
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
													DepositRechargeUnauthorizedPlainEnvelopeDoc.class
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
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "deposit.rule.list")
	@GetMapping(value = "/deposit/rechargerules", name = "deposit.rule.list")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRechargeRuleList(
			@Parameter(hidden = true) HttpServletRequest request) {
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
		depositShopRoutePermissionService.assertRechargeRuleList(user);

		int pageSize = parsePositiveIntQuery(request, "pageSize", 20);
		int page = parsePositiveIntQuery(request, "page", 1);
		String companyIdStr = String.valueOf(companyId);
		Map<String, Object> payload =
				rechargeRuleListService.getRechargeRuleListPage(companyIdStr, pageSize, page);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "deposit.rule.delete",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（deposit.rule.delete）失败 → 403 嵌入。"
							+ "路径 id（String，原样参与 company_id+id 删除条件，无校验）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：按 company_id+id 物理删除（无行数校验，0 行亦成功）；操作日志写库失败吞掉，merchant_id 非数值 → 500。"
							+ "无 422/400 业务分支。@Activated(deposit.rule.delete) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "deposit.rule.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200：data.status_code=403（未激活・公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositRechargeRuleDeleteSuccessEnvelopeDoc.class,
													DepositRechargeRuleDeleteActivatedFailEnvelopeDoc.class,
													DepositRechargeForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【deposit.rule.delete】\","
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
													DepositRechargeUnauthorizedPlainEnvelopeDoc.class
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
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "deposit.rule.delete")
	@DeleteMapping(value = "/deposit/rechargerule/{id}", name = "deposit.rule.delete")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteRechargeRuleById(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "规则 id（String；原样参与 company_id+id 删除条件，无校验）",
					required = true,
					example = "1",
					schema = @Schema(type = "string"))
			@PathVariable("id") String id) {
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
		depositShopRoutePermissionService.assertRechargeRuleDelete(user);

		rechargeRuleDeleteService.deleteById(companyId, id);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/deposit/rechargerule/" + id);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(Map.of("id", id)));
		} catch (Exception e) {
			logCtx.put("params", String.valueOf(id));
		}
		logCtx.put("operator_name", "删除充值面额规则");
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

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "deposit.rule.edit",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（deposit.rule.edit）失败 → 403 嵌入。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body。"
							+ "id 必填（整数 1..Integer.MAX；非法 → 嵌入 400 请选择要编辑的规则）；fixed_money/rule_type/rule_data 同创建。"
							+ "规则不存在/更新 0 行 → 嵌入 422 修改的充值规则不存在；面额冲突（排除自身）→ 嵌入 422 当前面额数已存在，不能重复添加。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：按 id+company_id 更新 money/rule_type/rule_data；操作日志写库失败吞掉，merchant_id 非数值 → 500。"
							+ "**业务失败嵌入 400/422（HTTP 仍 200），无真实 400**。"
							+ "@Activated(deposit.rule.edit) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "deposit.rule.edit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	DepositRechargeRuleUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "edit",
															summary = "编辑面额规则（id/fixed_money/rule_type 必填）",
															value =
																	"{\"id\":1,\"fixed_money\":100,\"rule_type\":\"money\",\"rule_data\":10}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200：data.status_code=400（请选择要编辑的规则 / 请填写正确的充值金额 /"
								+ " 请选择正确的充值赠送类型 / 请输入正确的赠送金额/积分）/ 422（修改的充值规则不存在 /"
								+ " 当前面额数已存在，不能重复添加）/ 403（未激活・公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositRechargeRuleUpdateSuccessEnvelopeDoc.class,
													DepositRechargeRuleUpdateActivatedFailEnvelopeDoc.class,
													DepositRechargeForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "编辑成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "规则不存在（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"修改的充值规则不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"请选择要编辑的规则\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【deposit.rule.edit】\","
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
													DepositRechargeUnauthorizedPlainEnvelopeDoc.class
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
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "deposit.rule.edit")
	@PutMapping(value = "/deposit/rechargerule", name = "deposit.rule.edit")
	public ResponseEntity<ApiResult<Map<String, Object>>> editRechargeRuleById(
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

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		depositShopRoutePermissionService.assertRechargeRuleEdit(user);

		Map<String, Object> merged = DepositAdminFlexibleInputMerge.merge(request, body);
		rechargeRuleUpdateService.update(companyId, merged);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/deposit/rechargerule");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "编辑充值面额规则");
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

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "deposit.recharge.agreement.set",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（deposit.recharge.agreement.set）失败 → 403 嵌入。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body。"
							+ "仅读 content 键（可选；null → null，String 原样，其他 → String.valueOf）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：按 company_id upsert RechargeAgreement（content + create_time 当前秒）；"
							+ "操作日志写库失败吞掉，merchant_id 非数值 → 500。无 422/400 业务分支。"
							+ "@Activated(deposit.recharge.agreement.set) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "deposit.recharge.agreement.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	DepositRechargeAgreementSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set",
															summary = "设置储值协议（content 可选）",
															value = "{\"content\":\"储值协议条款...\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200：data.status_code=403（未激活・公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositRechargeAgreementSetSuccessEnvelopeDoc.class,
													DepositRechargeAgreementSetActivatedFailEnvelopeDoc.class,
													DepositRechargeForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【deposit.recharge.agreement.set】\","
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
													DepositRechargeUnauthorizedPlainEnvelopeDoc.class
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
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "deposit.recharge.agreement.set")
	@PostMapping(value = "/deposit/recharge/agreement", name = "deposit.recharge.agreement.set")
	public ResponseEntity<ApiResult<Map<String, Object>>> setRechargeAgreement(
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

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		depositShopRoutePermissionService.assertRechargeAgreementSet(user);

		Map<String, Object> merged = DepositAdminFlexibleInputMerge.merge(request, body);
		Object rawContent = merged.get("content");
		String content;
		if (rawContent == null) {
			content = null;
		} else if (rawContent instanceof String s) {
			content = s;
		} else {
			content = String.valueOf(rawContent);
		}
		rechargeAgreementWriteService.setAgreement(companyId, content);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/deposit/recharge/agreement");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "设置储值协议");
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

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "deposit.recharge.agreement.get",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（deposit.recharge.agreement.get）失败 → 403 嵌入。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态："
							+ "协议存在 → 对象 {company_id,content}（均 String）；不存在 → 空数组 []。无入参。"
							+ "只读，无副作用（ShopLogInterceptor 跳过 GET）。无 422/400 业务分支。"
							+ "@Activated(deposit.recharge.agreement.get) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "deposit.recharge.agreement.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为协议对象 {company_id,content} 或空数组 []。"
								+ "失败也走 HTTP 200：data.status_code=403（未激活・公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositRechargeAgreementGetSuccessEnvelopeDoc.class,
													DepositRechargeAgreementGetActivatedFailEnvelopeDoc.class,
													DepositRechargeForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "协议存在（data 对象 2 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":\"1\",\"content\":\"储值协议条款...\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "协议不存在（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【deposit.recharge.agreement.get】\","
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
													DepositRechargeUnauthorizedPlainEnvelopeDoc.class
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
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "deposit.recharge.agreement.get")
	@GetMapping(value = "/deposit/recharge/agreement", name = "deposit.recharge.agreement.get")
	public ResponseEntity<ApiResult<Object>> getRechargeAgreementByCompanyId(
			@Parameter(hidden = true) HttpServletRequest request) {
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
		depositShopRoutePermissionService.assertRechargeAgreementGet(user);

		Object payload = rechargeAgreementReadService.getAgreementPayload(companyId);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "deposit.recharge.multiple.set",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（deposit.recharge.multiple.set）失败 → 403 嵌入。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body。"
							+ "start_time/end_time 可选（日期表达式：数值/@epoch/关键字 now・today・tomorrow・yesterday/相对偏移 +1day/日期格式/ISO → epoch 秒；"
							+ "缺失/null/无法解析 → null）；is_open 可选（缺失/null → false，否则 !\"false\"）；multiple 可选（缺失/null/非数值 → 1）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：写 Redis RechargeMultiple:{companyId}（4 键 JSON）；序列化失败 → 422 数据序列化失败；"
							+ "操作日志写库失败吞掉，merchant_id 非数值 → 500。无真实 400 分支。"
							+ "@Activated(deposit.recharge.multiple.set) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "deposit.recharge.multiple.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	DepositRechargeMultipleSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set",
															summary = "设置充值送积分（4 键均可选）",
															value =
																	"{\"start_time\":\"today\",\"end_time\":\"+30day\","
																			+ "\"is_open\":true,\"multiple\":2}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200：data.status_code=422（数据序列化失败）/"
								+ " 403（未激活・公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositRechargeMultipleSetSuccessEnvelopeDoc.class,
													DepositRechargeMultipleSetActivatedFailEnvelopeDoc.class,
													DepositRechargeForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-serialize",
											summary = "序列化失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"数据序列化失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【deposit.recharge.multiple.set】\","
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
													DepositRechargeUnauthorizedPlainEnvelopeDoc.class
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
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
								+ "company_id/merchant_id 非数值（NumberFormatException）/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "deposit.recharge.multiple.set")
	@PostMapping(value = "/deposit/recharge/multiple", name = "deposit.recharge.multiple.set")
	public ResponseEntity<ApiResult<Map<String, Object>>> setRechargeMultiple(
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

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		depositShopRoutePermissionService.assertRechargeMultipleSet(user);

		Map<String, Object> merged = DepositAdminFlexibleInputMerge.merge(request, body);

		ZoneId zone = ZoneId.systemDefault();
		LinkedHashMap<String, Object> data = new LinkedHashMap<>();
		data.put("start_time", startOrEndTimeFromMerged(merged, "start_time", zone));
		data.put("end_time", startOrEndTimeFromMerged(merged, "end_time", zone));
		data.put("is_open", isOpenFromMerged(merged));
		data.put("multiple", parseIntFromInput(merged, "multiple", 1));

		try {
			rechargeMultipleWriteService.setRechargeMultiple(companyId, data);
		} catch (JsonProcessingException e) {
			throw new ResourceException("数据序列化失败");
		}

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/deposit/recharge/multiple");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "设置充值送积分");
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

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "deposit.recharge.multiple.get",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（deposit.recharge.multiple.get）失败 → 403 嵌入。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 4 键 start_time/end_time/is_open/multiple："
							+ "Redis 缺失/空 → 缺省 {0,0,false,1}；有效 JSON → 存储值（start_time/end_time epoch 秒或 null）；无效 JSON → data 整体 null。"
							+ "无入参。只读，无副作用（ShopLogInterceptor 跳过 GET）。无 422/400 业务分支。"
							+ "@Activated(deposit.recharge.multiple.get) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "deposit.recharge.multiple.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 4 键（无效 JSON 时整体 null）。"
								+ "失败也走 HTTP 200：data.status_code=403（未激活・公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositRechargeMultipleGetSuccessEnvelopeDoc.class,
													DepositRechargeMultipleGetActivatedFailEnvelopeDoc.class,
													DepositRechargeForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "缺省配置（Redis 缺失/空）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"start_time\":0,\"end_time\":0,"
															+ "\"is_open\":false,\"multiple\":1}}"),
									@ExampleObject(
											name = "success-null",
											summary = "Redis 值无效 JSON（data=null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":null}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【deposit.recharge.multiple.get】\","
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
													DepositRechargeUnauthorizedPlainEnvelopeDoc.class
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
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
								+ "company_id 非数值（NumberFormatException）/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "deposit.recharge.multiple.get")
	@GetMapping(value = "/deposit/recharge/multiple", name = "deposit.recharge.multiple.get")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRechargeMultipleByCompanyId(
			@Parameter(hidden = true) HttpServletRequest request) {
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
		depositShopRoutePermissionService.assertRechargeMultipleGet(user);

		Map<String, Object> payload = rechargeMultipleWriteService.getRechargeMultipleByCompanyId(companyId);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "deposit.trades",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（deposit.trades）失败 → 403 嵌入。"
							+ "**@DataPass 数据通行证**：DepositTradeListDatapassService.apply 设置拦截标记；拦截时 list 行 mobile 脱敏（DataMasking.maskMobile）。"
							+ "page/pageSize 隐式 query（缺省 1/20，非数值/≤0 → 缺省）；mobile 11 位 → 手机号 eq（加密），否则按 deposit_trade_id eq；"
							+ "user_id/shop_name eq 过滤；date_begin 设置但 date_end 空 → 直接空结果；trade_type 逗号分隔多值 in 过滤。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Long）+ list"
							+ "（行恒 25 键驼峰，timeStart 倒序，trade_status=SUCCESS）。只读，无副作用（ShopLogInterceptor 跳过 GET）。无 422/400 业务分支。"
							+ "@Activated(deposit.trades) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "deposit.trades",
			parameters = {
				@Parameter(in = ParameterIn.QUERY, name = "page",
						description = "页码（可选；缺省 1；非数值/≤0 → 缺省）",
						schema = @Schema(type = "string", example = "1")),
				@Parameter(in = ParameterIn.QUERY, name = "pageSize",
						description = "每页条数（可选；缺省 20；非数值/≤0 → 缺省）",
						schema = @Schema(type = "string", example = "20")),
				@Parameter(in = ParameterIn.QUERY, name = "mobile",
						description = "手机号/交易 id（11 位 → 手机号 eq 加密匹配；否则按 deposit_trade_id eq）",
						schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "user_id",
						description = "用户 id（可选；eq 过滤）", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "shop_name",
						description = "门店名（可选；eq 过滤）", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "date_begin",
						description = "开始日期（可选；设置但 date_end 空 → 空结果；timeStart ≥）",
						schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "date_end",
						description = "结束日期（可选；timeStart ≤）", schema = @Schema(type = "string")),
				@Parameter(in = ParameterIn.QUERY, name = "trade_type",
						description = "交易类型（可选；逗号分隔多值 in 过滤）", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count（Long）+ list（行 25 键驼峰，mobile datapass 拦截时脱敏）。"
								+ "失败也走 HTTP 200：data.status_code=403（未激活・公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositTradeListSuccessEnvelopeDoc.class,
													DepositTradeListActivatedFailEnvelopeDoc.class,
													DepositRechargeForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "交易流水（行 25 键驼峰）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"depositTradeId\":\"D123\",\"companyId\":\"1\",\"memberCardCode\":null,"
															+ "\"shopId\":null,\"shopName\":null,\"userId\":\"1\",\"mobile\":\"13800000000\","
															+ "\"openId\":null,\"money\":\"10000\",\"tradeType\":\"recharge_admin\","
															+ "\"authorizerAppid\":null,\"wxaAppid\":null,\"detail\":\"后台充值100.00元\","
															+ "\"timeStart\":\"1700000000\",\"timeExpire\":\"1700000000\",\"tradeStatus\":\"SUCCESS\","
															+ "\"transactionId\":null,\"bankType\":null,\"rechargeRuleId\":null,\"payType\":null,"
															+ "\"feeType\":null,\"curFeeType\":null,\"curFeeRate\":null,\"curFeeSymbol\":null,"
															+ "\"curPayFee\":null}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【deposit.trades】\","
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
													DepositRechargeUnauthorizedPlainEnvelopeDoc.class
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
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@DataPass
	@Activated(routeAlias = "deposit.trades")
	@GetMapping(value = "/deposit/trades", name = "deposit.trades")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDepositTradeList(
			@Parameter(hidden = true) HttpServletRequest request) {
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
		depositShopRoutePermissionService.assertDepositTrades(user);
		depositTradeListDatapassService.apply(request, user);

		int pageSize = parsePositiveIntQuery(request, "pageSize", 20);
		int page = parsePositiveIntQuery(request, "page", 1);

		DepositTradeListQuery query = new DepositTradeListQuery();
		query.setCompanyId(String.valueOf(companyId));

		String mobileParam = request.getParameter("mobile");
		if (mobileParam != null && !mobileParam.trim().isEmpty()) {
			String m = mobileParam.trim();
			if (m.length() == 11) {
				query.setMobileIs11DigitPhone(true);
				query.setMobileOrTradeIdRaw(m);
			} else {
				query.setMobileIs11DigitPhone(false);
				query.setMobileOrTradeIdRaw(m);
			}
		}

		String userIdParam = request.getParameter("user_id");
		if (userIdParam != null && !userIdParam.trim().isEmpty()) {
			query.setUserId(userIdParam.trim());
		}

		String shopNameParam = request.getParameter("shop_name");
		if (shopNameParam != null && !shopNameParam.trim().isEmpty()) {
			query.setShopName(shopNameParam.trim());
		}

		String dateBeginParam = request.getParameter("date_begin");
		if (dateBeginParam != null && !dateBeginParam.trim().isEmpty()) {
			query.setDateBegin(dateBeginParam.trim());
			query.setDateEnd(request.getParameter("date_end"));
		}

		String tradeTypeParam = request.getParameter("trade_type");
		if (tradeTypeParam != null && !tradeTypeParam.trim().isEmpty()) {
			String[] parts = tradeTypeParam.split(",");
			List<String> types = new ArrayList<>();
			for (String part : parts) {
				String t = part.trim();
				if (!t.isEmpty()) {
					types.add(t);
				}
			}
			if (!types.isEmpty()) {
				query.setTradeTypes(types);
			}
		}

		Map<String, Object> payload = depositTradeListService.getDepositTradeListPage(query, pageSize, page);

		if (DepositDatapassBlockResolver.isBlocked(request)) {
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> list = (List<Map<String, Object>>) payload.get("list");
			if (list != null && !list.isEmpty()) {
				List<Map<String, Object>> masked = new ArrayList<>();
				for (Map<String, Object> src : list) {
					LinkedHashMap<String, Object> copy = new LinkedHashMap<>(src);
					Object mob = copy.get("mobile");
					if (mob != null) {
						copy.put("mobile", DataMasking.maskMobile(mob.toString()));
					}
					masked.add(copy);
				}
				payload.put("list", masked);
			}
		}

		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "deposit.count.index",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（deposit.count.index）失败 → 403 嵌入。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键 shopDepositTotal/rechargeDayTotal/consumeDayTotal"
							+ "（Redis hash，Asia/Shanghai 当日；String 或 null）。无入参。只读，无副作用（ShopLogInterceptor 跳过 GET）。"
							+ "无 422/400 业务分支。@Activated(deposit.count.index) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "deposit.count.index")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键（String 或 null）。"
								+ "失败也走 HTTP 200：data.status_code=403（未激活・公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositCountIndexSuccessEnvelopeDoc.class,
													DepositCountIndexActivatedFailEnvelopeDoc.class,
													DepositRechargeForbiddenEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "储值统计（data 恒 3 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"shopDepositTotal\":\"1000.00\","
															+ "\"rechargeDayTotal\":\"100.00\",\"consumeDayTotal\":\"50.00\"}}"),
									@ExampleObject(
											name = "success-null",
											summary = "Redis 字段缺失（值 null）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"shopDepositTotal\":null,"
															+ "\"rechargeDayTotal\":null,\"consumeDayTotal\":null}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【deposit.count.index】\","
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
													DepositRechargeUnauthorizedPlainEnvelopeDoc.class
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
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
								+ "company_id 非数值（NumberFormatException）/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "deposit.count.index")
	@GetMapping(value = "/deposit/count/index", name = "deposit.count.index")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDepositCountIndex(
			@Parameter(hidden = true) HttpServletRequest request) {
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
		depositShopRoutePermissionService.assertDepositCountIndex(user);

		Map<String, Object> payload = depositCountIndexReadService.getDepositCountIndex(companyId);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "deposit.recharge",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（deposit.recharge）失败 → 403 嵌入。"
							+ "**Content-Type 依赖合并**：application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body。"
							+ "user_id 必填（Long，null/空白/非数值 → 422 用户ID必填）；money 必填（单位分，BigDecimal.longValue，"
							+ "null/空白/非数值 → 422 充值金额必填；<1 → 422 至少充值1分钱）；会员不存在 → 422 会员不存在。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用（事务）：插入 DepositTrade（recharge_admin/SUCCESS，多币种按汇率换算），回填校验失败 → 422 添加失败；"
							+ "增加用户储值余额；其他异常 → 422（异常文案或 后台充值失败）；操作日志写库失败吞掉，merchant_id 非数值 → 500。"
							+ "无真实 400 分支（失败均 ResourceException → 200 嵌入 422）。"
							+ "@Activated(deposit.recharge) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "deposit.recharge",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DepositRechargeBodyDoc.class),
											examples =
													@ExampleObject(
															name = "recharge",
															summary = "后台充值（user_id/money 必填，money 单位分）",
															value = "{\"user_id\":1,\"money\":100}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200：data.status_code=422（用户ID必填 / 充值金额必填 / 至少充值1分钱 /"
								+ " 会员不存在 / 添加失败 / 后台充值失败）/ 403（未激活・公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DepositRechargeSuccessEnvelopeDoc.class,
													DepositRechargeActivatedFailEnvelopeDoc.class,
													DepositRechargeForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "充值成功（恒 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-user-id",
											summary = "user_id 缺失/非数值（嵌入 422）",
											value = "{\"data\":{\"message\":\"用户ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-money",
											summary = "money <1 分（嵌入 422）",
											value = "{\"data\":{\"message\":\"至少充值1分钱\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【deposit.recharge】\","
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
													DepositRechargeUnauthorizedPlainEnvelopeDoc.class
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
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "deposit.recharge")
	@PostMapping(value = "/deposit/recharge", name = "deposit.recharge")
	public ResponseEntity<ApiResult<Map<String, Object>>> recharge(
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

		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		depositShopRoutePermissionService.assertDepositRecharge(user);

		Map<String, Object> merged = DepositAdminFlexibleInputMerge.merge(request, body);
		depositAdminRechargeService.recharge(companyId, merged);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/deposit/recharge");
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "后台充值");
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

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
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

	private static int parsePositiveIntQuery(HttpServletRequest request, String name, int defaultValue) {
		String v = request.getParameter(name);
		if (v == null || v.isEmpty()) {
			return defaultValue;
		}
		try {
			int n = Integer.parseInt(String.valueOf(v).trim());
			return n > 0 ? n : defaultValue;
		} catch (NumberFormatException e) {
			return defaultValue;
		}
	}

	private static Long startOrEndTimeFromMerged(Map<String, Object> merged, String key, ZoneId zone) {
		if (!merged.containsKey(key)) {
			return null;
		}
		Object v = merged.get(key);
		if (v == null) {
			return null;
		}
		return DateExpressionParser.parseToEpochSecond(v, zone);
	}

	private static boolean isOpenFromMerged(Map<String, Object> merged) {
		if (!merged.containsKey("is_open")) {
			return false;
		}
		Object v = merged.get("is_open");
		if (v == null) {
			return false;
		}
		return !"false".equals(String.valueOf(v));
	}

	private static int parseIntFromInput(Map<String, Object> merged, String key, int defaultVal) {
		if (!merged.containsKey(key)) {
			return defaultVal;
		}
		Object v = merged.get(key);
		if (v == null) {
			return defaultVal;
		}
		try {
			return Integer.parseInt(String.valueOf(v).trim());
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
}
