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

package cn.shopex.ecshopx.reservation.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.WxappMemberAuthAttributes;
import cn.shopex.ecshopx.reservation.api.front.v1.doc.ReservationFrontCanRightsParamFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.front.v1.doc.ReservationFrontCanRightsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.front.v1.doc.ReservationFrontCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.front.v1.doc.ReservationFrontCreateBodyDoc;
import cn.shopex.ecshopx.reservation.api.front.v1.doc.ReservationFrontCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.front.v1.doc.ReservationFrontDateDaySuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.front.v1.doc.ReservationFrontRecordCountParamFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.front.v1.doc.ReservationFrontRecordCountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.front.v1.doc.ReservationFrontRecordListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.front.v1.doc.ReservationFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.front.v1.doc.ReservationFrontTimelistNoLabelSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.front.v1.doc.ReservationFrontTimelistSlotsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.front.v1.doc.ReservationFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.reservation.api.front.v1.doc.ReservationFrontWxappSessionFailEnvelopeDoc;
import cn.shopex.ecshopx.reservation.service.ReservationCreateService;
import cn.shopex.ecshopx.reservation.service.ReservationDateDayQueryService;
import cn.shopex.ecshopx.reservation.service.ReservationWxappGetRecordCountService;
import cn.shopex.ecshopx.reservation.service.ReservationWxappRecordListQueryService;
import cn.shopex.ecshopx.reservation.service.ReservationWxappTimelistQueryService;
import cn.shopex.ecshopx.reservation.service.ReservationWxappLimitCheckService;
import cn.shopex.ecshopx.reservation.service.WxappCanReservationRightsParamValidator;
import cn.shopex.ecshopx.reservation.service.WxappCanReservationRightsQueryService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "小程序-预约", description = "wxapp 预约项目、时段与预约记录（x-wxapp-session 鉴权）")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400)
@RestController("reservationWxappFrontV1")
@RequestMapping("/api/v1/wxapp")
public class ReservationController {

	private final ReservationCreateService reservationCreateService;

	private final ReservationWxappLimitCheckService reservationWxappLimitCheckService;

	private final WxappCanReservationRightsParamValidator wxappCanReservationRightsParamValidator;

	private final WxappCanReservationRightsQueryService wxappCanReservationRightsQueryService;

	private final ReservationDateDayQueryService reservationDateDayQueryService;

	private final ReservationWxappGetRecordCountService reservationWxappGetRecordCountService;

	private final ReservationWxappRecordListQueryService reservationWxappRecordListQueryService;

	private final ReservationWxappTimelistQueryService reservationWxappTimelistQueryService;

	public ReservationController(
			ReservationCreateService reservationCreateService,
			ReservationWxappLimitCheckService reservationWxappLimitCheckService,
			WxappCanReservationRightsParamValidator wxappCanReservationRightsParamValidator,
			WxappCanReservationRightsQueryService wxappCanReservationRightsQueryService,
			ReservationDateDayQueryService reservationDateDayQueryService,
			ReservationWxappGetRecordCountService reservationWxappGetRecordCountService,
			ReservationWxappRecordListQueryService reservationWxappRecordListQueryService,
			ReservationWxappTimelistQueryService reservationWxappTimelistQueryService) {
		this.reservationCreateService = reservationCreateService;
		this.reservationWxappLimitCheckService = reservationWxappLimitCheckService;
		this.wxappCanReservationRightsParamValidator = wxappCanReservationRightsParamValidator;
		this.wxappCanReservationRightsQueryService = wxappCanReservationRightsQueryService;
		this.reservationDateDayQueryService = reservationDateDayQueryService;
		this.reservationWxappGetRecordCountService = reservationWxappGetRecordCountService;
		this.reservationWxappRecordListQueryService = reservationWxappRecordListQueryService;
		this.reservationWxappTimelistQueryService = reservationWxappTimelistQueryService;
	}

