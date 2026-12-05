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

package cn.shopex.ecshopx.companys.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.companys.service.wxshops.H5WxShopsDetailService;
import cn.shopex.ecshopx.companys.service.wxshops.H5WxShopsListQueryService;
import cn.shopex.ecshopx.companys.service.wxshops.H5WxShopsSettingGetService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsBaseInfoService;
import cn.shopex.ecshopx.companys.service.wxshops.WxShopsNearestService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysNearestWxShopsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysNearestWxShopsValidationFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysWxShopsBaseInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysH5WxShopsSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysWxShopsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysWxShopsListValidationFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysH5WxShopsDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysH5WxShopsDetailFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@Tag(name = "H5-微信门店", description = "H5 微信门店查询（companys wxshops front）")
@RestController("companysFrontV1ShopsWxapp")
@RequestMapping("/api/v1/h5app/wxapp/shops")
public class ShopsController {

	private static final String MSG_H5_COMPANY_UNAUTHORIZED = "无权访问该API,非法访问！";

	private static final String MSG_WX_SHOPS_LIST_BAD_REQUEST = "获取微信门店列表出错.";

	private static final String MSG_WX_SHOPS_DETAIL_BAD_REQUEST = "获取门店详情出错.";

	private final WxShopsNearestService wxShopsNearestService;
	private final WxShopsBaseInfoService wxShopsBaseInfoService;
	private final H5WxShopsSettingGetService h5WxShopsSettingGetService;
	private final H5WxShopsListQueryService h5WxShopsListQueryService;
	private final H5WxShopsDetailService h5WxShopsDetailService;

	public ShopsController(
			WxShopsNearestService wxShopsNearestService,
			WxShopsBaseInfoService wxShopsBaseInfoService,
			H5WxShopsSettingGetService h5WxShopsSettingGetService,
			H5WxShopsListQueryService h5WxShopsListQueryService,
			H5WxShopsDetailService h5WxShopsDetailService) {
		this.wxShopsNearestService = wxShopsNearestService;
		this.wxShopsBaseInfoService = wxShopsBaseInfoService;
		this.h5WxShopsSettingGetService = h5WxShopsSettingGetService;
		this.h5WxShopsListQueryService = h5WxShopsListQueryService;
		this.h5WxShopsDetailService = h5WxShopsDetailService;
	}

	/**
	 * DINGO Resource 默认响应不含 {@code errors}；携带 {@link ResourceException#getFieldErrors()} 时在此写出
	 * {@code message}、{@code errors}、{@code status_code} 信封（HTTP 200）。
	 */
	@ExceptionHandler(ResourceException.class)
	public ResponseEntity<?> handleResourceException(ResourceException ex) {
		Map<String, List<String>> fe = ex.getFieldErrors();
		if (fe != null && !fe.isEmpty()) {
			int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
			return dingoValidationEnvelope(ex.getMessage(), fe, statusCode);
		}
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", ex.getMessage());
		if (ex.getEmbeddedBusinessCode() != null) {
			data.put("code", ex.getEmbeddedBusinessCode());
		}
		data.put("status_code", statusCode);
		return ResponseEntity.ok(Map.of("data", data));
	}

	/**
	 * 与 {@link ResourceException} 路径一致：带 {@code fieldErrors} 时写出 Dingo 校验信封（HTTP 200、
	 * {@code data.status_code} 默认 422），避免全局 {@code BadRequestException} 分支不展开 {@code errors}。
	 */
	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<?> handleBadRequestExceptionForWxShopsList(BadRequestException ex) {
		Map<String, List<String>> fe = ex.getFieldErrors();
		if (fe != null && !fe.isEmpty()) {
			int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
			return dingoValidationEnvelope(ex.getMessage(), fe, statusCode);
		}
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 400;
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", ex.getMessage());
		data.put("status_code", statusCode);
		return ResponseEntity.ok(Map.of("data", data));
	}

