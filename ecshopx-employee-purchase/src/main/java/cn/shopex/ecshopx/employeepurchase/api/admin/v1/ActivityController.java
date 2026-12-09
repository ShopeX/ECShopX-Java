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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.employeepurchase.service.ActivityCreateService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityInfoService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityItemDeleteService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityItemListService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityUsersService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseAdminActivityListService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityItemsExportFacadeService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityQrcodeExportFacadeService;
import cn.shopex.ecshopx.employeepurchase.service.EmployeePurchaseActivityScanStatsExportFacadeService;
import cn.shopex.ecshopx.employeepurchase.service.dto.ActivityAdminExportQuery;
import cn.shopex.ecshopx.employeepurchase.service.dto.ActivityItemsExportQuery;
import cn.shopex.ecshopx.employeepurchase.service.passphrase.ActivityEnterpriseBehaviorStatsService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityCreateBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityQrcodeDownloadActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityQrcodeDownloadSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityEnterpriseStatsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityEnterpriseStatsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityStatsDownloadActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityStatsDownloadSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityItemDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityItemDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityActiveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityActiveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityAheadActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityAheadSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityCancelActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityCancelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityEndActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityEndSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityIfShareStoreActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityIfShareStoreBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityIfShareStoreSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityItemListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityItemListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityItemAddActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityItemAddBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityItemAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityItemUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityItemUpdateBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityItemUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityItemsExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityItemsExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivitySpecItemsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivitySpecItemsBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivitySpecItemsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivitySuspendActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivitySuspendSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityUsersActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.ActivityUsersSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-员工内购活动", description = "员工内购活动增删改查/商品/亲友/导出（employee purchase activity）")
@RestController("employeepurchaseActivityAdminV1")
@RequestMapping("/api/v1")
public class ActivityController {

	private final ActivityCreateService activityCreateService;
	private final EmployeePurchaseActivityItemListService employeePurchaseActivityItemListService;
	private final EmployeePurchaseActivityUsersService employeePurchaseActivityUsersService;
	private final EmployeePurchaseActivityInfoService employeePurchaseActivityInfoService;
	private final EmployeePurchaseActivityItemDeleteService employeePurchaseActivityItemDeleteService;
	private final EmployeePurchaseAdminActivityListService employeePurchaseAdminActivityListService;
	private final ActivityEnterpriseBehaviorStatsService activityEnterpriseBehaviorStatsService;
	private final EmployeePurchaseActivityScanStatsExportFacadeService scanStatsExportFacadeService;
	private final EmployeePurchaseActivityQrcodeExportFacadeService qrcodeExportFacadeService;
	private final EmployeePurchaseActivityItemsExportFacadeService activityItemsExportFacadeService;

	public ActivityController(
			ActivityCreateService activityCreateService,
			EmployeePurchaseActivityItemListService employeePurchaseActivityItemListService,
			EmployeePurchaseActivityUsersService employeePurchaseActivityUsersService,
			EmployeePurchaseActivityInfoService employeePurchaseActivityInfoService,
			EmployeePurchaseActivityItemDeleteService employeePurchaseActivityItemDeleteService,
			EmployeePurchaseAdminActivityListService employeePurchaseAdminActivityListService,
			ActivityEnterpriseBehaviorStatsService activityEnterpriseBehaviorStatsService,
			EmployeePurchaseActivityScanStatsExportFacadeService scanStatsExportFacadeService,
			EmployeePurchaseActivityQrcodeExportFacadeService qrcodeExportFacadeService,
			EmployeePurchaseActivityItemsExportFacadeService activityItemsExportFacadeService) {
		this.activityCreateService = activityCreateService;
		this.employeePurchaseActivityItemListService = employeePurchaseActivityItemListService;
		this.employeePurchaseActivityUsersService = employeePurchaseActivityUsersService;
		this.employeePurchaseActivityInfoService = employeePurchaseActivityInfoService;
		this.employeePurchaseActivityItemDeleteService = employeePurchaseActivityItemDeleteService;
		this.employeePurchaseAdminActivityListService = employeePurchaseAdminActivityListService;
		this.activityEnterpriseBehaviorStatsService = activityEnterpriseBehaviorStatsService;
		this.scanStatsExportFacadeService = scanStatsExportFacadeService;
		this.qrcodeExportFacadeService = qrcodeExportFacadeService;
		this.activityItemsExportFacadeService = activityItemsExportFacadeService;
	}

