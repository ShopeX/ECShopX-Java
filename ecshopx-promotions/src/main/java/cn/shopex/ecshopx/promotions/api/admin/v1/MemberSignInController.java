package cn.shopex.ecshopx.promotions.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.promotions.service.membersignin.MemberSignInActivityService;
import cn.shopex.ecshopx.promotions.service.membersignin.MemberSignInCouponCandidateService;
import cn.shopex.ecshopx.promotions.service.membersignin.MemberSignInDailyPointsService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysParamTypeMismatchEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityStopActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityStopBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityStopSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityUpdateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityUpdateConflictEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninCouponCandidateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninCouponCandidateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninDailyPointsGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninDailyPointsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninDailyPointsSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninDailyPointsSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninDailyPointsSaveBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninDailyPointsSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityCreateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsMemberSigninActivityDetailSuccessEnvelopeDoc;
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
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
@Tag(name = "管理端-会员签到", description = "会员累计签到活动/日常积分配置/阶梯券候选（promotions member-signin）")
@RestController("promotionsAdminV1MemberSignIn")
@RequestMapping("/api/v1/promotions/member-signin")
public class MemberSignInController {

	private final MemberSignInDailyPointsService dailyPointsService;
	private final MemberSignInActivityService activityService;
	private final MemberSignInCouponCandidateService couponCandidateService;

	public MemberSignInController(
			MemberSignInDailyPointsService dailyPointsService,
			MemberSignInActivityService activityService,
			MemberSignInCouponCandidateService couponCandidateService) {
		this.dailyPointsService = dailyPointsService;
		this.activityService = activityService;
		this.couponCandidateService = couponCandidateService;
	}

