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

package cn.shopex.ecshopx.hfpay.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawBizFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawBodyDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawExportBizFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawExportSuccessDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawGetListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawGetListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawGetListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.service.cashrecord.HfpayCashRecordWithdrawService;
import cn.shopex.ecshopx.hfpay.service.cashrecord.HfpayWithdrawRecordListService;
import cn.shopex.ecshopx.hfpay.service.enterapply.HfpayHfFileRequestMergeService;
import cn.shopex.ecshopx.common.dispatch.HfpayWithdrawRecordExportFileJobDispatchPublisher;
import cn.shopex.ecshopx.hfpay.service.export.HfpayWithdrawRecordExportContext;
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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-汇付提现记录", description = "汇付天下提现与提现记录查询/导出（hfpay cash record）")
@RestController("hfpayCashRecordAdminV1")
@RequestMapping("/api/v1")
public class HfpayCashRecordController {

	private final HfpayHfFileRequestMergeService hfpayHfFileRequestMergeService;
	private final HfpayCashRecordWithdrawService hfpayCashRecordWithdrawService;
	private final HfpayWithdrawRecordExportFileJobDispatchPublisher hfpayWithdrawRecordExportFileJobDispatchPublisher;
	private final HfpayWithdrawRecordListService hfpayWithdrawRecordListService;

	public HfpayCashRecordController(
			HfpayHfFileRequestMergeService hfpayHfFileRequestMergeService,
			HfpayCashRecordWithdrawService hfpayCashRecordWithdrawService,
			HfpayWithdrawRecordExportFileJobDispatchPublisher hfpayWithdrawRecordExportFileJobDispatchPublisher,
			HfpayWithdrawRecordListService hfpayWithdrawRecordListService) {
		this.hfpayHfFileRequestMergeService = hfpayHfFileRequestMergeService;
		this.hfpayCashRecordWithdrawService = hfpayCashRecordWithdrawService;
		this.hfpayWithdrawRecordExportFileJobDispatchPublisher = hfpayWithdrawRecordExportFileJobDispatchPublisher;
		this.hfpayWithdrawRecordListService = hfpayWithdrawRecordListService;
	}

