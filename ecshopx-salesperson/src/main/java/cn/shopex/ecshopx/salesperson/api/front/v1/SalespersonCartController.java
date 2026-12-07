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
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.service.salesperson.SalespersonCartDataListFacade;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.QywxSalespersonAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontCartCountBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontCartCountParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontCartCountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontQywxAuth401EnvelopeDoc;
import cn.shopex.ecshopx.salesperson.service.SalespersonCartAddDataService;
import cn.shopex.ecshopx.salesperson.service.SalespersonCartCheckStatusService;
import cn.shopex.ecshopx.salesperson.service.SalespersonCartCountService;
import cn.shopex.ecshopx.salesperson.service.SalesPromotionsCreateService;
import cn.shopex.ecshopx.salesperson.service.SalespersonScanCodeAddCartService;
import cn.shopex.ecshopx.salesperson.web.ShopSalespersonFrontRequestMerge;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-导购购物车", description = "H5/wxapp 导购员购物车增删改查与促销单（企微导购会话鉴权）")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@QywxSalespersonAuth
@RestController("salespersonCartFrontV1")
@RequestMapping("/api/v1/h5app")
public class SalespersonCartController {

	private final SalespersonScanCodeAddCartService salespersonScanCodeAddCartService;
	private final SalespersonCartCheckStatusService salespersonCartCheckStatusService;
	private final SalespersonCartCountService salespersonCartCountService;
	private final SalespersonCartAddDataService salespersonCartAddDataService;
	private final SalespersonCartDataListFacade salespersonCartDataListFacade;
	private final SalesPromotionsCreateService salesPromotionsCreateService;

	public SalespersonCartController(
			SalespersonScanCodeAddCartService salespersonScanCodeAddCartService,
			SalespersonCartCheckStatusService salespersonCartCheckStatusService,
			SalespersonCartCountService salespersonCartCountService,
			SalespersonCartAddDataService salespersonCartAddDataService,
			SalespersonCartDataListFacade salespersonCartDataListFacade,
			SalesPromotionsCreateService salesPromotionsCreateService) {
		this.salespersonScanCodeAddCartService = salespersonScanCodeAddCartService;
		this.salespersonCartCheckStatusService = salespersonCartCheckStatusService;
		this.salespersonCartCountService = salespersonCartCountService;
		this.salespersonCartAddDataService = salespersonCartAddDataService;
		this.salespersonCartDataListFacade = salespersonCartDataListFacade;
		this.salesPromotionsCreateService = salesPromotionsCreateService;
	}

