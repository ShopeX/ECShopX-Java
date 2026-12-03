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

package cn.shopex.ecshopx.merchant.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantAuditGoodsUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantAuditGoodsUpdateBodyDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantAuditGoodsUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantAuthFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantAuthForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantBadRequestPlainEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantBizFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantDetailGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantDetailGetRowDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantDetailGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantDisabledUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantDisabledUpdateBodyDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantDisabledUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantForbiddenDingoEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantInfoGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantInfoGetRowDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantInfoGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantListRowDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantUpdateBodyDoc;
import cn.shopex.ecshopx.merchant.api.admin.v1.doc.MerchantUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.port.MerchantShopRoutePermissionPort;
import cn.shopex.ecshopx.merchant.port.ShopOperatorCompanyActivation;
import cn.shopex.ecshopx.merchant.port.ShopOperatorDatapassApplyPort;
import cn.shopex.ecshopx.merchant.port.ShopOperatorLogsWrite;
import cn.shopex.ecshopx.merchant.service.MerchantAuditGoodsUpdateService;
import cn.shopex.ecshopx.merchant.service.MerchantCreateService;
import cn.shopex.ecshopx.merchant.service.MerchantDataMasking;
import cn.shopex.ecshopx.merchant.service.MerchantDetailQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantDisabledUpdateService;
import cn.shopex.ecshopx.merchant.service.MerchantListParamValidator;
import cn.shopex.ecshopx.merchant.service.MerchantListQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantListRequestParamsResolver;
import cn.shopex.ecshopx.merchant.service.MerchantUpdateMerchantService;
import cn.shopex.ecshopx.merchant.web.MerchantDatapassBlockSupport;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@DingoResponse(resource = DingoResponse.ResourceStyle.DINGO)
@Tag(name = "管理端-商户", description = "商户列表/详情/创建/更新/禁用/审核商品（merchant admin）")
@RestController("merchantAdminV1Merchant")
@RequestMapping("/api/v1/merchant")
public class MerchantController {

	private static final String OPERATOR_JWT_USER_DATA =
			"cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA";

	private static final List<String> CREATE_MERCHANT_PARAM_KEYS = List.of(
			"main_category_selection",
			"settled_type",
			"merchant_name",
			"social_credit_code_id",
			"license_registered_address",
			"license_legal_representative",
			"contact_name",
			"contact_mobile",
			"legal_cert_id",
			"email",
			"bank_acct_type",
			"card_id_mask",
			"bank_name",
			"bank_mobile",
			"audit_goods",
			"license_url",
			"legal_certid_front_url",
			"legal_cert_id_back_url",
			"bank_card_front_url",
			"contract_url",
			"settled_succ_sendsms");

	private static final List<String> UPDATE_MERCHANT_PARAM_KEYS = List.of(
			"main_category_selection",
			"settled_type",
			"merchant_name",
			"social_credit_code_id",
			"license_registered_address",
			"license_legal_representative",
			"contact_name",
			"contact_mobile",
			"legal_cert_id",
			"email",
			"audit_goods",
			"license_url",
			"legal_certid_front_url",
			"legal_cert_id_back_url",
			"bank_card_front_url",
			"contract_url",
			"bank_acct_type",
			"card_id_mask",
			"bank_name",
			"bank_mobile");

	private final ObjectMapper objectMapper;
	private final ShopOperatorCompanyActivation shopOperatorCompanyActivation;
	private final MerchantCreateService merchantCreateService;
	private final MerchantAuditGoodsUpdateService merchantAuditGoodsUpdateService;
	private final MerchantDisabledUpdateService merchantDisabledUpdateService;
	private final MerchantUpdateMerchantService merchantUpdateMerchantService;
	private final ShopOperatorLogsWrite shopOperatorLogsWrite;
	private final ShopOperatorDatapassApplyPort shopOperatorDatapassApplyPort;
	private final MerchantShopRoutePermissionPort merchantShopRoutePermissionPort;
	private final MerchantListRequestParamsResolver merchantListRequestParamsResolver;
	private final MerchantListParamValidator merchantListParamValidator;
	private final MerchantListQueryService merchantListQueryService;
	private final MerchantDetailQueryService merchantDetailQueryService;

	public MerchantController(
			ObjectMapper objectMapper,
			ShopOperatorCompanyActivation shopOperatorCompanyActivation,
			MerchantCreateService merchantCreateService,
			MerchantAuditGoodsUpdateService merchantAuditGoodsUpdateService,
			MerchantDisabledUpdateService merchantDisabledUpdateService,
			MerchantUpdateMerchantService merchantUpdateMerchantService,
			ShopOperatorLogsWrite shopOperatorLogsWrite,
			ShopOperatorDatapassApplyPort shopOperatorDatapassApplyPort,
			MerchantShopRoutePermissionPort merchantShopRoutePermissionPort,
			MerchantListRequestParamsResolver merchantListRequestParamsResolver,
			MerchantListParamValidator merchantListParamValidator,
			MerchantListQueryService merchantListQueryService,
			MerchantDetailQueryService merchantDetailQueryService) {
		this.objectMapper = objectMapper;
		this.shopOperatorCompanyActivation = shopOperatorCompanyActivation;
		this.merchantCreateService = merchantCreateService;
		this.merchantAuditGoodsUpdateService = merchantAuditGoodsUpdateService;
		this.merchantDisabledUpdateService = merchantDisabledUpdateService;
		this.merchantUpdateMerchantService = merchantUpdateMerchantService;
		this.shopOperatorLogsWrite = shopOperatorLogsWrite;
		this.shopOperatorDatapassApplyPort = shopOperatorDatapassApplyPort;
		this.merchantShopRoutePermissionPort = merchantShopRoutePermissionPort;
		this.merchantListRequestParamsResolver = merchantListRequestParamsResolver;
		this.merchantListParamValidator = merchantListParamValidator;
		this.merchantListQueryService = merchantListQueryService;
		this.merchantDetailQueryService = merchantDetailQueryService;
	}