	@Operation(
			summary = "汇付提现记录",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "仅 query 入参（GET，无 body）；**全部参数 String 绑定，无类型不匹配 400**。"
							+ "start_date/end_date 必填（trim，ISO yyyy-MM-dd；缺失/空白 → 包装 422「请选择对应的日期范围」；格式非法 → 包装 422「日期格式有误」）；"
							+ "窗口按 created_at 过滤（start 00:00:00 / end 23:59:59）。"
							+ "distributor_id 缺省 \"0\"（parseLong >0 → eq 过滤；非法/≤0 忽略）；order_id 缺省 \"0\"（parseLong >0 → 原串 eq 过滤；非法/≤0 忽略）；"
							+ "cash_status 缺省 \"\"（整数 1 → IN(0,1) 处理中；其他整数 → eq；非数字忽略）；"
							+ "page 缺省 1、page_size 缺省 20（非法回落缺省值，下限 1）。"
							+ "**data 恒 2 键 total/list**：total={count（含状态过滤计数）,total_amt/finish_total_amt/total_amting/fail_total_amt（分求和，"
							+ "**不带 cash_status 过滤**；finish=状态 2、amting=IN(0,1)、fail=状态 3；COALESCE 0）}；"
							+ "list={total_count（同 count）,data:行数组（21 键：hfpay_cash_record 19 列 + distributor_name LEFT JOIN + login_name 富化"
							+ "（operator_id null/0 → \"系统操作\"，否则登录名/未命中 \"\"）；created_at 原位格式化字符串、updated_at 不格式化；created_at DESC）}。"
							+ "**业务失败统一经 GlobalExceptionHandler 类级 Dingo（resource=DINGO）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 422**（hfpay 无包级 Advice）；"
							+ "@Activated(hfpay.withdraw.getList) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{total,list}}**。只读，无写库（GET 不触发 @ShopLog 写入）。",
			operationId = "hfpay.withdraw.getList",
			parameters = {
				@Parameter(name = "start_date", in = ParameterIn.QUERY, description = "起始日期（必填；ISO yyyy-MM-dd；缺失/空白 → 包装 422「请选择对应的日期范围」；格式非法 → 包装 422「日期格式有误」）", required = true, example = "2026-01-01"),
				@Parameter(name = "end_date", in = ParameterIn.QUERY, description = "结束日期（必填；ISO yyyy-MM-dd；校验同 start_date；按 created_at 窗口含当日 23:59:59）", required = true, example = "2026-01-31"),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, description = "店铺 ID（可选，缺省 0；字符串宽松解析，>0 → eq 过滤；非法/≤0 忽略不报错）", example = "0"),
				@Parameter(name = "order_id", in = ParameterIn.QUERY, description = "订单号（可选，缺省 0；字符串宽松解析，>0 → 原串 eq 过滤；非法/≤0 忽略不报错）", example = "0"),
				@Parameter(name = "cash_status", in = ParameterIn.QUERY, description = "提现状态（可选，缺省空；整数 1 → 处理中 IN(0,1)；其他整数 → eq（0 未提交/2 成功/3 失败）；非数字忽略）", example = "2"),
				@Parameter(name = "page", in = ParameterIn.QUERY, description = "页码（可选，缺省 1；非法回落 1；下限 1）", example = "1"),
				@Parameter(name = "page_size", in = ParameterIn.QUERY, description = "每页条数（可选，缺省 20；非法回落 20；下限 1）", example = "20")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={total,list}（见 HfpayWithdrawGetListSuccessEnvelope）；"
								+ "业务/参数失败（类级 Dingo 包装）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayWithdrawGetListSuccessEnvelopeDoc.class,
													HfpayWithdrawGetListBizFailEnvelopeDoc.class,
													HfpayWithdrawGetListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有命中（行仅示意部分键，全量 21 键见 HfpayWithdrawGetListRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total\":{\"count\":1,\"total_amt\":10000,"
															+ "\"finish_total_amt\":10000,\"total_amting\":0,\"fail_total_amt\":0},"
															+ "\"list\":{\"total_count\":1,\"data\":[{\"hfpay_cash_record_id\":1,\"company_id\":1,"
															+ "\"distributor_id\":1,\"order_id\":\"2026010112000012345\",\"operator_id\":0,"
															+ "\"trans_amt\":10000,\"cash_type\":\"T1\",\"cash_status\":2,"
															+ "\"created_at\":\"2026-01-01 12:00:00\",\"distributor_name\":\"示例店铺\","
															+ "\"login_name\":\"系统操作\"}]}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total\":{\"count\":0,\"total_amt\":0,"
															+ "\"finish_total_amt\":0,\"total_amting\":0,\"fail_total_amt\":0},"
															+ "\"list\":{\"total_count\":0,\"data\":[]}}}"),
									@ExampleObject(
											name = "biz-date-missing",
											summary = "日期范围缺失（包装 422）",
											value = "{\"data\":{\"message\":\"请选择对应的日期范围\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-date-format",
											summary = "日期格式非法（包装 422）",
											value = "{\"data\":{\"message\":\"日期格式有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.withdraw.getList】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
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
	@Activated(routeAlias = "hfpay.withdraw.getList")
	@GetMapping(value = "/hfpay/withdraw/getList", name = "汇付提现记录")
	public ResponseEntity<ApiResult<Map<String, Object>>> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "start_date", required = false) String startDate,
			@RequestParam(value = "end_date", required = false) String endDate,
			@RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw,
			@RequestParam(value = "order_id", required = false, defaultValue = "0") String orderIdRaw,
			@RequestParam(value = "cash_status", required = false, defaultValue = "") String cashStatusRaw,
			@RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@RequestParam(value = "page_size", required = false, defaultValue = "20") String pageSizeRaw) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		String startTrim = startDate == null ? "" : startDate.trim();
		String endTrim = endDate == null ? "" : endDate.trim();
		if (!StringUtils.hasText(startTrim) || !StringUtils.hasText(endTrim)) {
			throw new ResourceException("请选择对应的日期范围");
		}
		try {
			LocalDate.parse(startTrim);
			LocalDate.parse(endTrim);
		} catch (DateTimeParseException e) {
			throw new ResourceException("日期格式有误");
		}
		String startDateTime = startTrim + " 00:00:00";
		String endDateTime = endTrim + " 23:59:59";

		Long distributorId = null;
		String distS = distributorIdRaw == null ? "0" : distributorIdRaw.trim();
		try {
			long d = Long.parseLong(distS);
			if (d > 0L) {
				distributorId = d;
			}
		} catch (NumberFormatException ignored) {
			// omit filter
		}

		String orderId = null;
		String orderS = orderIdRaw == null ? "0" : orderIdRaw.trim();
		try {
			long oid = Long.parseLong(orderS);
			if (oid > 0L) {
				orderId = orderS;
			}
		} catch (NumberFormatException ignored) {
			// omit filter
		}

		boolean cashStatusInProgress = false;
		Integer cashStatusExact = null;
		String cs = cashStatusRaw == null ? "" : cashStatusRaw.trim();
		if (StringUtils.hasText(cs)) {
			try {
				int parsed = Integer.parseInt(cs);
				if (parsed == 1) {
					cashStatusInProgress = true;
				} else {
					cashStatusExact = parsed;
				}
			} catch (NumberFormatException ignored) {
				// omit cash_status filter
			}
		}

		int page = parseLowerBoundedInt(pageRaw, 1, 1);
		int pageSize = parseLowerBoundedInt(pageSizeRaw, 20, 1);

		HfpayWithdrawRecordExportContext ctx =
				new HfpayWithdrawRecordExportContext(
						companyId,
						0L,
						startDateTime,
						endDateTime,
						distributorId,
						orderId,
						cashStatusInProgress,
						cashStatusExact);
		Map<String, Object> payload = hfpayWithdrawRecordListService.getWithdrawList(companyId, ctx, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	private static int parseLowerBoundedInt(String raw, int defaultWhenInvalid, int floor) {
		String s = raw == null ? "" : raw.trim();
		if (!StringUtils.hasText(s)) {
			return Math.max(floor, defaultWhenInvalid);
		}
		try {
			return Math.max(floor, Integer.parseInt(s));
		} catch (NumberFormatException e) {
			return Math.max(floor, defaultWhenInvalid);
		}
	}

	@Operation(
			summary = "汇付提现",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 每键首值 + JSON body 非 null 键覆盖；operator_id 取 JWT（宽松回落 0）。"
							+ "distributor_id 必填正整数（null/空白/非数字/≤0 → 包装 422「请选择店铺」）；"
							+ "withdrawal_amount 必填（元，≥0.01 且最多两位小数；空白 → 包装 422「请输入提现金额」；非法 → 包装 422「提现金额不低于0.01元的数字」）。其余键不读取。"
							+ "前置链（均包装 422）：业务时区 10:00 前 →「提现操作请在10:00:00-23:59:59进行」；无 status=3 且 apply_type 1/2 入驻行或账户双号空白 →「未查询到汇付账户」；"
							+ "提现配置 withdraw_method≠2 →「未开启手动提现」；无 is_cash=1 银行卡或 bind_card_id 空白 →「未绑定银行卡」；汇付配置缺失 →「汇付天下参数未配置」；"
							+ "qry001 resp_code≠C00000 → resp_desc 透传（null → 空串）；余额 ≤0 或金额超余额 →「可提现余额不足」；余额 − 留存金额 <0 →「可提现余额未满足提现限额」。"
							+ "**业务失败统一经 GlobalExceptionHandler 类级 Dingo（resource=DINGO）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 422**"
							+ "（hfpay 无包级 Advice；本端点全部失败为 ResourceException，类级 badRequest=DINGO_400 无可达路径）；"
							+ "@Activated(hfpay.withdraw) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:新建提现记录行}**（19 键；cash_type=T1、cash_status=0、trans_amt 分；"
							+ "real_trans_amt/fee_amt/resp_*/hf_* 初始 null 由异步事件回填；created_at/updated_at 格式化字符串；重查 null → 包装 422「提现记录创建失败」）。"
							+ "副作用：hfpay_cash_record insert；同步汇付 qry001 余额查询；持久化后派发 EVENT_HFPAY_DISTRIBUTOR_WITHDRAW 异步事件"
							+ "（entities={hfpay_cash_record_id,company_id,distributor_id,trans_amt}，eventDefaults）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "hfpay.withdraw",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "汇付提现入参（@FlexibleBody；distributor_id/withdrawal_amount 必填；query/form 与 JSON body 合并，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = HfpayWithdrawBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "withdraw",
														summary = "店铺提现 100 元",
														value = "{\"distributor_id\":1,\"withdrawal_amount\":\"100.00\"}"),
												@ExampleObject(
														name = "withdraw-number",
														summary = "金额数字形态",
														value = "{\"distributor_id\":1,\"withdrawal_amount\":100}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data=新建提现记录行（19 键，见 HfpayWithdrawRow）；"
								+ "业务/参数失败（类级 Dingo 包装）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayWithdrawSuccessEnvelopeDoc.class,
													HfpayWithdrawBizFailEnvelopeDoc.class,
													HfpayWithdrawActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "提现受理（cash_status=0，异步处理）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"hfpay_cash_record_id\":1,\"company_id\":1,"
															+ "\"distributor_id\":1,\"order_id\":\"2026010112000012345\",\"user_id\":0,"
															+ "\"operator_id\":1,\"user_cust_id\":\"MC001\",\"trans_amt\":10000,\"cash_type\":\"T1\","
															+ "\"bind_card_id\":\"BC001\",\"real_trans_amt\":null,\"fee_amt\":null,\"cash_status\":0,"
															+ "\"resp_code\":null,\"resp_desc\":null,\"hf_order_id\":null,\"hf_order_date\":null,"
															+ "\"created_at\":\"2026-01-01 12:00:00\",\"updated_at\":\"2026-01-01 12:00:00\"}}"),
									@ExampleObject(
											name = "biz-shop",
											summary = "distributor_id 缺失/非法（包装 422）",
											value = "{\"data\":{\"message\":\"请选择店铺\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-amount",
											summary = "金额非法（包装 422）",
											value = "{\"data\":{\"message\":\"提现金额不低于0.01元的数字\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-balance",
											summary = "余额不足（包装 422）",
											value = "{\"data\":{\"message\":\"可提现余额不足\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-time-window",
											summary = "10:00 前操作（包装 422）",
											value = "{\"data\":{\"message\":\"提现操作请在10:00:00-23:59:59进行\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.withdraw】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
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
	@Activated(routeAlias = "hfpay.withdraw")
	@PostMapping(value = "/hfpay/withdraw", name = "汇付提现")
	public ResponseEntity<ApiResult<Map<String, Object>>> withdraw(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		long operatorId = parseOperatorId(operatorJwt.get("operator_id"));

		Map<String, Object> merged = hfpayHfFileRequestMergeService.merge(request, body);
		Map<String, Object> data = hfpayCashRecordWithdrawService.withdraw(companyId, operatorId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseOperatorId(Object raw) {
		if (raw == null) {
			return 0L;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		String s = String.valueOf(raw).trim();
		if (!StringUtils.hasText(s)) {
			return 0L;
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	@Operation(
			summary = "汇付提现记录导出",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "仅 query 入参（GET，无 body）；**全部参数 String 绑定，无类型不匹配 400**。"
							+ "start_date/end_date 必填（trim，ISO yyyy-MM-dd；缺失/空白 → 包装 422「请选择对应的日期范围」；格式非法 → 包装 422「日期格式有误」，均 ResourceException）；"
							+ "窗口拼接 start 00:00:00 / end 23:59:59。"
							+ "distributor_id 缺省 \"0\"（parseLong >0 → 加入过滤；非法/≤0 宽松忽略）；order_id 缺省 \"0\"（parseLong >0 → 原串加入过滤；非法/≤0 忽略）；"
							+ "cash_status 缺省 \"\"（trim 非空 → 原串加入过滤，无数值校验）。operator_id 取 JWT（宽松回落 0）。"
							+ "**业务失败统一经 GlobalExceptionHandler 类级 Dingo（resource=DINGO）包装为 HTTP 200 {data:{message,status_code:422}}，无真实 422**（hfpay 无包级 Advice）；"
							+ "@Activated(hfpay.withdraw.exportData) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功响应恒 {\"data\":{\"status\":true}}（非标准 ApiResult，无 code/msg）**，表示导出任务已派发，文件异步生成。"
							+ "副作用（异步）：EXPORT_FILE_JOB 任务 {type=TYPE_HFPAY_WITHDRAW_RECORD,company_id,operator_id,"
							+ "filter={company_id,start_date,end_date[,distributor_id][,order_id][,cash_status]}} → local profile SYNC，否则 Redis slow 队列（ASYNC、平台默认重试）；"
							+ "无同步写库；GET 不触发 @ShopLog 写入。",
			operationId = "hfpay.withdraw.exportData",
			parameters = {
				@Parameter(name = "start_date", in = ParameterIn.QUERY, description = "起始日期（必填；ISO yyyy-MM-dd；缺失/空白 → 包装 422「请选择对应的日期范围」；格式非法 → 包装 422「日期格式有误」）", required = true, example = "2026-01-01"),
				@Parameter(name = "end_date", in = ParameterIn.QUERY, description = "结束日期（必填；ISO yyyy-MM-dd；校验同 start_date；窗口含当日 23:59:59）", required = true, example = "2026-01-31"),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY, description = "店铺 ID（可选，缺省 0；字符串宽松解析，>0 → 加入过滤；非法/≤0 忽略不报错）", example = "0"),
				@Parameter(name = "order_id", in = ParameterIn.QUERY, description = "订单号（可选，缺省 0；字符串宽松解析，>0 → 原串加入过滤；非法/≤0 忽略不报错）", example = "0"),
				@Parameter(name = "cash_status", in = ParameterIn.QUERY, description = "提现状态（可选，缺省空；trim 非空 → 原串加入过滤，无数值校验）")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → {data:{status:true}}（无 code/msg；任务已派发）；"
								+ "业务/参数失败（类级 Dingo 包装）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayWithdrawExportSuccessDoc.class,
													HfpayWithdrawExportBizFailEnvelopeDoc.class,
													HfpayWithdrawExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务已派发",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-date-missing",
											summary = "日期范围缺失（包装 422）",
											value = "{\"data\":{\"message\":\"请选择对应的日期范围\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-date-format",
											summary = "日期格式非法（包装 422）",
											value = "{\"data\":{\"message\":\"日期格式有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.withdraw.exportData】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；任务派发失败（Redis 不可用等）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "hfpay.withdraw.exportData")
	@GetMapping(value = "/hfpay/withdraw/exportData", name = "汇付提现记录导出")
	public ResponseEntity<Map<String, Object>> exportData(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "start_date", required = false) String startDate,
			@RequestParam(value = "end_date", required = false) String endDate,
			@RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw,
			@RequestParam(value = "order_id", required = false, defaultValue = "0") String orderIdRaw,
			@RequestParam(value = "cash_status", required = false, defaultValue = "") String cashStatusRaw) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		long operatorId = parseOperatorId(operatorJwt.get("operator_id"));

		String startTrim = startDate == null ? "" : startDate.trim();
		String endTrim = endDate == null ? "" : endDate.trim();
		if (!StringUtils.hasText(startTrim) || !StringUtils.hasText(endTrim)) {
			throw new ResourceException("请选择对应的日期范围");
		}
		try {
			LocalDate.parse(startTrim);
			LocalDate.parse(endTrim);
		} catch (DateTimeParseException e) {
			throw new ResourceException("日期格式有误");
		}
		String startDateTime = startTrim + " 00:00:00";
		String endDateTime = endTrim + " 23:59:59";

		Long distributorId = null;
		String distS = distributorIdRaw == null ? "0" : distributorIdRaw.trim();
		try {
			long d = Long.parseLong(distS);
			if (d > 0L) {
				distributorId = d;
			}
		} catch (NumberFormatException ignored) {
			// omit filter
		}

		String orderId = null;
		String orderS = orderIdRaw == null ? "0" : orderIdRaw.trim();
		try {
			long oid = Long.parseLong(orderS);
			if (oid > 0L) {
				orderId = orderS;
			}
		} catch (NumberFormatException ignored) {
			// omit filter
		}

		String cs = cashStatusRaw == null ? "" : cashStatusRaw.trim();

		LinkedHashMap<String, Object> jobFilter = new LinkedHashMap<>();
		jobFilter.put("company_id", companyId);
		jobFilter.put("start_date", startDateTime);
		jobFilter.put("end_date", endDateTime);
		if (distributorId != null) {
			jobFilter.put("distributor_id", distributorId);
		}
		if (orderId != null) {
			jobFilter.put("order_id", orderId);
		}
		if (StringUtils.hasText(cs)) {
			jobFilter.put("cash_status", cs);
		}
		hfpayWithdrawRecordExportFileJobDispatchPublisher.publish(companyId, operatorId, jobFilter);

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("status", Boolean.TRUE);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("data", payload);
		return ResponseEntity.ok(body);
	}
}
