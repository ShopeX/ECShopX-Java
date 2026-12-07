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
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.promotions.domain.turntable.TurntableErrorCodes;
import cn.shopex.ecshopx.promotions.domain.turntable.TurntableErrorMessages;
import cn.shopex.ecshopx.promotions.service.TurntableFrontDrawResultService;
import cn.shopex.ecshopx.promotions.service.TurntableFrontJoinTurntableService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontLuckyDrawDataBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontLuckyDrawDataParamFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontLuckyDrawDataSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontLuckyDrawLogParamFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontLuckyDrawLogSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontTurntableJoinBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontTurntableJoinBodyDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontTurntableJoinParamFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontTurntableJoinSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontTurntableResultParamFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.TurntableFrontLuckyDrawActInfoService;
import cn.shopex.ecshopx.promotions.service.TurntableFrontLuckyDrawLogService;
import cn.shopex.ecshopx.common.exception.BadRequestException;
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
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-大转盘", description = "H5/wxapp 大转盘活动数据、配置与抽奖记录")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("promotionsFrontV1Turntable")
@RequestMapping("/api/v1/h5app/wxapp")
public class TurntableController {

	private final TurntableFrontLuckyDrawActInfoService turntableFrontLuckyDrawActInfoService;
	private final TurntableFrontLuckyDrawLogService turntableFrontLuckyDrawLogService;
	private final TurntableFrontJoinTurntableService turntableFrontJoinTurntableService;
	private final TurntableFrontDrawResultService turntableFrontDrawResultService;
	private final LangueProperties langueProperties;
	private final MessageSource messageSource;

	public TurntableController(
			TurntableFrontLuckyDrawActInfoService turntableFrontLuckyDrawActInfoService,
			TurntableFrontLuckyDrawLogService turntableFrontLuckyDrawLogService,
			TurntableFrontJoinTurntableService turntableFrontJoinTurntableService,
			TurntableFrontDrawResultService turntableFrontDrawResultService,
			LangueProperties langueProperties,
			MessageSource messageSource) {
		this.turntableFrontLuckyDrawActInfoService = turntableFrontLuckyDrawActInfoService;
		this.turntableFrontLuckyDrawLogService = turntableFrontLuckyDrawLogService;
		this.turntableFrontJoinTurntableService = turntableFrontJoinTurntableService;
		this.turntableFrontDrawResultService = turntableFrontDrawResultService;
		this.langueProperties = langueProperties;
		this.messageSource = messageSource;
	}

