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

package cn.shopex.ecshopx.datacube.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysParamTypeMismatchEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.activation.CompanysActivationService;
import cn.shopex.ecshopx.companys.service.deliverystaff.AdminDeliveryStaffDataExportFilter;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeDeliveryStaffDataActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeDeliveryStaffDataBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeDeliveryStaffDataExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeDeliveryStaffDataExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.admin.v1.doc.DatacubeDeliveryStaffDataSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.service.DatacubeShopRoutePermissionService;
import cn.shopex.ecshopx.datacube.service.deliverystaff.AdminDeliveryStaffDataExportParamBuilder;
import cn.shopex.ecshopx.datacube.service.deliverystaff.AdminDeliveryStaffDataListService;
import cn.shopex.ecshopx.datacube.service.deliverystaff.DeliveryStaffDataExportFacadeService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.ShopLog;

@AdminAuth
@ShopLog
@Tag(name = "管理端-数据立方配送员统计", description = "配送员按日统计列表与导出（datacube deliverystaffdata）")
@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO)
@RestController("datacubeAdminV1DeliveryStaffData")
@RequestMapping("/api/v1/datacube")
public class DeliveryStaffDataController {

	private static final Pattern INTEGER_STRING = Pattern.compile("^-?\\d+$");

	private final CompanysActivationService companysActivationService;

	private final DatacubeShopRoutePermissionService datacubeShopRoutePermissionService;

	private final AdminDeliveryStaffDataExportParamBuilder adminDeliveryStaffDataExportParamBuilder;

	private final DeliveryStaffDataExportFacadeService deliveryStaffDataExportFacadeService;

	private final AdminDeliveryStaffDataListService adminDeliveryStaffDataListService;

	public DeliveryStaffDataController(
			CompanysActivationService companysActivationService,
			DatacubeShopRoutePermissionService datacubeShopRoutePermissionService,
			AdminDeliveryStaffDataExportParamBuilder adminDeliveryStaffDataExportParamBuilder,
			DeliveryStaffDataExportFacadeService deliveryStaffDataExportFacadeService,
			AdminDeliveryStaffDataListService adminDeliveryStaffDataListService) {
		this.companysActivationService = companysActivationService;
		this.datacubeShopRoutePermissionService = datacubeShopRoutePermissionService;
		this.adminDeliveryStaffDataExportParamBuilder = adminDeliveryStaffDataExportParamBuilder;
		this.deliveryStaffDataExportFacadeService = deliveryStaffDataExportFacadeService;
		this.adminDeliveryStaffDataListService = adminDeliveryStaffDataListService;
	}

