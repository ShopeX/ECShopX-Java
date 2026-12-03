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

package cn.shopex.ecshopx.payment.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.payment.AdminPaymentSettingListPort;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentHfpayVersionStatusActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentHfpayVersionStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentOpenStatusActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentOpenStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentRsaKeyActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentRsaKeySuccessEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentSettingGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentSettingGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentSettingSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentSettingSaveBodyDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentSettingSaveForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentSettingSaveMultipartBodyDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentSettingListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentSettingListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.payment.dto.PaymentOpenStatusSnapshot;
import cn.shopex.ecshopx.payment.service.CompanyPaymentOpenStatusReadService;
import cn.shopex.ecshopx.payment.service.admin.HfpayVersionStatusService;
import cn.shopex.ecshopx.payment.service.admin.PaymentRsaKeyGenerateService;
import cn.shopex.ecshopx.payment.service.admin.PaymentSettingInputResolver;
import cn.shopex.ecshopx.payment.service.admin.PaymentSettingReadService;
import cn.shopex.ecshopx.payment.service.admin.PaymentSettingSaveService;
import cn.shopex.ecshopx.payment.service.dto.PaymentSettingCommand;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.LinkedHashMap;
import java.util.List;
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
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-支付配置", description = "支付配置读写/开关/列表/汇付版本/RSA 密钥（payment trade payment）")
@RestController("paymentAdminV1Payment")
@RequestMapping("/api/v1/trade/payment")
public class PaymentController {

	private final PaymentSettingInputResolver paymentSettingInputResolver;
	private final PaymentSettingReadService paymentSettingReadService;
	private final PaymentSettingSaveService paymentSettingSaveService;
	private final HfpayVersionStatusService hfpayVersionStatusService;
	private final AdminPaymentSettingListPort adminPaymentSettingListPort;
	private final CompanyPaymentOpenStatusReadService companyPaymentOpenStatusReadService;
	private final PaymentRsaKeyGenerateService paymentRsaKeyGenerateService;

	public PaymentController(
			PaymentSettingInputResolver paymentSettingInputResolver,
			PaymentSettingReadService paymentSettingReadService,
			PaymentSettingSaveService paymentSettingSaveService,
			HfpayVersionStatusService hfpayVersionStatusService,
			AdminPaymentSettingListPort adminPaymentSettingListPort,
			CompanyPaymentOpenStatusReadService companyPaymentOpenStatusReadService,
			PaymentRsaKeyGenerateService paymentRsaKeyGenerateService) {
		this.paymentSettingInputResolver = paymentSettingInputResolver;
		this.paymentSettingReadService = paymentSettingReadService;
		this.paymentSettingSaveService = paymentSettingSaveService;
		this.hfpayVersionStatusService = hfpayVersionStatusService;
		this.adminPaymentSettingListPort = adminPaymentSettingListPort;
		this.companyPaymentOpenStatusReadService = companyPaymentOpenStatusReadService;
		this.paymentRsaKeyGenerateService = paymentRsaKeyGenerateService;
	}

