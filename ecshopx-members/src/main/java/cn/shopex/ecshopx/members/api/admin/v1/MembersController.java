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

package cn.shopex.ecshopx.members.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.DualJwtSupport;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.ValuePresence;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersBatchUpdateGradeActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersBatchUpdateGradeBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersBatchUpdateGradeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersImageVcodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersReChangeRegDistributorActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersReChangeRegDistributorBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersReChangeRegDistributorSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersSetSalesmanActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersSetSalesmanBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersSetSalesmanSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersSmsCodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersUpdateGradeByIdActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersUpdateGradeByIdBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersUpdateGradeByIdSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersBindSalespersonActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersBindSalespersonBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersBindSalespersonSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberBasicUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberBasicUpdateBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberBasicUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberCreateBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberInfoActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberRegSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberRegSetBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberRegSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberRegSettingActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberRegSettingSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberUpdateBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberUpdateMobileActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberUpdateMobileBodyDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberUpdateMobileSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersMemberUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersOperateLogListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.members.api.admin.v1.doc.MembersOperateLogListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.members.service.admin.AdminBindUserSalespersonRelService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberBatchUpdateGradeService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberCreateMemberService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberGetMemberInfoService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberGetMemberListService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberMembersInfoUpdateService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberOperateLogListService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberReChangeRegDistributorService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberRegisterSettingService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberSmsCodeSendService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberSetMemberSalesmanService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberUpdateGradeByIdService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberUpdateMemberInfoService;
import cn.shopex.ecshopx.members.service.admin.AdminMemberUpdateMobileService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AdminAuth
@ShopLog
@Tag(name = "管理端-会员", description = "会员信息/列表/创建/更新/等级/导购/短信（members admin）")
@RestController("membersAdminV1Members")
@RequestMapping("/api/v1")
public class MembersController {

	private static final Logger log = LoggerFactory.getLogger(MembersController.class);

	/**
	 * Sentinel used when {@code distributor_id} is supplied but cannot be parsed as a base-10 {@code long}
	 * (non-numeric text, fractional number, or overflow). The request is not rejected as a client parameter
	 * format error; the value is passed through so an equality condition on distributor id matches no row,
	 * producing the same business outcome as when no qualifying data exists for update. This value must not
	 * correspond to a real distributor identifier in persisted data.
	 */
	private static final long NON_NUMERIC_DISTRIBUTOR_ID_QUERY_PLACEHOLDER = Long.MIN_VALUE;

	private final AdminMemberCreateMemberService adminMemberCreateMemberService;
	private final AdminMemberUpdateMemberInfoService adminMemberUpdateMemberInfoService;
	private final AdminBindUserSalespersonRelService adminBindUserSalespersonRelService;
	private final AdminMemberBatchUpdateGradeService adminMemberBatchUpdateGradeService;
	private final AdminMemberRegisterSettingService adminMemberRegisterSettingService;
	private final AdminMemberSmsCodeSendService adminMemberSmsCodeSendService;
	private final AdminMemberReChangeRegDistributorService adminMemberReChangeRegDistributorService;
	private final AdminMemberUpdateMobileService adminMemberUpdateMobileService;
	private final AdminMemberUpdateGradeByIdService adminMemberUpdateGradeByIdService;
	private final AdminMemberSetMemberSalesmanService adminMemberSetMemberSalesmanService;
	private final AdminMemberMembersInfoUpdateService adminMemberMembersInfoUpdateService;
	private final AdminMemberGetMemberInfoService adminMemberGetMemberInfoService;
	private final AdminMemberGetMemberListService adminMemberGetMemberListService;
	private final AdminMemberOperateLogListService adminMemberOperateLogListService;
	private final ObjectMapper objectMapper;

