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
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.companys.language.CompanyLanguageResolver;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.common.web.locale.RequestMessageLocale;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontBargainFriendWxaCodeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontBargainFriendWxaCodeFieldFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontBargainFriendWxaCodeParamFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontBargainFriendWxaCodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontBargainLogBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontBargainLogBodyDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontBargainLogSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontUserBargainCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontUserBargainCreateBodyDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontUserBargainCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontUserBargainDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontUserBargainDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.bargain.UserBargainCreateBargainLogService;
import cn.shopex.ecshopx.promotions.service.bargain.UserBargainCreateUserBargainService;
import cn.shopex.ecshopx.promotions.service.bargain.UserBargainFriendWxaCodeService;
import cn.shopex.ecshopx.promotions.service.bargain.UserBargainGetUserBargainService;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-砍价", description = "H5/wxapp 砍价活动参与、详情与分享码")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.NONE,
		unauthorized = true,
		notFound = true)
@FrontNoAuth
@RestController("promotionsFrontV1UserBargains")
@RequestMapping("/api/v1/h5app/wxapp/promotion")
public class UserBargainsController {

	private final UserBargainCreateBargainLogService userBargainCreateBargainLogService;
	private final UserBargainCreateUserBargainService userBargainCreateUserBargainService;
	private final UserBargainFriendWxaCodeService userBargainFriendWxaCodeService;
	private final UserBargainGetUserBargainService userBargainGetUserBargainService;
	private final MessageSource messageSource;
	private final LangueProperties langueProperties;
	private final CompanyLanguageResolver companyLanguageResolver;

	public UserBargainsController(
			UserBargainCreateBargainLogService userBargainCreateBargainLogService,
			UserBargainCreateUserBargainService userBargainCreateUserBargainService,
			UserBargainFriendWxaCodeService userBargainFriendWxaCodeService,
			UserBargainGetUserBargainService userBargainGetUserBargainService,
			MessageSource messageSource,
			LangueProperties langueProperties,
			CompanyLanguageResolver companyLanguageResolver) {
		this.userBargainCreateBargainLogService = userBargainCreateBargainLogService;
		this.userBargainCreateUserBargainService = userBargainCreateUserBargainService;
		this.userBargainFriendWxaCodeService = userBargainFriendWxaCodeService;
		this.userBargainGetUserBargainService = userBargainGetUserBargainService;
		this.messageSource = messageSource;
		this.langueProperties = langueProperties;
		this.companyLanguageResolver = companyLanguageResolver;
	}

