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

package cn.shopex.ecshopx.adapay.api.admin.v1;

import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListAuthFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayCorpMemberCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDealerDisableSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDealerDistributorsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDealerListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDealerRelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDealerResetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDealerSubDelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDealerUpdateBodyDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDealerUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDealerInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDealerParentGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.common.util.DataMasking;
import cn.shopex.ecshopx.adapay.service.DealerDelSubService;
import cn.shopex.ecshopx.adapay.service.DealerDistributorListService;
import cn.shopex.ecshopx.adapay.service.DealerInfoService;
import cn.shopex.ecshopx.adapay.service.DealerListService;
import cn.shopex.ecshopx.adapay.service.DealerOpenOrDisableService;
import cn.shopex.ecshopx.adapay.service.DealerParentIdService;
import cn.shopex.ecshopx.adapay.service.DealerRelDistributorService;
import cn.shopex.ecshopx.adapay.service.DealerResetPasswordService;
import cn.shopex.ecshopx.adapay.service.DealerUpdateService;
import cn.shopex.ecshopx.goods.web.DatapassBlockResolver;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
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
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Adapay 经销商", description = "汇付 Adapay 经销商账号：列表、详情、启禁用、关联店铺与重置密码")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RestController("dealerAdminV1")
@RequestMapping("/api/v1/adapay")
public class DealerController {

	private final DealerOpenOrDisableService dealerOpenOrDisableService;
	private final DealerRelDistributorService dealerRelDistributorService;
	private final DealerResetPasswordService dealerResetPasswordService;
	private final DealerUpdateService dealerUpdateService;
	private final DealerParentIdService dealerParentIdService;
	private final DealerDistributorListService dealerDistributorListService;
	private final DealerListService dealerListService;
	private final DealerInfoService dealerInfoService;
	private final DealerDelSubService dealerDelSubService;

	public DealerController(
			DealerOpenOrDisableService dealerOpenOrDisableService,
			DealerRelDistributorService dealerRelDistributorService,
			DealerResetPasswordService dealerResetPasswordService,
			DealerUpdateService dealerUpdateService,
			DealerParentIdService dealerParentIdService,
			DealerDistributorListService dealerDistributorListService,
			DealerListService dealerListService,
			DealerInfoService dealerInfoService,
			DealerDelSubService dealerDelSubService) {
		this.dealerOpenOrDisableService = dealerOpenOrDisableService;
		this.dealerRelDistributorService = dealerRelDistributorService;
		this.dealerResetPasswordService = dealerResetPasswordService;
		this.dealerUpdateService = dealerUpdateService;
		this.dealerParentIdService = dealerParentIdService;
		this.dealerDistributorListService = dealerDistributorListService;
		this.dealerListService = dealerListService;
		this.dealerInfoService = dealerInfoService;
		this.dealerDelSubService = dealerDelSubService;
	}

