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

package cn.shopex.ecshopx.companys.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.auth.DualJwtSupport;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.operatorcart.OperatorCartCouponPreviewFacade;
import cn.shopex.ecshopx.common.operatorcart.OperatorCartDataListFacade;
import cn.shopex.ecshopx.common.operatorcart.OperatorCartFastBuyFacade;
import cn.shopex.ecshopx.common.operatorcart.OperatorCartPointPreviewFacade;
import cn.shopex.ecshopx.common.operatorcart.OperatorCartScanBarcodeFacade;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartAddDataService;
import cn.shopex.ecshopx.companys.service.operatorcart.OperatorCartDeleteDataService;
import cn.shopex.ecshopx.companys.web.CompanysAdminRequestMerge;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCartAddActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCartAddBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCartAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCartDelActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCartDelBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCartDelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理端-操作员购物车", description = "管理员（店务/POS）购物车新增、更新、删除、列表、扫码加购与立即购买")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@RestController("companysAdminV1OperatorCart")
@RequestMapping("/api/v1/operator")
public class OperatorCartController {

	private final OperatorCartAddDataService operatorCartAddDataService;
	private final OperatorCartScanBarcodeFacade scanBarcodeFacade;
	private final OperatorCartDataListFacade operatorCartDataListFacade;
	private final OperatorCartDeleteDataService operatorCartDeleteDataService;
	private final OperatorCartFastBuyFacade operatorCartFastBuyFacade;
	private final OperatorCartCouponPreviewFacade operatorCartCouponPreviewFacade;
	private final OperatorCartPointPreviewFacade operatorCartPointPreviewFacade;

	public OperatorCartController(OperatorCartAddDataService operatorCartAddDataService,
			OperatorCartScanBarcodeFacade scanBarcodeFacade, OperatorCartDataListFacade operatorCartDataListFacade,
			OperatorCartDeleteDataService operatorCartDeleteDataService,
			OperatorCartFastBuyFacade operatorCartFastBuyFacade,
			OperatorCartCouponPreviewFacade operatorCartCouponPreviewFacade,
			OperatorCartPointPreviewFacade operatorCartPointPreviewFacade) {
		this.operatorCartAddDataService = operatorCartAddDataService;
		this.scanBarcodeFacade = scanBarcodeFacade;
		this.operatorCartDataListFacade = operatorCartDataListFacade;
		this.operatorCartDeleteDataService = operatorCartDeleteDataService;
		this.operatorCartFastBuyFacade = operatorCartFastBuyFacade;
		this.operatorCartCouponPreviewFacade = operatorCartCouponPreviewFacade;
		this.operatorCartPointPreviewFacade = operatorCartPointPreviewFacade;
	}

	@Activated(routeAlias = "companys.operator.cartdata.scanadd")
	@PostMapping(value = "/scancodeAddcart", name = "扫条形码加入购物车")
	public ResponseEntity<ApiResult<Object>> scanCodeSales(HttpServletRequest request,
			@FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		long distributorId = longVal(input.get("distributor_id"), 0L);
		String barcodeStr = normalizeOperatorScanBarcode(input.get("barcode"));
		long itemId = scanBarcodeFacade.resolveItemIdForOperatorScan(companyId, distributorId, barcodeStr);
		Map<String, Object> columnMap = operatorCartAddDataService.addCartData(companyId, operatorId, distributorId,
				itemId, 1L, true, true, true, true);
		if (columnMap.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(columnMap));
	}

	@Activated(routeAlias = "companys.operator.cartdata.fastbuyadd")
	@PostMapping(value = "/cartfastbuyadd", name = "店务立即购买（云仓分桶）")
	public ResponseEntity<ApiResult<Object>> cartFastBuyAdd(HttpServletRequest request,
			@FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		long itemId = longVal(input.get("item_id"), 0L);
		long num = longVal(input.get("num"), 0L);
		long distributorId = longVal(input.get("distributor_id"), 0L);
		boolean accumulate = parseIsAccumulate(input.get("is_accumulate"));
		Map<String, Object> columnMap =
				operatorCartFastBuyFacade.addFastBuyCartData(
						companyId, operatorId, distributorId, itemId, num, accumulate);
		return ResponseEntity.ok(ApiResult.ok(columnMap));
	}

