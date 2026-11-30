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
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDrawCashConfigGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayCorpMemberCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDrawCashConfigSetBodyDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDrawCashConfigSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDrawLimitGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDrawLimitSetBodyDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapayDrawLimitSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapaySubApproveInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapaySubApproveListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapaySubApproveSaveSplitLedgerBodyDoc;
import cn.shopex.ecshopx.adapay.api.admin.v1.doc.AdapaySubApproveSaveSplitLedgerSuccessEnvelopeDoc;
import cn.shopex.ecshopx.common.util.DataMasking;
import cn.shopex.ecshopx.adapay.service.AdapaySubMerchantDrawCashConfigService;
import cn.shopex.ecshopx.adapay.service.AdapaySubMerchantSaveSplitLedgerService;
import cn.shopex.ecshopx.adapay.service.AdapaySubMerchantSubApproveInfoService;
import cn.shopex.ecshopx.adapay.service.AdapaySubMerchantSubApproveListService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Adapay 子商户审批", description = "汇付 Adapay 子商户入网审批、分账保存与提现限额配置")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RestController("subMerchantAdminV1")
@RequestMapping("/api/v1/adapay")
public class SubMerchantController {

	private final AdapaySubMerchantDrawCashConfigService adapaySubMerchantDrawCashConfigService;
	private final AdapaySubMerchantSaveSplitLedgerService adapaySubMerchantSaveSplitLedgerService;
	private final AdapaySubMerchantSubApproveInfoService adapaySubMerchantSubApproveInfoService;
	private final AdapaySubMerchantSubApproveListService adapaySubMerchantSubApproveListService;
	private final LangueProperties langueProperties;