	public MembersController(
			AdminMemberCreateMemberService adminMemberCreateMemberService,
			AdminMemberUpdateMemberInfoService adminMemberUpdateMemberInfoService,
			AdminBindUserSalespersonRelService adminBindUserSalespersonRelService,
			AdminMemberBatchUpdateGradeService adminMemberBatchUpdateGradeService,
			AdminMemberRegisterSettingService adminMemberRegisterSettingService,
			AdminMemberSmsCodeSendService adminMemberSmsCodeSendService,
			AdminMemberReChangeRegDistributorService adminMemberReChangeRegDistributorService,
			AdminMemberUpdateMobileService adminMemberUpdateMobileService,
			AdminMemberUpdateGradeByIdService adminMemberUpdateGradeByIdService,
			AdminMemberSetMemberSalesmanService adminMemberSetMemberSalesmanService,
			AdminMemberMembersInfoUpdateService adminMemberMembersInfoUpdateService,
			AdminMemberGetMemberInfoService adminMemberGetMemberInfoService,
			AdminMemberGetMemberListService adminMemberGetMemberListService,
			AdminMemberOperateLogListService adminMemberOperateLogListService,
			ObjectMapper objectMapper) {
		this.adminMemberCreateMemberService = adminMemberCreateMemberService;
		this.adminMemberUpdateMemberInfoService = adminMemberUpdateMemberInfoService;
		this.adminBindUserSalespersonRelService = adminBindUserSalespersonRelService;
		this.adminMemberBatchUpdateGradeService = adminMemberBatchUpdateGradeService;
		this.adminMemberRegisterSettingService = adminMemberRegisterSettingService;
		this.adminMemberSmsCodeSendService = adminMemberSmsCodeSendService;
		this.adminMemberReChangeRegDistributorService = adminMemberReChangeRegDistributorService;
		this.adminMemberUpdateMobileService = adminMemberUpdateMobileService;
		this.adminMemberUpdateGradeByIdService = adminMemberUpdateGradeByIdService;
		this.adminMemberSetMemberSalesmanService = adminMemberSetMemberSalesmanService;
		this.adminMemberMembersInfoUpdateService = adminMemberMembersInfoUpdateService;
		this.adminMemberGetMemberInfoService = adminMemberGetMemberInfoService;
		this.adminMemberGetMemberListService = adminMemberGetMemberListService;
		this.adminMemberOperateLogListService = adminMemberOperateLogListService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "设置会员注册项",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + **仅 Operator JWT**（OPERATOR_JWT_USER_DATA 属性缺失/非 Map，或 company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体 4 键（均可选）：content（有效值〔非空串且非\"0\"/非 0/非 false〕→ **协议分支**：写 Redis 协议缓存 + "
							+ "协议 Redis hash + protocol_update_log，**不写 setting**）、country_code（协议语言，null/\"\"/\"0\" → zh-CN）、"
							+ "registerSettingStatus（Boolean true 或 \"true\" → true，否则 false）、"
							+ "setting（**动态键对象**/数组；is_open/is_required 缺省 → true，仅字符串 \"false\"/数字 0 → false，"
							+ "**JSON false 仍归一 true**；items 元素 ischecked 同规则；其余键透传）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；JSON 序列化失败 → 真实 500。"
							+ "副作用：Redis SET memberRegSetting / memberRegAgreementSetting；协议分支另写协议 hash + protocol_update_log（digest 去重）。"
							+ "@Activated(member.register.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.register.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "设置会员注册项请求体（4 键均可选；content 有效走协议分支，否则写 setting）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersMemberRegSetBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "setting",
														summary = "写注册字段配置",
														value =
																"{\"registerSettingStatus\":true,\"setting\":{\"habbit\":{\"name\":\"爱好\","
																		+ "\"element_type\":\"checkbox\",\"is_open\":true,\"is_required\":false,"
																		+ "\"items\":[{\"name\":\"阅读\",\"ischecked\":false}]}}}"),
												@ExampleObject(
														name = "agreement",
														summary = "协议分支（content 有效）",
														value = "{\"content\":\"<p>注册协议内容</p>\",\"country_code\":\"zh-CN\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersMemberRegSetSuccessEnvelopeDoc.class,
													MembersMemberRegSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.register.set】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id null/非数字抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；JSON 序列化失败（UncheckedIOException）/Redis 异常也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "member.register.set")
	@PostMapping(
			value = "/members/register/setting",
			name = "设置会员注册项",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> setMemberRegItems(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> map = (Map<?, ?>) attr;
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
		adminMemberRegisterSettingService.setMemberRegItems(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "获取会员注册项",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + **仅 Operator JWT**（OPERATOR_JWT_USER_DATA 属性缺失/非 Map，或 company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "无显式 query/body 参数；语言由 CountryCodeLocaleFilter（query country_code 优先，回落 Accept-Language）决定多语言切片与缓存键。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键："
							+ "setting（**动态键对象**：键=member_info 模块 is_open 配置字段 key_name，值恒 4 键 name/element_type/is_open/is_required + "
							+ "条件 items〔checkbox → {name,ischecked} 数组；select → value→label map，键恰为 0..n-1 时 label 数组〕；无开启字段 → {}）、"
							+ "registerSettingStatus（固定 true）、content_agreement（注册协议 content，缺省 \"\"）。"
							+ "company_id 超 int → 422「参数 company_id 错误」；配置 JSON 解析失败 → 422「配置字段数据解析失败」。"
							+ "副作用：只读 + checkIsNeedInit 默认配置初始化检查 + Redis 防击穿缓存/锁写入。"
							+ "@Activated(member.register.get) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.register.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 setting/registerSettingStatus/content_agreement。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（参数 company_id 错误 / 配置字段数据解析失败 /"
								+ " 操作失败！缓存时间必须大于0秒〔防御〕）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersMemberRegSettingSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersMemberRegSettingActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "获取成功（setting 动态键节选 habbit）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"setting\":{\"habbit\":{\"name\":\"爱好\","
															+ "\"element_type\":\"checkbox\",\"is_open\":true,\"is_required\":false,"
															+ "\"items\":[{\"name\":\"阅读\",\"ischecked\":false},{\"name\":\"运动\",\"ischecked\":false}]}},"
															+ "\"registerSettingStatus\":true,\"content_agreement\":\"\"}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.register.get】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id null/非数字抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "member.register.get")
	@GetMapping(
			value = "/members/register/setting",
			name = "获取会员注册项",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getMemberRegItems(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> map = (Map<?, ?>) attr;
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> payload = adminMemberRegisterSettingService.getMemberRegItems(companyId, request);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "会员列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（DualJwtSupport.requireCompanyId：jwt 缺失/company_id 缺失/≤0 → "
							+ "UnauthorizedException「未登录」；服务层再校验 Operator claims company_id 一致，不一致 → 401；"
							+ "方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；过滤器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "query 过滤 27 键（均可选，经 FlexibleHttpServletParameterMap 合并）：page（缺省 1）/pageSize（缺省 20，上限 100）、"
							+ "user_id（单值/逗号串/数组 → IN）、inviter_id、inviter_mobile（按手机号定位邀请人）、mobile（加密精确）、"
							+ "user_card_code（MC_ 前缀剥离后精确）、username（≤50，加密模糊）、name（≤50 模糊）、remarks（≤255 模糊）、source、"
							+ "grade_id（纯数字>0 精确）、vip_grade（notvip|vip|svip|vip,svip|svip,vip → 付费会员 user_id 交/差集）、"
							+ "have_consume（true/false）、tag_id（单值/逗号串/数组 → 标签关联 IN）、birthday_start/end（yyyy-MM-dd）、"
							+ "time_start_begin/end（Unix 秒）、distributor_id（≥1，团长分支）、shop_id（≥1，单值/逗号串/数组；**输出追加 shop_id/store_name 列**）、"
							+ "store_bn（精确）、store_name+employee_number（营销中心 getBindMembers 绑定会员交集）、salesman_mobile（绑定导购会员）、"
							+ "promoter_mobile（CN 手机号正则，下游会员交集）、wechat_nickname（微信昵称模糊 + 行 nickname 取值）。"
							+ "过滤无命中 → user_id IN(-1) 哨兵 → list=[]。排序 user_id DESC。"
							+ "**x-datapass-block**（header 优先，query 兜底；@DataPass 拦截器按敏感数据放行授权设置 attr）：非 0 时 mobile/username/inviter 脱敏，"
							+ "原值回显 data.datapass_block。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键 list/total_count/datapass_block；"
							+ "行 46 基础键 + 富化键（tagList/is_chief/reg_distributor_name/maintain_store/inviter/requestFields/datapassRequestFields/"
							+ "salesperson_info 等；shop_id/store_name 仅 shop_id 过滤时；is_can_changepid/promoter_info 仅 common.oem-shuyun=true）；"
							+ "headimgurl/is_had_vip/is_open/is_vip/other_params **不输出**。"
							+ "参数校验失败 → 422（分页参数错误 / 每页显示数量最大100 / 最多输入255字 / 最多输入50字 / 请填写正确的开始/结束日期 /"
							+ " 有无购买记录参数不正确 / 请确认您选择的店铺/门店是否存在 / 付费会员类型参数不正确 / 来源推广员请填写正确的手机号 /"
							+ " 请填写正确的生日开始/结束日期 / 参数 company_id 错误）。"
							+ "副作用：只读查询 + 营销中心/CRM 第三方只读调用（失败按空处理）+ @DataPass 放行审计。"
							+ "@Activated(member.list) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 list/total_count/datapass_block。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（分页参数错误 / 每页显示数量最大100 / 最多输入255字 /"
								+ " 最多输入50字 / 请填写正确的开始日期 / 请填写正确的结束日期 / 有无购买记录参数不正确 / 请确认您选择的店铺是否存在 /"
								+ " 请确认您选择的门店是否存在 / 付费会员类型参数不正确 / 来源推广员请填写正确的手机号 / 请填写正确的生日开始日期 /"
								+ " 请填写正确的生日结束日期 / 参数 company_id 错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersMemberListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersMemberListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（行键节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"user_id\":1001,\"company_id\":1,\"grade_id\":1,"
															+ "\"mobile\":\"13800138000\",\"username\":\"张三\",\"name\":\"张三\",\"sex\":1,\"nickname\":\"\","
															+ "\"vip_grade\":\"svip\",\"tagList\":[{\"user_id\":1001,\"tag_id\":1,\"company_id\":1,\"tag_name\":\"高价值\","
															+ "\"description\":\"\",\"tag_icon\":\"\",\"saleman_id\":0,\"tag_status\":\"self\",\"category_id\":0,"
															+ "\"self_tag_count\":0,\"tag_color\":\"#ff1939\",\"font_color\":\"#ffffff\",\"distributor_id\":0,"
															+ "\"created\":1700000000,\"updated\":1700000000,\"source\":\"self\",\"wechat_tag_id\":\"\"}],"
															+ "\"is_chief\":0,\"reg_distributor_name\":\"总店\",\"maintain_store\":\"\",\"inviter\":\"-\","
															+ "\"requestFields\":{},\"datapassRequestFields\":{\"mobile\":[]},\"created\":1700000000,\"updated\":1700000000}],"
															+ "\"total_count\":1,\"datapass_block\":0}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "过滤无命中（list 恒 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0,\"datapass_block\":0}}"),
									@ExampleObject(
											name = "fail-page",
											summary = "分页参数错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"分页参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 requireCompanyId/服务层 company_id 校验抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
			description = "页码（缺省 1，最小 1；非数字/＜1 → 422「分页参数错误」）",
			schema = @Schema(type = "integer", defaultValue = "1"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
			description = "每页条数（缺省 20，最小 1，上限 100；超限 → 422「每页显示数量最大100」）",
			schema = @Schema(type = "integer", defaultValue = "20"), example = "20")
	@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
			description = "会员 ID（单值/逗号串/数组 → IN；非法元素忽略）",
			schema = @Schema(type = "string"), example = "1001,1002")
	@Parameter(in = ParameterIn.QUERY, name = "inviter_id", required = false,
			description = "邀请人 ID（精确）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "inviter_mobile", required = false,
			description = "邀请人手机号（定位邀请人 user_id；查无 → 空结果）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "手机号（加密后精确匹配）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "user_card_code", required = false,
			description = "用户卡号（MC_ 前缀剥离后精确匹配）",
			schema = @Schema(type = "string"), example = "MC_0001")
	@Parameter(in = ParameterIn.QUERY, name = "username", required = false,
			description = "用户名/真实姓名（≤50 字，加密模糊；超长 → 422「最多输入50字」）",
			schema = @Schema(type = "string"), example = "张三")
	@Parameter(in = ParameterIn.QUERY, name = "name", required = false,
			description = "昵称/姓名（≤50 字模糊；超长 → 422「最多输入50字」）",
			schema = @Schema(type = "string"), example = "张三")
	@Parameter(in = ParameterIn.QUERY, name = "remarks", required = false,
			description = "备注（≤255 字模糊；超长 → 422「最多输入255字」）",
			schema = @Schema(type = "string"), example = "VIP")
	@Parameter(in = ParameterIn.QUERY, name = "source", required = false,
			description = "来源 source_from（精确）",
			schema = @Schema(type = "string"), example = "default")
	@Parameter(in = ParameterIn.QUERY, name = "grade_id", required = false,
			description = "会员卡等级 ID（纯数字>0 精确；非纯数字忽略）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "vip_grade", required = false,
			description = "付费会员类型（notvip|vip|svip|vip,svip|svip,vip；其它 → 422「付费会员类型参数不正确」）",
			schema = @Schema(type = "string"), example = "svip")
	@Parameter(in = ParameterIn.QUERY, name = "have_consume", required = false,
			description = "有无购买记录（true/false；其它 → 422「有无购买记录参数不正确」）",
			schema = @Schema(type = "string"), example = "true")
	@Parameter(in = ParameterIn.QUERY, name = "tag_id", required = false,
			description = "标签 ID（单值/逗号串/数组 → 标签关联 IN，去重排序非 0）",
			schema = @Schema(type = "string"), example = "1,2")
	@Parameter(in = ParameterIn.QUERY, name = "birthday_start", required = false,
			description = "生日开始（yyyy-MM-dd；格式错 → 422「请填写正确的生日开始日期」）",
			schema = @Schema(type = "string"), example = "1990-01-01")
	@Parameter(in = ParameterIn.QUERY, name = "birthday_end", required = false,
			description = "生日结束（yyyy-MM-dd；格式错 → 422「请填写正确的生日结束日期」）",
			schema = @Schema(type = "string"), example = "2000-12-31")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_begin", required = false,
			description = "注册开始（Unix 秒；非数字 → 422「请填写正确的开始日期」）",
			schema = @Schema(type = "string"), example = "1700000000")
	@Parameter(in = ParameterIn.QUERY, name = "time_start_end", required = false,
			description = "注册结束（Unix 秒；非数字 → 422「请填写正确的结束日期」）",
			schema = @Schema(type = "string"), example = "1800000000")
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "门店 ID（≥1；＜1/非数字 → 422「请确认您选择的店铺是否存在」；团长分支过滤）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "shop_id", required = false,
			description = "门店 ID（≥1，单值/逗号串/数组；＜1/非数字 → 422「请确认您选择的门店是否存在」；**输出追加 shop_id/store_name 列**）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "store_bn", required = false,
			description = "门店编号（精确匹配）",
			schema = @Schema(type = "string"), example = "S001")
	@Parameter(in = ParameterIn.QUERY, name = "store_name", required = false,
			description = "门店名（与 employee_number 一起经营销中心 getBindMembers 查绑定会员交集；失败/无 → 空结果）",
			schema = @Schema(type = "string"), example = "总店")
	@Parameter(in = ParameterIn.QUERY, name = "employee_number", required = false,
			description = "导购编号（与 store_name 一起经营销中心 getBindMembers 查绑定会员交集）",
			schema = @Schema(type = "string"), example = "E001")
	@Parameter(in = ParameterIn.QUERY, name = "salesman_mobile", required = false,
			description = "导购手机号（定位绑定会员 user_id；查无 → 空结果）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "promoter_mobile", required = false,
			description = "来源推广员手机号（CN 手机号正则；不符 → 422「来源推广员请填写正确的手机号」；下游会员交集）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "wechat_nickname", required = false,
			description = "微信昵称（模糊预过滤；行 nickname 取微信昵称，否则恒 \"\"）",
			schema = @Schema(type = "string"), example = "微信用户")
	@Parameter(in = ParameterIn.QUERY, name = "x-datapass-block", required = false,
			description = "datapass 阻断标记（header 优先；非 0/非 false → 脱敏 mobile/username/inviter；原值回显 data.datapass_block）",
			schema = @Schema(type = "string"), example = "0")
	@Parameter(in = ParameterIn.HEADER, name = "x-datapass-block", required = false,
			description = "datapass 阻断标记（优先于 query；@DataPass 拦截器按敏感数据放行授权设置 attr）",
			schema = @Schema(type = "string"), example = "0")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@DataPass
	@Activated(routeAlias = "member.list")
	@GetMapping(value = "/members", name = "会员列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getMemberList(
			@Parameter(hidden = true) HttpServletRequest request) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		long companyId = DualJwtSupport.requireCompanyId(request);
		Object payload = adminMemberGetMemberListService.getMemberList(companyId, merged, request);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "会员信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（DualJwtSupport.requireCompanyId：缺失/company_id≤0 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。**GET 双通道**：user_id/mobile 可经 query 或 @FlexibleBody body 传入"
							+ "（body 覆盖 query；OAS 不输出 GET requestBody，按等价 query 表达）。"
							+ "user_id/mobile 均未提供（null/false/空白/\"0\"/空集合/空映射/数字 0）→ 占位 {username:\"无\",mobile:\"无\",gradeInfo:\"\"}；"
							+ "user_id 提供但非法（非整数字面量/小数/溢出）或行查无 → data=[]。"
							+ "命中 → 完整会员行（62 键）：基础 members+members_info；富化配置请求字段（requestFields/datapassRequestFields）、"
							+ "标签（tagList/operation_tags/system_tags/tag_summary/tag_permissions/tag_data_status）、会员卡（cardInfo/gradeInfo）、"
							+ "付费等级（vipgrade）、优惠券数（coupon_num）、微信（wechatUserInfo）、营销中心导购（salesperson_info/store_info）、"
							+ "储值（deposit）、积分（point）；reg_distributor 覆盖为门店名称。"
							+ "@DataPass 阻断（x-datapass-block=1）时脱敏 mobile/username/birthday/address/sex。"
							+ "副作用：只读查询 + 配置字段富化（可能初始化默认字段）+ 营销中心签名 HTTP 调用（有 unionid 时）。"
							+ "@Activated(member.info) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 三形态（完整行 62 键 / 占位 3 键 / []）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（配置字段数据解析失败 / 参数 company_id 错误）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersMemberInfoSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersMemberInfoActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中会员（完整行，节选关键键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"user_id\":1,\"company_id\":1,\"grade_id\":1,"
															+ "\"mobile\":\"13800138000\",\"username\":\"张三\",\"name\":\"张三\",\"sex\":1,"
															+ "\"reg_distributor\":\"总店\",\"created\":1700000000,\"updated\":1700000000,"
															+ "\"requestFields\":{\"mobile\":\"13800138000\"},\"datapassRequestFields\":{\"mobile\":[\"mobile\"]},"
															+ "\"tagList\":[],\"operation_tags\":[],\"system_tags\":[],"
															+ "\"tag_summary\":{\"operation_count\":0,\"system_count\":0,\"snapshot_at\":1700000000},"
															+ "\"tag_permissions\":{\"can_view\":true,\"can_add_operation\":true,\"can_remove_operation\":true,\"can_edit_system\":false},"
															+ "\"tag_data_status\":\"ready\",\"cardInfo\":[],\"gradeInfo\":null,"
															+ "\"vipgrade\":{\"is_vip\":false},\"coupon_num\":0,\"wechatUserInfo\":[],"
															+ "\"salesperson_info\":[],\"store_info\":{\"store_bn\":\"\",\"store_name\":\"\"},"
															+ "\"deposit\":0,\"point\":0}}"),
									@ExampleObject(
											name = "success-placeholder",
											summary = "未提供查询键（占位 3 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"username\":\"无\",\"mobile\":\"无\",\"gradeInfo\":\"\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "user_id 非法或行查无（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 DualJwtSupport.requireCompanyId 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/营销中心异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "user_id", required = false,
			description = "会员 user_id（整数字面量；与 mobile 均未提供 → 占位；提供但非法 → data=[]；经 query 或 body 传入，body 覆盖）",
			schema = @Schema(type = "string"), example = "1")
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = false,
			description = "手机号（trim 后加密匹配；与 user_id 均未提供 → 占位；经 query 或 body 传入，body 覆盖）",
			schema = @Schema(type = "string"), example = "13800138000")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@DataPass
	@Activated(routeAlias = "member.info")
	@GetMapping(value = "/member", name = "会员信息", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Object>> getMemberInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = DualJwtSupport.requireCompanyId(request);
		Object payload = adminMemberGetMemberInfoService.getMemberInfo(companyId, merged, request);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "短信验证码",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（DualJwtSupport.requireCompanyId：缺失/company_id≤0 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。**本路由无 @Activated**。"
							+ "query 参数（经 request.getParameter 读取）：mobile 必填（^1\\d{10}$，否则 422「手机号码错误」）；"
							+ "type 可选（缺省 sign；type=sign 且手机号已注册 → 422「该手机号已注册」）；"
							+ "token 必填（图片验证码 token，空 → 422「请输入图片验证码token」）；yzm 必填（图片验证码，空 → 422「请输入图片验证码」，错误 → 422「图片验证码错误」）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status（布尔，固定 true）。"
							+ "副作用：消费图片验证码（Redis）+ 发送短信（第三方 deliver）。",
			operationId = "member.sms.code")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（手机号码错误 / 该手机号已注册 /"
								+ " 请输入图片验证码token / 请输入图片验证码 / 图片验证码错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersSmsCodeSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "短信发送成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号格式错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"手机号码错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-registered",
											summary = "手机号已注册（type=sign，嵌入 422）",
											value = "{\"data\":{\"message\":\"该手机号已注册\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-vcode",
											summary = "图片验证码错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"图片验证码错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 DualJwtSupport.requireCompanyId 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis/短信异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "mobile", required = true,
			description = "手机号（必填；须 ^1\\d{10}$，否则 422「手机号码错误」）",
			schema = @Schema(type = "string"), example = "13800138000")
	@Parameter(in = ParameterIn.QUERY, name = "type", required = false,
			description = "短信场景（缺省 sign；type=sign 且手机号已注册 → 422「该手机号已注册」）",
			schema = @Schema(type = "string", defaultValue = "sign"), example = "sign")
	@Parameter(in = ParameterIn.QUERY, name = "token", required = true,
			description = "图片验证码 token（必填；空 → 422「请输入图片验证码token」）",
			schema = @Schema(type = "string"), example = "a1b2c3d4e5f6")
	@Parameter(in = ParameterIn.QUERY, name = "yzm", required = true,
			description = "图片验证码（必填；空 → 422「请输入图片验证码」；错误 → 422「图片验证码错误」）",
			schema = @Schema(type = "string"), example = "8f3k")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@GetMapping(value = "/member/sms/code", name = "短信验证码", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getSmsCode(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		String mobile = request.getParameter("mobile");
		String type = request.getParameter("type");
		String token = request.getParameter("token");
		String yzm = request.getParameter("yzm");
		adminMemberSmsCodeSendService.getSmsCode(companyId, mobile, type, token, yzm);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "图片验证码",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（DualJwtSupport.requireCompanyId：缺失/company_id≤0 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。**本路由无 @Activated**。"
							+ "query 参数：type 验证码场景（缺省 sign）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 imageToken（md5 token）+ imageData（PNG data URL）。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）。副作用：Redis 写验证码短语（带 TTL）。",
			operationId = "member.image.code")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 imageToken + imageData。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = MembersImageVcodeSuccessEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "success",
												summary = "验证码生成成功",
												value =
														"{\"code\":200,\"msg\":\"success\",\"data\":{\"imageToken\":\"a1b2c3d4e5f6\","
																+ "\"imageData\":\"data:image/png;base64,iVBORw0KGgo...\"}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 DualJwtSupport.requireCompanyId 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；渲染/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Parameter(in = ParameterIn.QUERY, name = "type", required = false,
			description = "验证码场景（经 request 读取；缺省 sign）",
			schema = @Schema(type = "string", defaultValue = "sign"), example = "sign")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = false)
	@GetMapping(value = "/member/image/code", name = "图片验证码", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, String>>> getImageVcode(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = DualJwtSupport.requireCompanyId(request);
		String raw = request.getParameter("type");
		String type = raw == null ? "sign" : raw;
		Map<String, String> data = adminMemberRegisterSettingService.generateImageVcode(companyId, type);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "新增会员",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（DualJwtSupport.requireCompanyId：缺失/company_id≤0 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）："
							+ "mobile 必填（^1[3456789][0-9]{9}$；空 → 422「手机号必填」；格式错 → 422「请填写正确的手机号」；已存在 → 422「手机号已存在」）；"
							+ "distributor_id 可选（宽松 long → 0）；其余键忽略。等级取公司默认等级（缺失 → 422「缺少默认等级」）；"
							+ "用户名/密码服务端随机生成，卡号 Redis 分配；插入异常 → 422「会员添加失败」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为会员行（29 键，user_id 字符串、source/monitor 系 0→null）"
							+ "+ gradeInfo（shaped 9 键，查无 → {}）+ vipgrade（无等级 → {is_vip:false}）。"
							+ "副作用（事务）：INSERT members + members_info + 推广员/门店会员副作用 + 每日活跃 Redis；afterCommit 发布建会员事件；注销会员营销判定。"
							+ "@Activated(member.create) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "新增会员入参（@FlexibleBody；mobile 必填；distributor_id 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersMemberCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"mobile\":\"13800138000\",\"distributor_id\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为会员行 29 键 + gradeInfo + vipgrade。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（手机号必填 / 请填写正确的手机号 / 手机号已存在 / 缺少默认等级 / 会员添加失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersMemberCreateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersMemberCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "新增成功（data 会员行 + gradeInfo + vipgrade，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"user_id\":\"1\",\"company_id\":1,\"grade_id\":1,"
															+ "\"mobile\":\"13800138000\",\"region_mobile\":\"13800138000\",\"mobile_country_code\":\"86\","
															+ "\"user_card_code\":\"ABC123DEF456\",\"source_id\":null,\"monitor_id\":null,"
															+ "\"disabled\":false,\"created\":1700000000,\"updated\":1700000000,"
															+ "\"gradeInfo\":{\"grade_id\":1,\"company_id\":\"1\",\"grade_name\":\"普通会员\",\"default_grade\":true,"
															+ "\"background_pic_url\":\"\",\"promotion_condition\":[],\"privileges\":{},\"description\":\"\",\"grade_background\":\"\"},"
															+ "\"vipgrade\":{\"is_vip\":false}}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号格式错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写正确的手机号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-exists",
											summary = "手机号已存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"手机号已存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.create】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 DualJwtSupport.requireCompanyId 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "member.create")
	@PostMapping(value = "/member", name = "新增会员", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> createMember(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		long companyId = DualJwtSupport.requireCompanyId(request);
		return ResponseEntity.ok(ApiResult.ok(adminMemberCreateMemberService.createMember(companyId, merged)));
	}

	@Operation(
			summary = "更新会员信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（DualJwtSupport.requireCompanyId：缺失/company_id≤0 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）："
							+ "user_id 必填正整数（缺失/null/空白 → 422「缺少会员id」；非 long/≤0 → 422「会员id格式错误」）；"
							+ "**仅 disabled/remarks/name 三键生效**（其余键忽略）：disabled 宽松布尔归一（触发新客系统标签 reconcile）；"
							+ "remarks null→null 否则字符串；name 经 fixedEncryptMobile 加密入库。"
							+ "行查无 → 422「用户不存在」；主表更新 0 行 → 422「会员不存在」；name 更新 members_info 查无 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为 members 主表行（29 键；reg_distributor 原始 int，不覆盖名称）。"
							+ "副作用：UPDATE members + 新客系统标签 reconcile + UPDATE members_info（name）。"
							+ "@Activated(member.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新会员信息入参（@FlexibleBody；user_id 必填；仅 disabled/remarks/name 生效）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersMemberUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"user_id\":1,\"disabled\":false,\"remarks\":\"VIP 客户\",\"name\":\"张三\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为 members 主表行（29 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（缺少会员id / 会员id格式错误 / 用户不存在 / 会员不存在 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersMemberUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersMemberUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 为 members 主表行 29 键，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"user_id\":1,\"company_id\":1,\"grade_id\":1,"
															+ "\"mobile\":\"13800138000\",\"disabled\":false,\"remarks\":\"VIP 客户\","
															+ "\"reg_distributor\":0,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-user-id",
											summary = "缺少会员 id（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少会员id\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "用户不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"用户不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 DualJwtSupport.requireCompanyId 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "member.update")
	@PatchMapping(value = "/member", name = "更新会员信息", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateMemberInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		if (!merged.containsKey("user_id")) {
			throw new BadRequestException("缺少会员id");
		}
		Object userIdObj = merged.get("user_id");
		if (userIdObj == null) {
			throw new BadRequestException("缺少会员id");
		}
		String userIdRaw = String.valueOf(userIdObj).trim();
		if (userIdRaw.isEmpty()) {
			throw new BadRequestException("缺少会员id");
		}
		long userId;
		try {
			userId = Long.parseLong(userIdRaw);
		} catch (NumberFormatException e) {
			throw new BadRequestException("会员id格式错误");
		}
		if (userId <= 0L) {
			throw new BadRequestException("会员id格式错误");
		}
		long companyId = DualJwtSupport.requireCompanyId(request);
		Map<String, Object> payload = new LinkedHashMap<>();
		if (merged.containsKey("disabled")) {
			payload.put("disabled", merged.get("disabled"));
		}
		if (merged.containsKey("remarks")) {
			payload.put("remarks", merged.get("remarks"));
		}
		if (merged.containsKey("name")) {
			payload.put("name", merged.get("name"));
		}
		Map<String, Object> data =
				adminMemberUpdateMemberInfoService.updateMemberInfo(companyId, userId, payload);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "更新会员手机",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator/POS 双 JWT（claims 缺失/空 或 requireCompanyId 缺失/company_id≤0 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）："
							+ "newMobile 必填 truthy（null/false/数字 0/空白/\"0\" → 422「请填写正确的手机号」；**无正则格式校验**）；"
							+ "user_id 必填正整数（非法 → 422「更新的用户不存在！」）；oldMobile 可选（trim 非空 → 附加加密匹配条件）。"
							+ "目标行查无 → 422「更新的用户不存在！」；新号占用 → 422「用户手机号已经存在」；更新 0 行 → 422「user_id={id}的会员不存在」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为 members 主表行（29 键；**mobile 覆盖为新手机号明文**）。"
							+ "副作用：UPDATE members（mobile 加密 + updated）+ INSERT member_operate_log（operate_type=mobile，operater 取自 JWT）。"
							+ "@Activated(member.upate.mobile) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.upate.mobile",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新会员手机入参（@FlexibleBody；newMobile/user_id 必填；oldMobile 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersMemberUpdateMobileBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"user_id\":1,\"newMobile\":\"13900139000\",\"oldMobile\":\"13800138000\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为 members 主表行（29 键，mobile 新明文）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（请填写正确的手机号 / 更新的用户不存在！ / 用户手机号已经存在 / user_id={id}的会员不存在）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersMemberUpdateMobileSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersMemberUpdateMobileActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 为 members 主表行，mobile 新明文，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"user_id\":1,\"company_id\":1,\"grade_id\":1,"
															+ "\"mobile\":\"13900139000\",\"region_mobile\":\"13800138000\",\"source_id\":null,"
															+ "\"disabled\":false,\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "新手机号无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写正确的手机号\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-occupied",
											summary = "新号已被占用（嵌入 422）",
											value = "{\"data\":{\"message\":\"用户手机号已经存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.upate.mobile】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 claims 缺失/空 或 requireCompanyId 抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "member.upate.mobile")
	@PutMapping(value = "/member", name = "更新会员手机", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateMobileById(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Map<String, Object> jwt = DualJwtSupport.claims(request);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = DualJwtSupport.requireCompanyId(request);
		LinkedHashMap<String, Object> data =
				adminMemberUpdateMobileService.updateMobileById(companyId, jwt, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "设置导购员",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（属性非 Map / company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）："
							+ "user_ids 必填（{user_id} 对象数组或 JSON 数组字符串，元素 user_id 正整数 long；null/空白/非数组/标量数字元素/非法 → 422「会员id必填」）；"
							+ "salesman_id 必填 long（null/空白/非 long → 422「导购员必填」）。"
							+ "distributor_id **仅 query 读取**（null/空白 → null；非数字 → Long.MIN_VALUE 哨兵，匹配无行）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true（boolean）。"
							+ "副作用：更新会员导购关系。"
							+ "@Activated(member.upate.salesman) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.upate.salesman",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "设置导购员入参（@FlexibleBody；user_ids/salesman_id 必填；distributor_id 走 query）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersSetSalesmanBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"user_ids\":[{\"user_id\":1},{\"user_id\":2}],\"salesman_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（会员id必填 / 导购员必填 / 导购设置业务失败）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersSetSalesmanSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersSetSalesmanActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-users",
											summary = "会员 id 必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"会员id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-salesman",
											summary = "导购员必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"导购员必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.upate.salesman】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map/company_id 缺失/非数字 → UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
			description = "分销商/门店 ID（仅 query 读取；null/空白 → null；非数字 → Long.MIN_VALUE 哨兵，匹配无行）",
			schema = @Schema(type = "string"), example = "1")
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "member.upate.salesman")
	@PutMapping(value = "/member/salesman", name = "设置导购员", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> setMemberSalesman(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwtMap = (Map<?, ?>) attr;
		Object companyIdObj = jwtMap.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
		String distParam = request.getParameter("distributor_id");
		Long distributorId;
		if (distParam == null || !StringUtils.hasText(distParam.trim())) {
			distributorId = null;
		} else {
			try {
				distributorId = Long.parseLong(distParam.trim());
			} catch (NumberFormatException e) {
				distributorId = NON_NUMERIC_DISTRIBUTOR_ID_QUERY_PLACEHOLDER;
			}
		}
		adminMemberSetMemberSalesmanService.setMemberSalesman(companyId, distributorId, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "更新等级",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（属性非 Map / company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）："
							+ "user_id 必填正整数（非法 → 422「更新的用户不存在！」）；grade_id 必填 long（否则 422「会员等级必填」）；"
							+ "remarks 可选（日志备注）；old_grade_id 可选（日志 oldData）。"
							+ "行查无 → 422「更新的用户不存在！」；更新 0 行 → 422「更新失败，user_id={id}」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为 members 主表行（29 键；**mobile 解密明文**）。"
							+ "副作用：UPDATE members.grade_id + updated + INSERT member_operate_log（operate_type=grade_id）。"
							+ "@Activated(member.upate.grade_id) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.upate.grade_id",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新等级（单会员）入参（@FlexibleBody；user_id/grade_id 必填；remarks/old_grade_id 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersUpdateGradeByIdBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"user_id\":1,\"grade_id\":2,\"remarks\":\"升级\",\"old_grade_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为 members 主表行（29 键，mobile 解密明文）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（更新的用户不存在！ / 会员等级必填 / 更新失败，user_id={id}）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersUpdateGradeByIdSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersUpdateGradeByIdActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 为 members 主表行，mobile 明文，节选）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"user_id\":1,\"company_id\":1,\"grade_id\":2,"
															+ "\"mobile\":\"13800138000\",\"source_id\":null,\"disabled\":false,"
															+ "\"created\":1700000000,\"updated\":1700000000}}"),
									@ExampleObject(
											name = "fail-grade",
											summary = "会员等级必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"会员等级必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "用户不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"更新的用户不存在！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.upate.grade_id】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map/company_id 缺失/非数字 → UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "member.upate.grade_id")
	@PutMapping(value = "/member/grade", name = "更新等级", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateGradeById(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwtMap = (Map<?, ?>) attr;
		Object companyIdObj = jwtMap.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
		LinkedHashMap<String, Object> data =
				adminMemberUpdateGradeByIdService.updateGradeById(companyId, jwtMap, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "批量更新等级",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（属性非 Map / company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）："
							+ "user_ids 必填（对象数组 [{user_id}] 或 JSON 数组字符串；空 → 422「未指定用户」；非对象数组 → 422「用户id格式错误」；"
							+ "元素 user_id 必填 long，否则 422「会员 id 必填」）；grade_id 必填 long（否则 422「会员等级必填」）；remarks 可选（日志备注）。"
							+ "逐用户行查无 → 422「更新的用户不存在！」；更新 0 行 → 422「更新失败，user_id={id}」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，**data 为 merged 入参原样回显**（固定 user_ids/grade_id/remarks + 透传键）。"
							+ "副作用：逐用户 UPDATE members.grade_id + updated + INSERT member_operate_log（operate_type=grade_id）。"
							+ "@Activated(member.upate.grade_ids) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.upate.grade_ids",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "批量更新等级入参（@FlexibleBody；user_ids/grade_id 必填；remarks 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersBatchUpdateGradeBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"user_ids\":[{\"user_id\":1},{\"user_id\":2}],\"grade_id\":2,\"remarks\":\"批量升级\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为 merged 入参回显（user_ids/grade_id/remarks + 透传键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（未指定用户 / 用户id格式错误 / 会员等级必填 / 会员 id 必填 /"
								+ " 更新的用户不存在！ / 更新失败，user_id={id}）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersBatchUpdateGradeSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersBatchUpdateGradeActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data 回显入参）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"user_ids\":[{\"user_id\":1},{\"user_id\":2}],"
															+ "\"grade_id\":2,\"remarks\":\"批量升级\"}}"),
									@ExampleObject(
											name = "fail-users",
											summary = "未指定用户（嵌入 422）",
											value = "{\"data\":{\"message\":\"未指定用户\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "用户不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"更新的用户不存在！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.upate.grade_ids】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map/company_id 缺失/非数字 → UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "member.upate.grade_ids")
	@PatchMapping(value = "/member/grade", name = "批量更新等级", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateGrade(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwtMap = (Map<?, ?>) attr;
		Object companyIdObj = jwtMap.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> echo = adminMemberBatchUpdateGradeService.updateGrade(companyId, jwtMap, merged);
		return ResponseEntity.ok(ApiResult.ok(echo));
	}

	@Operation(
			summary = "批量更新注册分销商",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（属性非 Map / company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）："
							+ "user_id 必填（柔性：标量 long / JSON 数组 / 数字字符串，正整数去重；缺失/null → 422「会员ID必填」；非法 → 422「会员ID不能为空」/「有效的会员ID不能为空」）；"
							+ "distributor_id 必填 long（缺失/null → 422「分销商ID必填」；非 long → 422「分销商ID格式错误」）。"
							+ "会员查无 → 422「未找到指定的会员信息」；查询 LIMIT 1000（created DESC）；仅更新 op_distributor 与目标不一致者，全一致 → 跳过。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 3 键 status=true + message（更新成功 / 所有会员门店已一致，无需更新）+ affected_rows。"
							+ "副作用：UPDATE members.op_distributor + 通知导购端解绑（营销中心 best-effort）+ 门店好友关系同步（best-effort）。"
							+ "@Activated(member.update.reg_distributor) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.update.reg_distributor",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "批量更新注册分销商入参（@FlexibleBody；user_id/distributor_id 均必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersReChangeRegDistributorBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"user_id\":[1,2,3],\"distributor_id\":1}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 3 键 status/message/affected_rows。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（会员ID必填 / 分销商ID必填 / 分销商ID格式错误 /"
								+ " 会员ID不能为空 / 有效的会员ID不能为空 / 未找到指定的会员信息）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersReChangeRegDistributorSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersReChangeRegDistributorActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"message\":\"更新成功\",\"affected_rows\":2}}"),
									@ExampleObject(
											name = "success-skip",
											summary = "门店已一致跳过",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"message\":\"所有会员门店已一致，无需更新\",\"affected_rows\":0}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "会员查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"未找到指定的会员信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.update.reg_distributor】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map/company_id 缺失/非数字 → UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "member.update.reg_distributor")
	@PutMapping(value = "/member/regDistributor", name = "批量更新注册分销商", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> reChangeRegDistributor(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwtMap = (Map<?, ?>) attr;
		Object companyIdObj = jwtMap.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
		return ResponseEntity.ok(ApiResult.ok(adminMemberReChangeRegDistributorService.reChangeRegDistributor(companyId, merged)));
	}

	@Operation(
			summary = "会员操作日志",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + **仅 Operator JWT**（OPERATOR_JWT_USER_DATA 属性缺失/非 Map，或 company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "query 参数 user_id（可选；**非数字 → 空结果 total_count=0/list=[]**；0/空白 → 不过滤返回全公司日志；有效非 0 → 精确匹配）。"
							+ "**固定第 1 页 100 条**（Page(1,100)，无分页参数），created DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（int）/list（行恒 9 键）。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；DB 异常未捕获 → 真实 500。副作用：无（只读）。"
							+ "@Activated(member.operate.logs) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.operate.logs")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（行 9 键；固定前 100 条）。"
								+ "@Activated 失败也走 HTTP 200：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersOperateLogListSuccessEnvelopeDoc.class,
													MembersOperateLogListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "日志列表成功（行 9 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"company_id\":1,"
															+ "\"user_id\":1001,\"operate_type\":\"mobile\",\"remarks\":\"\",\"old_data\":\"\",\"new_data\":\"\","
															+ "\"operater\":\"admin\",\"created\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "user_id 非数字/无数据（list 恒 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.operate.logs】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id null/非数字抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "member.operate.logs")
	@GetMapping(
			value = "/operate/loglist",
			name = "会员操作日志",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> gerMemberOperateLogList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "会员 user_id（可选；非数字 → 空结果；0/空白 → 全公司日志；有效非 0 → 精确）",
					example = "1001", schema = @Schema(type = "string"))
					@RequestParam(value = "user_id", required = false) String userId) {
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> map = (Map<?, ?>) attr;
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> payload = adminMemberOperateLogListService.gerMemberOperateLogList(companyId, userId);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "绑定导购关系",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT（属性非 Map / company_id 缺失/非数字 → UnauthorizedException「未登录」，"
							+ "方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器/拦截器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）+ query 双通道（body 覆盖）："
							+ "users 必填（JSON 数组字符串，元素整数/数字字符串；空 → 422「用户必选」；非法 → 422「用户id格式错误」）；"
							+ "salesperson_id 必填（空 → 422「导购员必选」；非 long → 422「导购员id格式错误」；不存在 → 422「导购员不存在」）；"
							+ "distributor_id 可选（仅 merged 值 unset/空白/0/false 时取 query 值作导购归属校验；非 long → 422「分销商id格式错误」）。"
							+ "按 unionid 展开同会员关联，逐 uid 解绑旧关系 + 绑定/插入目标导购关系（更新 0 行 → 422「未查询到更新数据」）+ 写绑定日志。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 success（boolean；userIds 空 → false）。"
							+ "副作用：UPDATE/INSERT work_wechat_rel + INSERT work_wechat_rel_logs（逐 uid 事务）。"
							+ "@Activated(member.bindusersalesperson.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。",
			operationId = "member.bindusersalesperson.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "绑定导购关系入参（@FlexibleBody；users/salesperson_id 必填；distributor_id 可选）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersBindSalespersonBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"users\":\"[1,2,3]\",\"salesperson_id\":1,\"distributor_id\":0}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 success（boolean）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（企业id必填 / 用户必选 / 用户id格式错误 / 导购员必选 /"
								+ " 导购员id格式错误 / 分销商id格式错误 / 导购员不存在 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersBindSalespersonSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersBindSalespersonActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "绑定成功（data.success=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"success\":true}}"),
									@ExampleObject(
											name = "fail-salesperson",
											summary = "导购员不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"导购员不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-users",
											summary = "用户 id 格式错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"用户id格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.bindusersalesperson.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性非 Map/company_id 缺失/非数字 → UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "member.bindusersalesperson.update")
	@PostMapping(
			value = "/member/bindusersalespersonrel",
			name = "绑定导购关系",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> bindUserSalespersonRel(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> map = (Map<?, ?>) attr;
		Object companyIdObj = map.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
		merged.put("company_id", companyId);
		if (merged.get("company_id") == null) {
			throw new BadRequestException("企业id必填");
		}
		Object usersObj = merged.get("users");
		if (usersObj == null || !StringUtils.hasText(String.valueOf(usersObj).trim())) {
			throw new BadRequestException("用户必选");
		}
		Object spRequired = merged.get("salesperson_id");
		if (spRequired == null || !StringUtils.hasText(String.valueOf(spRequired).trim())) {
			throw new BadRequestException("导购员必选");
		}
		String usersRaw = String.valueOf(merged.get("users")).trim();
		JsonNode root;
		try {
			root = objectMapper.readTree(usersRaw);
		} catch (JsonProcessingException e) {
			throw new BadRequestException("用户id格式错误");
		}
		if (!root.isArray()) {
			throw new BadRequestException("用户id格式错误");
		}
		List<Long> userIds = new ArrayList<>();
		for (JsonNode elem : root) {
			if (elem.isIntegralNumber()) {
				userIds.add(elem.longValue());
			} else if (elem.isTextual()) {
				try {
					userIds.add(Long.parseLong(elem.asText().trim()));
				} catch (NumberFormatException e) {
					throw new BadRequestException("用户id格式错误");
				}
			} else {
				throw new BadRequestException("用户id格式错误");
			}
		}
		Object sp = merged.get("salesperson_id");
		long salespersonId;
		try {
			salespersonId = Long.parseLong(String.valueOf(sp).trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("导购员id格式错误");
		}
		Long distributorId = null;
		String q = request.getParameter("distributor_id");
		if (StringUtils.hasText(q) && unsetOrEmptyMergedParam(merged.get("distributor_id"))) {
			try {
				distributorId = Long.parseLong(q.trim());
			} catch (NumberFormatException e) {
				throw new BadRequestException("分销商id格式错误");
			}
		}
		Map<String, Object> data =
				adminBindUserSalespersonRelService.bindUserSalespersonRel(
						companyId, userIds, salespersonId, distributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	/**
	 * Key is present and not JSON null (client omitted vs explicit null).
	 */
	private static boolean issetLikeNonNullValue(Map<String, Object> merged, String key) {
		if (!merged.containsKey(key)) {
			return false;
		}
		Object v = merged.get(key);
		if (v == null) {
			return false;
		}
		if (v instanceof JsonNode j) {
			return !j.isNull();
		}
		return true;
	}

	private static boolean unsetOrEmptyMergedParam(Object v) {
		if (v == null) {
			return true;
		}
		if (v instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				return true;
			}
			return "0".equals(t);
		}
		if (v instanceof Number n) {
			return n.longValue() == 0L;
		}
		return Boolean.FALSE.equals(v);
	}

	@Operation(
			summary = "更新会员基础信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + **仅 Operator JWT**（OPERATOR_JWT_USER_DATA 属性缺失/非 Map，或 company_id null/非数字 → "
							+ "UnauthorizedException「未登录」，方法级 unauthorized=true → 真实 401 包装信封 {data:{message,code:401001,status_code:401}}；"
							+ "过滤器缺失/非法 → 真实 401 Dingo 信封）。"
							+ "body 为 @FlexibleBody Map，merged=query+body（body 覆盖），双通道同名 query 与 body 等价。"
							+ "请求体 11 键：user_id（**必填**，缺失/null/空白 → 422「用户ID必传」，非数字 → 422「用户ID格式错误」）、"
							+ "username（hasEffectiveValue 才生效，trim）、sex（键存在即生效：bool→1/0，非数字串→0，空白/null→null）、"
							+ "birthday（ISO 日期/日期时间/带时区 → yyyy-MM-dd，失败 → 422「生日格式错误」）、"
							+ "address/email/industry/income/edu_background（键存在且非 null → 原样）、"
							+ "habbit（选中名称数组/JSON 数组字符串，否则 422「爱好参数格式错误」；按注册设置模板生成全量 {name,ischecked} 行）、"
							+ "other_params（JSON 对象/对象字符串，否则 422「其他参数格式错误」；浅合并入既有值；**键缺省时既有 other_params 重置为 \"[]\"**）。"
							+ "postdata 为空 → 422「请填写数据!」；用户不存在 → 422「用户不存在」；更新 0 行/回读缺失 → 422「未查询到更新数据」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 为 members_info 回读行（恒 20 键，other_params 为 JSON 字符串）。"
							+ "副作用（@Transactional）：UPDATE members_info；**afterCommit 异步 dispatch**（CRM/数云等同步监听器）。"
							+ "@Activated(member.update) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）；"
							+ "alias 与 PATCH /api/v1/member 共享，operationId 用 member.update.put 区分。",
			operationId = "member.update.put",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							description = "更新会员基础信息请求体（user_id 必填；其余 10 键可选，至少一项有效）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MembersMemberBasicUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"user_id\":1001,\"username\":\"张三\",\"sex\":1,\"birthday\":\"1990-01-01\","
																			+ "\"address\":\"上海市\",\"email\":\"a@example.com\",\"industry\":\"互联网\",\"income\":\"10000\","
																			+ "\"edu_background\":\"本科\",\"habbit\":[\"阅读\",\"运动\"],\"other_params\":{\"custom_data\":{}}}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 为 members_info 回读行（恒 20 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（用户ID必传 / 用户ID格式错误 / 请填写数据! /"
								+ " 生日格式错误 / 爱好参数格式错误 / 其他参数格式错误 / 用户不存在 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MembersMemberBasicUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class,
													MembersMemberBasicUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data members_info 行 20 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"user_id\":1001,\"company_id\":1,\"username\":\"张三\","
															+ "\"name\":\"张三\",\"avatar\":\"\",\"sex\":1,\"birthday\":\"1990-01-01\",\"address\":\"上海市\","
															+ "\"email\":\"a@example.com\",\"industry\":\"互联网\",\"income\":\"10000\",\"edu_background\":\"本科\","
															+ "\"habbit\":[{\"name\":\"阅读\",\"ischecked\":\"true\"},{\"name\":\"运动\",\"ischecked\":\"true\"}],"
															+ "\"created\":1700000000,\"updated\":1700000000,\"have_consume\":false,\"other_params\":\"[]\","
															+ "\"isGetWxInfo\":false,\"dm_member_id\":\"\",\"dm_card_no\":\"\"}}"),
									@ExampleObject(
											name = "fail-userid",
											summary = "用户ID缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"用户ID必传\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-empty",
											summary = "无有效更新字段（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写数据!\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【member.update】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器缺失/非法 Authorization → Dingo 信封 {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 Operator JWT 属性缺失/company_id null/非数字抛 UnauthorizedException，unauthorized=true → 包装信封 "
								+ "{data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
	@DingoResponse(
			resource = DingoResponse.ResourceStyle.DINGO,
			badRequest = DingoResponse.BadRequestStyle.DINGO_422,
			unauthorized = true,
			notFound = true)
	@Activated(routeAlias = "member.update")
	@PutMapping(
			value = "/member/update",
			name = "更新会员基础信息",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> updateMember(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		log.info("updateMember");
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		Object attr = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(attr instanceof Map<?, ?>)) {
			throw new UnauthorizedException("未登录");
		}
		Map<?, ?> jwtMap = (Map<?, ?>) attr;
		Object companyIdObj = jwtMap.get("company_id");
		if (companyIdObj == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId;
		try {
			companyId = Long.parseLong(String.valueOf(companyIdObj).trim());
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("未登录");
		}
		if (!merged.containsKey("user_id")
				|| merged.get("user_id") == null
				|| String.valueOf(merged.get("user_id")).trim().isEmpty()) {
			throw new ResourceException("用户ID必传");
		}
		String userIdTrimmed = String.valueOf(merged.get("user_id")).trim();
		long userId;
		try {
			userId = Long.parseLong(userIdTrimmed);
		} catch (NumberFormatException e) {
			throw new ResourceException("用户ID格式错误");
		}

		LinkedHashMap<String, Object> postdata = new LinkedHashMap<>();
		if (merged.containsKey("username") && ValuePresence.hasEffectiveValue(merged.get("username"))) {
			postdata.put("username", String.valueOf(merged.get("username")).trim());
		}
		if (merged.containsKey("sex")) {
			postdata.put("sex", normalizeSexValue(merged.get("sex")));
		}
		if (merged.containsKey("birthday") && ValuePresence.hasEffectiveValue(merged.get("birthday"))) {
			String trimmed = String.valueOf(merged.get("birthday")).trim();
			LocalDate localDate = parseBirthdayToLocalDate(trimmed);
			postdata.put("birthday", DateTimeFormatter.ISO_LOCAL_DATE.format(localDate));
		}
		if (issetLikeNonNullValue(merged, "address")) {
			postdata.put("address", String.valueOf(merged.get("address")));
		}
		if (issetLikeNonNullValue(merged, "email")) {
			postdata.put("email", String.valueOf(merged.get("email")));
		}
		if (issetLikeNonNullValue(merged, "industry")) {
			postdata.put("industry", String.valueOf(merged.get("industry")));
		}
		if (issetLikeNonNullValue(merged, "income")) {
			postdata.put("income", String.valueOf(merged.get("income")));
		}
		if (issetLikeNonNullValue(merged, "edu_background")) {
			postdata.put("edu_background", String.valueOf(merged.get("edu_background")));
		}
		if (merged.containsKey("habbit")) {
			List<String> selectedNames = parseHabbitSelectedNames(merged.get("habbit"));
			List<Map<String, Object>> habbitRows =
					buildHabbitRowsForPostdata(companyId, selectedNames);
			postdata.put("habbit", habbitRows);
		}
		if (merged.containsKey("other_params")) {
			postdata.put("other_params", merged.get("other_params"));
		}

		if (postdata.isEmpty()) {
			throw new ResourceException("请填写数据!");
		}
		log.info("{}", postdata);
		Map<String, Object> data =
				adminMemberMembersInfoUpdateService.updateMember(companyId, userId, postdata);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private List<String> parseHabbitSelectedNames(Object raw) {
		if (raw instanceof Collection<?> c) {
			List<String> out = new ArrayList<>(c.size());
			for (Object o : c) {
				out.add(String.valueOf(o).trim());
			}
			return out;
		}
		if (raw instanceof String s) {
			try {
				JsonNode n = objectMapper.readTree(s);
				if (!n.isArray()) {
					throw new ResourceException("爱好参数格式错误");
				}
				List<String> out = new ArrayList<>();
				for (JsonNode elem : n) {
					out.add(elem.asText("").trim());
				}
				return out;
			} catch (JsonProcessingException e) {
				throw new ResourceException("爱好参数格式错误");
			}
		}
		throw new ResourceException("爱好参数格式错误");
	}

	private List<Map<String, Object>> buildHabbitRowsForPostdata(long companyId, List<String> selectedNames) {
		Optional<Map<String, Object>> rootOpt =
				adminMemberRegisterSettingService.readMemberRegSettingRoot(companyId);
		List<LinkedHashMap<String, Object>> templateRows = new ArrayList<>();
		if (rootOpt.isPresent()) {
			templateRows.addAll(extractHabbitTemplateRows(rootOpt.get()));
		}
		List<Map<String, Object>> outList = new ArrayList<>();
		for (LinkedHashMap<String, Object> templateRow : templateRows) {
			LinkedHashMap<String, Object> row = new LinkedHashMap<>();
			Object nameObj = templateRow.get("name");
			String name = nameObj == null ? "" : String.valueOf(nameObj).trim();
			row.put("name", name);
			boolean checked = selectedNames.contains(name);
			row.put("ischecked", checked ? "true" : "false");
			outList.add(row);
		}
		return outList;
	}

	private static List<LinkedHashMap<String, Object>> extractHabbitTemplateRows(Map<String, Object> root) {
		List<LinkedHashMap<String, Object>> rows = new ArrayList<>();
		Object settingObj = root.get("setting");
		if (!(settingObj instanceof Map<?, ?> setting)) {
			return rows;
		}
		Object habbitObj = setting.get("habbit");
		if (!(habbitObj instanceof Map<?, ?> habbitMap)) {
			return rows;
		}
		Object itemsObj = habbitMap.get("items");
		if (itemsObj instanceof List<?> list) {
			for (Object elem : list) {
				if (elem instanceof Map<?, ?> m) {
					rows.add(copyStringKeyMap(m));
				}
			}
		} else if (itemsObj instanceof Map<?, ?> m) {
			for (Object elem : m.values()) {
				if (elem instanceof Map<?, ?> im) {
					rows.add(copyStringKeyMap(im));
				}
			}
		}
		return rows;
	}

	private static LinkedHashMap<String, Object> copyStringKeyMap(Map<?, ?> src) {
		LinkedHashMap<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : src.entrySet()) {
			if (e.getKey() != null) {
				out.put(String.valueOf(e.getKey()), e.getValue());
			}
		}
		return out;
	}

	private static Integer normalizeSexValue(Object v) {
		if (v == null) {
			return null;
		}
		if (v instanceof Boolean b) {
			return b ? 1 : 0;
		}
		if (v instanceof Number n) {
			return n.intValue();
		}
		String s = String.valueOf(v).trim();
		if (s.isEmpty()) {
			return null;
		}
		try {
			return Integer.parseInt(s);
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private static LocalDate parseBirthdayToLocalDate(String trimmed) {
		try {
			return LocalDate.parse(trimmed, DateTimeFormatter.ISO_LOCAL_DATE);
		} catch (DateTimeParseException ignored) {
		}
		try {
			return LocalDateTime.parse(trimmed, DateTimeFormatter.ISO_LOCAL_DATE_TIME).toLocalDate();
		} catch (DateTimeParseException ignored) {
		}
		try {
			return ZonedDateTime.parse(trimmed, DateTimeFormatter.ISO_ZONED_DATE_TIME).toLocalDate();
		} catch (DateTimeParseException ignored) {
		}
		throw new ResourceException("生日格式错误");
	}
}
