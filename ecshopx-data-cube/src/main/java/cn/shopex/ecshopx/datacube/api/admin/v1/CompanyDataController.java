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
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataCompanySuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataDateBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataMerchantSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc;
import cn.shopex.ecshopx.datacube.service.DatacubeShopRoutePermissionService;
import cn.shopex.ecshopx.datacube.service.companydata.AdminCompanyDataReadService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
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
@Tag(name = "管理端-数据立方商城统计", description = "商城/商户按日统计数据查询（datacube companydata）")
@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO)
@RestController("datacubeAdminV1CompanyData")
@RequestMapping("/api/v1/datacube")
public class CompanyDataController {

	private final CompanysActivationService companysActivationService;

	private final DatacubeShopRoutePermissionService datacubeShopRoutePermissionService;

	private final AdminCompanyDataReadService adminCompanyDataReadService;

	public CompanyDataController(
			CompanysActivationService companysActivationService,
			DatacubeShopRoutePermissionService datacubeShopRoutePermissionService,
			AdminCompanyDataReadService adminCompanyDataReadService) {
		this.companysActivationService = companysActivationService;
		this.datacubeShopRoutePermissionService = datacubeShopRoutePermissionService;
		this.adminCompanyDataReadService = adminCompanyDataReadService;
	}

	@Operation(
			summary = "获取商城统计数据",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}"
							+ "（类级 unauthorized 缺省 false，原文透出）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入「未激活或者被禁止登入」；"
							+ "路由权限（datacube.company.data）失败 → 403 嵌入。"
							+ "**成功为 Dingo 信封仅 data 键（无 code/msg）**，data 恒 2 键 total_count（全量计数 Integer）"
							+ "+ list（固定第 1 页、每页 90、count_date 升序）。"
							+ "operator_type=merchant → 商户分支（行 15 键，merchant_id 取自 JWT 过滤，order_class/act_id 不生效）；"
							+ "否则商城分支（行 12 键，order_class 非空白且 ≠0 → eq order_class+act_id，否则 isNull order_class+act_id=0）。"
							+ "start/end 为 ISO yyyy-MM-dd：缺省 now-7d/now-1d；格式无效 → **真实 400** {code:400,msg:日期格式无效}"
							+ "（badRequest 缺省 NONE）；start>end / end>昨天 / 跨度>90 天 → HTTP 200 + data.status_code=422（ResourceException）。"
							+ "page/pageSize 为 Integer 但**被忽略**（固定 1/90）；非数值 → 真实 400 参数类型错误。"
							+ "只读，无副作用（ShopLogInterceptor 跳过 GET）。"
							+ "@Activated(datacube.company.data) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "datacube.company.data",
			parameters = {
				@Parameter(
						in = ParameterIn.QUERY,
						name = "start",
						description = "开始日期（ISO yyyy-MM-dd；缺省 now-7d；格式无效 → 真实 400 日期格式无效）",
						schema = @Schema(type = "string", example = "2026-11-22")),
				@Parameter(
						in = ParameterIn.QUERY,
						name = "end",
						description =
								"结束日期（ISO yyyy-MM-dd；缺省 now-1d；须 ≥start、≤昨天、跨度 ≤90 天，否则 422 嵌入；"
										+ "格式无效 → 真实 400 日期格式无效）",
						schema = @Schema(type = "string", example = "2026-11-29")),
				@Parameter(
						in = ParameterIn.QUERY,
						name = "order_class",
						description =
								"订单分类（仅商城分支生效；非空白且 ≠\"0\" → eq order_class + eq act_id；"
										+ "否则 isNull order_class + act_id=0；merchant 分支忽略）",
						schema = @Schema(type = "string")),
				@Parameter(
						in = ParameterIn.QUERY,
						name = "act_id",
						description =
								"活动 id（仅商城分支且 order_class 生效时读取；String→Long，空白/非数值归 0；merchant 分支忽略）",
						schema = @Schema(type = "string", example = "0"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：Dingo 信封仅 data 键，data 恒 2 键 total_count + list"
								+ "（商城分支行 12 键 / merchant 分支行 15 键）。"
								+ "失败也走 HTTP 200：data.status_code=422（结束日期要大于等于开始日期 /"
								+ " 结束日期必须小于当前日期 / 最多查询90天内数据）/ 403（未激活・公司未激活/禁用・路由无权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeCompanyDataCompanySuccessEnvelopeDoc.class,
													DatacubeCompanyDataMerchantSuccessEnvelopeDoc.class,
													DatacubeCompanyDataActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-company",
											summary = "商城分支（行 12 键；仅 data 信封）",
											value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"count_date\":\"2026-11-29\","
															+ "\"company_id\":1,\"member_count\":3,\"aftersales_count\":0,"
															+ "\"refunded_count\":0,\"amount_payed_count\":10000,\"order_count\":5,"
															+ "\"order_payed_count\":4,\"gmv_count\":12000,\"order_class\":null,"
															+ "\"act_id\":0}]}}"),
									@ExampleObject(
											name = "success-merchant",
											summary = "merchant 分支（行 15 键）",
											value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"count_date\":\"2026-11-29\","
															+ "\"company_id\":1,\"member_count\":3,\"aftersales_count\":0,"
															+ "\"refunded_count\":0,\"amount_payed_count\":10000,"
															+ "\"amount_point_payed_count\":0,\"order_count\":5,\"order_point_count\":0,"
															+ "\"order_payed_count\":4,\"order_point_payed_count\":0,\"gmv_count\":12000,"
															+ "\"gmv_point_count\":0,\"merchant_id\":1}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list=[]）",
											value = "{\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-range",
											summary = "日期范围校验（嵌入 422）",
											value = "{\"data\":{\"message\":\"最多查询90天内数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【datacube.company.data】\","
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
	@Activated(routeAlias = "datacube.company.data")
	@GetMapping(value = "/companydata", name = "获取商城统计数据")
	public ResponseEntity<Map<String, Object>> getCompanyData(
			@Parameter(hidden = true) HttpServletRequest request,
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
		datacubeShopRoutePermissionService.assertCompanyData(user);

		Map<String, Object> inner = adminCompanyDataReadService.getCompanyDataResult(request, user);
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
