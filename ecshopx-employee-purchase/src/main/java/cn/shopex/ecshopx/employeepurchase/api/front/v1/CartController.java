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

package cn.shopex.ecshopx.employeepurchase.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseCartAddService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseCartCheckStatusService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseCartCountService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseCartDataListService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseCartDeleteService;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeCartDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeCartListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeCartAddBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeCartAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeCartUpdateBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeCartUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeCartCheckStatusBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeCartCheckStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeCartCountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeActivityParam400EnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeActivityBizFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontServerErrorEnvelopeDoc;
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
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-内购购物车", description = "内购购物车增删改查/数量/选中态（employee-purchase cart front）")
@RestController("employeepurchaseCartFrontV1")
@RequestMapping("/api/v1/h5app")
public class CartController {

	private final H5BearerJwtClaimsService h5BearerJwtClaimsService;
	private final EmployeePurchaseCartAddService employeePurchaseCartAddService;
	private final EmployeePurchaseCartCheckStatusService employeePurchaseCartCheckStatusService;
	private final EmployeePurchaseCartDataListService employeePurchaseCartDataListService;
	private final EmployeePurchaseCartCountService employeePurchaseCartCountService;
	private final EmployeePurchaseCartDeleteService employeePurchaseCartDeleteService;

	public CartController(
			H5BearerJwtClaimsService h5BearerJwtClaimsService,
			EmployeePurchaseCartAddService employeePurchaseCartAddService,
			EmployeePurchaseCartCheckStatusService employeePurchaseCartCheckStatusService,
			EmployeePurchaseCartDataListService employeePurchaseCartDataListService,
			EmployeePurchaseCartCountService employeePurchaseCartCountService,
			EmployeePurchaseCartDeleteService employeePurchaseCartDeleteService) {
		this.h5BearerJwtClaimsService = h5BearerJwtClaimsService;
		this.employeePurchaseCartAddService = employeePurchaseCartAddService;
		this.employeePurchaseCartCheckStatusService = employeePurchaseCartCheckStatusService;
		this.employeePurchaseCartDataListService = employeePurchaseCartDataListService;
		this.employeePurchaseCartCountService = employeePurchaseCartCountService;
		this.employeePurchaseCartDeleteService = employeePurchaseCartDeleteService;
	}