	public SubMerchantController(
			AdapaySubMerchantDrawCashConfigService adapaySubMerchantDrawCashConfigService,
			AdapaySubMerchantSaveSplitLedgerService adapaySubMerchantSaveSplitLedgerService,
			AdapaySubMerchantSubApproveInfoService adapaySubMerchantSubApproveInfoService,
			AdapaySubMerchantSubApproveListService adapaySubMerchantSubApproveListService,
				LangueProperties langueProperties) {
		this.adapaySubMerchantDrawCashConfigService = adapaySubMerchantDrawCashConfigService;
		this.adapaySubMerchantSaveSplitLedgerService = adapaySubMerchantSaveSplitLedgerService;
		this.adapaySubMerchantSubApproveInfoService = adapaySubMerchantSubApproveInfoService;
		this.adapaySubMerchantSubApproveListService = adapaySubMerchantSubApproveListService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "子商户审批列表",
			description =
					"按 JWT 租户 company_id 分页查询 adapay_entry_apply（create_time 降序）："
							+ " 过滤（PHP truthy：空白/\"0\" 视为未传）——status 精确（WAIT_APPROVE/APPROVED/REJECT）；"
							+ "user_name LIKE；address 精确；time_start truthy 时按 create_time 闭区间"
							+ " [前导整数(time_start), 前导整数(time_end)+86399]（宽松解析：取前导带符号数字，"
							+ "无数字为 0；time_end 单独传不生效）。"
							+ " 分页：page 缺省 1（<1 归 1）；pageSize 缺省 20（<1 归 1）；"
							+ "**page_size（snake）参数被签名接收但服务未消费**（代码现状，照实记录）。"
							+ " data 固定 {total_count,list}；行同申请记录 11 键（部分键 null 时省略）。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.sub_approve.list")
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
														AdapaySubApproveListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（1 条待审批申请）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"id\":1,\"user_name\":\"李四\",\"company_id\":\"1\","
															+ "\"entry_id\":\"1\",\"apply_type\":\"dealer\",\"address\":null,"
															+ "\"comments\":null,\"is_sms\":\"1\",\"create_time\":1700000000,"
															+ "\"status\":\"WAIT_APPROVE\",\"update_time\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配申请",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时抛「未登录」，经 unauthorized=true 包装。",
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
	@Activated(routeAlias = "adapay.sub_approve.list")
	@GetMapping(value = "/sub_approve/list", name = "子商户审批列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> subApproveLists(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "申请状态精确过滤：WAIT_APPROVE / APPROVED / REJECT；可选（空白/\"0\" 忽略）",
							example = "WAIT_APPROVE")
					@RequestParam(name = "status", required = false) String status,
			@Parameter(description = "申请人名称模糊过滤（LIKE）；可选（空白/\"0\" 忽略）", example = "李四")
					@RequestParam(name = "user_name", required = false) String userName,
			@Parameter(description = "地址精确过滤；可选（空白/\"0\" 忽略）", example = "北京市-北京市")
					@RequestParam(name = "address", required = false) String address,
			@Parameter(
							description = "创建时间起（Unix 秒，前导整数宽松解析）；truthy 才生效",
							example = "1700000000")
					@RequestParam(name = "time_start", required = false) String timeStart,
			@Parameter(
							description = "创建时间止（Unix 秒，前导整数+86399 为上界）；仅随 time_start 生效",
							example = "1700000000")
					@RequestParam(name = "time_end", required = false) String timeEnd,
			@Parameter(description = "页码；缺省 1；<1 归 1", example = "1")
					@RequestParam(name = "page", required = false, defaultValue = "1") int page,
			@Parameter(description = "每页条数（camelCase）；缺省 20；<1 归 1", example = "20")
					@RequestParam(name = "pageSize", required = false) Integer pageSize,
			@Parameter(
							description = "每页条数（snake_case）；签名接收但服务未消费（无效参数，请用 pageSize）",
							deprecated = true)
					@RequestParam(name = "page_size", required = false) Integer pageSizeSnake) {
		long companyId = resolveCompanyId(request);
		int effectivePageSize = pageSize != null ? pageSize.intValue() : 20;
		Map<String, Object> data =
				adapaySubMerchantSubApproveListService.subApproveLists(
						companyId, status, userName, address, timeStart, timeEnd, page, effectivePageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "子商户审批详情",
			description =
					"按 JWT 租户 company_id + 路径 id（adapay_entry_apply.id）查询入网审批详情："
							+ " id 空白/非整数报「参数错误」；申请查无报「申请记录不存在」；entry_id 非法报"
							+ "「申请关联的 entry_id 格式非法」；会员查无报「没有开户详情」。"
							+ " data 7 键：entry_apply_info（申请 11 键）、entry_info（member 25 键 + settle 5 条件键；"
							+ "corp 形态被 corp 键覆盖并加 area）、distributor_info（apply_type=distributor：店铺全列"
							+ "+派生键+business_list/is_local_delivery/qqmapimg/dealer_info；店铺查无报「请选择店铺」）、"
							+ "is_rel_dealer、dealer_info（apply_type=dealer 或关联经销商；账号查无报「没有账号信息」）、"
							+ "headquarters_adapay_fee_mode（固定占位 \"to do..\"）、last_is_sms（Redis 原值）。"
							+ " null 值键在 NON_NULL 序列化下省略。"
							+ " @DataPass：x-datapass-block truthy 时按 person/corp 分别脱敏 entry_info，"
							+ "另脱敏 entry_apply_info.user_name、dealer_info.mobile、distributor_info.mobile。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 只读，无写库/异步/第三方副作用（qqmapimg 仅拼 URL 不发起请求）。",
			operationId = "adapay.sub_approve.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data 7 键（null 键省略）；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（参数错误 / 申请记录不存在 / 没有开户详情 / 请选择店铺 / 没有账号信息 / 地区编号不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapaySubApproveInfoSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-dealer",
											summary = "dealer 申请（person 已开户；distributor_info/last_is_sms null 键省略）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"entry_apply_info\":{\"id\":1,\"user_name\":\"李四\","
															+ "\"company_id\":\"1\",\"entry_id\":\"1\",\"apply_type\":\"dealer\","
															+ "\"address\":null,\"comments\":null,\"is_sms\":\"1\","
															+ "\"create_time\":1700000000,\"status\":\"WAIT_APPROVE\","
															+ "\"update_time\":1700000000},"
															+ "\"entry_info\":{\"id\":1,\"app_id\":\"app-x\",\"company_id\":1,"
															+ "\"operator_id\":1,\"operator_type\":\"dealer\","
															+ "\"member_type\":\"person\",\"email\":\"a@b.com\","
															+ "\"tel_no\":\"13800138000\",\"user_name\":\"李四\","
															+ "\"cert_id\":\"110101199001011234\",\"audit_state\":\"E\","
															+ "\"audit_desc\":\"\",\"gender\":\"\",\"nickname\":\"\","
															+ "\"location\":\"\",\"valid\":true,\"is_created\":true,"
															+ "\"is_update\":0,\"create_time\":1700000000,"
															+ "\"update_time\":1700000000,\"status\":\"\",\"error_info\":\"\","
															+ "\"is_sms\":\"1\",\"cert_type\":\"00\",\"pid\":0,"
															+ "\"bank_card_id\":\"622200\",\"bank_card_name\":\"李四\","
															+ "\"bank_cert_id\":\"110101199001011234\","
															+ "\"bank_tel_no\":\"13800138000\",\"bank_name\":\"中国工商银行\"},"
															+ "\"is_rel_dealer\":false,"
															+ "\"dealer_info\":{\"operator_id\":1,\"mobile\":\"13800138000\","
															+ "\"username\":\"示例经销商\",\"head_portrait\":null,"
															+ "\"split_ledger_info\":null},"
															+ "\"headquarters_adapay_fee_mode\":\"to do..\"}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "申请记录查无（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"申请记录不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 非整数",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时抛「未登录」，经 unauthorized=true 包装。",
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
	@Activated(routeAlias = "adapay.sub_approve.info")
	@GetMapping(value = "/sub_approve/info/{id}", name = "子商户审批详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> subApproveInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "入网申请记录 id（adapay_entry_apply.id）；正整数字符串，否则「参数错误」",
							required = true,
							example = "1")
					@PathVariable("id") String id) {
		long companyId = resolveCompanyId(request);
		String requestLang = RequestLangTag.current(langueProperties);
		Map<String, Object> result =
				adapaySubMerchantSubApproveInfoService.subApproveInfo(companyId, id, requestLang);
		if (parseDatapassBlock(request)) {
			applySubApproveDatapassMask(result);
		}
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "子商户审批保存分账信息",
			description =
					"按 JWT 租户 company_id + body id（申请记录）审批入网并保存分账信息"
							+ "（@FlexibleBody(required=false) 7 键，5 必填）："
							+ " split_ledger_info 须 JSON 对象字符串（原文落库，不再序列化），占比校验"
							+ " dealer>0 时合计≤100 否则 hq≤100；apply_type=dealer/distributor、"
							+ "status=APPROVED/REJECT。"
							+ " APPROVED：支付配置缺失报「AdaPay 支付配置不存在」；person 走出站保存会员/结算账户"
							+ "（失败置 audit_state=C），corp 走企业出站校验；随后分账原文写 operators（dealer）或"
							+ " distribution_distributor（distributor）的 split_ledger_info。"
							+ " REJECT：会员 audit_state=B、audit_desc=comments（corp 同步 corp 表）。"
							+ " 收尾：更新申请状态、is_sms truthy 时发送入网结果短信、写 Redis last_is_sms、记操作日志。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422。成功 data 固定 {status:true}。",
			operationId = "adapay.sub_approve.save_split_ledger",
			requestBody =
					@RequestBody(
							description = "审批分账字段（JSON 或 form 双通道）；7 键语义与校验见 schema",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	AdapaySubApproveSaveSplitLedgerBodyDoc.class),
											examples =
													@ExampleObject(
															name = "approve",
															summary = "店铺审批通过（10/90 分账）",
															value =
																	"{\"id\":1,\"save_id\":1,\"status\":\"APPROVED\","
																			+ "\"apply_type\":\"distributor\","
																			+ "\"split_ledger_info\":\"{\\\"dealer_proportion\\\":10,"
																			+ "\\\"headquarters_proportion\\\":90}\","
																			+ "\"is_sms\":\"1\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（id 不能为空 / save_id 不能为空 / status 取值无效 / apply_type 取值无效 /"
								+ " split_ledger_info 不能为空 / 分账信息格式错误 / 分账占比合必须小于等于100% /"
								+ " 未找到该申请记录 / 子商户会员不存在 / AdaPay 支付配置不存在 等）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapaySubApproveSaveSplitLedgerSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "审批保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-proportion",
											summary = "占比合计超 100（HTTP 200，Dingo 422 信封）",
											value =
													"{\"data\":{\"message\":\"分账占比合必须小于等于100%\","
															+ "\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-format",
											summary = "split_ledger_info 非字符串/非对象",
											value = "{\"data\":{\"message\":\"分账信息格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-apply",
											summary = "申请记录查无",
											value = "{\"data\":{\"message\":\"未找到该申请记录\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：过滤器/拦截器 401 Dingo 信封（data.message/data.status_code=401，无业务 code）；"
								+ "JWT 缺 company_id 时抛「未登录」，经 unauthorized=true 包装。",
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
	@Activated(routeAlias = "adapay.sub_approve.save_split_ledger")
	@PostMapping(value = "/sub_approve/save_split_ledger", name = "子商户审批保存分账信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveSplitLedger(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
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
		long jwtOperatorId = 0L;
		Object opRaw = jwtMap.get("operator_id");
		if (opRaw instanceof Number) {
			jwtOperatorId = ((Number) opRaw).longValue();
		}

		adapaySubMerchantSaveSplitLedgerService.saveSplitLedger(
				companyId, jwtOperatorId, body == null ? Map.of() : body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "保存子商户提现限额",
			description =
					"废弃单键接口（与 /sub_approve/draw_cash_config 同 routeAlias adapay.sub_approve."
							+ "draw_limit_set，推荐使用后者）：按 JWT 租户 company_id 仅保存全公司暂冻额度"
							+ "（@FlexibleBody(required=false)，仅读取 draw_limit 键；body 可缺省=清空为 0）："
							+ " 元×100 写 Redis；非数字报「暂冻金额参数错误」（HTTP 200 + Dingo 422）。"
							+ " 不影响按会员覆盖与自动提现配置。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 成功 data 固定 {status:true}。",
			operationId = "adapay.sub_approve.draw_limit_set.legacy",
			requestBody =
					@RequestBody(
							description = "仅 draw_limit 键被读取（JSON 或 form 双通道）；可缺省=清空为 0",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	AdapayDrawLimitSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "limit-set",
															value = "{\"draw_limit\":\"100.00\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message=暂冻金额参数错误 +"
								+ " data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayDrawLimitSetSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "draw_limit 非数字（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"暂冻金额参数错误\",\"status_code\":422}}")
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
	@Activated(routeAlias = "adapay.sub_approve.draw_limit_set")
	@PostMapping(value = "/sub_approve/draw_limit", name = "保存子商户提现限额")
	public ResponseEntity<ApiResult<Map<String, Object>>> setDrawLimit(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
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

		adapaySubMerchantDrawCashConfigService.setDrawLimit(companyId, body == null ? null : body.get("draw_limit"));
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "获取子商户提现限额",
			description =
					"废弃单键接口（与 /sub_approve/draw_cash_config 同 routeAlias adapay.sub_approve."
							+ "draw_limit_get，推荐使用后者）：按 JWT 租户 company_id 读取 Redis 全公司暂冻额度"
							+ "原始 JSON 透传（无 query/body 入参）：正常写入形态 data={draw_limit:\"分字符串\"}"
							+ "（写入端元×100）；无键/空值/非法 JSON 时 data=[]。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.sub_approve.draw_limit_get.legacy")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200，ApiResult 信封：code=200、msg=success；data 为 {draw_limit} 对象或 []。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayDrawLimitGetSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置（100 元 → 10000 分）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"draw_limit\":\"10000\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未配置/非法 JSON（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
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
	@Activated(routeAlias = "adapay.sub_approve.draw_limit_get")
	@GetMapping(value = "/sub_approve/draw_limit", name = "获取子商户提现限额")
	public ResponseEntity<ApiResult<Object>> getDrawLimit(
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
		Object payload = adapaySubMerchantDrawCashConfigService.getDrawLimit(companyId);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "保存子商户提现限额",
			description =
					"按 JWT 租户 company_id 保存提现限额配置（@FlexibleBody(required=false) 8 键，"
							+ "JSON/form 双通道，body 可整体缺省=全部默认/清空）："
							+ " draw_limit 元×100 存 Redis（非数字「暂冻金额参数错误」）；"
							+ "draw_limit_list 须 JSON 数组字符串 [{id,draw_limit}]（元非 0，"
							+ "「指定商户暂冻金额参数错误」/「暂冻金额设置错误!」）；"
							+ "auto_draw_cash=Y 时校验 auto_type（day/month，否则「自动提现类型错误」）与"
							+ " auto_time（H:mm，否则「自动提现时间错误」）并计算 next_time；"
							+ "自动配置 7 键（含 next_time）整体写 Redis。"
							+ " 副作用：写 Redis 三键（全公司额度/按会员覆盖/自动提现配置），无 SQL 写/出站。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 失败信封 HTTP 200 + data.status_code=422。成功 data 固定 {status:true}。",
			operationId = "adapay.sub_approve.draw_limit_set",
			requestBody =
					@RequestBody(
							description = "提现限额配置字段（JSON 或 form 双通道）；8 键语义与校验见 schema；可缺省",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema =
													@Schema(
															implementation =
																	AdapayDrawCashConfigSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "config-set",
															summary = "全公司 100 元 + 会员覆盖（关闭自动提现）",
															value =
																	"{\"draw_limit\":\"100.00\","
																			+ "\"draw_limit_list\":\"[{\\\"id\\\":1,\\\"draw_limit\\\":\\\"100.00\\\"}]\","
																			+ "\"auto_draw_cash\":\"N\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422"
								+ "（暂冻金额参数错误 / 指定商户暂冻金额参数错误 / 暂冻金额设置错误! /"
								+ " 自动提现类型错误 / 自动提现时间错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AdapayDrawCashConfigSetSuccessEnvelopeDoc.class,
													AdapayCorpMemberCreateBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "draw_limit 非数字（HTTP 200，Dingo 422 信封）",
											value = "{\"data\":{\"message\":\"暂冻金额参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-auto-time",
											summary = "自动提现开启但时间非法",
											value = "{\"data\":{\"message\":\"自动提现时间错误\",\"status_code\":422}}")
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
	@Activated(routeAlias = "adapay.sub_approve.draw_limit_set")
	@PostMapping(value = "/sub_approve/draw_cash_config", name = "保存子商户提现限额")
	public ResponseEntity<ApiResult<Map<String, Object>>> setDrawCashConfig(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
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

		adapaySubMerchantDrawCashConfigService.setDrawCashConfig(companyId, body == null ? Map.of() : body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "获取子商户提现限额",
			description =
					"按 JWT 租户 company_id 读取提现限额配置（Redis + 会员表，无 query/body 入参）："
							+ " data 固定 4 键——draw_limit（全公司暂冻额度：0 配置为数值 0，否则元两位小数字符串）；"
							+ "auto_config（未配置 []；已配置对象 7 固定键 auto_draw_cash/auto_type/auto_day/"
							+ "auto_time/min_cash/cash_type/next_time）；draw_limit_list（按会员覆盖行 7 键，"
							+ "corp 行 merchant_name=企业名、contact_name=法人；未配置 []）；"
							+ "cash_type_options（固定 T1/D1/D0 三态下拉）。"
							+ " 鉴权面 admin：Operator JWT；JWT 缺失/company_id 非法报 401「未登录」。"
							+ " 只读，无写库/异步/第三方副作用。",
			operationId = "adapay.sub_approve.draw_limit_get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200，ApiResult 信封：code=200、msg=success、data 4 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												implementation =
														AdapayDrawCashConfigGetSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-configured",
											summary = "已配置（全公司 100 元 + 会员覆盖）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"draw_limit\":\"100.00\","
															+ "\"auto_config\":{\"auto_draw_cash\":\"N\",\"auto_type\":\"\","
															+ "\"auto_day\":\"\",\"auto_time\":\"\",\"min_cash\":\"\","
															+ "\"cash_type\":\"\",\"next_time\":0},"
															+ "\"draw_limit_list\":[{\"id\":1,\"member_id\":1,"
															+ "\"user_name\":\"李四\",\"merchant_name\":\"示例科技有限公司\","
															+ "\"location\":\"\",\"contact_name\":\"李四\","
															+ "\"draw_limit\":\"100.00\"}],"
															+ "\"cash_type_options\":[{\"label\":\"T+1取现\",\"value\":\"T1\"},"
															+ "{\"label\":\"D+1取现\",\"value\":\"D1\"},"
															+ "{\"label\":\"即时取现\",\"value\":\"D0\"}]}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置（draw_limit 数值 0，列表空数组）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"draw_limit\":0,"
															+ "\"auto_config\":[],\"draw_limit_list\":[],"
															+ "\"cash_type_options\":[{\"label\":\"T+1取现\",\"value\":\"T1\"},"
															+ "{\"label\":\"D+1取现\",\"value\":\"D1\"},"
															+ "{\"label\":\"即时取现\",\"value\":\"D0\"}]}}")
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
	@Activated(routeAlias = "adapay.sub_approve.draw_limit_get")
	@GetMapping(value = "/sub_approve/draw_cash_config", name = "获取子商户提现限额")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDrawCashConfig(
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
		Map<String, Object> data = adapaySubMerchantDrawCashConfigService.getDrawCashConfig(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long resolveCompanyId(HttpServletRequest request) {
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
		return ((Number) companyIdRaw).longValue();
	}

	private static boolean parseDatapassBlock(HttpServletRequest request) {
		Object attr = request.getAttribute("x-datapass-block");
		if (attr instanceof Number n && n.intValue() != 0) {
			return true;
		}
		if (Boolean.TRUE.equals(attr)) {
			return true;
		}
		if (attr != null) {
			String t = attr.toString().trim();
			if (!t.isEmpty() && !"0".equals(t) && !"false".equalsIgnoreCase(t)) {
				return true;
			}
		}
		String p = request.getParameter("x-datapass-block");
		if (p == null || p.trim().isEmpty() || "0".equals(p.trim()) || "false".equalsIgnoreCase(p.trim())) {
			return false;
		}
		return true;
	}

	@SuppressWarnings("unchecked")
	private static void applySubApproveDatapassMask(
			Map<String, Object> result) {
		Map<String, Object> entryInfo = (Map<String, Object>) result.get("entry_info");
		if (entryInfo != null && !entryInfo.isEmpty()) {
			putMaskedMobile(entryInfo, "tel_no");
			String memberType = String.valueOf(entryInfo.getOrDefault("member_type", "")).trim();
			if ("corp".equals(memberType)) {
				putMaskedTruename(entryInfo, "legal_person");
				putMaskedBankcard(entryInfo, "card_no");
				putMaskedIdcard(entryInfo, "legal_cert_id");
			} else {
				putMaskedTruename(entryInfo, "user_name");
				putMaskedIdcard(entryInfo, "cert_id");
				putMaskedTruename(entryInfo, "bank_card_name");
				putMaskedMobile(entryInfo, "bank_tel_no");
				putMaskedBankcard(entryInfo, "bank_card_id");
				putMaskedIdcard(entryInfo, "bank_cert_id");
			}
		}
		Map<String, Object> entryApplyInfo = (Map<String, Object>) result.get("entry_apply_info");
		if (entryApplyInfo != null && !entryApplyInfo.isEmpty()) {
			putMaskedTruename(entryApplyInfo, "user_name");
		}
		Map<String, Object> dealerInfoMap = (Map<String, Object>) result.get("dealer_info");
		if (dealerInfoMap != null && !dealerInfoMap.isEmpty()) {
			putMaskedMobile(dealerInfoMap, "mobile");
		}
		Map<String, Object> distributorInfo = (Map<String, Object>) result.get("distributor_info");
		if (distributorInfo != null && !distributorInfo.isEmpty()) {
			putMaskedMobile(distributorInfo, "mobile");
		}
	}

	private static String str(Object o) {
		return o == null ? "" : o.toString();
	}

	private static void putMaskedTruename(
			Map<String, Object> map, String key) {
		String s = str(map.get(key));
		if (s.trim().isEmpty()) {
			return;
		}
		map.put(key, DataMasking.maskTruename(s));
	}

	private static void putMaskedIdcard(Map<String, Object> map, String key) {
		String s = str(map.get(key));
		if (s.trim().isEmpty()) {
			return;
		}
		map.put(key, DataMasking.maskIdcard(s));
	}

	private static void putMaskedMobile(Map<String, Object> map, String key) {
		String s = str(map.get(key));
		if (s.trim().isEmpty()) {
			return;
		}
		map.put(key, DataMasking.maskMobile(s));
	}

	private static void putMaskedBankcard(Map<String, Object> map, String key) {
		String s = str(map.get(key));
		if (s.trim().isEmpty()) {
			return;
		}
		map.put(key, DataMasking.maskBankcard(s));
	}
}
