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

package cn.shopex.ecshopx.selfservice.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.selfservice.dto.admin.v1.RegistrationActivityCreateRequest;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityCreateInputMerger;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityCreateService;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityDataInfoService;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityDatalistService;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityDeleteService;
import cn.shopex.ecshopx.selfservice.service.RegistrationActivityEasylistService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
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
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityCreateBodyDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityDeleteBodyDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityEasylistSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityInvalidSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityUpdateBodyDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityInvalidBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityInvalidActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityInfoBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityEasylistBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityEasylistActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityDeleteBizFailEnvelopeDoc;
import cn.shopex.ecshopx.selfservice.api.admin.v1.doc.SelfserviceRegistrationActivityDeleteActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = false,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-报名活动", description = "报名活动管理（selfservice registration activity）")
@RestController("selfserviceRegistrationActivityAdminV1")
@RequestMapping("/api/v1")
public class RegistrationActivityController {

	private final RegistrationActivityCreateService registrationActivityCreateService;
	private final RegistrationActivityCreateInputMerger registrationActivityCreateInputMerger;
	private final RegistrationActivityEasylistService registrationActivityEasylistService;
	private final RegistrationActivityDatalistService registrationActivityDatalistService;
	private final RegistrationActivityDataInfoService registrationActivityDataInfoService;
	private final RegistrationActivityDeleteService registrationActivityDeleteService;
	private final LangueProperties langueProperties;

