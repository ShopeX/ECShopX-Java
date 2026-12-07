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
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontCartAddBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontCartAddParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontCartAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontCartCheckStatusBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontCartCheckStatusBodyDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontCartCheckStatusParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontCartCheckStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontCartCountBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontCartCountParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontCartCountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontCartListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontCartListParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontCartListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontQywxAuth401EnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontSalesPromotionBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontSalesPromotionParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontSalesPromotionSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontScancodeAddcartBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontScancodeAddcartBodyDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontScancodeAddcartParamFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.front.v1.doc.SalespersonFrontScancodeAddcartSuccessEnvelopeDoc;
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

	@Operation(
			summary = "导购员购物车新增",
			description =
					"鉴权面**非分组默认**：**类级 @QywxSalespersonAuth + 请求头 x-wxapp-session**，"
							+ "**不是 Authorization Bearer FrontToken**，故 security=[]。"
							+ "可选请求头 **salesperson-type** 限定允许的导购类型（缺省允许 admin / verification_clerk）。"
							+ "鉴权失败由拦截器直写 **真实 HTTP 401** Dingo 401001。"
							+ "**入参只走 query/form**（parameterMapToMapLikeResolver，**不解析 JSON body**，无 @FlexibleBody）。"
							+ "**只读 item_id / num / is_checked / is_accumulate 四个键**；"
							+ "salesperson_id / distributor_id / company_id **一律取自鉴权结果，入参伪造无效**。"
							+ "**num 缺省 0**（非数字也按 0）：**已有该行 → 删除并返回 data={}**；"
							+ "**尚无该行 → 嵌入 422「加入购物车的数据有误」**。"
							+ "**is_checked 缺省 true**（\"false\" 字符串/布尔 false/数字 0 → false，其余非空 → true）；"
							+ "**is_accumulate 缺省 true**（\"false\"/\"0\" → false）→ 更新时累加已有 num，false 则覆盖。"
							+ "校验失败：嵌入 400「导购身份无效」/「企业信息有误」；"
							+ "嵌入 422「您的账号有误」/「购物车商品有误」/「无效商品」/「库存不足」/「未查询到更新数据」。"
							+ "**库存判定**：distributor_id≠0 且门店商品行 is_total_store 非 true → 用门店库存，否则用平台库存。"
							+ "**外层不是标准 ApiResult**：返回 {data:…}，**无 code/msg**；新增/更新为 9 键购物车行，删除为 {}。"
							+ "**副作用（GET 但有写）**：INSERT / UPDATE / DELETE companys_saleperson_cart；"
							+ "special_type 由服务端按商品行判定，package_items 本端点恒空串。",
			operationId = "h5app.wxapp.salesperson.cartdataadd",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "x-wxapp-session", required = true,
						description = "企微导购会话 key（**真实鉴权凭据**；缺失或无效 → 真实 HTTP 401 Dingo 401001）",
						example = "3f2a9c1e8b7d4f60", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "salesperson-type", required = false,
						description = "限定允许的导购类型（有值时只允许该类型；缺省允许 admin / verification_clerk）",
						example = "admin", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "item_id", required = true,
						description = "商品 SKU ID（**必填语义**；缺失/null/空串 → 嵌入 422「购物车商品有误」；非数字按 0 → 「无效商品」）",
						example = "1001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "num", required = false,
						description = "数量（**缺省 0**，非数字也按 0）：**已有该行 → 删除并返回 {}**；尚无该行 → 422「加入购物车的数据有误」",
						example = "2", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "is_checked", required = false,
						description = "是否选中（**缺省 true**；布尔 false / 数字 0 / 字符串 \"false\" / 空白 → false，其余非空 → true）",
						example = "true", schema = @Schema(type = "string", defaultValue = "true")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "is_accumulate", required = false,
						description = "更新时是否累加（**缺省 true**；\"false\"（忽略大小写）或 \"0\" → false，此时覆盖已有数量）",
						example = "true", schema = @Schema(type = "string", defaultValue = "true"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:…}（无 code/msg）** —— 新增/更新为 9 键购物车行，"
								+ "**num≤0 且已存在时为删除，data={}**。"
								+ "失败同 200：{data:{message,status_code}} —— "
								+ "422（您的账号有误 / 购物车商品有误 / 无效商品 / 库存不足 / 加入购物车的数据有误 / 未查询到更新数据）、"
								+ "400（导购身份无效 / 企业信息有误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontCartAddSuccessEnvelopeDoc.class,
									SalespersonFrontCartAddBizFailEnvelopeDoc.class,
									SalespersonFrontCartAddParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-create",
											value =
													"{\"data\":{\"cart_id\":8001,\"salesperson_id\":301,\"item_id\":1001,"
															+ "\"package_items\":\"\",\"num\":2,\"company_id\":38,"
															+ "\"is_checked\":true,\"distributor_id\":12,\"special_type\":\"normal\"}}"),
									@ExampleObject(
											name = "success-delete",
											summary = "num≤0 且购物车已有该行：删除并返回空对象",
											value = "{\"data\":{}}"),
									@ExampleObject(
											name = "fail-item-required",
											summary = "未传 item_id（嵌入 422）",
											value = "{\"data\":{\"message\":\"购物车商品有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-store",
											summary = "库存不足（嵌入 422）",
											value = "{\"data\":{\"message\":\"库存不足\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-num-zero-new",
											summary = "num≤0 且购物车尚无该行（嵌入 422）",
											value = "{\"data\":{\"message\":\"加入购物车的数据有误\",\"status_code\":422}}")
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
	@GetMapping(value = "/wxapp/salesperson/cartdataadd", name = "导购员购物车新增")
	public ResponseEntity<Map<String, Object>> cartdataAdd(
			@Parameter(hidden = true) HttpServletRequest request) {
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

	@Operation(
			summary = "扫条形码加入购物车",
			description =
					"鉴权面**非分组默认**：**类级 @QywxSalespersonAuth + 请求头 x-wxapp-session**，"
							+ "**不是 Authorization Bearer FrontToken**，故 security=[]。"
							+ "可选请求头 **salesperson-type** 限定允许的导购类型（缺省允许 admin / verification_clerk）。"
							+ "鉴权失败由拦截器直写 **真实 HTTP 401** Dingo 401001。"
							+ "**双通道按 Content-Type 分叉**：含 application/json → query/form 后 putAll(body)；其他 CT → 只用 body。"
							+ "**只读 barcode 一个键**（缺失/null 按 \"0\"）；"
							+ "company_id / distributor_id / salesperson_id 取自鉴权结果；"
							+ "**num 固定 1、is_checked 固定 true、按累加入库**，入参不可指定。"
							+ "按 (company_id, distributor_id, barcode) 查商品，查无或 item 行缺失 → 嵌入 422「商品找不到.」；"
							+ "其余复用购物车新增服务的校验（无效商品 / 库存不足 / 未查询到更新数据 等）。"
							+ "鉴权属性非 Map → 嵌入 400「导购身份无效」。"
							+ "**外层不是标准 ApiResult**：返回 {data:…}，**无外层 code/msg**；"
							+ "**data 恒 2 键 status/msg**（业务文案在 data.msg）："
							+ "cart_id 非空且非 0 → true/「加入购物车成功」，否则 false/「加入购物车失败」。"
							+ "**副作用**：INSERT 或 UPDATE companys_saleperson_cart（累加 1 件）。",
			operationId = "h5app.wxapp.salesperson.scancodeaddcart",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "扫码加购入参（barcode 单键；JSON CT 下 body 覆盖同名 query，非 JSON CT 只认 body）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonFrontScancodeAddcartBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-barcode",
														value = "{\"barcode\":\"6901234567890\"}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "x-wxapp-session", required = true,
						description = "企微导购会话 key（**真实鉴权凭据**；缺失或无效 → 真实 HTTP 401 Dingo 401001）",
						example = "3f2a9c1e8b7d4f60", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "salesperson-type", required = false,
						description = "限定允许的导购类型（有值时只允许该类型；缺省允许 admin / verification_clerk）",
						example = "admin", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "barcode", required = false,
						description = "条码的等价 query 通道（**仅 JSON Content-Type 生效，body 同名键优先**）",
						example = "6901234567890", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:{status,msg}}（无外层 code/msg）**。"
								+ "失败同 200：{data:{message,status_code}} —— "
								+ "422（商品找不到. / 无效商品 / 库存不足 / 未查询到更新数据 等）、400（导购身份无效）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontScancodeAddcartSuccessEnvelopeDoc.class,
									SalespersonFrontScancodeAddcartBizFailEnvelopeDoc.class,
									SalespersonFrontScancodeAddcartParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"data\":{\"status\":true,\"msg\":\"加入购物车成功\"}}"),
									@ExampleObject(
											name = "success-failed",
											summary = "加购结果无有效 cart_id",
											value = "{\"data\":{\"status\":false,\"msg\":\"加入购物车失败\"}}"),
									@ExampleObject(
											name = "fail-item-not-found",
											summary = "条码查无商品（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品找不到.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-store",
											summary = "库存不足（嵌入 422）",
											value = "{\"data\":{\"message\":\"库存不足\",\"status_code\":422}}")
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
	@PostMapping(value = "/wxapp/salesperson/scancodeAddcart", name = "扫条形码加入购物车")
	public ResponseEntity<?> scanCodeSales(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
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

	@Operation(
			summary = "获取导购员购物车",
			description =
					"鉴权面**非分组默认**：**类级 @QywxSalespersonAuth + 请求头 x-wxapp-session**，"
							+ "**不是 Authorization Bearer FrontToken**，故 security=[]。"
							+ "可选请求头 **salesperson-type** 限定允许的导购类型（缺省允许 admin / verification_clerk）。"
							+ "鉴权失败由拦截器直写 **真实 HTTP 401** Dingo 401001。"
							+ "**入参只走 query/form**（不解析 JSON body）；**只读 user_id 一个键**"
							+ "（宽松 long，非数字 → 0；>0 时才叠加会员价与人群促销）。"
							+ "salesperson_id / distributor_id / company_id **取自鉴权结果**。"
							+ "嵌入 400「导购身份无效」/「企业信息有误」；嵌入 422「您的账号有误」。"
							+ "**本端点是非结算链路**：空车或商品全失效返回 {invalid_cart:[],valid_cart:[]}，"
							+ "**不抛「购物车为空」/「商品已失效」**（那是结算链路）。"
							+ "**外层不是标准 ApiResult**：返回 {data:…}，**无 code/msg**；"
							+ "正常形态 data 3 键：valid_cart（**按 shop_id 分组的店铺桶**，桶 24 键含 list 行）、"
							+ "invalid_cart（**未富化的原始行** 11 键）、is_check_store（恒 true；空车形态无此键）。"
							+ "**店铺桶合计只累计 is_checked 为真且 num>0 的行**；discount_fee/member_discount 恒 0，"
							+ "used_activity/activity_grouping/gift_activity/plus_buy_activity 恒 []。"
							+ "**副作用（GET 但有写）**：失效行批量回写 is_checked=false；num≤0 且仍有库存的行回写 num=1；"
							+ "num>库存时**仅在内存下调**参与计价，不回写。",
			operationId = "h5app.wxapp.salesperson.cartdatalist",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "x-wxapp-session", required = true,
						description = "企微导购会话 key（**真实鉴权凭据**；缺失或无效 → 真实 HTTP 401 Dingo 401001）",
						example = "3f2a9c1e8b7d4f60", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "salesperson-type", required = false,
						description = "限定允许的导购类型（有值时只允许该类型；缺省允许 admin / verification_clerk）",
						example = "admin", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "会员用户 ID（可选；宽松解析，非数字 → 0；**>0 时才计算会员价与人群促销**）",
						example = "102", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:…}（无 code/msg）** —— 正常 3 键（店铺桶数组 / 失效行数组 / is_check_store），"
								+ "空车 2 键。失败同 200：{data:{message,status_code}} —— "
								+ "422（您的账号有误）、400（导购身份无效 / 企业信息有误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontCartListSuccessEnvelopeDoc.class,
									SalespersonFrontCartListBizFailEnvelopeDoc.class,
									SalespersonFrontCartListParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"data\":{\"valid_cart\":[{\"shop_id\":12,\"shop_type\":\"distributor\","
															+ "\"shop_name\":\"示例店铺\",\"address\":\"示例路 1 号\",\"mobile\":\"\","
															+ "\"lat\":\"\",\"lng\":\"\",\"hour\":\"09:00-18:00\",\"is_ziti\":true,"
															+ "\"is_delivery\":true,\"item_fee\":19800,\"cart_total_price\":19800,"
															+ "\"cart_total_num\":2,\"cart_total_count\":1,\"discount_fee\":0,"
															+ "\"member_discount\":0,\"total_fee\":19800,\"used_activity\":[],"
															+ "\"used_activity_ids\":[],\"activity_grouping\":[],"
															+ "\"vipgrade_guide_title\":\"\",\"gift_activity\":[],"
															+ "\"plus_buy_activity\":[],\"list\":[{\"cart_id\":8001,"
															+ "\"salesperson_id\":301,\"item_id\":1001,\"package_items\":\"\","
															+ "\"num\":2,\"company_id\":38,\"is_checked\":true,\"distributor_id\":12,"
															+ "\"special_type\":\"normal\",\"shop_id\":12,\"shop_type\":\"distributor\","
															+ "\"sale_price\":9900,\"is_last_price\":false,\"price\":9900,"
															+ "\"discount_fee\":0,\"total_fee\":19800,\"store\":100,"
															+ "\"market_price\":19900,\"brief\":\"\",\"item_type\":\"normal\","
															+ "\"approve_status\":\"onsale\",\"item_name\":\"示例商品\","
															+ "\"pics\":\"https://cdn.example.com/1.jpg\",\"item_spec_desc\":\"\","
															+ "\"parent_id\":0,\"goods_id\":2001,\"user_id\":0,"
															+ "\"item_category\":\"1\",\"type\":0,\"crossborder_tax_rate\":\"0\","
															+ "\"taxstrategy_id\":0,\"taxation_num\":0,\"origincountry_id\":\"\","
															+ "\"is_medicine\":0,\"start_num\":0,\"origincountry_name\":\"\","
															+ "\"origincountry_img_url\":\"\"}]}],\"invalid_cart\":[],"
															+ "\"is_check_store\":true}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "空车或商品全失效：只有 2 键，无 is_check_store",
											value = "{\"data\":{\"invalid_cart\":[],\"valid_cart\":[]}}"),
									@ExampleObject(
											name = "fail-account",
											summary = "会话/库表导购 ID 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"您的账号有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company_id 无效（嵌入 400）",
											value = "{\"data\":{\"message\":\"企业信息有误\",\"status_code\":400}}")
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
	@GetMapping(value = "/wxapp/salesperson/cartdatalist", name = "获取导购员购物车")
	public ResponseEntity<Map<String, Object>> getCartdataList(
			@Parameter(hidden = true) HttpServletRequest request) {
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

	@Operation(
			summary = "修改购物车选中状态",
			description =
					"鉴权面**非分组默认**：**类级 @QywxSalespersonAuth + 请求头 x-wxapp-session**，"
							+ "**不是 Authorization Bearer FrontToken**，故 security=[]。"
							+ "可选请求头 **salesperson-type** 限定允许的导购类型（缺省允许 admin / verification_clerk）。"
							+ "鉴权失败由拦截器直写 **真实 HTTP 401** Dingo 401001。"
							+ "**双通道按 Content-Type 分叉**：含 application/json → query/form 后 putAll(body)（body 覆盖 query）；"
							+ "其他 CT → **只用 body**。**只读 cart_id 与 is_checked 两键**。"
							+ "**cart_id 必填**：支持正整数、数字串或**数组批量**；"
							+ "缺失/null/空串/\"0\"/非数字/≤0、空数组或数组含非正元素 → 嵌入 422「购物车参数错误」"
							+ "（**数字类型仅排除 0，允许负数**，与字符串分支不同）。"
							+ "**is_checked 缺省 false**：布尔原值；数字 0 → false，其余 → true；"
							+ "字符串空白或 \"false\" → false，**其余非空字符串（含 \"0\"）→ true**。"
							+ "auth.salesperson_id 或 company_id ≤0 → 嵌入 422「您的账号有误」；属性非 Map → 嵌入 400「导购身份无效」。"
							+ "**外层不是标准 ApiResult**：返回 {data:{status:true}}，**无 code/msg**；"
							+ "**status 恒 true，未命中任何行也返回 true**。"
							+ "**副作用**：UPDATE companys_saleperson_cart.is_checked，"
							+ "条件为 **company_id + cart_id（单个 =，多个 IN）**，**不校验 salesperson_id 归属**。",
			operationId = "h5app.wxapp.salesperson.cartupdate.checkstatus",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "选中状态入参（cart_id / is_checked；JSON CT 下 body 覆盖同名 query，非 JSON CT 只认 body）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonFrontCartCheckStatusBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-single",
														summary = "单行选中",
														value = "{\"cart_id\":8001,\"is_checked\":true}"),
												@ExampleObject(
														name = "body-batch-uncheck",
														summary = "批量取消选中",
														value = "{\"cart_id\":[8001,8002],\"is_checked\":false}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "x-wxapp-session", required = true,
						description = "企微导购会话 key（**真实鉴权凭据**；缺失或无效 → 真实 HTTP 401 Dingo 401001）",
						example = "3f2a9c1e8b7d4f60", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "salesperson-type", required = false,
						description = "限定允许的导购类型（有值时只允许该类型；缺省允许 admin / verification_clerk）",
						example = "admin", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "cart_id", required = false,
						description = "购物车行 ID 的等价 query 通道（**仅 JSON Content-Type 生效，body 同名键优先**；可重复传参形成批量）",
						example = "8001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "is_checked", required = false,
						description = "选中状态的等价 query 通道（仅 JSON CT 生效；缺省 false）",
						example = "true", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{data:{status:true}}（无 code/msg）**。"
								+ "失败同 200：{data:{message,status_code}} —— "
								+ "422（您的账号有误 / 购物车参数错误）、400（导购身份无效）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontCartCheckStatusSuccessEnvelopeDoc.class,
									SalespersonFrontCartCheckStatusBizFailEnvelopeDoc.class,
									SalespersonFrontCartCheckStatusParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-cart-id",
											summary = "cart_id 缺失或非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"购物车参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-account",
											summary = "导购或公司 ID 无效（嵌入 422）",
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
	@PutMapping(value = "/wxapp/salesperson/cartupdate/checkstatus", name = "修改购物车选中状态")
	public ResponseEntity<Map<String, Object>> updateCartCheckStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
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

	@Operation(
			summary = "获取导购员促销单",
			description =
					"鉴权面**非分组默认**：**类级 @QywxSalespersonAuth + 请求头 x-wxapp-session**，"
							+ "**不是 Authorization Bearer FrontToken**，故 security=[]。"
							+ "可选请求头 **salesperson-type** 限定允许的导购类型（缺省允许 admin / verification_clerk）。"
							+ "鉴权失败由拦截器直写 **真实 HTTP 401** Dingo 401001。"
							+ "**无业务入参**（读取 query 但只用鉴权结果里的 salesperson_id/distributor_id/company_id）。"
							+ "**走结算链路（isSubmit=true），与 GET /cartdatalist 共用店铺桶结构但更严格**："
							+ "**只取 is_checked=true 的行**；空车 → 422「购物车为空」；SKU 全失效 → 422「商品已失效」；"
							+ "无有效 item_id → 422「购物车商品已失效或不存在」；库存二次校验 store<num → 422「{商品名}库存不足」。"
							+ "**首个店铺桶**若有商品，按 item_id 集合 MD5 作 unique_key **幂等 upsert 促销单**，"
							+ "并把 **sales_promotion_id** 写入该桶。"
							+ "嵌入 400：导购身份无效 / 企业信息有误 / 商品 item_id 不能为空 / 商品 item_id 格式错误 / 促销单参数格式错误；"
							+ "嵌入 422：您的账号有误 / 上述结算校验 / 未查询到更新数据 / 促销单数据解析失败。"
							+ "**本端点是标准 ApiResult**（{code,msg,data}），data 3 键 valid_cart/invalid_cart/is_check_store。"
							+ "**副作用（GET 但有写）**：INSERT/UPDATE sales_promotions；失效行回写 is_checked=false；"
							+ "num≤0 且有库存的行回写 num=1。",
			operationId = "h5app.wxapp.salesperson.salespromotion",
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
						"HTTP 200。成功：标准 ApiResult data 3 键（valid_cart 店铺桶 / invalid_cart / is_check_store），"
								+ "**首个店铺桶带 sales_promotion_id**。"
								+ "失败同 200：{data:{message,status_code}} —— 422（结算校验与促销单写入）、400（身份/参数）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SalespersonFrontSalesPromotionSuccessEnvelopeDoc.class,
									SalespersonFrontSalesPromotionBizFailEnvelopeDoc.class,
									SalespersonFrontSalesPromotionParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"valid_cart\":[{"
															+ "\"shop_id\":12,\"shop_type\":\"distributor\",\"shop_name\":\"示例店铺\","
															+ "\"address\":\"\",\"mobile\":\"\",\"lat\":\"\",\"lng\":\"\","
															+ "\"hour\":\"09:00-18:00\",\"is_ziti\":true,\"is_delivery\":true,"
															+ "\"item_fee\":19800,\"cart_total_price\":19800,\"cart_total_num\":2,"
															+ "\"cart_total_count\":1,\"discount_fee\":0,\"member_discount\":0,"
															+ "\"total_fee\":19800,\"used_activity\":[],\"used_activity_ids\":[],"
															+ "\"activity_grouping\":[],\"vipgrade_guide_title\":\"\","
															+ "\"gift_activity\":[],\"plus_buy_activity\":[],\"list\":[{"
															+ "\"cart_id\":8001,\"item_id\":1001,\"num\":2,\"price\":9900,"
															+ "\"total_fee\":19800,\"store\":100,\"is_checked\":true,"
															+ "\"item_name\":\"示例商品\"}],\"sales_promotion_id\":5001}],"
															+ "\"invalid_cart\":[],\"is_check_store\":true}}"),
									@ExampleObject(
											name = "fail-empty-cart",
											summary = "无已勾选购物车行（嵌入 422）",
											value = "{\"data\":{\"message\":\"购物车为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-store",
											summary = "结算库存二次校验（嵌入 422，前缀为商品名）",
											value = "{\"data\":{\"message\":\"示例商品库存不足\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company_id 无效（嵌入 400）",
											value = "{\"data\":{\"message\":\"企业信息有误\",\"status_code\":400}}")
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
	@GetMapping(value = "/wxapp/salesperson/salesPromotion", name = "获取导购员促销单")
	public ResponseEntity<Map<String, Object>> createSalesPromotion(
			@Parameter(hidden = true) HttpServletRequest request) {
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
