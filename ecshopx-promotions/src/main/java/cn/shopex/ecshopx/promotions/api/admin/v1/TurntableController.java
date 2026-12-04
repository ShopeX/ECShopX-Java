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
import cn.shopex.ecshopx.promotions.service.TurntableActivityListService;
import cn.shopex.ecshopx.promotions.service.TurntableConfigService;
import cn.shopex.ecshopx.promotions.service.TurntableLuckyDrawLogListService;
import cn.shopex.ecshopx.promotions.service.TurntableLogCountService;
import cn.shopex.ecshopx.promotions.service.export.TurntableLuckyDrawLogExportService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableCountActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableCountBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableCountSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableDetailActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableDownActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableDownBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableDownSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableLogExportActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableLogExportBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableCopyActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableCopyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableCopyBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableCopySuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableConfigActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableConfigBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableConfigSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableConfigSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableConfigSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableConfigSetBodyDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableConfigSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableLogExportSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableLogListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableLogListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.admin.v1.doc.PromotionsTurntableLogListSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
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
@Tag(name = "管理端-大转盘", description = "大转盘活动配置/详情/下架/统计/复制/日志导出（promotions turntable）")
@RestController("promotionsAdminV1Turntable")
@RequestMapping("/api/v1/promotions")
public class TurntableController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private final TurntableConfigService turntableConfigService;
	private final TurntableLuckyDrawLogExportService turntableLuckyDrawLogExportService;
	private final TurntableActivityListService turntableActivityListService;
	private final TurntableLogCountService turntableLogCountService;
	private final TurntableLuckyDrawLogListService turntableLuckyDrawLogListService;
	private final LangueProperties langueProperties;

	public TurntableController(
			TurntableConfigService turntableConfigService,
			TurntableLuckyDrawLogExportService turntableLuckyDrawLogExportService,
			TurntableActivityListService turntableActivityListService,
			TurntableLogCountService turntableLogCountService,
			TurntableLuckyDrawLogListService turntableLuckyDrawLogListService,
			LangueProperties langueProperties) {
		this.turntableConfigService = turntableConfigService;
		this.turntableLuckyDrawLogExportService = turntableLuckyDrawLogExportService;
		this.turntableActivityListService = turntableActivityListService;
		this.turntableLogCountService = turntableLogCountService;
		this.turntableLuckyDrawLogListService = turntableLuckyDrawLogListService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "大转盘配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：**新建/编辑双语义**——id 缺失/空白/0 → 新建；否则编辑。"
							+ "必填：begin_time/end_time（Unix 秒，无日期字符串；begin<end 且 end>now）、cost_value(>0)、limit_total/limit_day(非负，0=不限，"
							+ "total>0 时 day≤total)、prize_data（数组或 JSON 数组字符串；元素 name≤5 字/type 仅 thanks・points・coupon・coupons/"
							+ "probability 0～100 合计≤100/**至少一个 thanks**/points value>0/coupon(s) value+dailyStock 必填；兼容旧键 prize_title・prize_type・"
							+ "prize_value・prize_probability・daily_stock・stock）。**编辑：begin_time 强制沿用库内、cost_value 冻结库内值、已结束（now≥end）不可编辑、"
							+ "config_version 乐观锁必填等于库内值（UPDATE WHERE 带版本）**。activity_type 强制 wheel、cost_type=2、新建 area_id=0。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{result:true,id,config_version}}**（新建 1 / 编辑 db+1）。"
							+ "副作用（@Transactional）：INSERT/UPDATE lucky_draw_activity + 多语言 activity_name/intro；无异步任务。POST 触发 @ShopLog。"
							+ "本 POST 与 GET /turntableconfig（promotions.turntable.config.get）共用 mapping.name，operationId 用真实 alias 区分。"
							+ "@Activated(promotions.turntable.config.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.turntable.config.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsTurntableConfigSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "config-set-body",
															summary = "编辑活动 1（乐观锁版本 1；coupon+thanks 两奖项）",
													value =
													"{\"id\":1,\"config_version\":1,\"begin_time\":1765332000,\"end_time\":1765418400,\"cost_"
															+ "value\":10,\"limit_total\":3,\"limit_day\":1,\"activity_name\":\"双12大转盘\",\"intro\":\"转盘"
															+ "抽奖\",\"prize_data\":[{\"sort\":1,\"name\":\"满减券\",\"type\":\"coupon\",\"value\":\"10\","
															+ "\"probability\":10,\"dailyStock\":100},{\"sort\":2,\"name\":\"谢谢惠顾\",\"type\":\"thanks\""
															+ ",\"value\":null,\"probability\":90}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 result=true/id/config_version（新建 1、编辑 db+1）。"
								+ "业务/参数失败：data.status_code=422（文案清单见 PromotionsTurntableConfigSetBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsTurntableConfigSetSuccessEnvelopeDoc.class,
													PromotionsTurntableConfigSetBizFailEnvelopeDoc.class,
													PromotionsTurntableConfigSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "编辑成功（版本 1 → 2）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"result\":true,\"id\":1,\"config_version\":"
															+ "2}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "必填缺失类统一折叠（嵌入 422）",
											value = "{\"data\":{\"message\":\"请检查配置，必填项不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-conflict",
											summary = "乐观锁版本不等/UPDATE 0 行（嵌入 422）",
											value =
													"{\"data\":{\"message\":\"活动配置已被他人修改，请刷新后重试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-ended",
											summary = "已结束活动编辑（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动已结束，不可编辑\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-prize-range",
											summary = "奖项范围类错误（硬编码「; 」连接，嵌入 422）",
											value =
													"{\"data\":{\"message\":\"奖项[0]: name 不超过5字; 概率之和不得大于 100\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.turntable.config.set】\","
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
	@Activated(routeAlias = "promotions.turntable.config.set")
	@PostMapping(value = "/turntableconfig", name = "大转盘配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> setTurntableConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		merged.put("company_id", companyId);
		String langTag = resolveLangTag(request, merged);
		Map<String, Object> payload = turntableConfigService.setTurntableConfig(companyId, merged, langTag);
		return ResponseEntity.ok(ApiResult.ok(payload));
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

	private static long readOperatorId(Map<String, Object> ud) {
		Object v = ud.get("operator_id");
		if (v == null) {
			return 0L;
		}
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
			return id < 0L ? 0L : id;
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static long readMerchantId(Map<String, Object> ud) {
		Object v = ud.get("merchant_id");
		if (v == null) {
			return 0L;
		}
		try {
			long id = v instanceof Number n ? n.longValue() : Long.parseLong(v.toString().trim());
			return id < 0L ? 0L : id;
		} catch (NumberFormatException e) {
			return 0L;
		}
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
			summary = "大转盘配置",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 取 JWT。"
							+ "入参：id query 必填（缺失/空白/0 → 422「错误，id必传」；**非数字不报错 → data=[]**）；country_code query 可选（多语言后缀）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 双形态：命中 → 恒 15 键行"
							+ "（**prize_data/activity_template_config 为 DB 原始 JSON 字符串，不解析不富化**——与详情端点不同；activity_name/intro 多语言非空覆盖；"
							+ "config_version null → 1）；查无（含 id 非数字/负数）→ **空数组 []**。"
							+ "副作用：无（单行 SELECT + 多语言 SELECT）；GET 不触发 @ShopLog。"
							+ "本 GET 与 POST /turntableconfig（promotions.turntable.config.set）共用 mapping.name，operationId 用真实 alias 区分。"
							+ "@Activated(promotions.turntable.config.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.turntable.config.get")
	@Parameter(
			name = "id",
			in = ParameterIn.QUERY,
			required = true,
			description = "活动 ID（**必填**；缺失/空白/字符串 0 → 嵌入 422「错误，id必传」；非数字/负数 → 不报错，data=[]）",
			schema = @Schema(type = "string"),
			example = "1")
	@Parameter(
			name = "country_code",
			in = ParameterIn.QUERY,
			required = false,
			description = "多语言语言标签（可选；非空优先于请求头语言；决定 activity_name/intro 覆盖表后缀）",
			example = "zh-CN")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 命中 15 键行 / 查无或 id 非数字 → []。"
								+ "参数失败：data.status_code=422（错误，id必传）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsTurntableConfigSuccessEnvelopeDoc.class,
													PromotionsTurntableConfigBizFailEnvelopeDoc.class,
													PromotionsTurntableConfigActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（15 键；prize_data/模板配置为原始 JSON 字符串）",
value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"begin_time\":176"
															+ "5332000,\"end_time\":1765418400,\"cost_value\":10,\"activity_type\":\"wheel\",\"activity"
															+ "_name\":\"双12大转盘\",\"activity_template_config\":\"{\\\"gameConfig\\\":{\\\"backgroundCol"
															+ "or\\\":\\\"#FFEECC\\\"}}\",\"prize_data\":\"[{\\\"prize_id\\\":\\\"a1b2c3d4e5f6a7b8c9d0e"
															+ "1f2a3b4c5d6\\\",\\\"sort\\\":1,\\\"name\\\":\\\"满100减10券\\\",\\\"type\\\":\\\"coupon\\\""
															+ ",\\\"value\\\":\\\"10\\\",\\\"probability\\\":10,\\\"dailyStock\\\":100,\\\"prize_type\\"
															+ "\":\\\"coupon\\\",\\\"prize_probability\\\":10,\\\"prize_value\\\":\\\"10\\\",\\\"stock"
															+ "\\\":100},{\\\"prize_id\\\":\\\"b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6a1\\\",\\\"sort\\\":2,\\\""
															+ "name\\\":\\\"谢谢惠顾\\\",\\\"type\\\":\\\"thanks\\\",\\\"value\\\":\\\"\\\",\\\"probability"
															+ "\\\":90,\\\"prize_type\\\":\\\"thanks\\\",\\\"prize_probability\\\":90,\\\"prize_value\\"
															+ "\":\\\"\\\"}]\",\"intro\":null,\"config_version\":1,\"created\":1764806400,\"updated\":1"
															+ "764892800,\"limit_total\":3,\"limit_day\":1}}"),
									@ExampleObject(
											name = "empty",
											summary = "查无 / id 非数字（data 空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 缺失/空白/0（嵌入 422）",
											value = "{\"data\":{\"message\":\"错误，id必传\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.turntable.config.get】\","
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
	@Activated(routeAlias = "promotions.turntable.config.get")
	@GetMapping(value = "/turntableconfig", name = "大转盘配置")
	public ResponseEntity<ApiResult<Object>> getTurntableConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "id", required = false) String id) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		String langTag = resolveLangTag(request, mergeInput(request, Map.of()));
		Optional<Map<String, Object>> row = turntableConfigService.getTurntableConfig(companyId, id, langTag);
		Object payload = row.map(m -> (Object) m).orElseGet(Collections::emptyList);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "大转盘列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 6 query 全可选：page（缺省 1，非数字/＜1 回退 1）、pageSize（**驼峰命名**；缺省 10，非数字/＜1 回退）、"
							+ "activity_id（精确 id 筛选；空/0/非数字 → **忽略该筛选**，不报错）、activity_name（LIKE 模糊，%/_/\\ 转义；空/0 忽略）、"
							+ "status（notstart=begin_time>now / expire=end_time≤now / online=进行中；其他值忽略筛选）、"
							+ "country_code（经 mergeInput 读取，决定多语言 langTag；已知 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU，其余按 language-REGION 驼峰化查表，"
							+ "非法回退 zhCN；仅非空翻译覆盖 activity_name/intro）。"
							+ "**本端点无业务 422**（与详情/下架不同，activity_id 非法只忽略筛选）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list；"
							+ "行恒 16 键（15 DB 字段 + 计算 status），**activity_template_config/prize_data 为原始 DB JSON 字符串（未解析）**。"
							+ "排序：无 status → 进行中→未开始→已结束（组内 created DESC）；有 status → 仅 created DESC。"
							+ "副作用：无（只读 + 多语言 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.turntable.list.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.turntable.list.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行恒 16 键）。"
								+ "**无业务 422**（参数非法均忽略/回退）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsTurntableListSuccessEnvelopeDoc.class,
													PromotionsTurntableListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（行 16 键；template/prize 为原始 JSON 字符串）",
													value =
															"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"comp"
																	+ "any_id\":1,\"begin_time\":1765296000,\"end_time\":1765555200,\"cost_value\":10,\"activit"
																	+ "y_type\":\"wheel\",\"activity_name\":\"双12大转盘\",\"activity_template_config\":\"{\\\"game"
																	+ "Config\\\":{\\\"prizes\\\":[{\\\"prize_id\\\":\\\"a1\\\",\\\"name\\\":\\\"满100减10券\\\","
																	+ "\\\"type\\\":\\\"coupon\\\"}]}}\",\"prize_data\":\"[{\\\"prize_id\\\":\\\"a1\\\",\\\"sor"
																	+ "t\\\":1,\\\"name\\\":\\\"满100减10券\\\",\\\"type\\\":\\\"coupon\\\",\\\"value\\\":\\\"10\\"
																	+ "\",\\\"probability\\\":50,\\\"prize_type\\\":\\\"coupon\\\",\\\"prize_probability\\\":50"
																	+ ",\\\"prize_value\\\":\\\"10\\\"}]\",\"intro\":\"抽奖赢好礼\",\"config_version\":1,\"created\""
																	+ ":1764806400,\"updated\":1764806400,\"limit_total\":0,\"limit_day\":0,\"status\":\"online"
																	+ "\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（list []，total_count 0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.turntable.list.get】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "page",
			description = "页码（缺省 1；非数字/＜1 → 回退 1）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize",
			description = "每页条数（**驼峰命名 pageSize**，非 page_size；缺省 10；非数字 → 10，＜1 → 1）",
			schema = @Schema(type = "string", defaultValue = "10"), example = "10")
	@Parameter(in = ParameterIn.QUERY, name = "activity_id",
			description = "活动 ID 精确筛选（空串/0/非数字 → **忽略该筛选**，不报错；与详情端点的必填校验不同）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "activity_name",
			description = "活动名称模糊筛选（LIKE %值%，%/_/\\ 已转义；空串/0 → 忽略）",
			schema = @Schema(type = "string"), example = "双12")
	@Parameter(in = ParameterIn.QUERY, name = "status",
			description = "生命周期筛选：notstart 未开始（begin_time>now）/ expire 已结束（end_time≤now）/ online 进行中；其他值忽略筛选",
			schema = @Schema(type = "string", allowableValues = {"notstart", "expire", "online"}), example = "online")
	@Parameter(in = ParameterIn.QUERY, name = "country_code",
			description = "多语言语言标签（query 经 mergeInput 读取；已知 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU；其他合法 language-REGION 驼峰化查表；非法回退 zhCN）。仅非空翻译覆盖 activity_name/intro",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "promotions.turntable.list.get")
	@GetMapping(value = "/getturntableList", name = "大转盘列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDrawActivityList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "pageSize", required = false) String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) String activityId,
			@Parameter(hidden = true) @RequestParam(value = "activity_name", required = false) String activityName,
			@Parameter(hidden = true) @RequestParam(value = "status", required = false) String status) {
		Map<String, Object> ud = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(ud);
		String langTag = resolveLangTag(request, mergeInput(request, Map.of()));
		Map<String, Object> payload =
				turntableActivityListService.getDrawActivityList(
						companyId, pageRaw, pageSizeRaw, activityId, activityName, status, langTag);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "大转盘详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参：id query **必填正整数**（缺失/空白/0/≤0 → 422「错误，活动id必传」；非数字 → 422「活动ID格式错误」）；"
							+ "country_code（经 mergeInput 读取，决定多语言 langTag 覆盖 activity_name/intro）。"
							+ "查无 → 422「错误，id为：{id} 的活动不存在」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 15 键：prize_data DB JSON → 奖项数组"
							+ "（coupon/coupons 富化 prize_detail=卡券模板行/券包行，查无 []）；activity_template_config DB JSON → 对象 + "
							+ "**gameType=activity_type、gameConfig.prizes=奖项数组注入**；两 JSON 非法分别 422「奖项数据格式错误」/「活动模板配置格式错误」；"
							+ "config_version null → 1（乐观锁）。"
							+ "副作用：无（只读 + 卡券/券包 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.turntable.detail.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.turntable.detail.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 15 键（奖项/模板富化）。"
								+ "业务失败：data.status_code=422（id 必填/格式/查无/奖项数据格式错误/活动模板配置格式错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsTurntableDetailSuccessEnvelopeDoc.class,
													PromotionsTurntableDetailBizFailEnvelopeDoc.class,
													PromotionsTurntableDetailActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（15 键；coupon 奖项查无 prize_detail=[]；卡券行全量键见 DiscountCardListRow）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"begin_time\":1765296000,\"end_time\":1765555" +
													"200,\"cost_value\":10,\"activity_type\":\"wheel\",\"activity_name\":\"双12大转盘\",\"activity_template_config\":{\"ga" +
													"meType\":\"wheel\",\"gameConfig\":{\"prizes\":[{\"prize_id\":\"a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6\",\"sort\":1,\"nam" +
													"e\":\"满100减10券\",\"type\":\"coupon\",\"value\":\"10\",\"probability\":10,\"prize_type\":\"coupon\",\"prize_probability" +
													"\":10,\"prize_value\":\"10\",\"prize_detail\":[]}]}},\"prize_data\":[{\"prize_id\":\"a1b2c3d4e5f6a7b8c9d0e1f2a3b" +
													"4c5d6\",\"sort\":1,\"name\":\"满100减10券\",\"type\":\"coupon\",\"value\":\"10\",\"probability\":10,\"prize_type\":\"coupon" +
													"\",\"prize_probability\":10,\"prize_value\":\"10\",\"prize_detail\":[]}],\"intro\":null,\"config_version\":1,\"cre" +
													"ated\":1764806400,\"updated\":1764806400,\"limit_total\":0,\"limit_day\":0}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "活动查无（嵌入 422，id 回填）",
											value = "{\"data\":{\"message\":\"错误，id为：1 的活动不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.turntable.detail.get】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "id", required = true,
			description = "大转盘活动 ID（**必填正整数**；缺失/空白/0/≤0 → 嵌入 422「错误，活动id必传」；非数字 → 422「活动ID格式错误」）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "country_code", required = false,
			description = "国家码（决定多语言 langTag，非空覆盖 activity_name/intro；缺省请求语言）",
			schema = @Schema(type = "string"), example = "CN")
	@Activated(routeAlias = "promotions.turntable.detail.get")
	@GetMapping(value = "/getturntable", name = "大转盘详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getLuckyDrawDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "id", required = false) String id) {
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		String langTag = resolveLangTag(request, mergeInput(request, Map.of()));
		Map<String, Object> data = turntableConfigService.getLuckyDrawDetail(companyId, id, langTag);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "大转盘日志",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 3 query：activity_id **必填正整数**（缺失/空白/0/≤0 → 422「错误，活动id必传」；非数字 → 422「活动ID格式错误」）；"
							+ "page/page_size（缺省 1/20，最小 1，非数字回退缺省；注意键名 page_size）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count/list；"
							+ "**仅 status IN (SUCCESS, GRANT_FAILED)**（不含 PROCESSING/COST_FAILED，统一口径）；id ASC；"
							+ "行 8 键基础 + 条件 user_card_code/mobile（会员查有才写，null → 空串；本端点不掩码）。"
							+ "副作用：无（只读 + 会员摘要 lookup）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.turntable.log.list.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.turntable.log.list.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 8 键 + 条件会员字段）。"
								+ "参数失败：data.status_code=422（错误，活动id必传 / 活动ID格式错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsTurntableLogListSuccessEnvelopeDoc.class,
													PromotionsTurntableLogListBizFailEnvelopeDoc.class,
													PromotionsTurntableLogListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "日志（含条件会员字段）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"id\":1,\"company_id\":1,\"user_id\":2,\"prize_title\":\"满100减10券\","
															+ "\"prize_type\":\"coupon\",\"prize_value\":\"10\",\"created\":1764806400,"
															+ "\"act_id\":1,\"user_card_code\":\"C0001\",\"mobile\":\"13800138000\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无日志（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "activity_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"错误，活动id必传\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.turntable.log.list.get】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "activity_id", required = true,
			description = "大转盘活动 ID（**必填正整数**；缺失/空白/0/≤0 → 嵌入 422「错误，活动id必传」；非数字 → 422「活动ID格式错误」）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1；非数字回退 1；最小 1）",
			schema = @Schema(type = "string", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "page_size", required = false,
			description = "每页条数（**键名 page_size**；缺省 20；非数字回退 20；最小 1）",
			schema = @Schema(type = "string", defaultValue = "20"), example = "20")
	@Activated(routeAlias = "promotions.turntable.log.list.get")
	@GetMapping(value = "/getturntable_log/byid", name = "大转盘日志")
	public ResponseEntity<ApiResult<Map<String, Object>>> getLogStatistics(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) String activityId,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "page_size", required = false) String pageSizeRaw) {
		Map<String, Object> ud = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(ud);
		long actId = turntableConfigService.parseRequiredActivityId(activityId);
		Map<String, Object> data =
				turntableLuckyDrawLogListService.getLogStatistics(companyId, actId, pageRaw, pageSizeRaw);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "大转盘统计",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 query：activity_id **必填正整数**（缺失/空白/0/≤0 → 422「错误，活动id必传」；非数字 → 422「活动ID格式错误」，本地化）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 4 键 Long（null→0）："
							+ "total 抽奖总次数 / totalUser 参与人数去重 / totalGet 中奖次数（非 thanks）/ totalGetUser 中奖人数去重。"
							+ "COUNT 均带 company_id+act_id；查无活动不报错（各计数 0）。"
							+ "副作用：无（只读 COUNT ×4）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.turntable.log.count.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.turntable.log.count.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 4 键 Long。"
								+ "参数失败：data.status_code=422（错误，活动id必传 / 活动ID格式错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsTurntableCountSuccessEnvelopeDoc.class,
													PromotionsTurntableCountBizFailEnvelopeDoc.class,
													PromotionsTurntableCountActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "统计（恒 4 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total\":100,\"totalUser\":50,"
															+ "\"totalGet\":30,\"totalGetUser\":20}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无活动/无日志（各计数 0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total\":0,\"totalUser\":0,\"totalGet\":0,\"totalGetUser\":0}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "activity_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"错误，活动id必传\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.turntable.log.count.get】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "activity_id", required = true,
			description = "大转盘活动 ID（**必填正整数**；缺失/空白/0/≤0 → 嵌入 422「错误，活动id必传」；非数字 → 422「活动ID格式错误」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.turntable.log.count.get")
	@GetMapping(value = "/getturntable_count/byid", name = "大转盘统计")
	public ResponseEntity<ApiResult<Map<String, Object>>> getLogCount(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) String activityId) {
		Map<String, Object> ud = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(ud);
		long actId = turntableConfigService.parseRequiredActivityId(activityId);
		Map<String, Object> data = turntableLogCountService.getLogCount(companyId, actId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "活动下架",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。"
							+ "入参 1 query：activity_id **必填正整数**（缺失/空白/0/≤0 → 422「错误，活动id必传」；非数字 → 422「活动ID格式错误」；本地化）。"
							+ "id+company 查无 → 422「未查询到更新数据」；**now≥end_time → 422「活动已结束，不可再次结束」；now<begin_time → 422「仅进行中活动可手动结束」**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true）。"
							+ "副作用（@Transactional）：UPDATE end_time=now、updated=now WHERE id+company_id（0 行 → 422）；GET 不触发 @ShopLog。"
							+ "@Activated(promotions.turntable.down) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.turntable.down")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "业务失败：data.status_code=422（错误，活动id必传 / 活动ID格式错误 / 未查询到更新数据 / 活动已结束，不可再次结束 / 仅进行中活动可手动结束）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsTurntableDownSuccessEnvelopeDoc.class,
													PromotionsTurntableDownBizFailEnvelopeDoc.class,
													PromotionsTurntableDownActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "下架成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-in-progress",
											summary = "未开始活动（嵌入 422）",
											value = "{\"data\":{\"message\":\"仅进行中活动可手动结束\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-ended",
											summary = "已结束活动（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动已结束，不可再次结束\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.turntable.down】\","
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
	@Parameter(in = ParameterIn.QUERY, name = "activity_id", required = true,
			description = "大转盘活动 ID（**必填正整数**；缺失/空白/0/≤0 → 嵌入 422「错误，活动id必传」；非数字 → 422「活动ID格式错误」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.turntable.down")
	@GetMapping(value = "/down_lucky_draw/byid", name = "活动下架")
	public ResponseEntity<ApiResult<Map<String, Object>>> downLuckyDrawActivity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) String activityId) {
		Map<String, Object> ud = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(ud);
		turntableConfigService.downLuckyDrawActivity(companyId, activityId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "复制大转盘活动",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）。company_id 以 JWT 覆盖。"
							+ "JSON body（query 同名键等价合并，body 覆盖 query）：activity_id 必填正整数（**缺失时回退 id 键**；String.valueOf 后 trim 解析；"
							+ "缺失/空白/0/≤0 → 422「错误，活动id必传」；非数字 → 422「活动ID格式错误」）；country_code 可选多语言。id+company 查无 → 422「未查询到更新数据」。"
							+ "副本规则：名称=源名+\" 副本\"（源 null → 空串不加后缀）、area_id=0、cost_type=2 积分、activity_type=wheel、begin_time 沿用、"
							+ "**end_time 源已过期 → now+86400**、cost_value/limit_total/limit_day/模板配置/intro 沿用、**prize_data 逐项 prize_id 重生成（UUID 32 位）**"
							+ "（源 JSON 非法 → 422「奖项数据格式错误」）。**成功为标准 ApiResult {code:200,msg:success,data:{result:true,id,config_version:1}}**。"
							+ "副作用（@Transactional）：INSERT lucky_draw_activity + 多语言 applyAfterInsert；无异步任务。POST 触发 @ShopLog。"
							+ "@Activated(promotions.turntable.copy) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.turntable.copy",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PromotionsTurntableCopyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "copy-body",
															summary = "复制活动 1",
															value = "{\"activity_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 result=true/id/config_version=1。"
								+ "业务/参数失败：data.status_code=422（错误，活动id必传 / 活动ID格式错误 / 未查询到更新数据 / 奖项数据格式错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsTurntableCopySuccessEnvelopeDoc.class,
													PromotionsTurntableCopyBizFailEnvelopeDoc.class,
													PromotionsTurntableCopyActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "复制成功（新 ID 2、版本 1）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"result\":true,\"id\":2,\"config_version\":1}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "activity_id/id 缺失或 0（嵌入 422）",
											value = "{\"data\":{\"message\":\"错误，活动id必传\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "id+company 查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-prize",
											summary = "源奖项 JSON 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"奖项数据格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.turntable.copy】\","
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
	@Activated(routeAlias = "promotions.turntable.copy")
	@PostMapping(value = "/turntable/copy", name = "复制大转盘活动")
	public ResponseEntity<ApiResult<Map<String, Object>>> copyTurntable(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {
		Map<String, Object> merged = mergeInput(request, body);
		long companyId = readCompanyIdFromOperatorJwtMap(readOperatorJwtMap(request));
		String langTag = resolveLangTag(request, merged);
		Object rawId = merged.get("activity_id");
		if (rawId == null) {
			rawId = merged.get("id");
		}
		Map<String, Object> payload =
				turntableConfigService.copyTurntableActivity(
						companyId, rawId == null ? null : String.valueOf(rawId), langTag);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "活动日志导出",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期/解析失败 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map/空 Map →「未登录」；company_id 缺失/非数字/≤0 →「无权访问该API,非法访问！」；"
							+ "类级 unauthorized=true → 真实 401 包装信封 code=401001）；operator_id/merchant_id 缺失按 0 入队。"
							+ "入参 1 query：activity_id **必填正整数**（缺失/空白/0/≤0 → 422「错误，活动id必传」；非数字 → 422「活动ID格式错误」，本地化）。"
							+ "x-datapass-block 取 **请求 Header**（原样入 payload，异步 CSV 决定是否脱敏）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（Boolean true，任务已受理）："
							+ "**非 local profile → ASYNC Redis slow 队列**（EXPORT_FILE_JOB_LUCKDRAW_LOG）；**local profile → SYNC 当前请求内同步导出**；"
							+ "结果见导出记录列表（type=luckdrawlog）。supplierId 由 supplier 操作员查有判定。GET 不触发 @ShopLog。"
							+ "@Activated(promotions.turntable.log.export) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "promotions.turntable.log.export")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（任务已受理）。"
								+ "参数失败：data.status_code=422（错误，活动id必传 / 活动ID格式错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PromotionsTurntableLogExportSuccessEnvelopeDoc.class,
													PromotionsTurntableLogExportBizFailEnvelopeDoc.class,
													PromotionsTurntableLogExportActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-enqueued",
											summary = "导出任务已受理（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "activity_id 缺失/非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"错误，活动id必传\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【promotions.turntable.log.export】\","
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；supplier 查询/入队异常（local 下含同步导出异常）未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "activity_id", required = true,
			description = "大转盘活动 ID（**必填正整数**；缺失/空白/0/≤0 → 嵌入 422「错误，活动id必传」；非数字 → 422「活动ID格式错误」）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.HEADER, name = "x-datapass-block", required = false,
			description = "数据屏蔽开关（原样入 payload，异步 CSV 侧决定脱敏）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "promotions.turntable.log.export")
	@GetMapping(value = "/down_lucky_draw/export", name = "活动日志导出")
	public ResponseEntity<ApiResult<Map<String, Object>>> exportLog(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "activity_id", required = false) String activityId,
			@Parameter(hidden = true) @SuppressWarnings("unused") @RequestParam Map<String, String> allQueryParams) {
		Map<String, Object> ud = readOperatorJwtMap(request);
		long companyId = readCompanyIdFromOperatorJwtMap(ud);
		long operatorId = readOperatorId(ud);
		long merchantId = readMerchantId(ud);
		String datapass = request.getHeader("x-datapass-block");
		turntableLuckyDrawLogExportService.exportLog(companyId, operatorId, merchantId, activityId, datapass);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}
}
