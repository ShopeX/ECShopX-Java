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

package cn.shopex.ecshopx.selfservice.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontCancelRecordUnauthorizedEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontSelfformDateListBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontSelfformDateListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontSelfformDateListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontSelfformStatisticalAnalysisBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontSelfformStatisticalAnalysisBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontSelfformStatisticalAnalysisSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.service.UserDailyRecordDateListService;
import cn.shopex.ecshopx.selfservice.service.UserDailyRecordPersonalRecordService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.context.MessageSource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-自助表单", description = "H5/wxapp 自助表单（体检等）记录日期与统计分析")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("selfserviceFrontV1FormTemplate")
@RequestMapping("/api/v1/h5app")
public class FormTemplateController {

	private final UserDailyRecordDateListService userDailyRecordDateListService;
	private final UserDailyRecordPersonalRecordService userDailyRecordPersonalRecordService;
	private final MessageSource messageSource;

	public FormTemplateController(
			UserDailyRecordDateListService userDailyRecordDateListService,
			UserDailyRecordPersonalRecordService userDailyRecordPersonalRecordService,
			MessageSource messageSource) {
		this.userDailyRecordDateListService = userDailyRecordDateListService;
		this.userDailyRecordPersonalRecordService = userDailyRecordPersonalRecordService;
		this.messageSource = messageSource;
	}

