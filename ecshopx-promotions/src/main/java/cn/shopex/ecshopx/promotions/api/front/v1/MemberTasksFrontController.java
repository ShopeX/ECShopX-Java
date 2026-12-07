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
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontMemberTaskBrowseReportBodyDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontBargainListParam400EnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontMemberTaskBrowseReportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontMemberTaskParticipationsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.membertask.MemberTaskBrowseCompletionService;
import cn.shopex.ecshopx.promotions.service.membertask.MemberTaskFrontListService;
import cn.shopex.ecshopx.promotions.service.membertask.MemberTaskFrontParticipationService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端会员任务（SSOT G24 / §11.6 · ECX-10434；browse 上报 ECX-10467）。
 */
@Tag(name = "H5-会员任务", description = "H5/wxapp 会员任务列表、参与记录与浏览上报")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("promotionsFrontV1MemberTasks")
@RequestMapping("/api/v1/h5app/wxapp/promotion/member-tasks")
public class MemberTasksFrontController {

	private final MemberTaskFrontListService memberTaskFrontListService;
	private final MemberTaskFrontParticipationService memberTaskFrontParticipationService;
	private final MemberTaskBrowseCompletionService memberTaskBrowseCompletionService;
	private final LangueProperties langueProperties;

	public MemberTasksFrontController(
			MemberTaskFrontListService memberTaskFrontListService,
			MemberTaskFrontParticipationService memberTaskFrontParticipationService,
			MemberTaskBrowseCompletionService memberTaskBrowseCompletionService,
			LangueProperties langueProperties) {
		this.memberTaskFrontListService = memberTaskFrontListService;
		this.memberTaskFrontParticipationService = memberTaskFrontParticipationService;
		this.memberTaskBrowseCompletionService = memberTaskBrowseCompletionService;
		this.langueProperties = langueProperties;
	}

	@GetMapping(name = "C端会员任务列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> list(HttpServletRequest request) {
		Locale locale = LocaleContextHolder.getLocale();
		RequestLangTag.current(langueProperties);
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseAuthUserIdFromClaims(readH5AuthClaimsMap(request));
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		return ResponseEntity.ok(
				ApiResult.ok(memberTaskFrontListService.list(companyId, userId, locale)));
	}

