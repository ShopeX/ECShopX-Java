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
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCommissionGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCommissionGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCommissionSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCommissionSaveBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCommissionSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.service.ItemsCommissionGetService;
import cn.shopex.ecshopx.goods.service.ItemsCommissionSaveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
@Tag(name = "管理端-商品佣金", description = "商品佣金配置获取/保存（goods commission）")
@RestController("goodsAdminV1ItemsCommission")
@RequestMapping("/api/v1/goods")
public class ItemsCommissionController {

	private final ItemsCommissionSaveService itemsCommissionSaveService;
	private final ItemsCommissionGetService itemsCommissionGetService;
	private final LangueProperties langueProperties;

	public ItemsCommissionController(ItemsCommissionSaveService itemsCommissionSaveService,
			ItemsCommissionGetService itemsCommissionGetService,
			LangueProperties langueProperties) {
		this.itemsCommissionSaveService = itemsCommissionSaveService;
		this.itemsCommissionGetService = itemsCommissionGetService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "佣金配置获取",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」（类级 unauthorized=true → **真实 HTTP 401 包装信封** 401001）；"
							+ "company_id 缺失/非数字 → BadRequest「company_id 缺失或无效」（类级 DINGO_422 → HTTP 仍 200 + data.status_code=422）。"
							+ "路径 item_id 空白/非数字/<1 → BadRequest「商品不存在」（嵌入 422）。"
							+ "商品详情构建失败（不存在/跨公司）或 goods_id 缺失/非数字 → ResourceException「商品获取失败」"
							+ "（类级 resource=DINGO → HTTP 仍 200 + data.status_code=422）。"
							+ "只读：读商品详情（PlatformItemsDetailCoreService）+ items_commission 表（SPU type=goods / SKU type=item），无写库。"
							+ "commission_type：1 按比例 / 2 按填写金额；type=2 时 commission 分转元（/100，2 位小数）。"
							+ "SKU 佣金仅当 SPU 配置存在且该 SKU 有配置时回填，否则恒 \"\"。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 固定 5 键（见 schema）。"
							+ "@Activated(goods.commission.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "goods.commission.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={item_id,goods_id,commission_type,commission,sku_commission}。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（商品不存在 / company_id 缺失或无效 / 商品获取失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsCommissionGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													GoodsCommissionGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-single-spec",
											summary = "单规格・SPU 未配置佣金（commission 恒空）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"item_id\":\"101\",\"goods_id\":\"11\","
															+ "\"commission_type\":\"1\",\"commission\":\"\","
															+ "\"sku_commission\":[{\"item_id\":101,\"item_spec_desc\":\"单规格\","
															+ "\"price\":10000,\"cost_price\":5000,\"commission\":\"\"}]}}"),
									@ExampleObject(
											name = "success-amount-type",
											summary = "多规格・type=2 按金额（分转元）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"item_id\":\"101\",\"goods_id\":\"11\","
															+ "\"commission_type\":\"2\",\"commission\":\"1.50\","
															+ "\"sku_commission\":[{\"item_id\":102,\"item_spec_desc\":\"红色、XL\","
															+ "\"price\":10000,\"cost_price\":5000,\"commission\":\"2.00\"}]}}"),
									@ExampleObject(
											name = "fail-item-missing",
											summary = "商品不存在/获取失败（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"商品获取失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.commission.info】\","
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
	@Activated(routeAlias = "goods.commission.info")
	@GetMapping(value = "/commission/{item_id}", name = "佣金配置获取")
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsCommission(
			@Parameter(description = "商品 ID（正整数字符串；空白/非数字/<1 → 嵌入 422「商品不存在」）", example = "101")
					@PathVariable("item_id") String itemId,
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Object aid = ud.get("authorizer_appid");
		String authorizerAppId = aid != null ? aid.toString() : null;
		String countryCode = RequestLangTag.current(langueProperties);
		if ("zh-CN".equals(countryCode)) {
			Object cc = ud.get("country_code");
			if (cc != null && StringUtils.hasText(cc.toString())) {
				countryCode = cc.toString().trim();
			}
		}

		if (itemId == null || itemId.isBlank()) {
			throw new BadRequestException("商品不存在");
		}
		long parsedItemId;
		try {
			parsedItemId = Long.parseLong(itemId.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("商品不存在");
		}
		if (parsedItemId < 1) {
			throw new BadRequestException("商品不存在");
		}

		Map<String, Object> data = itemsCommissionGetService.getItemsCommission(companyId, parsedItemId,
				authorizerAppId, countryCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "佣金配置保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」（类级 unauthorized=true → **真实 HTTP 401 包装信封** 401001）；"
							+ "company_id 缺失/非数字 → BadRequest「company_id 缺失或无效」（类级 DINGO_422 → HTTP 仍 200 + data.status_code=422）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form + body 合并（body 覆盖；Activated 选店 distributor_id 注入）。"
							+ "必填校验（嵌入 422）：item_id 缺失/空白/非数字「商品不存在」；goods_id「产品不存在」；"
							+ "commission_type 缺失/非 1・2「佣金类型错误」；commission 缺失/空白「SPU结算佣金不能为空」。"
							+ "sku_commission 可选（数组或 JSON 数组字符串）：格式非法「SKU佣金格式错误」；行缺 item_id「SKU缺少item_id」。"
							+ "业务校验（ResourceException → 嵌入 422）：商品不存在/跨公司「商品获取失败」；SPU/SKU 佣金非数字或负数"
							+ "「SPU结算佣金为大于等于0的数字」/「SKU结算佣金为大于等于0的数字」；更新影响行数为 0「未查询到更新数据」。"
							+ "副作用（事务）：upsert items_commission SPU 行（type=goods，rel_id=goods_id，commission_conf={commission:原值}）；"
							+ "逐 SKU 行 upsert（type=item）或删除（commission 为 null/空串/0 时）。commission 原样存储，获取端对 type=2 分转元显示。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "@Activated(goods.commission.save) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "goods.commission.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "佣金配置保存入参（@FlexibleBody；item_id/goods_id/commission_type/commission 必填；同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsCommissionSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-ratio",
														summary = "按比例（type=1）+ SKU 佣金",
														value =
																"{\"item_id\":\"101\",\"goods_id\":\"11\",\"commission_type\":\"1\","
																		+ "\"commission\":\"10\",\"sku_commission\":[{\"item_id\":102,\"commission\":\"5\"}]}"),
												@ExampleObject(
														name = "body-amount-delete-sku",
														summary = "按金额（type=2，分）；SKU commission 空串 → 删除该 SKU 配置",
														value =
																"{\"item_id\":101,\"goods_id\":11,\"commission_type\":\"2\","
																		+ "\"commission\":150,\"sku_commission\":[{\"item_id\":102,\"commission\":\"\"}]}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（商品不存在 / 产品不存在 / 佣金类型错误 /"
								+ " SPU结算佣金不能为空 / company_id 缺失或无效 / SKU佣金格式错误 / SKU缺少item_id / 商品获取失败 /"
								+ " SPU结算佣金为大于等于0的数字 / SKU结算佣金为大于等于0的数字 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsCommissionSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													GoodsCommissionSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-commission-type",
											summary = "佣金类型非法（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"佣金类型错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-spu-negative",
											summary = "SPU 佣金非数字/负数（嵌入 422）",
											value = "{\"data\":{\"message\":\"SPU结算佣金为大于等于0的数字\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.commission.save】\","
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
	@Activated(routeAlias = "goods.commission.save")
	@PostMapping(value = "/commission/save", name = "佣金配置保存")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveGoodsCommission(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> input = AdminGoodsUploadRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		validateSaveGoodsCommissionInput(input);
		itemsCommissionSaveService.saveItemsCommission(companyId, input);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static void validateSaveGoodsCommissionInput(Map<String, Object> input) {
		requireNonBlankString(input, "item_id", "商品不存在");
		requireNonBlankString(input, "goods_id", "产品不存在");
		Object ct = input.get("commission_type");
		if (ct == null) {
			throw new BadRequestException("佣金类型错误");
		}
		String cts = ct.toString().trim();
		if (cts.isEmpty() || (!"1".equals(cts) && !"2".equals(cts))) {
			throw new BadRequestException("佣金类型错误");
		}
		Object commission = input.get("commission");
		if (commission == null) {
			throw new BadRequestException("SPU结算佣金不能为空");
		}
		if (commission.toString().trim().isEmpty()) {
			throw new BadRequestException("SPU结算佣金不能为空");
		}
		parseLongOrBadRequest(input.get("item_id"), "商品不存在");
		parseLongOrBadRequest(input.get("goods_id"), "产品不存在");
	}

	private static void requireNonBlankString(Map<String, Object> input, String key, String err) {
		Object v = input.get(key);
		if (v == null) {
			throw new BadRequestException(err);
		}
		if (v.toString().trim().isEmpty()) {
			throw new BadRequestException(err);
		}
	}

	private static void parseLongOrBadRequest(Object v, String err) {
		try {
			Long.parseLong(v.toString().trim());
		} catch (Exception e) {
			throw new BadRequestException(err);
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
}