	@Operation(
			summary = "用户提交预约数据",
			description =
					"鉴权面**非分组默认**：**请求头 x-wxapp-session**（Spring Security "
							+ "securityMatcher(\"/api/v1/wxapp/**\") 链），**不是 Authorization Bearer FrontToken**，故 security=[]。"
							+ "缺请求头 → HTTP 200 且 {data:{message:\"缺少请求头 x-wxapp-session.\",status_code:400}}；"
							+ "session 无效 → HTTP 200 且 {data:{message:\"Unable to authenticate wxapp user.\",status_code:401}}；"
							+ "过滤器放行后属性非 Map → **真实 HTTP 401 标准 ApiResult {code:401,msg:\"未登录\"}**。"
							+ "**双通道按 Content-Type 分叉**：含 application/json → query/form 后 putAll(body)（**body 覆盖 query**）；"
							+ "**其他 Content-Type → 只用 body，query 完全不参与**。"
							+ "**只读 11 个 camelCase 键**；company_id/user_id/mobile/user_name/sex/open_id/wxapp_appid "
							+ "**一律取自 session auth，入参伪造无效**；服务端固定 num=1、status=\"success\"。"
							+ "**必填**：shopId（空白 → 422「门店必选」）、beginTime（空白 → 422「时段必选」）、"
							+ "dateDay（空白或既非 yyyy-MM-dd 也非 Unix 秒 → 422「日期必填」）。"
							+ "**beginTime 还须匹配 H:mm/HH:mm/H:m/HH:m**，否则 422「时段必选」。"
							+ "其余嵌入 422：预约未配置 / 该时段已过期 / 代客预约时,预约项目必填 / 您预约的项目已失效 / "
							+ "该课程的预约次数已达上限 / 没有可预约的资源 / 预约失败 / "
							+ "您已经预约了{日期}的课程,我们建议2次课程间隔至少{N}天 / 该项目一天的预约次数已达上限，不能再预约。"
							+ "**shopId 非数字会抛 NumberFormatException → 真实 500**（未做宽松解析）。"
							+ "**data 恒 1 键 status=true**，**不返回 record_id**。"
							+ "**副作用**：INSERT reservation_record；reservation_mode=1 时校验并可能占用资源；"
							+ "派发预约完成事件、异步短信/模板消息通知、到点未到店自动取消延迟 Job。",
			operationId = "wxapp.reservation.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description =
									"预约入参（11 个可读键；JSON / form / multipart 均可，"
											+ "**JSON CT 下同名 query 等价但 body 优先，非 JSON CT 只认 body**）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ReservationFrontCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-with-rights",
														summary = "带权益与标签（走权益校验分支）",
														value = "{\"shopId\":12,\"shopName\":\"示例门店\",\"dateDay\":\"2026-12-10\","
																+ "\"beginTime\":\"09:00\",\"endTime\":\"10:00\","
																+ "\"rightsId\":501,\"rightsName\":\"理疗次卡\","
																+ "\"labelId\":1,\"labelName\":\"示例标签\"}"),
												@ExampleObject(
														name = "body-minimal",
														summary = "最小入参（dateDay 也可传 Unix 秒）",
														value = "{\"shopId\":\"12\",\"dateDay\":\"1765296000\",\"beginTime\":\"9:0\"}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "x-wxapp-session", required = true,
						description = "小程序会员 session key（**真实鉴权凭据**；缺失 → 嵌入 400，无效 → 嵌入 401，HTTP 均 200）",
						example = "3f2a9c1e8b7d4f60", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "shopId", required = false,
						description = "门店 ID 的等价 query 通道（**仅 JSON Content-Type 生效，body 同名键优先**）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "beginTime", required = false,
						description = "开始时段的等价 query 通道（仅 JSON CT 生效）",
						example = "09:00", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "dateDay", required = false,
						description = "预约日期的等价 query 通道（仅 JSON CT 生效）",
						example = "2026-12-10", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "rightsId", required = false,
						description = "权益 ID 的等价 query 通道（仅 JSON CT 生效）",
						example = "501", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "labelId", required = false,
						description = "标签 ID 的等价 query 通道（仅 JSON CT 生效）",
						example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={status:true}。"
								+ "失败同 200：{data:{message,status_code}} —— 422（业务校验，见 schema 说明）、"
								+ "400（缺少请求头 x-wxapp-session.）、401（Unable to authenticate wxapp user.）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ReservationFrontCreateSuccessEnvelopeDoc.class,
									ReservationFrontCreateBizFailEnvelopeDoc.class,
									ReservationFrontWxappSessionFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-shop-required",
											summary = "shopId 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"门店必选\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-date-required",
											summary = "dateDay 缺失或格式不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"日期必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-slot-expired",
											summary = "预约时刻已过（嵌入 422）",
											value = "{\"data\":{\"message\":\"该时段已过期\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-limit-days",
											summary = "两次课程间隔限制（嵌入 422，文案含动态日期与天数）",
											value = "{\"data\":{\"message\":\"您已经预约了2026-12-08的课程,我们建议2次课程间隔至少3天\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-session-missing",
											summary = "缺 x-wxapp-session（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少请求头 x-wxapp-session.\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（**标准 ApiResult，非 Dingo**）：过滤器放行后请求属性非 Map → "
								+ "UnauthorizedException(\"未登录\")；类级 @DingoResponse 未设 unauthorized（默认 false）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ReservationFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。"
								+ "**shopId / resourceLevelId 非数字会抛 NumberFormatException 走此形态**。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ReservationFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400)
	@PostMapping(value = "/reservation", name = "用户提交预约数据")
	public ResponseEntity<ApiResult<Map<String, Object>>> createReservation(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}

		Map<String, Object> input = mergeInputLikeFlexibleResolver(request, body);

		if (isBlank(input.get("shopId"))) {
			throw new ResourceException("门店必选");
		}
		if (isBlank(input.get("beginTime"))) {
			throw new ResourceException("时段必选");
		}

		String dateDayRaw = Objects.toString(input.get("dateDay"), "");
		String normalizedYmd = normalizeDateDayYmd(dateDayRaw);

		Map<String, Object> postData = buildWxappPostData(auth, input, normalizedYmd);
		reservationWxappLimitCheckService.checkLimit(postData);
		reservationCreateService.createReservation(postData);

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private Map<String, Object> buildWxappPostData(
			Map<String, Object> auth, Map<String, Object> input, String ymd) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("company_id", toLong(auth.get("company_id")));
		m.put("shop_id", toLong(input.get("shopId")));
		m.put("shop_name", Objects.toString(input.get("shopName"), ""));
		if (input.containsKey("resourceLevelId")
				&& input.get("resourceLevelId") != null
				&& !isBlank(input.get("resourceLevelId"))) {
			m.put("resource_level_id", toLong(input.get("resourceLevelId")));
		}
		if (input.containsKey("resourceLevelName")) {
			m.put("resource_level_name", Objects.toString(input.get("resourceLevelName"), ""));
		}
		m.put("label_id", input.get("labelId"));
		if (input.containsKey("labelName")) {
			m.put("label_name", Objects.toString(input.get("labelName"), ""));
		}
		m.put("rights_id", input.get("rightsId"));
		if (input.containsKey("rightsName")) {
			m.put("rights_name", Objects.toString(input.get("rightsName"), ""));
		}
		m.put("date_day", ymd);
		m.put("begin_time", Objects.toString(input.get("beginTime"), ""));
		if (input.containsKey("endTime") && input.get("endTime") != null) {
			String et = Objects.toString(input.get("endTime"), "");
			if (StringUtils.hasText(et)) {
				m.put("end_time", et);
			}
		}
		m.put("num", 1);
		m.put("status", "success");
		m.put(
				"user_name",
				firstNonBlankString(auth.get("username"), auth.get("nickname"), "会员"));
		m.put("mobile", Objects.toString(auth.get("mobile"), ""));
		m.put("sex", auth.containsKey("sex") ? toIntObject(auth.get("sex")) : 0);
		putUserIdLikeAdmin(m, auth.get("user_id"));
		m.put("open_id", Objects.toString(auth.get("open_id"), ""));
		m.put("wxapp_appid", Objects.toString(auth.get("wxapp_appid"), ""));
		return m;
	}