	@Operation(
			summary = "获取配送员统计列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（datacube.deliverystaff.data）失败 → 403 嵌入。"
							+ "**成功为 Dingo 信封仅 data 键（无 code/msg）**，data 恒 2 键 total_count（Long）+ list（行恒 34 键）。"
							+ "start/end 为 **epoch 秒**（非 ISO）：空白/非数值 → 当天 00:00:00/23:59:59（Asia/Shanghai）；"
							+ "year（Integer ≠0）/month（yyyy-MM）/day（ISO）三者独立覆盖时间窗（后者覆盖前者），"
							+ "month/day 格式无效 → 真实 400 非法日期参数；start>end → 200 嵌入 422 结束日期要大于等于开始日期。"
							+ "page 空白→1、非整数/溢出→0；pageSize 空白/非整数/0/溢出→20、负数 → 真实 400 pageSize 非法、否则 min(v,50)；"
							+ "year 非数值 → 真实 400 参数类型错误。is_sort 真值（true/1/yes/on/y/非零整数）→ list 按 self_delivery_fee_count 倒序。"
							+ "delivery_staff_name/mobile trim 过滤；merchant_id/distributor_id 非数值忽略/归 0。"
							+ "只读，无副作用（ShopLogInterceptor 跳过 GET）。"
							+ "@Activated(datacube.deliverystaff.data) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "datacube.deliverystaff.data")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：Dingo 信封仅 data 键，data 恒 2 键 total_count（Long）+ list（行恒 34 键，"
								+ "含 role_data 角色行 8 键、distributor_ids 解码列表、5 配送员扩展列、4 聚合计数）。"
								+ "失败也走 HTTP 200：data.status_code=422（结束日期要大于等于开始日期）/"
								+ " 403（未激活・公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeDeliveryStaffDataSuccessEnvelopeDoc.class,
													DatacubeDeliveryStaffDataActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表（行恒 34 键；仅 data 信封）",
											value =
													"{\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"operator_id\":1,\"company_id\":1,\"mobile\":\"13800000000\","
															+ "\"login_name\":\"staff01\",\"operator_type\":\"self_delivery_staff\","
															+ "\"password\":null,\"eid\":null,\"passport_uid\":null,"
															+ "\"created\":1700000000,\"updated\":1700086400,"
															+ "\"distributor_ids\":[{\"distributor_id\":1}],\"shop_ids\":null,"
															+ "\"username\":\"张三\",\"head_portrait\":null,\"regionauth_id\":0,"
															+ "\"contact\":null,\"split_ledger_info\":null,\"is_disable\":false,"
															+ "\"adapay_open_account_time\":null,\"dealer_parent_id\":null,"
															+ "\"is_dealer_main\":true,\"merchant_id\":0,\"is_merchant_main\":false,"
															+ "\"is_distributor_main\":false,"
															+ "\"role_data\":[{\"role_id\":1,\"company_id\":1,\"distributor_id\":0,"
															+ "\"role_name\":\"配送员\",\"role_source\":\"platform\",\"permission\":{},"
															+ "\"created\":1700000000,\"updated\":1700086400}],"
															+ "\"staff_no\":\"S001\",\"payment_method\":\"order\",\"payment_fee\":0,"
															+ "\"staff_type\":\"distributor\",\"staff_attribute\":\"full_time\","
															+ "\"user_count\":0,\"order_count\":0,\"total_fee_count\":0,"
															+ "\"self_delivery_fee_count\":0}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list=[]）",
											value = "{\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-range",
											summary = "start>end（嵌入 422）",
											value = "{\"data\":{\"message\":\"结束日期要大于等于开始日期\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【datacube.deliverystaff.data】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400 双形态（均平铺 ApiResult，NON_NULL data 省略，不受 DingoResponse 影响）："
								+ "year 非数值（Integer 类型不匹配）→ {code:400,msg:参数类型错误: year}；"
								+ "BadRequestException（badRequest 缺省 NONE）→ {code:400,msg:pageSize 非法 / 非法日期参数 / 参数company_id错误}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysParamTypeMismatchEnvelopeDoc.class,
													DatacubeDeliveryStaffDataBadRequestEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "type-mismatch",
											summary = "year 非数值",
											value = "{\"code\":400,\"msg\":\"参数类型错误: year\"}"),
									@ExampleObject(
											name = "bad-request",
											summary = "month/day 格式无效",
											value = "{\"code\":400,\"msg\":\"非法日期参数\"}"),
									@ExampleObject(
											name = "pagesize-invalid",
											summary = "pageSize 负数",
											value = "{\"code\":400,\"msg\":\"pageSize 非法\"}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "datacube.deliverystaff.data")
	@GetMapping(value = "/deliverystaffdata", name = "获取配送员统计列表")
	public ResponseEntity<Map<String, Object>> getDeliveryStaffData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "配送员姓名（trim 后模糊过滤）", schema = @Schema(type = "string"))
			@RequestParam(name = "delivery_staff_name", required = false) String deliveryStaffName,
			@Parameter(description = "配送员手机号（trim 后过滤）", schema = @Schema(type = "string"))
			@RequestParam(name = "delivery_staff_mobile", required = false) String deliveryStaffMobile,
			@Parameter(description = "商户 id（String→Long，非数值忽略）", schema = @Schema(type = "string"))
			@RequestParam(name = "merchant_id", required = false) String merchantIdQuery,
			@Parameter(description = "分销员 id（String→Long，非数值归 0；>0 时过滤）", schema = @Schema(type = "string"))
			@RequestParam(name = "distributor_id", required = false) String distributorIdQuery,
			@Parameter(
					description = "开始时间（**epoch 秒**；空白/非数值 → 当天 00:00:00 Asia/Shanghai）",
					schema = @Schema(type = "string", example = "1700000000"))
			@RequestParam(name = "start", required = false) String startRaw,
			@Parameter(
					description = "结束时间（**epoch 秒**；空白/非数值 → 当天 23:59:59 Asia/Shanghai；须 ≥start）",
					schema = @Schema(type = "string", example = "1700086399"))
			@RequestParam(name = "end", required = false) String endRaw,
			@Parameter(
					description = "年份（Integer ≠0 → 全年时间窗；非数值 → 真实 400 参数类型错误；被 month/day 覆盖）",
					schema = @Schema(type = "integer", example = "2026"))
			@RequestParam(name = "year", required = false) Integer year,
			@Parameter(
					description = "月份（yyyy-MM → 整月时间窗，覆盖 year；格式无效 → 真实 400 非法日期参数；被 day 覆盖）",
					schema = @Schema(type = "string", example = "2026-11"))
			@RequestParam(name = "month", required = false) String month,
			@Parameter(
					description = "日期（ISO yyyy-MM-dd → 当天时间窗，覆盖 month；格式无效 → 真实 400 非法日期参数）",
					schema = @Schema(type = "string", example = "2026-11-29"))
			@RequestParam(name = "day", required = false) String day,
			@Parameter(
					description = "页码（String；空白→1，非整数/溢出→0）",
					schema = @Schema(type = "string", example = "1"))
			@RequestParam(name = "page", required = false) String pageRaw,
			@Parameter(
					description = "每页条数（String；空白/非整数/0/溢出→20，负数 → 真实 400 pageSize 非法，否则 min(v,50)）",
					schema = @Schema(type = "string", example = "20"))
			@RequestParam(name = "pageSize", required = false) String pageSizeRaw,
			@Parameter(
					description = "是否排序（true/1/yes/on/y/非零整数 → list 按 self_delivery_fee_count 倒序）",
					schema = @Schema(type = "string", example = "true"))
			@RequestParam(name = "is_sort", required = false) String isSortRaw) {
		Map<String, Object> user = requireOperatorUser(request);
		long companyId = requireActiveCompanyId(user);

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		datacubeShopRoutePermissionService.assertDeliveryStaffData(user);

		AdminDeliveryStaffDataExportFilter filter = adminDeliveryStaffDataExportParamBuilder.build(
				user,
				deliveryStaffName,
				deliveryStaffMobile,
				merchantIdQuery,
				distributorIdQuery,
				startRaw,
				endRaw,
				year,
				month,
				day);

		if (filter.getStartEpoch() > filter.getEndEpoch()) {
			throw new ResourceException("结束日期要大于等于开始日期");
		}

		int pageVal = resolvePage(pageRaw);
		int pageSizeVal = resolvePageSize(pageSizeRaw);
		boolean sort = shouldSortDeliveryStaffList(isSortRaw);

		Map<String, Object> result =
				adminDeliveryStaffDataListService.getDeliveryStaffDataList(filter, pageVal, pageSizeVal);
		if (sort) {
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> list = (List<Map<String, Object>>) result.get("list");
			if (list != null && !list.isEmpty()) {
				List<Map<String, Object>> sorted = new ArrayList<>(list);
				sorted.sort(Comparator.comparing(DeliveryStaffDataController::selfDeliveryFeeCountForSort).reversed());
				result = new LinkedHashMap<>(result);
				result.put("list", sorted);
			}
		}

		return ResponseEntity.ok(Map.of("data", result));
	}

	@Operation(
			summary = "获取配送员统计导出",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "控制器 JWT 属性非 Map → 真实 401 ApiResult {code:401,msg:未登录}（unauthorized 缺省 false）。"
							+ "company_id 缺失/≤0 → HTTP 200 + data.status_code=403「未激活」；非数值 → 500。"
							+ "公司未激活/禁用 → 403 嵌入；路由权限（datacube.deliverystaff.data.export）失败 → 403 嵌入。"
							+ "**成功为 Dingo 信封仅 data 键（无 code/msg）**，data 恒 1 键 status=true（仅表示已受理）。"
							+ "start/end 为 **epoch 秒**：空白/非数值 → 当天 00:00:00/23:59:59（Asia/Shanghai）；"
							+ "start>end → 200 嵌入 422 结束日期要大于等于开始日期。本端点不接受 year/month/day/page/pageSize/is_sort。"
							+ "delivery_staff_name/mobile trim 过滤；merchant_id/distributor_id 非数值忽略/归 0。"
							+ "副作用：缺省异步入队导出任务（文件异步生成）；"
							+ "datacube.cron.delivery-staff-export.sync-inline=true 时同步内联 CSV 导出。"
							+ "全部入参为 String，无类型不匹配/业务 400 分支。"
							+ "@Activated(datacube.deliverystaff.data.export) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "datacube.deliverystaff.data.export")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：Dingo 信封仅 data 键，data 恒 1 键 status=true（已受理导出）。"
								+ "失败也走 HTTP 200：data.status_code=422（结束日期要大于等于开始日期）/"
								+ " 403（未激活・公司未激活/禁用・路由无权限）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeDeliveryStaffDataExportSuccessEnvelopeDoc.class,
													DatacubeDeliveryStaffDataExportActivatedFailEnvelopeDoc.class,
													DatacubeCompanyDataForbiddenEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已受理导出（恒 status=true）",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-range",
											summary = "start>end（嵌入 422）",
											value = "{\"data\":{\"message\":\"结束日期要大于等于开始日期\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【datacube.deliverystaff.data.export】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句；"
								+ "黑名单/过期/校验失败「登录验证错误」）；控制器 JWT 属性非 Map →"
								+ " ApiResult {code:401,msg:未登录}（unauthorized 缺省 false，原文透出，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													DatacubeCompanyDataUnauthorizedPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											summary = "控制器 JWT 属性非 Map（ApiResult 原文）",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "注意未激活/路由无权限走 HTTP 200 + data.status_code=403，不在此形态。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；"
								+ "company_id 非数值（NumberFormatException）/同步内联导出或入队异常/DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "datacube.deliverystaff.data.export")
	@GetMapping(value = "/Deliverystaffdata/export", name = "获取配送员统计导出")
	public ResponseEntity<Map<String, Object>> exportDeliverystaffdata(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "配送员姓名（trim 后模糊过滤）", schema = @Schema(type = "string"))
			@RequestParam(name = "delivery_staff_name", required = false) String deliveryStaffName,
			@Parameter(description = "配送员手机号（trim 后过滤）", schema = @Schema(type = "string"))
			@RequestParam(name = "delivery_staff_mobile", required = false) String deliveryStaffMobile,
			@Parameter(description = "商户 id（String→Long，非数值忽略）", schema = @Schema(type = "string"))
			@RequestParam(name = "merchant_id", required = false) String merchantIdQuery,
			@Parameter(description = "分销员 id（String→Long，非数值归 0；>0 时过滤）", schema = @Schema(type = "string"))
			@RequestParam(name = "distributor_id", required = false) String distributorIdQuery,
			@Parameter(
					description = "开始时间（**epoch 秒**；空白/非数值 → 当天 00:00:00 Asia/Shanghai）",
					schema = @Schema(type = "string", example = "1700000000"))
			@RequestParam(name = "start", required = false) String startRaw,
			@Parameter(
					description = "结束时间（**epoch 秒**；空白/非数值 → 当天 23:59:59 Asia/Shanghai；须 ≥start）",
					schema = @Schema(type = "string", example = "1700086399"))
			@RequestParam(name = "end", required = false) String endRaw) {
		Map<String, Object> user = requireOperatorUser(request);
		long companyId = requireActiveCompanyId(user);

		companysActivationService.assertShopOperatorCompanyActive(companyId);
		datacubeShopRoutePermissionService.assertDeliveryStaffDataExport(user);

		AdminDeliveryStaffDataExportFilter filter = adminDeliveryStaffDataExportParamBuilder.build(
				user,
				deliveryStaffName,
				deliveryStaffMobile,
				merchantIdQuery,
				distributorIdQuery,
				startRaw,
				endRaw,
				null,
				null,
				null);

		if (filter.getStartEpoch() > filter.getEndEpoch()) {
			throw new ResourceException("结束日期要大于等于开始日期");
		}

		deliveryStaffDataExportFacadeService.submitExport(filter);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", true);
		return ResponseEntity.ok(Map.of("data", data));
	}

	private static Map<String, Object> requireOperatorUser(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		return user;
	}

	private static long requireActiveCompanyId(Map<String, Object> user) {
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}
		return companyId;
	}

	/** 缺省页码 1；无法解析为整数的 query 视为 0 再参与 offset（仓库侧对 offset 做下限钳制）。 */
	private static int resolvePage(String pageRaw) {
		if (!StringUtils.hasText(pageRaw)) {
			return 1;
		}
		String s = pageRaw.trim();
		if (INTEGER_STRING.matcher(s).matches()) {
			try {
				return Math.toIntExact(Long.parseLong(s));
			} catch (ArithmeticException | NumberFormatException e) {
				return 0;
			}
		}
		return 0;
	}

	private static int resolvePageSize(String pageSizeRaw) {
		if (!StringUtils.hasText(pageSizeRaw)) {
			return 20;
		}
		String s = pageSizeRaw.trim();
		if (!INTEGER_STRING.matcher(s).matches()) {
			return 20;
		}
		int v;
		try {
			v = Math.toIntExact(Long.parseLong(s));
		} catch (ArithmeticException | NumberFormatException e) {
			return 20;
		}
		if (v < 0) {
			throw new BadRequestException("pageSize 非法");
		}
		if (v == 0) {
			return 20;
		}
		return Math.min(v, 50);
	}

	private static boolean shouldSortDeliveryStaffList(String isSortRaw) {
		if (isSortRaw == null) {
			return false;
		}
		String s = isSortRaw.trim();
		if (s.isEmpty()) {
			return false;
		}
		String lower = s.toLowerCase(Locale.ROOT);
		if ("true".equals(lower)
				|| "1".equals(lower)
				|| "yes".equals(lower)
				|| "on".equals(lower)
				|| "y".equals(lower)) {
			return true;
		}
		if (INTEGER_STRING.matcher(s).matches()) {
			try {
				return Long.parseLong(s) != 0L;
			} catch (NumberFormatException e) {
				return false;
			}
		}
		return false;
	}

	private static long selfDeliveryFeeCountForSort(Map<String, Object> row) {
		Object v = row.get("self_delivery_fee_count");
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static long toLong(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}
}
