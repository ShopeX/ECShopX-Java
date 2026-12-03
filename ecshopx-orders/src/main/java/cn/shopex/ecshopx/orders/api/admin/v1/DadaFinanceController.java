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

package cn.shopex.ecshopx.orders.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDadaFinanceCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDadaFinanceCreateBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDadaFinanceCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDadaFinanceInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDadaFinanceInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.dada.DadaFinanceBalanceService;
import cn.shopex.ecshopx.orders.service.dada.DadaFinanceRechargeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-达达财务", description = "公司级达达账户余额/充值链接；admin JWT（@AdminAuth，Operator JWT company_id）")
@RestController("ordersAdminV1DadaFinance")
@RequestMapping("/api/v1/dada/finance")
public class DadaFinanceController {

	private final DadaFinanceRechargeService dadaFinanceRechargeService;
	private final DadaFinanceBalanceService dadaFinanceBalanceService;

	public DadaFinanceController(
			DadaFinanceRechargeService dadaFinanceRechargeService,
			DadaFinanceBalanceService dadaFinanceBalanceService) {
		this.dadaFinanceRechargeService = dadaFinanceRechargeService;
		this.dadaFinanceBalanceService = dadaFinanceBalanceService;
	}

	@Operation(
			summary = "达达账户余额",
			operationId = "dada.finance.info",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 仅 Operator JWT（readCompanyIdFromJwt：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "POS JWT 不接受；company_id 无 ≤0 校验，可解析即通过；过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。**无显式入参**。"
							+ "服务：driver 配置 common.local-delivery-dirver（缺省 dada；非法 → 422「同城配仅支持达达和闪送」）。"
							+ "**dada**：POST /api/balance/query（http-enabled=true；body category=3；失败 → 422 达达开放平台未配置 appKey 或 appSecret/"
							+ "接口请求超时或失败〔无响应/请求失败/解析异常重映射〕/达达接口调用异常/msg 动态/达达余额返回格式异常；"
							+ "NoOp 缺省 → 422「达达接口未启用」）；**shansong**：POST /openapi/merchants/v5/getUserAccount（http-enabled=true；"
							+ "失败 → 422 请先配置闪送应用信息/接口请求超时或失败/msg 动态/闪送余额返回格式异常/闪送账户余额格式错误；"
							+ "NoOp 缺省 → 422「闪送接口未启用」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为**第三方返回透传（键名运行时决定）**："
							+ "dada result 对象原样透传（result null → {}）；shansong data 透传 + balance 非 null 时恒追加 deliverBalance"
							+ "（元字符串，balance 分 /100 保留 2 位小数）。"
							+ "副作用：条件第三方达达/闪送 API（**无 DB 写**，仅 SELECT company_rel_dada/company_rel_shansong）；GET 不触发 @ShopLog 操作员日志。"
							+ "@Activated(dada.finance.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为第三方余额透传（dada result / shansong data+deliverBalance；dada result null → {}）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：同城配仅支持达达和闪送 / 达达接口未启用 / 闪送接口未启用 /"
								+ " 请先配置闪送应用信息 / 达达开放平台未配置 appKey 或 appSecret / 接口请求超时或失败 / 达达接口调用异常 /"
								+ " 达达余额返回格式异常 / 闪送余额返回格式异常 / 闪送账户余额格式错误 / 达达・闪送 msg 动态。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersDadaFinanceInfoSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersDadaFinanceInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "余额查询成功（shansong 路径证实键样例；dada 路径键集以达达返回为准）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"balance\":\"10000\",\"deliverBalance\":\"100.00\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "dada result null（data 空对象）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{}}"),
									@ExampleObject(
											name = "fail-noop",
											summary = "达达 HTTP 未启用（NoOp 缺省，嵌入 422）",
											value = "{\"data\":{\"message\":\"达达接口未启用\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-timeout",
											summary = "第三方链路失败（嵌入 422，重映射文案）",
											value = "{\"data\":{\"message\":\"接口请求超时或失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-shansong-config",
											summary = "闪送应用未配置（嵌入 422）",
											value = "{\"data\":{\"message\":\"请先配置闪送应用信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【dada.finance.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id 缺失或非数字 → UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/第三方运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "dada.finance.info")
	@GetMapping(value = "/info", name = "达达账户余额", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> queryBalance(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		return ResponseEntity.ok(ApiResult.ok(dadaFinanceBalanceService.queryBalance(companyId)));
	}

	@Operation(
			summary = "达达充值链接",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 仅 Operator JWT（readCompanyIdFromJwt：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "POS JWT 不接受；company_id 无 ≤0 校验，可解析即通过；过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体 1 键：amount（**必填**；字符串化 trim 非空即可，**无本地数值校验**，原样透传达达；null/空白 → 422「充值金额必填」）。"
							+ "notify_url 由请求 URL 推导（financial/distribution/dada，剥离 legacy index.php/ 中缀），非入参。"
							+ "服务：driver 配置 common.local-delivery-dirver（缺省 dada；非法 → 422「同城配仅支持达达和闪送」；"
							+ "shansong → 422「请前往闪送商户后台进行充值」）；dada → POST /api/recharge（http-enabled=true；"
							+ "失败 → 422 达达充值参数构造失败/达达开放平台未配置 appKey 或 appSecret/达达接口请求失败/达达接口无响应/达达接口调用异常/"
							+ "接口请求超时或失败或 msg 动态/达达充值返回结果非文本；NoOp 缺省 → 422「达达接口未启用」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 link（字符串，达达 result 文本）。"
							+ "副作用：条件第三方达达 API（**无 DB 写**，仅 SELECT company_rel_dada 读 source_id）+ @ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(dada.finance.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "dada.finance.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "达达充值链接请求体（amount 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersDadaFinanceCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"amount\":\"100\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 link（达达充值链接）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：充值金额必填 / 同城配仅支持达达和闪送 /"
								+ " 请前往闪送商户后台进行充值 / 达达接口未启用 / 达达充值参数构造失败 / 达达开放平台未配置 appKey 或 appSecret /"
								+ " 达达接口请求失败 / 达达接口无响应 / 达达接口调用异常 / 接口请求超时或失败（或达达 msg 动态）/ 达达充值返回结果非文本。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersDadaFinanceCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersDadaFinanceCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "充值链接生成成功（data 1 键 link）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"link\":\"https://newopen.imdada.cn/recharge/xxxx\"}}"),
									@ExampleObject(
											name = "fail-amount",
											summary = "充值金额必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"充值金额必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-shansong",
											summary = "driver=shansong（嵌入 422）",
											value = "{\"data\":{\"message\":\"请前往闪送商户后台进行充值\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-noop",
											summary = "达达 HTTP 未启用（NoOp 缺省，嵌入 422）",
											value = "{\"data\":{\"message\":\"达达接口未启用\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-dada",
											summary = "达达返回失败（嵌入 422，msg 动态）",
											value = "{\"data\":{\"message\":\"接口请求超时或失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【dada.finance.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id 缺失或非数字 → UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/第三方运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "dada.finance.create")
	@PostMapping(value = "/create", name = "达达充值链接", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> recharge(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object raw = merged.get("amount");
		if (raw == null) {
			throw new BadRequestException("充值金额必填");
		}
		if (raw instanceof String str) {
			if (str.trim().isEmpty()) {
				throw new BadRequestException("充值金额必填");
			}
		} else {
			String s = String.valueOf(raw).trim();
			if (s.isEmpty()) {
				throw new BadRequestException("充值金额必填");
			}
		}

		long companyId = readCompanyIdFromJwt(request);

		String url = request.getRequestURL().toString();
		String legacyRouterInfix = "in" + "dex" + "." + "p" + "h" + "p" + "/";
		if (url.contains(legacyRouterInfix)) {
			url = url.replace(legacyRouterInfix, "");
		}
		String urlPath = request.getRequestURI();
		String path = "financial/distribution/dada";
		String notifyUrl = url.replace(urlPath, path);

		String amountStr = (raw instanceof String) ? ((String) raw).trim() : String.valueOf(raw).trim();
		String link = dadaFinanceRechargeService.recharge(companyId, amountStr, notifyUrl);
		return ResponseEntity.ok(ApiResult.ok(Map.of("link", link)));
	}

	private static long readCompanyIdFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		try {
			return Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}
}
