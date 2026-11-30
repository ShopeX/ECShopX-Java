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

package cn.shopex.ecshopx.adapay.api.admin.v1;

import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListAuthFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayAlipayIndustryCatListServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayMemberAuditStateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayCorpMemberCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayMemberCreateBodyDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayMemberCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayMemberGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayMemberListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayMemberModifyBodyDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayMemberModifySuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayMemberSetValidSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayMemberUpdateBodyDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayMemberUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.service.AdapayMemberGetAuditStateService;
import cn.shopex.ecshopx.adapay.service.AdapayMemberGetService;
import cn.shopex.ecshopx.adapay.service.AdapayMemberListQuery;
import cn.shopex.ecshopx.adapay.service.AdapayMemberListService;
import cn.shopex.ecshopx.adapay.service.AdapayMemberSetValidService;
import cn.shopex.ecshopx.adapay.service.AdapayPersonMemberCreateService;
import cn.shopex.ecshopx.adapay.service.AdapayPersonMemberModifyService;
import cn.shopex.ecshopx.adapay.service.AdapayPersonMemberUpdateService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Adapay 会员对象", description = "汇付 Adapay 开户会员：个人创建/修改、审核状态与结算中心准入")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RestController("adapayMemberAdminV1")
@RequestMapping("/api/v1/adapay")
public class MemberController {

	private final AdapayPersonMemberCreateService adapayPersonMemberCreateService;
	private final AdapayPersonMemberModifyService adapayPersonMemberModifyService;
	private final AdapayPersonMemberUpdateService adapayPersonMemberUpdateService;
	private final AdapayMemberSetValidService adapayMemberSetValidService;
	private final AdapayMemberGetAuditStateService adapayMemberGetAuditStateService;
	private final AdapayMemberGetService adapayMemberGetService;
	private final AdapayMemberListService adapayMemberListService;

	public MemberController(
			AdapayPersonMemberCreateService adapayPersonMemberCreateService,
			AdapayPersonMemberModifyService adapayPersonMemberModifyService,
			AdapayPersonMemberUpdateService adapayPersonMemberUpdateService,
			AdapayMemberSetValidService adapayMemberSetValidService,
			AdapayMemberGetAuditStateService adapayMemberGetAuditStateService,
			AdapayMemberGetService adapayMemberGetService,
			AdapayMemberListService adapayMemberListService) {
		this.adapayPersonMemberCreateService = adapayPersonMemberCreateService;
		this.adapayPersonMemberModifyService = adapayPersonMemberModifyService;
		this.adapayPersonMemberUpdateService = adapayPersonMemberUpdateService;
		this.adapayMemberSetValidService = adapayMemberSetValidService;
		this.adapayMemberGetAuditStateService = adapayMemberGetAuditStateService;
		this.adapayMemberGetService = adapayMemberGetService;
		this.adapayMemberListService = adapayMemberListService;
	}

