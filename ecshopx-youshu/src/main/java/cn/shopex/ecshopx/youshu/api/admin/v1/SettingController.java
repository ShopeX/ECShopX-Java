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

package cn.shopex.ecshopx.youshu.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.youshu.service.YoushuSettingSaveRequestMergeService;
import cn.shopex.ecshopx.youshu.service.YoushuSettingService;
import cn.shopex.ecshopx.youshu.api.admin.v1.doc.YoushuQuerySuccessEnvelopeDoc;
import cn.shopex.ecshopx.youshu.api.admin.v1.doc.YoushuQueryActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.youshu.api.admin.v1.doc.YoushuAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.youshu.api.admin.v1.doc.YoushuUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.youshu.api.admin.v1.doc.YoushuForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.youshu.api.admin.v1.doc.YoushuServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.MediaType;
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
@Tag(name = "管理端-腾讯有数", description = "腾讯有数数据分析配置（youshu）")
@RestController("youshuAdminV1Setting")
@RequestMapping("/api/v1/dataAnalysis/youshu")
public class SettingController {

	private final YoushuSettingSaveRequestMergeService mergeService;
	private final YoushuSettingService youshuSettingService;

	public SettingController(YoushuSettingSaveRequestMergeService mergeService,
			YoushuSettingService youshuSettingService) {
		this.mergeService = mergeService;
		this.youshuSettingService = youshuSettingService;
	}

	@Activated(routeAlias = "dataAnalysis.youshu.setting")
	@PostMapping(value = "/setting", name = "腾讯有数参数设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> save(HttpServletRequest request,
			@FlexibleBody(required = false) Map<String, Object> body) {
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
		Map<String, Object> merged = mergeService.merge(request, body);
		Map<String, Object> data = youshuSettingService.saveData(merged, companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "腾讯有数参数查询",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map/**空 Map**"
					+ "，或 company_id **非 Number**/≤0 → 真实 401 Dingo {data:{message:Unable to authenticate user."
					+ ",code:401001,status_code:401}}；类级 unauthorized=true 且 passMessage 缺省 false，「未登录」原文不透传；**"
					+ "字符串 company_id 也拒绝**）。无入参（query/body 均不读取）。只读无副作用；GET 不触发类级 @ShopLog。本租户 youshu_setting "
					+ "单行（LIMIT 1）：**无配置行 → HTTP 200 空响应体（byte[0]，Content-Type application/json，非 JSON）**；命中 → "
					+ "标准 ApiResult data 恒 11 键（id/company_id/merchant_id/app_id/app_secret/api_url/sandbox_app"
					+ "_id/sandbox_app_secret/sandbox_api_url/weapp_name/weapp_app_id；**两个 secret 明文透出**；create"
					+ "d_at/updated_at 不透出）。@Activated(dataAnalysis.youshu.query) 失败 → HTTP 200 + data.status_c"
					+ "ode=500 + data.code（400500/400002/42014）。",
			operationId = "dataAnalysis.youshu.query")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。命中：标准 ApiResult code=200、msg=success，data 恒 11 键。**无配置行：空响应体（byte[0]，非 JSON）**。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													YoushuQuerySuccessEnvelopeDoc.class,
													YoushuQueryActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中配置行（11 键；secret 明文）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"merchant_id\":\""
					+ "10001\",\"app_id\":\"youshu_app_id\",\"app_secret\":\"youshu_app_secret\",\"api_url\":\""
					+ "https://api.youshu.example.com\",\"sandbox_app_id\":\"sandbox_app_id\",\"sandbox_app_sec"
					+ "ret\":\"sandbox_app_secret\",\"sandbox_api_url\":\"https://sandbox.youshu.example.com\","
					+ "\"weapp_name\":\"示例小程序\",\"weapp_app_id\":\"wx1234567890abcdef\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无配置行（空响应体 byte[0]，本示例仅示意，无 JSON）",
											value = ""),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【dataAnalysis.youshu.query】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code）；方法内 JWT 非 Map/空 Map 或 company_id 非 Number/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（unauthorized=true，原文不透传）。",
				content = {
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = YoushuAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-interceptor",
												summary = "AdminAuth 拦截器（无 code 键）",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}")),
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = YoushuUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-method",
												summary = "方法内 JWT/company_id 缺陷（code 401001）",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))
						}),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = YoushuForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = YoushuServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "dataAnalysis.youshu.query")
	@GetMapping(value = "/query", name = "腾讯有数参数查询")
	public ResponseEntity<?> query(@Parameter(hidden = true) HttpServletRequest request) {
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
		Map<String, Object> row = youshuSettingService.getInfo(companyId);
		if (row == null) {
			return ResponseEntity.ok()
					.contentType(MediaType.APPLICATION_JSON)
					.body(new byte[0]);
		}
		return ResponseEntity.ok(ApiResult.ok(row));
	}
}