	public RegistrationActivityController(
			RegistrationActivityCreateService registrationActivityCreateService,
			RegistrationActivityCreateInputMerger registrationActivityCreateInputMerger,
			RegistrationActivityEasylistService registrationActivityEasylistService,
			RegistrationActivityDatalistService registrationActivityDatalistService,
			RegistrationActivityDataInfoService registrationActivityDataInfoService,
			RegistrationActivityDeleteService registrationActivityDeleteService,
			LangueProperties langueProperties) {
		this.registrationActivityCreateService = registrationActivityCreateService;
		this.registrationActivityCreateInputMerger = registrationActivityCreateInputMerger;
		this.registrationActivityEasylistService = registrationActivityEasylistService;
		this.registrationActivityDatalistService = registrationActivityDatalistService;
		this.registrationActivityDataInfoService = registrationActivityDataInfoService;
		this.registrationActivityDeleteService = registrationActivityDeleteService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "新增报名活动",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **类注"
					+ "解 unauthorized=false → 真实 401 plain {code:401,msg:固定英文句}，无 401001 包装**；company_id 缺失/空白/"
					+ "非数字/≤0 → 422「company_id 无效」）。**类型化 DTO body（RegistrationActivityCreateRequest，28 键，未知键忽略"
					+ "；body null → 422「请求体不能为空」）**；JSON 请求下 28 键可由同名 query 回填（标量仅 body 缺失/空白时；结构化键仅 body null "
					+ "时按 JSON 文本解析，非法 → 422「参数 JSON 无效」）；非 JSON 请求 activity_id 与 6 个结构化键由扁平参数回填。activity_name/"
					+ "start_time/end_time 必填（各 422 文案；时间为 Unix 秒数字或纯数字字符串；**不校验开始<结束**）。distributor_ids 优先于 di"
					+ "stributor_id（列值截断 100 字符；rel_shop 按完整列表）。**成功为标准 ApiResult {code:200,msg:success,data}**"
					+ "，data=新增行恒 31 键（未传可选字段为 null 或默认值）。副作用（@Transactional）：INSERT registration_activity + 多语"
					+ "言写表（9 字段）+ rel_shop 关联行（未提供店铺时写 distributor_id=0 一行）+ 按 is_sms_notice 开关短信模板 registratio"
					+ "n_result_notice。POST 触发 @ShopLog。@Activated(selfhelp.registrationActivity.add) 失败 → HTTP"
					+ " 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.registrationActivity.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SelfserviceRegistrationActivityCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create-body",
															summary = "新增报名活动（2 店铺、短信通知开）",
													value =
													"{\"activity_name\":\"新品试吃报名\",\"temp_id\":1,\"start_time\":1765000000,\"end_time\":17656"
													+ "00000,\"join_limit\":50,\"is_sms_notice\":\"true\",\"is_wxapp_notice\":\"false\",\"area"
													+ "\":[\"广东省\",\"深圳市\",\"南山区\"],\"place\":\"科技园活动中心\",\"address\":\"科苑路 15 号\",\"intro\":\""
													+ "新品试吃线下活动\",\"show_fields\":[\"name\",\"mobile\"],\"pics\":[\"https://cdn.example.com/reg"
													+ "/1.jpg\"],\"gift_points\":100,\"is_allow_duplicate\":\"false\",\"is_allow_cancel\":\"tru"
													+ "e\",\"is_offline_verify\":\"true\",\"is_need_check\":\"false\",\"is_white_list\":\"false"
													+ "\",\"enterprise_ids\":[8,9],\"group_no\":\"G001\",\"member_level\":[1,2],\"distributor_i"
													+ "ds\":[12,15],\"join_tips\":\"每人限报一次\",\"submit_form_tips\":\"提交后请等待审核\",\"content\":\"<p"
													+ ">活动详情</p>\",\"distributor_id\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 31 键新增行。"
								+ "业务/参数失败：data.status_code=422（文案清单见 SelfserviceRegistrationActivityCreateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceRegistrationActivityCreateSuccessEnvelopeDoc.class,
													SelfserviceRegistrationActivityCreateBizFailEnvelopeDoc.class,
													SelfserviceRegistrationActivityCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（31 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":101,\"temp_id\":1,\"activity"
													+ "_name\":\"新品试吃报名\",\"start_time\":1765000000,\"end_time\":1765600000,\"join_limit\":50,"
													+ "\"is_sms_notice\":true,\"is_wxapp_notice\":false,\"created\":1764892800,\"updated\":1764"
													+ "892800,\"company_id\":1,\"area\":\"[\\\"广东省\\\",\\\"深圳市\\\",\\\"南山区\\\"]\",\"place\":\"科"
													+ "技园活动中心\",\"address\":\"科苑路 15 号\",\"intro\":\"新品试吃线下活动\",\"show_fields\":\"[\\\"name\\\""
													+ ",\\\"mobile\\\"]\",\"pics\":\"[\\\"https://cdn.example.com/reg/1.jpg\\\"]\",\"gift_point"
													+ "s\":100,\"is_allow_duplicate\":0,\"is_allow_cancel\":1,\"is_offline_verify\":1,\"is_need"
													+ "_check\":0,\"is_white_list\":0,\"enterprise_ids\":\"8,9\",\"group_no\":\"G001\",\"member"
													+ "_level\":\"1,2\",\"distributor_ids\":\"12,15\",\"join_tips\":\"每人限报一次\",\"submit_form_ti"
													+ "ps\":\"提交后请等待审核\",\"content\":\"<p>活动详情</p>\",\"distributor_id\":0}}"),
									@ExampleObject(
											name = "fail-name",
											summary = "activity_name 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-shopids",
											summary = "店铺ID列表含非整数（嵌入 422）",
											value = "{\"data\":{\"message\":\"店铺ID列表无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.registrationActivity.add】\",\"status_code\":50"
													+ "0,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → **unauthorized=false → plain ApiResult {code:401,msg:固定英文句}**"
								+ "（原文案透出，无 401001 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													SelfserviceAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"Failed to authenticate because of bad credentials or an invalid "
											+ "authorization header.\"}")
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
	@Activated(routeAlias = "selfhelp.registrationActivity.add")
	@PostMapping(value = "/selfhelp/registrationActivity/create", name = "新增报名活动")
	public ResponseEntity<ApiResult<Map<String, Object>>> createData(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @FlexibleBody RegistrationActivityCreateRequest body) {
		if (body == null) {
			throw new BadRequestException("请求体不能为空");
		}
		registrationActivityCreateInputMerger.mergeQueryIntoBody(httpRequest, body);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		String langTag = RequestLangTag.current(langueProperties);
		return ResponseEntity.ok(
				ApiResult.ok(registrationActivityCreateService.createData(body, companyId, langTag)));
	}

