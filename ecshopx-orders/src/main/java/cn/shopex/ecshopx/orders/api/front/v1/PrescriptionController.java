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

package cn.shopex.ecshopx.orders.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.WxappMemberAuthAttributes;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPrescriptionDiagnosisBizFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPrescriptionDiagnosisBodyDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPrescriptionDiagnosisParam400EnvelopeDoc;
import cn.shopex.ecshopx.orders.api.front.v1.doc.OrdersFrontPrescriptionDiagnosisSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.front.wxapp.PrescriptionCreateDiagnosisService;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-处方问诊", description = "H5/wxapp 处方药问诊单创建")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("ordersFrontV1Prescription")
@RequestMapping("/api/v1/h5app/wxapp/prescription")
public class PrescriptionController {

	private final PrescriptionCreateDiagnosisService prescriptionCreateDiagnosisService;

	public PrescriptionController(PrescriptionCreateDiagnosisService prescriptionCreateDiagnosisService) {
		this.prescriptionCreateDiagnosisService = prescriptionCreateDiagnosisService;
	}

	@Operation(
			summary = "新增问诊单",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims 属性全缺 → 真实 401 固定文案。company_id/user_id 由 claims 覆写（缺失/非 Long → 嵌入 400 缺少参数/缺少用户信息）。"
							+ "**双通道**：query 与 body 合并（同名键 body 覆盖 query）；三 mediaType 等价。"
							+ "order_id/medication_personnel_id/is_pregnant_woman/is_lactation/before_ai_result_symptom（数组 {value:[...]}）/"
							+ "used_medicine/body_abnormal 必填（失败均 **嵌入 400**）；用药史/肝肾宽松转 是/否。"
							+ "**prescription_order_random 非空白 → 订单查询不锁 user_id**（分享代问诊）。"
							+ "订单/用药人查无 → 422；快诊门店 ID：店铺 peek → 医药行业配置 kuaizhen580_config（均缺 → 422 缺少配置）。"
							+ "**副作用**：第三方快诊 580 initPreDemand 创建预问诊单；INSERT orders_diagnosis（prescription_status=1，"
							+ "before_ai_data_list JSON、用药人快照、location_url）。data 恒 {url}（跳转地址 + &thirdPlatform=0）。",
			operationId = "h5app.wxapp.prescription.diagnosis",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "新增问诊单入参（@FlexibleBody Map；query/form 等价合并，body 同名键优先；三 mediaType 同 schema）",
							content = {
								@Content(
										mediaType = "application/json",
										schema = @Schema(implementation = OrdersFrontPrescriptionDiagnosisBodyDoc.class),
										examples =
												@ExampleObject(
														name = "body",
														value = "{\"order_id\":\"202612070001\",\"medication_personnel_id\":1,"
																+ "\"is_pregnant_woman\":0,\"is_lactation\":0,"
																+ "\"before_ai_result_symptom\":[{\"value\":[\"发热\",\"咳嗽\"]}],"
																+ "\"before_ai_result_used_medicine\":0,\"before_ai_result_body_abnormal\":0,"
																+ "\"before_ai_result_allergy_history\":\"否\","
																+ "\"third_return_url\":\"https://m.example.com/rx/result\"}")),
								@Content(
										mediaType = "application/x-www-form-urlencoded",
										schema = @Schema(implementation = OrdersFrontPrescriptionDiagnosisBodyDoc.class)),
								@Content(
										mediaType = "multipart/form-data",
										schema = @Schema(implementation = OrdersFrontPrescriptionDiagnosisBodyDoc.class))
							}))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功 data 恒 {url}（快诊跳转地址）。失败同 200：**嵌入 400**（9 条参数文案）"
								+ "或嵌入 422（订单不存在/用药人不存在/缺少配置/问诊单创建失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									OrdersFrontPrescriptionDiagnosisSuccessEnvelopeDoc.class,
									OrdersFrontPrescriptionDiagnosisParam400EnvelopeDoc.class,
									OrdersFrontPrescriptionDiagnosisBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"url\":\"https://kz580.example.com/preDemand?token=abc&thirdPlatform=0\"}}"),
									@ExampleObject(
											name = "fail-personnel",
											summary = "用药人缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"请选择用药人\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-create",
											summary = "快诊创建失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"问诊单创建失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 属性全缺 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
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
	@PostMapping(
			value = "/diagnosis",
			name = "新增问诊单",
			consumes = {
				MediaType.APPLICATION_JSON_VALUE,
				MediaType.MULTIPART_FORM_DATA_VALUE,
				MediaType.APPLICATION_FORM_URLENCODED_VALUE
			},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> createDiagnosis(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		merged.put("company_id", auth.get("company_id"));
		merged.put("user_id", auth.get("user_id"));
		Map<String, Object> result = prescriptionCreateDiagnosisService.createDiagnosis(request, merged, auth);
		return ResponseEntity.ok(ApiResult.ok(result));
	}
}
