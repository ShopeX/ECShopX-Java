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
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataDateBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeGoodsDataActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeGoodsDataExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeGoodsDataListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.service.DatacubeShopRoutePermissionService;
import cn.shopex.ecshopx.datacube.service.goodsdata.AdminGoodsDataFilter;
import cn.shopex.ecshopx.datacube.service.goodsdata.AdminGoodsDataListService;
import cn.shopex.ecshopx.datacube.service.goodsdata.AdminGoodsDataParamBuilder;
import cn.shopex.ecshopx.datacube.service.goodsdata.GoodsDataExportFacadeService;
import cn.shopex.ecshopx.datacube.service.goodsdata.GoodsDataExportRequestParams;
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
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.ShopLog;

@AdminAuth
@ShopLog
@Tag(name = "管理端-数据立方商品统计", description = "商品按日统计列表与导出（datacube goodsdata）")
@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO)
@RestController("datacubeAdminV1GoodsData")
@RequestMapping("/api/v1/datacube")
public class GoodsDataController {

	private final CompanysActivationService companysActivationService;

	private final DatacubeShopRoutePermissionService datacubeShopRoutePermissionService;

	private final AdminGoodsDataParamBuilder adminGoodsDataParamBuilder;

	private final AdminGoodsDataListService adminGoodsDataListService;

	private final GoodsDataExportFacadeService goodsDataExportFacadeService;

	public GoodsDataController(
			CompanysActivationService companysActivationService,
			DatacubeShopRoutePermissionService datacubeShopRoutePermissionService,
			AdminGoodsDataParamBuilder adminGoodsDataParamBuilder,
			AdminGoodsDataListService adminGoodsDataListService,
			GoodsDataExportFacadeService goodsDataExportFacadeService) {
		this.companysActivationService = companysActivationService;
		this.datacubeShopRoutePermissionService = datacubeShopRoutePermissionService;
		this.adminGoodsDataParamBuilder = adminGoodsDataParamBuilder;
		this.adminGoodsDataListService = adminGoodsDataListService;
		this.goodsDataExportFacadeService = goodsDataExportFacadeService;
	}

	@Operation(
			summary = "获取商品统计数据",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（datacube.goods.data）失败 → 403 嵌入。"
							+ "**成功为 Dingo 信封仅 data 键（无 code/msg）**，两分支："
							+ "export 真 → data 恒 1 键 status=true（受理导出，异步生成文件）；"
							+ "否则 data 恒 1 键 list（**无 total_count**，行恒 7 键 no/sap_code/top_level/product/quantity/fix_price/settle_price，"
							+ "末行恒为总计行 no=\"总计\"；fix_price/settle_price 为分→元字符串 2 位 HALF_UP）。"
							+ "export 真值：null/空白/\"0\" → false；整数 ≠0 → true；非数值 → true。"
							+ "start/end 为 ISO yyyy-MM-dd，缺省均为昨天；格式无效 → **真实 400** 日期格式无效；"
							+ "start>end / end>昨天 / 跨度>30 天 → 200 嵌入 422（结束日期要大于等于开始日期 / 结束日期必须小于今天 / 最多查询30天内数据）。"
							+ "order_class 非空白 → 订单分类限制；act_id 多值/逗号分隔 → Long 列表（非法段丢弃）；merchant operator_type 按 JWT merchant_id 过滤。"
							+ "列表分支只读；export 分支异步入队导出。无 @RequestParam（全部经 request.getParameter 读取）。"
							+ "@Activated(datacube.goods.data) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "datacube.goods.data",
			parameters = {
				@Parameter(
						in = ParameterIn.QUERY,
						name = "start",
						description = "开始日期（ISO yyyy-MM-dd；缺省昨天；格式无效 → 真实 400 日期格式无效）",
						schema = @Schema(type = "string", example = "2026-11-29")),
				@Parameter(
						in = ParameterIn.QUERY,
						name = "end",
						description = "结束日期（ISO yyyy-MM-dd；缺省昨天；须 ≥start、≤昨天、跨度 ≤30 天，否则 422 嵌入）",
						schema = @Schema(type = "string", example = "2026-11-29")),
				@Parameter(
						in = ParameterIn.QUERY,
						name = "order_class",
						description = "订单分类（非空白 → 启用分类限制，trim 后过滤）",
						schema = @Schema(type = "string")),
				@Parameter(
						in = ParameterIn.QUERY,
						name = "act_id",
						description = "活动 id（可多值/逗号分隔；逐段 Long.parseLong，非法段丢弃）",
						schema = @Schema(type = "string", example = "1,2")),
				@Parameter(
						in = ParameterIn.QUERY,
						name = "export",
						description = "导出开关（null/空白/\"0\" → 列表分支；整数 ≠0 或非数值 → 导出分支 status=true）",
						schema = @Schema(type = "string", example = "1"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：Dingo 信封仅 data 键。export 真 → data 恒 1 键 status=true；"
								+ "否则 data 恒 1 键 list（行恒 7 键，末行总计行，无 total_count）。"
								+ "失败也走 HTTP 200：data.status_code=422（结束日期要大于等于开始日期 / 结束日期必须小于今天 /"
								+ " 最多查询30天内数据）/ 403（未激活・公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeGoodsDataListSuccessEnvelopeDoc.class,
													DatacubeGoodsDataExportSuccessEnvelopeDoc.class,
													DatacubeGoodsDataActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-list",
											summary = "列表分支（行 7 键 + 末行总计）",
											value =
													"{\"data\":{\"list\":[{\"no\":1,\"sap_code\":\"SAP001\",\"top_level\":\"食品\","
															+ "\"product\":\"进口牛奶\",\"quantity\":10,\"fix_price\":\"100.00\","
															+ "\"settle_price\":\"90.00\"},{\"no\":\"总计\",\"sap_code\":\"\","
															+ "\"top_level\":\"\",\"product\":\"\",\"quantity\":10,"
															+ "\"fix_price\":\"100.00\",\"settle_price\":\"90.00\"}]}}"),
									@ExampleObject(
											name = "success-export",
											summary = "导出分支（恒 status=true）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-range",
											summary = "日期范围校验（嵌入 422）",
											value = "{\"data\":{\"message\":\"最多查询30天内数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【datacube.goods.data】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（平铺 ApiResult，NON_NULL data 省略，不受 DingoResponse 影响）："
								+ "start/end 非 ISO 日期 → BadRequestException（badRequest 缺省 NONE）→ {code:400,msg:日期格式无效}。"
								+ "无 @RequestParam，故无类型不匹配形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														DatacubeCompanyDataDateBadRequestEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "date-invalid",
												summary = "start/end 格式无效",
												value = "{\"code\":400,\"msg\":\"日期格式无效\"}"))),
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
								+ "company_id 非数值（NumberFormatException）/导出入队或 DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "datacube.goods.data")
	@GetMapping(value = "/goodsdata", name = "获取商品统计数据")
	public ResponseEntity<?> getGoodsData(@Parameter(hidden = true) HttpServletRequest request) {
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
		datacubeShopRoutePermissionService.assertGoodsData(user);

		AdminGoodsDataFilter filter = adminGoodsDataParamBuilder.build(request, user);

		if (GoodsDataExportRequestParams.isExportTrue(request)) {
			goodsDataExportFacadeService.submitExport(filter);
			Map<String, Object> data = new LinkedHashMap<>();
			data.put("status", true);
			return ResponseEntity.ok(Map.of("data", data));
		}

		List<Map<String, Object>> list = adminGoodsDataListService.getGoodsDataList(filter);
		return ResponseEntity.ok(Map.of("data", Map.of("list", list)));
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
