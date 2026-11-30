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

package cn.shopex.ecshopx.datacube.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysParamTypeMismatchEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataDateBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeDistributorDataActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeDistributorDataAggregatedSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeDistributorDataSingleSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.service.DatacubeShopRoutePermissionService;
import cn.shopex.ecshopx.datacube.service.distributordata.AdminDistributorDataReadService;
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
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.ShopLog;

@AdminAuth
@ShopLog
@Tag(name = "管理端-数据立方门店统计", description = "商城门店（分销员）按日统计数据查询（datacube distributordata）")
@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO)
@RestController("datacubeAdminV1DistributorData")
@RequestMapping("/api/v1/datacube")
public class DistributorDataController {

	private final CompanysActivationService companysActivationService;

	private final DatacubeShopRoutePermissionService datacubeShopRoutePermissionService;

	private final AdminDistributorDataReadService adminDistributorDataReadService;

	public DistributorDataController(
			CompanysActivationService companysActivationService,
			DatacubeShopRoutePermissionService datacubeShopRoutePermissionService,
			AdminDistributorDataReadService adminDistributorDataReadService) {
		this.companysActivationService = companysActivationService;
		this.datacubeShopRoutePermissionService = datacubeShopRoutePermissionService;
		this.adminDistributorDataReadService = adminDistributorDataReadService;
	}

	@Operation(
			summary = "获取商城门店统计数据",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（datacube.distributor.data）失败 → 403 嵌入。"
							+ "**成功为 Dingo 信封仅 data 键（无 code/msg）**，两种形态："
							+ "单门店分支（distributor_id 解析为 Long）data 恒 2 键 total_count（Integer）+ list（行恒 16 键，固定 1/90、count_date 升序）；"
							+ "聚合分支（staff 多门店 JWT distributor_ids 列表 / merchant 且 distributor_id=all）data **恒 1 键 list（无 total_count）**，"
							+ "行恒 13 键（SQL GROUP BY count_date：count_date/company_id + 11 SUM 聚合列）。"
							+ "distributor_id：distributor operator_type 取 JWT（缺失 → 422 店铺必须选择）；"
							+ "其他取 query：all（仅 merchant）/空白→0/数值→Long/非数值 → 422 参数错误；非 distributor 且未选 → 422 店铺必须选择。"
							+ "start/end 为 ISO yyyy-MM-dd：缺省 now-7d/now-1d；格式无效 → **真实 400** 日期格式无效；"
							+ "start>end / end>昨天 / 跨度>90 → 200 嵌入 422。page/pageSize 为 Integer 但**被忽略**（固定 1/90）；非数值 → 真实 400 参数类型错误。"
							+ "只读，无副作用（ShopLogInterceptor 跳过 GET）。"
							+ "@Activated(datacube.distributor.data) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "datacube.distributor.data")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：Dingo 信封仅 data 键。单门店分支 data 恒 2 键 total_count + list（行 16 键）；"
								+ "聚合分支 data 恒 1 键 list（行 13 键，无 total_count）。"
								+ "失败也走 HTTP 200：data.status_code=422（结束日期要大于等于开始日期 / 结束日期必须小于当前日期 /"
								+ " 最多查询90天内数据 / 店铺必须选择 / 参数错误）/ 403（未激活・公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeDistributorDataSingleSuccessEnvelopeDoc.class,
													DatacubeDistributorDataAggregatedSuccessEnvelopeDoc.class,
													DatacubeDistributorDataActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-single",
											summary = "单门店分支（行 16 键 + total_count）",
											value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"count_date\":\"2026-11-29\","
															+ "\"company_id\":1,\"distributor_id\":1,\"member_count\":3,"
															+ "\"aftersales_count\":0,\"refunded_count\":0,\"amount_payed_count\":10000,"
															+ "\"amount_point_payed_count\":0,\"order_count\":5,\"order_point_count\":0,"
															+ "\"order_payed_count\":4,\"order_point_payed_count\":0,\"gmv_count\":12000,"
															+ "\"gmv_point_count\":0,\"merchant_id\":0}]}}"),
									@ExampleObject(
											name = "success-aggregated",
											summary = "聚合分支（行 13 键，无 total_count）",
											value =
													"{\"data\":{\"list\":[{\"count_date\":\"2026-11-29\",\"company_id\":1,"
															+ "\"member_count\":3,\"aftersales_count\":0,\"refunded_count\":0,"
															+ "\"amount_payed_count\":10000,\"amount_point_payed_count\":0,"
															+ "\"order_count\":5,\"order_point_count\":0,\"order_payed_count\":4,"
															+ "\"order_point_payed_count\":0,\"gmv_count\":12000,\"gmv_point_count\":0}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "单门店无数据（total_count=0，list=[]）",
											value = "{\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-shop-required",
											summary = "未选门店（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺必须选择\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-range",
											summary = "日期范围校验（嵌入 422）",
											value = "{\"data\":{\"message\":\"最多查询90天内数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【datacube.distributor.data】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400 双形态（均平铺 ApiResult，NON_NULL data 省略，不受 DingoResponse 影响）："
								+ "page/pageSize 非数值（Integer 类型不匹配）→ {code:400,msg:参数类型错误: 参数名}；"
								+ "start/end 非 ISO 日期 → BadRequestException（badRequest 缺省 NONE）→ {code:400,msg:日期格式无效}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysParamTypeMismatchEnvelopeDoc.class,
													DatacubeCompanyDataDateBadRequestEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "type-mismatch",
											summary = "page/pageSize 非数值",
											value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"),
									@ExampleObject(
											name = "date-invalid",
											summary = "start/end 格式无效",
											value = "{\"code\":400,\"msg\":\"日期格式无效\"}")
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
													DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc.class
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
	@Activated(routeAlias = "datacube.distributor.data")
	@GetMapping(value = "/distributordata", name = "获取商城门店统计数据")
	public ResponseEntity<Map<String, Object>> getDistributorData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "开始日期（ISO yyyy-MM-dd；缺省 now-7d；格式无效 → 真实 400 日期格式无效）",
					schema = @Schema(type = "string", example = "2026-11-22"))
			@RequestParam(name = "start", required = false) String ignoredStart,
			@Parameter(
					description = "结束日期（ISO yyyy-MM-dd；缺省 now-1d；须 ≥start、≤昨天、跨度 ≤90 天，否则 422 嵌入）",
					schema = @Schema(type = "string", example = "2026-11-29"))
			@RequestParam(name = "end", required = false) String ignoredEnd,
			@Parameter(
					description =
							"门店 id（distributor operator_type 取 JWT；其他取 query：all 仅 merchant・空白→0・数值→Long・"
									+ "非数值 → 422 参数错误；非 distributor 未选 → 422 店铺必须选择）",
					schema = @Schema(type = "string", example = "1"))
			@RequestParam(name = "distributor_id", required = false) String ignoredDistributorId,
			@Parameter(
					description = "页码（Integer，**被忽略**：服务固定第 1 页；非数值 → 真实 400 参数类型错误）",
					schema = @Schema(type = "integer"))
			@RequestParam(name = "page", required = false) Integer ignoredPage,
			@Parameter(
					description = "每页条数（Integer，**被忽略**：服务固定 90；非数值 → 真实 400 参数类型错误）",
					schema = @Schema(type = "integer"))
			@RequestParam(name = "pageSize", required = false) Integer ignoredPageSize) {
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
		datacubeShopRoutePermissionService.assertDistributorData(user);

		Map<String, Object> inner = adminDistributorDataReadService.getDistributorDataResult(request, user);
		return ResponseEntity.ok(Map.of("data", inner));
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
}
