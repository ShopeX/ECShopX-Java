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
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.promotions.service.WxaTemplateOpenService;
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
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsWxaNoticeTemplatesActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsWxaNoticeTemplatesSuccessEnvelopeDoc;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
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
@Tag(name = "管理端-小程序通知模版", description = "小程序订阅消息模版列表/开通（promotions wxa notice）")
@RestController("promotionsAdminV1WxaTemplate")
@RequestMapping("/api/v1/wxa/notice")
public class WxaTemplateController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final WxaTemplateOpenService wxaTemplateOpenService;

	public WxaTemplateController(WxaTemplateOpenService wxaTemplateOpenService) {
		this.wxaTemplateOpenService = wxaTemplateOpenService;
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

	private static String pickString(@Nullable String requestParam, Map<String, Object> body, String snakeKey) {
		if (requestParam != null && StringUtils.hasText(requestParam.trim())) {
			return requestParam.trim();
		}
		if (body != null) {
			Object v = body.get(snakeKey);
			if (v != null) {
				String s = String.valueOf(v).trim();
				if (StringUtils.hasText(s)) {
					return s;
				}
			}
		}
		return null;
	}

	private static long parseSendTimeDefaultZero(@Nullable String raw) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			return 0L;
		}
		try {
			return Long.parseLong(raw.trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	@Operation(
			summary = "小程序通知模版",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 取 JWT。"
							+ "入参双通道：template_name/wxapp_appid **query 优先，body 同名键回退**（GET body 键按等价 query 表达）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{list}}**，list 为**场景名键控 Map**"
							+ "（13 场景注册序按 template_name 白名单过滤：yykcutdown/yykweishop/appleweishop/yykcommunity/yykmendian/yykmembership；"
							+ "**template_name 缺失/无匹配 → 空对象 {}**）。行恒 13 键（DB 已有）或 14 键（**本次新建多 scene_desc**）。"
							+ "**GET 有写副作用**：DB 未覆盖场景 → 读 Redis wxopen_template_library:{appid}:{库id} 取 template_id 后 INSERT 默认行（is_open=false）。"
							+ "GET 不触发 @ShopLog。@Activated(wechat.wxa.notice.templates) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "wechat.wxa.notice.templates")
	@Parameter(
			name = "template_name",
			in = ParameterIn.QUERY,
			required = false,
			description = "小程序模板名（query 优先，body 同名键回退；缺失/不在场景白名单 → list={}；白名单值：yykcutdown/yykweishop/appleweishop/yykcommunity/yykmendian/yykmembership）",
			schema = @Schema(type = "string"),
			example = "yykweishop")
	@Parameter(
			name = "wxapp_appid",
			in = ParameterIn.QUERY,
			required = false,
			description = "小程序 appid（query 优先，body 同名键回退；用于 Redis 模板库键取已开通 template_id；缺失 → template_id 空串）",
			schema = @Schema(type = "string"),
			example = "wx1234567890abcdef")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 list（场景键控 Map；无匹配 {}）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。无业务 422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsWxaNoticeTemplatesSuccessEnvelopeDoc.class,
													PromotionsWxaNoticeTemplatesActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "paymentSucc 新建行（14 键含 scene_desc；实际按白名单含多场景）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":{\"paymentSucc\":{\"id\":1,\"templa"
															+ "te_name\":\"yykweishop\",\"wxa_template_id\":\"1648\",\"company_id\":1,\"notice_type\":"
															+ "\"wxa\",\"tmpl_type\":\"交易提醒\",\"template_id\":\"\",\"title\":\"订单支付成功通知\",\"scenes_name"
															+ "\":\"paymentSucc\",\"content\":[{\"column\":\"order_id\",\"title\":\"订单号\",\"keyword\":"
															+ "\"character_string2\"},{\"column\":\"pay_money\",\"title\":\"订单金额\",\"keyword\":\"amount"
															+ "3\"}],\"is_open\":false,\"send_time_desc\":{\"title\":\"订单支付后触发\"},\"created\":176489280"
															+ "0,\"scene_desc\":\"订单支付成功通知\"}}}}"),
									@ExampleObject(
											name = "empty",
											summary = "template_name 缺失/无匹配（list 空对象）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":{}}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.notice.templates】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；场景定义序列化失败（IllegalStateException）/DB 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "wechat.wxa.notice.templates")
	@GetMapping(value = "/templates", name = "小程序通知模版")
	public ResponseEntity<ApiResult<Map<String, Object>>> getWxaTemplateList(
			@Parameter(hidden = true) @RequestParam(value = "template_name", required = false) String templateNameParam,
			@Parameter(hidden = true) @RequestParam(value = "wxapp_appid", required = false) String wxappAppidParam,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body,
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> ud = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(ud);
		String templateName = pickString(templateNameParam, body, "template_name");
		String wxappAppid = pickString(wxappAppidParam, body, "wxapp_appid");
		LinkedHashMap<String, Map<String, Object>> list =
				wxaTemplateOpenService.getWxaTemplateList(companyId, templateName, wxappAppid);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("list", list);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Activated(routeAlias = "wechat.wxa.notice.templates.open")
	@PutMapping(value = "/templates", name = "开通小程序通知模版")
	public ResponseEntity<ApiResult<Map<String, Object>>> openWxaTemplate(
			HttpServletRequest request,
			@RequestParam(value = "template_name", required = false) String templateNameParam,
			@RequestParam(value = "wxapp_appid", required = false) String wxappAppidParam,
			@RequestParam(value = "scenes_name", required = false) String scenesNameParam,
			@RequestParam(value = "is_open", required = false) String isOpenParam,
			@RequestParam(value = "send_time", required = false, defaultValue = "0") String sendTimeParam,
			@FlexibleBody(required = false) Map<String, Object> body) {
		String templateName = pickString(templateNameParam, body, "template_name");
		String wxappAppid = pickString(wxappAppidParam, body, "wxapp_appid");
		String scenesName = pickString(scenesNameParam, body, "scenes_name");
		String isOpenRaw = pickString(isOpenParam, body, "is_open");
		String sendTimeRaw = pickString(sendTimeParam, body, "send_time");
		if (sendTimeRaw == null) {
			sendTimeRaw = sendTimeParam != null ? sendTimeParam : "0";
		}

		if (!StringUtils.hasText(templateName)) {
			throw new BadRequestException("template_name 必填");
		}
		if (!StringUtils.hasText(wxappAppid)) {
			throw new BadRequestException("wxapp_appid 必填");
		}
		if (!StringUtils.hasText(scenesName)) {
			throw new BadRequestException("scenes_name 必填");
		}
		if (!StringUtils.hasText(isOpenRaw)) {
			throw new BadRequestException("is_open 必填");
		}

		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		boolean isOpen = "true".equals(isOpenRaw.trim());
		long sendTime = parseSendTimeDefaultZero(sendTimeRaw);

		wxaTemplateOpenService.openWxaTemplate(companyId, templateName, wxappAppid, scenesName, isOpen, sendTime);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}
}
