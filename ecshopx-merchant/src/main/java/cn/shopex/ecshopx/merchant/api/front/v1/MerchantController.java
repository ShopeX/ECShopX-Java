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

package cn.shopex.ecshopx.merchant.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontBaseSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontLoginBodyDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontLoginSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontLoginBizFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontPasswordResetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontPasswordResetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontSettlementSaveBodyDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontSettlementSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontSettlementSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontAuditstatusSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontAuditstatusBizFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontSettlementDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontSettlementDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontSettlementStepSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontSettlementStepBizFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontTypeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontTypeListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontMerchantJwtUnauthorizedDingoEnvelopeDoc;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import cn.shopex.ecshopx.merchant.api.front.v1.doc.MerchantFrontUnauthorizedPlainEnvelopeDoc;
import cn.shopex.ecshopx.merchant.service.MerchantBaseSettingQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.merchant.service.MerchantTypeVisibleListQueryService;
import cn.shopex.ecshopx.merchant.service.MerchantSettlementApplyDetailQueryService;
import cn.shopex.ecshopx.merchant.service.wxapp.MerchantSettlementApplyMemberResolveService;
import cn.shopex.ecshopx.merchant.service.wxapp.MerchantSettlementApplyProgressService;
import cn.shopex.ecshopx.merchant.service.wxapp.MerchantWxappAuthAttributes;
import cn.shopex.ecshopx.merchant.service.wxapp.MerchantWxappLoginService;
import cn.shopex.ecshopx.merchant.service.wxapp.MerchantWxappPasswordResetService;
import cn.shopex.ecshopx.merchant.service.wxapp.MerchantWxappSettlementApplyAuditstatusService;
import cn.shopex.ecshopx.merchant.service.wxapp.MerchantWxappSettlementApplySaveService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
    resource = DingoResponse.ResourceStyle.DINGO,
    badRequest = DingoResponse.BadRequestStyle.DINGO_400
)
@Tag(name = "H5-商户", description = "商家登录/入驻/基础设置（merchant front）")
@RestController("merchantFrontV1Merchant")
@RequestMapping("/api/v1/h5app/wxapp/merchant")
public class MerchantController {

	private final MerchantWxappLoginService merchantWxappLoginService;
	private final MerchantWxappPasswordResetService merchantWxappPasswordResetService;
	private final MerchantWxappSettlementApplySaveService merchantWxappSettlementApplySaveService;
	private final MerchantBaseSettingQueryService merchantBaseSettingQueryService;
	private final MerchantWxappSettlementApplyAuditstatusService merchantWxappSettlementApplyAuditstatusService;
	private final MerchantSettlementApplyDetailQueryService merchantSettlementApplyDetailQueryService;
	private final MerchantSettlementApplyProgressService merchantSettlementApplyProgressService;
	private final MerchantSettlementApplyMemberResolveService merchantSettlementApplyMemberResolveService;
	private final MerchantTypeVisibleListQueryService merchantTypeVisibleListQueryService;
	private final LangueProperties langueProperties;

