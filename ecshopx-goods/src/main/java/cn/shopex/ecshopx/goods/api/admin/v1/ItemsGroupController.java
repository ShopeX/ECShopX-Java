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
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsGroupItemsGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsGroupItemsGetPlainFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsGroupItemsGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.service.ItemsGroupGetGroupItemsService;
import cn.shopex.ecshopx.goods.service.ItemsGroupSaveGroupItemService;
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
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false
)
@AdminAuth
@ShopLog
@Tag(name = "管理端-商品分组", description = "商品分组保存与分组商品查询（goods items group）")
@RestController("goodsAdminV1ItemsGroup")
@RequestMapping("/api/v1/goods")
public class ItemsGroupController {

	private final ItemsGroupSaveGroupItemService itemsGroupSaveGroupItemService;
	private final ItemsGroupGetGroupItemsService itemsGroupGetGroupItemsService;

	public ItemsGroupController(
			ItemsGroupSaveGroupItemService itemsGroupSaveGroupItemService,
			ItemsGroupGetGroupItemsService itemsGroupGetGroupItemsService) {
		this.itemsGroupSaveGroupItemService = itemsGroupSaveGroupItemService;
		this.itemsGroupGetGroupItemsService = itemsGroupGetGroupItemsService;
	}

	@Activated(routeAlias = "goods.items.save_group_item")
	@PostMapping(value = "/save_group_item", name = "保存分组商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveGroupItem(HttpServletRequest request,
			@FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = AdminGoodsUploadRequestMerge.readRequiredLong(ud, "company_id");
		Map<String, Object> merged = AdminGoodsUploadRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> itemsGroup = itemsGroupSaveGroupItemService.saveGroupItem(companyId, merged);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("items_group", itemsGroup);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<?> handleBadRequest(BadRequestException ex) {
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
		return dingo422(ex.getMessage(), ex.getFieldErrors(), statusCode);
	}

	private static ResponseEntity<?> dingo422(String message, Map<String, List<String>> errors, int statusCode) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		data.put("status_code", statusCode);
		if (errors != null && !errors.isEmpty()) {
			data.put("errors", errors);
		}
		return ResponseEntity.ok(Map.of("data", data));
	}

	@Operation(
			summary = "查询分组商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "方法内 JWT 属性缺失 → UnauthorizedException「未登录」（类级 unauthorized=true → **真实 HTTP 401 包装信封** 401001）；"
							+ "company_id 缺失/非数字 → BadRequest「company_id 缺失或无效」（**控制器本地 @ExceptionHandler 接管** → HTTP 仍 200 + data.status_code=422，"
							+ "有 fieldErrors 时展开 errors 键；本路径无 fieldErrors）。"
							+ "group_id/page/pageSize 为绑定数值参数：非数字 → MethodArgumentTypeMismatch → **真实 400 plain**「参数类型错误: {name}」。"
							+ "分页静默钳制：page=max(1,page)；pageSize=min(max(1,pageSize),200)（缺省 100），不报分页错误。"
							+ "查询 items_group_rel_item：group_id + company_id 双过滤（ECX-10946 公司隔离），id 倒序；group_id 缺失/无关联/跨公司 → 空数组。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{goods_id:[Long,...]}}**。只读，无写库。"
							+ "@Activated(goods.items.get_group_items) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "goods.items.get_group_items")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={goods_id:[...]}（Long 数组，id 倒序，无关联恒 []）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（company_id 缺失或无效，本地处理器）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsGroupItemsGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													GoodsGroupItemsGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有命中",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"goods_id\":[11,12]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "group_id 缺失/无关联",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"goods_id\":[]}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company_id 缺失（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"company_id 缺失或无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.items.get_group_items】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（参数绑定类型错误，无 Dingo 包装）：标准 ApiResult（无 data）——参数类型错误: group_id / 参数类型错误: page / 参数类型错误: pageSize。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsGroupItemsGetPlainFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-type",
												value = "{\"code\":400,\"msg\":\"参数类型错误: group_id\"}"))),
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
	@Activated(routeAlias = "goods.items.get_group_items")
	@GetMapping(value = "/get_group_items", name = "查询分组商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> getGroupItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "分组 ID（可选；缺失/无关联/跨公司 → 空数组；非数字 → 真实 400「参数类型错误: group_id」）",
					required = false, example = "1")
					@RequestParam(value = "group_id", required = false) Long groupId,
			@Parameter(description = "页码（可选，缺省 1；静默钳制 ≥1；非数字 → 真实 400「参数类型错误: page」）", required = false, example = "1")
					@RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@Parameter(description = "每页条数（可选，缺省 100；静默钳制 1..200；非数字 → 真实 400「参数类型错误: pageSize」）",
					required = false, example = "100")
					@RequestParam(value = "pageSize", required = false, defaultValue = "100") int pageSize) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = AdminGoodsUploadRequestMerge.readRequiredLong(ud, "company_id");
		int p = Math.max(1, page);
		int ps = Math.min(Math.max(1, pageSize), 200);
		List<Long> goodsIds = itemsGroupGetGroupItemsService.listGoodsIdsByGroupId(companyId, groupId, p, ps);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("goods_id", goodsIds);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
