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

package cn.shopex.ecshopx.orders.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.companys.service.setting.CompanyBaseSettingService;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersFapiaoGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersFapiaoSaveBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersFapiaoSaveSuccessEnvelopeDoc;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-发票配置", description = "公司级发票配置查询/保存（orders fapiao）；admin JWT（@AdminAuth，Operator JWT company_id）")
@RestController("ordersAdminV1Fapiao")
@RequestMapping("/api/v1/fapiao")
public class FapiaoController {

	private final CompanyBaseSettingService companyBaseSettingService;

	public FapiaoController(CompanyBaseSettingService companyBaseSettingService) {
		this.companyBaseSettingService = companyBaseSettingService;
	}

	@Operation(
			summary = "发票配置",
			operationId = "fapiao.getFapiaoset",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 仅 Operator JWT（readCompanyIdFromJwt：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "POS JWT 不接受；company_id 无 ≤0 校验；过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。**无显式入参**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为**存储 fapiao_config JSON 透传（键名运行时决定，通常对象）**："
							+ "setting 行缺失/fapiao_config 空白/解码失败/null 节点 → **[]**；"
							+ "消费侧证实键（HangxinFapiaoService）：username/user_name/platform_no/app_id、password/pass_word/passWord、"
							+ "key/des_key/secret_key/platform_key、url/endpoint/request_url、interface_create/interfaceCode/fpkj_code、"
							+ "interface_query/interface_query_code/fpcx_code、appId。"
							+ "**只读**：SELECT setting；无 DB 写/异步/第三方调用；GET 不触发 @ShopLog 操作员日志。"
							+ "本方法**无 @Activated**、无 BadRequest/Resource 路径 → 无嵌入 422/500 形态；失败仅真实 401/403/500。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为存储 fapiao_config JSON 透传（未配置/解码失败 → []）。"
								+ "本方法无业务失败形态（无 @Activated、无 BadRequest/Resource 路径）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = OrdersFapiaoGetSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置（证实键样例）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"username\":\"示例平台账号\",\"password\":\"示例密码\","
															+ "\"app_id\":\"示例appId\",\"key\":\"0123456789abcdef\",\"url\":\"https://example.com/einvoice\","
															+ "\"interface_create\":\"FPKJ\",\"interface_query\":\"FPCX\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未配置/空白/解码失败（data 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id 缺失或非数字 → UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/getFapiaoset", name = "发票配置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Object> getFapiaoset(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		Object payload = companyBaseSettingService.getFapiaoset(companyId);
		return ApiResult.ok(payload);
	}

	@Operation(
			summary = "保存发票配置",
			operationId = "fapiao.saveFapiaoset",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存发票配置请求体（整个 map 透传存储 fapiao_config；fapiao_switch 特殊解析；无必填键，空 map 为 no-op upsert）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersFapiaoSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"fapiao_switch\":1,\"username\":\"示例平台账号\",\"password\":\"示例密码\","
																			+ "\"app_id\":\"示例appId\",\"key\":\"0123456789abcdef\","
																			+ "\"url\":\"https://example.com/einvoice\",\"interface_create\":\"FPKJ\","
																			+ "\"interface_query\":\"FPCX\"}"))),
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 仅 Operator JWT（readCompanyIdFromJwt：属性缺失/company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，类级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "POS JWT 不接受；company_id 无 ≤0 校验；过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "**整个 merged map（非空时）序列化存入 fapiao_config 列**（键名运行时决定，客户端自定义；序列化失败 → 422「fapiao_config 格式错误」）；"
							+ "**fapiao_switch 特殊解析**入独立列（Number 取 intValue / 整数字符串；Boolean/其他类型/非数字 → 422「fapiao_switch 格式错误」；null 跳过）。"
							+ "无必填键（空 map 为 no-op upsert）。消费侧证实键（HangxinFapiaoService）：username/password/app_id/key/url/"
							+ "interface_create/interface_query 及各备选键（见 body schema）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 9 键 setting 行（upsert 后重读；"
							+ "fapiao_config 解码 Map 透传、withdraw_bank 移除 groupskf/pintuan、开关 null 归一 0）。"
							+ "副作用（@Transactional）：UPSERT setting（INSERT 或 UPDATE fapiao_config/fapiao_switch/updated）+ @ShopLog 非 GET 操作员日志；"
							+ "无异步/第三方调用。UPDATE 0 行/重读 null → 嵌入 422「未查询到更新数据」。"
							+ "本方法**无 @Activated**；业务失败均嵌入 422（HTTP 仍 200），另真实 401/403/500。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 9 键 setting 行。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code:422}}）：fapiao_config 格式错误 / fapiao_switch 格式错误 /"
								+ " 未查询到更新数据。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersFapiaoSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 9 键，fapiao_config 透传存储值）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"community_config\":null,"
															+ "\"withdraw_bank\":null,\"consumer_hotline\":\"\",\"customer_switch\":0,"
															+ "\"fapiao_config\":{\"fapiao_switch\":1,\"username\":\"示例平台账号\",\"password\":\"示例密码\","
															+ "\"app_id\":\"示例appId\",\"key\":\"0123456789abcdef\",\"url\":\"https://example.com/einvoice\","
															+ "\"interface_create\":\"FPKJ\",\"interface_query\":\"FPCX\"},\"fapiao_switch\":1,"
															+ "\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-switch",
											summary = "fapiao_switch 格式错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"fapiao_switch 格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-update",
											summary = "未查询到更新数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id 缺失或非数字 → UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													CompanysAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/saveFapiaoset", name = "保存发票配置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ApiResult<Map<String, Object>> saveFapiaoset(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> data = companyBaseSettingService.saveFapiaoset(companyId, merged);
		return ApiResult.ok(data);
	}

	private static long readCompanyIdFromJwt(HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwt = (Map<?, ?>) attr;
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		try {
			return Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
	}
}