	public MerchantController(
			MerchantWxappLoginService merchantWxappLoginService,
			MerchantWxappPasswordResetService merchantWxappPasswordResetService,
			MerchantWxappSettlementApplySaveService merchantWxappSettlementApplySaveService,
			MerchantBaseSettingQueryService merchantBaseSettingQueryService,
			MerchantWxappSettlementApplyAuditstatusService merchantWxappSettlementApplyAuditstatusService,
			MerchantSettlementApplyDetailQueryService merchantSettlementApplyDetailQueryService,
			MerchantSettlementApplyProgressService merchantSettlementApplyProgressService,
			MerchantSettlementApplyMemberResolveService merchantSettlementApplyMemberResolveService,
			MerchantTypeVisibleListQueryService merchantTypeVisibleListQueryService,
			LangueProperties langueProperties) {
		this.merchantWxappLoginService = merchantWxappLoginService;
		this.merchantWxappPasswordResetService = merchantWxappPasswordResetService;
		this.merchantWxappSettlementApplySaveService = merchantWxappSettlementApplySaveService;
		this.merchantBaseSettingQueryService = merchantBaseSettingQueryService;
		this.merchantWxappSettlementApplyAuditstatusService = merchantWxappSettlementApplyAuditstatusService;
		this.merchantSettlementApplyDetailQueryService = merchantSettlementApplyDetailQueryService;
		this.merchantSettlementApplyProgressService = merchantSettlementApplyProgressService;
		this.merchantSettlementApplyMemberResolveService = merchantSettlementApplyMemberResolveService;
		this.merchantTypeVisibleListQueryService = merchantTypeVisibleListQueryService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "商家登录",
			description =
					"鉴权面公开：方法无 @FrontAuth/@FrontNoAuth（拦截器不介入，security=[] 文档标注）。"
							+ "**入参特例（不走 merge）**：mobile/vcode/company_id 3 键 body containsKey 优先（null 也占用）→ query 回退；"
							+ "Origin 头覆写 origin；company_id 空值形态（null/false/0/\"\"/\"0\"）时经 Origin 域名解析补齐。"
							+ "校验：企业 ID 不能为空 / 手机号不能为空 / 请输入正确的手机号 / 短信验证码不能为空（均嵌入 422）；"
							+ "merchant_login 短信码消费（不匹配 → 422 短信验证码错误）。"
							+ "入驻申请行复用（company_id+mobile）或新建（平台 status=false → 422 平台不支持商户入驻；插入失败 → 422 提交失败，请重试；"
							+ "新建 audit_status=1/disabled=true/source=h5/agree_agreement=true）。"
							+ "**成功恒 {data:{token:商户 HS256 JWT}}（无 code/msg 键；sub=merchantaccount_{id}，claims account_id/company_id/mobile/operator_type=user）**。"
							+ "副作用：merchant_settlement_apply 插入（首次）；短信码消费；签发 JWT。密钥缺失 → 500。",
			operationId = "h5app.wxapp.merchant.login",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "登录入参（@FlexibleBody required=false；3 键 body 优先 query 回退；mobile/vcode 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MerchantFrontLoginBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body",
														summary = "手机号 + 短信码 + 公司",
														value = "{\"mobile\":\"13800138000\",\"vcode\":\"123456\",\"company_id\":\"1\"}"),
												@ExampleObject(
														name = "body-origin",
														summary = "company_id 缺省（Origin 域名解析补齐）",
														value = "{\"mobile\":\"13800138000\",\"vcode\":\"123456\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功恒 {data:{token}}（**无 code/msg**）；业务失败 → {data:{message,status_code:422}}"
								+ "（企业 ID 不能为空/手机号不能为空/请输入正确的手机号/短信验证码不能为空/短信验证码错误/平台不支持商户入驻/提交失败，请重试）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantFrontLoginSuccessEnvelopeDoc.class,
													MerchantFrontLoginBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "登录成功（JWT 节选示意）",
											value = "{\"data\":{\"token\":\"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJtZXJjaGFudGFjY291bnRfMSJ9.sig\"}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "短信码错误（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"短信验证码错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；如商户 JWT 密钥缺失 IllegalStateException。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(type = "object"),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@PostMapping(value = "/login", name = "商家登录")
	public ResponseEntity<Map<String, Object>> login(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestHeader(value = "Origin", required = false) String origin,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		return ResponseEntity.ok(merchantWxappLoginService.loginWxapp(body, request, origin));
	}

	@Operation(
			summary = "获取商户基础设置",
			description =
					"鉴权面公开：**方法级 @FrontNoAuth**（security=[]；拦截器租户解析失败 → 真实 401 **标准 ApiResult**）。"
							+ "company_id 取拦截器属性（须 Integer；缺失 → 方法内 UnauthorizedException → 真实 401 {code:401,msg:无权访问该API,非法访问！}——"
							+ "**类级 DingoResponse unauthorized 缺省 false，原文透出、非 Dingo 信封**）。**无业务入参**。"
							+ "从全量商户基础设置取 **3 键子集**：display_on_pc（String 缺省 \"false\"）/settled_type（String 数组缺省 []）/content（String 缺省 \"\"）。"
							+ "只读（配置 + 域名信息），无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.merchant.basesetting")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data 恒 3 键子集。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantFrontBaseSettingSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有配置",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"display_on_pc\":\"true\",\"settled_type\":[\"personal\",\"enterprise\"],\"content\":\"<p>入驻协议</p>\"}}"),
									@ExampleObject(
											name = "success-defaults",
											summary = "无配置（默认值）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"display_on_pc\":\"false\",\"settled_type\":[],\"content\":\"\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 **标准 ApiResult（非 Dingo）**：租户解析失败/company_id 属性缺失 → {code:401,msg:原文案}（data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantFrontUnauthorizedPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"无权访问该API,非法访问！\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(type = "object"),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(value = "/basesetting", name = "获取商户基础设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getBaseSetting(@Parameter(hidden = true) HttpServletRequest request) {
		Object attr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		if (!(attr instanceof Integer companyId)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		Map<String, Object> full = merchantBaseSettingQueryService.getBaseSetting(companyId.longValue());

		LinkedHashMap<String, Object> subset = new LinkedHashMap<>();
		Object displayOnPc = full.get("display_on_pc");
		subset.put("display_on_pc", displayOnPc != null ? String.valueOf(displayOnPc) : "false");

		Object settledRaw = full.get("settled_type");
		List<String> settledList = new ArrayList<>();
		if (settledRaw instanceof List<?> list) {
			for (Object o : list) {
				settledList.add(String.valueOf(o));
			}
		}
		subset.put("settled_type", settledList);

		Object contentVal = full.get("content");
		String contentStr =
				contentVal == null
						? ""
						: (contentVal instanceof String cs ? cs : String.valueOf(contentVal));
		subset.put("content", contentStr);

		return ResponseEntity.ok(ApiResult.ok(subset));
	}

	@Operation(
			summary = "商户入驻当前步骤",
			description =
					"鉴权面 front：方法级 @FrontAuth（**商城会员 JWT**，沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001）。"
							+ "claims.company_id/user_id 正 Long；ECX-10617 按 user_id 查/建申请行。**无业务入参**。"
							+ "步骤判定：未禁用 → 4（**未同意协议时补写 agree_agreement——GET 写副作用**）；有 license_url → 3；"
							+ "settled_type+类目齐 → 2；否则 1。申请行缺失/跨公司 → 嵌入 422 获取账号信息失败。"
							+ "**成功 data 恒 1 键 {step}（Integer 1–4）**。",
			operationId = "h5app.wxapp.merchant.settlementapply.step")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data={step}（1–4）；失败 {data:{message,status_code:422}}（获取账号信息失败/平台不支持商户入驻/提交失败，请重试）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantFrontSettlementStepSuccessEnvelopeDoc.class,
													MerchantFrontSettlementStepBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "当前步骤",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"step\":1}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "申请行缺失（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"获取账号信息失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：拦截器 JWT 缺失/非法 → Dingo 401001；claims 校验失败 → 标准 ApiResult {code:401,msg:Unable to authenticate user.}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantFrontUnauthorizedPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"Unable to authenticate user.\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(type = "object"),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/settlementapply/step", name = "商户入驻当前步骤")
	public ResponseEntity<ApiResult<Map<String, Integer>>> getSettlementApplyStep(@Parameter(hidden = true) HttpServletRequest request) {
		MerchantWxappAuthAttributes auth = resolveMemberSettlementAuth(request);
		int step =
				merchantSettlementApplyProgressService.resolveProgressStepWithSideEffects(
						auth.companyId(), auth.accountId());
		Map<String, Integer> data = new LinkedHashMap<>();
		data.put("step", step);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "商户类型列表",
			description =
					"鉴权面：**商户 JWT 过滤器强制**（MerchantWxappJwtAuthenticationFilter 对本 GET 路径显式启用——"
							+ "**方法级 @FrontNoAuth 不豁免该过滤器**；security=[] 文档标注真实商户 Bearer 要求，见必填 Authorization 参数）。"
							+ "Bearer 缺失/非法/claims/申请行校验失败 → 真实 401 Dingo 401001。"
							+ "**page/page_size 必填**（缺失/非法 → 嵌入 422 当前页数为大于0的整数 / 每页数量为1-50的整数）；"
							+ "parent_id 缺省 0（负数/非整数 → 嵌入 400 无效的 parent_id）；name 模糊过滤；country_code 优先 Accept-Language。"
							+ "**parent_id=0 时仅返回有可见子类的一级类型**（无子类 → 0/[]）；parent_id>0 直查该父级分页。"
							+ "**成功 data 恒 {total_count,list}**；行 10 键（name 多语言）。只读，无副作用。",
			operationId = "h5app.wxapp.merchant.type.list",
			parameters = {
				@Parameter(name = "Authorization", in = ParameterIn.HEADER, required = true,
						description = "Bearer <商户 JWT>（登录端点签发；过滤器校验签名/claims/申请行）",
						schema = @Schema(type = "string"), example = "Bearer eyJhbGciOiJIUzI1NiJ9.example.token"),
				@Parameter(name = "page", in = ParameterIn.QUERY, required = true,
						description = "页码（必填正整数；缺失/非法 → 422 当前页数为大于0的整数）",
						schema = @Schema(type = "string"), example = "1"),
				@Parameter(name = "page_size", in = ParameterIn.QUERY, required = true,
						description = "每页条数（必填 1–50；缺失/非法/超界 → 422 每页数量为1-50的整数）",
						schema = @Schema(type = "string"), example = "20"),
				@Parameter(name = "parent_id", in = ParameterIn.QUERY, required = false,
						description = "父类型 ID（缺省 0=有可见子类的一级类型；>0 直查该父级；负数/非整数 → 400）",
						schema = @Schema(type = "string", defaultValue = "0"), example = "0"),
				@Parameter(name = "name", in = ParameterIn.QUERY, required = false,
						description = "类型名模糊过滤（trim；空白忽略）",
						schema = @Schema(type = "string")),
				@Parameter(name = "country_code", in = ParameterIn.QUERY, required = false,
						description = "语言标签（优先于 Accept-Language；非法回落默认 zh-CN）",
						schema = @Schema(type = "string"), example = "zh-CN")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data={total_count,list}（行 10 键）；失败 {data:{message,status_code:422|400}}"
								+ "（当前页数为大于0的整数/每页数量为1-50的整数/无效的 parent_id）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantFrontTypeListSuccessEnvelopeDoc.class,
													MerchantFrontTypeListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一级类型（有可见子类）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"company_id\":1,\"name\":\"餐饮\",\"parent_id\":0,"
													+ "\"path\":\"0\",\"sort\":0,\"level\":1,\"created\":1700000000,\"updated\":0,\"is_show\":1}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无可见子类（0/[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "分页参数缺失（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"当前页数为大于0的整数\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description = "真实 HTTP 401：商户 JWT 过滤器直写 Dingo（固定 Unable to authenticate user. / 401001）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantFrontMerchantJwtUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(type = "object"),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@FrontNoAuth
	@GetMapping(value = "/type/list", name = "商户类型列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getVisibleTypeList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(hidden = true) @RequestParam(value = "page_size", required = false) String pageSizeRaw,
			@Parameter(hidden = true) @RequestParam(value = "parent_id", required = false, defaultValue = "0") String parentIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "name", required = false) String name,
			@Parameter(hidden = true) @RequestParam(value = "country_code", required = false) String countryCode) {
		Object attr = request.getAttribute(MerchantWxappAuthAttributes.REQUEST_ATTR);
		if (!(attr instanceof MerchantWxappAuthAttributes auth)) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		int page = parseWxappPage(pageRaw);
		int pageSize = parseWxappPageSize(pageSizeRaw);
		long parentId = parseParentIdForVisibleTypeList(parentIdRaw);
		String nameContains =
				(name == null || name.isBlank()) ? null : name.trim();
		String langTag =
				StringUtils.hasText(countryCode)
						? langueProperties.resolveToSupportedTag(countryCode.trim())
						: RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				merchantTypeVisibleListQueryService.queryVisibleTypeListPaged(
						auth.companyId(), parentId, nameContains, langTag, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static int parseWxappPage(String pageRaw) {
		if (pageRaw == null || pageRaw.isBlank()) {
			throw new ResourceException("当前页数为大于0的整数");
		}
		try {
			int v = Integer.parseInt(pageRaw.trim());
			if (v < 1) {
				throw new ResourceException("当前页数为大于0的整数");
			}
			return v;
		} catch (NumberFormatException ex) {
			throw new ResourceException("当前页数为大于0的整数");
		}
	}

	private static int parseWxappPageSize(String pageSizeRaw) {
		if (pageSizeRaw == null || pageSizeRaw.isBlank()) {
			throw new ResourceException("每页数量为1-50的整数");
		}
		try {
			int v = Integer.parseInt(pageSizeRaw.trim());
			if (v < 1 || v > 50) {
				throw new ResourceException("每页数量为1-50的整数");
			}
			return v;
		} catch (NumberFormatException ex) {
			throw new ResourceException("每页数量为1-50的整数");
		}
	}

	private static long parseParentIdForVisibleTypeList(String parentIdRaw) {
		if (parentIdRaw == null) {
			return 0L;
		}
		String t = parentIdRaw.trim();
		if (t.isEmpty()) {
			return 0L;
		}
		try {
			long v = Long.parseLong(t);
			if (v < 0) {
				throw new BadRequestException("无效的 parent_id");
			}
			return v;
		} catch (NumberFormatException ex) {
			throw new BadRequestException("无效的 parent_id");
		}
	}

	@Operation(
			summary = "保存商户入驻信息",
			description =
					"鉴权面 front：方法级 @FrontAuth（**商城会员 JWT**，沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001）。"
							+ "claims.company_id/user_id 正 Long；ECX-10617 按 user_id 查/建申请行（平台关闭 → 422 平台不支持商户入驻）。"
							+ "合并：query/form 铺底 → JSON body 覆盖（无 Origin 覆写）。"
							+ "**path step 三分支**：1=入驻类型+类目（settled_type 须平台白名单；类目 goods port 校验）；"
							+ "2=执照/法人/联系人/银行 15 键（18 位校验、查重、主操作员手机号占用检查；legal_cert_id/card_id_mask/bank_mobile 加密存储）；"
							+ "3=submit 确认（disabled=false；审核失败态回置审核中）。"
							+ "前置：已过审不可改（422）；平台关闭（422）；step 超进度（422 入驻信息填写步骤错误）；审核中态 step1/2 保存置 disabled=true。"
							+ "**成功恒 {data:{status:true}}（无 code/msg）**。副作用：申请行按 step 字段集更新；进度解析副作用；可能自动新建申请行。",
			operationId = "h5app.wxapp.merchant.settlementapply.save",
			parameters = {
				@Parameter(name = "step", in = ParameterIn.PATH, required = true,
						description = "入驻步骤（1 类型类目 / 2 执照银行 / 3 提交审核；其他或超进度 → 422 入驻信息填写步骤错误）",
						schema = @Schema(type = "string"), example = "1")
			},
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "入驻入参（@FlexibleBody required=false；按 step 分支键集见 schema；query 铺底 body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MerchantFrontSettlementSaveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "body-step1",
														summary = "步骤 1：类型+类目",
														value = "{\"settled_type\":\"enterprise\",\"main_category_selection\":[{\"category_id\":1,\"level\":3}]}"),
												@ExampleObject(
														name = "body-step2",
														summary = "步骤 2：执照+银行（对公）",
														value = "{\"license_registered_address\":\"世纪大道100号\",\"license_legal_representative\":\"张三\",\"merchant_name\":\"某某商户\","
																+ "\"social_credit_code_id\":\"91310000MA1FL0000X\",\"contact_name\":\"张三\",\"contact_mobile\":\"13800138000\","
																+ "\"legal_cert_id\":\"310101199001011234\",\"license_url\":\"https://cdn.example.com/l.png\","
																+ "\"legal_certid_front_url\":\"https://cdn.example.com/f.png\",\"legal_cert_id_back_url\":\"https://cdn.example.com/b.png\","
																+ "\"bank_acct_type\":\"1\",\"card_id_mask\":\"6222000000000000\",\"bank_name\":\"某某银行\"}"),
												@ExampleObject(
														name = "body-step3",
														summary = "步骤 3：确认提交",
														value = "{\"submit\":true}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功恒 {data:{status:true}}；失败 {data:{message,status_code:422}}（按 step 分支文案族穷尽见 MerchantFrontSettlementSaveBizFailEnvelope 类注释）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantFrontSettlementSaveSuccessEnvelopeDoc.class,
													MerchantFrontSettlementSaveBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "步骤错误（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"入驻信息填写步骤错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：拦截器 JWT 缺失/非法 → Dingo 401001；claims 校验失败 → 标准 ApiResult {code:401,msg:Unable to authenticate user.}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantFrontUnauthorizedPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"Unable to authenticate user.\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(type = "object"),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(value = "/settlementapply/{step}", name = "保存商户入驻信息")
	public ResponseEntity<Map<String, Object>> saveSettlementApply(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("step") String step,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> queryOrForm = FlexibleHttpServletParameterMap.toObjectMap(request);
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>(queryOrForm);
		if (body != null) {
			for (Map.Entry<String, Object> e : body.entrySet()) {
				merged.put(e.getKey(), e.getValue());
			}
		}
		MerchantWxappAuthAttributes auth = resolveMemberSettlementAuth(request);
		merchantWxappSettlementApplySaveService.save(auth, step, merged);
		return ResponseEntity.ok(Map.of("data", Map.of("status", true)));
	}

	@Operation(
			summary = "商户入驻详情",
			description =
					"鉴权面 front：方法级 @FrontAuth（**商城会员 JWT**，沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001）。"
							+ "claims.company_id/user_id 正 Long；ECX-10617 按 user_id 查/建申请行。**无业务入参**；语言 country_code/Accept-Language 影响类目名。"
							+ "**成功 data=详情行恒 30 键**（27 基础 + 类目富化 3 键 main_category_selection[含 name/parent_id/path]/main_category_names/main_category_resolved_level3_ids）；"
							+ "**legal_cert_id/card_id_mask/bank_mobile 解密明文返回**；mobile=contact_mobile 同值。"
							+ "申请行缺失 → 嵌入 422 入驻申请查询失败。只读；会员通道可能自动新建申请行（写副作用）。",
			operationId = "h5app.wxapp.merchant.settlementapply.detail")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data=详情行 30 键（example 节选，完整键集见 MerchantFrontSettlementDetailRow）；"
								+ "失败 {data:{message,status_code:422}}（入驻申请查询失败/平台不支持商户入驻/提交失败，请重试）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantFrontSettlementDetailSuccessEnvelopeDoc.class,
													MerchantFrontSettlementDetailBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（节选真实键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"mobile\":\"13800138000\",\"contact_mobile\":\"13800138000\","
													+ "\"contact_name\":\"张三\",\"is_agree_agreement\":true,\"settled_type\":\"enterprise\",\"merchant_name\":\"某某商户\","
													+ "\"audit_status\":\"1\",\"audit_memo\":null,\"source\":\"h5\",\"audit_goods\":true,\"disabled\":true,\"created\":1700000000,\"updated\":null,"
													+ "\"main_category_selection\":[{\"category_id\":1,\"level\":3,\"name\":\"食品\",\"parent_id\":0,\"path\":\"0-1\"}],"
													+ "\"main_category_names\":[\"食品\"],\"main_category_resolved_level3_ids\":[1]}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "申请行缺失（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"入驻申请查询失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：拦截器 JWT 缺失/非法 → Dingo 401001；claims 校验失败 → 标准 ApiResult {code:401,msg:Unable to authenticate user.}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantFrontUnauthorizedPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"Unable to authenticate user.\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(type = "object"),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/settlementapply/detail", name = "商户入驻详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSettlementApplyDetail(@Parameter(hidden = true) HttpServletRequest request) {
		MerchantWxappAuthAttributes auth = resolveMemberSettlementAuth(request);
		Map<String, Object> data =
				merchantSettlementApplyDetailQueryService.getDetail(
						auth.accountId(), RequestLangTag.current(langueProperties));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "商户入驻审核结果",
			description =
					"鉴权面 front：方法级 @FrontAuth（**商城会员 JWT**，沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001）。"
							+ "claims.company_id/user_id 正 Long；ECX-10617 按 user_id 查/建申请行。**无业务入参**；语言 country_code/Accept-Language 影响 detail 类目名。"
							+ "detail 取 audit_status（String 1 审核中/2 通过/3 失败）/audit_memo；"
							+ "**audit_status=2 时附加登录信息**：merchant 行缺失 → 422 商户数据不存在；主操作员缺失 → 422 操作员信息不完整；"
							+ "mobile 恒在；**操作员密码为空时生成 6 位随机明文初始密码并 bcrypt 写库（password 条件键仅首次出现）**。"
							+ "**成功 data={audit_status,audit_memo[,mobile][,password]}**。"
							+ "副作用（过审且密码空）：operators.password 写入；会员通道可能自动新建申请行。",
			operationId = "h5app.wxapp.merchant.settlementapply.auditstatus")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 data=审核结果（过审附 mobile/条件 password）；失败 {data:{message,status_code:422}}"
								+ "（入驻申请查询失败/商户数据不存在/操作员信息不完整/未查询到更新数据/平台不支持商户入驻/提交失败，请重试）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantFrontAuditstatusSuccessEnvelopeDoc.class,
													MerchantFrontAuditstatusBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-approved-first",
											summary = "过审首次（附明文初始密码）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"audit_status\":\"2\",\"audit_memo\":\"\",\"mobile\":\"13800138000\",\"password\":\"123456\"}}"),
									@ExampleObject(
											name = "success-ongoing",
											summary = "审核中（仅 2 固定键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"audit_status\":\"1\",\"audit_memo\":\"\"}}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "商户行缺失（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"商户数据不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：拦截器 JWT 缺失/非法 → Dingo 401001；claims 校验失败 → 标准 ApiResult {code:401,msg:Unable to authenticate user.}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantFrontUnauthorizedPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"Unable to authenticate user.\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(type = "object"),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/settlementapply/auditstatus", name = "商户入驻审核结果")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSettlementApplyAuditstatus(@Parameter(hidden = true) HttpServletRequest request) {
		MerchantWxappAuthAttributes auth = resolveMemberSettlementAuth(request);
		Map<String, Object> data =
				merchantWxappSettlementApplyAuditstatusService.build(
						auth.companyId(), auth.accountId(), RequestLangTag.current(langueProperties));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "重置商户登录密码",
			description =
					"鉴权面 front：方法级 @FrontAuth（**商城会员 JWT**，沿用分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；disabled → 403 Dingo 403001）。"
							+ "claims.company_id/user_id 必须正 Long（缺失 → 真实 401 **标准 ApiResult** 固定文案——类级 unauthorized 缺省 false）。"
							+ "**ECX-10617**：按 user_id 查/建入驻申请（无行且平台关闭 → 422 平台不支持商户入驻；自动新建 audit_status=1/disabled=true → 本端点返回 []）。"
							+ "**body 被接收但忽略（无业务入参）**。"
							+ "**data 双形态（恒 {data}，无 code/msg）**：申请 audit_status=2 且未禁用 → {mobile,password:**明文新 6 位随机密码**}；"
							+ "其他审核态/禁用 → data=[]（软失败）。"
							+ "失败：商户数据不存在/操作员信息不完整/该账号不存在/未查询到更新数据 → 嵌入 422；申请行缺失/跨公司 → 真实 401。"
							+ "副作用：operators.password bcrypt 更新（主操作员）；可能自动新建入驻申请行。",
			operationId = "h5app.wxapp.merchant.password.reset")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 {data:{mobile,password}}（明文新密码）；未过审/禁用 {data:[]}；"
								+ "业务失败 {data:{message,status_code:422}}（平台不支持商户入驻/提交失败，请重试/商户数据不存在/操作员信息不完整/该账号不存在/未查询到更新数据）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MerchantFrontPasswordResetSuccessEnvelopeDoc.class,
													MerchantFrontPasswordResetBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "重置成功（明文新密码）",
											value = "{\"data\":{\"mobile\":\"13800138000\",\"password\":\"123456\"}}"),
									@ExampleObject(
											name = "success-not-approved",
											summary = "未过审/禁用（data=[]）",
											value = "{\"data\":[]}"),
									@ExampleObject(
											name = "biz-fail-422",
											summary = "商户行缺失（HTTP 仍 200，嵌入 422）",
											value = "{\"data\":{\"message\":\"商户数据不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：拦截器 JWT 缺失/非法 → Dingo 401001；claims/申请行校验失败 → 标准 ApiResult {code:401,msg:Unable to authenticate user.}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MerchantFrontUnauthorizedPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"code\":401,\"msg\":\"Unable to authenticate user.\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(type = "object"),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@PostMapping(value = "/password/reset", name = "重置商户登录密码")
	public ResponseEntity<?> resetMerchantPassword(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		MerchantWxappAuthAttributes auth = resolveMemberSettlementAuth(request);
		Object data = merchantWxappPasswordResetService.reset(auth.companyId(), auth.accountId());
		return ResponseEntity.ok(Map.of("data", data));
	}

	/** ECX-10617: settle with mall member JWT → resolve/create apply by user_id. */
	private MerchantWxappAuthAttributes resolveMemberSettlementAuth(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> claimsRaw)) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = (Map<String, Object>) claimsRaw;
		long companyId = parsePositiveClaim(claims, "company_id");
		long userId = parsePositiveClaim(claims, "user_id");
		return merchantSettlementApplyMemberResolveService.resolveAuth(companyId, userId);
	}

	private static long parsePositiveClaim(Map<String, Object> claims, String key) {
		Object o = claims.get(key);
		if (o == null) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		try {
			long v;
			if (o instanceof Number n) {
				v = n.longValue();
			} else {
				v = Long.parseLong(o.toString().trim());
			}
			if (v <= 0L) {
				throw new UnauthorizedException("Unable to authenticate user.");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
	}
}
