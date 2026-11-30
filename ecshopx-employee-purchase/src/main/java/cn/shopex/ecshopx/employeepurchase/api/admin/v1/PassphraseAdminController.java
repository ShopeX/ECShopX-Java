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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.employeepurchase.service.passphrase.PassphraseGenerateService;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.PassphraseGenerateByActivityActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.PassphraseGenerateByActivityBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.PassphraseGenerateByActivitySuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.PassphraseGenerateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.PassphraseGenerateBodyDoc;
import cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc.PassphraseGenerateSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-企业购口令", description = "企业购口令生成（employee purchase passphrase）")
@RestController("employeepurchasePassphraseAdminV1")
@RequestMapping("/api/v1")
public class PassphraseAdminController {

	private final PassphraseGenerateService passphraseGenerateService;

	public PassphraseAdminController(PassphraseGenerateService passphraseGenerateService) {
		this.passphraseGenerateService = passphraseGenerateService;
	}

	@Operation(
			summary = "生成企业购口令",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "本控制器不校验 company_id（缺失按 0 处理），无 ForbiddenException 嵌入 403 路径；公司未激活仅由 @Activated 中间件体现。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ mergeInput query 双通道（同名键 body 优先）："
							+ "enterprise_ids 必填非空（仅接受 JSON 数组；空 → 422「请传入企业ID」；>100 → 422「单次最多选择 100 个企业」；须属当前公司，否则 422「公司参数无效」）；"
							+ "count 可选默认 1（1～50，否则 422；企业数×条数 ≤500，否则 422）；"
							+ "activity_id 可选（>0 时按活动生成并校验活动存在/企业参与，活动不存在 → 422「活动不存在」、企业非参与 → 422「企业须为本活动参与企业」；null/≤0/非数字 → 按公司生成）。"
							+ "company_id/distributor_id 由 JWT 注入。**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 list（每企业一行 enterprise_id + passphrase_codes[8 位随机码]）。"
							+ "副作用：无写库（只读校验企业/活动 + SecureRandom 生成口令返回，不落库）。"
							+ "@Activated(employeepurchase.passphrase.generate) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.passphrase.generate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "生成企业购口令入参（@FlexibleBody；enterprise_ids 必填非空，count 可选默认 1，activity_id 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PassphraseGenerateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"enterprise_ids\":[1,2],\"count\":3,\"activity_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 list（每企业一行 enterprise_id + passphrase_codes）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请传入企业ID / 单次最多选择 100 个企业 / 每企业生成条数须在 1～50 之间 /"
								+ " 单次生成口令总数不能超过 500，请减少企业数量或每企业条数 / 公司参数无效 / 企业须为本活动参与企业 / 活动不存在 / 生成唯一口令失败，请重试）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PassphraseGenerateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													PassphraseGenerateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "生成成功（data.list 每企业一行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":["
															+ "{\"enterprise_id\":1,\"passphrase_codes\":[\"a1B2c3D4\",\"e5F6g7H8\"]},"
															+ "{\"enterprise_id\":2,\"passphrase_codes\":[\"i9J0k1L2\"]}]}}"),
									@ExampleObject(
											name = "fail-enterprise",
											summary = "企业 ID 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请传入企业ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activity",
											summary = "活动不存在（嵌入 422，activity_id>0 时）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.passphrase.generate】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "本控制器无 company_id 嵌入 403 路径。",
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
	@Activated(routeAlias = "employeepurchase.passphrase.generate")
	@PostMapping(value = "/employeepurchase/passphrase-codes/generate", name = "生成企业购口令")
	public ResponseEntity<ApiResult<Map<String, Object>>> generate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> operatorJwt = requireOperatorJwt(request);
		Map<String, Object> merged = mergeInput(request, body);
		long companyId = readLong(operatorJwt.get("company_id"), 0L);
		long distributorId = readLong(operatorJwt.get("distributor_id"), 0L);
		List<Long> enterpriseIds = PassphraseGenerateService.parseEnterpriseIds(merged.get("enterprise_ids"));
		int count = readInt(merged.get("count"), 1);
		Long activityId = readNullableLong(merged.get("activity_id"));
		Map<String, Object> data =
				passphraseGenerateService.generate(companyId, distributorId, enterpriseIds, count, activityId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "按活动生成企业购口令",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "本控制器不校验 company_id（缺失按 0 处理），无 ForbiddenException 嵌入 403 路径；公司未激活仅由 @Activated 中间件体现。"
							+ "路径 activityId（数字字符串；非数字 → Long.parseLong NumberFormatException → 500）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ mergeInput query 双通道（同名键 body 优先）："
							+ "enterprise_ids 必填非空（仅接受 JSON 数组；空 → 422「请传入企业ID」；>100 → 422「单次最多选择 100 个企业」；须本活动参与企业且属当前公司，否则 422「企业须为本活动参与企业」/「公司参数无效」）；"
							+ "count 可选默认 1（1～50，否则 422；企业数×条数 ≤500，否则 422）。company_id/distributor_id 由 JWT 注入。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 list（每企业一行 enterprise_id + passphrase_codes[8 位随机码]）。"
							+ "副作用：无写库（只读校验活动/企业 + SecureRandom 生成口令返回，不落库）。"
							+ "@Activated(employeepurchase.passphrase.generate.by_activity) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "employeepurchase.passphrase.generate.by_activity",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "按活动生成企业购口令入参（@FlexibleBody；enterprise_ids 必填非空，count 可选默认 1）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PassphraseGenerateByActivityBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"enterprise_ids\":[1,2],\"count\":3}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 list（每企业一行 enterprise_id + passphrase_codes）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请传入企业ID / 单次最多选择 100 个企业 / 每企业生成条数须在 1～50 之间 /"
								+ " 单次生成口令总数不能超过 500，请减少企业数量或每企业条数 / 公司参数无效 / 企业须为本活动参与企业 / 活动不存在 / 生成唯一口令失败，请重试）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PassphraseGenerateByActivitySuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													PassphraseGenerateByActivityActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "生成成功（data.list 每企业一行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":["
															+ "{\"enterprise_id\":1,\"passphrase_codes\":[\"a1B2c3D4\",\"e5F6g7H8\"]},"
															+ "{\"enterprise_id\":2,\"passphrase_codes\":[\"i9J0k1L2\"]}]}}"),
									@ExampleObject(
											name = "fail-enterprise",
											summary = "企业 ID 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请传入企业ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activity",
											summary = "活动不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【employeepurchase.passphrase.generate.by_activity】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "本控制器无 company_id 嵌入 403 路径。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；路径 activityId 非数字 → NumberFormatException 也走此形态；DB 异常未捕获同样。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "employeepurchase.passphrase.generate.by_activity")
	@PostMapping(
			value = "/employeepurchase/activity/{activityId}/passphrase-codes/generate",
			name = "按活动生成企业购口令")
	public ResponseEntity<ApiResult<Map<String, Object>>> generateByActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "activityId",
							required = true,
							description = "活动 ID（数字字符串；非数字 → NumberFormatException → 500）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("activityId") String activityIdRaw,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> operatorJwt = requireOperatorJwt(request);
		Map<String, Object> merged = mergeInput(request, body);
		long companyId = readLong(operatorJwt.get("company_id"), 0L);
		long distributorId = readLong(operatorJwt.get("distributor_id"), 0L);
		long activityId = Long.parseLong(activityIdRaw.trim());
		List<Long> enterpriseIds = PassphraseGenerateService.parseEnterpriseIds(merged.get("enterprise_ids"));
		int count = readInt(merged.get("count"), 1);
		Map<String, Object> data =
				passphraseGenerateService.generate(companyId, distributorId, enterpriseIds, count, activityId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Map<String, Object> requireOperatorJwt(HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		return operatorJwt;
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> mergeInput(HttpServletRequest request, Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		if (body != null) {
			merged.putAll(body);
		}
		Map<String, String[]> paramMap = request.getParameterMap();
		for (Map.Entry<String, String[]> e : paramMap.entrySet()) {
			String[] vals = e.getValue();
			if (vals != null && vals.length > 0) {
				merged.putIfAbsent(e.getKey(), vals[0]);
			}
		}
		return merged;
	}

	private static long readLong(Object v, long def) {
		if (v == null) {
			return def;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static Long readNullableLong(Object v) {
		if (v == null) {
			return null;
		}
		if (v instanceof Number n) {
			long x = n.longValue();
			return x <= 0L ? null : x;
		}
		try {
			long x = Long.parseLong(v.toString().trim());
			return x <= 0L ? null : x;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static int readInt(Object v, int def) {
		if (v == null) {
			return def;
		}
		if (v instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(v.toString().trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}
}
