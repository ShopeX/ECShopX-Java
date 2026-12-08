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

package cn.shopex.ecshopx.thirdparty.api.v1;

import cn.shopex.ecshopx.thirdparty.api.v1.doc.ThirdPartySaasCertServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.v1.doc.ThirdPartySaasCertValidateAckDoc;
import cn.shopex.ecshopx.thirdparty.service.saascert.SaasCertBindShopNodeService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * 矩阵 / 证书中心公开回调（对齐 PHP routes/thirdparty/saascert.php，无需 JWT）。
 */
@Tag(name = "第三方-SaaS证书与矩阵", description = "Shopex 证书反查与矩阵绑定节点回打（公开签名回调）")
@RestController("thirdPartySaasCertPublicV1")
@RequestMapping("/api")
public class SaasCertPublicV1Controller {

	private final SaasCertBindShopNodeService saasCertBindShopNodeService;

	public SaasCertPublicV1Controller(SaasCertBindShopNodeService saasCertBindShopNodeService) {
		this.saasCertBindShopNodeService = saasCertBindShopNodeService;
	}

	@Operation(
			summary = "Shopex证书反查",
			description =
					"鉴权面：**公开端点**（`OperatorJwtAuthenticationFilter.shouldNotFilter` 与 "
							+ "`AdminAuthInterceptor` exclude 均显式豁免 `/api/third/saascert/cert/validate`）；"
							+ "`api.v1` 包不属 admin/front/openapi 分组，仅出现在默认规格 `/v3/api-docs`。"
							+ "**GET 与 POST 等价**（同一方法，`@RequestMapping(method={GET,POST})`）。"
							+ "**入参取 request 参数表全量**（query 或 form-urlencoded，**同名多值只取第一个**，"
							+ "无值键记空串）；**不读 JSON body**。"
							+ "**验签算法**：把除 `certi_ac` 外的**所有参数按键字典序排序后拼接其值**（不拼键名），"
							+ "末尾追加平台 `common.store-key`，取 **MD5 小写十六进制**；"
							+ "与传入 `certi_ac`（trim 后）**精确相等**才通过。"
							+ "**任何额外参数都会改变签名**；`certi_ac` 缺失/空白直接判失败。"
							+ "**应答恒 HTTP 200**，恒 3 键 {res,msg/info}：通过 res=succ、msg/info 空串；"
							+ "不通过 res=fail、msg=\"000001\"、info=\"You have the different ac!\"。"
							+ "副作用：无（纯计算，不读写库与缓存）。",
			operationId = "third.saascert.cert.validate",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "certi_ac", required = false,
						description = "待校验签名（**不参与自身拼接**；缺失/空白或不匹配 → res=fail）",
						example = "9c1f0e2a4b6d8f0a1c3e5b7d9f0a2c4e", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "node_id", required = false,
						description = "证书中心节点标识（**参与签名拼接的示例参数**；实际参与拼接的是全部非 certi_ac 参数）",
						example = "node-001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "**恒 HTTP 200**：验签通过 res=succ；不通过 res=fail（**不是 HTTP 错误**）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartySaasCertValidateAckDoc.class),
								examples = {
									@ExampleObject(
											name = "succ",
											value = "{\"res\":\"succ\",\"msg\":\"\",\"info\":\"\"}"),
									@ExampleObject(
											name = "fail",
											value = "{\"res\":\"fail\",\"msg\":\"000001\",\"info\":\"You have the different ac!\"}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），标准 ApiResult 固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartySaasCertServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@RequestMapping(
			value = "/third/saascert/cert/validate",
			method = {RequestMethod.GET, RequestMethod.POST},
			name = "Shopex证书反查")
	public ResponseEntity<Map<String, String>> certiValidate(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, String> postdata = flattenRequestParams(request);
		return ResponseEntity.ok(saasCertBindShopNodeService.certiValidate(postdata));
	}

	@RequestMapping(
			value = "/third/saascert/matrix/callback/{companyId}",
			method = {RequestMethod.GET, RequestMethod.POST},
			produces = MediaType.TEXT_PLAIN_VALUE,
			name = "矩阵绑定节点回打")
	public ResponseEntity<String> bindrelationCallback(
			@PathVariable("companyId") long companyId, HttpServletRequest request) {
		if (companyId <= 0L) {
			return ResponseEntity.ok("error");
		}
		Map<String, String> postdata = flattenRequestParams(request);
		String msg = saasCertBindShopNodeService.bindShopNode(companyId, postdata);
		return ResponseEntity.ok(msg == null ? "error" : msg);
	}

	private static Map<String, String> flattenRequestParams(HttpServletRequest request) {
		Map<String, String> out = new LinkedHashMap<>();
		request.getParameterMap().forEach((key, values) -> {
			if (values == null || values.length == 0) {
				out.put(key, "");
			} else {
				out.put(key, values[0]);
			}
		});
		return out;
	}
}
