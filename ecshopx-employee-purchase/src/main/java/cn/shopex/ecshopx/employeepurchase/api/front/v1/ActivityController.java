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

package cn.shopex.ecshopx.employeepurchase.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.employeepurchase.service.passphrase.PassphraseBehaviorReportService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityItemDetailService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityItemListService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityItemsCategoryRedisService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityListService;
import cn.shopex.ecshopx.employeepurchase.service.FrontActivityDetailService;
import cn.shopex.ecshopx.employeepurchase.service.InternalSaleEligibilityService;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeActivityListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeBehaviorReportBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeBehaviorReportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeBehaviorReportFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeBehavior429OuterEnvelopeDoc;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeActivityListFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeActivityParam400EnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeActivityDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeActivityBizFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeActivityItemDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeActivityItemsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeInternalSaleEligibilitySuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeIsOpenSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeActivityCategorySuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontServerErrorEnvelopeDoc;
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

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-内购活动", description = "内购活动列表/详情/商品/口令行为（employee-purchase activity front）")
@RestController("employeepurchaseActivityFrontV1")
@RequestMapping("/api/v1/h5app")
public class ActivityController {

	private final H5BearerJwtClaimsService h5BearerJwtClaimsService;
	private final EmployeePurchaseActivityListService employeePurchaseActivityListService;
	private final EmployeePurchaseActivityItemDetailService employeePurchaseActivityItemDetailService;
	private final EmployeePurchaseActivityItemListService employeePurchaseActivityItemListService;
	private final EmployeePurchaseActivityItemsCategoryRedisService
			employeePurchaseActivityItemsCategoryRedisService;
	private final CompanysActivationService companysActivationService;
	private final PassphraseBehaviorReportService passphraseBehaviorReportService;
	private final InternalSaleEligibilityService internalSaleEligibilityService;
	private final FrontActivityDetailService frontActivityDetailService;

	public ActivityController(
			H5BearerJwtClaimsService h5BearerJwtClaimsService,
			EmployeePurchaseActivityListService employeePurchaseActivityListService,
			EmployeePurchaseActivityItemDetailService employeePurchaseActivityItemDetailService,
			EmployeePurchaseActivityItemListService employeePurchaseActivityItemListService,
			EmployeePurchaseActivityItemsCategoryRedisService
					employeePurchaseActivityItemsCategoryRedisService,
			CompanysActivationService companysActivationService,
			PassphraseBehaviorReportService passphraseBehaviorReportService,
			InternalSaleEligibilityService internalSaleEligibilityService,
			FrontActivityDetailService frontActivityDetailService) {
		this.h5BearerJwtClaimsService = h5BearerJwtClaimsService;
		this.employeePurchaseActivityListService = employeePurchaseActivityListService;
		this.employeePurchaseActivityItemDetailService = employeePurchaseActivityItemDetailService;
		this.employeePurchaseActivityItemListService = employeePurchaseActivityItemListService;
		this.employeePurchaseActivityItemsCategoryRedisService =
				employeePurchaseActivityItemsCategoryRedisService;
		this.companysActivationService = companysActivationService;
		this.passphraseBehaviorReportService = passphraseBehaviorReportService;
		this.internalSaleEligibilityService = internalSaleEligibilityService;
		this.frontActivityDetailService = frontActivityDetailService;
	}

