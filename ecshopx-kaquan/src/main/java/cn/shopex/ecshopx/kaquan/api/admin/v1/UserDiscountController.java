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

package cn.shopex.ecshopx.kaquan.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.auth.DualJwtSupport;
import cn.shopex.ecshopx.kaquan.service.discount.AdminUserCardListFacadeService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.UserDiscountUserCardListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.UserDiscountUserCardListEmptyEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.UserDiscountUserCardListParamTypeErrorDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.UserDiscountUserCardListSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO, badRequest = DingoResponse.BadRequestStyle.DINGO_422, unauthorized = true,
		notFound = false)
@AdminAuth
@Tag(name = "管理端-用户卡券", description = "代客查询用户可用优惠券（kaquan user discount）")
@RestController("kaquanUserDiscountAdminV1")
@RequestMapping("/api/v1")
public class UserDiscountController {

	private final AdminUserCardListFacadeService adminUserCardListFacadeService;

	public UserDiscountController(AdminUserCardListFacadeService adminUserCardListFacadeService) {
		this.adminUserCardListFacadeService = adminUserCardListFacadeService;
	}

	@Operation(
			summary = "获取用户可用的优惠券",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 DualJwtSupport（POS JWT 优先，回退 Operator JWT）requireCompanyId/requireActingOperatorId"
							+ " 缺失/非法 → UnauthorizedException「未登录」，类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封"
							+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "**响应为裸 {data:...}，无 code/msg 包装**：非空 → data={total_count,list}；user_id=0 短路或过滤后为空 → data={list:[],count:0}（注意键为 count）。"
							+ "user_id/distributor_id（long）、page_no/page_size（int）非数值 → MethodArgumentTypeMismatch → **真实 HTTP 400** {code:400,msg:\"参数类型错误: <name>\"}。"
							+ "过滤：company_id/user_id 精确、card_type∈{discount,cash}、use_platform=mall、status∈{1,4}、begin_date≤now<end_date；"
							+ "distributor_id>0 → rel_distributor_ids LIKE \",id,\"（platform 模式）或 all/LIKE，否则 ='all'；code/card_id 等值；amount → least_cost≤amount；"
							+ "操作员购物车（companys_operator_cart，按 operatorId/userId/distributorId 加载）非空时追加 item_id 范围过滤。"
							+ "items 参数**仅判断是否出现**（出现时跳过 amount 门槛置 invalid 分支），值不解析。"
							+ "行 = kudc.* 50 列 + description/card_template_source_type/card_template_source_id + valid/locked/coupon；"
							+ "begin/end_date>0 格式化 yyyy-MM-dd；status=4 → locked=true；购物车非空时按匹配金额/least_cost/use_bound=5 排除/店铺归属置 valid=false（coupon.valid 同步），"
							+ "rel_item_ids CSV 转数组；amount 门槛（无 items 参数时）least_cost<amount → valid=false。"
							+ "分页 page_size >50→50、≤0→20，page_no <1→1；排序 end_date ASC, id DESC。"
							+ "@Activated(user.card.list) 失败经 GlobalExceptionHandler 类级 Dingo(resource=DINGO) 包装为 HTTP 200"
							+ " {data:{message,status_code:500,code}}（400002/42014/400500，后者需 common.check-superadmin-permission=true）。"
							+ "副作用：无（只读；类无 @ShopLog）。",
			operationId = "user.card.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态（均裸 data 包装，无 code/msg）：非空 → {data:{total_count,list}}；"
								+ "user_id=0/空结果 → {data:{list:[],count:0}}；@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													UserDiscountUserCardListSuccessEnvelopeDoc.class,
													UserDiscountUserCardListEmptyEnvelopeDoc.class,
													UserDiscountUserCardListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "非空结果（行字段节选，完整字段见 schema）",
											value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"user_id\":10,\"company_id\":38,"
															+ "\"card_id\":1,\"code\":\"C001\",\"source_type\":\"local\",\"status\":1,"
															+ "\"card_type\":\"cash\",\"use_platform\":\"mall\",\"begin_date\":\"2026-06-08\","
															+ "\"end_date\":\"2026-07-09\",\"get_date\":1780848000,\"title\":\"满减券\","
															+ "\"color\":\"Color010\",\"discount\":0,\"least_cost\":10000,\"reduce_cost\":1000,"
															+ "\"rel_shops_ids\":\"all\",\"rel_item_ids\":\"all\",\"rel_distributor_ids\":\"all\","
															+ "\"use_scenes\":\"ONLINE\",\"most_cost\":99999900,\"use_bound\":0,"
															+ "\"description\":\"满100减10，全场通用\",\"card_template_source_type\":\"admin\","
															+ "\"card_template_source_id\":0,\"valid\":true,\"locked\":false,"
															+ "\"coupon\":{\"card_id\":1,\"title\":\"满减券\",\"code\":\"C001\","
															+ "\"card_type\":\"cash\",\"valid\":true,\"least_cost\":10000,\"reduce_cost\":1000}}]}}"),
									@ExampleObject(
											name = "empty-user-id",
											summary = "user_id=0 短路 / 过滤后为空（键为 count）",
											value = "{\"data\":{\"list\":[],\"count\":0}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【user.card.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：user_id/distributor_id/page_no/page_size 非数值 → {code:400,msg:\"参数类型错误: <name>\"}（无 data）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = UserDiscountUserCardListParamTypeErrorDoc.class),
								examples =
										@ExampleObject(
												name = "param-type-error",
												value = "{\"code\":400,\"msg\":\"参数类型错误: user_id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 DualJwtSupport company_id/operator_id（POS pos_store_account_id/id）缺失/非法 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "user.card.list")
	@GetMapping(value = "/getUserCardList", name = "获取用户可用的优惠券")
	public ResponseEntity<Map<String, Object>> getUserCardList(
			@Parameter(description = "会员用户 ID（long；缺省 0；**0 → 短路返回 {data:{list:[],count:0}}**；非数值 → 真实 400）",
					example = "10", schema = @Schema(type = "integer", format = "int64"))
			@RequestParam(value = "user_id", required = false, defaultValue = "0") long userId,
			@Parameter(description = "券码等值过滤（trim 后非空才生效）", example = "C001", schema = @Schema(type = "string"))
			@RequestParam(value = "code", required = false) String code,
			@Parameter(description = "卡券模板 ID 等值过滤（trim 后非空才生效）", example = "1", schema = @Schema(type = "string"))
			@RequestParam(value = "card_id", required = false) String cardId,
			@Parameter(description = "订单金额（分；→ least_cost≤amount 过滤；无 items 参数时另按 least_cost<amount 置 valid=false；非整数按原串比较）",
					example = "10000", schema = @Schema(type = "string"))
			@RequestParam(value = "amount", required = false) String amount,
			@Parameter(description = "页码（int；缺省 1，<1 归一 1；非数值 → 真实 400）", example = "1", schema = @Schema(type = "integer"))
			@RequestParam(value = "page_no", required = false, defaultValue = "1") int pageNo,
			@Parameter(description = "每页条数（int；缺省 20，>50 → 50，≤0 → 20；非数值 → 真实 400）", example = "20", schema = @Schema(type = "integer"))
			@RequestParam(value = "page_size", required = false, defaultValue = "20") int pageSize,
			@Parameter(description = "店铺 ID（long；缺省 0；>0 → rel_distributor_ids 匹配，0 → 仅 all；非数值 → 真实 400）",
					example = "0", schema = @Schema(type = "integer", format = "int64"))
			@RequestParam(value = "distributor_id", required = false, defaultValue = "0") long distributorId,
			@Parameter(description = "购物车商品标记（**仅判断参数是否出现**，值不解析；出现时跳过 amount 门槛置 invalid 分支）",
					schema = @Schema(type = "string"))
			@RequestParam(value = "items", required = false) String items,
			@Parameter(hidden = true) HttpServletRequest request) {
		if (userId == 0L) {
			return ResponseEntity.ok(Map.of("data", Map.of("list", List.of(), "count", 0)));
		}
		long companyId = DualJwtSupport.requireCompanyId(request);
		long operatorId = DualJwtSupport.requireActingOperatorId(request);
		boolean hasItemsParam = request.getParameter("items") != null;
		Map<String, Object> body = adminUserCardListFacadeService.buildList(companyId, operatorId, userId, distributorId, code, cardId,
				amount, hasItemsParam, pageNo, pageSize);
		return ResponseEntity.ok(Map.of("data", body));
	}
}
