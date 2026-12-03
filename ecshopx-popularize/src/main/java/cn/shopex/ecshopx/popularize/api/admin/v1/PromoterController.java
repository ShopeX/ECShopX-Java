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

package cn.shopex.ecshopx.popularize.api.admin.v1;

import cn.shopex.ecshopx.common.util.DataMasking;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysParamTypeMismatchEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeOrderExportEnqueueActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeOrderExportEnqueueBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeOrderExportEnqueueSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterAddActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterAddBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterAddBodyDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterChildrenActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterChildrenBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterChildrenSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterDisabledActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterDisabledBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterDisabledBodyDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterDisabledSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterFirstIdentityListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterFirstIdentityListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterGradeActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterGradeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterGradeBodyDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterGradeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterMemberRemoveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterMemberRemoveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterMemberRemoveBodyDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterMemberRemoveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterRemoveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterRemoveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterRemoveBodyDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterRemoveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterShopActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterShopBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterShopBodyDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizePromoterShopSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeStaticExportEnqueueActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeStaticExportEnqueueBizFailEnvelopeDoc;
import cn.shopex.ecshopx.popularize.api.admin.v1.doc.PopularizeStaticExportEnqueueSuccessEnvelopeDoc;
import cn.shopex.ecshopx.popularize.service.PromoterAdminListOrchestratorService;
import cn.shopex.ecshopx.popularize.service.PromoterAddService;
import cn.shopex.ecshopx.popularize.service.PromoterChildrenListService;
import cn.shopex.ecshopx.popularize.service.PromoterFirstIdentityListService;
import cn.shopex.ecshopx.popularize.service.PromoterDisabledService;
import cn.shopex.ecshopx.popularize.service.PromoterGradeLevelUpdateService;
import cn.shopex.ecshopx.popularize.service.PromoterMemberRelRemoveService;
import cn.shopex.ecshopx.popularize.service.PromoterRelRemoveService;
import cn.shopex.ecshopx.popularize.service.PromoterShopStatusUpdateService;
import cn.shopex.ecshopx.popularize.service.MerchantScopeDistributorIdsReadService;
import cn.shopex.ecshopx.popularize.service.export.PopularizeOrderExportJobContext;
import cn.shopex.ecshopx.popularize.service.export.PopularizeStaticExportJobContext;
import cn.shopex.ecshopx.popularize.service.export.PromoterExportJobContext;
import cn.shopex.ecshopx.popularize.service.export.PromoterExportOrchestratorService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-推广员", description = "推广员指定/禁用/等级/列表/关系解除（popularize promoter）")
@RestController("popularizePromoterAdminV1")
@RequestMapping("/api/v1")
public class PromoterController {

	private static final Logger log = LoggerFactory.getLogger(PromoterController.class);

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final PromoterAddService promoterAddService;
	private final PromoterDisabledService promoterDisabledService;
	private final PromoterGradeLevelUpdateService promoterGradeLevelUpdateService;
	private final PromoterShopStatusUpdateService promoterShopStatusUpdateService;
	private final PromoterChildrenListService promoterChildrenListService;
	private final PromoterFirstIdentityListService promoterFirstIdentityListService;
	private final PromoterExportOrchestratorService promoterExportOrchestratorService;
	private final MerchantScopeDistributorIdsReadService merchantScopeDistributorIdsReadService;
	private final PromoterAdminListOrchestratorService promoterAdminListOrchestratorService;
	private final PromoterRelRemoveService promoterRelRemoveService;
	private final PromoterMemberRelRemoveService promoterMemberRelRemoveService;

	public PromoterController(
			PromoterAddService promoterAddService,
			PromoterDisabledService promoterDisabledService,
			PromoterGradeLevelUpdateService promoterGradeLevelUpdateService,
			PromoterShopStatusUpdateService promoterShopStatusUpdateService,
			PromoterChildrenListService promoterChildrenListService,
			PromoterFirstIdentityListService promoterFirstIdentityListService,
			PromoterExportOrchestratorService promoterExportOrchestratorService,
			MerchantScopeDistributorIdsReadService merchantScopeDistributorIdsReadService,
			PromoterAdminListOrchestratorService promoterAdminListOrchestratorService,
			PromoterRelRemoveService promoterRelRemoveService,
			PromoterMemberRelRemoveService promoterMemberRelRemoveService) {
		this.promoterAddService = promoterAddService;
		this.promoterDisabledService = promoterDisabledService;
		this.promoterGradeLevelUpdateService = promoterGradeLevelUpdateService;
		this.promoterShopStatusUpdateService = promoterShopStatusUpdateService;
		this.promoterChildrenListService = promoterChildrenListService;
		this.promoterFirstIdentityListService = promoterFirstIdentityListService;
		this.promoterExportOrchestratorService = promoterExportOrchestratorService;
		this.merchantScopeDistributorIdsReadService = merchantScopeDistributorIdsReadService;
		this.promoterAdminListOrchestratorService = promoterAdminListOrchestratorService;
		this.promoterRelRemoveService = promoterRelRemoveService;
		this.promoterMemberRelRemoveService = promoterMemberRelRemoveService;
	}

