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

package cn.shopex.ecshopx.supplier.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.supplier.service.SupplierItemBatchReviewService;
import cn.shopex.ecshopx.supplier.service.SupplierItemBatchSyncToPoolService;
import cn.shopex.ecshopx.supplier.service.SupplierItemBatchSyncToShopService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierBatchReviewBodyDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierBatchReviewBizFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierBatchReviewActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierBatchSyncToPoolBodyDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierBatchSyncToPoolBizFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierBatchSyncToPoolActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierBatchSyncToShopBodyDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierBatchSyncToShopForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierBatchSyncToShopBizFailEnvelopeDoc;
import cn.shopex.ecshopx.supplier.api.admin.v1.doc.SupplierBatchSyncToShopActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-供应商商品", description = "供应商商品批量审核/同步商品池/同步店铺（supplier items）")
@RestController("supplierAdminV1SupplierItem")
@RequestMapping("/api/v1/supplier")
public class SupplierItemController {

	private final SupplierItemBatchReviewService supplierItemBatchReviewService;
	private final SupplierItemBatchSyncToPoolService supplierItemBatchSyncToPoolService;
	private final SupplierItemBatchSyncToShopService supplierItemBatchSyncToShopService;

	public SupplierItemController(
			SupplierItemBatchReviewService supplierItemBatchReviewService,
			SupplierItemBatchSyncToPoolService supplierItemBatchSyncToPoolService,
			SupplierItemBatchSyncToShopService supplierItemBatchSyncToShopService) {
		this.supplierItemBatchReviewService = supplierItemBatchReviewService;
		this.supplierItemBatchSyncToPoolService = supplierItemBatchSyncToPoolService;
		this.supplierItemBatchSyncToShopService = supplierItemBatchSyncToShopService;
	}

