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

package cn.shopex.ecshopx.superadmin.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.superadmin.service.ShopNoticeListService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
import cn.shopex.ecshopx.superadmin.api.admin.v1.doc.SuperAdminAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.superadmin.api.admin.v1.doc.SuperAdminAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.superadmin.api.admin.v1.doc.SuperAdminForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.superadmin.api.admin.v1.doc.SuperAdminServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.superadmin.api.admin.v1.doc.SuperAdminBizFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.superadmin.api.admin.v1.doc.SuperAdminNoticeInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.superadmin.api.admin.v1.doc.SuperAdminNoticeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.superadmin.api.admin.v1.doc.SuperAdminNoticeListActivatedFailEnvelopeDoc;

@AdminAuth
@ShopLog
@Tag(name = "管理端-平台公告", description = "平台公告列表/详情（super-admin shop notice）")
@RestController("superAdminV1ShopNotice")
@RequestMapping("/api/v1/notice")
public class ShopNoticeController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private static final String SHOP_NOTICE_LIST_VALIDATION_MESSAGE = "获取公告列表出错.";

	private static final Pattern SIGNED_INTEGER_STRING = Pattern.compile("^-?\\d+$");

	private final ShopNoticeListService shopNoticeListService;

	public ShopNoticeController(ShopNoticeListService shopNoticeListService) {
		this.shopNoticeListService = shopNoticeListService;
	}

	@Operation(
			summary = "公告列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **无类级注解"
					+ " → 真实 401 plain {code:401,msg:未登录}**）。只读，无写副作用。**page/pageSize 严格校验（方法级 @DingoResponse(P"
					+ "LAIN) → 违规真实 HTTP 422 {code:422,msg:获取公告列表出错.}）**：page 必填、纯数字（可负号）、≥1（超 int 钳位 Integer.M"
					+ "AX_VALUE）；pageSize 必填、纯数字（**≤0 也通过正则校验**，交由分页插件处理）。查询**无公司过滤（平台级公告）**，notice_id 倒序。成功为标准"
					+ " ApiResult {code:200,msg:success,data:{total_count,list}}（行恒 7 键）。@Activated(super.notic"
					+ "e.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。类级 @ShopLo"
					+ "g。",
			operationId = "super.notice.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, required = true,
						description = "页码（**必填**；纯数字且≥1，否则真实 422「获取公告列表出错.」；超 int 钳位）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = true,
						description = "每页条数（**必填**；纯数字即可（≤0 通过校验，交分页插件处理）；否则真实 422）",
						example = "20", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}（行恒 7 键）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SuperAdminNoticeListSuccessEnvelopeDoc.class,
													SuperAdminNoticeListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一行公告",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"notice_id\":1"
													+ ",\"type\":\"system\",\"title\":\"系统维护通知\",\"web_link\":\"https://example.com/notice/1\","
													+ "\"is_publish\":true,\"created\":1700000000,\"updated\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无公告",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【super.notice.list】\",\"status_code\":500,\"code\":40050"
													+ "0}}")
								})),
		@ApiResponse(
				responseCode = "422",
				description =
						"真实 HTTP 422（方法级 PLAIN ResourceException）：page/pageSize 缺失/非整数/page<1 →"
								+ " {code:422,msg:\"获取公告列表出错.\"}（**固定文案，不含具体字段错误明细**）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SuperAdminBizFailPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-validation",
												value = "{\"code\":422,\"msg\":\"获取公告列表出错.\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map → plain {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SuperAdminAuthFailDingoEnvelopeDoc.class,
													SuperAdminAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SuperAdminForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = SuperAdminServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(resource = DingoResponse.ResourceStyle.PLAIN)
	@Activated(routeAlias = "super.notice.list")
	@GetMapping(value = "/list", name = "公告列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getShopNoticeList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false) String pageParam,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false) String pageSizeParam) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}

		assertShopNoticeListPagination(pageParam, pageSizeParam);

		long pageVal = Long.parseLong(pageParam.trim());
		int page = pageVal > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) pageVal;
		int pageSize = Integer.parseInt(pageSizeParam.trim());

		Map<String, Object> data = shopNoticeListService.list(page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static void assertShopNoticeListPagination(String pageParam, String pageSizeParam) {
		Map<String, List<String>> errors = new LinkedHashMap<>();
		appendShopNoticeListPageErrors("page", pageParam, errors);
		appendShopNoticeListPageSizeErrors("pageSize", pageSizeParam, errors);
		if (!errors.isEmpty()) {
			throw new ResourceException(SHOP_NOTICE_LIST_VALIDATION_MESSAGE);
		}
	}

	private static void appendShopNoticeListPageErrors(String field, String param, Map<String, List<String>> errors) {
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

	private static void appendShopNoticeListPageSizeErrors(String field, String param, Map<String, List<String>> errors) {
		if (param == null || param.trim().isEmpty()) {
			errors.computeIfAbsent(field, k -> new ArrayList<>()).add(field + "不能为空。");
			return;
		}
		String p = param.trim();
		if (!SIGNED_INTEGER_STRING.matcher(p).matches()) {
			errors.computeIfAbsent(field, k -> new ArrayList<>()).add(field + "必须是整数。");
		}
	}

	private static boolean isShopNoticeInfoPathNoticeIdInvalid(String noticeIdParam) {
		return noticeIdParam == null || noticeIdParam.isBlank() || "0".equals(noticeIdParam.trim());
	}

	@Operation(
			summary = "公告详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → Unautho"
					+ "rizedException（未登录）；**本控制器无类级 @DingoResponse → 真实 HTTP 401 plain {code:401,msg:未登录}**）。只"
					+ "读，无写副作用；**本端点无 @Activated**。notice_id 空白/\"0\" → **真实 HTTP 422 {code:422,msg:参数错误}**（无注解"
					+ " ResourceException 分支）；非纯数字（可负号）/超 Long 范围/记录不存在 → **200 成功 data=[]**；命中 → data=公告行恒 7 键"
					+ "。selectById 直查**无公司过滤（平台级公告，实现如此）**。成功为标准 ApiResult {code:200,msg:success,data}。类级 @Shop"
					+ "Log。",
			operationId = "super.notice.info",
			parameters = {
				@Parameter(name = "notice_id", in = ParameterIn.PATH, required = true,
						description = "公告ID（空白/\"0\" → 真实 422「参数错误」；非纯数字/超 Long/不存在 → 200 data=[]）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data=公告行（恒 7 键）或 []（非法 ID/不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SuperAdminNoticeInfoSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "公告详情（7 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"notice_id\":1,\"type\":\"system\",\"title"
													+ "\":\"系统维护通知\",\"web_link\":\"https://example.com/notice/1\",\"is_publish\":true,\"create"
													+ "d\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "非法 ID/不存在（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "422",
				description = "真实 HTTP 422（无注解 ResourceException）：notice_id 空白/\"0\" → {code:422,msg:\"参数错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SuperAdminBizFailPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-param",
												value = "{\"code\":422,\"msg\":\"参数错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map → **无类级注解 → plain {code:401,msg:\"未登录\"}**。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SuperAdminAuthFailDingoEnvelopeDoc.class,
													SuperAdminAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SuperAdminForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = SuperAdminServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/{notice_id}", name = "公告详情")
	public ResponseEntity<ApiResult<Object>> getShopNoticeInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("notice_id") String noticeIdParam) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}

		if (isShopNoticeInfoPathNoticeIdInvalid(noticeIdParam)) {
			throw new ResourceException("参数错误");
		}

		String t = noticeIdParam.trim();
		if (!SIGNED_INTEGER_STRING.matcher(t).matches()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		try {
			long noticeId = Long.parseLong(t);
			Optional<Map<String, Object>> row = shopNoticeListService.findNoticeRowByNoticeId(noticeId);
			return row.<ResponseEntity<ApiResult<Object>>>map(m -> ResponseEntity.ok(ApiResult.ok(m)))
					.orElseGet(() -> ResponseEntity.ok(ApiResult.ok(Collections.emptyList())));
		} catch (NumberFormatException e) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
	}
}
