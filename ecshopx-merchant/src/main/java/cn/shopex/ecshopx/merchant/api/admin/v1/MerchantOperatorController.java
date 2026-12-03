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

package cn.shopex.ecshopx.merchant.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.dispatch.MerchantResetPasswordNoticeDispatchPublisher;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantAuthFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantAuthForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantBizFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantOperatorListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantOperatorListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantOperatorResetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantOperatorResetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantOperatorSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantOperatorSaveBodyDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantOperatorSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.merchant.port.MerchantOperatorPasswordResetPort;
import cn.shopex.ecshopx.merchant.port.MerchantOperatorPasswordResetResult;
import cn.shopex.ecshopx.merchant.port.MerchantShopRoutePermissionPort;
import cn.shopex.ecshopx.merchant.port.OperatorAccountPasswordUpdatePort;
import cn.shopex.ecshopx.merchant.port.ShopOperatorCompanyActivation;
import cn.shopex.ecshopx.merchant.port.ShopOperatorDatapassApplyPort;
import cn.shopex.ecshopx.merchant.port.ShopOperatorLogsWrite;
import cn.shopex.ecshopx.merchant.service.MerchantDataMasking;
import cn.shopex.ecshopx.merchant.service.MerchantListParamValidator;
import cn.shopex.ecshopx.merchant.service.MerchantListRequestParamsResolver;
import cn.shopex.ecshopx.merchant.service.MerchantOperatorListParamValidator;
import cn.shopex.ecshopx.merchant.service.MerchantOperatorListQueryService;
import cn.shopex.ecshopx.merchant.web.MerchantDatapassBlockSupport;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO)
@Tag(name = "管理端-商户账号", description = "商户账号列表/修改密码/重置密码（merchant operator admin）")
@RestController("merchantAdminV1MerchantOperator")
@RequestMapping("/api/v1/merchant")
public class MerchantOperatorController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final ObjectMapper objectMapper;
	private final ShopOperatorCompanyActivation shopOperatorCompanyActivation;
	private final MerchantShopRoutePermissionPort merchantShopRoutePermissionPort;
	private final ShopOperatorDatapassApplyPort shopOperatorDatapassApplyPort;
	private final MerchantListRequestParamsResolver merchantListRequestParamsResolver;
	private final MerchantOperatorListParamValidator merchantOperatorListParamValidator;
	private final MerchantOperatorListQueryService merchantOperatorListQueryService;
	private final OperatorAccountPasswordUpdatePort operatorAccountPasswordUpdatePort;
	private final MerchantOperatorPasswordResetPort merchantOperatorPasswordResetPort;
	private final MerchantResetPasswordNoticeDispatchPublisher merchantResetPasswordNoticeDispatchPublisher;
	private final ShopOperatorLogsWrite shopOperatorLogsWrite;

	public MerchantOperatorController(
			ObjectMapper objectMapper,
			ShopOperatorCompanyActivation shopOperatorCompanyActivation,
			MerchantShopRoutePermissionPort merchantShopRoutePermissionPort,
			ShopOperatorDatapassApplyPort shopOperatorDatapassApplyPort,
			MerchantListRequestParamsResolver merchantListRequestParamsResolver,
			MerchantOperatorListParamValidator merchantOperatorListParamValidator,
			MerchantOperatorListQueryService merchantOperatorListQueryService,
			OperatorAccountPasswordUpdatePort operatorAccountPasswordUpdatePort,
			MerchantOperatorPasswordResetPort merchantOperatorPasswordResetPort,
			MerchantResetPasswordNoticeDispatchPublisher merchantResetPasswordNoticeDispatchPublisher,
			ShopOperatorLogsWrite shopOperatorLogsWrite) {
		this.objectMapper = objectMapper;
		this.shopOperatorCompanyActivation = shopOperatorCompanyActivation;
		this.merchantShopRoutePermissionPort = merchantShopRoutePermissionPort;
		this.shopOperatorDatapassApplyPort = shopOperatorDatapassApplyPort;
		this.merchantListRequestParamsResolver = merchantListRequestParamsResolver;
		this.merchantOperatorListParamValidator = merchantOperatorListParamValidator;
		this.merchantOperatorListQueryService = merchantOperatorListQueryService;
		this.operatorAccountPasswordUpdatePort = operatorAccountPasswordUpdatePort;
		this.merchantOperatorPasswordResetPort = merchantOperatorPasswordResetPort;
		this.merchantResetPasswordNoticeDispatchPublisher = merchantResetPasswordNoticeDispatchPublisher;
		this.shopOperatorLogsWrite = shopOperatorLogsWrite;
	}

	@Operation(
			summary = "商户账号列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "company_id 非数字 → NumberFormatException 未捕获 → 真实 500。"
							+ "**路由权限**（assertMerchantOperatorListAllowed）：source=salesperson_workwechat 豁免；check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免；"
							+ "其余按角色菜单别名校验，失败 → ForbiddenException「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "**入参全 query**（Accept-Language 头声明但未使用；语言取 country_code）：page 必填正整数、pageSize 必填 1～50（别名 page_size）；"
							+ "params 为 JSON 对象串（双重编码字符串解一层）——**独立通道，不与扁平 query 合并**（内层 params 键移除）；"
							+ "非对象 → 422「请求体须为JSON对象」；解析失败 → 422「请求体JSON格式错误」。"
							+ "筛选：mobile 加密后**精确匹配** operators.mobile、merchant_name 模糊 LIKE（转义 \\ % _）。"
							+ "**JWT 数据范围**：operator_type=merchant → 仅本商户（merchant_id>0 时；非数字 → 真实 500）；admin → 仅主账号（is_merchant_main=1）；"
							+ "其余 → 公司全部商户类型账号（SQL：merchant INNER JOIN operators，o.operator_type='merchant'；m.created DESC）。"
							+ "**@DataPass 敏感数据审计**：admin/商户主号/自配送员工豁免；其余账号 datapass 校验未通过 → request 属性 x-datapass-block=1，"
							+ "通过 → INSERT operator_data_pass_log（副作用）。datapass_block 回显优先级：query x-datapass-block → request 属性 →"
							+ " header X-Datapass-Block → 缺省 0；非 0/非空触发行内 mobile 一键脱敏。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键 total_count/list/datapass_block；"
							+ "行恒 6 键 operator_id/mobile（解密）/password（列原值透传）/merchant_name（可被 country_code 译文覆盖）/settled_type/is_merchant_main（归一化 0/1）。"
							+ "副作用：仅 datapass 审计日志（其余只读）。"
							+ "@Activated(merchant.operator.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.operator.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 total_count/list/datapass_block（行恒 6 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 您没有此操作的权限 /"
								+ " 帐号没有绑定角色，请联系管理员添加）、422（当前页数为大于0的整数 / 每页数量为1-50的整数 /"
								+ " 请求体须为JSON对象 / 请求体JSON格式错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantOperatorListSuccessEnvelopeDoc.class,
													MerchantBizFailEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantOperatorListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（行恒 6 键，datapass_block=0 未脱敏）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"operator_id\":1,"
															+ "\"mobile\":\"13800000000\",\"password\":\"\",\"merchant_name\":\"示例商户\","
															+ "\"settled_type\":\"enterprise\",\"is_merchant_main\":1}],\"datapass_block\":0}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 缺失/非正整数（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前页数为大于0的整数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pagesize",
											summary = "pageSize 缺失/超 1～50（嵌入 422）",
											value = "{\"data\":{\"message\":\"每页数量为1-50的整数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-route",
											summary = "路由权限不足（嵌入 403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.operator.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（未激活/路由权限）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id/merchant_id 非数字（NumberFormatException）、"
								+ "DB/多语言表异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = true,
			description = "页码（**必填**，正整数，多值取首；缺失/空白/非数字/<1 → 422「当前页数为大于0的整数」）",
			schema = @Schema(type = "integer", minimum = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
			description = "每页条数（**必填**，1～50，多值取首；优先于 page_size；缺失/非数字/<1/>50 → 422「每页数量为1-50的整数」）",
			schema = @Schema(type = "integer", minimum = "1", maximum = "50"), example = "10")
	@Parameter(in = ParameterIn.QUERY, name = "page_size", required = false,
			description = "每页条数别名（pageSize 缺失时生效；校验同 pageSize）",
			schema = @Schema(type = "integer", minimum = "1", maximum = "50"), example = "10")
	@Parameter(in = ParameterIn.QUERY, name = "params", required = false,
			description = "筛选参数 JSON 对象串（可选；双重编码字符串解一层；**独立通道，不与扁平 query 合并**，内层 params 键移除）；非对象 → 422「请求体须为JSON对象」；解析失败 → 422「请求体JSON格式错误」。内层可用键：page/pageSize/page_size/mobile/merchant_name/country_code",
			schema = @Schema(type = "string"),
			example = "{\"page\":1,\"pageSize\":10,\"merchant_name\":\"示例\"}")
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "账号手机号筛选（可选；trim 后加密**精确匹配** operators.mobile；空白忽略）",
			schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = ParameterIn.QUERY, name = "merchant_name", required = false,
			description = "商户名称筛选（可选；trim 后模糊 LIKE，转义 \\ % _；空白忽略）",
			schema = @Schema(type = "string"), example = "示例商户")
	@Parameter(in = ParameterIn.QUERY, name = "country_code", required = false,
			description = "语言标签（可选；trim；缺省/空白 → zh-CN；归一化后查多语言表，仅 merchant_name 可被译文覆盖）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "datapass 屏蔽标记回显（可选；原样字符串回显，优先级最高；非 0/非空触发 mobile 脱敏）",
			schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.HEADER, name = "X-Datapass-Block", required = false,
			description = "datapass 屏蔽标记回退通道（可选；trim 字符串；query x-datapass-block 与 request 属性均无时生效）",
			schema = @Schema(type = "string"), example = "0")
	@DataPass
	@Activated(routeAlias = "merchant.operator.list")
	@GetMapping(value = "/operator", name = "商户账号列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getOperatorList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @SuppressWarnings("unused") @RequestHeader(value = HttpHeaders.ACCEPT_LANGUAGE, required = false)
					String acceptLanguage)
			throws IOException {
		Object rawJwt = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		merchantShopRoutePermissionPort.assertMerchantOperatorListAllowed(user);
		shopOperatorDatapassApplyPort.apply(request, user, "merchant.operator.list");

		Map<String, Object> params = merchantListRequestParamsResolver.resolveToMapForOperator(request);
		merchantOperatorListParamValidator.validateFromMap(params);

		Object ccRaw = MerchantListParamValidator.scalarFrom(params.get("country_code"));
		String langTag = "zh-CN";
		if (ccRaw != null) {
			String t = ccRaw.toString().trim();
			if (StringUtils.hasText(t)) {
				langTag = t;
			}
		}

		Map<String, Object> body = merchantOperatorListQueryService.query(companyId, user, params, langTag);
		Object datapassEcho = MerchantDatapassBlockSupport.resolveEchoValue(request);
		body.put("datapass_block", datapassEcho);
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list = (List<Map<String, Object>>) body.get("list");
		MerchantDataMasking.applyOperatorMobileMaskIfNeeded(list, MerchantDatapassBlockSupport.shouldMask(datapassEcho));

		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "商户修改密码",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "company_id 非数字 → NumberFormatException 未捕获 → 真实 500。**无路由权限校验**（不同于列表端点）。"
							+ "入参 2 键 operator_id/password（均**必填**），双通道：query/form 首值与 application/json body 同名键等价，**JSON body 覆盖（显式 null 也覆盖为 null）**；空 body 回落 query。"
							+ "operator_id：null/空白 → 嵌入 422「operator_id必填」；trim parseLong 失败或 ≤0 → 嵌入 422「未查询到更新数据」。"
							+ "password：null/空白/长度非 6-16 → 嵌入 422「密码必须6-16位」；正则 (?i)^[_0-9a-z]{6,16}$（字母/数字/下划线）不匹配 → 嵌入 422「密码格式不正确」。"
							+ "JSON 非对象 → 嵌入 422「请求体须为JSON对象」；解析失败 → 嵌入 422「请求体JSON格式错误」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "账号查无 → 422「未查询到更新数据」。"
							+ "副作用：UPDATE operators SET password=BCrypt(明文) WHERE operator_id（无 @Transactional；**不校验 company 归属/operator_type**）。"
							+ "@Activated(merchant.operator.save) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.operator.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "商户修改密码请求体（operator_id/password 2 键均必填；同名 query/form 参数等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MerchantOperatorSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"operator_id\":1,\"password\":\"abc123456\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入）、"
								+ "422（operator_id必填 / 密码必须6-16位 / 密码格式不正确 / 未查询到更新数据 / 请求体须为JSON对象 / 请求体JSON格式错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantOperatorSaveSuccessEnvelopeDoc.class,
													MerchantBizFailEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantOperatorSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-operatorid",
											summary = "operator_id 缺失/空白（嵌入 422）",
											value = "{\"data\":{\"message\":\"operator_id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-password",
											summary = "密码缺失/长度不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"密码必须6-16位\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-password-format",
											summary = "密码含字母/数字/下划线以外字符（嵌入 422）",
											value = "{\"data\":{\"message\":\"密码格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "operator_id 非数字/≤0 或账号查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.operator.save】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（未激活）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 非数字（NumberFormatException）、DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "merchant.operator.save")
	@PostMapping(value = "/operator", name = "商户修改密码")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateOperatorAccount(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object rawJwt = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		Map<String, String> p = readOperatorAccountParams(request);
		String operatorIdRaw = p.get("operator_id");
		String passwordRaw = p.get("password");

		if (operatorIdRaw == null || operatorIdRaw.isBlank()) {
			throw new ResourceException("operator_id必填");
		}
		if (passwordRaw == null || passwordRaw.isBlank()) {
			throw new ResourceException("密码必须6-16位");
		}
		if (passwordRaw.length() < 6 || passwordRaw.length() > 16) {
			throw new ResourceException("密码必须6-16位");
		}
		if (!passwordRaw.matches("(?i)^[_0-9a-z]{6,16}$")) {
			throw new ResourceException("密码格式不正确");
		}

		String tid = operatorIdRaw.trim();
		long operatorId;
		try {
			operatorId = Long.parseLong(tid);
		} catch (NumberFormatException ex) {
			throw new ResourceException("未查询到更新数据");
		}
		if (operatorId <= 0) {
			throw new ResourceException("未查询到更新数据");
		}

		operatorAccountPasswordUpdatePort.updatePasswordByOperatorId(operatorId, passwordRaw);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "平台重置商户密码",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "company_id 非数字 → NumberFormatException 未捕获 → 真实 500。**无路由权限校验**。"
							+ "入参仅 path id（**必填**）：trim 后 parseLong 失败或 ≤0 → **嵌入 422「该账号不存在」**（ResourceException，非真实 400）。无 query/body 入参。"
							+ "重置（@Transactional，**公司范围** operator_id+company_id）：账号查无 → 422「该账号不存在」；"
							+ "新密码为随机 6 位数字（100000-999999），BCrypt 后 UPDATE operators.password；UPDATE 0 行 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）；**新密码不在响应中返回**。"
							+ "副作用（3 项）：① 上述 UPDATE；② 异步通知 dispatchJob MERCHANT_RESET_PASSWORD_NOTICE（ASYNC+REDIS，sms 队列；"
							+ "payload company_id/mobile〔列原值〕/password〔新明文〕），短信在消费侧发送、失败不影响本响应；"
							+ "③ 操作日志 addLogs（log_type=operator；异常吞掉）。JWT operator_id/merchant_id 非数字 → NumberFormatException → 真实 500。"
							+ "@Activated(merchant.operator.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.operator.update")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（新密码经异步短信通知）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入）、"
								+ "422（该账号不存在〔path id 非法或公司内查无〕/ 未查询到更新数据〔UPDATE 0 行〕）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantOperatorResetSuccessEnvelopeDoc.class,
													MerchantBizFailEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantOperatorResetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "重置成功（data status=true；新密码不在响应中）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "path id 非法或公司内账号查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"该账号不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-update",
											summary = "UPDATE 0 行（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.operator.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（未激活）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id/operator_id/merchant_id 非数字"
								+ "（NumberFormatException）、DB/Redis 入队异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "账号 ID（trim 后 parseLong 且 >0，否则嵌入 422「该账号不存在」；公司范围内查无同文案）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "merchant.operator.update")
	@PutMapping(value = "/operator/{id}", name = "平台重置商户密码")
	public ResponseEntity<ApiResult<Map<String, Object>>> resetOperatorAccount(
			@Parameter(hidden = true) @PathVariable("id") String id,
			@Parameter(hidden = true) HttpServletRequest request) {
		Object rawJwt = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		String tid = id == null ? "" : id.trim();
		long operatorId;
		try {
			operatorId = Long.parseLong(tid);
		} catch (NumberFormatException ex) {
			throw new ResourceException("该账号不存在");
		}
		if (operatorId <= 0) {
			throw new ResourceException("该账号不存在");
		}

		MerchantOperatorPasswordResetResult result =
				merchantOperatorPasswordResetPort.resetForMerchantConsole(companyId, operatorId);
		merchantResetPasswordNoticeDispatchPublisher.publish(
				result.companyId(), result.mobile(), result.plainPassword());

		long actingOperatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) actingOperatorId);
		logCtx.put("request_uri", "/api/v1/merchant/operator/" + tid);
		logCtx.put("ip", clientIp(request));
		Map<String, Object> paramsMap = Map.of("id", operatorId);
		try {
			logCtx.put("params", objectMapper.writeValueAsString(paramsMap));
		} catch (Exception e) {
			logCtx.put("params", paramsMap.toString());
		}
		logCtx.put("operator_name", "平台重置商户密码");
		logCtx.put("log_type", "operator");
		Object merchantIdObj = ud.get("merchant_id");
		if (merchantIdObj != null) {
			logCtx.put(
					"merchant_id",
					merchantIdObj instanceof Number n ? n.longValue() : Long.parseLong(merchantIdObj.toString()));
		}
		try {
			shopOperatorLogsWrite.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private Map<String, String> readOperatorAccountParams(HttpServletRequest request) {
		Object op = firstParameterValue(request, "operator_id");
		Object pwd = firstParameterValue(request, "password");

		String ct = request.getContentType();
		if (ct != null && ct.toLowerCase(Locale.ROOT).contains("application/json")) {
			try {
				byte[] buf = StreamUtils.copyToByteArray(request.getInputStream());
				if (buf.length == 0) {
					return operatorAccountParamMap(op, pwd);
				}
				JsonNode root = objectMapper.readTree(buf);
				if (!root.isObject()) {
					throw new ResourceException("请求体须为JSON对象");
				}
				if (root.has("operator_id")) {
					op = jsonNodeToOverlayValue(root.get("operator_id"));
				}
				if (root.has("password")) {
					pwd = jsonNodeToOverlayValue(root.get("password"));
				}
			} catch (ResourceException e) {
				throw e;
			} catch (IOException e) {
				throw new ResourceException("请求体JSON格式错误");
			}
		}
		return operatorAccountParamMap(op, pwd);
	}

	private static String firstParameterValue(HttpServletRequest request, String key) {
		String[] vals = request.getParameterValues(key);
		if (vals != null && vals.length > 0) {
			return vals[0];
		}
		return request.getParameter(key);
	}

	private Object jsonNodeToOverlayValue(JsonNode n) {
		if (n.isNull()) {
			return null;
		}
		if (n.isBoolean()) {
			return n.booleanValue();
		}
		if (n.isNumber()) {
			if (n.isIntegralNumber()) {
				return n.longValue();
			}
			return n.doubleValue();
		}
		if (n.isTextual()) {
			return n.asText();
		}
		return objectMapper.convertValue(n, Object.class);
	}

	private static Map<String, String> operatorAccountParamMap(Object operatorIdVal, Object passwordVal) {
		Map<String, String> m = new LinkedHashMap<>();
		m.put("operator_id", mergedValueToString(operatorIdVal));
		m.put("password", mergedValueToString(passwordVal));
		return m;
	}

	private static String mergedValueToString(Object v) {
		if (v == null) {
			return null;
		}
		if (v instanceof String s) {
			return s;
		}
		if (v instanceof Boolean b) {
			return b ? "true" : "false";
		}
		if (v instanceof Number n) {
			return n.toString();
		}
		return String.valueOf(v);
	}

	private static long toLong(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}
}
