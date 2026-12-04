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

package cn.shopex.ecshopx.salesperson.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.salesperson.service.SalespersonNoticeAddService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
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
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeAddActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeAddBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeAddBodyDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeUpdateBodyDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeWithdrawActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeWithdrawBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeWithdrawBodyDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeWithdrawSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeSendActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeSendBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeSendBodyDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeSendSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeDeleteBodyDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonNoticeDetailActivatedFailEnvelopeDoc;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true
)
@AdminAuth
@ShopLog
@Tag(name = "管理端-导购员通知", description = "导购员通知增删改查/发送（salesperson notice；路径拼写原样 salespersonotice）")
@RestController("salespersonAdminV1SalespersonNotice")
@RequestMapping("/api/v1/salespersonotice")
public class SalespersonNoticeController {

	private final SalespersonNoticeAddService salespersonNoticeAddService;

	public SalespersonNoticeController(SalespersonNoticeAddService salespersonNoticeAddService) {
		this.salespersonNoticeAddService = salespersonNoticeAddService;
	}

	@Operation(
			summary = "添加导购员通知",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "**店铺上下文守卫：JWT distributor_ids 非空 或 输入 distributorIds/distributor_ids 显式非空 → 422「您没有此操作的权限」**。"
							+ "JSON body（query 同名键合并，body 覆盖）：title/content 必填非空（trim；各 422 文案）。"
							+ "**成功为 HTTP 200 {\"data\":{\"result\":bool}}（直接 Map，无 code/msg 信封键）**。"
							+ "副作用：INSERT salesperson_notice（status=1、notice_type=2、created=updated=now；无 @Transactional）。POST 触发 @ShopLog。"
							+ "@Activated(salesperson.notice.add) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "salesperson.notice.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonNoticeAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "add-body",
															summary = "新增上新通知",
															value = "{\"title\":\"上新通知\",\"content\":\"新品已上架\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{\"result\":true}}（**无 code/msg 信封键**）。"
								+ "业务/参数失败：data.status_code=422（您没有此操作的权限 / 标题不能为空 / 内容不能为空）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonNoticeAddSuccessEnvelopeDoc.class,
													SalespersonNoticeAddBizFailEnvelopeDoc.class,
													SalespersonNoticeAddActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功",
											value = "{\"data\":{\"result\":true}}"),
									@ExampleObject(
											name = "fail-title",
											summary = "标题空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"标题不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-shop-context",
											summary = "店铺上下文禁增（嵌入 422）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【salesperson.notice.add】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "salesperson.notice.add")
	@PostMapping(value = "/notice", name = "添加导购员通知")
	public ResponseEntity<Map<String, Object>> addNotice(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) raw;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, arr) -> {
			if ("distributorIds".equals(k) || "distributor_ids".equals(k)) {
				return;
			}
			if (arr != null && arr.length > 0 && StringUtils.hasText(arr[0])) {
				merged.put(k, arr[0]);
			}
		});
		putDistributorQueryParams(request, merged, "distributorIds");
		putDistributorQueryParams(request, merged, "distributor_ids");
		if (body != null) {
			merged.putAll(body);
		}

		Map<String, Object> inner = salespersonNoticeAddService.addNotice(companyId, merged, userData);
		return ResponseEntity.ok(Map.of("data", inner));
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<?> handleBadRequest(BadRequestException ex) {
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
		return dingo422(ex.getMessage(), ex.getFieldErrors(), statusCode);
	}

	@ExceptionHandler(ResourceException.class)
	public ResponseEntity<?> handleResource(ResourceException ex) {
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
		return dingo422(ex.getMessage(), ex.getFieldErrors(), statusCode);
	}

	private static ResponseEntity<?> dingo422(String message, Map<String, List<String>> errors, int statusCode) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", statusCode);
		if (errors != null && !errors.isEmpty()) {
			data.put("errors", errors);
		}
		return ResponseEntity.ok(Map.of("data", data));
	}

	private static Object readRequestLayerDistributorIds(HttpServletRequest request) {
		Object attr = request.getAttribute("distributorIds");
		if (attr != null) {
			return attr;
		}
		String[] arr = request.getParameterValues("distributorIds");
		if (arr == null || arr.length == 0) {
			return null;
		}
		if (arr.length == 1) {
			String s0 = arr[0];
			return s0 == null ? "" : s0.trim();
		}
		List<String> list = new ArrayList<>();
		for (String s : arr) {
			list.add(s == null ? "" : s.trim());
		}
		return list;
	}

	private static long parseNoticeIdForSend(Object raw) {
		if (raw == null) {
			throw new BadRequestException("请选择通知", 422);
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (t.isEmpty() || "0".equals(t)) {
				throw new BadRequestException("请选择通知", 422);
			}
			try {
				long v = Long.parseLong(t);
				if (v == 0) {
					throw new BadRequestException("请选择通知", 422);
				}
				return v;
			} catch (NumberFormatException e) {
				throw new BadRequestException("请选择通知", 422);
			}
		}
		if (raw instanceof Number n) {
			long v = n.longValue();
			if (v == 0) {
				throw new BadRequestException("请选择通知", 422);
			}
			return v;
		}
		String t = raw.toString().trim();
		if (t.isEmpty() || "0".equals(t)) {
			throw new BadRequestException("请选择通知", 422);
		}
		try {
			long v = Long.parseLong(t);
			if (v == 0) {
				throw new BadRequestException("请选择通知", 422);
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("请选择通知", 422);
		}
	}

	private static long parseNoticeIdForWithdraw(Object raw) {
		if (raw == null) {
			throw new BadRequestException("请选择要撤回的通知", 422);
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (t.isEmpty() || "0".equals(t)) {
				throw new BadRequestException("请选择要撤回的通知", 422);
			}
			try {
				long v = Long.parseLong(t);
				if (v == 0) {
					throw new BadRequestException("请选择要撤回的通知", 422);
				}
				return v;
			} catch (NumberFormatException e) {
				throw new BadRequestException("请选择要撤回的通知", 422);
			}
		}
		if (raw instanceof Number n) {
			long v = n.longValue();
			if (v == 0) {
				throw new BadRequestException("请选择要撤回的通知", 422);
			}
			return v;
		}
		String t = raw.toString().trim();
		if (t.isEmpty() || "0".equals(t)) {
			throw new BadRequestException("请选择要撤回的通知", 422);
		}
		try {
			long v = Long.parseLong(t);
			if (v == 0) {
				throw new BadRequestException("请选择要撤回的通知", 422);
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("请选择要撤回的通知", 422);
		}
	}

	private static void putDistributorQueryParams(HttpServletRequest request, LinkedHashMap<String, Object> merged,
			String logicalKey) {
		String[] arr = request.getParameterValues(logicalKey);
		if (arr == null || arr.length == 0) {
			return;
		}
		if (arr.length == 1) {
			String s0 = arr[0];
			merged.put(logicalKey, s0 == null ? "" : s0.trim());
			return;
		}
		List<String> list = new ArrayList<>();
		for (String s : arr) {
			list.add(s == null ? "" : s.trim());
		}
		merged.put(logicalKey, list);
	}

	@Operation(
			summary = "发送导购员通知",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "**店铺上下文守卫：请求层 distributorIds（属性/query）显式非空 → 422「您没有此操作的权限」**。"
							+ "JSON body（query 同名键合并，body 覆盖）：notice_id 必填非 0 整数（422「请选择通知」）；"
							+ "distributor_id **必填——字符串 all（展开公司全部店铺）或整数数组**（其他形态/空数组/非法元素/超 int → 422「请选择店铺」）。"
							+ "**成功为 HTTP 200 {\"data\":{\"status\":true}}（直接 Map，无 code/msg 信封键；通知查无 0 行不报错仍 true）**。"
							+ "副作用（@Transactional）：UPDATE 通知（all_distributor/distributor_id JSON/last_sent_time=now/**status=2**）"
							+ "+ 全删重建 notice_log（每店铺一行）+ 全删 rel_notice（已读清空）。POST 触发 @ShopLog。"
							+ "@Activated(salesperson.notice.send) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "salesperson.notice.send",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonNoticeSendBodyDoc.class),
											examples =
													@ExampleObject(
															name = "send-body",
															summary = "发送到 2 店铺",
															value = "{\"notice_id\":3,\"distributor_id\":[5,6]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{\"status\":true}}（**无 code/msg 信封键**）。"
								+ "业务/参数失败：data.status_code=422（您没有此操作的权限 / 请选择通知 / 请选择店铺）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonNoticeSendSuccessEnvelopeDoc.class,
													SalespersonNoticeSendBizFailEnvelopeDoc.class,
													SalespersonNoticeSendActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "发送成功",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-shop",
											summary = "distributor_id 形态非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择店铺\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "notice_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择通知\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【salesperson.notice.send】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常（事务回滚后）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "salesperson.notice.send")
	@PostMapping(value = "/sendnotice", name = "发送导购员通知")
	public ResponseEntity<Map<String, Object>> sendNotice(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawUser = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUser instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) rawUser;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		if (SalespersonNoticeAddService.distributorIdsExplicitPresent(readRequestLayerDistributorIds(request))) {
			throw new ResourceException("您没有此操作的权限");
		}

		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, arr) -> {
			if ("distributorIds".equals(k) || "distributor_ids".equals(k)) {
				return;
			}
			if (arr != null && arr.length > 0 && StringUtils.hasText(arr[0])) {
				merged.put(k, arr[0]);
			}
		});
		putDistributorQueryParams(request, merged, "distributorIds");
		putDistributorQueryParams(request, merged, "distributor_ids");
		if (body != null) {
			merged.putAll(body);
		}

		long noticeId = parseNoticeIdForSend(merged.get("notice_id"));
		Map<String, Object> inner = salespersonNoticeAddService.sendNotice(companyId, noticeId, merged.get("distributor_id"));
		return ResponseEntity.ok(Map.of("data", inner));
	}

	@Operation(
			summary = "撤回导购员通知",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "**店铺上下文守卫：请求层 distributorIds（属性/query）显式非空 → 422「您没有此操作的权限」**。"
							+ "JSON body（query 同名键合并，body 覆盖）：notice_id 必填非 0 整数（缺失/空白/0/非数字 → 422「请选择要撤回的通知」）。"
							+ "**成功为 HTTP 200 {\"data\":{\"stauts\":true}}（直接 Map，无 code/msg 信封键；**响应键源码拼写原样 stauts**；查无 0 行不报错仍 true）**。"
							+ "副作用（@Transactional）：UPDATE 通知（distributor_id=逗号、**status=3 已撤回**）+ 全删 notice_log + 全删 rel_notice。POST 触发 @ShopLog。"
							+ "@Activated(salesperson.notice.withdraw) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "salesperson.notice.withdraw",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonNoticeWithdrawBodyDoc.class),
											examples =
													@ExampleObject(
															name = "withdraw-body",
															summary = "撤回通知 3",
															value = "{\"notice_id\":3}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{\"stauts\":true}}（**无 code/msg 信封键；键名 stauts 源码原样**）。"
								+ "业务/参数失败：data.status_code=422（您没有此操作的权限 / 请选择要撤回的通知）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonNoticeWithdrawSuccessEnvelopeDoc.class,
													SalespersonNoticeWithdrawBizFailEnvelopeDoc.class,
													SalespersonNoticeWithdrawActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "撤回成功（stauts 拼写原样）",
											value = "{\"data\":{\"stauts\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "notice_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择要撤回的通知\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【salesperson.notice.withdraw】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常（事务回滚后）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "salesperson.notice.withdraw")
	@PostMapping(value = "/withdrawnotice", name = "撤回导购员通知")
	public ResponseEntity<Map<String, Object>> withdrawNotice(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawUser = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUser instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) rawUser;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		if (SalespersonNoticeAddService.distributorIdsExplicitPresent(readRequestLayerDistributorIds(request))) {
			throw new ResourceException("您没有此操作的权限");
		}

		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, arr) -> {
			if ("distributorIds".equals(k) || "distributor_ids".equals(k)) {
				return;
			}
			if (arr != null && arr.length > 0 && StringUtils.hasText(arr[0])) {
				merged.put(k, arr[0]);
			}
		});
		putDistributorQueryParams(request, merged, "distributorIds");
		putDistributorQueryParams(request, merged, "distributor_ids");
		if (body != null) {
			merged.putAll(body);
		}

		long noticeId = parseNoticeIdForWithdraw(merged.get("notice_id"));
		Map<String, Object> inner = salespersonNoticeAddService.withdrawNotice(companyId, noticeId);
		return ResponseEntity.ok(Map.of("data", inner));
	}

	@Operation(
			summary = "导购员通知列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "入参 4 query：title（非空白 like 模糊）、status（非数字/空白 → 0 忽略筛选；非 0 精确 eq）、"
							+ "page/page_size（**下划线命名，类型化 int 缺省 1/10：非数字 → 真实 400「参数类型错误」**；**＜1 → 422「分页参数不合法」**）。"
							+ "查询限定 is_delete=0，notice_id ASC。"
							+ "**成功为 HTTP 200 {\"data\":{total_count,list}}（直接 Map，无 code/msg 信封键）**，行恒 14 键。只读；GET 不触发 @ShopLog。"
							+ "@Activated(salesperson.notice.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "salesperson.notice.list")
	@Parameter(name = "title", in = ParameterIn.QUERY, required = false,
			description = "标题模糊筛选（非空白才生效，like）",
			schema = @Schema(type = "string"), example = "上新")
	@Parameter(name = "status", in = ParameterIn.QUERY, required = false,
			description = "状态筛选（空白/非数字 → 0 忽略；非 0 精确 eq）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
			description = "页码（类型化 int 缺省 1；非数字 → 真实 400；＜1 → 422「分页参数不合法」）",
			schema = @Schema(type = "integer", defaultValue = "1"), example = "1")
	@Parameter(name = "page_size", in = ParameterIn.QUERY, required = false,
			description = "每页条数（**下划线命名**；类型化 int 缺省 10；非数字 → 真实 400；＜1 → 422）",
			schema = @Schema(type = "integer", defaultValue = "10"), example = "10")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{total_count,list}}（**无 code/msg 信封键**；行 14 键）。"
								+ "参数失败：data.status_code=422（分页参数不合法）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonNoticeListSuccessEnvelopeDoc.class,
													SalespersonNoticeListBizFailEnvelopeDoc.class,
													SalespersonNoticeListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 行（14 键）",
													value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"notice_id\":3,\"company_id\":1,\"title\":\"上新通"
															+ "知\",\"content\":\"新品已上架\",\"distributor_id\":\"[5,6]\",\"all_distributor\":\"0\",\"notic"
															+ "e_type\":1,\"sent_times\":0,\"is_delete\":0,\"withdraw\":0,\"last_sent_time\":0,\"create"
															+ "d\":1764892800,\"updated\":null,\"status\":1}]}}"),
									@ExampleObject(
											name = "empty",
											summary = "无通知",
											value = "{\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page＜1（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数不合法\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【salesperson.notice.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（handleTypeMismatch）：page/page_size 非数字 → Dingo {data:{message:\"参数类型错误: {name}\",status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"data\":{\"message\":\"参数类型错误: page_size\",\"status_code\":400}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "salesperson.notice.list")
	@GetMapping(value = "/list", name = "导购员通知列表")
	public ResponseEntity<Map<String, Object>> getNoticeList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "title", required = false) String title,
			@Parameter(hidden = true) @RequestParam(name = "status", required = false) String statusParam,
			@Parameter(hidden = true) @RequestParam(name = "page", defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(name = "page_size", defaultValue = "10") int pageSize) {
		Object rawUser = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUser instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) rawUser;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		int statusFilter = parseNoticeListStatusFilter(statusParam);
		if (page < 1 || pageSize < 1) {
			throw new ResourceException("分页参数不合法");
		}

		String titleForQuery = StringUtils.hasText(title) ? title.trim() : null;
		Map<String, Object> payload = salespersonNoticeAddService.getNoticeList(companyId, titleForQuery, statusFilter,
				page, pageSize);
		return ResponseEntity.ok(Map.of("data", payload));
	}

	private static int parseNoticeListStatusFilter(String statusParam) {
		if (statusParam == null || statusParam.trim().isEmpty()) {
			return 0;
		}
		try {
			return Integer.parseInt(statusParam.trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	@Operation(
			summary = "导购员通知详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "入参 2 query（getParameter 直读）：notice_id **必填非 0 整数**（缺失/空白/0/非数字 → 422「请选择通知」）；"
							+ "with_log（非数字/缺省 → 0；≠0 追加 distributors）。"
							+ "**成功为 HTTP 200 {\"data\":inner}（直接 Map，无 code/msg 信封键）**，四形态：命中 with_log=0 → 14 键；"
							+ "≠0 → 15 键（distributors：all_distributor=1 → 字符串 all；显式 IDs → [{name}]（非法 JSON → 422「店铺数据无效」）；否则 []）；"
							+ "查无 with_log=0 → []；≠0 → {distributors:[]}。只读；GET 不触发 @ShopLog。"
							+ "@Activated(salesperson.notice.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "salesperson.notice.info")
	@Parameter(name = "notice_id", in = ParameterIn.QUERY, required = true,
			description = "通知 ID（**必填非 0 整数**；缺失/空白/0/非数字 → 422「请选择通知」）",
			schema = @Schema(type = "string"), example = "3")
	@Parameter(name = "with_log", in = ParameterIn.QUERY, required = false,
			description = "附带店铺信息（非数字/缺省 → 0；≠0 → 追加 distributors 键）",
			schema = @Schema(type = "string"), example = "1")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":inner}（14/15 键或空形态；**无 code/msg 信封键**）。"
								+ "业务/参数失败：data.status_code=422（请选择通知 / 店铺数据无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonNoticeDetailSuccessEnvelopeDoc.class,
													SalespersonNoticeDetailBizFailEnvelopeDoc.class,
													SalespersonNoticeDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "with_log=1 命中（15 键含 distributors [{name}]）",
													value =
													"{\"data\":{\"notice_id\":3,\"company_id\":1,\"title\":\"上新通知\",\"content\":\"新品已上架\",\"n"
															+ "otice_type\":1,\"sent_times\":0,\"is_delete\":0,\"withdraw\":0,\"status\":1,\"distributo"
															+ "r_id\":\"[5,6]\",\"all_distributor\":\"0\",\"last_sent_time\":0,\"created\":1764892800,"
															+ "\"updated\":null,\"distributors\":[{\"name\":\"示例门店\"},{\"name\":\"二号门店\"}]}}"),
									@ExampleObject(
											name = "not-found",
											summary = "查无 with_log=0（data=[]）",
											value = "{\"data\":[]}"),
									@ExampleObject(
											name = "not-found-with-log",
											summary = "查无 with_log≠0（仅 distributors 空数组）",
											value = "{\"data\":{\"distributors\":[]}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "notice_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择通知\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【salesperson.notice.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "salesperson.notice.info")
	@GetMapping(value = "/detail", name = "导购员通知详情")
	public ResponseEntity<Map<String, Object>> getNoticeDetail(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object rawUser = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUser instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) rawUser;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		long noticeId = parseNoticeIdForSend(request.getParameter("notice_id"));
		int withLog = parseWithLogQuery(request);
		Object inner = salespersonNoticeAddService.getNoticeDetail(companyId, noticeId, withLog);
		return ResponseEntity.ok(Map.of("data", inner));
	}

	private static int parseWithLogQuery(HttpServletRequest request) {
		String raw = request.getParameter("with_log");
		if (raw == null) {
			return 0;
		}
		String trimmed = raw.trim();
		if (trimmed.isEmpty()) {
			return 0;
		}
		try {
			return Integer.parseInt(trimmed);
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	@Operation(
			summary = "删除导购员通知",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "**店铺上下文守卫：请求层 distributorIds（属性/query）显式非空 → 422「您没有此操作的权限」**。"
							+ "JSON body（query 同名键合并，body 覆盖）：notice_id 必填非 0 整数（缺失/空白/0/非数字 → 422「请选择通知」）。"
							+ "**成功为 HTTP 200 {\"data\":{\"success\":bool}}（直接 Map，无 code/msg 信封键；查无/0 行 → false 不报错）**。"
							+ "副作用：UPDATE is_delete=1（软删；不写 updated；无 @Transactional）。DELETE 触发 @ShopLog。"
							+ "@Activated(salesperson.notice.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "salesperson.notice.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonNoticeDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "delete-body",
															summary = "删除通知 3",
															value = "{\"notice_id\":3}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{\"success\":true|false}}（**无 code/msg 信封键**；false=查无/0 行）。"
								+ "业务/参数失败：data.status_code=422（您没有此操作的权限 / 请选择通知）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonNoticeDeleteSuccessEnvelopeDoc.class,
													SalespersonNoticeDeleteBizFailEnvelopeDoc.class,
													SalespersonNoticeDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "软删成功",
											value = "{\"data\":{\"success\":true}}"),
									@ExampleObject(
											name = "not-found",
											summary = "查无（success=false）",
											value = "{\"data\":{\"success\":false}}"),
									@ExampleObject(
											name = "fail-shop-context",
											summary = "店铺上下文禁删（嵌入 422）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【salesperson.notice.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "salesperson.notice.delete")
	@DeleteMapping(value = "/notice", name = "删除导购员通知")
	public ResponseEntity<Map<String, Object>> deleteNotice(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawUser = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUser instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) rawUser;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		if (SalespersonNoticeAddService.distributorIdsExplicitPresent(readRequestLayerDistributorIds(request))) {
			throw new ResourceException("您没有此操作的权限");
		}

		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, arr) -> {
			if ("distributorIds".equals(k) || "distributor_ids".equals(k)) {
				return;
			}
			if (arr != null && arr.length > 0 && StringUtils.hasText(arr[0])) {
				merged.put(k, arr[0]);
			}
		});
		putDistributorQueryParams(request, merged, "distributorIds");
		putDistributorQueryParams(request, merged, "distributor_ids");
		if (body != null) {
			merged.putAll(body);
		}

		long noticeId = parseNoticeIdForSend(merged.get("notice_id"));
		Map<String, Object> inner = salespersonNoticeAddService.deleteNotice(companyId, noticeId);
		return ResponseEntity.ok(Map.of("data", inner));
	}

	@Operation(
			summary = "修改导购员通知",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "**店铺上下文守卫：请求层 distributorIds（属性/query）显式非空 → 422「您没有此操作的权限」**。"
							+ "JSON body（query 同名键合并，body 覆盖）：title/content 必填非空（trim；**先于 notice_id 校验**）；"
							+ "notice_id 必填非 0 整数（缺失/空白/0/非数字 → 422「请选择通知」）。"
							+ "**成功为 HTTP 200 {\"data\":{\"success\":bool}}（直接 Map，无 code/msg 信封键；查无/0 行 → false 不报错）**。"
							+ "副作用：UPDATE title/content（notice_id+company；无 @Transactional）。PUT 触发 @ShopLog。"
							+ "@Activated(salesperson.notice.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "salesperson.notice.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonNoticeUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改标题与内容",
															value = "{\"notice_id\":3,\"title\":\"上新通知（改）\",\"content\":\"新品已上架，欢迎推广\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{\"success\":true|false}}（**无 code/msg 信封键**；false=查无/0 行）。"
								+ "业务/参数失败：data.status_code=422（您没有此操作的权限 / 标题不能为空 / 内容不能为空 / 请选择通知）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonNoticeUpdateSuccessEnvelopeDoc.class,
													SalespersonNoticeUpdateBizFailEnvelopeDoc.class,
													SalespersonNoticeUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功",
											value = "{\"data\":{\"success\":true}}"),
									@ExampleObject(
											name = "not-found",
											summary = "查无（success=false）",
											value = "{\"data\":{\"success\":false}}"),
									@ExampleObject(
											name = "fail-title",
											summary = "标题空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"标题不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【salesperson.notice.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "salesperson.notice.update")
	@PutMapping(value = "/notice", name = "修改导购员通知")
	public ResponseEntity<Map<String, Object>> updateNotice(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawUser = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUser instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) rawUser;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		if (SalespersonNoticeAddService.distributorIdsExplicitPresent(readRequestLayerDistributorIds(request))) {
			throw new ResourceException("您没有此操作的权限");
		}

		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, arr) -> {
			if ("distributorIds".equals(k) || "distributor_ids".equals(k)) {
				return;
			}
			if (arr != null && arr.length > 0 && StringUtils.hasText(arr[0])) {
				merged.put(k, arr[0]);
			}
		});
		putDistributorQueryParams(request, merged, "distributorIds");
		putDistributorQueryParams(request, merged, "distributor_ids");
		if (body != null) {
			merged.putAll(body);
		}

		salespersonNoticeAddService.validateUpdateNoticeFields(merged);
		long noticeId = parseNoticeIdForSend(merged.get("notice_id"));
		Map<String, Object> inner = salespersonNoticeAddService.updateNotice(companyId, noticeId, merged);
		return ResponseEntity.ok(Map.of("data", inner));
	}
}
