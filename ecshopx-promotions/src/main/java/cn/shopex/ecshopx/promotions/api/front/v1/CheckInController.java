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

package cn.shopex.ecshopx.promotions.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.companys.language.CompanyLanguageResolver;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.ValuePresence;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.locale.RequestMessageLocale;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontCheckInCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontCheckInCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontCheckInListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.checkin.CheckInFrontCreateService;
import cn.shopex.ecshopx.promotions.service.checkin.CheckInFrontListService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-签到", description = "H5/wxapp 每日签到与签到记录")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("promotionsFrontV1CheckIn")
@RequestMapping("/api/v1/h5app/wxapp/promotion/checkin")
public class CheckInController {

	private static final ZoneId CHECKIN_ZONE = ZoneId.of("Asia/Shanghai");

	private final CheckInFrontCreateService checkInFrontCreateService;
	private final CheckInFrontListService checkInFrontListService;
	private final LangueProperties langueProperties;
	private final CompanyLanguageResolver companyLanguageResolver;

	public CheckInController(
			CheckInFrontCreateService checkInFrontCreateService,
			CheckInFrontListService checkInFrontListService,
			LangueProperties langueProperties,
			CompanyLanguageResolver companyLanguageResolver) {
		this.checkInFrontCreateService = checkInFrontCreateService;
		this.checkInFrontListService = checkInFrontListService;
		this.langueProperties = langueProperties;
		this.companyLanguageResolver = companyLanguageResolver;
	}

