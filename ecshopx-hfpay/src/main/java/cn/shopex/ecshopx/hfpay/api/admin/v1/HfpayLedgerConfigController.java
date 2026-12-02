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
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayLedgerConfigIndexActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayLedgerConfigIndexEmptyEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayLedgerConfigIndexSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayLedgerConfigSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayLedgerConfigSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayLedgerConfigSaveBodyDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayLedgerConfigSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.service.enterapply.HfpayHfFileRequestMergeService;
import cn.shopex.ecshopx.hfpay.service.ledger.HfpayLedgerConfigSaveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.Map;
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
@Tag(name = "管理端-汇付分账", description = "汇付天下分账基础配置读写（hfpay ledger config）")
@RestController("hfpayLedgerConfigAdminV1")
@RequestMapping("/api/v1")
public class HfpayLedgerConfigController {

	private final HfpayHfFileRequestMergeService hfpayHfFileRequestMergeService;
	private final HfpayLedgerConfigSaveService hfpayLedgerConfigSaveService;

	public HfpayLedgerConfigController(
			HfpayHfFileRequestMergeService hfpayHfFileRequestMergeService,
			HfpayLedgerConfigSaveService hfpayLedgerConfigSaveService) {
		this.hfpayHfFileRequestMergeService = hfpayHfFileRequestMergeService;
		this.hfpayLedgerConfigSaveService = hfpayLedgerConfigSaveService;
	}

