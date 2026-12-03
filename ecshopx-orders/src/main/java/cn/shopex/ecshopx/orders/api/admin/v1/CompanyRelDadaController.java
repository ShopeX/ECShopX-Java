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
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyDadaCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyDadaCreateBodyDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyDadaCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyDadaInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCompanyDadaInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.orders.service.companyreldada.CompanyRelDadaAdminCreateService;
import cn.shopex.ecshopx.orders.service.companyreldada.CompanyRelDadaAdminInfoService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "管理端-达达同城配", description = "公司级达达同城配配置（创建/信息）；admin JWT（@AdminAuth，Operator JWT company_id）")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("ordersAdminV1CompanyRelDada")
@RequestMapping("/api/v1/company/dada")
public class CompanyRelDadaController {

	private final CompanyRelDadaAdminCreateService companyRelDadaAdminCreateService;
	private final CompanyRelDadaAdminInfoService companyRelDadaAdminInfoService;

	public CompanyRelDadaController(
			CompanyRelDadaAdminCreateService companyRelDadaAdminCreateService,
			CompanyRelDadaAdminInfoService companyRelDadaAdminInfoService) {
		this.companyRelDadaAdminCreateService = companyRelDadaAdminCreateService;
		this.companyRelDadaAdminInfoService = companyRelDadaAdminInfoService;
	}

