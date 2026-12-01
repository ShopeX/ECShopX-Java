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
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierPrinterShopCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierPrinterShopCreateBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierPrinterShopCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierPrinterShopDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierPrinterShopListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierPrinterShopListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierPrinterShopUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierPrinterShopUpdateBodyDoc;
import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierPrinterShopUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.espier.service.printer.PrinterCompanyConfigApplicationService;
import cn.shopex.ecshopx.espier.service.printer.PrinterShopApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
@Tag(name = "管理端-打印机管理", description = "易联云配置与商家打印机列表/添加/更新/删除（espier printer）")
@RestController("espierAdminV1Printer")
@RequestMapping("/api/v1/espier/printer")
public class PrinterController {

	private static final Pattern INTEGER_PREFIX_PATTERN = Pattern.compile("^([+-]?\\d+)");

	private final PrinterShopApplicationService printerShopApplicationService;
	private final PrinterCompanyConfigApplicationService printerCompanyConfigApplicationService;
	private final LangueProperties langueProperties;

	public PrinterController(
			PrinterShopApplicationService printerShopApplicationService,
			PrinterCompanyConfigApplicationService printerCompanyConfigApplicationService,
			LangueProperties langueProperties) {
		this.printerShopApplicationService = printerShopApplicationService;
		this.printerCompanyConfigApplicationService = printerCompanyConfigApplicationService;
		this.langueProperties = langueProperties;
	}