	@Operation(
			summary = "内购加购",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）+ 方法内 verify 失败/company_id/user_id 缺陷 → 真实 401 401001；claims.disabled → 真实 401 401002。"
					+ "@FlexibleBody Map + query/form 双通道（JSON content-type 时 query 合并后 body 优先；非法 JSON/空体回落）。company_id/user_id 取 JWT 不可覆盖。"
					+ "校验链：企业ID必填（422）→ item_id/cart_id 至少一有效正 Long（422 商品ID必填；仅 cart_id 反查行，行缺失 → 422 加入购物车的数据有误）→ shop_id≠0 且 shop_type=distributor 时店铺 is_valid 校验（422 当前店铺已失效）→ "
					+ "活动不存在/已取消/已暂停/已结束/企业不参与该活动 → 422；口令活动先走口令名额校验（会员信息不存在/口令企业配置不存在/名额已满 422，可能写参与绑定）；员工时段（非员工购买时段）或亲友开关+亲友时段（不是员工，无权购买/既不是员工也不是亲友，无权购买/非亲友购买时段）→ 422；"
					+ "商品 company/onsale 校验（无效商品）、药品单次上限（超出药品单次最大可购买数量,最大可购买:N个）、活动在架（商品未参加内购活动）、库存（活动库存不足）→ 422；每人限购限额（商品购买数量已达限额/商品购买金额已达限额）→ 422。"
					+ "三形态：**num>0** DB 行 INSERT/UPDATE（is_accumulate 缺省 true 累加）返回 10 键行；**num≤0 且已有行** DELETE 返回 data=[]；**cart_type=fastbuy** 不落库写 Redis 600s 返回 11 键回显（cart_id 恒 0）。"
					+ "防御性 BadRequest（公司ID必填/活动ID必填/用户ID必填，claims 已前置保证）→ 嵌入 400。",
			operationId = "h5app.wxapp.employeepurchase.cart.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "加购入参（@FlexibleBody；query/form 同名键等价，JSON 时 body 优先；enterprise_id/activity_id 必填，item_id/cart_id 至少一有效）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EmployeeCartAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"enterprise_id\":2,\"activity_id\":5,\"item_id\":101,\"num\":2,\"is_checked\":true,\"is_accumulate\":true,\"cart_type\":\"cart\",\"distributor_id\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功三形态：DB 行（10 键）/ data=[]（num≤0 删除）/ fastbuy 回显（11 键）。业务失败：HTTP 200 嵌入 422 {data:{message,status_code}}（校验链文案见 description）或防御性嵌入 400（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeCartAddSuccessEnvelopeDoc.class,
													EmployeeActivityBizFailEnvelopeDoc.class,
													EmployeeActivityParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-row",
											summary = "DB 行（新增/累加/覆盖）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"cart_id\":1001,\"company_id\":11,\"enterpr"
											+ "ise_id\":2,\"activity_id\":5,\"user_id\":101,\"shop_type\":\"distributor\",\"shop_id\":0"
											+ ",\"item_id\":101,\"num\":2,\"is_checked\":true}}"),
									@ExampleObject(
											name = "success-deleted",
											summary = "num≤0 且已有行（删除，data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "success-fastbuy",
											summary = "cart_type=fastbuy（Redis 回显，cart_id 恒 0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":11,\"user_id\":101,\"enterpri"
											+ "se_id\":2,\"activity_id\":5,\"item_id\":101,\"cart_id\":0,\"shop_id\":0,\"cart_type\":\""
											+ "fastbuy\",\"shop_type\":\"distributor\",\"num\":2,\"is_checked\":true}}"),
									@ExampleObject(
											name = "fail-not-in-activity",
											summary = "商品未参加内购活动（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品未参加内购活动\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit-num",
											summary = "每人限购（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品购买数量已达限额\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify/company_id/user_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping("/wxapp/employeepurchase/cart")
	public ResponseEntity<ApiResult<Object>> cartDataAdd(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long companyId = parseCompanyIdFromClaims(claims);
		long userId = parseUserIdFromClaims(claims);

		long distributorId = parseLongDefault(merged.get("distributor_id"), 0L);

		LinkedHashMap<String, Object> filter = new LinkedHashMap<>();
		filter.put("company_id", companyId);
		filter.put("user_id", userId);
		filter.put("enterprise_id", merged.get("enterprise_id"));
		filter.put("activity_id", merged.get("activity_id"));
		Object itemRaw = merged.get("item_id");
		if (itemRaw != null) {
			filter.put("item_id", itemRaw);
		}
		filter.put("shop_id", distributorId);

		Optional<Long> validCartId = parseValidPositiveLong(merged.get("cart_id"));
		validCartId.ifPresent(cid -> filter.put("cart_id", cid));

		LinkedHashMap<String, Object> params = new LinkedHashMap<>();
		params.put("cart_type", defaultString(merged.get("cart_type"), "cart"));
		params.put("shop_type", defaultString(merged.get("shop_type"), "distributor"));
		params.put("shop_id", distributorId);
		validCartId.ifPresent(cid -> params.put("cart_id", cid));
		params.put("num", parseNumForCart(merged.get("num")));
		params.put("is_checked", parseIsCheckedForCart(merged.get("is_checked")));
		boolean isAccumulate = parseIsAccumulate(merged.get("is_accumulate"));

		Object result =
				employeePurchaseCartAddService.addCartData(
						companyId, userId, filter, params, isAccumulate);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static long parseCompanyIdFromClaims(Map<String, Object> claims) {
		Object raw = claims.get("company_id");
		if (raw == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		try {
			long v = Long.parseLong(raw.toString().trim());
			if (v <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
	}

	private static long parseUserIdFromClaims(Map<String, Object> claims) {
		Object claimUid = claims.get("user_id");
		if (claimUid == null || !authUserIdTruthy(claimUid)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		long userId = parseLongFlexible(claimUid, 0L);
		if (userId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return userId;
	}

	private static Map<String, Object> mergeInputLikeFlexibleResolver(
			HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase(Locale.ROOT).contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMap(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap()
				.forEach(
						(k, v) -> {
							if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
								m.put(k, v[0]);
							}
						});
		return m;
	}

	private static boolean isAccountDisabled(Object v) {
		if (v == null) {
			return false;
		}
		if (Boolean.TRUE.equals(v)) {
			return true;
		}
		String s = v.toString().trim();
		return "1".equals(s) || "true".equalsIgnoreCase(s);
	}

	private static boolean authUserIdTruthy(Object raw) {
		if (raw == null) {
			return false;
		}
		if (raw instanceof Number n) {
			return n.longValue() > 0L;
		}
		String s = raw.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			return false;
		}
		try {
			return Long.parseLong(s) > 0L;
		} catch (NumberFormatException e) {
			return true;
		}
	}

	private static long parseLongFlexible(Object raw, long defaultVal) {
		if (raw == null) {
			return defaultVal;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(raw.toString().trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	private static long parseLongDefault(Object v, long def) {
		if (v == null) {
			return def;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static Optional<Long> parseValidPositiveLong(Object v) {
		if (v == null) {
			return Optional.empty();
		}
		if (v instanceof Number n) {
			long x = n.longValue();
			return x > 0L ? Optional.of(x) : Optional.empty();
		}
		String s = v.toString().trim();
		if (!StringUtils.hasText(s)) {
			return Optional.empty();
		}
		try {
			long x = Long.parseLong(s);
			return x > 0L ? Optional.of(x) : Optional.empty();
		} catch (NumberFormatException e) {
			return Optional.empty();
		}
	}

	private static long requirePositiveLongResource(Object raw, String message) {
		if (raw == null) {
			throw new ResourceException(message);
		}
		if (raw instanceof Number n) {
			if (n.longValue() <= 0L) {
				throw new ResourceException(message);
			}
			return n.longValue();
		}
		String s = raw.toString().trim();
		if (!StringUtils.hasText(s)) {
			throw new ResourceException(message);
		}
		try {
			long x = Long.parseLong(s);
			if (x <= 0L) {
				throw new ResourceException(message);
			}
			return x;
		} catch (NumberFormatException e) {
			throw new ResourceException(message);
		}
	}

	private static boolean parseIsCheckedForUpdateCartCheckStatus(Object v) {
		if (v == null) {
			return false;
		}
		if (Boolean.FALSE.equals(v)) {
			return false;
		}
		if (v instanceof Number n) {
			return n.longValue() != 0L;
		}
		String s = v.toString().trim();
		if (s.isEmpty() || "0".equals(s) || "false".equals(s)) {
			return false;
		}
		return true;
	}

	private static String defaultString(Object raw, String def) {
		if (raw == null) {
			return def;
		}
		String s = raw.toString().trim();
		return s.isEmpty() ? def : s;
	}

	private static long parseNumForCart(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Boolean b) {
			return b ? 1L : 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		String s = v.toString().trim();
		if (s.isEmpty()) {
			return 0L;
		}
		try {
			if (s.indexOf('.') >= 0) {
				return 0L;
			}
			return Long.parseLong(s.trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static Boolean parseIsCheckedForCart(Object v) {
		if (v == null) {
			return Boolean.TRUE;
		}
		if (v instanceof Boolean b) {
			return b;
		}
		if (v instanceof Number n) {
			return n.longValue() != 0L;
		}
		String s = v.toString().trim();
		String lower = s.toLowerCase(Locale.ROOT);
		if ("false".equals(lower)
				|| "0".equals(lower)
				|| "no".equals(lower)
				|| "off".equals(lower)
				|| s.isEmpty()) {
			return Boolean.FALSE;
		}
		if ("true".equals(lower)
				|| "1".equals(lower)
				|| "yes".equals(lower)
				|| "on".equals(lower)) {
			return Boolean.TRUE;
		}
		return Boolean.TRUE;
	}

	private static boolean parseIsAccumulate(Object v) {
		if (v == null) {
			return true;
		}
		if (Boolean.FALSE.equals(v)) {
			return false;
		}
		if (v instanceof Number n && n.longValue() == 0L) {
			return false;
		}
		String s = v.toString().trim();
		if ("false".equalsIgnoreCase(s) || "0".equals(s)) {
			return false;
		}
		return true;
	}

	@Operation(
			summary = "修改内购购物车数量",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）+ 方法内 verify 失败/company_id/user_id 缺陷 → 真实 401 401001；claims.disabled → 真实 401 401002。"
					+ "@FlexibleBody Map + query/form 双通道（JSON content-type 时 query 合并后 body 优先）。company_id/user_id 取 JWT 不可覆盖。"
					+ "**数量恒覆盖非累加（无 is_accumulate 语义）；无 fastbuy 分支（cart_type 不读取）**。"
					+ "校验：企业ID必填（422）→ item_id/cart_id 至少一有效正 Long（422 商品ID必填）→ 行定位（company+user+enterprise+activity + 可选 cart_id/item_id 等值 LIMIT 1）不存在或 num≤0 → 422 更新购物车的数据有误（**不删除行**）。"
					+ "后续校验链同加购（用定位行的 item_id）：店铺失效/活动不存在·已取消·已暂停·已结束/企业不参与该活动/口令名额/员工亲友时段/无效商品/药品单次上限/商品未参加内购活动/活动库存不足/商品购买数量·金额已达限额 → 422。"
					+ "副作用：UPDATE employee_purchase_cart（num 覆盖/is_checked/条件 shop_id·shop_type 回写）；口令分支可能写参与绑定。成功返回回读行 10 键（复用 EmployeeCartAddRow）。"
					+ "防御性 BadRequest（公司ID必填/活动ID必填/用户ID必填）→ 嵌入 400。",
			operationId = "h5app.wxapp.employeepurchase.cart.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "改数入参（@FlexibleBody；query/form 同名键等价，JSON 时 body 优先；enterprise_id/activity_id 必填，item_id/cart_id 至少一有效，num 必填正数覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EmployeeCartUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"enterprise_id\":2,\"activity_id\":5,\"cart_id\":1001,\"num\":3,\"is_checked\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=回读行 10 键。业务失败：HTTP 200 嵌入 422 {data:{message,status_code}}（更新购物车的数据有误/校验链文案）或防御性嵌入 400（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeCartUpdateSuccessEnvelopeDoc.class,
													EmployeeActivityBizFailEnvelopeDoc.class,
													EmployeeActivityParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新后回读行",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"cart_id\":1001,\"company_id\":11,\"enterpr"
											+ "ise_id\":2,\"activity_id\":5,\"user_id\":101,\"shop_type\":\"distributor\",\"shop_id\":0"
											+ ",\"item_id\":101,\"num\":3,\"is_checked\":true}}"),
									@ExampleObject(
											name = "fail-row-or-num",
											summary = "行不存在或 num≤0（嵌入 422）",
											value = "{\"data\":{\"message\":\"更新购物车的数据有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-stock",
											summary = "活动库存不足（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动库存不足\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify/company_id/user_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping("/wxapp/employeepurchase/cart")
	public ResponseEntity<ApiResult<Object>> updateCartData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long companyId = parseCompanyIdFromClaims(claims);
		long userId = parseUserIdFromClaims(claims);

		LinkedHashMap<String, Object> filter = new LinkedHashMap<>();
		filter.put("company_id", companyId);
		filter.put("user_id", userId);
		filter.put("enterprise_id", merged.get("enterprise_id"));
		filter.put("activity_id", merged.get("activity_id"));

		parseValidPositiveLong(merged.get("cart_id")).ifPresent(cid -> filter.put("cart_id", cid));
		parseValidPositiveLong(merged.get("item_id")).ifPresent(iid -> filter.put("item_id", iid));

		if (merged.containsKey("shop_id")) {
			filter.put("shop_id", parseLongDefault(merged.get("shop_id"), 0L));
		}
		if (merged.containsKey("shop_type")) {
			filter.put("shop_type", merged.get("shop_type"));
		}

		LinkedHashMap<String, Object> params = new LinkedHashMap<>();
		params.put("num", parseNumForCart(merged.get("num")));
		params.put("is_checked", parseIsCheckedForCart(merged.get("is_checked")));
		if (merged.containsKey("shop_id")) {
			params.put("shop_id", merged.get("shop_id"));
		}
		if (merged.containsKey("shop_type")) {
			params.put("shop_type", merged.get("shop_type"));
		}

		Map<String, Object> result =
				employeePurchaseCartAddService.updateCartData(companyId, userId, filter, params);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "修改内购购物车选中状态",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）+ 方法内 verify 失败/company_id/user_id 缺陷 → 真实 401 401001；claims.disabled → 真实 401 401002。"
					+ "@FlexibleBody Map + query/form 双通道（JSON content-type 时 query 合并后 body 优先）。company_id/user_id 取 JWT 不可覆盖。"
					+ "cart_id/enterprise_id/activity_id 必填正 Long（缺失/非法/≤0 → 嵌入 422 购物车ID必填/企业ID必填/活动ID必填）。"
					+ "**is_checked 缺省 false**（false/0/空串 → false，其余含非法串 → true；与加购/改数缺省 true 不同）。"
					+ "五元组（company+user+enterprise+activity+cart_id）定位行 LIMIT 1：不存在或当前态==目标态 → data.status=0（不报错）；否则 UPDATE is_checked 返回受影响行数。"
					+ "**不做活动/企业参与/商品/时段校验**。副作用：仅条件 UPDATE employee_purchase_cart.is_checked。",
			operationId = "h5app.wxapp.employeepurchase.cart.checkstatus",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "选中态入参（@FlexibleBody；query/form 同名键等价，JSON 时 body 优先；cart_id/enterprise_id/activity_id 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EmployeeCartCheckStatusBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"cart_id\":1001,\"enterprise_id\":2,\"activity_id\":5,\"is_checked\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={status:行数}（0=行不存在或状态已一致；1=已更新）。业务失败：HTTP 200 嵌入 422 {data:{message,status_code}}（三必填文案，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeCartCheckStatusSuccessEnvelopeDoc.class,
													EmployeeActivityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-updated",
											summary = "已更新（status=1）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":1}}"),
									@ExampleObject(
											name = "success-noop",
											summary = "行不存在或状态一致（status=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":0}}"),
									@ExampleObject(
											name = "fail-cart-id",
											summary = "cart_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"购物车ID必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify/company_id/user_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping("/wxapp/employeepurchase/cart/checkstatus")
	public ResponseEntity<ApiResult<Object>> updateCartCheckStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);

		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long companyId = parseCompanyIdFromClaims(claims);
		long userId = parseUserIdFromClaims(claims);

		long cartId =
				parseValidPositiveLong(merged.get("cart_id"))
						.orElseThrow(() -> new ResourceException("购物车ID必填"));
		long enterpriseId =
				requirePositiveLongResource(merged.get("enterprise_id"), "企业ID必填");
		long activityId =
				requirePositiveLongResource(merged.get("activity_id"), "活动ID必填");

		boolean isChecked = parseIsCheckedForUpdateCartCheckStatus(merged.get("is_checked"));
		int rows =
				employeePurchaseCartCheckStatusService.updateCartCheckStatus(
						companyId, userId, enterpriseId, activityId, cartId, isChecked);

		LinkedHashMap<String, Object> data = new LinkedHashMap<>();
		data.put("status", rows);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取内购购物车列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）+ 方法内 verify 失败/company_id/user_id 缺陷 → 真实 401 401001；claims.disabled → 真实 401 401002。"
					+ "enterprise_id/activity_id 必填正 Long（缺失/空白/非数字/≤0 → 嵌入 422 企业ID必填/活动ID必填）。"
					+ "空态（活动不存在 / status=cancel·pending·over / 无购物车行 / SKU 全失效）→ {invalid_cart:[],valid_cart:[],purchase_mode:null}（**无 purchase_mode_desc 键**）。"
					+ "命中：valid_cart 恒 1 分组（shop_id/shop_name/is_ziti 恒 false/is_delivery 恒 true + 选中行合计 4 键 + list）；行=handle 显式构造 40 键（17 键 PHP 字符串化；type=1 行跳过；is_prescription 仅药品；limit/aggregate 4 键）；invalid_cart 行 14 键不字符串化。"
					+ "价格：活动价覆写 price、原价存 sale_price；不共享库存时 store 用活动库存，无活动行 store=0。"
					+ "**副作用**：SKU 不存在的购物车行 DELETE；失效行批量 UPDATE is_checked=false；num≤0 且有库存 → UPDATE num=1；num>库存仅内存钳制不回写。",
			operationId = "h5app.wxapp.employeepurchase.cart.list",
			parameters = {
				@Parameter(name = "enterprise_id", in = ParameterIn.QUERY, required = true,
						description = "企业 id（必填正 Long；缺失/非数字/≤0 → 嵌入 422 企业ID必填）", example = "2", schema = @Schema(type = "string")),
				@Parameter(name = "activity_id", in = ParameterIn.QUERY, required = true,
						description = "活动 id（必填正 Long；活动不存在 → 空态而非报错）", example = "5", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={invalid_cart,valid_cart,purchase_mode,purchase_mode_desc}（空态缺 purchase_mode_desc；行键集见 EmployeeCartValidRow/EmployeeCartInvalidRow）。业务失败：HTTP 200 嵌入 422 {data:{message,status_code}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeCartListSuccessEnvelopeDoc.class,
													EmployeeActivityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（单分组单行，非药品 39 键全量）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"invalid_cart\":[],\"valid_cart\":[{\"shop_"
											+ "id\":0,\"shop_name\":\"\",\"is_ziti\":false,\"is_delivery\":true,\"item_fee\":18000,\"ca"
											+ "rt_total_price\":18000,\"cart_total_num\":2,\"cart_total_count\":1,\"total_fee\":18000,\""
											+ "list\":[{\"cart_id\":\"1001\",\"company_id\":\"11\",\"enterprise_id\":\"2\",\"activity_"
											+ "id\":\"5\",\"user_id\":\"101\",\"shop_type\":\"employee_purchase\",\"shop_id\":0,\"item_"
											+ "id\":\"101\",\"num\":\"2\",\"is_checked\":true,\"price\":\"9000\",\"sale_price\":\"10000"
											+ "\",\"market_price\":\"12000\",\"item_name\":\"口罩\",\"pics\":\"\",\"item_spec_desc\":\"\""
											+ ",\"goods_id\":\"11\",\"type\":\"0\",\"taxation_num\":\"0\",\"taxstrategy_id\":\"0\",\"or"
											+ "igincountry_id\":\"\",\"is_medicine\":\"0\",\"start_num\":\"0\",\"is_last_price\":false,"
											+ "\"discount_fee\":0,\"total_fee\":18000,\"store\":50,\"brief\":null,\"item_type\":\"norma"
											+ "l\",\"approve_status\":\"onsale\",\"parent_id\":0,\"item_category\":null,\"crossborder_t"
											+ "ax_rate\":\"0\",\"origincountry_name\":\"\",\"origincountry_img_url\":\"\",\"limit_num\""
											+ ":2,\"limit_fee\":50000,\"aggregate_num\":0,\"aggregate_fee\":0}]}],\"purchase_mode\":\"c"
											+ "ash\",\"purchase_mode_desc\":\"现金\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "空态（活动不存在/无行/全失效；无 purchase_mode_desc）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"invalid_cart\":[],\"valid_cart\":[],\"purchase_mode\":null}}"),
									@ExampleObject(
											name = "fail-enterprise",
											summary = "enterprise_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"企业ID必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify/company_id/user_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/employeepurchase/cart")
	public ResponseEntity<ApiResult<Object>> getCartDataList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "enterprise_id", required = false) String enterpriseIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) String activityIdRaw) {
		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}
		long companyId = parseCompanyIdFromClaims(claims);
		long userId = parseUserIdFromClaims(claims);
		long enterpriseId = requirePositiveLongResource(enterpriseIdRaw, "企业ID必填");
		long activityId = requirePositiveLongResource(activityIdRaw, "活动ID必填");
		Map<String, Object> result =
				employeePurchaseCartDataListService.getCartDataList(companyId, userId, enterpriseId, activityId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "获取内购购物车计数",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）+ 方法内 verify 失败/company_id/user_id 缺陷 → 真实 401 401001；claims.disabled → 真实 401 401002。"
					+ "enterprise_id/activity_id 必填正 Long（缺失/空白/非数字/≤0 → 嵌入 422 企业ID必填/活动ID必填）。"
					+ "只读单 SQL：COUNT(*) → cart_count、COALESCE(SUM(num),0) → item_count（四元组等值；**不筛 is_checked/商品上架态/活动状态**；活动不存在 → 两键 0）。只读无副作用。",
			operationId = "h5app.wxapp.employeepurchase.cartcount",
			parameters = {
				@Parameter(name = "enterprise_id", in = ParameterIn.QUERY, required = true,
						description = "企业 id（必填正 Long；缺失/非数字/≤0 → 嵌入 422 企业ID必填）", example = "2", schema = @Schema(type = "string")),
				@Parameter(name = "activity_id", in = ParameterIn.QUERY, required = true,
						description = "活动 id（必填正 Long；活动不存在 → 计数 0）", example = "5", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={cart_count,item_count}（无行均 0）。业务失败：HTTP 200 嵌入 422 {data:{message,status_code}}（企业ID必填/活动ID必填，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeCartCountSuccessEnvelopeDoc.class,
													EmployeeActivityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"cart_count\":2,\"item_count\":5}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无行/活动不存在",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"cart_count\":0,\"item_count\":0}}"),
									@ExampleObject(
											name = "fail-enterprise",
											summary = "enterprise_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"企业ID必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify/company_id/user_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/employeepurchase/cartcount")
	public ResponseEntity<ApiResult<Object>> getCartItemCount(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "enterprise_id", required = false) String enterpriseIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) String activityIdRaw) {
		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}
		long companyId = parseCompanyIdFromClaims(claims);
		long userId = parseUserIdFromClaims(claims);
		long enterpriseId = requirePositiveLongResource(enterpriseIdRaw, "企业ID必填");
		long activityId = requirePositiveLongResource(activityIdRaw, "活动ID必填");
		Map<String, Object> data =
				employeePurchaseCartCountService.countCart(companyId, userId, enterpriseId, activityId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除内购购物车商品",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）+ 方法内 verify 失败/company_id/user_id 缺陷 → 真实 401 401001；claims.disabled → 真实 401 401002。"
					+ "仅 query 入参（DELETE 无 body 解析）。enterprise_id/activity_id 必填正 Long（缺失/空白/非数字/≤0 → 嵌入 422 企业ID必填/活动ID必填）；"
					+ "cart_id/item_id 可选（正 Long 才生效为等值过滤，非法/≤0/空 → 忽略该条件）。"
					+ "**副作用：DELETE employee_purchase_cart**（company_id+user_id+enterprise_id+activity_id 等值 + 可选 cart_id/item_id；两可选均缺省时清空该用户该活动全部购物车行）。"
					+ "成功恒 data={status:true}（无匹配行亦 true，幂等）；不校验活动/企业存在性。",
			operationId = "h5app.wxapp.employeepurchase.cart.delete",
			parameters = {
				@Parameter(name = "enterprise_id", in = ParameterIn.QUERY, required = true,
						description = "企业 id（必填正 Long；缺失/非数字/≤0 → 嵌入 422 企业ID必填）", example = "2", schema = @Schema(type = "string")),
				@Parameter(name = "activity_id", in = ParameterIn.QUERY, required = true,
						description = "活动 id（必填正 Long；缺失/非数字/≤0 → 嵌入 422 活动ID必填）", example = "5", schema = @Schema(type = "string")),
				@Parameter(name = "cart_id", in = ParameterIn.QUERY,
						description = "购物车行 id（可选；正 Long 才作等值过滤，非法/≤0/空 → 忽略）", example = "1001", schema = @Schema(type = "string")),
				@Parameter(name = "item_id", in = ParameterIn.QUERY,
						description = "商品 SKU id（可选；正 Long 才作等值过滤，非法/≤0/空 → 忽略）", example = "101", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={status:true}（幂等）。业务失败：HTTP 200 嵌入 422 {data:{message,status_code}}（企业ID必填/活动ID必填，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeCartDeleteSuccessEnvelopeDoc.class,
													EmployeeActivityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-enterprise",
											summary = "enterprise_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"企业ID必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify/company_id/user_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DeleteMapping("/wxapp/employeepurchase/cart")
	public ResponseEntity<ApiResult<Object>> delCartData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "enterprise_id", required = false) String enterpriseIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) String activityIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "cart_id", required = false) String cartIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "item_id", required = false) String itemIdRaw) {
		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long companyId = parseCompanyIdFromClaims(claims);
		long userId = parseUserIdFromClaims(claims);
		long enterpriseId = requirePositiveLongResource(enterpriseIdRaw, "企业ID必填");
		long activityId = requirePositiveLongResource(activityIdRaw, "活动ID必填");
		Optional<Long> cartIdOpt = parseValidPositiveLong(cartIdRaw);
		Optional<Long> itemIdOpt = parseValidPositiveLong(itemIdRaw);

		employeePurchaseCartDeleteService.deleteByFilter(
				companyId, userId, enterpriseId, activityId, cartIdOpt, itemIdOpt);

		LinkedHashMap<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