	@Operation(
			summary = "上报口令活动行为",
			description =
					"鉴权面 front 公开（**方法级 @FrontNoAuth 覆盖类级 @FrontAuth**，security=[]）：**可选登录**——有效 JWT "
					+ "且 disabled → 真实 401 401002；有效 JWT 覆写 company_id/user_id；无 JWT 匿名（company_id 取 H5"
					+ "_COMPANY_ID 属性 putIfAbsent，缺失 → 422 公司ID必填）。双通道 body putAll + query putIfAbsent（"
					+ "body 优先）；client_ip 服务端兜底（XFF 首段）。behavior_type 必填 scan/passphrase_verify（其他 → 42"
					+ "2）。**限流（ECX-10917）**：同主体（u{id}/v{visitor_key}/ip）同活动企业 60 秒 >10 次 → **真实 HTTP 42"
					+ "9 Dingo {data:{message:操作过于频繁，请稍后再试,status_code:429}}**（计数先增）。活动不存在/企业不参与 → 422。"
					+ "scan → 写扫码日志返回 {behavior_type,status:true,log_id}；passphrase_verify → 口令必填（passp"
					+ "hrase_code 优先 code 兜底）、恒时比较匹配、**不匹配也 200 verified=false 照写日志**；匹配且登录 → markVerif"
					+ "ied Redis（至员工购结束）。副作用：行为日志 INSERT + 限流计数 + 验证态 Redis。",
			operationId = "h5app.wxapp.employeepurchase.activity.behavior_report",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "JSON body 可选（required=false）；body 优先 query 兜底；键见 schema",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EmployeeBehaviorReportBodyDoc.class),
											examples = {
													@ExampleObject(
															name = "scan-body",
															value = "{\"behavior_type\":\"scan\",\"activity_id\":\"5\",\"enterprise_id\":\"2\",\"visitor_key\":\"v-abc123\"}"),
													@ExampleObject(
															name = "verify-body",
															value = "{\"behavior_type\":\"passphrase_verify\",\"activity_id\":\"5\",\"enterprise_id\":\"2\",\"passphrase_code\":\"AB12CD34\"}")
											})))
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 二态（scan {behavior_type,status,log_id} / verify {behavior_type,verified,log_id}，不匹配 verified=false 仍 200）。业务失败：data.status_code=422（behavior_type 须为 scan 或 passphrase_verify / 公司ID必填 / 口令必填 / 活动不存在 / 企业不参与该活动）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeBehaviorReportSuccessEnvelopeDoc.class,
													EmployeeBehaviorReportFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-scan",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"behavior_type\":\"scan\",\"status\":true,"
											+ "\"log_id\":100}}"),
									@ExampleObject(
											name = "success-verified",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"behavior_type\":\"passphrase_verify\",\"ve"
											+ "rified\":true,\"log_id\":101}}"),
									@ExampleObject(
											name = "success-not-matched",
											summary = "口令不匹配（仍 200）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"behavior_type\":\"passphrase_verify\",\"ve"
											+ "rified\":false,\"log_id\":102}}"),
									@ExampleObject(
											name = "fail-behavior",
											summary = "behavior_type 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"behavior_type 须为 scan 或 passphrase_verify\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（仅携带 JWT 且 claims.disabled）：Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}；匿名不触发。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled-401",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "429",
				description =
						"真实 HTTP 429（**Dingo dingoStyleErrorHttp，无 code 键**）：60 秒窗口同主体 >10 次 → {data:{message:操作过于频繁，请稍后再试,status_code:429}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeBehavior429OuterEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "rate-limited",
												value = "{\"data\":{\"message\":\"操作过于频繁，请稍后再试\",\"status_code\":429}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontNoAuth
	@PostMapping("/wxapp/employeepurchase/activity/behavior-report")
	public ResponseEntity<ApiResult<Map<String, Object>>> reportActivityBehavior(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeBehaviorReportInput(request, body);
		var claimsOpt = h5BearerJwtClaimsService.verifyAndExtractClaims(request);
		if (claimsOpt.isPresent()) {
			Map<String, Object> claims = claimsOpt.get();
			if (isAccountDisabled(claims.get("disabled"))) {
				throw new UnauthorizedException("该账号已被禁用.");
			}
			merged.put("company_id", claims.get("company_id"));
			merged.put("user_id", resolveH5UserId(request, claims, merged));
		} else {
			Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
			if (companyAttr != null) {
				merged.putIfAbsent("company_id", companyAttr);
			}
		}
		// ECX-10917：未登录且无 visitor_key 时以 IP 作为限流主体
		merged.putIfAbsent("client_ip", clientIp(request));
		Map<String, Object> data = passphraseBehaviorReportService.report(merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}

	@Operation(
			summary = "查询内购应用开关",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；**方法体不读 JWT/claims**（无方法内 401 面）。"
					+ "无入参。data 恒 1 键 is_open：CompanysActivationService.getApplications 当前为固定启用映射（employee_purchase=true）→ **恒 true**；控制器保留缺键 false / Boolean.parseBoolean 兜底。只读无副作用。",
			operationId = "h5app.wxapp.employeepurchase.is.open")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data={is_open:true}（当前实现恒 true）。本方法无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeIsOpenSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":true}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器）：JWT 缺失/非法 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/employeepurchase/is_open")
	public ResponseEntity<ApiResult<Map<String, Object>>> isOpen() {
		Map<String, Object> applications = companysActivationService.getApplications();
		Object raw = applications.get("employee_purchase");
		boolean open;
		if (raw == null) {
			open = false;
		} else if (raw instanceof Boolean b) {
			open = b.booleanValue();
		} else {
			open = Boolean.parseBoolean(raw.toString().trim());
		}
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("is_open", open);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "查询内购资格",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）+ 方法内 verify 失败/company_id/user_id 缺陷 → 真实 401 401001；claims.disabled → 真实 401 401002。"
					+ "activity_id/enterprise_id 必填正 Long（缺失/非数字/≤0 → 嵌入 422 活动ID必填/企业ID必填）；活动不存在 → 422 活动不存在；企业不在活动 CSV → 422 企业不参与该活动。"
					+ "data 恒 2 键：internal_sale_eligible（0/1）+ eligible_as（employee=在企员工 disabled=false 优先；relative=该活动亲友 disabled=false；none=皆非）。"
					+ "**不校验活动 status/时间窗**。只读无副作用。",
			operationId = "h5app.wxapp.employeepurchase.internal.sale.eligibility",
			parameters = {
				@Parameter(name = "activity_id", in = ParameterIn.QUERY, required = true,
						description = "活动 id（必填正 Long；不存在 → 嵌入 422 活动不存在）", example = "5", schema = @Schema(type = "string")),
				@Parameter(name = "enterprise_id", in = ParameterIn.QUERY, required = true,
						description = "企业 id（必填正 Long；不参与该活动 → 嵌入 422）", example = "2", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={internal_sale_eligible,eligible_as}。业务失败：HTTP 200 嵌入 422 {data:{message,status_code}}（活动ID必填/企业ID必填/活动不存在/企业不参与该活动，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeInternalSaleEligibilitySuccessEnvelopeDoc.class,
													EmployeeActivityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-employee",
											summary = "在企员工",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"internal_sale_eligible\":1,\"eligible_as\":\"employee\"}}"),
									@ExampleObject(
											name = "success-none",
											summary = "非员工非亲友",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"internal_sale_eligible\":0,\"eligible_as\":\"none\"}}"),
									@ExampleObject(
											name = "fail-enterprise",
											summary = "企业不参与该活动（嵌入 422）",
											value = "{\"data\":{\"message\":\"企业不参与该活动\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify/company_id/user_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/employeepurchase/internal-sale-eligibility")
	public ResponseEntity<ApiResult<Map<String, Object>>> getInternalSaleEligibility(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) String activityIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "enterprise_id", required = false) String enterpriseIdRaw) {
		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long companyId = parseCompanyIdFromClaims(claims);
		long userId = parseUserIdFromClaims(claims);
		long activityId = parseItemDetailRequiredPositiveQuery(activityIdRaw, "活动ID必填");
		long enterpriseId = parseItemDetailRequiredPositiveQuery(enterpriseIdRaw, "企业ID必填");

		Map<String, Object> data =
				internalSaleEligibilityService.getInternalSaleEligibility(
						companyId, userId, activityId, enterpriseId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取内购活动详情",
			description =
					"鉴权面公开：方法级 @FrontNoAuth 覆盖类级 @FrontAuth（security=[]，无 401/403 面；方法不读 JWT）。"
					+ "activity_id/company_id 均必填正 Long（trim 后 Long.parseLong；缺失/非数字/≤0 → ResourceException"
					+ "，类级 DINGO → HTTP 200 嵌入 422：活动ID必填/公司ID必填）。按 company_id+activity_id 精确查活动（L"
					+ "IMIT 1），不存在 → 嵌入 422 活动不存在。data 9 固定键：activity_id（String.valueOf 字符串化）/name"
					+ "/title/pages_template_id（null→0）/share_pic/pic（DB 原样可 null）/purchase_mode（cash/prepaid_"
					+ "point，旧活动可 null）/purchase_mode_desc（现金/预充点数/空串）/if_relative_join（prepaid_point 恒"
					+ " 0，否则 0/1）。不校验活动 status/时间窗/企业参与。只读，无副作用。",
			operationId = "h5app.wxapp.employeepurchase.activity.detail",
			parameters = {
				@Parameter(name = "activity_id", in = ParameterIn.QUERY, required = true,
						description = "活动 id（必填正 Long；缺失/非数字/≤0 → 嵌入 422 活动ID必填）", example = "5", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY, required = true,
						description = "公司 id（必填正 Long；缺失/非数字/≤0 → 嵌入 422 公司ID必填）", example = "11", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=9 固定键详情。业务失败：HTTP 200 嵌入 422 {data:{message,status_code}}（活动ID必填/公司ID必填/活动不存在，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeActivityDetailSuccessEnvelopeDoc.class,
													EmployeeActivityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":\"5\",\"name\":\"员工内购节\",\"title\":\"内购专场\",\"pages_template_id\":0,\"share_pic\":\"\",\"pic\":\"\",\"purchase_mode\":\"cash\",\"purchase_mode_desc\":\"现金\",\"if_relative_join\":1}}"),
									@ExampleObject(
											name = "fail-missing-activity",
											summary = "activity_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "活动不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping("/wxapp/employeepurchase/activity/detail")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityDetail(
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) String activityIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "company_id", required = false) String companyIdRaw) {
		long activityId = parseItemDetailRequiredPositiveQuery(activityIdRaw, "活动ID必填");
		long companyId = parseItemDetailRequiredPositiveQuery(companyIdRaw, "公司ID必填");
		Map<String, Object> data = frontActivityDetailService.getActivityDetail(companyId, activityId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取用户内购活动列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；方法内 ve"
					+ "rify 失败/company_id/user_id 缺陷 → 401；claims.disabled → 真实 401 401002。**enterprise"
					+ "_id≤0 → 直接 total_count 为字符串 0 的空列表**。activity_name LIKE / activity_id 精确 / statu"
					+ "s 逗号多值（白名单 not_started/warm_up/ongoing/pending/cancel/over，非法 → 嵌入 422 status 参数"
					+ "不合法；**有 status 过滤时全量取回内存过滤再分页**）。page 缺省 1（<1 归一）、pageSize 缺省 20（≤0 → 20）。行=员工/亲"
					+ "友 UNION 33 列 + status_desc/passphrase_user_verified（display_time ASC；status 按时间窗"
					+ "改写六态；is_discount_description_enabled 归一字符串 true/false；price_display_config JSON "
					+ "解码）；need_aggregate 非空 → 每行附 fee 三元组（口令/共享额度逻辑同 activitydata）。只读（口令验证态读 Redis）。",
			operationId = "h5app.wxapp.employeepurchase.activities",
			parameters = {
				@Parameter(name = "activity_name", in = ParameterIn.QUERY,
						description = "活动名 LIKE 模糊", example = "内购", schema = @Schema(type = "string")),
				@Parameter(name = "enterprise_id", in = ParameterIn.QUERY,
						description = "企业 id（≤0 → total_count 字符串 0 空列表）", example = "2", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "need_aggregate", in = ParameterIn.QUERY,
						description = "非空 → 每行附 fee 额度三元组", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "activity_id", in = ParameterIn.QUERY,
						description = "活动 id 精确过滤（Long；非数字 → Spring 类型转换失败）", example = "5", schema = @Schema(type = "integer")),
				@Parameter(name = "status", in = ParameterIn.QUERY,
						description = "展示态逗号多值（not_started/warm_up/ongoing/pending/cancel/over；非法 → 422）", example = "ongoing", schema = @Schema(type = "string")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（缺省 1；<1 归一 1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（缺省 20；≤0 → 20）", example = "20", schema = @Schema(type = "integer", defaultValue = "20"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行 35 键 + 条件 fee；example 节选，完整键集见 EmployeeActivityListRow）。业务失败：data.status_code=422（status 参数不合法）或 400（参数错误，防御性）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeActivityListSuccessEnvelopeDoc.class,
													EmployeeActivityListFailEnvelopeDoc.class,
													EmployeeActivityParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行节选 + fee）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":5,\"comp"
											+ "any_id\":11,\"name\":\"员工内购节\",\"title\":\"内购专场\",\"display_time\":1767225600,\"employee"
											+ "_begin_time\":1767225600,\"employee_end_time\":1767830400,\"employee_limitfee\":100000,"
											+ "\"invite_limit\":3,\"status\":\"ongoing\",\"status_desc\":\"进行中\",\"is_discount_descript"
											+ "ion_enabled\":\"false\",\"is_passphrase_enabled\":0,\"passphrase_user_verified\":0,\"pur"
											+ "chase_mode\":\"cash\",\"enterprise_id\":2,\"user_id\":101,\"is_employee\":1,\"is_relativ"
											+ "e\":0,\"rel_enterprise\":\"示例企业\",\"auth_type\":\"mobile\",\"fee\":{\"limit_fee\":100000"
											+ ",\"aggregate_fee\":20000,\"left_fee\":80000}}]}}"),
									@ExampleObject(
											name = "success-no-enterprise",
											summary = "enterprise_id≤0（total_count 字符串 0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":\"0\",\"list\":[]}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "status 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"status 参数不合法\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify/company_id/user_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/employeepurchase/activities")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "activity_name", required = false) String activityName,
			@Parameter(hidden = true) @RequestParam(value = "enterprise_id", required = false, defaultValue = "0")
					String enterpriseIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "need_aggregate", required = false) String needAggregate,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) Long activityId,
			@Parameter(hidden = true) @RequestParam(value = "status", required = false) String status,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "20") int pageSize) {
		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long companyId = parseCompanyIdFromClaims(claims);
		long userId = parseUserIdFromClaims(claims);
		long enterpriseId = parseLongFlexible(enterpriseIdRaw, 0L);

		Map<String, Object> payload =
				employeePurchaseActivityListService.getActivityList(
						companyId,
						userId,
						activityName,
						enterpriseId,
						needAggregate,
						activityId,
						status,
						page,
						pageSize);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "获取内购活动商品列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）+ 方法内 verify 失败/company_id/user_id 缺陷 → 真实 401 401001；claims.disabled → 真实 401 401002。"
					+ "activity_id 必填正 Long（缺失/非数字/≤0 → 嵌入 422 活动ID必填）；活动不存在不报错（total_count 0、purchase_mode null）。"
					+ "**category/cat_id 被接收但忽略**（H5 不做销售分类过滤）；distributor_id 仅作 >0 可见性开关（JOIN distribution_distributor_items is_can_sale=1；不做分销库存覆写），否则 goods approve_status IN (onsale,only_show)；恒 shelf_status=1。"
					+ "main_cat_id 主类目过滤（0/空忽略；三级取自身、二级取子级、一级 path LIKE 展开，无子级 → IN(-1) 空结果）；item_name LIKE / item_bn 精确 / keywords 名称或编号 LIKE（trim 后空串或 0 忽略）。"
					+ "goodsSort：1 销量降序 / 2 活动价降序 / 3 活动价升序 / 其余含缺省 sort 降序（均次级 item_id DESC）；SPU 分页 goods_id DESC。"
					+ "page/pageSize 为原生 int（缺省 1/20；非数字 → Spring 类型转换失败；**无 <1 归一**，page=0 产生负偏移 SQL 异常 → 500）。"
					+ "data：total_count（COUNT DISTINCT goods_id）+ purchase_mode（活动行原样，可 null）+ list（按 goods_id 聚合主行=SQL 22 列，pics JSON 解码；nospec false/0 → 条件 spec_items〔基础 22 键拷贝〕与 total_item_spec）。只读。",
			operationId = "h5app.wxapp.employeepurchase.activity.items",
			parameters = {
				@Parameter(name = "activity_id", in = ParameterIn.QUERY, required = true,
						description = "活动 id（必填正 Long；缺失/非数字/≤0 → 嵌入 422 活动ID必填）", example = "5", schema = @Schema(type = "string")),
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（原生 int；缺省 1；无 <1 归一，0/负数 → 负偏移 SQL 异常 500）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页 SPU 数（原生 int；缺省 20；无 ≤0 归一）", example = "20", schema = @Schema(type = "integer", defaultValue = "20")),
				@Parameter(name = "main_cat_id", in = ParameterIn.QUERY,
						description = "主类目 id（0/空忽略；按层级展开子类目 IN 过滤）", example = "10", schema = @Schema(type = "integer")),
				@Parameter(name = "category", in = ParameterIn.QUERY,
						description = "**被接收但忽略**（H5 不做销售分类过滤）", schema = @Schema(type = "integer")),
				@Parameter(name = "cat_id", in = ParameterIn.QUERY,
						description = "**被接收但忽略**（H5 不做销售分类过滤）", schema = @Schema(type = "integer")),
				@Parameter(name = "item_name", in = ParameterIn.QUERY,
						description = "商品名 LIKE 模糊（trim 后空串或 0 忽略）", example = "口罩", schema = @Schema(type = "string")),
				@Parameter(name = "item_bn", in = ParameterIn.QUERY,
						description = "商品编号精确匹配（trim 后空串或 0 忽略）", example = "BN001", schema = @Schema(type = "string")),
				@Parameter(name = "keywords", in = ParameterIn.QUERY,
						description = "关键词（商品名或编号 LIKE；trim 后空串或 0 忽略）", example = "口罩", schema = @Schema(type = "string")),
				@Parameter(name = "goodsSort", in = ParameterIn.QUERY,
						description = "排序（1 销量降序/2 活动价降序/3 活动价升序/其余 sort 降序；次级 item_id DESC）", example = "2", schema = @Schema(type = "integer")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺可见性开关（>0 → 仅 is_can_sale=1 分销商品；不做库存覆写；非法数字 → Spring 转换失败）", example = "0", schema = @Schema(type = "integer", defaultValue = "0"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,purchase_mode,list}（行 22 键 + 条件 spec_items/total_item_spec）。业务失败：HTTP 200 嵌入 422 {data:{message,status_code}}（活动ID必填，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeActivityItemsListSuccessEnvelopeDoc.class,
													EmployeeActivityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（单规格 SPU，行 22 键全量）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"purchase_mode\":\"cash\""
											+ ",\"list\":[{\"activity_id\":5,\"item_id\":101,\"goods_id\":11,\"company_id\":11,\"activi"
											+ "ty_price\":9000,\"activity_store\":50,\"limit_fee\":50000,\"limit_num\":2,\"sort\":0,\"s"
											+ "helf_status\":1,\"created\":1767139200,\"updated\":null,\"item_name\":\"口罩\",\"goods_bn\""
											+ ":null,\"item_bn\":\"BN001\",\"nospec\":\"true\",\"store\":100,\"price\":10000,\"pics\":"
											+ "null,\"default_item_id\":0,\"is_medicine\":0,\"is_prescription\":0}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中/活动不存在（purchase_mode null）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"purchase_mode\":null,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activity-id",
											summary = "activity_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动ID必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify/company_id/user_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常/page<1 负偏移 SQL 异常走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/employeepurchase/activity/items")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityItemList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) String activityIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "20") int pageSize,
			@Parameter(hidden = true) @RequestParam(value = "main_cat_id", required = false) Long mainCatId,
			@Parameter(hidden = true) @RequestParam(value = "category", required = false) @SuppressWarnings("unused") Long category,
			@Parameter(hidden = true) @RequestParam(value = "cat_id", required = false) @SuppressWarnings("unused") Long catId,
			@Parameter(hidden = true) @RequestParam(value = "item_name", required = false) String itemName,
			@Parameter(hidden = true) @RequestParam(value = "item_bn", required = false) String itemBn,
			@Parameter(hidden = true) @RequestParam(value = "keywords", required = false) String keywords,
			@Parameter(hidden = true) @RequestParam(value = "goodsSort", required = false) Integer goodsSort,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false, defaultValue = "0") long distributorIdForVisibility) {
		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long companyId = parseCompanyIdFromClaims(claims);
		parseUserIdFromClaims(claims);

		long activityId = parseItemDetailRequiredPositiveQuery(activityIdRaw, "活动ID必填");

		Map<String, Object> data =
				employeePurchaseActivityItemListService.getActivityItemListForFront(
						companyId,
						activityId,
						page,
						pageSize,
						mainCatId,
						itemName,
						itemBn,
						keywords,
						goodsSort,
						distributorIdForVisibility > 0L);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取内购活动商品详情",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）+ 方法内 verify 失败/claims.company_id 缺失或≤0 → 真实 401 401001；claims.disabled → 真实 401 401002。"
					+ "item_id（path）/enterprise_id/activity_id（query）均必填正 Long（缺失/非数字/≤0 → 嵌入 422 商品ID必填/企业ID必填/活动ID必填）。"
					+ "**签名外 query 由 goods facade 直接读 request**：distributor_id（Long 宽松，非法→0；standard 商品模型且 JWT operator_type=distributor 且 >0 时走店铺合并分支）、"
					+ "operate_source（缺省 platform；supplier 且 page_from 空时走供应商分支）、page_from、attribute_ids（多值或逗号分隔；非数字段忽略；非空 → item_params_list/item_spec_list 且移除 attribute_ids/attr_values_custom）。"
					+ "data=goods 商品详情行（GoodsItemsDetailRow 键集）+ 内购覆盖/新增：activity_type 恒 employee_purchase、activity_info（31 键，status 为 DB 原始态）、"
					+ "activity_price/store/approve_status/limit_num/limit_fee 按活动行在架态覆写（shelf_status null/1 在架；无活动行 → store 0 + approve_status instock + limit 0）、"
					+ "nospec 多规格时主行 store=SKU 之和且逐 SKU 覆写、cur（默认货币，缺省自动插 CNY 行）、sales（item_total_sales 优先）、rate_status/sales_setting/store_setting（Redis 开关）、distributor_id（活动店铺）。"
					+ "失败（嵌入 422）：商品不存在（goods 空/422 或 item_id/goods_id 非正）/ 商品详情数据不完整（facade 捕获异常统一文案）/ 活动不存在 / 企业不参与该活动 / 默认货币初始化失败。"
					+ "副作用：默认货币缺失时 INSERT companys_currency_exchange_rate（CNY）；其余只读（读 Redis 三开关）。",
			operationId = "h5app.wxapp.employeepurchase.activity.item.detail",
			parameters = {
				@Parameter(name = "item_id", in = ParameterIn.PATH, required = true,
						description = "商品 SKU id（必填正 Long；缺失/非数字/<1 → 嵌入 422 商品ID必填）", example = "101", schema = @Schema(type = "string")),
				@Parameter(name = "enterprise_id", in = ParameterIn.QUERY, required = true,
						description = "企业 id（必填正 Long；不参与该活动 → 嵌入 422 企业不参与该活动）", example = "2", schema = @Schema(type = "string")),
				@Parameter(name = "activity_id", in = ParameterIn.QUERY, required = true,
						description = "活动 id（必填正 Long；不存在 → 嵌入 422 活动不存在）", example = "5", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（goods facade 读取；宽松 Long，非法 → 0；standard+JWT distributor+>0 走店铺合并分支）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "operate_source", in = ParameterIn.QUERY,
						description = "来源（缺省 platform；supplier 且 page_from 空 → 供应商分支；platform → tagList 增强）", example = "platform", schema = @Schema(type = "string", defaultValue = "platform")),
				@Parameter(name = "page_from", in = ParameterIn.QUERY,
						description = "页面来源（非空时 supplier 分支失效走 platform）", schema = @Schema(type = "string")),
				@Parameter(name = "attribute_ids", in = ParameterIn.QUERY,
						description = "属性 id（多值或逗号分隔；非数字段忽略；非空 → item_params_list/item_spec_list，移除 attribute_ids/attr_values_custom）", example = "1,2", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data=goods 详情键集+内购覆盖/新增（example 节选，完整键集见 EmployeeActivityItemDetailData allOf GoodsItemsDetailRow）。业务失败：HTTP 200 嵌入 422 {data:{message,status_code}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeActivityItemDetailSuccessEnvelopeDoc.class,
													EmployeeActivityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（单规格，data 节选）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_id\":101,\"goods_id\":11,\"item_name\""
											+ ":\"口罩\",\"price\":10000,\"store\":50,\"nospec\":true,\"approve_status\":\"onsale\",\"it"
											+ "em_bn\":\"BN001\",\"activity_price\":9000,\"limit_num\":2,\"limit_fee\":50000,\"activity"
											+ "_type\":\"employee_purchase\",\"activity_info\":{\"id\":5,\"company_id\":11,\"distributo"
											+ "r_id\":0,\"operator_id\":0,\"name\":\"员工内购节\",\"title\":\"内购专场\",\"pages_template_id\":0"
											+ ",\"pic\":null,\"share_pic\":null,\"enterprise_id\":[2],\"display_time\":1767225600,\"emp"
											+ "loyee_begin_time\":1767225600,\"employee_end_time\":1767830400,\"employee_limitfee\":100"
											+ "000,\"if_relative_join\":1,\"invite_limit\":3,\"relative_begin_time\":null,\"relative_en"
											+ "d_time\":null,\"if_share_limitfee\":0,\"relative_limitfee\":0,\"minimum_amount\":0,\"pur"
											+ "chase_mode\":\"cash\",\"purchase_mode_desc\":\"现金\",\"close_modify_hours_after_activity\""
											+ ":0,\"status\":\"active\",\"if_share_store\":0,\"price_display_config\":null,\"is_discou"
											+ "nt_description_enabled\":0,\"discount_description\":\"\",\"created\":1767139200,\"update"
											+ "d\":null},\"cur\":{\"currency\":\"CNY\",\"title\":\"中国人民币\",\"symbol\":\"￥\",\"rate\":1."
											+ "0,\"is_default\":true,\"use_platform\":\"normal\"},\"sales\":12,\"rate_status\":false,\""
											+ "sales_setting\":true,\"store_setting\":true,\"distributor_id\":0,\"spec_items\":[]}}"),
									@ExampleObject(
											name = "fail-item-not-found",
											summary = "商品不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-enterprise",
											summary = "企业不参与该活动（嵌入 422）",
											value = "{\"data\":{\"message\":\"企业不参与该活动\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify/company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/employeepurchase/activity/item/{item_id}")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityItemDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("item_id") String itemId,
			@Parameter(hidden = true) @RequestParam(value = "enterprise_id", required = false) String enterpriseIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) String activityIdRaw) {
		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		parseCompanyIdFromClaims(claims);

		long enterpriseId = parseItemDetailRequiredPositiveQuery(enterpriseIdRaw, "企业ID必填");
		long activityId = parseItemDetailRequiredPositiveQuery(activityIdRaw, "活动ID必填");
		long itemIdLong = parseItemDetailPathItemId(itemId);

		Map<String, Object> data =
				employeePurchaseActivityItemDetailService.buildActivityItemDetail(
						request, claims, itemIdLong, enterpriseId, activityId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取内购活动商品分类树",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）+ 方法内 verify 失败/company_id 缺陷 → 真实 401 401001；claims.disabled → 真实 401 401002。"
					+ "activity_id 必填正 Long（缺失/非数字/≤0 → 嵌入 422 活动ID必填）；**main_cat_id/cat_id/item_name/item_bn 被接收但忽略**。"
					+ "只读 Redis 缓存 employee_purchase_category:companyId_activityId（由商品增删/导入侧 store 重建）；缺失/空白/解析失败 → data=[]（静默回落，不报错，活动不存在亦返回 []）。"
					+ "节点=fromListEntity 25 平铺键（多数字符串化；sort 恒字符串）+ getTree 附加 level（根 0）/children（category_level=3 节点无 children 键，其余恒有可为空数组）；本缓存无多语言/分润/customize_page_name 增强。",
			operationId = "h5app.wxapp.employeepurchase.activity.items.category",
			parameters = {
				@Parameter(name = "activity_id", in = ParameterIn.QUERY, required = true,
						description = "活动 id（必填正 Long；缺失/非数字/≤0 → 嵌入 422 活动ID必填）", example = "5", schema = @Schema(type = "string")),
				@Parameter(name = "main_cat_id", in = ParameterIn.QUERY,
						description = "**被接收但忽略**", schema = @Schema(type = "string")),
				@Parameter(name = "cat_id", in = ParameterIn.QUERY,
						description = "**被接收但忽略**", schema = @Schema(type = "string")),
				@Parameter(name = "item_name", in = ParameterIn.QUERY,
						description = "**被接收但忽略**", schema = @Schema(type = "string")),
				@Parameter(name = "item_bn", in = ParameterIn.QUERY,
						description = "**被接收但忽略**", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 为分类树数组（节点 25 平铺键 + level/children；缓存缺失 → []）。业务失败：HTTP 200 嵌入 422 {data:{message,status_code}}（活动ID必填，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeActivityCategorySuccessEnvelopeDoc.class,
													EmployeeActivityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（两级树，节点 27 键全量）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"category_id\":\"1\",\"company_id\":\"11\""
											+ ",\"category_name\":\"服装\",\"category_code\":null,\"parent_id\":\"0\",\"category_level\":"
											+ "\"1\",\"is_main_category\":\"1\",\"is_show_front\":\"1\",\"path\":\"0\",\"distributor_id"
											+ "\":\"0\",\"sort\":\"0\",\"goods_params\":null,\"goods_spec\":null,\"image_url\":null,\"c"
											+ "rossborder_tax_rate\":null,\"created\":\"1767139200\",\"updated\":\"0\",\"customize_page"
											+ "_id\":\"0\",\"commission_ratio\":\"0\",\"category_id_taobao\":null,\"parent_id_taobao\":"
											+ "null,\"taobao_category_info\":null,\"invoice_tax_rate_id\":null,\"invoice_tax_rate\":nul"
											+ "l,\"regionauth_id\":\"0\",\"level\":0,\"children\":[{\"category_id\":\"2\",\"company_id\""
											+ ":\"11\",\"category_name\":\"上衣\",\"category_code\":null,\"parent_id\":\"1\",\"category_"
											+ "level\":\"2\",\"is_main_category\":\"1\",\"is_show_front\":\"1\",\"path\":\"0,1\",\"dist"
											+ "ributor_id\":\"0\",\"sort\":\"0\",\"goods_params\":null,\"goods_spec\":null,\"image_url\""
											+ ":null,\"crossborder_tax_rate\":null,\"created\":\"1767139200\",\"updated\":\"0\",\"cust"
											+ "omize_page_id\":\"0\",\"commission_ratio\":\"0\",\"category_id_taobao\":null,\"parent_id"
											+ "_taobao\":null,\"taobao_category_info\":null,\"invoice_tax_rate_id\":null,\"invoice_tax_"
											+ "rate\":null,\"regionauth_id\":\"0\",\"level\":1,\"children\":[]}]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "缓存缺失/解析失败（静默回落空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activity-id",
											summary = "activity_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动ID必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify/company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/employeepurchase/activity/items/category")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getActivityItemCategory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) String activityIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "main_cat_id", required = false) @SuppressWarnings("unused")
					String mainCatId,
			@Parameter(hidden = true) @RequestParam(value = "cat_id", required = false) @SuppressWarnings("unused") String catId,
			@Parameter(hidden = true) @RequestParam(value = "item_name", required = false) @SuppressWarnings("unused")
					String itemName,
			@Parameter(hidden = true) @RequestParam(value = "item_bn", required = false) @SuppressWarnings("unused") String itemBn) {
		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long companyId = parseCompanyIdFromClaims(claims);
		long aid = parseItemDetailRequiredPositiveQuery(activityIdRaw, "活动ID必填");

		List<Map<String, Object>> data =
				employeePurchaseActivityItemsCategoryRedisService.fetchActivityItemsCategory(
						companyId, aid);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseCompanyIdFromClaims(Map<String, Object> claims) {
		Object raw = claims.get("company_id");
		if (raw == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		try {
			long v = Long.parseLong(raw.toString().trim());
			if (v <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
	}

	private static long parseUserIdFromClaims(Map<String, Object> claims) {
		Object claimUid = claims.get("user_id");
		if (claimUid == null || !authUserIdTruthy(claimUid)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		long uid = parseLongFlexible(claimUid, 0L);
		if (uid <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return uid;
	}

	private static boolean isAccountDisabled(Object v) {
		if (v == null) {
			return false;
		}
		if (Boolean.TRUE.equals(v)) {
			return true;
		}
		String s = v.toString().trim();
		return "1".equals(s) || "true".equalsIgnoreCase(s);
	}

	private static boolean authUserIdTruthy(Object raw) {
		if (raw == null) {
			return false;
		}
		if (raw instanceof Number n) {
			return n.longValue() > 0L;
		}
		String s = raw.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			return false;
		}
		try {
			return Long.parseLong(s) > 0L;
		} catch (NumberFormatException e) {
			return true;
		}
	}

	private static long parseItemDetailRequiredPositiveQuery(String raw, String message) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			throw new ResourceException(message);
		}
		try {
			long v = Long.parseLong(raw.trim());
			if (v <= 0L) {
				throw new ResourceException(message);
			}
			return v;
		} catch (NumberFormatException e) {
			throw new ResourceException(message);
		}
	}

	private static long parseItemDetailPathItemId(String itemIdRaw) {
		if (itemIdRaw == null || !StringUtils.hasText(itemIdRaw.trim())) {
			throw new ResourceException("商品ID必填");
		}
		try {
			long v = Long.parseLong(itemIdRaw.trim());
			if (v < 1L) {
				throw new ResourceException("商品ID必填");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new ResourceException("商品ID必填");
		}
	}

	private static long parseLongFlexible(Object raw, long defaultVal) {
		if (raw == null) {
			return defaultVal;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(raw.toString().trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	private static Map<String, Object> mergeBehaviorReportInput(
			HttpServletRequest request, Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		if (body != null) {
			merged.putAll(body);
		}
		Map<String, String[]> paramMap = request.getParameterMap();
		for (Map.Entry<String, String[]> e : paramMap.entrySet()) {
			String[] vals = e.getValue();
			if (vals != null && vals.length > 0) {
				merged.putIfAbsent(e.getKey(), vals[0]);
			}
		}
		return merged;
	}

	private long resolveH5UserId(
			HttpServletRequest request, Map<String, Object> claims, Map<String, Object> merged) {
		Object fromClaims = claims.get("user_id");
		long userId = parseLongFlexible(fromClaims, 0L);
		if (userId > 0L) {
			return userId;
		}
		Object fromMerged = merged.get("user_id");
		return parseLongFlexible(fromMerged, 0L);
	}
}