	@Activated(routeAlias = "espier.printer.info")
	@GetMapping(name = "获取易联云配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> info(
			HttpServletRequest request,
			@RequestParam(value = "type", required = false) String type) {
		long companyId = extractCompanyId(request);
		Map<String, Object> data = printerCompanyConfigApplicationService.info(companyId, type);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Activated(routeAlias = "espier.printer.save")
	@PostMapping(name = "保存易联云配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> update(
			HttpServletRequest request, @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		LinkedHashMap<String, Object> payload = new LinkedHashMap<>();
		payload.put("is_open", merged.get("is_open"));
		payload.put("person_id", merged.get("person_id"));
		payload.put("app_id", merged.get("app_id"));
		payload.put("app_key", merged.get("app_key"));
		payload.put("is_hide", merged.get("is_hide"));
		payload.put("type", merged.get("type"));
		payload.put("is_open", looseTrueForOpenFlag(payload.get("is_open")) ? "true" : "false");
		payload.put("is_hide", looseTrueForOpenFlag(payload.get("is_hide")) ? "true" : "false");
		long companyId = extractCompanyId(request);
		Map<String, Object> data = printerCompanyConfigApplicationService.update(companyId, payload);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取商家易联云列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」），按 company_id 过滤。"
							+ "query 参数 page/pagesize 宽松解析（parseIntQueryLoose：键缺失分别缺省 1/100；trim 后取 ^[+-]?\\d+ 前缀，如 \"3abc\"→3；空白/无前缀/溢出→0）："
							+ "page 为 1 基页码，OFFSET=max(page-1,0)；**pagesize≤0 时不加 LIMIT，返回全量**；id 倒序。"
							+ "请求语种由 CountryCodeLocaleFilter 解析：query country_code 优先，回落 Accept-Language 首标签；"
							+ "支持 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU（忽略大小写，别名归一），非法/缺省 → zh-CN。"
							+ "请求语种存在非空译文时覆盖行 name 并追加条件键 name_lang（单条目 {规范语言标签: 译文}）。"
							+ "本方法不抛 BadRequestException（类级 badRequest=DINGO_400 对本条不生效）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（本公司总数，不受分页影响）/list"
							+ "（每行恒 7 固定键 id/name/type/company_id/distributor_id/app_terminal/app_key，distributor_id 为字符串；total_count=0 时空数组）。"
							+ "副作用：无（只读查询 espier_printer 与多语言切片表）。"
							+ "@Activated(espier.printer.shop.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.printer.shop.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（每行恒 7 固定键，有译文时追加 name_lang）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierPrinterShopListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierPrinterShopListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（第二行演示请求语种 en-CN 有译文时的 name_lang 条件键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":["
															+ "{\"id\":2,\"name\":\"前台打印机\",\"type\":\"yilianyun\",\"company_id\":1,"
															+ "\"distributor_id\":\"0\",\"app_terminal\":\"4004558888\",\"app_key\":\"abc123secret\"},"
															+ "{\"id\":1,\"name\":\"Front Desk Printer\",\"type\":\"yilianyun\",\"company_id\":1,"
															+ "\"distributor_id\":\"0\",\"app_terminal\":\"4004559999\",\"app_key\":\"def456secret\","
															+ "\"name_lang\":{\"en-CN\":\"Front Desk Printer\"}}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "本公司无打印机（total_count=0，list 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 公司 ID 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"无法获取公司ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.printer.shop.list】\","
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
	@Parameter(name = "country_code", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
			description = "语言标签（可选，query；由 CountryCodeLocaleFilter 读取，优先于 Accept-Language；支持 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU，"
					+ "忽略大小写与别名归一，非法/缺省 → zh-CN）；有非空译文时覆盖 name 并追加 name_lang",
			required = false, example = "zh-CN", schema = @Schema(type = "string"))
	@Parameter(name = "Accept-Language", in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER,
			description = "语言标签（可选，header；country_code 缺失时回落取首标签，如 zh-CN,zh;q=0.9 → zh-CN）",
			required = false, example = "zh-CN", schema = @Schema(type = "string"))
	@Activated(routeAlias = "espier.printer.shop.list")
	@GetMapping(value = "/shop", name = "获取商家易联云列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPrinterList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（可选，1 基；键缺失缺省 1；宽松解析 ^[+-]?\\d+ 前缀，空白/无前缀/溢出→0；OFFSET=max(page-1,0)）",
					required = false, example = "1", schema = @Schema(type = "string"))
					@RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(description = "每页条数（可选，**参数名为小写 pagesize**；键缺失缺省 100；宽松解析同 page；**≤0 时不加 LIMIT 返回全量**）",
					required = false, example = "100", schema = @Schema(type = "string"))
					@RequestParam(value = "pagesize", required = false) String pagesizeRaw) {
		long companyId = extractCompanyId(request);
		String requestLocaleTag = RequestLangTag.current(langueProperties);
		int pageOneBasedIndex = parseIntQueryLoose(pageRaw, 1);
		int pageSize = parseIntQueryLoose(pagesizeRaw, 100);
		Map<String, Object> data =
				printerShopApplicationService.lists(companyId, pageOneBasedIndex, pageSize, requestLocaleTag);
		return ResponseEntity.ok(ApiResult.ok(data));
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
			summary = "添加商家易联云打印机",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」），非请求字段。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query/form 双通道（同名键 body 覆盖）："
							+ "name/distributor_id/app_terminal/app_key/type 均必填（trim 后非空白；type 仅支持 yilianyun）。"
							+ "校验失败均为 ResourceException → **HTTP 仍 200** + data.status_code=422（本路径无 BadRequestException，类级 DINGO_400 不生效）："
							+ "「打印机名称」/「请选择所属店铺」（distributor_id 键缺失或空白）/「请填写终端号」/「请填写应用密钥」/「打印机配置类型错误」。"
							+ "唯一性（同公司）：app_terminal 已存在 → 422「设备已存在，请查看」；distributor_id 已绑定打印机 → 422「店铺已设置，请查看」（一店一打印机）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为新建行恒 7 键 id/name/type/company_id/distributor_id/app_terminal/app_key（无 name_lang）。"
							+ "副作用（事务）：INSERT espier_printer；无多语言写入。"
							+ "@Activated(espier.printer.shop.created) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.printer.shop.created",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "添加商家易联云打印机入参（@FlexibleBody；name/distributor_id/app_terminal/app_key/type 均必填；同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierPrinterShopCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"name\":\"前台打印机\",\"distributor_id\":\"101\","
																			+ "\"app_terminal\":\"4004558888\",\"app_key\":\"abc123secret\","
																			+ "\"type\":\"yilianyun\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为新建行恒 7 键。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 打印机名称 /"
								+ " 请选择所属店铺 / 请填写终端号 / 请填写应用密钥 / 打印机配置类型错误 / 设备已存在，请查看 / 店铺已设置，请查看）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierPrinterShopCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierPrinterShopCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（data 为新建行 7 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"name\":\"前台打印机\","
															+ "\"type\":\"yilianyun\",\"company_id\":1,\"distributor_id\":\"101\","
															+ "\"app_terminal\":\"4004558888\",\"app_key\":\"abc123secret\"}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "打印机名称缺失（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"打印机名称\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-terminal-exists",
											summary = "同公司终端号已存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"设备已存在，请查看\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-shop-bound",
											summary = "店铺已绑定打印机（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺已设置，请查看\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.printer.shop.created】\","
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
	@Activated(routeAlias = "espier.printer.shop.created")
	@PostMapping(value = "/shop", name = "添加商家易联云打印机")
	public ResponseEntity<ApiResult<Map<String, Object>>> createPrinter(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = extractCompanyId(request);
		Map<String, Object> data = printerShopApplicationService.createPrinter(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新商家易联云打印机",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」），非请求字段。"
							+ "path 参数 id 定位行：空白/非数字/long 溢出 → 422「非法 id」；行不存在/跨公司/updateById affected≠1 → 422「未查询到更新数据」。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query/form 双通道（同名键 body 覆盖），"
							+ "合并后**白名单过滤**：仅 name/distributor_id/app_terminal/app_key/type 五键生效（其余键忽略），五键均必填（trim 后非空白；type 仅 yilianyun）。"
							+ "校验失败均为 ResourceException → **HTTP 仍 200** + data.status_code=422（本路径无 BadRequestException，类级 DINGO_400 不生效）："
							+ "「打印机名称」/「请选择所属店铺」/「请填写终端号」/「请填写应用密钥」/「打印机配置类型错误」。"
							+ "唯一性排除自身：同公司 app_terminal 属其它 id → 422「设备已存在，请查看」；distributor_id 绑其它 id → 422「店铺已设置，请查看」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为更新后行恒 7 键 id/name/type/company_id/distributor_id/app_terminal/app_key（无 name_lang）。"
							+ "副作用（事务）：UPDATE espier_printer 五字段；无多语言同步。"
							+ "@Activated(espier.printer.shop.updated) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.printer.shop.updated",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新商家易联云打印机入参（@FlexibleBody；name/distributor_id/app_terminal/app_key/type 均必填；白名单外的键被忽略；同名 query/form 键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = EspierPrinterShopUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"name\":\"前台打印机\",\"distributor_id\":\"101\","
																			+ "\"app_terminal\":\"4004558888\",\"app_key\":\"abc123secret\","
																			+ "\"type\":\"yilianyun\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为更新后行恒 7 键。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID / 非法 id / 打印机名称 /"
								+ " 请选择所属店铺 / 请填写终端号 / 请填写应用密钥 / 打印机配置类型错误 / 设备已存在，请查看 / 店铺已设置，请查看 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EspierPrinterShopUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													EspierPrinterShopUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 为更新后行 7 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"name\":\"前台打印机\","
															+ "\"type\":\"yilianyun\",\"company_id\":1,\"distributor_id\":\"101\","
															+ "\"app_terminal\":\"4004558888\",\"app_key\":\"abc123secret\"}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "path id 非数字（嵌入 422，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"非法 id\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "行不存在/跨公司（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-shop-bound",
											summary = "店铺已绑其它打印机（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺已设置，请查看\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.printer.shop.updated】\","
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
	@Activated(routeAlias = "espier.printer.shop.updated")
	@PutMapping(value = "/shop/{id}", name = "更新商家易联云打印机")
	public ResponseEntity<ApiResult<Map<String, Object>>> updatePrinter(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "打印机主键 ID（必填；trim 后须可解析为 long，否则嵌入 422「非法 id」；行不存在/跨公司 → 「未查询到更新数据」）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("id") String id,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> raw = new LinkedHashMap<>();
		raw.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			raw.putAll(body);
		}
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		for (String key : Arrays.asList("name", "distributor_id", "app_terminal", "app_key", "type")) {
			if (raw.containsKey(key)) {
				merged.put(key, raw.get(key));
			}
		}
		long companyId = extractCompanyId(request);
		Map<String, Object> data = printerShopApplicationService.updatePrinter(companyId, id, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "删除商家易联云打印机",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封 {data:{message,status_code:401}}）；"
							+ "本方法不抛 UnauthorizedException，故无包装 401001 形态。company_id 由 JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」）。"
							+ "path 参数 id：trim 后 Long.parseLong 成功 → 按 company_id + id 精确匹配；**空白/非数字/long 溢出 → 静默直接返回（幂等成功）**。"
							+ "**无行数检查，幂等**：无匹配行也成功。本方法不抛 BadRequestException（类级 badRequest=DINGO_400 对本条不生效）。"
							+ "**成功为 HTTP 200 空响应体（ResponseEntity<Void>，无 ApiResult 信封）**。"
							+ "副作用（事务）：先按 500/页分页查出匹配行，对每行清理全部配置语种（langue.list）的多语言切片行，再 DELETE espier_printer 主表行。"
							+ "@Activated(espier.printer.shop.deleted) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "espier.printer.shop.deleted")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。**成功：空响应体**（ResponseEntity<Void>，无 ApiResult 信封；id 空白/非数字/溢出或无匹配行均幂等成功）。"
								+ "失败有 body（Dingo {data:{message,status_code}}）：422（未登录 / 无法获取公司ID）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysBizFailEnvelopeDoc.class,
													EspierPrinterShopDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（空响应体，无任何 JSON）",
											value = ""),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 公司 ID 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"无法获取公司ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【espier.printer.shop.deleted】\","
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
	@Activated(routeAlias = "espier.printer.shop.deleted")
	@DeleteMapping(value = "/shop/{id}", name = "删除商家易联云打印机")
	public ResponseEntity<Void> deletePrinter(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "打印机主键 ID（数字按 company_id + id 精确匹配；空白/非数字/long 溢出静默幂等成功；无匹配行也幂等成功）",
					required = true, example = "1", schema = @Schema(type = "string"))
					@PathVariable("id") String id) {
		long companyId = extractCompanyId(request);
		printerShopApplicationService.deletePrinter(companyId, id);
		return ResponseEntity.ok().build();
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

	private static boolean looseTrueForOpenFlag(Object v) {
		if (Boolean.TRUE.equals(v)) {
			return true;
		}
		if (v != null && "true".equals(String.valueOf(v).trim())) {
			return true;
		}
		return false;
	}
}
