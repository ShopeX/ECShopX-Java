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
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsProfitListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsProfitListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsProfitListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsProfitSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsProfitSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsProfitSaveBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsProfitSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.service.ItemsProfitQueryService;
import cn.shopex.ecshopx.goods.service.ItemsProfitSaveService;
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
@Tag(name = "管理端-导购分润", description = "商品导购分润获取与保存（goods profit）")
@RestController("goodsAdminV1ItemsProfit")
@RequestMapping("/api/v1/goods")
public class ItemsProfitController {

	private final ItemsProfitSaveService itemsProfitSaveService;
	private final ItemsProfitQueryService itemsProfitQueryService;
	private final LangueProperties langueProperties;

	public ItemsProfitController(ItemsProfitSaveService itemsProfitSaveService, ItemsProfitQueryService itemsProfitQueryService,
			LangueProperties langueProperties) {
		this.itemsProfitSaveService = itemsProfitSaveService;
		this.itemsProfitQueryService = itemsProfitQueryService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "导购分润获取",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失或 company_id 缺失/非数字"
							+ "（AdminGoodsUploadRequestMerge.readRequiredLong 抛 UnauthorizedException「未登录」），类级 @DingoResponse(unauthorized=true) → "
							+ "真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "路径 item_id：空白/非数字/<1 → 包装 422「商品不存在」；本公司行不存在 → 包装 422「商品获取失败」。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**"
							+ "（类级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.profit.info) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "多规格（nospec false/0）按 default_item_id=item_id 取全部 SKU；单规格按 item_id；不分页。"
							+ "行 = toRow 标准行 + default_item_id 归一 + 富化（tagList/distributor_name/operator_name/supplier_name/commission_ratio/"
							+ "itemMainCatName/item_cat_id/itemCatName/promotion_activity/activity_price/type_labels/多语言 item_name・brief・intro）+ item_spec/item_spec_desc；"
							+ "**移除 17 个药品平铺键**：is_medicine=1 且药品行存在 → 嵌套 medicine_data（19 键）；"
							+ "ItemsProfit 行存在 → profit_type（int；库值非法 → 包装 422「分润类型数据损坏」）+ profit_conf_profit/profit_conf_popularize_profit"
							+ "（profit_conf JSON 的 profit/popularize_profit，BigDecimal；非法 → 包装 422「分润配置数据损坏」；缺省/null 键省略）；见 GoodsProfitListRow。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}**。只读，无写库。",
			operationId = "goods.profit.info",
			parameters = {
				@Parameter(name = "country_code", in = ParameterIn.QUERY, description = "语言标签（可选；多语言覆盖 item_name/brief/intro；缺省回落 Accept-Language/zh-CN）", example = "zh-CN"),
				@Parameter(name = "Accept-Language", in = ParameterIn.HEADER, description = "语言回落（可选；query country_code 缺失时生效）", example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={total_count,list}（行含 medicine_data/profit 条件键）；"
								+ "业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsProfitListSuccessEnvelopeDoc.class,
													GoodsProfitListBizFailEnvelopeDoc.class,
													GoodsProfitListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有命中（行仅示意部分键，全量见 GoodsProfitListRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"item_id\":101,\"goods_id\":11,\"item_name\":\"口罩\",\"price\":10000,"
															+ "\"store\":100,\"nospec\":true,\"default_item_id\":101,\"item_type\":\"normal\","
															+ "\"item_spec\":[],\"item_spec_desc\":\"\",\"tagList\":[],\"type_labels\":[],"
															+ "\"profit_type\":2,\"profit_conf_profit\":10.00,\"profit_conf_popularize_profit\":5.00}]}}"),
									@ExampleObject(
											name = "success-medicine",
											summary = "药品行（medicine_data 嵌套，平铺键已移除）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"item_id\":201,\"item_name\":\"阿莫西林胶囊\",\"is_medicine\":1,"
															+ "\"medicine_data\":{\"item_id\":201,\"company_id\":1,\"medicine_type\":0,"
															+ "\"common_name\":\"阿莫西林胶囊\",\"dosage\":\"胶囊剂\",\"spec\":\"0.25g*24粒\","
															+ "\"packing_spec\":\"盒\",\"manufacturer\":\"某某制药\",\"approval_number\":\"国药准字H00000000\","
															+ "\"unit\":\"盒\",\"is_prescription\":1,\"special_common_name\":\"\",\"special_spec\":\"\","
															+ "\"audit_status\":2,\"audit_reason\":\"\",\"item_type\":\"normal\",\"use_tip\":\"\","
															+ "\"symptom\":\"\",\"max_num\":0},\"item_spec\":[],\"item_spec_desc\":\"\",\"tagList\":[]}]}}"),
									@ExampleObject(
											name = "biz-item-id",
											summary = "item_id 空白/非数字/<1（包装 422）",
											value = "{\"data\":{\"message\":\"商品不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-not-exist",
											summary = "本公司行不存在（包装 422）",
											value = "{\"data\":{\"message\":\"商品获取失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-profit-type",
											summary = "分润类型库值非法（包装 422）",
											value = "{\"data\":{\"message\":\"分润类型数据损坏\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-profit-conf",
											summary = "分润配置 JSON 非法（包装 422）",
											value = "{\"data\":{\"message\":\"分润配置数据损坏\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.profit.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失或 company_id 缺失/非数字 → UnauthorizedException，类级 unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "goods.profit.info")
	@GetMapping(value = "/profit/{item_id}", name = "导购分润获取")
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsProfit(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "商品 ID（必填；≥1 整数；空白/非数字/<1 → 包装 422「商品不存在」；多规格按 default_item_id 取全部 SKU）", example = "101")
					@PathVariable("item_id") String itemIdStr) {
		String t = itemIdStr == null ? "" : itemIdStr.trim();
		if (!StringUtils.hasText(t)) {
			throw new BadRequestException("商品不存在");
		}
		long itemId;
		try {
			itemId = Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new BadRequestException("商品不存在");
		}
		if (itemId < 1L) {
			throw new BadRequestException("商品不存在");
		}
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = AdminGoodsUploadRequestMerge.readRequiredLong(ud, "company_id");
		Map<String, Object> data = itemsProfitQueryService.getItemsProfit(companyId, itemId, RequestLangTag.current(langueProperties));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "导购分润保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）；"
							+ "company_id 经控制器 readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden；**body 直传服务，不与 query 合并**）。"
							+ "profit_conf 必填 JSON 字符串：非 String → 包装 422「profit_conf 必须为 JSON 字符串」；"
							+ "空白/非法 JSON/根非数组非对象/空条目/条目非对象 → 包装 422「导购分润配置错误」；根数组取元素、根对象取 values 为条目。"
							+ "条目键：item_id（数字/数字串，缺失/非法 → 导购分润配置错误；本公司行不存在 → 包装 422「商品不存在」）；"
							+ "profit_type（0 默认/1 比例/2 金额；null/空白 → 0；其他 → 包装 422「分润类型错误」）；"
							+ "type≠0：profit_conf_profit/profit_conf_popularize_profit 必填（数字/数字串，缺失/非法 → 导购分润配置错误）；"
							+ "type=1：price 必填（整数分，缺失/非法 → 导购分润配置错误）。"
							+ "**业务失败统一经 GoodsAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）包装为 HTTP 200 {data:{message,status_code[,code]}}，无真实 400/422**"
							+ "（类级 Dingo resource=DINGO/badRequest=DINGO_422 的 GlobalExceptionHandler 分支同形态，但 Advice 优先）；"
							+ "@Activated(goods.profit.save) 失败 → 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（事务）：先删 items_profit（company_id + 条目 item_id 集）；type≠0 插入 items_profit（profit_type/profit_conf JSON {profit,popularize_profit}）"
							+ "+ 更新 items.profit_type（1→2 比例 / 2→3 金额）+ profit_fee（type=1 popularize/100×price DOWN；type=2 popularize DOWN）；"
							+ "type=0 类目分润配置命中 → items.profit_type=1+比例，否则分销配置推广百分比 → profit_type=0+比例；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.profit.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "导购分润保存入参（@FlexibleBody；profit_conf 必填 JSON 字符串；body 直传，不与 query 合并）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsProfitSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "array-mixed",
														summary = "数组条目（比例 + 默认）",
														value =
																"{\"profit_conf\":\"[{\\\"item_id\\\":101,\\\"profit_type\\\":1,\\\"profit_conf_profit\\\":\\\"10\\\","
																		+ "\\\"profit_conf_popularize_profit\\\":\\\"5\\\",\\\"price\\\":10000},{\\\"item_id\\\":102,\\\"profit_type\\\":0}]\"}"),
												@ExampleObject(
														name = "object-fee",
														summary = "对象 values 条目（金额）",
														value =
																"{\"profit_conf\":\"{\\\"101\\\":{\\\"item_id\\\":101,\\\"profit_type\\\":2,"
																		+ "\\\"profit_conf_profit\\\":\\\"10\\\",\\\"profit_conf_popularize_profit\\\":\\\"500\\\"}}\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}；业务/参数失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsProfitSaveSuccessEnvelopeDoc.class,
													GoodsProfitSaveBizFailEnvelopeDoc.class,
													GoodsProfitSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-conf-string",
											summary = "profit_conf 非 String（包装 422）",
											value = "{\"data\":{\"message\":\"profit_conf 必须为 JSON 字符串\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-conf-invalid",
											summary = "profit_conf 结构/字段非法（包装 422）",
											value = "{\"data\":{\"message\":\"导购分润配置错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-not-exist",
											summary = "条目 SKU 不存在（包装 422）",
											value = "{\"data\":{\"message\":\"商品不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-profit-type",
											summary = "profit_type 非 0/1/2（包装 422）",
											value = "{\"data\":{\"message\":\"分润类型错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-company-missing",
											summary = "JWT company_id 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.profit.save】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失 → UnauthorizedException，类级 unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.profit.save")
	@PostMapping(value = "/profit/save", name = "导购分润保存")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveGoodsProfit(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		itemsProfitSaveService.save(companyId, body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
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