	@Operation(
			summary = "用户对象审核状态",
			description =
					"按 JWT 身份（经 MemberOperatorContextService 归并有效 operator_id/operator_type）+ 租户"
							+ " company_id 查询 adapay_member 审核态（无 query/body 入参）："
							+ " 查无会员返回 {audit_state:\"D\",audit_desc:\"待提交\"}（仅 2 键）；"
							+ "有记录返回 5 键：audit_state 外部映射（库值 0/A→A 审核中；B/C/D→B 失败；E→C 成功；"
							+ "其余→A）、audit_desc/update_time/member_type/valid（库值原样）。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.member.auditState")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，ApiResult 信封：code=200、msg=success；data 为 5 键审核态或查无会员的 2 键待提交形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayMemberAuditStateSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已开户成功（库值 E → 外部 C）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"audit_state\":\"C\","
															+ "\"audit_desc\":\"审核通过\",\"update_time\":1700000000,"
															+ "\"member_type\":\"corp\",\"valid\":true}}"),
									@ExampleObject(
											name = "success-not-submitted",
											summary = "查无会员（待提交，仅 2 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"audit_state\":\"D\","
															+ "\"audit_desc\":\"待提交\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.member.auditState")
	@GetMapping(value = "/member/auditState", name = "用户对象审核状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> getAuditState(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		Map<String, Object> data = adapayMemberGetAuditStateService.getAuditState(companyId, jwtMap);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "用户进入结算中心状态",
			description =
					"按 JWT 有效身份（MemberOperatorContextService 归并 operator_id/operator_type）将"
							+ " adapay_member.valid 置 true 并刷新 update_time（无 query/body 入参，GET 但有写副作用）："
							+ " 有效 operator_id≤0 或 operator_type 空白时静默跳过仍返回成功；"
							+ "更新 0 行报「未查询到个人经销商更新数据」（HTTP 200 + Dingo 422）。"
							+ " 注意：更新条件仅 operator_id+operator_type，不含 company_id（代码现状，照实记录）。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 成功 data 固定 {status:true}。",
			operationId = "adapay.member.valid")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message=未查询到个人经销商更新数据 +"
								+ " data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayMemberSetValidSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "置为可进入结算中心",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "更新 0 行（HTTP 200，Dingo 422 信封）",
											value =
													"{\"data\":{\"message\":\"未查询到个人经销商更新数据\","
															+ "\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.member.valid")
	@GetMapping(value = "/member/setValid", name = "用户进入结算中心状态")
	public ResponseEntity<ApiResult<Map<String, Object>>> setValid(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		adapayMemberSetValidService.setValid(companyId, jwtMap);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "获取个人用户对象",
			description =
					"按 JWT 有效身份（MemberOperatorContextService 归并）+ 租户 company_id 查询开户详情"
							+ "（无 query/body 入参）："
							+ " dealer 身份复用经销商详情形态（见 adapay.dealer.info / AdapayDealerInfoData，"
							+ "含 dealer_parent_id 初始化写副作用）；distributor/其他身份查 adapay_member："
							+ "查无仅 {basicInfo}（distributor 为店铺基础对象或 {}，其余为 []）；"
							+ "有记录返回 member 25 键 + member_id + settle 6 条件键 + hf_audit_state +"
							+ " audit_state 展示映射（0/A→A；B/C/D→B；E→C）；corp 会员叠加 corp 键"
							+ "（member 覆盖同名；attach_file 非空替换私有 URL 3600 秒；area=省名-市名）。"
							+ " is_update truthy 且 corp 时按最新修改日志覆盖：A 态覆盖 20 资料键并置 audit_state=A；"
							+ "B/C/D 态覆盖 audit_state/audit_desc。audit_desc 非空白时按 ### 拆"
							+ " audit_desc_1/audit_desc_2。"
							+ " distributor 的 basicInfo 含店铺 name/contact/hour/is_ziti/auto_sync_goods/"
							+ "is_delivery/is_dada/area/split_ledger_info + 会员 email/tel_no。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422。",
			operationId = "adapay.member.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data 见 AdapayMemberGetData；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（地区编号不存在 / 附件地址生成失败 / 没有账号信息）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayMemberGetSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-person",
											summary = "person 已开户（distributor 身份，含店铺 basicInfo）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"app_id\":\"app-x\","
															+ "\"location\":null,\"company_id\":1,\"pid\":0,\"is_update\":0,"
															+ "\"operator_id\":1,\"operator_type\":\"distributor\","
															+ "\"email\":\"a@b.com\",\"member_type\":\"person\",\"gender\":null,"
															+ "\"nickname\":null,\"tel_no\":\"13800138000\",\"user_name\":\"李四\","
															+ "\"cert_type\":\"00\",\"cert_id\":\"110101199001011234\","
															+ "\"is_sms\":\"1\",\"audit_state\":\"C\",\"audit_desc\":\"审核通过\","
															+ "\"status\":null,\"error_info\":null,\"create_time\":1700000000,"
															+ "\"update_time\":1700000000,\"valid\":true,\"is_created\":true,"
															+ "\"settle_account_id\":\"local_settle_account\","
															+ "\"bank_card_id\":\"622200\",\"bank_card_name\":\"李四\","
															+ "\"bank_cert_id\":\"110101199001011234\",\"bank_tel_no\":\"13800138000\","
															+ "\"bank_name\":\"中国工商银行\",\"member_id\":1,\"hf_audit_state\":\"E\","
															+ "\"audit_desc_1\":\"审核通过\",\"audit_desc_2\":\"\","
															+ "\"basicInfo\":{\"name\":\"示例店铺\",\"contact\":\"张三\","
															+ "\"hour\":\"09:00-21:00\",\"is_ziti\":1,\"auto_sync_goods\":0,"
															+ "\"is_delivery\":1,\"is_dada\":0,\"area\":\"北京市 - 北京市\","
															+ "\"split_ledger_info\":null,\"email\":\"a@b.com\","
															+ "\"tel_no\":\"13800138000\"}}}"),
									@ExampleObject(
											name = "success-no-member",
											summary = "非 distributor 身份查无会员（basicInfo 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"basicInfo\":[]}}"),
									@ExampleObject(
											name = "fail-area",
											summary = "地区编号查无（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"地区编号不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.member.info")
	@GetMapping(value = "/member/get", name = "获取个人用户对象")
	public ResponseEntity<ApiResult<Map<String, Object>>> get(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		Map<String, Object> data = adapayMemberGetService.get(companyId, jwtMap);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "创建个人用户对象",
			description =
					"按 JWT 租户 company_id 创建 Adapay 个人开户用户（本地落库，不调 AdaPay 出站）："
							+ " @FlexibleBody 9 键（JSON/form 双通道，toString+trim）；"
							+ "写 adapay_member（member_type=person、audit_state=0、cert_type 缺省 00）、"
							+ "adapay_settle_account（bank_acct_type=2 对私、channel=bank_account）、"
							+ "adapay_entry_apply（WAIT_APPROVE）并记操作日志。"
							+ " 校验：tel_no/bank_tel_no 11 位纯数字；user_name/bank_card_name ≤15 码点；"
							+ "cert_id/bank_cert_id 18 位且匹配身份证正则；bank_card_id 必填；"
							+ "bank_cert_type 被读取但未消费。"
							+ " 支付配置缺失报「adapay 支付信息未配置」（embedded 400）。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422（支付配置为 400）。成功 data 固定 {status:true}。",
			operationId = "adapay.member.create",
			requestBody =
					@RequestBody(
							description = "个人用户字段（JSON 或 form 双通道）；9 键语义与校验见 schema",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	AdapayMemberCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "person-create",
															summary = "个人开户（字段值取自测试夹具/演示形态）",
															value =
																	"{\"tel_no\":\"13800138000\",\"user_name\":\"李四\","
																			+ "\"cert_id\":\"110101199001011234\",\"cert_type\":\"00\","
																			+ "\"bank_card_name\":\"李四\",\"bank_tel_no\":\"13800138000\","
																			+ "\"bank_card_id\":\"622200\","
																			+ "\"bank_cert_id\":\"110101199001011234\","
																			+ "\"bank_cert_type\":\"00\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（手机号码必须是11位 / 姓名必填且不能超过15个字符 / 身份证号必须是18位 /"
								+ " 银行账号必填 / 用户创建失败 / 结算账户创建失败 / 开户申请创建失败 等）；"
								+ "「adapay 支付信息未配置」时 data.status_code=400。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayMemberCreateSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-mobile",
											summary = "手机号非 11 位（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"手机号码必须是11位\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-configured",
											summary = "支付配置缺失（embedded 400，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"adapay 支付信息未配置\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.member.create")
	@PostMapping(value = "/member/create", name = "创建个人用户对象")
	public ResponseEntity<ApiResult<Map<String, Object>>> create(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		adapayPersonMemberCreateService.createFromRequest(companyId, jwtMap, body == null ? Map.of() : body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "修改个人用户对象(未开户)",
			description =
					"按 JWT 租户 company_id + body member_id 修改个人开户资料（本地落库，不调 AdaPay 出站）："
							+ " @FlexibleBody 8 键（JSON/form 双通道，toString+trim），全部必填"
							+ "（member_id 正整数；tel_no/bank_tel_no 11 位纯数字；user_name/bank_card_name ≤15 码点；"
							+ "cert_id/bank_cert_id 18 位正则；bank_card_id 非空白）。"
							+ " 更新 adapay_member（audit_state 重置 0、audit_desc 清空；原审核态 D/E 时不改姓名/证件）、"
							+ "adapay_settle_account（D/E 时不改户名/证件号），新增 adapay_entry_apply（WAIT_APPROVE）"
							+ "并记操作日志（distributor 身份取店铺名，查无报「店铺信息不存在」）。"
							+ " 查无会员报「开户信息不存在」。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422。成功 data 固定 {status:true}。",
			operationId = "adapay.member.modify",
			requestBody =
					@RequestBody(
							description = "个人用户修改字段（JSON 或 form 双通道）；8 键语义与校验见 schema",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	AdapayMemberModifyBodyDoc.class),
											examples =
													@ExampleObject(
															name = "person-modify",
															summary = "个人资料修改（字段值取自测试夹具/演示形态）",
															value =
																	"{\"member_id\":\"1\",\"tel_no\":\"13800138000\","
																			+ "\"user_name\":\"李四\",\"cert_id\":\"110101199001011234\","
																			+ "\"bank_card_name\":\"李四\",\"bank_tel_no\":\"13800138000\","
																			+ "\"bank_card_id\":\"622200\","
																			+ "\"bank_cert_id\":\"110101199001011234\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（id必填 / 手机号码必须是11位 / 开户信息不存在 / 用户更新失败 / 结算账户更新失败 /"
								+ " 开户申请创建失败 / 店铺信息不存在 等）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayMemberModifySuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "修改成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "member_id 缺失/非正整数（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"id必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "开户记录查无",
											value = "{\"data\":{\"message\":\"开户信息不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.member.modify")
	@PostMapping(value = "/member/modify", name = "修改个人用户对象(未开户)")
	public ResponseEntity<ApiResult<Map<String, Object>>> modify(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		adapayPersonMemberModifyService.modify(companyId, jwtMap, body == null ? Map.of() : body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "更新个人用户对象",
			description =
					"按 JWT 租户 company_id + body member_id 更新已开户个人资料并重建 AdaPay 结算账户："
							+ " member_id 必填（空白「id必填」；非整数/≤0/查无「开户信息不存在」）；"
							+ "cert_id/bank_cert_id 非空才校验 18 位正则；结算账户查无报「结算账户不存在」"
							+ "（embedded 400）。"
							+ " 流程：已有 settle_account_id 时出站 SettleAccount.delete（failed 且 error_code 非"
							+ " account_not_exists 报「结算账户更新失败: {error_msg}」）；置 member.is_update=1；"
							+ "更新结算账户 card_id/tel_no（取 body bank_card_id/bank_tel_no）；出站"
							+ " SettleAccount.create（settle-outbound-base-url 空时本地 no-op succeeded）："
							+ "succeeded → member.audit_state=E、写新 settle_account_id、记修改日志（E）与操作日志；"
							+ "否则记修改日志（D，desc={error_msg}(请尽快提交修改信息，避免影响分账功能)）并报错。"
							+ " 修改日志加密归档全部 body 键（固定 11 键优先，其余按字母序；动态键来源=请求体）。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422（结算账户不存在为 400）。"
							+ "成功 data 固定 {status:true}。",
			operationId = "adapay.member.update",
			requestBody =
					@RequestBody(
							description =
									"个人用户更新字段（JSON 或 form 双通道）；已证实键见 schema；"
											+ "其余动态键原样加密归档修改日志",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	AdapayMemberUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "person-update",
															summary = "换卡重建结算账户（字段值取自测试夹具/演示形态）",
															value =
																	"{\"member_id\":\"1\",\"bank_card_id\":\"622200\","
																			+ "\"bank_tel_no\":\"13800138000\","
																			+ "\"cert_id\":\"110101199001011234\","
																			+ "\"bank_cert_id\":\"110101199001011234\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（id必填 / 开户信息不存在 / 身份证号码格式错误 / 结算账户更新失败: {error_msg} /"
								+ " 店铺信息不存在 / 日志数据序列化失败 等）；「结算账户不存在」时 data.status_code=400。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayMemberUpdateSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "重建结算账户成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-settle-missing",
											summary = "结算账户查无（embedded 400，HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"结算账户不存在\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-settle-update",
											summary = "出站重建失败（error_msg 透传）",
											value =
													"{\"data\":{\"message\":\"结算账户更新失败: channel declined\","
															+ "\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "开户记录查无",
											value = "{\"data\":{\"message\":\"开户信息不存在\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "adapay.member.update")
	@PostMapping(value = "/member/update", name = "更新个人用户对象")
	public ResponseEntity<ApiResult<Map<String, Object>>> update(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		adapayPersonMemberUpdateService.update(companyId, jwtMap, body == null ? Map.of() : body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "adapay开户列表(店铺端 经销商端)",
			description =
					"按 JWT 租户 company_id 分页查询开户会员（adapay_member LEFT JOIN corp）："
							+ " member_type 可选精确（person/corp，trim）；operator_type 可选精确"
							+ "（\"all\" 视为不过滤）；keywords 可选精确匹配（法人/姓名走密文列加密比对，"
							+ "location 走明文列）。"
							+ " 分页：page 缺省 1（<1 归 1）；page_size 缺省 20（归一到 1..200）。"
							+ " data 固定 {total_count,list}；行 7 键（Include.ALWAYS：null 也输出键）："
							+ "id/company_id/location/user_name/member_type/operator_type/legal_person；"
							+ "user_name/legal_person 解密后明文。"
							+ " @DataPass：x-datapass-block 属性/query truthy 时 legal_person 脱敏，"
							+ "person 行 user_name 脱敏且 legal_person 取同值。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.member.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，ApiResult 信封：code=200、msg=success、data={total_count,list}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayMemberListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（1 个 person 会员）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"id\":1,\"company_id\":1,\"location\":null,"
															+ "\"user_name\":\"李四\",\"member_type\":\"person\","
															+ "\"operator_type\":\"distributor\",\"legal_person\":\"李四\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配会员",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时本方法抛「未登录」，经 unauthorized=true 包装。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "missing-credentials",
											summary = "缺失/非法 Authorization 头",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad"
															+ " credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "invalid-token",
											summary = "token 过期/校验失败",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description = "租户/账号校验失败（拦截器 ApiResult.fail(403, msg)，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden",
												value = "{\"code\":403,\"msg\":\"未登录\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayAlipayIndustryCatListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "adapay.member.list")
	@GetMapping(value = "/member/list", name = "adapay开户列表(店铺端 经销商端)")
	public ResponseEntity<ApiResult<Map<String, Object>>> lists(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "会员类型精确过滤：person / corp；可选（trim 后空白忽略）", example = "person")
					@RequestParam(name = "member_type", required = false) String memberType,
			@Parameter(
							description = "操作者类型精确过滤（distributor / dealer 等）；可选；\"all\" 视为不过滤",
							example = "distributor")
					@RequestParam(name = "operator_type", required = false) String operatorType,
			@Parameter(
							description = "关键字精确匹配（法人/姓名加密比对密文列，location 明文比对）；可选",
							example = "李四")
					@RequestParam(name = "keywords", required = false) String keywords,
			@Parameter(description = "页码；缺省 1；<1 归 1", example = "1")
					@RequestParam(name = "page", required = false, defaultValue = "1") int page,
			@Parameter(description = "每页条数；缺省 20；归一到 1..200", example = "20")
					@RequestParam(name = "page_size", required = false, defaultValue = "20") int pageSize) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMapRaw) || jwtMapRaw.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> jwtMap = (Map<String, Object>) jwtMapRaw;
		Object companyIdRaw = jwtMap.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();

		String normMemberType = null;
		if (memberType != null && StringUtils.hasText(memberType.trim())) {
			normMemberType = memberType.trim();
		}
		String normOperatorType = null;
		if (operatorType != null && StringUtils.hasText(operatorType.trim())) {
			String ot = operatorType.trim();
			if (!"all".equals(ot)) {
				normOperatorType = ot;
			}
		}
		String normKeywords = null;
		if (keywords != null && StringUtils.hasText(keywords.trim())) {
			normKeywords = keywords.trim();
		}
		int normPage = Math.max(1, page);
		int normPageSize = Math.min(Math.max(1, pageSize), 200);

		AdapayMemberListQuery query =
				new AdapayMemberListQuery(normMemberType, normOperatorType, normKeywords, normPage, normPageSize);
		Map<String, Object> data =
				adapayMemberListService.lists(companyId, query, parseDatapassBlock(request));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private int parseDatapassBlock(HttpServletRequest request) {
		Object attr = request.getAttribute("x-datapass-block");
		if (attr instanceof Number n && n.intValue() != 0) {
			return 1;
		}
		if (Boolean.TRUE.equals(attr)) {
			return 1;
		}
		if (attr != null) {
			String t = attr.toString().trim();
			if (!t.isEmpty() && !"0".equals(t) && !"false".equalsIgnoreCase(t)) {
				return 1;
			}
		}
		String p = request.getParameter("x-datapass-block");
		if (p == null || p.trim().isEmpty() || "0".equals(p.trim()) || "false".equalsIgnoreCase(p.trim())) {
			return 0;
		}
		return 1;
	}
}
