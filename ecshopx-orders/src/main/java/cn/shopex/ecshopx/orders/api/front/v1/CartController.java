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

package cn.shopex.ecshopx.orders.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.WxappMemberAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartAddBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartAddBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartAddParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartBatchNumBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartBatchNumBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartBatchNumParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartBatchNumSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartCheckPlusItemBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartCheckPlusItemSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartCheckStatusBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartCheckStatusBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartCheckStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartCountBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartCountParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartCountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartDelBatBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartDelBatSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartDelBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartDelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartNumBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartNumBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartNumParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartNumSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartPromotionBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartPromotionBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontCartPromotionSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontDistributorCartListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontDistributorCartListQueryDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontDistributorCartListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.port.WxappCartAddPort;
import cn.shopex.ecshopx.orders.port.WxappCartListPort;
import cn.shopex.ecshopx.orders.port.WxappCheckPlusItemPort;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappBatchUpdateCartNumService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappCartParamMergeSupport;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappDeleteCartDataService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappUpdateCartCheckStatusService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappUpdateCartItemPromotionService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappUpdateCartNumService;
import jakarta.servlet.http.HttpServletRequest;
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
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-购物车", description = "H5/小程序购物车（加购、列表、数量、勾选、删除、促销）")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("ordersFrontV1Cart")
@RequestMapping("/api/v1/h5app/wxapp")
public class CartController {

	private static final Logger log = LoggerFactory.getLogger(CartController.class);

	private final WxappCartAddPort wxappCartAddPort;
	private final WxappCartListPort wxappCartListPort;
	private final WxappCheckPlusItemPort wxappCheckPlusItemPort;
	private final WxappBatchUpdateCartNumService wxappBatchUpdateCartNumService;
	private final WxappDeleteCartDataService wxappDeleteCartDataService;
	private final WxappUpdateCartCheckStatusService wxappUpdateCartCheckStatusService;
	private final WxappUpdateCartItemPromotionService wxappUpdateCartItemPromotionService;
	private final WxappUpdateCartNumService wxappUpdateCartNumService;

	public CartController(
			WxappCartAddPort wxappCartAddPort,
			WxappCartListPort wxappCartListPort,
			WxappCheckPlusItemPort wxappCheckPlusItemPort,
			WxappBatchUpdateCartNumService wxappBatchUpdateCartNumService,
			WxappDeleteCartDataService wxappDeleteCartDataService,
			WxappUpdateCartCheckStatusService wxappUpdateCartCheckStatusService,
			WxappUpdateCartItemPromotionService wxappUpdateCartItemPromotionService,
			WxappUpdateCartNumService wxappUpdateCartNumService) {
		this.wxappCartAddPort = wxappCartAddPort;
		this.wxappCartListPort = wxappCartListPort;
		this.wxappCheckPlusItemPort = wxappCheckPlusItemPort;
		this.wxappBatchUpdateCartNumService = wxappBatchUpdateCartNumService;
		this.wxappDeleteCartDataService = wxappDeleteCartDataService;
		this.wxappUpdateCartCheckStatusService = wxappUpdateCartCheckStatusService;
		this.wxappUpdateCartItemPromotionService = wxappUpdateCartItemPromotionService;
		this.wxappUpdateCartNumService = wxappUpdateCartNumService;
	}