	@Operation(
			summary = "获取大转盘配置",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "**方法无参数、无方法体逻辑**：历史「获取大转盘配置」的兼容占位实现，"
							+ "**不读 query/body、不解析 company_id/user_id、不查库、不调第三方**，恒返回 **HTTP 200 空响应体**。"
							+ "**无 ApiResult 包装、无 produces 声明**（返回 ResponseEntity<Void>）。无业务失败分支。"
							+ "真实活动配置请用 GET /promotion/getLuckyDrawData。",
			operationId = "h5app.wxapp.promotion.turntableconfig")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，**空响应体**（占位实现，无 JSON 内容）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（JWT 缺失/非法）→ "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；**方法体自身不抛 401**。",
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
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}")))
	})
	@GetMapping(value = "/promotion/turntableconfig", name = "获取大转盘配置")
	public ResponseEntity<Void> getTurntableConfig() {
		return ResponseEntity.ok().build();
	}

	@Operation(
			summary = "获取大转盘活动数据",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth 覆盖类级 @FrontAuth**（security=[]；匿名可访问）。"
							+ "**company_id 取自 claims.company_id，≤0 时回退积分账户 point_member.company_id**；仍 ≤0 → 嵌入 422。"
							+ "**不校验 claims.user_id**（匿名 userId=0 时 user_info 为 []）。无 body。"
							+ "**id 必填语义**：缺失/空白/字面 \"0\" → 嵌入 **400**「错误，活动id必传」；非 long → 嵌入 400「活动ID格式错误」；"
							+ "按 id+company_id 查无活动 → 嵌入 422「错误，活动不存在或id错误」。"
							+ "data 恒 18 键：status=notstart/online/expire；**limit=0 表示不限**（remain_* 为 null、limit_*_unlimited=true）；"
							+ "剩余次数按 turntable_log 有效记录统计（当日按公司业务时区自然日）；"
							+ "**prize_data 已脱敏**（剔除 probability/prize_probability/dailyStock/daily_stock/stock，snake_case 与 camelCase 别名成对输出）；"
							+ "activity_name/intro 按请求语言多语言覆盖；**user_info 在无积分账户时为空数组 []**。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.promotion.getLuckyDrawData",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "id", required = true,
						description = "大转盘活动 ID（**必填语义**；缺失/空白/\"0\" → 嵌入 400「错误，活动id必传」；非 long → 400「活动ID格式错误」）",
						example = "12", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 18 键。失败同 200：{data:{message,status_code}} —— "
								+ "400（错误，活动id必传 / 活动ID格式错误）、422（错误，活动不存在或id错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontLuckyDrawDataSuccessEnvelopeDoc.class,
									PromotionsFrontLuckyDrawDataParamFailEnvelopeDoc.class,
									PromotionsFrontLuckyDrawDataBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":12,\"company_id\":38,"
															+ "\"begin_time\":1765296000,\"end_time\":1765555200,\"cost_value\":10,"
															+ "\"activity_type\":\"wheel\",\"activity_name\":\"双十一大转盘\","
															+ "\"activity_template_config\":\"{}\",\"intro\":\"每人每天 3 次\","
															+ "\"limit_total\":0,\"limit_day\":3,\"status\":\"online\","
															+ "\"remain_total\":null,\"remain_day\":2,\"limit_total_unlimited\":true,"
															+ "\"limit_day_unlimited\":false,\"prize_data\":[{\"prize_id\":\"1\","
															+ "\"prizeId\":\"1\",\"sort\":1,\"sector_index\":0,\"name\":\"10 积分\","
															+ "\"prize_title\":\"10 积分\",\"type\":\"point\",\"prize_type\":\"point\","
															+ "\"value\":10,\"prize_value\":10,\"backgroundColor\":\"#FFCC00\"}],"
															+ "\"user_info\":{\"user_id\":102,\"company_id\":38,\"point\":1000}}}"),
									@ExampleObject(
											name = "success-anonymous",
											summary = "匿名/无积分账户（user_info 为空数组）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":12,\"company_id\":38,"
															+ "\"begin_time\":1765296000,\"end_time\":1765555200,\"cost_value\":10,"
															+ "\"activity_type\":\"wheel\",\"activity_name\":\"双十一大转盘\","
															+ "\"activity_template_config\":null,\"intro\":null,"
															+ "\"limit_total\":0,\"limit_day\":0,\"status\":\"online\","
															+ "\"remain_total\":null,\"remain_day\":null,\"limit_total_unlimited\":true,"
															+ "\"limit_day_unlimited\":true,\"prize_data\":[],\"user_info\":[]}}"),
									@ExampleObject(
											name = "fail-id-required",
											summary = "id 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"错误，活动id必传\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "活动不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"错误，活动不存在或id错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuthInterceptor 公司解析链全失败直写 → 类级 unauthorized=true → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；**方法体自身不抛 401**。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontNoAuth
	@GetMapping(path = "/promotion/getLuckyDrawData", name = "获取大转盘活动数据", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getLuckyDrawData(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "id", required = false) String id) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parseAuthUserIdFromClaims(claims);
		long companyId = parseCompanyIdFromClaims(claims);
		String langTag = RequestLangTag.current(langueProperties);
		if (!StringUtils.hasText(langTag)) {
			langTag = "zh-CN";
		}
		return ResponseEntity.ok(
				ApiResult.ok(
						turntableFrontLuckyDrawActInfoService.getLuckyDrawActInfo(
								userId, companyId, id, langTag)));
	}

	@Operation(
			summary = "获取大转盘活动数据（promotiontest）",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth 覆盖类级 @FrontAuth**（security=[]；匿名可访问）。"
							+ "**与 GET /promotion/getLuckyDrawData 完全同一实现**（同 service、同入参、同响应），"
							+ "仅路径前缀为 promotiontest，供旧客户端兼容。"
							+ "**company_id 取自 claims.company_id，≤0 时回退积分账户 point_member.company_id**"
							+ "（该回退查询只按 user_id，不带公司条件）；仍 ≤0 → 嵌入 422「错误，活动不存在或id错误」。"
							+ "**不校验 claims.user_id**（匿名 userId=0 时 user_info 为 []）。无 body。"
							+ "**id 必填语义**：缺失/空白/字面 \"0\" → 嵌入 **400**「错误，活动id必传」；非 long → 嵌入 400「活动ID格式错误」；"
							+ "按 id+company_id 查无活动 → 嵌入 422「错误，活动不存在或id错误」。"
							+ "data 恒 18 键：status=notstart/online/expire；**limit=0 表示不限**（remain_* 为 null、limit_*_unlimited=true）；"
							+ "剩余次数按 turntable_log 有效记录统计（当日按公司业务时区自然日）；"
							+ "**prize_data 已脱敏**（剔除 probability/prize_probability/dailyStock/daily_stock/stock，snake_case 与 camelCase 别名成对输出）；"
							+ "activity_name/intro 按请求语言多语言覆盖；**user_info 在无积分账户时为空数组 []**。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.promotiontest.turntableconfig",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "id", required = true,
						description = "大转盘活动 ID（**必填语义**；缺失/空白/\"0\" → 嵌入 400「错误，活动id必传」；非 long → 400「活动ID格式错误」）",
						example = "12", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 18 键（与 /promotion/getLuckyDrawData 同构）。"
								+ "失败同 200：{data:{message,status_code}} —— "
								+ "400（错误，活动id必传 / 活动ID格式错误）、422（错误，活动不存在或id错误〔含公司解析失败〕）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontLuckyDrawDataSuccessEnvelopeDoc.class,
									PromotionsFrontLuckyDrawDataParamFailEnvelopeDoc.class,
									PromotionsFrontLuckyDrawDataBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":12,\"company_id\":38,"
															+ "\"begin_time\":1765296000,\"end_time\":1765555200,\"cost_value\":10,"
															+ "\"activity_type\":\"wheel\",\"activity_name\":\"双十一大转盘\","
															+ "\"activity_template_config\":\"{}\",\"intro\":\"每人每天 3 次\","
															+ "\"limit_total\":0,\"limit_day\":3,\"status\":\"online\","
															+ "\"remain_total\":null,\"remain_day\":2,\"limit_total_unlimited\":true,"
															+ "\"limit_day_unlimited\":false,\"prize_data\":[{\"prize_id\":\"1\","
															+ "\"prizeId\":\"1\",\"sort\":1,\"sector_index\":0,\"name\":\"10 积分\","
															+ "\"prize_title\":\"10 积分\",\"type\":\"point\",\"prize_type\":\"point\","
															+ "\"value\":10,\"prize_value\":10,\"backgroundColor\":\"#FFCC00\"}],"
															+ "\"user_info\":{\"user_id\":102,\"company_id\":38,\"point\":1000}}}"),
									@ExampleObject(
											name = "success-anonymous",
											summary = "匿名/无积分账户（user_info 为空数组）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":12,\"company_id\":38,"
															+ "\"begin_time\":1765296000,\"end_time\":1765555200,\"cost_value\":10,"
															+ "\"activity_type\":\"wheel\",\"activity_name\":\"双十一大转盘\","
															+ "\"activity_template_config\":null,\"intro\":null,"
															+ "\"limit_total\":0,\"limit_day\":0,\"status\":\"online\","
															+ "\"remain_total\":null,\"remain_day\":null,\"limit_total_unlimited\":true,"
															+ "\"limit_day_unlimited\":true,\"prize_data\":[],\"user_info\":[]}}"),
									@ExampleObject(
											name = "fail-id-required",
											summary = "id 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"错误，活动id必传\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "活动不存在或公司解析失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"错误，活动不存在或id错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuthInterceptor 公司解析链全失败直写 → 类级 unauthorized=true → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；**方法体自身不抛 401**。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontNoAuth
	@GetMapping(
			path = "/promotiontest/turntableconfig",
			name = "获取大转盘活动数据（promotiontest）",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getLuckyDrawActInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "id", required = false) String id) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parseAuthUserIdFromClaims(claims);
		long companyId = parseCompanyIdFromClaims(claims);
		String langTag = RequestLangTag.current(langueProperties);
		if (!StringUtils.hasText(langTag)) {
			langTag = "zh-CN";
		}
		return ResponseEntity.ok(
				ApiResult.ok(
						turntableFrontLuckyDrawActInfoService.getLuckyDrawActInfo(
								userId, companyId, id, langTag)));
	}

	@SuppressWarnings("unused")
	@Operation(
			summary = "获取大转盘抽奖记录",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims.user_id 缺失/非正 → 真实 401（固定英文文案）。无 body。"
							+ "**id 必填**，且**同文案分两种嵌入码**：null/空白/字面 \"0\" → 嵌入 **422**「错误，活动id必传」；"
							+ "非 long → 嵌入 **400**「活动ID格式错误」；可解析但 ≤0（负数）→ 嵌入 **400**「错误，活动id必传」。"
							+ "**page 与 page_size 被声明但完全忽略**（服务签名只接收 userId 与 id）——**结果不分页**。"
							+ "查询 turntable_log：user_id + act_id，**status 仅 SUCCESS / GRANT_FAILED**（不含 PROCESSING / COST_FAILED），"
							+ "**ORDER BY id ASC**。"
							+ "**data 直接是行数组**（无 total_count/list 包裹；无记录 → []），行恒 13 键，奖项四键均为字符串。副作用：无（只读）。",
			operationId = "h5app.wxapp.promotion.getLuckyDrawLog",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "id", required = true,
						description = "大转盘活动 ID（**必填**；缺失/空白/\"0\" → 嵌入 422；非 long 或 ≤0 → 嵌入 400）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（**声明但被忽略**：服务不接收，结果不分页）",
						schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_size", required = false,
						description = "每页条数（**声明但被忽略**：服务不接收，结果不分页）",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult **data 直接为行数组**（13 键，id ASC，不分页；无记录 → []）。"
								+ "参数失败同 200：{data:{message,status_code}} —— 422（错误，活动id必传〔缺失/空白/\"0\"〕）、"
								+ "400（活动ID格式错误 / 错误，活动id必传〔负数〕）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontLuckyDrawLogSuccessEnvelopeDoc.class,
									PromotionsFrontLuckyDrawLogParamFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{"
															+ "\"id\":9001,\"company_id\":38,\"user_id\":102,\"prize_title\":\"10 积分\","
															+ "\"prize_type\":\"point\",\"prize_value\":\"10\",\"prize_id\":\"1\","
															+ "\"status\":\"SUCCESS\",\"request_id\":\"req-20261207-0001\","
															+ "\"sector_index\":0,\"created\":1765123200,\"updated\":1765123200,\"act_id\":12}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无记录",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-id-required-422",
											summary = "id 缺失/空白/\"0\"（嵌入 422）",
											value = "{\"data\":{\"message\":\"错误，活动id必传\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id-format-400",
											summary = "id 非 long（嵌入 400）",
											value = "{\"data\":{\"message\":\"活动ID格式错误\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 claims.user_id 缺失/非正 → "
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
	@GetMapping(value = "/promotion/getLuckyDrawLog", name = "获取大转盘抽奖记录", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getTurnLog(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "id", required = false) String id,
			@RequestParam(value = "page", required = false) String page,
			@RequestParam(value = "page_size", required = false) String pageSize) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parseAuthUserIdFromClaims(claims);
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		return ResponseEntity.ok(ApiResult.ok(turntableFrontLuckyDrawLogService.getTurnLog(userId, id)));
	}

	/** 新客户端：POST body activity_id + requestId */
	@Operation(
			summary = "参与大转盘",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "**claims.user_id 或 claims.company_id 缺失/非正 → 真实 401**（固定英文文案）。"
							+ "**双通道**：@FlexibleBody(required=false) Map —— JSON / form-urlencoded / multipart 均可；"
							+ "合并顺序为「全部非空白 query 参数 → putAll(body)」，**body 覆盖同名 query**。"
							+ "**required=false**：空体或非法 JSON 都解析为 null，**不报「请求体不能为空」**，此时完全依赖 query。"
							+ "**只读 4 个键**：activity_id（优先）→ id；requestId（优先）→ request_id；"
							+ "别名仅在优先键**不存在或为 null**时取用。"
							+ "**requestId 必填**：空白 → 嵌入 400「requestId 缺失或格式不正确」；trim 后长度 >64 同样 400。"
							+ "**活动 ID 必填**：缺失/空白/非 long → 嵌入 **400**「错误，活动不存在或id错误」；"
							+ "按 id+company_id 查无 → 嵌入 **422**（同文案不同码）；activity_type 非 wheel → 嵌入 400。"
							+ "其余嵌入 400：抽奖活动已结束 / 抽奖活动未开始 / 已达到活动抽奖次数上限 / 已达到每日抽奖次数上限 / "
							+ "用户积分不足 / 积分扣减失败，请稍后重试；嵌入 422：奖项数据格式错误。"
							+ "**幂等**：同 (company_id,user_id,act_id,requestId) 已有记录 → 直接回放，"
							+ "**不再校验活动状态/次数/积分**（活动已结束也能回放旧结果）；插入撞唯一键同样回放。"
							+ "**data 两种形态**：终态 10 固定键（activityId/recordId/requestId/status/prizeId/sectorIndex/"
							+ "prizeType/prizeTitle/costPoints/isWin）+ 条件 remainPoints（有积分账户）+ 条件 messageCode（error_code 非空）；"
							+ "**status=PROCESSING 时只有 4 键**（activityId/recordId/requestId/status），须用 requestId 调抽奖结果查询续查。"
							+ "券/券包不可发放或当日库存耗尽会**降级为谢谢惠顾**（sectorIndex 改为 thanks 扇区，isWin=false）。"
							+ "**副作用**：写 turntable_log 并分步推进；CAS 预占次数表 turntable_user_count / "
							+ "turntable_user_day_count（失败回滚）；预占奖项当日库存（失败回滚）；**扣减积分**；"
							+ "中奖发奖（加积分 / 发优惠券 / 发券包，均为本地服务调用）。",
			operationId = "h5app.wxapp.promotion.turntable.post",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description =
									"抽奖入参（activity_id/id + requestId/request_id；JSON / form / multipart 均可，"
											+ "**同名 query 等价但 body 优先**；空体时全部走 query）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsFrontTurntableJoinBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-primary",
														summary = "优先键",
														value = "{\"activity_id\":12,\"requestId\":\"req-20261207-0001\"}"),
												@ExampleObject(
														name = "body-alias",
														summary = "别名键（activity_id/requestId 缺省时生效）",
														value = "{\"id\":\"12\",\"request_id\":\"req-20261207-0002\"}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "activity_id", required = false,
						description = "活动 ID 的等价 query 通道（**body 同名键优先**）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "id", required = false,
						description = "活动 ID 别名的等价 query 通道（activity_id 不存在或为 null 时才取用）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "requestId", required = false,
						description = "幂等请求号的等价 query 通道（**body 同名键优先**；两处都没有 → 嵌入 400）",
						example = "req-20261207-0001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "request_id", required = false,
						description = "幂等请求号别名的等价 query 通道（requestId 不存在或为 null 时才取用）",
						example = "req-20261207-0001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 终态 10–12 键或在途 4 键。"
								+ "失败同 200：{data:{message,status_code}} —— "
								+ "400（requestId 缺失或格式不正确 / 错误，活动不存在或id错误〔非 long、非 wheel〕/ 抽奖活动已结束 / "
								+ "抽奖活动未开始 / 已达到活动抽奖次数上限 / 已达到每日抽奖次数上限 / 用户积分不足 / 积分扣减失败，请稍后重试）、"
								+ "422（错误，活动不存在或id错误〔查无〕/ 奖项数据格式错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontTurntableJoinSuccessEnvelopeDoc.class,
									PromotionsFrontTurntableJoinParamFailEnvelopeDoc.class,
									PromotionsFrontTurntableJoinBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-win",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activityId\":12,"
															+ "\"recordId\":9001,\"requestId\":\"req-20261207-0001\","
															+ "\"status\":\"SUCCESS\",\"prizeId\":\"1\",\"sectorIndex\":0,"
															+ "\"prizeType\":\"points\",\"prizeTitle\":\"10 积分\","
															+ "\"costPoints\":10,\"remainPoints\":1000,\"isWin\":true}}"),
									@ExampleObject(
											name = "success-thanks",
											summary = "谢谢惠顾（或券不可发放/库存耗尽降级）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activityId\":12,"
															+ "\"recordId\":9002,\"requestId\":\"req-20261207-0002\","
															+ "\"status\":\"SUCCESS\",\"prizeId\":\"6\",\"sectorIndex\":5,"
															+ "\"prizeType\":\"thanks\",\"prizeTitle\":\"谢谢惠顾\","
															+ "\"costPoints\":10,\"remainPoints\":990,\"isWin\":false}}"),
									@ExampleObject(
											name = "success-idempotent-replay",
											summary = "同 requestId 重复提交：回放首次记录，不再扣次数/积分",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activityId\":12,"
															+ "\"recordId\":9001,\"requestId\":\"req-20261207-0001\","
															+ "\"status\":\"SUCCESS\",\"prizeId\":\"1\",\"sectorIndex\":0,"
															+ "\"prizeType\":\"points\",\"prizeTitle\":\"10 积分\","
															+ "\"costPoints\":10,\"remainPoints\":1000,\"isWin\":true}}"),
									@ExampleObject(
											name = "success-processing",
											summary = "在途（发奖结果 UNKNOWN）：data 只有 4 键",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activityId\":12,"
															+ "\"recordId\":9004,\"requestId\":\"req-20261207-0004\","
															+ "\"status\":\"PROCESSING\"}}"),
									@ExampleObject(
											name = "fail-request-id",
											summary = "body 与 query 都无 requestId（嵌入 400）",
											value = "{\"data\":{\"message\":\"requestId 缺失或格式不正确\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-daily-limit",
											summary = "每日次数上限（嵌入 400）",
											value = "{\"data\":{\"message\":\"已达到每日抽奖次数上限\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activity-not-found",
											summary = "活动查无（嵌入 422，与 400 同文案）",
											value = "{\"data\":{\"message\":\"错误，活动不存在或id错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（JWT 缺失/非法），或 claims.user_id / claims.company_id 缺失/非正 → "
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
	@PostMapping(value = "/promotion/turntable", name = "参与大转盘", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> joinTurntablePost(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parseAuthUserIdFromClaims(claims);
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		long companyId = parseCompanyIdFromClaims(claims);
		if (companyId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		Map<String, Object> merged = mergeQueryAndBody(request, body);
		Object actRaw = firstPresent(merged, "activity_id", "id");
		Object reqRaw = firstPresent(merged, "requestId", "request_id");
		if (reqRaw == null || !StringUtils.hasText(String.valueOf(reqRaw).trim())) {
			throw new BadRequestException(
					TurntableErrorMessages.message(
							messageSource,
							TurntableErrorCodes.REQUEST_ID_INVALID,
							resolveLocale(request)));
		}
		String langTag = RequestLangTag.current(langueProperties);
		Locale locale =
				StringUtils.hasText(langTag) ? Locale.forLanguageTag(langTag.trim()) : Locale.forLanguageTag("zh-CN");
		return ResponseEntity.ok(
				ApiResult.ok(
						turntableFrontJoinTurntableService.joinTurntable(
								userId,
								companyId,
								actRaw == null ? null : String.valueOf(actRaw),
								String.valueOf(reqRaw),
								locale)));
	}

	/** 旧 GET 短期兼容：必须带 requestId，禁止服务端生成以免重试连抽。 */
	@Operation(
			summary = "参与大转盘(兼容)",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "**claims.user_id 或 claims.company_id 缺失/非正 → 真实 401**（固定英文文案）。无 body。"
							+ "**旧 GET 兼容入口，与 POST /promotion/turntable 同一服务**；"
							+ "**只读 query activity_id / requestId**（不认 id / request_id 别名，那是 POST 分支的合并逻辑）。"
							+ "**requestId 必填**：空白 → 嵌入 400「requestId 缺失或格式不正确」；trim 后长度 >64 同样 400。"
							+ "**activity_id 必填**：缺失/空白/非 long → 嵌入 **400**「错误，活动不存在或id错误」；"
							+ "按 id+company_id 查无 → 嵌入 **422**（同文案不同码）；activity_type 非 wheel → 嵌入 400。"
							+ "其余嵌入 400：抽奖活动已结束 / 抽奖活动未开始 / 已达到活动抽奖次数上限 / 已达到每日抽奖次数上限 / "
							+ "用户积分不足 / 积分扣减失败，请稍后重试；嵌入 422：奖项数据格式错误。"
							+ "**幂等**：同 (company_id,user_id,act_id,requestId) 已有记录 → 直接回放，"
							+ "**不再校验活动状态/次数/积分**（活动已结束也能回放旧结果）；插入撞唯一键同样回放。"
							+ "**data 两种形态**：终态 10 固定键（activityId/recordId/requestId/status/prizeId/sectorIndex/"
							+ "prizeType/prizeTitle/costPoints/isWin）+ 条件 remainPoints（有积分账户）+ 条件 messageCode（error_code 非空）；"
							+ "**status=PROCESSING 时只有 4 键**（activityId/recordId/requestId/status），须用 requestId 调抽奖结果查询续查。"
							+ "券/券包不可发放或当日库存耗尽会**降级为谢谢惠顾**（sectorIndex 改为 thanks 扇区，isWin=false）。"
							+ "**副作用（GET 但有写）**：写 turntable_log 并分步推进；CAS 预占次数表 turntable_user_count / "
							+ "turntable_user_day_count（失败回滚）；预占奖项当日库存（失败回滚）；**扣减积分**；"
							+ "中奖发奖（加积分 / 发优惠券 / 发券包，均为本地服务调用）。",
			operationId = "h5app.wxapp.promotion.turntable.get",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "activity_id", required = true,
						description = "大转盘活动 ID（**必填语义**；缺失/空白/非 long → 嵌入 400「错误，活动不存在或id错误」；查无 → 嵌入 422 同文案）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "requestId", required = true,
						description = "幂等请求号（**必填**；空白或 trim 后 >64 字符 → 嵌入 400「requestId 缺失或格式不正确」；"
								+ "同 requestId 重复调用回放首次结果，**不会连抽**）",
						example = "req-20261207-0001", schema = @Schema(type = "string", maxLength = 64))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 终态 10–12 键或在途 4 键。"
								+ "失败同 200：{data:{message,status_code}} —— "
								+ "400（requestId 缺失或格式不正确 / 错误，活动不存在或id错误〔非 long、非 wheel〕/ 抽奖活动已结束 / "
								+ "抽奖活动未开始 / 已达到活动抽奖次数上限 / 已达到每日抽奖次数上限 / 用户积分不足 / 积分扣减失败，请稍后重试）、"
								+ "422（错误，活动不存在或id错误〔查无〕/ 奖项数据格式错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontTurntableJoinSuccessEnvelopeDoc.class,
									PromotionsFrontTurntableJoinParamFailEnvelopeDoc.class,
									PromotionsFrontTurntableJoinBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-win",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activityId\":12,"
															+ "\"recordId\":9001,\"requestId\":\"req-20261207-0001\","
															+ "\"status\":\"SUCCESS\",\"prizeId\":\"1\",\"sectorIndex\":0,"
															+ "\"prizeType\":\"points\",\"prizeTitle\":\"10 积分\","
															+ "\"costPoints\":10,\"remainPoints\":1000,\"isWin\":true}}"),
									@ExampleObject(
											name = "success-thanks",
											summary = "谢谢惠顾（或券不可发放/库存耗尽降级）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activityId\":12,"
															+ "\"recordId\":9002,\"requestId\":\"req-20261207-0002\","
															+ "\"status\":\"SUCCESS\",\"prizeId\":\"6\",\"sectorIndex\":5,"
															+ "\"prizeType\":\"thanks\",\"prizeTitle\":\"谢谢惠顾\","
															+ "\"costPoints\":10,\"remainPoints\":990,\"isWin\":false}}"),
									@ExampleObject(
											name = "success-grant-failed",
											summary = "发奖失败（终态 GRANT_FAILED，带 messageCode）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activityId\":12,"
															+ "\"recordId\":9003,\"requestId\":\"req-20261207-0003\","
															+ "\"status\":\"GRANT_FAILED\",\"prizeId\":\"2\",\"sectorIndex\":1,"
															+ "\"prizeType\":\"coupon\",\"prizeTitle\":\"满 100 减 10\","
															+ "\"costPoints\":10,\"remainPoints\":980,\"isWin\":false,"
															+ "\"messageCode\":\"LUCKY_DRAW_GRANT_FAILED\"}}"),
									@ExampleObject(
											name = "success-processing",
											summary = "在途（发奖结果 UNKNOWN）：data 只有 4 键",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activityId\":12,"
															+ "\"recordId\":9004,\"requestId\":\"req-20261207-0004\","
															+ "\"status\":\"PROCESSING\"}}"),
									@ExampleObject(
											name = "fail-request-id",
											summary = "requestId 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"requestId 缺失或格式不正确\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-point-not-enough",
											summary = "积分不足（嵌入 400）",
											value = "{\"data\":{\"message\":\"用户积分不足\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activity-not-found",
											summary = "活动查无（嵌入 422，与 400 同文案）",
											value = "{\"data\":{\"message\":\"错误，活动不存在或id错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（JWT 缺失/非法），或 claims.user_id / claims.company_id 缺失/非正 → "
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
	@GetMapping(value = "/promotion/turntable", name = "参与大转盘(兼容)", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> joinTurntableGet(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "activity_id", required = false) String activityId,
			@RequestParam(value = "requestId", required = false) String requestId) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parseAuthUserIdFromClaims(claims);
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		long companyId = parseCompanyIdFromClaims(claims);
		if (companyId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		if (!StringUtils.hasText(requestId)) {
			throw new BadRequestException(
					TurntableErrorMessages.message(
							messageSource,
							TurntableErrorCodes.REQUEST_ID_INVALID,
							resolveLocale(request)));
		}
		String langTag = RequestLangTag.current(langueProperties);
		Locale locale =
				StringUtils.hasText(langTag) ? Locale.forLanguageTag(langTag.trim()) : Locale.forLanguageTag("zh-CN");
		return ResponseEntity.ok(
				ApiResult.ok(
						turntableFrontJoinTurntableService.joinTurntable(
								userId, companyId, activityId, requestId, locale)));
	}

	@Operation(
			summary = "抽奖结果查询",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "**claims.user_id 或 claims.company_id 缺失/非正 → 真实 401**（固定英文文案）。无 body。"
							+ "**requestId 与 recordId 至少给一个**，否则嵌入 400「requestId 缺失或格式不正确」。"
							+ "**查询优先级**：recordId 非空白时先按 (id, user_id, company_id) 查；"
							+ "**recordId 非 long 直接嵌入 400，不回退 requestId**；"
							+ "recordId 查无（或空白）才回退按 (company_id, user_id, request_id) 查，"
							+ "此时 requestId trim 后 >64 → 嵌入 400。**requestId 回退查询不带 act_id**（跨活动匹配同一 requestId）。"
							+ "两种查询都查无 → 嵌入 **422**「错误，活动不存在或id错误」。"
							+ "**data 与抽奖接口同构**：终态 10 固定键（activityId/recordId/requestId/status/prizeId/sectorIndex/"
							+ "prizeType/prizeTitle/costPoints/isWin）+ 条件 remainPoints（有积分账户）+ 条件 messageCode（error_code 非空）；"
							+ "**status=PROCESSING 时只有 4 键**（activityId/recordId/requestId/status）。"
							+ "**本端点只读**：不推进流水线、不扣次数/积分、不发奖（在途单由补偿任务续跑）。"
							+ "错误文案语言取 **LocaleContextHolder**（与抽奖接口用 RequestLangTag 不同）。",
			operationId = "h5app.wxapp.promotion.turntable.result",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "requestId", required = false,
						description = "幂等请求号（与 recordId **至少给一个**；recordId 未命中时作回退查询键，trim 后 >64 → 嵌入 400）",
						example = "req-20261207-0001", schema = @Schema(type = "string", maxLength = 64)),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "recordId", required = false,
						description = "抽奖记录 ID（**优先查询键**；非空白但非 long → 嵌入 400 且不回退；查无才回退 requestId）",
						example = "9001", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 终态 10–12 键或在途 4 键。"
								+ "失败同 200：{data:{message,status_code}} —— "
								+ "400（requestId 缺失或格式不正确）、422（错误，活动不存在或id错误〔查无记录〕）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontTurntableJoinSuccessEnvelopeDoc.class,
									PromotionsFrontTurntableResultParamFailEnvelopeDoc.class,
									PromotionsFrontTurntableJoinBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-final",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activityId\":12,"
															+ "\"recordId\":9001,\"requestId\":\"req-20261207-0001\","
															+ "\"status\":\"SUCCESS\",\"prizeId\":\"1\",\"sectorIndex\":0,"
															+ "\"prizeType\":\"points\",\"prizeTitle\":\"10 积分\","
															+ "\"costPoints\":10,\"remainPoints\":1000,\"isWin\":true}}"),
									@ExampleObject(
											name = "success-processing",
											summary = "在途单：data 只有 4 键，本端点不推进流水线",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activityId\":12,"
															+ "\"recordId\":9004,\"requestId\":\"req-20261207-0004\","
															+ "\"status\":\"PROCESSING\"}}"),
									@ExampleObject(
											name = "success-cost-failed",
											summary = "次数预占失败的历史单（COST_FAILED + messageCode）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activityId\":12,"
															+ "\"recordId\":9005,\"requestId\":\"req-20261207-0005\","
															+ "\"status\":\"COST_FAILED\",\"prizeId\":\"6\",\"sectorIndex\":5,"
															+ "\"prizeType\":\"thanks\",\"prizeTitle\":\"谢谢惠顾\","
															+ "\"costPoints\":10,\"remainPoints\":990,\"isWin\":false,"
															+ "\"messageCode\":\"LUCKY_DRAW_DAILY_LIMIT\"}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "两个键都缺失 / recordId 非 long（嵌入 400）",
											value = "{\"data\":{\"message\":\"requestId 缺失或格式不正确\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "两种查询都查无记录（嵌入 422）",
											value = "{\"data\":{\"message\":\"错误，活动不存在或id错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（JWT 缺失/非法），或 claims.user_id / claims.company_id 缺失/非正 → "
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
	@GetMapping(value = "/promotion/turntable/result", name = "抽奖结果查询", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getDrawResult(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "requestId", required = false) String requestId,
			@RequestParam(value = "recordId", required = false) String recordId) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parseAuthUserIdFromClaims(claims);
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		long companyId = parseCompanyIdFromClaims(claims);
		if (companyId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		return ResponseEntity.ok(
				ApiResult.ok(
						turntableFrontDrawResultService.getDrawResult(userId, companyId, requestId, recordId)));
	}

	@Operation(
			summary = "用户登陆赠送抽奖次数",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）。"
							+ "**方法无参数、无方法体逻辑**：历史「登录赠送抽奖次数」的兼容占位实现，"
							+ "**不读 query/body、不解析 company_id/user_id、不写库、不调第三方**，恒返回 **HTTP 200 空响应体**。"
							+ "**无 ApiResult 包装、无 Content-Type 声明**（返回 ResponseEntity<Void>）。无业务失败分支。",
			operationId = "h5app.wxapp.promotion.loginaddtimes")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，**空响应体**（占位实现，无 JSON 内容）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（JWT 缺失/非法）→ "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；**方法体自身不抛 401**。",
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
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}")))
	})
	@GetMapping(value = "/promotion/loginaddtimes", name = "用户登陆赠送抽奖次数")
	public ResponseEntity<Void> loginAddSurplusTimes() {
		return ResponseEntity.ok().build();
	}

	private static Map<String, Object> mergeQueryAndBody(HttpServletRequest request, Map<String, Object> body) {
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

	private static Object firstPresent(Map<String, Object> map, String... keys) {
		for (String key : keys) {
			if (map.containsKey(key) && map.get(key) != null) {
				return map.get(key);
			}
		}
		return null;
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
			long parsed = (v instanceof Number n) ? n.longValue() : Long.parseLong(String.valueOf(v).trim());
			return parsed > 0L ? parsed : 0L;
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static long parseCompanyIdFromClaims(Map<String, Object> claims) {
		Object v = claims == null ? null : claims.get("company_id");
		if (v == null) {
			return 0L;
		}
		try {
			long parsed = (v instanceof Number n) ? n.longValue() : Long.parseLong(String.valueOf(v).trim());
			return parsed > 0L ? parsed : 0L;
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private Locale resolveLocale(HttpServletRequest request) {
		String langTag = RequestLangTag.current(langueProperties);
		if (!StringUtils.hasText(langTag)) {
			langTag = "zh-CN";
		}
		return Locale.forLanguageTag(langTag.trim());
	}
}
