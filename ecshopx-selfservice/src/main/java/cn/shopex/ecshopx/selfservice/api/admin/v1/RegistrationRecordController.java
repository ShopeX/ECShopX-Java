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

package cn.shopex.ecshopx.selfservice.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.selfservice.dto.admin.v1.RegistrationRecordRegistrationVerifyCommand;
import cn.shopex.ecshopx.selfservice.dto.admin.v1.RegistrationRecordUpdateDataInfoCommand;
import cn.shopex.ecshopx.selfservice.service.RegistrationRecordRegistrationReviewInputMerger;
import cn.shopex.ecshopx.selfservice.service.RegistrationRecordRegistrationReviewService;
import cn.shopex.ecshopx.selfservice.service.RegistrationRecordDataInfoService;
import cn.shopex.ecshopx.selfservice.service.RegistrationRecordRegistrationVerifyInputMerger;
import cn.shopex.ecshopx.selfservice.service.RegistrationRecordRegistrationVerifyService;
import cn.shopex.ecshopx.selfservice.service.RegistrationRecordUpdateDataInfoInputMerger;
import cn.shopex.ecshopx.selfservice.service.RegistrationRecordUpdateDataInfoService;
import cn.shopex.ecshopx.selfservice.service.export.RegistrationRecordExportOrchestratorService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationRecordExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationRecordExportBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationRecordExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationRecordInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationRecordListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationRecordUpdateBodyDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationRecordUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationReviewBodyDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationReviewSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationVerifyBodyDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationVerifySuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationVerifyLogSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationVerifyLogBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationVerifyLogActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationVerifyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationVerifyActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationReviewBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationReviewActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationRecordUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationRecordUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationRecordListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationRecordListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationRecordInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationRecordInfoActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-报名记录", description = "报名记录列表/详情/更新/审核/核销/导出（selfservice registration record）")
@RestController("selfserviceRegistrationRecordAdminV1")
@RequestMapping("/api/v1")
public class RegistrationRecordController {

	private final RegistrationRecordUpdateDataInfoService registrationRecordUpdateDataInfoService;
	private final RegistrationRecordUpdateDataInfoInputMerger registrationRecordUpdateDataInfoInputMerger;
	private final RegistrationRecordRegistrationVerifyInputMerger registrationRecordRegistrationVerifyInputMerger;
	private final RegistrationRecordRegistrationVerifyService registrationRecordRegistrationVerifyService;
	private final RegistrationRecordRegistrationReviewInputMerger registrationRecordRegistrationReviewInputMerger;
	private final RegistrationRecordRegistrationReviewService registrationRecordRegistrationReviewService;
	private final RegistrationRecordExportOrchestratorService registrationRecordExportOrchestratorService;
	private final RegistrationRecordDataInfoService registrationRecordDataInfoService;
	private final MessageSource messageSource;
	private final LangueProperties langueProperties;