	@Operation(
			summary = "批量审核供应商商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**@FlexibleBody Map 读取 audit_status/item_ids/audit_reason**（body null → 422「请求体不能为空」）：au"
					+ "dit_status 仅 approved/rejected（否则 422「审核结果错误」）；item_ids 逗号分隔字符串（空白 → 422「请选择审核商品」；非整数段 →"
					+ " 422「item_ids 格式错误」）；rejected 时 audit_reason 必填（422「请输入拒绝原因」）。**成功直接返回已处理商品ID JSON 数组（无 "
					+ "ApiResult 包装）**。副作用：逐 ID 调 goods 模块 reviewGoods（**每 ID 独立 @Transactional**：校验归属（422「商品不存"
					+ "在或无权」）→ UPDATE supplier_items 审核字段（audit_status/audit_date=now/audit_reason）；**rejected "
					+ "时联动重置已同步平台/店铺商品池副本审核状态为 rejected**）；**循环无整体事务——失败前已审核的 ID 不回滚（实现如此）**。POST 触发 @ShopLog。@"
					+ "Activated(supplier.batch_review_items) 失败 → HTTP 200 + data.status_code=500 + data.code（"
					+ "400500/400002/42014）。",
			operationId = "supplier.batch_review_items",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SupplierBatchReviewBodyDoc.class),
											examples =
													@ExampleObject(
															name = "review-body",
															summary = "批量审核通过两个商品",
													value =
													"{\"audit_status\":\"approved\",\"item_ids\":\"101,102\",\"audit_reason\":\"\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**已处理商品ID JSON 数组（无 ApiResult 包装）**。"
								+ "业务/参数失败：Dingo data.status_code=422（文案清单见 SupplierBatchReviewBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierBatchReviewBizFailEnvelopeDoc.class,
													SupplierBatchReviewActivatedFailEnvelopeDoc.class
												}),
								array = @ArraySchema(schema = @Schema(type = "integer", format = "int64")),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已处理ID数组",
													value =
													"[101,102]"),
									@ExampleObject(
											name = "fail-status",
											summary = "audit_status 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"审核结果错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "商品不存在/跨公司（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品不存在或无权\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【supplier.batch_review_items】\",\"status_code\":500,\"co"
													+ "de\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierAuthFailDingoEnvelopeDoc.class,
													SupplierAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（单 ID 事务回滚后）未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "supplier.batch_review_items")
	@PostMapping(value = "/batch_review_items", name = "批量审核供应商商品")
	public ResponseEntity<List<Long>> batchReviewItems(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		if (body == null) {
			throw new BadRequestException("请求体不能为空");
		}
		Object raw = httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		List<Long> out = supplierItemBatchReviewService.batchReviewItems(companyId, body);
		return ResponseEntity.ok(out);
	}

	@Operation(
			summary = "批量同步供应商商品到商品池",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**@FlexibleBody Map 仅读取 item_ids**（逗号分隔字符串；body null → 422「请求体不能为空」；空白/全空段 → 422「请选择需要同步"
					+ "的商品」；非整数段 → 422「item_ids 格式错误」；**去重保序逐 ID 执行**）。**成功直接返回已处理商品ID JSON 数组（无 ApiResult 包装）*"
					+ "*。副作用：逐 ID 调 goods 模块 syncToPool（**每 ID 独立 @Transactional**）：归属校验（422「商品不存在或无权」）→ **仅 au"
					+ "dit_status=approved 可同步**（422「仅审核通过的商品可同步到商品池」）→ 按供应商 SKU 全量 UPSERT 平台商品池 items（distribu"
					+ "tor_id=0；既有副本按 supplier_item_id/item_bn 匹配更新并保留销售价及普通库存；缺失新建并初始化价格与库存；同步规格/规格图片，解析失败 → 422 各文案）；**循环无整体事务"
					+ "——失败前已同步的不回滚**。POST 触发 @ShopLog。@Activated(supplier.batch_sync_to_pool) 失败 → HTTP 200 + "
					+ "data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "supplier.batch_sync_to_pool",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SupplierBatchSyncToPoolBodyDoc.class),
											examples =
													@ExampleObject(
															name = "sync-body",
															summary = "同步两个已审核商品",
													value =
													"{\"item_ids\":\"101,102\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**已处理商品ID JSON 数组（无 ApiResult 包装，去重后顺序）**。"
								+ "业务/参数失败：Dingo data.status_code=422（文案清单见 SupplierBatchSyncToPoolBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierBatchSyncToPoolBizFailEnvelopeDoc.class,
													SupplierBatchSyncToPoolActivatedFailEnvelopeDoc.class
												}),
								array = @ArraySchema(schema = @Schema(type = "integer", format = "int64")),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已处理ID数组",
													value =
													"[101,102]"),
									@ExampleObject(
											name = "fail-approved",
											summary = "商品未审核通过（嵌入 422）",
											value = "{\"data\":{\"message\":\"仅审核通过的商品可同步到商品池\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-ids",
											summary = "item_ids 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择需要同步的商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【supplier.batch_sync_to_pool】\",\"status_code\":500,\"co"
													+ "de\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierAuthFailDingoEnvelopeDoc.class,
													SupplierAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（单 ID 事务回滚后）未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "supplier.batch_sync_to_pool")
	@PostMapping(value = "/batch_sync_to_pool", name = "批量同步供应商商品到商品池")
	public ResponseEntity<List<Long>> batchSyncToPool(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		if (body == null) {
			throw new BadRequestException("请求体不能为空");
		}
		Object raw = httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		List<Long> out = supplierItemBatchSyncToPoolService.batchSyncToPool(companyId, body);
		return ResponseEntity.ok(out);
	}

	@Operation(
			summary = "批量同步供应商商品到店铺",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id/distributor_id 缺失/空白/非数字/≤0 → 各自 42"
					+ "2）。**JWT operator_type 须为 distributor（忽略大小写）→ 否则 HTTP 200 {data:{message:仅店铺可同步供应商商品,sta"
					+ "tus_code:403}}**；公司产品模型须 platform → 否则 200 嵌入 403「仅 Platform 版店铺可同步供应商商品」。**@FlexibleBod"
					+ "y Map 仅读取 item_ids**（逗号分隔字符串；body null → 422「请求体不能为空」；空白 → 422「请选择需要同步的商品」；非整数段 → 422「it"
					+ "em_ids 格式错误」；去重保序逐 ID 执行）。**成功直接返回已处理商品ID JSON 数组（无 ApiResult 包装）**。副作用：逐 ID 调 goods 模块 "
					+ "syncToShop（**每 ID 独立 @Transactional**）：归属校验 → 仅 approved 可同步 → 按供应商 SKU UPSERT 当前店铺 item"
					+ "s（distributor_id=JWT 店铺；同步规格/图片/库存）；**循环无整体事务**。POST 触发 @ShopLog。@Activated(supplier.bat"
					+ "ch_sync_to_shop) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "supplier.batch_sync_to_shop",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SupplierBatchSyncToShopBodyDoc.class),
											examples =
													@ExampleObject(
															name = "sync-body",
															summary = "店铺操作员同步两个已审核商品",
													value =
													"{\"item_ids\":\"101,102\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**已处理商品ID JSON 数组（无 ApiResult 包装，去重后顺序）**。"
								+ "权限失败：data.status_code=403（operator_type/产品模型）；"
								+ "业务/参数失败：data.status_code=422（文案清单见 SupplierBatchSyncToShopBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierBatchSyncToShopForbiddenEnvelopeDoc.class,
													SupplierBatchSyncToShopBizFailEnvelopeDoc.class,
													SupplierBatchSyncToShopActivatedFailEnvelopeDoc.class
												}),
								array = @ArraySchema(schema = @Schema(type = "integer", format = "int64")),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已处理ID数组",
													value =
													"[101,102]"),
									@ExampleObject(
											name = "fail-operatortype",
											summary = "非店铺操作员（嵌入 403）",
											value = "{\"data\":{\"message\":\"仅店铺可同步供应商商品\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-approved",
											summary = "商品未审核通过（嵌入 422）",
											value = "{\"data\":{\"message\":\"仅审核通过的商品可同步到店铺\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【supplier.batch_sync_to_shop】\",\"status_code\":500,\"co"
													+ "de\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SupplierAuthFailDingoEnvelopeDoc.class,
													SupplierAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。"
								+ "**业务层店铺/产品模型限制走 200 嵌入 403（见 200 示例），非本形态**。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（单 ID 事务回滚后）未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SupplierServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "supplier.batch_sync_to_shop")
	@PostMapping(value = "/batch_sync_to_shop", name = "批量同步供应商商品到店铺")
	public ResponseEntity<List<Long>> batchSyncToShop(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		if (body == null) {
			throw new BadRequestException("请求体不能为空");
		}
		Object raw = httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		long distributorId = parsePositiveLongClaim(jwt, "distributor_id", "distributor_id 无效");
		List<Long> out = supplierItemBatchSyncToShopService.batchSyncToShop(companyId, distributorId, jwt, body);
		return ResponseEntity.ok(out);
	}

	private static Map<String, Object> toStringKeyMap(Map<?, ?> m) {
		Map<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : m.entrySet()) {
			out.put(String.valueOf(e.getKey()), e.getValue());
		}
		return out;
	}

	private static long parsePositiveLongClaim(Map<String, Object> jwt, String key, String invalidMsg) {
		Object cid = jwt.get(key);
		if (cid == null) {
			throw new BadRequestException(invalidMsg);
		}
		long result;
		if (cid instanceof Number n) {
			result = n.longValue();
		} else if (cid instanceof String s) {
			if (!StringUtils.hasText(s)) {
				throw new BadRequestException(invalidMsg);
			}
			try {
				result = Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(invalidMsg);
			}
		} else {
			try {
				result = Long.parseLong(String.valueOf(cid).trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(invalidMsg);
			}
		}
		if (result <= 0L) {
			throw new BadRequestException(invalidMsg);
		}
		return result;
	}
}