	private static ResponseEntity<?> dingoValidationEnvelope(
			String message, Map<String, List<String>> errors, int statusCode) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", statusCode);
		if (errors != null && !errors.isEmpty()) {
			data.put("errors", errors);
		}
		return ResponseEntity.ok(Map.of("data", data));
	}

	@Operation(
			summary = "获取微信门店列表",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺陷 → 401 Dingo 401001。page/pageS"
					+ "ize **必填**（缺失/空白 required；非整数 integer；<1 min；pageSize>50 max → BadRequest fieldErrors → "
					+ "局部 handler 展开 errors：422 获取微信门店列表出错.）。distributor_id 宽松解析（非数字/空 → 0）精确过滤。**service 固定每页 "
					+ "500（pageSize 仅校验不参与分页）**。lat+lng 键均存在且 truthy（非空非 0 有限数）→ 坐标分支：行追加 distance/distance_sho"
					+ "w/distance_unit 并按 distance 升序重排。过滤：本租户+未过期+is_open=true；wxShopId DESC。**成功响应非标准 ApiResu"
					+ "lt：仅 {data:{total_count,list}}**（行 32/35 键复用 CompanysNearestWxShopRow）。只读。",
			operationId = "h5app.wxapp.shops.wxshops.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY, required = true,
						description = "页码（必填 ≥1 整数）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = true,
						description = "每页条数（必填 1..50；**实际分页固定 500**）", example = "20", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（宽松解析：非数字/空 → 0）", example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "lat", in = ParameterIn.QUERY,
						description = "纬度（与 lng 均 truthy 触发距离排序）", example = "31.23", schema = @Schema(type = "string")),
				@Parameter(name = "lng", in = ParameterIn.QUERY,
						description = "经度", example = "121.47", schema = @Schema(type = "string")),
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**仅 {data:{total_count,list}}**（行 32/35 键）。校验失败：data.status_code=422 + errors（获取微信门店列表出错.）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysWxShopsListSuccessEnvelopeDoc.class,
													CompanysWxShopsListValidationFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（list=[]；行键集见 CompanysNearestWxShopRow）",
											value = "{\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-paging",
											summary = "pageSize>50（嵌入 422 + errors）",
											value = "{\"data\":{\"message\":\"获取微信门店列表出错.\",\"status_code\":422,\"errors\":{\"pageSize\":[\"validation.max.numeric\"]}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxshops", produces = MediaType.APPLICATION_JSON_VALUE, name = "获取微信门店列表")
	public ResponseEntity<?> getWxShopsList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false) String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(name = "lat", required = false) String lat,
			@Parameter(hidden = true) @RequestParam(name = "lng", required = false) String lng) {
		validateH5WxShopsListPaging(pageRaw, pageSizeRaw);
		long companyId = requirePositiveH5CompanyId(request);
		boolean distanceBranch = request.getParameterMap().containsKey("lat")
				&& request.getParameterMap().containsKey("lng")
				&& queryParamTruthyForLatLng(lat)
				&& queryParamTruthyForLatLng(lng);
		int page = Integer.parseInt(pageRaw.trim());
		long distributorId = parseLenientDistributorId(distributorIdRaw);
		Map<String, Object> payload =
				h5WxShopsListQueryService.getWxShopsList(
						companyId, page, distributorId, distanceBranch, lat, lng);
		Map<String, Object> root = new LinkedHashMap<>();
		root.put("data", payload);
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(root);
	}

	@Operation(
			summary = "获取单个微信门店详情",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）；**不校验 H5_COMPANY_ID/shop_ids 白名单（与 admin 详情不同）"
					+ "**。country_code 缺省 zh-CN。path wx_shop_id ≥1 整数（空白 required/非整数 integer/<1 min → fieldErr"
					+ "ors errors 信封 422 获取门店详情出错.）。**行不存在 → {resource_id:null,base_setting:{logo/intro 空串}} 仍成"
					+ "功**；命中 → 30 键 + resource_name 条件键（资源包行缺失 → 422 resource_id={id}的资源包不存在！）+ base_setting 恒"
					+ "写入（三形态：company_id falsy → 空串对；非 zh-CN 切片空且 loaded 非空 → []；否则设置对象）。**成功响应非标准 ApiResult：仅 "
					+ "{data:...}**（32 键上限）。只读。",
			operationId = "h5app.wxapp.shops.wxshops.detail",
			parameters = {
				@Parameter(name = "wx_shop_id", in = ParameterIn.PATH, required = true,
						description = "门店 id（≥1 整数）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语言标签（缺省 zh-CN）", example = "zh-CN", schema = @Schema(type = "string", defaultValue = "zh-CN"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**仅 {data:...}**（32 键上限或 resource_id=null 形态）。失败：data.status_code=422（获取门店详情出错.+errors / 资源包不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysH5WxShopsDetailSuccessEnvelopeDoc.class,
													CompanysH5WxShopsDetailFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-notfound",
											summary = "行不存在（仍成功；完整 32 键见 CompanysH5WxShopsDetailData）",
											value = "{\"data\":{\"resource_id\":null,\"base_setting\":{\"logo\":\"\",\"intro\":\"\"}}}"),
									@ExampleObject(
											name = "fail-path",
											summary = "path 非整数（嵌入 422 + errors）",
											value = "{\"data\":{\"message\":\"获取门店详情出错.\",\"status_code\":422,\"errors\":{\"wx_shop_id\":[\"validation.integer\"]}}}"),
									@ExampleObject(
											name = "fail-resource",
											summary = "资源包行缺失（嵌入 422，动态 id）",
											value = "{\"data\":{\"message\":\"resource_id=5的资源包不存在！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontNoAuth 拦截器匿名解析全失败）→ Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。注：方法本身不校验 company_id。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(
			value = "/wxshops/{wx_shop_id}",
			produces = MediaType.APPLICATION_JSON_VALUE,
			name = "获取单个微信门店详情")
	public ResponseEntity<?> getWxShopsDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("wx_shop_id") String wxShopIdPath) {
		long wxShopId = parsePositiveWxShopIdForH5DetailOrThrow(wxShopIdPath);
		String lang = WxShopsBaseInfoService.resolveCountryCodeForWxSetting(request);
		Map<String, Object> payload = h5WxShopsDetailService.getWxShopsDetail(wxShopId, lang);
		Map<String, Object> root = new LinkedHashMap<>();
		root.put("data", payload);
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(root);
	}

	@Operation(
			summary = "获取最近门店",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺陷 → 401 Dingo 401001。lat/lng 键存"
					+ "在即校验（空白 → validation.required；非数字/非有限 → validation.numeric → **控制器局部 ExceptionHandler 展开"
					+ " errors 信封**：422 经纬度范围错误.）。**双分支**：lat/lng 均缺失/空/0 → 默认门店数组（未过期 is_default 优先 LIMIT 1，无则"
					+ "任意未过期 LIMIT 1）；任一非空非 0 → 坐标分支（未过期前 500 wxShopId DESC，平面距离最小**单行对象**，追加 distance/distance"
					+ "_show〔>1000m → km 1 位〕/distance_unit）。成功响应**非标准 ApiResult：仅 {data:...}**；行 32 键（30 驼峰列 +"
					+ " picList JSON 解析 + is_valid）。只读。",
			operationId = "h5app.wxapp.shops.getNearestWxShops",
			parameters = {
				@Parameter(name = "lng", in = ParameterIn.QUERY,
						description = "经度（键存在即校验；非空非 0 触发坐标分支）", example = "121.47", schema = @Schema(type = "string")),
				@Parameter(name = "lat", in = ParameterIn.QUERY,
						description = "纬度（同上）", example = "31.23", schema = @Schema(type = "string")),
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**仅 {data:...}**（无坐标 → 行数组；坐标 → 单个最近行 35 键；无 → []）。校验失败：data.status_code=422 + errors（经纬度范围错误.）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysNearestWxShopsSuccessEnvelopeDoc.class,
													CompanysNearestWxShopsValidationFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-empty",
											summary = "无未过期门店（data=[]；行 32/35 键见 CompanysNearestWxShopRow）",
											value = "{\"data\":[]}"),
									@ExampleObject(
											name = "fail-coords",
											summary = "lat 非数字（嵌入 422 + errors）",
											value = "{\"data\":{\"message\":\"经纬度范围错误.\",\"status_code\":422,\"errors\":{\"lat\":[\"validation.numeric\"]}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(
			value = "/getNearestWxShops",
			produces = MediaType.APPLICATION_JSON_VALUE,
			name = "获取最近门店")
	public ResponseEntity<?> getNearestWxShops(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "lng", required = false) String lng,
			@Parameter(hidden = true) @RequestParam(value = "lat", required = false) String lat) {
		validateLngLatQueryParams(request);
		long companyId = requirePositiveH5CompanyId(request);
		boolean coordinateBranch = latOrLngQueryPresent(lat) || latOrLngQueryPresent(lng);
		WxShopsNearestService.NearestWxShopsResult r =
				wxShopsNearestService.getNearestWxShops(companyId, coordinateBranch, lat, lng);
		Map<String, Object> root = new LinkedHashMap<>();
		if (!r.coordinateBranch()) {
			root.put("data", r.payloadAsList());
		} else {
			root.put("data", r.payloadAsCoordBody());
		}
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(root);
	}

	@Operation(
			summary = "获取站点基本信息",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺陷 → 401 Dingo 401001。country_co"
					+ "de query 缺省 zh-CN（trim 空白同）。**成功响应非标准 ApiResult：仅 {data:...}**。data=wxShopsSetting 语言切片条"
					+ "件键（logo/intro/brand_name/background）+ protocol 恒写入（member_register/privacy 标题字符串；Redis h"
					+ "ash 缺失时 DB 回填缓存〔副作用〕；无 → 空串）。只读为主。",
			operationId = "h5app.wxapp.shops.info",
			parameters = {
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语言标签（缺省 zh-CN；trim 空白同）", example = "zh-CN", schema = @Schema(type = "string", defaultValue = "zh-CN")),
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**仅 {data:...}**（切片条件键 + protocol）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysWxShopsBaseInfoSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有切片（logo/intro/brand_name/background + protocol）",
											value = "{\"data\":{\"logo\":\"https://img.example.com/logo.png\",\"intro\":\"示例店铺\",\"brand_name\":\"示例品牌\",\"background\":null,\"protocol\":{\"member_register\":\"会员注册协议\",\"privacy\":\"隐私政策\"}}}"),
									@ExampleObject(
											name = "success-minimal",
											summary = "无切片（仅 protocol；无协议 → 空串）",
											value = "{\"data\":{\"protocol\":{\"member_register\":\"\",\"privacy\":\"\"}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(
			value = "/info",
			produces = MediaType.APPLICATION_JSON_VALUE,
			name = "获取站点基本信息")
	public ResponseEntity<?> getBaseInfo(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requirePositiveH5CompanyId(request);
		String countryCode = WxShopsBaseInfoService.resolveCountryCodeForWxSetting(request);
		Map<String, Object> payload = wxShopsBaseInfoService.getBaseInfo(companyId, countryCode);
		Map<String, Object> root = new LinkedHashMap<>();
		root.put("data", payload);
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(root);
	}

	@Operation(
			summary = "门店通用配置",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]；拦截器匿名解析失败仍 401）。**公司定位与 H5 JWT 无关**：domain quer"
					+ "y 域名解析 → 否则 system-main-companys-id 配置；均无 → data=[]。country_code 缺省 zh-CN。**成功响应非标准 ApiR"
					+ "esult：仅 {data:...}**（语言切片 4 条件键；自营店行存在且切片非空 → brand_name/logo 覆盖为自营店值 ?? 空串；切片空 → []）。lo"
					+ "aded 空分支调用 getOpenDistributorDivided（结果丢弃；其 Redis IO/解析失败 → 422 店铺隔离白名单设置读写失败）。只读。",
			operationId = "h5app.wxapp.shops.setting",
			parameters = {
				@Parameter(name = "domain", in = ParameterIn.QUERY,
						description = "域名（解析公司；缺省用 system-main-companys-id 配置）", example = "shop.example.com", schema = @Schema(type = "string")),
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语言标签（缺省 zh-CN）", example = "zh-CN", schema = @Schema(type = "string", defaultValue = "zh-CN"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**仅 {data:...}**（4 条件键对象或 []）。失败：data.status_code=422（店铺隔离白名单设置读写失败，loaded 空分支）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysH5WxShopsSettingSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有切片（自营店覆盖 brand_name/logo）",
											value = "{\"data\":{\"logo\":\"https://img.example.com/self.png\",\"intro\":\"示例店铺\",\"brand_name\":\"自营品牌\",\"background\":null}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无公司/无切片（data=[]）",
											value = "{\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontNoAuth 拦截器匿名解析全失败）→ Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。注：方法本身不校验 company_id。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；wxShopsSetting Redis 读取异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(
			value = "/setting",
			produces = MediaType.APPLICATION_JSON_VALUE,
			name = "门店通用配置")
	public ResponseEntity<?> getWxShopsSetting(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "domain", required = false) String domain) {
		String lang = WxShopsBaseInfoService.resolveCountryCodeForWxSetting(request);
		Object payload = h5WxShopsSettingGetService.getWxShopsSetting(domain, lang);
		Map<String, Object> root = new LinkedHashMap<>();
		root.put("data", payload);
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(root);
	}

	private static void validateLngLatQueryParams(HttpServletRequest request) {
		Map<String, List<String>> fieldErrors = new LinkedHashMap<>();
		for (String p : List.of("lng", "lat")) {
			if (!request.getParameterMap().containsKey(p)) {
				continue;
			}
			String v = request.getParameter(p);
			if (v == null || v.trim().isEmpty()) {
				fieldErrors.put(p, List.of("validation.required"));
				continue;
			}
			try {
				double parsed = Double.parseDouble(v.trim());
				if (!Double.isFinite(parsed)) {
					fieldErrors.put(p, List.of("validation.numeric"));
				}
			} catch (NumberFormatException e) {
				fieldErrors.put(p, List.of("validation.numeric"));
			}
		}
		if (!fieldErrors.isEmpty()) {
			throw new ResourceException("经纬度范围错误.", fieldErrors);
		}
	}

	private static boolean latOrLngQueryPresent(String raw) {
		if (raw == null) {
			return false;
		}
		if (raw.isEmpty()) {
			return false;
		}
		return !raw.equals("0");
	}

	private static boolean queryParamTruthyForLatLng(String raw) {
		if (raw == null) {
			return false;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return false;
		}
		try {
			double d = Double.parseDouble(t);
			return Double.isFinite(d) && d != 0.0d;
		} catch (NumberFormatException e) {
			return true;
		}
	}

	private static long parsePositiveWxShopIdForH5DetailOrThrow(String wxShopIdPath) {
		String t = wxShopIdPath == null ? "" : wxShopIdPath.trim();
		if (t.isEmpty()) {
			throw new BadRequestException(
					MSG_WX_SHOPS_DETAIL_BAD_REQUEST, Map.of("wx_shop_id", List.of("validation.required")));
		}
		long wxShopId;
		try {
			wxShopId = Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new BadRequestException(
					MSG_WX_SHOPS_DETAIL_BAD_REQUEST, Map.of("wx_shop_id", List.of("validation.integer")));
		}
		if (wxShopId < 1L) {
			throw new BadRequestException(
					MSG_WX_SHOPS_DETAIL_BAD_REQUEST, Map.of("wx_shop_id", List.of("validation.min.numeric")));
		}
		return wxShopId;
	}

	private static void validateH5WxShopsListPaging(String pageRaw, String pageSizeRaw) {
		Map<String, List<String>> fieldErrors = new LinkedHashMap<>();
		if (pageRaw == null || pageRaw.trim().isEmpty()) {
			fieldErrors.put("page", List.of("validation.required"));
		} else {
			try {
				int pv = Integer.parseInt(pageRaw.trim());
				if (pv < 1) {
					fieldErrors.put("page", List.of("validation.min.numeric"));
				}
			} catch (NumberFormatException e) {
				fieldErrors.put("page", List.of("validation.integer"));
			}
		}
		if (pageSizeRaw == null || pageSizeRaw.trim().isEmpty()) {
			fieldErrors.put("pageSize", List.of("validation.required"));
		} else {
			try {
				int psv = Integer.parseInt(pageSizeRaw.trim());
				if (psv < 1) {
					fieldErrors.put("pageSize", List.of("validation.min.numeric"));
				} else if (psv > 50) {
					fieldErrors.put("pageSize", List.of("validation.max.numeric"));
				}
			} catch (NumberFormatException e) {
				fieldErrors.put("pageSize", List.of("validation.integer"));
			}
		}
		if (!fieldErrors.isEmpty()) {
			throw new BadRequestException(MSG_WX_SHOPS_LIST_BAD_REQUEST, fieldErrors);
		}
	}

	/** 非数字或空串按 0 处理，与 H5 Action 对 {@code distributor_id} 的宽松行为一致。 */
	private static long parseLenientDistributorId(String distributorIdRaw) {
		String distTrim = distributorIdRaw == null ? "" : distributorIdRaw.trim();
		if (distTrim.isEmpty()) {
			return 0L;
		}
		try {
			return Long.parseLong(distTrim);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static long requirePositiveH5CompanyId(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
			}
		} else {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		return companyId;
	}
}
