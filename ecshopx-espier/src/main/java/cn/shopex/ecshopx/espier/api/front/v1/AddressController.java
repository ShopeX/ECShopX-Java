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

package cn.shopex.ecshopx.espier.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.espier.service.address.EspierAddressTreeApplicationService;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontAddressSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@Tag(name = "H5-地址", description = "地址树（省市区）查询（espier address front）")
@RestController("espierFrontV1Address")
@RequestMapping("/api/v1/h5app")
public class AddressController {

	private final EspierAddressTreeApplicationService espierAddressTreeApplicationService;

	public AddressController(EspierAddressTreeApplicationService espierAddressTreeApplicationService) {
		this.espierAddressTreeApplicationService = espierAddressTreeApplicationService;
	}

	@Operation(
			summary = "地址",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]；拦截器匿名公司解析，失败直写真实 401 Dingo 401001；携带禁用 JWT → 401002）。"
					+ "**无入参**。**返回非标准 ApiResult：恒仅 {data:[省级节点]}，无 code/msg 键**（Map.of 直出）。"
					+ "节点 6 键 id/value/label/parent_id/path/children（children 递归；区级无 children；直辖县级展开；id/value/parent_id 归一 long）。"
					+ "副作用：Redis address 缓存未命中/损坏时读 espier_address 表并回写缓存。",
			operationId = "h5app.wxapp.espier.address")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：裸信封 {data:[地址树省级节点]}（无 code/msg；节点 6 键 children 递归）。本方法无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontAddressSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "地址树（省→市→区节选）",
												value = "{\"data\":[{"
												+ "\"id\":110000,\"value\":110000,\"label\":\"北京市\",\"parent_id\":0,\"path\":\"110000\","
												+ "\"children\":[{\"id\":110100,\"value\":110100,\"label\":\"北京市\",\"parent_id\":110000,\"path\":\"110000,110100\","
												+ "\"children\":[{\"id\":110101,\"value\":110101,\"label\":\"东城区\",\"parent_id\":110100,\"path\":\"110000,110100,110101\"}]}]}]}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontNoAuth 拦截器直写，类级 unauthorized=true）：匿名公司解析失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；携带禁用 JWT → 401002 该账号已被禁用.",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/wxapp/espier/address", name = "地址")
	public ResponseEntity<Map<String, Object>> get() {
		List<Map<String, Object>> tree = espierAddressTreeApplicationService.get();
		return ResponseEntity.ok(Map.of("data", tree));
	}
}
