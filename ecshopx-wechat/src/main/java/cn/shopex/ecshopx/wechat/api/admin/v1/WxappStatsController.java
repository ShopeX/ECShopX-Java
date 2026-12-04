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

package cn.shopex.ecshopx.wechat.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsRetainBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsRetainSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsRetainBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsRetainWxFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsRetainUnboundFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsRetainActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsSummaryByDateBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsSummaryByDateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsSummaryByDateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsSummaryByDateWxFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsSummaryByDateUnboundFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsSummaryByDateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsSummaryTrendBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsSummaryTrendSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsSummaryTrendBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsSummaryTrendWxFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsSummaryTrendActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsPortraitBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsPortraitSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsPortraitBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsPortraitWxFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsPortraitUnboundFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsPortraitActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitDistBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitDistSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitDistBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitDistWxFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitDistActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitPageBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitPageSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitPageBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitPageWxFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitPageUnboundFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitPageActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitTrendBodyDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitTrendSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitTrendBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitTrendWxFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitTrendUnboundFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatWxaStatsVisitTrendActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatBodyParseFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.wechat.service.wxa.WxappStatsRetaininfoService;
import cn.shopex.ecshopx.wechat.service.wxa.WxappStatsSummaryByDateService;
import cn.shopex.ecshopx.wechat.service.wxa.WxappStatsSummaryTrendService;
import cn.shopex.ecshopx.wechat.service.wxa.WxappStatsUserPortraitService;
import cn.shopex.ecshopx.wechat.service.wxa.WxappStatsVisitDistributionService;
import cn.shopex.ecshopx.wechat.service.wxa.WxappStatsVisitPageService;
import cn.shopex.ecshopx.wechat.service.wxa.WxappStatsVisitTrendService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@Tag(name = "管理端-小程序数据统计", description = "微信小程序 datacube 统计查询（wxa stats）")
@RestController("wechatAdminV1WxappStats")
@RequestMapping("/api/v1/wxa/stats")
public class WxappStatsController {

	private static final DateTimeFormatter BASIC_ISO_DATE = DateTimeFormatter.BASIC_ISO_DATE;

	private final WxappStatsRetaininfoService wxappStatsRetaininfoService;
	private final WxappStatsSummaryByDateService wxappStatsSummaryByDateService;
	private final WxappStatsSummaryTrendService wxappStatsSummaryTrendService;
	private final WxappStatsUserPortraitService wxappStatsUserPortraitService;
	private final WxappStatsVisitDistributionService wxappStatsVisitDistributionService;
	private final WxappStatsVisitTrendService wxappStatsVisitTrendService;
	private final WxappStatsVisitPageService wxappStatsVisitPageService;

