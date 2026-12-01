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
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.ValuePresence;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsJushuitanInventoryQueryActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsJushuitanInventoryQueryBodyDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsJushuitanInventoryQuerySuccessDoc;
import cn.shopex.ecshopx.goods.service.jushuitan.JushuitanQueryInventoryOrchestratorService;
import cn.shopex.ecshopx.goods.service.jushuitan.JushuitanUploadItemsOrchestratorService;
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
@Tag(name = "管理端-聚水潭", description = "聚水潭 ERP 商品上传与库存查询（goods jushuitan）")
@RestController("goodsAdminV1Jushuitan")
@RequestMapping("/api/v1/goods")
public class JushuitanController {

	private final JushuitanUploadItemsOrchestratorService jushuitanUploadItemsOrchestratorService;
	private final JushuitanQueryInventoryOrchestratorService jushuitanQueryInventoryOrchestratorService;

	public JushuitanController(
			JushuitanUploadItemsOrchestratorService jushuitanUploadItemsOrchestratorService,
			JushuitanQueryInventoryOrchestratorService jushuitanQueryInventoryOrchestratorService) {
		this.jushuitanUploadItemsOrchestratorService = jushuitanUploadItemsOrchestratorService;
		this.jushuitanQueryInventoryOrchestratorService = jushuitanQueryInventoryOrchestratorService;
	}

	@Activated(routeAlias = "goods.jishuitan.items.upload")
	@PostMapping(value = "/upload/items", name = "聚水潭上传商品")
	public ResponseEntity<Map<String, Object>> uploadItems(
			HttpServletRequest request,
			@RequestParam(value = "distributor_id", required = false) Integer distributorIdParam,
			@FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = AdminGoodsUploadRequestMerge.readRequiredLong(ud, "company_id");
		Object opTypeObj = ud.get("operator_type");
		String operatorType = opTypeObj != null ? opTypeObj.toString() : "";

		long distributorId = 0L;
		if (operatorType != null && "distributor".equalsIgnoreCase(operatorType.trim())) {
			String q = request.getParameter("distributor_id");
			if (StringUtils.hasText(q)) {
				try {
					distributorId = Long.parseLong(q.trim());
				} catch (NumberFormatException e) {
					distributorId = 0L;
				}
			} else if (body != null && body.get("distributor_id") != null) {
				try {
					distributorId = Long.parseLong(body.get("distributor_id").toString().trim());
				} catch (NumberFormatException e) {
					distributorId = 0L;
				}
			} else if (distributorIdParam != null && distributorIdParam > 0) {
				distributorId = distributorIdParam.longValue();
			}
		}

		Map<String, Object> merged = AdminGoodsUploadRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		String itemType = "normal";
		if (body != null && body.get("item_type") != null && StringUtils.hasText(body.get("item_type").toString())) {
			itemType = body.get("item_type").toString().trim();
		}

		jushuitanUploadItemsOrchestratorService.run(request, companyId, operatorType, distributorId, merged, itemType);
		return ResponseEntity.ok(Map.of("data", Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "聚水潭库存",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失或 company_id 缺失/非数字"
							+ "（AdminGoodsUploadRequestMerge.readRequiredLong 抛 UnauthorizedException「未登录」），类级 @DingoResponse(unauthorized=true) → "
							+ "真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：application/json 时 query + body 合并（body 覆盖同名键），"
							+ "非 JSON 有 body 取 body、无 body 取 query；Activated 选店 distributor_id 注入 merged（本端点不读取）。"
							+ "item_id 可选：有效值（ValuePresence：非 null/空串/\"0\"/数值 0/false/空集合）→ 仅查该 SKU；无效 → 回落 query item_id（trim）；"
							+ "非数字 → 真实 500（NumberFormatException）；缺省 → 全公司 item_type=normal + audit_status=approved 商品。"
							+ "**成功非标准 ApiResult：固定 {\"data\":{\"status\":true}}（无 code/msg 键）**——异步受理，按 100/页 item_id 倒序逐页派发"
							+ " InventoryQueryFromJushuitan 任务（聚水潭开放平台库存查询），不同步返回库存结果；无匹配商品亦 true。"
							+ "本端点自身逻辑不抛 BadRequest/Resource，**无包装 422 形态**；@Activated(goods.jushuitan.inventory.query) 失败 → "
							+ "GoodsAdminV1ExceptionAdvice 包装 HTTP 200 {data:{message,status_code:500,code}}"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "副作用：只读选品 + 异步任务派发；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "goods.jushuitan.inventory.query",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "聚水潭库存查询入参（@FlexibleBody；item_id 可选；JSON 时同名 query 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsJushuitanInventoryQueryBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "single-sku",
														summary = "单 SKU 库存查询",
														value = "{\"item_id\":101}"),
												@ExampleObject(
														name = "all-items",
														summary = "全公司已审核普通商品（缺省 item_id）",
														value = "{}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：受理成功 → 固定 {data:{status:true}}（无 code/msg）；@Activated 失败（GoodsAdminV1ExceptionAdvice）→ {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsJushuitanInventoryQuerySuccessDoc.class,
													GoodsJushuitanInventoryQueryActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "异步任务已派发",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【goods.jushuitan.inventory.query】\","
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；item_id 非数字（NumberFormatException）等未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "goods.jushuitan.inventory.query")
	@PostMapping(value = "/query/inventory", name = "聚水潭库存")
	public ResponseEntity<Map<String, Object>> queryInventory(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = AdminGoodsUploadRequestMerge.readRequiredLong(ud, "company_id");
		Map<String, Object> merged = AdminGoodsUploadRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		Object itemIdRaw = merged.get("item_id");
		if (!ValuePresence.hasEffectiveValue(itemIdRaw)) {
			String qp = request.getParameter("item_id");
			if (StringUtils.hasText(qp)) {
				merged.put("item_id", qp.trim());
			}
		}
		jushuitanQueryInventoryOrchestratorService.run(companyId, merged, request);
		return ResponseEntity.ok(Map.of("data", Map.of("status", Boolean.TRUE)));
	}
}