	@Operation(
			summary = "历史参与任务",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。无 body。"
							+ "**page_no/page_size 声明为 int**：非整数 → **真实 HTTP 400 标准 ApiResult「参数类型错误: page_no/page_size」**；"
							+ "缺省 1/20；服务再归一 page_no=max(1,…)、**page_size=min(50,max(1,…))（上限 50，超限截断不报错）**。"
							+ "data 恒 4 键 {page_no,page_size,total_count,list}（回显归一后的分页值）；total_count=0 → list=[]。"
							+ "行 9 固定键 + 条件 completed_at_text（completed_at>0 才出现，Asia/Shanghai）；"
							+ "**grant_status 无值 → null**；user_task_status 映射中 **cancelled/空/未知都落 pending_reward**；"
							+ "rewards 由 reward_config 解析（points/coupon_id；空或非法 → []）。副作用：无（只读）。",
			operationId = "h5app.wxapp.promotion.member-tasks.participations",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_no", required = false,
						description = "页码（可选；缺省 1；**非整数 → 真实 400**；负数/0 归一为 1）",
						schema = @Schema(type = "integer", defaultValue = "1"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_size", required = false,
						description = "每页条数（可选；缺省 20；非整数 → 真实 400；**上限 50，超限截断**）",
						schema = @Schema(type = "integer", defaultValue = "20"), example = "20")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={page_no,page_size,total_count,list}（无记录 → list=[]）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontMemberTaskParticipationsSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"page_no\":1,\"page_size\":20,"
															+ "\"total_count\":1,\"list\":[{\"completion_id\":7001,\"task_id\":12,"
															+ "\"name\":\"浏览商品详情\",\"type_label\":\"浏览 / 商品详情\","
															+ "\"completed_at\":1765123200,\"completed_at_text\":\"2026-12-07 20:00:00\","
															+ "\"grant_status\":\"granted\",\"user_task_status\":\"rewarded\","
															+ "\"grant_status_text\":\"奖励已发放\","
															+ "\"rewards\":[{\"kind\":\"points\",\"points\":100}]}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无参与记录",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"page_no\":1,\"page_size\":20,"
															+ "\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：page_no/page_size 非整数 → MethodArgumentTypeMismatchException → "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: page_no\"}（data 省略，非 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontBargainListParam400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page_no\"}"))),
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
	@GetMapping(value = "/participations", name = "历史参与任务")
	public ResponseEntity<ApiResult<Map<String, Object>>> participations(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "page_no", defaultValue = "1") int pageNo,
			@RequestParam(value = "page_size", defaultValue = "20") int pageSize) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseAuthUserIdFromClaims(readH5AuthClaimsMap(request));
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		return ResponseEntity.ok(
				ApiResult.ok(
						memberTaskFrontParticipationService.list(companyId, userId, pageNo, pageSize)));
	}

	@Operation(
			summary = "浏览任务进度上报",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。"
							+ "**入参为 @RequestBody(required=false) Map，仅 JSON body**（不合并 query/form）；空体按空 Map 处理。"
							+ "读 task_id / page / stay_seconds 三键（数值走前导数字解析，stay_seconds 截断到 int 上限）。"
							+ "**任一条件不满足即静默忽略**（task_id≤0、page 空白、任务非进行中或非 browse 类型、"
							+ "page 与 rule_config.page 不等、stay_seconds < rule_config.stay_seconds、已有未作废完成记录），"
							+ "**仍返回 accepted=true**。"
							+ "**副作用（条件写，@Transactional）**：命中规则且未完成时 INSERT 完成记录 + INSERT 奖励发放流水（pending）"
							+ "并立即触发发放（发券/加积分）。"
							+ "data 恒 {accepted:true}（**只表示上报被接收，不代表任务完成**）。无业务 400/422 分支。",
			operationId = "h5app.wxapp.promotion.member-tasks.browse-report",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "浏览上报入参（task_id/page/stay_seconds；仅 JSON body）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsFrontMemberTaskBrowseReportBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-report",
														value = "{\"task_id\":12,\"page\":\"pages/goods/detail\",\"stay_seconds\":30}"),
												@ExampleObject(
														name = "body-empty",
														summary = "空对象（静默忽略，仍 accepted=true）",
														value = "{}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。恒成功：标准 ApiResult data={accepted:true}。无业务失败分支（不合格上报静默忽略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontMemberTaskBrowseReportSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"accepted\":true}}"))),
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/发放服务异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/browse-report", name = "浏览任务进度上报")
	public ResponseEntity<ApiResult<Map<String, Object>>> browseReport(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestBody(required = false) Map<String, Object> body) {
		Locale locale = LocaleContextHolder.getLocale();
		RequestLangTag.current(langueProperties);
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseAuthUserIdFromClaims(readH5AuthClaimsMap(request));
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		Map<String, Object> payload = body == null ? Map.of() : body;
		long taskId = longVal(payload.get("task_id"));
		String page = payload.get("page") == null ? "" : payload.get("page").toString().trim();
		int staySeconds = (int) Math.min(Integer.MAX_VALUE, longVal(payload.get("stay_seconds")));
		memberTaskBrowseCompletionService.reportBrowse(companyId, userId, taskId, page, staySeconds);
		return ResponseEntity.ok(ApiResult.ok(Map.of("accepted", true)));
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
			companyId = Long.parseLong(s.trim());
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return companyId;
	}

	private static long longVal(Object raw) {
		if (raw == null) {
			return 0L;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		return LeadingNumberParser.parseAsLong(raw.toString().trim());
	}
}