	public RegistrationRecordController(
			RegistrationRecordUpdateDataInfoService registrationRecordUpdateDataInfoService,
			RegistrationRecordUpdateDataInfoInputMerger registrationRecordUpdateDataInfoInputMerger,
			RegistrationRecordRegistrationVerifyInputMerger registrationRecordRegistrationVerifyInputMerger,
			RegistrationRecordRegistrationVerifyService registrationRecordRegistrationVerifyService,
			RegistrationRecordRegistrationReviewInputMerger registrationRecordRegistrationReviewInputMerger,
			RegistrationRecordRegistrationReviewService registrationRecordRegistrationReviewService,
			RegistrationRecordExportOrchestratorService registrationRecordExportOrchestratorService,
			RegistrationRecordDataInfoService registrationRecordDataInfoService,
			MessageSource messageSource,
			LangueProperties langueProperties) {
		this.registrationRecordUpdateDataInfoService = registrationRecordUpdateDataInfoService;
		this.registrationRecordUpdateDataInfoInputMerger = registrationRecordUpdateDataInfoInputMerger;
		this.registrationRecordRegistrationVerifyInputMerger = registrationRecordRegistrationVerifyInputMerger;
		this.registrationRecordRegistrationVerifyService = registrationRecordRegistrationVerifyService;
		this.registrationRecordRegistrationReviewInputMerger = registrationRecordRegistrationReviewInputMerger;
		this.registrationRecordRegistrationReviewService = registrationRecordRegistrationReviewService;
		this.registrationRecordExportOrchestratorService = registrationRecordExportOrchestratorService;
		this.registrationRecordDataInfoService = registrationRecordDataInfoService;
		this.messageSource = messageSource;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "报名记录列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "只读，无写库/异步/第三方副作用。**page/pageSize 缺省 0；pageSize≤0 时不分页返回全部**（page<1 时 offset 钳位 0）。activi"
					+ "ty_id 严格 Long>0 才过滤（非法忽略）；mobile 加密后精确匹配；status 精确匹配（pending/passed/rejected/verified/ca"
					+ "nceled，任意值均接受）；true_name **明文精确匹配**（非模糊）；is_white_list 整数解析：0/非法不过滤、1 → =1、**其他非零整数 → =0"
					+ "**。start_time/end_time **独立生效**（过滤 created 报名时间；非纯数字/超 int 范围 → 422「时间参数格式错误」）。行 35 恒有键 "
					+ "+ 条件键 created_date/create_date（created null/0 缺失，两键同值）与 tem_name（模板缺失回退 form_id 数值）。acti"
					+ "vity_name 当前公司查无活动时**回退为 activity_id 数值**；活动块 selectBatchIds **不带公司过滤**；mobile 解密明文（x-da"
					+ "tapass-block 真值时脱敏），true_name/form_mobile 不脱敏；**content 列表不脱敏**（与详情不同）。日期格式化固定 Asia/Shan"
					+ "ghai；activity_info.start_time 为「yyyy-MM-dd 周X HH:mm」展示串。record_id 倒序。@DataPass 审计。@Activ"
					+ "ated(selfhelp.registrationRecord.list) 失败 → HTTP 200 + data.status_code=500 + data.code（"
					+ "400500/400002/42014）。",
			operationId = "selfhelp.registrationRecord.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（整数；缺省/非法 → 0；<1 时 offset 钳位 0；仅 pageSize>0 时参与分页）", example = "1",
						schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（整数；缺省/非法 → 0；**≤0 时不分页返回全部满足条件记录**；无上限）", example = "20",
						schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "activity_id", in = ParameterIn.QUERY,
						description = "按活动过滤（严格整数>0 才生效；非法/≤0 忽略）",
						example = "101", schema = @Schema(type = "string")),
				@Parameter(name = "start_time", in = ParameterIn.QUERY,
						description = "报名时间下界（Unix 秒，过滤 created；**独立生效**；非纯数字/超 int 范围 → 422「时间参数格式错误」）",
						example = "1764000000", schema = @Schema(type = "string")),
				@Parameter(name = "end_time", in = ParameterIn.QUERY,
						description = "报名时间上界（Unix 秒；规则同 start_time，独立生效）",
						example = "1765000000", schema = @Schema(type = "string")),
				@Parameter(name = "mobile", in = ParameterIn.QUERY,
						description = "手机号（trim 后加密精确匹配加密列）",
						example = "13800138000", schema = @Schema(type = "string")),
				@Parameter(name = "status", in = ParameterIn.QUERY,
						description = "记录状态精确匹配（pending=待审核/passed=已通过/rejected=已拒绝/verified=已核销/canceled=已取消；未知值也参与匹配，通常无结果）",
						example = "passed", schema = @Schema(type = "string")),
				@Parameter(name = "true_name", in = ParameterIn.QUERY,
						description = "真实姓名（trim 后**明文精确匹配**，非模糊）",
						example = "张三", schema = @Schema(type = "string")),
				@Parameter(name = "is_white_list", in = ParameterIn.QUERY,
						description = "白名单过滤（整数解析：0/非法不过滤；1 → 仅白名单；**其他非零整数 → 仅非白名单**）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "x-datapass-block", in = ParameterIn.QUERY,
						description = "数据通行证屏蔽标记（真值=非空且非 0/false；亦可经同名 header 或拦截器 attribute；真值时行 mobile 脱敏 138******00）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "x-datapass-block", in = ParameterIn.HEADER,
						description = "同上（另一通道）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}"
								+ "（行 35 恒有键 + 条件键 created_date/create_date/tem_name）。"
								+ "业务失败：data.status_code=422（company_id 无效 / 时间参数格式错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceRegistrationRecordListSuccessEnvelopeDoc.class,
													SelfserviceRegistrationRecordListBizFailEnvelopeDoc.class,
													SelfserviceRegistrationRecordListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一行（37 键含全部条件键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"record_id\":5"
													+ "01,\"activity_id\":101,\"user_id\":2001,\"mobile\":\"13800138000\",\"wxapp_appid\":\"wx1"
													+ "234567890abcdef\",\"open_id\":\"oX-abc123\",\"status\":\"passed\",\"content\":[{\"formda"
													+ "ta\":[{\"id\":1,\"field_title\":\"姓名\",\"field_name\":\"username\",\"answer\":\"张三\"}]}]"
													+ ",\"reason\":null,\"created\":1764892800,\"updated\":1764892800,\"company_id\":1,\"verify"
													+ "_time\":0,\"verify_operator\":\"\",\"true_name\":\"张三\",\"form_mobile\":\"13800138000\","
													+ "\"group_no\":\"G001\",\"distributor_id\":0,\"record_no\":\"0501\",\"form_id\":1,\"get_po"
													+ "ints\":100,\"verify_code\":888666,\"is_white_list\":0,\"remark\":null,\"created_date\":"
													+ "\"2025-12-05 08:00:00\",\"create_date\":\"2025-12-05 08:00:00\",\"activity_name\":\"新品试吃"
													+ "报名\",\"start_time\":1765000000,\"end_time\":1765600000,\"join_limit\":50,\"is_sms_notice"
													+ "\":true,\"is_wxapp_notice\":false,\"start_date\":\"2025-12-06 12:26:40\",\"end_date\":\""
													+ "2025-12-13 10:13:20\",\"activity_info\":{\"address\":\"科苑路 15 号\",\"place\":\"科技园活动中心\","
													+ "\"is_allow_duplicate\":0,\"intro\":\"新品试吃线下活动\",\"pics\":\"[\\\"https://cdn.example.com/"
													+ "reg/1.jpg\\\"]\",\"start_time\":\"2025-12-06 六 12:26\",\"status_name\":\"进行中\",\"area\":"
													+ "\"110000,110100\",\"area_name\":\"北京市市辖区\"},\"status_name\":\"已通过\",\"tem_name\":\"通用报名表"
													+ "\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（total_count=0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-time",
											summary = "时间参数非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"时间参数格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.registrationRecord.list】\",\"status_code\":500"
													+ ",\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（多语言覆盖读失败仅 debug 日志，不影响响应）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "selfhelp.registrationRecord.list")
	@GetMapping(value = "/selfhelp/registrationRecord/list", name = "报名记录列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDatalist(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false, defaultValue = "0") String pageParam,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false, defaultValue = "0") String pageSizeParam,
			@Parameter(hidden = true) @RequestParam(name = "activity_id", required = false) String activityIdParam,
			@Parameter(hidden = true) @RequestParam(name = "start_time", required = false) String startTimeRaw,
			@Parameter(hidden = true) @RequestParam(name = "end_time", required = false) String endTimeRaw,
			@Parameter(hidden = true) @RequestParam(name = "mobile", required = false) String mobileRaw,
			@Parameter(hidden = true) @RequestParam(name = "status", required = false) String statusRaw,
			@Parameter(hidden = true) @RequestParam(name = "true_name", required = false) String trueNameRaw,
			@Parameter(hidden = true) @RequestParam(name = "is_white_list", required = false) String isWhiteListRaw) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		String langTag = RequestLangTag.current(langueProperties);
		boolean datapassBlocked = resolveDatapassBlocked(httpRequest);
		Locale locale = LocaleContextHolder.getLocale();
		int page = parseNonNegativeIntDefaultZero(pageParam);
		int pageSize = parseNonNegativeIntDefaultZero(pageSizeParam);
		Long activityId = parsePositiveLongOrNull(activityIdParam);
		String mobileTrim = trimToNull(mobileRaw);
		String statusTrim = trimToNull(statusRaw);
		String trueNameTrim = trimToNull(trueNameRaw);
		Map<String, Object> resultMap =
				registrationRecordDataInfoService.getDatalist(
						companyId,
						langTag,
						locale,
						page,
						pageSize,
						activityId,
						startTimeRaw,
						endTimeRaw,
						mobileTrim,
						statusTrim,
						trueNameTrim,
						isWhiteListRaw,
						datapassBlocked);
		return ResponseEntity.ok(ApiResult.ok(resultMap));
	}

