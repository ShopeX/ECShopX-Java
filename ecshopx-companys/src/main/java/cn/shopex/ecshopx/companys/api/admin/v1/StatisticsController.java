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

package cn.shopex.ecshopx.companys.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.companys.service.statistics.CompanysDashboardStatisticsService;
import cn.shopex.ecshopx.companys.service.statistics.CompanysNoticeStatisticsService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysDashboardStatisticsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysNoticeStatisticsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Companys 商城统计（管理端）", description = "商城订单统计与总量提醒统计")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RestController("companysAdminV1Statistics")
@RequestMapping("/api/v1")
public class StatisticsController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final CompanysNoticeStatisticsService companysNoticeStatisticsService;
	private final CompanysDashboardStatisticsService companysDashboardStatisticsService;

	public StatisticsController(
			CompanysNoticeStatisticsService companysNoticeStatisticsService,
			CompanysDashboardStatisticsService companysDashboardStatisticsService) {
		this.companysNoticeStatisticsService = companysNoticeStatisticsService;
		this.companysDashboardStatisticsService = companysDashboardStatisticsService;
	}

	@Operation(
			summary = "获取商城订单统计信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001；merchant_id/operator_id 缺失/非法归 0）。日期基准 Asia/Shanghai。"
							+ " **三分支**：① is_app truthy（trim 非空非 \"0\" 非数值 0）→ today_data（6 键订单统计"
							+ "+real_deposit，shop_id 非空白按店前缀统计）+ apis（5 键 0/1，按角色菜单别名，distributor 用菜单版本 3）；"
							+ "② operator_type=merchant → today_data/yesterday_data（各 6 键，按 JWT merchant_id 前缀，"
							+ "**无 real_deposit**）+ notice_data（3 键）；③ 默认 → today_data/yesterday_data（各 7 键含"
							+ " real_deposit）+ notice_data（7 键）+ member_data（近 7 天 yyyyMMdd 日期键升序 × 3 键槽位；"
							+ "历史日 statistics 表、今日 Redis SCARD）。"
							+ " 订单统计=Redis OrderPayStatistics:{normal|service}:{id}:{yyyyMMdd} hash 累加 + 支付会员 SCARD；"
							+ "客单价整除。副作用：无（只读 Redis/DB）。无业务失败分支。",
			operationId = "company.real.statistics")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data=分支键集（app 2 键 / merchant 3 键 / 默认 4 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysDashboardStatisticsSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-admin",
											summary = "默认分支（today/yesterday 7 键 + notice 7 键 + member_data 日期键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"today_data\":{\"real_payed_fee\":128800,\"real_payed_orders\":12,"
															+ "\"real_refunded_fee\":3000,\"real_aftersale_count\":2,"
															+ "\"real_payed_members\":8,\"real_atv\":16100,\"real_deposit\":50000},"
															+ "\"yesterday_data\":{\"real_payed_fee\":98000,\"real_payed_orders\":9,"
															+ "\"real_refunded_fee\":0,\"real_aftersale_count\":1,"
															+ "\"real_payed_members\":7,\"real_atv\":14000,\"real_deposit\":20000},"
															+ "\"notice_data\":{\"wait_delivery_count\":12,"
															+ "\"warning_goods_count\":\"3 (自营) / 8 (全部)  \","
															+ "\"warning_goods_count_plat\":3,\"started_seckill_count\":2,"
															+ "\"started_gtoups_count\":1,\"aftersales_count\":4,"
															+ "\"refund_errorlogs_count\":0},"
															+ "\"member_data\":{\"20231114\":{\"newAddMember\":2,\"vipMember\":1,\"svipMember\":0},"
															+ "\"20231115\":{\"newAddMember\":5,\"vipMember\":2,\"svipMember\":1}}}}"),
									@ExampleObject(
											name = "success-app",
											summary = "is_app 分支（today_data 7 键 + apis 5 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"today_data\":{\"real_payed_fee\":128800,\"real_payed_orders\":12,"
															+ "\"real_refunded_fee\":3000,\"real_aftersale_count\":2,"
															+ "\"real_payed_members\":8,\"real_atv\":16100,\"real_deposit\":50000},"
															+ "\"apis\":{\"order\":1,\"aftersales\":1,\"order_ziti\":1,"
															+ "\"items\":0,\"users\":1}}}"),
									@ExampleObject(
											name = "success-merchant",
											summary = "merchant 分支（today/yesterday 6 键无 real_deposit + notice 3 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"today_data\":{\"real_payed_fee\":66000,\"real_payed_orders\":6,"
															+ "\"real_refunded_fee\":0,\"real_aftersale_count\":0,"
															+ "\"real_payed_members\":5,\"real_atv\":13200},"
															+ "\"yesterday_data\":{\"real_payed_fee\":52000,\"real_payed_orders\":5,"
															+ "\"real_refunded_fee\":1000,\"real_aftersale_count\":1,"
															+ "\"real_payed_members\":4,\"real_atv\":13000},"
															+ "\"notice_data\":{\"wait_delivery_count\":3,\"aftersales_count\":1,"
															+ "\"refund_errorlogs_count\":0}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【company.real.statistics】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如 Redis/数据库不可用）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "company.real.statistics")
	@GetMapping(value = "/getStatistics", name = "获取商城订单统计信息")
	public ApiResult<LinkedHashMap<String, Object>> getDataList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "App 模式（trim 非空且非 \"0\" 且非数值 0 即 truthy；truthy 时返回 today_data+apis 分支）",
					example = "1")
			@RequestParam(name = "is_app", required = false) String isAppRaw,
			@Parameter(
					description = "门店 id（仅 is_app 分支生效：非空白时订单统计按 {shop_id}_ 前缀字段/集合；否则全公司）",
					example = "5")
			@RequestParam(name = "shop_id", required = false) String shopIdRaw) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		String operatorType = readOperatorType(jwt);
		long merchantId = readLongJwtField(jwt, "merchant_id");
		long operatorId = readLongJwtField(jwt, "operator_id");
		boolean isApp = isAppQueryTruthy(isAppRaw);
		return ApiResult.ok(
				companysDashboardStatisticsService.getDataList(
						companyId, isApp, shopIdRaw, operatorType, merchantId, operatorId));
	}

	@Operation(
			summary = "获取商城总量统计",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。无显式入参。data 恒 7 键（fillAdminNoticeCounts）："
							+ "待发货订单数 / 库存预警文案（i18n，缺省「{plat} (自营) / {all} (全部)  」，阈值取平台 warning store）"
							+ "/ 自营低库存数 / 进行中秒杀数 / 进行中拼团数（**键名拼写 started_gtoups_count**）"
							+ "/ 待处理售后数 / 未重提交退款异常数。计数超 int 截断为 Integer.MAX_VALUE。"
							+ " 语言随 LocaleContext（country_code/Accept-Language）影响预警文案。"
							+ " 副作用：无（只读多表 COUNT）。无业务失败分支。",
			operationId = "company.notice.statistics")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。ApiResult code=200、msg=success、data=总量统计 7 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysNoticeStatisticsSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "总量统计（7 键全量）",
												value =
														"{\"code\":200,\"msg\":\"success\",\"data\":{\"wait_delivery_count\":12,"
																+ "\"warning_goods_count\":\"3 (自营) / 8 (全部)  \","
																+ "\"warning_goods_count_plat\":3,\"started_seckill_count\":2,"
																+ "\"started_gtoups_count\":1,\"aftersales_count\":4,"
																+ "\"refund_errorlogs_count\":0}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【company.notice.statistics】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "company.notice.statistics")
	@GetMapping(value = "/getNoticeStatistics", name = "获取商城总量统计")
	public ApiResult<LinkedHashMap<String, Object>> getOrderStatusCount(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		return ApiResult.ok(companysNoticeStatisticsService.getOrderStatusCount(companyId));
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readOperatorJwtMap(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		return (Map<String, Object>) (Map<?, ?>) ud;
	}

	private static String readOperatorType(Map<String, Object> jwt) {
		Object v = jwt.get("operator_type");
		return v == null ? "" : v.toString().trim();
	}

	private static long readLongJwtField(Map<String, Object> jwt, String key) {
		Object v = jwt.get(key);
		if (v == null) {
			return 0L;
		}
		try {
			return v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static boolean isAppQueryTruthy(String raw) {
		if (raw == null) {
			return false;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return false;
		}
		if ("0".equals(t)) {
			return false;
		}
		try {
			if (Long.parseLong(t) == 0L) {
				return false;
			}
		} catch (NumberFormatException ignored) {
			return true;
		}
		return true;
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
}