	@GetMapping(value = "/wxapp/salesperson/cartdataadd", name = "导购员购物车新增")
	public ResponseEntity<Map<String, Object>> cartdataAdd(HttpServletRequest request) {
		Map<String, Object> merged = ShopSalespersonFrontRequestMerge.parameterMapToMapLikeResolver(request);
		Object rawAuth = request.getAttribute(QywxSalespersonAuthAttributes.REQUEST_ATTR);
		if (!(rawAuth instanceof Map<?, ?>)) {
			throw new BadRequestException("导购身份无效");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> authMap = (Map<String, Object>) rawAuth;

		long sessionSpId = longFromAuth(authMap.get("session_salesperson_id"));
		if (sessionSpId <= 0) {
			throw new ResourceException("您的账号有误");
		}
		long spId = longFromAuth(authMap.get("salesperson_id"));
		if (spId <= 0) {
			throw new ResourceException("您的账号有误");
		}
		long companyId = longFromAuth(authMap.get("company_id"));
		if (companyId <= 0) {
			throw new BadRequestException("企业信息有误");
		}

		Map<String, Object> filter = new LinkedHashMap<>();
		filter.put("item_id", merged.get("item_id"));
		filter.put("salesperson_id", authMap.get("salesperson_id"));
		filter.put("distributor_id", authMap.get("distributor_id"));
		filter.put("company_id", authMap.get("company_id"));

		Map<String, Object> params = new LinkedHashMap<>();
		params.put("num", resolveNumForCartAdd(merged));
		params.put("is_checked", parseIsCheckedForCartAdd(merged));

		boolean accumulate = parseIsAccumulateFlag(merged);
		Map<String, Object> result = salespersonCartAddDataService.addCartdata(filter, params, accumulate);
		return ResponseEntity.ok(Map.of("data", result));
	}

	@PostMapping(value = "/wxapp/salesperson/scancodeAddcart", name = "扫条形码加入购物车")
	public ResponseEntity<?> scanCodeSales(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = ShopSalespersonFrontRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Object rawAuth = request.getAttribute(QywxSalespersonAuthAttributes.REQUEST_ATTR);
		if (!(rawAuth instanceof Map<?, ?>)) {
			throw new BadRequestException("导购身份无效");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> authMap = (Map<String, Object>) rawAuth;
		Map<String, Object> result = salespersonScanCodeAddCartService.scanCodeSales(request, merged, authMap);
		return ResponseEntity.ok(Map.of("data", result));
	}

	@GetMapping(value = "/wxapp/salesperson/cartdatalist", name = "获取导购员购物车")
	public ResponseEntity<Map<String, Object>> getCartdataList(HttpServletRequest request) {
		Map<String, Object> merged = ShopSalespersonFrontRequestMerge.parameterMapToMapLikeResolver(request);
		Object rawAuth = request.getAttribute(QywxSalespersonAuthAttributes.REQUEST_ATTR);
		if (!(rawAuth instanceof Map<?, ?>)) {
			throw new BadRequestException("导购身份无效");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> authMap = (Map<String, Object>) rawAuth;

		long sessionSpId = longFromAuth(authMap.get("session_salesperson_id"));
		if (sessionSpId <= 0) {
			throw new ResourceException("您的账号有误");
		}
		long spId = longFromAuth(authMap.get("salesperson_id"));
		if (spId <= 0) {
			throw new ResourceException("您的账号有误");
		}
		long companyId = longFromAuth(authMap.get("company_id"));
		if (companyId <= 0) {
			throw new BadRequestException("企业信息有误");
		}

		Map<String, Object> filter = new LinkedHashMap<>();
		filter.put("salesperson_id", authMap.get("salesperson_id"));
		filter.put("distributor_id", authMap.get("distributor_id"));
		filter.put("company_id", authMap.get("company_id"));

		long userId = userIdFromQuery(merged.get("user_id"));
		Map<String, Object> result = salespersonCartDataListFacade.getCartdataList(userId, filter, request);
		return ResponseEntity.ok(Map.of("data", result));
	}

	@PutMapping(value = "/wxapp/salesperson/cartupdate/checkstatus", name = "修改购物车选中状态")
	public ResponseEntity<Map<String, Object>> updateCartCheckStatus(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = ShopSalespersonFrontRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Object rawAuth = request.getAttribute(QywxSalespersonAuthAttributes.REQUEST_ATTR);
		if (!(rawAuth instanceof Map<?, ?>)) {
			throw new BadRequestException("导购身份无效");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> authMap = (Map<String, Object>) rawAuth;
		salespersonCartCheckStatusService.updateCartCheckStatus(merged, authMap);
		return ResponseEntity.ok(Map.of("data", Map.of("status", true)));
	}

	@Operation(
			summary = "获取购物车数量",
			description =
					"鉴权面**非分组默认**：**类级 @QywxSalespersonAuth + 请求头 x-wxapp-session**"
							+ "（QywxSalespersonAuthInterceptor，Redis frontSession3rd:），"
							+ "**不是 Authorization Bearer FrontToken**，故 security=[]。"
							+ "可选请求头 **salesperson-type** 限定允许的导购类型（缺省允许 admin / verification_clerk）。"
							+ "鉴权失败由拦截器直写 **真实 HTTP 401** Dingo {data:{message,code:401001,status_code:401}}。"
							+ "**无入参**（不读 query/body）。"
							+ "拦截器放行但属性非 Map → 嵌入 **400**「导购身份无效」；"
							+ "**session_salesperson_id / salesperson_id / company_id 任一 ≤0 → 嵌入 422「您的账号有误」**"
							+ "（三者均宽松解析，非数字 → 0；**会话原值与库表写回值分别校验**）。"
							+ "**外层不是标准 ApiResult**：返回 {data:…}，**无 code/msg**；"
							+ "data 恒 2 键 cart_count（COUNT(*) 行数）/ item_count（SUM(num) 件数）。"
							+ "统计只按 **company_id + salesperson_id**，**不按 distributor_id、不过滤 is_checked**；"
							+ "SUM 为 NULL → 0，溢出 int 时截断。"
							+ "副作用：无（只读 SELECT 聚合）。",
			operationId = "h5app.wxapp.salesperson.cartcount",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "x-wxapp-session", required = true,
						description = "企微导购会话 key（**真实鉴权凭据**；缺失或无效 → 真实 HTTP 401 Dingo 401001）",
						example = "3f2a9c1e8b7d4f60", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "salesperson-type", required = false,
						description = "限定允许的导购类型（有值时只允许该类型；缺省允许 admin / verification_clerk）",
						example = "admin", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:{cart_count,item_count}}（无 code/msg）**。"
								+ "失败同 200：{data:{message,status_code}} —— "
								+ "422（您的账号有误）、400（导购身份无效）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontCartCountSuccessEnvelopeDoc.class,
									SalespersonFrontCartCountBizFailEnvelopeDoc.class,
									SalespersonFrontCartCountParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"data\":{\"cart_count\":3,\"item_count\":7}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "购物车为空（SUM 为 NULL → 0）",
											value = "{\"data\":{\"cart_count\":0,\"item_count\":0}}"),
									@ExampleObject(
											name = "fail-account",
											summary = "会话/库表导购 ID 或公司 ID 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"您的账号有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-identity",
											summary = "鉴权属性非 Map（嵌入 400）",
											value = "{\"data\":{\"message\":\"导购身份无效\",\"status_code\":400}}")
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
	@GetMapping(value = "/wxapp/salesperson/cartcount", name = "获取购物车数量")
	public ResponseEntity<Map<String, Object>> getCartItemCount(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object rawAuth = request.getAttribute(QywxSalespersonAuthAttributes.REQUEST_ATTR);
		if (!(rawAuth instanceof Map<?, ?>)) {
			throw new BadRequestException("导购身份无效");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> authMap = (Map<String, Object>) rawAuth;
		Map<String, Object> result = salespersonCartCountService.getCartItemCount(authMap);
		return ResponseEntity.ok(Map.of("data", result));
	}

	@GetMapping(value = "/wxapp/salesperson/salesPromotion", name = "获取导购员促销单")
	public ResponseEntity<Map<String, Object>> createSalesPromotion(HttpServletRequest request) {
		Map<String, Object> merged = ShopSalespersonFrontRequestMerge.parameterMapToMapLikeResolver(request);
		Object rawAuth = request.getAttribute(QywxSalespersonAuthAttributes.REQUEST_ATTR);
		if (!(rawAuth instanceof Map<?, ?>)) {
			throw new BadRequestException("导购身份无效");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> authMap = (Map<String, Object>) rawAuth;

		long sessionSpId = longFromAuth(authMap.get("session_salesperson_id"));
		if (sessionSpId <= 0) {
			throw new ResourceException("您的账号有误");
		}
		long spId = longFromAuth(authMap.get("salesperson_id"));
		if (spId <= 0) {
			throw new ResourceException("您的账号有误");
		}
		long companyId = longFromAuth(authMap.get("company_id"));
		if (companyId <= 0) {
			throw new BadRequestException("企业信息有误");
		}

		Map<String, Object> filter = new LinkedHashMap<>();
		filter.put("salesperson_id", authMap.get("salesperson_id"));
		filter.put("distributor_id", authMap.get("distributor_id"));
		filter.put("company_id", authMap.get("company_id"));

		long salespersonId = longFromAuth(authMap.get("salesperson_id"));
		long distributorId = longFromAuth(authMap.get("distributor_id"));

		Map<String, Object> cartData =
				salespersonCartDataListFacade.getCartdataListForCheckout(0L, filter, request);

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> validCart = (List<Map<String, Object>>) cartData.get("valid_cart");
		if (validCart != null && !validCart.isEmpty()) {
			Map<String, Object> bucket0 = validCart.get(0);
			Object listObj = bucket0.get("list");
			if (listObj instanceof List<?> rawList && !rawList.isEmpty()) {
				@SuppressWarnings("unchecked")
				List<Map<String, Object>> cartlist = (List<Map<String, Object>>) listObj;
				Map<String, Object> salePromotion =
						salesPromotionsCreateService.createSalesPromotions(
								companyId, salespersonId, distributorId, cartlist);
				bucket0.put("sales_promotion_id", salePromotion.get("sales_promotion_id"));
			}
		}

		return ResponseEntity.ok(Map.of("data", cartData));
	}

	private static long userIdFromQuery(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		String s = v.toString().trim();
		if (s.isEmpty()) {
			return 0L;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static long longFromAuth(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		String s = v.toString().trim();
		if (s.isEmpty()) {
			return 0L;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static boolean parseIsCheckedForCartAdd(Map<String, Object> merged) {
		if (!merged.containsKey("is_checked")) {
			return true;
		}
		return checkedFlagToBoolean(merged.get("is_checked"));
	}

	private static boolean checkedFlagToBoolean(Object raw) {
		if (raw == null) {
			return false;
		}
		if (raw instanceof Boolean b) {
			return b;
		}
		if (raw instanceof Number n) {
			return n.intValue() != 0;
		}
		if (raw instanceof String s) {
			s = s.trim();
			if (s.isEmpty()) {
				return false;
			}
			if ("false".equals(s)) {
				return false;
			}
			return true;
		}
		String s = raw.toString().trim();
		if (s.isEmpty()) {
			return false;
		}
		if ("false".equals(s)) {
			return false;
		}
		return true;
	}

	private static boolean parseIsAccumulateFlag(Map<String, Object> merged) {
		if (!merged.containsKey("is_accumulate")) {
			return true;
		}
		Object raw = merged.get("is_accumulate");
		if (raw instanceof Boolean b) {
			return b;
		}
		if (raw instanceof Number n) {
			return n.longValue() != 0L;
		}
		if (raw instanceof String s) {
			s = s.trim();
			if (s.equalsIgnoreCase("false") || "0".equals(s)) {
				return false;
			}
			return true;
		}
		String s = raw.toString().trim();
		if (s.equalsIgnoreCase("false") || "0".equals(s)) {
			return false;
		}
		return true;
	}

	private static long resolveNumForCartAdd(Map<String, Object> merged) {
		Object n = merged.get("num");
		if (n == null) {
			return 0L;
		}
		if (n instanceof Number num) {
			return num.longValue();
		}
		String s = n.toString().trim();
		if (s.isEmpty()) {
			return 0L;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
