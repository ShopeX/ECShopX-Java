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
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsActiveArticleDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsActiveArticleDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsActiveArticleDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsActiveArticleDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsActiveArticleDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsActiveArticleListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsActiveArticleListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsActiveArticleListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsActiveArticleSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsActiveArticleSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsActiveArticleSaveBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsActiveArticleSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsActiveArticleUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsActiveArticleUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsActiveArticleUpdateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsActiveArticleUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAutomationCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAutomationCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAutomationCreateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAutomationCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAutomationInvalidActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAutomationInvalidBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAutomationInvalidBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAutomationInvalidSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAutomationListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAutomationListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAutomationListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAutomationValidNumActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAutomationValidNumBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAutomationValidNumBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAutomationValidNumSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLiveRoomListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLiveRoomListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsLiveRoomListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.ActiveArticlesService;
import cn.shopex.ecshopx.promotions.service.LiveRoomListService;
import cn.shopex.ecshopx.promotions.service.PromotionActivityCreateService;
import cn.shopex.ecshopx.promotions.service.PromotionActivityListService;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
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
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-自动化营销与活动文章", description = "自动化营销活动/活动文章/直播回放（promotions activity & article）")
@RestController("promotionsAdminV1ActivityPromotions")
@RequestMapping("/api/v1/promotions")
public class ActivityPromotionsController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final PromotionActivityCreateService promotionActivityCreateService;
	private final PromotionActivityListService promotionActivityListService;
	private final ActiveArticlesService activeArticlesService;
	private final LiveRoomListService liveRoomListService;
	private final ObjectMapper objectMapper;
	private final LangueProperties langueProperties;

	public ActivityPromotionsController(
			PromotionActivityCreateService promotionActivityCreateService,
			PromotionActivityListService promotionActivityListService,
			ActiveArticlesService activeArticlesService,
			LiveRoomListService liveRoomListService,
			ObjectMapper objectMapper,
			LangueProperties langueProperties) {
		this.promotionActivityCreateService = promotionActivityCreateService;
		this.promotionActivityListService = promotionActivityListService;
		this.activeArticlesService = activeArticlesService;
		this.liveRoomListService = liveRoomListService;
		this.objectMapper = objectMapper;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "活动有效数量",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：@FlexibleBody Map（required=false）；**query 首个非空白值先取，body 同名键覆盖**；仅读取 activity_type。"
							+ "activity_type **必填 5 枚举**（member_birthday/member_anniversary/member_day/member_upgrade/member_vip_upgrade；"
							+ "**原值带首尾空白也拒绝**；缺失/非法 → 422「请选择正确的营销活动」，本地化）。"
							+ "COUNT 本公司该类型 activity_status=valid：**≥1 → 422「当前营销活动不可再添加」**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}，data 直接为 Boolean true（非对象，可再创建）**。"
							+ "副作用：无（只读 COUNT）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(promotions.activity.validNum) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.activity.validNum",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "检查请求体（activity_type；query 同名键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsAutomationValidNumBodyDoc.class),
											examples = @ExampleObject(name = "body", value = "{\"activity_type\":\"member_birthday\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，**data=true（Boolean，可再创建）**。"
								+ "业务失败：data.status_code=422（请选择正确的营销活动 / 当前营销活动不可再添加）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsAutomationValidNumSuccessEnvelopeDoc.class,
													PromotionsAutomationValidNumBizFailEnvelopeDoc.class,
													PromotionsAutomationValidNumActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "可再创建（data=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":true}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "该类型已有有效活动（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前营销活动不可再添加\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-type",
											summary = "类型缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择正确的营销活动\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.activity.validNum】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 查询异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "promotions.activity.validNum")
	@PostMapping(value = "/activity/validNum", name = "活动有效数量")
	public ResponseEntity<ApiResult<Boolean>> checkActiveValidNum(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Object raw = merged.get("activity_type");
		String activityTypeRaw = raw == null ? null : String.valueOf(raw);
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		promotionActivityCreateService.checkActiveValidNum(companyId, activityTypeRaw);
		return ResponseEntity.ok(ApiResult.ok(Boolean.TRUE));
	}

	@Operation(
			summary = "活动失效",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：@FlexibleBody Map（required=false）；**query 首个非空白值先取，body 同名键覆盖**；仅读取 activity_id。"
							+ "activity_id **必填正整数**（空白/非数字/≤0 → 422「未查询到更新数据」，本地化）；"
							+ "按 company_id+activity_id 查无 / UPDATE 0 行 → 同文案；回读 null → 422「活动失效更新后读取数据失败」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=失效后活动行（恒 15 键，activity_status/status=invalid，updated=now）。"
							+ "副作用：UPDATE activity_status=invalid + updated=now → selectById 回读（不带 company 条件）；无 @Transactional；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(promotions.activity.invalid) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.activity.invalid",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "活动失效请求体（activity_id；query 同名键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsAutomationInvalidBodyDoc.class),
											examples = @ExampleObject(name = "body", value = "{\"activity_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=失效后活动行（恒 15 键，invalid 态）。"
								+ "业务失败：data.status_code=422（未查询到更新数据 / 活动失效更新后读取数据失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsAutomationInvalidSuccessEnvelopeDoc.class,
													PromotionsAutomationInvalidBizFailEnvelopeDoc.class,
													PromotionsAutomationInvalidActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "失效成功（行恒 15 键，invalid 态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":1,\"company_id\":1,\"activity_type\":\"member_birthday\"" +
													",\"title\":\"生日关怀\",\"trigger_condition\":{\"trigger_time\":\"birthday_day\"},\"discount_config\":{\"coupons\":{\"1" +
													"\":{\"coupon_id\":10}}},\"sms_params\":null,\"sms_isopen\":\"false\",\"activity_status\":\"invalid\",\"begin_time\"" +
													":\"2026-12-04\",\"end_time\":\"2027-12-04\",\"created\":\"2026-12-04 08:00:00\",\"updated\":\"2026-12-04 09:00:00" +
													"\",\"status\":\"invalid\",\"is_forever\":false}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "activity_id 非法/查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.activity.invalid】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态（无事务）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "promotions.activity.invalid")
	@PutMapping(value = "/activity/invalid", name = "活动失效")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateStatusInvalid(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		String activityIdRaw =
				merged.get("activity_id") == null ? "" : String.valueOf(merged.get("activity_id")).trim();
		Map<String, Object> row = promotionActivityCreateService.updateStatusInvalid(companyId, activityIdRaw);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "创建自动化营销",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：@FlexibleBody Map **required=true**（空 body → 422「请求体不能为空」）；**query 首个非空白值先取，body 同名键覆盖**；company_id 由 JWT 强制覆盖。"
							+ "校验链（文案本地化）：title ≤20 码点 → is_forever=true → begin=now/end=5000000000（否则时间必填，秒/毫秒/yyyy-MM-dd，end>now）→ "
							+ "sms_isopen 归一字符串 → activity_type 5 枚举 → **同类型 valid 活动 ≤1（超出 422「当前营销活动不可再添加」）** → "
							+ "discount_config 对象且 coupons/goods 至少一档、各 ≤10 → trigger_condition 对象 + 按类型校验（赠送方式/具体日期）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data=新建活动行恒 15 键"
							+ "（begin/end_time yyyy-MM-dd、created/updated yyyy-MM-dd HH:mm:ss **字符串**；status ready/processing/invalid；is_forever=end==5000000000）。"
							+ "副作用：INSERT promotions_promotion_activity（valid）+ 多语言 title upsert + 回读（失败 422「活动创建后读取失败」）；"
							+ "**无 @Transactional**；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(promotions.activity.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.activity.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "自动化营销请求体（title/activity_type/discount_config/trigger_condition 必填；query 同名键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsAutomationCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-birthday",
														value = "{\"title\":\"生日关怀\",\"activity_type\":\"member_birthday\","
																+ "\"begin_time\":\"2026-12-04\",\"end_time\":\"2027-12-04\","
																+ "\"discount_config\":{\"coupons\":{\"1\":{\"coupon_id\":10}}},"
																+ "\"trigger_condition\":{\"trigger_time\":\"birthday_day\"},\"sms_isopen\":false}"),
												@ExampleObject(
														name = "body-member-day-forever",
														value = "{\"title\":\"会员日\",\"activity_type\":\"member_day\",\"is_forever\":\"true\","
																+ "\"discount_config\":{\"goods\":{\"1\":{\"item_id\":101}}},"
																+ "\"trigger_condition\":{\"trigger_time\":{\"type\":\"every_month\",\"day\":8}}}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=活动行恒 15 键。"
								+ "业务失败：data.status_code=422（16 条文案族见 BizFail javadoc）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsAutomationCreateSuccessEnvelopeDoc.class,
													PromotionsAutomationCreateBizFailEnvelopeDoc.class,
													PromotionsAutomationCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（行恒 15 键，processing 态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":1,\"company_id\":1,\"activity_type\":\"member_birthday\"" +
													",\"title\":\"生日关怀\",\"trigger_condition\":{\"trigger_time\":\"birthday_day\"},\"discount_config\":{\"coupons\":{\"1" +
													"\":{\"coupon_id\":10}}},\"sms_params\":null,\"sms_isopen\":\"false\",\"activity_status\":\"valid\",\"begin_time\":\"" +
													"2026-12-04\",\"end_time\":\"2027-12-04\",\"created\":\"2026-12-04 08:00:00\",\"updated\":\"2026-12-04 08:00:00\"," +
													"\"status\":\"processing\",\"is_forever\":false}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "同类型已有有效活动（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前营销活动不可再添加\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-trigger",
											summary = "赠送方式缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择赠送方式\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.activity.create】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态（无事务）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "promotions.activity.create")
	@PostMapping(value = "/activity/create", name = "创建自动化营销")
	public ResponseEntity<ApiResult<Map<String, Object>>> createActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);
		String countryCodeTrimmed = java.util.Objects.toString(merged.get("country_code"), "").trim();
		String resolved = RequestLangTag.current(langueProperties);
		String langTag =
				org.springframework.util.StringUtils.hasText(countryCodeTrimmed) ? countryCodeTrimmed : resolved;
		Map<String, Object> row = promotionActivityCreateService.createActivity(merged, langTag);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	private static Map<String, Object> mergeInput(HttpServletRequest request, Map<String, Object> body) {
		LinkedHashMap<String, Object> input = new LinkedHashMap<>();
		request.getParameterMap()
				.forEach(
						(k, v) -> {
							if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
								input.put(k, v[0]);
							}
						});
		if (body != null) {
			input.putAll(body);
		}
		return input;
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

	@Operation(
			summary = "自动化营销列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 4 query：**activity_status=valid（trim 精确）→ 有效 Tab（status=valid 且 end_time>now）；其余任意值含缺失 → 失效 Tab（status=invalid 全部）**；"
							+ "page/pageSize（空白回退 1/**10**；非空白严格正整数否则 422「分页参数格式不正确」，本地化）；"
							+ "country_code（非空白优先作为多语言 langTag，缺省 zh-CN，覆盖 title）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list（行恒 15 键，同创建响应）。"
							+ "created DESC，DB 分页。副作用：无（只读 + 多语言 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.activity.lists) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.activity.lists")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行恒 15 键）。"
								+ "参数失败：data.status_code=422「分页参数格式不正确」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsAutomationListSuccessEnvelopeDoc.class,
													PromotionsAutomationListBizFailEnvelopeDoc.class,
													PromotionsAutomationListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-valid-tab",
											summary = "有效 Tab（行恒 15 键，processing 态）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"activity_id\":1,\"company_id\":1,\"activit" +
													"y_type\":\"member_birthday\",\"title\":\"生日关怀\",\"trigger_condition\":{\"trigger_time\":\"birthday_day\"},\"discou" +
													"nt_config\":{\"coupons\":{\"1\":{\"coupon_id\":10}}},\"sms_params\":null,\"sms_isopen\":\"false\",\"activity_statu" +
													"s\":\"valid\",\"begin_time\":\"2026-12-04\",\"end_time\":\"2027-12-04\",\"created\":\"2026-12-04 08:00:00\",\"update" +
													"d\":\"2026-12-04 08:00:00\",\"status\":\"processing\",\"is_forever\":false}]}}"),
									@ExampleObject(
											name = "success-invalid-tab",
											summary = "失效 Tab（activity_status 非 valid；空列表示意）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "分页参数非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.activity.lists】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 查询异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "activity_status", required = false,
			description = "Tab 开关（**trim 后恰为 valid → 有效 Tab（valid 且 end_time>now）；其余任意值含缺失 → 失效 Tab（invalid 全部）**）",
			schema = @Schema(type = "string"), example = "valid")
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（空白回退 1；非空白须正整数 ≤Integer.MAX，否则嵌入 422「分页参数格式不正确」）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（**缺省 10**；校验同 page）",
			schema = @Schema(type = "string", defaultValue = "10"), example = "10")
	@Parameter(in = ParameterIn.QUERY, name = "country_code", required = false,
			description = "国家码（非空白优先作为多语言 langTag 覆盖 title；缺省 zh-CN）",
			schema = @Schema(type = "string"), example = "CN")
	@Activated(routeAlias = "promotions.activity.lists")
	@GetMapping(value = "/activity/lists", name = "自动化营销列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActivityList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "activity_status", required = false) String activityStatus,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(value = "country_code", required = false) String countryCodeRaw) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		Map<String, Object> data =
				promotionActivityListService.getActivityList(
						companyId, activityStatus, pageRaw, pageSizeRaw, countryCodeRaw, locale);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "活动文章保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：@FlexibleBody Map **required=true**（空 body → 422「请求体不能为空」）；**query 首个非空白值先取，body 同名键覆盖**；company_id 由 JWT 强制覆盖。"
							+ "校验（文案按请求 Locale 本地化，缺省中文）：article_title 必填 ≤200 码点；article_content/article_cover/directional_url trim 非空白必填；"
							+ "is_show 缺省 1（非 0 → true）、sort 缺省 0，非数字 → 422「排序格式不正确」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 success（Boolean true）。"
							+ "副作用：INSERT promotions_active_articles（created/updated=now；影响 ≠1 行 → 422「活动文章保存失败」）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(promotions.article.save) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.article.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "活动文章请求体（4 必填 + subtitle/is_show/sort；query 同名键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsActiveArticleSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"article_title\":\"双12活动攻略\",\"article_content\":\"<p>活动详情</p>\","
																	+ "\"article_cover\":\"https://example.com/cover.png\","
																	+ "\"directional_url\":\"https://example.com/act\",\"is_show\":1,\"sort\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 success=true。"
								+ "业务失败：data.status_code=422（请求体不能为空 / 标题・内容・封面・跳转链接必填文案 / 排序格式不正确 / 活动文章保存失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsActiveArticleSaveSuccessEnvelopeDoc.class,
													PromotionsActiveArticleSaveBizFailEnvelopeDoc.class,
													PromotionsActiveArticleSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data success=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":true}}"),
									@ExampleObject(
											name = "fail-title",
											summary = "标题缺失/超长（嵌入 422）",
											value = "{\"data\":{\"message\":\"文章标题必填，且最大长度不超过200个汉字\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-sort",
											summary = "is_show/sort 非数字（嵌入 422）",
											value = "{\"data\":{\"message\":\"排序格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.article.save】\","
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
	@Activated(routeAlias = "promotions.article.save")
	@PostMapping(value = "/activearticle", name = "活动文章保存")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveActiveArticle(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		Map<String, Object> result = activeArticlesService.saveActiveArticle(merged, locale);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "活动文章列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 7 query：page/page_size（空白回退 1/**10**；非整数/<1/>Integer.MAX → 422「分页参数格式不正确」，本地化）；"
							+ "article_title/article_subtitle LIKE 模糊；article_content **精确匹配**；"
							+ "update_start/update_end（**独立生效**，非空白须整数 Unix 秒 → updated ≥/≤；非整数 → 422「更新时间参数格式不正确」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list（行恒 12 键，"
							+ "**is_show 0/1 整数、is_delete 恒 0**，与详情 Boolean 不同）。"
							+ "过滤 company_id+is_delete=false；sort DESC, id DESC，DB 分页。"
							+ "副作用：无（只读）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.article.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.article.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行恒 12 键）。"
								+ "参数失败：data.status_code=422（分页参数格式不正确 / 更新时间参数格式不正确）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsActiveArticleListSuccessEnvelopeDoc.class,
													PromotionsActiveArticleListBizFailEnvelopeDoc.class,
													PromotionsActiveArticleListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "文章列表（行恒 12 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1,\"company_id\":1,\"article_title\":\"双12活动攻略\",\"article_subtitle\":\"\","
															+ "\"article_content\":\"<p>活动详情</p>\",\"article_cover\":\"https://example.com/cover.png\","
															+ "\"directional_url\":\"https://example.com/act\",\"is_show\":1,\"is_delete\":0,"
															+ "\"sort\":0,\"created\":1764806400,\"updated\":1764806400}]}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "分页参数非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-time",
											summary = "更新时间非整数（嵌入 422）",
											value = "{\"data\":{\"message\":\"更新时间参数格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.article.list】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 查询异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（空白回退 1；非整数/<1/>Integer.MAX → 嵌入 422「分页参数格式不正确」）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "page_size", required = false,
			description = "每页条数（**缺省 10**；校验同 page；注意键名 page_size 非 pageSize）",
			schema = @Schema(type = "string", defaultValue = "10"), example = "10")
	@Parameter(in = ParameterIn.QUERY, name = "article_title", required = false,
			description = "标题（LIKE 模糊）",
			schema = @Schema(type = "string"), example = "双12")
	@Parameter(in = ParameterIn.QUERY, name = "article_subtitle", required = false,
			description = "副标题（LIKE 模糊）",
			schema = @Schema(type = "string"), example = "攻略")
	@Parameter(in = ParameterIn.QUERY, name = "article_content", required = false,
			description = "内容（**精确匹配**，非模糊）",
			schema = @Schema(type = "string"), example = "<p>活动详情</p>")
	@Parameter(in = ParameterIn.QUERY, name = "update_start", required = false,
			description = "更新时间下界（独立生效；非空白须整数 Unix 秒 → updated ≥；非整数 → 嵌入 422「更新时间参数格式不正确」）",
			schema = @Schema(type = "string"), example = "1764518400")
	@Parameter(in = ParameterIn.QUERY, name = "update_end", required = false,
			description = "更新时间上界（独立生效 → updated ≤；校验同 update_start）",
			schema = @Schema(type = "string"), example = "1764806400")
	@Activated(routeAlias = "promotions.article.list")
	@GetMapping(value = "/activearticle/list", name = "活动文章列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getActiveArticleList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "page_size", required = false) String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(value = "article_title", required = false) String articleTitle,
			@Parameter(hidden = true) @RequestParam(value = "article_subtitle", required = false) String articleSubtitle,
			@Parameter(hidden = true) @RequestParam(value = "article_content", required = false) String articleContent,
			@Parameter(hidden = true) @RequestParam(value = "update_start", required = false) String updateStart,
			@Parameter(hidden = true) @RequestParam(value = "update_end", required = false) String updateEnd) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		Map<String, Object> data =
				activeArticlesService.getActiveArticleList(
						companyId,
						pageRaw,
						pageSizeRaw,
						articleTitle,
						articleSubtitle,
						articleContent,
						updateStart,
						updateEnd,
						locale);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "活动文章详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：id（前导整数解析须从句首匹配；解析为 0 → 空结果，不报错）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态："
							+ "查有（company_id+id+is_delete=false）→ 对象恒 12 键；**id 非法/查无/已删 → 空数组 []**。"
							+ "副作用：无（只读）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.article.detail) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.article.detail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data 查有为对象（恒 12 键），id 非法/查无/已删为 []。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。本方法自身无 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsActiveArticleDetailSuccessEnvelopeDoc.class,
													PromotionsActiveArticleDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查有（data 对象恒 12 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,"
															+ "\"article_title\":\"双12活动攻略\",\"article_subtitle\":\"\","
															+ "\"article_content\":\"<p>活动详情</p>\",\"article_cover\":\"https://example.com/cover.png\","
															+ "\"directional_url\":\"https://example.com/act\",\"is_show\":true,\"is_delete\":false,"
															+ "\"sort\":0,\"created\":1764806400,\"updated\":1764806400}}"),
									@ExampleObject(
											name = "success-not-found",
											summary = "id 非法/查无/已删（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.article.detail】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 查询异常未捕获也走此形态。",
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
			description = "文章 ID（前导整数解析须从句首匹配；解析为 0/查无/已删 → 成功 data=[]，不报错）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.article.detail")
	@GetMapping(value = "/activearticle/{id}", name = "活动文章详情")
	public ResponseEntity<ApiResult<Object>> getActiveArticleDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Optional<Map<String, Object>> row = activeArticlesService.getActiveArticleDetail(companyId, id);
		if (row.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}
		return ResponseEntity.ok(ApiResult.ok(row.get()));
	}

	@Operation(
			summary = "活动文章更新",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：@FlexibleBody Map **required=true**（空 body → 422「请求体不能为空」）；**query 首个非空白值先取，body 同名键覆盖**；company_id 由 JWT 强制覆盖。"
							+ "id **必填正整数**（宽松解析，缺失/非数字/≤0 → 422「请选择文章」）；核心字段校验与保存一致（标题 ≤200 码点、内容/封面/跳转链接必填、is_show/sort 非数字 → 422）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 success（Boolean）："
							+ "**UPDATE 0 行（查无/跨公司）→ success=false，仍 HTTP 200 成功信封**，不校验存在性。"
							+ "副作用：UPDATE promotions_active_articles SET 全字段 + **is_delete=false（更新即恢复软删）** WHERE company_id+id"
							+ "（**不更新 updated 列**）；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(promotions.article.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.article.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "活动文章更新请求体（id + 保存全量键；query 同名键被 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsActiveArticleUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"id\":1,\"article_title\":\"双12活动攻略(改)\",\"article_content\":\"<p>新详情</p>\","
																	+ "\"article_cover\":\"https://example.com/cover2.png\","
																	+ "\"directional_url\":\"https://example.com/act2\",\"is_show\":1,\"sort\":5}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 success（true 有影响行 / **false 更新 0 行仍 200**）。"
								+ "业务失败：data.status_code=422（请求体不能为空 / 请选择文章 / 标题・内容・封面・跳转链接必填文案 / 排序格式不正确）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsActiveArticleUpdateSuccessEnvelopeDoc.class,
													PromotionsActiveArticleUpdateBizFailEnvelopeDoc.class,
													PromotionsActiveArticleUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（success=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":true}}"),
									@ExampleObject(
											name = "success-noop",
											summary = "更新 0 行（success=false，仍 200）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":false}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择文章\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.article.update】\","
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
	@Activated(routeAlias = "promotions.article.update")
	@PutMapping(value = "/activearticle", name = "活动文章更新")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateActiveArticle(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		Map<String, Object> result = activeArticlesService.updateActiveArticle(merged, locale);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "活动文章删除",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 path：id（前导整数解析，须从句首匹配 ^[-+]?\\d+；≤0/不匹配 → 422「请选择文章」，本地化）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 success（Boolean）："
							+ "**软删 0 行（查无/已删/跨公司）→ success=false，仍 HTTP 200**。"
							+ "副作用：UPDATE promotions_active_articles SET is_delete=true WHERE company_id+id+is_delete=false（软删）；"
							+ "@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(promotions.article.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.article.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 success（true 有影响行 / **false 0 行仍 200**）。"
								+ "参数失败：data.status_code=422「请选择文章」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsActiveArticleDeleteSuccessEnvelopeDoc.class,
													PromotionsActiveArticleDeleteBizFailEnvelopeDoc.class,
													PromotionsActiveArticleDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（success=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":true}}"),
									@ExampleObject(
											name = "success-noop",
											summary = "软删 0 行（success=false，仍 200）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":false}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "路径 id 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择文章\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.article.delete】\","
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
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "文章 ID（前导整数解析须从句首匹配；≤0/不匹配 → 嵌入 422「请选择文章」；允许 1abc 形式取前导 1）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.article.delete")
	@DeleteMapping(value = "/activearticle/{id}", name = "活动文章删除")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteActiveArticle(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		Map<String, Object> result = activeArticlesService.deleteActiveArticle(companyId, id, locale);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "直播回放列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 6 query：wxapp_id/template_name **二选一必填**（均空白 → 422「获取列表出错.」；wxapp_id 优先；"
							+ "template_name → 查 wechat_weapp（company+template_name+未删）取 appid，查无 → 422「未绑定小程序,稍后配置」）；"
							+ "page **必填 ≥1 整数**、pageSize **必填 1-10 整数**（缺失/非整数/越界 → 同 422 文案，fieldErrors 不外露）；"
							+ "action（get_replay → 取回放 live_replay；其余 → 直播间 room_info + live_time_text 计算）；"
							+ "roomid（仅 get_replay 时随请求传 room_id，**须可 Long.parseLong**）。"
							+ "**实时调用微信 wxa/business/getliveinfo**（start=(page-1)*pageSize、limit=pageSize）；errcode≠0 → 422 errmsg 透传。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 **list（前）/total_count（后，微信 total）**；"
							+ "行=微信对象逐键透传（固定可证键 live_status/start_time/end_time + room_info 分支 live_time_text：103 已结束按时长分级文本，其余 \"\"）。"
							+ "副作用：无本地库写（只读 weapp + 微信 HTTP）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.liverooms) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.liverooms")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 list/total_count（微信透传）。"
								+ "业务/参数失败：data.status_code=422（获取列表出错. / 未绑定小程序,稍后配置 / 微信 errmsg / 微信接口返回无法解析）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsLiveRoomListSuccessEnvelopeDoc.class,
													PromotionsLiveRoomListBizFailEnvelopeDoc.class,
													PromotionsLiveRoomListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "直播间列表（仅示意本服务读写键；其余键为微信 getliveinfo 透传）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"live_status\":103,"
															+ "\"start_time\":1764806400,\"end_time\":1764813600,\"live_time_text\":\"2小时00分00秒\"}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-replay",
											summary = "action=get_replay（live_replay 透传，无 live_time_text）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"start_time\":1764806400,"
															+ "\"end_time\":1764813600}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "微信返回空/非数组（list []、total_count 0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "wxapp_id/template_name 均缺失或分页非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取列表出错.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "模板未绑定小程序（嵌入 422，硬编码）",
											value = "{\"data\":{\"message\":\"未绑定小程序,稍后配置\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-wx-err",
											summary = "微信 errcode≠0（errmsg 透传，嵌入 422）",
											value = "{\"data\":{\"message\":\"invalid appid\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.liverooms】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "template_name",
			description = "小程序模板名（与 wxapp_id **二选一必填**；wxapp_id 空白时按 company+template_name 查 wechat_weapp 取 appid；查无 → 422「未绑定小程序,稍后配置」）",
			schema = @Schema(type = "string"), example = "yykweishop")
	@Parameter(in = ParameterIn.QUERY, name = "wxapp_id",
			description = "小程序 authorizer appid（与 template_name 二选一；**非空白优先直接使用**）",
			schema = @Schema(type = "string"), example = "wxabcdef1234")
	@Parameter(in = ParameterIn.QUERY, name = "page", required = true,
			description = "页码（**必填 ≥1 整数**；缺失/非整数/＜1 → 嵌入 422「获取列表出错.」；start=(page-1)*pageSize）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
			description = "每页条数（**必填 1-10 整数**；缺失/非整数/＜1/＞10 → 同 422 文案）",
			schema = @Schema(type = "string"), example = "10")
	@Parameter(in = ParameterIn.QUERY, name = "roomid",
			description = "直播间 ID（仅 action=get_replay 时生效并传微信 room_id；**须可解析为 Long**，否则 NumberFormatException → 500）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "action",
			description = "get_replay → 回放列表（live_replay 透传，无 live_time_text）；其余/缺省 → 直播间列表（room_info + live_time_text）",
			schema = @Schema(type = "string", allowableValues = {"get_replay"}), example = "get_replay")
	@Activated(routeAlias = "promotions.liverooms")
	@GetMapping(value = "/liverooms", name = "直播回放列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getLiveRooms(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "template_name", required = false) String templateName,
			@Parameter(hidden = true) @RequestParam(value = "wxapp_id", required = false) String wxappId,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSize,
			@Parameter(hidden = true) @RequestParam(value = "roomid", required = false) String roomid,
			@Parameter(hidden = true) @RequestParam(value = "action", required = false) String action) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Locale locale =
				Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		Map<String, Object> data =
				liveRoomListService.getLiveRooms(
						companyId, templateName, wxappId, page, pageSize, roomid, action, locale);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
