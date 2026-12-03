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
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAliTemplateListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAliTemplateListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAliTemplateOpenActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAliTemplateOpenMissingParamEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsAliTemplateOpenSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.AliTemplateListService;
import cn.shopex.ecshopx.promotions.service.AliTemplateOpenService;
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
@Tag(name = "管理端-阿里小程序通知模版", description = "支付宝小程序通知模版列表/开通（ali notice templates）")
@RestController("promotionsAdminV1AliTemplate")
@RequestMapping("/api/v1/ali/notice")
public class AliTemplateController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final AliTemplateOpenService aliTemplateOpenService;
	private final AliTemplateListService aliTemplateListService;

	public AliTemplateController(
			AliTemplateOpenService aliTemplateOpenService, AliTemplateListService aliTemplateListService) {
		this.aliTemplateOpenService = aliTemplateOpenService;
		this.aliTemplateListService = aliTemplateListService;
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

	private static boolean parseIsOpenQueryLoose(@Nullable String raw) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			return false;
		}
		return "true".equals(raw.trim());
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
			summary = "阿里小程序通知模版",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。无请求参数。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 list：**对象非数组**，"
							+ "键为固定 8 场景名（memberCreateSucc/paymentSucc/payOrdersRemind/orderDeliverySucc/aftersalesRefuse/"
							+ "userGetCardSucc/registrationResultNotice/goodsArrivalNotice，声明顺序）；每行恒 10 键"
							+ "（template_id/company_id/notice_type=alipay/tmpl_type/title/scenes_name/scene_desc/content[3 键]/is_open/send_time_desc）。"
							+ "开通态来自 Redis（template_id 非空白 → is_open=true；payOrdersRemind 的 send_time>0 覆盖 send_time_desc.value）。"
							+ "副作用：无（静态定义 + Redis GET ×8）；GET 不触发 @ShopLog。"
							+ "@Activated(**wechat.wxa.notice.templates**，沿用 wechat 前缀别名) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "ali.notice.templates.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data.list 为固定 8 场景键对象（每行恒 10 键）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。本方法自身无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsAliTemplateListSuccessEnvelopeDoc.class,
													PromotionsAliTemplateListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "全部 8 场景（未开通态；payOrdersRemind 含延迟分钟配置）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":{\"memberCreateSucc\":{\"template_id\":\"\",\"company_id\":1,\"not" +
													"ice_type\":\"alipay\",\"tmpl_type\":\"会员提醒\",\"title\":\"注册成功提醒\",\"scenes_name\":\"memberCreateSucc\",\"scene_desc\"" +
													":\"注册成功提醒\",\"content\":[{\"column\":\"date\",\"title\":\"注册时间\",\"keyword\":\"date\"},{\"column\":\"notice\",\"title\":\"温" +
													"馨提示\",\"keyword\":\"thing\"}],\"is_open\":false,\"send_time_desc\":{\"title\":\"会员注册成功后触发\"}},\"paymentSucc\":{\"tem" +
													"plate_id\":\"\",\"company_id\":1,\"notice_type\":\"alipay\",\"tmpl_type\":\"交易提醒\",\"title\":\"订单支付成功通知\",\"scenes_nam" +
													"e\":\"paymentSucc\",\"scene_desc\":\"订单支付成功通知\",\"content\":[{\"column\":\"order_id\",\"title\":\"订单号\",\"keyword\":\"ch" +
													"aracter_string\"},{\"column\":\"pay_money\",\"title\":\"订单金额\",\"keyword\":\"amount\"},{\"column\":\"item_name\",\"tit" +
													"le\":\"订单商品\",\"keyword\":\"thing\"},{\"column\":\"pay_date\",\"title\":\"支付时间\",\"keyword\":\"date\"},{\"column\":\"recei" +
													"pt_type\",\"title\":\"取货方式\",\"keyword\":\"thing\"}],\"is_open\":false,\"send_time_desc\":{\"title\":\"订单支付后触发\"}},\"p" +
													"ayOrdersRemind\":{\"template_id\":\"\",\"company_id\":1,\"notice_type\":\"alipay\",\"tmpl_type\":\"交易提醒\",\"title\":\"" +
													"订单待支付提醒\",\"scenes_name\":\"payOrdersRemind\",\"scene_desc\":\"订单待支付提醒\",\"content\":[{\"column\":\"order_id\",\"tit" +
													"le\":\"订单号\",\"keyword\":\"character_string\"},{\"column\":\"pay_money\",\"title\":\"待支付金额\",\"keyword\":\"amount\"},{\"" +
													"column\":\"item_name\",\"title\":\"商品名称\",\"keyword\":\"thing\"},{\"column\":\"created\",\"title\":\"下单时间\",\"keyword\":\"" +
													"date\"},{\"column\":\"remarks\",\"title\":\"温馨提示\",\"keyword\":\"thing\"}],\"is_open\":false,\"send_time_desc\":{\"tit" +
													"le\":\"买家下单\",\"time_list\":[5,10,15,20,30,60,120,180],\"value\":10,\"end_title\":\"未付款触发\"}},\"orderDeliverySuc" +
													"c\":{\"template_id\":\"\",\"company_id\":1,\"notice_type\":\"alipay\",\"tmpl_type\":\"交易提醒\",\"title\":\"订单发货提醒\",\"scen" +
													"es_name\":\"orderDeliverySucc\",\"scene_desc\":\"订单发货提醒\",\"content\":[{\"column\":\"order_id\",\"title\":\"订单号\",\"ke" +
													"yword\":\"character_string\"},{\"column\":\"delivery_corp\",\"title\":\"物流公司\",\"keyword\":\"thing\"},{\"column\":\"de" +
													"livery_code\",\"title\":\"快递单号\",\"keyword\":\"character_string\"},{\"column\":\"item_name\",\"title\":\"商品信息\",\"keyw" +
													"ord\":\"thing\"}],\"is_open\":false,\"send_time_desc\":{\"title\":\"商家发货后立即触发\"}},\"aftersalesRefuse\":{\"template" +
													"_id\":\"\",\"company_id\":1,\"notice_type\":\"alipay\",\"tmpl_type\":\"交易提醒\",\"title\":\"售后通知\",\"scenes_name\":\"after" +
													"salesRefuse\",\"scene_desc\":\"售后通知\",\"content\":[{\"column\":\"order_id\",\"title\":\"订单编号\",\"keyword\":\"character" +
													"_string\"},{\"column\":\"refund_fee\",\"title\":\"退款金额\",\"keyword\":\"amount\"},{\"column\":\"remarks\",\"title\":\"备注\"" +
													",\"keyword\":\"thing\"}],\"is_open\":false,\"send_time_desc\":{\"title\":\"商家售后操作后触发\"}},\"userGetCardSucc\":{\"tem" +
													"plate_id\":\"\",\"company_id\":1,\"notice_type\":\"alipay\",\"tmpl_type\":\"交易提醒\",\"title\":\"优惠券领取通知\",\"scenes_name" +
													"\":\"userGetCardSucc\",\"scene_desc\":\"优惠券状态通知\",\"content\":[{\"column\":\"title\",\"title\":\"优惠券名称\",\"keyword\":\"t" +
													"hing\"},{\"column\":\"active_date\",\"title\":\"有效期\",\"keyword\":\"character_string\"},{\"column\":\"used_action\",\"" +
													"title\":\"使用方式\",\"keyword\":\"thing\"},{\"column\":\"remarks\",\"title\":\"温馨提醒\",\"keyword\":\"thing\"}],\"is_open\":fa" +
													"lse,\"send_time_desc\":{\"title\":\"优惠券领取触发\"}},\"registrationResultNotice\":{\"template_id\":\"\",\"company_id\":" +
													"1,\"notice_type\":\"alipay\",\"tmpl_type\":\"交易提醒\",\"title\":\"报名结果通知\",\"scenes_name\":\"registrationResultNotice" +
													"\",\"scene_desc\":\"报名结果通知\",\"content\":[{\"column\":\"activity_name\",\"title\":\"报名活动\",\"keyword\":\"thing\"},{\"col" +
													"umn\":\"review_result\",\"title\":\"报名结果\",\"keyword\":\"thing\"}],\"is_open\":false,\"send_time_desc\":{\"title\":\"报" +
													"名审核结果通知\"}},\"goodsArrivalNotice\":{\"template_id\":\"\",\"company_id\":1,\"notice_type\":\"alipay\",\"tmpl_type\":" +
													"\"会员提醒\",\"title\":\"商品到货通知\",\"scenes_name\":\"goodsArrivalNotice\",\"scene_desc\":\"商品到货通知\",\"content\":[{\"column" +
													"\":\"item_name\",\"title\":\"商品名称\",\"keyword\":\"thing\"},{\"column\":\"notice\",\"title\":\"温馨提示\",\"keyword\":\"thing\"}" +
													"],\"is_open\":false,\"send_time_desc\":{\"title\":\"缺货商品到货通知到会员\"}}}}}"),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 访问异常未捕获也走此形态。",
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
	@GetMapping(value = "/templates", name = "阿里小程序通知模版")
	public ResponseEntity<ApiResult<Map<String, Object>>> getAliTemplateList(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		Map<String, Object> data = aliTemplateListService.getAliTemplateList(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "开通阿里通知模版",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 4 query：template_id/scenes_name/is_open **必填**（缺失 → 真实 400「缺少参数: {name}」）；"
							+ "is_open trim 严格 ==\"true\" → 开通，**其余任意值 → 关闭**；send_time 可选（缺省 0；非数字→0，无范围校验）。"
							+ "**scenes_name 不校验场景枚举**（任意键可写 Redis）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用：is_open=true → Redis SET aliopen_template_library:{companyId}:{scenesName}={template_id,send_time}；"
							+ "false → Redis DEL 同键；@ShopLog 非 GET 操作员日志（尽力而为）。"
							+ "@Activated(**wechat.wxa.notice.templates.open**) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "ali.notice.templates.open")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（开通/关闭同形）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。本方法自身无 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsAliTemplateOpenSuccessEnvelopeDoc.class,
													PromotionsAliTemplateOpenActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "开通/关闭成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【wechat.wxa.notice.templates.open】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleMissingParam）：template_id/scenes_name/is_open 缺失 → "
								+ "标准 ApiResult {code:400,msg:\"缺少参数: {name}\"}（NON_NULL，data 省略；不受 DingoResponse 影响）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsAliTemplateOpenMissingParamEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "missing-param",
												value = "{\"code\":400,\"msg\":\"缺少参数: template_id\"}"))),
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 写入异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "template_id", required = true,
			description = "支付宝模版 ID（**必填**，缺失 → 真实 400「缺少参数: template_id」；is_open=true 时原样写 Redis，可为空白串）",
			schema = @Schema(type = "string"), example = "TPL202311150001")
	@Parameter(in = ParameterIn.QUERY, name = "scenes_name", required = true,
			description = "场景键（**必填**，缺失 → 真实 400；不校验枚举，约定 8 场景见列表接口）",
			schema = @Schema(type = "string",
					allowableValues = {"memberCreateSucc", "paymentSucc", "payOrdersRemind", "orderDeliverySucc",
							"aftersalesRefuse", "userGetCardSucc", "registrationResultNotice", "goodsArrivalNotice"}),
			example = "paymentSucc")
	@Parameter(in = ParameterIn.QUERY, name = "is_open", required = true,
			description = "开通开关（**必填**，缺失 → 真实 400；trim 严格 ==\"true\" → 开通写 Redis，其余任意值 → 关闭删 Redis）",
			schema = @Schema(type = "string"), example = "true")
	@Parameter(in = ParameterIn.QUERY, name = "send_time", required = false,
			description = "延迟发送分钟（可选，缺省 0；非数字→0，无范围校验；仅开通分支写入，供 payOrdersRemind 延迟派发）",
			schema = @Schema(type = "string", defaultValue = "0"), example = "10")
	@Activated(routeAlias = "wechat.wxa.notice.templates.open")
	@PutMapping(value = "/templates", name = "开通阿里通知模版")
	public ResponseEntity<ApiResult<Map<String, Object>>> openAliTemplate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam("template_id") String templateId,
			@Parameter(hidden = true) @RequestParam("scenes_name") String scenesName,
			@Parameter(hidden = true) @RequestParam("is_open") String isOpenRaw,
			@Parameter(hidden = true) @RequestParam(value = "send_time", required = false, defaultValue = "0") String sendTimeRaw) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		boolean isOpen = parseIsOpenQueryLoose(isOpenRaw);
		long sendTime = parseSendTimeDefaultZero(sendTimeRaw);
		aliTemplateOpenService.openAliTemplate(companyId, scenesName, isOpen, templateId, sendTime);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}
}
