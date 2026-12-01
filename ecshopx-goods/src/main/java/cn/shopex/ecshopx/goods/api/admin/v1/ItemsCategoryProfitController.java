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
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategoryProfitSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategoryProfitSaveBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsCategoryProfitSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.service.ItemsCategoryProfitSaveService;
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
@Tag(name = "管理端-类目分润", description = "商品类目导购分润配置保存（goods category profit）")
@RestController("goodsAdminV1ItemsCategoryProfit")
@RequestMapping("/api/v1/goods")
public class ItemsCategoryProfitController {

	private final ItemsCategoryProfitSaveService itemsCategoryProfitSaveService;

	public ItemsCategoryProfitController(ItemsCategoryProfitSaveService itemsCategoryProfitSaveService) {
		this.itemsCategoryProfitSaveService = itemsCategoryProfitSaveService;
	}

	@Operation(
			summary = "类目分润保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」（类级 unauthorized=true → **真实 HTTP 401 包装信封** "
							+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}）；"
							+ "company_id 缺失/非数字 → BadRequest「company_id 缺失或无效」（类级 DINGO_422 → HTTP 仍 200 + data.status_code=422）。"
							+ "请求体 @FlexibleBody Map（required，操作级 requestBody 声明，参数 hidden；体缺失 → 200+422「请求体不能为空」）：JSON body 或 form 双通道。"
							+ "profit_conf 须为 **JSON 字符串**（非字符串 → 200+422「profit_conf 必须为 JSON 字符串」；空/解析失败/非对象 → 「导购分润配置错误」）；"
							+ "内层 profit_conf_profit/profit_conf_popularize_profit 必填（数字或数字串，缺失/非法 → 「导购分润配置错误」）；"
							+ "category_id null/非数字按 0，≤0 → 「主类目id不存在」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用（事务）：DELETE 旧配置 + INSERT items_category_profit（profit_type=\"1\"，profit_conf 存 {profit,popularize_profit}）"
							+ "+ UPDATE 该类目商品 popularize 分润比例（popularize_profit/100，4 位小数 HALF_UP）；insert≠1 → 200+422「保存商品分类导购分润配置失败」。"
							+ "@Activated(goods.category.profit.save) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "goods.category.profit.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "类目分润保存入参（@FlexibleBody；profit_conf JSON 字符串与 category_id 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsCategoryProfitSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"category_id\":1,"
																			+ "\"profit_conf\":\"{\\\"profit_conf_profit\\\":\\\"10\\\",\\\"profit_conf_popularize_profit\\\":\\\"5\\\"}\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请求体不能为空 / company_id 缺失或无效 /"
								+ " profit_conf 必须为 JSON 字符串 / 导购分润配置错误 / 主类目id不存在 / 保存商品分类导购分润配置失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsCategoryProfitSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													GoodsCategoryProfitSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-conf",
											summary = "分润配置非法（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"导购分润配置错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-category",
											summary = "主类目 ID 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"主类目id不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.category.profit.save】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.category.profit.save")
	@PostMapping(value = "/category/profit/save", name = "类目分润保存")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveItemsCategoryProfit(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		itemsCategoryProfitSaveService.save(companyId, body);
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
