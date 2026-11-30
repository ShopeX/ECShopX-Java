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
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayTradeExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.service.AdapayTradeExportDataService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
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

@Tag(name = "Adapay 交易导出", description = "汇付 Adapay 交易单列表异步导出")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RestController("exportDataAdminV1")
@RequestMapping("/api/v1/adapay")
public class ExportDataController {

	private final AdapayTradeExportDataService adapayTradeExportDataService;

	public ExportDataController(AdapayTradeExportDataService adapayTradeExportDataService) {
		this.adapayTradeExportDataService = adapayTradeExportDataService;
	}

	@Operation(
			summary = "导出交易单列表",
			description =
					"按 JWT 租户与身份受理交易单异步导出任务（GET，过滤参数从 query 读取，无 body）："
							+ " 过滤——status/adapay_fee_mode/adapay_div_status（trim+大写）、can_div（\"true\" 忽略"
							+ "大小写为 true，其余 false）、pay_channel/trade_id（trim 精确）、"
							+ "time_start_begin+time_start_end（创建时间区间）、distributor_name（模糊查店铺 id 集，"
							+ "查无报「导出有误,暂无数据导出」；**distributor JWT 禁用**，报 403「无权筛选其他店铺」"
							+ "Dingo 信封）。身份范围：distributor 强制本店（JWT distributor_id≤0 报错）；"
							+ "dealer 强制主账号 dealer_id。"
							+ " 数量校验：0 条报「导出有误,暂无数据导出」；>15000 报「导出有误，当前导出数据为 {n} 条，"
							+ "最高导出 15000 条数据」。"
							+ " 副作用：记导出操作日志；投递异步导出文件任务（文件不在本响应返回）。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422（越权筛选 403）。成功 data 固定 {status:true}。",
			operationId = "adapay.trades.list.export")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}（任务受理）；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（导出有误,暂无数据导出 / 导出有误，当前导出数据为 {n} 条，最高导出 15000 条数据）；"
								+ "distributor 传 distributor_name 时 data.message=无权筛选其他店铺、"
								+ "data.status_code=403。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayTradeExportSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务受理成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "无数据可导（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-too-many",
											summary = "超过 15000 条上限",
											value =
													"{\"data\":{\"message\":\"导出有误，当前导出数据为 20000 条，最高导出 15000 条数据\","
															+ "\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "店铺端越权筛选（Dingo 403 信封）",
											value = "{\"data\":{\"message\":\"无权筛选其他店铺\",\"status_code\":403}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时抛「未登录」，经 unauthorized=true 包装。",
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
	@Activated(routeAlias = "adapay.trades.list.export")
	@GetMapping(value = "/trade/exportdata", name = "导出交易单列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> exportTradeData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "交易状态过滤（trim+大写，如 SUCCESS/PAYERROR/NOTPAY）；可选", example = "SUCCESS")
					@org.springframework.web.bind.annotation.RequestParam(name = "status", required = false)
					String statusFilter,
			@Parameter(description = "是否可分账过滤：\"true\"（忽略大小写）为 true，其余非空值为 false；可选", example = "true")
					@org.springframework.web.bind.annotation.RequestParam(name = "can_div", required = false)
					String canDivFilter,
			@Parameter(description = "手续费模式过滤（trim+大写：I 内扣 / O 外扣）；可选", example = "I")
					@org.springframework.web.bind.annotation.RequestParam(name = "adapay_fee_mode", required = false)
					String feeModeFilter,
			@Parameter(description = "分账状态过滤（trim+大写，如 DIVED）；可选", example = "DIVED")
					@org.springframework.web.bind.annotation.RequestParam(name = "adapay_div_status", required = false)
					String divStatusFilter,
			@Parameter(description = "支付渠道过滤（trim 精确：wx_lite/wx_pub/alipay/alipay_wap/alipay_qr）；可选", example = "wx_lite")
					@org.springframework.web.bind.annotation.RequestParam(name = "pay_channel", required = false)
					String payChannelFilter,
			@Parameter(description = "交易单号过滤（trim 精确）；可选", example = "3651023000015")
					@org.springframework.web.bind.annotation.RequestParam(name = "trade_id", required = false)
					String tradeIdFilter,
			@Parameter(description = "创建时间起（与 time_start_end 组成区间）；可选", example = "1700000000")
					@org.springframework.web.bind.annotation.RequestParam(name = "time_start_begin", required = false)
					String timeStartBeginFilter,
			@Parameter(description = "创建时间止；仅随 time_start_begin 生效；可选", example = "1800000000")
					@org.springframework.web.bind.annotation.RequestParam(name = "time_start_end", required = false)
					String timeStartEndFilter,
			@Parameter(
							description =
									"店铺名称模糊过滤（查 id 集；查无报错）；可选；distributor JWT 禁用（403 无权筛选其他店铺）",
							example = "示例店铺")
					@org.springframework.web.bind.annotation.RequestParam(name = "distributor_name", required = false)
					String distributorNameFilter) {
		// 文档参数仅声明契约；实际过滤仍由服务从 request 读取（签名新增参数不影响既有绑定）。
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		adapayTradeExportDataService.exportTradeData(jwtMap, request);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}
}
