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

package cn.shopex.ecshopx.community.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.community.domain.dto.CommunityChiefListRowDto;
import cn.shopex.ecshopx.community.service.CommunityChiefCashWithdrawalProcessService;
import cn.shopex.ecshopx.community.service.CommunityChiefCashWithdrawalQueryService;
import cn.shopex.ecshopx.community.service.CommunityChiefService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.common.port.MerchantPaymentTradeQueryPort;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityCashWithdrawalListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityCashWithdrawalPayinfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityCashWithdrawalProcessSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityChiefRebateCountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityServerErrorEnvelopeDoc;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Community 团长佣金提现（管理端）", description = "团长业绩、佣金提现列表/处理/支付信息")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("communityAdminV1ChiefCashWithdrawal")
@RequestMapping("/api/v1/community")
public class CommunityChiefCashWithdrawalController {

	private final CommunityChiefCashWithdrawalProcessService communityChiefCashWithdrawalProcessService;
	private final CommunityChiefCashWithdrawalQueryService communityChiefCashWithdrawalQueryService;
	private final MerchantPaymentTradeQueryPort merchantPaymentTradeQueryService;
	private final CommunityChiefService communityChiefService;
	private final ObjectMapper objectMapper;

	public CommunityChiefCashWithdrawalController(
			CommunityChiefCashWithdrawalProcessService communityChiefCashWithdrawalProcessService,
			CommunityChiefCashWithdrawalQueryService communityChiefCashWithdrawalQueryService,
			MerchantPaymentTradeQueryPort merchantPaymentTradeQueryService,
			CommunityChiefService communityChiefService,
			ObjectMapper objectMapper) {
		this.communityChiefCashWithdrawalProcessService = communityChiefCashWithdrawalProcessService;
		this.communityChiefCashWithdrawalQueryService = communityChiefCashWithdrawalQueryService;
		this.merchantPaymentTradeQueryService = merchantPaymentTradeQueryService;
		this.communityChiefService = communityChiefService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "团长业绩列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失经 unauthorized=true"
							+ " 包装为 401001；company_id 非数字 NFE → HTTP 500）。"
							+ " 分页**必填且先于 JWT 校验**：page ≥1（否则「分页参数错误」）、pageSize 1–100"
							+ "（否则「每页最多查询100条数据」），均 HTTP 200+422。"
							+ " chief_name/chief_mobile trim 非空**精确等值**；distributor JWT 读 distributor_id"
							+ "（缺失/非法 → **不限店铺**；整数等值），非 distributor 固定 0 平台团长。"
							+ " data={total_count,list}：list 非空时行 32 键=CommunityChiefListRowDto 27 键"
							+ "（同团长列表）+ 5 佣金聚合（cash_withdrawal_rebate 可提=已过期佣金−已提−冻结可为负/"
							+ "payed_rebate/freeze_cash_withdrawal_rebate/no_close_rebate 未过期/rebate_total 总额；"
							+ "查无聚合全 0）；created_at 倒序；同一团长多店铺绑定可多行；无匹配 {total_count:0,list:[]}。"
							+ "只读无副作用。",
			operationId = "community.chief.rebate.count",
			parameters = {
				@Parameter(name = "chief_name", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "团长名称（trim 非空精确等值）", example = "张三"),
				@Parameter(name = "chief_mobile", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "团长手机号（trim 非空精确等值）", example = "13800138000"),
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（仅 distributor JWT；缺失/非法 → 不限店铺；整数等值；非 distributor 固定 0）",
						example = "12")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list}（行 32 键见"
								+ " CommunityChiefRebateRow）；分页校验失败也走 HTTP 200：data.status_code=422"
								+ "（分页参数错误 / 每页最多查询100条数据）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityChiefRebateCountSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 个团长（行 32 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"chief_id\":5,\"company_id\":1,"
															+ "\"chief_name\":\"张三\",\"chief_avatar\":null,"
															+ "\"chief_mobile\":\"13800138000\",\"chief_desc\":null,"
															+ "\"chief_intro\":null,\"province\":\"上海市\",\"city\":\"上海市\","
															+ "\"area\":\"黄浦区\",\"regions_id\":null,\"regions\":null,"
															+ "\"address\":\"示例路100号\",\"lng\":null,\"lat\":null,"
															+ "\"user_id\":5,\"created_at\":1700000000,\"updated_at\":1700000000,"
															+ "\"alipay_name\":null,\"alipay_account\":null,\"bank_name\":null,"
															+ "\"bankcard_no\":null,\"apply_time\":1700000000,"
															+ "\"approve_time\":1700000000,\"distributor_id\":0,\"source\":1,"
															+ "\"extra_data\":null,\"cash_withdrawal_rebate\":400,"
															+ "\"payed_rebate\":500,\"freeze_cash_withdrawal_rebate\":100,"
															+ "\"no_close_rebate\":200,\"rebate_total\":1000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 缺失（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.chief.rebate.count】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JWT company_id 非数字（Long.parseLong NFE）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.chief.rebate.count")
	@GetMapping(value = "/rebate/count", name = "团长业绩列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getChiefRebateCount(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（必填 ≥1；缺失/空/非法/＜1 报「分页参数错误」HTTP 200+422）", required = true, example = "1")
					@RequestParam(value = "page", required = false) String pageParam,
			@Parameter(description = "每页条数（必填 1–100；缺失/空/非法/越界报「每页最多查询100条数据」HTTP 200+422）",
					required = true, example = "20")
					@RequestParam(value = "pageSize", required = false) String pageSizeParam,
			@Parameter(description = "团长名称（trim 非空精确等值匹配）", example = "张三")
					@RequestParam(value = "chief_name", required = false) String chiefName,
			@Parameter(description = "团长手机号（trim 非空精确等值匹配）", example = "13800138000")
					@RequestParam(value = "chief_mobile", required = false) String chiefMobile) {
		int page = parseCashWithdrawalListPage(pageParam);
		int pageSize = parseCashWithdrawalListPageSize(pageSizeParam);

		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLongCompany(cid);
		String operatorType = stringVal(ud.get("operator_type"));

		Long distributorIdFilter;
		if (Objects.equals(operatorType, "distributor")) {
			Integer parsed = parseIntFromStringLooseOrNull(request.getParameter("distributor_id"));
			distributorIdFilter = parsed == null ? null : Long.valueOf(parsed.longValue());
		} else {
			distributorIdFilter = 0L;
		}

		String chiefNameOrNull =
				chiefName == null || !StringUtils.hasText(chiefName.trim()) ? null : chiefName.trim();
		String chiefMobileOrNull =
				chiefMobile == null || !StringUtils.hasText(chiefMobile.trim()) ? null : chiefMobile.trim();

		Map<String, Object> data =
				communityChiefService.listChiefsByDistributorJoin(
						distributorIdFilter, companyId, chiefNameOrNull, chiefMobileOrNull, page, pageSize);

		Object listObj = data.get("list");
		if (!(listObj instanceof List<?> list) || list.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(data));
		}

		List<Long> chiefIds = new ArrayList<>();
		for (Object el : list) {
			if (el instanceof CommunityChiefListRowDto dto && dto.getChiefId() != null) {
				chiefIds.add(dto.getChiefId());
			}
		}
		if (chiefIds.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(data));
		}

		Map<Long, Map<String, Object>> agg =
				communityChiefCashWithdrawalQueryService.buildChiefRebateAggregateByChiefIds(companyId, chiefIds);

		List<Map<String, Object>> outputList = new ArrayList<>(list.size());
		for (Object el : list) {
			CommunityChiefListRowDto dto = (CommunityChiefListRowDto) el;
			Map<String, Object> rowMap =
					new LinkedHashMap<>(
							objectMapper.convertValue(dto, new TypeReference<Map<String, Object>>() {}));
			Long chiefId = dto.getChiefId();
			Map<String, Object> aggRow = chiefId != null ? agg.get(chiefId) : null;
			rowMap.put("cash_withdrawal_rebate", longOrZero(aggRow, "cash_withdrawal_rebate"));
			rowMap.put("payed_rebate", longOrZero(aggRow, "payed_rebate"));
			rowMap.put("freeze_cash_withdrawal_rebate", longOrZero(aggRow, "freeze_cash_withdrawal_rebate"));
			rowMap.put("no_close_rebate", longOrZero(aggRow, "no_close_rebate"));
			rowMap.put("rebate_total", longOrZero(aggRow, "rebate_total"));
			outputList.add(rowMap);
		}
		data.put("list", outputList);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "团长佣金提现列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或非数字均按「未登录」"
							+ "经 unauthorized=true 包装为 401001；company_id 非数字 NFE → HTTP 500）。"
							+ " 分页**必填**（先于 JWT 校验）：page ≥1 整数（缺失/空/非法/＜1 报「分页参数错误」）；"
							+ "pageSize 1–100 整数（缺失/空/非法/越界报「每页最多查询100条数据」）；均 HTTP 200+422。"
							+ " 过滤：mobile trim 后**加密精确匹配**（库内密文存储）；status trim 后精确匹配"
							+ "（apply 待处理/reject 拒绝/success 成功/process 处理中/failed 失败）；"
							+ "distributor JWT 读 query distributor_id（宽松整数解析，缺失/非法按 0），"
							+ "非 distributor 固定 distributor_id=0 平台团长。"
							+ " data 三键：total_count（受过滤影响）、list（行 17 键：15 实体键 + created_date"
							+ "（系统时区 yyyy-MM-dd HH:mm:ss）+ cash_withdrawal_rebate（已过售后期佣金−已提−冻结，可为负）；"
							+ "created 倒序；mobile 解密输出，DataPass 遮罩开启时 前3+******+第10位起）、"
							+ "count（4 聚合键，**不受 mobile/status 过滤影响**：rebate_total 佣金总额（无订单 null）/"
							+ "freeze_cash_withdrawal_rebate apply 合计/payed_rebate success 合计/apply_chief_num 去重团长数）。"
							+ "只读无副作用。",
			operationId = "community.chief.cash_withdrawal.list",
			parameters = {
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（仅 distributor JWT 读取；宽松整数解析，缺失/非法按 0 平台团长；其他类型忽略、固定 0）",
						example = "12")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list,count}；"
								+ "分页校验失败也走 HTTP 200：data.status_code=422（分页参数错误 / 每页最多查询100条数据）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityCashWithdrawalListSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 条待处理申请（行 17 键 + count 4 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"id\":1,\"company_id\":1,\"distributor_id\":0,"
															+ "\"chief_id\":5,\"pay_account\":\"oX1234567890\","
															+ "\"account_name\":\"张三\",\"bank_name\":null,"
															+ "\"mobile\":\"13800138000\",\"money\":100,\"status\":\"apply\","
															+ "\"remarks\":null,\"pay_type\":\"wechat\",\"wxa_appid\":null,"
															+ "\"created\":1700000000,\"updated\":1700000000,"
															+ "\"created_date\":\"2023-11-15 06:13:20\","
															+ "\"cash_withdrawal_rebate\":400}],"
															+ "\"count\":{\"rebate_total\":1000,"
															+ "\"freeze_cash_withdrawal_rebate\":100,\"payed_rebate\":500,"
															+ "\"apply_chief_num\":3}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（count 仍全量统计；无订单 rebate_total=null）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[],"
															+ "\"count\":{\"rebate_total\":null,"
															+ "\"freeze_cash_withdrawal_rebate\":0,\"payed_rebate\":0,"
															+ "\"apply_chief_num\":0}}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 缺失（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pagesize",
											summary = "pageSize 超上限",
											value = "{\"data\":{\"message\":\"每页最多查询100条数据\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value =
														"{\"code\":403,\"msg\":\"您没有操作权限【community.chief.cash_withdrawal.list】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JWT company_id 非数字（Long.parseLong NFE）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.chief.cash_withdrawal.list")
	@GetMapping(value = "/cash_withdrawal", name = "团长佣金提现列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCashWithdrawalList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（必填，≥1 整数；缺失/空/非法/＜1 报「分页参数错误」HTTP 200+422）", required = true, example = "1")
					@RequestParam(value = "page", required = false) String pageParam,
			@Parameter(description = "每页条数（必填，1–100 整数；缺失/空/非法/越界报「每页最多查询100条数据」HTTP 200+422）",
					required = true, example = "20")
					@RequestParam(value = "pageSize", required = false) String pageSizeParam,
			@Parameter(description = "手机号（trim 后加密精确匹配库内密文；空忽略）", example = "13800138000")
					@RequestParam(value = "mobile", required = false) String mobile,
			@Parameter(description = "提现状态（trim 精确：apply 待处理 / reject 拒绝 / success 成功 / process 处理中 / failed 失败；空忽略）",
					example = "apply")
					@RequestParam(value = "status", required = false) String status) {
		int page = parseCashWithdrawalListPage(pageParam);
		int pageSize = parseCashWithdrawalListPageSize(pageSizeParam);

		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLongCompany(cid);
		String operatorType = stringVal(ud.get("operator_type"));

		int distributorId = 0;
		if (Objects.equals(operatorType, "distributor")) {
			distributorId = parseIntLoose(request.getParameter("distributor_id"), 0);
		}

		Map<String, Object> data =
				communityChiefCashWithdrawalQueryService.buildListResponse(
						companyId, operatorType, distributorId, mobile, status, page, pageSize, request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "处理团长佣金提现申请",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失经 unauthorized=true"
							+ " 包装为 401001；company_id 非数字 NFE → HTTP 500）。"
							+ " 路径 cash_withdrawal_id trim 解析 Long（非数字报「处理的佣金提现申请不存在」200+422）；"
							+ "query process_type **必填**（缺失/空白/非 argee/reject 报「参数错误」200+422；"
							+ "**通过拼写为 argee（源码字面，非 agree）**）；remarks 仅 reject 时 trim 落库。"
							+ " 仅 status=apply 可处理（查无报「处理的佣金提现申请不存在」、其他状态报"
							+ "「当前佣金提现正在处理或已完成」，均 200+422）。"
							+ " argee：置 process → pay_type=wechat 走商户付款端口（rel_scene=community_chief_cash_withdrawal，"
							+ "金额分、openid、spbill_create_ip=X-Forwarded-For 首段或 127.0.0.1；**当前实现为 stub**："
							+ "wxpay 配置缺失报「不支持支付服务，请联系商家」200+422 且**状态停留 process**；"
							+ "否则返回 FAIL → 回滚 apply 并报「请检查微信支付相关配置是否完成」）；"
							+ "bankcard/其他 pay_type 直接置 success（线下打款）。"
							+ "渠道 SUCCESS → success（写库异常报「付款成功，服务器异常，请通过异常处理重试」）；PROCESS → 保持 process。"
							+ " reject：置 reject + remarks（异常报「系统错误，请稍后再试」）。"
							+ " 成功 data={status:true}。",
			operationId = "community.chief.cash_withdrawal.process")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（参数错误 / 处理的佣金提现申请不存在 /"
								+ " 当前佣金提现正在处理或已完成 / 不支持支付服务，请联系商家 /"
								+ " 请检查微信支付相关配置是否完成 / 付款成功，服务器异常，请通过异常处理重试 / 系统错误，请稍后再试）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityCashWithdrawalProcessSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "处理成功（reject 或 bankcard 直接成功）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-state",
											summary = "非待处理状态（HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"当前佣金提现正在处理或已完成\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-wxpay",
											summary = "wechat 打款 stub FAIL（已回滚 apply）",
											value =
													"{\"data\":{\"message\":\"请检查微信支付相关配置是否完成\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "process_type 缺失/非法",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value =
														"{\"code\":403,\"msg\":\"您没有操作权限【community.chief.cash_withdrawal.process】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JWT company_id 非数字（Long.parseLong NFE）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.chief.cash_withdrawal.process")
	@PostMapping(value = "/cash_withdrawal/{cash_withdrawal_id}", name = "处理团长佣金提现申请")
	public ResponseEntity<ApiResult<Map<String, Object>>> processCashWithdrawal(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "提现申请 id（trim 解析 Long；非数字报「处理的佣金提现申请不存在」HTTP 200+422）",
					required = true, example = "1")
					@PathVariable("cash_withdrawal_id") String cashWithdrawalId,
			@Parameter(description = "处理类型（必填；argee 通过（源码拼写）/ reject 拒绝；缺失/空白/其他值报「参数错误」HTTP 200+422）",
					required = true, example = "reject")
					@RequestParam(value = "process_type", required = false) String processType,
			@Parameter(description = "备注（仅 reject 时 trim 后落库；argee 忽略）", example = "账号信息有误")
					@RequestParam(value = "remarks", required = false) String remarks) {
		final long id;
		try {
			id = Long.parseLong(cashWithdrawalId.trim());
		} catch (Exception e) {
			throw new ResourceException("处理的佣金提现申请不存在");
		}

		if (processType == null || !StringUtils.hasText(processType.trim())) {
			throw new BadRequestException("参数错误");
		}
		String normalizedProcessType = processType.trim();

		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLongCompany(cid);

		String clientIp = clientIpForWithdrawal(request);
		boolean ok = communityChiefCashWithdrawalProcessService.process(
				companyId, id, normalizedProcessType, remarks, clientIp);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", ok)));
	}

	@Operation(
			summary = "获取佣金提现支付信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失经 unauthorized=true"
							+ " 包装为 401001；company_id 非数字 NFE → HTTP 500）。"
							+ " 路径 cash_withdrawal_id：trim 后非空即可（**不校验整数**，空/空白报「参数错误」HTTP 200+422），"
							+ "作为 rel_scene_id 字符串匹配 merchant_payment_trade"
							+ "（company_id + rel_scene_name=community_chief_cash_withdrawal）。"
							+ " data={list:[行 32 键],total_count}：create_time 倒序，**固定取第 1 页 100 条**"
							+ "（无分页入参；total_count 为全量计数）；查无返回 {list:[],total_count:0}。"
							+ "只读无副作用（跨 bundle 端口 MerchantPaymentTradeQueryPort → orders 实现）。",
			operationId = "community.chief.cash_withdrawal.payinfo")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={list,total_count}（行 32 键见"
								+ " CommunityCashWithdrawalPayinfoRow）；参数错误也走 HTTP 200：data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityCashWithdrawalPayinfoSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 条付款成功交易（行 32 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"merchant_trade_id\":\"mt1\",\"company_id\":1,"
															+ "\"rel_scene_id\":\"1\","
															+ "\"rel_scene_name\":\"community_chief_cash_withdrawal\","
															+ "\"mch_appid\":null,\"mchid\":null,\"payment_action\":null,"
															+ "\"check_name\":null,\"mobile\":null,\"re_user_name\":\"张三\","
															+ "\"user_id\":5,\"open_id\":\"oX1234567890\",\"amount\":100,"
															+ "\"payment_desc\":\"佣金提现\",\"spbill_create_ip\":\"127.0.0.1\","
															+ "\"status\":\"SUCCESS\",\"payment_no\":null,\"payment_time\":null,"
															+ "\"error_code\":null,\"error_desc\":null,"
															+ "\"create_time\":1700000000,\"update_time\":1700000000,"
															+ "\"cur_pay_fee\":\"100\",\"cur_fee_symbol\":\"￥\","
															+ "\"cur_fee_rate\":1.0,\"cur_fee_type\":\"CNY\",\"fee_type\":\"CNY\","
															+ "\"hf_order_id\":null,\"hf_order_date\":null,\"hf_cash_type\":null,"
															+ "\"user_cust_id\":null,\"bind_card_id\":null}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无支付交易（如 bankcard 线下打款）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "路径 id 空白（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value =
														"{\"code\":403,\"msg\":\"您没有操作权限【community.chief.cash_withdrawal.payinfo】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JWT company_id 非数字（Long.parseLong NFE）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.chief.cash_withdrawal.payinfo")
	@GetMapping(value = "/cash_withdrawal/payinfo/{cash_withdrawal_id}", name = "获取佣金提现支付信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> getMerchantTradeList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "提现申请 id（trim 后非空即可，不校验整数；空/空白报「参数错误」HTTP 200+422；作 rel_scene_id 匹配）",
					required = true, example = "1")
					@PathVariable("cash_withdrawal_id") String cashWithdrawalId) {
		if (cashWithdrawalId == null || !StringUtils.hasText(cashWithdrawalId.trim())) {
			throw new BadRequestException("参数错误");
		}
		String relSceneId = cashWithdrawalId.trim();

		Object rawUd = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(rawUd instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLongCompany(cid);

		int totalCount = merchantPaymentTradeQueryService.countByCommunityChiefCashWithdrawal(companyId, relSceneId);
		List<Map<String, Object>> list =
				merchantPaymentTradeQueryService.listByCommunityChiefCashWithdrawal(companyId, relSceneId, 1, 100);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("list", list);
		data.put("total_count", totalCount);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long toLongCompany(Object o) {
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}

	private static String clientIpForWithdrawal(HttpServletRequest request) {
		String ip = clientIp(request);
		return StringUtils.hasText(ip) ? ip : null;
	}

	private static int parseIntLoose(String v, int defaultVal) {
		if (v == null || !StringUtils.hasText(v.trim())) {
			return defaultVal;
		}
		try {
			return Integer.parseInt(v.trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	private static int parseCashWithdrawalListPage(String raw) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			throw new BadRequestException("分页参数错误");
		}
		int v;
		try {
			v = Integer.parseInt(raw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("分页参数错误");
		}
		if (v < 1) {
			throw new BadRequestException("分页参数错误");
		}
		return v;
	}

	private static int parseCashWithdrawalListPageSize(String raw) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			throw new BadRequestException("每页最多查询100条数据");
		}
		int v;
		try {
			v = Integer.parseInt(raw.trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("每页最多查询100条数据");
		}
		if (v < 1 || v > 100) {
			throw new BadRequestException("每页最多查询100条数据");
		}
		return v;
	}

	private static String stringVal(Object v) {
		return v == null ? "" : String.valueOf(v);
	}

	private static Integer parseIntFromStringLooseOrNull(String s) {
		if (s == null || !StringUtils.hasText(s.trim())) {
			return null;
		}
		try {
			return Integer.parseInt(s.trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static long longOrZero(Map<String, Object> aggRow, String key) {
		if (aggRow == null) {
			return 0L;
		}
		Object o = aggRow.get(key);
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return 0L;
	}
}
