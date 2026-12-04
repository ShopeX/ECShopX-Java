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
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.promotions.service.SmsBasicService;
import cn.shopex.ecshopx.promotions.service.SmsSendTestService;
import cn.shopex.ecshopx.promotions.service.SmsSignQueryService;
import cn.shopex.ecshopx.promotions.service.SmsSignSaveService;
import cn.shopex.ecshopx.promotions.service.SmsTemplateDetailService;
import cn.shopex.ecshopx.promotions.service.SmsTemplateListService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsBasicActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsBasicBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsBasicSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsSendTestActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsSendTestBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsSendTestBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsSendTestSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsSignGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsSignGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsSignGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsSignSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsSignSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsSignSaveBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsSignSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsTemplateUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsTemplateUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsTemplateUpdateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsTemplateDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsTemplateDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsTemplateDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsTemplateListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsTemplateListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsTemplateListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSmsTemplateUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.SmsTemplateUpdateService;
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
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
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
@Tag(name = "管理端-短信", description = "短信账户信息/签名/模板/测试发送（promotions sms）")
@RestController("promotionsAdminV1Sms")
@RequestMapping("/api/v1/sms")
public class SmsController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final SmsTemplateUpdateService smsTemplateUpdateService;
	private final SmsSendTestService smsSendTestService;
	private final SmsSignSaveService smsSignSaveService;
	private final SmsSignQueryService smsSignQueryService;
	private final SmsBasicService smsBasicService;
	private final SmsTemplateDetailService smsTemplateDetailService;
	private final SmsTemplateListService smsTemplateListService;

	public SmsController(
			SmsTemplateUpdateService smsTemplateUpdateService,
			SmsSendTestService smsSendTestService,
			SmsSignSaveService smsSignSaveService,
			SmsSignQueryService smsSignQueryService,
			SmsBasicService smsBasicService,
			SmsTemplateDetailService smsTemplateDetailService,
			SmsTemplateListService smsTemplateListService) {
		this.smsTemplateUpdateService = smsTemplateUpdateService;
		this.smsSendTestService = smsSendTestService;
		this.smsSignSaveService = smsSignSaveService;
		this.smsSignQueryService = smsSignQueryService;
		this.smsBasicService = smsBasicService;
		this.smsTemplateDetailService = smsTemplateDetailService;
		this.smsTemplateListService = smsTemplateListService;
	}

	private static boolean effectiveTruthy(Object v) {
		if (v == null) {
			return false;
		}
		if (v instanceof Boolean b) {
			return b.booleanValue();
		}
		if (v instanceof Number n) {
			return n.doubleValue() != 0.0d;
		}
		if (v instanceof CharSequence s) {
			String t = s.toString().trim();
			if (t.isEmpty() || "0".equals(t)) {
				return false;
			}
			return true;
		}
		String t = String.valueOf(v).trim();
		if (t.isEmpty() || "0".equals(t)) {
			return false;
		}
		return true;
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

	private static String normalizeIsOpen(Object raw, boolean keyPresent) {
		if (!keyPresent) {
			return "false";
		}
		if (raw == null) {
			return "false";
		}
		if (raw instanceof Boolean b) {
			return b.booleanValue() ? "true" : "false";
		}
		if (raw instanceof Number n) {
			return n.intValue() != 0 ? "true" : "false";
		}
		if (raw instanceof CharSequence s) {
			String t = s.toString().trim();
			if (t.isEmpty()) {
				return "false";
			}
			if (t.equalsIgnoreCase("true") || "1".equals(t)) {
				return "true";
			}
			if (t.equalsIgnoreCase("false") || "0".equals(t)) {
				return "false";
			}
			return t;
		}
		return raw.toString();
	}

	@Operation(
			summary = "短信账户信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 取 JWT。无显式入参。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键：sms_remainder（**Prism sms.newinfo 根对象整包透传**，"
							+ "键集证据 ecshopx-api Sms.php @SWG + shopex_sms.vue info.all_residual；响应空/非法 JSON/res=fail → **null**）"
							+ "+ sms_buy_url（本地构造：source=urlencode(base64(JSON{company_id,shopexid=passport_uid}))）。"
							+ "Prism 会话失败（Redis access/refresh 均缺失等）→ ForbiddenException → ResourceException(msg,403) → "
							+ "HTTP 200 + data.status_code=**403**（登录有误,请重新登录 / 请重新登录 / 获取Prism永久令牌失败）。"
							+ "副作用：读 companys.passport_uid；Prism Redis 令牌校验/刷新（可能回写 access/refresh/forever token）；"
							+ "第三方 POST /smsv2/send（certi_app=sms.newinfo）、可能 /oauth/token、/auth/auth.gettoken。GET 不触发 @ShopLog。"
							+ "@Activated(**Promotions.sms.basic** 大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.sms.basic")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键（sms_remainder 可 null）。"
								+ "Prism 会话失败：data.status_code=403（文案见 PromotionsSmsBasicBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSmsBasicSuccessEnvelopeDoc.class,
													PromotionsSmsBasicBizFailEnvelopeDoc.class,
													PromotionsSmsBasicActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "账户余额 435 条（Prism 透传 + 本地购买链接）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"sms_remainder\":{\"msg\":\"1\",\"res\":\"s"
															+ "ucc\",\"info\":{\"account_info\":{\"mobile\":\"\",\"active\":\"1\",\"entid\":\"881309111"
															+ "9380\",\"biz_user_id\":\"\"},\"msg\":\"\",\"month_residual\":\"435\",\"all_residual\":\""
															+ "435\"}},\"sms_buy_url\":\"http://sms.shopex.cn/?ctl=sms&act=prdsList&source=eyJjb21wYW55"
															+ "X2lkIjoxLCJzaG9wZXhpZCI6Ijg4MTMwOTExMTkzODAifQ%3D%3D\"}}"),
									@ExampleObject(
											name = "remainder-null",
											summary = "Prism 响应空/非法/res=fail（sms_remainder=null，仍 200 成功信封）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"sms_remainder\":null,\"sms_buy_url\":\"http://sms.shopex.cn/?ctl=sms&act=prdsList&source=eyJjb21wYW55X2lkIjoxLCJzaG9wZXhpZCI6Ijg4MTMwOTExMTkzODAifQ%3D%3D\"}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "Prism 会话令牌缺失（嵌入 403）",
											value = "{\"data\":{\"message\":\"登录有误,请重新登录\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.sms.basic】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Prism 令牌响应非法 JSON（IllegalStateException）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "Promotions.sms.basic")
	@GetMapping(value = "/basic", name = "短信账户信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSmsBasic(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		return ResponseEntity.ok(ApiResult.ok(smsBasicService.getSmsBasic(companyId)));
	}

	@Operation(
			summary = "短信模版列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 取 JWT。无显式入参。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{list}}**，list 为**按 tmpl_type 分组的 Map**"
							+ "（键=vcode/trade/promotions/registration/merchant/adapay/member，STANDARD 注册序；OEM 数云用 SHUYUN 注册表）。"
							+ "以内置模板清单为骨架：DB 命中（company 前 100 行 created DESC）→ 8 键覆盖行（is_open 字符串）；"
							+ "未覆盖 → 6 键默认行（**is_open 三态：true → 字符串 true；false → Boolean false；null → null**）；DB 独有模板名不出现。无分页/total。"
							+ "非 OEM：Prism primeSession（失败 → 嵌入 **403**）；OEM 跳过。本地只读；GET 不触发 @ShopLog。"
							+ "@Activated(**Promotions.sms.templates.list** 大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.sms.templates.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 list（分组 Map）。"
								+ "Prism 会话失败（仅非 OEM）：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSmsTemplateListSuccessEnvelopeDoc.class,
													PromotionsSmsTemplateListBizFailEnvelopeDoc.class,
													PromotionsSmsTemplateListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "分组列表（vcode 默认行 + trade DB 覆盖行；实际含全部注册分类）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":{\"vcode\":[{\"content\":\"验证码：{{验证"
															+ "码}}，30分钟内有效，如非本人操作请忽略！\",\"tmpl_type\":\"vcode\",\"sms_type\":\"notice\",\"tmpl_name\":"
															+ "\"verification_code\",\"send_time_desc\":{\"tmpl_title\":\"短信验证码\",\"title\":\"获取验证码后触发"
															+ "\"},\"is_open\":\"true\"}],\"trade\":[{\"company_id\":1,\"sms_type\":\"notice\",\"tmpl_t"
															+ "ype\":\"trade\",\"content\":\"您于{{支付时间}}成功支付{{支付金额}}元。\",\"is_open\":\"true\",\"tmpl_nam"
															+ "e\":\"trade_pay_success\",\"send_time_desc\":{\"tmpl_title\":\"支付成功通知\",\"title\":\"支付完成"
															+ "后触发\"},\"created\":1764806400}]}}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "Prism 会话令牌缺失（嵌入 403，仅非 OEM）",
											value = "{\"data\":{\"message\":\"登录有误,请重新登录\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.sms.templates.list】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Prism 刷新响应非法 JSON（IllegalStateException）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "Promotions.sms.templates.list")
	@GetMapping(value = "/templates", name = "短信模版列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSmsTemplateList(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		return ResponseEntity.ok(ApiResult.ok(smsTemplateListService.getSmsTemplateList(companyId)));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "短信模版详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 取 JWT。"
							+ "入参 1 query：tmpl_name **必填**（缺失/空白 → 嵌入 **400**「短信模板名称必填」，方法级 DINGO_400）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 三形态：DB 命中 → 恒 9 键（is_open **字符串**、send_time_desc 解析对象或 null）；"
							+ "DB 查无但内置默认命中 → 恒 7 键（is_open **Boolean**，无 company_id/created）；均查无 → **仅 {sign}**（不报错）。"
							+ "sign=sms_idiograph.idiograph（可 null）。非 OEM：Prism primeSession（失败 → 嵌入 **403**）；OEM 跳过。本地只读；GET 不触发 @ShopLog。"
							+ "@Activated(**Promotions.sms.template.detail** 大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.sms.template.detail")
	@Parameter(
			name = "tmpl_name",
			in = ParameterIn.QUERY,
			required = true,
			description = "模板名（**必填非空**；缺失/空白 → 嵌入 400「短信模板名称必填」；DB 查无回退内置默认注册表，均查无 → data 仅 {sign}）",
			schema = @Schema(type = "string"),
			example = "trade_pay_success")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 三形态（DB 9 键 / 默认 7 键 / 仅 sign）。"
								+ "参数失败：data.status_code=400（短信模板名称必填）；Prism 会话失败（仅非 OEM）：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSmsTemplateDetailSuccessEnvelopeDoc.class,
													PromotionsSmsTemplateDetailBizFailEnvelopeDoc.class,
													PromotionsSmsTemplateDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-db",
											summary = "DB 命中（9 键；is_open 字符串）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":1,\"sms_type\":\"notice\",\"t"
															+ "mpl_type\":\"trade\",\"content\":\"您于{{支付时间}}成功支付{{支付金额}}元。\",\"is_open\":\"true\",\"tmp"
															+ "l_name\":\"trade_pay_success\",\"send_time_desc\":{\"tmpl_title\":\"支付成功通知\",\"title\":"
															+ "\"支付完成后触发\"},\"created\":1764806400,\"sign\":\"示例商城\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "内置默认命中（7 键；is_open Boolean，无 company_id/created）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"content\":\"您于{{支付时间}}成功支付{{支付金额}}元。\",\"t"
															+ "mpl_type\":\"trade\",\"sms_type\":\"notice\",\"tmpl_name\":\"trade_pay_success\",\"send_"
															+ "time_desc\":{\"tmpl_title\":\"支付成功通知\",\"title\":\"支付完成后触发\"},\"is_open\":false,\"sign\""
															+ ":\"示例商城\"}}"),
									@ExampleObject(
											name = "sign-only",
											summary = "均查无（data 仅 sign，不报错）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"sign\":\"示例商城\"}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "tmpl_name 缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"短信模板名称必填\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "Prism 会话令牌缺失（嵌入 403，仅非 OEM）",
											value = "{\"data\":{\"message\":\"登录有误,请重新登录\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.sms.template.detail】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Prism 刷新响应非法 JSON（IllegalStateException）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "Promotions.sms.template.detail")
	@GetMapping(value = "/template/detail", name = "短信模版详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSmsTemplateDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "tmpl_name", required = false) String tmplName) {
		if (tmplName == null || !StringUtils.hasText(tmplName.trim())) {
			throw new BadRequestException("短信模板名称必填");
		}
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		return ResponseEntity.ok(
				ApiResult.ok(smsTemplateDetailService.getSmsTemplateDetail(companyId, tmplName.trim())));
	}

	@Operation(
			summary = "更新短信模版",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：template_name 必填（422「短信模板名称必填」）；"
							+ "is_open 归一（**键缺省/null → false**；true/1 → true、false/0 → false；其他字符串原样落库）；"
							+ "content 可选（**null/false/0/0串/空串忽略**；truthy 时 1～500 字否则 422）。"
							+ "**upsert**：DB 行存在 → UPDATE is_open(+content)（OEM 数云另重写 send_time_desc=默认模板 JSON，默认缺失 → 422「模板配置异常」）；"
							+ "查无 → 内置默认注册表 INSERT（再查无 → 422「未知短信模板」；content 缺省默认内容）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。本地写库；无第三方/异步。PATCH 触发 @ShopLog。"
							+ "@Activated(**Promotions.sms.template.up** 大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.sms.template.up",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsSmsTemplateUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "template-update-body",
															summary = "开启模板并改内容",
															value =
																	"{\"template_name\":\"trade_pay_success\",\"is_open\":true,"
																			+ "\"content\":\"您已支付{{支付金额}}元，支付时间{{支付时间}}。\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务/参数失败：data.status_code=422（短信模板名称必填 / 模板内容有效长度1-500个字符 / 未知短信模板 / 模板配置异常）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSmsTemplateUpdateSuccessEnvelopeDoc.class,
													PromotionsSmsTemplateUpdateBizFailEnvelopeDoc.class,
													PromotionsSmsTemplateUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "template_name 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"短信模板名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unknown",
											summary = "DB 与默认注册表均查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未知短信模板\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-length",
											summary = "内容长度越界（嵌入 422）",
											value = "{\"data\":{\"message\":\"模板内容有效长度1-500个字符\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.sms.template.up】\","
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
	@Activated(routeAlias = "Promotions.sms.template.up")
	@PatchMapping(value = "/template", name = "更新短信模版")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateSmsTemplate(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);

		Object tn = merged.get("template_name");
		if (tn == null || !StringUtils.hasText(tn.toString().trim())) {
			throw new BadRequestException("短信模板名称必填");
		}
		String templateName = tn.toString().trim();

		Optional<String> contentOpt = Optional.empty();
		if (effectiveTruthy(merged.get("content"))) {
			Object co = merged.get("content");
			String trimmed =
					co instanceof CharSequence cs ? cs.toString().trim() : co.toString().trim();
			if (StringUtils.hasText(trimmed)) {
				contentOpt = Optional.of(trimmed);
			}
		}

		String isOpenStr = normalizeIsOpen(merged.get("is_open"), merged.containsKey("is_open"));

		smsTemplateUpdateService.updateSmsTemplate(companyId, templateName, isOpenStr, contentOpt);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "短信签名",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 取 JWT。无显式入参。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{sign}}**（sms_idiograph.idiograph DB 原样；未设置 → null）。"
							+ "非 OEM（ecshopx.request-field.oem-shuyun 非真）：读 companys.passport_uid + Prism primeSession"
							+ "（Redis access/refresh 令牌校验/刷新，可能第三方 /oauth/token；失败 → HTTP 200 + data.status_code=**403**"
							+ "「登录有误,请重新登录」/「请重新登录」）；OEM 数云跳过 Prism。本地只读单行。GET 不触发 @ShopLog。"
							+ "本 GET 与 POST /sign（Promotions.sms.sign.save）同路径，operationId 用真实 alias 区分。"
							+ "@Activated(**Promotions.sms.sign.get** 大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.sms.sign.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 sign（可 null）。"
								+ "Prism 会话失败（仅非 OEM）：data.status_code=403。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSmsSignGetSuccessEnvelopeDoc.class,
													PromotionsSmsSignGetBizFailEnvelopeDoc.class,
													PromotionsSmsSignGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已设置签名",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"sign\":\"示例商城\"}}"),
									@ExampleObject(
											name = "sign-null",
											summary = "未设置签名（sign=null，仍成功信封）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"sign\":null}}"),
									@ExampleObject(
											name = "fail-session",
											summary = "Prism 会话令牌缺失（嵌入 403，仅非 OEM）",
											value = "{\"data\":{\"message\":\"登录有误,请重新登录\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.sms.sign.get】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Prism 刷新响应非法 JSON（IllegalStateException）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "Promotions.sms.sign.get")
	@GetMapping(value = "/sign", name = "短信签名")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSmsSign(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		return ResponseEntity.ok(ApiResult.ok(smsSignQueryService.getSmsSign(companyId)));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "设置短信签名",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：sign 必填——trim+URL 解码后 **3～20 字**、禁用词"
							+ "（天猫/tmall/淘宝/taobao/1号店/易迅/京东/亚马逊/test/测试，小写包含）、不得同时含【】；违反 → 嵌入 **400**（方法级 DINGO_400）。"
							+ "行定位：company_id + shopex_uid（passport_uid 可 parse Long 才写/匹配，否则 IS NULL）。已有行 → Prism updatebytoken + UPDATE"
							+ "（0 行 → 422「记录不存在」）；无行 → Prism newbytoken + INSERT。Prism 失败 → 嵌入 **403** 族（会话/令牌/添加・更新签名失败/data 透传）。"
							+ "**OEM 数云不建 Prism client：更新分支 NPE、新建分支 insert(null) → 真实 500（实现缺口）**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。**无 @Transactional**（Prism 成功后本地写失败不回滚远端）。POST 触发 @ShopLog。"
							+ "本 POST 与 GET /sign（Promotions.sms.sign.get）同路径，operationId 用真实 alias 区分。"
							+ "@Activated(**Promotions.sms.sign.save** 大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.sms.sign.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsSmsSignSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "sign-save-body",
															summary = "设置签名（3～20 字，无禁用词/【】）",
															value = "{\"sign\":\"示例商城\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务/参数失败：data.status_code=400（签名校验）、422（记录不存在）、403（Prism 失败族），"
								+ "文案清单见 PromotionsSmsSignSaveBizFailData。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSmsSignSaveSuccessEnvelopeDoc.class,
													PromotionsSmsSignSaveBizFailEnvelopeDoc.class,
													PromotionsSmsSignSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-length",
											summary = "签名长度不符（嵌入 400）",
											value = "{\"data\":{\"message\":\"签名长度为3到20字\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-word",
											summary = "含禁用词（嵌入 400）",
											value = "{\"data\":{\"message\":\"非法签名\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-prism",
											summary = "Prism 添加签名失败（嵌入 403）",
											value = "{\"data\":{\"message\":\"添加短信签名失败\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.sms.sign.save】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Prism 响应非法 JSON（IllegalStateException）、"
								+ "**OEM 数云分支 prismClient=null NPE / insert(null)** 也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "Promotions.sms.sign.save")
	@PostMapping(value = "/sign", name = "设置短信签名")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveSmsSign(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Object signRaw = merged.get("sign");
		String sign = signRaw == null ? null : signRaw.toString();
		smsSignSaveService.saveSmsSign(companyId, sign);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_400,
			unauthorized = true,
			notFound = true)
	@Operation(
			summary = "测试短信",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：tmpl_name/mobile/content 必填（422 各自文案；template_name 备用键实际不可达）。"
							+ "mobile 支持逗号分隔多号码（全空段 → 嵌入 400）；content 为正文，{{中文标签}} 占位按测试数据替换"
							+ "（trade_pay_success：支付时间=now、支付金额=99999.99；registration_result_notice：活动名称/审核结果；其他模板不替换）。"
							+ "签名取 sms_idiograph（未设置 → 嵌入 **400**「签名未设置,不能发送短信」）；模板 smsType/remark 取 sms_template 查无回退内置注册表"
							+ "（再查无 → 422「未知短信模板」）；fan-out 追加「 拒收请回复R」且网关 smsType=MARKETING（否则 NOTICE）；签名 OEM 数云前置、否则后置。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "第三方副作用：数云网关 POST /captcha/1.0/sms/send（未配置/无响应/code!=0 → 嵌入 **403** 族）；本地只读。POST 触发 @ShopLog。"
							+ "方法级 @DingoResponse badRequest=**DINGO_400**（覆盖类级 422）。"
							+ "@Activated(**Promotions.sms.send.test** 大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.sms.send.test",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsSmsSendTestBodyDoc.class),
											examples =
													@ExampleObject(
															name = "send-test-body",
															summary = "支付成功模板测试（占位符自动替换）",
															value =
																	"{\"tmpl_name\":\"trade_pay_success\",\"mobile\":\"13800138000\","
																			+ "\"content\":\"您已支付{{支付金额}}元，支付时间{{支付时间}}。\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务/参数失败：data.status_code=422（必填/未知模板）、400（签名未设置/手机号全空段）、403（网关失败族），"
								+ "文案清单见 PromotionsSmsSendTestBizFailData。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSmsSendTestSuccessEnvelopeDoc.class,
													PromotionsSmsSendTestBizFailEnvelopeDoc.class,
													PromotionsSmsSendTestActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "发送成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-tmpl",
											summary = "tmpl_name 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"短信模板名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-sign",
											summary = "签名未设置（嵌入 400）",
											value = "{\"data\":{\"message\":\"签名未设置,不能发送短信\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-gateway",
											summary = "数云网关未配置/无响应（嵌入 403）",
											value = "{\"data\":{\"message\":\"短信网关无有效响应\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.sms.send.test】\","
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
	@Activated(routeAlias = "Promotions.sms.send.test")
	@PostMapping(value = "/send/test", name = "测试短信")
	public ResponseEntity<ApiResult<Map<String, Object>>> sendSmsTest(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);

		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);

		Object tmplRaw = merged.get("tmpl_name");
		if (tmplRaw == null || !StringUtils.hasText(tmplRaw.toString().trim())) {
			throw new ResourceException("短信模板名称必填");
		}
		String tmplTrimmed = tmplRaw.toString().trim();
		Object altRaw = merged.get("template_name");
		String altTrimmed =
				(altRaw != null && StringUtils.hasText(altRaw.toString().trim()))
						? altRaw.toString().trim()
						: "";
		String tmplName = StringUtils.hasText(tmplTrimmed) ? tmplTrimmed : altTrimmed;

		Object mo = merged.get("mobile");
		if (mo == null || !StringUtils.hasText(mo.toString().trim())) {
			throw new ResourceException("测试手机必填");
		}
		String mobile = mo.toString().trim();

		Object co = merged.get("content");
		if (co == null || !StringUtils.hasText(co.toString().trim())) {
			throw new ResourceException("模板内容必填");
		}
		String content = co.toString().trim();

		smsSendTestService.sendSmsTest(companyId, tmplName, mobile, content);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}
}