	@Operation(
			summary = "签到",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。"
							+ "**入参只有 check_day（@RequestParam，query 或 form 表单，不读 JSON body）**。"
							+ "**check_day 归一化为 yyyyMMdd（Asia/Shanghai）**：缺省/空白 → 今天；"
							+ "依次尝试 8 位数字 yyyyMMdd、yyyy-MM-dd、10 位 Unix 秒；"
							+ "**全部不匹配或非法日期 → 回落 1970-01-01（不报错）**。"
							+ "**副作用（@Transactional）**：同 company_id+user_id+create_time 查重（命中 → 嵌入 422「您已签到，无需重复操作」）→ "
							+ "统计**当月**签到数 → INSERT promotion_check_in（tag=当月数+1 的字符串）→ 回读（缺失 → 422「签到失败，请稍后重试」，回滚）。"
							+ "成功 data 恒 6 键（**id/company_id/user_id 为 int 窄化；create_time 是 yyyyMMdd 整数；tag 为字符串；无 updated**）。",
			operationId = "h5app.wxapp.promotion.checkin.create",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "check_day", required = false,
						description = "签到日（可选；缺省今天〔Asia/Shanghai〕）。接受 yyyyMMdd / yyyy-MM-dd / 10 位 Unix 秒；"
								+ "**其他格式或非法日期回落 1970-01-01，不报错**",
						example = "20261207", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 6 键签到记录。"
								+ "业务失败同 200：{data:{message,status_code:422}}（您已签到，无需重复操作 / 签到失败，请稍后重试）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontCheckInCreateSuccessEnvelopeDoc.class,
									PromotionsFrontCheckInCreateBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":501,\"company_id\":38,"
															+ "\"user_id\":102,\"create_time\":20261207,\"tag\":\"3\",\"created\":1765123200}}"),
									@ExampleObject(
											name = "fail-repeat",
											summary = "当日重复签到（嵌入 422）",
											value = "{\"data\":{\"message\":\"您已签到，无需重复操作\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-persist",
											summary = "回读缺失（嵌入 422，事务回滚）",
											value = "{\"data\":{\"message\":\"签到失败，请稍后重试\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 属性缺失/非正、claims.user_id 缺失/非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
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
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/create", name = "签到", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> createCheckIn(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "check_day", required = false) String checkDay) {
		long companyId = parseCompanyIdFromRequest(request);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parseAuthUserIdFromClaims(claims);
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		Locale locale = RequestMessageLocale.messageLocale(
				langueProperties, request, null, companyLanguageResolver.getDefaultLanguage(companyId));
		String checkDayYmd = normalizeCheckDayYmd(checkDay);
		Map<String, Object> row = checkInFrontCreateService.createCheckIn(companyId, userId, checkDayYmd, locale);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "签到列表",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。无 body。"
							+ "**check_type 决定区间（忽略大小写）**：month〔缺省〕→ start 缺省本月 1 号、end 缺省 **start 所在月月末**；"
							+ "week → start 缺省本周周一（Locale.CHINA）、end 缺省 **本周周日（按今天算，不跟随 start_date）**；"
							+ "其他值 → start 缺省今天、end 缺省与 start 同一天。"
							+ "start_date/end_date 依次尝试 yyyyMMdd / yyyy-MM-dd / 10 位 Unix 秒；"
							+ "**全部不匹配或非法日期 → 回落 1970-01-01（不报错）**。"
							+ "查询：promotion_check_in 按 company_id+user_id+create_time（yyyyMMdd 整数）闭区间；"
							+ "**无分页入参：list 固定第 1 页 100 条**，total_count 为区间全量计数（**可能大于 list.size()**）；**无 ORDER BY**。"
							+ "行 6 键（**id/company_id/user_id 为 Long**，区别于签到创建端的 int 窄化；无 updated）。副作用：无（只读）。",
			operationId = "h5app.wxapp.promotion.checkin.getlist",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "check_type", required = false,
						description = "区间类型（可选；缺省 month；忽略大小写；非 month/week 的其他值按「单日」处理）",
						schema = @Schema(type = "string", defaultValue = "month"), example = "month"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "start_date", required = false,
						description = "区间起（可选；缺省随 check_type；接受 yyyyMMdd / yyyy-MM-dd / 10 位 Unix 秒；非法 → 1970-01-01）",
						example = "20261201", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "end_date", required = false,
						description = "区间止（可选；缺省随 check_type；格式同上；非法 → 1970-01-01）",
						example = "20261231", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（list 固定前 100 条；无记录 → []）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontCheckInListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":[{"
															+ "\"id\":501,\"company_id\":38,\"user_id\":102,\"create_time\":20261206,"
															+ "\"tag\":\"2\",\"created\":1765036800},{"
															+ "\"id\":502,\"company_id\":38,\"user_id\":102,\"create_time\":20261207,"
															+ "\"tag\":\"3\",\"created\":1765123200}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "区间内无签到",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 属性缺失/非正、claims.user_id 缺失/非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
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
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/getlist", name = "签到列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getCheckInList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "check_type", required = false) String checkType,
			@RequestParam(name = "start_date", required = false) String startDate,
			@RequestParam(name = "end_date", required = false) String endDate) {
		long companyId = parseCompanyIdFromRequest(request);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parseAuthUserIdFromClaims(claims);
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		Map<String, Object> result =
				checkInFrontListService.getCheckInList(companyId, userId, checkType, startDate, endDate);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static String normalizeCheckDayYmd(String checkDay) {
		if (!ValuePresence.hasEffectiveValue(checkDay)) {
			return DateTimeFormatter.BASIC_ISO_DATE.format(LocalDate.now(CHECKIN_ZONE));
		}
		String t = checkDay.trim();
		LocalDate resolved = null;
		if (t.matches("^\\d{8}$")) {
			try {
				int y = Integer.parseInt(t.substring(0, 4));
				int m = Integer.parseInt(t.substring(4, 6));
				int d = Integer.parseInt(t.substring(6, 8));
				resolved = LocalDate.of(y, m, d);
			} catch (NumberFormatException | DateTimeException e) {
				resolved = null;
			}
		}
		if (resolved == null && t.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
			try {
				resolved = LocalDate.parse(t, DateTimeFormatter.ISO_LOCAL_DATE);
			} catch (DateTimeParseException e) {
				resolved = null;
			}
		}
		if (resolved == null && t.matches("^\\d{10}$")) {
			try {
				long sec = Long.parseLong(t);
				resolved = LocalDate.ofInstant(Instant.ofEpochSecond(sec), CHECKIN_ZONE);
			} catch (DateTimeException | NumberFormatException e) {
				resolved = null;
			}
		}
		if (resolved == null) {
			resolved = LocalDate.ofInstant(Instant.EPOCH, CHECKIN_ZONE);
		}
		return DateTimeFormatter.BASIC_ISO_DATE.format(resolved);
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	private static long parseAuthUserIdFromClaims(Map<String, Object> claims) {
		Object v = claims == null ? null : claims.get("user_id");
		if (v == null) {
			return 0L;
		}
		try {
			long id = (v instanceof Number n) ? n.longValue() : Long.parseLong(String.valueOf(v).trim());
			return id > 0L ? id : 0L;
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return companyId;
	}
}
