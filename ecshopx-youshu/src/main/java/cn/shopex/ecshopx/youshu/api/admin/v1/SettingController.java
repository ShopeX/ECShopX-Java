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
import cn.shopex.ecshopx.youshu.api.admin.v1.doc.YoushuSettingSaveBodyDoc;
import cn.shopex.ecshopx.youshu.api.admin.v1.doc.YoushuSettingSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.youshu.api.admin.v1.doc.YoushuSettingSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.youshu.api.admin.v1.doc.YoushuSettingSaveActivatedFailEnvelopeDoc;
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

	@Operation(
			summary = "腾讯有数参数设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map/空 Map，或 c"
					+ "ompany_id 非 Number/≤0 → 真实 401 Dingo {data:{message:Unable to authenticate user.,code:40"
					+ "1001,status_code:401}}；unauthorized=true，原文不透传）。@FlexibleBody(required=false) Map：**任何 C"
					+ "T** query/form 每键第一个值先入（不 trim），body 非 null 值逐 key 覆盖；非法 JSON body 不产生真实 400（→ null）。id "
					+ "blank（null/false/数值 0/空串・空白/\"0\"）→ **新增 insert（重复调用插多行）**；否则更新本租户 LIMIT 1 行（**id 值不参与定位"
					+ "**；无行 → 422「未查询到更新数据」）。9 个业务字段可选：非 null → toString+trim；缺失/null → **空串覆盖原值**。api_url/san"
					+ "dbox_api_url 非空白过 SSRF 守卫：仅 https://zhls.qq.com / https://test.zhls.qq.com（尾斜杠容忍；path/qu"
					+ "ery/fragment/userinfo/其他主机 → 422 固定文案；**原始输入落库**）。副作用：insert（created_at/updated_at=now）或"
					+ " updateById（updated_at=now）；POST 触发类级 @ShopLog。成功 data=落库后配置行恒 11 键（同查询端点，secret 明文回显）。@"
					+ "Activated(dataAnalysis.youshu.setting) 失败 → HTTP 200 + data.status_code=500 + data.code（"
					+ "400500/400002/42014）。",
			operationId = "dataAnalysis.youshu.setting",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "id + 9 个业务字段（全部可选；缺失/null 落库空串覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = YoushuSettingSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "youshu-setting-body",
															summary = "更新配置（id 非 blank）",
															value = "{\"id\":1,\"merchant_id\":\"10001\",\"app_id\":\"youshu_app_id\",\"app_secret\":\"youshu"
					+ "_app_secret\",\"api_url\":\"https://zhls.qq.com\",\"sandbox_app_id\":\"sandbox_app_id\","
					+ "\"sandbox_app_secret\":\"sandbox_app_secret\",\"sandbox_api_url\":\"https://test.zhls.qq"
					+ ".com\",\"weapp_name\":\"示例小程序\",\"weapp_app_id\":\"wx1234567890abcdef\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=落库后配置行恒 11 键。业务失败：data.status_code=422（未查询到更新数据 / 有数 API 地址仅允许 https://zhls.qq.com 或 https://test.zhls.qq.com）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													YoushuSettingSaveSuccessEnvelopeDoc.class,
													YoushuSettingSaveBizFailEnvelopeDoc.class,
													YoushuSettingSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（11 键回显；secret 明文）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"merchant_id\":\""
					+ "10001\",\"app_id\":\"youshu_app_id\",\"app_secret\":\"youshu_app_secret\",\"api_url\":\""
					+ "https://zhls.qq.com\",\"sandbox_app_id\":\"sandbox_app_id\",\"sandbox_app_secret\":\"san"
					+ "dbox_app_secret\",\"sandbox_api_url\":\"https://test.zhls.qq.com\",\"weapp_name\":\"示例小程"
					+ "序\",\"weapp_app_id\":\"wx1234567890abcdef\"}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "id 非 blank 且本租户无行（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-url",
											summary = "api_url/sandbox_api_url 守卫拒绝（嵌入 422）",
											value = "{\"data\":{\"message\":\"有数 API 地址仅允许 https://zhls.qq.com 或 https://test.zhls.qq.com\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【dataAnalysis.youshu.setting】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code）；方法内 JWT 非 Map/空 Map 或 company_id 非 Number/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@Activated(routeAlias = "dataAnalysis.youshu.setting")
	@PostMapping(value = "/setting", name = "腾讯有数参数设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> save(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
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
