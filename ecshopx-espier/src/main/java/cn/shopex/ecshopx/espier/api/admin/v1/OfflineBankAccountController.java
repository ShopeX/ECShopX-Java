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

package cn.shopex.ecshopx.espier.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.espier.service.offline.OfflineBankAccountApplicationService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOfflineBankAccountCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOfflineBankAccountCreateBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOfflineBankAccountCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOfflineBankAccountDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOfflineBankAccountDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOfflineBankAccountInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOfflineBankAccountInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOfflineBankAccountListsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOfflineBankAccountListsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOfflineBankAccountUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOfflineBankAccountUpdateBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierOfflineBankAccountUpdateSuccessEnvelopeDoc;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-线下收款账户", description = "线下收款账户列表/详情/创建/更新/删除（espier offline bank account）")
@RestController("espierAdminV1OfflineBankAccount")
@RequestMapping("/api/v1/espier/offline/backaccount")
public class OfflineBankAccountController {

	private static final Pattern INTEGER_PREFIX_PATTERN = Pattern.compile("^([+-]?\\d+)");

	private final OfflineBankAccountApplicationService offlineBankAccountApplicationService;

	public OfflineBankAccountController(OfflineBankAccountApplicationService offlineBankAccountApplicationService) {
		this.offlineBankAccountApplicationService = offlineBankAccountApplicationService;
	}

