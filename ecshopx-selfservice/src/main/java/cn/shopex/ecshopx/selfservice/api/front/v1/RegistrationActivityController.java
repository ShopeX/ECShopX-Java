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
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.companys.language.CompanyLanguageResolver;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontCancelRecordBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontCancelRecordBodyDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontCancelRecordSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontCancelRecordUnauthorizedEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontJoinActivityBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontJoinActivityBodyDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontJoinActivitySuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontParamTypeMismatch400EnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontRegistrationActivityDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontRegistrationActivityDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontRegistrationActivityListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontRegistrationRecordInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontRegistrationRecordInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontRegistrationRecordListBadRequest400EnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontRegistrationRecordListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontRegistrationRecordListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontRegistrationSubmitBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontRegistrationSubmitBodyDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontRegistrationSubmitSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.front.v1.doc.SelfserviceFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityFrontCancelRecordService;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityFrontGetRegistrationActivityListService;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityFrontGetRegistrationActivityService;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityFrontGetRegistrationRecordListService;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityFrontGetRegistrationRecordInfoService;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityFrontRegistrationSubmitService;
import cn.shopex.ecshopx.selfservice.support.RegistrationActivityFrontCancelRecordMessageKeys;
import cn.shopex.ecshopx.selfservice.support.RegistrationActivityFrontRequestLocale;
import cn.shopex.ecshopx.selfservice.support.RegistrationActivityFrontSubmitMessageKeys;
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
import java.util.Locale;
import java.util.Map;
import org.springframework.context.MessageSource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-报名活动", description = "H5/wxapp 报名活动、报名提交与记录管理")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.NONE,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("selfserviceFrontV1RegistrationActivity")
@RequestMapping("/api/v1/h5app")
public class RegistrationActivityController {

	private final RegistrationActivityFrontRegistrationSubmitService registrationActivityFrontRegistrationSubmitService;
	private final RegistrationActivityFrontCancelRecordService registrationActivityFrontCancelRecordService;
	private final RegistrationActivityFrontGetRegistrationActivityService registrationActivityFrontGetRegistrationActivityService;
	private final MessageSource messageSource;
	private final LangueProperties langueProperties;
	private final CompanyLanguageResolver companyLanguageResolver;
	private final MemberAccountService memberAccountService;
	private final RegistrationActivityFrontGetRegistrationActivityListService registrationActivityFrontGetRegistrationActivityListService;
	private final RegistrationActivityFrontGetRegistrationRecordInfoService registrationActivityFrontGetRegistrationRecordInfoService;
	private final RegistrationActivityFrontGetRegistrationRecordListService registrationActivityFrontGetRegistrationRecordListService;

	public RegistrationActivityController(
			RegistrationActivityFrontRegistrationSubmitService registrationActivityFrontRegistrationSubmitService,
			RegistrationActivityFrontCancelRecordService registrationActivityFrontCancelRecordService,
			RegistrationActivityFrontGetRegistrationActivityService registrationActivityFrontGetRegistrationActivityService,
			MessageSource messageSource,
			LangueProperties langueProperties,
			CompanyLanguageResolver companyLanguageResolver,
			MemberAccountService memberAccountService,
			RegistrationActivityFrontGetRegistrationActivityListService registrationActivityFrontGetRegistrationActivityListService,
			RegistrationActivityFrontGetRegistrationRecordInfoService registrationActivityFrontGetRegistrationRecordInfoService,
			RegistrationActivityFrontGetRegistrationRecordListService registrationActivityFrontGetRegistrationRecordListService) {
		this.registrationActivityFrontRegistrationSubmitService = registrationActivityFrontRegistrationSubmitService;
		this.registrationActivityFrontCancelRecordService = registrationActivityFrontCancelRecordService;
		this.registrationActivityFrontGetRegistrationActivityService = registrationActivityFrontGetRegistrationActivityService;
		this.messageSource = messageSource;
		this.langueProperties = langueProperties;
		this.companyLanguageResolver = companyLanguageResolver;
		this.memberAccountService = memberAccountService;
		this.registrationActivityFrontGetRegistrationActivityListService = registrationActivityFrontGetRegistrationActivityListService;
		this.registrationActivityFrontGetRegistrationRecordInfoService = registrationActivityFrontGetRegistrationRecordInfoService;
		this.registrationActivityFrontGetRegistrationRecordListService = registrationActivityFrontGetRegistrationRecordListService;
	}

