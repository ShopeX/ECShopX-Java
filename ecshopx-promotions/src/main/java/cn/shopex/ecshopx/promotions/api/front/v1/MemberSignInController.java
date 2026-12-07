package cn.shopex.ecshopx.promotions.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSignInCalendarSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSignInCalendarWeekFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSignInProgressSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSignInRecordsMonthFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSignInRecordsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSignInReminderSaveBody400EnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSignInReminderSaveBodyDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSignInReminderSaveFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSignInReminderSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSignInSubscribeCallbackBodyDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontBargainListParam400EnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSignInRewardsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSignInSignConflictEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSignInSignSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontSignInSubscribeCallbackFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.membersignin.MemberSignInCalendarService;
import cn.shopex.ecshopx.promotions.service.membersignin.MemberSignInQueryService;
import cn.shopex.ecshopx.promotions.service.membersignin.MemberSignInReminderService;
import cn.shopex.ecshopx.promotions.service.membersignin.MemberSignInSignService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-会员签到", description = "H5/wxapp 会员签到活动、进度、记录与奖励")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("promotionsFrontV1MemberSignIn")
@RequestMapping("/api/v1/h5app/wxapp/promotion/member-signin")
public class MemberSignInController {

	private final MemberSignInCalendarService calendarService;
	private final MemberSignInSignService signService;
	private final MemberSignInQueryService queryService;
	private final MemberSignInReminderService reminderService;

	public MemberSignInController(
			MemberSignInCalendarService calendarService,
			MemberSignInSignService signService,
		 MemberSignInQueryService queryService,
			MemberSignInReminderService reminderService) {
		this.calendarService = calendarService;
		this.signService = signService;
		this.queryService = queryService;
		this.reminderService = reminderService;
	}

	@Operation(
			summary = "会员签到自然周日历",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。无 body。"
							+ "**week_start 可选**：缺省取「今天所在周的周一」（公司业务时区）；"
							+ "显式传值须为 **yyyy-MM-dd 且确为周一**，否则嵌入 422「周起始日期无效」。"
							+ "data 基础 5 键 + **条件键 current_activity_id**（有进行中活动才出现）；days **恒 7 元素**（周一→周日）。"
							+ "日元素：signed（未来日恒 false）、**daily_points 与 display 均可为 null**"
							+ "（积分>0 → display=\"+{积分}\"；已签但无积分 → \"已签\"；其余 null）、条件 activity_seq。"
							+ "**副作用（GET 但有写）**：入口先执行提醒惰性兜底 ensureArmed，"
							+ "内部可能 **UPDATE 签到提醒行并派发延迟推送 Job**（异常被吞，不影响响应）；其余为只读查询。",
			operationId = "h5app.wxapp.promotion.member-signin.calendar",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "week_start", required = false,
						description = "周起始日（可选；缺省本周周一；显式值须为 yyyy-MM-dd 且是周一，否则嵌入 422「周起始日期无效」）",
						example = "2026-12-07", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={week_start,week_end,signed_today,rule_desc,days}（+ 条件 current_activity_id）。"
								+ "参数失败同 200：{data:{message:周起始日期无效,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontSignInCalendarSuccessEnvelopeDoc.class,
									PromotionsFrontSignInCalendarWeekFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "自然周（days 节选 3 天，实际恒 7 天）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"week_start\":\"2026-12-07\","
															+ "\"week_end\":\"2026-12-13\",\"signed_today\":true,\"current_activity_id\":8,"
															+ "\"rule_desc\":\"连续签到有额外奖励\",\"days\":["
															+ "{\"date\":\"2026-12-07\",\"signed\":true,\"daily_points\":10,"
															+ "\"display\":\"+10\",\"activity_seq\":3},"
															+ "{\"date\":\"2026-12-08\",\"signed\":false,\"daily_points\":null,"
															+ "\"display\":null},"
															+ "{\"date\":\"2026-12-09\",\"signed\":false,\"daily_points\":5,"
															+ "\"display\":\"+5\"}]}}"),
									@ExampleObject(
											name = "fail-week",
											summary = "week_start 非周一（嵌入 422）",
											value = "{\"data\":{\"message\":\"周起始日期无效\",\"status_code\":422}}")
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
	@GetMapping(value = "/calendar", name = "会员签到自然周日历", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getCalendar(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "week_start", required = false) String weekStart) {
		long companyId = MemberSignInFrontSupport.readCompanyId(request);
		long userId = MemberSignInFrontSupport.readUserId(request);
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		return ResponseEntity.ok(
				ApiResult.ok(calendarService.getCalendar(companyId, userId, weekStart, locale)));
	}

