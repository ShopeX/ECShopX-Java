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
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCartFastBuyAddActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCartFastBuyAddBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCartFastBuyAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCartListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCartListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCartUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCartUpdateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCartUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorScanAddCartActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorScanAddCartBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorScanAddCartSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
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

	@Operation(
			summary = "扫条形码加入购物车",
			description =
					"鉴权面 admin（类级 @AdminAuth，分组默认 AdminBearer）：Operator JWT 或 POS JWT"
							+ "（本路径为 PosJwtPathWhitelist 精确项 /api/v1/operator/scancodeAddcart；双 token 并存时 POS 优先）。"
							+ " company_id 与 acting operator_id 取自 JWT（POS 用 pos_store_account_id，回退 id），"
							+ "缺失/≤0 → 401（固定英文句 + code=401001）。"
							+ " 入参 2 键：distributor_id（弱类型 long 缺省 0）、barcode（归一 null→\"0\"/Number→long 串/其他 trim）；"
							+ "query 与 JSON body 双通道合并，同名键 body 覆盖 query。"
							+ " @FlexibleBody required=false：空体/非法 JSON/非对象根静默忽略，仅 query 生效。"
							+ " 条码解析：门店扩展码（items_barcode）→门店主条码（items.barcode）→平台池（distributor_id=0）回退；"
							+ "无匹配/空白报「商品找不到」，多匹配/非法 ID 报「商品数据异常」，并校验商品属本企业。"
							+ " 复用 addCartData（num=1、is_checked=true、accumulate=true、键存在恒 true）："
							+ "SKU 解析报「商品不存在」/「无效商品」，库存不足报「库存不足」，无行 INSERT、有行累加 UPDATE"
							+ "（命中 0 行报「未查询到更新数据」）；num=1 不会返回空数组。"
							+ " 成功 data 恒 8 键（cart_id/company_id/distributor_id/operator_id/item_id/num/is_checked/special_type）。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；@Activated 失败 HTTP 200 +"
							+ " data.status_code=500 + data.code（400500/400002/42014）；POS 会话跳过 @Activated。"
							+ " 副作用（@Transactional）：INSERT/UPDATE companys_operator_cart；读 items/items_barcode；无异步/第三方。",
			operationId = "companys.operator.cartdata.scanadd",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "扫码加购请求体（2 键；可整体省略改走 query；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorScanAddCartBodyDoc.class),
											examples =
													@ExampleObject(
															name = "scan-general",
															summary = "平台池扫条码加购 1 件",
															value = "{\"distributor_id\":0,\"barcode\":\"6901234567890\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 8 键购物车行。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（商品找不到 / 商品数据异常 / 商品不存在 / 无效商品 / 库存不足 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + data.code"
								+ "（您没有操作权限【companys.operator.cartdata.scanadd】400500 / 未激活・未激活或者被禁止登入・"
								+ "权限信息有误・您没有权限管理此店铺 400002 / 帐号没有绑定角色，请联系管理员添加 42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorScanAddCartSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													CompanysOperatorScanAddCartActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "扫码加购成功（data 恒 8 键，num=1）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"cart_id\":10,"
															+ "\"company_id\":100,\"distributor_id\":0,\"operator_id\":1,"
															+ "\"item_id\":1001,\"num\":1,\"is_checked\":true,"
															+ "\"special_type\":\"normal\"}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "条码无匹配/空白（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"商品找不到\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-data",
											summary = "条码多匹配/非法 ID",
											value = "{\"data\":{\"message\":\"商品数据异常\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-store",
											summary = "可售库存不足",
											value = "{\"data\":{\"message\":\"库存不足\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated-permission",
											summary = "@Activated 菜单权限失败（HTTP 200，status_code=500 + code=400500）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【companys.operator.cartdata.scanadd】\","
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
	@Activated(routeAlias = "companys.operator.cartdata.scanadd")
	@PostMapping(value = "/scancodeAddcart", name = "扫条形码加入购物车")
	public ResponseEntity<ApiResult<Object>> scanCodeSales(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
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

	@Operation(
			summary = "店务立即购买（云仓分桶）",
			description =
					"鉴权面 admin（类级 @AdminAuth，分组默认 AdminBearer）：Operator JWT 或 POS JWT"
							+ "（本路径命中 PosJwtPathWhitelist 的 /api/v1/operator/cart 前缀，"
							+ "POS 由 PosJwtAuthenticationFilter 预鉴权；双 token 并存时 DualJwtSupport 取 POS 优先）。"
							+ " company_id 与 acting operator_id 取自 JWT（POS 用 pos_store_account_id，回退 id），"
							+ "缺失/≤0 → 401（固定英文句 + code=401001）。"
							+ " 入参 4 键：item_id/num/distributor_id/is_accumulate，均无键存在校验（按值归一）；"
							+ "query 与 JSON body 双通道合并，同名键 body 覆盖 query。"
							+ " @FlexibleBody required=false：空体/非法 JSON/非对象根静默忽略，仅 query 生效（query 空值被过滤）；"
							+ "非 JSON 通道（form/multipart/无体）参数经 FlexibleHttpServletParameterMap 归一（trim、空值保留）。"
							+ " distributor_id 必须为有效店铺（不支持平台池 0）；无 is_checked 入参（桶内恒勾选）。"
							+ " 立即购买不落 companys_operator_cart：行写入 Redis 单桶"
							+ " shop_fastbuy:sha1(companyId:operatorId:distributorId)（TTL 600 秒），cart_id 恒 0；"
							+ "同货品且 is_accumulate=true 时 num 累加桶内原数量，不同货品直接覆盖整桶。"
							+ " 库存门禁：门店有库存（非 platform 模式、非总部发货、store>0）报"
							+ "「当前商品门店有库存，请从收银加购」；云仓（平台池）可售库存不足报「库存不足」；"
							+ "总部发货 SKU 豁免云仓开关，其余 SKU 店铺未开启云仓可购买报「该店铺未开启云仓可购买」。"
							+ " 失败信封：参数/业务失败均 HTTP 200 + data.message/data.status_code=422"
							+ "（CompanysAdminV1ExceptionAdvice 优先于全局 DINGO_422）；"
							+ "@Activated 激活/菜单权限失败 HTTP 200 + data.status_code=500 + data.code"
							+ "（400500/400002/42014）；POS 会话跳过 @Activated 校验。"
							+ " 副作用：Redis SET（TTL 600 秒）；无数据库写、无异步/第三方调用。",
			operationId = "companys.operator.cartdata.fastbuyadd",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description =
									"立即购买请求体（4 键；可整体省略改走 query；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorCartFastBuyAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "fastbuy-general",
															summary = "店铺 129 云仓加购 2 件（同货品累加）",
															value =
																	"{\"item_id\":1001,\"num\":2,\"distributor_id\":129,"
																			+ "\"is_accumulate\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data=立即购买桶行恒 8 键"
								+ "（company_id/operator_id/distributor_id/item_id/is_checked=true/special_type/num/cart_id=0）。"
								+ "业务/参数失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（店铺信息有误 / 购物车商品有误 / 购买数量有误 / 商品不存在 / 无效商品 / 无效店铺 /"
								+ " 该店铺未开启云仓可购买 / 当前商品门店有库存，请从收银加购 / 库存不足）。"
								+ "@Activated 失败：data.status_code=500 + data.code"
								+ "（您没有操作权限【companys.operator.cartdata.fastbuyadd】400500 / 未激活・未激活或者被禁止登入・"
								+ "权限信息有误・您没有权限管理此店铺 400002 / 帐号没有绑定角色，请联系管理员添加 42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorCartFastBuyAddSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													CompanysOperatorCartFastBuyAddActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "加购成功（data 恒 8 键，cart_id=0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":100,"
															+ "\"operator_id\":1,\"distributor_id\":129,\"item_id\":1001,"
															+ "\"is_checked\":true,\"special_type\":\"normal\",\"num\":2,"
															+ "\"cart_id\":0}}"),
									@ExampleObject(
											name = "fail-no-shop",
											summary = "distributor_id 缺失/0/非数值（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"店铺信息有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-item",
											summary = "item_id 缺失/0/非数值",
											value = "{\"data\":{\"message\":\"购物车商品有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-bad-num",
											summary = "num 缺失/≤0",
											value = "{\"data\":{\"message\":\"购买数量有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-item-not-found",
											summary = "商品不存在",
											value = "{\"data\":{\"message\":\"商品不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-invalid-item",
											summary = "商品不属于该店铺",
											value = "{\"data\":{\"message\":\"无效商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-invalid-shop",
											summary = "店铺不存在",
											value = "{\"data\":{\"message\":\"无效店铺\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-gate",
											summary = "非总部发货 SKU 且店铺未开启云仓可购买",
											value =
													"{\"data\":{\"message\":\"该店铺未开启云仓可购买\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-shop-stock",
											summary = "门店有库存，须从收银加购",
											value =
													"{\"data\":{\"message\":\"当前商品门店有库存，请从收银加购\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-store",
											summary = "num 大于云仓可售库存",
											value = "{\"data\":{\"message\":\"库存不足\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated-permission",
											summary = "@Activated 菜单权限失败（HTTP 200，status_code=500 + code=400500）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【companys.operator.cartdata.fastbuyadd】\","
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
	@Activated(routeAlias = "companys.operator.cartdata.fastbuyadd")
	@PostMapping(value = "/cartfastbuyadd", name = "店务立即购买（云仓分桶）")
	public ResponseEntity<ApiResult<Object>> cartFastBuyAdd(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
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

	@Operation(
			summary = "管理员购物车更新",
			description =
					"鉴权面 admin（类级 @AdminAuth，分组默认 AdminBearer）：Operator JWT 或 POS JWT"
							+ "（本路径命中 PosJwtPathWhitelist 的 /api/v1/operator/cartdata 前缀，"
							+ "POS 由 PosJwtAuthenticationFilter 预鉴权；双 token 并存时 DualJwtSupport 取 POS 优先）。"
							+ " company_id 与 acting operator_id 取自 JWT（POS 用 pos_store_account_id，回退 id），"
							+ "缺失/≤0 → 401（固定英文句 + code=401001）。"
							+ " 入参 5 键：item_id 键必填（containsKey 判定），cart_id/num/distributor_id/is_checked 可选；"
							+ "query 与 JSON body 双通道合并，同名键 body 覆盖 query。"
							+ " @FlexibleBody required=false：空体/非法 JSON/非对象根静默忽略，仅 query 生效（query 空值被过滤）；"
							+ "非 JSON 通道（form/multipart/无体）参数经 FlexibleHttpServletParameterMap 归一（trim、空值保留），"
							+ "distributor_id 缺键时可由 @Activated 店铺上下文回填（仅 distributor 账号已选店铺）。"
							+ " distributor_id 无键存在校验（distributorIdPresent 恒 true，缺省 0=平台池）。"
							+ " 按 cart_id+JWT company_id/operator_id+入参 distributor_id/item_id 五元组定位既有行，"
							+ "num 覆盖原数量（不累加）并更新 is_checked/special_type；"
							+ "行不存在或 num≤0 报「更新购物车的数据有误」，无空数组分支。"
							+ " 库存按店铺/平台池可售口径（items + distributor_items + 物流库存），不足报「库存不足」；"
							+ "special_type 取 items.special_type（空白归 normal）。"
							+ " 失败信封：参数/业务失败均 HTTP 200 + data.message/data.status_code=422"
							+ "（CompanysAdminV1ExceptionAdvice 优先于全局 DINGO_422）；"
							+ "@Activated 激活/菜单权限失败 HTTP 200 + data.status_code=500 + data.code"
							+ "（400500/400002/42014）；POS 会话跳过 @Activated 校验。"
							+ " 副作用（@Transactional）：UPDATE companys_operator_cart；无 INSERT/DELETE、无异步/第三方调用。",
			operationId = "companys.operator.cartdata.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description =
									"购物车更新请求体（5 键；可整体省略改走 query；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorCartUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-general",
															summary = "覆盖数量为 3（默认勾选）",
															value =
																	"{\"cart_id\":10,\"item_id\":1001,\"num\":3,"
																			+ "\"distributor_id\":0,\"is_checked\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data=更新后的购物车行恒 8 键"
								+ "（cart_id/company_id/distributor_id/operator_id/item_id/num/is_checked/special_type）。"
								+ "业务/参数失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（购物车商品有误 / 商品不存在 / 无效商品 / 库存不足 /"
								+ " 更新购物车的数据有误 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + data.code"
								+ "（您没有操作权限【companys.operator.cartdata.update】400500 / 未激活・未激活或者被禁止登入・"
								+ "权限信息有误・您没有权限管理此店铺 400002 / 帐号没有绑定角色，请联系管理员添加 42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorCartUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													CompanysOperatorCartUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 恒 8 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"cart_id\":10,"
															+ "\"company_id\":100,\"distributor_id\":0,\"operator_id\":1,"
															+ "\"item_id\":1001,\"num\":3,\"is_checked\":true,"
															+ "\"special_type\":\"normal\"}}"),
									@ExampleObject(
											name = "fail-no-item",
											summary = "item_id 键缺失（HTTP 仍 200，data.status_code=422）",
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
											name = "fail-bad-data",
											summary = "五元组无匹配行或 num≤0",
											value =
													"{\"data\":{\"message\":\"更新购物车的数据有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-updated-zero",
											summary = "并发下 UPDATE 命中 0 行",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated-permission",
											summary = "@Activated 菜单权限失败（HTTP 200，status_code=500 + code=400500）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【companys.operator.cartdata.update】\","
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
	@Activated(routeAlias = "companys.operator.cartdata.update")
	@PostMapping(value = "/cartdataupdate", name = "管理员购物车更新")
	public ResponseEntity<ApiResult<Object>> updateCartData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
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

	@Operation(
			summary = "获取管理员购物车",
			description =
					"鉴权面 admin（类级 @AdminAuth，分组默认 AdminBearer）：Operator JWT 或 POS JWT"
							+ "（本路径命中 PosJwtPathWhitelist 的 /api/v1/operator/cartdata 前缀；双 token 并存时 POS 优先）。"
							+ " company_id 与 acting operator_id 取自 JWT（POS 用 pos_store_account_id，回退 id），"
							+ "缺失/≤0 → 401（固定英文句 + code=401001）。"
							+ " 4 个 query 参数均可选：user_id 会员 ID（0=无会员，跳过会员价/券/积分预览）、"
							+ "distributor_id 店铺过滤（0=平台池/总部）、coupon_discount 券码（空=无券预览）、"
							+ "point_use 使用积分（0=仅返回余额/上限/规则）；均弱类型归一（非数值→0）。"
							+ " country_code query 优先、Accept-Language 头回落解析语言标签，"
							+ "但当前会员价规则不区分语言（预留参数，不影响响应）。"
							+ " 响应：valid_cart 为 shop 桶（基础 22 键，汇总 9 键被 POS 促销覆盖；"
							+ "券预览 deduct>0 时全部桶追加 coupon_discount_fee/coupon_info 并调整 discount_fee/total_fee；"
							+ "积分预览仅第一个桶合并余额/上限/规则/抵扣字段，point_use=0 也写能力字段）；"
							+ "invalid_cart 为失效行（基础 10 键，部分分支另含 sale_price）；"
							+ "有行时 is_check_store 恒 true，空购物车响应无本键。"
							+ " 行金额单位分；total_fee 经 POS 促销后为字符串、券命中行 int、积分抵扣行数值；"
							+ "限时特惠行含 limitedTimeSaleAct/activity_price/is_last_price=true，"
							+ "满减/满折行含 promotions/activity_info 与分摊。"
							+ " 空购物车/SKU 全失效返回 {invalid_cart:[],valid_cart:[]} 并清理失效行。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422（未查询到更新数据 /"
							+ " 券预览按提交口径重载购物车的 购物车为空・商品已失效 / 积分不足・超出本单可用积分抵扣・"
							+ "订单使用积分不能低于一积分 等，积分文案用规则名，缺省「积分」）；"
							+ "@Activated 失败 HTTP 200 + data.status_code=500 + data.code（400500/400002/42014），"
							+ "POS 会话跳过 @Activated 校验。"
							+ " 副作用：DELETE 失效购物车行、num≤0 且库存>0 时 UPDATE num=1；"
							+ "读 Redis（活动参与次数/积分规则/换购已选）与营销/会员库；券/积分仅预览不写订单；无异步/第三方写。",
			operationId = "companys.operator.cartdata.list",
			parameters = {
				@Parameter(
						name = "country_code",
						description =
								"语言标签（CountryCodeLocaleFilter 优先于 Accept-Language 解析；"
										+ "当前会员价规则不区分语言，预留参数，不影响响应）",
						example = "zh-CN",
						schema = @Schema(type = "string")),
				@Parameter(
						name = "Accept-Language",
						in = ParameterIn.HEADER,
						description =
								"语言头（country_code 缺省时回落；解析为支持标签 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU，"
										+ "缺省 zh-CN；当前会员价不区分语言，预留）",
						example = "zh-CN",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data=valid_cart shop 桶 + invalid_cart 失效行"
								+ "（+有行时 is_check_store=true）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（未查询到更新数据 / 购物车为空 / 商品已失效 / 积分不足 / 超出本单可用积分抵扣 /"
								+ " 订单使用积分不能低于一积分 / 积分支付未开启）。"
								+ "@Activated 失败：data.status_code=500 + data.code"
								+ "（您没有操作权限【companys.operator.cartdata.list】400500 / 未激活・未激活或者被禁止登入・"
								+ "权限信息有误・您没有权限管理此店铺 400002 / 帐号没有绑定角色，请联系管理员添加 42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorCartListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													CompanysOperatorCartListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-plain",
											summary = "无促销命中（行 total_fee 经 POS 促销管线后为字符串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"valid_cart\":[{\"shop_id\":129,"
															+ "\"shop_type\":\"distributor\",\"shop_name\":\"示例门店\",\"address\":\"\","
															+ "\"mobile\":\"\",\"lat\":\"\",\"lng\":\"\",\"hour\":\"\",\"is_ziti\":false,"
															+ "\"is_delivery\":true,\"item_fee\":19900,\"cart_total_price\":19900,"
															+ "\"cart_total_num\":1,\"cart_total_count\":1,\"discount_fee\":0,"
															+ "\"member_discount\":0,\"total_fee\":19900,\"used_activity\":[],"
															+ "\"used_activity_ids\":[],\"activity_grouping\":[],"
															+ "\"vipgrade_guide_title\":\"\",\"gift_activity\":[],"
															+ "\"plus_buy_activity\":[],\"list\":[{\"cart_id\":631,\"company_id\":38,"
															+ "\"operator_id\":21,\"distributor_id\":129,\"item_id\":7666,\"num\":1,"
															+ "\"is_checked\":true,\"special_type\":\"normal\","
															+ "\"shop_type\":\"shop_offline\",\"shop_id\":129,\"sale_price\":19900,"
															+ "\"price\":19900,\"is_last_price\":false,\"discount_fee\":0,"
															+ "\"total_fee\":\"19900\",\"store\":100,\"market_price\":19900,"
															+ "\"item_type\":\"normal\",\"approve_status\":\"onsale\","
															+ "\"item_name\":\"java 一个规格 仅一个sku\",\"pics\":\"\","
															+ "\"item_spec_desc\":\"\",\"parent_id\":0,\"goods_id\":7666,"
															+ "\"user_id\":0,\"type\":0,\"crossborder_tax_rate\":\"0\","
															+ "\"taxstrategy_id\":0,\"taxation_num\":0,\"origincountry_id\":\"\","
															+ "\"is_medicine\":0,\"start_num\":0,\"origincountry_name\":\"\","
															+ "\"origincountry_img_url\":\"\",\"promotion_activity\":[],"
															+ "\"activity_info\":[]}]}],\"invalid_cart\":[],"
															+ "\"is_check_store\":true}}"),
									@ExampleObject(
											name = "success-limited-sale",
											summary = "限时特惠命中（桶聚合 + 行 limitedTimeSaleAct/activity_info）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"valid_cart\":[{\"shop_id\":129,"
															+ "\"shop_type\":\"distributor\",\"item_fee\":20000,"
															+ "\"cart_total_price\":20000,\"cart_total_num\":1,"
															+ "\"cart_total_count\":1,\"discount_fee\":1000,\"member_discount\":0,"
															+ "\"total_fee\":19000,\"used_activity\":[{\"activity_id\":88,"
															+ "\"activity_name\":\"周末秒杀\"}],\"used_activity_ids\":[88],"
															+ "\"activity_grouping\":[{\"activity_id\":88,"
															+ "\"activity_name\":\"周末秒杀\",\"activity_tag\":\"限时优惠\","
															+ "\"activity_type\":\"limited_time_sale\",\"cart_ids\":[7001],"
															+ "\"discount_fee\":\"1000\"}],\"vipgrade_guide_title\":\"\","
															+ "\"gift_activity\":[],\"plus_buy_activity\":[],\"list\":[{"
															+ "\"cart_id\":7001,\"item_id\":8116,\"num\":1,\"is_checked\":true,"
															+ "\"price\":20000,\"activity_price\":19000,\"is_last_price\":true,"
															+ "\"discount_fee\":1000,\"total_fee\":\"19000\","
															+ "\"limitedTimeSaleAct\":{\"activity_id\":88,"
															+ "\"marketing_type\":\"limited_time_sale\","
															+ "\"marketing_name\":\"周末秒杀\",\"promotion_tag\":\"限时优惠\"},"
															+ "\"activity_info\":[{\"type\":\"limited_time_sale\",\"id\":88,"
															+ "\"rule\":\"限时优惠\",\"info\":\"周末秒杀\","
															+ "\"discount_fee\":\"1000\"}]}]}],\"invalid_cart\":[],"
															+ "\"is_check_store\":true}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "空购物车/SKU 全失效（无 is_check_store 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"invalid_cart\":[],\"valid_cart\":[]}}"),
									@ExampleObject(
											name = "fail-no-update-data",
											summary = "num≤0 置 1 回写 UPDATE 命中 0 行（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-coupon-cart-empty",
											summary = "券预览按提交口径重载购物车无勾选行",
											value = "{\"data\":{\"message\":\"购物车为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-point-insufficient",
											summary = "point_use 大于会员积分余额（文案用规则名，缺省「积分」）",
											value = "{\"data\":{\"message\":\"积分不足\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated-permission",
											summary = "@Activated 菜单权限失败（HTTP 200，status_code=500 + code=400500）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【companys.operator.cartdata.list】\","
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
	@Activated(routeAlias = "companys.operator.cartdata.list")
	@GetMapping(value = "/cartdatalist", name = "获取管理员购物车")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCartDataList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							name = "user_id",
							description = "会员 ID（弱类型 long，非数值→0；0=无会员，跳过会员价/券/积分预览）",
							example = "0",
							schema = @Schema(type = "string", defaultValue = "0"))
					@RequestParam(value = "user_id", required = false, defaultValue = "0") String userIdRaw,
			@Parameter(
							name = "distributor_id",
							description = "店铺 ID 过滤（弱类型 long，非数值→0；0=平台池/总部）",
							example = "0",
							schema = @Schema(type = "string", defaultValue = "0"))
					@RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw,
			@Parameter(
							name = "coupon_discount",
							description = "券码（getUserCardList 返回的 code；空=无券预览；仅 user_id>0 生效）",
							example = "CPN888",
							schema = @Schema(type = "string", defaultValue = ""))
					@RequestParam(value = "coupon_discount", required = false, defaultValue = "") String couponDiscount,
			@Parameter(
							name = "point_use",
							description = "使用积分数（弱类型 int，非数值→0；0=仅返回余额/上限/规则；仅 user_id>0 且第一个桶 total_fee>0 生效）",
							example = "0",
							schema = @Schema(type = "string", defaultValue = "0"))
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
