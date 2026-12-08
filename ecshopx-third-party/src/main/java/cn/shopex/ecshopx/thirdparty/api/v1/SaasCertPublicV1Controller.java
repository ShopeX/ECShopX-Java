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

import cn.shopex.ecshopx.thirdparty.api.v1.doc.ThirdPartySaasCertParamTypeMismatch400Doc;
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

	@Operation(
			summary = "矩阵绑定节点回打",
			description =
					"鉴权面：**公开端点**（`OperatorJwtAuthenticationFilter.shouldNotFilter` 与 "
							+ "`AdminAuthInterceptor` exclude 均豁免 `/api/third/saascert/matrix/callback/**`）；"
							+ "`api.v1` 包不属任何 springdoc 分组，仅出现在默认规格 `/v3/api-docs`。"
							+ "**GET 与 POST 等价**（同一方法）。**入参取 request 参数表全量**"
							+ "（query 或 form-urlencoded，同名多值只取第一个，无值键记空串）；不读 JSON body。"
							+ "**companyId ≤ 0 → 直接返回文本 error**（不查库）。"
							+ "**验签密钥按公司取**：passport uid + companyId 组成 Redis 键 "
							+ "`prism:{sha1(uid_companyId_SaasCert)}` 中的 **token**（与证书反查用平台 store-key 不同）；"
							+ "算法同证书反查：除 certi_ac 外全部参数**按键字典序拼接其值**（不拼键名）+ token → MD5 小写。"
							+ "**签名缺失或不匹配 → 文本 sign error**。"
							+ "status=bind：若该公司同 node_type 已有 status=1 的绑定 → **返回 node_type is exists**"
							+ "（但仍**回填 Redis** SaasErpBind:{sha1(companyId)}，修复库有绑而缓存丢的情况）；"
							+ "否则按 (companyId,nodeId,nodeType) upsert shop_bind（status=1）并写 Redis → succ。"
							+ "status=unbind：按 (companyId,node_type) **物理删除** shop_bind 并删 Redis → succ。"
							+ "**其它 status（含缺失）也返回 succ，但不做任何写入**。"
							+ "**应答恒 HTTP 200 的 text/plain 纯文本**：succ / sign error / node_type is exists / error。"
							+ "**副作用**：写/删 shop_bind 与 Redis SaasErpBind 键；读取 prism 证书配置。",
			operationId = "third.saascert.matrix.callback",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, name = "companyId", required = true,
						description = "公司 ID（**long 绑定；≤0 直接返回 error**；非数字 → 真实 400 标准 ApiResult）",
						example = "38", schema = @Schema(type = "integer", format = "int64")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "certi_ac", required = false,
						description = "签名（**不参与自身拼接**；缺失/空白或不匹配 → 文本 sign error）",
						example = "9c1f0e2a4b6d8f0a1c3e5b7d9f0a2c4e", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "status", required = false,
						description = "动作（bind 绑定 / unbind 解绑；**其它值或缺失也回 succ 但不写库**）",
						example = "bind", schema = @Schema(type = "string", allowableValues = {"bind", "unbind"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "node_type", required = false,
						description = "节点类型（**占用判定与解绑删除的维度**；缺失只记 warn 日志，不拦截）",
						example = "erp", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "node_id", required = false,
						description = "节点 ID（bind 时写入 shop_bind.node_id 与 Redis SaasErpBind）",
						example = "node-001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "shop_name", required = false,
						description = "店铺名称（bind 时写入 shop_bind.name）",
						example = "南京西路店", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"**恒 HTTP 200，text/plain 纯文本**：succ（成功或无动作）/ sign error（验签失败）/ "
								+ "node_type is exists（该类型已被占用）/ error（companyId≤0 或服务返回 null）。",
				content =
						@Content(
								mediaType = "text/plain",
								schema = @Schema(
										type = "string",
										description = "回打明文",
										allowableValues = {"succ", "sign error", "node_type is exists", "error"}),
								examples = {
									@ExampleObject(name = "succ", value = "succ"),
									@ExampleObject(name = "sign-error", value = "sign error"),
									@ExampleObject(name = "occupied", value = "node_type is exists"),
									@ExampleObject(name = "bad-company", value = "error")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（标准 ApiResult）：路径变量 companyId 为 long 绑定，"
								+ "传非数字 → {code:400,msg:\"参数类型错误: companyId\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartySaasCertParamTypeMismatch400Doc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: companyId\"}"))),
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
			value = "/third/saascert/matrix/callback/{companyId}",
			method = {RequestMethod.GET, RequestMethod.POST},
			produces = MediaType.TEXT_PLAIN_VALUE,
			name = "矩阵绑定节点回打")
	public ResponseEntity<String> bindrelationCallback(
			@PathVariable("companyId") long companyId,
			@Parameter(hidden = true) HttpServletRequest request) {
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