	@Operation(
			summary = "merchant.list",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "company_id 非数字 → NumberFormatException 未捕获 → 真实 500。"
							+ "**路由权限**（assertMerchantListAllowed）：source=salesperson_workwechat 豁免；check-superadmin-permission=false（缺省）且 operator_type 空/admin 豁免；"
							+ "其余按角色菜单别名校验，失败 → ForbiddenException「您没有此操作的权限」/staff 无角色「帐号没有绑定角色，请联系管理员添加」（HTTP 200 Dingo 403）。"
							+ "**入参全 query**（Accept-Language 头声明但未使用；语言取 country_code）：page/pageSize 必填（pageSize 别名 page_size，1～1000）；"
							+ "params 为 JSON 对象串（双重编码字符串解一层）：**仅 params 一个 query 键时内层字段不提升 → page 缺失 → 422「page 不能为空」**；"
							+ "与其他扁平键并存时合并（**扁平覆盖 JSON**）；非对象 → 422「请求体须为JSON对象」；解析失败 → 422「请求体JSON格式错误」。"
							+ "筛选：merchant_name/contact_name 模糊 LIKE（转义 \\ % _）、contact_mobile 精确匹配入驻申请 mobile 列原值（EXISTS 子查询）、"
							+ "time_start（别名 time_start[]）须 [开始,结束] 两值（Unix 秒 / yyyy-MM-dd HH:mm:ss / yyyy-MM-dd，Asia/Shanghai）→ created 范围。"
							+ "**@DataPass 敏感数据审计**：admin/商户主号/自配送员工豁免；其余账号 datapass 校验未通过 → request 属性 x-datapass-block=1，"
							+ "通过 → INSERT operator_data_pass_log（副作用）。datapass_block 回显优先级：query x-datapass-block → request 属性 →"
							+ " header X-Datapass-Block → 缺省 0；非 0/非空触发行内 contact_name/contact_mobile 两键脱敏。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键 total_count/list/datapass_block；"
							+ "行 26 固定 + 1 条件键（contact_mobile：settlement_apply_id 非空且申请 mobile 非空白时才有，列原值不解密）；"
							+ "**列表仅解密 legal_cert_id/bank_mobile**（card_id_mask 保持库内原值）；merchant_name 可被 country_code 译文覆盖；created DESC。"
							+ "副作用：仅 datapass 审计日志（其余只读）。"
							+ "@Activated(merchant.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 total_count/list/datapass_block。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入 / 您没有此操作的权限 /"
								+ " 帐号没有绑定角色，请联系管理员添加）、422（page 不能为空 / page 必须大于等于 1 / pageSize 不能为空 /"
								+ " pageSize 必须大于等于 1 / pageSize 必须在 1～1000 之间 / time_start 须包含开始与结束两个时间 /"
								+ " time_start 开始时间无效 / time_start 结束时间无效 / 请求体须为JSON对象 / 请求体JSON格式错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantListSuccessEnvelopeDoc.class,
													MerchantBizFailEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（行键节选，datapass_block=0 未脱敏）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"company_id\":1,"
															+ "\"settlement_apply_id\":1,\"merchant_name\":\"示例商户\",\"settled_type\":\"enterprise\","
															+ "\"contact_name\":\"张三\",\"legal_cert_id\":\"310000199001010000\",\"bank_mobile\":\"13800000000\","
															+ "\"audit_goods\":true,\"source\":\"h5\",\"disabled\":false,\"created\":1700000000,\"updated\":1700000000,"
															+ "\"contact_mobile\":\"13800000000\"}],\"datapass_block\":0}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "page 缺失/非数字（嵌入 422；仅 params 一个 query 键时同样触发）",
											value = "{\"data\":{\"message\":\"page 不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-pagesize",
											summary = "pageSize 超上限（嵌入 422）",
											value = "{\"data\":{\"message\":\"pageSize 必须在 1～1000 之间\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-timestart",
											summary = "time_start 非两值（嵌入 422）",
											value = "{\"data\":{\"message\":\"time_start 须包含开始与结束两个时间\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-route",
											summary = "路由权限不足（嵌入 403）",
											value = "{\"data\":{\"message\":\"您没有此操作的权限\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（未激活/路由权限）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 非数字（NumberFormatException）、"
								+ "DB/多语言表异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "page", required = true,
			description = "页码（**必填**，正整数，多值取首；缺失/空白/非数字 → 422「page 不能为空」；<1 → 422「page 必须大于等于 1」）",
			schema = @Schema(type = "integer", minimum = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = true,
			description = "每页条数（**必填**，1～1000，多值取首；优先于 page_size；缺失 → 422「pageSize 不能为空」；<1 → 422「pageSize 必须大于等于 1」；>1000 → 422「pageSize 必须在 1～1000 之间」）",
			schema = @Schema(type = "integer", minimum = "1", maximum = "1000"), example = "10")
	@Parameter(in = ParameterIn.QUERY, name = "page_size", required = false,
			description = "每页条数别名（pageSize 缺失时生效；校验同 pageSize）",
			schema = @Schema(type = "integer", minimum = "1", maximum = "1000"), example = "10")
	@Parameter(in = ParameterIn.QUERY, name = "params", required = false,
			description = "筛选参数 JSON 对象串（可选；双重编码字符串解一层）。**仅 params 一个 query 键时内层字段不提升 → page 缺失 → 422「page 不能为空」**；与其他扁平键并存时合并（扁平覆盖 JSON）；非对象 → 422「请求体须为JSON对象」；解析失败 → 422「请求体JSON格式错误」。内层可用键：page/pageSize/page_size/merchant_name/contact_name/contact_mobile/country_code/time_start",
			schema = @Schema(type = "string"),
			example = "{\"page\":1,\"pageSize\":10,\"merchant_name\":\"示例\"}")
	@Parameter(in = ParameterIn.QUERY, name = "merchant_name", required = false,
			description = "商户名称筛选（可选；trim 后模糊 LIKE，转义 \\ % _；空白忽略）",
			schema = @Schema(type = "string"), example = "示例商户")
	@Parameter(in = ParameterIn.QUERY, name = "contact_name", required = false,
			description = "联系人姓名筛选（可选；trim 后模糊 LIKE，转义 \\ % _；空白忽略）",
			schema = @Schema(type = "string"), example = "张三")
	@Parameter(in = ParameterIn.QUERY, name = "contact_mobile", required = false,
			description = "联系手机号筛选（可选；trim 后**精确匹配**入驻申请 mobile 列原值，EXISTS 子查询；空白忽略）",
			schema = @Schema(type = "string"), example = "13800000000")
	@Parameter(in = ParameterIn.QUERY, name = "country_code", required = false,
			description = "语言标签（可选；trim；缺省/空白 → zh-CN；归一化后查多语言表，仅 merchant_name 可被译文覆盖）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Parameter(in = ParameterIn.QUERY, name = "time_start", required = false,
			description = "创建时间范围（可选；别名 time_start[]；须 [开始,结束] **两值**：Unix 秒 / yyyy-MM-dd HH:mm:ss / yyyy-MM-dd，Asia/Shanghai；非两值 → 422「time_start 须包含开始与结束两个时间」；元素无效 → 422「time_start 开始时间无效/结束时间无效」；空数组忽略）→ created >= 开始 AND created <= 结束",
			array = @ArraySchema(schema = @Schema(type = "string")),
			example = "[\"2023-11-01\",\"2023-11-30\"]")
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "datapass 屏蔽标记回显（可选；原样字符串回显，优先级最高；非 0/非空触发 contact_name/contact_mobile 脱敏）",
			schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.HEADER, name = "X-Datapass-Block", required = false,
			description = "datapass 屏蔽标记回退通道（可选；trim 字符串；query x-datapass-block 与 request 属性均无时生效）",
			schema = @Schema(type = "string"), example = "0")
	@DataPass
	@Activated(routeAlias = "merchant.list")
	@GetMapping(value = "/list", name = "merchant.list")
	public ResponseEntity<ApiResult<Map<String, Object>>> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @SuppressWarnings("unused") @RequestHeader(value = HttpHeaders.ACCEPT_LANGUAGE, required = false)
					String acceptLanguage)
			throws IOException {
		Object rawJwt = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		merchantShopRoutePermissionPort.assertMerchantListAllowed(user);
		shopOperatorDatapassApplyPort.apply(request, user, "merchant.list");

		Map<String, Object> params = merchantListRequestParamsResolver.resolveToMap(request);
		merchantListParamValidator.validateFromMap(params);

		Object ccRaw = MerchantListParamValidator.scalarFrom(params.get("country_code"));
		String langTag = "zh-CN";
		if (ccRaw != null) {
			String t = ccRaw.toString().trim();
			if (StringUtils.hasText(t)) {
				langTag = t;
			}
		}

		Map<String, Object> body = merchantListQueryService.query(companyId, params, langTag);
		Object datapassEcho = MerchantDatapassBlockSupport.resolveEchoValue(request);
		body.put("datapass_block", datapassEcho);
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list = (List<Map<String, Object>>) body.get("list");
		MerchantDataMasking.applyListIfNeeded(list, MerchantDatapassBlockSupport.shouldMask(datapassEcho));

		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "merchant.detail.get",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "company_id 非数字 → NumberFormatException 未捕获 → 真实 500。"
							+ "path id：trim 后 parseLong 失败或 ≤0 → **真实 400 标准 ApiResult**「无效的商户ID」（类级 badRequest=NONE（缺省））。"
							+ "query action=edit（trim 比较）→ 编辑模式：**无 datapass_block 键且不脱敏**；其余值/缺省 → 默认模式。"
							+ "Accept-Language 归一化（缺省 zhCN）后查多语言表，仅 merchant_name 可被译文覆盖。"
							+ "**@DataPass 敏感数据审计**：admin/商户主号/自配送员工豁免；其余账号 datapass 校验未通过 → request 属性 x-datapass-block=1，"
							+ "通过 → INSERT operator_data_pass_log（副作用）。datapass_block 回显优先级：query x-datapass-block → request 属性 →"
							+ " header X-Datapass-Block → 缺省 0；非 0/非空触发 7 键脱敏（legal_cert_id/contact_mobile/bank_mobile/card_id_mask/"
							+ "legal_certid_front_url/legal_cert_id_back_url/bank_card_front_url）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为详情行：默认 30 固定键 + 2 条件键"
							+ "（mobile/contact_mobile：settlement_apply_id 非空且申请 mobile 非空时才有，列原值不解密）；"
							+ "legal_cert_id/card_id_mask/bank_mobile 库内密文先解密；类目 3 键恒在（选择节点 5 键）。"
							+ "商户查无 → 嵌入 422「商户数据查询失败」；存储类目 JSON 非法 → 嵌入 422（商户类目格式不正确/商户类目必填/商户类目级别不正确）。"
							+ "副作用：仅 datapass 审计日志（其余只读）。"
							+ "@Activated(merchant.detail.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.detail.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为详情行（默认 30 固定 + 2 条件键；edit 模式无 datapass_block）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入）、"
								+ "422（商户数据查询失败 / 商户类目格式不正确 / 商户类目必填 / 商户类目级别不正确）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantDetailGetSuccessEnvelopeDoc.class,
													MerchantBizFailEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantDetailGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情成功（默认模式全键，datapass_block=0 未脱敏）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"settlement_apply_id\":1,"
															+ "\"merchant_name\":\"示例商户\",\"contact_name\":\"张三\",\"settled_type\":\"enterprise\","
															+ "\"social_credit_code_id\":\"91310000MA1FL0000X\",\"license_registered_address\":\"上海市示例路 1 号\","
															+ "\"license_legal_representative\":\"张三\",\"legal_cert_id\":\"310000199001010000\","
															+ "\"email\":\"merchant@example.com\",\"bank_acct_type\":\"1\",\"card_id_mask\":\"6222020000000000000\","
															+ "\"bank_name\":\"示例银行\",\"bank_mobile\":\"13800000000\",\"license_url\":\"https://example.com/license.jpg\","
															+ "\"legal_certid_front_url\":\"https://example.com/front.jpg\",\"legal_cert_id_back_url\":\"https://example.com/back.jpg\","
															+ "\"bank_card_front_url\":\"https://example.com/bankcard.jpg\",\"contract_url\":\"https://example.com/contract.pdf\","
															+ "\"settled_succ_sendsms\":\"1\",\"audit_goods\":true,\"source\":\"h5\",\"disabled\":false,"
															+ "\"created\":1700000000,\"updated\":1700000000,\"mobile\":\"13800000000\",\"contact_mobile\":\"13800000000\","
															+ "\"main_category_selection\":[{\"category_id\":100,\"level\":3,\"name\":\"示例类目\",\"parent_id\":0,\"path\":\"0,100\"}],"
															+ "\"main_category_names\":[\"示例类目\"],\"main_category_resolved_level3_ids\":[100],\"datapass_block\":0}}"),
									@ExampleObject(
											name = "success-edit",
											summary = "action=edit 编辑模式（节选；无 datapass_block 键、不脱敏）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"merchant_name\":\"示例商户\","
															+ "\"legal_cert_id\":\"310000199001010000\",\"main_category_selection\":[],\"main_category_names\":[],"
															+ "\"main_category_resolved_level3_ids\":[]}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "商户查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"商户数据查询失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-category",
											summary = "存储类目 JSON 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"商户类目格式不正确\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.detail.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400 标准 ApiResult（类级 badRequest=NONE）：path id trim 后非数字或 ≤0 →「无效的商户ID」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantBadRequestPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-id",
												value = "{\"code\":400,\"msg\":\"无效的商户ID\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（未激活）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 非数字（NumberFormatException）、"
								+ "DB/多语言表异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "商户 ID（trim 后 parseLong 且 >0，否则真实 400「无效的商户ID」）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "action", required = false,
			description = "动作（可选；trim 后等于 edit → 编辑模式：无 datapass_block 键且不脱敏；其余值/缺省 → 默认模式）",
			schema = @Schema(type = "string"), example = "edit")
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "datapass 屏蔽标记回显（可选；原样字符串回显，优先级最高；非 0/非空触发 7 键脱敏）",
			schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.HEADER, name = "Accept-Language", required = false,
			description = "语言标签（可选；归一化为多语言表后缀，缺省/undefined/null/非法 → zhCN；仅 merchant_name 可被译文覆盖）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Parameter(in = ParameterIn.HEADER, name = "X-Datapass-Block", required = false,
			description = "datapass 屏蔽标记回退通道（可选；trim 字符串；query x-datapass-block 与 request 属性均无时生效）",
			schema = @Schema(type = "string"), example = "0")
	@DataPass
	@Activated(routeAlias = "merchant.detail.get")
	@GetMapping(value = "/detail/{id}", name = "merchant.detail.get")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id,
			@Parameter(hidden = true) @RequestParam(value = "action", required = false) String action,
			@Parameter(hidden = true) @RequestHeader(value = HttpHeaders.ACCEPT_LANGUAGE, required = false) String acceptLanguage) {
		Object rawJwt = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		String tid = id == null ? "" : id.trim();
		long merchantId;
		try {
			merchantId = Long.parseLong(tid);
		} catch (NumberFormatException ex) {
			throw new BadRequestException("无效的商户ID");
		}
		if (merchantId <= 0) {
			throw new BadRequestException("无效的商户ID");
		}

		shopOperatorDatapassApplyPort.apply(request, user, "merchant.detail.get");
		Map<String, Object> result = merchantDetailQueryService.buildDetailRow(merchantId, acceptLanguage);

		if ("edit".equals(action == null ? "" : action.trim())) {
			return ResponseEntity.ok(ApiResult.ok(result));
		}
		result.put("datapass_block", MerchantDatapassBlockSupport.resolveEchoValue(request));
		if (MerchantDatapassBlockSupport.shouldMask(result.get("datapass_block"))) {
			MerchantDataMasking.applyDetail(result);
		}
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "修改商户禁用状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "company_id 非数字 → NumberFormatException 未捕获 → 真实 500。"
							+ "path id：trim 后 parseLong 失败或 ≤0 → **真实 400 标准 ApiResult**「无效的商户ID」（类级 badRequest=NONE（缺省））。"
							+ "入参仅 1 键 disabled（**必填**），双通道：query/form 首值与 application/json body 同名键等价，**JSON body 覆盖（显式 null 也覆盖为 null）**；"
							+ "布尔 true/false 或字符串 \"true\"/\"false\" 有效；缺失/null/空白/其他值（含数字 1/0）→ 嵌入 422「禁用状态必填」；"
							+ "JSON 非对象 → 嵌入 422「请求体须为JSON对象」；解析失败 → 嵌入 422「请求体JSON格式错误」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "商户查无 → 422「未查询到更新数据」。"
							+ "副作用：UPDATE merchant SET disabled WHERE id（无 @Transactional；不校验 company 归属，不检查影响行数）。"
							+ "@Activated(merchant.disabled.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.disabled.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "修改商户禁用状态请求体（仅 disabled 键，必填；同名 query/form 参数等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MerchantDisabledUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"disabled\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入）、"
								+ "422（禁用状态必填 / 请求体须为JSON对象 / 请求体JSON格式错误 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantDisabledUpdateSuccessEnvelopeDoc.class,
													MerchantBizFailEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantDisabledUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "disabled 缺失/无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"禁用状态必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "商户查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.disabled.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400 标准 ApiResult（类级 badRequest=NONE）：path id trim 后非数字或 ≤0 →「无效的商户ID」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantBadRequestPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-id",
												value = "{\"code\":400,\"msg\":\"无效的商户ID\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（未激活）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 非数字（NumberFormatException）也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "商户 ID（trim 后 parseLong 且 >0，否则真实 400「无效的商户ID」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "merchant.disabled.update")
	@PostMapping(value = "/disabled/update/{id}", name = "修改商户禁用状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateMerchantDisabled(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		Object rawJwt = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		String tid = id == null ? "" : id.trim();
		long merchantId;
		try {
			merchantId = Long.parseLong(tid);
		} catch (NumberFormatException ex) {
			throw new BadRequestException("无效的商户ID");
		}
		if (merchantId <= 0) {
			throw new BadRequestException("无效的商户ID");
		}

		merchantDisabledUpdateService.updateByMerchantId(merchantId, readDisabledRaw(request));
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "修改审核商品状态",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**。"
							+ "path id：trim 后 parseLong 失败或 ≤0 → **真实 400 标准 ApiResult**「无效的商户ID」（类级 badRequest=NONE（缺省））。"
							+ "入参仅 1 键 audit_goods（**必填**），双通道：query/form 首值与 application/json body 同名键等价，**JSON body 覆盖（显式 null 也覆盖为 null）**；"
							+ "布尔 true/false 或字符串 \"true\"/\"false\" 有效；缺失/null/空白/其他值 → 嵌入 422「审核商品状态必填」；"
							+ "JSON 非对象 → 嵌入 422「请求体须为JSON对象」；解析失败 → 嵌入 422「请求体JSON格式错误」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "商户查无 → 422「未查询到更新数据」。"
							+ "副作用：UPDATE merchant SET audit_goods WHERE id（无 @Transactional；不校验 company 归属，不检查影响行数）。"
							+ "@Activated(merchant.audit.goods.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.audit.goods.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "修改审核商品状态请求体（仅 audit_goods 键，必填；同名 query/form 参数等价，JSON body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MerchantAuditGoodsUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"audit_goods\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入）、"
								+ "422（审核商品状态必填 / 请求体须为JSON对象 / 请求体JSON格式错误 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantAuditGoodsUpdateSuccessEnvelopeDoc.class,
													MerchantBizFailEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantAuditGoodsUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "audit_goods 缺失/无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"审核商品状态必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "商户查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.audit.goods.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400 标准 ApiResult（类级 badRequest=NONE）：path id trim 后非数字或 ≤0 →「无效的商户ID」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantBadRequestPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-id",
												value = "{\"code\":400,\"msg\":\"无效的商户ID\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（未激活）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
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
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "商户 ID（trim 后 parseLong 且 >0，否则真实 400「无效的商户ID」）",
			schema = @Schema(type = "string"), example = "1")
	@Activated(routeAlias = "merchant.audit.goods.update")
	@PostMapping(value = "/auditgoods/update/{id}", name = "修改审核商品状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateMerchantAuditGoods(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id) {
		Object rawJwt = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		String tid = id == null ? "" : id.trim();
		long merchantId;
		try {
			merchantId = Long.parseLong(tid);
		} catch (NumberFormatException ex) {
			throw new BadRequestException("无效的商户ID");
		}
		if (merchantId <= 0) {
			throw new BadRequestException("无效的商户ID");
		}

		merchantAuditGoodsUpdateService.updateByMerchantId(merchantId, readAuditGoodsRaw(request));
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "商户信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**；"
							+ "company_id 非数字 → NumberFormatException 未捕获 → 真实 500。"
							+ "**无显式 query/path/body 入参**；merchant_id 取 **Operator JWT**：null/空白/≤0 → 嵌入 422「商户ID不能为空」；"
							+ "非数字 → **真实 400 标准 ApiResult**「无效的商户ID」（类级 badRequest=NONE（缺省））。"
							+ "Accept-Language 归一化（缺省 zhCN）后查多语言表，仅 merchant_name 可被译文覆盖。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为详情行：29 固定键 + 2 条件键"
							+ "（mobile/contact_mobile：settlement_apply_id 非空且申请 mobile 非空时才有，列原值不解密）；"
							+ "legal_cert_id/card_id_mask/bank_mobile 库内密文先解密；类目 3 键恒在（选择节点 5 键）。"
							+ "**无 @DataPass：无 datapass_block 键、不脱敏、无审计日志**。"
							+ "商户查无 → 嵌入 422「商户数据查询失败」；存储类目 JSON 非法 → 嵌入 422（商户类目格式不正确/商户类目必填/商户类目级别不正确）。"
							+ "副作用：无（只读）。"
							+ "@Activated(merchant.info.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.info.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为详情行（29 固定 + 2 条件键；无 datapass_block、不脱敏）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入）、"
								+ "422（商户ID不能为空 / 商户数据查询失败 / 商户类目格式不正确 / 商户类目必填 / 商户类目级别不正确）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantInfoGetSuccessEnvelopeDoc.class,
													MerchantBizFailEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantInfoGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "商户信息成功（全键节选；无 datapass_block）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"settlement_apply_id\":1,"
															+ "\"merchant_name\":\"示例商户\",\"contact_name\":\"张三\",\"settled_type\":\"enterprise\","
															+ "\"social_credit_code_id\":\"91310000MA1FL0000X\",\"license_registered_address\":\"上海市示例路 1 号\","
															+ "\"license_legal_representative\":\"张三\",\"legal_cert_id\":\"310000199001010000\","
															+ "\"email\":\"merchant@example.com\",\"bank_acct_type\":\"1\",\"card_id_mask\":\"6222020000000000000\","
															+ "\"bank_name\":\"示例银行\",\"bank_mobile\":\"13800000000\",\"license_url\":\"https://example.com/license.jpg\","
															+ "\"legal_certid_front_url\":\"https://example.com/front.jpg\",\"legal_cert_id_back_url\":\"https://example.com/back.jpg\","
															+ "\"bank_card_front_url\":\"https://example.com/bankcard.jpg\",\"contract_url\":\"https://example.com/contract.pdf\","
															+ "\"settled_succ_sendsms\":\"1\",\"audit_goods\":true,\"source\":\"h5\",\"disabled\":false,"
															+ "\"created\":1700000000,\"updated\":1700000000,\"mobile\":\"13800000000\",\"contact_mobile\":\"13800000000\","
															+ "\"main_category_selection\":[{\"category_id\":100,\"level\":3,\"name\":\"示例类目\",\"parent_id\":0,\"path\":\"0,100\"}],"
															+ "\"main_category_names\":[\"示例类目\"],\"main_category_resolved_level3_ids\":[100]}}"),
									@ExampleObject(
											name = "fail-merchantid",
											summary = "JWT merchant_id 缺失/空白/≤0（嵌入 422）",
											value = "{\"data\":{\"message\":\"商户ID不能为空\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "商户查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"商户数据查询失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.info.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400 标准 ApiResult（类级 badRequest=NONE）：JWT merchant_id 非数字 →「无效的商户ID」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantBadRequestPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-id",
												value = "{\"code\":400,\"msg\":\"无效的商户ID\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（未激活）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JWT company_id 非数字（NumberFormatException）、"
								+ "DB/多语言表异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.HEADER, name = "Accept-Language", required = false,
			description = "语言标签（可选；归一化为多语言表后缀，缺省/undefined/null/非法 → zhCN；仅 merchant_name 可被译文覆盖）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Activated(routeAlias = "merchant.info.get")
	@GetMapping(value = "/info", name = "商户信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> getInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestHeader(value = HttpHeaders.ACCEPT_LANGUAGE, required = false) String acceptLanguage) {
		Object rawJwt = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		long merchantId = parseMerchantIdFromJwtUser(user.get("merchant_id"));
		Map<String, Object> result = merchantDetailQueryService.buildDetailRow(merchantId, acceptLanguage);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "更新商户",
			description =
					"鉴权面 admin：AdminAuth 拦截器（缺失/非法 Authorization、token 过期 → 真实 401 Dingo 信封；checkUserAuth 失败 → 真实 403 标准 ApiResult）"
							+ "+ Operator JWT（属性缺失/非 Map → UnauthorizedException「未登录」，类级 unauthorized=false（缺省）→ **真实 401 标准 ApiResult {code:401,msg}**）；"
							+ "company_id null/≤0 → ForbiddenException「未激活」、公司查无/禁用 → 「未激活或者被禁止登入」——均 **HTTP 200 Dingo data.status_code=403**。"
							+ "path id：trim 后 parseLong 失败或 ≤0 → **真实 400 标准 ApiResult**「无效的商户ID」（类级 badRequest=NONE（缺省））。"
							+ "入参双通道：query/form（含 key[] 数组变体）与 application/json body 同名等价，**JSON body 覆盖 query/form**；"
							+ "白名单恒 20 键（见 MerchantUpdateBody），全部可选，仅提交且非 null 的键参与 UPDATE；"
							+ "JSON 非对象 → 嵌入 422「请求体须为JSON对象」；解析失败 → 嵌入 422「请求体JSON格式错误」。"
							+ "校验：contact_mobile 须 CN 手机号；legal_cert_id trim 后 18 位；bank_acct_type=\"2\" 且同时提交 bank_mobile 非空须 CN 手机号；"
							+ "audit_goods 归一 !\"false\"（其余含 null → true）；main_category_selection 校验主类目/级别 2/3。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "商户查无/UPDATE 0 行 → 422「未查询到更新数据」；手机号被其他申请占用 → 422「账号的手机号已经存在，请确认后再重试」；"
							+ "被其他商户登录账号占用 → 422「该手机号已被使用」。"
							+ "副作用（@Transactional）：UPDATE merchant（legal_cert_id/card_id_mask/bank_mobile 加密存储）+ "
							+ "contact_mobile 提交时同步 UPDATE merchant_settlement_apply.mobile + merchant_name 按 Accept-Language 写多语言表"
							+ "（outside_item_multi_lang_mod_lang_{suffix} DELETE+INSERT，缺省 zhCN）+ 操作日志（失败吞掉，IP 取 X-Forwarded-For 首段）。"
							+ "@Activated(merchant.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "merchant.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description =
									"更新商户请求体（20 键白名单，全部可选；同名 query/form 参数等价，JSON body 覆盖。"
											+ "Content-Type 含 application/json 时读取 body；否则仅取 query/form）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MerchantUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"merchant_name\":\"示例商户\",\"contact_name\":\"李四\",\"contact_mobile\":\"13800138000\","
																			+ "\"main_category_selection\":[{\"category_id\":1001,\"level\":2}],\"audit_goods\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：403（未激活 / 未激活或者被禁止登入）、"
								+ "422（请求体须为JSON对象 / 请求体JSON格式错误 / 未查询到更新数据 / 手机号格式不正确，请确认后再重试 / 身份证号码必须是18位 /"
								+ " 银行预留手机号格式不正确，请确认后再重试 / 账号的手机号已经存在，请确认后再重试 / 该手机号已被使用 /"
								+ " 商户类目必填 / 商户类目不存在或不可用 / 请选择管理分类下的商户类目 / 商户类目级别不正确 / 商户类目格式不正确）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantUpdateSuccessEnvelopeDoc.class,
													MerchantBizFailEnvelopeDoc.class,
													MerchantForbiddenDingoEnvelopeDoc.class,
													MerchantUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "商户查无/UPDATE 0 行（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号格式错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"手机号格式不正确，请确认后再重试\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-forbidden",
											summary = "未激活（嵌入 403）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":403}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【merchant.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400 标准 ApiResult（类级 badRequest=NONE）：path id trim 后非数字或 ≤0 →「无效的商户ID」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantBadRequestPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "bad-id",
												value = "{\"code\":400,\"msg\":\"无效的商户ID\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器缺失/非法 Authorization、token 过期/解析失败 → Dingo 信封 "
								+ "{data:{message,status_code:401}}（message 固定英文句或「登录验证错误」，无 code 键）；"
								+ "方法内 Operator JWT 属性缺失抛 UnauthorizedException，unauthorized=false（缺省）→ 标准 ApiResult {code:401,msg:\"未登录\"}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"未登录\"}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。"
								+ "业务层 ForbiddenException（未激活）不走本形态（HTTP 200 Dingo 403）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantAuthForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"用户信息错误，checkUserAuth\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；如多语言分表不存在等 DB 异常。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.PATH, name = "id", required = true,
			description = "商户 ID（trim 后 parseLong 且 >0，否则真实 400「无效的商户ID」）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.HEADER, name = "Accept-Language", required = false,
			description = "多语言标签（仅 merchant_name 提交时用于多语言分表后缀，如 zh-CN→zhCN；缺省/非法→zhCN。证据：OutsideMultiLangTableSupport.normalizeLangTableSuffix）",
			schema = @Schema(type = "string"), example = "zh-CN")
	@Parameter(in = ParameterIn.HEADER, name = "X-Forwarded-For", required = false,
			description = "客户端 IP 链（仅操作日志取首段；缺省用 remoteAddr。不影响业务）",
			schema = @Schema(type = "string"), example = "203.0.113.1")
	@Activated(routeAlias = "merchant.update")
	@PostMapping(value = "/{id}", name = "更新商户")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateMerchant(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id,
			@Parameter(hidden = true) @RequestHeader(value = HttpHeaders.ACCEPT_LANGUAGE, required = false) String acceptLanguage)
			throws IOException {
		Object rawJwt = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);

		String tid = id == null ? "" : id.trim();
		long merchantId;
		try {
			merchantId = Long.parseLong(tid);
		} catch (NumberFormatException ex) {
			throw new BadRequestException("无效的商户ID");
		}
		if (merchantId <= 0) {
			throw new BadRequestException("无效的商户ID");
		}

		Map<String, Object> merged = collectUpdateMerchantParams(request);
		merchantUpdateMerchantService.update(merchantId, companyId, merged, acceptLanguage);

		long operatorId = toLong(ud.get("operator_id"));
		Map<String, Object> logCtx = new LinkedHashMap<>();
		logCtx.put("company_id", companyId);
		logCtx.put("operator_id", (int) operatorId);
		logCtx.put("request_uri", "/api/v1/merchant/" + tid);
		logCtx.put("ip", clientIp(request));
		try {
			logCtx.put("params", objectMapper.writeValueAsString(merged));
		} catch (Exception e) {
			logCtx.put("params", merged.toString());
		}
		logCtx.put("operator_name", "更新商户");
		logCtx.put("log_type", "operator");
		Object merchantIdObj = ud.get("merchant_id");
		if (merchantIdObj != null) {
			logCtx.put(
					"merchant_id",
					merchantIdObj instanceof Number n ? n.longValue() : Long.parseLong(merchantIdObj.toString()));
		}
		try {
			shopOperatorLogsWrite.addLogs(logCtx);
		} catch (Exception ignored) {
		}

		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Activated(routeAlias = "merchant.create")
	@PostMapping(name = "新增商户")
	public ResponseEntity<ApiResult<Map<String, Object>>> createMerchant(
			HttpServletRequest request,
			@RequestHeader(value = HttpHeaders.ACCEPT_LANGUAGE, required = false) String acceptLanguage)
			throws IOException {
		Map<String, Object> params = collectCreateMerchantParams(request);

		Object raw = request.getAttribute(OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> user = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : ud.entrySet()) {
			user.put(String.valueOf(e.getKey()), e.getValue());
		}
		Object companyObj = user.get("company_id");
		if (companyObj == null) {
			throw new ForbiddenException("未激活");
		}
		long companyId = toLong(companyObj);
		if (companyId <= 0) {
			throw new ForbiddenException("未激活");
		}
		shopOperatorCompanyActivation.assertShopOperatorCompanyActive(companyId);
		params.put("company_id", companyId);
		params.put("source", "admin");
		params.put("disabled", false);

		Map<String, Object> data = merchantCreateService.createMerchant(params, resolveMerchantLangTag(request));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String resolveMerchantLangTag(HttpServletRequest request) {
		String[] vs = request.getParameterValues("country_code");
		if (vs != null && vs.length > 0 && StringUtils.hasText(vs[0].trim())) {
			return vs[0].trim();
		}
		return "zh-CN";
	}

	private Map<String, Object> collectCreateMerchantParams(HttpServletRequest request) throws IOException {
		Map<String, Object> merged = new LinkedHashMap<>();
		for (String key : CREATE_MERCHANT_PARAM_KEYS) {
			String[] vals = request.getParameterValues(key);
			if (vals == null || vals.length == 0) {
				vals = request.getParameterValues(key + "[]");
			}
			if (vals != null && vals.length > 0) {
				if (vals.length == 1) {
					merged.put(key, vals[0]);
				} else {
					merged.put(key, new ArrayList<>(Arrays.asList(vals)));
				}
			}
		}
		String ct = request.getContentType();
		if (ct != null) {
			String ctl = ct.toLowerCase(Locale.ROOT);
			if (ctl.contains("application/json")) {
				byte[] buf = StreamUtils.copyToByteArray(request.getInputStream());
				if (buf.length > 0) {
					Map<String, Object> jsonMap = objectMapper.readValue(buf, new TypeReference<Map<String, Object>>() {});
					for (String k : CREATE_MERCHANT_PARAM_KEYS) {
						if (jsonMap.containsKey(k)) {
							merged.put(k, jsonMap.get(k));
						}
					}
				}
			}
		}
		return merged;
	}

	private Map<String, Object> collectUpdateMerchantParams(HttpServletRequest request) throws IOException {
		Map<String, Object> merged = new LinkedHashMap<>();
		for (String key : UPDATE_MERCHANT_PARAM_KEYS) {
			String[] vals = request.getParameterValues(key);
			if (vals == null || vals.length == 0) {
				vals = request.getParameterValues(key + "[]");
			}
			if (vals != null && vals.length > 0) {
				if (vals.length == 1) {
					merged.put(key, vals[0]);
				} else {
					merged.put(key, new ArrayList<>(Arrays.asList(vals)));
				}
			}
		}
		String ct = request.getContentType();
		if (ct != null) {
			String ctl = ct.toLowerCase(Locale.ROOT);
			if (ctl.contains("application/json")) {
				byte[] buf = StreamUtils.copyToByteArray(request.getInputStream());
				if (buf.length > 0) {
					try {
						JsonNode root = objectMapper.readTree(buf);
						if (!root.isObject()) {
							throw new ResourceException("请求体须为JSON对象");
						}
						ObjectNode obj = (ObjectNode) root;
						for (String k : UPDATE_MERCHANT_PARAM_KEYS) {
							if (obj.has(k)) {
								merged.put(k, objectMapper.convertValue(obj.get(k), Object.class));
							}
						}
					} catch (ResourceException e) {
						throw e;
					} catch (JsonProcessingException e) {
						throw new ResourceException("请求体JSON格式错误");
					}
				}
			}
		}
		return merged;
	}

	private Object readAuditGoodsRaw(HttpServletRequest request) {
		Object base = null;
		String[] vals = request.getParameterValues("audit_goods");
		if (vals != null && vals.length > 0) {
			base = vals[0];
		} else {
			base = request.getParameter("audit_goods");
		}

		String ct = request.getContentType();
		if (ct == null || !ct.toLowerCase(Locale.ROOT).contains("application/json")) {
			return base;
		}
		try {
			byte[] buf = StreamUtils.copyToByteArray(request.getInputStream());
			if (buf.length == 0) {
				return base;
			}
			JsonNode root = objectMapper.readTree(buf);
			if (!root.isObject()) {
				throw new ResourceException("请求体须为JSON对象");
			}
			if (root.has("audit_goods")) {
				JsonNode ag = root.get("audit_goods");
				if (ag.isNull()) {
					base = null;
				} else if (ag.isBoolean()) {
					base = ag.booleanValue();
				} else if (ag.isNumber()) {
					if (ag.isIntegralNumber()) {
						base = ag.longValue();
					} else {
						base = ag.doubleValue();
					}
				} else if (ag.isTextual()) {
					base = ag.asText();
				} else {
					base = objectMapper.convertValue(ag, Object.class);
				}
			}
		} catch (ResourceException e) {
			throw e;
		} catch (IOException e) {
			throw new ResourceException("请求体JSON格式错误");
		}
		return base;
	}

	private Object readDisabledRaw(HttpServletRequest request) {
		Object base = null;
		String[] vals = request.getParameterValues("disabled");
		if (vals != null && vals.length > 0) {
			base = vals[0];
		} else {
			base = request.getParameter("disabled");
		}

		String ct = request.getContentType();
		if (ct == null || !ct.toLowerCase(Locale.ROOT).contains("application/json")) {
			return base;
		}
		try {
			byte[] buf = StreamUtils.copyToByteArray(request.getInputStream());
			if (buf.length == 0) {
				return base;
			}
			JsonNode root = objectMapper.readTree(buf);
			if (!root.isObject()) {
				throw new ResourceException("请求体须为JSON对象");
			}
			if (root.has("disabled")) {
				JsonNode d = root.get("disabled");
				if (d.isNull()) {
					base = null;
				} else if (d.isBoolean()) {
					base = d.booleanValue();
				} else if (d.isNumber()) {
					if (d.isIntegralNumber()) {
						base = d.longValue();
					} else {
						base = d.doubleValue();
					}
				} else if (d.isTextual()) {
					base = d.asText();
				} else {
					base = objectMapper.convertValue(d, Object.class);
				}
			}
		} catch (ResourceException e) {
			throw e;
		} catch (IOException e) {
			throw new ResourceException("请求体JSON格式错误");
		}
		return base;
	}

	private static long parseMerchantIdFromJwtUser(Object merchantIdObj) {
		if (merchantIdObj == null) {
			throw new ResourceException("商户ID不能为空");
		}
		if (merchantIdObj instanceof String s) {
			String t = s.trim();
			if (t.isEmpty()) {
				throw new ResourceException("商户ID不能为空");
			}
			long merchantId;
			try {
				merchantId = Long.parseLong(t);
			} catch (NumberFormatException ex) {
				throw new BadRequestException("无效的商户ID");
			}
			if (merchantId <= 0) {
				throw new ResourceException("商户ID不能为空");
			}
			return merchantId;
		}
		if (merchantIdObj instanceof Number n) {
			long v = n.longValue();
			if (v <= 0) {
				throw new ResourceException("商户ID不能为空");
			}
			return v;
		}
		String t = merchantIdObj.toString().trim();
		if (t.isEmpty()) {
			throw new ResourceException("商户ID不能为空");
		}
		long merchantId;
		try {
			merchantId = Long.parseLong(t);
		} catch (NumberFormatException ex) {
			throw new BadRequestException("无效的商户ID");
		}
		if (merchantId <= 0) {
			throw new ResourceException("商户ID不能为空");
		}
		return merchantId;
	}

	private static long toLong(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}

	private static String clientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(xff)) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr() != null ? request.getRemoteAddr() : "";
	}
}