	@Operation(
			summary = "参与砍价",
			description =
					"鉴权面 front：**方法级 @FrontAuth 覆盖类级 @FrontNoAuth**（分组默认 FrontToken；"
							+ "拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非正、claims.user_id 缺失/非正 → 真实 401（固定英文文案）。"
							+ "**双通道**：merged = toObjectMap(request) 后 putAll(body)（**body 覆盖同名 query**），"
							+ "**只读 bargain_id 一个键**；authorizer_appid/wxa_appid 取 claims.woa_appid/wxapp_appid，"
							+ "user_id 取 claims.user_id，**入参伪造无效**。"
							+ "**bargain_id 严格 Long.parseLong**（与详情 GET 的前导数字解析不同）："
							+ "缺失/空白/非数字/≤0 或按 (bargain_id,company_id) 查无 → 嵌入 422"
							+ "「bargain_id为{原串}的砍价活动不存在！」（**跨公司同样视为不存在**，ECX-10934）。"
							+ "其余嵌入 422：活动已结束，期待您的下次参与！ / 活动暂未开始，敬请等待！ / "
							+ "砍价活动人数配置无效 / 助力活动已完成，不能继续助力！。**无真实 400**（类级 badRequest=NONE 且不抛 BadRequest）。"
							+ "**幂等**：同 (company_id,user_id,bargain_id) 已有参与记录 → **直接返回既有行，不重新随机生成刀位**。"
							+ "**data 恒 14 键**，且 **id/金额/时间戳全部字符串化**（null id/时间戳 → \"\"，null 金额 → \"0\"），"
							+ "**is_ordered 仍为布尔**——与「砍价详情」GET 的原生类型不同。"
							+ "cutprice_range 为本次随机刀位 [{cut,used}]：刀数在 people_range [min,max] 内随机，"
							+ "总额 = mkt_price - price 随机拆分（**单刀可为负**），used 初始 0。"
							+ "**副作用**：首次参与 INSERT promotions_user_bargains（cutdown_amount=0、is_ordered=false）；"
							+ "唯一键冲突或插入后回查为空 → 嵌入 422。已有记录时无写库。",
			operationId = "h5app.wxapp.promotion.userbargain.post",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "参与砍价入参（bargain_id 单键；JSON / form / multipart 均可，**同名 query 等价但 body 优先**）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsFrontUserBargainCreateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-number",
														summary = "数字形式",
														value = "{\"bargain_id\":12}"),
												@ExampleObject(
														name = "body-string",
														summary = "字符串形式（同样按 long 严格解析）",
														value = "{\"bargain_id\":\"12\"}")
											})),
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "bargain_id", required = false,
						description = "砍价活动 ID 的等价 query 通道（**body 同名键优先**；两处都没有 → 嵌入 422 活动不存在）",
						example = "12", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 14 键参与记录（字符串化）。"
								+ "失败同 200：{data:{message,status_code:422}} —— "
								+ "bargain_id为{原串}的砍价活动不存在！ / 活动已结束，期待您的下次参与！ / 活动暂未开始，敬请等待！ / "
								+ "砍价活动人数配置无效 / 助力活动已完成，不能继续助力！",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontUserBargainCreateSuccessEnvelopeDoc.class,
									PromotionsFrontUserBargainCreateBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":\"38\","
															+ "\"authorizer_appid\":\"wx0987654321fedcba\","
															+ "\"wxa_appid\":\"wx1234567890abcdef\",\"bargain_id\":\"12\","
															+ "\"user_id\":\"102\",\"item_name\":\"示例商品\",\"mkt_price\":\"19900\","
															+ "\"price\":\"9900\",\"cutprice_num\":\"3\","
															+ "\"cutprice_range\":[{\"cut\":3300,\"used\":0},{\"cut\":3400,\"used\":0},"
															+ "{\"cut\":3300,\"used\":0}],\"cutdown_amount\":\"0\","
															+ "\"is_ordered\":false,\"created\":\"1765123200\","
															+ "\"updated\":\"1765123200\"}}"),
									@ExampleObject(
											name = "success-idempotent",
											summary = "重复参与：回放既有行（已砍 1 刀，不重新生成刀位）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":\"38\","
															+ "\"authorizer_appid\":\"wx0987654321fedcba\","
															+ "\"wxa_appid\":\"wx1234567890abcdef\",\"bargain_id\":\"12\","
															+ "\"user_id\":\"102\",\"item_name\":\"示例商品\",\"mkt_price\":\"19900\","
															+ "\"price\":\"9900\",\"cutprice_num\":\"3\","
															+ "\"cutprice_range\":[{\"cut\":3300,\"used\":1},{\"cut\":3400,\"used\":0},"
															+ "{\"cut\":3300,\"used\":0}],\"cutdown_amount\":\"3300\","
															+ "\"is_ordered\":false,\"created\":\"1765123200\","
															+ "\"updated\":\"1765126800\"}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "bargain_id 非法或查无（嵌入 422，回显原串）",
											value = "{\"data\":{\"message\":\"bargain_id为abc的砍价活动不存在！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-ended",
											summary = "活动已结束（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动已结束，期待您的下次参与！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-people-range",
											summary = "人数配置无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"砍价活动人数配置无效\",\"status_code\":422}}")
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
	@FrontAuth
	@PostMapping(value = "/userbargain", name = "参与砍价", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> createUserBargain(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object rawBargainId = merged.get("bargain_id");
		String bargainIdRaw = rawBargainId == null ? "" : String.valueOf(rawBargainId).trim();
		long companyId = parseCompanyIdFromRequest(request);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parseAuthUserIdFromClaims(claims);
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		String authorizerAppid = Objects.toString(claims.get("woa_appid"), "").trim();
		String wxaAppid = Objects.toString(claims.get("wxapp_appid"), "").trim();
		Locale locale = messageLocale(request, body, companyId);
		Map<String, Object> row =
				userBargainCreateUserBargainService.createUserBargain(
						companyId, userId, authorizerAppid, wxaAppid, bargainIdRaw, locale);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "砍价分享码",
			description =
					"鉴权面 front：**方法级 @FrontAuth 覆盖类级 @FrontNoAuth**（分组默认 FrontToken；"
							+ "拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "claims.user_id 缺失/非正 → 真实 401（固定英文文案）。**本方法不解析 company_id**。无 body。"
							+ "**bargain_id 必填**（query）：缺失或空串 → 嵌入 422「获取小程序码参数出错，请检查.」"
							+ "且带 errors={\"bargain_id\":[\"validation.required\"]}（方法级 DINGO_422 + promotions front advice）。"
							+ "**appid 取自 claims.wxapp_appid，不接受 query 覆盖**：为空 → 嵌入 422「获取小程序码参数出错」（无 errors）。"
							+ "scene 固定 `uid={claims.user_id}&bid={bargain_id}`，**长度 >32 → 嵌入 422「参数非法」**；"
							+ "page 固定 boost/pages/flop/index。"
							+ "data 恒 1 键 {base64Image}：**data:image/jpg;base64,…（前缀源码写死 jpg，实际字节为微信 PNG）**。"
							+ "**第三方副作用**：调用微信 getwxacodeunlimit（宽 430px、auto_color、env release），请求/响应写 INFO 日志；无写库。"
							+ "微信侧失败 → 嵌入 422（小程序页面尚未发布或未通过审核 / 获取小程序码失败：响应为空 / errmsg 原样透传）。",
			operationId = "h5app.wxapp.promotion.bargainfriendwxappcode",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "bargain_id", required = true,
						description = "砍价活动 ID（**必填**；缺失/空串 → 嵌入 422 且带 errors.bargain_id=validation.required；"
								+ "原样拼进 scene，与 uid 合计超 32 字符 → 嵌入 422「参数非法」）",
						example = "12", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 {base64Image}（data URL）。"
								+ "失败同 200：{data:{message,status_code:422}} —— 带 errors 的字段校验失败"
								+ "（获取小程序码参数出错，请检查.）、无 errors 的参数失败（获取小程序码参数出错 / 参数非法）、"
								+ "微信侧失败（小程序页面尚未发布或未通过审核 / 获取小程序码失败：响应为空 / errmsg 动态透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontBargainFriendWxaCodeSuccessEnvelopeDoc.class,
									PromotionsFrontBargainFriendWxaCodeFieldFailEnvelopeDoc.class,
									PromotionsFrontBargainFriendWxaCodeParamFailEnvelopeDoc.class,
									PromotionsFrontBargainFriendWxaCodeBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"base64Image\":\"data:image/jpg;base64,iVBORw0KGgo=\"}}"),
									@ExampleObject(
											name = "fail-bargain-id",
											summary = "bargain_id 缺失（嵌入 422，带 errors）",
											value = "{\"data\":{\"message\":\"获取小程序码参数出错，请检查.\","
													+ "\"errors\":{\"bargain_id\":[\"validation.required\"]},\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-appid",
											summary = "claims 无 wxapp_appid（嵌入 422，无 errors）",
											value = "{\"data\":{\"message\":\"获取小程序码参数出错\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-scene",
											summary = "scene 超 32 字符（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数非法\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-wx-page",
											summary = "微信页面未发布（嵌入 422）",
											value = "{\"data\":{\"message\":\"小程序页面尚未发布或未通过审核\",\"status_code\":422}}")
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@GetMapping(value = "/bargainfriendwxappcode", name = "砍价分享码", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getBargainFriendWxaCode(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long userId = parseAuthUserIdFromClaims(claims);
		if (userId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		Object rawBargainId = FlexibleHttpServletParameterMap.toObjectMap(request).get("bargain_id");
		String bargainId = rawBargainId == null ? "" : String.valueOf(rawBargainId);
		if (bargainId.length() < 1) {
			throw new BadRequestException(
					"获取小程序码参数出错，请检查.",
					Map.of("bargain_id", List.of("validation.required")));
		}
		String wxappAppid = Objects.toString(claims.get("wxapp_appid"), "");
		if (wxappAppid.isEmpty()) {
			throw new BadRequestException("获取小程序码参数出错");
		}
		Map<String, Object> data =
				userBargainFriendWxaCodeService.getBargainFriendWxaCode(wxappAppid, userId, bargainId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "砍价详情",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth 且方法无覆盖（security=[]；匿名可访问但须能解析 company_id）。"
							+ "company 请求属性缺失/非正 → 真实 401 Dingo 401001（固定英文文案）。"
							+ "**不校验 claims.user_id**（匿名 authUserId=0）。无 body，入参全部走 query。"
							+ "**bargain_id 必填**：缺失/空白 → 嵌入 422「助力活动id不能为空.」；"
							+ "**非数字不报错**——bargain_id 与 user_id 都走 LeadingNumberParser 取前导数字（无前导数字 → 0，溢出 → Long.MAX/MIN），"
							+ "因此格式问题只会导致查无活动 → 嵌入 422「此活动不存在！」。"
							+ "**user_id 是被查看的发起人**，缺省取 claims.user_id；与 authUserId 分别传入服务（助力记录按 resolvedUserId 统计）。"
							+ "**has_order 严格等于字符串 \"true\" 才生效**（\"1\"/\"TRUE\" 均为 false）。"
							+ "**data 键数随分支变化**：未参与（无 user_bargains 行）→ **只有 bargain_info 与 user_bargain_info=[] 两键并提前返回**；"
							+ "已参与 → bargain_info(24 键) + user_bargain_info(14 键) + user_info(12 键或 []) + bargain_log。"
							+ "**bargain_order 为条件键且有三形态**：is_ordered=true 但 normal_orders 查无 → **布尔 false**；"
							+ "命中 → **2 键快照 {order_id,order_status}**；has_order=true 且 bargain_orders 有记录 → **38 键完整订单（覆盖前两者）**。"
							+ "**bargain_log.list 也是条件键**（total_count>0 才出现），且**不分页全量返回**（created DESC）。"
							+ "**与「参与砍价」POST 不同：本端点 user_bargain_info 的 id/金额/时间戳保持原生数值类型**（POST 会转字符串）。"
							+ "bargain_info.item_intro 在 item_id 可解析且 items 表命中时被覆盖；title/ad_pic 按请求语言覆盖；"
							+ "left_micro_second = (end_time-now)*1000，**已过期为负**。"
							+ "JSON 列（cutprice_range/people_range/help_pics/*_discount_desc）非法 → 嵌入 422「数据解析失败」。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.promotion.userbargain.get",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "bargain_id", required = true,
						description = "砍价活动 ID（**必填语义**；缺失/空白 → 嵌入 422「助力活动id不能为空.」；"
								+ "取前导数字解析，非数字 → 0 → 查无活动 422「此活动不存在！」）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "user_id", required = false,
						description = "**被查看的发起人用户 ID**（缺省取 claims.user_id；同样取前导数字解析，非数字 → 0）",
						example = "102", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "has_order", required = false,
						description = "是否附带完整砍价订单（**严格等于字符串 \"true\" 才为真**；其余值/缺省 → false）。"
								+ "为真且 bargain_orders 有记录时，bargain_order 被 38 键完整订单覆盖",
						example = "true", schema = @Schema(type = "string", allowableValues = {"true", "false"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序/生活号 appid（**仅匿名分支**参与公司解析；本方法不读取其业务值）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数；排在固定系统公司配置之后、Origin 域名之前）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "appid 的 header 等价来源（query appid 优先；仅匿名分支）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Accept-Language", required = false,
						description = "请求语言（决定活动 title/ad_pic 多语言分片与错误文案语言；缺省取公司默认语言）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult（未参与仅 2 键；已参与 4–5 键）。"
								+ "失败同 200：{data:{message,status_code:422}} —— "
								+ "助力活动id不能为空. / 此活动不存在！ / 数据解析失败。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontUserBargainDetailSuccessEnvelopeDoc.class,
									PromotionsFrontUserBargainDetailBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-joined",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"bargain_info\":{"
															+ "\"bargain_id\":12,\"company_id\":38,\"title\":\"双十一砍价\","
															+ "\"ad_pic\":\"https://cdn.example.com/ad.jpg\",\"item_name\":\"示例商品\","
															+ "\"item_pics\":\"https://cdn.example.com/item.jpg\",\"item_intro\":\"商品介绍\","
															+ "\"mkt_price\":19900,\"price\":9900,\"limit_num\":1,\"order_num\":0,"
															+ "\"bargain_rules\":\"邀请好友助力砍价\",\"bargain_range\":[],"
															+ "\"people_range\":{\"min\":2,\"max\":5},\"min_price\":100,"
															+ "\"begin_time\":1765296000,\"end_time\":1765555200,"
															+ "\"share_msg\":\"快来帮我砍价\",\"help_pics\":[],\"created\":1765123200,"
															+ "\"updated\":1765123200,\"is_expired\":false,\"item_id\":\"1001\","
															+ "\"left_micro_second\":3600000},\"user_bargain_info\":{"
															+ "\"company_id\":38,\"authorizer_appid\":\"wx0987654321fedcba\","
															+ "\"wxa_appid\":\"wx1234567890abcdef\",\"bargain_id\":12,\"user_id\":102,"
															+ "\"item_name\":\"示例商品\",\"mkt_price\":19900,\"price\":9900,"
															+ "\"cutprice_num\":2,\"cutprice_range\":[{\"cut\":4900,\"used\":1},"
															+ "{\"cut\":4900,\"used\":0}],\"cutdown_amount\":4900,\"is_ordered\":false,"
															+ "\"created\":1765123200,\"updated\":1765123200},\"user_info\":{"
															+ "\"company_id\":38,\"authorizer_appid\":\"wx0987654321fedcba\","
															+ "\"open_id\":\"oABC1234567890\",\"unionid\":\"uABC1234567890\","
															+ "\"nickname\":\"微信昵称\",\"headimgurl\":\"https://cdn.example.com/h.jpg\","
															+ "\"inviter_id\":0,\"source_from\":\"default\",\"need_transfer\":false,"
															+ "\"created\":1765123200,\"updated\":1765123200,\"user_id\":102},"
															+ "\"bargain_log\":{\"total_count\":1,\"list\":[{\"bargain_log_id\":501,"
															+ "\"company_id\":38,\"authorizer_appid\":\"wx0987654321fedcba\","
															+ "\"wxa_appid\":\"wx1234567890abcdef\",\"bargain_id\":12,\"user_id\":102,"
															+ "\"open_id\":\"oDEF1234567890\",\"nickname\":\"好友昵称\","
															+ "\"headimgurl\":\"https://cdn.example.com/f.jpg\",\"cutdown_num\":4900,"
															+ "\"created\":1765123200,\"updated\":1765123200}]}}}"),
									@ExampleObject(
											name = "success-not-joined",
											summary = "未参与：只有 2 键，user_bargain_info 为空数组",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"bargain_info\":{"
															+ "\"bargain_id\":12,\"company_id\":38,\"title\":\"双十一砍价\","
															+ "\"ad_pic\":\"\",\"item_name\":\"示例商品\",\"item_pics\":\"\","
															+ "\"item_intro\":null,\"mkt_price\":19900,\"price\":9900,\"limit_num\":1,"
															+ "\"order_num\":0,\"bargain_rules\":null,\"bargain_range\":[],"
															+ "\"people_range\":null,\"min_price\":100,\"begin_time\":1765296000,"
															+ "\"end_time\":1765555200,\"share_msg\":\"\",\"help_pics\":[],"
															+ "\"created\":1765123200,\"updated\":1765123200,\"is_expired\":false,"
															+ "\"item_id\":\"1001\",\"left_micro_second\":3600000},"
															+ "\"user_bargain_info\":[]}}"),
									@ExampleObject(
											name = "success-order-snapshot",
											summary = "已下单：bargain_order 为 2 键快照（未传 has_order）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"bargain_info\":{\"bargain_id\":12,"
															+ "\"left_micro_second\":3600000},\"user_bargain_info\":{\"bargain_id\":12,"
															+ "\"user_id\":102,\"is_ordered\":true},\"user_info\":[],"
															+ "\"bargain_log\":{\"total_count\":0},"
															+ "\"bargain_order\":{\"order_id\":7001,\"order_status\":\"NOT_PAY\"}}}"),
									@ExampleObject(
											name = "success-order-missing",
											summary = "is_ordered=true 但普通订单查无：bargain_order 为布尔 false",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"bargain_info\":{\"bargain_id\":12,"
															+ "\"left_micro_second\":3600000},\"user_bargain_info\":{\"bargain_id\":12,"
															+ "\"user_id\":102,\"is_ordered\":true},\"user_info\":[],"
															+ "\"bargain_log\":{\"total_count\":0},\"bargain_order\":false}}"),
									@ExampleObject(
											name = "fail-bargain-id",
											summary = "bargain_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"助力活动id不能为空.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "活动查无或跨公司（嵌入 422）",
											value = "{\"data\":{\"message\":\"此活动不存在！\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析全失败直写，或 company 请求属性缺失/非正 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
	@GetMapping(value = "/userbargain", name = "砍价详情", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getUserBargain(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> query = FlexibleHttpServletParameterMap.toObjectMap(request);
		long companyId = parseCompanyIdFromRequest(request);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long authUserId = parseAuthUserIdFromClaims(claims);
		Locale locale = messageLocale(request, null, companyId);

		List<String> bargainParts = new ArrayList<>();
		Object rawBargainId = query.get("bargain_id");
		String bargainText = rawBargainId == null ? "" : String.valueOf(rawBargainId).trim();
		long bargainId = 0L;
		if (bargainText.isEmpty()) {
			bargainParts.add(
					messageSource.getMessage("promotions.bargain.bargain_activity_id_required", null, locale));
		} else {
			bargainId = LeadingNumberParser.parseAsLong(bargainText);
		}
		if (!bargainParts.isEmpty()) {
			throw new ResourceException(trimTrailingCommaSeparators(String.join("，", bargainParts)));
		}

		Object rawUserId = query.get("user_id");
		String userText = rawUserId == null ? "" : String.valueOf(rawUserId).trim();
		long resolvedUserId = userText.isEmpty() ? authUserId : LeadingNumberParser.parseAsLong(userText);

		Object rawHasOrder = query.get("has_order");
		boolean hasOrder =
				Objects.equals("true", rawHasOrder == null ? null : String.valueOf(rawHasOrder).trim());

		String acceptLanguage = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				userBargainGetUserBargainService.getUserBargain(
						companyId, authUserId, resolvedUserId, bargainId, hasOrder, acceptLanguage, locale);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private Locale messageLocale(HttpServletRequest request, Map<String, Object> body, long companyId) {
		return RequestMessageLocale.messageLocale(
				langueProperties, request, body, companyLanguageResolver.getDefaultLanguage(companyId));
	}

	private static String trimTrailingCommaSeparators(String joined) {
		String s = joined;
		while (s.endsWith("，") || s.endsWith(",")) {
			s = s.substring(0, s.length() - 1);
		}
		return s;
	}

	@Operation(
			summary = "砍价助力",
			description =
					"鉴权面 front：**方法级 @FrontAuth**（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；"
							+ "claims.disabled → 真实 403 Dingo 403001）；company 请求属性缺失/非正 → 真实 401（「无权访问该API,非法访问！」被固定英文文案覆盖）；"
							+ "claims.user_id 缺失/非正 → 真实 401。"
							+ "**双通道**：merged = toObjectMap(request) 后 putAll(body)（同名 body 覆盖 query），"
							+ "**随后服务端强制覆写 company_id / authorizer_appid / wxa_appid / open_id / nickname / headimgurl**"
							+ "（ECX-10876：助力人身份取自 claims，入参伪造无效）。"
							+ "**只读 bargain_id 与 user_id 两个业务键**；user_id 是**被助力的发起人**，非当前登录助力人。"
							+ "校验失败文案为 i18n，**多条以全角逗号「，」拼接**一次性 422。"
							+ "**副作用（@Transactional）**：INSERT promotions_bargain_log → UPDATE promotions_user_bargains"
							+ "（cutprice_range 首个未用槽置 used=1；**cutdown_amount 用 SQL 自增**避免 TOCTOU；影响行数≠1 → 422 回滚）；"
							+ "**砍到底价且未下单 → afterCommit 异步派发砍价完成短信通知 Job**。"
							+ "成功 data 恒 12 键助力记录（nickname/headimgurl 空白 → null）。",
			operationId = "h5app.wxapp.promotion.bargainlog",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "助力入参（bargain_id/user_id 两键；身份与 appid 由服务端覆写）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsFrontBargainLogBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-help",
														summary = "为好友的砍价活动助力",
														value = "{\"bargain_id\":12,\"user_id\":102}"),
												@ExampleObject(
														name = "body-string-ids",
														summary = "字符串形式（同样按 long 解析）",
														value = "{\"bargain_id\":\"12\",\"user_id\":\"102\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=12 键助力记录。业务失败同 200：{data:{message,status_code:422}}"
								+ "（助力活动id不能为空. / 活动id格式不正确 / 发起砍价活动用户id必填 / 微信openid必填〔可全角逗号拼接〕、"
								+ "bargain_id={id}的砍价活动不存在、活动已过期，期待您的下次参与！、您已经助力过啦！、助力活动不存在！、"
								+ "助力活动已结束，期待您的下次参与！、助力活动已完成，期待您的下次参与！、助力活动已完成，不能继续助力！、砍价金额格式不正确）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontBargainLogSuccessEnvelopeDoc.class,
									PromotionsFrontBargainLogBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"bargain_log_id\":501,\"company_id\":38,"
															+ "\"authorizer_appid\":\"wx0987654321fedcba\",\"wxa_appid\":\"wx1234567890abcdef\","
															+ "\"bargain_id\":12,\"user_id\":102,\"open_id\":\"oABC1234567890\","
															+ "\"nickname\":\"微信昵称\",\"headimgurl\":\"https://cdn.example.com/h.jpg\","
															+ "\"cutdown_num\":500,\"created\":1765123200,\"updated\":1765123200}}"),
									@ExampleObject(
											name = "fail-validation-joined",
											summary = "多条校验失败（全角逗号拼接，嵌入 422）",
											value = "{\"data\":{\"message\":\"助力活动id不能为空.，发起砍价活动用户id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-already",
											summary = "重复助力（嵌入 422）",
											value = "{\"data\":{\"message\":\"您已经助力过啦！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-completed",
											summary = "已砍完（嵌入 422，事务回滚）",
											value = "{\"data\":{\"message\":\"助力活动已完成，不能继续助力！\",\"status_code\":422}}")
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
	@FrontAuth
	@PostMapping(value = "/bargainlog", name = "砍价助力", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> createBargainLog(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = parseCompanyIdFromRequest(request);
		merged.put("company_id", companyId);
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		merged.put("authorizer_appid", Objects.toString(claims.get("woa_appid"), "").trim());
		merged.put("wxa_appid", Objects.toString(claims.get("wxapp_appid"), "").trim());
		// ECX-10876：助力人身份强制来自登录 claims，忽略请求体伪造
		bindHelperIdentityFromClaims(merged, claims);
		Locale locale = messageLocale(request, body, companyId);
		Map<String, Object> row = userBargainCreateBargainLogService.createBargainLog(merged, locale);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	/** package-visible for tests：校验登录并把助力人身份写入 merged。 */
	static void bindHelperIdentityFromClaims(Map<String, Object> merged, Map<String, Object> claims) {
		long authUserId = parseAuthUserIdFromClaims(claims);
		if (authUserId <= 0L) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		merged.put("open_id", Objects.toString(claims.get("open_id"), "").trim());
		merged.put("nickname", Objects.toString(claims.get("nickname"), "").trim());
		merged.put("headimgurl", Objects.toString(claims.get("headimgurl"), "").trim());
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
