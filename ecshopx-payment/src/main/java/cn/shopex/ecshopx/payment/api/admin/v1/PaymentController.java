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
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentHfpayVersionStatusActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentHfpayVersionStatusSuccessEnvelopeDoc;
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

	@Activated(routeAlias = "trade.payment.setting.set")
	@PostMapping(value = "/setting", name = "支付配置保存")
	public ResponseEntity<ApiResult<Object>> setPaymentSetting(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		PaymentSettingCommand cmd = paymentSettingInputResolver.resolve(request, body);
		Object result = paymentSettingSaveService.setPaymentSetting(cmd);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Activated(routeAlias = "trade.payment.setting.get")
	@GetMapping(value = "/setting", name = "支付配置")
	public ResponseEntity<ApiResult<Object>> getPaymentSetting(
			HttpServletRequest request,
			@RequestParam(value = "pay_type", required = false) String payType,
			@RequestParam(value = "distributor_id", required = false) String distributorIdParam,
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

	@Activated(routeAlias = "trade.payment.open.status.get")
	@GetMapping(value = "/open-status", name = "支付开关")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPaymentOpenStatus(HttpServletRequest request) {
		long companyId = paymentSettingInputResolver.requireCompanyId(request);
		PaymentOpenStatusSnapshot s = companyPaymentOpenStatusReadService.getOpenStatus(companyId);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("wxpay", Map.of("is_open", s.isWxpayOpen()));
		body.put("alipay", Map.of("is_open", s.isAlipayOpen()));
		body.put("chinaumspay", Map.of("is_open", s.isChinaumspayOpen()));
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Activated(routeAlias = "trade.payment.setting.list")
	@GetMapping(value = "/list", name = "支付配置列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getPaymentSettingList(
			HttpServletRequest request,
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

	@Activated(routeAlias = "trade.payment.rsa.gen")
	@GetMapping(value = "/rsakey", name = "生成RSA密钥")
	public ResponseEntity<ApiResult<Map<String, String>>> genRsaKey() {
		return ResponseEntity.ok(ApiResult.ok(paymentRsaKeyGenerateService.genRsaKey()));
	}
}
