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

package cn.shopex.ecshopx.community.api.front.v1.chief;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityCheckChiefSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityCheckChiefBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityAggrementSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityApplyInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityApplySubmitBodyDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityApplySubmitSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityApplySubmitBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityApplySubmitParam400EnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityApplyFieldsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityApplyFieldsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityChiefDistributorListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityChiefDistributorListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.community.api.admin.v1.CommunityAdminRequestMerge;
import cn.shopex.ecshopx.community.service.CommunityChiefApplySubmitService;
import cn.shopex.ecshopx.community.service.CommunityChiefDistributorListQueryService;
import cn.shopex.ecshopx.community.service.CommunityChiefFrontApplyQueryService;
import cn.shopex.ecshopx.community.service.CommunityChiefService;
import cn.shopex.ecshopx.community.service.CommunitySettingService;
import cn.shopex.ecshopx.espier.service.config.ConfigRequestFieldsApplicationService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-社区团购团长", description = "团长身份与申请（community chief front）")
@RestController("communityFrontChiefV1Chief")
@RequestMapping("/api/v1/h5app")
public class CommunityChiefController {

	private final CommunityChiefApplySubmitService communityChiefApplySubmitService;
	private final CommunityChiefFrontApplyQueryService communityChiefFrontApplyQueryService;
	private final CommunityChiefService communityChiefService;
	private final CommunityChiefDistributorListQueryService communityChiefDistributorListQueryService;
	private final CommunitySettingService communitySettingService;
	private final ConfigRequestFieldsApplicationService configRequestFieldsApplicationService;
	private final LangueProperties langueProperties;

	public CommunityChiefController(
			CommunityChiefApplySubmitService communityChiefApplySubmitService,
			CommunityChiefFrontApplyQueryService communityChiefFrontApplyQueryService,
			CommunityChiefService communityChiefService,
			CommunityChiefDistributorListQueryService communityChiefDistributorListQueryService,
			CommunitySettingService communitySettingService,
			ConfigRequestFieldsApplicationService configRequestFieldsApplicationService,
			LangueProperties langueProperties) {
		this.communityChiefApplySubmitService = communityChiefApplySubmitService;
		this.communityChiefFrontApplyQueryService = communityChiefFrontApplyQueryService;
		this.communityChiefService = communityChiefService;
		this.communityChiefDistributorListQueryService = communityChiefDistributorListQueryService;
		this.communitySettingService = communitySettingService;
		this.configRequestFieldsApplicationService = configRequestFieldsApplicationService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "团长协议与说明",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / 403 disabled 403001）；方法内 co"
					+ "mpany_id 缺失/非数字/≤0 → 401 Dingo 401001。**不要求团长身份**。query distributor_id 宽松解析（null/非数字 → 0"
					+ "）→ Redis community_setting:{companyId}_{distributorId}。data 恒 2 键 aggrement（**拼写原样**）/ex"
					+ "planation（String.valueOf；null → 空串；无配置双空串）。只读无副作用；无业务失败分支。",
			operationId = "h5app.wxapp.community.chief.aggrement_and_explanation",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（宽松解析：null/非数字 → 0=平台）", example = "0", schema = @Schema(type = "string", defaultValue = "0"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={aggrement,explanation}（无配置双空串）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityAggrementSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中配置",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"aggrement\":\"团长协议内容\",\"explanation\":\"团长说明内容\"}}"),
									@ExampleObject(
											name = "success-default",
											summary = "无配置（双空串）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"aggrement\":\"\",\"explanation\":\"\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/community/chief/aggrement_and_explanation", name = "团长协议与说明")
	public ResponseEntity<ApiResult<Map<String, Object>>> getAggrementAndExplanation(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		int distributorId = parseDistributorId(request.getParameter("distributor_id"));
		Map<String, Object> merged =
				communitySettingService.getSetting(companyId, true, Integer.valueOf(distributorId));
		Object aggrement = merged.get("aggrement");
		Object explanation = merged.get("explanation");
		LinkedHashMap<String, Object> payload = new LinkedHashMap<>();
		payload.put("aggrement", aggrement == null ? "" : String.valueOf(aggrement));
		payload.put("explanation", explanation == null ? "" : String.valueOf(explanation));
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "申请字段",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id 缺陷 → 401。"
					+ "**不要求团长身份**。query distributor_id 宽松解析 → 0；语言=RequestLangTag（Accept-Language）。**data 直接为字"
					+ "段数组**（仅 is_open=true 配置行，key_name 去重，id DESC；恒 13 键 setting 形态：name/key/is_open/is_requi"
					+ "red/is_edit/is_default〔is_preset〕/element_type/field_type/required_message/validate_mess"
					+ "age/range/select/checkbox）。element_type 映射 1 input/2 numeric/3 date/4 select/5 checkbox/"
					+ "6 mobile/7 image；select 为 {value:label} 动态键 map（radio）；checkbox [{name,ischecked}]。preve"
					+ "ntion Redis 缓存（TTL；未持锁轮询 30×50ms 仍无 → []）；handleData JSON 异常 → 422 配置字段数据解析失败。只读（缓存写入副作用"
					+ "）。",
			operationId = "h5app.wxapp.community.chief.apply_fields",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（宽松解析：null/非数字 → 0=平台）", example = "0", schema = @Schema(type = "string", defaultValue = "0"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=字段数组（恒 13 键元素；无配置 → []）。失败：data.status_code=422（配置字段数据解析失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityApplyFieldsSuccessEnvelopeDoc.class,
													CommunityApplyFieldsBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中配置（13 键字段；wechat_no 为示意 key）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"name\":\"微信号\",\"key\":\"wechat_no\",\"is"
					+ "_open\":true,\"is_required\":false,\"is_edit\":true,\"is_default\":false,\"element_type"
					+ "\":\"input\",\"field_type\":1,\"required_message\":\"\",\"validate_message\":\"\",\"rang"
					+ "e\":[],\"select\":[],\"checkbox\":[]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无配置/缓存未命中（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-parse",
											summary = "配置 JSON 解析失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"配置字段数据解析失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/community/chief/apply_fields", name = "申请字段")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getApplyFields(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		int distributorId = parseDistributorId(request.getParameter("distributor_id"));
		List<Map<String, Object>> list =
				configRequestFieldsApplicationService.getChiefApplyFieldsSettingList(
						companyId, distributorId, RequestLangTag.current(langueProperties));
		return ResponseEntity.ok(ApiResult.ok(list));
	}