	private static long parseCompanyId(Map<String, Object> jwt) {
		Object cid = jwt.get("company_id");
		if (cid == null) {
			throw new BadRequestException("company_id 无效");
		}
		long result;
		if (cid instanceof Number n) {
			result = n.longValue();
		} else if (cid instanceof String s) {
			if (!StringUtils.hasText(s)) {
				throw new BadRequestException("company_id 无效");
			}
			try {
				result = Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException("company_id 无效");
			}
		} else {
			try {
				result = Long.parseLong(String.valueOf(cid).trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException("company_id 无效");
			}
		}
		if (result <= 0L) {
			throw new BadRequestException("company_id 无效");
		}
		return result;
	}

	@Operation(
			summary = "更新报名活动",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=false → 真实 401 plain {code:401,msg:固定英文句}，无 401001 包装**；company_id 缺失/空白/非数字/"
					+ "≤0 → 422「company_id 无效」）。**类型化 DTO body（与创建共用 RegistrationActivityCreateRequest，28 键，未知键"
					+ "忽略；body null → 422「请求体不能为空」）**；query 回填规则与创建一致（JSON 标量补缺/结构化 JSON 文本解析；非 JSON 扁平回填 7 键）。"
					+ "activity_id 必填>0（422「活动ID必填」）；activity_name/start_time/end_time 必填（同创建文案）。**定位三联查 activi"
					+ "ty_id+company_id+distributor_id（缺省按 0 匹配）**，未命中/影响 0 行 → 422「未查询到更新数据」（Locale 消息）。**缺省重置"
					+ "**：temp_id→0、两通知开关→false、6 个整型列→0；**未传保留原值**：join_limit 与文本/结构化可选字段。成功为标准 ApiResult {cod"
					+ "e:200,msg:success,data}（更新后实体恒 31 键；updated=now、created 保留）。副作用（@Transactional）：UPDATE r"
					+ "egistration_activity + 多语言写表（仅请求提供的 9 文本字段，UPDATE 无行则 INSERT，**UPDATE WHERE 不含 company_i"
					+ "d（实现如此）**）+ rel_shop 差量重建（未传店铺时删光关联补 distributor_id=0 一行）+ 按 is_sms_notice 开关短信模板 regist"
					+ "ration_result_notice。PUT 触发 @ShopLog。@Activated(selfhelp.registrationActivity.edit) 失败 →"
					+ " HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.registrationActivity.edit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SelfserviceRegistrationActivityUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "update-body",
															summary = "改名/改期/改上限（可选字段未传保留原值）",
													value =
													"{\"activity_id\":101,\"activity_name\":\"新品试吃报名（改）\",\"start_time\":1765100000,\"end_tim"
													+ "e\":1765700000,\"temp_id\":1,\"join_limit\":80,\"is_sms_notice\":\"true\",\"is_wxapp_not"
													+ "ice\":\"true\",\"gift_points\":200,\"place\":\"科技园活动中心（改）\",\"content\":\"<p>活动详情（改）</p>"
													+ "\",\"distributor_id\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 31 键更新后行。"
								+ "业务/参数失败：data.status_code=422（文案清单见 SelfserviceRegistrationActivityUpdateBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceRegistrationActivityUpdateSuccessEnvelopeDoc.class,
													SelfserviceRegistrationActivityUpdateBizFailEnvelopeDoc.class,
													SelfserviceRegistrationActivityUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（31 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":101,\"temp_id\":1,\"activity"
													+ "_name\":\"新品试吃报名（改）\",\"start_time\":1765100000,\"end_time\":1765700000,\"join_limit\":8"
													+ "0,\"is_sms_notice\":true,\"is_wxapp_notice\":true,\"created\":1764892800,\"updated\":176"
													+ "4979200,\"company_id\":1,\"area\":\"[\\\"广东省\\\",\\\"深圳市\\\",\\\"南山区\\\"]\",\"place\":\""
													+ "科技园活动中心（改）\",\"address\":\"科苑路 15 号\",\"intro\":\"新品试吃线下活动\",\"show_fields\":\"[\\\"name"
													+ "\\\",\\\"mobile\\\"]\",\"pics\":\"[\\\"https://cdn.example.com/reg/1.jpg\\\"]\",\"gift_p"
													+ "oints\":200,\"is_allow_duplicate\":0,\"is_allow_cancel\":1,\"is_offline_verify\":1,\"is_"
													+ "need_check\":0,\"is_white_list\":0,\"enterprise_ids\":\"8,9\",\"group_no\":\"G001\",\"me"
													+ "mber_level\":\"1,2\",\"distributor_ids\":\"12,15\",\"join_tips\":\"每人限报一次\",\"submit_for"
													+ "m_tips\":\"提交后请等待审核\",\"content\":\"<p>活动详情（改）</p>\",\"distributor_id\":0}}"),
									@ExampleObject(
											name = "fail-notfound",
											summary = "三联查未命中（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到更新数据\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "activity_id 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"活动ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.registrationActivity.edit】\",\"status_code\":5"
													+ "00,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → **unauthorized=false → plain ApiResult {code:401,msg:固定英文句}**"
								+ "（原文案透出，无 401001 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													SelfserviceAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"Failed to authenticate because of bad credentials or an invalid "
											+ "authorization header.\"}")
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
	@Activated(routeAlias = "selfhelp.registrationActivity.edit")
	@PutMapping(value = "/selfhelp/registrationActivity/update", name = "更新报名活动")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateData(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @FlexibleBody RegistrationActivityCreateRequest body) {
		if (body == null) {
			throw new BadRequestException("请求体不能为空");
		}
		registrationActivityCreateInputMerger.mergeQueryIntoBody(httpRequest, body);
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		Locale locale = httpRequest.getLocale();
		String langTag = RequestLangTag.current(langueProperties);
		return ResponseEntity.ok(
				ApiResult.ok(registrationActivityCreateService.updateData(body, companyId, langTag, locale)));
	}

	@Operation(
			summary = "获取报名活动列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=false → 真实 401 plain {code:401,msg:固定英文句}，无 401001 包装**；company_id 缺失/空白/非数字/"
					+ "≤0 → 422「company_id 无效」）。只读，无写库/异步/第三方副作用。全部 query 参数容错，非法值静默回退默认。status 枚举 waiting/ongo"
					+ "ing/end（未知值不过滤）；is_valid 真值（非空且非\"0\"）等价 ongoing；start_time/end_time 须同时提供且均为 int 范围整数才按"
					+ " **created（创建时间）** 过滤；distributor_id intval 前缀解析，>0 时经 rel_shop（**LIMIT 100**）反查（**实现中同一"
					+ " IN 条件重复追加两次**，结果等价），无命中 → 空结果；field_title 为**活动名称模糊搜索**（%/_/\\\\ 已转义；按库内原值匹配，多语言覆盖名不参与）"
					+ "。成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}；行 36 恒有键 + **条件键 total_j"
					+ "oin_num**（当前页存在任一报名记录时才出现；COUNT(user_id) 记录数非去重人数）。status_name 按请求 Locale（zh_CN：待开始/已结束/"
					+ "进行中）；start_date/end_date 为服务器默认时区 yyyy-MM-dd HH:mm:ss；distributor_name 即使按店铺过滤也列出全部关联店铺（"
					+ "当前公司）。activity_id 倒序分页。@Activated(selfhelp.registrationActivity.list) 失败 → HTTP 200 + da"
					+ "ta.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.registrationActivity.list",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（整数；缺省/非法/<1 → 1）", example = "1",
						schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（整数；缺省/非法/≤0 → 20；**无上限**）", example = "20",
						schema = @Schema(type = "string", defaultValue = "20")),
				@Parameter(name = "start_time", in = ParameterIn.QUERY,
						description = "创建时间下界（Unix 秒；过滤 **created** 而非活动开始时间；须与 end_time 同时提供且均为 int 范围整数才生效；空/\"0\"/非法 → 忽略）",
						example = "1764000000", schema = @Schema(type = "string")),
				@Parameter(name = "end_time", in = ParameterIn.QUERY,
						description = "创建时间上界（Unix 秒；规则同 start_time）",
						example = "1765000000", schema = @Schema(type = "string")),
				@Parameter(name = "status", in = ParameterIn.QUERY,
						description = "活动状态过滤：waiting=未开始 / ongoing=进行中 / end=已结束（边界含等号；未知值不过滤）",
						example = "ongoing",
						schema = @Schema(type = "string", allowableValues = {"waiting", "ongoing", "end"})),
				@Parameter(name = "is_valid", in = ParameterIn.QUERY,
						description = "仅看有效活动（真值=非空且非\"0\"；等价 ongoing 过滤；与 status 可叠加）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "按店铺过滤（intval 前缀解析；≤0 忽略；>0 时经 rel_shop LIMIT 100 反查活动；行内 distributor_name 仍列出全部关联店铺）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(name = "field_title", in = ParameterIn.QUERY,
						description = "活动名称模糊搜索（参数名为历史 field_title；trim 后 LIKE %值%，%/_/\\ 转义；按库内原值匹配）",
						example = "试吃", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}"
								+ "（行 36 恒有键 + 条件键 total_join_num）。"
								+ "业务失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceRegistrationActivityListSuccessEnvelopeDoc.class,
													SelfserviceRegistrationActivityListBizFailEnvelopeDoc.class,
													SelfserviceRegistrationActivityListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "一行（含 total_join_num=3）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"activity_id\""
													+ ":101,\"temp_id\":1,\"activity_name\":\"新品试吃报名\",\"start_time\":1765000000,\"end_time\":1"
													+ "765600000,\"join_limit\":50,\"is_sms_notice\":true,\"is_wxapp_notice\":false,\"created\""
													+ ":1764892800,\"updated\":1764892800,\"company_id\":1,\"area\":\"[\\\"广东省\\\",\\\"深圳市\\\","
													+ "\\\"南山区\\\"]\",\"place\":\"科技园活动中心\",\"address\":\"科苑路 15 号\",\"intro\":\"新品试吃线下活动\",\"s"
													+ "how_fields\":\"[\\\"name\\\",\\\"mobile\\\"]\",\"pics\":\"[\\\"https://cdn.example.com/r"
													+ "eg/1.jpg\\\"]\",\"gift_points\":100,\"is_allow_duplicate\":0,\"is_allow_cancel\":1,\"is_"
													+ "offline_verify\":1,\"is_need_check\":0,\"is_white_list\":0,\"enterprise_ids\":\"8,9\",\""
													+ "group_no\":\"G001\",\"member_level\":\"1,2\",\"distributor_ids\":\"12,15\",\"join_tips\""
													+ ":\"每人限报一次\",\"submit_form_tips\":\"提交后请等待审核\",\"content\":\"<p>活动详情</p>\",\"distributor_"
													+ "id\":0,\"start_date\":\"2025-12-06 12:26:40\",\"end_date\":\"2025-12-13 10:13:20\",\"sta"
													+ "tus\":\"ongoing\",\"status_name\":\"进行中\",\"distributor_name\":[\"城东门店\",\"城西门店\"],\"tot"
													+ "al_join_num\":3}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（含 distributor_id 无 rel_shop 命中）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.registrationActivity.list】\",\"status_code\":5"
													+ "00,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → **unauthorized=false → plain ApiResult {code:401,msg:固定英文句}**"
								+ "（原文案透出，无 401001 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													SelfserviceAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"Failed to authenticate because of bad credentials or an invalid "
											+ "authorization header.\"}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（多语言覆盖读失败仅 debug 日志，不影响响应）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "selfhelp.registrationActivity.list")
	@GetMapping(value = "/selfhelp/registrationActivity/list", name = "获取报名活动列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDatalist(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false) String pageSize,
			@Parameter(hidden = true) @RequestParam(name = "start_time", required = false) String startTime,
			@Parameter(hidden = true) @RequestParam(name = "end_time", required = false) String endTime,
			@Parameter(hidden = true) @RequestParam(name = "status", required = false) String status,
			@Parameter(hidden = true) @RequestParam(name = "is_valid", required = false) String isValid,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) String distributorId,
			@Parameter(hidden = true) @RequestParam(name = "field_title", required = false) String fieldTitle) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		String langTag = RequestLangTag.current(langueProperties);
		Locale locale = httpRequest.getLocale();
		return ResponseEntity.ok(
				ApiResult.ok(registrationActivityDatalistService.getDatalist(
						companyId,
						langTag,
						locale,
						page,
						pageSize,
						startTime,
						endTime,
						status,
						isValid,
						distributorId,
						fieldTitle)));
	}

