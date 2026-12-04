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

package cn.shopex.ecshopx.thirdparty.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartySaasCertAcceptBindSuccessEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartySaasCertApplyBindSuccessEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartySaasCertCertificateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartySaasCertIsBindSuccessEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.thirdparty.api.admin.v1.doc.ThirdPartyServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.thirdparty.service.saascert.SaasCertBindRelationReadService;
import cn.shopex.ecshopx.thirdparty.service.saascert.SaasCertCertificateReadService;
import cn.shopex.ecshopx.thirdparty.service.saascert.SaasCertErpBindReadService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-SaaS证书", description = "SaaS 证书/矩阵节点绑定（third-party saascert；各端点无 @Activated）")
@RestController("thirdPartySaasCertAdminV1")
@RequestMapping("/api/v1")
public class SaasCertAdminV1Controller {

	private final SaasCertErpBindReadService saasCertErpBindReadService;
	private final SaasCertCertificateReadService saasCertCertificateReadService;
	private final SaasCertBindRelationReadService saasCertBindRelationReadService;

	public SaasCertAdminV1Controller(
			SaasCertErpBindReadService saasCertErpBindReadService,
			SaasCertCertificateReadService saasCertCertificateReadService,
			SaasCertBindRelationReadService saasCertBindRelationReadService) {
		this.saasCertErpBindReadService = saasCertErpBindReadService;
		this.saasCertCertificateReadService = saasCertCertificateReadService;
		this.saasCertBindRelationReadService = saasCertBindRelationReadService;
	}