	@Operation(
			summary = "团长申请提交",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id/claims/us"
					+ "er_id 缺陷 → 401 Dingo 401001；手机号解析（claims.mobile 优先 → members 回查）均无 → **嵌入 400 手机号不能为空**（"
					+ "本方法 BadRequest 未捕获转 Unauthorized，与 checkChief 不同）。@FlexibleBody(required=false)：JSON CT "
					+ "query 非空白先入 + body putAll。distributor_id 宽松解析 → 0；chief_name 可选 trim；chief_mobile 恒 JWT。"
					+ "守卫（422）：同租户+会员+店铺存在 approve_status≠2 申请 → 不能重复申请；已是团长 → 已经是团长，不能再申请。**动态自定义字段**：apply_fi"
					+ "elds 配置 key_name 为请求键；lazy 校验（仅出现且开启字段；必填 → alert_required_message 缺省 请填写该字段；格式 → alert_"
					+ "validate_message 缺省 格式不正确；radio 先归一）。副作用：INSERT 申请行（approve_status=0）；extra_data 序列化失败 →"
					+ " 422 附加信息序列化失败；无 id → 422 申请提交失败。成功 data 恒 9 键（**extra_data 嵌套对象** key_name → {label,val"
					+ "ue,type}，与 GET 的字符串形态不同；无时间键）。",
			operationId = "h5app.wxapp.community.chief.apply.submit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "distributor_id/chief_name + 动态自定义字段（apply_fields 配置）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunityApplySubmitBodyDoc.class),
											examples =
													@ExampleObject(
															name = "apply-body",
															summary = "平台团长申请（wechat_no 为动态字段示意）",
															value = "{\"distributor_id\":0,\"chief_name\":\"张三\",\"wechat_no\":\"wx_zhangsan\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=申请行恒 9 键（extra_data 嵌套对象）。失败：data.status_code=422（重复申请/已是团长/字段校验动态文案/序列化・提交失败）或 400（手机号不能为空/参数错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityApplySubmitSuccessEnvelopeDoc.class,
													CommunityApplySubmitBizFailEnvelopeDoc.class,
													CommunityApplySubmitParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "提交成功（9 键；extra_data 嵌套对象）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"apply_id\":1,\"company_id\":1,\"distributo"
					+ "r_id\":0,\"user_id\":1001,\"chief_name\":\"张三\",\"chief_mobile\":\"13800138000\",\"extra"
					+ "_data\":{\"wechat_no\":{\"label\":\"微信号\",\"value\":\"wx_zhangsan\",\"type\":1}},\"appro"
					+ "ve_status\":0,\"refuse_reason\":null}}"),
									@ExampleObject(
											name = "fail-duplicate",
											summary = "重复申请（嵌入 422）",
											value = "{\"data\":{\"message\":\"不能重复申请\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-already",
											summary = "已是团长（嵌入 422）",
											value = "{\"data\":{\"message\":\"已经是团长，不能再申请\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-field",
											summary = "字段必填缺失（嵌入 422；缺省文案或配置 alert）",
											value = "{\"data\":{\"message\":\"请填写该字段\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号解析失败（嵌入 400）",
											value = "{\"data\":{\"message\":\"手机号不能为空\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id/claims/user_id 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/community/chief/apply", name = "团长申请提交")
	public ResponseEntity<ApiResult<Map<String, Object>>> apply(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long userId = CommunityChiefService.parseUserIdLoose(claims.get("user_id"));
		if (userId <= 0L) {
			userId = CommunityChiefService.parseUserIdLoose(claims.get("sub"));
		}
		if (userId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		String mobile = communityChiefService.resolveAuthMobile(companyId, claims);

		Map<String, Object> merged = CommunityAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		int distributorId = parseDistributorId(merged.get("distributor_id"));

		Map<String, Object> data =
				communityChiefApplySubmitService.submit(
						companyId,
						userId,
						mobile,
						distributorId,
						merged,
						RequestLangTag.current(langueProperties));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "团长申请信息",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id 缺陷/claims"
					+ " 非 Map/user_id 与 sub 均 0 → 401 Dingo 401001。query distributor_id 宽松解析（null/非数字 → 0）。查询本租"
					+ "户+会员+店铺最新申请行（created_at DESC LIMIT 1）。**data 多态：无申请行 → 仅 {approve_status:-1}**；命中 → 恒 11"
					+ " 键（approve_status 0 未审批/1 同意/2 驳回；extra_data JSON 字符串原样）。只读无业务失败分支。",
			operationId = "h5app.wxapp.community.chief.apply.info",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（宽松解析：null/非数字 → 0=平台）", example = "0", schema = @Schema(type = "string", defaultValue = "0"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=最新申请行 11 键或 {approve_status:-1}（无申请）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityApplyInfoSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "有申请行（11 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"apply_id\":1,\"company_id\":1,\"distributor_id\":0,\"user_id\":1001,\"chief_name\":\"张三\",\"chief_mobile\":\"13800138000\",\"extra_data\":null,\"approve_status\":0,\"refuse_reason\":null,\"created_at\":1767225600,\"updated_at\":1767225600}}"),
									@ExampleObject(
											name = "success-none",
											summary = "无申请（仅 approve_status=-1）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"approve_status\":-1}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 company_id/claims/user_id 缺陷。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/community/chief/apply", name = "团长申请信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> getApplyInfo(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long userId = CommunityChiefService.parseUserIdLoose(claims.get("user_id"));
		if (userId <= 0L) {
			userId = CommunityChiefService.parseUserIdLoose(claims.get("sub"));
		}
		if (userId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		int distributorId = parseDistributorId(request.getParameter("distributor_id"));
		Map<String, Object> data =
				communityChiefFrontApplyQueryService.getApplyInfoData(companyId, userId, distributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "检查用户是否是团长",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / 403 disabled 403001）；方法内 co"
					+ "mpany_id 缺失/非数字/≤0、claims 非 Map、user_id 与 sub 均 0 → 401 Dingo 401001。手机号解析：claims.mobile"
					+ " 优先，否则 members 表回查；均无 → BadRequest 被捕获转 UnauthorizedException(请重新登录) → 401 Dingo 401001（"
					+ "固定英文）。无入参。判定链：本租户 user_id 匹配 chief 行 → 命中；否则 chief_mobile 匹配且 user_id=0 的预绑定行 → **认领 UPD"
					+ "ATE user_id（副作用）**；均无 → status=false、result=[]。命中副作用：会员 username/avatar 与 chief_name/chi"
					+ "ef_avatar 不一致 → 同步 UPDATE（0 行/重载 null → 422 未查询到更新数据）。result=chief 22 键（regions 双键 JSON "
					+ "解析；**支付宝/银行卡四键明文**）+ distributors（首个绑定店铺 formatted 行 79 键或平台自营 2 键或 []）。只读为主但含认领/同步写。",
			operationId = "h5app.wxapp.community.checkChief")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={status,result}（result 多态：false → []；true → 23 键对象）。业务失败：data.status_code=422（未查询到更新数据 / 当前用户不是团长）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityCheckChiefSuccessEnvelopeDoc.class,
													CommunityCheckChiefBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-chief",
											summary = "是团长（result 23 键；distributors 本例平台自营 2 键，店铺行 79 键见 schema）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"result\":{\"chief_id\":10,"
					+ "\"company_id\":1,\"chief_name\":\"用户A\",\"chief_avatar\":null,\"chief_mobile\":\"1380013"
					+ "8000\",\"chief_desc\":null,\"chief_intro\":null,\"province\":null,\"city\":null,\"area\""
					+ ":null,\"regions_id\":[],\"regions\":[],\"address\":null,\"lng\":null,\"lat\":null,\"user"
					+ "_id\":1001,\"created_at\":1767225600,\"updated_at\":1767225600,\"alipay_name\":null,\"al"
					+ "ipay_account\":null,\"bank_name\":null,\"bankcard_no\":null,\"distributors\":{\"distribu"
					+ "tor_id\":0,\"name\":\"平台自营\"}}}}"),
									@ExampleObject(
											name = "success-not-chief",
											summary = "非团长（status=false，result=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false,\"result\":[]}}"),
									@ExampleObject(
											name = "fail-update",
											summary = "认领/同步 UPDATE 0 行（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 / company_id・claims・user_id 缺陷 / 手机号解析失败（请重新登录转 Unauthorized）。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/wxapp/community/checkChief", name = "检查用户是否是团长")
	public ResponseEntity<ApiResult<Map<String, Object>>> checkChief(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long userId = CommunityChiefService.parseUserIdLoose(claims.get("user_id"));
		if (userId <= 0L) {
			userId = CommunityChiefService.parseUserIdLoose(claims.get("sub"));
		}
		if (userId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		String mobile;
		try {
			mobile = communityChiefService.resolveAuthMobile(companyId, claims);
		} catch (BadRequestException e) {
			throw new UnauthorizedException("请重新登录");
		}
		Map<String, Object> body = communityChiefService.buildCheckChiefResponse(companyId, userId, mobile);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "团长店铺列表",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；company_id/claims/us"
					+ "er_id 缺陷 → 401；手机号解析（claims.mobile 优先 → members 回查）均无 → BadRequest 捕获转 Unauthorized(请重新登"
					+ "录) → 401 Dingo 401001。无入参。守卫：本租户会员无 chief 行 → **422 当前用户不是团长（Resource，非 Forbidden 403）**"
					+ "。**data 直接为店铺行数组**：绑定店铺 formatted 行 79 键（toApiRow 73 + store_address/store_name/phone/di"
					+ "stance_show/distance_unit + selfDeliveryRule；见 CommunityChiefDistributorRow）；绑定含 0 → 末尾追"
					+ "加 {distributor_id:0,name:平台自营}；无绑定 → []。只读无副作用。",
			operationId = "h5app.wxapp.community.chief.distributor.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=店铺行数组（79 键 formatted 行或平台自营 2 键行）。失败：data.status_code=422（当前用户不是团长）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityChiefDistributorListSuccessEnvelopeDoc.class,
													CommunityChiefDistributorListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "平台自营绑定（2 键行；店铺绑定形态 79 键见 CommunityChiefDistributorRow）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"distributor_id\":0,\"name\":\"平台自营\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无绑定（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-not-chief",
											summary = "非团长（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前用户不是团长\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 / company_id・claims・user_id 缺陷 / 手机号解析失败（请重新登录转 Unauthorized）。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/community/chief/distributor", name = "团长店铺列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getDisitrbutorList(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		@SuppressWarnings("unchecked")
		Map<String, Object> claims = requireClaims(request);
		long userId = CommunityChiefService.parseUserIdLoose(claims.get("user_id"));
		if (userId <= 0L) {
			userId = CommunityChiefService.parseUserIdLoose(claims.get("sub"));
		}
		if (userId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		try {
			communityChiefService.resolveAuthMobile(companyId, claims);
		} catch (BadRequestException e) {
			throw new UnauthorizedException("请重新登录");
		}
		List<Map<String, Object>> list =
				communityChiefDistributorListQueryService.listForChiefMember(companyId, userId);
		return ResponseEntity.ok(ApiResult.ok(list));
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long cid;
		if (companyAttr instanceof Number n) {
			cid = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				cid = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (cid <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return cid;
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> requireClaims(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> m)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return (Map<String, Object>) m;
	}

	private static int parseDistributorId(Object raw) {
		if (raw == null) {
			return 0;
		}
		if (raw instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(raw.toString().trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}
