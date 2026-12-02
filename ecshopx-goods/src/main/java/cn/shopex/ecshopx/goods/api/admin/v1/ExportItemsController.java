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

package cn.shopex.ecshopx.goods.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCodeExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCodeExportBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCodeExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsExportApiFileNameBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsExportApiFileNameSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsExportBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagExportBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsTagExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.service.export.ExportItemsApiFileNameService;
import cn.shopex.ecshopx.goods.service.export.ExportItemsCodeDataOrchestratorService;
import cn.shopex.ecshopx.goods.service.export.ExportItemsDataOrchestratorService;
import cn.shopex.ecshopx.goods.service.export.ExportItemsTagDataOrchestratorService;
import cn.shopex.ecshopx.goods.service.export.dto.ExportItemsApiFileNameResult;
import cn.shopex.ecshopx.goods.service.export.dto.ExportItemsCodeOrchestratorResult;
import cn.shopex.ecshopx.goods.service.export.dto.ExportItemsDataOrchestratorResult;
import cn.shopex.ecshopx.goods.service.export.dto.ExportItemsTagOrchestratorResult;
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
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true
)
@AdminAuth
@ShopLog
@Tag(name = "管理端-商品导出", description = "商品/标签/商品码导出与 API 文件名（goods export）")
@RestController("goodsAdminV1ExportItems")
@RequestMapping("/api/v1/goods")
public class ExportItemsController {

	private final ExportItemsCodeDataOrchestratorService exportItemsCodeDataOrchestratorService;
	private final ExportItemsDataOrchestratorService exportItemsDataOrchestratorService;
	private final ExportItemsTagDataOrchestratorService exportItemsTagDataOrchestratorService;
	private final ExportItemsApiFileNameService exportItemsApiFileNameService;

	public ExportItemsController(ExportItemsCodeDataOrchestratorService exportItemsCodeDataOrchestratorService,
			ExportItemsDataOrchestratorService exportItemsDataOrchestratorService,
			ExportItemsTagDataOrchestratorService exportItemsTagDataOrchestratorService,
			ExportItemsApiFileNameService exportItemsApiFileNameService) {
		this.exportItemsCodeDataOrchestratorService = exportItemsCodeDataOrchestratorService;
		this.exportItemsDataOrchestratorService = exportItemsDataOrchestratorService;
		this.exportItemsTagDataOrchestratorService = exportItemsTagDataOrchestratorService;
		this.exportItemsApiFileNameService = exportItemsApiFileNameService;
	}