	private static int parseNonNegativeIntDefaultZero(String raw) {
		if (!StringUtils.hasText(raw)) {
			return 0;
		}
		try {
			int v = Integer.parseInt(raw.trim());
			return Math.max(0, v);
		} catch (NumberFormatException ex) {
			return 0;
		}
	}

	private static Long parsePositiveLongOrNull(String raw) {
		if (!StringUtils.hasText(raw)) {
			return null;
		}
		try {
			long v = Long.parseLong(raw.trim());
			return v > 0L ? v : null;
		} catch (NumberFormatException ex) {
			return null;
		}
	}

	private static String trimToNull(String raw) {
		if (raw == null) {
			return null;
		}
		String t = StringUtils.trimWhitespace(raw);
		return StringUtils.hasText(t) ? t : null;
	}

	@Operation(
			summary = "获取表单模板详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "只读，无写库/异步/第三方副作用。**mapping.name「获取表单模板详情」为历史命名，实际返回报名记录详情**。record_id 严格 Long.parseLong（"
					+ "trim；空/\"0\"/非法/≤0 → **200 成功 data=[]，此分支不校验 company_id**）；记录不存在/跨租户 → **200 成功 data={co"
					+ "ntent:null}**。详情恒 34 键：mobile/form_mobile **解密明文**、true_name 不脱敏；record_no 字符串至少 4 位左补零；"
					+ "reason/remark 多语言覆盖（请求语言→zhCN 兜底，**查询不带公司过滤**）；活动信息（activity_name/start_time/end_time/jo"
					+ "in_limit/两通知开关/start_date/end_date/activity_info）活动缺失时给零值/空串/null/{}；日期格式化**固定 Asia/Shan"
					+ "ghai**。content 为报名表卡片数组（formdata 元素 id/field_title/field_name/answer，其余键运行时透传；空/非法 → []）"
					+ "；**x-datapass-block 真值**（attribute/query/header 三通道；非空且非 0/false）时对 formdata.answer 字符串化"
					+ "并按 field_name 脱敏（username/mobile/birthday/bankcard/idcard/address）。status_name：待审核/已通过/已"
					+ "拒绝/已核销/已取消（Locale）。@DataPass 审计。@Activated(selfhelp.registrationRecord.info) 失败 → HTTP 2"
					+ "00 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.registrationRecord.info",
			parameters = {
				@Parameter(name = "record_id", in = ParameterIn.QUERY,
						description = "报名记录ID（严格整数解析；缺失/\"0\"/非法/≤0 → 200 data=[]（不校验 company_id）；不存在/跨租户 → 200 data={content:null}）",
						example = "501", schema = @Schema(type = "string")),
				@Parameter(name = "x-datapass-block", in = ParameterIn.QUERY,
						description = "数据通行证屏蔽标记（真值=非空且非 0/false；亦可经同名 header 或拦截器 attribute 提供；真值时 content.formdata.answer 脱敏）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "x-datapass-block", in = ParameterIn.HEADER,
						description = "同上（query/attribute 之外的另一通道）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data=详情对象（恒 34 键）"
								+ "或 []（record_id 无效）或 {content:null}（不存在/跨租户）。"
								+ "业务失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceRegistrationRecordInfoSuccessEnvelopeDoc.class,
													SelfserviceRegistrationRecordInfoBizFailEnvelopeDoc.class,
													SelfserviceRegistrationRecordInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（34 键，含 activity_info 13 键与 content 卡片）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"record_id\":501,\"activity_id\":101,\"user"
													+ "_id\":2001,\"mobile\":\"13800138000\",\"status\":\"passed\",\"reason\":null,\"remark\":n"
													+ "ull,\"created\":1764892800,\"updated\":1764892800,\"company_id\":1,\"verify_time\":0,\"v"
													+ "erify_operator\":\"\",\"true_name\":\"张三\",\"form_mobile\":\"13800138000\",\"group_no\":"
													+ "\"G001\",\"wxapp_appid\":\"wx1234567890abcdef\",\"open_id\":\"oX-abc123\",\"distributor_"
													+ "id\":0,\"record_no\":\"0501\",\"form_id\":1,\"get_points\":100,\"verify_code\":888666,\""
													+ "is_white_list\":0,\"activity_name\":\"新品试吃报名\",\"start_time\":1765000000,\"end_time\":17"
													+ "65600000,\"join_limit\":50,\"is_sms_notice\":true,\"is_wxapp_notice\":false,\"start_date"
													+ "\":\"2025-12-06 12:26:40\",\"end_date\":\"2025-12-13 10:13:20\",\"activity_info\":{\"is_"
													+ "offline_verify\":1,\"is_allow_duplicate\":0,\"address\":\"科苑路 15 号\",\"place\":\"科技园活动中心"
													+ "\",\"intro\":\"新品试吃线下活动\",\"pics\":\"[\\\"https://cdn.example.com/reg/1.jpg\\\"]\",\"are"
													+ "a\":\"110000,110100\",\"activity_name\":\"新品试吃报名\",\"join_tips\":\"每人限报一次\",\"submit_for"
													+ "m_tips\":\"提交后请等待审核\",\"content\":\"<p>活动详情</p>\",\"status_name\":\"进行中\",\"area_name\":"
													+ "\"北京市市辖区\"},\"status_name\":\"已通过\",\"content\":[{\"formdata\":[{\"id\":1,\"field_title"
													+ "\":\"姓名\",\"field_name\":\"username\",\"answer\":\"张三\"},{\"id\":2,\"field_title\":\"手机号"
													+ "\",\"field_name\":\"mobile\",\"answer\":\"13800138000\"}]}]}}"),
									@ExampleObject(
											name = "success-missing",
											summary = "记录不存在/跨租户（data={content:null}）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"content\":null}}"),
									@ExampleObject(
											name = "success-noid",
											summary = "record_id 缺失/非法（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.registrationRecord.info】\",\"status_code\":500"
													+ ",\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（多语言覆盖读失败仅 debug 日志，不影响响应）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "selfhelp.registrationRecord.info")
	@GetMapping(value = "/selfhelp/registrationRecord/get", name = "获取表单模板详情")
	public ResponseEntity<ApiResult<Object>> getDataInfo(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @RequestParam(name = "record_id", required = false) String recordIdParam) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Long recordId = parsePositiveRecordId(recordIdParam);
		if (recordId == null) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		long companyId = parseCompanyId(jwt);
		Locale locale = LocaleContextHolder.getLocale();
		String langTag = RequestLangTag.current(langueProperties);
		boolean datapassBlocked = resolveDatapassBlocked(httpRequest);
		Map<String, Object> body =
				registrationRecordDataInfoService.getDataInfo(
						companyId, recordId, langTag, locale, datapassBlocked);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	private static Long parsePositiveRecordId(String recordIdParam) {
		if (recordIdParam == null) {
			return null;
		}
		String t = StringUtils.trimWhitespace(recordIdParam);
		if (!StringUtils.hasText(t) || "0".equals(t)) {
			return null;
		}
		try {
			long id = Long.parseLong(t);
			if (id <= 0L) {
				return null;
			}
			return id;
		} catch (NumberFormatException ex) {
			return null;
		}
	}

	private static boolean resolveDatapassBlocked(HttpServletRequest request) {
		if (truthyDatapassToken(request.getAttribute("x-datapass-block"))) {
			return true;
		}
		if (truthyDatapassToken(request.getParameter("x-datapass-block"))) {
			return true;
		}
		if (truthyDatapassToken(request.getHeader("x-datapass-block"))) {
			return true;
		}
		return false;
	}

	private static boolean truthyDatapassToken(Object token) {
		if (token == null) {
			return false;
		}
		if (token instanceof Number n) {
			return n.intValue() != 0;
		}
		if (Boolean.TRUE.equals(token)) {
			return true;
		}
		String t = token.toString().trim();
		if (t.isEmpty() || "0".equals(t) || "false".equalsIgnoreCase(t)) {
			return false;
		}
		return true;
	}

	@Operation(
			summary = "更新报名记录",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**@FlexibleBody(required=false) JsonNode，仅读取 record_id 与 remark**；record_id：body 含该键时优先（"
					+ "null/空对象/空数组/空白串 → 422「报名记录id不能为空」；布尔→1/0、数字截断、字符串 intval 前缀），body 无该键时读 query/form（缺失/空"
					+ "串 → 同 422），**同名 query 与 body 等价（body 优先）**。remark 为**唯一可更新业务字段**（JSON：非 null 才写，对象/数组序列化"
					+ " JSON 文本；非 JSON：参数存在即写，空串也写）；未提供保留原值。当前公司无此记录/影响 0 行 → 422「未查询到更新数据」（Locale 消息）。成功为标准 Ap"
					+ "iResult {code:200,msg:success,data:{status:true,result}}（result=toApiRow 恒 24 键；**conten"
					+ "t 原始字符串、record_no 原始数值**，与列表/详情加工形态不同）。副作用：UPDATE 记录（updated=now）+ remark 提供时写多语言表（请求语言分"
					+ "表 UPSERT）；**方法无 @Transactional**。POST 触发 @ShopLog；@DataPass 审计。@Activated(selfhelp.regis"
					+ "trationRecord.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/420"
					+ "14）。",
			operationId = "selfhelp.registrationRecord.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SelfserviceRegistrationRecordUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "更新备注（record_id 亦可走 query）",
													value =
													"{\"record_id\":501,\"remark\":\"电话确认参加\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true,result（24 键）}。"
								+ "业务/参数失败：data.status_code=422（报名记录id不能为空 / 未查询到更新数据 / company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceRegistrationRecordUpdateSuccessEnvelopeDoc.class,
													SelfserviceRegistrationRecordUpdateBizFailEnvelopeDoc.class,
													SelfserviceRegistrationRecordUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（result 24 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"result\":{\"record_id\":50"
													+ "1,\"activity_id\":101,\"user_id\":2001,\"mobile\":\"13800138000\",\"wxapp_appid\":\"wx12"
													+ "34567890abcdef\",\"open_id\":\"oX-abc123\",\"status\":\"passed\",\"content\":\"[{\\\"for"
													+ "mdata\\\":[{\\\"id\\\":1,\\\"field_title\\\":\\\"姓名\\\",\\\"field_name\\\":\\\"username"
													+ "\\\",\\\"answer\\\":\\\"张三\\\"}]}]\",\"reason\":null,\"created\":1764892800,\"updated\":"
													+ "1764979200,\"company_id\":1,\"verify_time\":0,\"verify_operator\":\"\",\"true_name\":\"张"
													+ "三\",\"form_mobile\":\"13800138000\",\"group_no\":\"G001\",\"distributor_id\":0,\"record_"
													+ "no\":501,\"form_id\":1,\"get_points\":100,\"verify_code\":888666,\"is_white_list\":0,\"r"
													+ "emark\":\"电话确认参加\"}}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "record_id 缺失/空值（嵌入 422）",
											value = "{\"data\":{\"message\":\"报名记录id不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "当前公司无此记录（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.registrationRecord.update】\",\"status_code\":5"
													+ "00,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（方法无 @Transactional）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "selfhelp.registrationRecord.update")
	@PostMapping(value = "/selfhelp/registrationRecord/update", name = "更新报名记录")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateDataInfo(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @FlexibleBody(required = false) JsonNode body) {
		Locale locale = LocaleContextHolder.getLocale();
		RegistrationRecordUpdateDataInfoCommand cmd =
				registrationRecordUpdateDataInfoInputMerger.merge(httpRequest, body, locale);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		String langTag = RequestLangTag.current(langueProperties);
		Map<String, Object> resultMap =
				registrationRecordUpdateDataInfoService.updateDataInfo(companyId, cmd, langTag, locale);
		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("status", true);
		payload.put("result", resultMap);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	private static long parseCompanyId(Map<String, Object> jwt) {
		Object cid = jwt.get("company_id");
		if (cid == null) {
			throw new BadRequestException("company_id 无效");
		}
		long result;
		if (cid instanceof Number n) {
			result = n.longValue();
		} else if (cid instanceof String s) {
			if (!StringUtils.hasText(s)) {
				throw new BadRequestException("company_id 无效");
			}
			try {
				result = Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException("company_id 无效");
			}
		} else {
			try {
				result = Long.parseLong(String.valueOf(cid).trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException("company_id 无效");
			}
		}
		if (result <= 0L) {
			throw new BadRequestException("company_id 无效");
		}
		return result;
	}

	@Operation(
			summary = "报名审核",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**@FlexibleBody(required=false) JsonNode，仅读取 record_id/status/reason**；各键 body 优先、query/"
					+ "form 兜底（等价双通道）。record_id 必填（空值 → 422「报名记录id不能为空」；intval 解析）；status 必填（**仅 true/\\\"true"
					+ "\\\"（忽略大小写）判通过，其余含数字 1 一律拒绝**；空值 → 422「审核结果必填」）；拒绝时 reason 必填非空（422「拒绝原因必填」）。Redis 防重锁 r"
					+ "egistrationReview:{record_id}（3s）→ 422「操作太频繁，请稍后再试」；记录须属当前公司且 **pending**（不存在 → 422「报名记录"
					+ "不存在」；非 pending → 422「当前状态无需审核」）。成功为标准 ApiResult {code:200,msg:success,data:{status:记录行}}"
					+ "（**status 为审核后 24 键记录行，非布尔**）。副作用（无 @Transactional）：UPDATE status=passed/rejected + reas"
					+ "on + updated、reason 多语言 UPSERT；通过分支：活动缺失 → 422；gift_points>0 且未发放 → 加积分并回写 get_points；白名"
					+ "单活动 → 企业白名单应用（内部异常转 422 原文案）；通知（短信 registration_success_notice/registration_fail_notice "
					+ "至表单手机号、微信小程序模板消息；失败仅日志）。PUT 触发 @ShopLog。@Activated(selfhelp.registrationRecord.review) 失"
					+ "败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.registrationRecord.review",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SelfserviceRegistrationReviewBodyDoc.class),
											examples =
													@ExampleObject(
															name = "review-body",
															summary = "审核通过（三键亦可走 query）",
													value =
													"{\"record_id\":501,\"status\":\"true\",\"reason\":\"\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:审核后记录行（24 键）}。"
								+ "业务/参数失败：data.status_code=422（文案清单见 SelfserviceRegistrationReviewBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceRegistrationReviewSuccessEnvelopeDoc.class,
													SelfserviceRegistrationReviewBizFailEnvelopeDoc.class,
													SelfserviceRegistrationReviewActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "审核通过（含积分回写 get_points=100）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{\"record_id\":501,\"activity_id"
													+ "\":101,\"user_id\":2001,\"mobile\":\"13800138000\",\"wxapp_appid\":\"wx1234567890abcdef"
													+ "\",\"open_id\":\"oX-abc123\",\"status\":\"passed\",\"content\":\"[{\\\"formdata\\\":[{\\"
													+ "\"id\\\":1,\\\"field_title\\\":\\\"姓名\\\",\\\"field_name\\\":\\\"username\\\",\\\"answer"
													+ "\\\":\\\"张三\\\"}]}]\",\"reason\":\"\",\"created\":1764892800,\"updated\":1764979200,\"co"
													+ "mpany_id\":1,\"verify_time\":0,\"verify_operator\":\"\",\"true_name\":\"张三\",\"form_mobi"
													+ "le\":\"13800138000\",\"group_no\":\"G001\",\"distributor_id\":0,\"record_no\":501,\"form"
													+ "_id\":1,\"get_points\":100,\"verify_code\":888666,\"is_white_list\":0,\"remark\":null}}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "记录非 pending（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前状态无需审核\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-reason",
											summary = "拒绝但 reason 空（嵌入 422）",
											value = "{\"data\":{\"message\":\"拒绝原因必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-frequent",
											summary = "3 秒内重复审核（嵌入 422）",
											value = "{\"data\":{\"message\":\"操作太频繁，请稍后再试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.registrationRecord.review】\",\"status_code\":5"
													+ "00,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 连接异常未捕获走此形态（方法无 @Transactional）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "selfhelp.registrationRecord.review")
	@PutMapping(value = "/selfhelp/registrationReview", name = "报名审核")
	public ResponseEntity<ApiResult<Map<String, Object>>> registrationReview(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @FlexibleBody(required = false) JsonNode body) {
		Locale locale = LocaleContextHolder.getLocale();
		var cmd = registrationRecordRegistrationReviewInputMerger.merge(httpRequest, body, locale);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		String langTag = RequestLangTag.current(langueProperties);
		Map<String, Object> row =
				registrationRecordRegistrationReviewService.registrationReview(companyId, cmd, langTag, locale);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", row);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "报名记录核销",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**@FlexibleBody(required=false) JsonNode，仅读取 record_id/verify_code**；两键均必填（空值 → 各自 422；i"
					+ "ntval 解析），body 优先、query/form 兜底（等价双通道）。Redis 防重锁 registrationVerify:{record_id}（3s）→ 422"
					+ "「操作太频繁，请稍后再试」；**selectById 直查后比对租户（ECX-10931）**：不存在 → 422「报名记录不存在」、跨租户 → 422「无权访问该报名记录」；"
					+ "须 **passed** 状态（否则 422「报名记录不可核销」）；verify_code 严格相等（否则 422「核销码错误」）。成功为标准 ApiResult {code:"
					+ "200,msg:success,data:{status:记录行}}（**status 为核销后 24 键记录行，非布尔**；status=verified、verify_ti"
					+ "me/updated=now、verify_operator=**JWT mobile**（缺省空串））。副作用：UPDATE 单行；**不写多语言表、不发通知**；方法无 @"
					+ "Transactional。POST 触发 @ShopLog。@Activated(selfhelp.registrationRecord.verify) 失败 → HTTP "
					+ "200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.registrationRecord.verify",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SelfserviceRegistrationVerifyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "verify-body",
															summary = "按记录ID+核销码核销（两键亦可走 query）",
													value =
													"{\"record_id\":501,\"verify_code\":888666}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:核销后记录行（24 键）}。"
								+ "业务/参数失败：data.status_code=422（文案清单见 SelfserviceRegistrationVerifyBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceRegistrationVerifySuccessEnvelopeDoc.class,
													SelfserviceRegistrationVerifyBizFailEnvelopeDoc.class,
													SelfserviceRegistrationVerifyActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "核销成功（status=verified，verify_operator=操作员手机号）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":{\"record_id\":501,\"activity_id"
													+ "\":101,\"user_id\":2001,\"mobile\":\"13800138000\",\"wxapp_appid\":\"wx1234567890abcdef"
													+ "\",\"open_id\":\"oX-abc123\",\"status\":\"verified\",\"content\":\"[{\\\"formdata\\\":[{"
													+ "\\\"id\\\":1,\\\"field_title\\\":\\\"姓名\\\",\\\"field_name\\\":\\\"username\\\",\\\"answ"
													+ "er\\\":\\\"张三\\\"}]}]\",\"reason\":\"\",\"created\":1764892800,\"updated\":1764979200,\""
													+ "company_id\":1,\"verify_time\":1764979200,\"verify_operator\":\"13900139000\",\"true_nam"
													+ "e\":\"张三\",\"form_mobile\":\"13800138000\",\"group_no\":\"G001\",\"distributor_id\":0,\""
													+ "record_no\":501,\"form_id\":1,\"get_points\":100,\"verify_code\":888666,\"is_white_list"
													+ "\":0,\"remark\":null}}}"),
									@ExampleObject(
											name = "fail-code",
											summary = "核销码不匹配（嵌入 422）",
											value = "{\"data\":{\"message\":\"核销码错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-state",
											summary = "记录非 passed（嵌入 422）",
											value = "{\"data\":{\"message\":\"报名记录不可核销\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "跨租户（嵌入 422）",
											value = "{\"data\":{\"message\":\"无权访问该报名记录\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.registrationRecord.verify】\",\"status_code\":5"
													+ "00,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 连接异常未捕获走此形态（方法无 @Transactional）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "selfhelp.registrationRecord.verify")
	@PostMapping(value = "/selfhelp/registrationVerify", name = "报名记录核销")
	public ResponseEntity<ApiResult<Map<String, Object>>> registrationVerify(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @FlexibleBody(required = false) JsonNode body) {
		Locale locale = LocaleContextHolder.getLocale();
		RegistrationRecordRegistrationVerifyCommand cmd =
				registrationRecordRegistrationVerifyInputMerger.merge(httpRequest, body, locale);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		String mobile = jwt.get("mobile") == null ? null : String.valueOf(jwt.get("mobile"));
		// ECX-10931：报名核销须限定当前租户
		long companyId = parseCompanyId(jwt);
		Map<String, Object> row =
				registrationRecordRegistrationVerifyService.registrationVerify(cmd, companyId, mobile, locale);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", row);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "报名记录核销记录列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "只读，无写库/异步/第三方副作用。**查询仅按 company_id：不过滤 status=verified（返回全部报名记录，实现如此）**；activity_name/ac"
					+ "tivity_id/verify_time/mobile/distributor_id 五个 query 参数**声明但完全忽略**。page/pageSize 缺省 0；pa"
					+ "geSize≤0 时不分页返回全部；record_id 倒序。行恒 36 键（含条件键 created_date/create_date，created null/0 缺失；*"
					+ "*无 tem_name**）；activity_name 活动缺失为空串（**不回退 ID 数值**，与报名记录列表不同）；活动块 selectBatchIds 不带公司过滤；"
					+ "mobile 解密明文（x-datapass-block 真值时脱敏），content 解析数组不脱敏；日期固定 Asia/Shanghai。方法级 @DingoRespons"
					+ "e(notFound=true) 仅影响静态资源 404 形态（本映射触达不到）。@Activated(selfhelp.registrationRecord.verify_l"
					+ "og) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.registrationRecord.verify_log",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（整数；缺省/非法 → 0；<1 时 offset 钳位 0；仅 pageSize>0 时参与分页）", example = "1",
						schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（整数；缺省/非法 → 0；**≤0 时不分页返回全部**；无上限）", example = "20",
						schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "activity_name", in = ParameterIn.QUERY,
						description = "**声明但忽略**（不参与过滤）", schema = @Schema(type = "string")),
				@Parameter(name = "activity_id", in = ParameterIn.QUERY,
						description = "**声明但忽略**（不参与过滤）", schema = @Schema(type = "string")),
				@Parameter(name = "verify_time", in = ParameterIn.QUERY,
						description = "**声明但忽略**（不参与过滤）", schema = @Schema(type = "string")),
				@Parameter(name = "mobile", in = ParameterIn.QUERY,
						description = "**声明但忽略**（不参与过滤）", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "**声明但忽略**（不参与过滤）", schema = @Schema(type = "string")),
				@Parameter(name = "x-datapass-block", in = ParameterIn.QUERY,
						description = "数据通行证屏蔽标记（真值=非空且非 0/false；亦可经同名 header 或拦截器 attribute；真值时行 mobile 脱敏）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "x-datapass-block", in = ParameterIn.HEADER,
						description = "同上（另一通道）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}（行恒 36 键，条件键 created_date/create_date）。"
								+ "业务失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceRegistrationVerifyLogSuccessEnvelopeDoc.class,
													SelfserviceRegistrationVerifyLogBizFailEnvelopeDoc.class,
													SelfserviceRegistrationVerifyLogActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一行已核销记录（36 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"record_id\":5"
													+ "01,\"activity_id\":101,\"user_id\":2001,\"mobile\":\"13800138000\",\"wxapp_appid\":\"wx1"
													+ "234567890abcdef\",\"open_id\":\"oX-abc123\",\"status\":\"verified\",\"content\":[{\"form"
													+ "data\":[{\"id\":1,\"field_title\":\"姓名\",\"field_name\":\"username\",\"answer\":\"张三\"}]"
													+ "}],\"reason\":\"\",\"created\":1764892800,\"updated\":1764979200,\"company_id\":1,\"veri"
													+ "fy_time\":1764979200,\"verify_operator\":\"13900139000\",\"true_name\":\"张三\",\"form_mob"
													+ "ile\":\"13800138000\",\"group_no\":\"G001\",\"distributor_id\":0,\"record_no\":\"0501\","
													+ "\"form_id\":1,\"get_points\":100,\"verify_code\":888666,\"is_white_list\":0,\"remark\":n"
													+ "ull,\"created_date\":\"2025-12-05 08:00:00\",\"create_date\":\"2025-12-05 08:00:00\",\"a"
													+ "ctivity_name\":\"新品试吃报名\",\"start_time\":1765000000,\"end_time\":1765600000,\"join_limit"
													+ "\":50,\"is_sms_notice\":true,\"is_wxapp_notice\":false,\"start_date\":\"2025-12-06 12:26"
													+ ":40\",\"end_date\":\"2025-12-13 10:13:20\",\"activity_info\":{\"address\":\"科苑路 15 号\","
													+ "\"place\":\"科技园活动中心\",\"is_allow_duplicate\":0,\"intro\":\"新品试吃线下活动\",\"pics\":\"[\\\"ht"
													+ "tps://cdn.example.com/reg/1.jpg\\\"]\",\"start_time\":\"2025-12-06 六 12:26\",\"status_na"
													+ "me\":\"进行中\",\"area\":\"110000,110100\",\"area_name\":\"北京市市辖区\"},\"status_name\":\"已核销"
													+ "\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "当前公司无报名记录",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.registrationRecord.verify_log】\",\"status_code"
													+ "\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（多语言覆盖读失败仅 debug 日志，不影响响应）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "selfhelp.registrationRecord.verify_log")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@GetMapping(value = "/selfhelp/registrationVerifyLog", name = "报名记录核销记录列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> registrationVerifyLog(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false, defaultValue = "0") String pageParam,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false, defaultValue = "0") String pageSizeParam,
			@Parameter(hidden = true) @RequestParam(name = "activity_name", required = false) String ignoredActivityName,
			@Parameter(hidden = true) @RequestParam(name = "activity_id", required = false) String ignoredActivityId,
			@Parameter(hidden = true) @RequestParam(name = "verify_time", required = false) String ignoredVerifyTime,
			@Parameter(hidden = true) @RequestParam(name = "mobile", required = false) String ignoredMobile,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) String ignoredDistributorId) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		String langTag = RequestLangTag.current(langueProperties);
		boolean datapassBlocked = resolveDatapassBlocked(httpRequest);
		Locale locale = LocaleContextHolder.getLocale();
		int page = parseNonNegativeIntDefaultZero(pageParam);
		int pageSize = parseNonNegativeIntDefaultZero(pageSizeParam);
		Map<String, Object> resultMap =
				registrationRecordDataInfoService.registrationVerifyLog(
						companyId, langTag, locale, page, pageSize, datapassBlocked);
		return ResponseEntity.ok(ApiResult.ok(resultMap));
	}

	@Operation(
			summary = "导出报名记录",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **类注"
					+ "解 unauthorized=true → 真实 401 包装 {data:{message:\"Unable to authenticate user.\",code:401"
					+ "001,status_code:401}}**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。**activity_id 必填>0"
					+ "**（缺失/空白/≤0 → 422「请选择要导出的活动」（Locale 消息）；非整数 → 422「activity_id 参数格式错误」）。start_time/end_ti"
					+ "me **成对提供才生效**，过滤报名记录 **created（报名时间）**；非纯数字/超 int 范围 → 422「时间参数格式错误」。mobile 为**精确匹配**（明"
					+ "文加密后 eq 加密列）。计数 0 → 422「导出有误,暂无数据导出」；>15000 → 422「导出数据不能超过15000条」。x-datapass-block（query"
					+ " 优先，header 兜底）**原样透传**进导出任务 payload.datapass_block（缺省空串）。operator_id 取 JWT（非法/缺失容错为 0）；o"
					+ "perator_type=supplier 时 supplier_id=operator_id。**成功直接返回 {\"status\":true}（无 code/msg/da"
					+ "ta 包装）**；副作用：ASYNC Redis slow 队列 job:14:EspierBundle\\\\Jobs\\\\ExportFileJob（type=selfo"
					+ "rm_registration_record），结果见导出记录。@DataPass 审计。@Activated(selfhelp.registrationRecord.expo"
					+ "rt) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.registrationRecord.export",
			parameters = {
				@Parameter(name = "activity_id", in = ParameterIn.QUERY, required = true,
						description = "报名活动ID（**必填>0**；缺失/≤0 → 422「请选择要导出的活动」；非整数 → 422「activity_id 参数格式错误」）",
						example = "101", schema = @Schema(type = "string")),
				@Parameter(name = "start_time", in = ParameterIn.QUERY,
						description = "报名时间下界（Unix 秒，过滤 created；须与 end_time 成对提供；非纯数字/超 int 范围 → 422「时间参数格式错误」）",
						example = "1764000000", schema = @Schema(type = "string")),
				@Parameter(name = "end_time", in = ParameterIn.QUERY,
						description = "报名时间上界（Unix 秒；规则同 start_time）",
						example = "1765000000", schema = @Schema(type = "string")),
				@Parameter(name = "mobile", in = ParameterIn.QUERY,
						description = "手机号（trim 后加密精确匹配加密列；空白忽略）",
						example = "13800138000", schema = @Schema(type = "string")),
				@Parameter(name = "x-datapass-block", in = ParameterIn.QUERY,
						description = "数据通行证屏蔽标记（原样字符串透传进导出任务；query 优先，同名 header 兜底；缺省空串）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "x-datapass-block", in = ParameterIn.HEADER,
						description = "同上（query 未提供时读取本 header）",
						example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**{\"status\":true}（任务已受理，无 code/msg/data 包装）**。"
								+ "业务/参数失败：Dingo data.status_code=422（文案清单见 SelfserviceRegistrationRecordExportBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceRegistrationRecordExportSuccessEnvelopeDoc.class,
													SelfserviceRegistrationRecordExportBizFailEnvelopeDoc.class,
													SelfserviceRegistrationRecordExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出任务已受理（ASYNC Redis slow 队列）",
													value =
													"{\"status\":true}"),
									@ExampleObject(
											name = "fail-select",
											summary = "activity_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择要导出的活动\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-nodata",
											summary = "无数据（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出有误,暂无数据导出\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-max",
											summary = "超过 15000 条（嵌入 422）",
											value = "{\"data\":{\"message\":\"导出数据不能超过15000条\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.registrationRecord.export】\",\"status_code\":5"
													+ "00,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；队列/DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "selfhelp.registrationRecord.export")
	@GetMapping(value = "/selfhelp/registrationRecord/export", name = "导出报名记录")
	public ResponseEntity<Map<String, Object>> exportRegistrationRecord(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @RequestParam(name = "activity_id", required = false) String activityIdParam,
			@Parameter(hidden = true) @RequestParam(name = "start_time", required = false) String startTimeRaw,
			@Parameter(hidden = true) @RequestParam(name = "end_time", required = false) String endTimeRaw,
			@Parameter(hidden = true) @RequestParam(name = "mobile", required = false) String mobileRaw) {
		Locale locale = LocaleContextHolder.getLocale();
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		long operatorId = parseOperatorId(jwt);
		long activityId = parseExportActivityId(activityIdParam, locale);
		String datapass = httpRequest.getParameter("x-datapass-block");
		if (!StringUtils.hasText(datapass)) {
			datapass = httpRequest.getHeader("x-datapass-block");
		}
		if (datapass == null) {
			datapass = "";
		}
		registrationRecordExportOrchestratorService.exportRegistrationRecord(
				companyId, operatorId, activityId, mobileRaw, startTimeRaw, endTimeRaw, datapass, locale);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("status", Boolean.TRUE);
		return ResponseEntity.ok(body);
	}

	private long parseExportActivityId(String activityIdParam, Locale locale) {
		if (!StringUtils.hasText(activityIdParam)) {
			throw new ResourceException(
					messageSource.getMessage("selfservice.registration_record.export_please_select_activity", null, locale));
		}
		String t = activityIdParam.trim();
		try {
			long v = Long.parseLong(t);
			if (v <= 0L) {
				throw new ResourceException(
						messageSource.getMessage("selfservice.registration_record.export_please_select_activity", null, locale));
			}
			return v;
		} catch (NumberFormatException ex) {
			throw new BadRequestException("activity_id 参数格式错误");
		}
	}

	private static long parseOperatorId(Map<String, Object> jwt) {
		Object oid = jwt.get("operator_id");
		if (oid == null) {
			return 0L;
		}
		if (oid instanceof Number n) {
			return n.longValue();
		}
		if (oid instanceof String s) {
			if (!StringUtils.hasText(s)) {
				return 0L;
			}
			try {
				return Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				return 0L;
			}
		}
		try {
			return Long.parseLong(String.valueOf(oid).trim());
		} catch (NumberFormatException ex) {
			return 0L;
		}
	}
}