	@Operation(
			summary = "导出活动商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "8 个 query 参数：activity_id 必填（缺失 → 422「活动ID必填」）；item_id 可多值（每个须 ≥1，否则 422「商品ID格式错误」）；"
							+ "main_cat_id（多值取最后一个）/category/item_name/item_bn/shelf_status 可选过滤；distributor_id 默认 0（JWT operator_type=distributor 时改由 JWT distributor_id 决定范围）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean，异步导出受理，非即时二进制下载）。"
							+ "副作用：submitExport 提交异步导出任务（结果经导出中心异步产出）。"
							+ "@Activated(employeepurchase.activity.items.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.activity.items.export")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（异步导出受理）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（活动ID必填 / 商品ID格式错误）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityItemsExportSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityItemsExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出受理成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-activity-id",
											summary = "活动ID必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-item-id",
											summary = "商品ID格式错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品ID格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.items.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "employeepurchase.activity.items.export")
	@GetMapping(value = "/employeepurchase/activity/items/export", name = "导出活动商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> exportActivityItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "activity_id", required = true,
					description = "活动 ID（必填；缺失 → 422「活动ID必填」）",
					schema = @Schema(type = "integer", format = "int64"), example = "1")
					@RequestParam(value = "activity_id", required = false) Long activityId,
			@Parameter(in = ParameterIn.QUERY, name = "main_cat_id", required = false,
					description = "主分类 ID（可多值，取最后一个元素生效）")
					@RequestParam(value = "main_cat_id", required = false) List<Long> mainCatId,
			@Parameter(in = ParameterIn.QUERY, name = "category", required = false,
					description = "销售分类 ID", schema = @Schema(type = "integer", format = "int64"), example = "1")
					@RequestParam(value = "category", required = false) Long category,
			@Parameter(in = ParameterIn.QUERY, name = "item_name", required = false,
					description = "商品名称模糊过滤", schema = @Schema(type = "string"), example = "示例")
					@RequestParam(value = "item_name", required = false) String itemName,
			@Parameter(in = ParameterIn.QUERY, name = "item_bn", required = false,
					description = "商品编号过滤", schema = @Schema(type = "string"), example = "SKU001")
					@RequestParam(value = "item_bn", required = false) String itemBn,
			@Parameter(in = ParameterIn.QUERY, name = "item_id", required = false,
					description = "商品 SKU ID 列表（可多值；每个须 ≥1，否则 422「商品ID格式错误」）")
					@RequestParam(value = "item_id", required = false) List<Long> itemId,
			@Parameter(in = ParameterIn.QUERY, name = "shelf_status", required = false,
					description = "上下架过滤：1 上架，0 下架",
					schema = @Schema(type = "integer", format = "int32"), example = "1")
					@RequestParam(value = "shelf_status", required = false) Integer shelfStatus,
			@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
					description = "分销商 ID（默认 0；JWT operator_type=distributor 时改由 JWT distributor_id 决定范围）",
					schema = @Schema(type = "integer", format = "int64", defaultValue = "0"), example = "0")
					@RequestParam(value = "distributor_id", required = false, defaultValue = "0") long distributorId) {
		Map<String, Object> operatorJwt = requireOperatorJwt(request);
		long companyId = readCompanyIdFromOperatorJwt(operatorJwt);
		if (activityId == null) {
			throw new BadRequestException("活动ID必填");
		}
		if (itemId != null) {
			for (Long id : itemId) {
				if (id == null || id < 1L) {
					throw new BadRequestException("商品ID格式错误");
				}
			}
		}
		long resolvedDistributorId = distributorId;
		Integer distributorScope = null;
		if ("distributor".equals(stringOrEmpty(operatorJwt.get("operator_type")))) {
			resolvedDistributorId = readDistributorIdFromOperatorJwt(operatorJwt);
			distributorScope = resolvedDistributorId > 0L ? (int) resolvedDistributorId : null;
		}
		Long mainCatIdSingle = null;
		if (mainCatId != null && !mainCatId.isEmpty()) {
			mainCatIdSingle = mainCatId.get(mainCatId.size() - 1);
		}
		ActivityItemsExportQuery query =
				new ActivityItemsExportQuery(
						companyId,
						activityId,
						resolvedDistributorId,
						readOperatorId(operatorJwt),
						distributorScope,
						mainCatIdSingle,
						category,
						StringUtils.hasText(itemName) ? itemName.trim() : null,
						StringUtils.hasText(itemBn) ? itemBn.trim() : null,
						shelfStatus,
						itemId);
		activityItemsExportFacadeService.submitExport(query);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "获取活动商品列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "9 个 query 参数：activity_id 必填（缺失 → 422「活动ID必填」）；page/pageSize 必填（空白/非数字/<1 → 422「分页参数错误」；pageSize>100 → 422「每页显示数量最大100」）；"
							+ "main_cat_id（多值取最后一个）/category（含子级）/item_name/item_bn/shelf_status 可选过滤；distributor_id 默认 0（>0 时头行 store 覆写为分销库存）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（去重 goods 总数）+ list（按 goods_id 分组头行；多规格头行含 spec_items/total_item_spec/item_spec_desc；total_count=0 或翻页越界 → list=[]）。"
							+ "副作用：无写库（只读查询）。@Activated(employeepurchase.activity.items.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.activity.items.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count + list（头行 22 基础列 + 多规格 item_spec_desc/spec_items/total_item_spec）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（活动ID必填 / 分页参数错误 / 每页显示数量最大100）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityItemListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityItemListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（多规格头行含 spec_items）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"activity_id\":1,\"item_id\":100,\"goods_id\":50,\"company_id\":1,"
															+ "\"activity_price\":1000,\"activity_store\":99,\"limit_fee\":0,\"limit_num\":0,"
															+ "\"sort\":0,\"shelf_status\":1,\"created\":1700000000,\"updated\":1700000000,"
															+ "\"item_name\":\"示例商品\",\"goods_bn\":\"SPU001\",\"item_bn\":\"SKU001\",\"nospec\":\"false\","
															+ "\"store\":99,\"price\":2000,\"pics\":[\"https://cdn.example.com/a.jpg\"],"
															+ "\"default_item_id\":100,\"is_medicine\":0,\"is_prescription\":0,"
															+ "\"item_spec_desc\":\"红色,XL\",\"total_item_spec\":2,\"spec_items\":[{"
															+ "\"item_id\":100,\"goods_id\":50,\"item_bn\":\"SKU001\",\"nospec\":\"false\","
															+ "\"activity_price\":1000,\"store\":99,\"price\":2000,\"item_spec_desc\":\"红色,XL\"}]}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activity-id",
											summary = "活动ID必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "分页参数错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.items.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "employeepurchase.activity.items.list")
	@GetMapping(value = "/employeepurchase/activity/items", name = "获取活动商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityItemList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "activity_id", required = true,
					description = "活动 ID（必填；缺失 → 422「活动ID必填」）",
					schema = @Schema(type = "integer", format = "int64"), example = "1")
					@RequestParam(value = "activity_id", required = false) Long activityId,
			@Parameter(in = ParameterIn.QUERY, name = "page", required = true,
					description = "页码（必填，≥1；空白/非数字/<1 → 422「分页参数错误」）",
					schema = @Schema(type = "string"), example = "1")
					@RequestParam(value = "page", required = false) String pageParam,
			@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
					description = "每页条数（必填，1-100；>100 → 422「每页显示数量最大100」）",
					schema = @Schema(type = "string"), example = "20")
					@RequestParam(value = "pageSize", required = false) String pageSizeParam,
			@Parameter(in = ParameterIn.QUERY, name = "main_cat_id", required = false,
					description = "主分类 ID（可多值，取最后一个元素生效）")
					@RequestParam(value = "main_cat_id", required = false) List<Long> mainCatId,
			@Parameter(in = ParameterIn.QUERY, name = "category", required = false,
					description = "销售分类 ID（含子级递归过滤）",
					schema = @Schema(type = "integer", format = "int64"), example = "1")
					@RequestParam(value = "category", required = false) Long category,
			@Parameter(in = ParameterIn.QUERY, name = "item_name", required = false,
					description = "商品名称模糊过滤", schema = @Schema(type = "string"), example = "示例")
					@RequestParam(value = "item_name", required = false) String itemName,
			@Parameter(in = ParameterIn.QUERY, name = "item_bn", required = false,
					description = "商品编号过滤", schema = @Schema(type = "string"), example = "SKU001")
					@RequestParam(value = "item_bn", required = false) String itemBn,
			@Parameter(in = ParameterIn.QUERY, name = "shelf_status", required = false,
					description = "上下架过滤：1 上架，0 下架",
					schema = @Schema(type = "integer", format = "int32"), example = "1")
					@RequestParam(value = "shelf_status", required = false) Integer shelfStatus,
			@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
					description = "分销商 ID（默认 0；>0 时头行 store 覆写为分销库存）",
					schema = @Schema(type = "integer", format = "int64", defaultValue = "0"), example = "0")
					@RequestParam(value = "distributor_id", required = false, defaultValue = "0") long distributorId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		long companyId = readCompanyIdFromOperatorJwt(operatorJwt);

		Long mainCatIdSingle = null;
		if (mainCatId != null && !mainCatId.isEmpty()) {
			mainCatIdSingle = mainCatId.get(mainCatId.size() - 1);
		}

		if (activityId == null) {
			throw new BadRequestException("活动ID必填");
		}
		int[] pagination = requirePageAndPageSizeForAdminList(pageParam, pageSizeParam);
		int page = pagination[0];
		int pageSize = pagination[1];

		Map<String, Object> data = employeePurchaseActivityItemListService.getActivityItemList(
				companyId, distributorId, activityId.longValue(), page, pageSize,
				mainCatIdSingle, category, itemName, itemBn, shelfStatus);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "添加活动商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」；JWT distributor_id 非数字 → 422「distributor_id 无效」（类级 resource=DINGO/badRequest=DINGO_422）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（同名键 body 优先）："
							+ "activity_id 必填（缺失/空白/非数字 → 422「活动ID必填」）；item_id/main_cat_id/cat_id 三个添加分支可任选或组合（真值门控，非空数组生效）；"
							+ "distributor_id 宽松解析（仅 productModel=standard 且 JWT operator_type=distributor 且 >0 时限制只添加该分销商可见商品）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用（@Transactional）：INSERT IGNORE employee_purchase_activity_items（activity_price=items.price、activity_store=items.store、limit_fee/limit_num/sort=0）+ INSERT IGNORE activity_goods + 刷新分类 Redis；幂等。"
							+ "业务失败（嵌入 422）：活动不存在 / 请选择活动商品（商品不属当前公司）/ DB 异常包装文案。"
							+ "@Activated(employeepurchase.activity.items.add) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.activity.items.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "添加活动商品入参（@FlexibleBody；activity_id 必填，item_id/main_cat_id/cat_id 三分支可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ActivityItemAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"activity_id\":1,\"item_id\":[100,101]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（活动ID必填 / distributor_id 无效 / 活动不存在 / 请选择活动商品 / DB 异常包装）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityItemAddSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityItemAddActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "添加成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-activity-id",
											summary = "活动ID必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "活动不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-items",
											summary = "请选择活动商品（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择活动商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.items.add】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（writeOneBatch 内 DB 异常多被包装为 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "employeepurchase.activity.items.add")
	@PostMapping(value = "/employeepurchase/activity/items", name = "添加活动商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> addActivityItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = activityCreateService.addActivityItems(merged, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "选择活动商品规格",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」；JWT distributor_id 非数字 → 422「distributor_id 无效」（类级 resource=DINGO/badRequest=DINGO_422）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（同名键 body 优先）："
							+ "activity_id 必填（→ 422「活动ID必填」）；goods_id 必填（→ 422「商品ID必填」）；item_id 必填（选中 SKU 数组；非真值 → 422「规格ID必填」；归一化后空 → 422「请选择活动商品」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean，复用 addActivityItems 返回）。"
							+ "副作用（@Transactional）：DELETE 该 goods 下未选中的 activity_items SKU + INSERT IGNORE 选中 SKU（activity_store=0）+ 刷新分类 Redis（按 goods 重置选中 SKU 集合）。"
							+ "业务失败（嵌入 422）：活动不存在 / 请选择活动商品（writeOneBatch）。"
							+ "@Activated(employeepurchase.activity.spec_items.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.activity.spec_items.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "选择活动商品规格入参（@FlexibleBody；activity_id、goods_id、item_id 均必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ActivitySpecItemsBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"activity_id\":1,\"goods_id\":50,\"item_id\":[100,101]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（活动ID必填 / 商品ID必填 / 规格ID必填 / distributor_id 无效 / 请选择活动商品 / 活动不存在）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivitySpecItemsSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivitySpecItemsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "选择成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-goods-id",
											summary = "商品ID必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-spec-id",
											summary = "规格ID必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"规格ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-items",
											summary = "请选择活动商品（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择活动商品\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.spec_items.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "employeepurchase.activity.spec_items.update")
	@PostMapping(value = "/employeepurchase/activity/specitems", name = "选择活动商品规格")
	public ResponseEntity<ApiResult<Map<String, Object>>> selectActivitySpecItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = activityCreateService.selectActivitySpecItems(merged, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新活动商品价格库存等",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」；JWT distributor_id 非数字 → 422「distributor_id 无效」（类级 resource=DINGO/badRequest=DINGO_422）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（同名键 body 优先）："
							+ "activity_id 必填（→ 422「活动ID必填」）；item_id 必填（数组/单值，→ 422「商品ID必填」）；"
							+ "activity_price/activity_store/limit_fee/limit_num/sort/shelf_status 可选补丁（至少一个，否则 422「更新内容不能为空」；非数字 → 对应「XX格式错误」；shelf_status 非 0/1 → 「上下架状态无效」）；"
							+ "all 标志仅与 shelf_status 同用时按 goods_id 整 SPU 更新（无匹配行 → 422「活动商品不存在」），否则按 item_id 更新。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用：UPDATE employee_purchase_activity_items（命中补丁字段）；shelf_status 补丁时刷新分类 Redis。"
							+ "@Activated(employeepurchase.activity.items.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.activity.items.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新活动商品价格库存等入参（@FlexibleBody；activity_id、item_id 必填，至少一个补丁字段）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ActivityItemUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"activity_id\":1,\"item_id\":[100],\"activity_price\":1000,\"activity_store\":99}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（活动ID必填 / 商品ID必填 / distributor_id 无效 / 更新内容不能为空 / 上下架状态无效 /"
								+ " 活动价格格式错误 / 活动库存格式错误 / 每人限额格式错误 / 限购数量格式错误 / 排序格式错误 / 上下架状态格式错误 / 活动商品不存在）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityItemUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityItemUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-item-id",
											summary = "商品ID必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-empty-patch",
											summary = "更新内容不能为空（嵌入 422）",
											value = "{\"data\":{\"message\":\"更新内容不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-shelf",
											summary = "上下架状态无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"上下架状态无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.items.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "employeepurchase.activity.items.update")
	@PutMapping(value = "/employeepurchase/activity/items", name = "更新活动商品价格库存等")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateActivityItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = activityCreateService.updateActivityItems(merged, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除活动商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "路径 activityId/itemId 非数字 → 直接 status:true（幂等）；商品不存在 → 不删除仍 status:true。query all（默认 0；1/true 删该 goods 全部 SKU，否则删单 SKU）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用（@Transactional）：删除 activity_items（goods 无剩余 SKU 时删 activity_goods）+ 刷新分类 Redis；删除异常 → 422。@Activated(employeepurchase.activity.items.delete) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "employeepurchase.activity.items.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（无匹配也 true）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活）/ 422（删除异常）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityItemDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityItemDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.items.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "employeepurchase.activity.items.delete")
	@DeleteMapping(value = "/employeepurchase/activity/{activityId}/item/{itemId}", name = "删除活动商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteActivityItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "activityId",
							required = true,
							description = "活动 ID（非数字 → 直接 status:true）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("activityId") String activityId,
			@Parameter(
							in = ParameterIn.PATH,
							name = "itemId",
							required = true,
							description = "商品 SKU ID（非数字 → 直接 status:true）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("itemId") String itemId,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "all",
							required = false,
							description = "是否删除该 goods 全部 SKU（默认 0；1/true 删全部，否则删单 SKU）",
							schema = @Schema(type = "string", defaultValue = "0"),
							example = "0")
					@RequestParam(value = "all", required = false, defaultValue = "0") String all) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		long companyId = readCompanyIdFromOperatorJwt(operatorJwt);
		long jwtDistributorId = readDistributorIdFromOperatorJwt(operatorJwt);

		long actId;
		long skuId;
		try {
			actId = Long.parseLong(activityId.trim());
			skuId = Long.parseLong(itemId.trim());
		} catch (NumberFormatException e) {
			return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
		}

		String allNorm = all == null ? "0" : all.trim();
		boolean allSpec = "1".equals(allNorm) || "true".equalsIgnoreCase(allNorm);

		employeePurchaseActivityItemDeleteService.deleteActivityItems(
				companyId, actId, skuId, allSpec, jwtDistributorId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "获取员工内购活动列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map / company_id 无效 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "page/pageSize 必填（空白/非数字/page<1 → 422「分页参数错误」；pageSize<1 或 >100 → 422「每页显示数量最大100」，类级 badRequest=DINGO_422）。"
							+ "GET query 过滤：name（名称模糊）、display_time_begin/buy_time_begin/buy_time_end（Unix 秒）、enterprise_id（>0 按关联企业过滤，无关联 → 空列表）、status（展示态）、distributor_id（distributor 操作员强制自身）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Long）/list（活动行 39 固定键 + 2 条件键）。"
							+ "只读查询。@Activated(employeepurchase.activity.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.activity.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（活动行）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（分页参数错误 / 每页显示数量最大100）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（data 2 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"company_id\":1,"
															+ "\"distributor_id\":0,\"name\":\"示例内购\",\"status\":\"ongoing\",\"enterprise_id\":[1],"
															+ "\"distributor_name\":\"示例店铺\",\"scan_count\":0,\"order_user_count\":0}]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "分页参数错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/company_id 无效（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/company_id 无效（包装 code=401001）",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "employeepurchase.activity.list")
	@GetMapping(value = "/employeepurchase/activities", name = "获取员工内购活动列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "page", required = true,
					description = "页码（必填，≥1；空白/非数字/<1 → 422「分页参数错误」）",
					schema = @Schema(type = "string"), example = "1")
					@RequestParam(value = "page", required = false) String pageParam,
			@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
					description = "每页条数（必填，1-100；>100 → 422「每页显示数量最大100」）",
					schema = @Schema(type = "string"), example = "20")
					@RequestParam(value = "pageSize", required = false) String pageSizeParam,
			@Parameter(in = ParameterIn.QUERY, name = "name", required = false,
					description = "活动名称模糊过滤", schema = @Schema(type = "string"), example = "示例")
					@RequestParam(required = false) String name,
			@Parameter(in = ParameterIn.QUERY, name = "display_time_begin", required = false,
					description = "展示时间起（Unix 秒）", schema = @Schema(type = "integer", format = "int32"), example = "1700000000")
					@RequestParam(value = "display_time_begin", required = false) Integer displayTimeBegin,
			@Parameter(in = ParameterIn.QUERY, name = "buy_time_begin", required = false,
					description = "购买时间起（Unix 秒）", schema = @Schema(type = "integer", format = "int32"), example = "1700000000")
					@RequestParam(value = "buy_time_begin", required = false) Integer buyTimeBegin,
			@Parameter(in = ParameterIn.QUERY, name = "buy_time_end", required = false,
					description = "购买时间止（Unix 秒）", schema = @Schema(type = "integer", format = "int32"), example = "1800000000")
					@RequestParam(value = "buy_time_end", required = false) Integer buyTimeEnd,
			@Parameter(in = ParameterIn.QUERY, name = "enterprise_id", required = false,
					description = "企业 ID（>0 按关联企业过滤，无关联 → 空列表）", schema = @Schema(type = "integer", format = "int64"), example = "1")
					@RequestParam(value = "enterprise_id", required = false) Long enterpriseId,
			@Parameter(in = ParameterIn.QUERY, name = "status", required = false,
					description = "展示态过滤（not_started/warm_up/ongoing/pending/cancel/over）", schema = @Schema(type = "string"), example = "ongoing")
					@RequestParam(required = false) String status,
			@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
					description = "店铺 ID（distributor 操作员强制自身；非数字忽略）", schema = @Schema(type = "string"), example = "1")
					@RequestParam(value = "distributor_id", required = false) String distributorIdParam) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		long companyId = readCompanyIdFromOperatorJwt(operatorJwt);

		int[] pagination = requirePageAndPageSizeForAdminList(pageParam, pageSizeParam);
		int page = pagination[0];
		int pageSize = pagination[1];

		Map<String, Object> data =
				employeePurchaseAdminActivityListService.getActivityList(
						companyId,
						operatorJwt,
						page,
						pageSize,
						name,
						displayTimeBegin,
						buyTimeBegin,
						buyTimeEnd,
						enterpriseId,
						status,
						distributorIdParam);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取员工内购活动亲友列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "5 个 query 参数：activity_id 必填（缺失 → 422「活动ID必填」）；employee_mobile/relative_mobile 可选精确过滤；"
							+ "page/pageSize 默认 0（pageSize>0 时 LIMIT/OFFSET 分页，否则返回全部）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（亲友总数）+ list（亲友行 10 键，按 created DESC；total_count=0 → list=[]）。"
							+ "副作用：无写库（只读 relatives/employees/enterprises/aggregate）。"
							+ "@Activated(employeepurchase.activity.users) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.activity.users")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count + list（亲友行 10 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（活动ID必填）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityUsersSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityUsersActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（data.total_count + list）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"enterprise_name\":\"示例企业\",\"enterprise_sn\":\"ENT001\",\"employee_user_id\":1001,"
															+ "\"employee_mobile\":\"13800000000\",\"employee_account\":\"emp001\",\"relative_user_id\":2001,"
															+ "\"relative_mobile\":\"13900000000\",\"created\":1700000000,\"disabled\":0,\"aggregate_fee\":0}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activity-id",
											summary = "活动ID必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.users】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "employeepurchase.activity.users")
	@GetMapping(value = "/employeepurchase/activity/users", name = "获取员工内购活动亲友列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityUsers(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "activity_id", required = true,
					description = "活动 ID（必填；缺失 → 422「活动ID必填」）",
					schema = @Schema(type = "integer", format = "int64"), example = "1")
					@RequestParam(value = "activity_id", required = false) Long activityId,
			@Parameter(in = ParameterIn.QUERY, name = "employee_mobile", required = false,
					description = "员工手机号精确过滤", schema = @Schema(type = "string"), example = "13800000000")
					@RequestParam(value = "employee_mobile", required = false) String employeeMobile,
			@Parameter(in = ParameterIn.QUERY, name = "relative_mobile", required = false,
					description = "亲友手机号精确过滤", schema = @Schema(type = "string"), example = "13900000000")
					@RequestParam(value = "relative_mobile", required = false) String relativeMobile,
			@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
					description = "页码（默认 0；pageSize>0 时按 (page-1)*pageSize 计算偏移）",
					schema = @Schema(type = "integer", format = "int32", defaultValue = "0"), example = "1")
					@RequestParam(value = "page", required = false, defaultValue = "0") int page,
			@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
					description = "每页条数（默认 0；>0 时分页，否则返回全部）",
					schema = @Schema(type = "integer", format = "int32", defaultValue = "0"), example = "20")
					@RequestParam(value = "pageSize", required = false, defaultValue = "0") int pageSize) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		long companyId = readCompanyIdFromOperatorJwt(operatorJwt);

		if (activityId == null) {
			throw new BadRequestException("活动ID必填");
		}

		Map<String, Object> data = employeePurchaseActivityUsersService.getActivityUsers(
				companyId, activityId.longValue(), employeeMobile, relativeMobile, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取员工内购活动详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map / company_id 无效 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "路径 activityId：空白/非数字/不存在 → ResourceException → 200 嵌入 422「活动不存在」（类级 resource=DINGO）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 即活动详情行（多分支联合：新契约 purchase_mode/enterprise_configs，旧契约 employee_limitfee/passphrase_enterprises；status 重写展示态 + status_desc）。"
							+ "只读查询。@Activated(employeepurchase.activity.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.activity.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 即活动详情行（多分支联合）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（活动不存在）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityInfoSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情成功（data 活动行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"distributor_id\":0,"
															+ "\"name\":\"示例内购\",\"title\":\"示例标题\",\"status\":\"ongoing\",\"status_desc\":\"进行中\","
															+ "\"enterprise_id\":[1],\"employee_limitfee\":10000,\"if_relative_join\":false,\"is_passphrase_enabled\":\"false\"}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "活动不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/company_id 无效（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/company_id 无效（包装 code=401001）",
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
	@Activated(routeAlias = "employeepurchase.activity.info")
	@GetMapping(value = "/employeepurchase/activity/{activityId}", name = "获取员工内购活动详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "activityId",
							required = true,
							description = "活动 ID（空白/非数字/不存在 → 422「活动不存在」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("activityId") String activityId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		long companyId = readCompanyIdFromOperatorJwt(operatorJwt);
		Map<String, Object> data = employeePurchaseActivityInfoService.getActivityInfo(companyId, activityId, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取活动企业行为统计",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map / company_id 无效 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "路径 activityId 非数字 → BadRequestException → 200 嵌入 422「活动ID无效」（类级 badRequest=DINGO_422）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 list（企业行为统计行数组，7 键：5 统计 + enterprise_id + enterprise 嵌套；无数据则 []）。"
							+ "只读查询。@Activated(employeepurchase.activity.enterprise_behavior_stats) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.activity.enterprise_behavior_stats")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 list（企业行为统计行 7 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（活动ID无效）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityEnterpriseStatsSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityEnterpriseStatsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "统计成功（data.list）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"scan_count\":0,\"scan_user_count\":0,"
															+ "\"passphrase_verify_user_count\":0,\"bind_user_count\":0,\"order_user_count\":0,"
															+ "\"enterprise_id\":1,\"enterprise\":{\"id\":1,\"name\":\"示例企业\",\"enterprise_sn\":\"ENT001\"}}]}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "活动ID无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动ID无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.enterprise_behavior_stats】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/company_id 无效（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/company_id 无效（包装 code=401001）",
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
	@Activated(routeAlias = "employeepurchase.activity.enterprise_behavior_stats")
	@GetMapping(
			value = "/employeepurchase/activity/{activityId}/enterprise-behavior-stats",
			name = "获取活动企业行为统计")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityEnterpriseBehaviorStats(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "activityId",
							required = true,
							description = "活动 ID（非数字 → 422「活动ID无效」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("activityId") String activityId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		long companyId = readCompanyIdFromOperatorJwt(operatorJwt);
		long activityPk;
		try {
			activityPk = Long.parseLong(activityId.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("活动ID无效");
		}
		List<Map<String, Object>> list =
				activityEnterpriseBehaviorStatsService.loadEnterpriseStatsForActivity(companyId, activityPk);
		Map<String, Object> data = Map.of("list", list);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "下载活动企业行为统计",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map / company_id 无效 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "路径 activityId 非数字 → BadRequestException → 200 嵌入 422「活动ID无效」；活动不存在 → 422「活动不存在」；无参与企业 → 422「导出有误,暂无数据导出」（类级 resource=DINGO/badRequest=DINGO_422）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：校验后**异步派发**行为统计导出任务（文件不在本响应返回）。@Activated(employeepurchase.activity.enterprise_behavior_stats.download) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "employeepurchase.activity.enterprise_behavior_stats.download")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（任务已受理）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（活动ID无效 / 活动不存在 / 导出有误,暂无数据导出）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityStatsDownloadSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityStatsDownloadActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出受理成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-nodata",
											summary = "暂无数据导出（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.enterprise_behavior_stats.download】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/company_id 无效（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/company_id 无效（包装 code=401001）",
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
	@Activated(routeAlias = "employeepurchase.activity.enterprise_behavior_stats.download")
	@GetMapping(
			value = "/employeepurchase/activity/{activityId}/enterprise-behavior-stats/download",
			name = "下载活动企业行为统计")
	public ResponseEntity<ApiResult<Map<String, Object>>> downloadActivityEnterpriseBehaviorStats(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "activityId",
							required = true,
							description = "活动 ID（非数字 → 422「活动ID无效」；不存在 → 422「活动不存在」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("activityId") String activityId) {
		Map<String, Object> operatorJwt = requireOperatorJwt(request);
		long companyId = readCompanyIdFromOperatorJwt(operatorJwt);
		long activityPk = parseActivityId(activityId);
		ActivityAdminExportQuery query =
				new ActivityAdminExportQuery(
						companyId, activityPk, resolveDistributorScope(operatorJwt), readOperatorId(operatorJwt));
		scanStatsExportFacadeService.submitExport(query);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "下载活动企业小程序码",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map / company_id 无效 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "路径 activityId 非数字 → BadRequestException → 200 嵌入 422「活动ID无效」（类级 badRequest=DINGO_422）；无可导出数据 → ResourceException → 200 嵌入 422「导出有误,暂无数据导出」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：校验可导出后**异步派发**小程序码导出任务（文件不在本响应返回）。@Activated(employeepurchase.activity.download_qrcode) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "employeepurchase.activity.download_qrcode")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（任务已受理）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（活动ID无效 / 导出有误,暂无数据导出）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityQrcodeDownloadSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityQrcodeDownloadActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出受理成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-nodata",
											summary = "暂无数据导出（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.download_qrcode】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/company_id 无效（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/company_id 无效（包装 code=401001）",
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
	@Activated(routeAlias = "employeepurchase.activity.download_qrcode")
	@GetMapping(value = "/employeepurchase/activity/{activityId}/download-qrcode", name = "下载活动企业小程序码")
	public ResponseEntity<ApiResult<Map<String, Object>>> downloadActivityQrcode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "activityId",
							required = true,
							description = "活动 ID（非数字 → 422「活动ID无效」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("activityId") String activityId) {
		Map<String, Object> operatorJwt = requireOperatorJwt(request);
		long companyId = readCompanyIdFromOperatorJwt(operatorJwt);
		long activityPk = parseActivityId(activityId);
		ActivityAdminExportQuery query =
				new ActivityAdminExportQuery(
						companyId, activityPk, resolveDistributorScope(operatorJwt), readOperatorId(operatorJwt));
		qrcodeExportFacadeService.submitExport(query);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "创建员工内购活动",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：name/title/pic/share_pic/list_pic/pages_template_id/display_time/employee_begin_time/employee_end_time/minimum_amount/close_modify_hours_after_activity 恒必填（缺 → 422 对应文案）；"
							+ "employee_limitfee 旧契约必填、新契约默认 0；if_relative_join=1 时 invite_limit/relative_begin_time/relative_end_time 必填；if_share_limitfee=0 时 relative_limitfee 必填；purchase_mode 触发新契约（enterprise_configs/is_passphrase_enabled）。"
							+ "预热时间晚于员工/家属开始购买时间 → 422。company_id/distributor_id/operator_id 由 JWT 注入。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 即新增活动行（多分支联合：新契约 purchase_mode/enterprise_configs，旧契约 employee_limitfee/passphrase_enterprises）。"
							+ "副作用（@Transactional）：插入 employee_purchase_activities + 企业关联/配置。@Activated(employeepurchase.activity.create) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "employeepurchase.activity.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "创建员工内购活动入参（@FlexibleBody；11 字段恒必填，其余按契约/亲友分支）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ActivityCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"name\":\"示例内购\",\"title\":\"示例标题\",\"pic\":\"https://cdn.example.com/pic.jpg\","
																			+ "\"share_pic\":\"https://cdn.example.com/share.jpg\",\"list_pic\":\"https://cdn.example.com/list.jpg\","
																			+ "\"pages_template_id\":1,\"display_time\":1700000000,\"employee_begin_time\":1700000000,"
																			+ "\"employee_end_time\":1800000000,\"employee_limitfee\":10000,\"minimum_amount\":0,"
																			+ "\"close_modify_hours_after_activity\":0,\"enterprise_id\":[1]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 即新增活动行（多分支联合）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请输入活动名称 / 请输入活动标题 / 请上传活动图片 / 请选择活动首页关联模版 / 请选择活动预热时间 / 预热时间不能晚于员工开始购买时间 等）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data 活动行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"distributor_id\":0,"
															+ "\"name\":\"示例内购\",\"title\":\"示例标题\",\"status\":\"active\",\"enterprise_id\":[1],"
															+ "\"employee_limitfee\":10000,\"if_relative_join\":false,\"is_passphrase_enabled\":\"false\"}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "活动名称必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"请输入活动名称\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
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
	@Activated(routeAlias = "employeepurchase.activity.create")
	@PostMapping(value = "/employeepurchase/activity", name = "创建员工内购活动")
	public ResponseEntity<ApiResult<Map<String, Object>>> createActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = activityCreateService.create(merged, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新员工内购活动",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "路径 activityId 无效/活动不存在 → 422「未查询到更新数据」。请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：字段同创建（name/title/pic/share_pic/list_pic/pages_template_id/display_time/employee_begin_time/employee_end_time/minimum_amount/close_modify_hours_after_activity 恒必填）。"
							+ "历史活动不支持改购买方式与企业额度配置（→ 422「历史活动不支持修改购买方式与企业额度配置，请新建活动」）；购买方式创建后不可修改（→ 422）；if_relative_join=1 须 if_share_limitfee（→ 422「请选择亲友是否共享员工额度」）；预热时间晚于购买开始时间 → 422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 即更新后的活动行（多分支联合）。"
							+ "副作用（@Transactional）：更新 employee_purchase_activities + 企业关联/配置。@Activated(employeepurchase.activity.update) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "employeepurchase.activity.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新员工内购活动入参（@FlexibleBody；字段同创建，11 字段恒必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ActivityCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"name\":\"示例内购\",\"title\":\"示例标题\",\"pic\":\"https://cdn.example.com/pic.jpg\","
																			+ "\"share_pic\":\"https://cdn.example.com/share.jpg\",\"list_pic\":\"https://cdn.example.com/list.jpg\","
																			+ "\"pages_template_id\":1,\"display_time\":1700000000,\"employee_begin_time\":1700000000,"
																			+ "\"employee_end_time\":1800000000,\"employee_limitfee\":10000,\"minimum_amount\":0,"
																			+ "\"close_modify_hours_after_activity\":0,\"enterprise_id\":[1]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 即更新后的活动行（多分支联合）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未查询到更新数据 / 历史活动不支持修改购买方式与企业额度配置，请新建活动 / 购买方式与企业额度配置创建后不可修改 / 请选择亲友是否共享员工额度 / 预热时间不能晚于员工开始购买时间 / 请输入活动名称 等）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 活动行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"distributor_id\":0,"
															+ "\"name\":\"示例内购\",\"title\":\"示例标题\",\"status\":\"active\",\"enterprise_id\":[1],"
															+ "\"employee_limitfee\":10000,\"if_relative_join\":false,\"is_passphrase_enabled\":\"false\"}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "未查询到更新数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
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
	@Activated(routeAlias = "employeepurchase.activity.update")
	@PutMapping(value = "/employeepurchase/activity/{activityId}", name = "更新员工内购活动")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "activityId",
							required = true,
							description = "活动 ID（无效/不存在 → 422「未查询到更新数据」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("activityId") String activityId,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = activityCreateService.updateActivity(activityId, merged, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "设置活动是否共享库存",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（同名键 body 优先）："
							+ "activity_id 必填（缺失/空白 → 422「活动ID必填」；**非数字不报错**，直接成功 data.status=0）；"
							+ "if_share_store 必填（bool/0/1/\"true\"/\"false\"；缺失/非法 → 422「请选择是否共享库存」）。company_id 由 JWT 注入。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=受影响行数（int；1 翻转成功，0 非数字活动ID/已是目标值/无匹配，幂等，非 boolean）。"
							+ "副作用：UPDATE employee_purchase_activities.if_share_store（仅当前为 null 或相反值时命中；lambdaUpdate.set）。"
							+ "@Activated(employeepurchase.activity.if_share_store.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.activity.if_share_store.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "设置活动是否共享库存入参（@FlexibleBody；activity_id、if_share_store 均必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ActivityIfShareStoreBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"activity_id\":1,\"if_share_store\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=受影响行数（int；0 幂等/非数字活动ID）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（活动ID必填 / 请选择是否共享库存）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityIfShareStoreSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityIfShareStoreActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（data.status=受影响行数）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":1}}"),
									@ExampleObject(
											name = "success-noop",
											summary = "非数字活动ID/已是目标值（幂等，data.status=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":0}}"),
									@ExampleObject(
											name = "fail-activity-id",
											summary = "活动ID必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-share",
											summary = "请选择是否共享库存（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择是否共享库存\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.if_share_store.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "employeepurchase.activity.if_share_store.set")
	@PostMapping(value = "/employeepurchase/activity/if_share_store", name = "设置活动是否共享库存")
	public ResponseEntity<ApiResult<Map<String, Object>>> seIfShareStore(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> merged = mergeInputLikeFlexibleResolver(request, body);
		Map<String, Object> data = activityCreateService.seIfShareStore(merged, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "取消内购活动",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "仅路径 activityId（**无请求体**）：空白/非数字 → 422「活动不存在」；活动不存在 → 422「活动不存在」；"
							+ "display_time<now（为空按 0 比较，视为已开始）→ 422「只能取消未开始的活动」；不校验 status。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=受影响行数（int，通常 1，非 boolean）。"
							+ "副作用：display_time≥now 时 UPDATE employee_purchase_activities.status='cancel'（lambdaUpdate.set）。"
							+ "@Activated(employeepurchase.activity.cancel) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.activity.cancel")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=受影响行数（int）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（活动不存在 / 只能取消未开始的活动）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityCancelSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityCancelActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "取消成功（data.status=受影响行数）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":1}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "活动不存在/路径非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-started",
											summary = "活动已开始（嵌入 422）",
											value = "{\"data\":{\"message\":\"只能取消未开始的活动\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.cancel】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "employeepurchase.activity.cancel")
	@PostMapping(value = "/employeepurchase/activity/cancel/{activityId}", name = "取消内购活动")
	public ResponseEntity<ApiResult<Map<String, Object>>> cancelActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "activityId",
							required = true,
							description = "活动 ID（数字字符串；空白/非数字 → 422「活动不存在」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("activityId") String activityId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> data = activityCreateService.cancelActivity(activityId, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "暂停内购活动",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "仅路径 activityId（**无请求体**）：空白/非数字 → 422「活动不存在」；活动不存在 → 422「活动不存在」；status 非 active → 422「只能暂停进行中的活动」；"
							+ "非进行中窗口（员工与亲友开始时间均 >now，或员工与亲友结束时间均 <now；空时间按 0 比较）→ 422「只能暂停进行中的活动」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=受影响行数（int，通常 1，非 boolean）。"
							+ "副作用：进行中窗口内 UPDATE employee_purchase_activities.status='pending'（lambdaUpdate.set）。"
							+ "@Activated(employeepurchase.activity.suspend) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.activity.suspend")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=受影响行数（int）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（活动不存在 / 只能暂停进行中的活动）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivitySuspendSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivitySuspendActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "暂停成功（data.status=受影响行数）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":1}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "活动不存在/路径非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notongoing",
											summary = "活动非进行中（嵌入 422）",
											value = "{\"data\":{\"message\":\"只能暂停进行中的活动\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.suspend】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "employeepurchase.activity.suspend")
	@PostMapping(value = "/employeepurchase/activity/suspend/{activityId}", name = "暂停内购活动")
	public ResponseEntity<ApiResult<Map<String, Object>>> suspendActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "activityId",
							required = true,
							description = "活动 ID（数字字符串；空白/非数字 → 422「活动不存在」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("activityId") String activityId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> data = activityCreateService.suspendActivity(activityId, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "重新开始暂停的内购活动",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "仅路径 activityId（**无请求体**）：空白/非数字 → 422「活动不存在」；活动不存在 → 422「活动不存在」；当前 status 非 pending → 422「只能开始暂停中的活动」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=受影响行数（int，通常 1，非 boolean）。"
							+ "副作用：仅当活动 status='pending' 时 UPDATE employee_purchase_activities.status='active'（lambdaUpdate.set，避免覆盖其它字段）。"
							+ "@Activated(employeepurchase.activity.active) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.activity.active")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=受影响行数（int）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（活动不存在 / 只能开始暂停中的活动）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityActiveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityActiveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "恢复成功（data.status=受影响行数）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":1}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "活动不存在/路径非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notpending",
											summary = "活动非暂停中（嵌入 422）",
											value = "{\"data\":{\"message\":\"只能开始暂停中的活动\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.active】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "employeepurchase.activity.active")
	@PostMapping(value = "/employeepurchase/activity/active/{activityId}", name = "重新开始暂停的内购活动")
	public ResponseEntity<ApiResult<Map<String, Object>>> activeActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "activityId",
							required = true,
							description = "活动 ID（数字字符串；空白/非数字 → 422「活动不存在」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("activityId") String activityId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> data = activityCreateService.activeActivity(activityId, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "结束内购活动",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "仅路径 activityId（**无请求体**）：空白/非数字 → 422「活动不存在」；活动不存在 → 422「活动不存在」；display_time>now → 422「只能结束已开始的活动」（为空或 ≤now 放行）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=受影响行数（int；1 本次结束，0 已是 over 幂等仍成功，非 boolean）。"
							+ "副作用：UPDATE employee_purchase_activities.status='over'（仅 status≠over 命中；lambdaUpdate.set）。"
							+ "@Activated(employeepurchase.activity.end) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.activity.end")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=受影响行数（int；0 已是 over 幂等）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（活动不存在 / 只能结束已开始的活动）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityEndSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityEndActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "结束成功（data.status=受影响行数）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":1}}"),
									@ExampleObject(
											name = "success-idempotent",
											summary = "已是 over（幂等，data.status=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":0}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "活动不存在/路径非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notstarted",
											summary = "活动未开始（嵌入 422）",
											value = "{\"data\":{\"message\":\"只能结束已开始的活动\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.end】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "employeepurchase.activity.end")
	@PostMapping(value = "/employeepurchase/activity/end/{activityId}", name = "结束内购活动")
	public ResponseEntity<ApiResult<Map<String, Object>>> endActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "activityId",
							required = true,
							description = "活动 ID（数字字符串；空白/非数字 → 422「活动不存在」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("activityId") String activityId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> data = activityCreateService.endActivity(activityId, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "提前开始内购活动",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "JWT company_id 缺失/≤0 → ForbiddenException → 200 嵌入 403「未激活」（类级 resource=DINGO）。"
							+ "仅路径 activityId（**无请求体**）：空白/非数字 → 422「活动不存在」；活动不存在 → 422「活动不存在」；status 非 active → 422「只能提前开始有效的活动」；"
							+ "display_time/employee_begin_time 为空、或 display_time>now、或 employee_begin_time<now（非预热窗口）→ 422「只能提前开始预热中的活动」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=受影响行数（int，通常 1，非 boolean）。"
							+ "副作用：预热窗口内 UPDATE employee_purchase_activities.employee_begin_time=now（lambdaUpdate.set，提前员工购买开始时间）。"
							+ "@Activated(employeepurchase.activity.ahead) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.activity.ahead")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=受影响行数（int）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（活动不存在 / 只能提前开始有效的活动 / 只能提前开始预热中的活动）/ 403（未激活，company_id 缺失/≤0）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ActivityAheadSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													ActivityAheadActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "提前开始成功（data.status=受影响行数）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":1}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "活动不存在/路径非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notactive",
											summary = "活动非有效（嵌入 422）",
											value = "{\"data\":{\"message\":\"只能提前开始有效的活动\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notpreheat",
											summary = "非预热窗口（嵌入 422）",
											value = "{\"data\":{\"message\":\"只能提前开始预热中的活动\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "公司未激活（Dingo 嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.activity.ahead】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意公司未激活走 HTTP 200 + data.status_code=403，不在此形态。",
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
	@Activated(routeAlias = "employeepurchase.activity.ahead")
	@PostMapping(value = "/employeepurchase/activity/ahead/{activityId}", name = "提前开始内购活动")
	public ResponseEntity<ApiResult<Map<String, Object>>> aheadActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "activityId",
							required = true,
							description = "活动 ID（数字字符串；空白/非数字 → 422「活动不存在」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("activityId") String activityId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Map<String, Object> data = activityCreateService.aheadActivity(activityId, operatorJwt);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int[] requirePageAndPageSizeForAdminList(String pageParam, String pageSizeParam) {
		if (!StringUtils.hasText(pageParam) || !StringUtils.hasText(pageSizeParam)) {
			throw new BadRequestException("分页参数错误");
		}
		int page;
		int pageSize;
		try {
			page = Integer.parseInt(pageParam.trim());
			pageSize = Integer.parseInt(pageSizeParam.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("分页参数错误");
		}
		if (page < 1) {
			throw new BadRequestException("分页参数错误");
		}
		if (pageSize < 1 || pageSize > 100) {
			throw new BadRequestException("每页显示数量最大100");
		}
		return new int[] {page, pageSize};
	}

	private static Map<String, Object> mergeInputLikeFlexibleResolver(
			HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMapLikeResolver(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMapLikeResolver(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
	}

	private static long readCompanyIdFromOperatorJwt(Map<String, Object> operatorJwt) {
		Object co = operatorJwt.get("company_id");
		if (co == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLongCompany(co);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}
		return companyId;
	}

	private static long toLongCompany(Object co) {
		if (co instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(co.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static long readDistributorIdFromOperatorJwt(Map<String, Object> operatorJwt) {
		Object v = operatorJwt.get("distributor_id");
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			throw new BadRequestException("distributor_id 无效");
		}
	}

	private static Map<String, Object> requireOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		return operatorJwt;
	}

	private static long parseActivityId(String activityId) {
		try {
			return Long.parseLong(activityId.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("活动ID无效");
		}
	}

	private static Integer resolveDistributorScope(Map<String, Object> operatorJwt) {
		if (!"distributor".equals(stringOrEmpty(operatorJwt.get("operator_type")))) {
			return null;
		}
		long distributorId = readDistributorIdFromOperatorJwt(operatorJwt);
		return distributorId > 0L ? (int) distributorId : null;
	}

	private static long readOperatorId(Map<String, Object> operatorJwt) {
		Object v = operatorJwt.get("operator_id");
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static String stringOrEmpty(Object raw) {
		return raw == null ? "" : raw.toString().trim();
	}
}