	@Operation(
			summary = "汇付获取分账配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "**无显式入参**（不读取 body/query）；company_id 取 JWT。"
							+ "查询：hfpay_ledger_config 按 company_id LIMIT 1；**data 双形态**（ApiResult<Object>）：命中 → 10 键行"
							+ "（hfpay_ledger_config_id/company_id/is_open/business_type/agent_number/provider_number/rate/app_id/created_at/updated_at；"
							+ "**rate 为展示字符串**：存储整数（百分比×100）÷100 两位小数 HALF_UP，null → \"0.00\"；"
							+ "created_at/updated_at 嵌套 {date:\"yyyy-MM-dd HH:mm:ss.000000\",timezone_type:3,timezone:\"PRC\"}，null 保留）；"
							+ "无行 → **空形态 data=[]**（仍 HTTP 200 成功）。"
							+ "本方法无可达 BadRequest/Resource，无包装 422 业务失败形态；**ecshopx-hfpay 无包级 ExceptionAdvice**，"
							+ "@Activated(hfpay.ledgerconfig.index) 失败 → GlobalExceptionHandler 类级 Dingo(resource=DINGO) 分支包装为 HTTP 200 {data:{message,status_code:500,code}}"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:行|[]}**。只读，无写库（GET 不触发 @ShopLog 写入）。",
			operationId = "hfpay.ledgerconfig.index")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：命中 → 标准 ApiResult data=10 键行（见 HfpayLedgerConfigIndexRow）；无行 → 空形态 data=[]；"
								+ "@Activated 失败（类级 Dingo 包装）→ {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayLedgerConfigIndexSuccessEnvelopeDoc.class,
													HfpayLedgerConfigIndexEmptyEnvelopeDoc.class,
													HfpayLedgerConfigIndexActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（rate 展示字符串；时间嵌套对象）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"hfpay_ledger_config_id\":1,\"company_id\":1,"
															+ "\"is_open\":\"true\",\"business_type\":\"1\",\"agent_number\":null,"
															+ "\"provider_number\":null,\"rate\":\"10.00\",\"app_id\":null,"
															+ "\"created_at\":{\"date\":\"2026-01-01 00:00:00.000000\",\"timezone_type\":3,\"timezone\":\"PRC\"},"
															+ "\"updated_at\":{\"date\":\"2026-01-01 00:00:00.000000\",\"timezone_type\":3,\"timezone\":\"PRC\"}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "公司无配置行（空形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.ledgerconfig.index】\","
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
	@Activated(routeAlias = "hfpay.ledgerconfig.index")
	@GetMapping(value = "/hfpay/ledgerconfig/index", name = "汇付获取分账配置")
	public ResponseEntity<ApiResult<Object>> index(
			@Parameter(hidden = true) HttpServletRequest request) {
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

		Map<String, Object> map = hfpayLedgerConfigSaveService.getLedgerConfigForIndex(companyId);
		if (map == null) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(map));
	}

	@Operation(
			summary = "保存分账配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 每键首值 + JSON body 非 null 键覆盖；company_id 强制取 JWT。"
							+ "rate 必填（百分比数值，×100 HALF_UP 取整存储；缺失/空白/非数字 → 包装 422「费率必填」；存储值 >3000 → 包装 422「服务费率不得超过30」）；"
							+ "business_type 必填 1/2（其他/缺失 → 包装 422「不支持的业务模式」）；business_type=2 时 agent_number/provider_number/app_id 必填"
							+ "（「XX必填」/「XX不能为空」）；is_open 键存在且非 null 时 trim 字符串写入。"
							+ "已有行自动注入 hfpay_ledger_config_id 走更新（客户端传入非空值亦强制更新；非数字 → 包装 422「参数格式错误: hfpay_ledger_config_id」；"
							+ "行不存在 → 包装 422「未查询到更新数据」）；无行 → insert。其余键不读取。"
							+ "**业务失败统一经 GlobalExceptionHandler 类级 Dingo（resource=DINGO/badRequest=DINGO_422）包装为 HTTP 200，无真实 400/422**（hfpay 无包级 Advice）；"
							+ "@Activated(hfpay.ledgerconfig.save) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:保存后配置行}**（toColumnMap 10 键；**rate 为存储整数**（百分比×100），"
							+ "与读取端点展示字符串不同；时间嵌套 {date,timezone_type:3,timezone:\"PRC\"}）。"
							+ "副作用：hfpay_ledger_config insert/update（updated_at 刷新）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "hfpay.ledgerconfig.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存分账配置入参（@FlexibleBody；rate/business_type 必填；business_type=2 时三渠道键必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = HfpayLedgerConfigSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "basic",
														summary = "基础模式（business_type=1）",
														value = "{\"rate\":10,\"business_type\":1,\"is_open\":\"true\"}"),
												@ExampleObject(
														name = "agent",
														summary = "代理商模式（business_type=2，三渠道键必填）",
														value =
																"{\"rate\":5.5,\"business_type\":2,\"is_open\":\"true\","
																		+ "\"agent_number\":\"AG001\",\"provider_number\":\"PV001\",\"app_id\":\"wx1234567890\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data=保存后配置行（10 键，rate 存储整数，见 HfpayLedgerConfigSaveRow）；"
								+ "业务/参数失败（类级 Dingo 包装）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayLedgerConfigSaveSuccessEnvelopeDoc.class,
													HfpayLedgerConfigSaveBizFailEnvelopeDoc.class,
													HfpayLedgerConfigSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（rate 存储整数）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"hfpay_ledger_config_id\":1,\"company_id\":1,"
															+ "\"is_open\":\"true\",\"business_type\":\"1\",\"agent_number\":null,"
															+ "\"provider_number\":null,\"rate\":1000,\"app_id\":null,"
															+ "\"created_at\":{\"date\":\"2026-01-01 00:00:00.000000\",\"timezone_type\":3,\"timezone\":\"PRC\"},"
															+ "\"updated_at\":{\"date\":\"2026-01-01 00:00:00.000000\",\"timezone_type\":3,\"timezone\":\"PRC\"}}}"),
									@ExampleObject(
											name = "biz-rate-missing",
											summary = "rate 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"费率必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-rate-max",
											summary = "费率超 30%（包装 422）",
											value = "{\"data\":{\"message\":\"服务费率不得超过30\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-business-type",
											summary = "business_type 非法（包装 422）",
											value = "{\"data\":{\"message\":\"不支持的业务模式\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-agent-required",
											summary = "business_type=2 缺代理商商户号（包装 422）",
											value = "{\"data\":{\"message\":\"代理商商户号必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.ledgerconfig.save】\","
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
	@Activated(routeAlias = "hfpay.ledgerconfig.save")
	@PostMapping(value = "/hfpay/ledgerconfig/save", name = "保存分账配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> save(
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

		Map<String, Object> merged = hfpayHfFileRequestMergeService.merge(request, body);
		merged.put("company_id", companyId);
		Map<String, Object> data = hfpayLedgerConfigSaveService.save(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
