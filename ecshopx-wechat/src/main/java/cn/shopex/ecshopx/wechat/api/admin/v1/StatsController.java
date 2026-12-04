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
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatStatsUserWeekSuccessEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatStatsUserWeekBizFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatStatsUserWeekActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.wechat.api.admin.v1.doc.WechatServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.wechat.service.WechatStatsUserWeekSummaryService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-微信统计", description = "微信公众号用户数据统计（wechat stats）")
@RestController("wechatAdminV1Stats")
@RequestMapping("/api/v1/wechat/stats")
public class StatsController {

	private final WechatStatsUserWeekSummaryService wechatStatsUserWeekSummaryService;

	public StatsController(WechatStatsUserWeekSummaryService wechatStatsUserWeekSummaryService) {
		this.wechatStatsUserWeekSummaryService = wechatStatsUserWeekSummaryService;
	}

	@Operation(
			summary = "最近七天用户数据",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性非 Map → **BadRe"
					+ "quest「登录上下文无效」→ 嵌入 422**；appid=JWT authorizer_appid trim，空白 → **嵌入 400**「当前账号未绑定公众号或小程序，"
					+ "请先授权绑定」）。无 query/path/body 入参（request 经 RequestContextHolder）。业务时区 ecshopx.wechat.stats."
					+ "business-zone-id（缺省系统时区）；区间 today-7..today-1。微信 getusersummary（new_user/cancel_user 同日累加"
					+ "，add_user=差值）+ getusercumulate（cumulate_user）两次只读调用；**恒 7 行**（缺失日全 0），行恒 5 键。微信错误：errcod"
					+ "e 40001/40014/41001/42001 → **UnauthorizedException → 真实 401 固定文案 code=401001**；errcode="
					+ "-1 → 嵌入 500「微信系统繁忙, 请稍后重试」；其他 errcode → **嵌入码=微信 errcode 原值** + {errmsg}；解析异常 → 422「微信接口"
					+ "请求失败」。成功为标准 ApiResult {code:200,msg:success,data:[7 行]}。类级 @ShopLog。@Activated(wechat.st"
					+ "ats.userWeekSummary) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/4201"
					+ "4）。",
			operationId = "wechat.stats.userWeekSummary")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data=恒 7 行（行恒 5 键，缺失日全 0）。参数/业务失败：data.sta"
						+ "tus_code=422（登录上下文无效）/400（未绑定）/500（微信繁忙）/微信 errcode 原值。@Activated 失败：data.status_code=50"
						+ "0 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatStatsUserWeekSuccessEnvelopeDoc.class,
													WechatStatsUserWeekBizFailEnvelopeDoc.class,
													WechatStatsUserWeekActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "恒 7 行（首日有数据，其余 0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"ref_date\":\"2026-11-27\",\"new_user\":12"
													+ ",\"cancel_user\":2,\"add_user\":10,\"cumulate_user\":1500},{\"ref_date\":\"2026-11-28\","
													+ "\"new_user\":0,\"cancel_user\":0,\"add_user\":0,\"cumulate_user\":0},{\"ref_date\":\"202"
													+ "6-11-29\",\"new_user\":0,\"cancel_user\":0,\"add_user\":0,\"cumulate_user\":0},{\"ref_da"
													+ "te\":\"2026-11-30\",\"new_user\":0,\"cancel_user\":0,\"add_user\":0,\"cumulate_user\":0}"
													+ ",{\"ref_date\":\"2026-12-01\",\"new_user\":0,\"cancel_user\":0,\"add_user\":0,\"cumulate"
													+ "_user\":0},{\"ref_date\":\"2026-12-02\",\"new_user\":0,\"cancel_user\":0,\"add_user\":0,"
													+ "\"cumulate_user\":0},{\"ref_date\":\"2026-12-03\",\"new_user\":0,\"cancel_user\":0,\"add"
													+ "_user\":0,\"cumulate_user\":0}]}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定（嵌入 400）",
											value =
"{\"data\":{\"message\":\"当前账号未绑定公众号或小程序，请先授权绑定\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-wx-errcode",
											summary = "微信 errcode 原值嵌入（示例 48001）",
											value = "{\"data\":{\"message\":\"api unauthorized\",\"status_code\":48001}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.stats.userWeekSummary】\",\"status_code\":500,\"c"
													+ "ode\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "**微信 token 类 errcode（40001/40014/41001/42001）→ UnauthorizedException → 固定文案 code=401001 包装**。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													WechatAuthFailDingoEnvelopeDoc.class,
													WechatAuthFailWrappedEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wx-token",
											summary = "微信 token errcode（固定文案包装）",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = WechatServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.stats.userWeekSummary")
	@GetMapping(value = "/userweeksummary", name = "最近七天用户数据")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> userWeekSummary() {
		HttpServletRequest request =
				((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?> map)) {
			throw new BadRequestException("登录上下文无效");
		}
		Object raw = map.get("authorizer_appid");
		String authorizerAppid = raw == null ? "" : String.valueOf(raw).trim();
		if (!StringUtils.hasText(authorizerAppid)) {
			throw new BadRequestException("当前账号未绑定公众号或小程序，请先授权绑定", 400);
		}
		List<Map<String, Object>> list = wechatStatsUserWeekSummaryService.userWeekSummary(authorizerAppid);
		return ResponseEntity.ok(ApiResult.ok(list));
	}
}