	@Operation(
			summary = "读取会员签到日常积分配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "无入参（query/body 均不读取；company_id 取自 JWT）。"
							+ "**本端点无业务 422**。**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 8 键："
							+ "points_mon..points_sun（7 天签到积分，null → 0）+ rule_desc（null → \"\"）；"
							+ "**未配置（按 company_id 查无）→ 全 0 + 空串，仍成功 200**。"
							+ "副作用：无（只读单行）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.member_signin.daily_points.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_signin.daily_points.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键（未配置全 0/空串）。"
								+ "**无业务 422**。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberSigninDailyPointsSuccessEnvelopeDoc.class,
													PromotionsMemberSigninDailyPointsGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置（8 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"points_mon\":1,\"points_tue\":1,\"points_wed\":1,"
															+ "\"points_thu\":1,\"points_fri\":1,\"points_sat\":2,\"points_sun\":2,"
															+ "\"rule_desc\":\"每日签到得积分，连续签到有惊喜\"}}"),
									@ExampleObject(
											name = "success-unconfigured",
											summary = "未配置（全 0 + 空串，仍 200）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"points_mon\":0,\"points_tue\":0,\"points_wed\":0,"
															+ "\"points_thu\":0,\"points_fri\":0,\"points_sat\":0,\"points_sun\":0,\"rule_desc\":\"\"}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_signin.daily_points.get】\","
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
	@Activated(routeAlias = "promotions.member_signin.daily_points.get")
	@GetMapping(value = "/daily-points", name = "读取会员签到日常积分配置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getDailyPoints(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId =
				MemberSignInAdminSupport.readCompanyIdFromOperatorJwtMap(
						MemberSignInAdminSupport.readOperatorJwtMap(request));
		return ResponseEntity.ok(ApiResult.ok(dailyPointsService.getDailyPoints(companyId)));
	}

	@Operation(
			summary = "保存会员签到日常积分配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：8 键全可选——points_mon..points_sun（null/空白 → 0；"
							+ "数字须整数值 0..Integer.MAX，字符串禁 . e E；非法 → 422「日常积分配置无效，请填写非负整数」）；"
							+ "rule_desc（null → \"\"；非字符串/＞65535 字符 → 422「签到规则说明无效」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=保存后配置恒 8 键（同读取端点）。"
							+ "副作用（@Transactional）：按 company_id UPSERT（查无 INSERT / 查有 UPDATE，updated=now）；无异步任务。PUT 触发 @ShopLog。"
							+ "@Activated(promotions.member_signin.daily_points.save) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_signin.daily_points.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsMemberSigninDailyPointsSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-body",
															summary = "工作日 1 分、周末 2 分 + 规则说明",
															value =
																	"{\"points_mon\":1,\"points_tue\":1,\"points_wed\":1,\"points_thu\":1,"
																			+ "\"points_fri\":1,\"points_sat\":2,\"points_sun\":2,"
																			+ "\"rule_desc\":\"每日签到得积分，连续签到有惊喜\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键（保存后回读）。"
								+ "业务失败：data.status_code=422（日常积分配置无效，请填写非负整数 / 签到规则说明无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberSigninDailyPointsSaveSuccessEnvelopeDoc.class,
													PromotionsMemberSigninDailyPointsSaveBizFailEnvelopeDoc.class,
													PromotionsMemberSigninDailyPointsSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（8 键回读）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"points_mon\":1,\"points_tue\":1,\"points_wed\":1,"
															+ "\"points_thu\":1,\"points_fri\":1,\"points_sat\":2,\"points_sun\":2,"
															+ "\"rule_desc\":\"每日签到得积分，连续签到有惊喜\"}}"),
									@ExampleObject(
											name = "fail-points",
											summary = "积分小数/负数/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"日常积分配置无效，请填写非负整数\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-rule-desc",
											summary = "rule_desc 非字符串/超长（嵌入 422）",
											value = "{\"data\":{\"message\":\"签到规则说明无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_signin.daily_points.save】\","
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
	@Activated(routeAlias = "promotions.member_signin.daily_points.save")
	@PutMapping(value = "/daily-points", name = "保存会员签到日常积分配置", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> saveDailyPoints(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		long companyId =
				MemberSignInAdminSupport.readCompanyIdFromOperatorJwtMap(
						MemberSignInAdminSupport.readOperatorJwtMap(request));
		Map<String, Object> merged = MemberSignInAdminSupport.mergeInput(request, body);
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		return ResponseEntity.ok(
				ApiResult.ok(dailyPointsService.saveDailyPoints(companyId, merged, locale)));
	}

	@Operation(
			summary = "会员签到活动列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字 →「无权访问该API,非法访问！」"
							+ "（**本控制器不校验 company_id>0**）；类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 3 query 全可选：name（LIKE 模糊，%/_/\\ 转义）、page（缺省/最小 1，非数字回退 1）、"
							+ "page_size（缺省 20，**钳制 1-100**，非数字回退 20）。"
							+ "**本端点无业务 422**。**成功为标准 ApiResult {code:200,msg:success,data}**，"
							+ "data 恒 4 键 list/total_count/page/page_size（回显解析值）；行恒 7 键（**无 tiers**，详情才含）；"
							+ "display_status 计算：end<begin → ended；now<begin → not_started；begin≤now≤end → in_progress；now>end → ended。"
							+ "id DESC，DB 分页。副作用：无（只读）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.member_signin.activities.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_signin.activities.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 4 键（行 7 键，无 tiers）。"
								+ "**无业务 422**。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberSigninActivityListSuccessEnvelopeDoc.class,
													PromotionsMemberSigninActivityListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "活动列表（行 7 键；page/page_size 回显）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":1,\"name\":\"双12累计签到\",\"b"
																	+ "egin_time\":1765296000,\"end_time\":1765555200,\"display_status\":\"in_progress\",\"conf"
																	+ "ig_version\":1,\"created\":1764806400}],\"total_count\":1,\"page\":1,\"page_size\":20}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list []）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0,\"page\":1,\"page_size\":20}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_signin.activities.list】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "name",
			description = "活动名称模糊筛选（LIKE %值%，%/_/\\ 已转义；空白忽略）",
			schema = @Schema(type = "string"), example = "双12")
	@Parameter(in = ParameterIn.QUERY, name = "page",
			description = "页码（缺省 1；非数字回退 1；＜1 钳制 1）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "page_size",
			description = "每页条数（缺省 20；非数字回退 20；**钳制 1-100**）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@Activated(routeAlias = "promotions.member_signin.activities.list")
	@GetMapping(value = "/activities", name = "会员签到活动列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> listActivities(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "name", required = false) String name,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(name = "page_size", required = false) String pageSize) {
		long companyId =
				MemberSignInAdminSupport.readCompanyIdFromOperatorJwtMap(
						MemberSignInAdminSupport.readOperatorJwtMap(request));
		return ResponseEntity.ok(
				ApiResult.ok(activityService.listActivities(companyId, name, page, pageSize)));
	}

	@Operation(
			summary = "会员签到活动详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：id（**类型化 long：非数字 → 真实 HTTP 400「参数类型错误: id」**，不受 DingoResponse 影响）；"
							+ "id+company 查无 → 嵌入 422「活动不存在」（本地化）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 8 键（7 摘要键 + tiers 3 键行按 tier_count ASC，未配置侧 null）；"
							+ "display_status 计算：end<begin → ended；now<begin → not_started；begin≤now≤end → in_progress；now>end → ended。"
							+ "副作用：无（只读 + 阶梯 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.member_signin.activities.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_signin.activities.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键（含 tiers）。"
								+ "业务失败：data.status_code=422「活动不存在」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberSigninActivityDetailSuccessEnvelopeDoc.class,
													PromotionsMemberSigninActivityDetailBizFailEnvelopeDoc.class,
													PromotionsMemberSigninActivityDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（8 键；tiers ASC；未配置侧 null）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"name\":\"双12累计签到\",\"begin_time\""
																	+ ":1765296000,\"end_time\":1765555200,\"display_status\":\"in_progress\",\"config_version"
																	+ "\":2,\"created\":1764892800,\"tiers\":[{\"tier_count\":3,\"points_reward\":10,\"coupon_i"
																	+ "d\":null},{\"tier_count\":7,\"points_reward\":null,\"coupon_id\":10}]}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id+company 查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_signin.activities.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleTypeMismatch）：path id 非数字（类型化 long）→ "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: id\"}（NON_NULL，data 省略；不受 DingoResponse 影响）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch-id",
												value = "{\"code\":400,\"msg\":\"参数类型错误: id\"}"))),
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
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "活动 ID（类型化 long；非数字 → 真实 400「参数类型错误: id」；id+company 查无 → 嵌入 422「活动不存在」）",
			schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Activated(routeAlias = "promotions.member_signin.activities.get")
	@GetMapping(value = "/activities/{id}", name = "会员签到活动详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") long id) {
		long companyId =
				MemberSignInAdminSupport.readCompanyIdFromOperatorJwtMap(
						MemberSignInAdminSupport.readOperatorJwtMap(request));
		return ResponseEntity.ok(ApiResult.ok(activityService.getActivity(companyId, id)));
	}

	@Operation(
			summary = "新增会员签到活动",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：name（1-50 字符）/begin_time/end_time（**仅 Unix 秒整数或纯数字字符串**）/"
							+ "tiers（非空数组）必填。**begin≥now、begin≤end；与本公司既有活动区间重叠（含边界相等）→ 422「活动时间与已有活动冲突」**。"
							+ "tiers：tier_count 1..periodDays（系统时区自然日差+1）唯一；points_reward>0 或 coupon_id>0 至少一项；"
							+ "coupon_id 校验本公司卡券 kq_status=0 + 未过期 + quantity>已发放。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=回读活动行恒 8 键（7 摘要键 + tiers 3 键行按 tier_count ASC）。"
							+ "副作用（@Transactional）：INSERT 活动（config_version=1）+ 逐阶梯 INSERT（sort_order 升序重排）；无异步任务。POST 触发 @ShopLog。"
							+ "@Activated(promotions.member_signin.activities.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_signin.activities.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsMemberSigninActivityCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "3 天积分阶梯 + 7 天券阶梯",
													value =
															"{\"name\":\"双12累计签到\",\"begin_time\":1765296000,\"end_time\":1765555200,\"tiers\":[{\"ti"
																	+ "er_count\":3,\"points_reward\":10},{\"tier_count\":7,\"coupon_id\":10}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键（含 tiers）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 PromotionsMemberSigninActivityCreateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberSigninActivityCreateSuccessEnvelopeDoc.class,
													PromotionsMemberSigninActivityCreateBizFailEnvelopeDoc.class,
													PromotionsMemberSigninActivityCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（8 键；未配置侧 null）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"name\":\"双12累计签到\",\"begin_time\""
																	+ ":1765296000,\"end_time\":1765555200,\"display_status\":\"not_started\",\"config_version"
																	+ "\":1,\"created\":1764892800,\"tiers\":[{\"tier_count\":3,\"points_reward\":10,\"coupon_i"
																	+ "d\":null},{\"tier_count\":7,\"points_reward\":null,\"coupon_id\":10}]}}"),
									@ExampleObject(
											name = "fail-time-conflict",
											summary = "与既有活动时间重叠（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动时间与已有活动冲突\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-tier-reward",
											summary = "阶梯未配置奖励（嵌入 422）",
											value = "{\"data\":{\"message\":\"每个阶梯至少配置积分或优惠券\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-coupon",
											summary = "券无效/库存不足（嵌入 422）",
											value = "{\"data\":{\"message\":\"阶梯优惠券无效或库存不足\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_signin.activities.create】\","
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
	@Activated(routeAlias = "promotions.member_signin.activities.create")
	@PostMapping(value = "/activities", name = "新增会员签到活动", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> createActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		long companyId =
				MemberSignInAdminSupport.readCompanyIdFromOperatorJwtMap(
						MemberSignInAdminSupport.readOperatorJwtMap(request));
		Map<String, Object> merged = MemberSignInAdminSupport.mergeInput(request, body);
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		return ResponseEntity.ok(
				ApiResult.ok(activityService.createActivity(companyId, merged, locale)));
	}

	@Operation(
			summary = "编辑会员签到活动",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：path id（**类型化 long：非数字 → 真实 400「参数类型错误: id」**；查无 → 嵌入 422「活动不存在」）"
							+ "+ JSON body（query 同名键等价合并，body 覆盖 query）：config_version/name/begin_time/end_time/tiers 必填。"
							+ "**ended 活动只读 → 422「活动已结束，不可编辑」；in_progress 须 begin≥now 且 end≥now；not_started 须 begin≥now**。"
							+ "**config_version 乐观锁**：缺失/＜1 → 嵌入 422 冲突文案；与 DB 不等 / 带版本 UPDATE 0 行 → **真实 HTTP 409**"
							+ "{data:{message:活动配置已被他人修改，请刷新后重试,status_code:409}}。"
							+ "时间/阶梯校验同创建（区间冲突排除自身）。**成功为标准 ApiResult {code:200,msg:success,data}**，"
							+ "data=回读行恒 8 键（**config_version=旧值+1、tiers 全删重建**）。"
							+ "副作用（@Transactional）：UPDATE 活动（WHERE 含 config_version）+ DELETE 全部旧阶梯 + INSERT 新阶梯；无异步。PUT 触发 @ShopLog。"
							+ "@Activated(promotions.member_signin.activities.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_signin.activities.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsMemberSigninActivityUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "带乐观锁版本的全量更新（tiers 重建）",
													value =
															"{\"config_version\":1,\"name\":\"双12累计签到(改)\",\"begin_time\":1765296000,\"end_time\":176"
																	+ "5555200,\"tiers\":[{\"tier_count\":3,\"points_reward\":20},{\"tier_count\":7,\"coupon_id"
																	+ "\":10}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键（config_version+1、tiers 重建）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 PromotionsMemberSigninActivityUpdateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberSigninActivityUpdateSuccessEnvelopeDoc.class,
													PromotionsMemberSigninActivityUpdateBizFailEnvelopeDoc.class,
													PromotionsMemberSigninActivityUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（config_version 1→2，tiers 重建）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"name\":\"双12累计签到(改)\",\"begin_tim"
																	+ "e\":1765296000,\"end_time\":1765555200,\"display_status\":\"not_started\",\"config_versi"
																	+ "on\":2,\"created\":1764892800,\"tiers\":[{\"tier_count\":3,\"points_reward\":20,\"coupon"
																	+ "_id\":null},{\"tier_count\":7,\"points_reward\":null,\"coupon_id\":10}]}}"),
									@ExampleObject(
											name = "fail-ended",
											summary = "已结束活动只读（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动已结束，不可编辑\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-version-missing",
											summary = "config_version 缺失/＜1（嵌入 422 形态）",
											value = "{\"data\":{\"message\":\"活动配置已被他人修改，请刷新后重试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id+company 查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_signin.activities.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleTypeMismatch）：path id 非数字（类型化 long）→ "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: id\"}（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch-id",
												value = "{\"code\":400,\"msg\":\"参数类型错误: id\"}"))),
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
						"**真实 HTTP 409**（ConflictException → handleConflict → dingoStyleErrorHttp）：config_version 与 DB 不等 / "
								+ "带版本 WHERE 的 UPDATE 0 行（并发修改）→ {\"data\":{message,status_code:409}}（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsMemberSigninActivityUpdateConflictEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "conflict",
												value =
														"{\"data\":{\"message\":\"活动配置已被他人修改，请刷新后重试\",\"status_code\":409}}"))),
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
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "活动 ID（类型化 long；非数字 → 真实 400「参数类型错误: id」；id+company 查无 → 嵌入 422「活动不存在」）",
			schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Activated(routeAlias = "promotions.member_signin.activities.update")
	@PutMapping(value = "/activities/{id}", name = "编辑会员签到活动", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") long id,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		long companyId =
				MemberSignInAdminSupport.readCompanyIdFromOperatorJwtMap(
						MemberSignInAdminSupport.readOperatorJwtMap(request));
		Map<String, Object> merged = MemberSignInAdminSupport.mergeInput(request, body);
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		return ResponseEntity.ok(
				ApiResult.ok(activityService.updateActivity(companyId, id, merged, locale)));
	}

	@Operation(
			summary = "中止会员签到活动",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：id（**类型化 long：非数字 → 真实 HTTP 400「参数类型错误: id」**）；无 body/query 读取。"
							+ "id+company 查无 / UPDATE 0 行 → 嵌入 422「活动不存在」；**display_status=ended → 422「活动已结束，不可编辑」（不可重复中止）**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键 id/end_time（=now）/display_status（恒 ended）。"
							+ "副作用（@Transactional）：UPDATE end_time=now、updated=now WHERE id+company；**不改 config_version、不动阶梯行**；无异步任务。POST 触发 @ShopLog。"
							+ "@Activated(promotions.member_signin.activities.stop) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_signin.activities.stop")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键（end_time=now、display_status=ended）。"
								+ "业务失败：data.status_code=422（活动不存在 / 活动已结束，不可编辑）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberSigninActivityStopSuccessEnvelopeDoc.class,
													PromotionsMemberSigninActivityStopBizFailEnvelopeDoc.class,
													PromotionsMemberSigninActivityStopActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "中止成功（end_time=now、ended）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"end_time\":1764892800,\"display_status\":\"ended\"}}"),
									@ExampleObject(
											name = "fail-ended",
											summary = "已结束不可重复中止（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动已结束，不可编辑\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无/UPDATE 0 行（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_signin.activities.stop】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleTypeMismatch）：path id 非数字（类型化 long）→ "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: id\"}（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch-id",
												value = "{\"code\":400,\"msg\":\"参数类型错误: id\"}"))),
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
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "活动 ID（类型化 long；非数字 → 真实 400；查无 → 嵌入 422「活动不存在」；ended → 422「活动已结束，不可编辑」）",
			schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Activated(routeAlias = "promotions.member_signin.activities.stop")
	@PostMapping(value = "/activities/{id}/stop", name = "中止会员签到活动", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> stopActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") long id) {
		long companyId =
				MemberSignInAdminSupport.readCompanyIdFromOperatorJwtMap(
						MemberSignInAdminSupport.readOperatorJwtMap(request));
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		return ResponseEntity.ok(
				ApiResult.ok(activityService.stopActivity(companyId, id, locale)));
	}

	@Operation(
			summary = "会员签到阶梯券候选",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 3 query 全可选：keyword（卡券名 LIKE 模糊，%/_/\\ 转义）、page（缺省/最小 1）、page_size（缺省 20，钳制 1-100）。"
							+ "SQL 过滤：本公司 + kq_status=0 正常 + end_date null/0/>now（未过期）；card_id DESC，DB 分页。"
							+ "**分页后逐卡计算剩余库存 stock=max(0,quantity-已发放数)，≤0 剔除**；"
							+ "**total_count=当前页过滤后行数（list.size()），非 DB 总数**（页内可少于 page_size）。"
							+ "**本端点无业务 422**。**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 4 键 list/total_count/page/page_size；行恒 5 键。"
							+ "副作用：无（只读 + 已发放数 COUNT）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.member_signin.coupons.candidates) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.member_signin.coupons.candidates")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 4 键（行 5 键；total_count 为页内过滤后行数）。"
								+ "**无业务 422**。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsMemberSigninCouponCandidateSuccessEnvelopeDoc.class,
													PromotionsMemberSigninCouponCandidateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "候选券（5 键行；stock>0；total_count=页内行数）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"id\":10,\"title\":\"满100减10券\","
															+ "\"stock\":90,\"valid_begin\":1765296000,\"valid_end\":1765555200}],\"total_count\":1,\"page\":1,\"page_size\":20}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无候选/页内全被库存剔除（list []、total_count 0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0,\"page\":1,\"page_size\":20}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.member_signin.coupons.candidates】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "keyword",
			description = "卡券名模糊筛选（title LIKE %值%，%/_/\\ 已转义；空白忽略）",
			schema = @Schema(type = "string"), example = "满100")
	@Parameter(in = ParameterIn.QUERY, name = "page",
			description = "页码（缺省 1；非数字回退 1；＜1 钳制 1）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "page_size",
			description = "每页条数（缺省 20；非数字回退 20；钳制 1-100；**库存剔除在分页后，页内可少于此值**）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@Activated(routeAlias = "promotions.member_signin.coupons.candidates")
	@GetMapping(value = "/coupons/candidates", name = "会员签到阶梯券候选", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> listCouponCandidates(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "keyword", required = false) String keyword,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(name = "page_size", required = false) String pageSize) {
		long companyId =
				MemberSignInAdminSupport.readCompanyIdFromOperatorJwtMap(
						MemberSignInAdminSupport.readOperatorJwtMap(request));
		return ResponseEntity.ok(
				ApiResult.ok(couponCandidateService.listCandidates(companyId, keyword, page, pageSize)));
	}
}