	public WxappStatsController(
			WxappStatsRetaininfoService wxappStatsRetaininfoService,
			WxappStatsSummaryByDateService wxappStatsSummaryByDateService,
			WxappStatsSummaryTrendService wxappStatsSummaryTrendService,
			WxappStatsUserPortraitService wxappStatsUserPortraitService,
			WxappStatsVisitDistributionService wxappStatsVisitDistributionService,
			WxappStatsVisitTrendService wxappStatsVisitTrendService,
			WxappStatsVisitPageService wxappStatsVisitPageService) {
		this.wxappStatsRetaininfoService = wxappStatsRetaininfoService;
		this.wxappStatsSummaryByDateService = wxappStatsSummaryByDateService;
		this.wxappStatsSummaryTrendService = wxappStatsSummaryTrendService;
		this.wxappStatsUserPortraitService = wxappStatsUserPortraitService;
		this.wxappStatsVisitDistributionService = wxappStatsVisitDistributionService;
		this.wxappStatsVisitTrendService = wxappStatsVisitTrendService;
		this.wxappStatsVisitPageService = wxappStatsVisitPageService;
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "wechat.wxa.stats.summarytrend")
	@Operation(
			summary = "某天概况趋势",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult；方法级 DINGO/DINGO_422）。**@Flexible"
					+ "Body(required=false) Map**：query 归并后 body.putAll 全键覆盖（含 null）；JSON body 非法 → 真实 400「请求体格"
					+ "式错误」。wxaAppId falsy → 422「wxappid 必填」；date falsy → 昨日 yyyyMMdd（系统时区）；数字须整数（小数 → 422「date"
					+ " 须为 yyyyMMdd 整数日期」）；须 8 位数字（否则 422「date 须为 8 位 yyyyMMdd」）且真实日历日（否则 422「date 非法或不存在该日历日」）"
					+ "。token 未绑定/解绑（400001）→ **重映射嵌入 500**；无本公司绑定校验。data：当日行=微信 dailyvisittrend list[0] 被 dail"
					+ "ysummarytrend list[0] 覆盖合并（无数据用固定占位 7+4 键值 0）+ **18 环比键**（session_cnt/visit_pv/visit_uv/"
					+ "visit_uv_new/share_pv/share_uv × dayRate 前1天/weekRate 前7天/monthRate 前1自然月；(当日-基期)*100/基期"
					+ " HALF_UP 2 位；**基期 0 → 空串**）。指标宽松数字化失败 → 422「指标字段无法解析为数字: {key}」。微信 WxError：40001/40014/4"
					+ "1001/42001 → 真实 401；-1 → 嵌入 500；其他 → errmsg+errcode 原值。只读微信查询（8 次 datacube）。POST 触发类级 @S"
					+ "hopLog；produces=application/json。@Activated(wechat.wxa.stats.summarytrend，与 /summarytren"
					+ "d 共用) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.stats.summarybydate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "query 归并后 body 全键覆盖（含 null）；wxaAppId 必填，date 缺省昨日",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaStatsSummaryByDateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "summarybydate-body",
															summary = "查询指定日概况",
															value = "{\"wxaAppId\":\"wx1234567890abcdef\",\"date\":\"20261203\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=当日指标行（占位 10 键或微信透传）+18 环比键（基期 0 → 空串）。"
						+ "参数/配置失败：data.status_code=422（wxappid 必填 / date 三类格式错误 / 指标无法解析 / 组件・ticket・直连密钥 / 微信接口请求"
						+ "失败）。微信 datacube 业务失败：data.status_code=500（errcode -1）或 errcode 原值。token 未绑定/解绑：data.stat"
						+ "us_code=500（400001 重映射，无 code 键）。@Activated 失败：data.status_code=500 + code（400500/400002"
						+ "/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaStatsSummaryByDateSuccessEnvelopeDoc.class,
													WechatWxaStatsSummaryByDateBizFailEnvelopeDoc.class,
													WechatWxaStatsSummaryByDateWxFailEnvelopeDoc.class,
													WechatWxaStatsSummaryByDateUnboundFailEnvelopeDoc.class,
													WechatWxaStatsSummaryByDateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "当日行 9 键 + 18 环比键（空串=基期 0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"ref_date\":\"20261203\",\"session_cnt\":88"
													+ ",\"visit_pv\":150,\"visit_uv\":60,\"visit_uv_new\":12,\"stay_time_session\":45.2,\"visit"
													+ "_depth\":2.5,\"visit_total\":1200,\"share_pv\":9,\"share_uv\":5,\"session_cnt_dayRate\":"
													+ "10.0,\"session_cnt_weekRate\":-5.26,\"session_cnt_monthRate\":\"\",\"visit_pv_dayRate\":"
													+ "20.0,\"visit_pv_weekRate\":0.0,\"visit_pv_monthRate\":8.7,\"visit_uv_dayRate\":9.09,\"vi"
													+ "sit_uv_weekRate\":-1.64,\"visit_uv_monthRate\":15.38,\"visit_uv_new_dayRate\":50.0,\"vis"
													+ "it_uv_new_weekRate\":-25.0,\"visit_uv_new_monthRate\":\"\",\"share_pv_dayRate\":12.5,\"s"
													+ "hare_pv_weekRate\":\"\",\"share_pv_monthRate\":28.57,\"share_uv_dayRate\":25.0,\"share_u"
													+ "v_weekRate\":\"\",\"share_uv_monthRate\":66.67}}"),
									@ExampleObject(
											name = "fail-date",
											summary = "date 非 8 位（嵌入 422）",
											value = "{\"data\":{\"message\":\"date 须为 8 位 yyyyMMdd\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-wx-busy",
											summary = "微信 errcode -1（嵌入 500）",
											value = "{\"data\":{\"message\":\"微信系统繁忙, 请稍后重试\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "token 未绑定/解绑（400001 重映射为嵌入 500，无 code）",
											value =
"{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.stats.summarytrend】\",\"status_code\":500,\""
													+ "code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "或微信 datacube WxErrorException errcode 40001/40014/41001/42001 → UnauthorizedException（文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/summarybydate", name = "某天概况趋势", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getSummaryByDate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		Object rawWxa = merged.get("wxaAppId");
		if (isMissingWxaAppId(rawWxa)) {
			throw new BadRequestException("wxappid 必填");
		}
		String wxaAppId =
				rawWxa instanceof CharSequence ? rawWxa.toString().trim() : String.valueOf(rawWxa).trim();

		String yesterdayYmd =
				LocalDate.now(ZoneId.systemDefault()).minusDays(1).format(BASIC_ISO_DATE);
		Object rawDate = merged.get("date");
		String dateStr;
		if (isEmptyRequestValue(rawDate)) {
			dateStr = yesterdayYmd;
		} else {
			dateStr = normalizeDateInputToString(rawDate);
			if (!dateStr.matches("\\d{8}")) {
				throw new BadRequestException("date 须为 8 位 yyyyMMdd");
			}
			try {
				LocalDate.parse(dateStr, BASIC_ISO_DATE);
			} catch (DateTimeParseException e) {
				throw new BadRequestException("date 非法或不存在该日历日");
			}
		}

		return ResponseEntity.ok(
				ApiResult.ok(wxappStatsSummaryByDateService.getSummaryByDate(wxaAppId, dateStr)));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "wechat.wxa.stats.summarytrend")
	@Operation(
			summary = "概况趋势",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult；方法级 DINGO/DINGO_422）。**@Flexible"
					+ "Body(required=false) Map**：query 归并后 body.putAll 全键覆盖（含 null）；JSON body 非法 → 真实 400「请求体格"
					+ "式错误」。wxaAppId falsy → 422「wxappid 必填」；**service 不做 token 预检/绑定校验**（运行时 ma(appId) 自行取 tok"
					+ "en）。queryType falsy → yesterday；字符串 trim 后须 yesterday/weekly/monthly（非字符串或枚举外 → 422「时间间隔"
					+ "不符合要求！」）。窗口（系统时区）：yesterday=昨日单天；weekly=today-7..昨日；monthly=today-30..昨日。data 恒数组：yester"
					+ "day → 微信 dailysummarytrend list 全行透传（**首行 ref_date 覆盖为 yyyy-MM-dd**；无数据 → []）；weekly/mon"
					+ "thly → 逐日循环（每日 list[0] 或 4 键 0 占位：ref_date/visit_total/share_pv/share_uv；ref_date=yyyy-M"
					+ "M-dd）。微信行其余键透传。微信 WxError：40001/40014/41001/42001 → 真实 401；-1 → 嵌入 500「微信系统繁忙, 请稍后重试」；其他"
					+ " → errmsg+errcode 原值；非 WxError 异常 → 422「微信接口请求失败」。只读微信查询（1 或 7/30 次）。POST 触发类级 @ShopLog；"
					+ "produces=application/json。@Activated(wechat.wxa.stats.summarytrend，与 /summarybydate 共用) "
					+ "失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.stats.summarytrend",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "query 归并后 body 全键覆盖（含 null）；wxaAppId 必填，queryType 缺省 yesterday",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaStatsSummaryTrendBodyDoc.class),
											examples =
													@ExampleObject(
															name = "summarytrend-body",
															summary = "查询近 7 天概况趋势",
															value = "{\"wxaAppId\":\"wx1234567890abcdef\",\"queryType\":\"weekly\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=行数组（ref_date 恒 yyyy-MM-dd；yesterday 无"
						+ "数据 → []；逐日无数据 → 4 键 0 占位）。参数失败：data.status_code=422（wxappid 必填 / 时间间隔不符合要求！/ 微信接口请求失败）。微"
						+ "信 datacube 业务失败：data.status_code=500（errcode -1）或 errcode 原值。@Activated 失败：data.status_c"
						+ "ode=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaStatsSummaryTrendSuccessEnvelopeDoc.class,
													WechatWxaStatsSummaryTrendBizFailEnvelopeDoc.class,
													WechatWxaStatsSummaryTrendWxFailEnvelopeDoc.class,
													WechatWxaStatsSummaryTrendActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "逐日数组（示例截选 2 日：微信行 + 0 占位行；ref_date=yyyy-MM-dd）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"ref_date\":\"2026-11-27\",\"visit_total\""
													+ ":1180,\"share_pv\":7,\"share_uv\":4},{\"ref_date\":\"2026-11-28\",\"visit_total\":0,\"sh"
													+ "are_pv\":0,\"share_uv\":0}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "yesterday 微信无数据（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-querytype",
											summary = "queryType 枚举外（嵌入 422）",
											value = "{\"data\":{\"message\":\"时间间隔不符合要求！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-wx-busy",
											summary = "微信 errcode -1（嵌入 500）",
											value = "{\"data\":{\"message\":\"微信系统繁忙, 请稍后重试\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.stats.summarytrend】\",\"status_code\":500,\""
													+ "code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "或微信 datacube WxErrorException errcode 40001/40014/41001/42001 → UnauthorizedException（文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；运行时/DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/summarytrend", name = "概况趋势", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getSummaryTrend(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		Object rawWxa = merged.get("wxaAppId");
		if (isMissingWxaAppId(rawWxa)) {
			throw new BadRequestException("wxappid 必填");
		}
		String wxaAppId =
				rawWxa instanceof CharSequence ? rawWxa.toString().trim() : String.valueOf(rawWxa).trim();

		return ResponseEntity.ok(
				ApiResult.ok(wxappStatsSummaryTrendService.getSummaryTrend(wxaAppId, merged.get("queryType"))));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "访问页面",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult；方法级 DINGO/DINGO_422）。**@Flexible"
					+ "Body(required=false) Map**：query 归并后 body.putAll 全键覆盖（含 null）；JSON body 非法 → 真实 400「请求体格"
					+ "式错误」。wxaAppId falsy → 422「wxappid 必填」；**token 预检先于 queryType 校验**（未绑定/解绑 400001 → 重映射嵌入 "
					+ "500）；无本公司绑定校验。queryType falsy → yesterday；字符串 trim 后须 yesterday/weekly/monthly（非字符串/枚举外 "
					+ "→ 422「时间间隔不符合要求！」）。窗口（系统时区）：yesterday=昨日；weekly=today-7..昨日；monthly=today-30..昨日。data 多态"
					+ "：yesterday → 微信 visitpage 响应整体透传；weekly/monthly → 固定 3 键 {ref_date:beginYmd-endYmd, list"
					+ ", total}：**list 按微信数组下标跨日合并（非按页面路径匹配，代码原样）**——首日该下标行整体透传，后续日仅 7 指标（page_visit_pv/page_vi"
					+ "sit_uv/page_staytime_pv/entrypage_pv/exitpage_pv/page_share_pv/page_share_uv）BigDecimal "
					+ "累加（宽松解析 null/无法解析→0；整数→long 否则 double）；total=7 指标合计（无行 → 各 0）。微信 WxError：40001/40014/410"
					+ "01/42001 → 真实 401；-1 → 嵌入 500；其他 → errmsg+errcode 原值；非 WxError → 422「微信接口请求失败」。只读微信查询（1 "
					+ "或 7/30 次）。POST 触发类级 @ShopLog；produces=application/json。@Activated(wechat.wxa.stats.visit"
					+ "page) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.stats.visitpage",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "query 归并后 body 全键覆盖（含 null）；wxaAppId 必填，queryType 缺省 yesterday",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaStatsVisitPageBodyDoc.class),
											examples =
													@ExampleObject(
															name = "visitpage-body",
															summary = "查询近 7 天访问页面",
															value = "{\"wxaAppId\":\"wx1234567890abcdef\",\"queryType\":\"weekly\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success。data：yesterday=微信响应透传（键微信定义）；weekly/monthl"
						+ "y={ref_date,list,total}（list 按下标跨日合并，total 7 指标合计）。参数/配置失败：data.status_code=422（wxappid "
						+ "必填 / 时间间隔不符合要求！/ 组件・ticket・直连密钥 / 微信接口请求失败）。微信 datacube 业务失败：data.status_code=500（errcod"
						+ "e -1）或 errcode 原值。token 未绑定/解绑：data.status_code=500（400001 重映射，无 code 键）。@Activated 失败：d"
						+ "ata.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaStatsVisitPageSuccessEnvelopeDoc.class,
													WechatWxaStatsVisitPageBizFailEnvelopeDoc.class,
													WechatWxaStatsVisitPageWxFailEnvelopeDoc.class,
													WechatWxaStatsVisitPageUnboundFailEnvelopeDoc.class,
													WechatWxaStatsVisitPageActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-aggregate",
											summary = "weekly/monthly 聚合（示例 1 行；list 按下标合并 + total 合计）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"ref_date\":\"20261127-20261203\",\"list\":"
													+ "[{\"page_visit_pv\":300,\"page_visit_uv\":120,\"page_staytime_pv\":4500.5,\"entrypage_pv"
													+ "\":80,\"exitpage_pv\":60,\"page_share_pv\":18,\"page_share_uv\":10}],\"total\":{\"page_v"
													+ "isit_pv\":300,\"page_visit_uv\":120,\"page_staytime_pv\":4500.5,\"entrypage_pv\":80,\"ex"
													+ "itpage_pv\":60,\"page_share_pv\":18,\"page_share_uv\":10}}}"),
									@ExampleObject(
											name = "success-single",
											summary = "yesterday 微信响应透传（键微信定义；此例为无数据空对象形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{}}"),
									@ExampleObject(
											name = "fail-querytype",
											summary = "queryType 枚举外（嵌入 422）",
											value = "{\"data\":{\"message\":\"时间间隔不符合要求！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-wx-busy",
											summary = "微信 errcode -1（嵌入 500）",
											value = "{\"data\":{\"message\":\"微信系统繁忙, 请稍后重试\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "token 未绑定/解绑（400001 重映射为嵌入 500，无 code）",
											value =
"{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.stats.visitpage】\",\"status_code\":500,\"cod"
													+ "e\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "或微信 datacube WxErrorException errcode 40001/40014/41001/42001 → UnauthorizedException（文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.stats.visitpage")
	@PostMapping(value = "/visitpage", name = "访问页面", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getVisitPage(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object rawWxa = merged.get("wxaAppId");
		if (isMissingWxaAppId(rawWxa)) {
			throw new BadRequestException("wxappid 必填");
		}
		String wxaAppId =
				rawWxa instanceof CharSequence ? rawWxa.toString().trim() : String.valueOf(rawWxa).trim();
		return ResponseEntity.ok(
				ApiResult.ok(wxappStatsVisitPageService.getVisitPage(wxaAppId, merged.get("queryType"))));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "访问趋势",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult；方法级 DINGO/DINGO_422）。**@Flexible"
					+ "Body(required=false) Map**：query 归并后 body.putAll 全键覆盖（含 null）；JSON body 非法 → 真实 400「请求体格"
					+ "式错误」。wxaAppId falsy → 422「wxappid 必填」；**token 预检先于 queryType 校验**（未绑定/解绑 400001 → 重映射嵌入 "
					+ "500）；无本公司绑定校验。queryType falsy → yesterday；字符串 trim 后须 yesterday/weekly/monthly（非字符串/枚举外 "
					+ "→ 422「时间间隔不符合要求！」）。窗口（系统时区）：yesterday=昨日；weekly=today-7..昨日；monthly=today-30..昨日。data 恒数"
					+ "组：yesterday → dailyvisittrend list 全行；**weekly 首日周一 → weeklyvisittrend / monthly 首日 1 号 "
					+ "→ monthlyvisittrend list 全行**（无数据 → []）；否则逐日循环（每日 list[0] 或 7 键 0 占位：ref_date/session_cn"
					+ "t/visit_pv/visit_uv/visit_uv_new/stay_time_session/visit_depth）。**ref_date 归一化**：yyyyMMd"
					+ "d → yyyy-MM-dd；yyyyMMdd-yyyyMMdd 区间 → 首日 yyyy-MM-dd；无法解析原样。微信行其余键透传。微信 WxError：40001/400"
					+ "14/41001/42001 → 真实 401；-1 → 嵌入 500；其他 → errmsg+errcode 原值；非 WxError → 422「微信接口请求失败」。只读微"
					+ "信查询（1 或 7/30 次）。POST 触发类级 @ShopLog；produces=application/json。@Activated(wechat.wxa.stats"
					+ ".visittrend) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.stats.visittrend",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "query 归并后 body 全键覆盖（含 null）；wxaAppId 必填，queryType 缺省 yesterday",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaStatsVisitTrendBodyDoc.class),
											examples =
													@ExampleObject(
															name = "visittrend-body",
															summary = "查询昨日访问趋势",
															value = "{\"wxaAppId\":\"wx1234567890abcdef\",\"queryType\":\"yesterday\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=行数组（ref_date 归一化 yyyy-MM-dd，区间取首日；单日/"
						+ "周/月无数据 → []；逐日无数据 → 7 键 0 占位）。参数/配置失败：data.status_code=422（wxappid 必填 / 时间间隔不符合要求！/ 组件・t"
						+ "icket・直连密钥 / 微信接口请求失败）。微信 datacube 业务失败：data.status_code=500（errcode -1）或 errcode 原值。tok"
						+ "en 未绑定/解绑：data.status_code=500（400001 重映射，无 code 键）。@Activated 失败：data.status_code=500 +"
						+ " code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaStatsVisitTrendSuccessEnvelopeDoc.class,
													WechatWxaStatsVisitTrendBizFailEnvelopeDoc.class,
													WechatWxaStatsVisitTrendWxFailEnvelopeDoc.class,
													WechatWxaStatsVisitTrendUnboundFailEnvelopeDoc.class,
													WechatWxaStatsVisitTrendActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "行数组（7 键；ref_date=yyyy-MM-dd）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"ref_date\":\"2026-12-03\",\"session_cnt\""
													+ ":88,\"visit_pv\":150,\"visit_uv\":60,\"visit_uv_new\":12,\"stay_time_session\":45.2,\"vi"
													+ "sit_depth\":2.5}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "单日/周/月形态微信无数据（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-querytype",
											summary = "queryType 枚举外（嵌入 422）",
											value = "{\"data\":{\"message\":\"时间间隔不符合要求！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-wx-busy",
											summary = "微信 errcode -1（嵌入 500）",
											value = "{\"data\":{\"message\":\"微信系统繁忙, 请稍后重试\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "token 未绑定/解绑（400001 重映射为嵌入 500，无 code）",
											value =
"{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.stats.visittrend】\",\"status_code\":500,\"co"
													+ "de\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "或微信 datacube WxErrorException errcode 40001/40014/41001/42001 → UnauthorizedException（文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.stats.visittrend")
	@PostMapping(value = "/visittrend", name = "访问趋势", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getVisitTrend(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		Object rawWxa = merged.get("wxaAppId");
		if (isMissingWxaAppId(rawWxa)) {
			throw new BadRequestException("wxappid 必填");
		}
		String wxaAppId =
				rawWxa instanceof CharSequence ? rawWxa.toString().trim() : String.valueOf(rawWxa).trim();

		return ResponseEntity.ok(
				ApiResult.ok(wxappStatsVisitTrendService.getVisitTrend(wxaAppId, merged.get("queryType"))));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "访问分布",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult；方法级 DINGO/DINGO_422）。**@Flexible"
					+ "Body(required=false) Map**：query 归并后 body.putAll 全键覆盖（含 null）；JSON body 非法 → 真实 400「请求体格"
					+ "式错误」。wxaAppId falsy → 422「wxappid 必填」；无 token 预检/绑定校验（运行时取 token）。queryType falsy → yest"
					+ "erday；字符串 trim 后须 yesterday/weekly/monthly（非字符串或枚举外 → 422「时间间隔不符合要求！」）。窗口（系统时区）：yesterda"
					+ "y=昨日；weekly=today-7..昨日；monthly=today-30..昨日。data：yesterday → 微信 visitdistribution 响应整体透"
					+ "传；weekly/monthly → **逐日调用但只返回最后一天响应（前面各日结果丢弃，代码原样）**；无响应 → []。键名由微信定义（仓库无固定键处理代码）。微信 WxE"
					+ "rror：40001/40014/41001/42001 → 真实 401；-1 → 嵌入 500「微信系统繁忙, 请稍后重试」；其他 → errmsg+errcode 原值；"
					+ "非 WxError → 422「微信接口请求失败」。只读微信查询（1 或 7/30 次）。POST 触发类级 @ShopLog；produces=application/jso"
					+ "n。@Activated(wechat.wxa.stats.visitdistribution) 失败 → HTTP 200 + data.status_code=500 + "
					+ "data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.stats.visitdistribution",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "query 归并后 body 全键覆盖（含 null）；wxaAppId 必填，queryType 缺省 yesterday",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaStatsVisitDistBodyDoc.class),
											examples =
													@ExampleObject(
															name = "visitdist-body",
															summary = "查询昨日访问分布",
															value = "{\"wxaAppId\":\"wx1234567890abcdef\",\"queryType\":\"yesterday\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=微信响应整体透传（weekly/monthly 仅最后一天；键微信定义；无"
						+ "响应 → []）。参数失败：data.status_code=422（wxappid 必填 / 时间间隔不符合要求！/ 微信接口请求失败）。微信 datacube 业务失败：d"
						+ "ata.status_code=500（errcode -1）或 errcode 原值。@Activated 失败：data.status_code=500 + code（40"
						+ "0500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaStatsVisitDistSuccessEnvelopeDoc.class,
													WechatWxaStatsVisitDistBizFailEnvelopeDoc.class,
													WechatWxaStatsVisitDistWxFailEnvelopeDoc.class,
													WechatWxaStatsVisitDistActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "微信响应透传（键微信定义；此例为无数据空对象形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "逐日窗口无任何响应（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-appid",
											summary = "wxappid 必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"wxappid 必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-wx-busy",
											summary = "微信 errcode -1（嵌入 500）",
											value = "{\"data\":{\"message\":\"微信系统繁忙, 请稍后重试\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.stats.visitdistribution】\",\"status_code\":5"
													+ "00,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "或微信 datacube WxErrorException errcode 40001/40014/41001/42001 → UnauthorizedException（文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；运行时/DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.stats.visitdistribution")
	@PostMapping(value = "/visitdistribution", name = "访问分布", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getVisitDistribution(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object rawWxa = merged.get("wxaAppId");
		if (isMissingWxaAppId(rawWxa)) {
			throw new BadRequestException("wxappid 必填");
		}
		String wxaAppId =
				rawWxa instanceof CharSequence ? rawWxa.toString().trim() : String.valueOf(rawWxa).trim();
		return ResponseEntity.ok(
				ApiResult.ok(
						wxappStatsVisitDistributionService.getVisitDistribution(wxaAppId, merged.get("queryType"))));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "访问留存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult；类级无 @DingoResponse，方法级 DINGO/DIN"
					+ "GO_422）。**@FlexibleBody(required=false) Map**：query 经 FlexibleHttpServletParameterMap 归并"
					+ "（trim/[] 后缀/嵌套括号折叠）后 **body.putAll 全键覆盖（含 null）**；JSON body 非法 → 真实 400「请求体格式错误」。wxaAppI"
					+ "d falsy（null/false/0/空串/字符串0/空集合）→ 422「wxappid 必填」；trim 后 token 服务（**无本公司绑定校验**；未绑定/解绑 →"
					+ " **code=400001+status_code=400**，本端点不做 500 重映射）。queryType 空白 → yesterday；枚举 yesterday（昨日"
					+ "）/weekly（近 7 天）/monthly（近 30 天），其他 → 422「时间间隔不符合要求！」（系统时区）。data 多态：单天或 weekly 首日周一/month"
					+ "ly 首日 1 号 → **微信 daily/weekly/monthlyretaininfo 单对象透传**；否则**逐日对象数组**（每日调 dailyretain，ref"
					+ "_date 缺席/空白回填 yyyyMMdd）。其余键微信定义透传。微信 datacube WxErrorException：errcode 40001/40014/41001"
					+ "/42001 → 真实 401；-1 → 嵌入 500「微信系统繁忙, 请稍后重试」；其他 → 嵌入 errmsg+errcode 原值；非 WxError 异常 → 422「"
					+ "微信接口请求失败」。只读微信查询；POST 触发类级 @ShopLog；produces=application/json。@Activated(wechat.wxa.stat"
					+ "s.retaininfo) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.stats.retaininfo",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "query 归并后 body 全键覆盖（含 null）；wxaAppId 必填，queryType 缺省 yesterday",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaStatsRetainBodyDoc.class),
											examples =
													@ExampleObject(
															name = "retain-body",
															summary = "查询昨日访问留存",
															value = "{\"wxaAppId\":\"wx1234567890abcdef\",\"queryType\":\"yesterday\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=微信单对象（yesterday/weekly 周一首/monthly 1 "
						+ "号首）或逐日对象数组（ref_date 回填）。参数/配置失败：data.status_code=422（wxappid 必填 / 时间间隔不符合要求！/ 组件・ticket・"
						+ "直连密钥配置 / 微信接口请求失败 / token errorMsg）。微信 datacube 业务失败：data.status_code=500（errcode -1）或微信"
						+ " errcode 原值。未绑定/解绑：data.code=400001+status_code=400。@Activated 失败：data.status_code=500 +"
						+ " code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaStatsRetainSuccessEnvelopeDoc.class,
													WechatWxaStatsRetainBizFailEnvelopeDoc.class,
													WechatWxaStatsRetainWxFailEnvelopeDoc.class,
													WechatWxaStatsRetainUnboundFailEnvelopeDoc.class,
													WechatWxaStatsRetainActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-object",
											summary = "yesterday 单对象透传（其余键微信定义）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"ref_date\":\"20261203\"}}"),
									@ExampleObject(
											name = "success-array",
											summary = "weekly/monthly 非对齐首日 → 逐日数组（ref_date 回填，示例截选 2 日）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"ref_date\":\"20261127\"},{\"ref_date\":\"20261128\"}]}"),
									@ExampleObject(
											name = "fail-appid",
											summary = "wxappid 必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"wxappid 必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-wx-busy",
											summary = "微信 errcode -1（嵌入 500）",
											value = "{\"data\":{\"message\":\"微信系统繁忙, 请稍后重试\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "token 服务未绑定/已解绑（code=400001 + status_code=400）",
											value =
"{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\",\"code\":400001,\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value = "{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.stats.retaininfo】\",\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "或微信 datacube WxErrorException errcode 40001/40014/41001/42001 → UnauthorizedException（文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.stats.retaininfo")
	@PostMapping(value = "/retaininfo", name = "访问留存", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getRetaininfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object rawWxa = merged.get("wxaAppId");
		if (isMissingWxaAppId(rawWxa)) {
			throw new BadRequestException("wxappid 必填");
		}
		String wxaAppId =
				rawWxa instanceof CharSequence ? rawWxa.toString().trim() : String.valueOf(rawWxa).trim();
		Object q = merged.get("queryType");
		String queryType = q == null ? null : (q instanceof CharSequence ? q.toString() : String.valueOf(q));
		return ResponseEntity.ok(ApiResult.ok(wxappStatsRetaininfoService.getRetaininfo(wxaAppId, queryType)));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "用户画像",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult；方法级 DINGO/DINGO_422）。**@Flexible"
					+ "Body(required=false) Map**：query 归并后 body.putAll 全键覆盖（含 null）；JSON body 非法 → 真实 400「请求体格"
					+ "式错误」。wxaAppId falsy → 422「wxappid 必填」；无本公司绑定校验；token 未绑定/解绑（400001）→ **重映射嵌入 500**。query"
					+ "Type String.valueOf 后 trim，空白 → yesterday；须 yesterday（昨日）/weekly（昨日-6..昨日）/monthly（昨日-29"
					+ "..昨日），否则 422「时间间隔不符合要求！」（系统时区）。data=微信 userportrait 响应透传（非对象 → {}）：visit_uv_new/visit_uv"
					+ " 子对象的 6 维度数组（genders/province/city/platforms/devices/ages）逐行处理——须含 value 键、value 宽松数字化（无"
					+ "法解析→0）、**0 值行剔除、按 value 降序**；devices 额外 **name=未知 移末尾、>9 行 → 前 9+「其他」聚合行**；每子对象**恒追加 tot"
					+ "al={维度: double 合计}**。ref_date 微信原样。微信 WxError：40001/40014/41001/42001 → 真实 401；-1 → 嵌入 5"
					+ "00；其他 → errmsg+errcode 原值；非 WxError → 422「微信接口请求失败」。只读微信查询。POST 触发类级 @ShopLog；produces=a"
					+ "pplication/json。@Activated(wechat.wxa.stats.userportrait) 失败 → HTTP 200 + data.status_co"
					+ "de=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.stats.userportrait",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "query 归并后 body 全键覆盖（含 null）；wxaAppId 必填，queryType 缺省 yesterday",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = WechatWxaStatsPortraitBodyDoc.class),
											examples =
													@ExampleObject(
															name = "portrait-body",
															summary = "查询昨日用户画像",
															value = "{\"wxaAppId\":\"wx1234567890abcdef\",\"queryType\":\"yesterday\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=微信画像透传（visit_uv_new/visit_uv 维度处理 + t"
						+ "otal 追加；devices 未知末尾/其他聚合）。参数/配置失败：data.status_code=422（wxappid 必填 / 时间间隔不符合要求！/ 组件・tick"
						+ "et・直连密钥 / 微信接口请求失败）。微信 datacube 业务失败：data.status_code=500（errcode -1）或 errcode 原值。token "
						+ "未绑定/解绑：data.status_code=500（400001 重映射，无 code 键）。@Activated 失败：data.status_code=500 + co"
						+ "de（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatWxaStatsPortraitSuccessEnvelopeDoc.class,
													WechatWxaStatsPortraitBizFailEnvelopeDoc.class,
													WechatWxaStatsPortraitWxFailEnvelopeDoc.class,
													WechatWxaStatsPortraitUnboundFailEnvelopeDoc.class,
													WechatWxaStatsPortraitActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "画像透传（示例仅 genders 维度 + total；其余维度键同构）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"ref_date\":\"20261203-20261203\",\"visit_u"
													+ "v_new\":{\"genders\":[{\"name\":\"男\",\"value\":35},{\"name\":\"女\",\"value\":25}],\"tot"
													+ "al\":{\"genders\":60.0}},\"visit_uv\":{\"genders\":[{\"name\":\"男\",\"value\":35},{\"nam"
													+ "e\":\"女\",\"value\":25}],\"total\":{\"genders\":60.0}}}}"),
									@ExampleObject(
											name = "fail-querytype",
											summary = "queryType 枚举外（嵌入 422）",
											value = "{\"data\":{\"message\":\"时间间隔不符合要求！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-wx-busy",
											summary = "微信 errcode -1（嵌入 500）",
											value = "{\"data\":{\"message\":\"微信系统繁忙, 请稍后重试\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "token 未绑定/解绑（400001 重映射为嵌入 500，无 code）",
											value =
"{\"data\":{\"message\":\"当前公众号或小程序未绑定或已解绑，请重新授权\",\"status_code\":500}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.stats.userportrait】\",\"status_code\":500,\""
													+ "code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description = "真实 HTTP 400：JSON body 非法 JSON（readValue 失败）→ {code:400,msg:\"请求体格式错误\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatBodyParseFailEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "fail-parse",
												value = "{\"code\":400,\"msg\":\"请求体格式错误\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "或微信 datacube WxErrorException errcode 40001/40014/41001/42001 → UnauthorizedException（文案不透传）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatAuthFailDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized-dingo",
												value =
															"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
															+ " authorization header.\",\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.stats.userportrait")
	@PostMapping(value = "/userportrait", name = "用户画像", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getUserPortrait(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object rawWxa = merged.get("wxaAppId");
		if (isMissingWxaAppId(rawWxa)) {
			throw new BadRequestException("wxappid 必填");
		}
		String wxaAppId =
				rawWxa instanceof CharSequence ? rawWxa.toString().trim() : String.valueOf(rawWxa).trim();
		Object q = merged.get("queryType");
		String queryType = q == null ? null : (q instanceof CharSequence ? q.toString() : String.valueOf(q));
		return ResponseEntity.ok(ApiResult.ok(wxappStatsUserPortraitService.getUserPortrait(wxaAppId, queryType)));
	}

	private static String normalizeDateInputToString(Object rawDate) {
		if (rawDate instanceof CharSequence cs) {
			return cs.toString().trim();
		}
		if (rawDate instanceof Number n) {
			if (n.doubleValue() != n.longValue()) {
				throw new BadRequestException("date 须为 yyyyMMdd 整数日期");
			}
			return String.format(Locale.US, "%d", n.longValue());
		}
		return String.valueOf(rawDate).trim();
	}

	private static boolean isMissingWxaAppId(Object raw) {
		return isEmptyRequestValue(raw);
	}

	private static boolean isEmptyRequestValue(Object raw) {
		if (raw == null) {
			return true;
		}
		if (raw instanceof Boolean b) {
			return Boolean.FALSE.equals(b);
		}
		if (raw instanceof Number n) {
			return n.doubleValue() == 0.0;
		}
		if (raw instanceof CharSequence cs) {
			String t = cs.toString().trim();
			return t.isEmpty() || "0".equals(t);
		}
		if (raw instanceof Collection<?> c) {
			return c.isEmpty();
		}
		if (raw instanceof Map<?, ?> m) {
			return m.isEmpty();
		}
		if (raw instanceof Object[] arr) {
			return arr.length == 0;
		}
		String t = String.valueOf(raw).trim();
		return t.isEmpty() || "0".equals(t);
	}
}