	@Operation(
			summary = "获取线下收款账户列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」），按 company_id 过滤。"
							+ "query 参数 page/pageSize 宽松解析（parseIntQueryLoose：键缺失分别缺省 1/20；trim 后取 ^[+-]?\\d+ 前缀，如 \"3abc\"→3；空白/无前缀/溢出→0）："
							+ "page 为 1 基页码，OFFSET=max(page-1,0)；**pageSize≤0 时不加 LIMIT，返回全量**；created 倒序。"
							+ "country_code 可选（语言标签，缺省/空白 zh-CN）：非默认语种对 bank_account_name/bank_name/remark 做多语言切片覆盖，不新增键。"
							+ "本方法不抛 BadRequestException（类级 badRequest=DINGO_400 对本条不生效）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（本公司总数，不受分页影响）/list（每行恒 11 键，与详情同形；"
							+ "is_default 为字符串 \"true\"/\"false\"；created/updated 为 Unix 秒；total_count=0 时空数组）。"
							+ "副作用：无（只读查询 offline_bank_account 与多语言切片表）。"
							+ "@Activated(espier.offline.backaccount.lists) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.offline.backaccount.lists")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（每行恒 11 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierOfflineBankAccountListsSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierOfflineBankAccountListsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（total_count + list，每行恒 11 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":["
															+ "{\"id\":1,\"company_id\":1,\"bank_account_name\":\"户名1\","
															+ "\"bank_account_no\":\"12313123123\",\"bank_name\":\"中国工商银行\","
															+ "\"china_ums_no\":\"102100000013\",\"pic\":\"\",\"remark\":\"\","
															+ "\"is_default\":\"true\",\"created\":1764500000,\"updated\":1764500000},"
															+ "{\"id\":2,\"company_id\":1,\"bank_account_name\":\"户名2\","
															+ "\"bank_account_no\":\"6222020200112233\",\"bank_name\":\"中国建设银行\","
															+ "\"china_ums_no\":\"105100000017\",\"pic\":\"\",\"remark\":\"\","
															+ "\"is_default\":\"false\",\"created\":1764400000,\"updated\":1764400000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "本公司无账户（total_count=0，list 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 公司 ID 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"无法获取公司ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.offline.backaccount.lists】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
	@Activated(routeAlias = "espier.offline.backaccount.lists")
	@GetMapping(value = "/lists", name = "获取线下收款账户列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getLists(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（可选，1 基；键缺失缺省 1；宽松解析 ^[+-]?\\d+ 前缀，空白/无前缀/溢出→0；OFFSET=max(page-1,0)）",
					required = false, example = "1", schema = @Schema(type = "string"))
					@RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(description = "每页条数（可选；键缺失缺省 20；宽松解析同 page；**≤0 时不加 LIMIT 返回全量**）",
					required = false, example = "20", schema = @Schema(type = "string"))
					@RequestParam(value = "pageSize", required = false) String pageSizeRaw,
			@Parameter(description = "语言标签（可选，缺省/空白 zh-CN；如 zh-CN、en-CN、zh-TW、ja-JP、ru-RU、ar-SA）；"
					+ "非默认语种对 bank_account_name/bank_name/remark 做多语言切片覆盖",
					required = false, example = "zh-CN", schema = @Schema(type = "string"))
					@RequestParam(value = "country_code", required = false) String countryCodeRaw) {
		long companyId = extractCompanyId(request);
		String lang = (countryCodeRaw == null || !StringUtils.hasText(countryCodeRaw.trim()))
				? "zh-CN"
				: countryCodeRaw.trim();
		int page = parseIntQueryLoose(pageRaw, 1);
		int pageSize = parseIntQueryLoose(pageSizeRaw, 20);
		Map<String, Object> body = offlineBankAccountApplicationService.lists(companyId, page, pageSize, lang);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	private static int parseIntQueryLoose(String raw, int defaultWhenKeyAbsent) {
		if (raw == null) {
			return defaultWhenKeyAbsent;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return 0;
		}
		Matcher m = INTEGER_PREFIX_PATTERN.matcher(t);
		if (!m.find()) {
			return 0;
		}
		try {
			return Integer.parseInt(m.group(1));
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	@Operation(
			summary = "获取线下收款账户信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」），按 id + company_id 精确查询。"
							+ "path 参数 id 必填：trim 后须匹配 ^\\d+$ 且为正 long（溢出拒绝），否则 BadRequestException「id格式不正确」（空值「id必填」）；"
							+ "类级 badRequest=DINGO_400 → **HTTP 仍 200** + data.status_code=400。"
							+ "query 参数 country_code 可选（语言标签，缺省/空白 zh-CN）：非默认语种对 bank_account_name/bank_name/remark 做多语言切片覆盖，不新增键。"
							+ "无匹配行 → ResourceException「未查询到更新数据」（HTTP 200 + data.status_code=422）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 11 键；is_default 归一为字符串 \"true\"/\"false\"；created/updated 为 Unix 秒。"
							+ "副作用：无（只读查询 offline_bank_account 与多语言切片表）。"
							+ "@Activated(espier.offline.backaccount.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.offline.backaccount.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 11 键（is_default 为字符串 \"true\"/\"false\"）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：400（id必填 / id格式不正确，DINGO_400 嵌入码）、"
								+ "422（未查询到更新数据 / 未登录 / 无法获取公司ID）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierOfflineBankAccountInfoSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierOfflineBankAccountInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（data 恒 11 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"bank_account_name\":\"户名1\",\"bank_account_no\":\"12313123123\","
															+ "\"bank_name\":\"中国工商银行\",\"china_ums_no\":\"102100000013\","
															+ "\"pic\":\"\",\"remark\":\"\",\"is_default\":\"true\","
															+ "\"created\":1764500000,\"updated\":1764500000}}"),
									@ExampleObject(
											name = "fail-id-format",
											summary = "id 非正整数（嵌入 400，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"id格式不正确\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id + company_id 无匹配行（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 公司 ID 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"无法获取公司ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.offline.backaccount.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
	@Activated(routeAlias = "espier.offline.backaccount.info")
	@GetMapping(value = "/{id}", name = "获取线下收款账户信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> getInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "账户主键 ID（必填；trim 后须匹配 ^\\d+$ 且为正 long，否则嵌入 400「id格式不正确」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("id") String idRaw,
			@Parameter(description = "语言标签（可选，缺省/空白 zh-CN；如 zh-CN、en-CN、zh-TW、ja-JP、ru-RU、ar-SA）；"
					+ "非默认语种对 bank_account_name/bank_name/remark 做多语言切片覆盖",
					required = false, example = "zh-CN", schema = @Schema(type = "string"))
					@RequestParam(value = "country_code", required = false) String countryCodeRaw) {
		long companyId = extractCompanyId(request);
		String lang = (countryCodeRaw == null || !StringUtils.hasText(countryCodeRaw.trim()))
				? "zh-CN"
				: countryCodeRaw.trim();
		long accountId = parseRequiredPositiveLongPathId(idRaw);
		Map<String, Object> data = offlineBankAccountApplicationService.getInfo(companyId, accountId, lang);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseRequiredPositiveLongPathId(String idRaw) {
		if (idRaw == null) {
			throw new BadRequestException("id必填");
		}
		String t = idRaw.trim();
		if (!StringUtils.hasText(t)) {
			throw new BadRequestException("id必填");
		}
		if (!t.matches("^\\d+$")) {
			throw new BadRequestException("id格式不正确");
		}
		try {
			long v = Long.parseLong(t);
			if (v <= 0L) {
				throw new BadRequestException("id格式不正确");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("id格式不正确");
		}
	}

	@Operation(
			summary = "删除线下收款账户",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」）。"
							+ "path 参数 id 定位账户：匹配 ^-?\\d+$ → 按 id 精确匹配（long 溢出回退 CAST 字符串匹配）；否则 CAST(id AS CHAR) 原样字符串匹配。"
							+ "**无行数检查，幂等**：无匹配行也返回 status:true。本方法不抛 BadRequestException（类级 badRequest=DINGO_400 对本条不生效）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用：DELETE offline_bank_account 行（事务；不清理多语言切片）。"
							+ "@Activated(espier.offline.backaccount.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.offline.backaccount.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（无匹配行也幂等 true）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierOfflineBankAccountDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierOfflineBankAccountDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 公司 ID 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"无法获取公司ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.offline.backaccount.delete】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
	@Activated(routeAlias = "espier.offline.backaccount.delete")
	@DeleteMapping(value = "/{id}", name = "删除线下收款账户")
	public ResponseEntity<ApiResult<Map<String, Object>>> delete(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "账户主键 ID（数字精确匹配；非数字按 CAST 字符串匹配；无匹配行幂等返回 status:true）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("id") String idRaw) {
		long companyId = extractCompanyId(request);
		String idPath = idRaw == null ? "" : idRaw;
		offlineBankAccountApplicationService.delete(companyId, idPath);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "创建线下收款账户",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」），非请求字段。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query/form 双通道（同名键 body 覆盖）："
							+ "bank_account_name/bank_account_no/bank_name/china_ums_no 必填非空白（缺失 → BadRequestException，类级 badRequest=DINGO_400 → **HTTP 仍 200** + data.status_code=400，"
							+ "文案「收款账户名称必填」/「银行账号必填」/「开户银行必填」/「银联号必填」）；pic/remark 可选空白归一 \"\"；"
							+ "is_default 仅字符串 \"true\" 记为默认（布尔 true、数字 1、\"1\" 均按非默认）；country_code 可选语言标签缺省 zh-CN。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用（事务）：is_default 记为默认时先清本公司现有默认账户；INSERT offline_bank_account（created/updated=Unix 秒）；"
							+ "向多语言切片表 outside_item_multi_lang_mod_lang_<lang> 写入 bank_account_name/bank_name/remark 3 行；insert 后无 id → 422「创建失败」。"
							+ "@Activated(espier.offline.backaccount.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.offline.backaccount.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "创建线下收款账户入参（@FlexibleBody；bank_account_name/bank_account_no/bank_name/china_ums_no 必填，其余可选；同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierOfflineBankAccountCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"bank_account_name\":\"户名1\",\"bank_account_no\":\"12313123123\","
																			+ "\"bank_name\":\"中国工商银行\",\"china_ums_no\":\"102100000013\","
																			+ "\"pic\":\"\",\"remark\":\"\",\"is_default\":\"true\",\"country_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：400（收款账户名称必填 / 银行账号必填 / 开户银行必填 / 银联号必填，DINGO_400 嵌入码）、"
								+ "422（未登录 / 无法获取公司ID / 创建失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierOfflineBankAccountCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierOfflineBankAccountCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "必填字段缺失（嵌入 400，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"收款账户名称必填\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 公司 ID 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"无法获取公司ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-insert",
											summary = "insert 后无 id（嵌入 422）",
											value = "{\"data\":{\"message\":\"创建失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.offline.backaccount.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.offline.backaccount.create")
	@PostMapping(value = "/create", name = "创建线下收款账户")
	public ResponseEntity<ApiResult<Map<String, Object>>> create(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		long companyId = extractCompanyId(request);

		Object cc = merged.get("country_code");
		String requestLangTag = (cc == null || !StringUtils.hasText(String.valueOf(cc).trim()))
				? "zh-CN"
				: String.valueOf(cc).trim();

		requireNonBlankMerged(merged, "bank_account_name", "收款账户名称必填");
		requireNonBlankMerged(merged, "bank_account_no", "银行账号必填");
		requireNonBlankMerged(merged, "bank_name", "开户银行必填");
		requireNonBlankMerged(merged, "china_ums_no", "银联号必填");

		String pic = blankToEmpty(merged, "pic");
		String remark = blankToEmpty(merged, "remark");

		Object rawDefault = merged.get("is_default");
		int isDefaultInt = (rawDefault instanceof String s && "true".equals(s)) ? 1 : 0;

		Map<String, Object> normalizedParams = new LinkedHashMap<>();
		normalizedParams.put("company_id", companyId);
		normalizedParams.put("bank_account_name", String.valueOf(merged.get("bank_account_name")).trim());
		normalizedParams.put("bank_account_no", String.valueOf(merged.get("bank_account_no")).trim());
		normalizedParams.put("bank_name", String.valueOf(merged.get("bank_name")).trim());
		normalizedParams.put("china_ums_no", String.valueOf(merged.get("china_ums_no")).trim());
		normalizedParams.put("pic", pic);
		normalizedParams.put("remark", remark);
		normalizedParams.put("is_default", isDefaultInt);

		offlineBankAccountApplicationService.create(companyId, normalizedParams, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static void requireNonBlankMerged(Map<String, Object> merged, String key, String message) {
		if (!merged.containsKey(key)
				|| merged.get(key) == null
				|| !StringUtils.hasText(String.valueOf(merged.get(key)).trim())) {
			throw new BadRequestException(message);
		}
	}

	private static String blankToEmpty(Map<String, Object> merged, String key) {
		if (!merged.containsKey(key) || merged.get(key) == null) {
			return "";
		}
		String s = String.valueOf(merged.get(key)).trim();
		return StringUtils.hasText(s) ? s : "";
	}

	@SuppressWarnings("unchecked")
	private long extractCompanyId(HttpServletRequest request) {
		Map<String, Object> user = (Map<String, Object>) request.getAttribute(
				OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (user == null) {
			throw new ResourceException("未登录");
		}
		Object v = user.get("company_id");
		if (v == null) {
			throw new ResourceException("无法获取公司ID");
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(v.toString());
	}

	@Operation(
			summary = "更新线下收款账户",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」），非请求字段。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query/form 双通道（同名键 body 覆盖）："
							+ "bank_account_name/bank_account_no/bank_name/china_ums_no/**is_default** 必填非空白（缺失 → BadRequestException，类级 badRequest=DINGO_400 → **HTTP 仍 200** + data.status_code=400，"
							+ "文案「收款账户名称必填」/「银行账号必填」/「开户银行必填」/「银联号必填」/「是否默认必填」）；pic/remark 可选空白归一 \"\"；"
							+ "is_default 仅字符串 \"true\" 记为默认（布尔 true、数字 1、\"1\"、\"false\" 均按非默认）；country_code 可选语言标签缺省 zh-CN。"
							+ "id 更新成功必需（数字字符串或 JSON 数字）：缺失/空白/非数字/无匹配行/updateById affected=0 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用（**服务方法无 @Transactional**）：is_default 记为默认时先清本公司现有默认账户（先于 id/行校验执行，后续失败不回滚该清除）；"
							+ "UPDATE 四个银行字段 + pic/remark/is_default + updated=Unix 秒（created 不变）；对多语言切片表 outside_item_multi_lang_mod_lang_<lang> 的 "
							+ "bank_account_name/bank_name/remark 3 行 upsert（UPDATE 无行则 INSERT）。"
							+ "@Activated(espier.offline.backaccount.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.offline.backaccount.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新线下收款账户入参（@FlexibleBody；id/bank_account_name/bank_account_no/bank_name/china_ums_no/is_default 必填，pic/remark/country_code 可选；同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierOfflineBankAccountUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"id\":\"1\",\"bank_account_name\":\"户名1\",\"bank_account_no\":\"12313123123\","
																			+ "\"bank_name\":\"中国工商银行\",\"china_ums_no\":\"102100000013\","
																			+ "\"is_default\":\"true\",\"pic\":\"\",\"remark\":\"\",\"country_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：400（收款账户名称必填 / 银行账号必填 / 开户银行必填 / 银联号必填 / 是否默认必填，DINGO_400 嵌入码）、"
								+ "422（未登录 / 无法获取公司ID / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierOfflineBankAccountUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierOfflineBankAccountUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "必填字段缺失（嵌入 400，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"是否默认必填\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id 缺失/非数字/无匹配行（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 公司 ID 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"无法获取公司ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.offline.backaccount.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（AdminAuth 拦截器 / Operator JWT 过滤器 writeUnauthorized）：缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）。"
								+ "本方法不抛 UnauthorizedException，无包装 401001 形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
														"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
																+ "\"status_code\":401}}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态（服务方法无事务，已执行的清除/更新不回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "espier.offline.backaccount.update")
	@PostMapping(value = "/update", name = "更新线下收款账户")
	public ResponseEntity<ApiResult<Map<String, Object>>> update(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		long companyId = extractCompanyId(request);

		Object cc = merged.get("country_code");
		String requestLangTag = (cc == null || !StringUtils.hasText(String.valueOf(cc).trim()))
				? "zh-CN"
				: String.valueOf(cc).trim();

		requireNonBlankMerged(merged, "bank_account_name", "收款账户名称必填");
		requireNonBlankMerged(merged, "bank_account_no", "银行账号必填");
		requireNonBlankMerged(merged, "bank_name", "开户银行必填");
		requireNonBlankMerged(merged, "china_ums_no", "银联号必填");
		requireNonBlankMerged(merged, "is_default", "是否默认必填");

		String pic = blankToEmpty(merged, "pic");
		String remark = blankToEmpty(merged, "remark");

		Object rawDefault = merged.get("is_default");
		int isDefaultInt = (rawDefault instanceof String s && "true".equals(s)) ? 1 : 0;

		Long accountId = parseAccountIdOrNullForUpdate(merged.get("id"));

		Map<String, Object> normalizedParams = new LinkedHashMap<>();
		normalizedParams.put("company_id", companyId);
		normalizedParams.put("bank_account_name", String.valueOf(merged.get("bank_account_name")).trim());
		normalizedParams.put("bank_account_no", String.valueOf(merged.get("bank_account_no")).trim());
		normalizedParams.put("bank_name", String.valueOf(merged.get("bank_name")).trim());
		normalizedParams.put("china_ums_no", String.valueOf(merged.get("china_ums_no")).trim());
		normalizedParams.put("pic", pic);
		normalizedParams.put("remark", remark);
		normalizedParams.put("is_default", isDefaultInt);

		offlineBankAccountApplicationService.update(companyId, accountId, normalizedParams, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static Long parseAccountIdOrNullForUpdate(Object idRaw) {
		if (idRaw == null) {
			return null;
		}
		String trimmed = String.valueOf(idRaw).trim();
		if (!StringUtils.hasText(trimmed)) {
			return null;
		}
		if (idRaw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(trimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("未查询到更新数据");
		}
	}
}
