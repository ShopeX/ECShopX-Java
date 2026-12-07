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

package cn.shopex.ecshopx.salesperson.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.QywxSalespersonAuth;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.web.QywxSalespersonAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontDistributorIsValidParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontDistributorIsValidSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontDistributorListParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontDistributorListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontDistributorListTypeMismatch400EnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontQywxAuth401EnvelopeDoc;
import cn.shopex.ecshopx.salesperson.service.SalespersonRelShopListService;
import cn.shopex.ecshopx.salesperson.service.ShopSalespersonCheckDistributorIsValidService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-导购店铺", description = "H5/wxapp 导购员店铺列表与归属校验（企微导购会话鉴权）")
@RestController("salespersonShopFrontV1")
@RequestMapping("/api/v1/h5app")
public class ShopSalespersonController {

	private final ShopSalespersonCheckDistributorIsValidService shopSalespersonCheckDistributorIsValidService;
	private final SalespersonRelShopListService salespersonRelShopListService;

	public ShopSalespersonController(
			ShopSalespersonCheckDistributorIsValidService shopSalespersonCheckDistributorIsValidService,
			SalespersonRelShopListService salespersonRelShopListService) {
		this.shopSalespersonCheckDistributorIsValidService = shopSalespersonCheckDistributorIsValidService;
		this.salespersonRelShopListService = salespersonRelShopListService;
	}

