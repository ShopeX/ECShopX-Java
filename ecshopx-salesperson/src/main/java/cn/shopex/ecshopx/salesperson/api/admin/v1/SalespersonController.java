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

package cn.shopex.ecshopx.salesperson.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.salesperson.service.AdminSalespersonCreateService;
import cn.shopex.ecshopx.salesperson.service.AdminSalespersonDeleteService;
import cn.shopex.ecshopx.salesperson.service.AdminSalespersonUpdateService;
import cn.shopex.ecshopx.salesperson.service.DistributorSalesmanListService;
import cn.shopex.ecshopx.salesperson.service.DistributorShoppingGuideAddService;
import cn.shopex.ecshopx.salesperson.service.DistributorShoppingGuideUpdateService;
import cn.shopex.ecshopx.salesperson.service.SalemanCustomerComplaintListService;
import cn.shopex.ecshopx.salesperson.service.SalemanCustomerComplaintReplyService;
import cn.shopex.ecshopx.salesperson.service.SalespersonGetInfoService;
import cn.shopex.ecshopx.salesperson.service.SalespersonListService;
import cn.shopex.ecshopx.salesperson.service.SalespersonRelShopListService;
import cn.shopex.ecshopx.salesperson.service.SalespersonRoleListService;
import cn.shopex.ecshopx.salesperson.service.SalespersonRoleUpdateService;
import cn.shopex.ecshopx.salesperson.service.SalespersonSignLogListService;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonComplaintReplyActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonComplaintReplyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonComplaintReplySuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonDistributorAddActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonDistributorAddBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonDistributorAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonDistributorUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonDistributorUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonDistributorUpdateBodyDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonDistributorUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonRoleListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonRoleListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonRoleUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonRoleUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonRoleUpdateBodyDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonRoleUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonSalesmansActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonSalesmansSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonShopsGetinfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonShopsGetinfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonSignlogsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonSignlogsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonShopsCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonShopsCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonShopsCreateBodyDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonShopsCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonShopsDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonShopsDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonShopsDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonShopsUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonShopsUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonShopsUpdateBodyDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonShopsUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonSignlogsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonShopsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonShopsListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonShopsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonRelShopListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonRelShopListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonComplaintListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.salesperson.api.admin.v1.doc.SalespersonComplaintListActivatedFailEnvelopeDoc;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true
)
@AdminAuth
@ShopLog
@Tag(name = "管理端-导购员", description = "导购员管理/客诉列表与回复（salesperson）")
@RestController("salespersonAdminV1Salesperson")
@RequestMapping("/api/v1")
public class SalespersonController {

	private final AdminSalespersonCreateService adminSalespersonCreateService;
	private final AdminSalespersonUpdateService adminSalespersonUpdateService;
	private final AdminSalespersonDeleteService adminSalespersonDeleteService;
	private final SalemanCustomerComplaintReplyService salemanCustomerComplaintReplyService;
	private final SalemanCustomerComplaintListService salemanCustomerComplaintListService;
	private final DistributorShoppingGuideAddService distributorShoppingGuideAddService;
	private final DistributorShoppingGuideUpdateService distributorShoppingGuideUpdateService;
	private final SalespersonRoleUpdateService salespersonRoleUpdateService;
	private final SalespersonRoleListService salespersonRoleListService;
	private final DistributorSalesmanListService distributorSalesmanListService;
	private final SalespersonGetInfoService salespersonGetInfoService;
	private final SalespersonRelShopListService salespersonRelShopListService;
	private final SalespersonSignLogListService salespersonSignLogListService;
	private final SalespersonListService salespersonListService;

	public SalespersonController(AdminSalespersonCreateService adminSalespersonCreateService,
			AdminSalespersonUpdateService adminSalespersonUpdateService,
			AdminSalespersonDeleteService adminSalespersonDeleteService,
			SalemanCustomerComplaintReplyService salemanCustomerComplaintReplyService,
			SalemanCustomerComplaintListService salemanCustomerComplaintListService,
			DistributorShoppingGuideAddService distributorShoppingGuideAddService,
			DistributorShoppingGuideUpdateService distributorShoppingGuideUpdateService,
			SalespersonRoleUpdateService salespersonRoleUpdateService,
			SalespersonRoleListService salespersonRoleListService,
			DistributorSalesmanListService distributorSalesmanListService,
			SalespersonGetInfoService salespersonGetInfoService,
			SalespersonRelShopListService salespersonRelShopListService,
			SalespersonSignLogListService salespersonSignLogListService,
			SalespersonListService salespersonListService) {
		this.adminSalespersonCreateService = adminSalespersonCreateService;
		this.adminSalespersonUpdateService = adminSalespersonUpdateService;
		this.adminSalespersonDeleteService = adminSalespersonDeleteService;
		this.salemanCustomerComplaintReplyService = salemanCustomerComplaintReplyService;
		this.salemanCustomerComplaintListService = salemanCustomerComplaintListService;
		this.distributorShoppingGuideAddService = distributorShoppingGuideAddService;
		this.distributorShoppingGuideUpdateService = distributorShoppingGuideUpdateService;
		this.salespersonRoleUpdateService = salespersonRoleUpdateService;
		this.salespersonRoleListService = salespersonRoleListService;
		this.distributorSalesmanListService = distributorSalesmanListService;
		this.salespersonGetInfoService = salespersonGetInfoService;
		this.salespersonRelShopListService = salespersonRelShopListService;
		this.salespersonSignLogListService = salespersonSignLogListService;
		this.salespersonListService = salespersonListService;
	}