	@Operation(
			summary = "加购",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案（「未登录」不透出）。company_id/user_id/wxapp_appid 由 claims 强制覆写（body 传值无效）。"
							+ "**双通道**：query 与 body 合并（FlexibleHttpServletParameterMap + @FlexibleBody），同名键 **body 覆盖 query**；"
							+ "consumes JSON / multipart/form-data / x-www-form-urlencoded 三通道等价（无文件 part）。"
							+ "shop_type 必填（distributor/drug/pointsmall）；单品 item_id+num 或批量 items[]；cart_type=fastbuy 走 Redis 立即购买（600s 不落库）。"
							+ "校验链：店铺有效性/会员优选资格/上架状态/库存（活动库存优先，standard 规则合并可售）/起订量/药品单次上限/限购/限时特惠累计限购/组合商品窗口与子品。"
							+ "**副作用**：INSERT/UPDATE cart 行（isAccumulate=true 数量累加）；num≤0 且已有行 → DELETE 返回 {status:true}；"
							+ "fastbuy 写 Redis；成功后回读购物车列表（**data=列表聚合含 total_count**）并删除列表内 marketing_id 对应 Redis 加价购勾选键。"
							+ "user_id≤0 → data=true 跳过落库。批量 items → 逐行结果数组。失败：嵌入 422（业务）/ 嵌入 400（参数），HTTP 均 200。",
			operationId = "h5app.wxapp.cart.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "加购入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontCartAddBodyDoc.class),
										examples = {
											@ExampleObject(
													name = "single",
													summary = "单品加购",
													value = "{\"shop_type\":\"distributor\",\"shop_id\":9,\"item_id\":1001,\"num\":2}"),
											@ExampleObject(
													name = "batch",
													summary = "批量加购",
													value = "{\"shop_type\":\"distributor\",\"shop_id\":9,\"items\":[{\"item_id\":1001,\"num\":2},{\"item_id\":1002,\"num\":1}]}"),
											@ExampleObject(
													name = "package",
													summary = "组合商品",
													value = "{\"shop_type\":\"distributor\",\"shop_id\":9,\"item_id\":1001,\"num\":1,\"activity_type\":\"package\",\"activity_id\":5,\"items_id\":[1002,1003]}"),
											@ExampleObject(
													name = "fastbuy",
													summary = "立即购买",
													value = "{\"shop_type\":\"distributor\",\"shop_id\":9,\"item_id\":1001,\"num\":1,\"cart_type\":\"fastbuy\"}")
										}),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontCartAddBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontCartAddBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功五形态：登录持久化 → 列表聚合（含 total_count，行/块结构同 GET /cart）；fastbuy → Redis 快照；"
								+ "num≤0 删行 → {status:true}；匿名 → true；批量 → 结果数组。业务失败同 200：嵌入 422；参数失败同 200：嵌入 400。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontCartAddSuccessEnvelopeDoc.class,
									OrdersFrontCartAddBizFailEnvelopeDoc.class,
									OrdersFrontCartAddParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-list",
											summary = "登录持久化（列表聚合节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"valid_cart\":[{\"shop_id\":9,\"list\":[{"
															+ "\"cart_id\":9001,\"company_id\":38,\"user_id\":101,\"item_id\":1001,\"item_name\":\"示例商品\","
															+ "\"pics\":\"https://cdn.example.com/a.jpg\",\"price\":10000,\"num\":2,\"is_checked\":true,"
															+ "\"approve_status\":\"onsale\",\"store\":100,\"total_fee\":\"20000\"}],"
															+ "\"shop_name\":\"示例门店\",\"is_ziti\":true,\"is_delivery\":true,"
															+ "\"item_fee\":20000,\"discount_fee\":0,\"total_fee\":\"20000\",\"cart_total_price\":20000,"
															+ "\"cart_total_num\":2,\"cart_total_count\":1,\"used_activity\":[],\"used_activity_ids\":[],"
															+ "\"activity_grouping\":[],\"gift_activity\":[],\"plus_buy_activity\":[]}],"
															+ "\"invalid_cart\":[],\"is_check_store\":false,\"total_count\":1}}"),
									@ExampleObject(
											name = "success-fastbuy",
											summary = "立即购买（Redis 快照节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"cart_id\":0,\"company_id\":38,\"user_id\":101,"
															+ "\"item_id\":1001,\"shop_id\":9,\"shop_type\":\"distributor\",\"item_name\":\"示例商品\","
															+ "\"pics\":\"https://cdn.example.com/a.jpg\",\"price\":10000,\"num\":1,"
															+ "\"activity_type\":\"normal\",\"is_checked\":true,\"promotion_activity\":[]}}"),
									@ExampleObject(
											name = "success-delete",
											summary = "num≤0 删行",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-anonymous",
											summary = "user_id≤0 跳过落库",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":true}"),
									@ExampleObject(
											name = "fail-stock",
											summary = "库存不足（嵌入 422）",
											value = "{\"data\":{\"message\":\"库存不足\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "参数非法（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数非法\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(
			value = "/cart",
			name = "加购",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> addCart(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Map<String, Object> params = WxappCartParamMergeSupport.applyAuthAndCartDefaults(merged, auth);
		Object shopTypeRaw = params.get("shop_type");
		if (shopTypeRaw == null || !StringUtils.hasText(shopTypeRaw.toString().trim())) {
			params.remove("shop_type");
		} else {
			params.put("shop_type", shopTypeRaw.toString().trim());
		}
		Object data = wxappCartAddPort.addCart(params);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "购物车列表",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案（「未登录」不透出，unauthorized=true）。"
							+ "user_id falsy（null/≤0/空白/非数字）→ data=[]。company_id/user_id 取自 JWT claims，**无 body**。"
							+ "query：shop_id（缺省回退 distributor_id；null/false/0/空白/\"undefined\"/非数字 → 0=不限店铺）、shop_type（缺省 distributor；仅 distributor/drug/pointsmall，否则嵌入 422「购物车商品类型不能混合」）。"
							+ "行组装：cart 表 25 键 + SKU 窄键覆盖 + 店铺库存/价格 overlay + 会员价/限时特惠/满减/满赠/加价购富化 + PHP 对齐缺省键（详见 OrdersFrontCartLine）。"
							+ "valid_cart 按店铺分块（distributor 块 +19 键含营销合计与赠品；pointsmall 块 +15 键且 is_check_store=true；drug 仅 2 键 + 顶层 3 金额元字符串键）。"
							+ "**GET 写副作用**：失效行（下架/库存 0）回写 cart.is_checked=false；组合商品库存不足仅内存下调数量不回写。"
							+ "无第三方调用；读 Redis（活动参与数/加价购勾选）。total_count 已在 Port 层移除。",
			operationId = "h5app.wxapp.cart.get",
			parameters = {
				@Parameter(name = "shop_id", in = ParameterIn.QUERY, required = false,
						description = "店铺 ID（缺省回退 distributor_id；0/空白/\"undefined\"/非数字 → 0=全部店铺）",
						example = "9", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, required = false,
						description = "店铺 ID 回退键（仅 shop_id 为 null/false/0/空白时读取）",
						example = "9", schema = @Schema(type = "string")),
				@Parameter(name = "shop_type", in = ParameterIn.QUERY, required = false,
						description = "店铺类型（缺省 distributor；仅 distributor/drug/pointsmall，其他 → 嵌入 422）",
						example = "distributor",
						schema = @Schema(type = "string", defaultValue = "distributor",
								allowableValues = {"distributor", "drug", "pointsmall"}))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=购物车聚合（distributor 默认；行/块键集见嵌套 schema）或 []（user_id falsy）。"
								+ "业务失败也走 HTTP 200：data={message,status_code:422}（类型不能混合/超出限购数量）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontCartListSuccessEnvelopeDoc.class,
									OrdersFrontCartListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-distributor",
											summary = "distributor 命中（行/块节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"valid_cart\":[{\"shop_id\":9,\"list\":[{"
															+ "\"cart_id\":9001,\"company_id\":38,\"user_id\":101,\"promoter_user_id\":0,"
															+ "\"source_type\":\"normal\",\"user_ident\":null,\"shop_type\":\"distributor\",\"shop_id\":9,"
															+ "\"activity_type\":null,\"activity_id\":0,\"marketing_type\":null,\"marketing_id\":0,"
															+ "\"item_type\":\"normal\",\"item_id\":1001,\"items_id\":[],\"item_name\":\"示例商品\","
															+ "\"pics\":\"https://cdn.example.com/a.jpg\",\"price\":10000,\"num\":2,\"point\":0,"
															+ "\"wxa_appid\":null,\"is_checked\":true,\"is_plus_buy\":false,"
															+ "\"created\":1764892800,\"updated\":1764892800,"
															+ "\"approve_status\":\"onsale\",\"brief\":null,\"store\":100,\"market_price\":\"12000\","
															+ "\"goods_id\":\"501\",\"item_category\":\"1\",\"type\":\"0\",\"crossborder_tax_rate\":\"0\","
															+ "\"taxstrategy_id\":0,\"taxation_num\":0,\"origincountry_id\":0,\"is_medicine\":0,"
															+ "\"start_num\":1,\"item_spec_desc\":\"\",\"logistics_store\":0,\"supplier_id\":0,\"supplier_item_id\":0,"
															+ "\"is_total_store\":true,\"origincountry_name\":\"\",\"origincountry_img_url\":\"\","
															+ "\"isAccumulate\":false,\"is_last_price\":false,\"parent_id\":0,"
															+ "\"member_price\":9000,\"member_discount\":2000,\"discount_fee\":2000,"
															+ "\"discount_desc\":\"\",\"grade_name\":\"VIP1\","
															+ "\"activity_info\":[{\"id\":0,\"type\":\"member_price\",\"info\":\"会员价\",\"rule\":\"会员价直减20.00\",\"discount_fee\":2000}],"
															+ "\"total_fee\":\"18000\"}],"
															+ "\"shop_name\":\"示例门店\",\"address\":\"示例路1号\",\"mobile\":\"13800000000\","
															+ "\"lat\":\"31.23\",\"lng\":\"121.47\",\"hour\":\"09:00-21:00\",\"is_ziti\":true,\"is_delivery\":true,"
															+ "\"item_fee\":20000,\"discount_fee\":2000,\"total_fee\":\"18000\",\"cart_total_price\":20000,"
															+ "\"cart_total_num\":2,\"cart_total_count\":1,\"used_activity\":[],\"used_activity_ids\":[],"
															+ "\"activity_grouping\":[],\"gift_activity\":[],\"plus_buy_activity\":[]}],"
															+ "\"invalid_cart\":[],\"is_check_store\":false}}"),
									@ExampleObject(
											name = "success-anonymous",
											summary = "user_id falsy（匿名兼容 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "shop_type 不支持（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"购物车商品类型不能混合\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/cart", name = "购物车列表")
	public ResponseEntity<ApiResult<Object>> getCartList(@Parameter(hidden = true) HttpServletRequest request) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		if (isUserIdFalsyForGetCartList(auth.get("user_id"))) {
			return ResponseEntity.ok(ApiResult.ok(List.of()));
		}
		Map<String, Object> query = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		long companyId = longVal(auth.get("company_id"));
		long shopId = resolveShopIdFilterForGetCart(query);
		Object st = query.get("shop_type");
		String shopType =
				(st == null || !StringUtils.hasText(st.toString().trim())) ? "distributor" : st.toString().trim();
		Map<String, Object> data =
				wxappCartListPort.getCartList(companyId, longVal(auth.get("user_id")), shopId, shopType);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "分销商购物车",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth（security=[] 覆盖分组默认）。可选 Authorization Bearer JWT（HS256 验签通过 → 登录 claims）；"
							+ "匿名公司解析链：appid query/authorizer-appid header（wx 前缀查授权方，非法 → 真实 401 Dingo 401001）→ 固定租户配置 → query company_id → Origin 域名；"
							+ "全缺 → 真实 401 Dingo 401001（固定文案，「未授权/无权访问该API,非法访问！」不透出）；禁用 JWT → 真实 401 code 401002。"
							+ "**GET 双通道**：query 与 body 合并（同名键 body 覆盖 query；OAS 3.0 不输出 GET requestBody，body 键按等价 query 表达）。"
							+ "cart_type 缺省 cart（offline=离线 items 直算不查 DB、匿名可用；fastbuy=Redis 行）；shop_type 缺省 distributor；"
							+ "isNostores 缺省 2（=1 且未指定店铺时仅平台 shop_id=0 行）；isShopScreen=1 或 shop_id>0 → 精确店铺过滤。"
							+ "user_id falsy 且非 offline → data=[]。多店循环回读并合并首块 → crossborder_show（配置缺省 0）→ "
							+ "PostProcessor 补 PHP 缺省键并重算合计（total_fee 字符串；跨境税/加价购/满减回调）。"
							+ "**GET 写副作用**：失效行回写 cart.is_checked=false。空购物车 → data 仅 {valid_cart:[],invalid_cart:[]}。",
			operationId = "h5app.wxapp.cart.list",
			parameters = {
				@Parameter(name = "shop_id", in = ParameterIn.QUERY, required = false,
						description = "店铺 ID（缺省回退 distributor_id；0/空白/\"undefined\"/非数字 → 0；>0 精确过滤）",
						example = "9", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, required = false,
						description = "店铺 ID 回退键（仅 shop_id 未设时读取）", example = "9",
						schema = @Schema(type = "string")),
				@Parameter(name = "shop_type", in = ParameterIn.QUERY, required = false,
						description = "店铺类型（缺省 distributor；仅 distributor/drug/pointsmall，其他有行 → 嵌入 422）",
						example = "distributor",
						schema = @Schema(type = "string", defaultValue = "distributor",
								allowableValues = {"distributor", "drug", "pointsmall"})),
				@Parameter(name = "cart_type", in = ParameterIn.QUERY, required = false,
						description = "购物车类型（缺省 cart；offline=离线 items 直算（匿名可用）；fastbuy=Redis 立即购买行）",
						example = "cart", schema = @Schema(type = "string", defaultValue = "cart")),
				@Parameter(name = "iscrossborder", in = ParameterIn.QUERY, required = false,
						description = "跨境标记（缺省 0；非数字 → 0；=1 行加 iscrossborder=1）",
						example = "0", schema = @Schema(type = "integer", defaultValue = "0")),
				@Parameter(name = "isShopScreen", in = ParameterIn.QUERY, required = false,
						description = "大屏标记（缺省 0；非数字 → 0；=1 强制按 shop_id 精确过滤）",
						example = "0", schema = @Schema(type = "integer", defaultValue = "0")),
				@Parameter(name = "isNostores", in = ParameterIn.QUERY, required = false,
						description = "无店铺过滤（缺省 2=全部；非数字 → 0；=1 且未指定店铺/大屏时仅 shop_id=0 平台行）",
						example = "2", schema = @Schema(type = "integer", defaultValue = "2")),
				@Parameter(name = "user_device", in = ParameterIn.QUERY, required = false,
						description = "设备标记（pc 时跳过限时特惠/加价购挂载与 package 子品价）",
						example = "h5", schema = @Schema(type = "string")),
				@Parameter(name = "items", in = ParameterIn.QUERY, required = false,
						description = "离线商品数组（**仅 cart_type=offline**；GET body JSON 数组或 items[0][item_id] 括号折叠；"
								+ "元素 4 键：item_id 必填 >0、num ≤0 → 1、shop_id ≤0 → 外层 shop_id、is_checked 缺省 true；非 Map 元素跳过）",
						array = @io.swagger.v3.oas.annotations.media.ArraySchema(
								schema = @Schema(implementation =
										OrdersFrontDistributorCartListQueryDoc.OrdersFrontDistributorCartOfflineItemDoc.class)),
						example = "[{\"item_id\":1001,\"num\":2,\"shop_id\":9,\"is_checked\":true}]"),
				@Parameter(name = "company_id", in = ParameterIn.QUERY, required = false,
						description = "匿名公司 ID（仅无 JWT 且无 appid/固定租户时参与解析链；正整数）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(name = "appid", in = ParameterIn.QUERY, required = false,
						description = "授权方 appid（匿名公司解析首选；wx 前缀查微信授权方，否则支付宝小程序；非法 → 真实 401）",
						example = "wx123", schema = @Schema(type = "string")),
				@Parameter(name = "Authorization", in = ParameterIn.HEADER, required = false,
						description = "可选会员 JWT（Bearer <token>；验签通过 → 登录态购物车；缺失/非法 → 匿名链路）",
						schema = @Schema(type = "string"), example = "Bearer eyJhbGciOiJIUzI1NiJ9..."),
				@Parameter(name = "authorizer-appid", in = ParameterIn.HEADER, required = false,
						description = "授权方 appid header（query appid 缺失时回退）",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=多店聚合（valid_cart 块含重算合计；有行时 +crossborder_show；空车仅 2 键）或 []（匿名非 offline）。"
								+ "业务失败也走 HTTP 200：data={message,status_code:422}（类型不能混合/超出限购数量）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontDistributorCartListSuccessEnvelopeDoc.class,
									OrdersFrontDistributorCartListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "多店聚合（行/块节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"valid_cart\":[{\"shop_id\":9,\"list\":[{"
															+ "\"cart_id\":9001,\"company_id\":38,\"user_id\":101,\"item_id\":1001,"
															+ "\"item_name\":\"示例商品\",\"pics\":\"https://cdn.example.com/a.jpg\","
															+ "\"price\":10000,\"num\":2,\"is_checked\":true,\"shop_type\":\"distributor\",\"shop_id\":9,"
															+ "\"approve_status\":\"onsale\",\"store\":100,\"type\":\"0\",\"total_fee\":\"20000\"}],"
															+ "\"shop_name\":\"示例门店\",\"is_ziti\":true,\"is_delivery\":true,"
															+ "\"cart_total_price\":20000,\"item_fee\":20000,\"discount_fee\":0,\"member_discount\":0,"
															+ "\"cart_total_num\":2,\"cart_total_count\":1,\"total_fee\":\"20000\","
															+ "\"used_activity\":[],\"used_activity_ids\":[],\"activity_grouping\":[],"
															+ "\"gift_activity\":[],\"plus_buy_activity\":[],"
															+ "\"vipgrade_guide_title\":{\"guide_title_desc\":\"\"}}],"
															+ "\"invalid_cart\":[],\"crossborder_show\":0}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "空购物车（仅 2 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"valid_cart\":[],\"invalid_cart\":[]}}"),
									@ExampleObject(
											name = "success-anonymous",
											summary = "匿名非 offline（[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "shop_type 不支持（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"购物车商品类型不能混合\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析失败直写，或方法内 company 全缺 → Dingo 固定文案 401001；"
								+ "携带禁用 JWT（拦截器 enrich 链）→ code 401002（HTTP 仍 401）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
									@ExampleObject(
											name = "disabled",
											value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(value = "/cart/list", name = "分销商购物车")
	public ResponseEntity<ApiResult<Object>> getDistributorCartList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> auth = resolveFrontNoAuthClaims(request);
		long companyId = longVal(auth.get("company_id"));
		if (companyId <= 0L) {
			companyId = longVal(request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("未授权");
		}
		auth.put("company_id", companyId);

		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		normalizeDistributorCartListQuery(merged);
		normalizeDistributorCartItemsList(merged, log);

		String cartType = merged.get("cart_type").toString().trim();
		if (!"offline".equals(cartType) && isUserIdFalsyForGetCartList(auth.get("user_id"))) {
			return ResponseEntity.ok(ApiResult.ok(List.of()));
		}

		long authUserId = longVal(auth.get("user_id"));

		Map<String, Object> data =
				wxappCartListPort.getDistributorCartList(companyId, authUserId, authUserId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删购物车",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案（「未登录」不透出）。company_id/user_id 取自 claims。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；DELETE 携带 JSON body（@FlexibleBody）。"
							+ "cart_id 缺省删除该用户（该店）**全部行**；distributor_id 设值 → shop_id 精确过滤"
							+ "（null/false/0/空白=不过滤；\"undefined\"/非数字 → 0=仅平台行）；"
							+ "**buy_user_id≠0 时替换删除目标 user_id（代删）**。"
							+ "**副作用**：命中行逐条 DELETE orders_cart；无命中也返回 {status:true}。无业务失败分支。",
			operationId = "h5app.wxapp.cartdel",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "删购物车入参（@FlexibleBody Map；query 等价合并，body 同名键优先；3 键均可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersFrontCartDelBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "single",
														summary = "删指定行",
														value = "{\"cart_id\":9001,\"distributor_id\":9}"),
												@ExampleObject(
														name = "all",
														summary = "删该店全部行（缺省 cart_id）",
														value = "{\"distributor_id\":9}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。data 恒 {status:true}（无命中也 true）；无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersFrontCartDelSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DeleteMapping(value = "/cartdel", name = "删购物车", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteCartData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = longVal(auth.get("company_id"));
		long authUserId = longVal(auth.get("user_id"));
		Object shopRaw = merged.get("distributor_id");
		Long shopIdFilterOrNull =
				isUnsetShopIdPrimary(shopRaw) ? null : Long.valueOf(normalizeShopIdFilterForCart(shopRaw));
		wxappDeleteCartDataService.deleteCartData(companyId, authUserId, merged, shopIdFilterOrNull);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "批量删购物车",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案（「未登录」不透出）。company_id 取自 claims。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；DELETE 携带 JSON body（@FlexibleBody）。"
							+ "cart_id_list 逗号串/数组归一后逐段 OR 匹配 cart_id（数字段精确；空白/非数字段原文等值通常无命中；缺省/false→空串）。"
							+ "**默认不按 user_id 过滤**（仅 company+cart_id）；buy_user_id 宽松真值时另加 user_id 等值过滤（非数字串视为真但归 0）。"
							+ "**副作用**：命中行逐条 DELETE orders_cart；无命中也返回 {status:true}。无业务失败分支。",
			operationId = "h5app.wxapp.cartdelbat",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "批量删购物车入参（@FlexibleBody Map；query 等价合并，body 同名键优先；2 键均可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersFrontCartDelBatBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "csv",
														summary = "逗号串",
														value = "{\"cart_id_list\":\"9001,9002\",\"buy_user_id\":101}"),
												@ExampleObject(
														name = "array",
														summary = "数组",
														value = "{\"cart_id_list\":[9001,9002]}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。data 恒 {status:true}（无命中也 true）；无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersFrontCartDelBatSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DeleteMapping(value = "/cartdelbat", name = "批量删购物车", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteCartDataBat(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = longVal(auth.get("company_id"));
		wxappDeleteCartDataService.deleteCartDataBat(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "选中状态",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案（「未登录」不透出）。company_id/user_id 取自 claims。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）。"
							+ "cart_id **必填**（单值/逗号串/数组，每段严格正 Long；缺失/0/空白/非数字 → 嵌入 422 购物车参数错误）；"
							+ "is_checked 宽松 Boolean（null/空/\"false\"/\"0\"/0 → false，其他 → true；缺省 false）；"
							+ "**buy_user_id≠0 时替换目标 user_id（代改）**。"
							+ "**副作用**：UPDATE orders_cart.is_checked（IN cart_id + user + company 且当前值≠目标值）；"
							+ "data.status=影响行数 Int（已是目标值/未命中 → 0）。",
			operationId = "h5app.wxapp.cartupdate.checkstatus",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "改勾选状态入参（@FlexibleBody Map；query 等价合并，body 同名键优先；cart_id 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersFrontCartCheckStatusBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "check",
														summary = "勾选多行",
														value = "{\"cart_id\":\"9001,9002\",\"is_checked\":true}"),
												@ExampleObject(
														name = "uncheck",
														summary = "取消勾选",
														value = "{\"cart_id\":9001,\"is_checked\":false}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data={status:影响行数}（已是目标值/未命中 → 0）。业务失败同 200：嵌入 422（购物车参数错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontCartCheckStatusSuccessEnvelopeDoc.class,
									OrdersFrontCartCheckStatusBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":2}}"),
									@ExampleObject(
											name = "success-noop",
											summary = "已是目标值（0 行）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":0}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "cart_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"购物车参数错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping(value = "/cartupdate/checkstatus", name = "选中状态", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateCartCheckStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = longVal(auth.get("company_id"));
		long authUserId = longVal(auth.get("user_id"));
		long buyUserId = longVal(merged.get("buy_user_id"));
		long effectiveUserId = (buyUserId != 0L) ? buyUserId : authUserId;
		List<Long> cartIds = parseCartIdsStrictLong(merged.get("cart_id"));
		int rows =
				wxappUpdateCartCheckStatusService.updateCartCheckStatus(
						companyId,
						effectiveUserId,
						cartIds,
						resolveIsCheckedLoose(merged.get("is_checked")));
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", rows)));
	}

	@Operation(
			summary = "批量数量",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案（「未登录」不透出）。company_id/user_id 取自 claims（body 传值无效）。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "cart 必填数组（缺失/非 List → 嵌入 400 参数非法；空数组 → data=[]）；"
							+ "每行 cart_id/num 必填（缺失 → 嵌入 400 购物车id必填/购物车商品数量必填）；item_id 可选附加匹配。"
							+ "num 严格 Int 归一（小数截断/Boolean true→1/字符串前导数字段/Long 钳位）；**负数不更新**返回原行。"
							+ "**副作用**：逐行 UPDATE orders_cart.num/updated；data=25 键行数组（成功行 num 覆写为入参原值）。"
							+ "行未命中/更新 0 行 → 嵌入 422 未查询到更新数据。",
			operationId = "h5app.wxapp.cartupdate.batchnum",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "批量改数量入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontCartBatchNumBodyDoc.class),
										examples =
												@ExampleObject(
														name = "body",
														value = "{\"cart\":[{\"cart_id\":9001,\"num\":3},{\"cart_id\":9002,\"num\":1,\"item_id\":1002}]}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontCartBatchNumBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontCartBatchNumBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data=逐行 25 键行数组（成功行 num=入参原值；空 cart → []）。失败同 200：嵌入 422（未查询到更新数据）或嵌入 400（参数缺失/非法）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontCartBatchNumSuccessEnvelopeDoc.class,
									OrdersFrontCartBatchNumBizFailEnvelopeDoc.class,
									OrdersFrontCartBatchNumParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "逐行结果（节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{"
															+ "\"cart_id\":9001,\"company_id\":38,\"user_id\":101,\"promoter_user_id\":0,"
															+ "\"source_type\":\"normal\",\"user_ident\":null,\"shop_type\":\"distributor\",\"shop_id\":9,"
															+ "\"activity_type\":null,\"activity_id\":null,\"marketing_type\":null,\"marketing_id\":null,"
															+ "\"item_type\":\"normal\",\"item_id\":1001,\"items_id\":[],\"item_name\":\"示例商品\","
															+ "\"pics\":\"[\\\"https://cdn.example.com/a.jpg\\\"]\",\"price\":10000,\"num\":3,\"point\":0,"
															+ "\"wxa_appid\":null,\"is_checked\":true,\"is_plus_buy\":false,"
															+ "\"created\":1764892800,\"updated\":1765123200}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "cart 空数组",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "行未命中（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "cart_id 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"购物车id必填\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping(
			value = "/cartupdate/batchnum",
			name = "批量数量",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> batchUpdateCartNum(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = longVal(auth.get("company_id"));
		long userId = longVal(auth.get("user_id"));
		if (!merged.containsKey("cart") || merged.get("cart") == null) {
			throw new BadRequestException("参数非法");
		}
		Object cartRaw = merged.get("cart");
		if (!(cartRaw instanceof List<?> cartList)) {
			throw new BadRequestException("参数非法");
		}
		if (cartList.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(List.of()));
		}
		List<Map<String, Object>> cartItems = new ArrayList<>(cartList.size());
		for (Object el : cartList) {
			if (!(el instanceof Map<?, ?> rowRaw)) {
				throw new BadRequestException("参数非法");
			}
			Map<String, Object> row = new LinkedHashMap<>();
			for (Map.Entry<?, ?> e : rowRaw.entrySet()) {
				row.put(String.valueOf(e.getKey()), e.getValue());
			}
			cartItems.add(row);
		}
		List<Map<String, Object>> result =
				wxappBatchUpdateCartNumService.batchUpdateCartNum(companyId, userId, cartItems);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "商品数量",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案（「未登录」不透出）。company_id/user_id 取自 claims。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）。"
							+ "cart_id **必填**严格正 Long（null/false/0/空白/非数字 → 嵌入 422 参数错误）；"
							+ "num 缺省 0=**删除该行**返回 {status:true}；>0 走加购核心覆盖数量（isAccumulate=false，行原店铺/活动回传，全量校验链同加购）；"
							+ "num null → 嵌入 400 提交购物车数据有误；非数字 → 嵌入 400 参数非法。"
							+ "**buy_user_id≠0 时替换目标 user_id（代改）**；isShopScreen 透传（缺省 0）。"
							+ "**副作用**：UPDATE（经加购核心）或 DELETE orders_cart。更新成功 data=**24 键行（无 point）**；"
							+ "行未命中/回读缺失 → 嵌入 422 数据错误；加购核心业务文案可达（库存/限购/组合商品等）。",
			operationId = "h5app.wxapp.cartupdate.num",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "改商品数量入参（@FlexibleBody Map；query 等价合并，body 同名键优先；cart_id 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersFrontCartNumBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "update",
														summary = "改数量",
														value = "{\"cart_id\":9001,\"num\":3}"),
												@ExampleObject(
														name = "delete",
														summary = "num=0 删除行",
														value = "{\"cart_id\":9001,\"num\":0}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功双形态：更新=24 键行（无 point）；删除={status:true}。失败同 200：嵌入 422（参数错误/数据错误/加购核心文案）或嵌入 400（num null/非数字/起订量）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontCartNumSuccessEnvelopeDoc.class,
									OrdersFrontCartNumBizFailEnvelopeDoc.class,
									OrdersFrontCartNumParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-update",
											summary = "更新成功（24 键行节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"cart_id\":9001,\"company_id\":38,\"user_id\":101,\"promoter_user_id\":0,"
															+ "\"source_type\":\"normal\",\"user_ident\":null,\"shop_type\":\"distributor\",\"shop_id\":9,"
															+ "\"activity_type\":null,\"activity_id\":null,\"marketing_type\":null,\"marketing_id\":null,"
															+ "\"item_type\":\"normal\",\"item_id\":1001,\"items_id\":[],\"item_name\":\"示例商品\","
															+ "\"pics\":\"[\\\"https://cdn.example.com/a.jpg\\\"]\",\"price\":10000,\"num\":3,"
															+ "\"wxa_appid\":null,\"is_checked\":true,\"is_plus_buy\":false,"
															+ "\"created\":1764892800,\"updated\":1765123200}}"),
									@ExampleObject(
											name = "success-delete",
											summary = "num≤0 删除行",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "行未命中（嵌入 422）",
											value = "{\"data\":{\"message\":\"数据错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "num 非数字（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数非法\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping(
			value = "/cartupdate/num",
			name = "商品数量",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> updateCartNum(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = longVal(auth.get("company_id"));
		long authUserId = longVal(auth.get("user_id"));
		Object data = wxappUpdateCartNumService.updateCartNum(companyId, authUserId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "促销",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案（「未登录」不透出）。company_id/user_id/wxapp_appid 取自 claims。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "cart_id/activity_id **必填**严格正 Long（违规分别 → 嵌入 422 购物车参数错误/商品促销id错误）；"
							+ "shop_type 缺省 distributor（trim+lowercase，**仅 distributor**，其他 → 嵌入 422 无此购车类型）。"
							+ "校验链：行归属（含 claims wxa_appid 匹配）→ 活动存在/审核/时间窗/商品与店铺适用/platform 源匹配/会员等级/人群/参与次数（Redis）。"
							+ "**副作用**：UPDATE orders_cart.activity_id=活动 ID、activity_type=goods_promotion、updated。data 恒 {status:true}。",
			operationId = "h5app.wxapp.cartupdate.promotion",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "挂促销入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontCartPromotionBodyDoc.class),
										examples =
												@ExampleObject(
														name = "body",
														value = "{\"cart_id\":9001,\"activity_id\":12,\"shop_type\":\"distributor\"}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontCartPromotionBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontCartPromotionBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data={status:true}。业务失败同 200：嵌入 422（参数/归属/活动校验 12 条文案，见 BizFail schema）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontCartPromotionSuccessEnvelopeDoc.class,
									OrdersFrontCartPromotionBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-ended",
											summary = "活动已结束（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动已结束\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "activity_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品促销id错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping(
			value = "/cartupdate/promotion",
			name = "促销",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateCartItemPromotion(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = longVal(auth.get("company_id"));
		long userId = longVal(auth.get("user_id"));
		long cartId = parseCartIdStrictLong(merged.get("cart_id"));
		long marketingId = parseMarketingIdStrictLong(merged.get("activity_id"));
		Object shopTypeObj = merged.get("shop_type");
		String shopTypeStr = shopTypeObj == null ? "" : shopTypeObj.toString().trim();
		String wxappOpt = null;
		if (StringUtils.hasText(stringVal(auth.get("wxapp_appid")))) {
			wxappOpt = stringVal(auth.get("wxapp_appid"));
		}
		wxappUpdateCartItemPromotionService.updateCartItemPromotion(
				companyId, userId, wxappOpt, shopTypeStr, cartId, marketingId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "购物车数量",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案（「未登录」不透出）。company_id/user_id 取自 claims。**无 body**。"
							+ "query shop_type **必填**（缺失/空白 → 嵌入 400 参数非法；非 distributor/drug/pointsmall → 嵌入 422 购物车商品类型不能混合）。"
							+ "聚合 COUNT(*)/SUM(num)，排除失效行（cart_type=cart 按 DB 校验 approve_status；fastbuy 读 Redis；其他值不校验直接聚合）。"
							+ "isShopScreen≠0 或 shop_id>0 → 精确店铺过滤；promoter_user_id/buy_user_id 读取透传但过滤层未使用。"
							+ "**GET 写副作用**：失效行回写 cart.is_checked=false。data 恒 {cart_count,item_count}。",
			operationId = "h5app.wxapp.cartcount",
			parameters = {
				@Parameter(name = "shop_type", in = ParameterIn.QUERY, required = true,
						description = "店铺类型（**必填**；distributor/drug/pointsmall；缺失 → 嵌入 400；其他 → 嵌入 422）",
						example = "distributor",
						schema = @Schema(type = "string", allowableValues = {"distributor", "drug", "pointsmall"})),
				@Parameter(name = "shop_id", in = ParameterIn.QUERY, required = false,
						description = "店铺 ID（缺省回退 distributor_id；0/空白/\"undefined\"/非数字 → 0=全部店铺；>0 精确过滤）",
						example = "9", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, required = false,
						description = "店铺 ID 回退键（仅 shop_id 未设时读取）", example = "9",
						schema = @Schema(type = "string")),
				@Parameter(name = "cart_type", in = ParameterIn.QUERY, required = false,
						description = "购物车类型（缺省 cart=按 DB 校验失效行；fastbuy=Redis 行校验；其他值不校验直接聚合）",
						example = "cart", schema = @Schema(type = "string", defaultValue = "cart")),
				@Parameter(name = "iscrossborder", in = ParameterIn.QUERY, required = false,
						description = "跨境标记（缺省 0；非数字 → 0；透传行组装）",
						example = "0", schema = @Schema(type = "integer", defaultValue = "0")),
				@Parameter(name = "isShopScreen", in = ParameterIn.QUERY, required = false,
						description = "大屏标记（缺省 0；非数字 → 0；≠0 强制按 shop_id 精确过滤）",
						example = "0", schema = @Schema(type = "integer", defaultValue = "0")),
				@Parameter(name = "promoter_user_id", in = ParameterIn.QUERY, required = false,
						description = "推广人 ID（宽松 Long；读取透传，当前过滤层未使用）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "buy_user_id", in = ParameterIn.QUERY, required = false,
						description = "购买人 ID（宽松 Long；读取透传，当前过滤层未使用）",
						example = "0", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data={cart_count,item_count}（排除失效行）。失败同 200：嵌入 400（shop_type 缺失）或嵌入 422（类型不能混合）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontCartCountSuccessEnvelopeDoc.class,
									OrdersFrontCartCountBizFailEnvelopeDoc.class,
									OrdersFrontCartCountParam400EnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"cart_count\":1,\"item_count\":2}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "空购物车",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"cart_count\":0,\"item_count\":0}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "shop_type 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"参数非法\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "shop_type 不支持（嵌入 422）",
											value = "{\"data\":{\"message\":\"购物车商品类型不能混合\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/cartcount", name = "购物车数量")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCartItemCount(@Parameter(hidden = true) HttpServletRequest request) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> query = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		Object st = query.get("shop_type");
		if (st == null || !StringUtils.hasText(st.toString().trim())) {
			throw new BadRequestException("参数非法");
		}
		String shopType = st.toString().trim();
		String cartType = stringVal(query.get("cart_type"));
		if (!StringUtils.hasText(cartType)) {
			cartType = "cart";
		}
		long companyId = longVal(auth.get("company_id"));
		long shopId = resolveShopIdFilterForGetCart(query);
		int iscrossborder = intParamWithDefault(query.get("iscrossborder"), 0, 0);
		int isShopScreen = intParamWithDefault(query.get("isShopScreen"), 0, 0);
		long promoterUserId = longVal(query.get("promoter_user_id"));
		long buyUserId = longVal(query.get("buy_user_id"));
		Map<String, Object> data =
				wxappCartListPort.getCartItemCount(
						companyId,
						longVal(auth.get("user_id")),
						shopId,
						cartType,
						shopType,
						iscrossborder,
						isShopScreen,
						promoterUserId,
						buyUserId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "加价购",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案（「未登录」不透出）。company_id/user_id 取自 claims（body 传值无效）。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；consumes JSON / multipart / x-www-form-urlencoded 三通道等价。"
							+ "仅读 item_id/marketing_id 两键（宽松 Long，非法静默归 0/null，**无参数报错分支**）。"
							+ "item_id>0 时校验 marketing_gift_items 配置（marketing_id 缺省匹配 IS NULL 行；给定精确匹配；无匹配按 0 存）。"
							+ "**副作用**：写 Redis plusbuy:sha1(...)（无 TTL）= 勾选 item_id 或 \"0\"（取消）；供购物车列表 plus_buy_activity.plus_item 读取。"
							+ "data 恒 {status:true}；无业务失败信封。",
			operationId = "h5app.wxapp.cart.check.plusitem",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "加价购勾选入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontCartCheckPlusItemBodyDoc.class),
										examples = {
											@ExampleObject(
													name = "check",
													summary = "勾选换购品",
													value = "{\"item_id\":1003,\"marketing_id\":13}"),
											@ExampleObject(
													name = "uncheck",
													summary = "取消勾选",
													value = "{\"item_id\":0,\"marketing_id\":13}")
										}),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontCartCheckPlusItemBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontCartCheckPlusItemBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。data 恒 {status:true}（校验失败也 true，Redis 存 0）；无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersFrontCartCheckPlusItemSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(
			value = "/cart/check/plusitem",
			name = "加价购",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> checkPlusItem(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = longVal(auth.get("company_id"));
		long userId = longVal(auth.get("user_id"));
		wxappCheckPlusItemPort.checkPlusItem(companyId, userId, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private Map<String, Object> resolveFrontNoAuthClaims(HttpServletRequest request) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth instanceof Map<?, ?> authRaw) {
			return toStringKeyMap(authRaw);
		}
		rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (rawAuth instanceof Map<?, ?> authRaw2) {
			return toStringKeyMap(authRaw2);
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		auth.put("company_id", request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID));
		auth.put("user_id", 0L);
		return auth;
	}

	private static Map<String, Object> toStringKeyMap(Map<?, ?> raw) {
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : raw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		return auth;
	}

	private static void normalizeDistributorCartListQuery(Map<String, Object> merged) {
		Object ct = merged.get("cart_type");
		merged.put(
				"cart_type",
				(ct == null || !StringUtils.hasText(ct.toString().trim())) ? "cart" : ct.toString().trim());
		Object st = merged.get("shop_type");
		if (st == null || !StringUtils.hasText(st.toString().trim())) {
			merged.put("shop_type", "distributor");
		} else {
			merged.put("shop_type", st.toString().trim());
		}
		merged.put("iscrossborder", intParamWithDefault(merged.get("iscrossborder"), 0, 0));
		merged.put("isShopScreen", intParamWithDefault(merged.get("isShopScreen"), 0, 0));
		merged.put("isNostores", intParamWithDefault(merged.get("isNostores"), 2, 0));
	}

	private static void normalizeDistributorCartItemsList(Map<String, Object> merged, Logger log) {
		Object raw = merged.get("items");
		if (!(raw instanceof List<?> list)) {
			merged.put("items", List.of());
			return;
		}
		List<Map<String, Object>> out = new ArrayList<>(list.size());
		for (int i = 0; i < list.size(); i++) {
			Object el = list.get(i);
			if (el instanceof Map<?, ?> m) {
				Map<String, Object> row = new LinkedHashMap<>();
				for (Map.Entry<?, ?> e : m.entrySet()) {
					row.put(String.valueOf(e.getKey()), e.getValue());
				}
				out.add(row);
			} else {
				log.warn(
						"distributor cart list skipped non-Map items entry index={} type={}",
						i,
						el == null ? "null" : el.getClass().getName());
			}
		}
		merged.put("items", out);
	}

	private static int intParamWithDefault(Object v, int whenMissingOrNull, int whenBadParse) {
		if (v == null) {
			return whenMissingOrNull;
		}
		if (v instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(v.toString().trim());
		} catch (NumberFormatException e) {
			return whenBadParse;
		}
	}

	private static boolean isUserIdFalsyForGetCartList(Object uid) {
		if (uid == null) {
			return true;
		}
		if (uid instanceof Number n) {
			return n.longValue() <= 0L;
		}
		if (uid instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				return true;
			}
			try {
				return Long.parseLong(t) <= 0L;
			} catch (NumberFormatException e) {
				return true;
			}
		}
		return longVal(uid) <= 0L;
	}

	private static long resolveShopIdFilterForGetCart(Map<String, Object> query) {
		Object primary = query.get("shop_id");
		if (isUnsetShopIdPrimary(primary)) {
			primary = query.get("distributor_id");
		}
		return normalizeShopIdFilterForCart(primary);
	}

	private static boolean isUnsetShopIdPrimary(Object o) {
		if (o == null) {
			return true;
		}
		if (o instanceof Boolean b) {
			return !b;
		}
		if (o instanceof Number n) {
			return n.longValue() == 0L;
		}
		if (o instanceof String s) {
			return s.trim().isEmpty();
		}
		return String.valueOf(o).trim().isEmpty();
	}

	private static long normalizeShopIdFilterForCart(Object raw) {
		if (raw == null) {
			return 0L;
		}
		String t = raw.toString().trim();
		if (!StringUtils.hasText(t) || "undefined".equals(t)) {
			return 0L;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static long longVal(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static String stringVal(Object o) {
		return o == null ? "" : o.toString().trim();
	}

	private static long parseMarketingIdStrictLong(Object raw) {
		if (raw == null) {
			throw new ResourceException("商品促销id错误");
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t) || "0".equals(t)) {
				throw new ResourceException("商品促销id错误");
			}
			try {
				long v = Long.parseLong(t);
				if (v <= 0L) {
					throw new ResourceException("商品促销id错误");
				}
				return v;
			} catch (NumberFormatException e) {
				throw new ResourceException("商品促销id错误");
			}
		}
		if (raw instanceof Number n) {
			if (n.longValue() <= 0L) {
				throw new ResourceException("商品促销id错误");
			}
			return n.longValue();
		}
		String t = String.valueOf(raw).trim();
		if (!StringUtils.hasText(t) || "0".equals(t)) {
			throw new ResourceException("商品促销id错误");
		}
		try {
			long v = Long.parseLong(t);
			if (v <= 0L) {
				throw new ResourceException("商品促销id错误");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new ResourceException("商品促销id错误");
		}
	}

	/**
	 * 单值 {@code cart_id=1}、数组 {@code cart_id[0]=1&cart_id[1]=2}、逗号串 {@code cart_id=1,2} 均接受；
	 * 空集合或无有效 id 抛参数错误。
	 */
	private static List<Long> parseCartIdsStrictLong(Object raw) {
		List<Object> elements = new ArrayList<>();
		if (raw instanceof Collection<?> c) {
			elements.addAll(c);
		} else if (raw instanceof Object[] arr) {
			elements.addAll(List.of(arr));
		} else if (raw != null) {
			String t = String.valueOf(raw).trim();
			if (t.indexOf(',') >= 0) {
				for (String p : t.split(",", -1)) {
					elements.add(p);
				}
			} else {
				elements.add(raw);
			}
		}
		List<Long> out = new ArrayList<>(elements.size());
		for (Object el : elements) {
			out.add(parseCartIdStrictLong(el));
		}
		if (out.isEmpty()) {
			throw new ResourceException("购物车参数错误");
		}
		return out;
	}

	private static long parseCartIdStrictLong(Object raw) {
		if (raw == null) {
			throw new ResourceException("购物车参数错误");
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t) || "0".equals(t)) {
				throw new ResourceException("购物车参数错误");
			}
			try {
				long v = Long.parseLong(t);
				if (v <= 0L) {
					throw new ResourceException("购物车参数错误");
				}
				return v;
			} catch (NumberFormatException e) {
				throw new ResourceException("购物车参数错误");
			}
		}
		if (raw instanceof Number n) {
			if (n.longValue() <= 0L) {
				throw new ResourceException("购物车参数错误");
			}
			return n.longValue();
		}
		String t = String.valueOf(raw).trim();
		if (!StringUtils.hasText(t) || "0".equals(t)) {
			throw new ResourceException("购物车参数错误");
		}
		try {
			long v = Long.parseLong(t);
			if (v <= 0L) {
				throw new ResourceException("购物车参数错误");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new ResourceException("购物车参数错误");
		}
	}

	private static boolean resolveIsCheckedLoose(Object raw) {
		if (raw == null) {
			return false;
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (t.isEmpty() || "false".equals(t) || "0".equals(t)) {
				return false;
			}
			return true;
		}
		if (raw instanceof Boolean b) {
			return b;
		}
		if (raw instanceof Number n) {
			return n.doubleValue() != 0.0;
		}
		String t = String.valueOf(raw).trim();
		if (t.isEmpty() || "false".equals(t) || "0".equals(t)) {
			return false;
		}
		return true;
	}
}
