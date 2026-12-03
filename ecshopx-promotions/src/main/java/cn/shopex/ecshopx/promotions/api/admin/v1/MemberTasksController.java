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

package cn.shopex.ecshopx.promotions.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.promotions.service.export.MemberTaskCompletionExportService;
import cn.shopex.ecshopx.promotions.service.export.MemberTaskOverviewExportService;
import cn.shopex.ecshopx.promotions.service.membertask.MemberTaskCompletionListService;
import cn.shopex.ecshopx.promotions.service.membertask.MemberTaskDetailService;
import cn.shopex.ecshopx.promotions.service.membertask.MemberTaskGrantRetryService;
import cn.shopex.ecshopx.promotions.service.membertask.MemberTaskLifecycleService;
import cn.shopex.ecshopx.promotions.service.membertask.MemberTaskListService;
import cn.shopex.ecshopx.promotions.service.membertask.MemberTaskSaveService;
import cn.shopex.ecshopx.promotions.service.membertask.MemberTaskStatsService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysParamTypeMismatchEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskOffShelfActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskOffShelfBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskOffShelfSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskPublishActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskPublishBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskPublishSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskStatsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskStatsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskStatsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskUpdateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskUpdateConflictEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskCreateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskCompletionActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskCompletionBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskCompletionSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskExportBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskExportOverviewActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskExportOverviewBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskExportOverviewSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskGrantRetryActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskGrantRetryBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberTaskGrantRetrySuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-会员任务", description = "会员任务列表/详情/新建/编辑/发布/下架/补发/完成明细/统计/导出（promotions member-tasks）")
@RestController("promotionsAdminV1MemberTasks")
@RequestMapping("/api/v1/promotions")
public class MemberTasksController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final MemberTaskListService memberTaskListService;
	private final MemberTaskDetailService memberTaskDetailService;
	private final MemberTaskSaveService memberTaskSaveService;
	private final MemberTaskLifecycleService memberTaskLifecycleService;
	private final MemberTaskGrantRetryService memberTaskGrantRetryService;
	private final MemberTaskStatsService memberTaskStatsService;
	private final MemberTaskCompletionExportService memberTaskCompletionExportService;
	private final MemberTaskOverviewExportService memberTaskOverviewExportService;
	private final MemberTaskCompletionListService memberTaskCompletionListService;
	private final LangueProperties langueProperties;

	public MemberTasksController(
			MemberTaskListService memberTaskListService,
			MemberTaskDetailService memberTaskDetailService,
			MemberTaskSaveService memberTaskSaveService,
			MemberTaskLifecycleService memberTaskLifecycleService,
			MemberTaskGrantRetryService memberTaskGrantRetryService,
			MemberTaskStatsService memberTaskStatsService,
			MemberTaskCompletionExportService memberTaskCompletionExportService,
			MemberTaskOverviewExportService memberTaskOverviewExportService,
			MemberTaskCompletionListService memberTaskCompletionListService,
			LangueProperties langueProperties) {
		this.memberTaskListService = memberTaskListService;
		this.memberTaskDetailService = memberTaskDetailService;
		this.memberTaskSaveService = memberTaskSaveService;
		this.memberTaskLifecycleService = memberTaskLifecycleService;
		this.memberTaskGrantRetryService = memberTaskGrantRetryService;
		this.memberTaskStatsService = memberTaskStatsService;
		this.memberTaskCompletionExportService = memberTaskCompletionExportService;
		this.memberTaskOverviewExportService = memberTaskOverviewExportService;
		this.memberTaskCompletionListService = memberTaskCompletionListService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "会员任务列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 8 query 全可选：task_id（CAST CHAR LIKE 模糊）、name（LIKE 模糊，**%/_ 未转义**）、type_detail（精确）、"
							+ "display_status（draft/pending_start/in_progress/expired SQL 分支；非法 → 422「任务状态无效」）、"
							+ "filter_begin/filter_end（前导数字 1..Integer.MAX 否则视为未传；**须成对**否则 422「请同时选择开始和结束时间」；"
							+ "begin>end → 422「结束时间必须晚于开始时间」（相等允许）；生效时要求任务 begin/end>0 且区间相交）、"
							+ "page（缺省 1，≥1 钳制）、page_size（缺省 20，**钳制 1-100**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 4 键 total_count/page/page_size/list；行恒 11 键："
							+ "type_label 中文拼接；rewards 由 reward_config 派生（points/coupon 两形态，券 title 查有富化）；"
							+ "display_status 计算（off_shelf/过期 → expired；未发布 → draft；未到 begin → pending_start；否则 in_progress）；"
							+ "begin/end_time 0 → null，*_text 为系统时区 yyyy-MM-dd HH:mm:ss（0 → \"\"）。task_id DESC。"
							+ "副作用：无（只读 + 券名 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.member_task.list.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_task.list.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 4 键（行 11 键）。"
								+ "参数失败：data.status_code=422（请同时选择开始和结束时间 / 结束时间必须晚于开始时间 / 任务状态无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberTaskListSuccessEnvelopeDoc.class,
													PromotionsMemberTaskListBizFailEnvelopeDoc.class,
													PromotionsMemberTaskListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "任务列表（11 键行；rewards 双形态）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"page\":1,\"page_size\":2"
																	+ "0,\"list\":[{\"task_id\":1,\"name\":\"首单奖励\",\"type_category\":\"newcomer\",\"type_detai"
																	+ "l\":\"first_order\",\"type_label\":\"新人任务 / 完成首单\",\"rewards\":[{\"kind\":\"points\",\"p"
																	+ "oints\":10},{\"kind\":\"coupon\",\"coupon_id\":10,\"title\":\"满100减10券\"}],\"display_sta"
																	+ "tus\":\"in_progress\",\"begin_time\":1765296000,\"end_time\":1765555200,\"begin_time_tex"
																	+ "t\":\"2026-12-10 00:00:00\",\"end_time_text\":\"2026-12-13 00:00:00\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list []）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"page\":1,\"page_size\":20,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-time-pair",
											summary = "时间筛选只传其一（嵌入 422）",
											value = "{\"data\":{\"message\":\"请同时选择开始和结束时间\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "display_status 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"任务状态无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_task.list.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "task_id",
			description = "任务 ID 模糊筛选（CAST(task_id AS CHAR) LIKE %值%；空白忽略）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "name",
			description = "任务名称模糊筛选（LIKE %值%，%/_ 未转义；空白忽略）",
			schema = @Schema(type = "string"), example = "首单")
	@Parameter(in = ParameterIn.QUERY, name = "type_detail",
			description = "二级类型精确筛选（first_order/profile/single_spend/total_spend/share_order/invite_register/sign_in/browse/favorite）",
			schema = @Schema(type = "string"), example = "first_order")
	@Parameter(in = ParameterIn.QUERY, name = "display_status",
			description = "展示态筛选（draft 待发布 / pending_start 待开始 / in_progress 进行中 / expired 已失效；非枚举 → 嵌入 422「任务状态无效」）",
			schema = @Schema(type = "string", allowableValues = {"draft", "pending_start", "in_progress", "expired"}), example = "in_progress")
	@Parameter(in = ParameterIn.QUERY, name = "filter_begin",
			description = "筛选区间起（Unix 秒；前导数字 1..Integer.MAX 否则视为未传；**须与 filter_end 成对**；区间相交且任务 begin/end>0）",
			schema = @Schema(type = "string"), example = "1765296000")
	@Parameter(in = ParameterIn.QUERY, name = "filter_end",
			description = "筛选区间止（校验同 filter_begin；begin>end → 422，相等允许）",
			schema = @Schema(type = "string"), example = "1765555200")
	@Parameter(in = ParameterIn.QUERY, name = "page",
			description = "页码（缺省 1；前导数字；＜1 钳制 1）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "page_size",
			description = "每页条数（缺省 20；前导数字；钳制 1-100）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@Activated(routeAlias = "promotions.member_task.list.get")
	@GetMapping(value = "/member-tasks", name = "会员任务列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> list(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "task_id", required = false) String taskIdKeyword,
			@Parameter(hidden = true) @RequestParam(value = "name", required = false) String nameKeyword,
			@Parameter(hidden = true) @RequestParam(value = "type_detail", required = false) String typeDetail,
			@Parameter(hidden = true) @RequestParam(value = "display_status", required = false) String displayStatus,
			@Parameter(hidden = true) @RequestParam(value = "filter_begin", required = false) String filterBeginRaw,
			@Parameter(hidden = true) @RequestParam(value = "filter_end", required = false) String filterEndRaw,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "page_size", required = false) String pageSizeRaw) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		int page = parseLeadingIntQueryParam(pageRaw, 1);
		int pageSize = parseLeadingIntQueryParam(pageSizeRaw, 20);
		Integer filterBegin = parseOptionalEpoch(filterBeginRaw);
		Integer filterEnd = parseOptionalEpoch(filterEndRaw);
		Locale locale = LocaleContextHolder.getLocale();
		RequestLangTag.current(langueProperties);
		Map<String, Object> result =
				memberTaskListService.list(
						companyId,
						taskIdKeyword,
						nameKeyword,
						typeDetail,
						displayStatus,
						filterBegin,
						filterEnd,
						page,
						pageSize,
						locale);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "会员任务详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：taskId（**类型化 long：非数字 → 真实 HTTP 400「参数类型错误: taskId」**）；"
							+ "taskId+company 查无 → **嵌入 404**{\"data\":{message:任务不存在,status_code:404}}（HTTP 仍 200）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 21 键（编辑回显对齐保存体）："
							+ "reward_config/rule_config **DB JSON 解析为对象**（空/非法 → {}）；rule_config 非空时**附加 category_list/distributor_list/item_list 回显**"
							+ "（逐 ID 名称 lookup，查无 \"\"；不落库）；audience_tag_ids 解析正整数数组；时间 0 → null + *_text 系统时区。"
							+ "副作用：无（只读 + 券/类目/店铺/SKU 回显 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.member_task.detail.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_task.detail.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 21 键。"
								+ "业务失败：**data.status_code=404**「任务不存在」（HTTP 仍 200）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberTaskDetailSuccessEnvelopeDoc.class,
													PromotionsMemberTaskDetailBizFailEnvelopeDoc.class,
													PromotionsMemberTaskDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（21 键；rule_config 含 3 回显键）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"task_id\":1,\"config_version\":1,\"display"
																	+ "_status\":\"draft\",\"name\":\"首单奖励\",\"type_category\":\"newcomer\",\"type_detail\":\"f"
																	+ "irst_order\",\"type_label\":\"新人任务 / 完成首单\",\"rewards\":[{\"kind\":\"points\",\"points\""
																	+ ":10},{\"kind\":\"coupon\",\"coupon_id\":10,\"title\":\"满100减10券\"}],\"begin_time\":17652"
																	+ "96000,\"end_time\":1765555200,\"begin_time_text\":\"2026-12-10 00:00:00\",\"end_time_tex"
																	+ "t\":\"2026-12-13 00:00:00\",\"frequency_type\":\"once\",\"frequency_period\":null,\"audi"
																	+ "ence_mode\":\"unlimited\",\"audience_tag_ids\":[],\"audience_tag_combine\":null,\"task_r"
																	+ "ule\":\"完成首笔订单即可领取奖励\",\"reward_config\":{\"points\":10,\"coupon_id\":10},\"rule_config"
																	+ "\":{\"goods_scope\":\"unlimited\",\"need_receipt\":true,\"category_list\":[],\"distribut"
																	+ "or_list\":[],\"item_list\":[]},\"jump_page\":\"pages/index\"}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无（嵌入 404，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"任务不存在\",\"status_code\":404}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_task.detail.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleTypeMismatch）：path taskId 非数字（类型化 long）→ "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: taskId\"}（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch-taskId",
												value = "{\"code\":400,\"msg\":\"参数类型错误: taskId\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "taskId", required = true,
			description = "任务 ID（类型化 long；非数字 → 真实 400；taskId+company 查无 → 嵌入 404「任务不存在」）",
			schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Activated(routeAlias = "promotions.member_task.detail.get")
	@GetMapping(value = "/member-tasks/{taskId}", name = "会员任务详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> detail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("taskId") long taskId) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		Locale locale = LocaleContextHolder.getLocale();
		RequestLangTag.current(langueProperties);
		return ResponseEntity.ok(
				ApiResult.ok(memberTaskDetailService.detail(companyId, taskId, locale)));
	}

	@Operation(
			summary = "新建会员任务",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：**标准 JSON @RequestBody（required=false，null 按空 Map 校验；不读取 query）**；"
							+ "body 非法 JSON → 真实 400「请求体格式错误」（handleNotReadable）。"
							+ "校验链：name 1-100 → begin/end Unix 秒（begin<end、end>now）→ 类型已知对（创建后不可改）→ frequency once/cycle(+period) → "
							+ "audience unlimited/visible/hidden（后两者标签+combine 必填）→ task_rule 非空 → reward_config points/coupon 至少一项 → "
							+ "rule_config 类型专属（购买类 goods_scope/need_receipt 必填；分享类 3 分享键；browse page；profile/sign_in 须空对象；展示键剔除）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 8 键（**新建恒 draft、config_version=1**）。"
							+ "副作用（@Transactional）：INSERT member_task（published=0/off_shelf=0）；无异步任务。POST 触发 @ShopLog。"
							+ "@Activated(promotions.member_task.create.post) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_task.create.post",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsMemberTaskCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "新人首单任务（积分+券奖励）",
													value =
															"{\"name\":\"首单奖励\",\"begin_time\":1765296000,\"end_time\":1765555200,\"type_category\":"
																	+ "\"newcomer\",\"type_detail\":\"first_order\",\"frequency_type\":\"once\",\"audience_mode"
																	+ "\":\"unlimited\",\"task_rule\":\"完成首笔订单即可领取奖励\",\"reward_config\":{\"points\":10,\"coupo"
																	+ "n_id\":10},\"rule_config\":{\"goods_scope\":\"unlimited\",\"need_receipt\":true},\"jump_"
																	+ "page\":\"pages/index\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键（draft、config_version=1）。"
								+ "业务/参数失败：data.status_code=422（12 条文案族见 BizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberTaskCreateSuccessEnvelopeDoc.class,
													PromotionsMemberTaskCreateBizFailEnvelopeDoc.class,
													PromotionsMemberTaskCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（draft、version 1）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"task_id\":1,\"config_version\":1,\"display"
																	+ "_status\":\"draft\",\"name\":\"首单奖励\",\"type_category\":\"newcomer\",\"type_detail\":\"f"
																	+ "irst_order\",\"begin_time\":1765296000,\"end_time\":1765555200}}"),
									@ExampleObject(
											name = "fail-reward",
											summary = "奖励未配置（嵌入 422）",
											value = "{\"data\":{\"message\":\"请至少配置一种奖励\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "类型对无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"任务类型无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-end-past",
											summary = "结束时间不大于当前（嵌入 422）",
											value = "{\"data\":{\"message\":\"结束时间必须晚于当前时间\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_task.create.post】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleNotReadable）：body 非法 JSON → "
								+ "标准 ApiResult {code:400,msg:\"请求体格式错误\"}（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "not-readable",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "promotions.member_task.create.post")
	@PostMapping(value = "/member-tasks", name = "新建会员任务")
	public ResponseEntity<ApiResult<Map<String, Object>>> create(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestBody(required = false) Map<String, Object> body) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Locale locale = LocaleContextHolder.getLocale();
		RequestLangTag.current(langueProperties);
		long now = System.currentTimeMillis() / 1000L;
		Map<String, Object> result =
				memberTaskSaveService.create(
						companyId, body == null ? Map.of() : body, now, locale);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "编辑会员任务",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：path taskId（类型化 long，非数字 → 真实 400）+ 标准 JSON @RequestBody（required=false；非法 JSON → 真实 400「请求体格式错误」）。"
							+ "查无 → **嵌入 404「任务不存在」**；**仅 draft 可编辑**（否则 422「仅待发布状态可编辑」）；"
							+ "**type_category/type_detail 须与 DB 一致**（否则 422「任务类型不可修改」）。"
							+ "**config_version 乐观锁必填**：缺失/非法/≤0/与 DB 不等/UPDATE 0 行 → **真实 HTTP 409**"
							+ "{data:{message:任务配置已被他人修改，请刷新后重试,status_code:409}}；成功后 +1。其余校验同创建。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 8 键（config_version+1、draft）。"
							+ "副作用（@Transactional）：UPDATE 全量业务列 + 版本+1 + updated=now（WHERE 含版本）；类型列不改；无异步。PUT 触发 @ShopLog。"
							+ "@Activated(promotions.member_task.update.put) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_task.update.put",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsMemberTaskUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "带乐观锁版本的全量编辑（类型须原值）",
													value =
															"{\"config_version\":1,\"name\":\"首单奖励(改)\",\"begin_time\":1765296000,\"end_time\":176555"
																	+ "5200,\"type_category\":\"newcomer\",\"type_detail\":\"first_order\",\"frequency_type\":"
																	+ "\"once\",\"audience_mode\":\"unlimited\",\"task_rule\":\"完成首笔订单即可领取奖励\",\"reward_config"
																	+ "\":{\"points\":20},\"rule_config\":{\"goods_scope\":\"unlimited\",\"need_receipt\":true}"
																	+ "}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键（版本+1、draft）。"
								+ "业务/参数失败：data.status_code=422（校验文案族）或 **404**（查无），HTTP 仍 200。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberTaskUpdateSuccessEnvelopeDoc.class,
													PromotionsMemberTaskUpdateBizFailEnvelopeDoc.class,
													PromotionsMemberTaskUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "编辑成功（版本 1→2）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"task_id\":1,\"config_version\":2,\"display"
																	+ "_status\":\"draft\",\"name\":\"首单奖励(改)\",\"type_category\":\"newcomer\",\"type_detail\":"
																	+ "\"first_order\",\"begin_time\":1765296000,\"end_time\":1765555200}}"),
									@ExampleObject(
											name = "fail-not-draft",
											summary = "非待发布状态（嵌入 422）",
											value = "{\"data\":{\"message\":\"仅待发布状态可编辑\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-type-immutable",
											summary = "类型被修改（嵌入 422）",
											value = "{\"data\":{\"message\":\"任务类型不可修改\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无（嵌入 404，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"任务不存在\",\"status_code\":404}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_task.update.put】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：path taskId 非数字（handleTypeMismatch）→ {code:400,msg:\"参数类型错误: taskId\"}；"
								+ "body 非法 JSON（handleNotReadable）→ {code:400,msg:\"请求体格式错误\"}（均标准 ApiResult，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "type-mismatch-taskId",
											value = "{\"code\":400,\"msg\":\"参数类型错误: taskId\"}"),
									@ExampleObject(
											name = "not-readable",
											value = "{\"code\":400,\"msg\":\"请求体格式错误\"}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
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
				responseCode = "409",
				description =
						"**真实 HTTP 409**（ConflictException → handleConflict → dingoStyleErrorHttp）：config_version 缺失/非法/≤0/"
								+ "与 DB 不等/带版本 UPDATE 0 行 → {\"data\":{message,status_code:409}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsMemberTaskUpdateConflictEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "conflict",
												value =
														"{\"data\":{\"message\":\"任务配置已被他人修改，请刷新后重试\",\"status_code\":409}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "taskId", required = true,
			description = "任务 ID（类型化 long；非数字 → 真实 400；查无 → 嵌入 404「任务不存在」；仅 draft 可编辑）",
			schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Activated(routeAlias = "promotions.member_task.update.put")
	@PutMapping(value = "/member-tasks/{taskId}", name = "编辑会员任务")
	public ResponseEntity<ApiResult<Map<String, Object>>> update(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("taskId") long taskId,
			@RequestBody(required = false) Map<String, Object> body) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Locale locale = LocaleContextHolder.getLocale();
		RequestLangTag.current(langueProperties);
		long now = System.currentTimeMillis() / 1000L;
		Map<String, Object> result =
				memberTaskSaveService.update(
						companyId, taskId, body == null ? Map.of() : body, now, locale);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "发布会员任务",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：taskId（类型化 long，非数字 → 真实 400；查无 → **嵌入 404「任务不存在」**）；无 body/query。"
							+ "**仅 draft 可发布**：expired → 422「任务已过期，无法发布」；其他非 draft → 422「仅待发布状态可发布」（不可重复发布）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 6 键（published=1、off_shelf=0、"
							+ "display_status=pending_start（begin>now）或 in_progress；begin/end 0 → null）。"
							+ "副作用（@Transactional）：UPDATE published=1、updated=now WHERE published=0 且 off_shelf=0（0 行 → 422 仅待发布）；"
							+ "**不改 config_version**；无异步任务。POST 触发 @ShopLog。"
							+ "@Activated(promotions.member_task.publish.post) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_task.publish.post")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 6 键（published=1）。"
								+ "业务失败：data.status_code=404（查无）或 422（任务已过期，无法发布 / 仅待发布状态可发布）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberTaskPublishSuccessEnvelopeDoc.class,
													PromotionsMemberTaskPublishBizFailEnvelopeDoc.class,
													PromotionsMemberTaskPublishActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "发布成功（pending_start、published=1）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"task_id\":1,\"display_status\":\"pending_start\","
															+ "\"published\":1,\"off_shelf\":0,\"begin_time\":1765296000,\"end_time\":1765555200}}"),
									@ExampleObject(
											name = "fail-not-draft",
											summary = "已发布/已下架（嵌入 422）",
											value = "{\"data\":{\"message\":\"仅待发布状态可发布\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-expired",
											summary = "已过期（嵌入 422）",
											value = "{\"data\":{\"message\":\"任务已过期，无法发布\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无（嵌入 404，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"任务不存在\",\"status_code\":404}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_task.publish.post】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleTypeMismatch）：path taskId 非数字 → "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: taskId\"}（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch-taskId",
												value = "{\"code\":400,\"msg\":\"参数类型错误: taskId\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "taskId", required = true,
			description = "任务 ID（类型化 long；查无 → 嵌入 404；仅 draft 且未过期可发布）",
			schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Activated(routeAlias = "promotions.member_task.publish.post")
	@PostMapping(value = "/member-tasks/{taskId}/publish", name = "发布会员任务")
	public ResponseEntity<ApiResult<Map<String, Object>>> publish(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("taskId") long taskId) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Locale locale = LocaleContextHolder.getLocale();
		RequestLangTag.current(langueProperties);
		long now = System.currentTimeMillis() / 1000L;
		return ResponseEntity.ok(
				ApiResult.ok(memberTaskLifecycleService.publish(companyId, taskId, now, locale)));
	}

	@Operation(
			summary = "下架会员任务",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：taskId（类型化 long，非数字 → 真实 400；查无 → **嵌入 404「任务不存在」**）；无 body/query。"
							+ "**仅 pending_start/in_progress 可下架**（draft/expired → 422「当前状态不可下架」；不可重复下架）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 6 键 task_id/display_status（恒 expired）/published=1/off_shelf=1/begin_time/end_time（0 → null）。"
							+ "副作用（@Transactional）：UPDATE off_shelf=1、updated=now WHERE published=1 且 off_shelf=0（0 行 → 同 422）；"
							+ "**不改 config_version**；无异步任务。POST 触发 @ShopLog。"
							+ "@Activated(promotions.member_task.off_shelf.post) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_task.off_shelf.post")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 6 键（expired、off_shelf=1）。"
								+ "业务失败：data.status_code=404（查无）或 422（当前状态不可下架）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberTaskOffShelfSuccessEnvelopeDoc.class,
													PromotionsMemberTaskOffShelfBizFailEnvelopeDoc.class,
													PromotionsMemberTaskOffShelfActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "下架成功（expired、off_shelf=1）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"task_id\":1,\"display_status\":\"expired\","
															+ "\"published\":1,\"off_shelf\":1,\"begin_time\":1765296000,\"end_time\":1765555200}}"),
									@ExampleObject(
											name = "fail-not-allowed",
											summary = "draft/expired 不可下架（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前状态不可下架\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无（嵌入 404，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"任务不存在\",\"status_code\":404}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_task.off_shelf.post】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleTypeMismatch）：path taskId 非数字 → "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: taskId\"}（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch-taskId",
												value = "{\"code\":400,\"msg\":\"参数类型错误: taskId\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "taskId", required = true,
			description = "任务 ID（类型化 long；查无 → 嵌入 404；仅 pending_start/in_progress 可下架）",
			schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Activated(routeAlias = "promotions.member_task.off_shelf.post")
	@PostMapping(value = "/member-tasks/{taskId}/off-shelf", name = "下架会员任务")
	public ResponseEntity<ApiResult<Map<String, Object>>> offShelf(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("taskId") long taskId) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Locale locale = LocaleContextHolder.getLocale();
		RequestLangTag.current(langueProperties);
		long now = System.currentTimeMillis() / 1000L;
		return ResponseEntity.ok(
				ApiResult.ok(memberTaskLifecycleService.offShelf(companyId, taskId, now, locale)));
	}

	@Operation(
			summary = "会员任务补发奖励",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 2 path：taskId/grantId（均类型化 long，非数字 → 真实 400「参数类型错误: {name}」）；无 body/query。"
							+ "任务查无 → 嵌入 404「任务不存在」；grant（grant_id+task_id+company）或对应 completion 查无 → 嵌入 404「发奖记录不存在」；"
							+ "**completion.voided≠0 或 grant.status≠failed → 422「当前奖励不可补发」（仅 failed 可补发）**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 5 键 grant_id/task_id/status/retry_count/attempt_result；"
							+ "**HTTP 200 不代表补发成功**（attempt_result=failed 仍成功信封，失败原因见完成明细 error_message）。"
							+ "副作用（@Transactional）：UPDATE failed→pending（retry_count+1、error_message 清空）→ **同步执行发奖**"
							+ "（claim pending→granted + 按 reward_snapshot 调积分/优惠券发放端口；异常 → failed + error_message ≤512）；不新建 completion。POST 触发 @ShopLog。"
							+ "@Activated(promotions.member_task.grant_retry.post) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_task.grant_retry.post")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 5 键（attempt_result 可为 failed）。"
								+ "业务失败：data.status_code=404（任务/发奖记录不存在）或 422（当前奖励不可补发）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberTaskGrantRetrySuccessEnvelopeDoc.class,
													PromotionsMemberTaskGrantRetryBizFailEnvelopeDoc.class,
													PromotionsMemberTaskGrantRetryActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-granted",
											summary = "补发成功（status=granted、attempt_result=granted）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"grant_id\":1,\"task_id\":1,"
															+ "\"status\":\"granted\",\"retry_count\":2,\"attempt_result\":\"granted\"}}"),
									@ExampleObject(
											name = "success-failed-again",
											summary = "再次发放失败（仍 200 成功信封，attempt_result=failed）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"grant_id\":1,\"task_id\":1,"
															+ "\"status\":\"failed\",\"retry_count\":3,\"attempt_result\":\"failed\"}}"),
									@ExampleObject(
											name = "fail-not-failed",
											summary = "非 failed 状态/已作废（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前奖励不可补发\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-grant-not-found",
											summary = "发奖记录查无（嵌入 404）",
											value = "{\"data\":{\"message\":\"发奖记录不存在\",\"status_code\":404}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_task.grant_retry.post】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleTypeMismatch）：path taskId/grantId 非数字 → "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: {name}\"}（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "type-mismatch-taskId",
											value = "{\"code\":400,\"msg\":\"参数类型错误: taskId\"}"),
									@ExampleObject(
											name = "type-mismatch-grantId",
											value = "{\"code\":400,\"msg\":\"参数类型错误: grantId\"}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案（发奖端口异常已被捕获转 failed，不落此形态）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "taskId", required = true,
			description = "任务 ID（类型化 long；查无 → 嵌入 404「任务不存在」）",
			schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Parameter(in = ParameterIn.PATH, name = "grantId", required = true,
			description = "发奖记录 ID（类型化 long；grant_id+task_id+company 查无 → 嵌入 404「发奖记录不存在」；仅 failed 可补发）",
			schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Activated(routeAlias = "promotions.member_task.grant_retry.post")
	@PostMapping(value = "/member-tasks/{taskId}/grants/{grantId}/retry", name = "会员任务补发奖励")
	public ResponseEntity<ApiResult<Map<String, Object>>> retryGrant(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("taskId") long taskId,
			@Parameter(hidden = true) @PathVariable("grantId") long grantId) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		Locale locale = LocaleContextHolder.getLocale();
		RequestLangTag.current(langueProperties);
		Map<String, Object> result =
				memberTaskGrantRetryService.retry(companyId, taskId, grantId, locale);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "会员任务完成明细分页",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：path taskId（类型化 long，非数字 → 真实 400；查无 → **嵌入 404「任务不存在」**）"
							+ "+ 3 query：grant_status（归一 all/granted/failed，**其他/空 → all 不报错**）、page（缺省 1，≥1 钳制）、page_size（缺省 20，钳制 1-100）。"
							+ "SQL：member_task_completion（voided=0）LEFT JOIN member_task_reward_grant；granted/failed 精确过滤；completion_id DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 6 键 task_id/grant_status_filter/total_count/page/page_size/list；"
							+ "行恒 9 键（grant_id/grant_status 无发奖 → null；grant_status_label 中文；completed_at_text **固定 Asia/Shanghai**；"
							+ "**nickname 当前实现恒 \"\"**——会员摘要无 nickname 键）。"
							+ "副作用：无（只读 + 会员摘要 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.member_task.completions.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_task.completions.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 6 键（行 9 键）。"
								+ "业务失败：**data.status_code=404**「任务不存在」（HTTP 仍 200）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberTaskCompletionSuccessEnvelopeDoc.class,
													PromotionsMemberTaskCompletionBizFailEnvelopeDoc.class,
													PromotionsMemberTaskCompletionActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "完成明细（6 键 data；行 9 键；nickname 恒空串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"task_id\":1,\"grant_status_filter\":\"all\","
															+ "\"total_count\":1,\"page\":1,\"page_size\":20,\"list\":[{\"completion_id\":1,\"user_id\":2,"
															+ "\"nickname\":\"\",\"completed_at\":1765296000,\"completed_at_text\":\"2026-12-10 00:00:00\","
															+ "\"grant_id\":1,\"grant_status\":\"granted\",\"grant_status_label\":\"已发放\",\"error_message\":\"\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无完成记录（list []）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"task_id\":1,\"grant_status_filter\":\"all\","
															+ "\"total_count\":0,\"page\":1,\"page_size\":20,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "任务查无（嵌入 404，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"任务不存在\",\"status_code\":404}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_task.completions.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleTypeMismatch）：path taskId 非数字 → "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: taskId\"}（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch-taskId",
												value = "{\"code\":400,\"msg\":\"参数类型错误: taskId\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "taskId", required = true,
			description = "任务 ID（类型化 long；非数字 → 真实 400；查无 → 嵌入 404「任务不存在」）",
			schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "grant_status",
			description = "发奖状态 Tab（all 全部 / granted 已发放 / failed 发放失败；大小写不敏感；其他/空 → all，不报错）",
			schema = @Schema(type = "string", allowableValues = {"all", "granted", "failed"}), example = "all")
	@Parameter(in = ParameterIn.QUERY, name = "page",
			description = "页码（缺省 1；前导数字；＜1 钳制 1）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "page_size",
			description = "每页条数（缺省 20；前导数字；钳制 1-100）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@Activated(routeAlias = "promotions.member_task.completions.get")
	@GetMapping(value = "/member-tasks/{taskId}/completions", name = "会员任务完成明细分页")
	public ResponseEntity<ApiResult<Map<String, Object>>> completions(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("taskId") long taskId,
			@Parameter(hidden = true) @RequestParam(value = "grant_status", required = false) String grantStatus,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "page_size", required = false) String pageSizeRaw) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		int page = parseLeadingIntQueryParam(pageRaw, 1);
		int pageSize = parseLeadingIntQueryParam(pageSizeRaw, 20);
		Locale locale = LocaleContextHolder.getLocale();
		RequestLangTag.current(langueProperties);
		return ResponseEntity.ok(
				ApiResult.ok(
						memberTaskCompletionListService.listCompletions(
								companyId, taskId, grantStatus, page, pageSize, locale)));
	}

	@Operation(
			summary = "会员任务完成概览导出",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）；operator_id/merchant_id 缺失按 0 入队。"
							+ "入参 6 query（同列表筛选）：task_id（CAST CHAR LIKE）、name（LIKE）、type_detail（精确）、"
							+ "display_status（4 枚举，非法 → 422「任务状态无效」）、filter_begin/filter_end（前导数字 1..Integer.MAX；**须成对**否则 422；begin>end → 422）"
							+ "+ Header x-datapass-block（原样入 payload）。**先按同筛选调列表（page=1,pageSize=1）预校验参数**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（**已受理非已完成**）："
							+ "**非 local profile → ASYNC Redis slow 队列** job:200 ExportFileJob（type=export_member_task_overview，filter=筛选原值+datapass_block）；"
							+ "**local profile → SYNC**；supplierId 由 supplier 操作员查有判定；结果见导出记录列表。GET 不触发 @ShopLog。"
							+ "@Activated(promotions.member_task.export_overview.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_task.export_overview.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（已受理）。"
								+ "参数失败：data.status_code=422（请同时选择开始和结束时间 / 结束时间必须晚于开始时间 / 任务状态无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberTaskExportOverviewSuccessEnvelopeDoc.class,
													PromotionsMemberTaskExportOverviewBizFailEnvelopeDoc.class,
													PromotionsMemberTaskExportOverviewActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "概览导出受理（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-time-pair",
											summary = "时间筛选只传其一（嵌入 422）",
											value = "{\"data\":{\"message\":\"请同时选择开始和结束时间\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-status",
											summary = "display_status 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"任务状态无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_task.export_overview.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "task_id",
			description = "任务 ID 模糊筛选（CAST(task_id AS CHAR) LIKE %值%；空白忽略）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "name",
			description = "任务名称模糊筛选（LIKE %值%，%/_ 未转义；空白忽略）",
			schema = @Schema(type = "string"), example = "首单")
	@Parameter(in = ParameterIn.QUERY, name = "type_detail",
			description = "二级类型精确筛选（first_order/profile/single_spend/total_spend/share_order/invite_register/sign_in/browse/favorite）",
			schema = @Schema(type = "string"), example = "first_order")
	@Parameter(in = ParameterIn.QUERY, name = "display_status",
			description = "展示态筛选（draft/pending_start/in_progress/expired；非枚举 → 嵌入 422「任务状态无效」）",
			schema = @Schema(type = "string", allowableValues = {"draft", "pending_start", "in_progress", "expired"}), example = "in_progress")
	@Parameter(in = ParameterIn.QUERY, name = "filter_begin",
			description = "筛选区间起（Unix 秒；前导数字 1..Integer.MAX 否则视为未传；须与 filter_end 成对）",
			schema = @Schema(type = "string"), example = "1765296000")
	@Parameter(in = ParameterIn.QUERY, name = "filter_end",
			description = "筛选区间止（校验同 filter_begin；begin>end → 422，相等允许）",
			schema = @Schema(type = "string"), example = "1765555200")
	@Parameter(in = ParameterIn.HEADER, name = "x-datapass-block",
			description = "数据脱敏开关 Header（原样入异步 payload filter.datapass_block）",
			schema = @Schema(type = "string"), example = "true")
	@Activated(routeAlias = "promotions.member_task.export_overview.get")
	@GetMapping(value = "/member-tasks/export-overview", name = "会员任务完成概览导出")
	public ResponseEntity<ApiResult<Map<String, Object>>> exportOverview(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "task_id", required = false) String taskIdKeyword,
			@Parameter(hidden = true) @RequestParam(value = "name", required = false) String nameKeyword,
			@Parameter(hidden = true) @RequestParam(value = "type_detail", required = false) String typeDetail,
			@Parameter(hidden = true) @RequestParam(value = "display_status", required = false) String displayStatus,
			@Parameter(hidden = true) @RequestParam(value = "filter_begin", required = false) String filterBeginRaw,
			@Parameter(hidden = true) @RequestParam(value = "filter_end", required = false) String filterEndRaw) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		long operatorId = readOperatorId(jwt);
		long merchantId = readMerchantId(jwt);
		Integer filterBegin = parseOptionalEpoch(filterBeginRaw);
		Integer filterEnd = parseOptionalEpoch(filterEndRaw);
		Locale locale = LocaleContextHolder.getLocale();
		RequestLangTag.current(langueProperties);
		String datapass = request.getHeader("x-datapass-block");
		memberTaskOverviewExportService.exportOverview(
				companyId,
				operatorId,
				merchantId,
				taskIdKeyword,
				nameKeyword,
				typeDetail,
				displayStatus,
				filterBegin,
				filterEnd,
				datapass,
				locale);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "会员任务统计",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：taskId（类型化 long，非数字 → 真实 400；查无 → **嵌入 404「任务不存在」**）；无 body/query。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 6 键："
							+ "completion_count（voided=0 完成次数）/completion_user_count（DISTINCT user_id）/"
							+ "grant_status_counts（恒 4 键 pending/granted/failed/cancelled 初值 0，GROUP BY 覆盖，仅 voided=0 completion 的 grant）/"
							+ "attributed_spend_fen（归因订单 total_fee 分和：member_task_id=taskId、PAYED 且非 CANCEL）/"
							+ "attributed_join_count（DISTINCT invitee_user_id>0）。"
							+ "副作用：无（只读聚合）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.member_task.stats.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_task.stats.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 6 键。"
								+ "业务失败：**data.status_code=404**「任务不存在」（HTTP 仍 200）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberTaskStatsSuccessEnvelopeDoc.class,
													PromotionsMemberTaskStatsBizFailEnvelopeDoc.class,
													PromotionsMemberTaskStatsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "统计（6 键；grant_status_counts 恒 4 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"task_id\":1,\"completion_count\":10,"
															+ "\"completion_user_count\":8,\"grant_status_counts\":{\"pending\":0,\"granted\":8,"
															+ "\"failed\":2,\"cancelled\":0},\"attributed_spend_fen\":99000,\"attributed_join_count\":3}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无（嵌入 404，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"任务不存在\",\"status_code\":404}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_task.stats.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleTypeMismatch）：path taskId 非数字 → "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: taskId\"}（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch-taskId",
												value = "{\"code\":400,\"msg\":\"参数类型错误: taskId\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "taskId", required = true,
			description = "任务 ID（类型化 long；非数字 → 真实 400；查无 → 嵌入 404「任务不存在」）",
			schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Activated(routeAlias = "promotions.member_task.stats.get")
	@GetMapping(value = "/member-tasks/{taskId}/stats", name = "会员任务统计")
	public ResponseEntity<ApiResult<Map<String, Object>>> stats(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("taskId") long taskId) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		Locale locale = LocaleContextHolder.getLocale();
		RequestLangTag.current(langueProperties);
		return ResponseEntity.ok(
				ApiResult.ok(memberTaskStatsService.stats(companyId, taskId, locale)));
	}

	@Operation(
			summary = "会员任务导出",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）；operator_id/merchant_id 缺失按 0 入队。"
							+ "入参：path taskId（类型化 long，非数字 → 真实 400；查无 → **嵌入 404「任务不存在」**）"
							+ "+ query grant_status（归一 all/granted/failed，非法回退 all）+ Header x-datapass-block（原样入 payload，异步 CSV 决定脱敏）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（**任务已受理非已完成**）："
							+ "**非 local profile → ASYNC Redis slow 队列** job:200 ExportFileJob（type=export_member_task_completion，"
							+ "filter={task_id,datapass_block,grant_status}）；**local profile → SYNC 当前请求内同步导出**；"
							+ "supplierId 由 supplier 操作员查有判定；结果见导出记录列表。GET 不触发 @ShopLog。"
							+ "@Activated(promotions.member_task.export.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_task.export.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（已受理）。"
								+ "业务失败：**data.status_code=404**「任务不存在」（HTTP 仍 200）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberTaskExportSuccessEnvelopeDoc.class,
													PromotionsMemberTaskExportBizFailEnvelopeDoc.class,
													PromotionsMemberTaskExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "导出受理（status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "任务查无（嵌入 404，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"任务不存在\",\"status_code\":404}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_task.export.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleTypeMismatch）：path taskId 非数字 → "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: taskId\"}（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch-taskId",
												value = "{\"code\":400,\"msg\":\"参数类型错误: taskId\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（无 code 键）；方法内 JWT 属性缺失/company_id 非法抛 UnauthorizedException，"
								+ "unauthorized=true → 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "taskId", required = true,
			description = "任务 ID（类型化 long；非数字 → 真实 400；查无 → 嵌入 404「任务不存在」）",
			schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "grant_status",
			description = "发奖状态筛选（all/granted/failed；大小写不敏感；其他/空 → all）",
			schema = @Schema(type = "string", allowableValues = {"all", "granted", "failed"}), example = "all")
	@Parameter(in = ParameterIn.HEADER, name = "x-datapass-block",
			description = "数据脱敏开关 Header（原样入异步 payload filter.datapass_block，导出时决定是否脱敏）",
			schema = @Schema(type = "string"), example = "true")
	@Activated(routeAlias = "promotions.member_task.export.get")
	@GetMapping(value = "/member-tasks/{taskId}/export", name = "会员任务导出")
	public ResponseEntity<ApiResult<Map<String, Object>>> export(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("taskId") long taskId,
			@Parameter(hidden = true) @RequestParam(value = "grant_status", required = false) String grantStatus) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		long operatorId = readOperatorId(jwt);
		long merchantId = readMerchantId(jwt);
		Locale locale = LocaleContextHolder.getLocale();
		RequestLangTag.current(langueProperties);
		String datapass = request.getHeader("x-datapass-block");
		memberTaskCompletionExportService.exportCompletions(
				companyId, operatorId, merchantId, taskId, grantStatus, datapass, locale);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private static Integer parseOptionalEpoch(String raw) {
		if (!StringUtils.hasText(raw)) {
			return null;
		}
		long v = LeadingNumberParser.parseAsLong(raw.trim());
		if (v <= 0L || v > Integer.MAX_VALUE) {
			return null;
		}
		return (int) v;
	}

	private static int parseLeadingIntQueryParam(String raw, int defaultWhenBlank) {
		if (raw == null || raw.trim().isEmpty()) {
			return defaultWhenBlank;
		}
		long v = LeadingNumberParser.parseAsLong(raw.trim());
		if (v > Integer.MAX_VALUE) {
			return Integer.MAX_VALUE;
		}
		if (v < Integer.MIN_VALUE) {
			return Integer.MIN_VALUE;
		}
		return (int) v;
	}

	private static Map<String, Object> readOperatorJwtMap(HttpServletRequest request) {
		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud) || ud.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		LinkedHashMap<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			Object k = e.getKey();
			if (k != null) {
				out.put(k.toString(), e.getValue());
			}
		}
		return out;
	}

	private static long readOperatorId(Map<String, Object> ud) {
		Object v = ud.get("operator_id");
		if (v == null) {
			return 0L;
		}
		try {
			return v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static long readMerchantId(Map<String, Object> ud) {
		Object v = ud.get("merchant_id");
		if (v == null) {
			return 0L;
		}
		try {
			return v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static long readCompanyIdFromOperatorJwtMap(Map<String, Object> ud) {
		Object v = ud.get("company_id");
		if (v == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
			if (id <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return id;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
	}
}