	@Operation(
			summary = "创建达达同城配",
			operationId = "company.dada.create",
			description =
					"admin JWT（@AdminAuth 拦截器；方法内仅读 Operator JWT company_id，缺失/非法 → UnauthorizedException(\"未登录\")，"
							+ "unauthorized=true → 包装 401）。入参双通道：query/form 全量合并 + JSON body 覆盖（**body 优先**）；数组值取首元素。"
							+ "按 company_id **upsert** company_rel_dada（@Transactional；无行 INSERT，有行 UPDATE，0 行 → 嵌入 422「未查询到更新数据」）。"
							+ "status=false 且 is_open=true 且（无行 || 行 source_id 空白 || mobile 与 email 均变更）→ 达达商户注册："
							+ "缺省 NoOp（ecshopx.thirdparty.dada.http-enabled=false，原样保留既有 source_id，不发 HTTP）；"
							+ "启用时 POST {host}/merchantApi/merchant/add（MD5 大写签名），返回 result 作为新 source_id，失败 → 嵌入 422。"
							+ "布尔等价字段（status/freight_type/is_open）仅接受 JSON 布尔/0/1/\"0\"/\"1\"，**字符串 \"true\"/\"false\" 拒绝**。"
							+ "副作用：INSERT/UPDATE + 条件第三方达达 API + @ShopLog 非 GET 操作员日志。"
							+ "失败语义：类级 badRequest=DINGO_422 → 校验 BadRequestException 与业务 ResourceException 均 HTTP 200 嵌入 422；"
							+ "@Activated(company.dada.create) 失败 → HTTP 200 {data:{message,status_code:500,code}}。无真实 400/422。",
			requestBody =
					@RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = OrdersCompanyDadaCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "首次开通（status=0 未开通过 + is_open=1，可触发自动注册）",
															value =
																	"{\"status\":0,\"mobile\":\"13800000000\",\"city_name\":\"上海市\","
																			+ "\"enterprise_name\":\"示例企业有限公司\",\"enterprise_address\":\"示例路 1 号\","
																			+ "\"contact_name\":\"张三\",\"contact_phone\":\"13900000000\","
																			+ "\"email\":\"shop@example.com\",\"freight_type\":0,\"is_open\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"三形态：① 成功标准 ApiResult（data=company_rel_dada 行，恒 15 键；freight_type/status/is_open 布尔；created/updated Unix 秒）；"
								+ "② 业务失败 Dingo 嵌入 422（必填/格式/长度校验文案 + 未查询到更新数据 + 达达注册链路文案，见 examples）；"
								+ "③ @Activated 激活/菜单权限失败（status_code=500 + code 400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCompanyDadaCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													OrdersCompanyDadaCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建/更新成功（恒 15 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"source_id\":\"1239307635\",\"enterprise_name\":\"示例企业有限公司\","
															+ "\"enterprise_address\":\"示例路 1 号\",\"mobile\":\"13800000000\","
															+ "\"city_name\":\"上海市\",\"contact_name\":\"张三\",\"contact_phone\":\"13900000000\","
															+ "\"email\":\"shop@example.com\",\"freight_type\":false,"
															+ "\"created\":1700000000,\"updated\":1700000000,\"status\":false,\"is_open\":true}}"),
									@ExampleObject(
											name = "fail-status-missing",
											summary = "开通状态缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"开通状态必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-bool-type",
											summary = "布尔等价字段传字符串 \"true\"（嵌入 422）",
											value = "{\"data\":{\"message\":\"开通状态参数类型错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号格式错（嵌入 422）",
											value = "{\"data\":{\"message\":\"请输入正确的手机号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-source-id",
											summary = "status=true 未带 source_id（嵌入 422）",
											value = "{\"data\":{\"message\":\"达达商户ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-update",
											summary = "UPDATE 0 行（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-dada",
											summary = "达达注册失败（http-enabled=true；code=-1 时 msg 为达达 status 动态文案，嵌入 422）",
											value = "{\"data\":{\"message\":\"达达商户注册失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【company.dada.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 缺失或非数字 "
								+ "抛 UnauthorizedException(\"未登录\")，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/第三方运行时异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "company.dada.create")
	@PostMapping(value = "/create", name = "创建达达同城配", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> createCompanyRelDada(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> data = companyRelDadaAdminCreateService.createCompanyRelDada(companyId, merged);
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

	@Operation(
			summary = "达达同城配信息",
			operationId = "company.dada.info",
			description =
					"admin JWT（@AdminAuth 拦截器；方法内仅读 Operator JWT company_id，缺失/非法 → UnauthorizedException(\"未登录\")，"
							+ "unauthorized=true → 包装 401）。无业务入参。**只读**：无 DB 写；GET 不触发 @ShopLog 操作员日志。"
							+ "行存在时返回 15 行键（**freight_type/status/is_open 为 \"1\"/\"0\" 字符串**，与 create 端点的布尔不同）；行不存在时无行键。"
							+ "city_list 恒在：Redis dada_city_list 缓存（TTL 86400s）→ 无行/source_id 空白时本地 classpath 字典 → "
							+ "否则达达 /api/cityCode/list（成功后回写缓存）；**链路任何异常 catch 降级**：city_list=[]、is_open=\"0\"、error_message=异常文案，"
							+ "仍为 HTTP 200 成功信封。business_list 恒在（静态 23 键类目字典）。"
							+ "副作用：Redis 读/条件写 + 条件第三方达达城市列表 API。"
							+ "本端点无 BadRequestException/ResourceException 逃逸 → **无嵌入 422**；失败仅 @Activated(company.dada.info)"
							+ "（HTTP 200 嵌入 500）、真实 401/403/500。无真实 400/422。")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"双形态：① 成功标准 ApiResult（data=行键条件 + city_list/business_list 恒在 + error_message 条件键；"
								+ "城市列表链路异常时降级为 city_list=[]、is_open=\"0\"、error_message，仍走此形态）；"
								+ "② @Activated 激活/菜单权限失败（status_code=500 + code 400500/400002/42014）。无嵌入 422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													OrdersCompanyDadaInfoSuccessEnvelopeDoc.class,
													OrdersCompanyDadaInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "行存在（15 行键 + 城市列表 + 类目字典；位值字符串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"source_id\":\"1239307635\",\"enterprise_name\":\"示例企业有限公司\","
															+ "\"enterprise_address\":\"示例路 1 号\",\"mobile\":\"13800000000\","
															+ "\"city_name\":\"上海市\",\"contact_name\":\"张三\",\"contact_phone\":\"13900000000\","
															+ "\"email\":\"shop@example.com\",\"freight_type\":\"0\","
															+ "\"created\":1700000000,\"updated\":1700000000,\"status\":\"0\",\"is_open\":\"1\","
															+ "\"city_list\":[{\"cityName\":\"上海\",\"cityCode\":\"021\"}],"
															+ "\"business_list\":{\"1\":\"食品小吃\",\"2\":\"饮料\",\"3\":\"鲜花绿植\","
															+ "\"8\":\"文印票务\",\"9\":\"便利店\",\"13\":\"水果生鲜\",\"19\":\"同城电商\","
															+ "\"20\":\"医药\",\"21\":\"蛋糕\",\"24\":\"酒品\",\"25\":\"小商品市场\","
															+ "\"26\":\"服装\",\"27\":\"汽修零配\",\"28\":\"数码家电\",\"29\":\"小龙虾\","
															+ "\"50\":\"个人\",\"51\":\"火锅\",\"53\":\"个护美妆\",\"55\":\"母婴\","
															+ "\"57\":\"家居家纺\",\"59\":\"手机\",\"61\":\"家装\",\"5\":\"其他\"}}}"),
									@ExampleObject(
											name = "success-degraded",
											summary = "城市列表链路异常降级（无行键；city_list=[]、is_open=\"0\"、error_message）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"city_list\":[],\"is_open\":\"0\","
															+ "\"error_message\":\"达达开放平台未配置 appKey 或 appSecret\","
															+ "\"business_list\":{\"1\":\"食品小吃\",\"2\":\"饮料\",\"3\":\"鲜花绿植\","
															+ "\"8\":\"文印票务\",\"9\":\"便利店\",\"13\":\"水果生鲜\",\"19\":\"同城电商\","
															+ "\"20\":\"医药\",\"21\":\"蛋糕\",\"24\":\"酒品\",\"25\":\"小商品市场\","
															+ "\"26\":\"服装\",\"27\":\"汽修零配\",\"28\":\"数码家电\",\"29\":\"小龙虾\","
															+ "\"50\":\"个人\",\"51\":\"火锅\",\"53\":\"个护美妆\",\"55\":\"母婴\","
															+ "\"57\":\"家居家纺\",\"59\":\"手机\",\"61\":\"家装\",\"5\":\"其他\"}}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【company.dada.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 Operator JWT 属性缺失/company_id 缺失或非数字 "
								+ "抛 UnauthorizedException(\"未登录\")，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；行查询 DB 异常（try 块外）未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "company.dada.info")
	@GetMapping(value = "/info", name = "达达同城配信息", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getCompanyRelDadaInfo(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromJwt(request);
		Map<String, Object> data = companyRelDadaAdminInfoService.getCompanyRelDadaInfo(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
