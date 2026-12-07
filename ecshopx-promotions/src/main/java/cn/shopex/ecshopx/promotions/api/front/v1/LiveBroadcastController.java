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
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.companys.language.CompanyLanguageResolver;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.locale.RequestMessageLocale;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontLiveListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontLiveListParamFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontLiveListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontReplayListParamFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontReplayListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.LiveRoomListService;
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
import java.util.Locale;
import java.util.Map;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-微信直播", description = "H5/wxapp 微信直播间与回放列表")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RestController("promotionsFrontV1LiveBroadcast")
@RequestMapping("/api/v1/h5app/wxapp/promotion")
public class LiveBroadcastController {

	private final LiveRoomListService liveRoomListService;
	private final MessageSource messageSource;
	private final LangueProperties langueProperties;
	private final CompanyLanguageResolver companyLanguageResolver;

	public LiveBroadcastController(
			LiveRoomListService liveRoomListService,
			MessageSource messageSource,
			LangueProperties langueProperties,
			CompanyLanguageResolver companyLanguageResolver) {
		this.liveRoomListService = liveRoomListService;
		this.messageSource = messageSource;
		this.langueProperties = langueProperties;
		this.companyLanguageResolver = companyLanguageResolver;
	}

	@Operation(
			summary = "直播列表",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]；匿名可访问但须能解析 company_id）。"
							+ "company 请求属性缺失/非正 → 真实 401 Dingo 401001（固定英文文案）。无 body。"
							+ "**authorizer appid 解析顺序**：claims 非空时**只取 claims.wxapp_appid**；"
							+ "claims 为空时才回退 query appid → header authorizer-appid。全都拿不到 → 嵌入 400「请在微信小程序中使用微信直播功能」。"
							+ "**page 与 page_size 均必填**（先经 toObjectMap 归一再校验）：缺失/非整数/<1 → 嵌入 400「未传必填参数」"
							+ "且带 errors（validation.required / validation.integer / validation.min.numeric）；"
							+ "**page_size 上限 20**，超出 → errors.validation.max.numeric。"
							+ "**实时调用微信 wxa/business/getliveinfo**（action=\"\"、roomid=\"\"、start=(page-1)*page_size、limit=page_size），"
							+ "取 room_info **逐键透传**（键集由微信运行时决定），total → total_count。"
							+ "本服务只读 live_status/start_time/end_time 并写入 **live_time_text**（103 已结束 → 时长分级文本，其余空串）。"
							+ "微信侧失败 → 嵌入 422（请求体序列化失败 / 微信接口返回无法解析 / errmsg 透传）。**无本地库读写**。",
			operationId = "h5app.wxapp.promotion.live.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = true,
						description = "页码（**必填**；整数 ≥1，否则嵌入 400 且 errors.page 为 required/integer/min.numeric）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_size", required = true,
						description = "每页条数（**必填**；整数 1–20，否则嵌入 400 且 errors.page_size 为 required/integer/min.numeric/max.numeric）",
						example = "10", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序 appid（**仅在 claims 为空时**作为 authorizer 回退来源；同时参与匿名公司解析）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数）", example = "38", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={list,total_count}（微信 room_info 透传 + live_time_text）。"
								+ "失败同 200：{data:{message[,errors],status_code}} —— 400（请在微信小程序中使用微信直播功能 / 未传必填参数〔带 errors〕）、"
								+ "422（请求体序列化失败 / 微信接口返回无法解析 / 微信 errmsg 透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontLiveListSuccessEnvelopeDoc.class,
									PromotionsFrontLiveListParamFailEnvelopeDoc.class,
									PromotionsFrontLiveListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"live_status\":103,\"start_time\":1764806400,\"end_time\":1764813600,"
															+ "\"live_time_text\":\"2小时00分00秒\"}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无直播间",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-page-size",
											summary = "page_size 超上限（嵌入 400，带 errors）",
											value = "{\"data\":{\"message\":\"未传必填参数\","
													+ "\"errors\":{\"page_size\":[\"validation.max.numeric\"]},\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-appid",
											summary = "无 authorizer appid（嵌入 400，无 errors）",
											value = "{\"data\":{\"message\":\"请在微信小程序中使用微信直播功能\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-wx",
											summary = "微信侧错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"微信直播接口错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析全失败直写，或 company 属性缺失/非正 → "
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
	@GetMapping(value = "/live/list", name = "直播列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getLiveList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "page", required = false) String pageRaw,
			@RequestParam(name = "page_size", required = false) String pageSizeRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		Locale locale = RequestMessageLocale.messageLocale(
				langueProperties, request, null, companyLanguageResolver.getDefaultLanguage(companyId));
		Object h5AuthClaimsAttr = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		final String authorizer;
		if (h5AuthClaimsAttr instanceof Map<?, ?> m && !m.isEmpty()) {
			authorizer = toStr(m.get("wxapp_appid"));
		} else {
			Map<String, Object> claims = readH5AuthClaimsMap(request);
			authorizer =
					firstNonBlank(
							toStr(claims.get("wxapp_appid")),
							trimToEmpty(request.getParameter("appid")),
							trimToEmpty(request.getHeader("authorizer-appid")));
		}
		if (!StringUtils.hasText(authorizer)) {
			throw new BadRequestException(
					messageSource.getMessage("promotions.live_list.wxapp_required", null, locale));
		}
		Map<String, Object> paramMap = FlexibleHttpServletParameterMap.toObjectMap(request);
		Object oPage = paramMap.get("page");
		String mergedPageRaw = (oPage == null) ? pageRaw : String.valueOf(oPage).trim();
		Object oPageSize = paramMap.get("page_size");
		String mergedPageSizeRaw = (oPageSize == null) ? pageSizeRaw : String.valueOf(oPageSize).trim();
		Map<String, Object> data =
				liveRoomListService.getLiveList(companyId, authorizer, mergedPageRaw, mergedPageSizeRaw, locale);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "回放列表",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]；匿名可访问但须能解析 company_id）。"
							+ "company 请求属性缺失/非正 → 真实 401 Dingo 401001（固定英文文案）。无 body。"
							+ "**authorizer appid 解析顺序**：claims 非空时**只取 claims.wxapp_appid**；claims 为空才回退 query appid → header authorizer-appid；"
							+ "全都拿不到 → 嵌入 400「请在微信小程序中使用微信直播功能」。"
							+ "**page/page_size/room_id 三者均必填**：page/page_size 缺失/非整数/<1 → 嵌入 400「未传必填参数」+ errors"
							+ "（required/integer/min.numeric；**page_size 上限 20**，超出 max.numeric）；"
							+ "**room_id 缺失/非 long/为 0 → 嵌入 400「未传直播间ID必填参数」**（无 errors）。"
							+ "**实时调用微信 wxa/business/getliveinfo（action=get_replay、roomid=room_id）**，"
							+ "取 live_replay **逐键透传**（动态键集），total → total_count。"
							+ "**与 /live/list 的差异：本端点不写 live_time_text**。副作用：调微信接口，无本地库读写。",
			operationId = "h5app.wxapp.promotion.replay.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "room_id", required = true,
						description = "直播间 ID（**必填**；纯数字且非 0，否则嵌入 400「未传直播间ID必填参数」）",
						example = "123", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = true,
						description = "页码（**必填**；整数 ≥1，否则嵌入 400 且 errors.page 为 required/integer/min.numeric）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_size", required = true,
						description = "每页条数（**必填**；整数 1–20，否则嵌入 400 且 errors.page_size 含 max.numeric）",
						example = "10", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序 appid（**仅在 claims 为空时**作为 authorizer 回退来源；同时参与匿名公司解析）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数）", example = "38", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={list,total_count}（微信 live_replay 透传，**无 live_time_text**）。"
								+ "失败同 200：{data:{message[,errors],status_code}} —— 400（请在微信小程序中使用微信直播功能 / "
								+ "未传必填参数〔带 errors〕/ 未传直播间ID必填参数）、422（微信侧 errmsg 透传等）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontReplayListSuccessEnvelopeDoc.class,
									PromotionsFrontReplayListParamFailEnvelopeDoc.class,
									PromotionsFrontLiveListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{"
															+ "\"room_id\":123,\"start_time\":1764806400,\"end_time\":1764813600}],"
															+ "\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无回放",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-room-id",
											summary = "room_id 缺失/非法（嵌入 400，无 errors）",
											value = "{\"data\":{\"message\":\"未传直播间ID必填参数\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-page-size",
											summary = "page_size 超上限（嵌入 400，带 errors）",
											value = "{\"data\":{\"message\":\"未传必填参数\","
													+ "\"errors\":{\"page_size\":[\"validation.max.numeric\"]},\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-wx",
											summary = "微信侧错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"微信直播接口错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析全失败直写，或 company 属性缺失/非正 → "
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
	@GetMapping(value = "/replay/list", name = "回放列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getReplayList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "page", required = false) String pageRaw,
			@RequestParam(name = "page_size", required = false) String pageSizeRaw,
			@RequestParam(name = "room_id", required = false) String roomIdRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		Locale locale = RequestMessageLocale.messageLocale(
				langueProperties, request, null, companyLanguageResolver.getDefaultLanguage(companyId));
		Object h5AuthClaimsAttr = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		final String authorizer;
		if (h5AuthClaimsAttr instanceof Map<?, ?> m && !m.isEmpty()) {
			authorizer = toStr(m.get("wxapp_appid"));
		} else {
			Map<String, Object> claims = readH5AuthClaimsMap(request);
			authorizer =
					firstNonBlank(
							toStr(claims.get("wxapp_appid")),
							trimToEmpty(request.getParameter("appid")),
							trimToEmpty(request.getHeader("authorizer-appid")));
		}
		if (!StringUtils.hasText(authorizer)) {
			throw new BadRequestException(
					messageSource.getMessage("promotions.live_list.wxapp_required", null, locale));
		}
		Map<String, Object> paramMap = FlexibleHttpServletParameterMap.toObjectMap(request);
		Object oPage = paramMap.get("page");
		String mergedPageRaw = (oPage == null) ? pageRaw : String.valueOf(oPage).trim();
		Object oPageSize = paramMap.get("page_size");
		String mergedPageSizeRaw = (oPageSize == null) ? pageSizeRaw : String.valueOf(oPageSize).trim();
		Object oRoom = paramMap.get("room_id");
		String mergedRoomRaw = (oRoom == null) ? roomIdRaw : String.valueOf(oRoom).trim();
		Map<String, Object> data =
				liveRoomListService.getReplayList(
						companyId, authorizer, mergedPageRaw, mergedPageSizeRaw, mergedRoomRaw, locale);
		return ResponseEntity.ok(ApiResult.ok(data));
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

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (raw instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	private static String firstNonBlank(String a, String b, String c) {
		if (StringUtils.hasText(a)) {
			return a;
		}
		if (StringUtils.hasText(b)) {
			return b;
		}
		if (StringUtils.hasText(c)) {
			return c;
		}
		return "";
	}

	private static String toStr(Object o) {
		if (o == null) {
			return "";
		}
		return String.valueOf(o).trim();
	}

	private static String trimToEmpty(String s) {
		return s == null ? "" : s.trim();
	}
}
