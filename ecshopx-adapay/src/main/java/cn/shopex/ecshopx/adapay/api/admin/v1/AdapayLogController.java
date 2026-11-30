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

package cn.shopex.ecshopx.adapay.api.admin.v1;

import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListAuthFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayCorpMemberCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayLogListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.service.AdapayLogListService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Adapay 操作日志", description = "汇付 Adapay 商户/店铺/经销商维度操作日志查询")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RestController("adapayLogAdminV1")
@RequestMapping("/api/v1/adapay")
public class AdapayLogController {

	private static final Set<String> LOG_TYPES = Set.of("merchant", "distributor", "dealer");

	private final AdapayLogListService adapayLogListService;

	public AdapayLogController(AdapayLogListService adapayLogListService) {
		this.adapayLogListService = adapayLogListService;
	}

	@Operation(
			summary = "操作日志列表",
			description =
					"按 JWT 租户 company_id + log_type 分页查询 adapay_operation_log（create_time 降序）："
							+ " log_type 必填，trim+小写后须为 merchant / distributor / dealer（否则「日志类型必填」）；"
							+ "page/page_size 必填正整数字符串（缺失/非整数/<1 报「页码必填」/「页条数必填」）；"
							+ "rel_id 可选整数（关联对象 id 精确过滤；空白/\"0\"/0 忽略；非整数报「rel_id 格式错误」"
							+ "embedded 400）。"
							+ " data 固定 {total_count,list}；行 3 键 content（中文文案）/create_time（Unix 秒）/"
							+ "create_date（yyyy-MM-dd HH:mm:ss，Asia/Shanghai；null 时空串）。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422（rel_id 为 400）。只读，无副作用。",
			operationId = "adapay.log.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（日志类型必填 / 页码必填 / 页条数必填 / log source type error）；"
								+ "rel_id 非整数时 data.status_code=400。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayLogListSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（1 条经销商重置密码日志）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"content\":\"用户admin重置了经销商示例经销商密码\","
															+ "\"create_time\":1700000000,"
															+ "\"create_date\":\"2023-11-15 06:13:20\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配日志",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-log-type",
											summary = "log_type 缺失/非法（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"日志类型必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-rel-id",
											summary = "rel_id 非整数（embedded 400，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"rel_id 格式错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.log.list")
	@GetMapping(value = "/log/list", name = "操作日志列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "日志类型；必填；trim+小写后须为 merchant / distributor / dealer",
							required = true,
							example = "dealer")
					@RequestParam(value = "log_type", required = false) String logType,
			@Parameter(description = "页码；必填正整数字符串，否则「页码必填」", required = true, example = "1")
					@RequestParam(value = "page", required = false) String page,
			@Parameter(description = "每页条数；必填正整数字符串，否则「页条数必填」", required = true, example = "20")
					@RequestParam(value = "page_size", required = false) String pageSize,
			@Parameter(
							description = "关联对象 id 精确过滤；可选整数；空白/0 忽略；非整数报「rel_id 格式错误」（embedded 400）",
							example = "1")
					@RequestParam(value = "rel_id", required = false) String relId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		String lt = logType == null ? "" : logType.trim().toLowerCase(Locale.ROOT);
		if (lt.isEmpty() || !LOG_TYPES.contains(lt)) {
			throw new ResourceException("日志类型必填");
		}
		int pageInt = parsePositiveIntQuery(page, "页码必填");
		int pageSizeInt = parsePositiveIntQuery(pageSize, "页条数必填");

		Map<String, Object> data =
				adapayLogListService.getList(companyId, lt, pageInt, pageSizeInt, relId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parsePositiveIntQuery(String raw, String resourceMessage) {
		String s = raw == null ? "" : raw.trim();
		if (s.isEmpty()) {
			throw new ResourceException(resourceMessage);
		}
		int v;
		try {
			v = Integer.parseInt(s);
		} catch (NumberFormatException e) {
			throw new ResourceException(resourceMessage);
		}
		if (v < 1) {
			throw new ResourceException(resourceMessage);
		}
		return v;
	}
}