	@Operation(
			summary = "管理员购物车新增",
			description =
					"鉴权面 admin（类级 @AdminAuth，分组默认 AdminBearer）：Operator JWT 或 POS JWT"
							+ "（本路径在 PosJwtPathWhitelist 白名单，POS 由 PosJwtAuthenticationFilter 预鉴权；"
							+ "双 token 并存时 DualJwtSupport 取 POS 优先）。"
							+ " company_id 与 acting operator_id 取自 JWT（POS 用 pos_store_account_id，回退 id），"
							+ "缺失/≤0 → 401（固定英文句 + code=401001）。"
							+ " 入参 5 键：item_id/distributor_id 键必填（containsKey 判定），num/is_checked/is_accumulate 可选；"
							+ "query 与 JSON body 双通道合并，同名键 body 覆盖 query。"
							+ " @FlexibleBody required=false：空体/非法 JSON/非对象根静默忽略，仅 query 生效（query 空值被过滤）；"
							+ "非 JSON 通道（form/multipart/无体）参数经 FlexibleHttpServletParameterMap 归一（trim、空值保留），"
							+ "distributor_id 缺键时可由 @Activated 店铺上下文回填（仅 distributor 账号已选店铺）。"
							+ " num>0：无行 INSERT、有行按 is_accumulate 累加或覆盖并 UPDATE；"
							+ "num≤0：命中已有行 DELETE 并返回 data=[]，无行报「加入购物车的数据有误」。"
							+ " 库存按店铺/平台池可售口径（items + distributor_items + 物流库存），不足报「库存不足」；"
							+ "special_type 取 items.special_type（空白归 normal）。"
							+ " 失败信封：参数/业务失败均 HTTP 200 + data.message/data.status_code=422"
							+ "（CompanysAdminV1ExceptionAdvice 优先于全局 DINGO_422）；"
							+ "@Activated 激活/菜单权限失败 HTTP 200 + data.status_code=500 + data.code"
							+ "（400500/400002/42014）；POS 会话跳过 @Activated 校验。"
							+ " 副作用（@Transactional）：INSERT/UPDATE/DELETE companys_operator_cart；无异步/第三方调用。",
			operationId = "companys.operator.cartdata.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description =
									"购物车新增请求体（5 键；可整体省略改走 query；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorCartAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "add-general",
															summary = "平台池加购 2 件（默认勾选、累加）",
															value =
																	"{\"item_id\":1001,\"distributor_id\":0,\"num\":2,"
																			+ "\"is_checked\":true,\"is_accumulate\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data=购物车行恒 8 键"
								+ "（cart_id/company_id/distributor_id/operator_id/item_id/num/is_checked/special_type）"
								+ "或 num≤0 删除分支的空数组 []。"
								+ "业务/参数失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（店铺信息有误 / 购物车商品有误 / 商品不存在 / 无效商品 / 库存不足 /"
								+ " 加入购物车的数据有误 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + data.code"
								+ "（您没有操作权限【companys.operator.cartdata.add】400500 / 未激活・未激活或者被禁止登入・"
								+ "权限信息有误・您没有权限管理此店铺 400002 / 帐号没有绑定角色，请联系管理员添加 42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorCartAddSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													CompanysOperatorCartAddActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增/更新成功（data 恒 8 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"cart_id\":10,"
															+ "\"company_id\":100,\"distributor_id\":0,\"operator_id\":1,"
															+ "\"item_id\":1001,\"num\":2,\"is_checked\":true,"
															+ "\"special_type\":\"normal\"}}"),
									@ExampleObject(
											name = "success-deleted",
											summary = "num≤0 命中已有行：删除该行，data=[]",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-no-distributor",
											summary = "distributor_id 键缺失（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"店铺信息有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-item",
											summary = "item_id 键缺失",
											value = "{\"data\":{\"message\":\"购物车商品有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-item-not-found",
											summary = "item_id 为 0/不存在/非数值归 0",
											value = "{\"data\":{\"message\":\"商品不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-invalid-item",
											summary = "商品不属于该店铺",
											value = "{\"data\":{\"message\":\"无效商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-store",
											summary = "num 大于可售库存",
											value = "{\"data\":{\"message\":\"库存不足\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-bad-num",
											summary = "num≤0 且无已有行",
											value =
													"{\"data\":{\"message\":\"加入购物车的数据有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-updated-zero",
											summary = "并发下 UPDATE 命中 0 行",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated-permission",
											summary = "@Activated 菜单权限失败（HTTP 200，status_code=500 + code=400500）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【companys.operator.cartdata.add】\","
															+ "\"code\":400500,\"status_code\":500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id/acting operator_id 时经 unauthorized=true 包装为固定英文句 + code=401001。",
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
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"鉴权拦截器会话/激活校验失败（AdminAuthInterceptor 捕获 enrichment/checkUserAuth 的"
								+ " ResourceException → ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"登录验证错误\"}"))),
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
	@Activated(routeAlias = "companys.operator.cartdata.add")
	@PostMapping(value = "/cartdataadd", name = "管理员购物车新增")
	public ResponseEntity<ApiResult<Object>> cartDataAdd(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		boolean itemIdPresent = input.containsKey("item_id");
		boolean distributorIdPresent = input.containsKey("distributor_id");
		long itemId = longVal(input.get("item_id"), 0L);
		long num = longVal(input.get("num"), 0L);
		long distributorId = longVal(input.get("distributor_id"), 0L);
		boolean isChecked = parseIsChecked(input.get("is_checked"));
		boolean accumulate = parseIsAccumulate(input.get("is_accumulate"));
		Map<String, Object> columnMap =
				operatorCartAddDataService.addCartData(companyId, operatorId, distributorId, itemId, num, isChecked,
						accumulate, itemIdPresent, distributorIdPresent);
		if (columnMap.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(columnMap));
	}

	@Activated(routeAlias = "companys.operator.cartdata.update")
	@PostMapping(value = "/cartdataupdate", name = "管理员购物车更新")
	public ResponseEntity<ApiResult<Object>> updateCartData(HttpServletRequest request,
			@FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		boolean itemIdPresent = input.containsKey("item_id");
		long cartId = longVal(input.get("cart_id"), 0L);
		long itemId = longVal(input.get("item_id"), 0L);
		long num = longVal(input.get("num"), 0L);
		long distributorId = longVal(input.get("distributor_id"), 0L);
		boolean isChecked = parseIsChecked(input.get("is_checked"));
		Map<String, Object> columnMap = operatorCartAddDataService.updateCartData(companyId, operatorId, distributorId,
				cartId, itemId, num, isChecked, itemIdPresent, true);
		return ResponseEntity.ok(ApiResult.ok(columnMap));
	}

	@Activated(routeAlias = "companys.operator.cartdata.list")
	@GetMapping(value = "/cartdatalist", name = "获取管理员购物车")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCartDataList(HttpServletRequest request,
			@RequestParam(value = "user_id", required = false, defaultValue = "0") String userIdRaw,
			@RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw,
			@RequestParam(value = "coupon_discount", required = false, defaultValue = "") String couponDiscount,
			@RequestParam(value = "point_use", required = false, defaultValue = "0") String pointUseRaw) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		long distributorId = longVal(distributorIdRaw, 0L);
		long targetUserId = longVal(userIdRaw, 0L);
		Map<String, Object> data = operatorCartDataListFacade.getCartDataList(companyId, operatorId, distributorId,
				targetUserId, request, false);
		// ECX-11082：POS 购物车券后预览，基于活动优惠后的行金额计算；不影响下单链路（meta 不含券字段）
		operatorCartCouponPreviewFacade.applyCouponPreview(companyId, operatorId, targetUserId, data, couponDiscount);
		// 积分抵扣预览：基数 = 券后应付；point_use>0 时店员输入积分，否则仅返回余额/上限/规则
		operatorCartPointPreviewFacade.applyPointPreview(companyId, targetUserId, data, (int) longVal(pointUseRaw, 0L));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "管理员购物车删除",
			description =
					"鉴权面 admin（类级 @AdminAuth，分组默认 AdminBearer）：Operator JWT 或 POS JWT"
							+ "（本路径命中 PosJwtPathWhitelist 的 /api/v1/operator/cartdata 前缀，"
							+ "POS 由 PosJwtAuthenticationFilter 预鉴权；双 token 并存时 DualJwtSupport 取 POS 优先）。"
							+ " company_id 与 acting operator_id 取自 JWT（POS 用 pos_store_account_id，回退 id），"
							+ "缺失/≤0 → 401（固定英文句 + code=401001）。"
							+ " 入参 2 键：cart_id/item_id 均可选过滤条件；query 与 JSON body 双通道合并，同名键 body 覆盖 query。"
							+ " @FlexibleBody required=false：空体/非法 JSON/非对象根静默忽略，仅 query 生效（query 空值被过滤）。"
							+ " 归一（nullableTruthyCartFilterLong）：缺失/null/Boolean（true 亦归 0）/空串/\"0\"/非数值/数值 0"
							+ " → 不追加该维度条件；Number 取 longValue（小数截断）或数字字符串 trim 后解析为 long。"
							+ " 两条件同时给出时 AND；均缺省 → 清空当前操作员全部购物车行。"
							+ " 删除始终限定 JWT company_id+operator_id，不命中其他操作员/租户的行；"
							+ "命中 0 行仍返回成功 data.status=true，本方法无 422 业务失败路径。"
							+ " 失败信封：@Activated 激活/菜单权限失败 HTTP 200 + data.status_code=500 + data.code"
							+ "（400500/400002/42014）；POS 会话跳过 @Activated 校验；"
							+ "staff 账号 query distributor_id>0 越权店铺 → 您没有权限管理此店铺 400002"
							+ "（中间件层读取 request 参数，与本方法是否读取该键无关）。"
							+ " 副作用：DELETE companys_operator_cart（单条 SQL，无 @Transactional）；无异步/第三方调用。",
			operationId = "companys.operator.cartdata.del",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description =
									"购物车删除请求体（2 键均可选；可整体省略改走 query；两键均缺省=清空当前操作员购物车）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorCartDelBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "del-by-cart-id",
														summary = "按购物车行 ID 删除单行",
														value = "{\"cart_id\":10}"),
												@ExampleObject(
														name = "del-by-item-id",
														summary = "按货品 ID 删除该操作员购物车中该货品行",
														value = "{\"item_id\":1001}"),
												@ExampleObject(
														name = "del-all",
														summary = "两键均缺省：清空当前操作员全部购物车行",
														value = "{}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true"
								+ "（命中 0 行亦返回 true）。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + data.code"
								+ "（您没有操作权限【companys.operator.cartdata.del】400500 / 未激活・未激活或者被禁止登入・"
								+ "权限信息有误・您没有权限管理此店铺 400002 / 帐号没有绑定角色，请联系管理员添加 42014）；"
								+ "POS 会话跳过 @Activated 校验。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorCartDelSuccessEnvelopeDoc.class,
													CompanysOperatorCartDelActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data 恒 1 键 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-activated-permission",
											summary = "@Activated 菜单权限失败（HTTP 200，status_code=500 + code=400500）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【companys.operator.cartdata.del】\","
															+ "\"code\":400500,\"status_code\":500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id/acting operator_id 时经 unauthorized=true 包装为固定英文句 + code=401001。",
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
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "missing-company-claim",
											summary = "JWT 缺 company_id/acting operator_id（控制器包装，code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\","
															+ "\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"鉴权拦截器会话/激活校验失败（AdminAuthInterceptor 捕获 enrichment/checkUserAuth 的"
								+ " ResourceException → ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"登录验证错误\"}"))),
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
	@Activated(routeAlias = "companys.operator.cartdata.del")
	@DeleteMapping(value = "/cartdatadel", name = "管理员购物车删除")
	public ResponseEntity<ApiResult<Map<String, Object>>> delCartData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> input = CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		Long cartF = nullableTruthyCartFilterLong(input.get("cart_id"));
		Long itemF = nullableTruthyCartFilterLong(input.get("item_id"));
		operatorCartDeleteDataService.delCartData(companyId, operatorId, cartF, itemF);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	/** 条码缺省为 {@code "0"}；数字转为 long 的十进制字符串。 */
	private static String normalizeOperatorScanBarcode(Object o) {
		if (o == null) {
			return "0";
		}
		if (o instanceof Number n) {
			return String.valueOf(n.longValue());
		}
		return o.toString().trim();
	}

	private static long longVal(Object o, long defaultVal) {
		if (o == null) {
			return defaultVal;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(o.toString().trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	/**
	 * 将可选的长整型过滤参数规范化：入参缺失、空串、数值 0 或无法解析为长整数时返回 null，表示不在该维度追加条件；否则返回解析后的 ID。
	 */
	private static Long nullableTruthyCartFilterLong(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Boolean b) {
			if (!b) {
				return null;
			}
			long vb = longVal(raw, 0L);
			return vb == 0L ? null : Long.valueOf(vb);
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (t.isEmpty() || "0".equals(t)) {
				return null;
			}
			long v;
			try {
				v = Long.parseLong(t);
			} catch (NumberFormatException e) {
				return null;
			}
			return v == 0L ? null : Long.valueOf(v);
		}
		if (raw instanceof Number n) {
			long v = n.longValue();
			return v == 0L ? null : Long.valueOf(v);
		}
		long v = longVal(raw, 0L);
		return v == 0L ? null : Long.valueOf(v);
	}

	/**
	 * 默认勾选；仅 false、不区分大小写的 {@code false}、{@code "0"} 为未勾选。
	 */
	private static boolean parseIsChecked(Object raw) {
		if (raw == null) {
			return true;
		}
		if (raw instanceof Boolean b) {
			return b;
		}
		String s = raw.toString().trim();
		if (s.isEmpty()) {
			return true;
		}
		if ("0".equals(s)) {
			return false;
		}
		return !"false".equalsIgnoreCase(s);
	}

	/**
	 * 默认累加；{@code false}、{@code "false"}、{@code "0"}、{@link Boolean#FALSE} 为覆盖数量。
	 */
	private static boolean parseIsAccumulate(Object raw) {
		if (raw == null) {
			return true;
		}
		if (raw instanceof Boolean b) {
			return b;
		}
		String s = raw.toString().trim();
		if ("false".equalsIgnoreCase(s) || "0".equals(s)) {
			return false;
		}
		return true;
	}
}