	@Operation(
			summary = "证书节点",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **真实 401 固定文案 code=401001**；≤0 不拦截）。**无 @Activated**。无 query/path/body 入参。sho"
					+ "pex_uid=CompanyPassportUidByCompanyIdPort（缺失→空串，trim）→ Redis prism:{sha1(uid_companyId_S"
					+ "aasCert)} 读 cert_id/node_id/token（缺失/非法 JSON → 空串默认）。data：cert_id/node_id/shopex_uid 恒有；"
					+ "**company_id 条件键（node_id 非空白才输出，String 型）**；**绝不输出 token**。**副作用（best-effort）**：node_id "
					+ "非空时回写 Redis prism:{sha1(node_id_SaasCert)}（cert_id/node_id/token/company_id 字符串 JSON，失败忽"
					+ "略）。成功为**裸 {data:...} 信封（无 code/msg）**。本端点无业务 422 分支。类级 @ShopLog。",
			operationId = "third.saascert.certificate")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：裸 {data}（cert_id/node_id/shopex_uid 恒有；node_id 非空白另有 String company_id；未配置全空"
						+ "串且无 company_id）。本端点无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartySaasCertCertificateSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
										name = "success",
										summary = "已配置（4 键，company_id 为 String）",
										value = "{\"data\":{\"cert_id\":\"cert-001\",\"node_id\":\"node-001\",\"company_id\":\"1\",\"shopex_uid\":\"10001\"}}"),
									@ExampleObject(
										name = "success-unconfigured",
										summary = "未配置（3 空串键，无 company_id）",
										value = "{\"data\":{\"cert_id\":\"\",\"node_id\":\"\",\"shopex_uid\":\"\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map / company_id 缺失或非数字 → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（「未登录」原文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThirdPartyAuthFailDingoEnvelopeDoc.class,
													ThirdPartyAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；主证书 Redis 读取异常未捕获走此形态（节点回写异常已忽略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/third/saascert/certificate", name = "证书节点")
	public ResponseEntity<Map<String, Object>> certificate(@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		Map<String, Object> data = saasCertCertificateReadService.buildCertificatePayload(companyId);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("data", data);
		return ResponseEntity.ok(body);
	}

	@Operation(
			summary = "删除证书节点信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **真实 401 固定文案 code=401001**；≤0 不拦截）。**无 @Activated**。无 query/path/body 入参。**G"
					+ "ET 写副作用**：Redis DEL prism:{sha1(passportUid_companyId_SaasCert)}（证书主键；passport uid 缺失 → "
					+ "空串参与哈希；**不删除节点镜像键** prism:{sha1(node_id_SaasCert)}；键不存在也成功）。成功为 **HTTP 200 空响应体**（Respon"
					+ "seEntity<Void> ok().build()，无 JSON）。类级 @ShopLog。",
			operationId = "third.saascert.delete.certificate")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
"HTTP 200 **空响应体**（无 JSON、无 data 信封）。删除幂等：键不存在同样 200 空体。本端点无业务 422 分支。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map / company_id 缺失或非数字 → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（「未登录」原文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThirdPartyAuthFailDingoEnvelopeDoc.class,
													ThirdPartyAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis DEL 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/third/saascert/delete/certificate", name = "删除证书节点信息")
	public ResponseEntity<Void> deleteCertificate(@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		saasCertCertificateReadService.deleteCertSetting(companyId);
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "申请绑定节点",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **真实 401 固定文案 code=401001**；≤0 不拦截）。**无 @Activated**。无 query/path/body 入参。证书来"
					+ "源：passport uid（CompanyPassportUidByCompanyIdPort，缺失→空串）→ Redis prism:{sha1(uid_companyId"
					+ "_SaasCert)} 读 cert_id/node_id/token（缺失/非法 JSON → 全空串）。生成矩阵申请绑定 URL：common.matrix-relatio"
					+ "n-url（缺省 https://iframe.shopex.cn/?）+ query certi_id/node_id/sess_id=md5(node_id)/certi_"
					+ "ac=md5(字典序值拼接+token)/**source=apply/bind_type=shopex**（与 accept 版差异）/api_url={certi-base"
					+ "-url}/api/thirdparty/saaserp/callback={certi-base-url}/api/third/saascert/matrix/callbac"
					+ "k/{company_id}（值 URL 编码，+→%20）。**副作用（best-effort）**：node_id 非空时回写 Redis prism:{sha1(node"
					+ "_id_SaasCert)}（cert_id/node_id/token/company_id JSON，失败忽略）。成功为**裸 {data:{url}} 信封（无 code"
					+ "/msg，恒 1 键；证书未配置也成功，参数空串）**。类级 @ShopLog。",
			operationId = "third.saascert.apply.bindrelation")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
"HTTP 200。成功：裸 {data:{url}}（恒 1 键；证书未配置时 URL 参数为空串仍 200）。本端点无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartySaasCertApplyBindSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "已配置证书（sess_id/certi_ac 为示例值真实 MD5）",
												value =
														"{\"data\":{\"url\":\"https://iframe.shopex.cn/?certi_id=cert-001&node_id=node-001&sess_i"
														+ "d=bff592972f6e688a5db9ca819d70355a&certi_ac=74e481c8f7754579c19797dad5901db9&source=appl"
														+ "y&bind_type=shopex&api_url=https%3A%2F%2Fcerti.example.com%2Fapi%2Fthirdparty%2Fsaaserp&"
														+ "callback=https%3A%2F%2Fcerti.example.com%2Fapi%2Fthird%2Fsaascert%2Fmatrix%2Fcallback%2F"
														+ "1\"}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map / company_id 缺失或非数字 → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（「未登录」原文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThirdPartyAuthFailDingoEnvelopeDoc.class,
													ThirdPartyAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；主证书 Redis 读取异常未捕获走此形态（节点回写异常已忽略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/third/saascert/apply/bindrelation", name = "申请绑定节点")
	public ResponseEntity<Map<String, Object>> applyBindRelation(@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		String url = saasCertBindRelationReadService.buildApplyBindRelationUrl(companyId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("url", url);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("data", data);
		return ResponseEntity.ok(body);
	}

	@Operation(
			summary = "查看绑定节点",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **真实 401 固定文案 code=401001**；≤0 不拦截）。**无 @Activated**（本 Controller 各端点均无菜单权限中间"
					+ "件）。无 query/path/body 入参。证书来源：passport uid（CompanyPassportUidByCompanyIdPort，缺失→空串）→ Redi"
					+ "s prism:{sha1(uid_companyId_SaasCert)} 读 cert_id/node_id/token（缺失/非法 JSON → 全空串）。生成矩阵接受绑"
					+ "定 URL：common.matrix-relation-url（缺省 https://iframe.shopex.cn/?）+ query certi_id/node_id/"
					+ "sess_id=md5(node_id)/certi_ac=md5(字典序值拼接+token)/source=accept/api_url={certi-base-url}/a"
					+ "pi/thirdparty/saaserp/callback={certi-base-url}/api/third/saascert/matrix/callback/{comp"
					+ "any_id}（值 URL 编码，+→%20）。**副作用（best-effort）**：node_id 非空时回写 Redis prism:{sha1(node_id_Saa"
					+ "sCert)}（cert_id/node_id/token/company_id JSON，失败忽略）。成功为**裸 {data:{url}} 信封（无 code/msg，恒 "
					+ "1 键；证书未配置也成功，参数空串）**。类级 @ShopLog。",
			operationId = "third.saascert.accept.bindrelation")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
"HTTP 200。成功：裸 {data:{url}}（恒 1 键；证书未配置时 URL 参数为空串仍 200）。本端点无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartySaasCertAcceptBindSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "已配置证书（sess_id/certi_ac 为示例值真实 MD5）",
												value =
														"{\"data\":{\"url\":\"https://iframe.shopex.cn/?certi_id=cert-001&node_id=node-001&sess_i"
														+ "d=bff592972f6e688a5db9ca819d70355a&certi_ac=74e481c8f7754579c19797dad5901db9&source=acce"
														+ "pt&api_url=https%3A%2F%2Fcerti.example.com%2Fapi%2Fthirdparty%2Fsaaserp&callback=https%3"
														+ "A%2F%2Fcerti.example.com%2Fapi%2Fthird%2Fsaascert%2Fmatrix%2Fcallback%2F1\"}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map / company_id 缺失或非数字 → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（「未登录」原文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThirdPartyAuthFailDingoEnvelopeDoc.class,
													ThirdPartyAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；主证书 Redis 读取异常未捕获走此形态（节点回写异常已忽略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/third/saascert/accept/bindrelation", name = "查看绑定节点")
	public ResponseEntity<Map<String, Object>> acceptBindRelation(@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		String url = saasCertBindRelationReadService.buildAcceptBindRelationUrl(companyId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("url", url);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("data", data);
		return ResponseEntity.ok(body);
	}

	@Operation(
			summary = "查看是否绑定了erp",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map、company_i"
					+ "d 缺失/非数字 → **真实 401 固定文案 code=401001**；≤0 → 判定恒 false）。**无 @Activated**。无 query/path/bod"
					+ "y 入参。判定（SaasCertErpBindReadService）：Redis SaasErpBind:{sha1(companyId)} 非空白 → true；缺失 → "
					+ "DB thirdparty_shop_bind（company_id+status=1+node_id 非空，ORDER BY updated DESC,id DESC LIM"
					+ "IT 1）命中 → true 并**回填 Redis（GET 写副作用）**；否则 false。成功为**裸 {data:{result}} 信封（无 code/msg，恒 1"
					+ " 键 Boolean）**。本端点无业务 422 分支。类级 @ShopLog。",
			operationId = "third.saascert.isbind")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
"HTTP 200。成功：裸 {data:{result}}（Boolean 恒 1 键）。本端点无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartySaasCertIsBindSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
										name = "success-bound",
										summary = "已绑定",
										value = "{\"data\":{\"result\":true}}"),
									@ExampleObject(
										name = "success-unbound",
										summary = "未绑定",
										value = "{\"data\":{\"result\":false}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map / company_id 缺失或非数字 → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（「未登录」原文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThirdPartyAuthFailDingoEnvelopeDoc.class,
													ThirdPartyAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis/DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThirdPartyServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/third/saascert/isbind", name = "查看是否绑定了erp")
	public ResponseEntity<Map<String, Object>> isBind(@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = readRequiredLong(ud, "company_id");
		boolean bound = saasCertErpBindReadService.isErpBound(companyId);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("result", bound);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("data", data);
		return ResponseEntity.ok(body);
	}

	private static long readRequiredLong(Map<?, ?> ud, String key) {
		Object v = ud.get(key);
		if (v == null) {
			throw new UnauthorizedException("未登录");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}
}