	private static void putUserIdLikeAdmin(Map<String, Object> m, Object userIdFromAuth) {
		if (userIdFromAuth == null) {
			return;
		}
		String us = userIdFromAuth.toString().trim();
		if (us.isEmpty()) {
			m.put("user_id", "");
			return;
		}
		try {
			m.put("user_id", Long.parseLong(us));
		} catch (NumberFormatException e) {
			m.put("user_id", us);
		}
	}

	private static String firstNonBlankString(Object a, Object b, String fallback) {
		if (a != null && StringUtils.hasText(a.toString().trim())) {
			return a.toString().trim();
		}
		if (b != null && StringUtils.hasText(b.toString().trim())) {
			return b.toString().trim();
		}
		return fallback;
	}

	private Map<String, Object> mergeInputLikeFlexibleResolver(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input =
					new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static String normalizeDateDayYmd(String dateDayRaw) {
		if (!StringUtils.hasText(dateDayRaw)) {
			throw new ResourceException("日期必填");
		}
		String s = dateDayRaw.trim();
		try {
			return LocalDate.parse(s).toString();
		} catch (Exception ignored) {
			// fall through
		}
		try {
			long sec = Long.parseLong(s);
			return Instant.ofEpochSecond(sec).atZone(ZoneId.systemDefault()).toLocalDate().toString();
		} catch (Exception e) {
			throw new ResourceException("日期必填");
		}
	}

	private static boolean isBlank(Object v) {
		if (v == null) {
			return true;
		}
		return !StringUtils.hasText(v.toString().trim());
	}

	private static long toLong(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString().trim());
	}

	private static Integer toIntObject(Object o) {
		if (o instanceof Number n) {
			return n.intValue();
		}
		return Integer.parseInt(o.toString().trim());
	}