	@Operation(
			summary = "获取店铺导购员列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id/merchant_id/operator_type 取 JWT。"
							+ "入参 6 query 全可选：distributor_id（覆盖店铺范围，字符串精确）、salesman_name/mobile（**对加密列 like——明文关键词通常不命中**）、"
							+ "is_valid（传值精确；缺省排除 delete）、page（非数字 → 1）、pageSize（**≤0/非数字 → 全量**）。"
							+ "operator_type=merchant → 限定其有效店铺（≤10000）；无店铺且未传 distributor_id → 恒空。"
							+ "**成功为 HTTP 200 {\"data\":{total_count,list,filter,shopIds}}（直接 Map，无 code/msg 信封键）**，"
							+ "行恒 32 键（22 下划线基础 + 10 扩展含驼峰镜像；name/mobile 解密明文；storeInfo 13 键/查无 {name:空串}；"
							+ "child_count=企微关联数、children_count=推广员下级数、role_name 查无「无角色」）。只读；GET 不触发 @ShopLog。"
							+ "@Activated(distribution.salesman.list.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "distribution.salesman.list.get")
	@Parameter(name = "distributor_id", in = ParameterIn.QUERY, required = false,
			description = "店铺 ID（非空白覆盖 merchant 店铺范围；字符串精确匹配 shop_id）",
			schema = @Schema(type = "string"), example = "5")
	@Parameter(name = "salesman_name", in = ParameterIn.QUERY, required = false,
			description = "姓名模糊筛选（**对加密列 like，明文关键词通常不命中**）",
			schema = @Schema(type = "string"), example = "李四")
	@Parameter(name = "mobile", in = ParameterIn.QUERY, required = false,
			description = "手机号模糊筛选（同上，对加密列 like）",
			schema = @Schema(type = "string"), example = "139")
	@Parameter(name = "is_valid", in = ParameterIn.QUERY, required = false,
			description = "有效标记（传值精确 eq；缺省 → is_valid != delete）",
			schema = @Schema(type = "string"), example = "true")
	@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
			description = "页码（非数字/缺省 → 1；仅 pageSize>0 生效）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
			description = "每页条数（**≤0/非数字/缺省 → 全量返回**；>0 分页）",
			schema = @Schema(type = "string"), example = "20")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{total_count,list,filter,shopIds}}（**无 code/msg 信封键**；行 32 键）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。无业务 422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonSalesmansSuccessEnvelopeDoc.class,
													SalespersonSalesmansActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 行（32 键含 storeInfo 13 键；filter 回显）",
													value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"salesperson_id\":12,\"company_id\":1,\"shop_id"
															+ "\":\"5\",\"shop_name\":\"示例门店\",\"name\":\"李四\",\"mobile\":\"13900139000\",\"salesperson"
															+ "_type\":\"shopping_guide\",\"created_time\":\"1764892800\",\"user_id\":1001,\"is_valid\""
															+ ":\"true\",\"role\":\"1\",\"number\":\"\",\"friend_count\":0,\"avatar\":null,\"work_useri"
															+ "d\":null,\"work_clear_userid\":null,\"work_configid\":null,\"work_qrcode_configid\":null"
															+ ",\"salesperson_job\":\"\",\"employee_status\":1,\"created\":1764892800,\"updated\":null,"
															+ "\"salesman_name\":\"李四\",\"child_count\":3,\"children_count\":0,\"promoter_id\":0,\"sale"
															+ "spersonId\":12,\"companyId\":1,\"storeInfo\":{\"address\":\"示例路 1 号\",\"name\":\"示例门店\","
															+ "\"shop_code\":\"S001\",\"mobile\":\"02100000000\",\"contact\":\"王店长\",\"distributor_id\""
															+ ":5,\"logo\":null,\"hour\":\"09:00-18:00\",\"parent_distributor_id\":0,\"lng\":\"\",\"lat"
															+ "\":\"\",\"is_distributor\":1,\"is_default\":0},\"createdTime\":\"1764892800\",\"role_nam"
															+ "e\":\"发货管理\",\"salespersonType\":\"shopping_guide\"}],\"filter\":{\"company_id\":1,\"sal"
															+ "esperson_type\":\"shopping_guide\",\"is_valid|neq\":\"delete\"},\"shopIds\":[]}}"),
									@ExampleObject(
											name = "empty",
											summary = "无导购员",
											value =
													"{\"data\":{\"total_count\":0,\"list\":[],\"filter\":{\"company_id\":1,\"salesperson_type\":\"shopping_guide\",\"is_valid|neq\":\"delete\"},\"shopIds\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.salesman.list.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.salesman.list.get")
	@GetMapping(value = "/distributor/salesmans", name = "获取店铺导购员列表")
	public ResponseEntity<Map<String, Object>> getSalesmanList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorId,
			@Parameter(hidden = true) @RequestParam(value = "salesman_name", required = false) String salesmanName,
			@Parameter(hidden = true) @RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(value = "is_valid", required = false) String isValid,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSize) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) raw;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}

		Map<String, Object> body = distributorSalesmanListService.getSalesmanList(userData, distributorId,
				salesmanName, mobile, isValid, page, pageSize);
		return ResponseEntity.ok(Map.of("data", body));
	}

	@Operation(
			summary = "更新店铺导购员",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "path：salesmanId（非数字/查无/非 shopping_guide → 422「更新的人员不存在」）。"
							+ "JSON body（query/form 同名键合并，body 覆盖）：全部可选——mobile（同店他人占用 → 422「当前手机号已经已绑定」原文叠字；不校验会员）、"
							+ "salesman_name/is_valid（原样字符串）非空白才更新；role 宽松前导数字 **0/缺省不更新**；"
							+ "distributor_id query 多值与 body 数组合并去重（非数字 → 422「distributor_id 格式错误」；**非空全删重建关联 store_type=distributor**，不校验店铺存在）。"
							+ "**成功为 HTTP 200 {\"data\":{status:true,mobileFindData:{}}}（直接 Map，无 code/msg 信封键；mobileFindData 恒空对象）**。"
							+ "副作用（TransactionTemplate）：UPDATE（updated=now；0 行 → 422「未查询到更新数据」）+ 关联重建。PUT 触发 @ShopLog。"
							+ "@Activated(distribution.salesman.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "distribution.salesman.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonDistributorUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "离职并改挂 2 店铺",
															value = "{\"is_valid\":\"false\",\"role\":2,\"distributor_id\":[5,6]}"))))
	@Parameter(
			name = "salesmanId",
			in = ParameterIn.PATH,
			required = true,
			description = "导购员 ID（非数字/查无/非 shopping_guide → 422「更新的人员不存在」）",
			schema = @Schema(type = "string"),
			example = "12")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{status:true,mobileFindData:{}}}（**无 code/msg 信封键**）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 SalespersonDistributorUpdateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonDistributorUpdateSuccessEnvelopeDoc.class,
													SalespersonDistributorUpdateBizFailEnvelopeDoc.class,
													SalespersonDistributorUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（mobileFindData 恒 {}）",
											value = "{\"data\":{\"status\":true,\"mobileFindData\":{}}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "人员查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"更新的人员不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号同店占用（嵌入 422，原文叠字）",
											value = "{\"data\":{\"message\":\"当前手机号已经已绑定\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.salesman.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字/DB 异常（事务回滚后）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.salesman.update")
	@PutMapping(value = "/distributor/salesman/{salesmanId}", name = "更新店铺导购员")
	public ResponseEntity<Map<String, Object>> updateSalesman(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("salesmanId") String salesmanId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) raw;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		Map<String, Object> merged = mergeInputForCreateSalesperson(request, body);
		String mobile = trimToOptional(merged.get("mobile"));
		String name = trimToOptional(merged.get("salesman_name"));
		List<Long> distributorIds = mergeIdList(request, merged, "distributor_id");
		String isValid = trimToOptional(merged.get("is_valid"));

		Object roleRaw = merged.get("role");
		String roleText = roleRaw == null ? "" : String.valueOf(roleRaw).trim();
		long roleVal = roleText.isEmpty() ? 0L : LeadingNumberParser.parseAsLong(roleText);
		Long roleOpt = roleVal != 0L ? roleVal : null;

		Map<String, Object> payload = distributorShoppingGuideUpdateService.updateSalesman(companyId, salesmanId,
				mobile, name, isValid, roleOpt, distributorIds);
		return ResponseEntity.ok(Map.of("data", payload));
	}

	@Operation(
			summary = "获取店铺导购员权限集合",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ @Activated 菜单校验；"
							+ "**方法体不读 Operator JWT**（无 company_id 校验）。无入参。"
							+ "**成功为 HTTP 200 {\"data\":map}（直接 Map，无 code/msg 信封键）**，data 为硬编码键控 Map："
							+ "1=发货管理、2=导购数据、3=售后管理、4=订单操作记录（每项 key/name 字符串）。纯静态只读；GET 不触发 @ShopLog。"
							+ "@Activated(distribution.salesman.role.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "distribution.salesman.role.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{1..4:{key,name}}}（**无 code/msg 信封键**）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。无业务 422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonRoleListSuccessEnvelopeDoc.class,
													SalespersonRoleListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "4 项固定权限",
													value =
													"{\"data\":{\"1\":{\"key\":\"1\",\"name\":\"发货管理\"},\"2\":{\"key\":\"2\",\"name\":\"导购数据"
															+ "\"},\"3\":{\"key\":\"3\",\"name\":\"售后管理\"},\"4\":{\"key\":\"4\",\"name\":\"订单操作记录\"}}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.salesman.role.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器）：缺失/非法 Authorization、token 过期/解析失败 → Dingo "
								+ "{data:{message,status_code:401}}（无 code 键）。方法体无 UnauthorizedException 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.salesman.role.list")
	@GetMapping(value = "/distributor/salesman/role", name = "获取店铺导购员权限集合")
	public ResponseEntity<Map<String, Object>> getSalesmanRoleList() {
		return ResponseEntity.ok(Map.of("data", salespersonRoleListService.getSalesmanRoleList()));
	}

	@Operation(
			summary = "更新店铺导购员权限",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "path：salesmanId（空白/非数字/查无 → 422「更新的人员不存在」；**不限定 salesperson_type**）。"
							+ "JSON body（query/form 同名键合并，body 覆盖）：role 可选——**缺省/null → 字符串 0（清空权限）**；否则 String.valueOf 原样落库不校验。"
							+ "**成功为 HTTP 200 {\"data\":{\"status\":true}}（直接 Map，无 code/msg 信封键）**。"
							+ "副作用（@Transactional）：UPDATE 仅 role 列（**不写 updated**；0 行 → 422「未查询到更新数据」）。PUT 触发 @ShopLog。"
							+ "@Activated(distribution.salesman.role.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "distribution.salesman.role.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonRoleUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "role-update-body",
															summary = "授予发货管理权限",
															value = "{\"role\":\"1\"}"))))
	@Parameter(
			name = "salesmanId",
			in = ParameterIn.PATH,
			required = true,
			description = "导购员 ID（空白/非数字/查无 → 422「更新的人员不存在」）",
			schema = @Schema(type = "string"),
			example = "12")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{\"status\":true}}（**无 code/msg 信封键**）。"
								+ "业务失败：data.status_code=422（更新的人员不存在 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonRoleUpdateSuccessEnvelopeDoc.class,
													SalespersonRoleUpdateBizFailEnvelopeDoc.class,
													SalespersonRoleUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "人员查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"更新的人员不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.salesman.role.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字/DB 异常（事务回滚后）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.salesman.role.update")
	@PutMapping(value = "/distributor/salesman/role/{salesmanId}", name = "更新店铺导购员权限")
	public ResponseEntity<Map<String, Object>> updateSalesmanRole(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("salesmanId") String salesmanId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) raw;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		Map<String, Object> merged = mergeInputForCreateSalesperson(request, body);
		String roleStr;
		if (!merged.containsKey("role") || merged.get("role") == null) {
			roleStr = "0";
		} else {
			roleStr = String.valueOf(merged.get("role"));
		}

		salespersonRoleUpdateService.updateSalesmanRole(companyId, salesmanId, roleStr);
		return ResponseEntity.ok(Map.of("data", Map.of("status", true)));
	}

	@Operation(
			summary = "新增店铺导购员",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "入参 5 query/form（getParameterValues 首非空值）：mobile/salesman_name 必填（422 各文案）；"
							+ "distributor_id **必填可多值**（全空白 → 422；单值精确/多值 IN 取第一行；非法/查无 → 422「店铺未开启业务员配置！」）；"
							+ "role/employee_status 可选（LeadingNumberParser 宽松解析，缺省 0/1）。"
							+ "手机号须为会员（422「当前手机号还不是会员」）；同店同会员/同手机号重复 → 422。"
							+ "**成功为 HTTP 200 {\"data\":row}（直接 Map，无 code/msg 信封键）**，row 恒 22 键（name/mobile 解密明文；id 类字符串；role int）。"
							+ "副作用（TransactionTemplate）：INSERT shop_salesperson（加密存储）+ shop_id>0 时 INSERT shops_rel_salesperson；"
							+ "事务外 upsert promoter。POST 触发 @ShopLog。"
							+ "@Activated(distribution.salesman.add) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "distribution.salesman.add")
	@Parameter(name = "mobile", in = ParameterIn.QUERY, required = true,
			description = "手机号（**必填非空**；须为公司会员否则 422「当前手机号还不是会员」；同店已绑定 → 422「当前手机号已绑定」）",
			schema = @Schema(type = "string"), example = "13900139000")
	@Parameter(name = "salesman_name", in = ParameterIn.QUERY, required = true,
			description = "导购员姓名（**必填非空**；否则 422「请填写导购员姓名」；加密存储）",
			schema = @Schema(type = "string"), example = "李四")
	@Parameter(name = "distributor_id", in = ParameterIn.QUERY, required = true,
			description = "所属店铺 ID（**必填可多值**（重复参数）；全空白 → 422「请选择导购员所属店铺」；单值精确/多值 IN 取第一行；非法/查无 → 422「店铺未开启业务员配置！」）",
			schema = @Schema(type = "string"), example = "5")
	@Parameter(name = "role", in = ParameterIn.QUERY, required = false,
			description = "角色（可选；宽松取前导数字，缺省 0；越界钳制 int）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(name = "employee_status", in = ParameterIn.QUERY, required = false,
			description = "在职状态（可选；宽松取前导数字，缺省 1）",
			schema = @Schema(type = "string"), example = "1")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":row}（22 键，**无 code/msg 信封键**）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 SalespersonDistributorAddBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonDistributorAddSuccessEnvelopeDoc.class,
													SalespersonDistributorAddBizFailEnvelopeDoc.class,
													SalespersonDistributorAddActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（22 键行）",
													value =
													"{\"data\":{\"salesperson_id\":\"12\",\"name\":\"李四\",\"mobile\":\"13900139000\",\"create"
															+ "d_time\":1764892800,\"salesperson_type\":\"shopping_guide\",\"company_id\":\"1\",\"user_"
															+ "id\":\"1001\",\"child_count\":0,\"is_valid\":\"true\",\"shop_id\":\"5\",\"shop_name\":nu"
															+ "ll,\"number\":\"\",\"friend_count\":0,\"avatar\":null,\"work_userid\":null,\"work_config"
															+ "id\":null,\"work_qrcode_configid\":null,\"role\":1,\"salesperson_job\":\"\",\"employee_s"
															+ "tatus\":1,\"created\":1764892800,\"updated\":1764892800}}"),
									@ExampleObject(
											name = "fail-member",
											summary = "手机号非会员（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前手机号还不是会员\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-dup",
											summary = "同店重复添加（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前会员已添加！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.salesman.add】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.salesman.add")
	@PostMapping(value = "/distributor/salesman", name = "新增店铺导购员")
	public ResponseEntity<Map<String, Object>> addSalesman(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) raw;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		String mobile = firstNonBlank(request.getParameterValues("mobile"));
		String salesmanName = firstNonBlank(request.getParameterValues("salesman_name"));
		String role = firstOrNull(request.getParameterValues("role"));
		String employeeStatus = firstOrNull(request.getParameterValues("employee_status"));

		Map<String, Object> data = distributorShoppingGuideAddService.addSalesman(companyId, mobile, salesmanName,
				request.getParameterValues("distributor_id"), role, employeeStatus);
		return ResponseEntity.ok(Map.of("data", data));
	}

	@Operation(
			summary = "导购员客诉列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT（非数字 → 真实 500）。"
							+ "入参 7 query 全可选：page/pageSize（trim 后非数字/缺省 → 0；**pageSize ≤0 → 全量返回**；>0 分页，page 0 交 MP 归一第 1 页）、"
							+ "user_name/user_mobile/saleman_name/saleman_mobile（非空白才筛选；**原样值再包 %…% 传 like——值内 % 会双重包裹**）、"
							+ "reply_status（非空才筛选：0 → false、1 → true、其他整数非 0 → true、非数字 → false）。"
							+ "**成功为 HTTP 200 {\"data\":{total_count,list}}（直接 Map，无 code/msg ApiResult 信封键）**，行恒 21 键（手机号明文，无 @DataPass）。"
							+ "只读；GET 不触发 @ShopLog。"
							+ "@Activated(distribution.salesmancustomercomplaints.list.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "distribution.salesmancustomercomplaints.list.get")
	@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
			description = "页码（非数字/缺省 → 0 → MP 归一第 1 页；仅 pageSize>0 生效）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
			description = "每页条数（**≤0/非数字/缺省 → 全量返回不分页**；>0 分页）",
			schema = @Schema(type = "string"), example = "20")
	@Parameter(name = "user_name", in = ParameterIn.QUERY, required = false,
			description = "会员名模糊筛选（非空白才生效；原样值包 %…% like）",
			schema = @Schema(type = "string"), example = "张三")
	@Parameter(name = "user_mobile", in = ParameterIn.QUERY, required = false,
			description = "会员手机号模糊筛选（同上）",
			schema = @Schema(type = "string"), example = "138")
	@Parameter(name = "saleman_name", in = ParameterIn.QUERY, required = false,
			description = "导购员名模糊筛选（同上）",
			schema = @Schema(type = "string"), example = "李四")
	@Parameter(name = "saleman_mobile", in = ParameterIn.QUERY, required = false,
			description = "导购员手机号模糊筛选（同上）",
			schema = @Schema(type = "string"), example = "139")
	@Parameter(name = "reply_status", in = ParameterIn.QUERY, required = false,
			description = "回复状态筛选（空串忽略；0 → 未回复；1/非 0 整数 → 已回复；非数字 → 未回复）",
			schema = @Schema(type = "string"), example = "0")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{total_count,list}}（**无 code/msg 信封键**）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。无业务 422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonComplaintListSuccessEnvelopeDoc.class,
													SalespersonComplaintListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 条未回复客诉（21 键行）",
													value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"user_id\":1001,\"company_id\":1,\"use"
															+ "r_name\":\"张三\",\"user_mobile\":\"13800138000\",\"saleman_id\":5,\"saleman_name\":\"李四\""
															+ ",\"saleman_avatar\":\"https://cdn.example.com/avatar.jpg\",\"saleman_mobile\":\"13900139"
															+ "000\",\"distributor_id\":5,\"saleman_distribution_name\":\"示例门店\",\"complaints_content\""
															+ ":\"服务态度差\",\"complaints_images\":\"\",\"reply_status\":0,\"reply_content\":null,\"reply_"
															+ "time\":0,\"reply_operator_id\":0,\"reply_operator_name\":\"\",\"reply_operator_mobile\":"
															+ "\"\",\"created\":1764892800,\"updated\":null}]}}"),
									@ExampleObject(
											name = "empty",
											summary = "无客诉",
											value = "{\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.salesmancustomercomplaints.list.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null →「未登录」→ unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NumberFormatException）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.salesmancustomercomplaints.list.get")
	@GetMapping(value = "/distributor/salemanCustomerComplaints", name = "导购员客诉列表")
	@SuppressWarnings("unused")
	public ResponseEntity<Map<String, Object>> getSalemanCustomerComplaintsList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSize,
			@Parameter(hidden = true) @RequestParam(value = "user_name", required = false) String userName,
			@Parameter(hidden = true) @RequestParam(value = "user_mobile", required = false) String userMobile,
			@Parameter(hidden = true) @RequestParam(value = "saleman_name", required = false) String salemanName,
			@Parameter(hidden = true) @RequestParam(value = "saleman_mobile", required = false) String salemanMobile,
			@Parameter(hidden = true) @RequestParam(value = "reply_status", required = false) String replyStatus) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) raw;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		String pageTrim = page == null ? "" : page.trim();
		String pageSizeTrim = pageSize == null ? "" : pageSize.trim();

		String userNameForFilter = filterContainsRawIfPresent(request, "user_name");
		String userMobileForFilter = filterContainsRawIfPresent(request, "user_mobile");
		String salemanNameForFilter = filterContainsRawIfPresent(request, "saleman_name");
		String salemanMobileForFilter = filterContainsRawIfPresent(request, "saleman_mobile");

		String rawReplyStatus = request.getParameter("reply_status");
		String replyStatusForFilter = null;
		if (rawReplyStatus != null && !rawReplyStatus.isEmpty()) {
			replyStatusForFilter = rawReplyStatus;
		}

		Map<String, Object> body = salemanCustomerComplaintListService.getSalemanCustomerComplaintsList(companyId,
				userNameForFilter, userMobileForFilter, salemanNameForFilter, salemanMobileForFilter,
				replyStatusForFilter, pageTrim, pageSizeTrim);
		return ResponseEntity.ok(Map.of("data", body));
	}

	@Operation(
			summary = "回复导购员客诉",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "入参 2 query（form query 同名等价）：reply_id（空白 → 422「未知的回复对象」；非整数/超 int → 422「未查询到更新数据」）、"
							+ "reply_content（空白 → 422「请输入回复内容」；**>255 字（codePoint）→ 422**；校验顺序：长度 → id → 内容）。"
							+ "id+company 查无/UPDATE 0 行/重查消失 → 422「未查询到更新数据」；旧回复 JSON 非法 → 422「客诉历史回复格式异常」。"
							+ "**成功为 HTTP 200 {\"data\":row}（直接 Map，无 code/msg 信封键）**，row=重查 21 键行"
							+ "（**reply_content 为历史回复 JSON 数组字符串**（元素 5 键），reply_status=1）。"
							+ "副作用（@Transactional）：UPDATE 客诉行（历史追加，操作员信息取 JWT username/mobile/operator_id）。POST 触发 @ShopLog。"
							+ "@Activated(distribution.salesmancustomercomplaints.reply) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "distribution.salesmancustomercomplaints.reply")
	@Parameter(name = "reply_id", in = ParameterIn.QUERY, required = true,
			description = "客诉 ID（**必填**；空白 → 422「未知的回复对象」；非整数/超 int 范围 → 422「未查询到更新数据」）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(name = "reply_content", in = ParameterIn.QUERY, required = true,
			description = "回复内容（**必填非空且 ≤255 字**（trim 后 codePoint）；超长 → 422「回复内容不能超过255个字符」；空白 → 422「请输入回复内容」）",
			schema = @Schema(type = "string"), example = "已联系门店处理")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":row}（21 键重查行，**无 code/msg 信封键**）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 SalespersonComplaintReplyBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonComplaintReplySuccessEnvelopeDoc.class,
													SalespersonComplaintReplyBizFailEnvelopeDoc.class,
													SalespersonComplaintReplyActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "回复成功（reply_content 历史 JSON 数组字符串）",
													value =
													"{\"data\":{\"id\":1,\"user_id\":1001,\"company_id\":1,\"user_name\":\"张三\",\"user_mobile"
															+ "\":\"13800138000\",\"saleman_id\":5,\"saleman_name\":\"李四\",\"saleman_avatar\":\"https:/"
															+ "/cdn.example.com/avatar.jpg\",\"saleman_mobile\":\"13900139000\",\"distributor_id\":5,\""
															+ "saleman_distribution_name\":\"示例门店\",\"complaints_content\":\"服务态度差\",\"complaints_image"
															+ "s\":\"\",\"reply_status\":1,\"reply_content\":\"[{\\\"reply_operator_id\\\":9,\\\"reply_"
															+ "operator_name\\\":\\\"客服小王\\\",\\\"reply_operator_mobile\\\":\\\"13700137000\\\",\\\"rep"
															+ "ly_time\\\":1764896400,\\\"reply_content\\\":\\\"已联系门店处理\\\"}]\",\"reply_time\":17648964"
															+ "00,\"reply_operator_id\":9,\"reply_operator_name\":\"客服小王\",\"reply_operator_mobile\":\""
															+ "13700137000\",\"created\":1764892800,\"updated\":1764896400}}"),
									@ExampleObject(
											name = "fail-content",
											summary = "回复内容空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"请输入回复内容\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "客诉查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【distribution.salesmancustomercomplaints.reply】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "distribution.salesmancustomercomplaints.reply")
	@PostMapping(value = "/distributor/salemanCustomerComplaints", name = "回复导购员客诉")
	public ResponseEntity<Map<String, Object>> replySalemanCustomerComplaints(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "reply_id", required = false) String replyId,
			@Parameter(hidden = true) @RequestParam(value = "reply_content", required = false) String replyContent) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) raw;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}

		String replyIdTrim = replyId == null ? "" : replyId.trim();
		String replyContentTrim = replyContent == null ? "" : replyContent.trim();

		if (StringUtils.hasText(replyContentTrim)
				&& replyContentTrim.codePointCount(0, replyContentTrim.length()) > 255) {
			throw new ResourceException("回复内容不能超过255个字符");
		}
		if (!StringUtils.hasText(replyIdTrim)) {
			throw new ResourceException("未知的回复对象");
		}
		if (!StringUtils.hasText(replyContentTrim)) {
			throw new ResourceException("请输入回复内容");
		}

		int id = parseComplaintReplyIdOrThrow(replyIdTrim);

		Map<String, Object> row = salemanCustomerComplaintReplyService.replySalemanCustomerComplaints(id,
				replyContentTrim, userData);
		return ResponseEntity.ok(Map.of("data", row));
	}

	@Operation(
			summary = "添加门店人员",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "JSON body（query 同名键合并，body 覆盖）：name/mobile 必填（加密存储）；salesperson_type 空白 → admin（不校验枚举）；"
							+ "**shop_id 与 distributor_id 互斥**（同时非空 → 422「不可同时选择门店和店铺」；均空 → 422「请填写必填信息」）；"
							+ "多值合并去重（非数字 → 422「{name} 格式错误」）；**JWT shop_ids/distributor_ids 范围越界 → 嵌入 403「门店权限不足」/「店铺权限不足」**；"
							+ "同类型手机号已绑定 → 422「当前手机号已经已绑定为管理员/核销员」（原文叠字）。"
							+ "**成功为 HTTP 200 {\"data\":{\"status\":true}}（直接 Map，无 code/msg 信封键）**。"
							+ "副作用（@Transactional）：INSERT shop_salesperson（shop_id=首个门店 ID 或 0）+ 逐条 INSERT 关联（store_type=shop/distributor）。POST 触发 @ShopLog。"
							+ "@Activated(shop.salesperson.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shop.salesperson.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonShopsCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "添加管理员挂 2 店铺",
															value =
																	"{\"name\":\"王五\",\"mobile\":\"13700137000\",\"salesperson_type\":\"admin\",\"distributor_id\":[5,6]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{\"status\":true}}（**无 code/msg 信封键**）。"
								+ "业务/参数失败：data.status_code=422；JWT 范围越界：data.status_code=403（门店/店铺权限不足）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonShopsCreateSuccessEnvelopeDoc.class,
													SalespersonShopsCreateBizFailEnvelopeDoc.class,
													SalespersonShopsCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "添加成功",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-exclusive",
											summary = "两类 ID 同传（嵌入 422）",
											value = "{\"data\":{\"message\":\"不可同时选择门店和店铺\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "JWT 店铺范围越界（嵌入 403）",
											value = "{\"data\":{\"message\":\"店铺权限不足\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shop.salesperson.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常（事务回滚后）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shop.salesperson.create")
	@PostMapping(value = "/shops/salesperson", name = "添加门店人员")
	public ResponseEntity<Map<String, Object>> createSalesperson(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) raw;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		Map<String, Object> merged = mergeInputForCreateSalesperson(request, body);
		String name = trimToOptional(merged.get("name"));
		String mobile = trimToOptional(merged.get("mobile"));
		String salespersonType = trimToOptional(merged.get("salesperson_type"));
		if (!StringUtils.hasText(salespersonType)) {
			salespersonType = "admin";
		}
		List<Long> shopIds = mergeIdList(request, merged, "shop_id");
		List<Long> distributorIds = mergeIdList(request, merged, "distributor_id");

		adminSalespersonCreateService.createSalesperson(companyId, userData, name, mobile, salespersonType, shopIds,
				distributorIds);
		return ResponseEntity.ok(Map.of("data", Map.of("status", true)));
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<?> handleBadRequest(BadRequestException ex) {
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
		return dingo422(ex.getMessage(), ex.getFieldErrors(), statusCode);
	}

	@ExceptionHandler(ResourceException.class)
	public ResponseEntity<?> handleResource(ResourceException ex) {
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

	private static Map<String, Object> mergeInputForCreateSalesperson(HttpServletRequest request,
			Map<String, Object> body) {
		LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
		if (body != null) {
			input.putAll(body);
		}
		return input;
	}

	private static Map<String, Object> parameterMapToMap(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		for (Map.Entry<String, String[]> e : request.getParameterMap().entrySet()) {
			String k = e.getKey();
			if ("shop_id".equals(k) || "distributor_id".equals(k)) {
				List<String> vals = collectTrimmedParameterValues(request, k);
				if (!vals.isEmpty()) {
					m.put(k, vals.size() == 1 ? vals.get(0) : vals);
				}
			} else {
				String[] v = e.getValue();
				if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
					m.put(k, v[0]);
				}
			}
		}
		return m;
	}

	private static List<String> collectTrimmedParameterValues(HttpServletRequest request, String name) {
		String[] arr = request.getParameterValues(name);
		List<String> vals = new ArrayList<>();
		if (arr == null) {
			return vals;
		}
		for (String s : arr) {
			if (s != null && StringUtils.hasText(s.trim())) {
				vals.add(s.trim());
			}
		}
		return vals;
	}

	private static List<Long> mergeIdList(HttpServletRequest request, Map<String, Object> merged, String paramName) {
		LinkedHashSet<Long> out = new LinkedHashSet<>();
		addLongIdsFromParameterValues(request, paramName, out);
		addLongIdsFromMergedValue(merged.get(paramName), out, paramName);
		return new ArrayList<>(out);
	}

	private static void addLongIdsFromParameterValues(HttpServletRequest request, String paramName,
			LinkedHashSet<Long> out) {
		for (String s : collectTrimmedParameterValues(request, paramName)) {
			out.add(parseLongId(s, paramName));
		}
	}

	private static void addLongIdsFromMergedValue(Object v, LinkedHashSet<Long> out, String paramName) {
		if (v == null) {
			return;
		}
		if (v instanceof List<?> list) {
			for (Object el : list) {
				if (el == null) {
					continue;
				}
				if (el instanceof Number n) {
					out.add(n.longValue());
				} else {
					String s = String.valueOf(el).trim();
					if (StringUtils.hasText(s)) {
						out.add(parseLongId(s, paramName));
					}
				}
			}
			return;
		}
		if (v instanceof Number n) {
			out.add(n.longValue());
			return;
		}
		String s = String.valueOf(v).trim();
		if (StringUtils.hasText(s)) {
			out.add(parseLongId(s, paramName));
		}
	}

	private static long parseLongId(String s, String paramName) {
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			throw new BadRequestException(paramName + " 格式错误", 422);
		}
	}

	private static String trimToOptional(Object o) {
		if (o == null) {
			return "";
		}
		return String.valueOf(o).trim();
	}

	/**
	 * Parses {@code reply_id} as a whole-string decimal integer (complaint primary key). Non-numeric values or values
	 * outside {@link Integer} range are rejected with the same user-visible error as when no matching row exists.
	 */
	private static int parseComplaintReplyIdOrThrow(String replyIdTrim) {
		if (!replyIdTrim.matches("^-?\\d+$")) {
			throw new ResourceException("未查询到更新数据");
		}
		try {
			return new BigInteger(replyIdTrim).intValueExact();
		} catch (ArithmeticException e) {
			throw new ResourceException("未查询到更新数据");
		}
	}

	private static String firstNonBlank(String[] arr) {
		if (arr == null) {
			return null;
		}
		for (String s : arr) {
			if (s != null && StringUtils.hasText(s.trim())) {
				return s.trim();
			}
		}
		return null;
	}

	private static String firstOrNull(String[] arr) {
		if (arr == null || arr.length == 0) {
			return null;
		}
		return arr[0];
	}

	/** Present for filtering when the parameter exists and trim is non-empty; value passed through untrimmed. */
	private static String filterContainsRawIfPresent(HttpServletRequest request, String name) {
		String raw = request.getParameter(name);
		if (raw == null) {
			return null;
		}
		if (raw.trim().isEmpty()) {
			return null;
		}
		return raw;
	}

	@Operation(
			summary = "获取所有门店人员列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "入参 6 query（getParameterMap 合并）：shop_id/distributor_id（**可多值；请求优先，缺省回退 JWT shop_ids/distributor_ids**；"
							+ "非数字 → 422「{name} 格式错误」；distributor 绑定命中空 → 整体空）、mobile（**加密值 %…% like——部分号码不命中**）、"
							+ "salesperson_type（精确 eq，缺省不过滤类型/is_valid）、page（非数字/＜1 → 1）、pageSize（缺省/非数字 → 20；**≤0 → 全量**）。"
							+ "**@DataPass：X-Datapass-Block truthy → name maskTruename/mobile maskMobile 掩码（salesman_name 镜像不掩码）**。"
							+ "**成功为 HTTP 200 {\"data\":{total_count,list,datapass_block}}（直接 Map，无 code/msg 信封键）**，行恒 32 键。只读；GET 不触发 @ShopLog。"
							+ "@Activated(shop.salesperson.lists) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shop.salesperson.lists")
	@Parameter(name = "shop_id", in = ParameterIn.QUERY, required = false,
			description = "门店 ID（可多值；缺省回退 JWT shop_ids；非数字 → 422「shop_id 格式错误」）",
			schema = @Schema(type = "string"), example = "5")
	@Parameter(name = "distributor_id", in = ParameterIn.QUERY, required = false,
			description = "店铺 ID（可多值；缺省回退 JWT distributor_ids；绑定命中空 → 整体空；非数字 → 422）",
			schema = @Schema(type = "string"), example = "5")
	@Parameter(name = "mobile", in = ParameterIn.QUERY, required = false,
			description = "手机号（加密值 %…% like；须完整号码才可能命中）",
			schema = @Schema(type = "string"), example = "13700137000")
	@Parameter(name = "salesperson_type", in = ParameterIn.QUERY, required = false,
			description = "人员类型（精确 eq：admin/shopping_guide；缺省不过滤）",
			schema = @Schema(type = "string"), example = "admin")
	@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
			description = "页码（非数字/＜1 → 1）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
			description = "每页条数（缺省/非数字 → 20；**≤0 → 全量返回**）",
			schema = @Schema(type = "string"), example = "20")
	@Parameter(name = "X-Datapass-Block", in = ParameterIn.HEADER, required = false,
			description = "数据脱敏开关（truthy → name/mobile 掩码 + datapass_block=1 回显）",
			schema = @Schema(type = "string"), example = "1")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{total_count,list,datapass_block}}（**无 code/msg 信封键**；行 32 键）。"
								+ "参数失败：data.status_code=422（shop_id/distributor_id 格式错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonShopsListSuccessEnvelopeDoc.class,
													SalespersonShopsListBizFailEnvelopeDoc.class,
													SalespersonShopsListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 行（32 键；datapass_block=0 明文）",
													value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"salesperson_id\":12,\"company_id\":1,\"shop_id"
															+ "\":\"5\",\"shop_name\":\"示例门店\",\"name\":\"王五\",\"mobile\":\"13700137000\",\"salesperson"
															+ "_type\":\"admin\",\"created_time\":\"1764892800\",\"user_id\":1001,\"is_valid\":\"true\""
															+ ",\"role\":\"1\",\"number\":\"\",\"friend_count\":0,\"avatar\":null,\"work_userid\":null,"
															+ "\"work_clear_userid\":null,\"work_configid\":null,\"work_qrcode_configid\":null,\"salesp"
															+ "erson_job\":\"\",\"employee_status\":1,\"created\":1764892800,\"updated\":null,\"salesma"
															+ "n_name\":\"王五\",\"child_count\":0,\"children_count\":0,\"promoter_id\":0,\"salespersonId"
															+ "\":12,\"companyId\":1,\"storeInfo\":{\"address\":\"示例路 1 号\",\"name\":\"示例门店\",\"shop_co"
															+ "de\":\"S001\",\"mobile\":\"02100000000\",\"contact\":\"王店长\",\"distributor_id\":5,\"logo"
															+ "\":null,\"hour\":\"09:00-18:00\",\"parent_distributor_id\":0,\"lng\":\"\",\"lat\":\"\","
															+ "\"is_distributor\":1,\"is_default\":0},\"createdTime\":\"1764892800\",\"role_name\":\"发货"
															+ "管理\",\"salespersonType\":\"admin\"}],\"datapass_block\":0}}"),
									@ExampleObject(
											name = "empty",
											summary = "无人员/绑定命中空",
											value = "{\"data\":{\"total_count\":0,\"list\":[],\"datapass_block\":0}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "shop_id 非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"shop_id 格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shop.salesperson.lists】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "shop.salesperson.lists")
	@GetMapping(value = "/shops/salesperson", name = "获取所有门店人员列表")
	public ResponseEntity<Map<String, Object>> lists(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) raw;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		Map<String, Object> merged = mergeInputForCreateSalesperson(request, null);
		List<Long> shopIdsFromRequest = mergeIdList(request, merged, "shop_id");
		List<Long> distributorIdsFromRequest = mergeIdList(request, merged, "distributor_id");
		String mobile = trimToOptional(merged.get("mobile"));
		String salespersonType = trimToOptional(merged.get("salesperson_type"));
		String pageRaw = trimToOptional(merged.get("page"));
		String pageSizeRaw = trimToOptional(merged.get("pageSize"));
		int datapassBlock = resolveDatapassBlock(request);

		Map<String, Object> body = salespersonListService.lists(companyId, userData, shopIdsFromRequest,
				distributorIdsFromRequest, StringUtils.hasText(mobile) ? mobile : null,
				StringUtils.hasText(salespersonType) ? salespersonType : null,
				StringUtils.hasText(pageRaw) ? pageRaw : null, StringUtils.hasText(pageSizeRaw) ? pageSizeRaw : null,
				datapassBlock);
		return ResponseEntity.ok(Map.of("data", body));
	}

	@Operation(
			summary = "删除门店人员",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "入参 1 path：salespersonId（空白/≤0 → 422「请填写必填信息」；**非数字 → 直接 status=true 不删除**）。"
							+ "**成功为 HTTP 200 {\"data\":{\"status\":true}}（直接 Map，无 code/msg 信封键；查无/0 行也 true，幂等）**。"
							+ "副作用（@Transactional）：物理 DELETE shop_salesperson + shops_rel_salesperson（id+company）。DELETE 触发 @ShopLog。"
							+ "@Activated(shop.salesperson.del) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shop.salesperson.del")
	@Parameter(
			name = "salespersonId",
			in = ParameterIn.PATH,
			required = true,
			description = "人员 ID（空白/≤0 → 422「请填写必填信息」；非数字 → 不删除但返回 true）",
			schema = @Schema(type = "string"),
			example = "12")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{\"status\":true}}（**无 code/msg 信封键**；含 id 非数字/查无场景）。"
								+ "参数失败：data.status_code=422（请填写必填信息）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonShopsDeleteSuccessEnvelopeDoc.class,
													SalespersonShopsDeleteBizFailEnvelopeDoc.class,
													SalespersonShopsDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（或幂等无操作）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 空白/≤0（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写必填信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shop.salesperson.del】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常（事务回滚后）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shop.salesperson.del")
	@DeleteMapping(value = "/shops/salesperson/{salespersonId}", name = "删除门店人员")
	public ResponseEntity<Map<String, Object>> deleteSalesperson(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("salespersonId") String salespersonId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) raw;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		String sid = salespersonId == null ? "" : salespersonId.trim();
		if (!StringUtils.hasText(sid)) {
			throw new BadRequestException("请填写必填信息");
		}
		long id;
		try {
			id = Long.parseLong(sid);
		} catch (NumberFormatException e) {
			return ResponseEntity.ok(Map.of("data", Map.of("status", true)));
		}
		if (id <= 0) {
			throw new BadRequestException("请填写必填信息");
		}

		adminSalespersonDeleteService.deleteSalesperson(companyId, id);
		return ResponseEntity.ok(Map.of("data", Map.of("status", true)));
	}

	@Activated(routeAlias = "shop.salesperson.update")
	@Operation(
			summary = "更新门店人员",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "path：salespersonId（空白/≤0 → 422「请填写必填信息」；非数字 → 422「salespersonId 格式错误」）。"
							+ "JSON body（query 同名键合并，body 覆盖）：name/mobile 必填（加密更新）；salesperson_type 空白 → admin（**参与定位**）；"
							+ "**shop_id 与 distributor_id 互斥**且至少一类非空（否则 422「请填写必填信息」）；多值非数字 → 422「{name} 格式错误」；"
							+ "**JWT 范围越界 → 嵌入 403**；id+company+type 查无 → 422「更新的人员不存在」；同类型手机号他人占用 → 422 叠字文案。"
							+ "**成功为 HTTP 200 {\"data\":{\"status\":true}}（直接 Map，无 code/msg 信封键）**。"
							+ "副作用（@Transactional）：UPDATE name/mobile/updated=now（0 行 422）+ 传值列表非空时关联全删重建（**主表 shop_id 不更新**）。PUT 触发 @ShopLog。"
							+ "@Activated(shop.salesperson.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shop.salesperson.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SalespersonShopsUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改名换号并改挂店铺",
															value =
																	"{\"name\":\"王五\",\"mobile\":\"13700137000\",\"salesperson_type\":\"admin\",\"distributor_id\":[5,6]}"))))
	@Parameter(
			name = "salespersonId",
			in = ParameterIn.PATH,
			required = true,
			description = "人员 ID（空白/≤0 → 422「请填写必填信息」；非数字 → 422「salespersonId 格式错误」）",
			schema = @Schema(type = "string"),
			example = "12")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{\"status\":true}}（**无 code/msg 信封键**）。"
								+ "业务/参数失败：data.status_code=422；JWT 范围越界：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonShopsUpdateSuccessEnvelopeDoc.class,
													SalespersonShopsUpdateBizFailEnvelopeDoc.class,
													SalespersonShopsUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "人员/类型不符查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"更新的人员不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "JWT 范围越界（嵌入 403）",
											value = "{\"data\":{\"message\":\"店铺权限不足\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shop.salesperson.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常（事务回滚后）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping(value = "/shops/salesperson/{salespersonId}", name = "更新门店人员")
	public ResponseEntity<Map<String, Object>> updateSalesperson(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("salespersonId") String salespersonId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) raw;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		Map<String, Object> merged = mergeInputForCreateSalesperson(request, body);
		String sid = salespersonId == null ? "" : salespersonId.trim();
		if (!StringUtils.hasText(sid)) {
			throw new BadRequestException("请填写必填信息");
		}
		long id = parseLongId(sid, "salespersonId");
		if (id <= 0) {
			throw new BadRequestException("请填写必填信息");
		}

		String name = trimToOptional(merged.get("name"));
		String mobile = trimToOptional(merged.get("mobile"));
		String salespersonType = trimToOptional(merged.get("salesperson_type"));
		if (!StringUtils.hasText(salespersonType)) {
			salespersonType = "admin";
		}
		List<Long> shopIds = mergeIdList(request, merged, "shop_id");
		List<Long> distributorIds = mergeIdList(request, merged, "distributor_id");

		adminSalespersonUpdateService.updateSalesperson(companyId, userData, id, name, mobile, salespersonType,
				shopIds, distributorIds);
		return ResponseEntity.ok(Map.of("data", Map.of("status", true)));
	}

	@Operation(
			summary = "管理员管理的门店数据",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "入参 5 query：salesperson_id（**缺失/非正整数 → {total_count:0,list:[]} 不报错**）、store_type（空白 → shop；shop/distributor）、"
							+ "store_name（模糊先查 distributor 名转 ID IN；无命中 → 空结果）、page（缺省 1，＜1 归一 1）、"
							+ "pageSize（**驼峰，缺省 500**；≤0 全量；page/pageSize 类型化 int 非数字 → 真实 400）。"
							+ "**成功为 HTTP 200 {\"data\":{total_count,list}}（直接 Map，无 code/msg 信封键）**，行恒 10 键全字符串（缺失统一「未知」；"
							+ "shop 类型 logo 取公司统一设置、hour 恒未知）。只读；GET 不触发 @ShopLog。"
							+ "**@Activated 复用 shop.salesperson.update 别名（源码如此）**：失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shop.salesperson.shoplist")
	@Parameter(name = "salesperson_id", in = ParameterIn.QUERY, required = false,
			description = "人员 ID（缺失/空白/非正整数 → 空结果不报错）",
			schema = @Schema(type = "string"), example = "12")
	@Parameter(name = "store_type", in = ParameterIn.QUERY, required = false,
			description = "关联类型（空白 → shop；shop=微信门店/distributor=店铺）",
			schema = @Schema(type = "string", defaultValue = "shop"), example = "shop")
	@Parameter(name = "store_name", in = ParameterIn.QUERY, required = false,
			description = "店铺名模糊（先查 distributor 名转 ID IN 过滤；无命中 → 空结果）",
			schema = @Schema(type = "string"), example = "示例")
	@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
			description = "页码（类型化 int 缺省 1；＜1 归一 1；非数字 → 真实 400）",
			schema = @Schema(type = "integer", defaultValue = "1"), example = "1")
	@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
			description = "每页条数（**驼峰，缺省 500**；≤0 → 全量；非数字 → 真实 400）",
			schema = @Schema(type = "integer", defaultValue = "500"), example = "500")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{total_count,list}}（**无 code/msg 信封键**；行 10 键）。"
								+ "@Activated（shop.salesperson.update）失败：data.status_code=500 + code（400500/400002/42014）。无业务 422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonRelShopListSuccessEnvelopeDoc.class,
													SalespersonRelShopListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 行微信门店（hour/logo 未知）",
													value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"tagname\":\"门店\",\"shop_id\":\"101\",\"salespe"
															+ "rson_id\":\"12\",\"company_id\":\"1\",\"store_type\":\"shop\",\"address\":\"示例路 1 号\",\""
															+ "store_name\":\"示例门店\",\"distributor_id\":\"5\",\"shop_logo\":\"未知\",\"hour\":\"未知\"}]}}"),
									@ExampleObject(
											name = "empty",
											summary = "id 无效/无关联",
											value = "{\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shop.salesperson.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（handleTypeMismatch）：page/pageSize 非数字 → Dingo {data:{message:\"参数类型错误: {name}\",status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"data\":{\"message\":\"参数类型错误: pageSize\",\"status_code\":400}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shop.salesperson.update")
	@GetMapping(value = "/shops/saleperson/shoplist", name = "管理员管理的门店数据")
	public ResponseEntity<Map<String, Object>> getRelShopList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "salesperson_id", required = false) String salespersonId,
			@Parameter(hidden = true) @RequestParam(value = "store_type", defaultValue = "shop") String storeType,
			@Parameter(hidden = true) @RequestParam(value = "store_name", required = false) String storeName,
			@Parameter(hidden = true) @RequestParam(value = "page", defaultValue = "1") int page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", defaultValue = "500") int pageSize) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) raw;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());

		Map<String, Object> body = salespersonRelShopListService.getRelShopList(companyId, salespersonId, storeType,
				storeName, page, pageSize);
		return ResponseEntity.ok(Map.of("data", body));
	}

	@Operation(
			summary = "门店人员详细信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "入参 1 query：salesperson_id（**缺失/空白/非数字/查无 → 仅 {datapass_block}，不报错**）。"
							+ "**@DataPass：X-Datapass-Block 头/属性/query truthy → datapass_block=1 回显（服务未实际掩码，手机号解密明文）**。"
							+ "**成功为 HTTP 200 {\"data\":info}（直接 Map，无 code/msg 信封键）**：命中 → 22 基础 + role + 5 后段 + 关联 4 键 + datapass_block"
							+ "（distributor_id 首个 ID 字符串/**无 → false**）+ 条件 store_type/shopList（微信门店 32 键）/distributorList（13 键，mobile 未解密）/store_name/shop_code。只读；GET 不触发 @ShopLog。"
							+ "@Activated(shop.salesperson.getinfo) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shop.salesperson.getinfo")
	@Parameter(name = "salesperson_id", in = ParameterIn.QUERY, required = false,
			description = "人员 ID（缺失/空白/非数字/查无 → 仅 {datapass_block} 不报错）",
			schema = @Schema(type = "string"), example = "12")
	@Parameter(name = "X-Datapass-Block", in = ParameterIn.HEADER, required = false,
			description = "数据脱敏开关（truthy → datapass_block=1 回显；本端点服务未实际掩码）",
			schema = @Schema(type = "string"), example = "1")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":info}（命中 30+ 键 / 无效仅 datapass_block；**无 code/msg 信封键**）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。无业务 422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonShopsGetinfoSuccessEnvelopeDoc.class,
													SalespersonShopsGetinfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（distributor 关联；shopList 条件键本例无）",
													value =
													"{\"data\":{\"salesperson_id\":\"12\",\"name\":\"王五\",\"mobile\":\"13700137000\",\"create"
															+ "d_time\":\"1764892800\",\"salesperson_type\":\"admin\",\"company_id\":\"1\",\"user_id\":"
															+ "\"1001\",\"child_count\":0,\"is_valid\":\"true\",\"shop_id\":\"5\",\"shop_name\":\"示例门店"
															+ "\",\"number\":\"\",\"friend_count\":0,\"avatar\":null,\"work_userid\":null,\"work_config"
															+ "id\":null,\"work_qrcode_configid\":null,\"role\":\"1\",\"salesperson_job\":\"\",\"employ"
															+ "ee_status\":1,\"created\":1764892800,\"updated\":null,\"work_clear_userid\":null,\"store"
															+ "_type\":\"distributor\",\"shop_ids\":[],\"distributor_ids\":[5],\"distributor_id\":\"5\""
															+ ",\"distributorList\":[{\"address\":\"示例路 1 号\",\"name\":\"示例门店\",\"shop_code\":\"S001\","
															+ "\"mobile\":\"\",\"contact\":\"\",\"distributor_id\":5,\"logo\":null,\"hour\":\"09:00-18:"
															+ "00\",\"parent_distributor_id\":0,\"lng\":\"\",\"lat\":\"\",\"is_distributor\":true,\"is_"
															+ "default\":false}],\"store_name\":\"示例门店\",\"shop_code\":\"S001\",\"datapass_block\":0}}"),
									@ExampleObject(
											name = "sparse",
											summary = "id 无效/查无（仅 datapass_block）",
											value = "{\"data\":{\"datapass_block\":0}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shop.salesperson.getinfo】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "shop.salesperson.getinfo")
	@GetMapping(value = "/shops/saleperson/getinfo", name = "门店人员详细信息")
	public ResponseEntity<Map<String, Object>> getSalespersonInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "salesperson_id", required = false) String salespersonId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) raw;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());
		int datapassBlock = resolveDatapassBlock(request);
		Map<String, Object> data = salespersonGetInfoService.getSalespersonInfo(companyId, salespersonId,
				datapassBlock);
		return ResponseEntity.ok(Map.of("data", data));
	}

	/**
	 * Mirrors {@code DatapassBlockResolver} truthy rules for {@code x-datapass-block}, returning {@code 0} or {@code 1}.
	 */
	private static int resolveDatapassBlock(HttpServletRequest request) {
		if (truthyDatapassToken(request.getHeader("X-Datapass-Block"))) {
			return 1;
		}
		Object attr = request.getAttribute("x-datapass-block");
		if (attr instanceof Boolean b && b) {
			return 1;
		}
		if (attr != null && truthyDatapassToken(attr.toString())) {
			return 1;
		}
		return truthyDatapassToken(request.getParameter("x-datapass-block")) ? 1 : 0;
	}

	private static boolean truthyDatapassToken(String v) {
		if (v == null) {
			return false;
		}
		String t = v.trim();
		if (t.isEmpty()) {
			return false;
		}
		if ("0".equals(t)) {
			return false;
		}
		return !"false".equalsIgnoreCase(t);
	}

	@Operation(
			summary = "签到记录",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/company_id null/≤0 →「未登录」"
							+ "→ unauthorized=true 真实 401 包装 code=401001）。company_id 取 JWT。"
							+ "入参 7 query 全可选：distributor_id（非数字 → 嵌入 **400**「distributor_id 格式错误」）、"
							+ "name/mobile（先查 shopping_guide 转 ID IN；mobile 加密精确、**name 对加密列 like 通常不命中**；无命中 → 空）、"
							+ "time_start_begin/end（**须成对非空才生效**：yyyy-MM-dd HH:mm:ss **系统时区**，非法 → 嵌入 400；created ≥begin ≤end）、"
							+ "page/pageSize（缺省 1/20；非数字/≤0 → 嵌入 400「{name} 须为正整数」）。"
							+ "**成功为 HTTP 200 {\"data\":{total_count,list}}（直接 Map，无 code/msg 信封键）**，行恒 10 键"
							+ "（created/updated 为日期时间文本；sign_type 中文映射；name/mobile 解密明文）。店铺简表全查无 → 整体空。只读；GET 不触发 @ShopLog。"
							+ "@Activated(shop.salesperson.signlogs) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "shop.salesperson.signlogs")
	@Parameter(name = "distributor_id", in = ParameterIn.QUERY, required = false,
			description = "店铺 ID（非空白才筛选；非数字 → 嵌入 400「distributor_id 格式错误」）",
			schema = @Schema(type = "string"), example = "5")
	@Parameter(name = "name", in = ParameterIn.QUERY, required = false,
			description = "导购员名模糊（对加密列 like，明文通常不命中；先查人员转 ID IN）",
			schema = @Schema(type = "string"), example = "李四")
	@Parameter(name = "mobile", in = ParameterIn.QUERY, required = false,
			description = "手机号（加密后精确 eq 查人员转 ID IN）",
			schema = @Schema(type = "string"), example = "13900139000")
	@Parameter(name = "time_start_begin", in = ParameterIn.QUERY, required = false,
			description = "时间下界（yyyy-MM-dd HH:mm:ss 系统时区，含；**须与 end 成对非空**；非法 → 嵌入 400）",
			schema = @Schema(type = "string"), example = "2026-12-01 00:00:00")
	@Parameter(name = "time_start_end", in = ParameterIn.QUERY, required = false,
			description = "时间上界（同上格式，含）",
			schema = @Schema(type = "string"), example = "2026-12-31 23:59:59")
	@Parameter(name = "page", in = ParameterIn.QUERY, required = false,
			description = "页码（缺省 1；非数字/≤0 → 嵌入 400「page 须为正整数」）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(name = "pageSize", in = ParameterIn.QUERY, required = false,
			description = "每页条数（缺省 20；非数字/≤0 → 嵌入 400「pageSize 须为正整数」）",
			schema = @Schema(type = "string"), example = "20")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：{\"data\":{total_count,list}}（**无 code/msg 信封键**；行 10 键）。"
								+ "参数失败：data.status_code=**400**（page/pageSize 须为正整数 / distributor_id 格式错误 / 时间格式）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SalespersonSignlogsSuccessEnvelopeDoc.class,
													SalespersonSignlogsBizFailEnvelopeDoc.class,
													SalespersonSignlogsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 条签到（时间文本）",
													value =
													"{\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"company_id\":1,\"salesperson_id\":12,"
															+ "\"distributor_id\":5,\"sign_type\":\"签到\",\"created\":\"2026-12-04 09:00:00\",\"updated"
															+ "\":\"\",\"name\":\"李四\",\"mobile\":\"13900139000\",\"shop_name\":\"示例门店\"}]}}"),
									@ExampleObject(
											name = "empty",
											summary = "无记录/筛选无命中",
											value = "{\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 非正整数（嵌入 400）",
											value = "{\"data\":{\"message\":\"page 须为正整数\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【shop.salesperson.signlogs】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/company_id null/≤0 → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；company_id 非数字（NFE）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "shop.salesperson.signlogs")
	@GetMapping(value = "/shops/saleperson/signlogs", name = "签到记录")
	public ResponseEntity<Map<String, Object>> getSignlogs(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorId,
			@Parameter(hidden = true) @RequestParam(value = "name", required = false) String name,
			@Parameter(hidden = true) @RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(hidden = true) @RequestParam(value = "time_start_begin", required = false) String timeStartBegin,
			@Parameter(hidden = true) @RequestParam(value = "time_start_end", required = false) String timeStartEnd,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSize) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> userData = (Map<String, Object>) raw;
		Object cid = userData.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = cid instanceof Number n ? n.longValue() : Long.parseLong(cid.toString());
		if (companyId <= 0L) {
			throw new UnauthorizedException("未登录");
		}

		Map<String, Object> body = salespersonSignLogListService.getSignlogs(companyId, distributorId, name, mobile,
				timeStartBegin, timeStartEnd, page, pageSize);
		return ResponseEntity.ok(Map.of("data", body));
	}
}