	@Operation(
			summary = "指定会员成为顶级推广员",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：mobile/user_id 双通道（**query 非空白优先于 body**）——mobile 非空白 → 加密查会员"
							+ "（查无 → 422「当前手机号还不是会员」）；否则 user_id parseLong>0（违规 → 422「参数错误」）。"
							+ "**OEM 数云模式**（oem-shuyun=true）且 internalOpenIdentity 开启：identity_id 必填正整数"
							+ "（否则 422「推广员身份ID错误」）；白名单 7 键（identity_id/promoter_name/regions_id/address/pid/pmobile/pname）透传。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用（changePromoter @Transactional，force=true 跳过门槛）：查无 promoter 行 INSERT（含 inviter pid）"
							+ "+ UPDATE is_promoter=1/disabled=0 + 等级升级触发；**非 OEM 已有上级 → relRemove 顶级化**；"
							+ "已是推广员 → 422「该用户已经是推广员」；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(popularize.promoter.add) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "指定推广员请求体（mobile/user_id 二选一；query 同名非空白值优先；OEM 白名单键见 schema）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizePromoterAddBodyDoc.class),
											examples = {
												@ExampleObject(name = "body-mobile", value = "{\"mobile\":\"13800138000\"}"),
												@ExampleObject(name = "body-user-id", value = "{\"user_id\":\"1\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422（当前手机号还不是会员 / 参数错误 / 该用户已经是推广员 / 身份・上级错误 / 更新失败 / 数据异常）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterAddSuccessEnvelopeDoc.class,
													PopularizePromoterAddBizFailEnvelopeDoc.class,
													PopularizePromoterAddActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "指定成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-already",
											summary = "已是推广员（嵌入 422）",
											value = "{\"data\":{\"message\":\"该用户已经是推广员\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-member",
											summary = "手机号非会员（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前手机号还不是会员\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.add】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "会员手机号（**query 非空白优先于 body**；非空白 → 加密查会员，查无 → 嵌入 422「当前手机号还不是会员」）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
			description = "会员用户 ID（mobile 空白时使用；query 非空白优先；parseLong>0 否则嵌入 422「参数错误」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "popularize.promoter.add")
	@PostMapping(value = "/popularize/promoter/add", name = "指定会员成为顶级推广员")
	public ResponseEntity<ApiResult<Map<String, Object>>> addPromoter(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(value = "user_id", required = false) String userIdParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		String resolvedMobile = mobile;
		if (!StringUtils.hasText(resolvedMobile == null ? "" : resolvedMobile.trim())) {
			if (body != null && body.get("mobile") != null) {
				resolvedMobile = String.valueOf(body.get("mobile"));
			} else {
				resolvedMobile = null;
			}
		}
		String resolvedUserId = userIdParam;
		if (!StringUtils.hasText(resolvedUserId == null ? "" : resolvedUserId.trim())) {
			if (body != null && body.get("user_id") != null) {
				resolvedUserId = String.valueOf(body.get("user_id")).trim();
			} else {
				resolvedUserId = null;
			}
		}
		promoterAddService.addPromoter(
				companyId,
				resolvedMobile != null ? resolvedMobile.trim() : null,
				resolvedUserId,
				body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static long readOperatorIdFromOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			return 0L;
		}
		Object v = ud.get("operator_id");
		if (v == null) {
			return 0L;
		}
		try {
			if (v instanceof Number n) {
				return n.longValue();
			}
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static long readMerchantIdFromOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			return 0L;
		}
		Object v = ud.get("merchant_id");
		if (v == null) {
			return 0L;
		}
		try {
			if (v instanceof Number n) {
				return n.longValue();
			}
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static String readOperatorTypeFromOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			return "";
		}
		Object v = ud.get("operator_type");
		if (v == null) {
			return "";
		}
		return String.valueOf(v).trim();
	}

	private static long readCompanyIdFromOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		Object v = ud.get("company_id");
		if (v == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
			if (id <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
	}

	@Operation(
			summary = "获取推广员直属下级列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "方法级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 3 query：page/pageSize（缺省 1/20；空白/非整数/<1 → 嵌入 422「参数错误」）；"
							+ "promoter_id（缺省 \"1\"；空白→1；非数字或 ≤0 → 嵌入 422「参数错误」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Long）/list；"
							+ "行 30 键基础（OEM identity_name / 统计覆盖 rechargePoint・cashWithdrawalPoint 上限 32，见 PopularizePromoterChildRow）。"
							+ "过滤 company_id+pid=parent，created DESC，**内存分页**（全量 SELECT 后 subList）。"
							+ "@DataPass：x-datapass-block 真值 → mobile/pmobile maskMobile、username/nickname maskTruename（末位保留）。"
							+ "副作用：无（只读 + 会员/微信/统计批量 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(popularize.promoter.children.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.children.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 30 键基础，上限 32）。"
								+ "业务失败：data.status_code=422「参数错误」（page/pageSize 空白/非整数/<1；promoter_id 非数字或 ≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterChildrenSuccessEnvelopeDoc.class,
													PopularizePromoterChildrenBizFailEnvelopeDoc.class,
													PopularizePromoterChildrenActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "直属下级列表（行 30 键基础）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"relationship_depth\":1,\"promoter_id\":2,\"id\":2,\"company_id\":1,\"user_id\":2,"
															+ "\"pid\":1,\"grade_level\":1,\"shop_status\":0,\"is_promoter\":1,\"disabled\":0,\"is_buy\":0,"
															+ "\"created\":1700000000,\"pmobile\":\"\",\"children_count\":0,\"bind_date\":\"2023-11-15\","
															+ "\"mobile\":\"13800138000\",\"username\":\"user2\",\"nickname\":\"\",\"headimgurl\":\"\","
															+ "\"promoter_grade_name\":\"一级推广员\",\"is_open_promoter_grade\":\"false\","
															+ "\"itemTotalPrice\":0,\"rebateTotal\":0,\"noCloseRebate\":0,\"cashWithdrawalRebate\":0,"
															+ "\"freezeCashWithdrawalRebate\":0,\"rechargeRebate\":0,\"payedRebate\":0,"
															+ "\"noClosePoint\":0,\"pointTotal\":0}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无直属下级（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "参数错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.children.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 查询异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1；空白/非整数/<1 → 嵌入 422「参数错误」；内存分页 subList）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（缺省 20；空白/非整数/<1 → 嵌入 422「参数错误」）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "promoter_id", required = false,
			description = "上级推广员 ID（缺省 1；空白→1；非数字或 ≤0 → 嵌入 422「参数错误」；过滤 pid=该值）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@DataPass
	@Activated(routeAlias = "popularize.promoter.children.list")
	@GetMapping(value = "/popularize/promoter/children", name = "获取推广员直属下级列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPromoterchildrenList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "20") String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(value = "promoter_id", required = false, defaultValue = "1") String promoterIdRaw) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		int page = parsePositiveIntParam(pageRaw);
		int pageSize = parsePositiveIntParam(pageSizeRaw);
		long parentPromoterId = parseParentPromoterId(promoterIdRaw);

		boolean block = truthyDatapassBlock(request.getAttribute("x-datapass-block"));
		Map<String, Object> data =
				promoterChildrenListService.getPromoterchildrenList(
						companyId, parentPromoterId, page, pageSize);

		if (block) {
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> rows = (List<Map<String, Object>>) data.get("list");
			if (rows != null) {
				for (Map<String, Object> row : rows) {
					Object mob = row.get("mobile");
					if (mob != null) {
						String plain = String.valueOf(mob).trim();
						if (!plain.isEmpty()) {
							row.put("mobile", DataMasking.maskMobile(String.valueOf(mob)));
						}
					}
					Object pm = row.get("pmobile");
					if (pm != null) {
						String pplain = String.valueOf(pm).trim();
						if (!pplain.isEmpty()) {
							row.put("pmobile", DataMasking.maskMobile(String.valueOf(pm)));
						}
					}
					Object un = row.get("username");
					if (un != null) {
						row.put(
								"username",
								DataMasking.maskTruenameIfBlocked(String.valueOf(un), 1));
					}
					Object nn = row.get("nickname");
					if (nn != null) {
						row.put(
								"nickname",
								DataMasking.maskTruenameIfBlocked(String.valueOf(nn), 1));
					}
				}
			}
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parsePositiveIntParam(String raw) {
		String t = raw == null ? "" : raw.trim();
		if (t.isEmpty()) {
			throw new BadRequestException("参数错误");
		}
		try {
			int v = Integer.parseInt(t);
			if (v < 1) {
				throw new BadRequestException("参数错误");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("参数错误");
		}
	}

	private static Integer tryParseStrictPositiveIntForFirstIdentityList(String raw) {
		String t = raw == null ? "" : raw.trim();
		if (t.isEmpty()) {
			return null;
		}
		try {
			int v = Integer.parseInt(t);
			if (v < 1) {
				return null;
			}
			return v;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static int[] parseFirstIdentityListPaginationOrNull(String pageRaw, String pageSizeRaw) {
		Integer page = tryParseStrictPositiveIntForFirstIdentityList(pageRaw);
		Integer pageSize = tryParseStrictPositiveIntForFirstIdentityList(pageSizeRaw);
		if (page == null || pageSize == null) {
			return null;
		}
		return new int[] {page, pageSize};
	}

	private static long parseParentPromoterId(String raw) {
		String t = raw == null ? "" : raw.trim();
		if (t.isEmpty()) {
			return 1L;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new BadRequestException("参数错误");
		}
	}

	private static boolean truthyDatapassBlock(Object o) {
		if (Boolean.TRUE.equals(o)) {
			return true;
		}
		if (o instanceof Number n && n.intValue() != 0) {
			return true;
		}
		if (o != null) {
			String t = o.toString().trim();
			if (!t.isEmpty() && !"0".equals(t) && !"false".equalsIgnoreCase(t)) {
				return true;
			}
		}
		return false;
	}

	@Operation(
			summary = "获取推广员列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）；merchant_id/operator_type 缺失按 0/空串处理。"
							+ "入参 13 query：page/pageSize/is_all 为强类型（int/int/boolean），**非法值 → 真实 400「参数类型错误: {name}」**；"
							+ "mobile/username 解析为 user_id 交集（查无 → user_id=[-1] 空结果）；identity_name 精确查身份（同名取最大 id，查无 → -1）；"
							+ "distributor_id 前导数字>0 且 is_all=false → 单店过滤，否则 distributorIds 逗号分列解析；"
							+ "operator_type=merchant → 按 JWT merchant_id 店铺集合（ASC LIMIT 10000）；"
							+ "**业务员 gate**（有店铺过滤 / pathSource 含 sellers / merchant）：查业务员 user_id 集合，"
							+ "查空且非「非 merchant + is_all=false + 单店==distributor_id」窄路径 → user_id=[-1] 空结果。"
							+ "**store_status/time_start_begin/time_start_end 当前仅进 filter 快照，不参与 SQL 过滤**；"
							+ "SQL WHERE：company_id+is_promoter=1+members 存在+user_id IN+identity_id；created DESC，DB 分页 LIMIT (page-1)*pageSize,pageSize。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**：常规 data 恒 5 键 total_count/list/filter/countDataShopList（恒 []）/datapass_block；"
							+ "**pathSource 同时含 popularizedata 与 (sellers 或 shopadmin) → data 直接为 []**。行上限 83 键（promoter 25 + 展示 9 + members 宽合并 33 + 统计/shopdata 15 + OEM identity_name，见 schema）。"
							+ "DataPass：x-datapass-block 属性优先 query 兜底，真值 → datapass_block=1 且 mobile/pmobile maskMobile、username maskTruename（nickname 不掩码）。"
							+ "副作用：无（只读 + 批量 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(popularize.promoter.list.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.list.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；常规 data 恒 5 键（行上限 83 键）；"
								+ "popularizedata+sellers/shopadmin 组合 data=[]。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。本方法自身无 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterListSuccessEnvelopeDoc.class,
													PopularizePromoterListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "推广员列表（行示例含全部 83 个可证键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"company_id\":1,\"user_id\"" +
													":2,\"identity_id\":0,\"is_subordinates\":0,\"pid\":1,\"pmobile\":\"\",\"pname\":\"\",\"shop_name\":\"\",\"alip" +
													"ay_name\":\"\",\"brief\":\"\",\"shop_pic\":\"\",\"alipay_account\":\"\",\"grade_level\":1,\"is_promoter\":1,\"" +
													"shop_status\":0,\"reason\":\"\",\"disabled\":0,\"is_buy\":0,\"promoter_name\":\"\",\"regions_id\":\"\",\"addre" +
													"ss\":\"\",\"created\":1700000000,\"updated\":\"1700000000\",\"promoter_id\":1,\"children_count\":0,\"bind_date" +
													"\":\"2023-11-15\",\"mobile\":\"13800138000\",\"username\":\"user2\",\"nickname\":\"\",\"headimgurl\":\"\",\"pr" +
													"omoter_grade_name\":\"一级推广员\",\"is_open_promoter_grade\":\"false\",\"nameSalePerson\":\"\",\"grade_id\":1,\"re" +
													"gion_mobile\":\"\",\"mobile_country_code\":\"\",\"login_email\":\"\",\"email_verified_at\":1700000000,\"passwo" +
													"rd\":\"$2y$10$example\",\"user_card_code\":\"\",\"offline_card_code\":null,\"authorizer_appid\":null,\"wxa_app" +
													"id\":null,\"alipay_appid\":null,\"inviter_id\":0,\"source_from\":\"default\",\"source_id\":null,\"monitor_id\"" +
													":null,\"latest_source_id\":null,\"latest_monitor_id\":null,\"remarks\":null,\"created_date\":\"2023-11-15 06:1" +
													"3:20\",\"created_year\":\"2023\",\"created_month\":\"11\",\"created_day\":\"15\",\"use_point\":false,\"third_d" +
													"ata\":null,\"reg_distributor\":0,\"reg_salesperson\":null,\"op_distributor\":0,\"fp_salesperson\":null,\"has_f" +
													"p\":false,\"is_become_friend\":false,\"shuyun_open_online_wxapp_sync_at\":null,\"offline_reg_distributor\":nul" +
													"l,\"sex\":0,\"itemTotalPrice\":0,\"rebateTotal\":0,\"noCloseRebate\":0,\"cashWithdrawalRebate\":0,\"freezeCash" +
													"WithdrawalRebate\":0,\"rechargeRebate\":0,\"payedRebate\":0,\"rechargePoint\":0,\"cashWithdrawalPoint\":0,\"no" +
													"ClosePoint\":0,\"pointTotal\":0,\"shopdata_price_sum\":0,\"shopdata_rebate_sum\":0,\"shopdata_rebate_sum_noclo" +
													"se\":0,\"shopdata_total_fee\":0,\"identity_name\":\"\"}],\"filter\":{\"company_id\":1,\"is_promoter\":1},\"cou" +
													"ntDataShopList\":[],\"datapass_block\":0}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list=[]，行统计键不写入）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[],"
															+ "\"filter\":{\"company_id\":1,\"is_promoter\":1},\"countDataShopList\":[],\"datapass_block\":0}}"),
									@ExampleObject(
											name = "success-brokerage-rows",
											summary = "pathSource 含 popularizedata+sellers/shopadmin（data 直接 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.list.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleTypeMismatch）：page/pageSize 非整数或 is_all 非 boolean → "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: {name}\"}（NON_NULL，data 省略；不受 DingoResponse 影响）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: pageSize\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 查询异常（如 page≤0 负 LIMIT）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（int，缺省 1；非整数 → 真实 400「参数类型错误: page」；≤0 负 LIMIT → DB 异常 500）",
			schema = @Schema(type = "integer", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（int，缺省 20；非整数 → 真实 400「参数类型错误: pageSize」）",
			schema = @Schema(type = "integer", defaultValue = "20"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "会员手机号过滤（加密查 user_id 集合；查无 → 空结果；与 username 取交集）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "username", required = false,
			description = "会员用户名过滤（查 user_id 集合；查无 → 空结果；与 mobile 取交集）",
			schema = @Schema(type = "string"), example = "user2")
	@Parameter(in = ParameterIn.QUERY, name = "identity_name", required = false,
			description = "推广员身份名过滤（精确匹配本公司身份名，同名取最大 id；查无 → identity_id=-1 空结果）",
			schema = @Schema(type = "string"), example = "普通推广员")
	@Parameter(in = ParameterIn.QUERY, name = "store_status", required = false,
			description = "开店状态（**当前仅写入 filter 快照 shop_status，不参与 SQL 过滤**）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_begin", required = false,
			description = "绑定时间下界（**当前仅写入 filter 快照 created|>=，不参与 SQL 过滤**；非空白时同时写入上界键）",
			schema = @Schema(type = "string"), example = "2026-12-01")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_end", required = false,
			description = "绑定时间上界（仅 time_start_begin 非空白时进快照 created|<=，缺失 → 空串；不参与 SQL）",
			schema = @Schema(type = "string"), example = "2026-12-04")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "店铺 ID（前导数字解析；>0 且 is_all=false → 单店过滤并触发业务员 gate；merchant 时被店铺集合覆盖）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "is_all", required = false,
			description = "是否忽略单店过滤（boolean，缺省 false；非 boolean → 真实 400「参数类型错误: is_all」；true 时改用 distributorIds）",
			schema = @Schema(type = "boolean", defaultValue = "false"), example = "false")
	@Parameter(in = ParameterIn.QUERY, name = "distributorIds", required = false,
			description = "多店铺 ID（逗号分隔；仅在未走单店过滤时生效；每段前导数字>0 才纳入；非空 → 触发业务员 gate）",
			schema = @Schema(type = "string"), example = "1,2")
	@Parameter(in = ParameterIn.QUERY, name = "pathSource", required = false,
			description = "来源路径（子串判定：含 sellers → 业务员 gate；**含 popularizedata 且含 sellers 或 shopadmin → data 直接 []**）",
			schema = @Schema(type = "string"), example = "shopadmin")
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "数据屏蔽开关（@DataPass 请求属性优先，属性缺失才取本 query；真值 → datapass_block=1 且掩码 mobile/pmobile/username）",
			schema = @Schema(type = "string"), example = "1")
	@DataPass
	@Activated(routeAlias = "popularize.promoter.list.get")
	@GetMapping(value = "/popularize/promoter/list", name = "获取推广员列表")
	public ResponseEntity<ApiResult<Object>> getPromoterList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "20") int pageSize,
			@Parameter(hidden = true) @RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(value = "username", required = false) String username,
			@Parameter(hidden = true) @RequestParam(value = "identity_name", required = false) String identityName,
			@Parameter(hidden = true) @RequestParam(value = "store_status", required = false) String storeStatus,
			@Parameter(hidden = true) @RequestParam(value = "time_start_begin", required = false) String timeStartBegin,
			@Parameter(hidden = true) @RequestParam(value = "time_start_end", required = false) String timeStartEnd,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorId,
			@Parameter(hidden = true) @RequestParam(value = "is_all", required = false, defaultValue = "false") boolean isAll,
			@Parameter(hidden = true) @RequestParam(value = "distributorIds", required = false) String distributorIds,
			@Parameter(hidden = true) @RequestParam(value = "pathSource", required = false) String pathSource,
			@Parameter(hidden = true) @RequestParam(value = "x-datapass-block", required = false) String datapassBlockParam) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		long merchantId = readMerchantIdFromOperatorJwt(request);
		String operatorType = readOperatorTypeFromOperatorJwt(request);

		Map<String, Object> orchestration =
				promoterAdminListOrchestratorService.getPromoterList(
						companyId,
						merchantId,
						operatorType,
						page,
						pageSize,
						mobile,
						username,
						identityName,
						storeStatus,
						timeStartBegin,
						timeStartEnd,
						distributorId,
						isAll,
						distributorIds,
						pathSource);

		String shape = String.valueOf(orchestration.get("responseShape"));
		Object body = orchestration.get("body");

		Object datapassAttr = request.getAttribute("x-datapass-block");
		if (datapassAttr == null) {
			datapassAttr = datapassBlockParam;
		}
		boolean datapassBlock = truthyDatapassBlock(datapassAttr);

		switch (shape) {
			case "LIST_ROOT":
			case "LIST_BROKERAGE_ROWS":
				return ResponseEntity.ok(ApiResult.ok(body));
			case "OBJECT_WRAPPER":
				if (body instanceof Map<?, ?> rawMap) {
					@SuppressWarnings("unchecked")
					Map<String, Object> bodyMap = (Map<String, Object>) rawMap;
					bodyMap.putIfAbsent("countDataShopList", Collections.emptyList());
					bodyMap.put("datapass_block", datapassBlock ? 1 : 0);
					if (datapassBlock) {
						@SuppressWarnings("unchecked")
						List<Map<String, Object>> rows =
								(List<Map<String, Object>>) bodyMap.get("list");
						if (rows != null) {
							for (Map<String, Object> row : rows) {
								if (row == null) {
									continue;
								}
								Object mob = row.get("mobile");
								if (mob != null) {
									String plain = String.valueOf(mob).trim();
									if (!plain.isEmpty()) {
										row.put("mobile", DataMasking.maskMobile(String.valueOf(mob)));
									}
								}
								Object pm = row.get("pmobile");
								if (pm != null) {
									String pplain = String.valueOf(pm).trim();
									if (!pplain.isEmpty()) {
										row.put("pmobile", DataMasking.maskMobile(String.valueOf(pm)));
									}
								}
								Object un = row.get("username");
								if (un != null) {
									row.put(
											"username",
											DataMasking.maskTruenameIfBlocked(String.valueOf(un), 1));
								}
							}
						}
					}
				}
				return ResponseEntity.ok(ApiResult.ok(body));
			default:
				throw new IllegalStateException("unexpected responseShape: " + shape);
		}
	}

	@Operation(
			summary = "导出推广员业绩",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "方法级 unauthorized=true → 真实 401 包装信封 code=401001）；operator_id 缺失按 0 入队（不报错）。"
							+ "入参：mobile/username 双通道（**query 非空白优先于 body**，GET body 键按等价 query 表达，OAS 不输出 GET requestBody）；"
							+ "均为可选过滤条件（trim 后非空白才生效），无格式校验分支。"
							+ "x-datapass-block：@DataPass 请求属性优先，属性缺失时取同名 query；真值（非空白且非\"0\"/\"false\"）→ 异步 CSV 内敏感列掩码。"
							+ "**成功为裸 Dingo 信封 {\"data\":{\"status\":true}}（无 code/msg 键）**，语义为导出任务已入队："
							+ "ASYNC Redis slow 队列（EXPORT_FILE_JOB_POPULARIZE_PROMOTER_LIST），HTTP 不等待导出结果。"
							+ "副作用（异步 Job）：按 company_id+mobile/username 过滤分页 500 拉推广员列表 + 佣金统计合并 → CSV 上传 →"
							+ "导出完成日志（type=popularize，供导出记录列表下载）；total=0 或上传失败 → 静默无文件；GET 不触发 @ShopLog。"
							+ "@Activated(popularize.promoter.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.export")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：裸信封 {\"data\":{\"status\":true}}（任务已入队，无 code/msg）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。本方法自身无参数校验失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterExportSuccessEnvelopeDoc.class,
													PopularizePromoterExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-enqueued",
											summary = "导出任务已入队（裸 data 信封）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 入队异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "会员手机号过滤（**query 非空白优先于 body 同名字段**；trim 后非空白才进入导出过滤）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "username", required = false,
			description = "会员用户名过滤（query 非空白优先于 body 同名字段；trim 后非空白才进入导出过滤）",
			schema = @Schema(type = "string"), example = "user2")
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "数据屏蔽开关（@DataPass 请求属性优先，属性缺失才取本 query；真值=非空白且非\"0\"/\"false\" → 异步 CSV 敏感列掩码）",
			schema = @Schema(type = "string"), example = "1")
	@DataPass
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "popularize.promoter.export")
	@GetMapping(value = "/popularize/promoter/export", name = "导出推广员业绩")
	public ResponseEntity<Map<String, Object>> exportPromoterList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(value = "username", required = false) String username,
			@Parameter(hidden = true) @RequestParam(value = "x-datapass-block", required = false) String datapassBlockParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		long operatorId = readOperatorIdFromOperatorJwt(request);

		String resolvedMobile = mobile;
		if (!StringUtils.hasText(resolvedMobile == null ? "" : resolvedMobile.trim())) {
			if (body != null && body.get("mobile") != null) {
				resolvedMobile = String.valueOf(body.get("mobile")).trim();
			} else {
				resolvedMobile = null;
			}
		} else {
			resolvedMobile = resolvedMobile.trim();
		}

		String resolvedUsername = username;
		if (!StringUtils.hasText(resolvedUsername == null ? "" : resolvedUsername.trim())) {
			if (body != null && body.get("username") != null) {
				resolvedUsername = String.valueOf(body.get("username")).trim();
			} else {
				resolvedUsername = null;
			}
		} else {
			resolvedUsername = resolvedUsername.trim();
		}

		Object datapassAttr = request.getAttribute("x-datapass-block");
		if (datapassAttr == null) {
			datapassAttr = datapassBlockParam;
		}
		boolean datapassBlock = truthyDatapassBlock(datapassAttr);

		PromoterExportJobContext ctx =
				new PromoterExportJobContext(companyId, operatorId, resolvedMobile, resolvedUsername, datapassBlock);
		promoterExportOrchestratorService.exportPromoterList(ctx);
		return ResponseEntity.ok(Map.of("data", Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "入队导出推广员订单佣金CSV",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "方法级 unauthorized=true → 真实 401 包装信封 code=401001）；operator_id/merchant_id/operator_type 缺失按 0/0/空串入队（不报错）。"
							+ "入参：mobile/username/distributor_id/date_start/date_end 双通道（**query 非空白优先于 body**，GET body 键按等价 query 表达）；"
							+ "**date_start 与 date_end 均必填非空白**，任一缺失 → 嵌入 422「请选择【下载日期】开始结束时间」（无格式校验）。"
							+ "operator_type=merchant（忽略大小写）时按 JWT merchant_id 查店铺 distributor_id 集合"
							+ "（company_id+merchant_id，ASC LIMIT 10000；查空则不加范围）。"
							+ "x-datapass-block：@DataPass 请求属性优先，属性缺失才取同名 query；**入 payload 但当前 CSV 服务未使用（不掩码）**。"
							+ "**成功为裸 Dingo 信封 {\"data\":{\"status\":true}}（无 code/msg 键）**，语义为任务已入队："
							+ "ASYNC Redis slow 队列（EXPORT_FILE_JOB_POPULARIZE_ORDER），HTTP 不等待导出结果。"
							+ "副作用（异步 Job）：CSV 12 列，**当前实现仅按 company_id + merchant 店铺集合首元素过滤**，"
							+ "mobile/username/distributor_id 字符串/date_start/date_end 入 payload 但 CSV 查询未消费，"
							+ "title/store_name/distributor_id/username/mobile/total_fee 恒空串列；"
							+ "total=0 或上传失败 → 静默无文件；成功写导出完成日志（type=popularizeorder）；GET 不触发 @ShopLog。"
							+ "@Activated(popularize.promoter.exportPopularizeOrder) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.exportPopularizeOrder")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：裸信封 {\"data\":{\"status\":true}}（任务已入队，无 code/msg）。"
								+ "业务失败：data.status_code=422「请选择【下载日期】开始结束时间」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizeOrderExportEnqueueSuccessEnvelopeDoc.class,
													PopularizeOrderExportEnqueueBizFailEnvelopeDoc.class,
													PopularizeOrderExportEnqueueActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-enqueued",
											summary = "导出任务已入队（裸 data 信封）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-date-range",
											summary = "日期范围缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择【下载日期】开始结束时间\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.exportPopularizeOrder】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；merchant 店铺查询/Redis 入队异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "会员手机号（query 非空白优先于 body；入 payload，**当前 CSV 查询未消费**）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "username", required = false,
			description = "会员用户名（query 非空白优先于 body；入 payload，当前 CSV 查询未消费）",
			schema = @Schema(type = "string"), example = "user2")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "店铺 ID（query 非空白优先于 body；入 payload，当前 CSV 仅消费 merchant 店铺集合首元素，本字符串未被消费）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "date_start", required = true,
			description = "下载开始日期（**必填非空白**，query 优先 body 兜底；缺失 → 嵌入 422「请选择【下载日期】开始结束时间」；无格式校验；当前 CSV 查询未消费）",
			schema = @Schema(type = "string"), example = "2026-12-01")
	@Parameter(in = ParameterIn.QUERY, name = "date_end", required = true,
			description = "下载结束日期（必填非空白，规则同 date_start；当前 CSV 查询未消费）",
			schema = @Schema(type = "string"), example = "2026-12-04")
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "数据屏蔽开关（@DataPass 请求属性优先，属性缺失才取本 query；入 payload 但当前 CSV 服务未使用，不掩码）",
			schema = @Schema(type = "string"), example = "1")
	@DataPass
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "popularize.promoter.exportPopularizeOrder")
	@GetMapping(value = "/popularize/promoter/exportPopularizeOrder", name = "入队导出推广员订单佣金CSV")
	public ResponseEntity<Map<String, Object>> exportPopularizeOrder(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(value = "username", required = false) String username,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdParam,
			@Parameter(hidden = true) @RequestParam(value = "date_start", required = false) String dateStartParam,
			@Parameter(hidden = true) @RequestParam(value = "date_end", required = false) String dateEndParam,
			@Parameter(hidden = true) @RequestParam(value = "x-datapass-block", required = false) String datapassBlockParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		long operatorId = readOperatorIdFromOperatorJwt(request);

		String resolvedMobile = mobile;
		if (!StringUtils.hasText(resolvedMobile == null ? "" : resolvedMobile.trim())) {
			if (body != null && body.get("mobile") != null) {
				resolvedMobile = String.valueOf(body.get("mobile")).trim();
			} else {
				resolvedMobile = null;
			}
		} else {
			resolvedMobile = resolvedMobile.trim();
		}

		String resolvedUsername = username;
		if (!StringUtils.hasText(resolvedUsername == null ? "" : resolvedUsername.trim())) {
			if (body != null && body.get("username") != null) {
				resolvedUsername = String.valueOf(body.get("username")).trim();
			} else {
				resolvedUsername = null;
			}
		} else {
			resolvedUsername = resolvedUsername.trim();
		}

		String resolvedDistributorIdRaw = distributorIdParam;
		if (!StringUtils.hasText(resolvedDistributorIdRaw == null ? "" : resolvedDistributorIdRaw.trim())) {
			if (body != null && body.get("distributor_id") != null) {
				String fromBody = String.valueOf(body.get("distributor_id")).trim();
				resolvedDistributorIdRaw = StringUtils.hasText(fromBody) ? fromBody : null;
			} else {
				resolvedDistributorIdRaw = null;
			}
		} else {
			resolvedDistributorIdRaw = resolvedDistributorIdRaw.trim();
		}

		String resolvedDateStart = dateStartParam;
		if (!StringUtils.hasText(resolvedDateStart == null ? "" : resolvedDateStart.trim())) {
			if (body != null && body.get("date_start") != null) {
				resolvedDateStart = String.valueOf(body.get("date_start")).trim();
			} else {
				resolvedDateStart = null;
			}
		} else {
			resolvedDateStart = resolvedDateStart.trim();
		}

		String resolvedDateEnd = dateEndParam;
		if (!StringUtils.hasText(resolvedDateEnd == null ? "" : resolvedDateEnd.trim())) {
			if (body != null && body.get("date_end") != null) {
				resolvedDateEnd = String.valueOf(body.get("date_end")).trim();
			} else {
				resolvedDateEnd = null;
			}
		} else {
			resolvedDateEnd = resolvedDateEnd.trim();
		}

		Object datapassAttr = request.getAttribute("x-datapass-block");
		if (datapassAttr == null) {
			datapassAttr = datapassBlockParam;
		}
		boolean datapassBlock = truthyDatapassBlock(datapassAttr);

		List<Long> dIdsForContext = null;
		String operatorType = readOperatorTypeFromOperatorJwt(request);
		if ("merchant".equalsIgnoreCase(operatorType.trim())) {
			long merchantIdForShops = readMerchantIdFromOperatorJwt(request);
			List<Long> fetched =
					merchantScopeDistributorIdsReadService.listDistributorIdsForMerchantShops(
							companyId, merchantIdForShops);
			if (!fetched.isEmpty()) {
				dIdsForContext = fetched;
			}
		}

		String dateStart = resolvedDateStart == null ? "" : resolvedDateStart.trim();
		String dateEnd = resolvedDateEnd == null ? "" : resolvedDateEnd.trim();
		if (!StringUtils.hasText(dateStart) || !StringUtils.hasText(dateEnd)) {
			throw new BadRequestException("请选择【下载日期】开始结束时间");
		}

		long merchantIdJwt = readMerchantIdFromOperatorJwt(request);
		log.info(
				"exportPopularizeOrder companyId={} hasMobile={} hasUsername={} hasDistributorId={} hasDateRange={} operatorType={} merchantId={} dIdsCount={}",
				companyId,
				StringUtils.hasText(resolvedMobile == null ? "" : resolvedMobile.trim()),
				StringUtils.hasText(resolvedUsername == null ? "" : resolvedUsername.trim()),
				StringUtils.hasText(resolvedDistributorIdRaw == null ? "" : resolvedDistributorIdRaw.trim()),
				true,
				operatorType,
				merchantIdJwt,
				dIdsForContext == null ? 0 : dIdsForContext.size());

		PopularizeOrderExportJobContext ctx =
				new PopularizeOrderExportJobContext(
						companyId,
						operatorId,
						merchantIdJwt,
						operatorType,
						resolvedMobile,
						resolvedUsername,
						resolvedDistributorIdRaw,
						dIdsForContext,
						dateStart,
						dateEnd,
						datapassBlock);
		promoterExportOrchestratorService.exportPopularizeOrder(ctx);
		return ResponseEntity.ok(Map.of("data", Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "导出推广员业绩",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "方法级 unauthorized=true → 真实 401 包装信封 code=401001）；operator_id/merchant_id/operator_type 缺失按 0/0/空串入队（不报错）。"
							+ "入参：mobile/username/distributor_id/date_start/date_end 双通道（**query 非空白优先于 body**，GET body 键按等价 query 表达）；"
							+ "**date_start 与 date_end 均必填非空白**，任一缺失 → 嵌入 422「请选择【下载日期】开始结束时间」（无格式校验）。"
							+ "operator_type=merchant（忽略大小写）时按 JWT merchant_id 查店铺 distributor_id 集合"
							+ "（company_id+merchant_id，ASC LIMIT 10000；查空则不加范围）。"
							+ "x-datapass-block：@DataPass 请求属性优先，属性缺失才取同名 query；**入 payload 但当前 CSV 服务未使用（不掩码）**。"
							+ "**成功为裸 Dingo 信封 {\"data\":{\"status\":true}}（无 code/msg 键）**，语义为任务已入队："
							+ "ASYNC Redis slow 队列（EXPORT_FILE_JOB_POPULARIZE_STATIC），HTTP 不等待导出结果。"
							+ "副作用（异步 Job）：CSV 7 列（user_id/order_id/price/rebate/brokerage_type/is_close/created，price/rebate 分转元两位），"
							+ "**当前实现仅按 company_id 过滤（全公司佣金明细，distributor 恒 null）**，"
							+ "mobile/username/distributor_id/date_start/date_end/dIds 入 payload 但 CSV 查询未消费；"
							+ "total=0 或上传失败 → 静默无文件；成功写导出完成日志（type=popularizestatic）；GET 不触发 @ShopLog。"
							+ "@Activated(popularize.promoter.exportPopularizeStatic) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.exportPopularizeStatic")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：裸信封 {\"data\":{\"status\":true}}（任务已入队，无 code/msg）。"
								+ "业务失败：data.status_code=422「请选择【下载日期】开始结束时间」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizeStaticExportEnqueueSuccessEnvelopeDoc.class,
													PopularizeStaticExportEnqueueBizFailEnvelopeDoc.class,
													PopularizeStaticExportEnqueueActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-enqueued",
											summary = "导出任务已入队（裸 data 信封）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-date-range",
											summary = "日期范围缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择【下载日期】开始结束时间\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.exportPopularizeStatic】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；merchant 店铺查询/Redis 入队异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "会员手机号（query 非空白优先于 body；入 payload，**当前 CSV 查询未消费**）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "username", required = false,
			description = "会员用户名（query 非空白优先于 body；入 payload，当前 CSV 查询未消费）",
			schema = @Schema(type = "string"), example = "user2")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "店铺 ID（query 非空白优先于 body；入 payload，当前 CSV distributor 参数恒 null，未消费）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "date_start", required = true,
			description = "下载开始日期（**必填非空白**，query 优先 body 兜底；缺失 → 嵌入 422「请选择【下载日期】开始结束时间」；无格式校验；当前 CSV 查询未消费）",
			schema = @Schema(type = "string"), example = "2026-12-01")
	@Parameter(in = ParameterIn.QUERY, name = "date_end", required = true,
			description = "下载结束日期（必填非空白，规则同 date_start；当前 CSV 查询未消费）",
			schema = @Schema(type = "string"), example = "2026-12-04")
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "数据屏蔽开关（@DataPass 请求属性优先，属性缺失才取本 query；入 payload 但当前 CSV 服务未使用，不掩码）",
			schema = @Schema(type = "string"), example = "1")
	@DataPass
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "popularize.promoter.exportPopularizeStatic")
	@GetMapping(value = "/popularize/promoter/exportPopularizeStatic", name = "导出推广员业绩")
	public ResponseEntity<Map<String, Object>> exportPopularizeStatic(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(value = "username", required = false) String username,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdParam,
			@Parameter(hidden = true) @RequestParam(value = "date_start", required = false) String dateStartParam,
			@Parameter(hidden = true) @RequestParam(value = "date_end", required = false) String dateEndParam,
			@Parameter(hidden = true) @RequestParam(value = "x-datapass-block", required = false) String datapassBlockParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		long operatorId = readOperatorIdFromOperatorJwt(request);

		String resolvedMobile = mobile;
		if (!StringUtils.hasText(resolvedMobile == null ? "" : resolvedMobile.trim())) {
			if (body != null && body.get("mobile") != null) {
				resolvedMobile = String.valueOf(body.get("mobile")).trim();
			} else {
				resolvedMobile = null;
			}
		} else {
			resolvedMobile = resolvedMobile.trim();
		}

		String resolvedUsername = username;
		if (!StringUtils.hasText(resolvedUsername == null ? "" : resolvedUsername.trim())) {
			if (body != null && body.get("username") != null) {
				resolvedUsername = String.valueOf(body.get("username")).trim();
			} else {
				resolvedUsername = null;
			}
		} else {
			resolvedUsername = resolvedUsername.trim();
		}

		String resolvedDistributorIdRaw = distributorIdParam;
		if (!StringUtils.hasText(resolvedDistributorIdRaw == null ? "" : resolvedDistributorIdRaw.trim())) {
			if (body != null && body.get("distributor_id") != null) {
				String fromBody = String.valueOf(body.get("distributor_id")).trim();
				resolvedDistributorIdRaw = StringUtils.hasText(fromBody) ? fromBody : null;
			} else {
				resolvedDistributorIdRaw = null;
			}
		} else {
			resolvedDistributorIdRaw = resolvedDistributorIdRaw.trim();
		}

		String resolvedDateStart = dateStartParam;
		if (!StringUtils.hasText(resolvedDateStart == null ? "" : resolvedDateStart.trim())) {
			if (body != null && body.get("date_start") != null) {
				resolvedDateStart = String.valueOf(body.get("date_start")).trim();
			} else {
				resolvedDateStart = null;
			}
		} else {
			resolvedDateStart = resolvedDateStart.trim();
		}

		String resolvedDateEnd = dateEndParam;
		if (!StringUtils.hasText(resolvedDateEnd == null ? "" : resolvedDateEnd.trim())) {
			if (body != null && body.get("date_end") != null) {
				resolvedDateEnd = String.valueOf(body.get("date_end")).trim();
			} else {
				resolvedDateEnd = null;
			}
		} else {
			resolvedDateEnd = resolvedDateEnd.trim();
		}

		Object datapassAttr = request.getAttribute("x-datapass-block");
		if (datapassAttr == null) {
			datapassAttr = datapassBlockParam;
		}
		boolean datapassBlock = truthyDatapassBlock(datapassAttr);

		List<Long> dIdsForContext = null;
		String operatorType = readOperatorTypeFromOperatorJwt(request);
		if ("merchant".equalsIgnoreCase(operatorType.trim())) {
			long merchantIdForShops = readMerchantIdFromOperatorJwt(request);
			List<Long> fetched =
					merchantScopeDistributorIdsReadService.listDistributorIdsForMerchantShops(
							companyId, merchantIdForShops);
			if (!fetched.isEmpty()) {
				dIdsForContext = fetched;
			}
		}

		String dateStart = resolvedDateStart == null ? "" : resolvedDateStart.trim();
		String dateEnd = resolvedDateEnd == null ? "" : resolvedDateEnd.trim();
		if (!StringUtils.hasText(dateStart) || !StringUtils.hasText(dateEnd)) {
			throw new BadRequestException("请选择【下载日期】开始结束时间");
		}

		long merchantIdJwt = readMerchantIdFromOperatorJwt(request);
		log.info(
				"exportPopularizeStatic companyId={} hasMobile={} hasUsername={} hasDistributorId={} hasDateRange={} operatorType={} merchantId={} dIdsCount={}",
				companyId,
				StringUtils.hasText(resolvedMobile == null ? "" : resolvedMobile.trim()),
				StringUtils.hasText(resolvedUsername == null ? "" : resolvedUsername.trim()),
				StringUtils.hasText(resolvedDistributorIdRaw == null ? "" : resolvedDistributorIdRaw.trim()),
				true,
				operatorType,
				merchantIdJwt,
				dIdsForContext == null ? 0 : dIdsForContext.size());

		PopularizeStaticExportJobContext ctx =
				new PopularizeStaticExportJobContext(
						companyId,
						operatorId,
						merchantIdJwt,
						operatorType,
						resolvedMobile,
						resolvedUsername,
						resolvedDistributorIdRaw,
						dIdsForContext,
						dateStart,
						dateEnd,
						datapassBlock);
		promoterExportOrchestratorService.exportPopularizeStatic(ctx);
		return ResponseEntity.ok(Map.of("data", Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "推广员等级调整",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：user_id/grade_level 双通道（**query 非空白优先于 body**）——user_id 均空白/非数字/≤0 → 嵌入 422「参数错误」；"
							+ "**grade_level 无格式校验**：LeadingNumberParser 取前导数字段（^[+-]?\\d+，无前导数字/缺失→0），"
							+ "超 Long 范围取 Long.MAX/MIN，再 clamp 到 Integer.MAX/MIN 后直接存储（负数可存，不校验 1-3 档）。"
							+ "前置校验：按 user_id LIMIT 1 查推广员（**不带 company 条件**），查无 / is_promoter≠1 / company_id 不符 → 422「无效的推广员」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用（@Transactional）：UPDATE popularize_promoter SET grade_level WHERE user_id+company_id"
							+ "（影响行数 ≠1 → 422「更新失败」回滚）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(popularize.promoter.grade.put) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.grade.put",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "等级调整请求体（user_id/grade_level；query 同名非空白值优先）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizePromoterGradeBodyDoc.class),
											examples =
													@ExampleObject(name = "body", value = "{\"user_id\":2,\"grade_level\":\"2\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422（参数错误 / 无效的推广员 / 更新失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterGradeSuccessEnvelopeDoc.class,
													PopularizePromoterGradeBizFailEnvelopeDoc.class,
													PopularizePromoterGradeActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "等级调整成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-invalid",
											summary = "无效推广员（嵌入 422）",
											value = "{\"data\":{\"message\":\"无效的推广员\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "user_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.grade.put】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
			description = "会员用户 ID（**query 非空白优先于 body**；均空白/非数字/≤0 → 嵌入 422「参数错误」）",
			schema = @Schema(type = "string"), example = "2")
	@Parameter(in = ParameterIn.QUERY, name = "grade_level", required = false,
			description = "目标等级（query 非空白优先于 body；无校验：前导数字段解析，缺失/无前导数字→0，clamp 到 int 范围存储，负数可存）",
			schema = @Schema(type = "string"), example = "2")
	@Activated(routeAlias = "popularize.promoter.grade.put")
	@PutMapping(value = "/popularize/promoter/grade", name = "推广员等级调整")
	public ResponseEntity<ApiResult<Map<String, Object>>> updatePromoterGrade(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "user_id", required = false) String userIdParam,
			@Parameter(hidden = true) @RequestParam(value = "grade_level", required = false) String gradeLevelParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);

		String userIdResolved = userIdParam;
		if (!StringUtils.hasText(userIdResolved == null ? "" : userIdResolved.trim())) {
			if (body != null && body.get("user_id") != null) {
				userIdResolved = String.valueOf(body.get("user_id")).trim();
			} else {
				userIdResolved = null;
			}
		}

		String gradeLevelResolved = gradeLevelParam;
		if (!StringUtils.hasText(gradeLevelResolved == null ? "" : gradeLevelResolved.trim())) {
			if (body != null && body.get("grade_level") != null) {
				gradeLevelResolved = String.valueOf(body.get("grade_level")).trim();
			} else {
				gradeLevelResolved = null;
			}
		}

		promoterGradeLevelUpdateService.updatePromoterGrade(companyId, userIdResolved, gradeLevelResolved);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "禁用/激活推广员",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：user_id/active 双通道（**query 非空白优先于 body**）——user_id 均空白/非数字/≤0 → 嵌入 422「参数错误」；"
							+ "active 均缺失默认 \"true\"（激活），trim 严格 ==\"true\" → disabled=0，**其余任意值 → disabled=1（禁用）**。"
							+ "前置校验：按 user_id LIMIT 1 查推广员（**不带 company 条件**），查无 / is_promoter≠1 / company_id 不符 → 422「无效的推广员」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用（@Transactional）：UPDATE popularize_promoter SET disabled WHERE user_id+company_id"
							+ "（影响行数 ≠1 → 422「更新失败」回滚）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(popularize.promoter.disabled) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.disabled",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "禁用/激活请求体（user_id/active；query 同名非空白值优先）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizePromoterDisabledBodyDoc.class),
											examples = {
												@ExampleObject(name = "body-disable", value = "{\"user_id\":2,\"active\":\"false\"}"),
												@ExampleObject(name = "body-enable", value = "{\"user_id\":2,\"active\":\"true\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422（参数错误 / 无效的推广员 / 更新失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterDisabledSuccessEnvelopeDoc.class,
													PopularizePromoterDisabledBizFailEnvelopeDoc.class,
													PopularizePromoterDisabledActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "禁用/激活成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-invalid",
											summary = "无效推广员（嵌入 422）",
											value = "{\"data\":{\"message\":\"无效的推广员\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "user_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-update",
											summary = "UPDATE 影响行数 ≠1（嵌入 422，回滚）",
											value = "{\"data\":{\"message\":\"更新失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.disabled】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
			description = "会员用户 ID（**query 非空白优先于 body**；均空白/非数字/≤0 → 嵌入 422「参数错误」）",
			schema = @Schema(type = "string"), example = "2")
	@Parameter(in = ParameterIn.QUERY, name = "active", required = false,
			description = "激活开关（query 非空白优先于 body；均缺失默认 \"true\"；trim 严格 ==\"true\" → 激活 disabled=0，其余值 → 禁用 disabled=1）",
			schema = @Schema(type = "string"), example = "false")
	@Activated(routeAlias = "popularize.promoter.disabled")
	@PutMapping(value = "/popularize/promoter/disabled", name = "禁用/激活推广员")
	public ResponseEntity<ApiResult<Map<String, Object>>> updatePromoterDisabled(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "user_id", required = false) String userIdParam,
			@Parameter(hidden = true) @RequestParam(value = "active", required = false) String activeParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);

		String userIdResolved = userIdParam;
		if (!StringUtils.hasText(userIdResolved == null ? "" : userIdResolved.trim())) {
			if (body != null && body.get("user_id") != null) {
				userIdResolved = String.valueOf(body.get("user_id")).trim();
			} else {
				userIdResolved = null;
			}
		}

		String activeResolved = activeParam;
		if (!StringUtils.hasText(activeResolved == null ? "" : activeResolved.trim())) {
			if (body != null && body.get("active") != null) {
				activeResolved = String.valueOf(body.get("active")).trim();
			} else {
				activeResolved = "true";
			}
		}

		promoterDisabledService.updatePromoterDisabled(companyId, userIdResolved, activeResolved);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "调整推广员上下级关系",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：user_id/new_user_id 双通道（**query 非空白优先于 body**）——user_id 均空白/≤0 → 422「参数错误」，"
							+ "**非数字 → 422「当前不是推广员-」**；new_user_id 可选：空白或 0 → **顶级化**，非数字/<0 → 422「参数错误」。"
							+ "业务校验：user_id==new_user_id → 422「自己不能调到自己」；按 user_id LIMIT 1 查无 → 422「当前不是推广员-」；"
							+ "company 不符 → 422「无效的推广员」。换绑（new_user_id>0）：新上级祖先链上溯 ≤100 层含本人 → 422「不能移动到下级」；"
							+ "新上级查无 → 422「无效的上级！」；新上级 company 不符 → 422「无效的上级。」；"
							+ "**被调整者本人 disabled≠0 → 422「无效的上级-」（当前实现检查 userInfo 而非新上级）**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用（@Transactional）：换绑 UPDATE pid=新上级记录 id、pmobile=新上级存储手机号、pname=新上级 promoter_name"
							+ "（WHERE user_id，不带 company 条件）；顶级化 UPDATE pid/pmobile/pname=NULL（幂等）；影响 0 行 → 422「更新失败」回滚；"
							+ "随后异步等级升级 Job 入队（换绑：新上级/本会员/旧 pid>0；顶级化：本会员/旧 pid>0）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(popularize.promoter.remove) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.remove",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "调整上下级请求体（user_id/new_user_id；query 同名非空白值优先；new_user_id 缺省顶级化）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizePromoterRemoveBodyDoc.class),
											examples = {
												@ExampleObject(name = "body-rebind", value = "{\"user_id\":2,\"new_user_id\":1}"),
												@ExampleObject(name = "body-top-level", value = "{\"user_id\":2}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（换绑/顶级化同形）。"
								+ "业务失败：data.status_code=422（参数错误 / 当前不是推广员- / 自己不能调到自己 / 无效的推广员 /"
								+ " 不能移动到下级 / 无效的上级！ / 无效的上级。 / 无效的上级- / 更新失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterRemoveSuccessEnvelopeDoc.class,
													PopularizePromoterRemoveBizFailEnvelopeDoc.class,
													PopularizePromoterRemoveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "调整成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-cycle",
											summary = "移动到下级（嵌入 422）",
											value = "{\"data\":{\"message\":\"不能移动到下级\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-promoter",
											summary = "非推广员（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前不是推广员-\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.remove】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
			description = "被调整推广员的会员用户 ID（**query 非空白优先于 body**；均空白/≤0 → 嵌入 422「参数错误」；非数字 → 嵌入 422「当前不是推广员-」）",
			schema = @Schema(type = "string"), example = "2")
	@Parameter(in = ParameterIn.QUERY, name = "new_user_id", required = false,
			description = "新上级的会员用户 ID（可选；query 非空白优先于 body；空白或 0 → 顶级化 pid/pmobile/pname=NULL；非数字/<0 → 嵌入 422「参数错误」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "popularize.promoter.remove")
	@PutMapping(value = "/popularize/promoter/remove", name = "调整推广员上下级关系")
	public ResponseEntity<ApiResult<Map<String, Object>>> updatePromoterRemove(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "user_id", required = false) String userIdParam,
			@Parameter(hidden = true) @RequestParam(value = "new_user_id", required = false) String newUserIdParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);

		String userIdResolved = userIdParam;
		if (!StringUtils.hasText(userIdResolved == null ? "" : userIdResolved.trim())) {
			if (body != null && body.get("user_id") != null) {
				userIdResolved = String.valueOf(body.get("user_id")).trim();
			} else {
				userIdResolved = null;
			}
		} else {
			userIdResolved = userIdResolved.trim();
		}

		String newUserIdMerged = newUserIdParam;
		if (!StringUtils.hasText(newUserIdParam == null ? "" : newUserIdParam.trim())) {
			if (body != null && body.get("new_user_id") != null) {
				newUserIdMerged = String.valueOf(body.get("new_user_id")).trim();
			} else {
				newUserIdMerged = null;
			}
		} else {
			newUserIdMerged = newUserIdParam.trim();
		}

		if (!StringUtils.hasText(userIdResolved == null ? "" : userIdResolved.trim())) {
			throw new BadRequestException("参数错误");
		}
		long userId = parseRequiredUserIdForPromoterRemove(userIdResolved.trim());
		long newUserId = parseOptionalNewUserIdForRemove(newUserIdMerged == null ? "" : newUserIdMerged);

		promoterRelRemoveService.relRemove(companyId, userId, newUserId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static long parseRequiredUserIdForPromoterRemove(String trimmed) {
		try {
			long v = Long.parseLong(trimmed);
			if (v <= 0L) {
				throw new BadRequestException("参数错误");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new ResourceException("当前不是推广员-");
		}
	}

	private static long parseOptionalNewUserIdForRemove(String merged) {
		String t = merged == null ? "" : merged.trim();
		if (!StringUtils.hasText(t)) {
			return 0L;
		}
		try {
			long v = Long.parseLong(t);
			if (v < 0L) {
				throw new BadRequestException("参数错误");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("参数错误");
		}
	}

	@Operation(
			summary = "对推广员的店铺状态进行更新",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：user_id/status/reason 双通道（**query 非空白优先于 body**）——user_id 均空白/非数字/≤0 → 422「参数错误」；"
							+ "status 均缺失默认 \"0\"，LeadingNumberParser 前导数字解析 clamp int 存储（**不校验 0-4 枚举**；语义 0 未开店 1 已开店 2 申请中 3 禁用 4 审核拒绝）；"
							+ "reason 可选，trim 后非空白才更新 reason 列。"
							+ "前置校验：company_id+user_id+is_promoter=1+disabled=0 LIMIT 1 查无 → 422「当前推广员无权限」。"
							+ "**status==2 且当前 shop_status==1 → 直接成功不写库**（已开店不可回到申请中）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用（@Transactional）：UPDATE popularize_promoter SET shop_status（reason 非空白时一并 SET）WHERE id"
							+ "（影响行数不校验）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(popularize.promoter.shop.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.shop.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "店铺状态更新请求体（user_id/status/reason；query 同名非空白值优先）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizePromoterShopBodyDoc.class),
											examples = {
												@ExampleObject(name = "body-approve", value = "{\"user_id\":2,\"status\":\"1\"}"),
												@ExampleObject(name = "body-reject", value = "{\"user_id\":2,\"status\":\"4\",\"reason\":\"资料不全\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（含 status=2 且已开店的无操作成功）。"
								+ "业务失败：data.status_code=422（参数错误 / 当前推广员无权限）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterShopSuccessEnvelopeDoc.class,
													PopularizePromoterShopBizFailEnvelopeDoc.class,
													PopularizePromoterShopActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-no-permission",
											summary = "推广员查无/被禁用（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前推广员无权限\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "user_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.shop.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
			description = "推广员的会员用户 ID（**query 非空白优先于 body**；均空白/非数字/≤0 → 嵌入 422「参数错误」）",
			schema = @Schema(type = "string"), example = "2")
	@Parameter(in = ParameterIn.QUERY, name = "status", required = false,
			description = "目标开店状态（query 非空白优先于 body；均缺失默认 0；前导数字解析 clamp int，不校验枚举；0 未开店 1 已开店 2 申请中 3 禁用 4 审核拒绝）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "reason", required = false,
			description = "审核拒绝原因（可选；query 非空白优先，否则 body 非 null 即取；trim 后非空白才更新 reason 列）",
			schema = @Schema(type = "string"), example = "资料不全")
	@Activated(routeAlias = "popularize.promoter.shop.update")
	@PutMapping(value = "/popularize/promoter/shop", name = "对推广员的店铺状态进行更新")
	public ResponseEntity<ApiResult<Map<String, Object>>> updatePromoterShop(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "user_id", required = false) String userIdParam,
			@Parameter(hidden = true) @RequestParam(value = "status", required = false) String statusParam,
			@Parameter(hidden = true) @RequestParam(value = "reason", required = false) String reasonParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);

		String userIdResolved = userIdParam;
		if (!StringUtils.hasText(userIdResolved == null ? "" : userIdResolved.trim())) {
			if (body != null && body.get("user_id") != null) {
				userIdResolved = String.valueOf(body.get("user_id")).trim();
			} else {
				userIdResolved = null;
			}
		}

		String statusResolved = statusParam;
		if (!StringUtils.hasText(statusResolved == null ? "" : statusResolved.trim())) {
			if (body != null && body.get("status") != null) {
				statusResolved = String.valueOf(body.get("status")).trim();
			} else {
				statusResolved = "0";
			}
		}

		String reasonResolved = null;
		if (StringUtils.hasText(reasonParam == null ? "" : reasonParam.trim())) {
			reasonResolved = reasonParam.trim();
		} else if (body != null && body.get("reason") != null) {
			reasonResolved = String.valueOf(body.get("reason")).trim();
		}

		promoterShopStatusUpdateService.updatePromoterShop(
				companyId, userIdResolved, statusResolved, reasonResolved);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "获取推广员一级身份列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "方法级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 2 query：page/pageSize（缺省 1/20；**空白/非整数/<1 不报错，直接返回 total_count=0、list=[]**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Long）/list（行恒 26 键，"
							+ "Promoter 全字段 + mobile 会员摘要 + identity_name 身份名，见 PopularizePromoterFirstIdentityRow）。"
							+ "过滤 company_id + is_subordinates=1 + is_promoter=1 + disabled=0；**DB 分页**（MP selectPage，无显式排序）。"
							+ "副作用：无（只读 + 会员摘要/身份名批量 lookup）；GET 不触发 @ShopLog；方法有 @DataPass 但本方法不做响应掩码。"
							+ "@Activated(popularize.promoter.firstidentitylist) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.firstidentitylist")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行恒 26 键）；"
								+ "分页参数非法同样返回成功空列表（total_count=0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。本方法自身无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterFirstIdentityListSuccessEnvelopeDoc.class,
													PopularizePromoterFirstIdentityListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一级身份列表（行恒 26 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1,\"company_id\":1,\"user_id\":2,\"identity_id\":0,\"is_subordinates\":1,"
															+ "\"pid\":null,\"pmobile\":\"\",\"pname\":\"\",\"shop_name\":\"\",\"alipay_name\":\"\","
															+ "\"brief\":\"\",\"shop_pic\":\"\",\"alipay_account\":\"\",\"grade_level\":1,"
															+ "\"is_promoter\":1,\"shop_status\":0,\"reason\":\"\",\"disabled\":0,\"is_buy\":0,"
															+ "\"promoter_name\":\"\",\"regions_id\":\"\",\"address\":\"\",\"created\":1700000000,"
															+ "\"updated\":null,\"mobile\":\"13800138000\",\"identity_name\":\"\"}]}}"),
									@ExampleObject(
											name = "success-empty-or-invalid-page",
											summary = "无数据或分页参数非法（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.firstidentitylist】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 查询异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1；空白/非整数/<1 → 不报错，返回 total_count=0、list=[]；DB 分页）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（缺省 20；非法处理同 page）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@DataPass
	@Activated(routeAlias = "popularize.promoter.firstidentitylist")
	@GetMapping(value = "/popularize/promoter/firstidentitylist", name = "获取推广员一级身份列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getFirstIdentityPromoter(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "20") String pageSizeRaw) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		int[] pagination = parseFirstIdentityListPaginationOrNull(pageRaw, pageSizeRaw);
		if (pagination == null) {
			return ResponseEntity.ok(
					ApiResult.ok(Map.of("total_count", 0L, "list", Collections.emptyList())));
		}
		Map<String, Object> data =
				promoterFirstIdentityListService.getFirstIdentityPromoter(
						companyId, pagination[0], pagination[1]);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "调整会员上级关系",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001；**本方法在参数校验之后才读取**）。"
							+ "入参：user_id/new_user_id 双通道（**query 非空白优先于 body**）——user_id 均空白/非数字/<1 → 422「会员ID错误」；"
							+ "new_user_id 同规则 → 422「推广员ID错误」。"
							+ "业务校验顺序：user_id==new_user_id → 422「自己不能调到自己」；会员查无 promoter 行或 pid 空/≤0 → 422「当前不支持调整」；"
							+ "is_promoter 非 null 且 ≠0 → 422「当前已经是推广员」（**仅可调整非推广员的会员**）；"
							+ "新上级查无 / company_id 不符 / is_promoter 空或 0 / disabled≠0 → 422「无效的上级」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用（**无 @Transactional**）：UPDATE popularize_promoter SET pid=新上级推广员记录 id、pmobile=新上级存储手机号"
							+ " WHERE user_id（不带 company 条件；影响 0 行 → 422「更新失败」）；"
							+ "随后异步等级升级 Job 入队 ×3（新上级/本会员/旧上级 pid，userId≤0 跳过）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(popularize.promoter.member.remove) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "popularize.promoter.member.remove",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "调整会员上级请求体（user_id/new_user_id；query 同名非空白值优先）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PopularizePromoterMemberRemoveBodyDoc.class),
											examples =
													@ExampleObject(name = "body", value = "{\"user_id\":3,\"new_user_id\":2}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422（会员ID错误 / 推广员ID错误 / 自己不能调到自己 / 当前不支持调整 /"
								+ " 当前已经是推广员 / 无效的上级 / 更新失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PopularizePromoterMemberRemoveSuccessEnvelopeDoc.class,
													PopularizePromoterMemberRemoveBizFailEnvelopeDoc.class,
													PopularizePromoterMemberRemoveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "调整成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-already-promoter",
											summary = "目标已是推广员（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前已经是推广员\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-self",
											summary = "自己调自己（嵌入 422）",
											value = "{\"data\":{\"message\":\"自己不能调到自己\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-invalid-parent",
											summary = "新上级无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"无效的上级\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【popularize.promoter.member.remove】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常/入队异常未捕获也走此形态（无事务）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
			description = "被调整会员的用户 ID（**query 非空白优先于 body**；均空白/非数字/<1 → 嵌入 422「会员ID错误」；须为非推广员且已有上级）",
			schema = @Schema(type = "string"), example = "3")
	@Parameter(in = ParameterIn.QUERY, name = "new_user_id", required = false,
			description = "新上级推广员的会员用户 ID（query 非空白优先于 body；均空白/非数字/<1 → 嵌入 422「推广员ID错误」；不能等于 user_id）",
			schema = @Schema(type = "string"), example = "2")
	@Activated(routeAlias = "popularize.promoter.member.remove")
	@PutMapping(value = "/popularize/promoter/member/remove", name = "调整会员上级关系")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateMemberPromoterRemove(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "user_id", required = false) String userIdParam,
			@Parameter(hidden = true) @RequestParam(value = "new_user_id", required = false) String newUserIdParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		String userResolved = userIdParam;
		if (!StringUtils.hasText(userResolved == null ? "" : userResolved.trim())) {
			if (body != null && body.get("user_id") != null) {
				userResolved = String.valueOf(body.get("user_id")).trim();
			} else {
				userResolved = null;
			}
		} else {
			userResolved = userResolved.trim();
		}

		String newUserResolved = newUserIdParam;
		if (!StringUtils.hasText(newUserResolved == null ? "" : newUserResolved.trim())) {
			if (body != null && body.get("new_user_id") != null) {
				newUserResolved = String.valueOf(body.get("new_user_id")).trim();
			} else {
				newUserResolved = null;
			}
		} else {
			newUserResolved = newUserResolved.trim();
		}

		if (!StringUtils.hasText(userResolved == null ? "" : userResolved.trim())) {
			throw new BadRequestException("会员ID错误");
		}
		long userId = parseStrictPositiveLongForMemberRemove(userResolved.trim(), "会员ID错误");
		if (!StringUtils.hasText(newUserResolved == null ? "" : newUserResolved.trim())) {
			throw new BadRequestException("推广员ID错误");
		}
		long newUserId = parseStrictPositiveLongForMemberRemove(newUserResolved.trim(), "推广员ID错误");

		long companyId = readCompanyIdFromOperatorJwt(request);
		promoterMemberRelRemoveService.updateMemberPromoterRemove(companyId, userId, newUserId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static long parseStrictPositiveLongForMemberRemove(String trimmed, String errorMessage) {
		try {
			long v = Long.parseLong(trimmed);
			if (v < 1L) {
				throw new BadRequestException(errorMessage);
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException(errorMessage);
		}
	}
}