	@Operation(
			summary = "会员签到提交",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。**无入参**（不读 query/body）。"
							+ "**当日重复签到 → 真实 HTTP 409**（先查重、INSERT 唯一键冲突同样转 409），"
							+ "体为 Dingo {data:{message:今日已签到,status_code:409}}。"
							+ "**副作用（写）**：INSERT member_signin_record；配置积分>0 时加积分 + UPDATE 记录 + 记每日发放流水；"
							+ "有进行中活动时 UPSERT 进度行并回写 activity_id/activity_seq，再对达标档位发放奖励（发券/加积分 + 写发放流水）。"
							+ "data 基础 3 键：signed_today 恒 true；**daily_points 配置≤0 → null**；**activity 无进行中活动 → null**；"
							+ "**new_grants 为条件键**（本次有成功档位发放且无任何失败才出现）。",
			operationId = "h5app.wxapp.promotion.member-signin.sign")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={signed_today,daily_points,activity}（+ 条件 new_grants）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontSignInSignSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-with-grant",
											summary = "签到并达成档位",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"signed_today\":true,"
															+ "\"daily_points\":10,\"activity\":{\"id\":8,\"name\":\"双十二签到\",\"progress_count\":3},"
															+ "\"new_grants\":[{\"tier_count\":3,\"title\":\"连续签到3天\","
															+ "\"reward_items\":[{\"type\":\"points\",\"amount\":100}]}]}}"),
									@ExampleObject(
											name = "success-no-activity",
											summary = "无进行中活动且未配置积分",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"signed_today\":true,"
															+ "\"daily_points\":null,\"activity\":null}}")
								})),
		@ApiResponse(
				responseCode = "409",
				description =
						"真实 HTTP 409：当日已签到（查重命中或 INSERT 唯一键冲突）→ ConflictException → "
								+ "类级 @DingoResponse → dingoStyleErrorHttp → {data:{message:今日已签到,status_code:409}}（无 code/msg 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontSignInSignConflictEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "already-signed",
												value = "{\"data\":{\"message\":\"今日已签到\",\"status_code\":409}}"))),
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/积分服务异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/sign", name = "会员签到提交", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> sign(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = MemberSignInFrontSupport.readCompanyId(request);
		long userId = MemberSignInFrontSupport.readUserId(request);
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		return ResponseEntity.ok(ApiResult.ok(signService.sign(companyId, userId, locale)));
	}

	@Operation(
			summary = "会员签到活动进度",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。**无入参**（无 query/body 业务键）。"
							+ "查询：取该公司**第一条进行中**的签到活动；progress_count 取 member_signin_activity_progress 单行（无行 → 0）；"
							+ "period_days = 结束日 − 开始日 + 1（公司业务时区）；tiers 按 tier_count 升序，"
							+ "**points_reward / coupon_summary（及其 title）均为条件键**（值 >0 / 标题非空白才出现）。"
							+ "tier.status：未达标或无发放记录 → not_reached；PENDING → processing；FAILED → failed；其余 → granted。"
							+ "**无进行中活动 → data={progress_count:0, activity:null}**。副作用：无（只读）。无业务 400/422 分支。",
			operationId = "h5app.wxapp.promotion.member-signin.activity.progress")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={progress_count,activity}（无进行中活动时 activity 为 null）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontSignInProgressSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"progress_count\":3,\"activity\":{"
															+ "\"id\":8,\"name\":\"双十二签到\",\"begin_time\":1765296000,\"end_time\":1765555200,"
															+ "\"progress_count\":3,\"period_days\":4,\"tiers\":["
															+ "{\"tier_count\":3,\"points_reward\":100,\"status\":\"granted\"},"
															+ "{\"tier_count\":5,\"coupon_summary\":{\"id\":20,\"title\":\"满100减10\"},"
															+ "\"status\":\"not_reached\"}]}}}"),
									@ExampleObject(
											name = "success-no-activity",
											summary = "无进行中活动",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"progress_count\":0,\"activity\":null}}")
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
	@GetMapping(value = "/activity/progress", name = "会员签到活动进度", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityProgress(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = MemberSignInFrontSupport.readCompanyId(request);
		long userId = MemberSignInFrontSupport.readUserId(request);
		return ResponseEntity.ok(ApiResult.ok(queryService.getActivityProgress(companyId, userId)));
	}

	@Operation(
			summary = "会员签到月记录",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。无 body。"
							+ "**month 必填**（yyyy-MM）：缺失/空白/格式非法 → 嵌入 422「月份参数无效」。"
							+ "data 恒 2 键 {month,days}；**days 覆盖该月每一天**（28–31 元素，日期升序）。"
							+ "**与 /calendar 的差异**：本端点日元素**多 day_status**（future/signed/today/missed），"
							+ "且**不触发提醒兜底写**（纯只读）。"
							+ "daily_points 与 display 均可为 null（积分>0 → \"+{积分}\"；已签无积分 → \"已签\"；其余 null）；"
							+ "activity_seq 为条件键。副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.promotion.member-signin.records",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "month", required = true,
						description = "月份（**必填**；yyyy-MM，否则嵌入 422「月份参数无效」）",
						example = "2026-12", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={month,days}（days 覆盖整月）。"
								+ "参数失败同 200：{data:{message:月份参数无效,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontSignInRecordsSuccessEnvelopeDoc.class,
									PromotionsFrontSignInRecordsMonthFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "月记录（days 节选 3 天，实际覆盖整月）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"month\":\"2026-12\",\"days\":["
															+ "{\"date\":\"2026-12-01\",\"signed\":true,\"daily_points\":10,"
															+ "\"display\":\"+10\",\"day_status\":\"signed\",\"activity_seq\":1},"
															+ "{\"date\":\"2026-12-02\",\"signed\":false,\"daily_points\":null,"
															+ "\"display\":null,\"day_status\":\"missed\"},"
															+ "{\"date\":\"2026-12-31\",\"signed\":false,\"daily_points\":5,"
															+ "\"display\":\"+5\",\"day_status\":\"future\"}]}}"),
									@ExampleObject(
											name = "fail-month",
											summary = "month 缺失/格式非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"月份参数无效\",\"status_code\":422}}")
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
	@GetMapping(value = "/records", name = "会员签到月记录", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getRecords(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "month") String month) {
		long companyId = MemberSignInFrontSupport.readCompanyId(request);
		long userId = MemberSignInFrontSupport.readUserId(request);
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		return ResponseEntity.ok(
				ApiResult.ok(queryService.getMonthlyRecords(companyId, userId, month, locale)));
	}

	@Operation(
			summary = "会员签到奖励记录",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。无 body。"
							+ "activity_id 可选（**声明为 Long，非整数 → 真实 HTTP 400 标准 ApiResult「参数类型错误: activity_id」**；>0 才作为过滤条件）。"
							+ "page/page_size 宽松解析：空白/非整数 → 1/20；page=max(1,…)；**page_size=min(100,max(1,…))，超限截断不报错**。"
							+ "查询 member_signin_reward_grant：company_id+user_id+**status 恒 GRANTED（只返回已发放）**，id DESC 分页。"
							+ "data 恒 4 键 {list,total_count,page,page_size}；行 4 固定键 + 4 条件键"
							+ "（activity_id/activity_name/title/tier_count）；record_type 空值回落 tier。"
							+ "reward_items 由快照 JSON 解析（旧格式由 points/coupon_id 合成；解析失败 → []），"
							+ "**type=coupon 且缺 title 时按 coupon_id 回填券名**。副作用：无（只读）。",
			operationId = "h5app.wxapp.promotion.member-signin.rewards",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "activity_id", required = false,
						description = "活动 ID 过滤（可选；**非整数 → 真实 400「参数类型错误: activity_id」**；≤0 时忽略该过滤）",
						schema = @Schema(type = "integer", format = "int64"), example = "8"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（可选；缺省 1；空白/非整数 → 1；负数/0 → 1）",
						schema = @Schema(type = "string", defaultValue = "1"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_size", required = false,
						description = "每页条数（可选；缺省 20；空白/非整数 → 20；**上限 100，超限截断**）",
						schema = @Schema(type = "string", defaultValue = "20"), example = "20")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={list,total_count,page,page_size}（只含已发放奖励；无记录 → list=[]）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontSignInRewardsSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"id\":9001,\"record_type\":\"tier\",\"activity_id\":8,"
															+ "\"activity_name\":\"双十二签到\",\"title\":\"连续签到3天\",\"tier_count\":3,"
															+ "\"reward_items\":[{\"type\":\"points\",\"amount\":100},"
															+ "{\"type\":\"coupon\",\"coupon_id\":20,\"title\":\"满100减10\"}],"
															+ "\"created\":1765123200}],\"total_count\":1,\"page\":1,\"page_size\":20}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无已发放奖励",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0,"
															+ "\"page\":1,\"page_size\":20}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：activity_id 非整数 → MethodArgumentTypeMismatchException → "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: activity_id\"}（data 省略，非 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontBargainListParam400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: activity_id\"}"))),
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
	@GetMapping(value = "/rewards", name = "会员签到奖励记录", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getRewards(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "activity_id", required = false) Long activityId,
			@RequestParam(name = "page", required = false) String page,
			@RequestParam(name = "page_size", required = false) String pageSize) {
		long companyId = MemberSignInFrontSupport.readCompanyId(request);
		long userId = MemberSignInFrontSupport.readUserId(request);
		return ResponseEntity.ok(
				ApiResult.ok(queryService.getRewards(companyId, userId, activityId, page, pageSize)));
	}

	@Operation(
			summary = "会员签到提醒状态",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。**无入参**（无 query/body 业务键）。"
							+ "查询 member_signin_reminder 单行；**无记录时构造内存默认行（enabled=false、subscribe_accepted=false），不落库**。"
							+ "data 恒 4 键：subscribed = enabled && subscribe_accepted；"
							+ "**next_push_time 未排程时为 null**。"
							+ "副作用：无（只读 SELECT；写操作在 PUT /reminder 与订阅回调端）。无业务 400/422 分支。",
			operationId = "h5app.wxapp.promotion.member-signin.reminder")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data 恒 4 键提醒状态。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontSignInReminderSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-subscribed",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"enabled\":true,"
															+ "\"subscribe_accepted\":true,\"subscribed\":true,\"next_push_time\":1765200000}}"),
									@ExampleObject(
											name = "success-default",
											summary = "无提醒记录（默认关闭，未排程）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"enabled\":false,"
															+ "\"subscribe_accepted\":false,\"subscribed\":false,\"next_push_time\":null}}")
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
	@GetMapping(value = "/reminder", name = "会员签到提醒状态", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getReminder(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = MemberSignInFrontSupport.readCompanyId(request);
		long userId = MemberSignInFrontSupport.readUserId(request);
		return ResponseEntity.ok(ApiResult.ok(reminderService.getReminder(companyId, userId)));
	}

	@Operation(
			summary = "会员签到提醒开关",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。"
							+ "**@FlexibleBody 未设 required=false**：JSON CT 下空体 → 嵌入 422「请求体不能为空」；"
							+ "**非法 JSON → 真实 HTTP 400 标准 ApiResult「请求体格式错误」**；非 JSON CT 走 form/multipart。"
							+ "**只读 enabled 一键**（宽松布尔：Boolean 原值；\"1\" 或忽略大小写 \"true\" → true；其余一律 false）。"
							+ "**开启前置**：subscribe_accepted 须已为 true，否则嵌入 422「请先授权订阅消息后再开启提醒」。"
							+ "**副作用（@Transactional）**：INSERT/UPDATE member_signin_reminder；"
							+ "关闭时清空 next_push_time 撤销排程；开启时 scheduleNextPush **再次 UPDATE 并派发延迟推送 Job**"
							+ "（投递失败会回滚 next_push_time）。"
							+ "成功 data 恒 4 键（同 GET /reminder：enabled/subscribe_accepted/subscribed/next_push_time）。",
			operationId = "h5app.wxapp.promotion.member-signin.reminder.put",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "提醒开关入参（enabled 单键；JSON / form / multipart 均可）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsFrontSignInReminderSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-on",
														summary = "开启提醒（须已授权订阅）",
														value = "{\"enabled\":true}"),
												@ExampleObject(
														name = "body-off",
														summary = "关闭提醒（撤销排程）",
														value = "{\"enabled\":\"0\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 4 键提醒状态。"
								+ "业务失败同 200：{data:{message,status_code:422}}（请先授权订阅消息后再开启提醒 / 请求体不能为空）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontSignInReminderSuccessEnvelopeDoc.class,
									PromotionsFrontSignInReminderSaveFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-on",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"enabled\":true,"
															+ "\"subscribe_accepted\":true,\"subscribed\":true,\"next_push_time\":1765200000}}"),
									@ExampleObject(
											name = "success-off",
											summary = "关闭（next_push_time 置 null）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"enabled\":false,"
															+ "\"subscribe_accepted\":true,\"subscribed\":false,\"next_push_time\":null}}"),
									@ExampleObject(
											name = "fail-subscribe",
											summary = "未授权订阅却开启（嵌入 422）",
											value = "{\"data\":{\"message\":\"请先授权订阅消息后再开启提醒\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-empty-body",
											summary = "空请求体（嵌入 422）",
											value = "{\"data\":{\"message\":\"请求体不能为空\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：JSON CT 下请求体非法 JSON → HttpMessageNotReadableException → "
								+ "标准 ApiResult {code:400,msg:\"请求体格式错误\"}（data 省略，非 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontSignInReminderSaveBody400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-json",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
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
	@PutMapping(value = "/reminder", name = "会员签到提醒开关", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> saveReminder(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		long companyId = MemberSignInFrontSupport.readCompanyId(request);
		long userId = MemberSignInFrontSupport.readUserId(request);
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		return ResponseEntity.ok(
				ApiResult.ok(reminderService.saveReminder(companyId, userId, body, locale)));
	}

	@PostMapping(
			value = "/reminder/subscribe-callback",
			name = "会员签到订阅回写",
			produces = MediaType.APPLICATION_JSON_VALUE)
	@Operation(
			summary = "会员签到订阅回写",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。"
							+ "**@FlexibleBody 未设 required=false**：空体 → 嵌入 422「请求体不能为空」；"
							+ "**非法 JSON → 真实 HTTP 400 标准 ApiResult「请求体格式错误」**。"
							+ "**读 accepted 与 template_id 两键**：accepted 缺失时**以 template_id 非空白推断**；"
							+ "给出时按宽松布尔（\"1\"/忽略大小写 \"true\" → true，其余 false）。"
							+ "判定为 true 但 template_id 空白 → 嵌入 422「缺少订阅消息模板ID」。"
							+ "**副作用（@Transactional）**：INSERT/UPDATE member_signin_reminder；"
							+ "**accepted=true 时同时把 enabled 置 true**（无需再 PUT /reminder）并 scheduleNextPush"
							+ "（再次 UPDATE + 派发延迟推送 Job）；accepted=false 时 enabled 置 false 且清空 next_push_time。"
							+ "成功 data 恒 4 键（同 GET /reminder）。",
			operationId = "h5app.wxapp.promotion.member-signin.reminder.subscribe-callback",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "订阅回写入参（accepted/template_id；JSON / form / multipart 均可）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsFrontSignInSubscribeCallbackBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-accept",
														summary = "接受订阅",
														value = "{\"accepted\":true,\"template_id\":\"tmpl_abc123\"}"),
												@ExampleObject(
														name = "body-template-only",
														summary = "省略 accepted（由 template_id 推断为接受）",
														value = "{\"template_id\":\"tmpl_abc123\"}"),
												@ExampleObject(
														name = "body-reject",
														summary = "拒绝订阅（撤销排程）",
														value = "{\"accepted\":false}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 4 键提醒状态。"
								+ "失败同 200：{data:{message,status_code:422}}（缺少订阅消息模板ID / 请求体不能为空）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontSignInReminderSuccessEnvelopeDoc.class,
									PromotionsFrontSignInSubscribeCallbackFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-accepted",
											summary = "接受订阅（enabled 一并置 true）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"enabled\":true,"
															+ "\"subscribe_accepted\":true,\"subscribed\":true,\"next_push_time\":1765200000}}"),
									@ExampleObject(
											name = "success-rejected",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"enabled\":false,"
															+ "\"subscribe_accepted\":false,\"subscribed\":false,\"next_push_time\":null}}"),
									@ExampleObject(
											name = "fail-template",
											summary = "接受但缺模板 ID（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少订阅消息模板ID\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：JSON CT 下请求体非法 JSON → 标准 ApiResult {code:400,msg:\"请求体格式错误\"}（非 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontSignInReminderSaveBody400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-json",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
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
	public ResponseEntity<ApiResult<Map<String, Object>>> subscribeCallback(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		long companyId = MemberSignInFrontSupport.readCompanyId(request);
		long userId = MemberSignInFrontSupport.readUserId(request);
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		return ResponseEntity.ok(
				ApiResult.ok(reminderService.subscribeCallback(companyId, userId, body, locale)));
	}
}
