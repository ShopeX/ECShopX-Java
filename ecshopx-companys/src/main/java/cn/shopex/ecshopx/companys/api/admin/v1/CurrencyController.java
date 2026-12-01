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

package cn.shopex.ecshopx.companys.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.domain.CurrencyExchangeRate;
import cn.shopex.ecshopx.companys.service.currency.CompanyDefaultCurrencyService;
import cn.shopex.ecshopx.companys.service.currency.CurrencyExchangeRateCreateService;
import cn.shopex.ecshopx.companys.service.currency.CurrencyExchangeRateDeleteService;
import cn.shopex.ecshopx.companys.service.currency.CurrencyExchangeRateGetInfoService;
import cn.shopex.ecshopx.companys.service.currency.CurrencyExchangeRateListService;
import cn.shopex.ecshopx.companys.service.currency.CurrencyExchangeRateSetDefaultService;
import cn.shopex.ecshopx.companys.service.currency.CurrencyExchangeRateUpdateService;
import cn.shopex.ecshopx.companys.service.currency.CurrencyOptionsService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCurrencyCreateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCurrencyCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCurrencyDefaultGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCurrencyDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCurrencyDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCurrencyListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCurrencyOptionsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCurrencySetDefaultSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCurrencyUpdateBodyDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysCurrencyUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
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
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Companys 货币汇率（管理端）", description = "货币的增删改查、默认货币设置与可选货币列表")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RestController("companysAdminV1Currency")
@RequestMapping("/api/v1")
public class CurrencyController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private static final String[] CURRENCY_WRITE_PARAM_KEYS =
			{"currency", "title", "symbol", "rate", "is_default", "use_platform"};

	private final CurrencyExchangeRateCreateService currencyExchangeRateCreateService;
	private final CurrencyExchangeRateUpdateService currencyExchangeRateUpdateService;
	private final CurrencyExchangeRateSetDefaultService currencyExchangeRateSetDefaultService;
	private final CurrencyExchangeRateListService currencyExchangeRateListService;
	private final CurrencyExchangeRateGetInfoService currencyExchangeRateGetInfoService;
	private final CurrencyExchangeRateDeleteService currencyExchangeRateDeleteService;
	private final CompanyDefaultCurrencyService companyDefaultCurrencyService;
	private final CurrencyOptionsService currencyOptionsService;

	public CurrencyController(
			CurrencyExchangeRateCreateService currencyExchangeRateCreateService,
			CurrencyExchangeRateUpdateService currencyExchangeRateUpdateService,
			CurrencyExchangeRateSetDefaultService currencyExchangeRateSetDefaultService,
			CurrencyExchangeRateListService currencyExchangeRateListService,
			CurrencyExchangeRateGetInfoService currencyExchangeRateGetInfoService,
			CurrencyExchangeRateDeleteService currencyExchangeRateDeleteService,
			CompanyDefaultCurrencyService companyDefaultCurrencyService,
			CurrencyOptionsService currencyOptionsService) {
		this.currencyExchangeRateCreateService = currencyExchangeRateCreateService;
		this.currencyExchangeRateUpdateService = currencyExchangeRateUpdateService;
		this.currencyExchangeRateSetDefaultService = currencyExchangeRateSetDefaultService;
		this.currencyExchangeRateListService = currencyExchangeRateListService;
		this.currencyExchangeRateGetInfoService = currencyExchangeRateGetInfoService;
		this.currencyExchangeRateDeleteService = currencyExchangeRateDeleteService;
		this.companyDefaultCurrencyService = companyDefaultCurrencyService;
		this.currencyOptionsService = currencyOptionsService;
	}

	@Operation(
			summary = "货币信息新增",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。@FlexibleBody required=true：JSON / form / multipart 均可，"
							+ "**仅 body，无 query 合并**；空体报「请求体不能为空」；JSON 语法错误 HTTP 500。"
							+ " 校验链（均 HTTP 200+422）：currency trim 非空（「货币代码必填」）→ 归一为大写 →"
							+ " 格式校验 2-5 位大写字母（「货币代码格式不正确」；ECX-11510 起手工录入，不再限预设白名单）"
							+ " → symbol 非空且长度 ≤5（「货币符号必填/不能超过 5 个字符」；字典命中时缺省自动取字典符号）→"
							+ " rate 必填/数字/非 NaN/非 Infinity（「货币汇率必填/格式错误/无效/超出允许范围」）→"
							+ " 同公司同币种查重（「该币种已存在」）。"
							+ " title 长度 ≤20（「货币全称不能超过 20 个字符」；字典命中时缺省自动取字典全称，"
							+ "未命中需自行填写）、use_platform 非空才写（无枚举校验）；is_default 缺省 false"
							+ "（字符串 \"0\"→true），**不取消其他行默认标记**。"
							+ " 副作用：INSERT companys_currency_exchange_rate（唯一键冲突兜底「该币种已存在」；"
							+ "**无 @Transactional**，单行插入）。成功 data=新行 8 键（title 恒在可为 null，rate 整数输出）。",
			operationId = "currency.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "货币新增请求体（6 键；currency/symbol/rate 必填；仅 body 无 query 合并）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysCurrencyCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-usd",
															summary = "新增美元",
															value =
																	"{\"currency\":\"USD\",\"symbol\":\"$\",\"rate\":7.2345,\"title\":\"美国美元\",\"use_platform\":\"normal\",\"is_default\":false}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=新建货币 8 键；"
								+ "业务失败也走 HTTP 200：data.status_code=422（请求体不能为空 / 货币代码必填 /"
								+ " 货币代码格式不正确 / 货币符号必填 / 货币符号不能超过 5 个字符 / 货币全称不能超过 20 个字符 /"
								+ " 货币汇率必填 / 货币汇率格式错误 / 货币汇率无效 /"
								+ " 货币汇率超出允许范围 / 该币种已存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysCurrencyCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（data 8 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":2,\"company_id\":1,"
															+ "\"currency\":\"USD\",\"title\":\"美国美元\",\"symbol\":\"$\","
															+ "\"rate\":7.2345,\"is_default\":false,\"use_platform\":\"normal\"}}"),
									@ExampleObject(
											name = "fail-invalid-code",
											summary = "currency 格式非法（非 2-5 位大写字母；HTTP 仍 200，data.status_code=422）",
											value =
													"{\"data\":{\"message\":\"货币代码格式不正确，需为 2-5 位大写字母\","
															+ "\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "同公司同币种已存在",
											value = "{\"data\":{\"message\":\"该币种已存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-rate",
											summary = "rate 非数字",
											value = "{\"data\":{\"message\":\"货币汇率格式错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【currency.create】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如 JSON body 语法错误（required=true 抛出）、数据库不可用）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "currency.create")
	@PostMapping(value = "/currency", name = "货币信息新增")
	public ResponseEntity<ApiResult<Map<String, Object>>> createData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
			@FlexibleBody Map<String, Object> body) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data = currencyExchangeRateCreateService.create(body == null ? Map.of() : body, companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long readCompanyIdFromOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		Object v = ud.get("company_id");
		if (v == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
			if (id <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
	}

	@Operation(
			summary = "删除货币",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。路径 id：trim 解析 Long 且 >0；空白/非数字/≤0/查无（含跨公司）/删除 0 行均报"
							+ "「删除的数据不存在」（HTTP 200+422，**不幂等**）。**默认货币（is_default=true）报"
							+ "「默认货币，不可删除」**。"
							+ " 副作用（@Transactional）：DELETE companys_currency_exchange_rate 单行（按 company_id+id）。"
							+ "成功 data={status:true}。",
			operationId = "currency.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（删除的数据不存在 / 默认货币，不可删除）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysCurrencyDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data 恒 {status:true}）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id 非法/查无/跨公司（HTTP 仍 200，data.status_code=422；不幂等）",
											value = "{\"data\":{\"message\":\"删除的数据不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-default",
											summary = "默认货币不可删除",
											value = "{\"data\":{\"message\":\"默认货币，不可删除\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【currency.delete】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用，事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "currency.delete")
	@DeleteMapping(value = "/currency/{id}", name = "删除货币")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "货币记录 id（trim 解析 Long 且 >0；空白/非数字/≤0/查无报「删除的数据不存在」；默认货币报「默认货币，不可删除」，均 HTTP 200+422）",
					required = true,
					example = "2")
			@PathVariable("id") String id) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		currencyExchangeRateDeleteService.deleteData(companyId, id);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "更新货币",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。路径 id trim 空报「id不能为空」（HTTP 200+422）；非数字 → 查询条件 1=0 →"
							+ "「未查询到更新数据」（不校验 >0，负数同样查无）。"
							+ " 双通道：6 键白名单（currency/symbol/rate/title/use_platform/is_default），"
							+ "**query 参数非 null 优先（含空串），否则取 body**。"
							+ " currency/symbol/rate 必填（「货币代码必填/货币符号必填/货币汇率必填」）；currency 归一为大写并做"
							+ " 2-5 位格式校验（「货币代码格式不正确」）、symbol ≤5（「货币符号不能超过 5 个字符」，"
							+ "字典命中可缺省自动补全）；rate 数字/NaN/Infinity"
							+ " 校验同新增；**currency 无白名单、不查重**（与新增不同，任意非空值直写）。"
							+ " title/use_platform trim 非空才覆盖；is_default 键出现即处理（\"0\"→true）。"
							+ " 副作用：按 company_id+id 主键定位 UPDATE 单行（**无 @Transactional**）。"
							+ "成功 **data 为数组**（恒 1 元素，更新后行 8 键，title 恒在）。",
			operationId = "currency.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新货币请求体（6 键；currency/symbol/rate 必填；query 同名键优先于 body）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CompanysCurrencyUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-usd",
															summary = "更新美元汇率",
															value =
																	"{\"currency\":\"USD\",\"symbol\":\"$\",\"rate\":7.2345,\"title\":\"美国美元\",\"use_platform\":\"normal\",\"is_default\":false}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=[更新后行 8 键]（数组恒 1 元素）；"
								+ "业务失败也走 HTTP 200：data.status_code=422（id不能为空 / 货币代码必填 / 货币代码格式不正确 / 货币符号必填 /"
								+ " 货币汇率必填 / 货币汇率格式错误 / 货币汇率无效 / 货币汇率超出允许范围 / 未查询到更新数据）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysCurrencyUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 数组 1 元素 × 8 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"id\":2,\"company_id\":1,"
															+ "\"currency\":\"USD\",\"title\":\"美国美元\",\"symbol\":\"$\","
															+ "\"rate\":7.2345,\"is_default\":false,\"use_platform\":\"normal\"}]}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id 非数字/查无（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-currency",
											summary = "currency 缺失/空白",
											value = "{\"data\":{\"message\":\"货币代码必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【currency.update】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如改币种撞唯一键 DataIntegrityViolation 未捕获、数据库不可用）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "currency.update")
	@PutMapping(value = "/currency/{id}", name = "更新货币")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> updateData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "货币记录 id（trim 空报「id不能为空」；非数字/查无报「未查询到更新数据」，均 HTTP 200+422）",
					required = true,
					example = "2")
			@PathVariable("id") String id,
			@Parameter(hidden = true)
			@FlexibleBody(required = false) Map<String, Object> body) {
		String t = id == null ? "" : id.trim();
		if (t.isEmpty()) {
			throw new BadRequestException("id不能为空");
		}
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> merged = mergeCurrencyWriteParams(request, body);
		List<Map<String, Object>> out = currencyExchangeRateUpdateService.updateData(companyId, t, merged);
		return ResponseEntity.ok(ApiResult.ok(out));
	}

	private static LinkedHashMap<String, Object> mergeCurrencyWriteParams(
			HttpServletRequest request, Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		for (String k : CURRENCY_WRITE_PARAM_KEYS) {
			if (request.getParameter(k) != null) {
				merged.put(k, request.getParameter(k));
			} else if (body != null && body.containsKey(k)) {
				merged.put(k, body.get(k));
			}
		}
		return merged;
	}

	/**
	 * 列表同时注册 {@code /currency} 与 {@code /currency/}（含尾部斜杠）；详情为 {@code /currency/{id:.+}}（至少一段路径）。
	 * 空或非法 id 在详情 Service 中返回空数组，避免与列表路径误匹配。
	 */
	@Operation(
			summary = "获取货币列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。路径同时注册 /currency 与 /currency/（尾斜杠等价）。"
							+ " 过滤：currency trim 非空精确匹配；title trim 非空 LIKE（**未转义 % _ \\**）；"
							+ "is_default trim 后 \"1\"/\"true\"（忽略大小写）→true、\"false\"→false、"
							+ "空串/\"0\"/其他值**不过滤**。"
							+ " 排序 currency 升序；**固定第 1 页、每页 100 条（无分页参数）**，total_count 为全量匹配数。"
							+ " 行 8 键（toCurResponseMap putIfNonNull：null 值键省略；title 缺失补 null 恒在；"
							+ "rate 整数值输出整数）。副作用：无（只读）。无业务失败分支。",
			operationId = "currency.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data={total_count,list:[8 键行]}；无匹配 list=[]。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysCurrencyListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "货币列表（行 8 键全量，rate 整数输出）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":3,\"list\":[{"
															+ "\"id\":1,\"company_id\":1,\"currency\":\"CNY\",\"title\":\"中国人民币\","
															+ "\"symbol\":\"￥\",\"rate\":1,\"is_default\":true,"
															+ "\"use_platform\":\"normal\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【currency.list】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "currency.list")
	@GetMapping(
			value = {"/currency", "/currency/"},
			produces = MediaType.APPLICATION_JSON_VALUE,
			name = "获取货币列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDataList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "货币英文缩写（trim 非空精确匹配，如 CNY/USD）", example = "CNY")
			@RequestParam(value = "currency", required = false) String currency,
			@Parameter(description = "货币描述模糊搜索（trim 非空 LIKE %title%，% _ \\ 未转义）", example = "人民币")
			@RequestParam(value = "title", required = false) String title,
			@Parameter(
					description = "默认货币过滤（\"1\"/\"true\"→仅默认；\"false\"→仅非默认（忽略大小写）；空串/\"0\"/其他值不过滤）",
					example = "1")
			@RequestParam(value = "is_default", required = false) String is_default) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Map<String, Object> data =
				currencyExchangeRateListService.getDataList(companyId, currency, title, is_default);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取货币详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。路径 {id:.+}（至少一段，避免与列表路径误匹配）：trim 解析 Long 且 >0；"
							+ "**空白/非数字/≤0/查无（含跨公司）→ HTTP 200 成功信封 data=[]（不报错）**。"
							+ " 命中：data=货币行 8 键（rate 整数值输出整数）。按 company_id+id 定位。"
							+ " 副作用：无（只读）。无业务失败分支。",
			operationId = "currency.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。ApiResult code=200、msg=success、data=货币 8 键；id 非法/查无时 data=[]（同为成功信封）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysCurrencyDetailSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "货币详情（8 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":2,\"company_id\":1,"
															+ "\"currency\":\"USD\",\"title\":\"美国美元\",\"symbol\":\"$\","
															+ "\"rate\":7.2345,\"is_default\":false,\"use_platform\":\"normal\"}}"),
									@ExampleObject(
											name = "success-not-found",
											summary = "id 非法/查无/跨公司（HTTP 200 成功信封，data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【currency.info】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "currency.info")
	@GetMapping(value = "/currency/{id:.+}", produces = MediaType.APPLICATION_JSON_VALUE, name = "获取货币详情")
	public ResponseEntity<ApiResult<Object>> getDataInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "货币记录 id（trim 解析 Long 且 >0；空白/非数字/≤0/查无返回 HTTP 200 data=[]，不报错）",
					required = true,
					example = "2")
			@PathVariable("id") String id) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		Object payload = currencyExchangeRateGetInfoService.getDataInfo(companyId, id);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "设置默认货币",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。路径 id trim 空报「id不能为空」（HTTP 200+422）；"
							+ "非数字 → 查询条件 1=0 →「货币信息有误」；查无同样报「货币信息有误」。"
							+ " **定位查询仅按 id，不校验公司归属**（跨公司 id 也能命中并继续）。"
							+ " 副作用（@Transactional）：先 UPDATE 本公司全部货币行 is_default=false，"
							+ "再置目标行 is_default=true（**目标行属他公司时：本公司默认被清空而默认落在他公司行**，代码现状如实说明）。"
							+ " 成功 data={status:true}。",
			operationId = "currency.set.default")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（id不能为空 / 货币信息有误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysCurrencySetDefaultSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（data 恒 {status:true}）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id 非数字/查无（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"货币信息有误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-empty-id",
											summary = "id 空白",
											value = "{\"data\":{\"message\":\"id不能为空\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【currency.set.default】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用，事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "currency.set.default")
	@PutMapping(value = "/currencySetDefault/{id}", name = "设置默认货币")
	public ResponseEntity<ApiResult<Map<String, Object>>> setDefaultCurrency(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
					description = "货币记录 id（trim 空报「id不能为空」；非数字/查无报「货币信息有误」；定位不校验公司归属）",
					required = true,
					example = "2")
			@PathVariable("id") String id) {
		String t = id == null ? "" : id.trim();
		if (t.isEmpty()) {
			throw new BadRequestException("id不能为空");
		}
		long companyId = readCompanyIdFromOperatorJwt(request);
		currencyExchangeRateSetDefaultService.setDefaultCurrency(companyId, t);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "获取默认货币配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 异常经 unauthorized=true"
							+ " 包装为 401001）。无显式入参。按 company_id + is_default=true LIMIT 1 查询。"
							+ " **读接口有初始化副作用**：无默认行时自动 INSERT CNY/中国人民币/￥/rate=1/is_default=true"
							+ "（use_platform 默认 normal）后重查；重查仍空报「默认货币初始化失败」（HTTP 200+422）。"
							+ " data=默认货币行 8 键上限（putIfNonNull：**null 值键省略，title 无补 null**，与列表/新增不同；"
							+ "rate 整数值输出整数）。",
			operationId = "currency.get.default")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=默认货币 8 键上限；"
								+ "业务失败也走 HTTP 200：data.status_code=422（默认货币初始化失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysCurrencyDefaultGetSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "默认货币（自动初始化 CNY 行，8 键全量，rate 整数）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"currency\":\"CNY\",\"title\":\"中国人民币\",\"symbol\":\"￥\","
															+ "\"rate\":1,\"is_default\":true,\"use_platform\":\"normal\"}}"),
									@ExampleObject(
											name = "fail-init",
											summary = "初始化后重查仍空（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"默认货币初始化失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 异常经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案不透出）。",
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
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【currency.get.default】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（如数据库不可用）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "currency.get.default")
	@GetMapping(value = "/currencyGetDefault", name = "获取默认货币配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDefaultCurrency(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwt(request);
		CurrencyExchangeRate row = companyDefaultCurrencyService.getCur(companyId);
		Map<String, Object> data = companyDefaultCurrencyService.toCurResponseMap(row);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取币种字典（候选清单 + 元数据）",
			description =
					"鉴权面 admin：AdminAuth 拦截器（本方法**不读 Operator JWT**，无 company_id 校验）。无显式入参。"
							+ " data={list:[币种行 5 键 currency/title/label/symbol/decimals]}，恒 8 条固定顺序"
							+ "（CNY/HKD/USD/TWD/JPY/RUB/EGP/KRW）。"
							+ " 用途（ECX-11510）：管理端币种代码“可选可输”，选中字典代码时自动带出全称与符号；"
							+ " decimals 为该币种金额小数位（JPY/KRW 为 0），供金额格式化参考。"
							+ " 字典未命中的代码仍可自由创建（需显式传全称与符号）。副作用：无。无业务失败分支。",
			operationId = "currency.options")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。ApiResult code=200、msg=success、data={list:[8 条币种字典行]}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysCurrencyOptionsSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "可选货币（7 条全量）",
												value =
														"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":["
																+ "{\"currency\":\"CNY\",\"title\":\"中国人民币\",\"label\":\"人民币\",\"symbol\":\"￥\"},"
																+ "{\"currency\":\"HKD\",\"title\":\"香港港币\",\"label\":\"港币\",\"symbol\":\"HK$\"},"
																+ "{\"currency\":\"USD\",\"title\":\"美国美元\",\"label\":\"美元\",\"symbol\":\"$\"},"
																+ "{\"currency\":\"TWD\",\"title\":\"台湾台币\",\"label\":\"台币\",\"symbol\":\"NT$\"},"
																+ "{\"currency\":\"JPY\",\"title\":\"日本日元\",\"label\":\"日元\",\"symbol\":\"¥\"},"
																+ "{\"currency\":\"RUB\",\"title\":\"俄罗斯卢布\",\"label\":\"卢布\",\"symbol\":\"₽\"},"
																+ "{\"currency\":\"EGP\",\"title\":\"埃及镑\",\"label\":\"埃及镑\",\"symbol\":\"E£\"}]}}"))),
		@ApiResponse(
				responseCode = "401",
				description = "鉴权失败（拦截器阶段）：401 Dingo 信封（本方法无控制器级 JWT 校验）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "auth-missing",
												summary = "缺失/非法 Authorization（拦截器 Dingo）",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
																+ " or an invalid authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。**与货币列表共用路由别名 currency.list**。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【currency.list】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → HTTP 500 ApiResult.fail(500, \"服务器内部错误\")"
								+ "（本方法为纯内存预置，正常不可达）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												summary = "未处理异常",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "currency.list")
	@GetMapping(value = "/currencyOptions", produces = MediaType.APPLICATION_JSON_VALUE, name = "获取币种字典")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCurrencyOptions() {
		return ResponseEntity.ok(ApiResult.ok(currencyOptionsService.getOptions()));
	}
}
