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

package cn.shopex.ecshopx.distribution.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.distribution.service.DistributeCompanyCountService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysParamTypeMismatchEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCountActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionCountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionLogsListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionLogsListSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.distribution.service.DistributeLogsListCoreService;
import cn.shopex.ecshopx.distribution.service.DistributeLogsListRequestGate;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-分销佣金记录", description = "佣金记录列表与分销统计（distribution logs/count）")
@RestController("distributionAdminV1DistributeLogs")
@RequestMapping("/api/v1/distribution")
public class DistributeLogsController {

	private static final String DISTRIBUTE_LOGS_PAGE_ERROR = "分页参数错误";
	private static final String DISTRIBUTE_LOGS_PAGESIZE_ERROR = "每页最多查询50条数据";

	private final DistributeLogsListRequestGate distributeLogsListRequestGate;
	private final DistributeLogsListCoreService distributeLogsListCoreService;
	private final DistributeCompanyCountService distributeCompanyCountService;

	public DistributeLogsController(
			DistributeLogsListRequestGate distributeLogsListRequestGate,
			DistributeLogsListCoreService distributeLogsListCoreService,
			DistributeCompanyCountService distributeCompanyCountService) {
		this.distributeLogsListRequestGate = distributeLogsListRequestGate;
		this.distributeLogsListCoreService = distributeLogsListCoreService;
		this.distributeCompanyCountService = distributeCompanyCountService;
	}

	@Operation(
			summary = "获取佣金记录",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封"
							+ " {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/≤0 → 200 嵌入 403「未激活」；路由权限失败 → 403/422 嵌入；公司未激活/禁用 → 403 嵌入。"
							+ "page/pageSize **业务必填**（Integer；page ≥1，pageSize 1..50；缺失/越界 → 控制器捕获返回 200 {data:{message:分页参数错误/每页最多查询50条数据,status_code:422}}）；"
							+ "非数值 → 真实 400 参数类型错误。distributor_id 缺省 \"0\"（>0 eq 过滤）；is_close truthy 时 eq 过滤（\"true\" → true）。"
							+ "Accept-Language 影响 plan_close_date 格式化语言。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（Integer）+ list（行恒 19 键，create_time 倒序）。"
							+ "只读，无副作用（ShopLogInterceptor 跳过 GET）。"
							+ "@Activated(front.wxapp.distribution.log) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "front.wxapp.distribution.log")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count（Integer）+ list（行 19 键）。"
								+ "失败也走 HTTP 200：data.status_code=422（分页参数错误 / 每页最多查询50条数据 /"
								+ " 帐号没有绑定角色，请联系管理员添加）/ 403（未激活・未激活或者被禁止登入・您没有此操作的权限）/"
								+ " 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionLogsListSuccessEnvelopeDoc.class,
													DistributionLogsListActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "佣金记录（行 19 键 + total_count）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,"
															+ "\"distributor_id\":1,\"order_id\":1,\"item_id\":1,\"mobile\":null,"
															+ "\"item_name\":\"商品\",\"company_id\":1,\"distributor_mobile\":null,\"user_id\":1,"
															+ "\"pic\":null,\"num\":1,\"rebate\":0,\"total_rebate\":0,\"is_close\":false,"
															+ "\"plan_close_time\":1700000000,\"plan_close_date\":\"2026年11月29日9时\","
															+ "\"shop_id\":0,\"create_time\":1700000000,\"update_time\":1700086400}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-pagination",
											summary = "分页参数错误（嵌入 422，控制器捕获）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【front.wxapp.distribution.log】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（平铺 ApiResult，NON_NULL data 省略）：page/pageSize 非数值（Integer 类型不匹配）→"
								+ " {code:400,msg:参数类型错误: 参数名}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "front.wxapp.distribution.log")
	@GetMapping(value = "/logs", name = "获取佣金记录")
	public ResponseEntity<?> getDistributeLogs(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "页码（Integer，**业务必填**；≥1；缺失/越界 → 嵌入 422 分页参数错误；非数值 → 真实 400）",
					required = true,
					example = "1",
					schema = @Schema(type = "integer"))
			@RequestParam(value = "page", required = false) Integer page,
			@Parameter(
					description = "每页条数（Integer，**业务必填**；1..50；缺失/越界 → 嵌入 422 每页最多查询50条数据；非数值 → 真实 400）",
					required = true,
					example = "20",
					schema = @Schema(type = "integer"))
			@RequestParam(value = "pageSize", required = false) Integer pageSize,
			@Parameter(
					description = "分销员 id（可选；缺省 \"0\"；>0 eq 过滤）",
					example = "0",
					schema = @Schema(type = "string"))
			@RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorId,
			@Parameter(
					description = "是否结算（可选；truthy 时 eq 过滤，\"true\" → true）",
					schema = @Schema(type = "string"))
			@RequestParam(value = "is_close", required = false) String isCloseRaw,
			@Parameter(hidden = true) Locale locale) {
		Map<String, Object> merged = new LinkedHashMap<>();
		if (page != null) {
			merged.put("page", page);
		}
		if (pageSize != null) {
			merged.put("pageSize", pageSize);
		}
		merged.put("distributor_id", distributorId);
		merged.put("is_close_raw", isCloseRaw);

		try {
			Map<String, Object> user = distributeLogsListRequestGate.validateBeforeList(request, merged);
			Map<String, Object> data = distributeLogsListCoreService.buildList(user, merged, locale);
			return ResponseEntity.ok(ApiResult.ok(data));
		} catch (ResourceException ex) {
			String msg = ex.getMessage();
			if (DISTRIBUTE_LOGS_PAGE_ERROR.equals(msg) || DISTRIBUTE_LOGS_PAGESIZE_ERROR.equals(msg)) {
				LinkedHashMap<String, Object> payload = new LinkedHashMap<>();
				payload.put("message", msg);
				payload.put("status_code", 422);
				LinkedHashMap<String, Object> root = new LinkedHashMap<>();
				root.put("data", payload);
				return ResponseEntity.ok(root);
			}
			throw ex;
		}
	}

