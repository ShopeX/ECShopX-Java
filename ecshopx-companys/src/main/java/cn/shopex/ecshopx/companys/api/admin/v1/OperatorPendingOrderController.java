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
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.companys.service.operatorpending.OperatorPendingOrderService;
import cn.shopex.ecshopx.companys.web.CompanysAdminRequestMerge;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorCartPendingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorOrderPendingActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorOrderPendingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorPendingDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorPendingDeleteBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorPendingDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorPendingFetchActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorPendingFetchSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorPendingListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorPendingListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collection;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理端-操作员挂单", description = "管理员购物车/订单挂单、取单与挂单管理")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@RestController("companysAdminV1OperatorPendingOrder")
@RequestMapping("/api/v1/operator")
public class OperatorPendingOrderController {

	/**
	 * Used when {@code pending_id} is present but not parseable as a positive long: delete conditions must match no
	 * row while still returning success {@code status: true}.
	 */
	private static final long PENDING_ID_NO_MATCH_PLACEHOLDER = -1L;

	private final OperatorPendingOrderService operatorPendingOrderService;

	public OperatorPendingOrderController(OperatorPendingOrderService operatorPendingOrderService) {
		this.operatorPendingOrderService = operatorPendingOrderService;
	}

	@Operation(
			summary = "管理员挂单列表",
			description =
					"鉴权面 admin（类级 @AdminAuth，分组默认 AdminBearer）：Operator JWT 或 POS JWT"
							+ "（本路径命中 PosJwtPathWhitelist 的 /api/v1/operator/pending 前缀；双 token 并存时 POS 优先）。"
							+ " company_id 与 acting operator_id 取自 JWT，缺失/≤0 → 401（固定英文句 + code=401001）。"
							+ " 入参 3 个 query：distributor_id 长整型缺省 0（过滤维度）；page 缺省 1（<1 归 1）；"
							+ "pageSize 缺省 20（<1 归 20，无上限）。"
							+ " 按 company+operator+distributor 分页查 operator_pending_order（created DESC）。"
							+ " data 恒 2 键 total_count/list；行恒 10 键 + 条件键 memberInfo（user_id>0 且会员存在）。"
							+ " pending_data 解码：cart → 行数组（10 快照键 + 商品富化键 + item_spec_desc + 条件 medicine_data），"
							+ "total_num 为各行 num 之和；order → {order_id} 对象，total_num=0；空白 → []，total_num=0。"
							+ " 载荷 JSON 根非数组非对象/非法 JSON 报「挂单数据格式错误」（HTTP 200 + 422）。"
							+ " 失败信封：@Activated 失败 HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；"
							+ "POS 会话跳过 @Activated。"
							+ " 副作用：只读（分页查挂单 + 会员/商品富化查询）；无写库、无异步/第三方调用。",
			operationId = "companys.operator.pending.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 2 键 total_count/list。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422（挂单数据格式错误）。"
								+ "@Activated 失败：data.status_code=500 + data.code"
								+ "（您没有操作权限【companys.operator.pending.list】400500 / 未激活・未激活或者被禁止登入・"
								+ "权限信息有误・您没有权限管理此店铺 400002 / 帐号没有绑定角色，请联系管理员添加 42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorPendingListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													CompanysOperatorPendingListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-cart",
											summary = "cart 挂单列表（pending_data 富化行数组 + memberInfo，示例节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"pending_id\":1,\"company_id\":100,\"distributor_id\":0,"
															+ "\"operator_id\":1,\"user_id\":5,\"pending_type\":\"cart\","
															+ "\"created\":1700000000,\"updated\":1700000000,\"pending_data\":[{"
															+ "\"cart_id\":10,\"company_id\":100,\"distributor_id\":0,"
															+ "\"operator_id\":1,\"item_id\":1001,\"num\":2,\"is_checked\":1,"
															+ "\"special_type\":\"normal\",\"shop_id\":0,"
															+ "\"shop_type\":\"shop_offline\",\"item_name\":\"示例商品\","
															+ "\"item_bn\":\"\",\"price\":19900,\"pics\":\"\","
															+ "\"is_medicine\":0,\"is_prescription\":0,\"itemId\":1001,"
															+ "\"consumeType\":\"\",\"itemName\":\"示例商品\",\"itemBn\":\"\","
															+ "\"companyId\":\"\",\"item_main_cat_id\":\"\",\"nospec\":false,"
															+ "\"item_spec_desc\":\"颜色:红\"}],\"total_num\":2,"
															+ "\"memberInfo\":{\"user_id\":5,\"mobile\":\"13800000000\","
															+ "\"username\":\"\",\"nickname\":\"\",\"unionid\":\"\",\"open_id\":\"\"}}]}}"),
									@ExampleObject(
											name = "success-order",
											summary = "order 挂单（pending_data 为 {order_id} 对象，total_num=0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"pending_id\":2,\"company_id\":100,\"distributor_id\":0,"
															+ "\"operator_id\":1,\"user_id\":0,\"pending_type\":\"order\","
															+ "\"created\":1700000000,\"updated\":1700000000,"
															+ "\"pending_data\":{\"order_id\":\"202411300001\"},\"total_num\":0}]}}"),
									@ExampleObject(
											name = "fail-bad-data",
											summary = "载荷 JSON 根非数组非对象/非法（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"挂单数据格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated-permission",
											summary = "@Activated 菜单权限失败（HTTP 200，status_code=500 + code=400500）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【companys.operator.pending.list】\","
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
	@Activated(routeAlias = "companys.operator.pending.list")
	@GetMapping(value = "/pending/list", name = "管理员挂单列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> listPendingData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							name = "distributor_id",
							description = "店铺 ID（长整型，缺省 0；挂单过滤维度）",
							example = "0",
							schema = @Schema(type = "integer", format = "int64", defaultValue = "0"))
					@RequestParam(name = "distributor_id", required = false, defaultValue = "0") long distributorId,
			@Parameter(
							name = "page",
							description = "页码（整型，缺省 1；<1 归 1）",
							example = "1",
							schema = @Schema(type = "integer", format = "int32", defaultValue = "1"))
					@RequestParam(name = "page", required = false, defaultValue = "1") int page,
			@Parameter(
							name = "pageSize",
							description = "每页条数（整型，缺省 20；<1 归 20，无上限）",
							example = "20",
							schema = @Schema(type = "integer", format = "int32", defaultValue = "20"))
					@RequestParam(name = "pageSize", required = false, defaultValue = "20") int pageSize) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		int normalizedPage = Math.max(1, page);
		int normalizedPageSize = pageSize < 1 ? 20 : pageSize;
		Map<String, Object> body = operatorPendingOrderService.listPendingData(
				companyId, operatorId, distributorId, normalizedPage, normalizedPageSize);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "管理员购物车挂单",
			description =
					"按 JWT 租户 company_id + 当前 acting operator_id 将操作员购物车快照为挂单（事务内）："
							+ " 按 operator_id+company_id+distributor_id 查 operator_cart，空车报「购物车为空」；"
							+ " 同维度挂单数 ≥10 报「挂单已达到上限，请清理挂单」；"
							+ " 通过后 INSERT operator_pending_order（pending_type=cart、pending_data=购物车行 JSON 数组字符串、"
							+ "created/updated=当前 Unix 秒）并 DELETE 同维度全部购物车行。"
							+ " 快照每行 10 键：cart_id/company_id/distributor_id/operator_id/item_id/num/"
							+ "is_checked（0/1）/special_type/shop_id（=distributor_id）/shop_type（恒 shop_offline）。"
							+ " 成功 data 恒 9 键，pending_data 为 JSON 数组字符串（未解析）。"
							+ " 鉴权面 admin：Operator JWT（类级 @AdminAuth + DualJwtSupport）；"
							+ " JWT 缺 company_id/operator_id 报 401。"
							+ " 失败信封：ResourceException 均 HTTP 200 + data.message/data.status_code=422"
							+ "（DINGO/DINGO_422 风格：购物车为空 / 挂单已达到上限，请清理挂单 / 挂单数据序列化失败）。"
							+ " 副作用：事务内 INSERT 挂单行 + DELETE 购物车行；无异步/第三方调用。",
			operationId = "companys.operator.cartdata.pending")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data 见 CompanysOperatorCartPendingData；"
								+ "业务失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（购物车为空 / 挂单已达到上限，请清理挂单 / 挂单数据序列化失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorCartPendingSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "挂单成功（字段值为演示形态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pending_id\":1,"
															+ "\"company_id\":100,\"distributor_id\":0,\"operator_id\":1,"
															+ "\"user_id\":5,\"pending_type\":\"cart\","
															+ "\"pending_data\":\"[{\\\"cart_id\\\":10,\\\"company_id\\\":100,"
															+ "\\\"distributor_id\\\":0,\\\"operator_id\\\":1,\\\"item_id\\\":1001,"
															+ "\\\"num\\\":2,\\\"is_checked\\\":1,\\\"special_type\\\":\\\"normal\\\","
															+ "\\\"shop_id\\\":0,\\\"shop_type\\\":\\\"shop_offline\\\"}]\","
															+ "\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-cart-empty",
											summary = "购物车为空（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"购物车为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pending-limit",
											summary = "挂单达上限（同维度 ≥10 条）",
											value =
													"{\"data\":{\"message\":\"挂单已达到上限，请清理挂单\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-serialize",
											summary = "快照序列化失败",
											value =
													"{\"data\":{\"message\":\"挂单数据序列化失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id/operator_id 时经 unauthorized=true 包装为固定英文句 + code=401001。",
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
				description = "激活/权限校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"您没有操作权限\"}"))),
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
	@Activated(routeAlias = "companys.operator.cartdata.pending")
	@PostMapping(value = "/cartdata/pending", name = "管理员购物车挂单")
	public ResponseEntity<ApiResult<Map<String, Object>>> pendingCartData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "店铺 ID（购物车定位维度之一）；缺省 0=总部；非数值 Spring 绑定失败走 DINGO_422",
					example = "0")
			@RequestParam(name = "distributor_id", required = false, defaultValue = "0") long distributorId,
			@Parameter(
					description = "会员 ID（仅写入挂单行归属，不参与购物车定位）；缺省 0",
					example = "5")
			@RequestParam(name = "user_id", required = false, defaultValue = "0") long userId) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		Map<String, Object> result =
				operatorPendingOrderService.pendingCartData(companyId, operatorId, distributorId, userId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "管理员待支付订单挂单",
			description =
					"鉴权面 admin（类级 @AdminAuth，分组默认 AdminBearer）：代码经 DualJwtSupport，"
							+ "但本路径（/api/v1/operator/order/pending）不在 PosJwtPathWhitelist，POS 不可达，实际仅 Operator JWT。"
							+ " company_id 与 acting operator_id 取自 JWT，缺失/≤0 → 401（固定英文句 + code=401001）。"
							+ " 入参 3 个 query：distributor_id/user_id 长整型缺省 0（仅落库归属）；"
							+ "order_id 必填——null/trim 空白/\"0\" 报「缺少订单号」（HTTP 200 + 422）。"
							+ " 成功：INSERT operator_pending_order（pending_type=order，pending_data={\"order_id\":\"...\"} JSON 字符串），"
							+ "data 恒 9 键（pending_id 回填/company_id/distributor_id/operator_id/user_id/pending_type/pending_data/created/updated）。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422（缺少订单号 / 挂单数据序列化失败）；"
							+ "@Activated 失败 HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。"
							+ " 副作用（@Transactional）：INSERT operator_pending_order；无异步/第三方调用。",
			operationId = "companys.operator.order.pending")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 9 键挂单行（pending_type=order）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422（缺少订单号 / 挂单数据序列化失败）。"
								+ "@Activated 失败：data.status_code=500 + data.code"
								+ "（您没有操作权限【companys.operator.order.pending】400500 / 未激活・未激活或者被禁止登入・"
								+ "权限信息有误・您没有权限管理此店铺 400002 / 帐号没有绑定角色，请联系管理员添加 42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorOrderPendingSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													CompanysOperatorOrderPendingActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "订单挂单成功（data 恒 9 键，pending_data 为 JSON 字符串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pending_id\":1,"
															+ "\"company_id\":100,\"distributor_id\":0,\"operator_id\":1,"
															+ "\"user_id\":5,\"pending_type\":\"order\","
															+ "\"pending_data\":\"{\\\"order_id\\\":\\\"202411300001\\\"}\","
															+ "\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-no-order",
											summary = "order_id 缺失/空白/\"0\"（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"缺少订单号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-serialize",
											summary = "挂单载荷序列化失败（边界）",
											value = "{\"data\":{\"message\":\"挂单数据序列化失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated-permission",
											summary = "@Activated 菜单权限失败（HTTP 200，status_code=500 + code=400500）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【companys.operator.order.pending】\","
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
	@Activated(routeAlias = "companys.operator.order.pending")
	@PostMapping(value = "/order/pending", name = "管理员待支付订单挂单")
	public ResponseEntity<ApiResult<Map<String, Object>>> pendingOrderData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							name = "distributor_id",
							description = "店铺 ID（长整型，缺省 0=总部；仅落库归属）",
							example = "0",
							schema = @Schema(type = "integer", format = "int64", defaultValue = "0"))
					@RequestParam(name = "distributor_id", required = false, defaultValue = "0") long distributorId,
			@Parameter(
							name = "user_id",
							description = "会员 ID（长整型，缺省 0；仅落库归属）",
							example = "5",
							schema = @Schema(type = "integer", format = "int64", defaultValue = "0"))
					@RequestParam(name = "user_id", required = false, defaultValue = "0") long userId,
			@Parameter(
							name = "order_id",
							description = "订单号（必填：null/trim 空白/\"0\" 报「缺少订单号」；trim 后写入 pending_data）",
							required = true,
							example = "202411300001",
							schema = @Schema(type = "string"))
					@RequestParam(name = "order_id", required = false) String orderId) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		if (orderId == null) {
			throw new BadRequestException("缺少订单号");
		}
		String trimmedOrderId = orderId.trim();
		if (trimmedOrderId.isEmpty() || trimmedOrderId.equals("0")) {
			throw new BadRequestException("缺少订单号");
		}
		Map<String, Object> result = operatorPendingOrderService.pendingOrderData(
				companyId, operatorId, distributorId, userId, trimmedOrderId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "管理员取单",
			description =
					"鉴权面 admin（类级 @AdminAuth，分组默认 AdminBearer）：Operator JWT 或 POS JWT"
							+ "（本路径命中 PosJwtPathWhitelist 的 /api/v1/operator/pending 前缀；双 token 并存时 POS 优先）。"
							+ " company_id 与 acting operator_id 取自 JWT，缺失/≤0 → 401（固定英文句 + code=401001）。"
							+ " 入参 3 个 query：distributor_id/user_id 长整型缺省 0；pending_id 必填——"
							+ "null/trim 空白/\"0\" 报「缺少挂单ID」，非数值报「挂单数据为空」（均 HTTP 200 + 422）。"
							+ " 按 company+distributor+operator+pending_id 定位挂单行：无行报「挂单数据为空」；"
							+ "pending_data 空白/非法 JSON/形状不符报「挂单数据异常」。"
							+ " order 类型：载荷须为对象，只读返回 {order_id}（不删挂单行）；"
							+ "cart 类型：载荷须为数组且每行 item_id>0、num≥0（否则「挂单数据异常」），"
							+ "先快照当前购物车（非空时 INSERT 新挂单 + DELETE 当前车；空车跳过，ifFetch 不报「购物车为空」/上限），"
							+ "再 INSERT 取单行到购物车 + DELETE 被取挂单行。"
							+ " 成功 data 恒 9 键，pending_data 为解码后载荷（order 对象 / cart 10 键行数组）。"
							+ " 失败信封：业务失败 HTTP 200 + data.status_code=422；@Activated 失败 HTTP 200 +"
							+ " data.status_code=500 + data.code（400500/400002/42014）；POS 会话跳过 @Activated。"
							+ " 副作用（@Transactional，cart 类型）：INSERT/DELETE operator_pending_order 与 operator_cart；"
							+ "order 类型只读；无异步/第三方调用。",
			operationId = "companys.operator.pending.fetch")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 9 键（pending_data 解码：order 对象 / cart 数组）。"
								+ "业务失败也走 HTTP 200：data.message + data.status_code=422"
								+ "（缺少挂单ID / 挂单数据为空 / 挂单数据异常）。"
								+ "@Activated 失败：data.status_code=500 + data.code"
								+ "（您没有操作权限【companys.operator.pending.fetch】400500 / 未激活・未激活或者被禁止登入・"
								+ "权限信息有误・您没有权限管理此店铺 400002 / 帐号没有绑定角色，请联系管理员添加 42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorPendingFetchSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													CompanysOperatorPendingFetchActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-cart",
											summary = "cart 取单（pending_data 为 10 键行数组）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pending_id\":1,"
															+ "\"company_id\":100,\"distributor_id\":0,\"operator_id\":1,"
															+ "\"user_id\":5,\"pending_type\":\"cart\",\"pending_data\":[{"
															+ "\"cart_id\":10,\"company_id\":100,\"distributor_id\":0,"
															+ "\"operator_id\":1,\"item_id\":1001,\"num\":2,\"is_checked\":1,"
															+ "\"special_type\":\"normal\",\"shop_id\":0,"
															+ "\"shop_type\":\"shop_offline\"}],\"created\":1700000000,"
															+ "\"updated\":1700000000}}"),
									@ExampleObject(
											name = "success-order",
											summary = "order 取单（pending_data 为 {order_id} 对象，只读）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"pending_id\":2,"
															+ "\"company_id\":100,\"distributor_id\":0,\"operator_id\":1,"
															+ "\"user_id\":5,\"pending_type\":\"order\","
															+ "\"pending_data\":{\"order_id\":\"202411300001\"},"
															+ "\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-no-id",
											summary = "pending_id 缺失/空白/\"0\"（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"缺少挂单ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "pending_id 非数值/挂单行不存在",
											value = "{\"data\":{\"message\":\"挂单数据为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-bad-data",
											summary = "载荷空白/非法 JSON/形状不符/行字段非法",
											value = "{\"data\":{\"message\":\"挂单数据异常\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated-permission",
											summary = "@Activated 菜单权限失败（HTTP 200，status_code=500 + code=400500）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【companys.operator.pending.fetch】\","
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
	@Activated(routeAlias = "companys.operator.pending.fetch")
	@PostMapping(value = "/pending/fetch", name = "管理员取单")
	public ResponseEntity<ApiResult<Map<String, Object>>> fetchPendingData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							name = "distributor_id",
							description = "店铺 ID（长整型，缺省 0；挂单定位维度之一）",
							example = "0",
							schema = @Schema(type = "integer", format = "int64", defaultValue = "0"))
					@RequestParam(name = "distributor_id", required = false, defaultValue = "0") long distributorId,
			@Parameter(
							name = "user_id",
							description = "会员 ID（长整型，缺省 0；cart 快照归属）",
							example = "5",
							schema = @Schema(type = "integer", format = "int64", defaultValue = "0"))
					@RequestParam(name = "user_id", required = false, defaultValue = "0") long userId,
			@Parameter(
							name = "pending_id",
							description =
									"挂单 ID（必填：null/空白/\"0\" 报「缺少挂单ID」；非数值报「挂单数据为空」；须可解析为 long）",
							required = true,
							example = "1",
							schema = @Schema(type = "string"))
					@RequestParam(name = "pending_id", required = false) String pendingIdRaw) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		if (pendingIdRaw == null) {
			throw new BadRequestException("缺少挂单ID");
		}
		String trimmed = pendingIdRaw.trim();
		if (trimmed.isEmpty() || trimmed.equals("0")) {
			throw new BadRequestException("缺少挂单ID");
		}
		long pendingId;
		try {
			pendingId = Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("挂单数据为空");
		}
		Map<String, Object> result = operatorPendingOrderService.fetchPendingData(
				companyId, operatorId, distributorId, userId, pendingId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "管理员挂单数据删除",
			description =
					"鉴权面 admin（类级 @AdminAuth，分组默认 AdminBearer）：Operator JWT 或 POS JWT"
							+ "（本路径命中 PosJwtPathWhitelist 的 /api/v1/operator/pending 前缀；双 token 并存时 POS 优先）。"
							+ " company_id 与 acting operator_id 取自 JWT（POS 用 pos_store_account_id，回退 id），"
							+ "缺失/≤0 → 401（固定英文句 + code=401001）。"
							+ " 入参 1 键 pending_id（弱类型）；query 与 JSON body 双通道合并，同名键 body 覆盖 query。"
							+ " @FlexibleBody required=false：空体/非法 JSON/非对象根静默忽略，仅 query 生效。"
							+ " 解析：null/Boolean false/空集合/Number≤0/字符串空白・\"0\" → 「缺少挂单ID」（422）；"
							+ "非数值字符串 → -1 占位（删除条件不命中任何行，仍返回 status=true）；正整数 → 按 ID 删除。"
							+ " 成功 data 恒 1 键 status=true（DELETE 命中 0 行亦 true，无失败分支）。"
							+ " 失败信封：参数失败 HTTP 200 + data.status_code=422（缺少挂单ID）；"
							+ "@Activated 失败 HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；"
							+ "POS 会话跳过 @Activated 校验。"
							+ " 副作用（@Transactional）：DELETE operator_pending_order（company_id+operator_id+pending_id）；"
							+ "无异步/第三方调用。",
			operationId = "companys.operator.pending.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "挂单删除请求体（1 键；可整体省略改走 query；JSON / form-urlencoded / multipart）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysOperatorPendingDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "delete-by-id",
															summary = "按挂单 ID 删除",
															value = "{\"pending_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "参数失败也走 HTTP 200：data.message + data.status_code=422（缺少挂单ID）。"
								+ "@Activated 失败：data.status_code=500 + data.code"
								+ "（您没有操作权限【companys.operator.pending.delete】400500 / 未激活・未激活或者被禁止登入・"
								+ "权限信息有误・您没有权限管理此店铺 400002 / 帐号没有绑定角色，请联系管理员添加 42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysOperatorPendingDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													CompanysOperatorPendingDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data 恒 1 键 status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-no-id",
											summary = "pending_id 缺失/false/空集合/≤0/空白/\"0\"（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"缺少挂单ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated-permission",
											summary = "@Activated 菜单权限失败（HTTP 200，status_code=500 + code=400500）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【companys.operator.pending.delete】\","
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
	@Activated(routeAlias = "companys.operator.pending.delete")
	@DeleteMapping(value = "/pending/delete", name = "管理员挂单数据删除")
	public ResponseEntity<ApiResult<Map<String, Object>>> delPendingData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		Map<String, Object> input =
				CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body == null ? Map.of() : body);
		Object pendingRaw = input.get("pending_id");
		if (pendingRaw == null) {
			throw new BadRequestException("缺少挂单ID");
		}
		if (pendingRaw instanceof Boolean b && !b) {
			throw new BadRequestException("缺少挂单ID");
		}
		if (pendingRaw instanceof Collection<?> c && c.isEmpty()) {
			throw new BadRequestException("缺少挂单ID");
		}
		long pendingId;
		if (pendingRaw instanceof Number n) {
			long v = n.longValue();
			if (v <= 0L) {
				throw new BadRequestException("缺少挂单ID");
			}
			pendingId = v;
		} else {
			String trimmed = pendingRaw.toString().trim();
			if (trimmed.isEmpty() || trimmed.equals("0")) {
				throw new BadRequestException("缺少挂单ID");
			}
			try {
				pendingId = Long.parseLong(trimmed);
			} catch (NumberFormatException e) {
				pendingId = PENDING_ID_NO_MATCH_PLACEHOLDER;
			}
		}
		Map<String, Object> result =
				operatorPendingOrderService.deletePendingByFilter(companyId, operatorId, pendingId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}
}