	@Operation(
			summary = "报名活动详情",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）。无 body。"
							+ "**activity_id 为 long 绑定，缺省 0**：非数字 → **真实 400「参数类型错误: activity_id」**；"
							+ "按 (company_id, activity_id) 查无（含缺省 0）→ 嵌入 422「活动不存在」。"
							+ "**不校验 claims.user_id**（匿名时不输出 record_info）。"
							+ "**data 恒 2 键 {total_join_num, activity_info}**："
							+ "**total_join_num 仅在 join_limit 非 0 时真实统计，否则恒 0**；"
							+ "activity_info = 基础 31 键 + status/status_name/start_date/end_date "
							+ "+ **条件 record_info（claims.user_id>0 才有）** + **条件 formdata（temp_id 非 0 才有，模板查无为 []）**。"
							+ "status：start_time>now → waiting；end_time<now → end；否则 ongoing（status_name 为对应 i18n 文案）。"
							+ "活动 9 个文本字段、记录 reason/remark、表单 tem_name/content/header_* 按请求语言多语言覆盖；"
							+ "表单 content/key_index 为 **DB JSON 解码值**（空/非法 → []）。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.registrationactivity.detail",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "activity_id", required = false,
						description = "报名活动 ID（**long 绑定，缺省 0**；非数字 → 真实 400；查无 → 嵌入 422「活动不存在」）",
						example = "12", schema = @Schema(type = "integer", format = "int64", defaultValue = "0")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（决定活动/记录/表单的多语言覆盖与状态文案；缺省取公司默认语言）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 2 键（activity_info 上限 37 键）。"
								+ "失败同 200：{data:{message,status_code:422}}（活动不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SelfserviceFrontRegistrationActivityDetailSuccessEnvelopeDoc.class,
									SelfserviceFrontRegistrationActivityDetailBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_join_num\":0,"
															+ "\"activity_info\":{\"activity_id\":12,\"temp_id\":0,"
															+ "\"activity_name\":\"线下沙龙\",\"start_time\":1765296000,"
															+ "\"end_time\":1765555200,\"join_limit\":0,\"is_sms_notice\":true,"
															+ "\"is_wxapp_notice\":true,\"created\":1764806400,"
															+ "\"updated\":1764806400,\"company_id\":38,\"area\":\"上海市\","
															+ "\"place\":\"示例会场\",\"address\":\"示例路 1 号\",\"intro\":\"\","
															+ "\"show_fields\":\"\",\"pics\":\"\",\"gift_points\":0,"
															+ "\"is_allow_duplicate\":0,\"is_allow_cancel\":1,"
															+ "\"is_offline_verify\":0,\"is_need_check\":0,\"is_white_list\":0,"
															+ "\"enterprise_ids\":\"\",\"group_no\":\"\",\"member_level\":\"\","
															+ "\"distributor_ids\":\"\",\"join_tips\":\"\",\"submit_form_tips\":\"\","
															+ "\"content\":\"\",\"distributor_id\":0,\"status\":\"ongoing\","
															+ "\"status_name\":\"进行中\",\"start_date\":\"2026-12-10 08:00:00\","
															+ "\"end_date\":\"2026-12-13 08:00:00\",\"record_info\":[{"
															+ "\"record_id\":9001,\"status\":\"pending\",\"reason\":\"\","
															+ "\"remark\":\"\",\"created\":1765123200,"
															+ "\"created_date\":\"2026-12-07 20:00:00\"}]}}}"),
									@ExampleObject(
											name = "success-anonymous",
											summary = "匿名且无表单：activity_info 只有 35 键，无 record_info/formdata",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_join_num\":0,"
															+ "\"activity_info\":{\"activity_id\":12,\"temp_id\":0,"
															+ "\"activity_name\":\"线下沙龙\",\"status\":\"ongoing\","
															+ "\"status_name\":\"进行中\",\"start_date\":\"2026-12-10 08:00:00\","
															+ "\"end_date\":\"2026-12-13 08:00:00\"}}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "activity_id 缺省 0 或查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（**标准 ApiResult，非 Dingo**）：activity_id 为 long 绑定，"
								+ "传非数字 → {code:400,msg:\"参数类型错误: activity_id\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SelfserviceFrontParamTypeMismatch400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: activity_id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（JWT 缺失/非法）→ "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；**方法体自身不抛 401**。",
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
	@GetMapping(value = "/wxapp/registrationActivity", name = "报名活动详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRegistrationActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "activity_id", defaultValue = "0") long activityId) {
		Locale locale = messageLocale(request, null);
		String requestLangTag = requestLangTag(request, null);
		long companyId = resolveCompanyId(request);
		long userId = parseClaimsUserId(request);
		Map<String, Object> data = registrationActivityFrontGetRegistrationActivityService.getRegistrationActivity(
				locale, requestLangTag, companyId, userId, activityId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "报名记录列表",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）。无 body。"
							+ "**全部入参为 String 绑定 + 宽松解析，故无参数类型 400**；"
							+ "但 page/pageSize 解析后 ≤0 或超 int 上限抛 BadRequestException，"
							+ "类级 badRequest=NONE → **真实 400 标准 ApiResult**「page 格式不正确」/「pageSize 格式不正确」。"
							+ "**page 缺省 1；pageSize 缺省 30，>200 截断为 200**（空白/缺省不报错）。"
							+ "**status 与 activity_id 的忽略规则是 raw 判定**：null/空串/字面 \"0\" 才忽略；"
							+ "status 非忽略且不属 pending/passed/rejected/verified/canceled → 嵌入 422「参数错误：{status}」；"
							+ "activity_id 取前导数字，≤0 则不加条件（\"0abc\" 会进入解析但结果 0 仍不过滤）。"
							+ "**查询恒按 claims.company_id + claims.user_id 过滤**（无有效 user_id 时按 0 查，通常空列表），"
							+ "record_id 倒序分页。"
							+ "**data 恒 2 键 {total_count, list}**；无命中 → list=[] 且不查活动表。"
							+ "list 元素恒 **37 键** = 记录 24 键（record_no 覆盖为左补零字符串、content 覆盖为 JSON 数组、"
							+ "reason/remark 多语言覆盖）+ 活动摘要 8 键 + activity_info + create_date + created_date "
							+ "+ status_name + action。"
							+ "**与详情端点差异**：is_sms_notice/is_wxapp_notice 恒布尔（null → false）；"
							+ "activity_info 为**另一套 9 键**（address/place/is_allow_duplicate/intro/pics/start_time/"
							+ "status_name/area/area_name，**无 is_offline_verify**），start_time 是"
							+ "「yyyy-MM-dd 周X HH:mm」中文星期文本；**不做活动详情多语言覆盖**（只覆盖顶层 activity_name）；"
							+ "额外输出 create_date 与同值别名 created_date。"
							+ "活动查无时摘要取空值（activity_name \"\"、时间 0、join_limit 0、通知 false、日期 \"\"）"
							+ "且 activity_info={}、action 三键全 0。"
							+ "副作用：无（只读 SELECT；area 中的数字 ID 另查 address 表拼 area_name）。",
			operationId = "h5app.wxapp.registrationrecordlist",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "status", required = false,
						description = "报名状态筛选（pending/passed/rejected/verified/canceled）；"
								+ "**null/空串/\"0\" 忽略筛选**；其他非法值 → 嵌入 422「参数错误：{status}」",
						example = "pending",
						schema = @Schema(type = "string",
								allowableValues = {"pending", "passed", "rejected", "verified", "canceled"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（**缺省/空白 → 1**；前导数字解析后 ≤0 或超 int → 真实 400「page 格式不正确」）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（**缺省/空白 → 30；>200 截断为 200**；"
								+ "解析后 ≤0 或超 int → 真实 400「pageSize 格式不正确」）",
						example = "30", schema = @Schema(type = "string", defaultValue = "30")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "activity_id", required = false,
						description = "活动 ID 筛选（**null/空串/\"0\" 忽略**；其余取前导数字，≤0 仍不过滤）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（决定记录 reason/remark、顶层 activity_name 的多语言覆盖与状态文案；缺省取公司默认语言）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}，list 元素恒 37 键。"
								+ "失败同 200：{data:{message:\"参数错误：{status}\",status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SelfserviceFrontRegistrationRecordListSuccessEnvelopeDoc.class,
									SelfserviceFrontRegistrationRecordListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "活动进行中的待审核记录（action.cancel/edit=1）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"record_id\":9001,\"activity_id\":12,\"user_id\":102,"
															+ "\"mobile\":\"13800000000\",\"wxapp_appid\":\"wx1234567890abcdef\","
															+ "\"open_id\":\"oABC1234567890\",\"status\":\"pending\","
															+ "\"content\":[{\"title\":\"报名信息\",\"formdata\":[{\"id\":1,"
															+ "\"field_title\":\"姓名\",\"field_name\":\"username\","
															+ "\"is_required\":\"true\",\"answer\":\"张三\"}]}],\"reason\":\"\","
															+ "\"created\":1765123200,\"updated\":1765209600,\"company_id\":38,"
															+ "\"verify_time\":0,\"verify_operator\":\"\",\"true_name\":\"张三\","
															+ "\"form_mobile\":\"13800000000\",\"group_no\":\"\",\"distributor_id\":0,"
															+ "\"record_no\":\"0001\",\"form_id\":1,\"get_points\":0,"
															+ "\"verify_code\":0,\"is_white_list\":0,\"remark\":\"\","
															+ "\"activity_name\":\"线下沙龙\",\"start_time\":1765296000,"
															+ "\"end_time\":1765555200,\"join_limit\":10,\"is_sms_notice\":true,"
															+ "\"is_wxapp_notice\":true,\"start_date\":\"2026-12-10 08:00:00\","
															+ "\"end_date\":\"2026-12-13 08:00:00\",\"activity_info\":{"
															+ "\"address\":\"示例路 1 号\",\"place\":\"示例会场\","
															+ "\"is_allow_duplicate\":0,\"intro\":\"\",\"pics\":\"\","
															+ "\"start_time\":\"2026-12-10 四 08:00\",\"status_name\":\"进行中\","
															+ "\"area\":\"上海市\",\"area_name\":\"\"},"
															+ "\"create_date\":\"2026-12-07 20:00:00\","
															+ "\"created_date\":\"2026-12-07 20:00:00\",\"status_name\":\"待审核\","
															+ "\"action\":{\"cancel\":1,\"edit\":1,\"apply\":0}}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无命中：list=[]，total_count 仍为真实计数",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "status 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数错误：unknown\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（**标准 ApiResult，非 Dingo**）：page/pageSize 前导数字解析后 ≤0 或超 int 上限 → "
								+ "{code:400,msg:\"page 格式不正确\"} 或 {code:400,msg:\"pageSize 格式不正确\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(
										implementation =
												SelfserviceFrontRegistrationRecordListBadRequest400EnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "bad-page",
											value = "{\"code\":400,\"msg\":\"page 格式不正确\"}"),
									@ExampleObject(
											name = "bad-page-size",
											value = "{\"code\":400,\"msg\":\"pageSize 格式不正确\"}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（JWT 缺失/非法）→ "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；**方法体自身不抛 401**。",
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
	@GetMapping(value = "/wxapp/registrationRecordList", name = "报名记录列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRegistrationRecordList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "status", required = false) String statusRaw,
			@RequestParam(name = "page", required = false) String pageRaw,
			@RequestParam(name = "pageSize", required = false) String pageSizeRaw,
			@RequestParam(name = "activity_id", required = false) String activityIdRaw) {
		Locale locale = messageLocale(request, null);
		String requestLangTag = requestLangTag(request, null);
		long authCompanyId = resolveCompanyId(request);
		long authUserId = parseClaimsUserId(request);
		int page = parseRegistrationRecordListPage(pageRaw);
		int pageSize = parseRegistrationRecordListPageSize(pageSizeRaw);
		Map<String, Object> data = registrationActivityFrontGetRegistrationRecordListService.getRegistrationRecordList(
				locale, requestLangTag, authCompanyId, authUserId, statusRaw, page, pageSize, activityIdRaw);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "报名记录详情",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）。无 body。"
							+ "**record_id 为 String 绑定 + LeadingNumberParser 宽松解析**（trim 后取前导数字，"
							+ "非数字/缺省 → 0），因此**无真实 400**。"
							+ "**按主键 selectById 查记录（不带 company_id 过滤）**；记录查无、user_id 为空、"
							+ "或 user_id 与 claims.user_id 不一致 → 嵌入 422「信息有误」（**越权读取被此校验拦住**）。"
							+ "**data 恒 35 键**：记录 24 键（**record_no 覆盖为字符串：不足 4 位左补零**；"
							+ "**content 覆盖为 JSON 数组**，空白/非数组/解析失败 → []；mobile/form_mobile 解密输出；"
							+ "reason/remark 多语言覆盖）+ 活动摘要 8 键 + activity_info + status_name + action。"
							+ "**活动查无（activity_id 为空/≤0/查不到）时**：摘要 8 键仍在但取空值"
							+ "（activity_name \"\"、start_time/end_time 0、join_limit 0、is_sms_notice/is_wxapp_notice null、"
							+ "start_date/end_date \"\"），**activity_info 为空对象 {}**；"
							+ "活动存在时 join_limit 为 null 取 1，activity_info 恒 9 键"
							+ "（其中 place/area/address/intro/pics 多语言覆盖，activity_name 覆盖的是顶层键）。"
							+ "**action 恒 3 键 cancel/edit/apply（0/1）**：start_time>now 或 end_time<now → 三者全 0；"
							+ "否则 cancel=status∈{pending,passed}，edit=form_id>0 且 status∈{pending,rejected}，"
							+ "apply=活动 is_allow_duplicate 真值（非 0 数字/true/非 \"0\" 非空串）。"
							+ "status_name 为记录状态 i18n（待审核/已通过/已拒绝/已核销/已取消；未知状态原样返回，空白 → \"\"）；"
							+ "activity_info.status_name 为活动状态 i18n（待开始/已结束/进行中）。"
							+ "副作用：无（只读 SELECT；area 中的数字 ID 另查 address 表拼 area_name）。",
			operationId = "h5app.wxapp.registrationrecordinfo",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "record_id", required = false,
						description = "报名记录 ID（**String 绑定 + 前导数字解析**：\"9001abc\" → 9001，非数字/缺省 → 0；"
								+ "查无或非本人 → 嵌入 422「信息有误」，不产生 400）",
						example = "9001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（决定记录 reason/remark、活动文本的多语言覆盖与状态文案；缺省取公司默认语言）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 35 键（activity_info 9 键或 {}，action 3 键，content 为卡片数组）。"
								+ "失败同 200：{data:{message:\"信息有误\",status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SelfserviceFrontRegistrationRecordInfoSuccessEnvelopeDoc.class,
									SelfserviceFrontRegistrationRecordInfoBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "活动进行中、待审核记录（action.cancel=1）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"record_id\":9001,"
															+ "\"activity_id\":12,\"user_id\":102,\"mobile\":\"13800000000\","
															+ "\"wxapp_appid\":\"wx1234567890abcdef\",\"open_id\":\"oABC1234567890\","
															+ "\"status\":\"pending\",\"content\":[{\"title\":\"报名信息\","
															+ "\"formdata\":[{\"id\":1,\"field_title\":\"姓名\","
															+ "\"field_name\":\"username\",\"is_required\":\"true\","
															+ "\"answer\":\"张三\"},{\"id\":2,\"field_title\":\"手机号\","
															+ "\"field_name\":\"mobile\",\"is_required\":\"true\","
															+ "\"answer\":\"13800000000\"}]}],\"reason\":\"\",\"created\":1765123200,"
															+ "\"updated\":1765209600,\"company_id\":38,\"verify_time\":0,"
															+ "\"verify_operator\":\"\",\"true_name\":\"张三\","
															+ "\"form_mobile\":\"13800000000\",\"group_no\":\"\",\"distributor_id\":0,"
															+ "\"record_no\":\"0001\",\"form_id\":1,\"get_points\":0,"
															+ "\"verify_code\":0,\"is_white_list\":0,\"remark\":\"\","
															+ "\"activity_name\":\"线下沙龙\",\"start_time\":1765296000,"
															+ "\"end_time\":1765555200,\"join_limit\":10,\"is_sms_notice\":true,"
															+ "\"is_wxapp_notice\":true,\"start_date\":\"2026-12-10 08:00:00\","
															+ "\"end_date\":\"2026-12-13 08:00:00\",\"activity_info\":{"
															+ "\"is_offline_verify\":0,\"is_allow_duplicate\":0,"
															+ "\"address\":\"示例路 1 号\",\"place\":\"示例会场\",\"intro\":\"\","
															+ "\"pics\":\"\",\"status_name\":\"进行中\",\"area\":\"上海市\","
															+ "\"area_name\":\"\"},\"status_name\":\"待审核\","
															+ "\"action\":{\"cancel\":1,\"edit\":1,\"apply\":0}}}"),
									@ExampleObject(
											name = "success-activity-missing",
											summary = "活动查无：摘要 8 键取空值、activity_info={}、action 全 0",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"record_id\":9002,"
															+ "\"activity_id\":99,\"user_id\":102,\"status\":\"passed\","
															+ "\"content\":[],\"record_no\":\"0002\",\"activity_name\":\"\","
															+ "\"start_time\":0,\"end_time\":0,\"join_limit\":0,"
															+ "\"is_sms_notice\":null,\"is_wxapp_notice\":null,"
															+ "\"start_date\":\"\",\"end_date\":\"\",\"activity_info\":{},"
															+ "\"status_name\":\"已通过\","
															+ "\"action\":{\"cancel\":0,\"edit\":0,\"apply\":0}}}"),
									@ExampleObject(
											name = "fail-information-error",
											summary = "记录查无 / 非本人 / record_id 非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"信息有误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（JWT 缺失/非法）→ "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；**方法体自身不抛 401**。",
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
	@GetMapping(value = "/wxapp/registrationRecordInfo", name = "报名记录详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRegistrationRecordInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "record_id", required = false) String recordIdRaw) {
		Locale locale = messageLocale(request, null);
		String requestLangTag = requestLangTag(request, null);
		String trimmed = recordIdRaw == null ? "" : recordIdRaw.trim();
		long recordId = LeadingNumberParser.parseAsLong(trimmed);
		long authUserId = parseClaimsUserId(request);
		Map<String, Object> data = registrationActivityFrontGetRegistrationRecordInfoService.getRegistrationRecordInfo(
				locale, requestLangTag, authUserId, recordId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "报名提交",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）。"
							+ "**claims 无有效 user_id → 嵌入 422「只有会员才可以参与报名」**（与 joinActivity 的真实 401 不同）。"
							+ "**合并规则：query 非 0 优先**（activity_id/record_id/distributor_id 三个 long，缺省 0），"
							+ "为 0 时才取 body 同名键（前导数字）；**非数字 query 触发真实 400「参数类型错误」**。"
							+ "**表单内容双通道且 query 优先**：先取 request 参数 formdata[content]（query 或 form，非空白即用），"
							+ "否则取 body.formdata.content；**JSON 请求下只能走 body**。"
							+ "内容可为卡片数组或其 JSON 字符串；卡片 formdata 必须为数组，"
							+ "行内 is_required 为字符串 \"true\" 且答案为空 → 422「{字段}必填」/「{卡片}下的{字段}必填」；"
							+ "field_name=mobile 的非空答案须匹配中国手机号，否则 422「请填写正确的手机号」；"
							+ "**数组答案入库前逗号拼接为字符串**；field_name=username 的答案在 true_name 为空时回填姓名。"
							+ "**与 joinActivity 的差异**：本入口**允许 record_id>0 修改自己的 pending/rejected 记录**，"
							+ "且**不校验 temp_id**（配置了表单的活动正走本入口）。"
							+ "activity_id 为 0 → 422「请指定报名活动」；record_id=0 时校验重复报名与名额（join_limit>0 按活动全量记录数）。"
							+ "**成功为标准 ApiResult**，data 恒 2 键 {record_data(24 键 DB 原值), activity_info(31 键 DB 原值)}；"
							+ "record_data.status：is_need_check=1 → pending，否则 passed。"
							+ "**副作用**：Redis 抢锁 registrationSubmit:{userId}（3s）与 genRecordNo:{activityId}:{分组}（10s）；"
							+ "INSERT 或 UPDATE registration_record（手机号加密存储、verify_code 随机 6 位）；"
							+ "passed 分支同步发放 gift_points 积分并回写 get_points、按 is_white_list+enterprise_ids 申请企业白名单。"
							+ "会员手机号取 claims.mobile，缺失时回查会员 region_mobile/mobile。",
			operationId = "h5app.wxapp.registrationsubmit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "报名入参（activity_id/record_id/distributor_id/formdata.content/country_code；**query 非 0 时优先**）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SelfserviceFrontRegistrationSubmitBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "submit-body",
														summary = "新建报名（表单内容为卡片数组）",
														value =
																"{\"activity_id\":12,\"distributor_id\":0,\"formdata\":{\"content\":[{"
																		+ "\"title\":\"报名信息\",\"formdata\":[{\"id\":1,"
																		+ "\"field_title\":\"姓名\",\"field_name\":\"username\","
																		+ "\"is_required\":\"true\",\"answer\":\"张三\"},{\"id\":2,"
																		+ "\"field_title\":\"手机号\",\"field_name\":\"mobile\","
																		+ "\"is_required\":\"true\",\"answer\":\"13800000000\"}]}]}}"),
												@ExampleObject(
														name = "submit-body-json-string",
														summary = "内容为 JSON 字符串（与数组等价）",
														value =
																"{\"activity_id\":12,\"formdata\":{\"content\":\"[{\\\"formdata\\\":[{"
																		+ "\\\"field_title\\\":\\\"姓名\\\",\\\"field_name\\\":\\\"username\\\","
																		+ "\\\"answer\\\":\\\"张三\\\"}]}]\"}}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "activity_id", required = false,
						description = "报名活动 ID（**long 绑定，缺省 0；非 0 时优先于 body**；非数字 → 真实 400）",
						example = "12", schema = @Schema(type = "integer", format = "int64", defaultValue = "0")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "record_id", required = false,
						description = "报名记录 ID（**long 绑定，缺省 0；非 0 时优先于 body**）；>0 为修改自己的 pending/rejected 记录",
						example = "0", schema = @Schema(type = "integer", format = "int64", defaultValue = "0")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "门店 ID（**long 绑定，缺省 0；非 0 时优先于 body**）；>0 时校验活动关联店铺",
						example = "0", schema = @Schema(type = "integer", format = "int64", defaultValue = "0")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "true_name", required = false,
						description = "真实姓名（**仅 query/form，body 不读**；trim 后为空时由表单 field_name=username 的答案回填）",
						example = "张三", schema = @Schema(type = "string")),
				@Parameter(name = "formdata[content]", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						required = false,
						description = "表单内容的扁平通道（**优先于 body.formdata.content**；query 或 form 皆可，"
								+ "非空白即用；值须为卡片数组的 JSON 字符串，否则 422「报名数据格式错误」）",
						example = "[{\"formdata\":[{\"field_title\":\"姓名\",\"field_name\":\"username\",\"answer\":\"张三\"}]}]",
						schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "文案语言（**优先于 body.country_code**；都无则取公司默认语言）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={record_data,activity_info}。"
								+ "失败同 200：{data:{message,status_code:422}}（文案清单见 SelfserviceFrontRegistrationSubmitBizFailData）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SelfserviceFrontRegistrationSubmitSuccessEnvelopeDoc.class,
									SelfserviceFrontRegistrationSubmitBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "免审核活动：status=passed，赠送积分已回写",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"record_data\":{"
															+ "\"record_id\":9001,\"activity_id\":12,\"user_id\":102,"
															+ "\"mobile\":\"13800000000\",\"wxapp_appid\":\"wx1234567890abcdef\","
															+ "\"open_id\":\"oABC1234567890\",\"status\":\"passed\","
															+ "\"content\":\"[{\\\"title\\\":\\\"报名信息\\\",\\\"formdata\\\":[{"
															+ "\\\"id\\\":1,\\\"field_title\\\":\\\"姓名\\\","
															+ "\\\"field_name\\\":\\\"username\\\",\\\"answer\\\":\\\"张三\\\"}]}]\","
															+ "\"reason\":\"\",\"created\":1765123200,\"updated\":1765123200,"
															+ "\"company_id\":38,\"verify_time\":0,\"verify_operator\":\"\","
															+ "\"true_name\":\"张三\",\"form_mobile\":\"13800000000\","
															+ "\"group_no\":\"\",\"distributor_id\":0,\"record_no\":1,"
															+ "\"form_id\":1,\"get_points\":10,\"verify_code\":526431,"
															+ "\"is_white_list\":0,\"remark\":\"\"},\"activity_info\":{"
															+ "\"activity_id\":12,\"distributor_id\":0,\"temp_id\":1,"
															+ "\"activity_name\":\"线下沙龙\",\"area\":\"上海市\",\"place\":\"示例会场\","
															+ "\"address\":\"示例路 1 号\",\"intro\":\"\",\"show_fields\":\"\","
															+ "\"pics\":\"\",\"gift_points\":10,\"is_allow_duplicate\":0,"
															+ "\"is_allow_cancel\":1,\"is_offline_verify\":0,\"is_need_check\":0,"
															+ "\"is_white_list\":0,\"enterprise_ids\":\"\",\"group_no\":\"\","
															+ "\"member_level\":\"\",\"distributor_ids\":\"\",\"join_tips\":\"\","
															+ "\"submit_form_tips\":\"\",\"content\":\"\",\"start_time\":1765296000,"
															+ "\"end_time\":1765555200,\"join_limit\":10,\"is_sms_notice\":true,"
															+ "\"is_wxapp_notice\":true,\"created\":1764806400,"
															+ "\"updated\":1764806400,\"company_id\":38}}}"),
									@ExampleObject(
											name = "fail-not-member",
											summary = "claims 无 user_id（**嵌入 422，非 401**）",
											value = "{\"data\":{\"message\":\"只有会员才可以参与报名\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-field-required",
											summary = "必填项为空（带卡片标题）",
											value = "{\"data\":{\"message\":\"报名信息下的姓名必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-content-empty",
											summary = "未传表单内容",
											value = "{\"data\":{\"message\":\"报名数据不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-rate-limit",
											summary = "3s 内重复提交",
											value = "{\"data\":{\"message\":\"活动太火爆了，请稍后再试\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（**标准 ApiResult，非 Dingo**）：activity_id/record_id/distributor_id 为 long 绑定，"
								+ "传非数字 → {code:400,msg:\"参数类型错误: {参数名}\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SelfserviceFrontParamTypeMismatch400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: activity_id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（JWT 缺失/非法）→ "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；"
								+ "**方法体的「只有会员才可以参与报名」走嵌入 422，不产生 401**。",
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
	@PostMapping(value = "/wxapp/registrationSubmit", name = "报名提交")
	public ResponseEntity<ApiResult<Map<String, Object>>> registrationSubmit(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "activity_id", defaultValue = "0") long activityIdParam,
			@RequestParam(name = "record_id", defaultValue = "0") long recordIdParam,
			@RequestParam(name = "distributor_id", defaultValue = "0") long distributorIdParam,
			@RequestParam(name = "true_name", required = false) String trueName,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Locale locale = messageLocale(request, body);
		long activityId = coalesceLong(activityIdParam, body, "activity_id");
		long recordId = coalesceLong(recordIdParam, body, "record_id");
		long distributorId = coalesceLong(distributorIdParam, body, "distributor_id");
		long userId = parseClaimsUserId(request);
		if (userId == 0L) {
			throw new ResourceException(
					messageSource.getMessage(RegistrationActivityFrontSubmitMessageKeys.ONLY_MEMBERS_CAN_REGISTER, null, locale));
		}
		long companyId = resolveCompanyId(request);
		String mobilePlain = resolveH5AuthMobilePlain(request, userId, companyId);
		String wxappAppid = parseClaimsString(request, "wxapp_appid");
		String openId = parseClaimsString(request, "open_id");

		if (activityId == 0L) {
			throw new ResourceException(
					messageSource.getMessage(RegistrationActivityFrontSubmitMessageKeys.PLEASE_SPECIFY_ACTIVITY, null, locale));
		}

		Object formdataContentRaw = resolveFormdataContent(request, body);
		String trimmedTrueName = trueName == null ? "" : trueName.trim();

		Map<String, Object> result =
				registrationActivityFrontRegistrationSubmitService.registrationSubmit(
						request,
						locale,
						userId,
						companyId,
						mobilePlain,
						wxappAppid,
						openId,
						activityId,
						recordId,
						distributorId,
						trimmedTrueName,
						formdataContentRaw);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "参加活动",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）。"
							+ "**claims 无有效 user_id → 真实 401**，i18n「只有会员才可以参与报名」被固定英文文案覆盖。"
							+ "**合并规则：query 非 0 优先**（activity_id / record_id / distributor_id 三个 long 参数，"
							+ "缺省 0），为 0 时才取 body 同名键（取前导数字）；**非数字 query 会触发真实 400「参数类型错误」**。"
							+ "**activity_id 为 0 → 嵌入 422「请指定报名活动」**；**record_id >0 → 嵌入 422「活动报名不允许修改」**"
							+ "（本入口只新建，不支持修改）。"
							+ "**类级 badRequest=NONE**：本方法不抛 BadRequest，无嵌入式 400。"
							+ "其余嵌入 422：活动太火爆了，请稍后再试（Redis 3s 抢锁）/ 活动不存在 / 活动未开始或已结束 / "
							+ "仅限特定会员参加 / 仅限特定店铺参加 / 活动名额已满，下次请早哦 / 不能重复报名 / "
							+ "**请填写报名表单（活动配置了 temp_id）** / 未查询到更新数据。"
							+ "手机号取 claims.mobile，缺失时回查会员 region_mobile / mobile。"
							+ "**data 恒 2 键 record_data（24 键）与 activity_info（31 键）**。"
							+ "**副作用**：Redis 抢锁 joinActivity:{userId}（TTL 3s）+ INSERT registration_record。",
			operationId = "h5app.wxapp.joinactivity",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "参加入参（activity_id/record_id/distributor_id/country_code；**query 非 0 时优先**）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SelfserviceFrontJoinActivityBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-activity",
														value = "{\"activity_id\":12}"),
												@ExampleObject(
														name = "body-with-distributor",
														value = "{\"activity_id\":12,\"distributor_id\":5}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "activity_id", required = false,
						description = "报名活动 ID（**long 绑定，缺省 0**；非 0 时优先于 body；非数字 → 真实 400「参数类型错误: activity_id」）",
						example = "12", schema = @Schema(type = "integer", format = "int64", defaultValue = "0")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "record_id", required = false,
						description = "报名记录 ID（**long 绑定，缺省 0**；**>0 → 嵌入 422「活动报名不允许修改」**）",
						example = "0", schema = @Schema(type = "integer", format = "int64", defaultValue = "0")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "门店 ID（**long 绑定，缺省 0**；非 0 时优先于 body）",
						example = "0", schema = @Schema(type = "integer", format = "int64", defaultValue = "0")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "文案语言（**优先于 body.country_code**；都无则取公司默认语言）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 2 键（record_data 24 键 / activity_info 31 键）。"
								+ "失败同 200：{data:{message,status_code:422}}（见 schema 说明列举的分支）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SelfserviceFrontJoinActivitySuccessEnvelopeDoc.class,
									SelfserviceFrontJoinActivityBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"record_data\":{"
															+ "\"record_id\":9001,\"activity_id\":12,\"user_id\":102,"
															+ "\"mobile\":\"13800000000\",\"wxapp_appid\":\"wx1234567890abcdef\","
															+ "\"open_id\":\"oABC1234567890\",\"status\":\"pending\","
															+ "\"content\":\"\",\"reason\":\"\",\"created\":1765123200,"
															+ "\"updated\":1765123200,\"company_id\":38,\"verify_time\":0,"
															+ "\"verify_operator\":\"\",\"true_name\":\"\",\"form_mobile\":\"13800000000\","
															+ "\"group_no\":\"\",\"distributor_id\":0,\"record_no\":1,"
															+ "\"form_id\":0,\"get_points\":0,\"verify_code\":0,"
															+ "\"is_white_list\":0,\"remark\":\"\"},\"activity_info\":{"
															+ "\"activity_id\":12,\"distributor_id\":0,\"temp_id\":0,"
															+ "\"activity_name\":\"线下沙龙\",\"area\":\"上海市\",\"place\":\"示例会场\","
															+ "\"address\":\"示例路 1 号\",\"intro\":\"\",\"show_fields\":\"\","
															+ "\"pics\":\"\",\"gift_points\":0,\"is_allow_duplicate\":0,"
															+ "\"is_allow_cancel\":1,\"is_offline_verify\":0,\"is_need_check\":0,"
															+ "\"is_white_list\":0,\"enterprise_ids\":\"\",\"group_no\":\"\","
															+ "\"member_level\":\"\",\"distributor_ids\":\"\",\"join_tips\":\"\","
															+ "\"submit_form_tips\":\"\",\"content\":\"\",\"start_time\":1765296000,"
															+ "\"end_time\":1765555200,\"join_limit\":0,\"is_sms_notice\":true,"
															+ "\"is_wxapp_notice\":true,\"created\":1764806400,"
															+ "\"updated\":1764806400,\"company_id\":38}}}"),
									@ExampleObject(
											name = "fail-activity-id",
											summary = "activity_id 为 0（嵌入 422）",
											value = "{\"data\":{\"message\":\"请指定报名活动\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-need-form",
											summary = "活动配置了表单（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写报名表单\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-too-popular",
											summary = "3 秒内重复提交（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动太火爆了，请稍后再试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-no-modify",
											summary = "record_id >0（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动报名不允许修改\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（**标准 ApiResult，非 Dingo**）：activity_id / record_id / distributor_id 为 long 绑定，"
								+ "传非数字 → MethodArgumentTypeMismatch → {code:400,msg:\"参数类型错误: {name}\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SelfserviceFrontParamTypeMismatch400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: activity_id\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 无有效 user_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}"
								+ "（i18n「只有会员才可以参与报名」被固定英文文案覆盖）。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = SelfserviceFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/joinActivity", name = "参加活动")
	public ResponseEntity<ApiResult<Map<String, Object>>> joinActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "activity_id", defaultValue = "0") long activityIdParam,
			@RequestParam(name = "record_id", defaultValue = "0") long recordIdParam,
			@RequestParam(name = "distributor_id", defaultValue = "0") long distributorIdParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Locale locale = messageLocale(request, body);
		long userId = parseClaimsUserId(request);
		long companyId = resolveCompanyId(request);
		long activityId = coalesceLong(activityIdParam, body, "activity_id");
		long recordId = coalesceLong(recordIdParam, body, "record_id");
		long distributorId = coalesceLong(distributorIdParam, body, "distributor_id");

		if (activityId == 0L) {
			throw new ResourceException(
					messageSource.getMessage(RegistrationActivityFrontSubmitMessageKeys.PLEASE_SPECIFY_ACTIVITY, null, locale));
		}
		if (userId == 0L) {
			throw new UnauthorizedException(
					messageSource.getMessage(RegistrationActivityFrontSubmitMessageKeys.ONLY_MEMBERS_CAN_REGISTER, null, locale));
		}
		if (recordId > 0L) {
			throw new ResourceException(
					messageSource.getMessage(
							RegistrationActivityFrontSubmitMessageKeys.JOIN_ACTIVITY_REGISTRATION_NOT_ALLOW_MODIFY, null, locale));
		}

		String mobilePlain = resolveH5AuthMobilePlain(request, userId, companyId);
		String wxappAppid = parseClaimsString(request, "wxapp_appid");
		String openId = parseClaimsString(request, "open_id");

		Map<String, Object> data =
				registrationActivityFrontRegistrationSubmitService.joinActivity(
						locale, userId, companyId, mobilePlain, wxappAppid, openId, activityId, distributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "取消记录",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）。"
							+ "**claims 无有效 user_id → 真实 401**，i18n「请登录后再取消」被固定英文文案覆盖"
							+ "（unauthorizedPassMessage 默认 false）。"
							+ "**双通道优先级与常见端点相反**：@RequestParam record_id（query/form）**优先**，"
							+ "仅当其为空白时才取 body.record_id（**body 不覆盖 query**）。"
							+ "**record_id 取前导数字**：解析为 0（缺失/空白/非数字/\"0\"）→ 嵌入 422「请指定报名记录ID」。"
							+ "**类级 badRequest=NONE**：本方法不抛 BadRequest，无真实 400。"
							+ "其余嵌入 422：报名记录不存在（按 record_id + user_id，**不区分公司**）/ "
							+ "报名状态不能取消（status 非 pending|passed）/ 活动不允许取消（activity_id 空或 0、活动查无、"
							+ "is_allow_cancel 空或 0）/ 未查询到更新数据。"
							+ "**data 恒 24 键报名记录**，status 恒 canceled、updated 为取消时刻；mobile/form_mobile 解密后输出。"
							+ "文案语言：query country_code > body country_code > 公司默认语言。"
							+ "**副作用**：UPDATE registration_record 的 status=canceled 与 updated。",
			operationId = "h5app.wxapp.cancelrecord",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "取消入参（record_id / country_code；**query 同名参数优先于 body**）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SelfserviceFrontCancelRecordBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-record-id",
														value = "{\"record_id\":9001}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "record_id", required = true,
						description = "报名记录 ID（**必填语义，query/form 优先于 body**；取前导数字为 0 → 嵌入 422「请指定报名记录ID」）",
						example = "9001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "文案语言（**优先于 body.country_code**；都无则取公司默认语言）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 24 键（status=canceled）。"
								+ "失败同 200：{data:{message,status_code:422}} —— "
								+ "请指定报名记录ID / 报名记录不存在 / 报名状态不能取消 / 活动不允许取消 / 未查询到更新数据。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									SelfserviceFrontCancelRecordSuccessEnvelopeDoc.class,
									SelfserviceFrontCancelRecordBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"record_id\":9001,"
															+ "\"activity_id\":12,\"user_id\":102,\"mobile\":\"13800000000\","
															+ "\"wxapp_appid\":\"wx1234567890abcdef\",\"open_id\":\"oABC1234567890\","
															+ "\"status\":\"canceled\",\"content\":\"\",\"reason\":\"\","
															+ "\"created\":1765123200,\"updated\":1765209600,\"company_id\":38,"
															+ "\"verify_time\":0,\"verify_operator\":\"\",\"true_name\":\"张三\","
															+ "\"form_mobile\":\"13800000000\",\"group_no\":\"\",\"distributor_id\":0,"
															+ "\"record_no\":0,\"form_id\":1,\"get_points\":0,\"verify_code\":0,"
															+ "\"is_white_list\":0,\"remark\":\"\"}}"),
									@ExampleObject(
											name = "fail-record-id",
											summary = "record_id 解析为 0（嵌入 422）",
											value = "{\"data\":{\"message\":\"请指定报名记录ID\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "状态非 pending/passed（嵌入 422）",
											value = "{\"data\":{\"message\":\"报名状态不能取消\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-allow",
											summary = "活动不允许取消（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不允许取消\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims 无有效 user_id → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}"
								+ "（i18n「请登录后再取消」被固定英文文案覆盖）。",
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
	@PostMapping(value = "/wxapp/cancelRecord", name = "取消记录")
	public ResponseEntity<ApiResult<Map<String, Object>>> cancelRecord(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "record_id", required = false) String recordIdQueryOrForm,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Locale locale = messageLocale(request, body);
		long userId = parseClaimsUserId(request);
		if (userId == 0L) {
			throw new UnauthorizedException(
					messageSource.getMessage(
							RegistrationActivityFrontCancelRecordMessageKeys.PLEASE_LOGIN_BEFORE_CANCEL, null, locale));
		}
		long recordId = parseRecordIdFromRaw(resolveRecordIdRaw(recordIdQueryOrForm, body));
		if (recordId == 0L) {
			throw new ResourceException(
					messageSource.getMessage(
							RegistrationActivityFrontCancelRecordMessageKeys.PLEASE_SPECIFY_REGISTRATION_RECORD_ID,
							null,
							locale));
		}
		Map<String, Object> data = registrationActivityFrontCancelRecordService.cancelRecord(locale, userId, recordId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "报名活动列表",
			description =
					"鉴权面**公开**：方法级 @FrontNoAuth 覆盖类级 @FrontAuth（security=[]；匿名可访问但须能解析 company_id）。"
							+ "company 请求属性缺失/非正 → 真实 401 Dingo 401001（固定英文文案）。无 body。"
							+ "**page / pageSize 缺省均为 1**（取前导数字，非数字 → 0）；**无参数校验失败分支**。"
							+ "**status 为 Tab**：空白 → 全部；取前导数字后 0 未开始 / 1 进行中 / 2 已结束；"
							+ "其他值（含非数字 → 0）按对应 Tab 处理，超 int 范围 → 视为全部。"
							+ "**排序**：status 空白（全部）时按「进行中 → 未开始 → 已结束」分组再 activity_id DESC；"
							+ "指定 Tab 时仅 activity_id DESC。"
							+ "**activity_name 为 LIKE %…% 模糊匹配**。"
							+ "**data 恒 2 键 {total_count(Integer), list}**；行 **36 固定键**"
							+ "（基础 31 + start_date/end_date + status/status_name + area_name）"
							+ "+ **条件 total_join_num（join_limit 非 0）** + **条件 record_info（claims.user_id>0）**。"
							+ "**与详情端点差异**：列表**只覆盖 activity_name 多语言**、**不输出 formdata**，"
							+ "但额外给出 **area_name**（area 的 ID 串查 address.label 直接拼接，无分隔符）。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.registrationactivity.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（**缺省 1**；取前导数字，非数字 → 0）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（**缺省 1**；取前导数字，非数字 → 0；无上限校验）",
						example = "10", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "status", required = false,
						description = "状态 Tab（空白 → 全部；0 未开始 / 1 进行中 / 2 已结束；其他值不加时间过滤）",
						example = "1", schema = @Schema(type = "string", allowableValues = {"0", "1", "2"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "activity_name", required = false,
						description = "活动名称模糊筛选（LIKE %…%；空白不筛选）",
						example = "沙龙", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（决定 activity_name 多语言覆盖与状态文案；缺省取公司默认语言）",
						example = "zh-CN", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序/生活号 appid（**仅匿名分支**参与公司解析）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "appid 的 header 等价来源（query appid 优先；仅匿名分支）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 2 键（行 36 固定键 + 2 条件键）。"
								+ "**本端点无业务失败信封**。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(
										implementation = SelfserviceFrontRegistrationActivityListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"activity_id\":12,\"temp_id\":0,\"activity_name\":\"线下沙龙\","
															+ "\"start_time\":1765296000,\"end_time\":1765555200,"
															+ "\"join_limit\":10,\"is_sms_notice\":true,\"is_wxapp_notice\":true,"
															+ "\"created\":1764806400,\"updated\":1764806400,\"company_id\":38,"
															+ "\"area\":\"1\",\"place\":\"示例会场\",\"address\":\"示例路 1 号\","
															+ "\"intro\":\"\",\"show_fields\":\"\",\"pics\":\"\",\"gift_points\":0,"
															+ "\"is_allow_duplicate\":0,\"is_allow_cancel\":1,"
															+ "\"is_offline_verify\":0,\"is_need_check\":0,\"is_white_list\":0,"
															+ "\"enterprise_ids\":\"\",\"group_no\":\"\",\"member_level\":\"\","
															+ "\"distributor_ids\":\"\",\"join_tips\":\"\",\"submit_form_tips\":\"\","
															+ "\"content\":\"\",\"distributor_id\":0,"
															+ "\"start_date\":\"2026-12-10 08:00:00\","
															+ "\"end_date\":\"2026-12-13 08:00:00\",\"status\":\"ongoing\","
															+ "\"status_name\":\"进行中\",\"area_name\":\"上海市\","
															+ "\"total_join_num\":3,\"record_info\":[{\"record_id\":9001,"
															+ "\"status\":\"pending\",\"reason\":\"\",\"remark\":null,"
															+ "\"created\":1765123200,\"created_date\":\"2026-12-07 20:00:00\"}]}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配活动",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析全失败直写，或 company 请求属性缺失/非正 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@FrontNoAuth
	@GetMapping(value = "/wxapp/registrationActivityList", name = "报名活动列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getRegistrationActivityList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "page", required = false) String pageRaw,
			@RequestParam(name = "pageSize", required = false) String pageSizeRaw,
			@RequestParam(name = "status", required = false) String statusRaw,
			@RequestParam(name = "activity_name", required = false) String activityName) {
		Locale locale = messageLocale(request, null);
		String requestLangTag = requestLangTag(request, null);
		int page = pageRaw == null ? 1 : (int) LeadingNumberParser.parseAsLong(pageRaw.trim());
		int pageSize = pageSizeRaw == null ? 1 : (int) LeadingNumberParser.parseAsLong(pageSizeRaw.trim());
		Integer statusTab = parseRegistrationActivityListStatusTab(statusRaw);
		String activityNameTrimmed = activityName == null ? "" : activityName.trim();
		long companyId = resolveCompanyId(request);
		Map<String, Object> data = registrationActivityFrontGetRegistrationActivityListService.getRegistrationActivityList(
				locale,
				requestLangTag,
				companyId,
				parseClaimsUserId(request),
				page,
				pageSize,
				statusTab,
				activityNameTrimmed);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parseRegistrationRecordListPage(String pageRaw) {
		if (pageRaw == null || pageRaw.isBlank()) {
			return 1;
		}
		long p = LeadingNumberParser.parseAsLong(pageRaw.trim());
		if (p <= 0L || p > Integer.MAX_VALUE) {
			throw new BadRequestException("page 格式不正确");
		}
		return (int) p;
	}

	/**
	 * 前端 Tab：不传或空 = 全部；0 = 未开始；1 = 进行中；2 = 已结束。
	 */
	private static Integer parseRegistrationActivityListStatusTab(String statusRaw) {
		if (statusRaw == null || statusRaw.isBlank()) {
			return null;
		}
		long parsed = LeadingNumberParser.parseAsLong(statusRaw.trim());
		if (parsed < Integer.MIN_VALUE || parsed > Integer.MAX_VALUE) {
			return null;
		}
		return (int) parsed;
	}

	private static int parseRegistrationRecordListPageSize(String pageSizeRaw) {
		if (pageSizeRaw == null || pageSizeRaw.isBlank()) {
			return 30;
		}
		long p = LeadingNumberParser.parseAsLong(pageSizeRaw.trim());
		if (p <= 0L || p > Integer.MAX_VALUE) {
			throw new BadRequestException("pageSize 格式不正确");
		}
		int ps = (int) p;
		if (ps > 200) {
			return 200;
		}
		return ps;
	}

	private static String resolveRecordIdRaw(String recordIdQueryOrForm, Map<String, Object> body) {
		String s1 = recordIdQueryOrForm == null ? "" : recordIdQueryOrForm.trim();
		if (StringUtils.hasText(s1)) {
			return s1;
		}
		if (body != null && body.get("record_id") != null) {
			Object v = body.get("record_id");
			String recordIdRaw;
			if (v instanceof Number n) {
				recordIdRaw = String.valueOf(n.longValue());
			} else {
				recordIdRaw = String.valueOf(v).trim();
			}
			if (StringUtils.hasText(recordIdRaw)) {
				return recordIdRaw;
			}
		}
		return null;
	}

	private static long parseRecordIdFromRaw(String recordIdRaw) {
		if (recordIdRaw == null) {
			return 0L;
		}
		String t = recordIdRaw.trim();
		if (!StringUtils.hasText(t)) {
			return 0L;
		}
		return LeadingNumberParser.parseAsLong(t);
	}

	private static Object resolveFormdataContent(HttpServletRequest request, Map<String, Object> body) {
		String flat = request.getParameter("formdata[content]");
		if (StringUtils.hasText(flat)) {
			return flat;
		}
		if (body == null) {
			return null;
		}
		Object fd = body.get("formdata");
		if (fd instanceof Map<?, ?> m) {
			return m.get("content");
		}
		return null;
	}

	private Locale messageLocale(HttpServletRequest request, Map<String, Object> body) {
		return RegistrationActivityFrontRequestLocale.messageLocale(
				langueProperties, request, body, companyDefaultLanguage(request));
	}

	private String requestLangTag(HttpServletRequest request, Map<String, Object> body) {
		return RegistrationActivityFrontRequestLocale.langTag(
				langueProperties, request, body, companyDefaultLanguage(request));
	}

	private String companyDefaultLanguage(HttpServletRequest request) {
		return companyLanguageResolver.getDefaultLanguage(resolveCompanyId(request));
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

	private static String parseClaimsMobile(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> claims)) {
			return "";
		}
		if (!claims.containsKey("mobile")) {
			return "";
		}
		Object v = claims.get("mobile");
		return v == null ? "" : String.valueOf(v).trim();
	}

	private String resolveH5AuthMobilePlain(HttpServletRequest request, long userId, long companyId) {
		String fromClaims = parseClaimsMobile(request);
		if (StringUtils.hasText(fromClaims)) {
			return fromClaims.trim();
		}
		if (userId <= 0L) {
			return "";
		}
		Map<String, Object> member = memberAccountService.getMemberInfo(userId, companyId);
		if (member == null || member.isEmpty()) {
			return "";
		}
		Object reg = member.get("region_mobile");
		if (reg != null && StringUtils.hasText(reg.toString().trim())) {
			return reg.toString().trim();
		}
		if (member.get("mobile") != null) {
			return String.valueOf(member.get("mobile")).trim();
		}
		return "";
	}

	private static String parseClaimsString(HttpServletRequest request, String key) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> claims)) {
			return "";
		}
		Object v = claims.get(key);
		return v == null ? "" : String.valueOf(v).trim();
	}

	private static long coalesceLong(long param, Map<String, Object> body, String key) {
		if (param != 0L) {
			return param;
		}
		if (body == null) {
			return 0L;
		}
		Object v = body.get(key);
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		String t = String.valueOf(v).trim();
		if (!StringUtils.hasText(t)) {
			return 0L;
		}
		return LeadingNumberParser.parseAsLong(t);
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
}