	@Operation(
			summary = "获取分销统计",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封"
							+ " {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/≤0 → 200 嵌入 403「未激活」；路由权限（front.wxapp.distribution.count）失败 → 403 嵌入「您没有此操作的权限」/"
							+ " 422 嵌入「帐号没有绑定角色，请联系管理员添加」；公司未激活/禁用 → 403 嵌入。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 7 键（驼峰，Long，null 归 0）："
							+ "itemTotalPrice/rebateTotal/noCloseRebate/cashWithdrawalRebate/freezeCashWithdrawalRebate/rechargeRebate/payedRebate。"
							+ "无入参。只读，无副作用（ShopLogInterceptor 跳过 GET）。无真实 400 分支。"
							+ "@Activated(front.wxapp.distribution.count) 失败 → HTTP 200 + data.status_code=500 + data.code。",
			operationId = "front.wxapp.distribution.count")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 7 键（驼峰，Long）。"
								+ "失败也走 HTTP 200：data.status_code=403（未激活・未激活或者被禁止登入・您没有此操作的权限）/"
								+ " 422（帐号没有绑定角色，请联系管理员添加）/ 500 + code（@Activated 失败，400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionCountSuccessEnvelopeDoc.class,
													DistributionCountActivatedFailEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "分销统计（data 恒 7 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"itemTotalPrice\":0,\"rebateTotal\":0,"
															+ "\"noCloseRebate\":0,\"cashWithdrawalRebate\":0,\"freezeCashWithdrawalRebate\":0,"
															+ "\"rechargeRebate\":0,\"payedRebate\":0}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "company_id 缺失/≤0（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-role",
											summary = "staff 未绑定角色（嵌入 422）",
											value = "{\"data\":{\"message\":\"帐号没有绑定角色，请联系管理员添加\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【front.wxapp.distribution.count】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "front.wxapp.distribution.count")
	@GetMapping(value = "/count", name = "获取分销统计")
	public ResponseEntity<?> getCompanyCount(@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> user = distributeLogsListRequestGate.validateBeforeCompanyCount(request);
		long companyId = toLong(user.get("company_id"));
		Map<String, Object> data = distributeCompanyCountService.getCount(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long toLong(Object o) {
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}
}