	@Operation(
			summary = "支付配置保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参双通道：merged=query/form + @FlexibleBody body（**body 非 null 值覆盖**）；"
							+ "multipart 时另读 7 文件 part（cert/cert_key/pfx_file/ca_pfx_file/oca31_pfx_file/rsa_private/rsa_public）。"
							+ "pay_type **必填**（11 类，缺失/未知 → 嵌入 422「暂时不支持」）；distributor_id 可选缺省 0"
							+ "（**distributor 会话强制用 JWT distributor_id**）；越权 mayRead 失败 → Forbidden「无权限」→ "
							+ "**HTTP 200 嵌入 403**（dingoStyleError，非真实 403）。"
							+ "**斗门互斥**：开启 doumen_intl → 关闭其它全部渠道；斗门已开启再开启其它渠道（point_pay 除外）→ "
							+ "嵌入 422「请先关闭斗门国际收银台」。"
							+ "分支校验失败（嵌入 422）：wxpay 公众账号ID/商户号/API密钥/商户证书/证书秘钥必填・服务商两键・文件名校验；"
							+ "alipay 私钥内容无效；offline_pay 自动取消时间<1 小时；chinaumspay 商户号必填；各分支序列化失败「参数类型错误」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**：10 类渠道 → data 恒 {status:true}；"
							+ "**point_pay → 整份积分规则对象（12 键；仅消费 point_pay_first，其余键忽略）**。"
							+ "副作用：渠道 Redis 写入 + wxpay/chinaumspay 启用标记 + offline pay_name 语言键 + hfpay/chinaumspay 证书写磁盘"
							+ "+ adapay 操作日志 + doumen 互斥关闭 + point_pay 双开关非全开时关闭积分佣金推广；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(trade.payment.setting.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "trade.payment.setting.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "支付配置保存（pay_type 必填；标量键按分支消费；multipart 支持 7 文件 part）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = PaymentSettingSaveBodyDoc.class),
										examples = {
											@ExampleObject(
													name = "body-alipay",
													value =
															"{\"pay_type\":\"alipay\",\"app_id\":\"2021000000000000\","
																	+ "\"private_key\":\"MIIEvQ...\",\"ali_public_key\":\"MIIBIj...\",\"is_open\":\"true\"}"),
											@ExampleObject(
													name = "body-point-pay",
													value = "{\"pay_type\":\"point_pay\",\"point_pay_first\":1}")
										}),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = PaymentSettingSaveMultipartBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data {status:true}（渠道）或积分规则 12 键（point_pay）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（暂时不支持 / 请先关闭斗门国际收银台 /"
								+ " 各分支必填・格式校验 / 参数类型错误）；**403（无权限，越权软失败）**。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PaymentSettingSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													PaymentSettingSaveForbiddenEnvelopeDoc.class,
													PaymentSettingSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "渠道保存成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-point-pay",
											summary = "point_pay 保存（返回整份积分规则 12 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"isOpenMemberPoint\":false,\"gain_point\":1,"
															+ "\"gain_limit\":9999999,\"gain_time\":7,\"isOpenDeductPoint\":false,"
															+ "\"deduct_proportion_limit\":100,\"deduct_point\":0,\"access\":\"order\","
															+ "\"rule_desc\":\"\",\"point_pay_first\":1,\"can_deduct_freight\":1,\"name\":\"积分\"}}"),
									@ExampleObject(
											name = "fail-unsupported",
											summary = "pay_type 缺失/未知（嵌入 422）",
											value = "{\"data\":{\"message\":\"暂时不支持\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-doumen",
											summary = "斗门互斥（嵌入 422）",
											value = "{\"data\":{\"message\":\"请先关闭斗门国际收银台\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "越权软失败（嵌入 403，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"无权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【trade.payment.setting.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "**业务越权「无权限」不走本形态（HTTP 200 嵌入 403）**。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/磁盘写异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "trade.payment.setting.set")
	@PostMapping(value = "/setting", name = "支付配置保存")
	public ResponseEntity<ApiResult<Object>> setPaymentSetting(
			@io.swagger.v3.oas.annotations.Parameter(hidden = true) HttpServletRequest request,
			@io.swagger.v3.oas.annotations.Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		PaymentSettingCommand cmd = paymentSettingInputResolver.resolve(request, body);
		Object result = paymentSettingSaveService.setPaymentSetting(cmd);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "支付配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。入参仅 query。"
							+ "pay_type **必填语义**（缺失/空白 → BadRequest「暂时不支持」嵌入 422）；支持 11 类："
							+ "wxpay/alipay/hfpay/adapay/offline_pay/icbcpay/bspay/chinaumspay/paypal/doumen_intl/point_pay，其他 → 同文案 422。"
							+ "distributor_id 前导数字宽松解析（缺省 0）；country_code 缺省 zh-CN（空白归 zh-CN；offline_pay/point_pay 语言切片）。"
							+ "**越权软拒绝（ECX-10856）**：distributor 会话 JWT distributor_id≤0 或 ≠ 请求值、或请求 distributor_id>0 非本公司 → "
							+ "**data=[]（仍 200，同未配置形状）**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 按 pay_type 异构（见 oneOf 各分支 schema）："
							+ "多数分支未配置/解析为空 → []；**icbcpay 未配置 → 缺省 {is_open:true}**；point_pay 恒 12 键积分规则对象。"
							+ "wxpay 追加 cert_name/cert_url/cert_key_name/cert_key_url 4 条件展示键；hfpay 追加证书名/路径 6 条件键（storage-root+mer_cust_id）；"
							+ "paypal 店铺空且 distributor_id>0 回退平台；chinaums subKey：dealer 会话 dealer_{operator_id} 优先，其次 distributor_{id}，否则平台；"
							+ "doumen_intl X-SecretKey 脱敏（****+末4位）；offline_pay pay_name 语言覆盖。"
							+ "副作用：hfpay 证书文件同步写磁盘（失败仅记日志跳过）；其余只读 Redis；GET 不触发 @ShopLog。"
							+ "@Activated(trade.payment.setting.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "trade.payment.setting.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 按 pay_type 分支异构（配置对象 / [] / icbc 缺省对象）。"
								+ "业务失败：data.status_code=422「暂时不支持」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PaymentSettingGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													PaymentSettingGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-alipay",
											summary = "alipay 配置（4 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"app_id\":\"2021000000000000\","
															+ "\"private_key\":\"MIIEvQIBADANBgkq...\",\"ali_public_key\":\"MIIBIjANBgkq...\",\"is_open\":\"true\"}}"),
									@ExampleObject(
											name = "success-icbc-default",
											summary = "icbcpay 未配置缺省（{is_open:true}，非 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":true}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未配置/越权软拒绝（data []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-unsupported",
											summary = "pay_type 缺失/未知（嵌入 422）",
											value = "{\"data\":{\"message\":\"暂时不支持\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【trade.payment.setting.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@io.swagger.v3.oas.annotations.Parameter(
			in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pay_type", required = true,
			description = "支付方式（**必填语义**：缺失/空白/未知 → 嵌入 422「暂时不支持」；声明 required=false 仅为让校验走业务 422）",
			schema = @Schema(type = "string",
					allowableValues = {"wxpay", "alipay", "hfpay", "adapay", "offline_pay", "icbcpay",
							"bspay", "chinaumspay", "paypal", "doumen_intl", "point_pay"}),
			example = "alipay")
	@io.swagger.v3.oas.annotations.Parameter(
			in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "店铺 ID（前导数字宽松解析，缺省 0；distributor 会话须等于 JWT 值否则软拒绝 data=[]；>0 须本公司店铺）",
			schema = @Schema(type = "string"), example = "0")
	@io.swagger.v3.oas.annotations.Parameter(
			in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
			description = "语言切片（缺省 zh-CN；空白归 zh-CN；offline_pay pay_name / point_pay name 语言覆盖）",
			schema = @Schema(type = "string", defaultValue = "zh-CN"), example = "zh-CN")
	@Activated(routeAlias = "trade.payment.setting.get")
	@GetMapping(value = "/setting", name = "支付配置")
	public ResponseEntity<ApiResult<Object>> getPaymentSetting(
			@io.swagger.v3.oas.annotations.Parameter(hidden = true) HttpServletRequest request,
			@io.swagger.v3.oas.annotations.Parameter(hidden = true)
					@RequestParam(value = "pay_type", required = false) String payType,
			@io.swagger.v3.oas.annotations.Parameter(hidden = true)
					@RequestParam(value = "distributor_id", required = false) String distributorIdParam,
			@io.swagger.v3.oas.annotations.Parameter(hidden = true)
					@RequestParam(value = "country_code", required = false, defaultValue = "zh-CN") String countryCode) {
		String cc = countryCode == null ? "" : countryCode.trim();
		if (!StringUtils.hasText(cc)) {
			cc = "zh-CN";
		}
		if (payType == null || !StringUtils.hasText(payType.trim())) {
			throw new BadRequestException("暂时不支持");
		}
		long distributorId = paymentSettingInputResolver.parseDistributorIdForPaymentList(distributorIdParam);
		Object data = paymentSettingReadService.getPaymentSetting(request, payType.trim(), distributorId, cc);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "支付开关",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。**无 query/body 入参**（GET 不读 body）。"
							+ "读**平台级** Redis 配置（wxpay/alipay distributor_id=0；chinaums subKey=\"\"），is_open 归一化"
							+ "（Boolean 原样 / 字符串 true・1・yes・on 忽略大小写 / Number≠0 → true；缺失/解析失败 → false）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键 wxpay/alipay/chinaumspay，"
							+ "各恒 1 键 is_open（Boolean）。"
							+ "副作用：**无**（Redis 读）；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(trade.payment.open.status.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "trade.payment.open.status.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 wxpay/alipay/chinaumspay（各 1 键 is_open）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PaymentOpenStatusSuccessEnvelopeDoc.class,
													PaymentOpenStatusActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "三渠道开关",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"wxpay\":{\"is_open\":true},"
															+ "\"alipay\":{\"is_open\":false},\"chinaumspay\":{\"is_open\":false}}}"),
									@ExampleObject(
											name = "success-all-closed",
											summary = "未配置（全 false）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"wxpay\":{\"is_open\":false},"
															+ "\"alipay\":{\"is_open\":false},\"chinaumspay\":{\"is_open\":false}}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【trade.payment.open.status.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "trade.payment.open.status.get")
	@GetMapping(value = "/open-status", name = "支付开关")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPaymentOpenStatus(
			@io.swagger.v3.oas.annotations.Parameter(hidden = true) HttpServletRequest request) {
		long companyId = paymentSettingInputResolver.requireCompanyId(request);
		PaymentOpenStatusSnapshot s = companyPaymentOpenStatusReadService.getOpenStatus(companyId);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("wxpay", Map.of("is_open", s.isWxpayOpen()));
		body.put("alipay", Map.of("is_open", s.isAlipayOpen()));
		body.put("chinaumspay", Map.of("is_open", s.isChinaumspayOpen()));
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "支付配置列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map、company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。入参仅 query distributor_id"
							+ "（前导数字宽松解析 LeadingNumberParser；null/空白/无前导数字 → 0）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，**data 直接为行数组（非 {list,total_count} 信封）**，0-2 元素："
							+ "adapay 行 3 键（pay_type_code=adapay/pay_channel=wx_lite/pay_type_name=微信支付；条件：adapay is_open 真值〔非 \"0\"/非空白即真〕"
							+ "+ 开户 step=4；distributor_id=0 平台，>0 须 adapay_member distributor 审核 E 存在）；"
							+ "wxpay 行 2 键（**仅 adapay 行未加入时**评估：wxpay Redis is_open Boolean true 或字符串 \"true\"）；"
							+ "hfpay 行 2 键独立追加（hfPaymentSetting is_open 字符串严格 \"true\"；pay_type_name 同为「微信支付」）。"
							+ "业务失败：hfPaymentSetting 存在但解析失败/空/证书同步失败 → Resource「汇付天下参数未配置」→ HTTP 200 嵌入 422。"
							+ "副作用：**hfpay 证书文件同步写本地磁盘**（ensureCertificateFilesSynced）+ 只读 Redis/DB；GET 不触发 @ShopLog。"
							+ "@Activated(trade.payment.setting.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "trade.payment.setting.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 直接为行数组（0-2 元素）。"
								+ "业务失败：data.status_code=422「汇付天下参数未配置」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PaymentSettingListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													PaymentSettingListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-wxpay-hfpay",
											summary = "wxpay + hfpay 行（各 2 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"pay_type_code\":\"wxpay\",\"pay_type_name\":\"微信支付\"},"
															+ "{\"pay_type_code\":\"hfpay\",\"pay_type_name\":\"微信支付\"}]}"),
									@ExampleObject(
											name = "success-adapay",
											summary = "adapay 行（3 键，与 wxpay 互斥）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"pay_type_code\":\"adapay\","
															+ "\"pay_channel\":\"wx_lite\",\"pay_type_name\":\"微信支付\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无可用支付方式（data []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-hfpay",
											summary = "汇付配置损坏（嵌入 422）",
											value = "{\"data\":{\"message\":\"汇付天下参数未配置\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【trade.payment.setting.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 JWT 属性/company_id 缺失抛 UnauthorizedException，unauthorized=true → 包装信封 "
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@io.swagger.v3.oas.annotations.Parameter(
			in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "店铺 ID（前导数字宽松解析；null/空白/无前导数字 → 0；>0 时 adapay 行须店铺审核 E 存在，wxpay 用店铺级配置）",
			schema = @Schema(type = "string"), example = "0")
	@Activated(routeAlias = "trade.payment.setting.list")
	@GetMapping(value = "/list", name = "支付配置列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getPaymentSettingList(
			@io.swagger.v3.oas.annotations.Parameter(hidden = true) HttpServletRequest request,
			@io.swagger.v3.oas.annotations.Parameter(hidden = true)
					@RequestParam(value = "distributor_id", required = false) String distributorIdParam) {
		long companyId = paymentSettingInputResolver.requireCompanyId(request);
		long distributorId = paymentSettingInputResolver.parseDistributorIdForPaymentList(distributorIdParam);
		List<Map<String, Object>> data =
				adminPaymentSettingListPort.getPaymentSettingList(companyId, distributorId, request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "汇付版本状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ 类级 unauthorized=true（本方法不抛 UnauthorizedException，无包装 401 路径）。**无入参**（不读 query/body/JWT claims）。"
							+ "**纯平台配置读取，与公司无关**：ecshopx.payment.hfpay-is-open（缺省 false）——"
							+ "\"1\"/\"true\"/\"yes\"/\"on\"（忽略大小写）→ true，其余 → false。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 hfpay_version_status（Boolean）。"
							+ "副作用：**无**；GET 不触发 @ShopLog。本方法无 BadRequest/Resource 路径。"
							+ "@Activated(trade.payment.hfpay.status) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014；"
							+ "payment 无包级 Advice，经 GlobalExceptionHandler 类级 DINGO 渲染）。",
			operationId = "trade.payment.hfpay.status")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 hfpay_version_status（Boolean）。"
								+ "@Activated 失败：HTTP 200 + data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PaymentHfpayVersionStatusSuccessEnvelopeDoc.class,
													PaymentHfpayVersionStatusActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "汇付新版关闭（平台缺省）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"hfpay_version_status\":false}}"),
									@ExampleObject(
											name = "success-open",
											summary = "汇付新版开启",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"hfpay_version_status\":true}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【trade.payment.hfpay.status】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器）：缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "trade.payment.hfpay.status")
	@GetMapping(value = "/hfpayversionstatus", name = "汇付版本状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> getHfpayVersionStatus() {
		return ResponseEntity.ok(ApiResult.ok(hfpayVersionStatusService.getHfpayVersionStatus()));
	}

	@Operation(
			summary = "生成RSA密钥",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）。"
							+ "**无入参**（不读 query/body/JWT claims，与公司无关）。"
							+ "**每次新生成 RSA 1024 密钥对**：PKCS#8 私钥/X.509 公钥 DER 字节 Base64 编码（无 PEM 头尾/换行）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 rsa_private_key/rsa_public_key。"
							+ "生成/编码失败 → Resource「密钥生成失败」→ HTTP 200 嵌入 422（GlobalExceptionHandler DINGO）。"
							+ "副作用：**无持久化**（仅内存生成，不落 Redis/DB）；GET 不触发 @ShopLog。"
							+ "@Activated(trade.payment.rsa.gen) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "trade.payment.rsa.gen")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 rsa_private_key/rsa_public_key。"
								+ "业务失败：data.status_code=422「密钥生成失败」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PaymentRsaKeySuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													PaymentRsaKeyActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新密钥对（Base64 节选示意）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"rsa_private_key\":\"MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBA...\","
															+ "\"rsa_public_key\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQD...\"}}"),
									@ExampleObject(
											name = "fail-generate",
											summary = "密钥生成失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"密钥生成失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【trade.payment.rsa.gen】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器）：缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（密钥生成异常已转嵌入 422）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "trade.payment.rsa.gen")
	@GetMapping(value = "/rsakey", name = "生成RSA密钥")
	public ResponseEntity<ApiResult<Map<String, String>>> genRsaKey() {
		return ResponseEntity.ok(ApiResult.ok(paymentRsaKeyGenerateService.genRsaKey()));
	}
}
