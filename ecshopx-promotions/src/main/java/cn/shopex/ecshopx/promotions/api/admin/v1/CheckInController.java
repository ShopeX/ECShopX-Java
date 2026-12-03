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

package cn.shopex.ecshopx.promotions.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsCheckInListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsCheckInListParamTypeFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsCheckInListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.checkin.CheckInAdminListService;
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
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-签到", description = "签到记录列表（promotions checkin）")
@RestController("promotionsAdminV1CheckIn")
@RequestMapping("/api/v1/promotions/checkin")
public class CheckInController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final CheckInAdminListService checkInAdminListService;

	public CheckInController(CheckInAdminListService checkInAdminListService) {
		this.checkInAdminListService = checkInAdminListService;
	}

	@Operation(
			summary = "签到记录列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 6 query：user_id/page/pageSize 强类型（**非数字 → 真实 400「参数类型错误: {name}」**）；"
							+ "user_id>0 精确过滤（优先于 mobile）；否则 mobile 查会员（查有 → uid 过滤；**查无 → 只返回匿名行 user_id IS NULL**）；"
							+ "start_date/end_date（yyyy-MM-dd → create_time yyyyMMdd 整数 ≥/≤，独立生效；**任一格式非法 → 直接成功空列表**）；"
							+ "page/pageSize 缺省 1/20（**<1 → list=[] 但 total_count 仍真实计数**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Integer）/list"
							+ "（行 6 键基础 + 条件 user_name：会员查有且 username 空白 → 匿名用户，本地化）。create_time DESC。"
							+ "副作用：无（只读 + 会员摘要 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(Promotions.checkin.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.checkin.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 6 键 + 条件 user_name）；"
								+ "日期非法/分页 <1 也走成功空列表形态。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsCheckInListSuccessEnvelopeDoc.class,
													PromotionsCheckInListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "签到记录（含条件 user_name）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1,\"company_id\":1,\"user_id\":2,\"create_time\":20261204,"
															+ "\"tag\":null,\"created\":1764806400,\"user_name\":\"user2\"}]}}"),
									@ExampleObject(
											name = "success-invalid-date",
											summary = "日期格式非法（成功空列表）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.checkin.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleTypeMismatch）：user_id/page/pageSize 非数字 → "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: {name}\"}（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsCheckInListParamTypeFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: user_id\"}"))),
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
	@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
			description = "会员用户 ID（Long；>0 精确过滤，优先于 mobile；非数字 → 真实 400「参数类型错误: user_id」）",
			schema = @Schema(type = "integer"), example = "2")
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "会员手机号（user_id 未提供/>0 不成立时生效；查会员：查有 → uid 过滤；查无 → 只返回匿名行）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "start_date", required = false,
			description = "签到日期下界（yyyy-MM-dd → create_time yyyyMMdd ≥；**格式非法 → 成功空列表**）",
			schema = @Schema(type = "string"), example = "2026-12-01")
	@Parameter(in = ParameterIn.QUERY, name = "end_date", required = false,
			description = "签到日期上界（yyyy-MM-dd → create_time ≤；独立生效；非法同 start_date）",
			schema = @Schema(type = "string"), example = "2026-12-04")
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（Integer 缺省 1；<1 → list=[] 但 total_count 真实；非数字 → 真实 400）",
			schema = @Schema(type = "integer", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（Integer 缺省 20；<1 同 page；非数字 → 真实 400）",
			schema = @Schema(type = "integer", defaultValue = "20"), example = "20")
	@Activated(routeAlias = "Promotions.checkin.list")
	@GetMapping(value = "/getlist", name = "签到记录列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCheckInList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "user_id", required = false) Long userId,
			@Parameter(hidden = true) @RequestParam(name = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(name = "start_date", required = false) String startDate,
			@Parameter(hidden = true) @RequestParam(name = "end_date", required = false) String endDate,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false) Integer page,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false) Integer pageSize) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		return ResponseEntity.ok(
				ApiResult.ok(checkInAdminListService.getCheckInList(
						companyId, userId, mobile, startDate, endDate, page, pageSize, locale)));
	}

	private static Map<String, Object> readOperatorJwtMap(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		LinkedHashMap<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			Object k = e.getKey();
			if (k != null) {
				out.put(k.toString(), e.getValue());
			}
		}
		return out;
	}

	private static long readCompanyIdFromOperatorJwtMap(Map<String, Object> ud) {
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
}
