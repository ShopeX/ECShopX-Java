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
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawSetGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawSetGetEmptyEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawSetGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawSetSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawSetSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawSetSaveBodyDoc;
import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayWithdrawSetSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.hfpay.service.enterapply.HfpayHfFileRequestMergeService;
import cn.shopex.ecshopx.hfpay.service.withdraw.HfpayWithdrawSetSaveService;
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
@Tag(name = "管理端-汇付提现", description = "汇付天下提现设置读写（hfpay withdraw set）")
@RestController("hfpayWithdrawSetAdminV1")
@RequestMapping("/api/v1")
public class HfpayWithdrawSetController {

	private final HfpayHfFileRequestMergeService hfpayHfFileRequestMergeService;
	private final HfpayWithdrawSetSaveService hfpayWithdrawSetSaveService;

	public HfpayWithdrawSetController(
			HfpayHfFileRequestMergeService hfpayHfFileRequestMergeService,
			HfpayWithdrawSetSaveService hfpayWithdrawSetSaveService) {
		this.hfpayHfFileRequestMergeService = hfpayHfFileRequestMergeService;
		this.hfpayWithdrawSetSaveService = hfpayWithdrawSetSaveService;
	}

	@Operation(
			summary = "汇付获取提现设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "**无显式入参**（不读取 body/query）；company_id 取 JWT。"
							+ "查询：hfpay_withdraw_set 按 company_id LIMIT 1；**data 双形态**（ApiResult<Object>）：命中 → 6 键行"
							+ "（hfpay_withdraw_set_id/company_id/withdraw_method/distributor_money/created_at/updated_at；"
							+ "distributor_money **分转元**两位小数 HALF_UP 字符串，null/空白/非法 → \"0.00\"；"
							+ "created_at/updated_at 嵌套 {date:\"yyyy-MM-dd HH:mm:ss.000000\",timezone_type:3,timezone:\"PRC\"}，null 保留）；"
							+ "无行 → **空形态 data=[]**（仍 HTTP 200 成功）。"
							+ "本方法不抛 BadRequest/Resource，无包装 422 业务失败形态；**ecshopx-hfpay 无包级 ExceptionAdvice**，"
							+ "@Activated(hfpay.withdraw.get) 失败 → GlobalExceptionHandler 类级 Dingo(resource=DINGO) 分支包装为 HTTP 200 {data:{message,status_code:500,code}}"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:行|[]}**。只读，无写库（GET 不触发 @ShopLog 写入）。",
			operationId = "hfpay.withdraw.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：命中 → 标准 ApiResult data=6 键行（见 HfpayWithdrawSetGetRow）；无行 → 空形态 data=[]；"
								+ "@Activated 失败（类级 Dingo 包装）→ {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayWithdrawSetGetSuccessEnvelopeDoc.class,
													HfpayWithdrawSetGetEmptyEnvelopeDoc.class,
													HfpayWithdrawSetGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（distributor_money 元字符串；时间嵌套对象）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"hfpay_withdraw_set_id\":1,\"company_id\":1,"
															+ "\"withdraw_method\":1,\"distributor_money\":\"100.00\","
															+ "\"created_at\":{\"date\":\"2026-01-01 00:00:00.000000\",\"timezone_type\":3,\"timezone\":\"PRC\"},"
															+ "\"updated_at\":{\"date\":\"2026-01-01 00:00:00.000000\",\"timezone_type\":3,\"timezone\":\"PRC\"}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "公司无设置行（空形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.withdraw.get】\","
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
	@Activated(routeAlias = "hfpay.withdraw.get")
	@GetMapping(value = "/hfpay/getwithdrawset", name = "汇付获取提现设置")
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

		Map<String, Object> data = hfpayWithdrawSetSaveService.getWithdrawSet(companyId);
		if (data == null) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "汇付提现设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 每键首值 + JSON body 非 null 键覆盖；company_id 强制取 JWT。"
							+ "withdraw_method 必填（非负整数，数字/数字串；缺失/空白/负数/非数字 → 包装 422「请选择提现方式」）；"
							+ "distributor_money 必填（**元**数值，非负可小数；缺失/空白 → 包装 422「店铺账号提现金额必填」；"
							+ "正则校验后 ×100 转分须精确（超两位小数/负数/格式非法 → 包装 422「店铺账号提现金额必须是大于等于0的整数」）；"
							+ ">100000000 分（100 万元）→ 包装 422「店铺账号提现金额不能超过100万元」）。其余键不读取。"
							+ "已有行（company_id LIMIT 1）→ 更新 withdraw_method/distributor_money（分字符串）/updated_at（重查行不存在 → 包装 422「未查询到更新数据」）；无行 → insert。"
							+ "**业务失败统一经 GlobalExceptionHandler 类级 Dingo（resource=DINGO/badRequest=DINGO_422）包装为 HTTP 200，无真实 400/422**（hfpay 无包级 Advice）；"
							+ "@Activated(hfpay.withdraw.save) 失败 → 包装 500 + 业务码"
							+ "（400002 激活/店铺越权/权限信息 / 42014 未绑定角色 / 400500 菜单权限，需 common.check-superadmin-permission=true）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:保存后设置行}**（toSnakeColumnMap 6 键；**distributor_money 为存储分字符串**，"
							+ "与读取端点元字符串不同；时间嵌套 {date,timezone_type:3,timezone:\"PRC\"}）。"
							+ "副作用：hfpay_withdraw_set insert/update；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "hfpay.withdraw.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "汇付提现设置入参（@FlexibleBody；withdraw_method/distributor_money 必填；query/form 与 JSON body 合并，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = HfpayWithdrawSetSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "save",
														summary = "设置提现方式与金额（元）",
														value = "{\"withdraw_method\":1,\"distributor_money\":\"100.00\"}"),
												@ExampleObject(
														name = "save-number",
														summary = "金额数字形态",
														value = "{\"withdraw_method\":1,\"distributor_money\":100}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data=保存后设置行（6 键，distributor_money 分字符串，见 HfpayWithdrawSetSaveRow）；"
								+ "业务/参数失败（类级 Dingo 包装）→ {data:{message,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													HfpayWithdrawSetSaveSuccessEnvelopeDoc.class,
													HfpayWithdrawSetSaveBizFailEnvelopeDoc.class,
													HfpayWithdrawSetSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（distributor_money 存储分字符串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"hfpay_withdraw_set_id\":1,\"company_id\":1,"
															+ "\"withdraw_method\":1,\"distributor_money\":\"10000\","
															+ "\"created_at\":{\"date\":\"2026-01-01 00:00:00.000000\",\"timezone_type\":3,\"timezone\":\"PRC\"},"
															+ "\"updated_at\":{\"date\":\"2026-01-01 00:00:00.000000\",\"timezone_type\":3,\"timezone\":\"PRC\"}}}"),
									@ExampleObject(
											name = "biz-method",
											summary = "withdraw_method 缺失/非法（包装 422）",
											value = "{\"data\":{\"message\":\"请选择提现方式\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-money-missing",
											summary = "distributor_money 缺失（包装 422）",
											value = "{\"data\":{\"message\":\"店铺账号提现金额必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-money-max",
											summary = "金额超 100 万元（包装 422）",
											value = "{\"data\":{\"message\":\"店铺账号提现金额不能超过100万元\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【hfpay.withdraw.save】\","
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
	@Activated(routeAlias = "hfpay.withdraw.save")
	@PostMapping(value = "/hfpay/savewithdrawset", name = "汇付提现设置")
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
		Map<String, Object> data = hfpayWithdrawSetSaveService.save(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
