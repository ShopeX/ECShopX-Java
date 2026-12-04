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
import cn.shopex.ecshopx.common.web.ActivatedRequestAttributes;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.promotions.service.SeckillActivityCreateService;
import cn.shopex.ecshopx.promotions.service.SeckillActivityInfoService;
import cn.shopex.ecshopx.promotions.service.SeckillActivityItemListService;
import cn.shopex.ecshopx.promotions.service.SeckillActivityListService;
import cn.shopex.ecshopx.promotions.service.SeckillActivitySearchItemsService;
import cn.shopex.ecshopx.promotions.service.SeckillActivityWxaCodeService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysParamTypeMismatchEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillCreateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillItemListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillItemListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillItemListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillSearchItemsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillSearchItemsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillSearchItemsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillUpdateBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillUpdateStatusActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillUpdateStatusBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillUpdateStatusBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillUpdateStatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillWxcodeActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillWxcodeBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsSeckillWxcodeSuccessEnvelopeDoc;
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
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-秒杀特惠", description = "秒杀/限时特惠创建/更新/列表/详情/商品/搜索/小程序码（promotions seckill）")
@RestController("promotionsAdminV1SeckillActivity")
@RequestMapping("/api/v1/promotions/seckillactivity")
public class SeckillActivityController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final SeckillActivityCreateService seckillActivityCreateService;
	private final SeckillActivityInfoService seckillActivityInfoService;
	private final SeckillActivityItemListService seckillActivityItemListService;
	private final SeckillActivityListService seckillActivityListService;
	private final SeckillActivitySearchItemsService seckillActivitySearchItemsService;
	private final SeckillActivityWxaCodeService seckillActivityWxaCodeService;
	private final MessageSource messageSource;
	private final LangueProperties langueProperties;

	public SeckillActivityController(
			SeckillActivityCreateService seckillActivityCreateService,
			SeckillActivityInfoService seckillActivityInfoService,
			SeckillActivityItemListService seckillActivityItemListService,
			SeckillActivityListService seckillActivityListService,
			SeckillActivitySearchItemsService seckillActivitySearchItemsService,
			SeckillActivityWxaCodeService seckillActivityWxaCodeService,
			MessageSource messageSource,
			LangueProperties langueProperties) {
		this.seckillActivityCreateService = seckillActivityCreateService;
		this.seckillActivityInfoService = seckillActivityInfoService;
		this.seckillActivityItemListService = seckillActivityItemListService;
		this.seckillActivityListService = seckillActivityListService;
		this.seckillActivitySearchItemsService = seckillActivitySearchItemsService;
		this.seckillActivityWxaCodeService = seckillActivityWxaCodeService;
		this.messageSource = messageSource;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "创建秒杀",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id/source_id/source_type 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：activity_name/三时间/validity_period(数字>1)/items 必填；"
							+ "时间弹性（秒/毫秒/yyyy-MM-dd 系统时区/datetime **固定 Asia/Shanghai**）；release≤start<end；"
							+ "items 行 item_id/item_title/activity_price(元>0)/activity_store/limit_num(>0) 必填（normal 库存>0）；赠品拒绝；"
							+ "distributor_id 归一链 body 数组→CSV→query→Activated 属性→JWT，落库 \",csv,\"；"
							+ "limit_*_money 元 ≤13 位 ×100 DOWN；特惠 member_tag_ids 校验平台标签。跨活动 guard（排除类型互斥）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 26 键（items 行 21 键，目录查无行跳过）。"
							+ "副作用（@Transactional）：INSERT 活动+多语言+rel_goods + **normal hset Redis 库存（TTL=end+1 天）** + job:143（slow）；"
							+ "AFTER_COMMIT job:138（seckill/limited_time_sale）+ CommittedEvent。POST 触发 @ShopLog。"
							+ "@Activated(**Promotions.seckill.add** 大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.seckill.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsSeckillCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "双店铺秒杀 1 SKU（datetime 北京时间）",
													value =
															"{\"activity_name\":\"双12秒杀\",\"activity_start_time\":\"2026-12-10 10:00:00\",\"activity_"
																	+ "end_time\":\"2026-12-10 12:00:00\",\"activity_release_time\":\"2026-12-10 09:00:00\",\"v"
																	+ "alidity_period\":30,\"seckill_type\":\"normal\",\"distributor_id\":[5,6],\"items\":[{\"i"
																	+ "tem_id\":101,\"item_title\":\"口罩\",\"activity_price\":\"9.90\",\"activity_store\":100,\""
																	+ "limit_num\":2}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 26 键。"
								+ "业务/参数失败：data.status_code=422（文案清单见 PromotionsSeckillCreateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSeckillCreateSuccessEnvelopeDoc.class,
													PromotionsSeckillCreateBizFailEnvelopeDoc.class,
													PromotionsSeckillCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功（26 键；distributor_id CSV 包装、items 21 键）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"seckill_id\":1,\"company_id\":1,\"activity"
																	+ "_name\":\"双12秒杀\",\"activity_start_time\":1765332000,\"activity_end_time\":1765339200,\""
																	+ "activity_release_time\":1765328400,\"distributor_id\":\",5,6,\",\"seckill_type\":\"norma"
																	+ "l\",\"member_tag_ids\":[],\"member_tag_mode\":null,\"limit_total_money\":0,\"limit_money"
																	+ "\":0,\"validity_period\":30,\"ad_pic\":\"https://cdn.example.com/seckill.jpg\",\"descrip"
																	+ "tion\":\"限时秒杀\",\"is_activity_rebate\":false,\"is_free_shipping\":true,\"item_type\":\"n"
																	+ "ormal\",\"use_bound\":1,\"otherext\":null,\"source_type\":\"admin\",\"source_id\":0,\"cr"
																	+ "eated\":1764892800,\"updated\":1764892800,\"disabled\":false,\"items\":[{\"id\":1,\"seck"
																	+ "ill_id\":1,\"seckill_type\":\"normal\",\"item_id\":101,\"item_type\":\"normal\",\"is_sho"
																	+ "w\":true,\"item_spec_desc\":null,\"company_id\":1,\"activity_start_time\":1765332000,\"a"
																	+ "ctivity_end_time\":1765339200,\"activity_release_time\":1765328400,\"item_title\":\"口罩\""
																	+ ",\"item_pic\":\"https://cdn.example.com/item.jpg\",\"activity_price\":990,\"activity_sto"
																	+ "re\":100,\"limit_num\":2,\"sales_store\":0,\"sort\":0,\"created\":1764892800,\"updated\""
																	+ ":1764892800,\"disabled\":false}]}}"),
									@ExampleObject(
											name = "fail-price",
											summary = "秒杀价 ≤0（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品「口罩」秒杀价格须大于0\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-release",
											summary = "发布晚于开始（嵌入 422）",
											value = "{\"data\":{\"message\":\"发布时间不能晚于开始时间\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-gift",
											summary = "含赠品（嵌入 422）",
											value = "{\"data\":{\"message\":\"存在赠品SKU，不可参加秒杀活动\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.seckill.add】\","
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
	@Activated(routeAlias = "Promotions.seckill.add")
	@PostMapping(value = "/create", name = "创建秒杀")
	public ResponseEntity<ApiResult<Map<String, Object>>> createSeckillActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		merged.put("company_id", companyId);
		normalizeDistributorId(merged, request, jwt);
		merged.put("source_id", readSourceIdFromOperatorJwt(jwt));
		merged.put("source_type", Objects.toString(jwt.get("operator_type"), ""));
		String langTag = resolveLangTag(request, merged);
		Map<String, Object> row = seckillActivityCreateService.createSeckillActivity(merged, langTag);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	private static void normalizeDistributorId(
			Map<String, Object> merged, HttpServletRequest request, Map<String, Object> jwt) {
		Object distObj = merged.get("distributor_id");
		if (distObj instanceof List<?> list) {
			String joined =
					list.stream()
							.filter(Objects::nonNull)
							.map(Object::toString)
							.map(String::trim)
							.filter(StringUtils::hasText)
							.collect(Collectors.joining(","));
			merged.put("distributor_id", StringUtils.hasText(joined) ? joined : null);
		}
		if (!StringUtils.hasText(Objects.toString(merged.get("distributor_id"), "").trim())) {
			String qp = request.getParameter("distributor_id");
			if (StringUtils.hasText(qp)) {
				merged.put("distributor_id", qp.trim());
			}
		}
		if (!StringUtils.hasText(Objects.toString(merged.get("distributor_id"), "").trim())) {
			Object activated = request.getAttribute(ActivatedRequestAttributes.DISTRIBUTOR_ID);
			if (activated != null) {
				String activatedText = activated.toString().trim();
				if (StringUtils.hasText(activatedText) && !"0".equals(activatedText)) {
					merged.put("distributor_id", activatedText);
				}
			}
		}
		if (!StringUtils.hasText(Objects.toString(merged.get("distributor_id"), "").trim())) {
			long fromJwt = readSourceIdFromOperatorJwt(jwt);
			if (fromJwt > 0L) {
				merged.put("distributor_id", String.valueOf(fromJwt));
			}
		}
	}

	private static long readSourceIdFromOperatorJwt(Map<String, Object> jwt) {
		Object v = jwt.get("distributor_id");
		if (v == null) {
			return 0L;
		}
		try {
			return v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private String resolveLangTag(HttpServletRequest request, Map<String, Object> merged) {
		String countryCodeTrimmed = Objects.toString(merged.get("country_code"), "").trim();
		String resolved = RequestLangTag.current(langueProperties);
		return StringUtils.hasText(countryCodeTrimmed) ? countryCodeTrimmed : resolved;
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
			summary = "修改秒杀",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id/source_id/source_type 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：seckill_id 必填正整数（Number 或可 parse 字符串；非法 → 422「秒杀活动 ID 必填」）；"
							+ "其余字段与创建一致（activity_name/三时间/validity_period(数字>1)/items 必填；时间弹性秒/毫秒/yyyy-MM-dd 系统时区/datetime **固定 Asia/Shanghai**；"
							+ "release≤start<end；items 行必填校验同创建；distributor_id 归一链 body 数组→CSV→query→Activated 属性→JWT）。"
							+ "**可编辑性：normal 仅计算状态 waiting 可改，否则 422「当前活动不可编辑」；limited_time_sale 无状态限制**。"
							+ "跨活动 guard 排除自身 seckill_id。**成功为标准 ApiResult {code:200,msg:success,data}**，"
							+ "data=提交后重查行经详情装配（恒 32-33 键）：distributor_id → 字符串数组、otherext → 解析对象、"
							+ "status/last_seconds(条件)/5 *_date（yyyy-MM-dd HH:mm:ss 固定 Asia/Shanghai）；"
							+ "**is_activity_rebate/is_free_shipping 保持 Boolean（与详情接口的字符串形态不同）**；items 为重建行 21 键（activity_price 分）。"
							+ "副作用（@Transactional）：UPDATE 活动（0 行 → 422「未查询到更新数据」）+ 多语言 UPDATE + rel_goods **全删重建**（目录查无行剔除）"
							+ " + **normal hset Redis 库存（TTL=end+1 天）** + job:143（slow）；AFTER_COMMIT job:138 + CommittedEvent。PUT 触发 @ShopLog。"
							+ "@Activated(**Promotions.seckill.update** 大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.seckill.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsSeckillUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改价改时段（datetime 北京时间；normal 须 waiting）",
													value =
													"{\"seckill_id\":1,\"activity_name\":\"双12秒杀\",\"activity_start_time\":\"2026-12-10 10:00"
															+ ":00\",\"activity_end_time\":\"2026-12-10 12:00:00\",\"activity_release_time\":\"2026-12-"
															+ "10 09:00:00\",\"validity_period\":30,\"seckill_type\":\"normal\",\"distributor_id\":[5,6"
															+ "],\"items\":[{\"item_id\":101,\"item_title\":\"口罩\",\"activity_price\":\"9.90\",\"activi"
															+ "ty_store\":100,\"limit_num\":2}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 32-33 键（last_seconds 仅 in_sale/in_the_notice）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 PromotionsSeckillUpdateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSeckillUpdateSuccessEnvelopeDoc.class,
													PromotionsSeckillUpdateBizFailEnvelopeDoc.class,
													PromotionsSeckillUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（waiting 无 last_seconds；distributor_id 数组、items 21 键重建行）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"seckill_id\":1,\"company_id\":1,\"activity"
															+ "_name\":\"双12秒杀\",\"activity_start_time\":1765332000,\"activity_end_time\":1765339200,\""
															+ "activity_release_time\":1765328400,\"distributor_id\":[\"5\",\"6\"],\"seckill_type\":\"n"
															+ "ormal\",\"member_tag_ids\":[],\"member_tag_mode\":null,\"limit_total_money\":0,\"limit_m"
															+ "oney\":0,\"validity_period\":30,\"ad_pic\":\"https://cdn.example.com/seckill.jpg\",\"des"
															+ "cription\":\"限时秒杀\",\"is_activity_rebate\":false,\"is_free_shipping\":true,\"item_type\""
															+ ":\"normal\",\"use_bound\":1,\"otherext\":null,\"source_type\":\"admin\",\"source_id\":0,"
															+ "\"created\":1764892800,\"updated\":1764896400,\"disabled\":false,\"items\":[{\"id\":2,\""
															+ "seckill_id\":1,\"seckill_type\":\"normal\",\"item_id\":101,\"item_type\":\"normal\",\"is"
															+ "_show\":true,\"item_spec_desc\":null,\"company_id\":1,\"activity_start_time\":1765332000"
															+ ",\"activity_end_time\":1765339200,\"activity_release_time\":1765328400,\"item_title\":\""
															+ "口罩\",\"item_pic\":\"https://cdn.example.com/item.jpg\",\"activity_price\":990,\"activity"
															+ "_store\":100,\"limit_num\":2,\"sales_store\":0,\"sort\":0,\"created\":1764896400,\"updat"
															+ "ed\":1764896400,\"disabled\":false}],\"status\":\"waiting\",\"activity_start_date\":\"20"
															+ "26-12-10 10:00:00\",\"activity_end_date\":\"2026-12-10 12:00:00\",\"activity_release_dat"
															+ "e\":\"2026-12-10 09:00:00\",\"created_date\":\"2026-12-04 08:00:00\",\"updated_date\":\""
															+ "2026-12-04 09:00:00\"}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "seckill_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"秒杀活动 ID 必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无/UPDATE 0 行/重查消失（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-editable",
											summary = "normal 非 waiting（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前活动不可编辑\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.seckill.update】\","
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
	@Activated(routeAlias = "Promotions.seckill.update")
	@PutMapping(value = "/update", name = "修改秒杀")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateSeckillActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Locale locale = Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		merged.put("company_id", readCompanyIdFromOperatorJwtMap(jwt));
		normalizeDistributorId(merged, request, jwt);
		merged.put("source_id", readSourceIdFromOperatorJwt(jwt));
		merged.put("source_type", Objects.toString(jwt.get("operator_type"), ""));
		String langTag = resolveLangTag(request, merged);
		long seckillId = 0L;
		try {
			Object sidObj = merged.get("seckill_id");
			if (sidObj instanceof Number n) {
				seckillId = n.longValue();
			} else if (sidObj != null && StringUtils.hasText(sidObj.toString().trim())) {
				seckillId = Long.parseLong(sidObj.toString().trim());
			}
		} catch (NumberFormatException ignored) {
			seckillId = 0L;
		}
		if (seckillId <= 0L) {
			throw new BadRequestException(
					messageSource.getMessage("promotions.seckill.seckill_id_required", null, locale));
		}
		Map<String, Object> row = seckillActivityCreateService.updateSeckillActivity(merged, langTag);
		return ResponseEntity.ok(ApiResult.ok(row));
	}

	@Operation(
			summary = "秒杀列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 12 query（白名单 getParameter 首值 trim）：seckill_id（正整数精确，非法忽略）、keywords/name（活动名 LIKE 转义，**name 覆盖 keywords**）、"
							+ "item_title（EXISTS rel 商品标题 LIKE 转义）、status（waiting/in_the_notice/in_sale/it_has_ended/valid/not_end 6 分支 SQL；其他忽略）、"
							+ "start_time/end_time（**须成对整数**：release≥start 且 end≤end；非法忽略）、is_free_shipping（非 0/false/空 → 仅包邮）、"
							+ "seckill_type（**缺省 normal**）、distributor_id（**Double 截断解析**；非 0 原始串 → 精确 \",值,\" 匹配；0 → 回退 JWT）、"
							+ "page/pageSize（宽松回退 1/20）、country_code（多语言）。"
							+ "**本端点无业务 422**。**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list；"
							+ "行 35-36 键（详情覆写形态 **- items - total_count - itemTreeLists** + source_name/edit_btn/distributor_info）；seckill_id DESC。"
							+ "副作用：无（只读 + 多语言/店铺 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(**Promotions.seckill.list** 大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.seckill.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键（行 35-36 键，无 items）。"
								+ "**无业务 422**。@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSeckillListSuccessEnvelopeDoc.class,
													PromotionsSeckillListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表（示意核心键；行全量见 PromotionsSeckillListRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"seckill_id\":1,\"company_id\":1,"
															+ "\"activity_name\":\"双12秒杀\",\"activity_start_time\":1765332000,\"activity_end_time\":1765339200,"
															+ "\"activity_release_time\":1765328400,\"distributor_id\":[\"5\"],\"seckill_type\":\"normal\","
															+ "\"is_activity_rebate\":\"false\",\"is_free_shipping\":\"true\",\"status\":\"in_sale\",\"last_seconds\":3600,"
															+ "\"activity_start_date\":\"2026-12-10 10:00:00\",\"source_name\":\"\",\"edit_btn\":\"Y\",\"distributor_info\":[]}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.seckill.list】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "seckill_id",
			description = "活动 ID 精确筛选（正整数；非法忽略）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "keywords",
			description = "活动名模糊（LIKE 转义；**同传 name 时被 name 覆盖**）",
			schema = @Schema(type = "string"), example = "双12")
	@Parameter(in = ParameterIn.QUERY, name = "name",
			description = "活动名模糊（LIKE 转义；优先于 keywords）",
			schema = @Schema(type = "string"), example = "双12")
	@Parameter(in = ParameterIn.QUERY, name = "item_title",
			description = "商品标题模糊（EXISTS promotions_seckill_rel_goods.item_title LIKE 转义）",
			schema = @Schema(type = "string"), example = "口罩")
	@Parameter(in = ParameterIn.QUERY, name = "status",
			description = "状态筛选（waiting 待发布/预告前 / in_the_notice 预告中 / in_sale 售卖中 / it_has_ended 已结束或禁用 / valid 有效 / not_end 未结束；其他忽略）",
			schema = @Schema(type = "string", allowableValues = {"waiting", "in_the_notice", "in_sale", "it_has_ended", "valid", "not_end"}), example = "in_sale")
	@Parameter(in = ParameterIn.QUERY, name = "start_time",
			description = "时间窗起（Unix 秒整数；**须与 end_time 成对**：release_time≥值；非法忽略）",
			schema = @Schema(type = "string"), example = "1765296000")
	@Parameter(in = ParameterIn.QUERY, name = "end_time",
			description = "时间窗止（end_time≤值；校验同 start_time）",
			schema = @Schema(type = "string"), example = "1765555200")
	@Parameter(in = ParameterIn.QUERY, name = "is_free_shipping",
			description = "仅包邮筛选（非空且非 0/false → is_free_shipping=true；否则忽略）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "seckill_type",
			description = "类型（normal/limited_time_sale；**缺省 normal**）",
			schema = @Schema(type = "string", defaultValue = "normal"), example = "normal")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id",
			description = "店铺 ID（Double 截断解析；非 0 → 精确 \",原始值,\" 单店铺匹配；0/缺失 → 回退 JWT distributor_id；亦决定 edit_btn）",
			schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.QUERY, name = "page",
			description = "页码（空白/非整数/＜1 回退 1）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize",
			description = "每页条数（回退 20；无上限钳制）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "country_code",
			description = "多语言语言标签（非空优先于请求 locale；activity_name/ad_pic/description 非空翻译覆盖）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "Promotions.seckill.list")
	@GetMapping(value = "/getlist", name = "秒杀列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSeckillActivityList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		String rawDistributorId = request.getParameter("distributor_id");
		long sourceIdFromQuery = parseSourceIdAsTruncatedLong(rawDistributorId);
		if (sourceIdFromQuery == 0L) {
			sourceIdFromQuery = readSourceIdFromOperatorJwt(jwt);
			if (sourceIdFromQuery > 0L) {
				rawDistributorId = String.valueOf(sourceIdFromQuery);
			}
		}
		Map<String, String> whitelistInput = buildSeckillListWhitelistInput(request);
		String langTag = resolveLangTag(request, Map.of());
		Map<String, Object> result =
				seckillActivityListService.getSeckillActivityList(
						companyId, sourceIdFromQuery, rawDistributorId, whitelistInput, langTag);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static long parseSourceIdAsTruncatedLong(String raw) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			return 0L;
		}
		try {
			return (long) Double.parseDouble(raw.trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static Map<String, String> buildSeckillListWhitelistInput(HttpServletRequest request) {
		String[] keys = {
			"seckill_id",
			"keywords",
			"name",
			"item_title",
			"start_time",
			"end_time",
			"is_free_shipping",
			"status",
			"seckill_type",
			"page",
			"pageSize"
		};
		LinkedHashMap<String, String> out = new LinkedHashMap<>();
		for (String key : keys) {
			String[] vals = request.getParameterMap().get(key);
			if (vals != null && vals.length > 0 && StringUtils.hasText(vals[0].trim())) {
				out.put(key, vals[0].trim());
			}
		}
		return out;
	}

	@Operation(
			summary = "秒杀详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 query：seckill_id **必填正整数**（缺失/空白/非数字/≤0 → 422「秒杀活动 ID 必填」；id+company 查无 → 422「未查询到更新数据」）；"
							+ "country_code 经 resolveLangTag 决定多语言（activity_name/ad_pic/description 非空覆盖）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 35-36 键：创建 26 键基础经覆写"
							+ "（distributor_id → **字符串数组**、otherext → 解析对象、is_activity_rebate/is_free_shipping → **字符串**）"
							+ "+ status/last_seconds(条件)/5 个 *_date（**固定 Asia/Shanghai**）/total_count（rel 分页 total，前 10000）"
							+ "/distributor_info（店铺行复用 DistributionAdminListRow）/itemTreeLists（SKU 树 + **tagList** 标签 join，子行继承）；"
							+ "items 行 **-id +status/last_seconds/created_date/updated_date、activity_price 转元 BigDecimal**。"
							+ "副作用：无（只读 + 多语言/店铺/SKU/标签 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(**Promotions.seckill.info** 大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.seckill.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 35-36 键。"
								+ "业务/参数失败：data.status_code=422（秒杀活动 ID 必填 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSeckillInfoSuccessEnvelopeDoc.class,
													PromotionsSeckillInfoBizFailEnvelopeDoc.class,
													PromotionsSeckillInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（示意核心键；items/itemTreeLists/distributor_info 全量见对应 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"seckill_id\":1,\"company_id\":1,\"activity_name\":\"双12秒杀\","
															+ "\"activity_start_time\":1765332000,\"activity_end_time\":1765339200,\"activity_release_time\":1765328400,"
															+ "\"distributor_id\":[\"5\",\"6\"],\"seckill_type\":\"normal\",\"member_tag_ids\":[],\"member_tag_mode\":null,"
															+ "\"limit_total_money\":0,\"limit_money\":0,\"validity_period\":30,\"ad_pic\":\"https://cdn.example.com/seckill.jpg\","
															+ "\"description\":\"限时秒杀\",\"is_activity_rebate\":\"false\",\"is_free_shipping\":\"true\",\"item_type\":\"normal\","
															+ "\"use_bound\":1,\"otherext\":null,\"source_type\":\"admin\",\"source_id\":0,\"created\":1764892800,"
															+ "\"updated\":1764892800,\"disabled\":false,\"items\":[{\"seckill_id\":1,\"item_id\":101,\"activity_price\":9.90,"
															+ "\"status\":\"in_sale\",\"last_seconds\":3600,\"created_date\":\"2026-12-04 08:00:00\"}],\"status\":\"in_sale\","
															+ "\"last_seconds\":3600,\"activity_start_date\":\"2026-12-10 10:00:00\",\"activity_end_date\":\"2026-12-10 12:00:00\","
															+ "\"activity_release_date\":\"2026-12-10 09:00:00\",\"created_date\":\"2026-12-04 08:00:00\","
															+ "\"updated_date\":\"2026-12-04 08:00:00\",\"total_count\":1,\"distributor_info\":[],\"itemTreeLists\":[]}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "seckill_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"秒杀活动 ID 必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.seckill.info】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "seckill_id", required = true,
			description = "秒杀活动 ID（**必填正整数**；缺失/空白/非数字/≤0 → 嵌入 422「秒杀活动 ID 必填」；查无 → 422「未查询到更新数据」）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "country_code",
			description = "多语言语言标签（非空优先于请求 locale；activity_name/ad_pic/description 非空翻译覆盖）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "Promotions.seckill.info")
	@GetMapping(value = "/getinfo", name = "秒杀详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSeckillActivityInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "seckill_id", required = false) String seckillIdRaw) {
		Locale locale = Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		long seckillId = 0L;
		try {
			if (seckillIdRaw != null && StringUtils.hasText(seckillIdRaw.trim())) {
				seckillId = Long.parseLong(seckillIdRaw.trim());
			}
		} catch (NumberFormatException ignored) {
			seckillId = 0L;
		}
		if (seckillId <= 0L) {
			throw new BadRequestException(
					messageSource.getMessage("promotions.seckill.seckill_id_required", null, locale));
		}
		String langTag = resolveLangTag(request, Map.of());
		Map<String, Object> data =
				seckillActivityInfoService.getSeckillActivityInfo(companyId, seckillId, langTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "秒杀状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 以 JWT 覆盖。"
							+ "**语义为单向结束活动（disabled=true），非启停切换**。JSON body 可省略（@FlexibleBody(required=false)；query 同名键等价合并，body 覆盖 query）："
							+ "seckill_id 必填正整数（Number 或可 parse 字符串；非法 → 422「秒杀活动 ID 必填」，Controller 与 Service 双重校验）；country_code 可选多语言。"
							+ "id+company 查无 / UPDATE 0 行 → 422「未查询到更新数据」。**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（@Transactional）：活动 disabled=true、updated=now + 多语言 updateForSeckill（原值）+ rel_goods 全部 disabled=true"
							+ " + 删除 promotions_items_tag（tag_type=seckill_type，空白回退 normal）；AFTER_COMMIT EndCommittedEvent → job:138"
							+ " SalespersonItemsShelvesJob（default 队列；normal→seckill，其他→limited_time_sale）。**不删 Redis 秒杀库存**。PUT 触发 @ShopLog。"
							+ "@Activated(**Promotions.seckill.statusupdate** 大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.seckill.statusupdate",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsSeckillUpdateStatusBodyDoc.class),
											examples =
													@ExampleObject(
															name = "statusupdate-body",
															summary = "结束秒杀活动 1",
															value = "{\"seckill_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务/参数失败：data.status_code=422（秒杀活动 ID 必填 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSeckillUpdateStatusSuccessEnvelopeDoc.class,
													PromotionsSeckillUpdateStatusBizFailEnvelopeDoc.class,
													PromotionsSeckillUpdateStatusActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "结束成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "seckill_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"秒杀活动 ID 必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无/UPDATE 0 行（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.seckill.statusupdate】\","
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
	@Activated(routeAlias = "Promotions.seckill.statusupdate")
	@PutMapping(value = "/updatestatus", name = "秒杀状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateStatus(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Locale locale = Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		Map<String, Object> merged = mergeInput(request, body);
		Map<String, Object> jwt = readOperatorJwtMap(request);
		merged.put("company_id", readCompanyIdFromOperatorJwtMap(jwt));
		long seckillId = 0L;
		try {
			Object sidObj = merged.get("seckill_id");
			if (sidObj instanceof Number n) {
				seckillId = n.longValue();
			} else if (sidObj != null && StringUtils.hasText(sidObj.toString().trim())) {
				seckillId = Long.parseLong(sidObj.toString().trim());
			}
		} catch (NumberFormatException ignored) {
			seckillId = 0L;
		}
		if (seckillId <= 0L) {
			throw new BadRequestException(
					messageSource.getMessage("promotions.seckill.seckill_id_required", null, locale));
		}
		String langTag = resolveLangTag(request, merged);
		seckillActivityCreateService.updateStatus(merged, langTag);
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("status", Boolean.TRUE);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "秒杀商品列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 4 query：seckill_id（**类型化 Long：非数字 → 真实 HTTP 400「参数类型错误: seckill_id」**；null 允许 → 查无空形态）、"
							+ "page/pageSize（defaultValue 1/20；空白/非整数/＜1 → 422「参数非法」硬编码）、"
							+ "is_sku（宽松：缺失 → true；空白/0/false/off/no → false；其余 → true；**false → 固定页大小 2000、goods_id 去重、sort ASC、total_count=去重行数**）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**：查无 → **{list:\"\",activity:\"\"}（空字符串非数组）**；"
							+ "查有 → total_count/list（行 23-33 键：20 基础 + status/last_seconds/2 *_date 系统时区 + 目录命中 9 键，"
							+ "**activity_store 覆写为剩余库存**）+ activity（末行摘要 8 键，seckill_id 非 null 时）。"
							+ "副作用：无（只读 + SKU lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(**Promotions.seckill.item.list** 大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.seckill.item.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；查有 total_count/list/activity；查无 {list:\"\",activity:\"\"}。"
								+ "参数失败：data.status_code=422「参数非法」。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSeckillItemListSuccessEnvelopeDoc.class,
													PromotionsSeckillItemListBizFailEnvelopeDoc.class,
													PromotionsSeckillItemListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "商品列表（示意核心键；行全量见 PromotionsSeckillItemListRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"seckill_id\":1,\"item_id\":101,"
															+ "\"company_id\":1,\"seckill_type\":\"normal\",\"item_title\":\"口罩\",\"activity_price\":990,"
															+ "\"activity_store\":100,\"sales_store\":0,\"limit_num\":2,\"status\":\"in_sale\",\"last_seconds\":3600,"
															+ "\"created_date\":\"2026-12-04 08:00:00\",\"goods_id\":11,\"item_name\":\"口罩\"}],"
															+ "\"activity\":{\"seckill_id\":1,\"activity_price\":990,\"activity_store\":100,"
															+ "\"activity_start_time\":1765332000,\"activity_end_time\":1765339200,\"activity_release_time\":1765328400,"
															+ "\"status\":\"in_sale\",\"last_seconds\":3600}}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无（list/activity 为空字符串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":\"\",\"activity\":\"\"}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "分页非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数非法\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.seckill.item.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（GlobalExceptionHandler.handleTypeMismatch）：seckill_id 非数字（类型化 Long）→ "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: seckill_id\"}（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysParamTypeMismatchEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch-seckill-id",
												value = "{\"code\":400,\"msg\":\"参数类型错误: seckill_id\"}"))),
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
	@Parameter(in = ParameterIn.QUERY, name = "seckill_id",
			description = "秒杀活动 ID（类型化 Long；非数字 → 真实 400；缺失允许 → 查无空形态）",
			schema = @Schema(type = "integer", format = "int64"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "page",
			description = "页码（defaultValue 1；空白/非整数/＜1 → 嵌入 422「参数非法」）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize",
			description = "每页条数（defaultValue 20；校验同 page；is_sku=false 时强制 2000）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "is_sku",
			description = "SKU 维度开关（缺失 → true；空白/0/false/off/no（忽略大小写）→ false=goods 去重 sort ASC；其余 → true）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "Promotions.seckill.item.list")
	@GetMapping(value = "/getIteminfo", name = "秒杀商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSeckillItemList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "seckill_id", required = false) Long seckillId,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false, defaultValue = "20") String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(value = "is_sku", required = false) String isSkuRaw) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		int page = parsePositivePageParam(pageRaw);
		int pageSize = parsePositivePageParam(pageSizeRaw);
		boolean isSku = parseIsSkuFromLooseString(isSkuRaw);
		Map<String, Object> data =
				seckillActivityItemListService.getSeckillItemList(companyId, seckillId, page, pageSize, isSku);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parsePositivePageParam(String raw) {
		if (raw == null) {
			throw new BadRequestException("参数非法");
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			throw new BadRequestException("参数非法");
		}
		try {
			int v = Integer.parseInt(t);
			if (v < 1) {
				throw new BadRequestException("参数非法");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException("参数非法");
		}
	}

	private static boolean parseIsSkuFromLooseString(String raw) {
		if (raw == null) {
			return true;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return false;
		}
		if ("0".equalsIgnoreCase(t)) {
			return false;
		}
		String lower = t.toLowerCase();
		if ("false".equals(lower) || "off".equals(lower) || "no".equals(lower)) {
			return false;
		}
		return true;
	}

	@Operation(
			summary = "秒杀小程序码",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 取 JWT。"
							+ "入参 3 query：seckill_id（**不校验存在性/数字**，原样 trim 进 scene sid）、seckill_type（trim 后 normal→stype=1，**其他一律 2**）、"
							+ "distributor_id（trim 非空且非 0 → scene dtid，否则省略）。scene=sid=...&stype=...[&dtid=...] URL 编码，**>32 字符 → 422「参数非法」**。"
							+ "appid 取 weapp（company_id+template_name=yykweishop+未删除）authorizer_appid，查无/空 → 嵌入 **400**「当前账号未绑定公众号或小程序，请先授权绑定」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{code}}**，data.code 为 JPEG data URI（430px，page=pages/index，env=release）。"
							+ "第三方副作用：微信 getwxacodeunlimit（errcode 41030 → 422「小程序页面尚未发布或未通过审核」；其他 errmsg 透传 422）；本地只读。GET 不触发 @ShopLog。"
							+ "@Activated(**Promotions.seckill.wxcode** 大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.seckill.wxcode")
	@Parameter(
			name = "seckill_id",
			in = ParameterIn.QUERY,
			required = false,
			description = "秒杀活动 ID（可选字符串；不校验存在性/数字，trim 后原样进 scene sid；缺失 → sid= 空）",
			example = "1")
	@Parameter(
			name = "seckill_type",
			in = ParameterIn.QUERY,
			required = false,
			description = "秒杀类型（缺省 normal；trim 后 normal → scene stype=1，**其他任意值 → stype=2**）",
			schema = @Schema(type = "string", defaultValue = "normal", allowableValues = {"normal", "limited_time_sale"}),
			example = "normal")
	@Parameter(
			name = "distributor_id",
			in = ParameterIn.QUERY,
			required = false,
			description = "店铺 ID（缺省 0；trim 非空且非 0 → scene dtid=该值（不做数字校验）；0/空 → 省略 dtid）",
			schema = @Schema(type = "string", defaultValue = "0"),
			example = "5")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 code（JPEG data URI）。"
								+ "业务失败：data.status_code=422（参数非法 / 微信失败族）或 **400（未绑定授权）**，文案清单见 PromotionsSeckillWxcodeBizFailData。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSeckillWxcodeSuccessEnvelopeDoc.class,
													PromotionsSeckillWxcodeBizFailEnvelopeDoc.class,
													PromotionsSeckillWxcodeActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "生成成功（Base64 截断示意）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"code\":\"data:image/jpg;base64,/9j/4AAQSkZJRgABAQAAAQABAAD...\"}}"),
									@ExampleObject(
											name = "fail-scene",
											summary = "scene 超 32 字符（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数非法\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定小程序授权（嵌入 400）",
											value =
													"{\"data\":{\"message\":\"当前账号未绑定公众号或小程序，请先授权绑定\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "微信 41030 页面未发布（嵌入 422）",
											value = "{\"data\":{\"message\":\"小程序页面尚未发布或未通过审核\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.seckill.wxcode】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；微信运行时异常（非 WxErrorException）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "Promotions.seckill.wxcode")
	@GetMapping(value = "/wxcode", name = "秒杀小程序码")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSeckillWxaCode(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "seckill_id", required = false) String seckillIdRaw,
			@RequestParam(value = "seckill_type", required = false, defaultValue = "normal")
					String seckillTypeRaw,
			@RequestParam(value = "distributor_id", required = false, defaultValue = "0")
					String distributorIdRaw) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Map<String, Object> data =
				seckillActivityWxaCodeService.getSeckillWxaCode(
						companyId, seckillIdRaw, seckillTypeRaw, distributorIdRaw);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "搜索商品",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参（getParameter 直读）：**page/pageSize 必填**（缺失/非整数/page＜1 → 422「获取商品列表出错.」硬编码）；"
							+ "**activity_start_time/activity_end_time/activity_release_time 必填**（弹性秒/毫秒/yyyy-MM-dd 系统时区/datetime 固定 Asia/Shanghai；"
							+ "release≤start<end 否则 422）；seckill_type（缺省 normal）、distributor_id（CSV → guard shop_ids）、"
							+ "marketing_type+activity_id（**同传 → 按满减等 marketing guard 排除自身；否则秒杀 guard 排除自身**）；"
							+ "商品筛选透传 GoodsItemsListParamBuilder（item_name/keywords/item_bn/goods_bn/barcode/type/item_type/nospec/approve_status/audit_status/"
							+ "brand_id/special_type/store_gt・lt/price_gt・lt/store_status/is_gift/is_market/is_taobao/is_medicine/is_prescription/is_warning/"
							+ "rebate/rebate_type/supplier_id/supplier_name/item_source/item_holder/operate_source/from_page/pathSource/templates_id/"
							+ "consume_type/distributor_approve_status/created_time_start・end/is_sku 等；语义同商品列表端点）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：{list:{validItems,invalidItems}}"
							+ "（**逐 SKU 跨活动 guard 冲突行归 invalidItems**，行复用 GoodsItemsListRow）；端口早退 → {list:[],total_count:0}。"
							+ "副作用：无（只读 + 逐行 guard 查询）；GET 不触发 @ShopLog。"
							+ "@Activated(**Promotions.seckill.search.item.list** 大写原样) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "Promotions.seckill.search.item.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data {list:{validItems,invalidItems}} 或早退 {list:[],total_count:0}。"
								+ "参数失败：data.status_code=422（获取商品列表出错. / 时间文案族）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsSeckillSearchItemsSuccessEnvelopeDoc.class,
													PromotionsSeckillSearchItemsBizFailEnvelopeDoc.class,
													PromotionsSeckillSearchItemsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "选品分组（行仅示意部分键，全量见 GoodsItemsListRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":{\"validItems\":[{\"item_id\":101,\"goods_id\":11,"
															+ "\"item_name\":\"口罩\",\"price\":10000,\"approve_status\":\"onsale\"}],"
															+ "\"invalidItems\":[{\"item_id\":102,\"goods_id\":12,\"item_name\":\"冲突商品\"}]}}}"),
									@ExampleObject(
											name = "success-early-empty",
											summary = "端口早退（list []、total_count 0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}"),
									@ExampleObject(
											name = "fail-paging",
											summary = "page/pageSize 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取商品列表出错.\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-time",
											summary = "时间缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动时间必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【Promotions.seckill.search.item.list】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "page", required = true,
			description = "页码（**必填 ≥1 整数**；缺失/非整数/＜1 → 嵌入 422「获取商品列表出错.」）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
			description = "每页条数（**必填整数**；缺失/非整数 → 同 422）",
			schema = @Schema(type = "string"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "activity_start_time", required = true,
			description = "活动开始时间（**必填**；弹性秒/毫秒/yyyy-MM-dd/datetime；start≥end → 422「开始时间须早于结束时间」）",
			schema = @Schema(type = "string"), example = "2026-12-10 10:00:00")
	@Parameter(in = ParameterIn.QUERY, name = "activity_end_time", required = true,
			description = "活动结束时间（**必填**，格式同 start）",
			schema = @Schema(type = "string"), example = "2026-12-10 12:00:00")
	@Parameter(in = ParameterIn.QUERY, name = "activity_release_time", required = true,
			description = "活动发布时间（**必填**；release>start → 422「发布时间不能晚于开始时间」）",
			schema = @Schema(type = "string"), example = "2026-12-10 09:00:00")
	@Parameter(in = ParameterIn.QUERY, name = "seckill_type",
			description = "秒杀类型（缺省 normal；guard 用）",
			schema = @Schema(type = "string", defaultValue = "normal"), example = "normal")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id",
			description = "店铺 ID CSV（guard shop_ids 取正整数；亦透传商品列表 distributor 分支）",
			schema = @Schema(type = "string"), example = "5")
	@Parameter(in = ParameterIn.QUERY, name = "marketing_type",
			description = "满减等 marketing 类型（**与 activity_id 同传 → 走 marketing guard 排除自身**；否则秒杀 guard）",
			schema = @Schema(type = "string"), example = "full_minus")
	@Parameter(in = ParameterIn.QUERY, name = "activity_id",
			description = "编辑中的活动 ID（>0 时 guard 排除自身：marketing_id 或 exclude_seckill_id）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "keywords",
			description = "商品关键词（透传商品列表筛选：名称/货号模糊）",
			schema = @Schema(type = "string"), example = "口罩")
	@Parameter(in = ParameterIn.QUERY, name = "item_name",
			description = "商品名模糊（透传商品列表筛选）",
			schema = @Schema(type = "string"), example = "口罩")
	@Parameter(in = ParameterIn.QUERY, name = "is_sku",
			description = "SKU 维度（\"true\"（忽略大小写）→ SKU 行；否则 default 商品行）",
			schema = @Schema(type = "string"), example = "true")
	@Parameter(in = ParameterIn.QUERY, name = "operate_source",
			description = "来源（缺省 platform；supplier → 供应商分支）",
			schema = @Schema(type = "string"), example = "platform")
	@Activated(routeAlias = "Promotions.seckill.search.item.list")
	@GetMapping(value = "/search/items", name = "搜索商品")
	public ResponseEntity<ApiResult<Map<String, Object>>> searchItems(
			@Parameter(hidden = true) HttpServletRequest request) {
		Map<String, Object> jwt = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(jwt);
		Locale locale = Optional.ofNullable(LocaleContextHolder.getLocale()).orElse(Locale.SIMPLIFIED_CHINESE);
		Map<String, Object> data =
				seckillActivitySearchItemsService.searchItems(request, companyId, jwt, locale);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