	@Operation(
			summary = "自助表单分析",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）。无 body。"
							+ "**user_id 恒取认证 claims，绝不信任 query**（ECX-10852）；"
							+ "claims 无有效 user_id → 直接返回 {list:[],keyindex:[]}（不校验 days 上限）。"
							+ "**days 缺省/空白/\"0\" → 5**；非整数 → 嵌入 400「days 格式不正确」；"
							+ "**>10 → 嵌入 422「只能获取10天以内的统计数据」**；负数不报错（落到 limit=0）。"
							+ "**timeChoosed 为 yyyyMMdd 截止日**：缺省/空白 → 今天（**JVM 默认时区**），"
							+ "字面 \"undefined\" 同样取今天；其余值长度≠8/非整数/非法日期 → 嵌入 400「timeChoosed 格式不正确」。"
							+ "**shop_id** 空白或 0 → 不筛门店；非整数 → 嵌入 400「shop_id 格式不正确」。"
							+ "**form_type 缺省 physical，且必须恰为 \"physical\"**，否则 temp_id=0 → 直接空结果；"
							+ "temp_id 取自 Redis settingPhysical:{companyId}（缺失/非数字 → 0，同样空结果）。"
							+ "查询按 company_id + user_id + temp_id + record_date ≤ 截止日（可选 shop_id），"
							+ "record_date 倒序、id 倒序取前 days 条。"
							+ "**data 恒 2 键 {list, keyindex}**，元素同构：fieldname/fieldkey/fieldvalue 恒有，"
							+ "**thisweek（下标 0）/lastweek（下标 1）为条件键**；"
							+ "fieldvalue 为稠密数组，**该字段未出现的记录下标为 null**；"
							+ "keyindex 是 list 的子集（form_data 行 key_index 松散真值：true/非 0 数字/非空非 \"0\" 字符串）。"
							+ "数值宽松解析（字符串 trim 后 parseDouble，失败 → 0.0）；"
							+ "form_data 空/非法 JSON/非数组的记录跳过但**仍占用记录下标**。"
							+ "副作用：无（只读 SELECT + Redis 读）。",
			operationId = "h5app.wxapp.selfform.statisticalanalysis",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "days", required = false,
						description = "统计天数（**缺省/空白/\"0\" → 5；上限 10**，超出 → 嵌入 422；非整数 → 嵌入 400）",
						example = "5", schema = @Schema(type = "string", defaultValue = "5")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "timeChoosed", required = false,
						description = "截止日 yyyyMMdd（**缺省/空白/字面 \"undefined\" → 今天，JVM 默认时区**；"
								+ "其余值须为 8 位合法日期，否则嵌入 400）",
						example = "20261207", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "form_type", required = false,
						description = "表单类型（**缺省 physical；仅 \"physical\" 会读体检模板设置**，其他值 → temp_id=0 → 空结果）",
						example = "physical", schema = @Schema(type = "string", defaultValue = "physical")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "shop_id", required = false,
						description = "门店 ID（**空白或 0 → 不筛门店**；非整数 → 嵌入 400「shop_id 格式不正确」）",
						example = "0", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={list,keyindex}。"
								+ "参数失败同 200：data.status_code=400；days>10 同 200：data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SelfserviceFrontSelfformStatisticalAnalysisSuccessEnvelopeDoc.class,
									SelfserviceFrontSelfformStatisticalAnalysisBadRequestEnvelopeDoc.class,
									SelfserviceFrontSelfformStatisticalAnalysisBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "两个字段：weight 两条记录都有；height 仅最新记录有（无 lastweek）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":["
															+ "{\"fieldname\":\"体重\",\"fieldkey\":\"weight\","
															+ "\"fieldvalue\":[62.5,63.0],\"thisweek\":62.5,\"lastweek\":63.0},"
															+ "{\"fieldname\":\"身高\",\"fieldkey\":\"height\","
															+ "\"fieldvalue\":[175.0],\"thisweek\":175.0}],\"keyindex\":["
															+ "{\"fieldname\":\"体重\",\"fieldkey\":\"weight\","
															+ "\"fieldvalue\":[62.5,63.0],\"thisweek\":62.5,\"lastweek\":63.0}]}}"),
									@ExampleObject(
											name = "success-sparse",
											summary = "字段只在次新记录出现：fieldvalue[0]=null，且无 thisweek",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":["
															+ "{\"fieldname\":\"血压\",\"fieldkey\":\"pressure\","
															+ "\"fieldvalue\":[null,120.0],\"lastweek\":120.0}],\"keyindex\":[]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未登录 / temp_id=0 / 无记录 / form_data 全不可解析",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"keyindex\":[]}}"),
									@ExampleObject(
											name = "fail-days-limit",
											summary = "days>10（嵌入 422）",
											value = "{\"data\":{\"message\":\"只能获取10天以内的统计数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-time-choosed",
											summary = "timeChoosed 非 8 位合法日期（嵌入 400）",
											value = "{\"data\":{\"message\":\"timeChoosed 格式不正确\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（JWT 缺失/非法）→ "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；"
								+ "**方法体自身不抛 401**（无 user_id 走空结果）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(
										implementation = SelfserviceFrontCancelRecordUnauthorizedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(
										implementation = cn.shopex.ecshopx.espier.api.front.v1.doc
												.EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SelfserviceFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/selfform/statisticalAnalysis", name = "自助表单分析")
	public ResponseEntity<ApiResult<Map<String, Object>>> statisticalAnalysis(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "days", required = false) String daysRaw,
			@RequestParam(value = "timeChoosed", required = false) String timeChoosed,
			@RequestParam(value = "form_type", required = false, defaultValue = "physical") String formType,
			@RequestParam(value = "shop_id", required = false) String shopIdRaw,
			@Parameter(hidden = true) Locale locale) {
		int size = parseDaysPageSize(daysRaw);
		// Uses JVM default time zone for calendar-day grouping when no explicit TZ is configured.
		int todayYmdInt =
				Integer.parseInt(LocalDate.now(ZoneId.systemDefault()).format(DateTimeFormatter.BASIC_ISO_DATE));
		int recordDateLte = todayYmdInt;
		if (timeChoosed == null || !"undefined".equals(timeChoosed)) {
			recordDateLte = parseYmdIntOrDefault(timeChoosed, todayYmdInt);
		}
		long companyId = resolveCompanyId(request);
		// ECX-10852: never trust query user_id; always bind to authenticated member.
		long userId = parseClaimsUserId(request);
		Long shopId = resolveShopIdForQuery(shopIdRaw);
		if (userId <= 0L) {
			LinkedHashMap<String, Object> emptyPayload = new LinkedHashMap<>();
			emptyPayload.put("list", new ArrayList<>());
			emptyPayload.put("keyindex", new ArrayList<>());
			return ResponseEntity.ok(ApiResult.ok(emptyPayload));
		}
		if (size > 10) {
			throw new ResourceException(
					messageSource.getMessage(
							"selfservice.user_daily_record.only_get_statistics_within_10_days", null, locale));
		}
		Map<String, Object> data =
				userDailyRecordPersonalRecordService.statisticalAnalysis(
						companyId, userId, size, recordDateLte, shopId, formType);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "自助表单日期列表",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）。无 body。"
							+ "**claims 无有效 user_id → 直接返回 {list:[],total_count:0}**（不解析分页、不查库，不报错）。"
							+ "**page 缺省 1**（解析后 ≤0 归 1）、**pageSize 缺省 100**；"
							+ "**pageSize ≤0 表示不分页**（SQL 不带 LIMIT，返回全部日期）；"
							+ "page/pageSize 非整数 → BadRequestException，类级 badRequest=DINGO_400 → "
							+ "**HTTP 仍 200** 的 {data:{message:\"page 格式不正确\"/\"pageSize 格式不正确\",status_code:400}}（无 code 键）。"
							+ "**form_type 缺省 physical，且必须恰为 \"physical\"**（区分大小写）；"
							+ "其余取值使 temp_id=0，等价于查 temp_id=0 的记录。"
							+ "temp_id 来自 Redis settingPhysical:{companyId} 的 temp_id（缺失/非数字/解析失败 → 0）。"
							+ "查询恒按 company_id + temp_id + 认证 user_id 过滤，按 record_date 去重倒序。"
							+ "**data 恒 2 键 {list, total_count}**；total_count 为 **long** 去重日期数；"
							+ "list 元素恒 2 键 {record_date(yyyyMMdd 整数), record_date_str(yyyy-MM-dd)}；"
							+ "脏数据无法按 yyyyMMdd 解析 → 嵌入 422「record_date 数据异常」。"
							+ "副作用：无（只读 SELECT + Redis 读）。",
			operationId = "h5app.wxapp.selfform.physical.datelist",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "form_type", required = false,
						description = "表单类型（**缺省 physical；仅 \"physical\" 会读体检模板设置**，其他值使 temp_id=0）",
						example = "physical", schema = @Schema(type = "string", defaultValue = "physical")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（**缺省 1**；解析后 ≤0 归 1；非整数 → 嵌入 400「page 格式不正确」）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（**缺省 100；≤0 表示不分页返回全部**；非整数 → 嵌入 400「pageSize 格式不正确」）",
						example = "100", schema = @Schema(type = "string", defaultValue = "100"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={list,total_count}。"
								+ "参数失败同 200：data.status_code=400；业务失败同 200：data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SelfserviceFrontSelfformDateListSuccessEnvelopeDoc.class,
									SelfserviceFrontSelfformDateListBadRequestEnvelopeDoc.class,
									SelfserviceFrontSelfformDateListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "两天记录（倒序）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":["
															+ "{\"record_date\":20261207,\"record_date_str\":\"2026-12-07\"},"
															+ "{\"record_date\":20261206,\"record_date_str\":\"2026-12-06\"}],"
															+ "\"total_count\":2}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无记录 / claims 无 user_id / 分页越界",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 非整数（嵌入 400）",
											value = "{\"data\":{\"message\":\"page 格式不正确\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-record-date",
											summary = "库内日期脏数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"record_date 数据异常\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（JWT 缺失/非法）→ "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；"
								+ "**方法体自身不抛 401**（无 user_id 走空列表）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(
										implementation = SelfserviceFrontCancelRecordUnauthorizedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(
										implementation = cn.shopex.ecshopx.espier.api.front.v1.doc
												.EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SelfserviceFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/selfform/physical/datelist", name = "自助表单日期列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRecordDateList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "form_type", required = false, defaultValue = "physical") String formType,
			@RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@RequestParam(value = "pageSize", required = false, defaultValue = "100") String pageSizeRaw) {
		long companyId = resolveCompanyId(request);
		long userId = parseClaimsUserId(request);
		if (userId <= 0L) {
			LinkedHashMap<String, Object> empty = new LinkedHashMap<>();
			empty.put("list", new ArrayList<>());
			empty.put("total_count", 0L);
			return ResponseEntity.ok(ApiResult.ok(empty));
		}
		int page = parsePage(pageRaw);
		int pageSize = parsePageSize(pageSizeRaw);
		Map<String, Object> data =
				userDailyRecordDateListService.getRecordDateList(companyId, formType, Long.valueOf(userId), page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parseDaysPageSize(String daysRaw) {
		if (daysRaw == null || !StringUtils.hasText(daysRaw.trim())) {
			return 5;
		}
		String t = daysRaw.trim();
		if ("0".equals(t)) {
			return 5;
		}
		int v;
		try {
			v = Integer.parseInt(t);
		} catch (NumberFormatException ex) {
			throw new BadRequestException("days 格式不正确");
		}
		if (v == 0) {
			return 5;
		}
		return v;
	}

	private static int parseYmdIntOrDefault(String raw, int defaultYmd) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			return defaultYmd;
		}
		String t = raw.trim();
		if (t.length() != 8) {
			throw new BadRequestException("timeChoosed 格式不正确");
		}
		int v;
		try {
			v = Integer.parseInt(t);
		} catch (NumberFormatException ex) {
			throw new BadRequestException("timeChoosed 格式不正确");
		}
		try {
			LocalDate.parse(t, DateTimeFormatter.BASIC_ISO_DATE);
		} catch (DateTimeParseException ex) {
			throw new BadRequestException("timeChoosed 格式不正确");
		}
		return v;
	}

	private static Long resolveShopIdForQuery(String shopIdRaw) {
		if (!StringUtils.hasText(shopIdRaw)) {
			return null;
		}
		try {
			long v = Long.parseLong(shopIdRaw.trim());
			if (v == 0L) {
				return null;
			}
			return v;
		} catch (NumberFormatException ex) {
			throw new BadRequestException("shop_id 格式不正确");
		}
	}

	private static long parseClaimsUserId(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> claims)) {
			return 0L;
		}
		return parseLongClaim(claims, "user_id");
	}

	private static long resolveCompanyId(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> claims) {
			long fromClaims = parseLongClaim(claims, "company_id");
			if (fromClaims > 0L) {
				return fromClaims;
			}
		}
		Object cid = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		if (cid instanceof Number n) {
			return n.longValue();
		}
		if (cid instanceof String s && StringUtils.hasText(s)) {
			try {
				return Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		return 0L;
	}

	private static long parseLongClaim(Map<?, ?> claims, String key) {
		if (!claims.containsKey(key)) {
			return 0L;
		}
		Object v = claims.get(key);
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		if (v instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				return 0L;
			}
			try {
				return Long.parseLong(t);
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		String t = String.valueOf(v).trim();
		if (t.isEmpty()) {
			return 0L;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static int parsePage(String pageRaw) {
		int page;
		try {
			page = Integer.parseInt(pageRaw.trim());
		} catch (NumberFormatException ex) {
			throw new BadRequestException("page 格式不正确");
		}
		if (page <= 0) {
			return 1;
		}
		return page;
	}

	private static int parsePageSize(String pageSizeRaw) {
		try {
			return Integer.parseInt(pageSizeRaw.trim());
		} catch (NumberFormatException ex) {
			throw new BadRequestException("pageSize 格式不正确");
		}
	}
}