	@Operation(
			summary = "获取导购店铺列表",
			description =
					"鉴权面**非分组默认**：**方法级 @QywxSalespersonAuth + 请求头 x-wxapp-session**，"
							+ "**不是 Authorization Bearer FrontToken**，故 security=[]。"
							+ "可选请求头 **salesperson-type** 限定允许的导购类型（缺省允许 admin / verification_clerk）。"
							+ "鉴权失败由拦截器直写 **真实 HTTP 401** Dingo 401001。无 body。"
							+ "**salesperson_id 与 company_id 取自鉴权结果**；无效 → 嵌入 400「导购身份无效」/「企业信息有误」。"
							+ "**page 缺省 1、pageSize 缺省 500**（int 绑定）：**传非数字 → 真实 HTTP 400 标准 ApiResult"
							+ "「参数类型错误: page/pageSize」**；page<1 归一为 1；**pageSize≤0 → 不分页返回全量**。"
							+ "**store_type 空白 → distributor**（等值过滤，无枚举校验）；"
							+ "**store_name 是对 distributor.name 的 LIKE %…% 模糊匹配**（转义 \\ % _），"
							+ "先取匹配店铺 ID 再 IN 过滤，**无匹配时强制空结果**。查询**无 ORDER BY**。"
							+ "**外层不是标准 ApiResult**：返回 {data:…}，**无 code/msg**；"
							+ "data 恒 2 键 {total_count, list}，行 **9 键全部字符串**，**缺失值统一填「未知」**；"
							+ "**本端点不输出 tagname**；store_type=shop 时 hour 恒「未知」。"
							+ "副作用：无（只读 SELECT + Redis 读门店 logo 设置）。",
			operationId = "h5app.wxapp.salesperson.distributorlist",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "x-wxapp-session", required = true,
						description = "企微导购会话 key（**真实鉴权凭据**；缺失或无效 → 真实 HTTP 401 Dingo 401001）",
						example = "3f2a9c1e8b7d4f60", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "salesperson-type", required = false,
						description = "限定允许的导购类型（有值时只允许该类型；缺省允许 admin / verification_clerk）",
						example = "admin", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（**int 绑定**，缺省 1；<1 归一为 1；**非数字 → 真实 400「参数类型错误: page」**）",
						example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（**int 绑定**，**缺省 500**；**≤0 → 不分页返回全量**；非数字 → 真实 400）",
						example = "500", schema = @Schema(type = "integer", defaultValue = "500")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "store_type", required = false,
						description = "关联门店类型（**空白 → distributor**；等值过滤，无枚举校验，无匹配 → list=[]）",
						example = "distributor", schema = @Schema(type = "string", defaultValue = "distributor")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "store_name", required = false,
						description = "店铺名模糊筛选（对 distributor.name LIKE %…%，转义 \\ % _；无匹配 → 空结果）",
						example = "示例", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:{total_count,list}}（无 code/msg）**，行 9 键全字符串。"
								+ "失败同 200：{data:{message,status_code:400}}（导购身份无效 / 企业信息有误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontDistributorListSuccessEnvelopeDoc.class,
									SalespersonFrontDistributorListParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"shop_id\":\"12\","
															+ "\"salesperson_id\":\"301\",\"company_id\":\"38\","
															+ "\"store_type\":\"distributor\",\"address\":\"示例路 1 号\","
															+ "\"store_name\":\"示例店铺\",\"distributor_id\":\"12\","
															+ "\"shop_logo\":\"https://cdn.example.com/logo.png\","
															+ "\"hour\":\"09:00-18:00\"}]}}"),
									@ExampleObject(
											name = "success-unknown",
											summary = "店铺行缺失：各字段填「未知」",
											value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"shop_id\":\"未知\","
															+ "\"salesperson_id\":\"301\",\"company_id\":\"38\","
															+ "\"store_type\":\"distributor\",\"address\":\"未知\","
															+ "\"store_name\":\"未知\",\"distributor_id\":\"未知\","
															+ "\"shop_logo\":\"未知\",\"hour\":\"未知\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无关联或 store_name 无匹配",
											value = "{\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-identity",
											summary = "鉴权属性内导购 ID 无效（嵌入 400）",
											value = "{\"data\":{\"message\":\"导购身份无效\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（**标准 ApiResult，非 Dingo**）：page / pageSize 为 int 绑定，"
								+ "传非数字 → MethodArgumentTypeMismatch → {code:400,msg:\"参数类型错误: {name}\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(
										implementation = SalespersonFrontDistributorListTypeMismatch400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（QywxSalespersonAuthInterceptor 直写 Dingo）：缺 x-wxapp-session、"
								+ "会话缺失/非法、company_id 非正、work_userid/salesperson_type 空白、"
								+ "按允许类型查无导购行（当前手机号无权限）、会话与库不一致。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SalespersonFrontQywxAuth401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "missing-session",
												value = "{\"data\":{\"message\":\"Failed to authenticate because of bad credentials "
														+ "or an invalid authorization header.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@QywxSalespersonAuth
	@GetMapping(value = "/wxapp/salesperson/distributorlist", name = "获取导购店铺列表")
	public ResponseEntity<Map<String, Object>> getDistributorDataList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "pageSize", defaultValue = "500") int pageSize,
			@RequestParam(value = "store_type", required = false) String storeType,
			@RequestParam(value = "store_name", required = false) String storeName) {
		long companyId = parseQywxCompanyIdFromRequest(request);
		long salespersonId = parseQywxSalespersonIdFromRequest(request);
		String salespersonIdStr = String.valueOf(salespersonId);
		String raw = storeType;
		String t = (raw == null) ? "" : raw.trim();
		String storeTypeParam = t.isEmpty() ? "distributor" : t;
		Map<String, Object> body = salespersonRelShopListService.getDistributorDataList(companyId, salespersonIdStr,
				storeTypeParam, storeName, page, pageSize);
		return ResponseEntity.ok(Map.of("data", body));
	}

	@Operation(
			summary = "校验导购员的店铺信息",
			description =
					"鉴权面**非分组默认**：**方法级 @QywxSalespersonAuth + 请求头 x-wxapp-session**，"
							+ "**不是 Authorization Bearer FrontToken**，故 security=[]。"
							+ "可选请求头 **salesperson-type** 限定允许的导购类型（缺省允许 admin / verification_clerk）。"
							+ "鉴权失败由拦截器直写 **真实 HTTP 401** Dingo 401001。无 body。"
							+ "**salesperson_id 与 distributor_id 均必填**（query）：缺失/空白 → 嵌入 400"
							+ "「导购员id不能为空」/「店铺id不能为空」（**先校验前者**）；"
							+ "鉴权属性非 Map 或 company_id 无效 → 嵌入 400「企业信息有误」。"
							+ "**两个 ID 由入参提供，不取鉴权结果里的 salesperson_id**（可校验任意导购与店铺的关联）。"
							+ "**非数字或负数不报错，直接 status=false**（0 可通过解析）。"
							+ "判定：shops_rel_salesperson 存在 (company_id, salesperson_id, shop_id=distributor_id) 关联行，"
							+ "且店铺可解析 → true。**店铺解析有回落**：优先该 distributor_id 的有效店铺，"
							+ "否则公司默认店（is_default=1），默认店无效/缺失再回落自营主店（distributor_self=1）；"
							+ "因此 **distributor_id=0 或无效值也可能返回 true**。"
							+ "**外层不是标准 ApiResult**：返回 {data:{status}}，**无 code/msg**。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.salesperson.distributor.isvalid",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "x-wxapp-session", required = true,
						description = "企微导购会话 key（**真实鉴权凭据**；缺失或无效 → 真实 HTTP 401 Dingo 401001）",
						example = "3f2a9c1e8b7d4f60", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "salesperson-type", required = false,
						description = "限定允许的导购类型（有值时只允许该类型；缺省允许 admin / verification_clerk）",
						example = "admin", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "salesperson_id", required = true,
						description = "导购员 ID（**必填**；缺失/空白 → 嵌入 400「导购员id不能为空」；非数字/负数 → status=false）",
						example = "301", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = true,
						description = "店铺 ID（**必填**；缺失/空白 → 嵌入 400「店铺id不能为空」；非数字/负数 → status=false；"
								+ "**0 或无效值会走默认店/自营主店回落**）",
						example = "12", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:{status}}（无 code/msg）**，status 为布尔。"
								+ "失败同 200：{data:{message,status_code:400}} —— "
								+ "导购员id不能为空 / 店铺id不能为空 / 企业信息有误。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontDistributorIsValidSuccessEnvelopeDoc.class,
									SalespersonFrontDistributorIsValidParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-valid",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-invalid",
											summary = "无关联行 / ID 非数字或负数 / 店铺解析为空",
											value = "{\"data\":{\"status\":false}}"),
									@ExampleObject(
											name = "fail-salesperson-id",
											summary = "salesperson_id 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"导购员id不能为空\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-distributor-id",
											summary = "distributor_id 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"店铺id不能为空\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（QywxSalespersonAuthInterceptor 直写 Dingo）：缺 x-wxapp-session、"
								+ "会话缺失/非法、company_id 非正、work_userid/salesperson_type 空白、"
								+ "按允许类型查无导购行（当前手机号无权限）、会话与库不一致。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SalespersonFrontQywxAuth401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "missing-session",
												value = "{\"data\":{\"message\":\"Failed to authenticate because of bad credentials "
														+ "or an invalid authorization header.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = false)
	@QywxSalespersonAuth
	@GetMapping(value = "/wxapp/salesperson/distributor/is_valid", name = "校验导购员的店铺信息")
	public ResponseEntity<Map<String, Object>> checkDistributorIsValid(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "salesperson_id", required = false) String salespersonIdRaw,
			@RequestParam(value = "distributor_id", required = false) String distributorIdRaw) {
		if (salespersonIdRaw == null || !StringUtils.hasText(salespersonIdRaw.trim())) {
			throw new BadRequestException("导购员id不能为空");
		}
		if (distributorIdRaw == null || !StringUtils.hasText(distributorIdRaw.trim())) {
			throw new BadRequestException("店铺id不能为空");
		}
		long companyId = parseQywxCompanyIdFromRequest(request);
		boolean status = shopSalespersonCheckDistributorIsValidService.checkDistributorIsValid(companyId,
				salespersonIdRaw.trim(), distributorIdRaw.trim());
		return ResponseEntity.ok(Map.of("data", Map.of("status", status)));
	}

	@SuppressWarnings("unchecked")
	private static long parseQywxSalespersonIdFromRequest(HttpServletRequest request) {
		Object raw = request.getAttribute(QywxSalespersonAuthAttributes.REQUEST_ATTR);
		if (!(raw instanceof Map<?, ?> rawMap)) {
			throw new BadRequestException("导购身份无效");
		}
		Map<String, Object> auth = (Map<String, Object>) rawMap;
		Object sid = auth.get("salesperson_id");
		if (sid == null) {
			throw new BadRequestException("导购身份无效");
		}
		if (sid instanceof Number n) {
			long v = n.longValue();
			if (v <= 0L) {
				throw new BadRequestException("导购身份无效");
			}
			return v;
		}
		String s = sid.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			throw new BadRequestException("导购身份无效");
		}
		try {
			long v = Long.parseLong(s);
			if (v <= 0L) {
				throw new BadRequestException("导购身份无效");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("导购身份无效");
		}
	}

	@SuppressWarnings("unchecked")
	private static long parseQywxCompanyIdFromRequest(HttpServletRequest request) {
		Object raw = request.getAttribute(QywxSalespersonAuthAttributes.REQUEST_ATTR);
		if (!(raw instanceof Map<?, ?> rawMap)) {
			throw new BadRequestException("导购身份无效");
		}
		Map<String, Object> auth = (Map<String, Object>) rawMap;
		Object cid = auth.get("company_id");
		if (cid == null) {
			throw new BadRequestException("企业信息有误");
		}
		if (cid instanceof Number n) {
			long v = n.longValue();
			if (v <= 0L) {
				throw new BadRequestException("企业信息有误");
			}
			return v;
		}
		String s = cid.toString().trim();
		if (!StringUtils.hasText(s)) {
			throw new BadRequestException("企业信息有误");
		}
		try {
			long v = Long.parseLong(s);
			if (v <= 0L) {
				throw new BadRequestException("企业信息有误");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("企业信息有误");
		}
	}
}