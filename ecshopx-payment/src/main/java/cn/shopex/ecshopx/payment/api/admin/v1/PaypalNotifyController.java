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

import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "PayPal 回跳", description = "PayPal 支付成功回跳占位端点（payment paypal）")
@RestController("paymentAdminV1PaypalNotify")
@RequestMapping("/api/v1")
public class PaypalNotifyController {

	@Operation(
			summary = "PayPal 支付成功回跳",
			description =
					"鉴权面 admin（**分组默认 AdminBearer 沿用**）：类无 @AdminAuth/@DingoResponse，但 "
							+ "OperatorJwtAuthenticationFilter 对本 GET 路径**无显式放行**——缺失/非法 Authorization、token 黑名单/过期/解析失败 → "
							+ "真实 401 Dingo 信封 {data:{message,status_code:401}}；checkUserAuth 失败 → 真实 403 标准 ApiResult。"
							+ "**无入参**（不读 query/body/JWT claims）。"
							+ "**成功为 HTTP 200 空响应体（ResponseEntity<Void>，无 body，非 ApiResult）**——纯占位回跳端点，无任何业务处理。"
							+ "副作用：**无**；类无 @ShopLog；无 @Activated。",
			operationId = "paypal.success")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200 **空响应体**（ResponseEntity<Void>，无 body；占位回跳成功）。",
				content = @Content),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（OperatorJwtAuthenticationFilter）：缺失/非法 Authorization、token 黑名单/过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）。",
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
						"真实 HTTP 403（过滤器 writeForbidden）：checkUserAuth 失败 → 标准 ApiResult（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}")))
	})
	@GetMapping(value = "/paypal/success", name = "PayPal 支付成功回跳")
	public ResponseEntity<Void> handle() {
		return ResponseEntity.ok().build();
	}
}
