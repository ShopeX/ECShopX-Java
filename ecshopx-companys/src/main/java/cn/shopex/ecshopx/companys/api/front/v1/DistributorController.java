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

package cn.shopex.ecshopx.companys.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.companys.service.wxapp.DistributorWxappBindCheckoutService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysBindCheckoutSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-店务绑定", description = "H5 店务/配送员绑定检查（companys distributor front）")
@RestController("companysFrontV1DistributorWxapp")
@RequestMapping("/api/v1/h5app/wxapp/distributor")
public class DistributorController {

	private final DistributorWxappBindCheckoutService distributorWxappBindCheckoutService;

	public DistributorController(DistributorWxappBindCheckoutService distributorWxappBindCheckoutService) {
		this.distributorWxappBindCheckoutService = distributorWxappBindCheckoutService;
	}

	@Operation(
			summary = "是否绑定店务",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；H5_COMPANY_ID 缺陷 → 4"
					+ "01；claims 无有效 user_id → 401 请重新登录（Dingo 401001 原文不透传）。无入参（身份全 JWT：mobile/wxapp_appid/ope"
					+ "n_id 兜底 openid/unionid）。分支：dianwu_show_status 非 true → msg 未开启移动端显示店务端入口；无 mobile/无 oper"
					+ "ator（本租户+mobile+类型〔platform → distributor 否则 staff〕）→ status=false；operator 命中 → operato"
					+ "r 键（25 列 + distributors enrich，password truthy 移除）；distributor 且 ids 空 → msg 账号未绑定店铺。**G"
					+ "ET 但含副作用**：无本 operator wxa 绑定行 → 删同 appid+openid+unionid 旧行 + INSERT 新绑定（bound_time=now）"
					+ "。result=8 键关系行或 []；status=result 非空。",
			operationId = "h5app.wxapp.distributor.bind.checkout")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={status,result[,msg][,operator]}。无 422/400 业务分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysBindCheckoutSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-bound",
											summary = "已绑定（result 8 键；operator 键集见描述）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"result\":{\"id\":1,\"company_id\":1,\"app_id\":\"wx1234567890abcdef\",\"app_type\":\"wxa\",\"openid\":\"oX123\",\"unionid\":\"\",\"operator_id\":1001,\"bound_time\":1767225600}}}"),
									@ExampleObject(
											name = "success-disabled",
											summary = "店务入口未开启（msg 条件键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false,\"result\":[],\"msg\":\"未开启移动端显示店务端入口\"}}"),
									@ExampleObject(
											name = "success-unbound",
											summary = "无 mobile/无 operator（status=false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false,\"result\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 / company_id 缺陷 / claims 无 user_id（请重新登录）。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/bind/checkout", name = "是否绑定店务")
	public ResponseEntity<ApiResult<Map<String, Object>>> checkDistributor(@Parameter(hidden = true) HttpServletRequest request) {
		return ResponseEntity.ok(ApiResult.ok(distributorWxappBindCheckoutService.checkDistributor(request)));
	}

	@Operation(
			summary = "是否配送员",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；H5_COMPANY_ID 缺陷 → 4"
					+ "01；claims 无有效 user_id → 401 请重新登录（Dingo 401001）。无入参（身份全 JWT）。与 bind/checkout 差异：**无 dian"
					+ "wu 开关分支**；operator_type 恒 self_delivery_staff（不按 productModel 切换）；ids 空守卫仅对 self_deliver"
					+ "y_staff 类型（msg 账号未绑定店铺）。operator 命中 → operator 键（25 列 + distributors enrich，password tru"
					+ "thy 移除）；**GET 但含副作用**：无 wxa 绑定行 → 删旧插新（同 bind/checkout）。result=8 键关系行或 []；status=result "
					+ "非空。",
			operationId = "h5app.wxapp.distributor.deliverystaff.checkout")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={status,result[,msg][,operator]}（schema 复用 bind/checkout）。无 422/400 业务分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysBindCheckoutSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-bound",
											summary = "已绑定（result 8 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"result\":{\"id\":1,\"company_id\":1,\"app_id\":\"wx1234567890abcdef\",\"app_type\":\"wxa\",\"openid\":\"oX123\",\"unionid\":\"\",\"operator_id\":1001,\"bound_time\":1767225600}}}"),
									@ExampleObject(
											name = "success-unbound",
											summary = "无 mobile/无 operator（status=false）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false,\"result\":[]}}"),
									@ExampleObject(
											name = "success-no-shop",
											summary = "配送员未绑定店铺（msg 条件键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false,\"result\":[],\"msg\":\"账号未绑定店铺\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 / company_id 缺陷 / claims 无 user_id（请重新登录）。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/deliverystaff/checkout", name = "是否配送员")
	public ResponseEntity<ApiResult<Map<String, Object>>> checkDeliveryStaff(@Parameter(hidden = true) HttpServletRequest request) {
		return ResponseEntity.ok(ApiResult.ok(distributorWxappBindCheckoutService.checkDeliveryStaff(request)));
	}
}