	@Operation(
			summary = "经销商列表",
			description =
					"按 JWT 租户 company_id 分页查询 operators（operator_type=dealer）："
							+ " JWT 为 dealer 时先初始化 dealer_parent_id（写副作用），按主账号 dealer_parent_id"
							+ " 过滤子账号（含自身）、created 升序；子账号无 parent/查无账号报「没有账号信息」；"
							+ "非 dealer 时仅主账号（is_dealer_main=1）、created 降序。"
							+ " 过滤：username LIKE（% _ \\ 转义）；contact/mobile 精确（先加密再比对密文列）；"
							+ "time_start+time_end 须同时非空，支持 yyyy-MM-dd HH:mm:ss 或 yyyy-MM-dd"
							+ "（起=startOfDay 止=23:59:59，Asia/Shanghai），格式错误报「时间参数格式不正确」；"
							+ "open_account_start+open_account_end 须同时非空，按 adapay_open_account_time"
							+ "（Unix 秒字符串）闭区间。"
							+ " 分页：page 缺省 1、page_size 缺省 20，均须 ≥1（否则「page/page_size 须为正整数」"
							+ "embedded 400）。data 固定 {total_count,list,count}（total_count=count）。"
							+ " 行为 OperatorResponseAssembler.toStatusMap 25 键（mobile/contact/password 库值原样）。"
							+ " @DataPass：非 dealer JWT 且屏蔽态时对行 mobile/contact 脱敏（dealer JWT 不脱敏）。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422（分页/时间参数为 400）。",
			operationId = "adapay.dealer.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list,count}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（没有账号信息 / 时间参数格式不正确）；分页/时间参数错误时 data.status_code=400。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayDealerListSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（1 个主账号）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"operator_id\":1,\"company_id\":1,"
															+ "\"mobile\":\"13800138000\",\"login_name\":\"dealer01\","
															+ "\"username\":\"示例经销商\",\"head_portrait\":null,"
															+ "\"password\":null,\"operator_type\":\"dealer\",\"eid\":null,"
															+ "\"passport_uid\":null,\"shopex_bind_account\":null,"
															+ "\"distributor_ids\":[{\"distributor_id\":1}],\"shop_ids\":[],"
															+ "\"regionauth_id\":0,\"contact\":\"张三\","
															+ "\"split_ledger_info\":null,\"adapay_open_account_time\":\"1700000000\","
															+ "\"merchant_id\":0,\"dealer_parent_id\":\"1\",\"is_dealer_main\":1,"
															+ "\"is_distributor_main\":0,\"is_merchant_main\":0,\"is_disable\":0,"
															+ "\"created\":1700000000,\"updated\":1700000000}],\"count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配账号",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,"
															+ "\"list\":[],\"count\":0}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page<1（embedded 400，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"page 须为正整数\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-time",
											summary = "时间格式错误（embedded 400）",
											value = "{\"data\":{\"message\":\"时间参数格式不正确\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-no-account",
											summary = "dealer 子账号无 parent",
											value = "{\"data\":{\"message\":\"没有账号信息\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "adapay.dealer.list")
	@GetMapping(value = "/dealer/list", name = "经销商列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> dealerList(
			@Parameter(description = "账号名称模糊过滤（username LIKE，% _ \\ 转义）；可选", example = "示例")
					@RequestParam(value = "username", required = false) String username,
			@Parameter(description = "联系人精确过滤（加密后比对密文列）；可选", example = "张三")
					@RequestParam(value = "contact", required = false) String contact,
			@Parameter(description = "手机号精确过滤（加密后比对密文列）；可选", example = "13800138000")
					@RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(
							description =
									"创建时间起；须与 time_end 同时非空；yyyy-MM-dd HH:mm:ss 或 yyyy-MM-dd"
											+ "（日期形态取当天 00:00:00，Asia/Shanghai）",
							example = "2023-11-01")
					@RequestParam(value = "time_start", required = false) String timeStart,
			@Parameter(
							description = "创建时间止；须与 time_start 同时非空；日期形态取当天 23:59:59",
							example = "2023-11-30 23:59:59")
					@RequestParam(value = "time_end", required = false) String timeEnd,
			@Parameter(
							description = "开户时间起（Unix 秒字符串，闭区间）；须与 open_account_end 同时非空",
							example = "1700000000")
					@RequestParam(value = "open_account_start", required = false) String openAccountStart,
			@Parameter(description = "开户时间止（Unix 秒字符串，闭区间）；须与 open_account_start 同时非空", example = "1800000000")
					@RequestParam(value = "open_account_end", required = false) String openAccountEnd,
			@Parameter(description = "页码；缺省 1；<1 报「page 须为正整数」（embedded 400）", example = "1")
					@RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@Parameter(description = "每页条数；缺省 20；<1 报「page_size 须为正整数」（embedded 400）", example = "20")
					@RequestParam(value = "page_size", required = false, defaultValue = "20") int pageSize,
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Map<String, Object> data = dealerListService.dealerList(
				companyId,
				jwtMap,
				username,
				contact,
				mobile,
				timeStart,
				timeEnd,
				openAccountStart,
				openAccountEnd,
				page,
				pageSize);
		Object operatorTypeObj = jwtMap.get("operator_type");
		boolean notDealer = operatorTypeObj == null || !"dealer".equals(operatorTypeObj.toString().trim());
		if (notDealer && DatapassBlockResolver.isBlocked(request)) {
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> list = (List<Map<String, Object>>) data.get("list");
			if (list != null) {
				for (Map<String, Object> row : list) {
					row.put(
							"mobile",
							DataMasking.maskMobile(String.valueOf(row.getOrDefault("mobile", ""))));
					row.put(
							"contact",
							DataMasking.maskTruename(
									String.valueOf(row.getOrDefault("contact", ""))));
				}
			}
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "经销商关联店铺列表",
			description =
					"按 JWT 租户 company_id 查询 distribution_distributor LEFT JOIN adapay_member"
							+ "（operator_type=distributor）与 operators（经销商）："
							+ " JWT 为 dealer（忽略大小写）时强制按主账号 dealer_id 过滤（子账号归并 parent，"
							+ "查无账号报「没有账号信息」），忽略 query dealer_id；"
							+ "非 dealer 时 query 带 dealer_id 键（含空值）即启用过滤，非整数报「dealer_id 格式不正确」。"
							+ " 过滤：name LIKE（% _ \\ 转义）；contact/mobile/province/city/area/adapay_fee_mode 精确"
							+ "（adapay_fee_mode 走 JSON_EXTRACT(split_ledger_info,'$.adapay_fee_mode')）；"
							+ "time_start+time_end 须同时非空才按 created 闭区间过滤；"
							+ "audit_state 1→B/C/D/无记录、2→A/0、3→E，其他非空值归 3。"
							+ " 分页：page 缺省 1（<1 报「page 须为正整数」embedded 400）；page_size 缺省 0=不分页全量，"
							+ ">0 时 LIMIT。data 固定 {list,count}，无 pager。"
							+ " 行内 audit_state 映射展示码（A/0→2；E→3；其余→1）；audit_state_name 因代码将数字码传入"
							+ "字母匹配恒为「未入网」（照实记录）；mobile/contact 双重解密明文；mer_name 取租户"
							+ " adapay_merchant_entry.mer_name 首条（查无 \"-\"）。"
							+ " @DataPass：屏蔽态对行 mobile/contact 脱敏。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422（page<1 为 400）。只读，无副作用。",
			operationId = "adapay.dealer.distributorList")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={list,count}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（dealer_id 格式不正确 / 没有账号信息）；page<1 时 data.status_code=400。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayDealerDistributorsSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（1 家已入网店铺）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"distributor_id\":1,\"name\":\"示例店铺\",\"contact\":\"张三\","
															+ "\"mobile\":\"13800138000\","
															+ "\"split_ledger_info\":{\"dealer_proportion\":10,"
															+ "\"headquarters_proportion\":90,\"adapay_fee_mode\":\"I\"},"
															+ "\"address\":\"北京市东城区示例路1号\",\"created\":1700000000,"
															+ "\"audit_state\":\"3\",\"audit_state_name\":\"未入网\","
															+ "\"username\":\"dealer01\",\"operator_id\":1,\"mer_name\":\"-\"}],"
															+ "\"count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配店铺",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"count\":0}}"),
									@ExampleObject(
											name = "fail-dealer-id",
											summary = "dealer_id 非整数（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"dealer_id 格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page<1（embedded 400，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"page 须为正整数\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "adapay.dealer.distributorList")
	@GetMapping(value = "/dealer/distributors", name = "经销商关联店铺列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> distributorList(
			@Parameter(
							description =
									"经销商 operator_id 过滤；可选；带键即启用（空值报格式错误）；须整数字符串；"
											+ "JWT 为 dealer 时本参数被忽略（强制主账号）",
							example = "1")
					@RequestParam(value = "dealer_id", required = false) String dealerId,
			@Parameter(description = "店铺名称模糊过滤（LIKE，% _ \\ 转义）；可选", example = "示例")
					@RequestParam(value = "name", required = false) String name,
			@Parameter(description = "联系人精确过滤；可选", example = "张三")
					@RequestParam(value = "contact", required = false) String contact,
			@Parameter(description = "手机号精确过滤；可选", example = "13800138000")
					@RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(
							description = "审核状态过滤：1 入网失败（B/C/D/无记录）；2 审核中（A/0）；3 入网成功（E）；其他非空值按 3",
							example = "3")
					@RequestParam(value = "audit_state", required = false) String auditState,
			@Parameter(description = "省精确过滤（d.province）；可选")
					@RequestParam(value = "province", required = false) String province,
			@Parameter(description = "市精确过滤（d.city）；可选")
					@RequestParam(value = "city", required = false) String city,
			@Parameter(description = "区精确过滤（d.area）；可选")
					@RequestParam(value = "area", required = false) String area,
			@Parameter(
							description = "手续费模式精确过滤（JSON_EXTRACT split_ledger_info.adapay_fee_mode）；可选",
							example = "I")
					@RequestParam(value = "adapay_fee_mode", required = false) String adapayFeeMode,
			@Parameter(description = "创建时间起（Unix 秒，闭区间）；须与 time_end 同时非空才生效", example = "1700000000")
					@RequestParam(value = "time_start", required = false) String timeStart,
			@Parameter(description = "创建时间止（Unix 秒，闭区间）；须与 time_start 同时非空才生效", example = "1800000000")
					@RequestParam(value = "time_end", required = false) String timeEnd,
			@Parameter(description = "页码；缺省 1；<1 报「page 须为正整数」（embedded 400）", example = "1")
					@RequestParam(value = "page", required = false, defaultValue = "1") int page,
			@Parameter(description = "每页条数；缺省 0=不分页返回全量；>0 时 LIMIT", example = "20")
					@RequestParam(value = "page_size", required = false, defaultValue = "0") int pageSize,
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		boolean dealerIdPresent = request.getParameterMap().containsKey("dealer_id");
		Map<String, Object> data = dealerDistributorListService.distributorList(
				companyId,
				jwtMap,
				dealerIdPresent,
				dealerId,
				name,
				contact,
				mobile,
				auditState,
				province,
				city,
				area,
				adapayFeeMode,
				timeStart,
				timeEnd,
				page,
				pageSize);
		if (DatapassBlockResolver.isBlocked(request)) {
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> list = (List<Map<String, Object>>) data.get("list");
			if (list != null) {
				for (Map<String, Object> row : list) {
					row.put(
							"mobile",
							DataMasking.maskMobile(String.valueOf(row.getOrDefault("mobile", ""))));
					row.put(
							"contact",
							DataMasking.maskTruename(
									String.valueOf(row.getOrDefault("contact", ""))));
				}
			}
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "经销商详情",
			description =
					"按 JWT 租户 company_id + 路径 id（目标 operator_id）查询经销商开户详情："
							+ " adapay_member（operator_type=dealer，id 降序取最新）→ person/corp 形态；"
							+ "无会员记录时仅返回 basicInfo（操作者查无为 []）。"
							+ " corp 形态叠加 adapay_corp_member 键（member 同名键覆盖；corp 的 audit_state/audit_desc"
							+ " 移除；attach_file 非空时替换为私有下载 URL 3600 秒，生成失败报「附件地址生成失败」；"
							+ "area=省名-市名，编号查无报「地区编号不存在」）；有结算账户记录时叠加 settle 6 键。"
							+ " audit_state 展示映射：0/A→A；B/C/D→B；E→C；其余→A；原始值放 hf_audit_state。"
							+ " split_ledger_info 条件透传（固定键 dealer_proportion/headquarters_proportion，合计≤100）。"
							+ " JWT operator_type=dealer 时校验账号与子账号 parent（查无报「没有账号信息」，"
							+ "并初始化 dealer_parent_id——本接口唯一写副作用）。"
							+ " @DataPass：X-Datapass-Block 头/属性 truthy 时对 contact/tel_no/user_name/cert_id/"
							+ "bank_* 及 corp 的 legal_person/legal_cert_id/card_no/card_name 脱敏。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " id 非正整数报「id 格式不正确」（HTTP 200 + Dingo 422）。",
			operationId = "adapay.dealer.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data 见 AdapayDealerInfoData"
								+ "（键集合随开户形态）；失败也走 HTTP 200：Dingo 信封 data.message +"
								+ " data.status_code=422（id 格式不正确 / 没有账号信息 / 地区编号不存在 / 附件地址生成失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayDealerInfoSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-corp",
											summary = "corp 已开户（键值为按代码规则/种子数据构造的样例）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"app_id\":\"app-x\","
															+ "\"order_no\":\"20231127120000123456\",\"member_id\":1,"
															+ "\"company_id\":1,\"dealer_id\":0,\"distributor_id\":0,"
															+ "\"operator_id\":1,\"operator_type\":\"dealer\",\"member_type\":\"corp\","
															+ "\"name\":\"示例科技有限公司\",\"prov_code\":\"0011\",\"area_code\":\"1100\","
															+ "\"social_credit_code\":\"91110000123456789X\","
															+ "\"social_credit_code_expires\":\"20991231\","
															+ "\"business_scope\":\"软件开发与销售\",\"legal_person\":\"李四\","
															+ "\"legal_cert_id\":\"110101199001011234\","
															+ "\"legal_cert_id_expires\":\"20991231\",\"legal_mp\":\"13800138000\","
															+ "\"address\":\"北京市东城区示例路1号\",\"zip_code\":\"100000\","
															+ "\"telphone\":\"010-12345678\",\"email\":\"a@b.com\","
															+ "\"attach_file\":\"https://example.com/storage/adapay/1/1700000000/"
															+ "0123456789abcdef0123456789abcdef.zip\",\"attach_file_name\":\"attach.zip\","
															+ "\"confirm_letter_file\":\"\",\"confirm_letter_file_name\":\"\","
															+ "\"bank_code\":\"01020000\",\"bank_acct_type\":\"1\","
															+ "\"card_no\":\"622200\",\"card_name\":\"示例科技有限公司\","
															+ "\"tel_no\":\"13800138000\",\"user_name\":\"示例科技有限公司\","
															+ "\"cert_id\":\"91110000123456789X\",\"audit_state\":\"C\","
															+ "\"audit_desc\":\"审核通过\",\"gender\":\"\",\"nickname\":\"\","
															+ "\"location\":\"北京市东城区示例路1号\",\"valid\":true,\"is_created\":true,"
															+ "\"is_update\":0,\"create_time\":1700000000,\"update_time\":1700000000,"
															+ "\"status\":\"\",\"error_info\":\"\",\"is_sms\":\"1\",\"cert_type\":\"\","
															+ "\"pid\":0,\"settle_account_id\":\"local_settle_account\","
															+ "\"bank_card_id\":\"622200\",\"bank_card_name\":\"示例科技有限公司\","
															+ "\"bank_cert_id\":\"110101199001011234\",\"bank_tel_no\":\"13800138000\","
															+ "\"bank_name\":\"中国工商银行\",\"area\":\"北京市-北京市\","
															+ "\"hf_audit_state\":\"E\","
															+ "\"split_ledger_info\":{\"dealer_proportion\":10,"
															+ "\"headquarters_proportion\":90},"
															+ "\"basicInfo\":{\"name\":\"dealer01\",\"contact\":\"张三\","
															+ "\"email\":\"a@b.com\",\"tel_no\":\"13800138000\","
															+ "\"area\":\"北京市-北京市\"}}}"),
									@ExampleObject(
											name = "success-no-member",
											summary = "未开户且操作者查无（basicInfo 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"basicInfo\":[]}}"),
									@ExampleObject(
											name = "fail-id-format",
											summary = "id 非正整数（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"id 格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-account",
											summary = "dealer 子账号无 parent",
											value = "{\"data\":{\"message\":\"没有账号信息\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "adapay.dealer.info")
	@GetMapping(value = "/dealer/{id}", name = "经销商详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> dealerInfo(
			@Parameter(
							description = "目标经销商 operator_id；正整数字符串（trim 后解析），否则报「id 格式不正确」",
							required = true,
							example = "1")
					@PathVariable("id") String id,
			@Parameter(hidden = true) HttpServletRequest request) {
		long targetOperatorId;
		try {
			targetOperatorId = Long.parseLong(id.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("id 格式不正确");
		}
		if (targetOperatorId <= 0L) {
			throw new BadRequestException("id 格式不正确");
		}
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Map<String, Object> data = dealerInfoService.dealerInfo(companyId, jwtMap, targetOperatorId);
		if (DatapassBlockResolver.isBlocked(request)) {
			Object biRaw = data.get("basicInfo");
			if (biRaw instanceof Map<?, ?>) {
				@SuppressWarnings("unchecked")
				Map<String, Object> bi = (Map<String, Object>) biRaw;
				bi.put(
						"contact",
						DataMasking.maskTruename(str(bi.get("contact"))));
				bi.put("tel_no", DataMasking.maskMobile(str(bi.get("tel_no"))));
			}
			if (data.containsKey("user_name") && StringUtils.hasText(str(data.get("user_name")))) {
				data.put("user_name", DataMasking.maskTruename(str(data.get("user_name"))));
			}
			if (data.containsKey("tel_no") && StringUtils.hasText(str(data.get("tel_no")))) {
				data.put("tel_no", DataMasking.maskMobile(str(data.get("tel_no"))));
			}
			if (data.containsKey("cert_id") && StringUtils.hasText(str(data.get("cert_id")))) {
				data.put("cert_id", DataMasking.maskIdcard(str(data.get("cert_id"))));
			}
			if (data.containsKey("bank_card_name") && StringUtils.hasText(str(data.get("bank_card_name")))) {
				data.put("bank_card_name", DataMasking.maskTruename(str(data.get("bank_card_name"))));
			}
			if (data.containsKey("bank_tel_no") && StringUtils.hasText(str(data.get("bank_tel_no")))) {
				data.put("bank_tel_no", DataMasking.maskMobile(str(data.get("bank_tel_no"))));
			}
			if (data.containsKey("bank_card_id") && StringUtils.hasText(str(data.get("bank_card_id")))) {
				data.put("bank_card_id", DataMasking.maskBankcard(str(data.get("bank_card_id"))));
			}
			if (data.containsKey("bank_cert_id") && StringUtils.hasText(str(data.get("bank_cert_id")))) {
				data.put("bank_cert_id", DataMasking.maskIdcard(str(data.get("bank_cert_id"))));
			}
			if ("corp".equals(String.valueOf(data.getOrDefault("member_type", "")).trim())) {
				if (data.containsKey("legal_person") && StringUtils.hasText(str(data.get("legal_person")))) {
					data.put("legal_person", DataMasking.maskTruename(str(data.get("legal_person"))));
				}
				if (data.containsKey("legal_cert_id") && StringUtils.hasText(str(data.get("legal_cert_id")))) {
					data.put("legal_cert_id", DataMasking.maskIdcard(str(data.get("legal_cert_id"))));
				}
				if (data.containsKey("card_no") && StringUtils.hasText(str(data.get("card_no")))) {
					data.put("card_no", DataMasking.maskBankcard(str(data.get("card_no"))));
				}
				if (data.containsKey("card_name") && StringUtils.hasText(str(data.get("card_name")))) {
					data.put("card_name", DataMasking.maskTruename(str(data.get("card_name"))));
				}
			}
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String str(Object o) {
		return o == null ? "" : String.valueOf(o);
	}

	@Operation(
			summary = "经销商开启 禁用",
			description =
					"按 JWT 租户 company_id + query operator_id 定位 operators 记录并设置 is_disable："
							+ " is_disable 仅 trim 后等于 \"1\" 视为禁用，其余值（含缺失/空/0）均视为开启。"
							+ " operator_id 缺失/空白或记录查无/更新 0 行报「未查询到更新数据」；"
							+ "非整数字符串报「operator_id 格式不正确」。"
							+ " 副作用：更新 operators.is_disable/updated；对 operators.distributor_ids JSON 中每个"
							+ " distributor_id 同步店铺 is_valid（\"true\"/\"false\"）并发布 DistributorUpdate 事件"
							+ "（distributor_id 非数字报「distributor_id 格式不正确」）；记 merchant 与 dealer 两条操作日志"
							+ "（子账号归并到 dealer_parent_id）。"
							+ " 入参为 query 双参数（PUT 无 body）。鉴权面 admin：Operator JWT；"
							+ "JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封：Resource/BadRequest（DINGO/DINGO_422）→ HTTP 200 + data.status_code=422。"
							+ "成功 data 固定 {status:true}。",
			operationId = "adapay.dealer.disable")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（未查询到更新数据 / operator_id 格式不正确 / distributor_id 格式不正确）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayDealerDisableSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "禁用成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "operator_id 缺失/记录查无（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id-format",
											summary = "operator_id 非整数",
											value = "{\"data\":{\"message\":\"operator_id 格式不正确\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.dealer.disable")
	@PutMapping(value = "/dealer/disable", name = "经销商开启 禁用")
	public ResponseEntity<ApiResult<Map<String, Object>>> openOrDisable(
			@Parameter(
							description =
									"目标经销商 operator_id；必填正整数字符串（trim 后解析）；缺失/查无报「未查询到更新数据」，"
											+ "非整数报「operator_id 格式不正确」",
							required = true,
							example = "1")
					@RequestParam(value = "operator_id", required = false) String operatorId,
			@Parameter(
							description = "是否禁用：trim 后 \"1\" 为禁用，其余值（含缺失/空/0）为开启",
							example = "1")
					@RequestParam(value = "is_disable", required = false) String isDisable,
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		long jwtOperatorId = 0L;
		Object opRaw = jwtMap.get("operator_id");
		if (opRaw instanceof Number) {
			jwtOperatorId = ((Number) opRaw).longValue();
		}

		dealerOpenOrDisableService.openOrDisable(companyId, jwtOperatorId, operatorId, isDisable);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "经销商关联店铺",
			description =
					"按 JWT 租户 company_id 建立/解除经销商与店铺的关联（PUT，入参全 query 无 body）："
							+ " is_rel trim 后非空且不为 \"0\"/\"false\"（忽略大小写）视为关联，否则解除。"
							+ " operator_id/distributor_id 必填整数字符串且须在 int 范围（否则「{字段} 格式不正确」）；"
							+ "经销商账号或店铺查无报「未查询到更新数据」。"
							+ " 店铺存在已入网会员（adapay_member operator_type=distributor、audit_state=E）时"
							+ "同步更新 distribution_distributor.split_ledger_info："
							+ " 关联须 headquarters_proportion+dealer_proportion≤100（否则「分账占比设置必须小于等于 100 %」），"
							+ "两占比按原始字符串写入；解除仅校验 hq≤100 且 dealer_proportion 置空串。"
							+ "占比参数非数字报「{字段} 格式不正确」，缺失按 0。"
							+ " 副作用：更新 distributor.dealer_id（关联=经销商 id / 解除=0）与 split_ledger_info；"
							+ "维护 operators.distributor_ids JSON（关联追加 {name,distributor_id字符串}，解除移除同 id 项）"
							+ "并更新 updated；记 distributor 与 dealer 两条操作日志（子账号归并 parent）。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422。成功 data 固定 {status:true}。",
			operationId = "adapay.dealer.rel")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（operator_id/distributor_id/headquarters_proportion/dealer_proportion 格式不正确 /"
								+ " 未查询到更新数据 / 分账占比设置必须小于等于 100 % / 数据序列化失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayDealerRelSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "关联成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "账号/店铺查无（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-proportion",
											summary = "占比合计超 100",
											value =
													"{\"data\":{\"message\":\"分账占比设置必须小于等于 100 %\","
															+ "\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id-format",
											summary = "distributor_id 非整数",
											value = "{\"data\":{\"message\":\"distributor_id 格式不正确\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.dealer.rel")
	@PutMapping(value = "/dealer/rel", name = "经销商关联店铺")
	public ResponseEntity<ApiResult<Map<String, Object>>> dealerRelDistributor(
			@Parameter(
							description = "经销商 operator_id；必填整数字符串（int 范围），否则「operator_id 格式不正确」",
							required = true,
							example = "1")
					@RequestParam(value = "operator_id", required = false) String operatorId,
			@Parameter(
							description = "店铺 distributor_id；必填整数字符串（int 范围），否则「distributor_id 格式不正确」",
							required = true,
							example = "1")
					@RequestParam(value = "distributor_id", required = false) String distributorId,
			@Parameter(description = "店铺名称（trim 后写入 operators.distributor_ids 条目的 name）；可选", example = "示例店铺")
					@RequestParam(value = "name", required = false) String name,
			@Parameter(
							description = "是否关联：trim 后非空且不为 \"0\"/\"false\"（忽略大小写）为关联，否则解除",
							example = "1")
					@RequestParam(value = "is_rel", required = false) String isRel,
			@Parameter(
							description = "总部分账占比（百分数）；可选，缺失按 0；非数字报格式错误；关联时与 dealer_proportion 合计≤100",
							example = "90")
					@RequestParam(value = "headquarters_proportion", required = false) String headquartersProportion,
			@Parameter(
							description = "经销商分账占比（百分数）；可选，缺失按 0；非数字报格式错误；解除时忽略并置空串",
							example = "10")
					@RequestParam(value = "dealer_proportion", required = false) String dealerProportion,
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		long jwtOperatorId = 0L;
		Object opRaw = jwtMap.get("operator_id");
		if (opRaw instanceof Number) {
			jwtOperatorId = ((Number) opRaw).longValue();
		}

		dealerRelDistributorService.dealerRelDistributor(
				companyId,
				jwtOperatorId,
				operatorId,
				distributorId,
				name,
				isRel,
				headquartersProportion,
				dealerProportion);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "经销商重置密码",
			description =
					"按 JWT 租户 company_id + 路径 operatorId 重置经销商账号密码："
							+ " 生成 12 位随机密码（大小写字母+数字+!@#，SecureRandom），经"
							+ " OperatorsCommandService.updateOperator 落库（账号查无报「未查询到更新数据」；"
							+ "跨租户报 ForbiddenException「无权操作该账号」→ HTTP 200 + data.status_code=403），"
							+ "随后短信下发新密码（手机号为空报「未查询到更新数据」；短信失败透传原因或「短信发送失败」）。"
							+ " 新密码不在响应中返回。"
							+ " 副作用：更新 operators.password；发送重置密码短信；记 merchant 与 dealer 两条操作日志"
							+ "（子账号归并 parent）。"
							+ " 路径 operatorId 空白报「请选择要修改的账号」，非整数报「operator_id 格式不正确」。"
							+ " PUT 无 query/body 入参。鉴权面 admin：Operator JWT；"
							+ "JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422（跨租户 403）。成功 data 固定 {status:true}。",
			operationId = "adapay.dealer.reset")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（请选择要修改的账号 / operator_id 格式不正确 / 未查询到更新数据 / 短信发送失败）；"
								+ "跨租户操作时 data.message=无权操作该账号、data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayDealerResetSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "重置成功（新密码经短信下发）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "账号查无/手机号为空（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "跨租户操作（HTTP 200，Dingo 403 信封）",
											value = "{\"data\":{\"message\":\"无权操作该账号\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-id-format",
											summary = "operatorId 非整数",
											value = "{\"data\":{\"message\":\"operator_id 格式不正确\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.dealer.reset")
	@PutMapping(value = "/dealer/reset/{operatorId}", name = "经销商重置密码")
	public ResponseEntity<ApiResult<Map<String, Object>>> resetPassword(
			@Parameter(
							description =
									"目标经销商 operator_id；整数字符串（trim 后解析）；空白报「请选择要修改的账号」，"
											+ "非整数报「operator_id 格式不正确」",
							required = true,
							example = "1")
					@PathVariable("operatorId") String operatorId,
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		long jwtOperatorId = 0L;
		Object opRaw = jwtMap.get("operator_id");
		if (opRaw instanceof Number) {
			jwtOperatorId = ((Number) opRaw).longValue();
		}

		dealerResetPasswordService.resetPassword(companyId, jwtOperatorId, operatorId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "经销商端账号编辑",
			description =
					"按 JWT 租户 company_id + 路径 operatorId 修改经销商账号密码（本接口仅消费 password 一个字段）："
							+ " 双通道——JSON body.password（trim 后非空）优先，回退同名 query password；"
							+ "均缺失/空白报「密码不能为空」；长度须 6-16 位（否则「密码必须6-16位」）。"
							+ " 路径 operatorId 空白报「请选择要修改的账号」，非整数报「operator_id 格式不正确」。"
							+ " 经 OperatorsCommandService.updateOperator 落库：账号查无报「未查询到更新数据」；"
							+ "跨租户报「无权操作该账号」（HTTP 200 + data.status_code=403）。"
							+ " 副作用：更新 operators.password（无短信/日志）。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422。成功 data 固定 {status:true}。",
			operationId = "adapay.dealer.update")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（请选择要修改的账号 / operator_id 格式不正确 / 密码不能为空 / 密码必须6-16位 /"
								+ " 未查询到更新数据）；跨租户时 data.message=无权操作该账号、data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayDealerUpdateSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-password-length",
											summary = "密码长度不符（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"密码必须6-16位\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-password-empty",
											summary = "body 与 query 均无密码",
											value = "{\"data\":{\"message\":\"密码不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "跨租户操作（HTTP 200，Dingo 403 信封）",
											value = "{\"data\":{\"message\":\"无权操作该账号\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.dealer.update")
	@PutMapping(value = "/dealer/update/{operatorId}", name = "经销商端账号编辑")
	public ResponseEntity<ApiResult<Map<String, Object>>> update(
			@Parameter(
							description =
									"目标经销商 operator_id；整数字符串（trim 后解析）；空白报「请选择要修改的账号」，"
											+ "非整数报「operator_id 格式不正确」",
							required = true,
							example = "1")
					@PathVariable("operatorId") String operatorId,
			@Parameter(
							description = "新密码明文（query 通道）；body.password 非空时被忽略；6-16 位",
							example = "abc123456")
					@RequestParam(value = "password", required = false) String passwordParam,
			@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "可选 JSON body；仅 password 键被读取，优先于同名 query",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	AdapayDealerUpdateBodyDoc.class)))
					@RequestBody(required = false) Map<String, Object> body,
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		long jwtOperatorId = 0L;
		Object opRaw = jwtMap.get("operator_id");
		if (opRaw instanceof Number) {
			jwtOperatorId = ((Number) opRaw).longValue();
		}

		String passwordPlain = null;
		if (body != null) {
			Object p = body.get("password");
			if (p != null) {
				String fromBody = String.valueOf(p).trim();
				if (!fromBody.isEmpty()) {
					passwordPlain = fromBody;
				}
			}
		}
		if (passwordPlain == null && passwordParam != null) {
			String fromQuery = passwordParam.trim();
			if (!fromQuery.isEmpty()) {
				passwordPlain = fromQuery;
			}
		}

		dealerUpdateService.update(companyId, operatorId, passwordPlain);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "删除经销商子账号",
			description =
					"按 JWT 租户 company_id + 路径 operatorId 删除经销商子账号（物理删除 operators 行）："
							+ " operatorId 空白报「operator_id 不能为空」；账号查无报「未找到删除账号」；"
							+ "is_dealer_main truthy（非 0/false）报「主账号不可删除」；"
							+ "删除 0 行报「删除的数据不存在」。"
							+ " 副作用：DELETE operators 记录（无软删/日志/事件）。"
							+ " DELETE 无 query/body 入参。鉴权面 admin：Operator JWT；"
							+ "JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422。成功 data 固定 {status:true}。",
			operationId = "adapay.dealer.del")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（operator_id 不能为空 / 未找到删除账号 / 主账号不可删除 / 删除的数据不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayDealerSubDelSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-main",
											summary = "主账号不可删除（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"主账号不可删除\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "账号查无",
											value = "{\"data\":{\"message\":\"未找到删除账号\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.dealer.del")
	@DeleteMapping(value = "/dealer/sub/del/{operatorId}", name = "删除经销商子账号")
	public ResponseEntity<ApiResult<Map<String, Object>>> delDealerSub(
			@Parameter(
							description =
									"目标子账号 operator_id；必填非空白；查无报「未找到删除账号」；主账号报「主账号不可删除」",
							required = true,
							example = "2")
					@PathVariable("operatorId") String operatorId,
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		dealerDelSubService.delDealerSub(companyId, operatorId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "获取经销商主账号id",
			description =
					"将当前 JWT 经销商身份解析为主经销商 operator_id：operator_type（trim+小写比较）"
							+ "非 dealer 报「登陆类型不是经销商」（distributor 也报错）；"
							+ "子账号（is_dealer_main falsy）取 operators.dealer_parent_id，"
							+ "查无账号或 parent≤0 报「没有账号信息」；主账号原样返回。"
							+ " 无 query/path/body 入参，身份全部取自 Operator JWT。"
							+ " data 固定 3 键：operator_type（JWT 原值）、operator_id 与 dealer_parent_id"
							+ "（同值，均为主账号 id）。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封：ResourceException（DINGO）→ HTTP 200 + data.status_code=422。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.dealer_parent.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data 3 键；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（登陆类型不是经销商 / 没有账号信息）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayDealerParentGetSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "主账号解析成功",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"operator_type\":\"dealer\","
															+ "\"operator_id\":1,\"dealer_parent_id\":1}}"),
									@ExampleObject(
											name = "fail-not-dealer",
											summary = "非经销商身份（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"登陆类型不是经销商\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-account",
											summary = "账号查无/子账号无 parent",
											value = "{\"data\":{\"message\":\"没有账号信息\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.dealer_parent.get")
	@GetMapping(value = "/dealer/dealer_parent/get", name = "获取经销商主账号id")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDealerParentId(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Map<String, Object> data = dealerParentIdService.getDealerParentId(companyId, jwtMap);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
