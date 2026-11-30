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

package cn.shopex.ecshopx.bspay.api.admin.v1;

import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayBadRequestPlainEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayBizFailEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.bspay.service.BspayTradeExportDataService;
import cn.shopex.ecshopx.bspay.service.BspayWithdrawExportDataService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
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
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "BsPay 斗拱导出（管理端）", description = "交易单/提现记录异步导出")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.NONE,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("bspayExportDataAdminV1")
@RequestMapping("/api/v1/bspay")
public class ExportDataController {

	private final BspayTradeExportDataService bspayTradeExportDataService;
	private final BspayWithdrawExportDataService bspayWithdrawExportDataService;

	public ExportDataController(
			BspayTradeExportDataService bspayTradeExportDataService,
			BspayWithdrawExportDataService bspayWithdrawExportDataService) {
		this.bspayTradeExportDataService = bspayTradeExportDataService;
		this.bspayWithdrawExportDataService = bspayWithdrawExportDataService;
	}

	@Operation(
			summary = "导出交易单列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或 ≤0 均按「未登录」401 包装）。"
							+ "过滤参数从 request 读取（方法签名无 @RequestParam）：status/bspay_fee_mode/bspay_div_status"
							+ "（trim 转大写精确）、pay_channel/order_id/trade_id（trim 精确）、can_div（键出现即生效，"
							+ "仅 \"true\"（忽略大小写）为 true）、distributor_name（非空非\"0\"才生效——distributor JWT"
							+ "报「无权筛选其他店铺」HTTP 200+403；按名称查店铺 id 集合，查无报无数据）。"
							+ " 时间：time_start_begin 非空启用，取前 10 字符与 time_start_end 前 10 字符构成区间；"
							+ "纯数字（≤12 位）跨度超 90 天（7776000 秒）钳制下界；ISO 日期跨度超 90 天同样钳制。"
							+ " JWT 收束：distributor 须 JWT distributor_id>0（否则无数据）；merchant 解析主账号"
							+ "（查无「没有账号信息」/无 merchant_id 无数据）；staff 输出 operator_type 归一 admin。"
							+ " 匹配数（分组计数）0 报「导出有误,暂无数据导出」、超 15000 报「导出有误，当前导出数据为 {N} 条，"
							+ "最高导出 15000 条数据」。"
							+ " 副作用：异步 dispatch EXPORT_FILE_JOB_BSPAY_TRADE_DATA（Redis slow 队列）；文件不在本响应返回。"
							+ " 成功 data 固定 {status:true}。业务失败 HTTP 200 + data.status_code=422/403。",
			operationId = "bspay.trades.list.export",
			parameters = {
				@Parameter(name = "status", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "交易状态（trim 转大写精确匹配，如 SUCCESS/NOTPAY/PAYERROR）", example = "SUCCESS"),
				@Parameter(name = "bspay_fee_mode", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "手续费模式（trim 转大写精确匹配）", example = "OUT"),
				@Parameter(name = "bspay_div_status", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "分账状态（trim 转大写精确匹配）", example = "SUCCESS"),
				@Parameter(name = "pay_channel", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "支付渠道（trim 精确匹配，如 wx_lite/alipay_wap）", example = "wx_lite"),
				@Parameter(name = "order_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "订单 id（trim 精确匹配）", example = "1001"),
				@Parameter(name = "trade_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "交易单号（trim 精确匹配）", example = "tx1"),
				@Parameter(name = "can_div", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "是否可分账（键出现即生效；仅 \"true\"（忽略大小写）为 true，其余 false）", example = "true"),
				@Parameter(name = "distributor_name", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺名模糊收敛（非空非\"0\"才生效；distributor JWT 拒绝；查无报无数据）", example = "示例店铺"),
				@Parameter(name = "time_start_begin", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "创建时间下界（取前 10 字符：Unix 秒或 yyyy-MM-dd；跨度超 90 天钳制）", example = "1700000000"),
				@Parameter(name = "time_start_end", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "创建时间上界（取前 10 字符；仅 time_start_begin 非空时生效）", example = "1700086400")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败也走 HTTP 200：Dingo 信封 data.status_code=422（无数据/超限/账号）或 403（店铺筛选越权）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayExportSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务受理成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "无匹配数据（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "超过导出上限（含实际条数）",
											value =
													"{\"data\":{\"message\":\"导出有误，当前导出数据为 20000 条，最高导出 15000 条数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-account",
											summary = "merchant 主账号查无",
											value = "{\"data\":{\"message\":\"没有账号信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "distributor JWT 筛选店铺名（HTTP 仍 200，data.status_code=403）",
											value = "{\"data\":{\"message\":\"无权筛选其他店铺\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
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
								+ "（NON_NULL，data 省略）。业务越权不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.trades.list.export】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.trades.list.export")
	@GetMapping(value = "/trade/exportdata", name = "导出交易单列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> exportTradeData(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		bspayTradeExportDataService.exportTradeData(jwtMap, request);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "导出提现记录",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失或 ≤0 均按「未登录」401 包装；"
							+ "JWT operator_id 非数字字符串抛 NumberFormatException → HTTP 500）。"
							+ "过滤参数从 request 读取（方法签名无 @RequestParam）：status（整数精确，空/非数字报"
							+ "「状态必须为整数」**HTTP 400 plain**，本方法 badRequest=NONE）；type 缺省 list，"
							+ "仅 list/audit（其他值报「列表类型只能是list或audit」HTTP 200+422）；"
							+ "time_start/time_end（created 区间；**导出模式静默解析**：@秒/日期表达式/关键字"
							+ "（now/today/yesterday 等）/相对偏移（-7 days 等），纯数字（无 @）或非法一律按 0，不报错）。"
							+ " JWT 收束（operator_type 忽略大小写）：type=list 时 admin/staff→operator_id、"
							+ "distributor→distributor_id（≤0 报「分销商身份信息异常，请重新登录」422）、"
							+ "merchant→merchant_id（≤0 报「商户身份信息异常，请重新登录」422，**不解析主账号**，与交易导出不同）、"
							+ "其他类型报「无效的操作者类型」；type=audit 时仅 admin/staff（否则"
							+ "「只有超级管理员和员工可以审核提现申请」HTTP 200+403），公司维度不加 operator 过滤。"
							+ " 匹配数 0 报「导出有误,暂无数据导出」、超 15000 报「导出有误，当前导出数据为 {N} 条，"
							+ "最高导出 15000 条数据」（均 200+422）。"
							+ " 副作用：异步 dispatch EXPORT_FILE_JOB_BSPAY_WITHDRAW_DATA"
							+ "（job:95:EspierBundle\\Jobs\\ExportFileJob，ASYNC，Redis slow 队列，平台默认重试）；"
							+ "文件不在本响应返回。成功 data 固定 {status:true}。",
			operationId = "bspay.withdraw.export",
			parameters = {
				@Parameter(name = "status", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "提现状态（整数精确：0 审核中 1 审核通过 2 已拒绝 3 处理中 4 处理成功 5 处理失败；空/非数字 HTTP 400）",
						example = "0"),
				@Parameter(name = "type", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "列表类型（缺省 list：按 JWT 身份收束；audit：公司维度全量，仅 admin/staff）",
						example = "list"),
				@Parameter(name = "time_start", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "创建时间下界（@Unix秒 或日期表达式 yyyy-MM-dd[ HH:mm[:ss]]/yyyy/MM/dd、关键字 now/today/yesterday、相对偏移 -7 days；纯数字/非法静默按 0）",
						example = "@1700000000"),
				@Parameter(name = "time_end", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "创建时间上界（解析规则同 time_start；纯数字/非法静默按 0）",
						example = "2026-11-28")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败也走 HTTP 200：Dingo 信封 data.status_code=422（无数据/超限/type 非法/身份 id 异常/"
								+ "无效的操作者类型）或 403（audit 模式非 admin/staff）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayExportSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务受理成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "无匹配数据（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "超过导出上限（含实际条数）",
											value =
													"{\"data\":{\"message\":\"导出有误，当前导出数据为 20000 条，最高导出 15000 条数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-audit-scope",
											summary = "audit 模式非 admin/staff（HTTP 仍 200，data.status_code=403）",
											value =
													"{\"data\":{\"message\":\"只有超级管理员和员工可以审核提现申请\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"参数校验失败（本方法 badRequest=NONE）：status 空/非数字 → BadRequestException"
								+ " → HTTP 400 ApiResult.fail(400, \"状态必须为整数\")（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayBadRequestPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-status",
												summary = "status 非整数",
												value = "{\"code\":400,\"msg\":\"状态必须为整数\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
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
								+ "（NON_NULL，data 省略）。业务越权不走本形态（HTTP 200 + 403，见 200）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.withdraw.export】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JWT operator_id 非数字（NumberFormatException 无专用处理器）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.NONE,
			unauthorized = true,
			notFound = false)
	@DataPass
	@Activated(routeAlias = "bspay.withdraw.export")
	@GetMapping(value = "/withdraw/exportdata", name = "导出提现记录")
	public ResponseEntity<ApiResult<Map<String, Object>>> exportWithdrawData(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		bspayWithdrawExportDataService.exportWithdrawData(jwtMap, request);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}
}
