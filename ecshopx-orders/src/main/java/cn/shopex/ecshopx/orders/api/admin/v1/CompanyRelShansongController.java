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

import cn.shopex.ecshopx.common.annotation.Activated;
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
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyShansongInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyShansongInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyShansongSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyShansongSaveBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyShansongSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.companyrelshansong.CompanyRelShansongAdminSaveService;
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
@Tag(name = "管理端-公司闪送", description = "公司级闪送应用配置（信息/保存）；admin JWT（@AdminAuth，Operator JWT company_id）")
@RestController("ordersAdminV1CompanyRelShansong")
@RequestMapping("/api/v1/company/shansong")
public class CompanyRelShansongController {

	private final CompanyRelShansongAdminSaveService companyRelShansongAdminSaveService;

	public CompanyRelShansongController(CompanyRelShansongAdminSaveService companyRelShansongAdminSaveService) {
		this.companyRelShansongAdminSaveService = companyRelShansongAdminSaveService;
	}

	@Operation(
			summary = "保存闪送配置",
			description =
					"admin JWT（@AdminAuth 拦截器；方法内仅读 Operator JWT company_id，缺失/非法 → UnauthorizedException(\"未登录\")，"
							+ "unauthorized=true → 包装 401；POS JWT 不接受；company_id 无 ≤0 校验，可解析即通过）。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体 6 键全部必填：shop_id/client_id/app_secret（trim 存储；null/空白 → 422「商户ID必填」/「App-key必填」/「App-密钥必填」）、"
							+ "online/freight_type/is_open（布尔等价：JSON 布尔/数字 0/1/字符串 \"1\"/\"true\"/\"on\"/\"yes\"/\"0\"/\"false\"/\"off\"/\"no\"；"
							+ "缺失 → 422「是否上线必填」/「运费承担方必填」/「是否开启必填」；不可解析 → 对应类型错误）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 10 键 company_rel_shansong 行"
							+ "（**online/freight_type/is_open 为布尔**，无 business_list，与 GET 端点不同）。"
							+ "副作用（@Transactional）：按 company_id upsert company_rel_shansong（INSERT 或 dirty UPDATE）；"
							+ "UPDATE 0 行/重读 null → 嵌入 422「未查询到更新数据」；@ShopLog 非 GET 操作员日志（尽力而为）；无异步/第三方调用。"
							+ "@Activated(company.shansong.info.save) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "company.shansong.info.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "保存闪送配置请求体（6 键全部必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersCompanyShansongSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"shop_id\":\"10001\",\"client_id\":\"ss-app-key\",\"app_secret\":\"ss-app-secret\","
																			+ "\"online\":1,\"freight_type\":0,\"is_open\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 10 键闪送配置行（布尔三键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（商户ID必填 / App-key必填 / App-密钥必填 /"
								+ " 是否上线必填 / 运费承担方必填 / 是否开启必填 / 是否上线类型错误 / 运费承担方类型错误 / 是否开启参数类型错误 /"
								+ " 未查询到更新数据）。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCompanyShansongSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersCompanyShansongSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 10 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"shop_id\":\"10001\",\"client_id\":\"ss-app-key\",\"app_secret\":\"ss-app-secret\","
															+ "\"online\":true,\"freight_type\":false,\"is_open\":true,"
															+ "\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-shopid",
											summary = "商户ID必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"商户ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-online-type",
											summary = "是否上线类型错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"是否上线类型错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-update",
											summary = "未查询到更新数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【company.shansong.info.save】\","
															+ "\"status_code\":500,\"code\":400500}}")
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
	@Activated(routeAlias = "company.shansong.info.save")
	@PostMapping(value = "/info", name = "保存闪送配置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> saveInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> data = companyRelShansongAdminSaveService.saveInfo(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "闪送配置",
			operationId = "company.shansong.info.get",
			description =
					"admin JWT（@AdminAuth 拦截器；方法内仅读 Operator JWT company_id，缺失/非法 → UnauthorizedException(\"未登录\")，"
							+ "unauthorized=true → 包装 401；POS JWT 不接受；company_id 无 ≤0 校验，可解析即通过）。无业务入参。"
							+ "**只读**：SELECT company_rel_shansong LIMIT 1；无 DB 写/异步/第三方调用。"
							+ "行存在时返回 10 行键 + business_list（**online/is_open 为 \"1\"/\"0\" 字符串**，freight_type 保持布尔）；"
							+ "行不存在时仅 business_list（静态 11 键类目字典）。"
							+ "本端点无 BadRequestException/ResourceException 逃逸 → **无嵌入 422**；失败仅 @Activated(company.shansong.info.get)"
							+ "（HTTP 200 嵌入 500）、真实 401/403/500。无真实 400/422。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；行存在时 data 11 键（10 行键 + business_list），"
								+ "行不存在时 data 仅 business_list。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCompanyShansongInfoSuccessEnvelopeDoc.class,
													OrdersCompanyShansongInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "配置行存在（data 11 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"shop_id\":\"10001\",\"client_id\":\"ss-app-key\",\"app_secret\":\"ss-app-secret\","
															+ "\"online\":\"1\",\"freight_type\":false,\"is_open\":\"1\","
															+ "\"created\":1700000000,\"updated\":1700000000,"
															+ "\"business_list\":{\"1\":\"文件\",\"3\":\"数码\",\"5\":\"蛋糕\",\"6\":\"餐饮\","
															+ "\"7\":\"鲜花\",\"9\":\"汽配\",\"10\":\"其他\",\"12\":\"母婴\","
															+ "\"13\":\"医药健康\",\"15\":\"商超\",\"16\":\"水果\"}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未保存过配置（data 仅 business_list）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"business_list\":{\"1\":\"文件\","
															+ "\"3\":\"数码\",\"5\":\"蛋糕\",\"6\":\"餐饮\",\"7\":\"鲜花\",\"9\":\"汽配\","
															+ "\"10\":\"其他\",\"12\":\"母婴\",\"13\":\"医药健康\",\"15\":\"商超\",\"16\":\"水果\"}}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【company.shansong.info.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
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
	@Activated(routeAlias = "company.shansong.info.get")
	@GetMapping(value = "/info", name = "闪送配置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getInfo(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> data = companyRelShansongAdminSaveService.getInfo(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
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
