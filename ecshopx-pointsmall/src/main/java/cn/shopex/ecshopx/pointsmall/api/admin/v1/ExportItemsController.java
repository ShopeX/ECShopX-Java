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

package cn.shopex.ecshopx.pointsmall.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallGoodsExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallGoodsExportBizFailEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallGoodsExportBodyDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallGoodsExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.pointsmall.service.PointsmallExportItemsDataService;
import cn.shopex.ecshopx.pointsmall.service.dto.PointsmallExportItemsDataResult;
import cn.shopex.ecshopx.pointsmall.web.PointsmallAdminRequestMerge;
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
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO, badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true, notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-点商城商品导出", description = "积分商品导出（pointsmall goods export）")
@RestController("pointsmallExportItemsAdminV1")
@RequestMapping("/api/v1/pointsmall")
public class ExportItemsController {

	private final PointsmallExportItemsDataService pointsmallExportItemsDataService;

	public ExportItemsController(PointsmallExportItemsDataService pointsmallExportItemsDataService) {
		this.pointsmallExportItemsDataService = pointsmallExportItemsDataService;
	}

	@Operation(
			summary = "导出商品信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/**空 Map** → UnauthorizedException「未登录」→ 真实 401 包装信封 code=401001；"
							+ "**company_id/operator_id 缺失/非数字 → BadRequest「缺少企业或操作员上下文」→ HTTP 200 嵌入 422**，非 401）。"
							+ "入参双通道：JSON CT → merged=query+body（body 覆盖）；非 JSON 有 body 仅 body，无 body 仅 query。"
							+ "消费 17 键（真值判定 ValuePresence：null/false/0/\"0\"/空集合无效）：templates_id/regions_id（数组逗号拼接）/"
							+ "keywords（item_name 模糊）/nospec（键存在即透传）/approve_status（processing・rejected → audit_status）/"
							+ "item_id（单值/List/Map values）/main_cat_id（类目展开）/category（类目树 item_id，**空 → 空预览不入队**，与 item_id 交集）/"
							+ "item_type（**缺省 services**）/store_gt・store_lt（≠0）/price_gt・price_lt（数值非 0 → point 比较）/"
							+ "special_type（仅 normal/drug）/brand_id（≠0）/item_bn（预查 default_item_id，**查无 → 空预览**）/is_sku（Boolean 或严格 \"true\"）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：入队 {status:true} /"
							+ "空预览 {list:[],total_count:0}（category 树空或 item_bn 查无，不入队）。"
							+ "副作用：类目/货号预查 SELECT + 导出任务入队（PointsmallItemsExportFileJob，**local SYNC / 否则 ASYNC Redis slow**）；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(pointsmall.goods.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "pointsmall.goods.export",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "导出商品信息请求体（17 键全可选过滤；同名 query 等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PointsmallGoodsExportBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"keywords\":\"示例\",\"approve_status\":\"onsale\",\"item_type\":\"services\","
																			+ "\"store_gt\":0,\"is_sku\":false}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data {status:true}（入队）或 {list:[],total_count:0}（空预览）。"
								+ "业务失败：data.status_code=422「缺少企业或操作员上下文」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PointsmallGoodsExportSuccessEnvelopeDoc.class,
													PointsmallGoodsExportBizFailEnvelopeDoc.class,
													PointsmallGoodsExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务入队（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-empty-preview",
											summary = "类目树空/货号查无（空预览，不入队）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-context",
											summary = "JWT 上下文缺失（嵌入 422，非 401）",
											value = "{\"data\":{\"message\":\"缺少企业或操作员上下文\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【pointsmall.goods.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。"
								+ "**company_id/operator_id 非法不走本形态（嵌入 422）**。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；templates_id 等强转 NumberFormatException"
								+ "（真值但非数字）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "pointsmall.goods.export")
	@PostMapping(value = "/goods/export", name = "导出商品信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> exportItemsData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> ud = new LinkedHashMap<>((Map<String, Object>) jwtMap);
		long companyId = readOperatorContextLong(ud, "company_id");
		long operatorId = readOperatorContextLong(ud, "operator_id");
		Map<String, Object> merged = PointsmallAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		PointsmallExportItemsDataResult r = pointsmallExportItemsDataService.submit(companyId, operatorId, merged);
		if (r instanceof PointsmallExportItemsDataResult.EmptyPreview) {
			return ResponseEntity.ok(ApiResult.ok(Map.of("list", List.of(), "total_count", 0)));
		}
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static long readOperatorContextLong(Map<String, Object> ud, String key) {
		Object v = ud.get(key);
		if (v == null) {
			throw new BadRequestException("缺少企业或操作员上下文");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("缺少企业或操作员上下文");
		}
	}
}