	@Operation(
			summary = "获取可预约的具体日期",
			description =
					"鉴权面**非分组默认**：**请求头 x-wxapp-session**（Spring Security "
							+ "securityMatcher(\"/api/v1/wxapp/**\") 链），**不是 Authorization Bearer FrontToken**，故 security=[]。"
							+ "缺请求头 → HTTP 200 且 {data:{message:\"缺少请求头 x-wxapp-session.\",status_code:400}}；"
							+ "session 无效 → HTTP 200 且 {data:{message:\"Unable to authenticate wxapp user.\",status_code:401}}；"
							+ "请求属性非 Map 或 **auth.company_id 空白** → **真实 HTTP 401 标准 ApiResult {code:401,msg:\"未登录\"}**。无 body。"
							+ "**endDate 可选且不校验**：Unix 秒，解析成功且 >now 时把可预约天数收窄为 "
							+ "min(公司 max_limit_day, (endDate-now)/86400)（**只能收窄不能放宽**）；非数字或 ≤now → 忽略，**不报错**。"
							+ "**data 直接是行数组**（无 total_count/list 包裹），行恒 4 键 "
							+ "date_week/date_day/timestamp/date；公司无 reservation_setting 或 max_limit_day 为 0/null → **[]**。"
							+ "天数为 ceil(max_limit_day)（循环 i<maxLimitDay）；"
							+ "**timestamp = 当前时刻 + i×86400，不是当日零点**；日期文本按 **Asia/Shanghai** 渲染"
							+ "（date_day 为 MM月dd日，date 为 yyyy-MM-dd，date_week 为 周一…周日）。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "wxapp.reservation.dateday.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "x-wxapp-session", required = true,
						description = "小程序会员 session key（**真实鉴权凭据**；缺失 → 嵌入 400，无效 → 嵌入 401，HTTP 均 200）",
						example = "3f2a9c1e8b7d4f60", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "endDate", required = false,
						description = "截止日期 Unix 秒（可选；**只能收窄可预约天数**，非数字或 ≤now 静默忽略）",
						example = "1765555200", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult **data 直接为日期行数组**（4 键；无配置 → []）。"
								+ "失败同 200：{data:{message,status_code}} —— "
								+ "400（缺少请求头 x-wxapp-session.）、401（Unable to authenticate wxapp user.）。"
								+ "**本端点无业务 422**。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ReservationFrontDateDaySuccessEnvelopeDoc.class,
									ReservationFrontWxappSessionFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":["
															+ "{\"date_week\":\"周四\",\"date_day\":\"12月10日\","
															+ "\"timestamp\":1765296000,\"date\":\"2026-12-10\"},"
															+ "{\"date_week\":\"周五\",\"date_day\":\"12月11日\","
															+ "\"timestamp\":1765382400,\"date\":\"2026-12-11\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "公司未配置预约或可预约天数为 0",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-session-missing",
											summary = "缺 x-wxapp-session（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少请求头 x-wxapp-session.\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-session-invalid",
											summary = "session 无效（嵌入 401）",
											value = "{\"data\":{\"message\":\"Unable to authenticate wxapp user.\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（**标准 ApiResult，非 Dingo**）：请求属性非 Map，或 auth.company_id 空白 → "
								+ "UnauthorizedException(\"未登录\")；类级 @DingoResponse 未设 unauthorized（默认 false）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ReservationFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ReservationFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/reservation/dateDay", name = "获取可预约的具体日期")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getReservationDate(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "endDate", required = false) String endDate) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		if (isBlank(auth.get("company_id"))) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLong(auth.get("company_id"));
		List<Map<String, Object>> rows = reservationDateDayQueryService.buildDateDayRows(companyId, endDate);
		return ResponseEntity.ok(ApiResult.ok(rows));
	}

	@Operation(
			summary = "获取预约记录列表",
			description =
					"鉴权面**非分组默认**：**请求头 x-wxapp-session**（Spring Security "
							+ "securityMatcher(\"/api/v1/wxapp/**\") 链），**不是 Authorization Bearer FrontToken**，故 security=[]。"
							+ "缺请求头 → HTTP 200 且 {data:{message:\"缺少请求头 x-wxapp-session.\",status_code:400}}；"
							+ "session 无效 → HTTP 200 且 {data:{message:\"Unable to authenticate wxapp user.\",status_code:401}}。"
							+ "**真实 HTTP 401 标准 ApiResult {code:401,msg:\"未登录\"}** 有三条触发："
							+ "请求属性非 Map、auth.company_id 空白、auth.user_id 缺失/空白/非数字。无 body。"
							+ "**page 缺省 1，pageSize 缺省 1**（不是 10/20）；非整数或 <1 静默回落默认值，**无上限校验、无参数失败分支**。"
							+ "查询 reservation_record：company_id + user_id，**不过滤 status**（含 cancel/system），"
							+ "**agreement_date DESC → to_shop_time ASC**；total_count=0 时提前返回 list=[]。"
							+ "data 恒 2 键 {total_count(Integer), list}；行 **22 键 camelCase** + "
							+ "**条件键 imageUrl**（资源等级图，按 resourceLevelId 命中时追加；"
							+ "该资源等级查询**不带 company_id 且只取前 100 条**）。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "wxapp.reservation.recordlist",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "x-wxapp-session", required = true,
						description = "小程序会员 session key（**真实鉴权凭据**；缺失 → 嵌入 400，无效 → 嵌入 401，HTTP 均 200）",
						example = "3f2a9c1e8b7d4f60", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（缺省 1；非整数或 <1 静默按 1）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（**缺省 1**；非整数或 <1 静默按 1；无上限校验）",
						example = "10", schema = @Schema(type = "string", defaultValue = "1"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行 22 键 + 条件 imageUrl）。"
								+ "失败同 200：{data:{message,status_code}} —— "
								+ "400（缺少请求头 x-wxapp-session.）、401（Unable to authenticate wxapp user.）。"
								+ "**本端点无参数失败与业务 422**。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ReservationFrontRecordListSuccessEnvelopeDoc.class,
									ReservationFrontWxappSessionFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"recordId\":9001,\"companyId\":38,\"shopId\":12,"
															+ "\"shopName\":\"示例门店\",\"agreementDate\":1765296000,"
															+ "\"toShopTime\":1765328400,\"beginTime\":\"09:00\","
															+ "\"endTime\":\"10:00\",\"status\":\"success\",\"num\":1,"
															+ "\"userId\":102,\"userName\":\"张三\",\"sex\":0,"
															+ "\"mobile\":\"13800000000\",\"resourceLevelId\":3,"
															+ "\"resourceLevelName\":\"高级理疗师\",\"rightsId\":501,"
															+ "\"rightsName\":\"理疗次卡\",\"labelId\":1,\"labelName\":\"示例标签\","
															+ "\"created\":1765123200,\"updated\":1765123200,"
															+ "\"imageUrl\":\"https://cdn.example.com/level.jpg\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无预约记录（total_count=0 提前返回）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-session-missing",
											summary = "缺 x-wxapp-session（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少请求头 x-wxapp-session.\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-session-invalid",
											summary = "session 无效（嵌入 401）",
											value = "{\"data\":{\"message\":\"Unable to authenticate wxapp user.\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（**标准 ApiResult，非 Dingo**）：请求属性非 Map、auth.company_id 空白、"
								+ "或 auth.user_id 缺失/空白/非数字 → UnauthorizedException(\"未登录\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ReservationFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ReservationFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/reservation/recordlist", name = "获取预约记录列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRecordList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "page", required = false) String page,
			@RequestParam(value = "pageSize", required = false) String pageSize) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		if (isBlank(auth.get("company_id"))) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> result = reservationWxappRecordListQueryService.query(auth, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "获取可预约的时段",
			description =
					"鉴权面**非分组默认**：**请求头 x-wxapp-session**（Spring Security "
							+ "securityMatcher(\"/api/v1/wxapp/**\") 链），**不是 Authorization Bearer FrontToken**，故 security=[]。"
							+ "缺请求头 → HTTP 200 且 {data:{message:\"缺少请求头 x-wxapp-session.\",status_code:400}}；"
							+ "session 无效 → HTTP 200 且 {data:{message:\"Unable to authenticate wxapp user.\",status_code:401}}；"
							+ "请求属性非 Map 或 auth.company_id 空白 → **真实 HTTP 401 标准 ApiResult {code:401,msg:\"未登录\"}**。无 body。"
							+ "**shopId 与 dateDay 需同时有效**：任一缺失/空白/字面 \"0\"，或 shopId=\"undefined\"（忽略大小写）"
							+ "→ **直接返回 data=[]**（不报错）。dateDay 支持 yyyy-MM-dd 或 Unix 秒。"
							+ "**data 有两种形态，由 labelId 决定**："
							+ "**labelId 缺失/空白/\"0\" → 4 键对象** {timeData(Unix 秒切片),resourceName,maxLimitDay,minLimitHour}；"
							+ "**否则 → 时段数组**（元素 begin_time/end_time/status + 条件 level）。"
							+ "**其余前置不满足也返回 []**：shopId 非数字、公司无预约配置、time_interval 为空或 ≤0、"
							+ "门店查无、门店 hour 为空或不含 \"-\"、dateDay 无法解析、标签无关联资源、资源与排班无交集。"
							+ "时段 status：切片起点 ≥ now+min_limit_hour 分钟 且有资源等级覆盖（**按 HH:mm 字符串比较**）→ 1，否则 0；"
							+ "当日已有预约（status ∈ system/success/not_to_shop/to_the_shop）的资源等级会从 level 中剔除，剔空则 status 置 0。"
							+ "**level 为动态键映射（resourceLevelId 字符串 → 排班+资源等级合并对象）**，休息班（typeId=-1）被排除。"
							+ "**time_interval 固定步长切分，最后一片 end 可能超出营业结束时间**。"
							+ "副作用：无（只读 SELECT，@Transactional(readOnly=true)）。",
			operationId = "wxapp.reservation.timelist",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "x-wxapp-session", required = true,
						description = "小程序会员 session key（**真实鉴权凭据**；缺失 → 嵌入 400，无效 → 嵌入 401，HTTP 均 200）",
						example = "3f2a9c1e8b7d4f60", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "shopId", required = false,
						description = "门店 ID（**业务上必需**；缺失/空白/\"0\"/\"undefined\"/非数字 → data=[]，不报错）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "dateDay", required = false,
						description = "预约日期（**业务上必需**；yyyy-MM-dd 或 Unix 秒；缺失/空白/\"0\"/无法解析 → data=[]）",
						example = "2026-12-10", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "labelId", required = false,
						description = "预约项目（标签）ID：**决定 data 形态** —— 缺失/空白/\"0\" → 4 键对象；否则 → 时段数组",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "levelId", required = false,
						description = "资源等级 ID 过滤（可选；非数字静默忽略；仅在带标签分支生效）",
						example = "3", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功两种形态：无标签 → data 为 4 键对象；带标签 → data 为时段数组。"
								+ "**前置条件不满足一律 data=[]**（无参数失败信封）。"
								+ "鉴权失败同 200：{data:{message,status_code}} —— "
								+ "400（缺少请求头 x-wxapp-session.）、401（Unable to authenticate wxapp user.）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ReservationFrontTimelistNoLabelSuccessEnvelopeDoc.class,
									ReservationFrontTimelistSlotsSuccessEnvelopeDoc.class,
									ReservationFrontWxappSessionFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-no-label",
											summary = "labelId 缺省：data 为 4 键对象（Unix 秒切片）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"timeData\":[{\"begin\":1765328400,\"end\":1765332000},"
															+ "{\"begin\":1765332000,\"end\":1765335600}],"
															+ "\"resourceName\":\"理疗师\",\"maxLimitDay\":7,\"minLimitHour\":60}}"),
									@ExampleObject(
											name = "success-with-label",
											summary = "带 labelId：data 为时段数组，status=1 的切片带动态键 level",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":["
															+ "{\"begin_time\":\"09:00\",\"end_time\":\"10:00\",\"status\":1,"
															+ "\"level\":{\"3\":{\"id\":701,\"companyId\":\"38\",\"shopId\":\"12\","
															+ "\"resourceLevelId\":3,\"shiftTypeId\":1,\"workDate\":1765296000,"
															+ "\"typeId\":1,\"typeName\":\"早班\",\"beginTime\":\"08:00\","
															+ "\"endTime\":\"18:00\",\"shopName\":\"示例门店\","
															+ "\"name\":\"高级理疗师\",\"description\":\"\",\"status\":\"active\","
															+ "\"imageUrl\":\"\",\"quantity\":\"1\",\"created\":1764806400,"
															+ "\"updated\":1764806400,\"materialId\":1}}},"
															+ "{\"begin_time\":\"10:00\",\"end_time\":\"11:00\",\"status\":0}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "shopId/dateDay 无效或无可用资源排班（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-session-missing",
											summary = "缺 x-wxapp-session（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少请求头 x-wxapp-session.\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（**标准 ApiResult，非 Dingo**）：请求属性非 Map 或 auth.company_id 空白 → "
								+ "UnauthorizedException(\"未登录\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ReservationFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。"
								+ "（shopId 非数字在控制器与服务两处都先行判空/捕获，**不会**触发「店铺id格式无效」422。）",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ReservationFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/reservation/timelist", name = "获取可预约的时段")
	public ResponseEntity<ApiResult<Object>> getTimelist(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "shopId", required = false) String shopId,
			@RequestParam(value = "dateDay", required = false) String dateDay,
			@RequestParam(value = "labelId", required = false) String labelId,
			@RequestParam(value = "levelId", required = false) String levelId) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		if (isBlank(auth.get("company_id"))) {
			throw new UnauthorizedException("未登录");
		}
		if (!isShopIdAndDateDayTruthyForTimelist(shopId, dateDay)) {
			return ResponseEntity.ok(ApiResult.ok(List.of()));
		}
		long companyId = toLong(auth.get("company_id"));
		String levelIdOrEmpty = levelId != null ? levelId : "";
		Object data =
				reservationWxappTimelistQueryService.buildResponse(
						companyId, shopId, dateDay, labelId, levelIdOrEmpty);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	/** Both query params present, non-blank after trim, neither {@code "0"}, {@code shopId} not {@code undefined}. */
	private static boolean isShopIdAndDateDayTruthyForTimelist(String shopId, String dateDay) {
		if (shopId == null || dateDay == null) {
			return false;
		}
		String s = shopId.trim();
		String d = dateDay.trim();
		if (!StringUtils.hasText(s) || !StringUtils.hasText(d)) {
			return false;
		}
		if ("0".equals(s) || "0".equals(d)) {
			return false;
		}
		if ("undefined".equalsIgnoreCase(s)) {
			return false;
		}
		return true;
	}

	@Operation(
			summary = "获取指定项目的预约量",
			description =
					"鉴权面**非分组默认**：**请求头 x-wxapp-session**（Spring Security "
							+ "securityMatcher(\"/api/v1/wxapp/**\") 链），**不是 Authorization Bearer FrontToken**，故 security=[]。"
							+ "缺请求头 → HTTP 200 且 {data:{message:\"缺少请求头 x-wxapp-session.\",status_code:400}}；"
							+ "session 无效 → HTTP 200 且 {data:{message:\"Unable to authenticate wxapp user.\",status_code:401}}。"
							+ "**真实 HTTP 401 标准 ApiResult {code:401,msg:\"未登录\"}** 有三条触发："
							+ "请求属性非 Map、auth.company_id 空白、**auth.user_id 缺失/空白/非数字**。无 body。"
							+ "**rights_id 缺省语义特殊**：缺失/空白 → 统计 **rights_id IS NULL** 的记录（无权益预约），"
							+ "**不是统计全部**；非空白但非 long → 嵌入 **400**「rights_id 参数格式错误」。"
							+ "统计口径：company_id + user_id + **status ∈ {success, to_the_shop}**"
							+ "（**不含 not_to_shop / system**，与「可用预约项目」的占用统计口径不同）。"
							+ "**data 恒 1 键 total_count**（无记录 → 0）。"
							+ "副作用：无（只读 SELECT COUNT）。",
			operationId = "wxapp.reservation.getcount",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "x-wxapp-session", required = true,
						description = "小程序会员 session key（**真实鉴权凭据**；缺失 → 嵌入 400，无效 → 嵌入 401，HTTP 均 200）",
						example = "3f2a9c1e8b7d4f60", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "rights_id", required = false,
						description = "权益 ID（**缺省不是查全部**，而是统计 rights_id IS NULL 的记录；"
								+ "非空白但非整数 → 嵌入 400「rights_id 参数格式错误」）",
						example = "501", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count}。"
								+ "失败同 200：{data:{message,status_code}} —— "
								+ "400（rights_id 参数格式错误 / 缺少请求头 x-wxapp-session.）、"
								+ "401（Unable to authenticate wxapp user.）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ReservationFrontRecordCountSuccessEnvelopeDoc.class,
									ReservationFrontRecordCountParamFailEnvelopeDoc.class,
									ReservationFrontWxappSessionFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":3}}"),
									@ExampleObject(
											name = "success-no-rights",
											summary = "不传 rights_id：统计 rights_id IS NULL 的无权益预约",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-rights-id",
											summary = "rights_id 非整数（嵌入 400）",
											value = "{\"data\":{\"message\":\"rights_id 参数格式错误\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-session-missing",
											summary = "缺 x-wxapp-session（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少请求头 x-wxapp-session.\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（**标准 ApiResult，非 Dingo**）：请求属性非 Map、auth.company_id 空白、"
								+ "或 auth.user_id 缺失/空白/非数字 → UnauthorizedException(\"未登录\")；"
								+ "类级 @DingoResponse 未设 unauthorized（默认 false）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ReservationFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ReservationFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/reservation/getCount", name = "获取指定项目的预约量")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRecordCount(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "rights_id", required = false) String rightsId) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		if (isBlank(auth.get("company_id"))) {
			throw new UnauthorizedException("未登录");
		}
		long totalCount = reservationWxappGetRecordCountService.count(auth, rightsId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("total_count", totalCount)));
	}

	@Operation(
			summary = "获取可用预约项目",
			description =
					"鉴权面**非分组默认**：**请求头 x-wxapp-session**（Spring Security "
							+ "securityMatcher(\"/api/v1/wxapp/**\") 链上的 WxappMemberSessionAuthenticationFilter），"
							+ "**不是 Authorization Bearer FrontToken**，故本操作 security=[]。"
							+ "缺请求头 → **HTTP 200** 且 {data:{message:\"缺少请求头 x-wxapp-session.\",status_code:400}}；"
							+ "session 无效 → **HTTP 200** 且 {data:{message:\"Unable to authenticate wxapp user.\",status_code:401}}。"
							+ "过滤器放行后请求属性仍非 Map（防御分支）→ **真实 HTTP 401 标准 ApiResult {code:401,msg:\"未登录\"}"
							+ "（类级 @DingoResponse 未设 unauthorized，默认 false）。无 body。"
							+ "**page 与 pageSize 均必填**：缺失/空白、非整数、超 int 范围、<1，或 pageSize>100 → "
							+ "嵌入 **422**「获取权益列表出错.」（校验器收集的字段级 errors **未附加到异常，响应无 errors 键**）。"
							+ "查询 orders_rights：company_id（+ 可解析的 user_id）+ **status='valid'** + "
							+ "**start_time≤now<end_time**，**end_time ASC** 分页。"
							+ "**data 恒 1 键 list，无 total_count**（端口的 totalCount 被丢弃）。"
							+ "**分页后再过滤**：剔除 is_valid=false 与 can_reservation 非真的行；"
							+ "限次卡（is_not_limit_num=2）剩余为 0 或 total_num≤已预约数时置 is_valid=false 并剔除 —— "
							+ "因此 list 可能短于 pageSize 甚至为空。已预约数**只统计前 100 条** reservation_record"
							+ "（status ∈ system/success/not_to_shop/to_the_shop）。"
							+ "行 18 键 + 条件 label_id/label_name（label_infos 首元素）；"
							+ "**can_reservation 为数值 1/0**、**order_id 为字符串**、**mobile 为解密后明文**、"
							+ "**不限次时 total_surplus_num=-1**。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "wxapp.can.reservation.rights.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "x-wxapp-session", required = true,
						description = "小程序会员 session key（**真实鉴权凭据**；缺失 → 嵌入 400，无效 → 嵌入 401，HTTP 均 200）",
						example = "3f2a9c1e8b7d4f60", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = true,
						description = "页码（**必填**；整数 ≥1，否则嵌入 422「获取权益列表出错.」）",
						example = "1", schema = @Schema(type = "string", minimum = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = true,
						description = "每页条数（**必填**；整数 1–100，否则嵌入 422「获取权益列表出错.」）",
						example = "20", schema = @Schema(type = "string", minimum = "1", maximum = "100"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 {list}（行 18 键 + 条件 label_id/label_name）。"
								+ "失败同 200：{data:{message,status_code}} —— "
								+ "422（获取权益列表出错.〔分页参数非法〕）、"
								+ "400（缺少请求头 x-wxapp-session.）、401（Unable to authenticate wxapp user.）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ReservationFrontCanRightsSuccessEnvelopeDoc.class,
									ReservationFrontCanRightsParamFailEnvelopeDoc.class,
									ReservationFrontWxappSessionFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"rights_id\":501,\"user_id\":102,\"company_id\":38,"
															+ "\"can_reservation\":1,\"rights_name\":\"理疗次卡\","
															+ "\"rights_subname\":\"10 次装\",\"rights_from\":\"order\","
															+ "\"mobile\":\"13800000000\",\"total_num\":10,\"total_consum_num\":3,"
															+ "\"start_time\":1765296000,\"end_time\":1765555200,"
															+ "\"order_id\":\"202311010001\","
															+ "\"label_infos\":[{\"label_id\":1,\"label_name\":\"示例标签\"}],"
															+ "\"status\":\"valid\",\"is_not_limit_num\":2,\"is_valid\":true,"
															+ "\"total_surplus_num\":7,\"label_id\":1,\"label_name\":\"示例标签\"}]}}"),
									@ExampleObject(
											name = "success-unlimited",
											summary = "不限次权益（total_surplus_num=-1，无标签故无 label_id/label_name）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"rights_id\":502,\"user_id\":102,\"company_id\":38,"
															+ "\"can_reservation\":1,\"rights_name\":\"年卡\",\"rights_subname\":\"\","
															+ "\"rights_from\":\"order\",\"mobile\":\"\",\"total_num\":0,"
															+ "\"total_consum_num\":0,\"start_time\":1765296000,"
															+ "\"end_time\":1765555200,\"order_id\":\"\",\"label_infos\":null,"
															+ "\"status\":\"valid\",\"is_not_limit_num\":1,\"is_valid\":true,"
															+ "\"total_surplus_num\":-1}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无权益或全部被分页后过滤剔除",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page-params",
											summary = "page/pageSize 缺失或越界（嵌入 422，无 errors）",
											value = "{\"data\":{\"message\":\"获取权益列表出错.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-session-missing",
											summary = "缺 x-wxapp-session（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少请求头 x-wxapp-session.\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-session-invalid",
											summary = "session 无效（嵌入 401）",
											value = "{\"data\":{\"message\":\"Unable to authenticate wxapp user.\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（**标准 ApiResult，非 Dingo**）：过滤器放行后请求属性非 Map → "
								+ "UnauthorizedException(\"未登录\")；类级 @DingoResponse 未设 unauthorized（默认 false）→ "
								+ "{code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ReservationFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ReservationFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/can/reservation/rights", name = "获取可用预约项目")
	public ResponseEntity<ApiResult<Map<String, Object>>> getCanReservationRights(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "page", required = false) String page,
			@RequestParam(value = "pageSize", required = false) String pageSize) {
		WxappCanReservationRightsParamValidator.ValidatedPageParams p =
				wxappCanReservationRightsParamValidator.validate(page, pageSize);
		Map<String, Object> result = wxappCanReservationRightsQueryService.query(request, p.page(), p.pageSize());
		return ResponseEntity.ok(ApiResult.ok(result));
	}
}