	@Operation(
			summary = "导出商品API文件名",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」（类级 unauthorized=true → **真实 HTTP 401 包装信封** 401001）；"
							+ "company_id/operator_id 缺失/非数字 → BadRequest「{key} 缺失或无效」（类级 DINGO_422 → HTTP 仍 200 + data.status_code=422）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form + body 合并（body 覆盖；Activated 选店 distributor_id 注入）；"
							+ "全部键可选过滤（28 键，见 schema）；item_holder 归一 item_source（supplier/self/platform），source 兜底；**export_type 被忽略**。"
							+ "rebate 须 0..3（否则 422「rebate 参数无效」）；"
							+ "supplier_name/category/tag_id/distributor_id/item_id 过滤无命中 → 对应 422 文案（没有符合条件的供应商商品 / 指定的分类下没有商品 /"
							+ " 指定的标签下没有商品 / 没有符合条件的商品 / 没有符合条件的店铺 / 不存在店铺商品）；store_gt/store_lt 非数字 → 真实 500；"
							+ "过滤 JSON 序列化失败 → 422「导出参数序列化失败」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：**item_bn 模糊无命中 → {list:[],total_count:0}**；"
							+ "否则过滤 JSON 写 Redis（export_key:{url}，TTL 86400s）→ {url}（Unix 秒 + 3 位随机数 111..999 拼接字符串，供后续导出 API 取回过滤）。"
							+ "副作用：Redis 写入（24h 过期）；无 dispatch、无同步写库。"
							+ "@Activated(goods.export，与 /export 共用别名) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "goods.exportApiFileName",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "导出商品 API 文件名入参（@FlexibleBody；全部键可选过滤；export_type 被忽略；同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsExportApiFileNameBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-filter",
														summary = "按上架状态过滤（返回 url 形态）",
														value = "{\"item_type\":\"normal\",\"approve_status\":\"onsale\"}"),
												@ExampleObject(
														name = "body-item-bn",
														summary = "按货号/条码过滤（无命中返回空列表形态）",
														value = "{\"item_bn\":\"BN001\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 双形态——过滤已缓存 {url}；item_bn 无命中 {list:[],total_count:0}。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（company_id 缺失或无效 / operator_id 缺失或无效 /"
								+ " rebate 参数无效 / 没有符合条件的供应商商品 / 指定的分类下没有商品 / 指定的标签下没有商品 /"
								+ " 没有符合条件的商品 / 没有符合条件的店铺 / 不存在店铺商品 / 导出参数序列化失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsExportApiFileNameSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													GoodsExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-url",
											summary = "过滤已缓存（data.url 文件名后缀）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"url\":\"1764567890123\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "item_bn 无命中（空列表形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-rebate",
											summary = "rebate 非法（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"rebate 参数无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException 经类级 unauthorized=true 包装 → {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailWrappedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-wrapped",
												value =
														"{\"data\":{\"message\":\"Unable to authenticate user.\","
																+ "\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；store_gt/store_lt 非数字（NumberFormatException）等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.export")
	@PostMapping(value = "/exportApiFileName", name = "导出商品API文件名")
	public ResponseEntity<ApiResult<Map<String, Object>>> exportItemsDataApiReturn(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = AdminGoodsUploadRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		normalizeItemSource(merged);

		long companyId = readRequiredLong(ud, "company_id");
		long operatorId = readRequiredLong(ud, "operator_id");
		String operatorType = ud.get("operator_type") != null ? ud.get("operator_type").toString() : "";
		Long merchantId = readOptionalLong(ud.get("merchant_id"));

		Map<String, Object> operatorJwt = copyOperatorJwt(ud);
		ExportItemsApiFileNameResult r = exportItemsApiFileNameService.writeKeyOrEmptyList(companyId, operatorId,
				operatorType, merchantId, merged, operatorJwt);
		if (r instanceof ExportItemsApiFileNameResult.EmptyItemBnList) {
			return ResponseEntity.ok(ApiResult.ok(Map.of("list", List.of(), "total_count", 0)));
		}
		ExportItemsApiFileNameResult.UrlReady ur = (ExportItemsApiFileNameResult.UrlReady) r;
		return ResponseEntity.ok(ApiResult.ok(Map.of("url", ur.urlSuffix())));
	}

	@Operation(
			summary = "导出商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」（类级 unauthorized=true → **真实 HTTP 401 包装信封** 401001）；"
							+ "company_id/operator_id 缺失/非数字 → BadRequest「{key} 缺失或无效」（类级 DINGO_422 → HTTP 仍 200 + data.status_code=422）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form + body 合并（body 覆盖；Activated 选店 distributor_id 注入）；"
							+ "全部键可选过滤（28 键，见 schema）；item_holder 归一 item_source（supplier/self/platform），source 兜底。"
							+ "export_type 缺省 items；operator_type=supplier 或 item_source=supplier → 强制 supplier_goods（本接口不做小程序开通校验）；"
							+ "rebate 须 0..3（否则 422「rebate 参数无效」）；"
							+ "supplier_name/category/tag_id/distributor_id/item_id 过滤无命中 → 对应 422 文案（没有符合条件的供应商商品 / 指定的分类下没有商品 /"
							+ " 指定的标签下没有商品 / 没有符合条件的商品 / 没有符合条件的店铺 / 不存在店铺商品）；store_gt/store_lt 非数字 → 真实 500。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：**item_bn 模糊无命中 → {list:[],total_count:0}**；"
							+ "否则派发异步导出任务 → {status:true}（文件异步生成；merchant 操作员 params 附 merchant_id）。"
							+ "副作用：异步导出任务派发（dispatch）；无同步写库。"
							+ "@Activated(goods.export，与 /exportApiFileName 共用别名) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "goods.export",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "导出商品入参（@FlexibleBody；全部键可选过滤；export_type 缺省 items；同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsExportBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-items",
														summary = "平台商品导出（缺省 export_type=items）",
														value = "{\"item_type\":\"normal\",\"approve_status\":\"onsale\"}"),
												@ExampleObject(
														name = "body-item-bn",
														summary = "按货号/条码过滤（无命中返回空列表形态）",
														value = "{\"item_bn\":\"BN001\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 双形态——任务已派发 {status:true}；item_bn 无命中 {list:[],total_count:0}。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（company_id 缺失或无效 / operator_id 缺失或无效 /"
								+ " rebate 参数无效 / 没有符合条件的供应商商品 / 指定的分类下没有商品 / 指定的标签下没有商品 /"
								+ " 没有符合条件的商品 / 没有符合条件的店铺 / 不存在店铺商品）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsExportSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													GoodsExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-enqueued",
											summary = "导出任务已派发（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "item_bn 无命中（空列表形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-rebate",
											summary = "rebate 非法（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"rebate 参数无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException 经类级 unauthorized=true 包装 → {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailWrappedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-wrapped",
												value =
														"{\"data\":{\"message\":\"Unable to authenticate user.\","
																+ "\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；store_gt/store_lt 非数字（NumberFormatException）等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.export")
	@PostMapping(value = "/export", name = "导出商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> exportItemsData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = AdminGoodsUploadRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		normalizeItemSource(merged);

		long companyId = readRequiredLong(ud, "company_id");
		long operatorId = readRequiredLong(ud, "operator_id");
		String operatorType = ud.get("operator_type") != null ? ud.get("operator_type").toString() : "";
		Long merchantId = readOptionalLong(ud.get("merchant_id"));

		Map<String, Object> operatorJwt = copyOperatorJwt(ud);
		ExportItemsDataOrchestratorResult r = exportItemsDataOrchestratorService.submitOrEmptyList(companyId, operatorId,
				operatorType, merchantId, merged, operatorJwt);
		if (r instanceof ExportItemsDataOrchestratorResult.EmptyItemBnList) {
			return ResponseEntity.ok(ApiResult.ok(Map.of("list", List.of(), "total_count", 0)));
		}
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "导出标签",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，类级 @DingoResponse(unauthorized=true)"
							+ " → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），"
							+ "非 JSON 取 body（无 body 取 query/form）；Activated 选店 distributor_id 自动注入。"
							+ "company_id/operator_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「{key} 缺失或无效」）；merchant_id 可选（非数字 → null）。"
							+ "全部键可选过滤（25 键，见 schema）；item_holder/item_source/source 归一为 item_source 但**本端点过滤不读取**；export_type/is_sku 不读取。"
							+ "platform/supplier 表仅由 JWT operator_type 决定（≠supplier → items；supplier → supplier_items 货号预查）。"
							+ "rebate 仅 0..3 生效（非法忽略不报错，与导出商品端点不同）；approve_status=processing/rejected 转 audit_status；"
							+ "main_cat_id/category/tag_id 非数字忽略；item_id 数组非法元素跳过、逗号串非数字 → 真实 500；"
							+ "store_gt/store_lt/price_gt/price_lt 非数字 → 真实 500（price 元转分）。"
							+ "店铺范围：all_distributor → 全公司店铺；数组/正数 → IN；0/缺省/非数字 → admin/staff EQ 0、其余不加店铺过滤；"
							+ "merchant 操作员与有效店铺求交（空 → 包装 422「导出有误,暂无数据导出」）；distributor 操作员缺省/0 → JWT 当前店补全；"
							+ "distributor 操作员 standard 模式无店铺商品 → 包装 422「不存在店铺商品」；显式 item_id 且店铺过滤 0/空 → 移除店铺过滤。"
							+ "category 分类树/tag_id 标签关联/item_bn 货号条码模糊无命中 → **空列表形态 {list:[],total_count:0}**（仍 HTTP 200 成功）。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 400/422**；"
							+ "@Activated(goods.tag.export，与 /code/export 共用别名) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：任务已派发 {status:true}；无命中 {list:[],total_count:0}。"
							+ "副作用（异步）：EXPORT_FILE_JOB_EXPORT_ITEMS_TAG_DATA 任务（type=TYPE_NORMAL_ITEMS_TAG，filter=解析后参数；merchant 操作员附 merchant_id）"
							+ " → local profile SYNC，否则 Redis slow 队列（ASYNC、平台默认重试）；文件异步生成，无同步写库；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.tag.export",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "导出标签入参（@FlexibleBody；全部键可选过滤；同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsTagExportBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-tag",
														summary = "按标签过滤导出",
														value = "{\"item_type\":\"normal\",\"tag_id\":1,\"approve_status\":\"onsale\"}"),
												@ExampleObject(
														name = "body-item-bn",
														summary = "按货号过滤（无命中返回空列表形态）",
														value = "{\"item_bn\":\"BN001\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 双形态——任务已派发 {status:true}；"
								+ "category/tag_id/item_bn 无命中 {list:[],total_count:0}。"
								+ "失败也走 HTTP 200（GoodsAdminV1ExceptionAdvice {data:{message,status_code}}）：422（company_id 缺失或无效 / operator_id 缺失或无效 /"
								+ " 导出有误,暂无数据导出 / 不存在店铺商品）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsTagExportSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													GoodsTagExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-enqueued",
											summary = "导出任务已派发（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "category/tag_id/item_bn 无命中（空列表形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-merchant-empty",
											summary = "merchant 有效店铺交集为空（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-distributor-standard",
											summary = "distributor 操作员 standard 模式无店铺商品（嵌入 422）",
											value = "{\"data\":{\"message\":\"不存在店铺商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 缺失/非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.tag.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，类级 unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
								+ "store_gt/store_lt/price_gt/price_lt/item_id 逗号串/distributor_id 数组元素非数字（NumberFormatException）等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.tag.export")
	@PostMapping(value = "/tag/export", name = "导出标签")
	public ResponseEntity<ApiResult<Map<String, Object>>> exportItemsTagData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = AdminGoodsUploadRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		normalizeItemSource(merged);

		long companyId = readRequiredLong(ud, "company_id");
		long operatorId = readRequiredLong(ud, "operator_id");
		String operatorType = ud.get("operator_type") != null ? ud.get("operator_type").toString() : "";
		Long merchantId = readOptionalLong(ud.get("merchant_id"));

		Map<String, Object> operatorJwt = copyOperatorJwt(ud);
		ExportItemsTagOrchestratorResult r = exportItemsTagDataOrchestratorService.submitOrEmptyList(companyId, operatorId,
				operatorType, merchantId, merged, operatorJwt);
		if (r instanceof ExportItemsTagOrchestratorResult.EmptyList) {
			return ResponseEntity.ok(ApiResult.ok(Map.of("list", List.of(), "total_count", 0)));
		}
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "导出商品码",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」（类级 unauthorized=true → **真实 HTTP 401 包装信封** 401001）；"
							+ "company_id/operator_id 缺失/非数字 → BadRequest「{key} 缺失或无效」（类级 DINGO_422 → HTTP 仍 200 + data.status_code=422）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form + body 合并（body 覆盖；Activated 选店 distributor_id 注入）；"
							+ "全部键可选过滤（28 键，见 schema）；item_holder 归一 item_source（supplier/self/platform），source 兜底。"
							+ "export_type 缺省 wxa（须已开通 yykweishop 小程序，否则 422「没有开通此小程序，不能下载.」）；rebate 须 0..3（否则 422「rebate 参数无效」）；"
							+ "supplier_name/category/tag_id/distributor_id/item_id 过滤无命中 → 对应 422 文案（没有符合条件的供应商商品 / 指定的分类下没有商品 /"
							+ " 指定的标签下没有商品 / 没有符合条件的商品 / 没有符合条件的店铺 / 不存在店铺商品）；store_gt/store_lt 非数字 → 真实 500。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：**item_bn 模糊无命中 → {list:[],total_count:0}**；"
							+ "否则派发异步导出任务 → {status:true}（文件异步生成）。"
							+ "副作用：异步导出任务派发（dispatch）；wxa 形态查授权 appid；无同步写库。"
							+ "@Activated(goods.tag.export，与 /tag/export 共用别名) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "goods.code.export",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "导出商品码入参（@FlexibleBody；全部键可选过滤；export_type 缺省 wxa；同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsCodeExportBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-wxa",
														summary = "小程序码导出（缺省 export_type=wxa）",
														value = "{\"item_type\":\"normal\",\"approve_status\":\"onsale\"}"),
												@ExampleObject(
														name = "body-item-bn",
														summary = "按货号/条码过滤（无命中返回空列表形态）",
														value = "{\"item_bn\":\"BN001\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 双形态——任务已派发 {status:true}；item_bn 无命中 {list:[],total_count:0}。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（company_id 缺失或无效 / operator_id 缺失或无效 /"
								+ " rebate 参数无效 / 没有开通此小程序，不能下载. / 没有符合条件的供应商商品 / 指定的分类下没有商品 / 指定的标签下没有商品 /"
								+ " 没有符合条件的商品 / 没有符合条件的店铺 / 不存在店铺商品）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsCodeExportSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													GoodsCodeExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-enqueued",
											summary = "导出任务已派发（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "item_bn 无命中（空列表形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-wxa",
											summary = "未开通小程序（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"没有开通此小程序，不能下载.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-rebate",
											summary = "rebate 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"rebate 参数无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.tag.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器/Operator JWT 过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException 经类级 unauthorized=true 包装 → {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailWrappedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-wrapped",
												value =
														"{\"data\":{\"message\":\"Unable to authenticate user.\","
																+ "\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；store_gt/store_lt 非数字（NumberFormatException）等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.tag.export")
	@PostMapping(value = "/code/export", name = "导出商品码")
	public ResponseEntity<ApiResult<Map<String, Object>>> exportItemsCodeData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> merged = AdminGoodsUploadRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		normalizeItemSource(merged);

		long companyId = readRequiredLong(ud, "company_id");
		long operatorId = readRequiredLong(ud, "operator_id");
		String operatorType = ud.get("operator_type") != null ? ud.get("operator_type").toString() : "";
		Long merchantId = readOptionalLong(ud.get("merchant_id"));

		Map<String, Object> operatorJwt = copyOperatorJwt(ud);
		ExportItemsCodeOrchestratorResult r = exportItemsCodeDataOrchestratorService.submitOrEmptyList(companyId, operatorId,
				operatorType, merchantId, merged, operatorJwt);
		if (r instanceof ExportItemsCodeOrchestratorResult.EmptyItemBnList) {
			return ResponseEntity.ok(ApiResult.ok(Map.of("list", List.of(), "total_count", 0)));
		}
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static void normalizeItemSource(Map<String, Object> m) {
		Object holder = m.get("item_holder");
		if (holder != null && StringUtils.hasText(holder.toString())) {
			String h = holder.toString().trim();
			if ("supplier".equalsIgnoreCase(h)) {
				m.put("item_source", "supplier");
				return;
			}
			if ("self".equalsIgnoreCase(h) || "platform".equalsIgnoreCase(h)) {
				m.put("item_source", "platform");
				return;
			}
		}
		if (m.containsKey("item_source")) {
			Object is = m.get("item_source");
			if (is != null && StringUtils.hasText(is.toString())) {
				m.put("item_source", is.toString().trim());
			}
			return;
		}
		Object src = m.get("source");
		if (src != null && StringUtils.hasText(src.toString())) {
			m.put("item_source", src.toString().trim());
		}
	}

	private static long readRequiredLong(Map<?, ?> ud, String key) {
		Object v = ud.get(key);
		if (v == null) {
			throw new BadRequestException(key + " 缺失或无效");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			throw new BadRequestException(key + " 缺失或无效");
		}
	}

	private static Map<String, Object> copyOperatorJwt(Map<?, ?> ud) {
		LinkedHashMap<String, Object> operatorJwt = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			operatorJwt.put(String.valueOf(e.getKey()), e.getValue());
		}
		return operatorJwt;
	}

	private static Long readOptionalLong(Object v) {
		if (v == null) {
			return null;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