	@Operation(
			summary = "获取报名活动详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=false → 真实 401 plain {code:401,msg:固定英文句}，无 401001 包装**；company_id 缺失/空白/非数字/"
					+ "≤0 → 422「company_id 无效」）。只读，无写库/异步/第三方副作用。activity_id 按 PHP intval 前缀解析（\"12abc\"→12；空/非"
					+ "法/0 → **200 成功 data={enterprise_list:[],distributor_list:[]}**）；活动不存在/跨租户（ECX-10916 联查 c"
					+ "ompany_id）→ **200 成功 data=[]**。详情恒 34 键（31 实体键 + area_name/enterprise_list/distributor_l"
					+ "ist）+ **条件键 member_level_list**（member_level 非空且非\"0\"时）。9 个文本字段按请求语言多语言覆盖（失败静默）；area_na"
					+ "me=地址 label 无分隔符拼接；**会员卡/VIP 等级、enterprises、关联店铺查询均不带公司过滤（实现如此）**；enterprise_list"
					+ " 元素 distributor_id=0 时名称取平台自营信息。@Activated(selfhelp.registrationActivity.info) 失败 → HTTP"
					+ " 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.registrationActivity.info",
			parameters = {
				@Parameter(name = "activity_id", in = ParameterIn.QUERY,
						description = "报名活动ID（intval 前缀解析，\"12abc\"→12；缺失/非法/解析为 0 → 200 空信息对象；不存在/跨租户 → 200 data=[]）",
						example = "101", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data=详情对象（34 键+条件键 member_level_list）"
								+ "或 {enterprise_list:[],distributor_list:[]}（activity_id 解析为 0）或 []（不存在/跨租户）。"
								+ "业务失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceRegistrationActivityInfoSuccessEnvelopeDoc.class,
													SelfserviceRegistrationActivityInfoBizFailEnvelopeDoc.class,
													SelfserviceRegistrationActivityInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "详情（含条件键 member_level_list：会员卡+VIP 各一）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"activity_id\":101,\"temp_id\":1,\"activity"
													+ "_name\":\"新品试吃报名\",\"start_time\":1765000000,\"end_time\":1765600000,\"join_limit\":50,"
													+ "\"is_sms_notice\":true,\"is_wxapp_notice\":false,\"created\":1764892800,\"updated\":1764"
													+ "892800,\"company_id\":1,\"area\":\"110000,110100\",\"place\":\"科技园活动中心\",\"address\":\"科"
													+ "苑路 15 号\",\"intro\":\"新品试吃线下活动\",\"show_fields\":\"[\\\"name\\\",\\\"mobile\\\"]\",\"pic"
													+ "s\":\"[\\\"https://cdn.example.com/reg/1.jpg\\\"]\",\"gift_points\":100,\"is_allow_dupli"
													+ "cate\":0,\"is_allow_cancel\":1,\"is_offline_verify\":1,\"is_need_check\":0,\"is_white_li"
													+ "st\":0,\"enterprise_ids\":\"8\",\"group_no\":\"G001\",\"member_level\":\"1,vip\",\"distr"
													+ "ibutor_ids\":\"12,15\",\"join_tips\":\"每人限报一次\",\"submit_form_tips\":\"提交后请等待审核\",\"cont"
													+ "ent\":\"<p>活动详情</p>\",\"distributor_id\":0,\"member_level_list\":[{\"grade_id\":1,\"grad"
													+ "e_name\":\"银卡\"},{\"lv_type\":\"vip\",\"grade_name\":\"VIP会员\"}],\"area_name\":\"北京市市辖区"
													+ "\",\"enterprise_list\":[{\"id\":8,\"company_id\":1,\"distributor_id\":12,\"operator_id\""
													+ ":1,\"name\":\"示例科技有限公司\",\"enterprise_sn\":\"ENT0008\",\"logo\":\"https://cdn.example.co"
													+ "m/ent/8.png\",\"qr_code_bg_image\":\"\",\"is_employee_check_enabled\":false,\"auth_type"
													+ "\":\"mobile\",\"disabled\":false,\"sort\":0,\"created\":1764000000,\"updated\":176400000"
													+ "0,\"distributor_name\":\"城东门店\"}],\"distributor_list\":[{\"distributor_id\":12,\"name\":"
													+ "\"城东门店\",\"address\":\"科苑路 15 号\"},{\"distributor_id\":15,\"name\":\"城西门店\",\"address\":"
													+ "\"科技路 2 号\"}]}}"),
									@ExampleObject(
											name = "success-noid",
											summary = "activity_id 缺失/解析为 0（空信息对象）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"enterprise_list\":[],\"distributor_list\":"
											+ "[]}}"),
									@ExampleObject(
											name = "success-notfound",
											summary = "活动不存在/跨租户（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.registrationActivity.info】\",\"status_code\":5"
													+ "00,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → **unauthorized=false → plain ApiResult {code:401,msg:固定英文句}**"
								+ "（原文案透出，无 401001 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													SelfserviceAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"Failed to authenticate because of bad credentials or an invalid "
											+ "authorization header.\"}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（多语言覆盖读失败仅 debug 日志，不影响响应）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "selfhelp.registrationActivity.info")
	@GetMapping(value = "/selfhelp/registrationActivity/get", name = "获取报名活动详情")
	public ResponseEntity<ApiResult<Object>> getDataInfo(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @RequestParam(name = "activity_id", required = false) String activityId) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		String langTag = RequestLangTag.current(langueProperties);
		Object body = registrationActivityDataInfoService.getDataInfo(activityId, companyId, langTag);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "删除报名活动",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=false → 真实 401 plain {code:401,msg:固定英文句}，无 401001 包装**；company_id 缺失/空白/非数字/"
					+ "≤0 → 422「company_id 无效」）。**@FlexibleBody(required=false) Map，仅读取 activity_id**；JSON 且 bo"
					+ "dy.activity_id 非 null 时优先，否则扁平参数（query/form，含 activity_id[] 与括号折叠）→ getParameter 兜底，**同名"
					+ " query 与 body 等价（body 优先）**。**宽松假值（缺失/空串/0/false/空数组）→ 200 成功 data=[]（无操作）**；字符串按 PHP in"
					+ "tval 前缀解析（\"12abc\"→12），≤0 → []。租户校验（ECX-10928）：当前公司无此活动 → 422「无权访问该报名活动」；外键冲突 → 422「无法删"
					+ "除该活动」。成功删除 → 标准 ApiResult {code:200,msg:success,data:{status:true}}。副作用（@Transactional）："
					+ "物理 DELETE registration_activity 单行；**不删除多语言表与 rel_shop 关联行**。POST 触发 @ShopLog。@Activated"
					+ "(selfhelp.registrationActivity.delete) 失败 → HTTP 200 + data.status_code=500 + data.code（"
					+ "400500/400002/42014）。",
			operationId = "selfhelp.registrationActivity.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = SelfserviceRegistrationActivityDeleteBodyDoc.class),
											examples =
													@ExampleObject(
															name = "delete-body",
															summary = "按活动ID删除（body 可整体省略，activity_id 亦可走 query）",
													value =
													"{\"activity_id\":101}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data={status:true}（已删除）"
								+ "或 []（activity_id 缺失/宽松假值/解析后≤0，无操作）。"
								+ "业务失败：data.status_code=422（无权访问该报名活动 / 无法删除该活动 / company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceRegistrationActivityDeleteSuccessEnvelopeDoc.class,
													SelfserviceRegistrationActivityDeleteBizFailEnvelopeDoc.class,
													SelfserviceRegistrationActivityDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-noop",
											summary = "activity_id 缺失/假值（无操作，data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "当前公司无此活动（嵌入 422）",
											value = "{\"data\":{\"message\":\"无权访问该报名活动\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-fk",
											summary = "外键约束冲突（嵌入 422）",
											value = "{\"data\":{\"message\":\"无法删除该活动\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.registrationActivity.delete】\",\"status_code\""
													+ ":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → **unauthorized=false → plain ApiResult {code:401,msg:固定英文句}**"
								+ "（原文案透出，无 401001 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													SelfserviceAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"Failed to authenticate because of bad credentials or an invalid "
											+ "authorization header.\"}")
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
	@Activated(routeAlias = "selfhelp.registrationActivity.delete")
	@PostMapping(value = "/selfhelp/registrationActivity/del", name = "删除报名活动")
	public ResponseEntity<ApiResult<Object>> deleteData(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		// ECX-10928：删除报名活动须限定当前租户
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		Object data = registrationActivityDeleteService.deleteData(
				httpRequest, body == null ? Collections.emptyMap() : body, companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "过期报名活动",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=false → 真实 401 plain {code:401,msg:固定英文句}，无 401001 包装**；company_id 缺失/空白/非数字/"
					+ "≤0 → 422「company_id 无效」）。**入参 activity_id 不在方法签名中：经 request.getParameter 读取（query 或 form"
					+ " 均可；JSON body 不读取）**；严格 Long.parseLong（trim 后），\"12abc\"/小数/空白/≤0 → **200 成功 data=[]（无操作"
					+ "）**。租户校验（ECX-10926）：当前公司无此活动 → 422「无权访问该报名活动」。副作用：UPDATE registration_activity **仅 set e"
					+ "nd_time=now-3600（提前一小时过期，即作废）**，不改 updated 等其他字段；**方法名 restoreData 为历史命名，实际语义是作废**。成功 → "
					+ "标准 ApiResult {code:200,msg:success,data:{status:影响行数}}（**status 为整数非布尔**；同秒重复作废可为 0）。POS"
					+ "T 触发 @ShopLog。@Activated(selfhelp.registrationActivity.invalid) 失败 → HTTP 200 + data.sta"
					+ "tus_code=500 + data.code（400500/400002/42014）。",
			operationId = "selfhelp.registrationActivity.invalid",
			parameters = {
				@Parameter(name = "activity_id", in = ParameterIn.QUERY,
						description = "报名活动ID（query 或 form 传递；严格整数解析（Long.parseLong，非 intval 前缀）；缺失/非法/≤0 → 200 data=[] 无操作；须属于当前公司）",
						example = "101", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data={status:影响行数}（整数）"
								+ "或 []（activity_id 缺失/非法/≤0，无操作）。"
								+ "业务失败：data.status_code=422（无权访问该报名活动 / company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceRegistrationActivityInvalidSuccessEnvelopeDoc.class,
													SelfserviceRegistrationActivityInvalidBizFailEnvelopeDoc.class,
													SelfserviceRegistrationActivityInvalidActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "作废成功（end_time 置为 now-3600）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":1}}"),
									@ExampleObject(
											name = "success-noop",
											summary = "activity_id 缺失/非法（无操作，data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-scope",
											summary = "当前公司无此活动（嵌入 422）",
											value = "{\"data\":{\"message\":\"无权访问该报名活动\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.registrationActivity.invalid】\",\"status_code"
													+ "\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → **unauthorized=false → plain ApiResult {code:401,msg:固定英文句}**"
								+ "（原文案透出，无 401001 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													SelfserviceAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"Failed to authenticate because of bad credentials or an invalid "
											+ "authorization header.\"}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（本方法无 @Transactional）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "selfhelp.registrationActivity.invalid")
	@PostMapping(value = "/selfhelp/registrationActivity/invalid", name = "过期报名活动")
	public ResponseEntity<ApiResult<Object>> restoreData(@Parameter(hidden = true) HttpServletRequest httpRequest) {
		// ECX-10926：作废报名活动须限定当前租户
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		Object data = registrationActivityCreateService.restoreData(httpRequest, companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取报名活动列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=false → 真实 401 plain {code:401,msg:固定英文句}，无 401001 包装**；company_id 缺失/空白/非数字/"
					+ "≤0 → 422「company_id 无效」）。只读，无写库/异步/第三方副作用。全部 query 参数容错：非法值静默回退默认，**永不因参数格式报 400/422**。s"
					+ "tatus 枚举 waiting/ongoing/end（边界含等号，未知值不过滤）；is_valid 真值（非空且非\"0\"）等价 ongoing；start_time/e"
					+ "nd_time 须**同时**提供且均为 int 范围整数（可负）才按 **created（创建时间）** 过滤；distributor_id 按 intval 前缀解析，>0"
					+ " 时经 rel_shop（**LIMIT 100 命中**）反查活动 ID 集合，无命中 → total_count=0、list=[]，且每行 distributor_nam"
					+ "e 恒 []。成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}，行恒 5 键（activity_na"
					+ "me 多语言覆盖；tem_name 模板缺失时回退为 temp_id 数值）。activity_id 倒序分页。@Activated(selfhelp.registration"
					+ "Activity.easylist) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）"
					+ "。",
			operationId = "selfhelp.registrationActivity.easylist",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（整数；缺省/非法/<1 → 1）", example = "1",
						schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "pageSize", in = ParameterIn.QUERY,
						description = "每页条数（整数；缺省/非法/≤0 → 20；**无上限**）", example = "20",
						schema = @Schema(type = "string", defaultValue = "20")),
				@Parameter(name = "start_time", in = ParameterIn.QUERY,
						description = "创建时间下界（Unix 秒；过滤 **created** 而非活动开始时间；须与 end_time 同时提供且均为 int 范围整数才生效；空/\"0\"/非法 → 忽略）",
						example = "1764000000", schema = @Schema(type = "string")),
				@Parameter(name = "end_time", in = ParameterIn.QUERY,
						description = "创建时间上界（Unix 秒；规则同 start_time）",
						example = "1765000000", schema = @Schema(type = "string")),
				@Parameter(name = "status", in = ParameterIn.QUERY,
						description = "活动状态过滤：waiting=未开始（start_time≥now 且 end_time≥now）/ ongoing=进行中（start_time≤now≤end_time）/ end=已结束（start_time≤now 且 end_time≤now）；未知值不过滤",
						example = "ongoing",
						schema = @Schema(type = "string", allowableValues = {"waiting", "ongoing", "end"})),
				@Parameter(name = "is_valid", in = ParameterIn.QUERY,
						description = "仅看有效活动（真值=非空且非\"0\"，如 1/true/任意非零文本；等价 ongoing 过滤；与 status 可叠加）",
						example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "按店铺过滤（intval 前缀解析，\"12abc\"→12；≤0 忽略；>0 时经 rel_shop LIMIT 100 反查活动，且行内 distributor_name 恒 []）",
						example = "12", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}（行恒 5 键）。"
								+ "业务失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													SelfserviceRegistrationActivityEasylistSuccessEnvelopeDoc.class,
													SelfserviceRegistrationActivityEasylistBizFailEnvelopeDoc.class,
													SelfserviceRegistrationActivityEasylistActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "两行（第二行未绑定模板：tem_name 回退为 0）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":2,\"list\":[{\"activity_id\""
													+ ":101,\"activity_name\":\"新品试吃报名\",\"temp_id\":1,\"tem_name\":\"通用报名表\",\"distributor_nam"
													+ "e\":[\"城东门店\",\"城西门店\"]},{\"activity_id\":98,\"activity_name\":\"亲子烘焙体验\",\"temp_id\":0,"
													+ "\"tem_name\":0,\"distributor_name\":[]}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（含 distributor_id 无 rel_shop 命中）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【selfhelp.registrationActivity.easylist】\",\"status_code"
													+ "\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → **unauthorized=false → plain ApiResult {code:401,msg:固定英文句}**"
								+ "（原文案透出，无 401001 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysAuthFailDingoEnvelopeDoc.class,
													SelfserviceAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "unauthorized-dingo",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-plain",
											value = "{\"code\":401,\"msg\":\"Failed to authenticate because of bad credentials or an invalid "
											+ "authorization header.\"}")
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（多语言覆盖读失败仅 debug 日志，不影响响应）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "selfhelp.registrationActivity.easylist")
	@GetMapping(value = "/selfhelp/registrationActivity/easylist", name = "获取报名活动列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getEasyDatalist(
			@Parameter(hidden = true) HttpServletRequest httpRequest,
			@Parameter(hidden = true) @RequestParam(name = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(name = "pageSize", required = false) String pageSize,
			@Parameter(hidden = true) @RequestParam(name = "start_time", required = false) String startTime,
			@Parameter(hidden = true) @RequestParam(name = "end_time", required = false) String endTime,
			@Parameter(hidden = true) @RequestParam(name = "status", required = false) String status,
			@Parameter(hidden = true) @RequestParam(name = "is_valid", required = false) String isValid,
			@Parameter(hidden = true) @RequestParam(name = "distributor_id", required = false) String distributorId) {
		@SuppressWarnings("unchecked")
		Map<String, Object> jwt =
				(Map<String, Object>) httpRequest.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		long companyId = parseCompanyId(jwt);
		String langTag = RequestLangTag.current(langueProperties);
		return ResponseEntity.ok(
				ApiResult.ok(registrationActivityEasylistService.getEasyDatalist(
						companyId,
						langTag,
						page,
						pageSize,
						startTime,
						endTime,
						status,
						isValid,
						distributorId)));
	}
}
