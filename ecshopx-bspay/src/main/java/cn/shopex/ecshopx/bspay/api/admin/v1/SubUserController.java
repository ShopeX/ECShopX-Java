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

package cn.shopex.ecshopx.bspay.api.admin.v1;

import cn.shopex.ecshopx.common.util.DataMasking;
import cn.shopex.ecshopx.bspay.service.BsPaySubMerchantDrawCashConfigService;
import cn.shopex.ecshopx.bspay.service.BsPaySubUserSaveAuditService;
import cn.shopex.ecshopx.bspay.service.BsPaySubUserSubApproveInfoService;
import cn.shopex.ecshopx.bspay.service.BsPaySubUserSubApproveListService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayBizFailEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayDrawCashConfigGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayDrawCashConfigSetBodyDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayDrawCashConfigSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayDrawLimitGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayDrawLimitSetBodyDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayDrawLimitSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPaySubApproveInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPaySubApproveListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPaySubApproveSaveAuditBodyDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPaySubApproveSaveAuditSuccessEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.bspay.api.admin.v1.doc.BsPayServerErrorEnvelopeDoc;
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
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "BsPay 斗拱子商户（管理端）", description = "斗拱子商户审批列表/详情/提交与提现限额配置")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("bspaySubUserAdminV1")
@RequestMapping("/api/v1/bspay")
public class SubUserController {

	private final BsPaySubMerchantDrawCashConfigService bsPaySubMerchantDrawCashConfigService;
	private final BsPaySubUserSubApproveInfoService bsPaySubUserSubApproveInfoService;
	private final BsPaySubUserSubApproveListService bsPaySubUserSubApproveListService;
	private final BsPaySubUserSaveAuditService bsPaySubUserSaveAuditService;
	private final LangueProperties langueProperties;

	public SubUserController(
			BsPaySubMerchantDrawCashConfigService bsPaySubMerchantDrawCashConfigService,
			BsPaySubUserSubApproveInfoService bsPaySubUserSubApproveInfoService,
			BsPaySubUserSubApproveListService bsPaySubUserSubApproveListService,
			BsPaySubUserSaveAuditService bsPaySubUserSaveAuditService,
				LangueProperties langueProperties) {
		this.bsPaySubMerchantDrawCashConfigService = bsPaySubMerchantDrawCashConfigService;
		this.bsPaySubUserSubApproveInfoService = bsPaySubUserSubApproveInfoService;
		this.bsPaySubUserSubApproveListService = bsPaySubUserSubApproveListService;
		this.bsPaySubUserSaveAuditService = bsPaySubUserSaveAuditService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "斗拱子商户审批列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 非正数字均按「未登录」401 包装）。"
							+ "按 JWT company_id 过滤 bspay_entry_apply，created 倒序，行 12 键（同详情 entry_apply_info；"
							+ "**列表不做 DataPass 脱敏**）。只读无副作用。"
							+ " 分页：page 缺省 1、<1 归 1；pageSize 缺省 20、<1 归 1（无上限）；page_size 为签名占位参数不消费。"
							+ " 过滤：status 多值（重复参数/逗号分隔，trim 后空/\"0\" 元素忽略；单值 eq 多值 IN）；"
							+ "user_name 非空非\"0\"时 LIKE（**原样拼 % 通配，无转义**）；address 多值精确 eq/IN；"
							+ "time_start 有效（非空非\"0\"）时按 created 闭区间——数字前缀解析（支持 +/-，越界钳制），"
							+ "上界=time_end 前缀解析+86399（time_end 缺省按 0，即上界 86399）。"
							+ " page/pageSize/page_size 为 int/Integer 绑定，非数字触发类型不匹配 → HTTP 400 plain"
							+ " {code:400,msg:参数类型错误: {参数名}}。",
			operationId = "bspay.sub_approve.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPaySubApproveListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（1 条待审批申请）",
											value =
																											"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"user_n"
																+ "ame\":\"示例科技有限公司\",\"company_id\":1,\"user_id\":\"1\",\"operator_id\":1,\"operator_type\":"
																+ "\"distributor\",\"user_type\":\"ent\",\"address\":\"\",\"comments\":\"\",\"status\":\"WAIT"
																+ "_APPROVE\",\"created\":1700000000,\"updated\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"分页参数类型不匹配（page/pageSize/page_size 绑定 int/Integer，非数字由 Spring 抛出）："
								+ "GlobalExceptionHandler.handleTypeMismatch → HTTP 400 plain ApiResult {code:400,msg:参数类型错误: {参数名}}。",
				content =
						@Content(
								mediaType = "application/json",
								examples =
										@ExampleObject(
												name = "bad-page-type",
												summary = "page 非数字",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失/company_id 非正数字经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.sub_approve.list】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.sub_approve.list")
	@GetMapping(value = "/sub_approve/list", name = "斗拱子商户审批列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> subApproveLists(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "审批状态多值过滤（重复参数/逗号分隔；空/\"0\" 元素忽略）：WAIT_APPROVE / APPROVED / REJECT",
							array = @io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(type = "string")),
							example = "WAIT_APPROVE")
					@RequestParam(name = "status", required = false) List<String> status,
			@Parameter(description = "用户名模糊过滤（非空非\"0\"才生效；LIKE 原样拼通配无转义）", example = "示例")
					@RequestParam(name = "user_name", required = false) String userName,
			@Parameter(
							description = "所属地区多值精确过滤（重复参数/逗号分隔；空/\"0\" 元素忽略）",
							array = @io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(type = "string")),
							example = "上海市")
					@RequestParam(name = "address", required = false) List<String> address,
			@Parameter(
							description = "创建时间下界（Unix 秒；有效非空非\"0\"才启用；数字前缀解析支持 +/-，越界钳制）",
							example = "1700000000")
					@RequestParam(name = "time_start", required = false) String timeStart,
			@Parameter(
							description = "创建时间上界基准（前缀解析后 +86399 为上界；缺省按 0；仅 time_start 有效时生效）",
							example = "1700000000")
					@RequestParam(name = "time_end", required = false) String timeEnd,
			@Parameter(description = "页码（缺省 1，<1 归 1；非数字触发类型不匹配 HTTP 400）", example = "1")
					@RequestParam(name = "page", required = false, defaultValue = "1") int page,
			@Parameter(description = "每页条数（缺省 20，<1 归 1，无上限）", example = "20")
					@RequestParam(name = "pageSize", required = false) Integer pageSize,
			@Parameter(description = "签名占位参数（服务端不消费；非数字仍触发类型不匹配 HTTP 400）", example = "20")
					@RequestParam(name = "page_size", required = false) Integer pageSizeSnake) {
		long companyId = resolveCompanyId(request);
		int effectivePageSize = pageSize != null ? pageSize.intValue() : 20;
		Map<String, Object> data =
				bsPaySubUserSubApproveListService.subApproveLists(
						companyId, status, userName, address, timeStart, timeEnd, page, effectivePageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@DataPass
	@Operation(
			summary = "子商户审批详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 非正数字均按「未登录」401 包装）。"
							+ "路径 id：空白/非整数报「参数错误」；按 JWT company_id 绑定申请与 KYC 主体（ECX-10855），"
							+ "查无报「没有开户详情」；user_type 非 ent/indv 报「获取用户进件信息失败」。"
							+ " data 固定 7 键（NON_NULL 省略 null 键）：entry_apply_info 12 键；entry_info ent/indv 合并视图"
							+ "（ent 28 基础 + ent_type_value/reg_area，indv 17 基础；共同派生 member_type/tel_no 等；"
							+ "结算卡 8 键条件出现，indv 另有 bank_* 4 别名）；operator_type=distributor 时 distributor_info"
							+ "（formatStoreRow 全列+派生 + business_list 24 项固定字典/company_dada_open/qqmapimg/"
							+ "关联 merchant_info/dealer_info；查无店铺报「请选择店铺」）；dealer/supplier/merchant 各自摘要"
							+ "（查无账号报「没有账号信息」）。"
							+ " DataPass：请求属性/query x-datapass-block truthy（非空非 0 非 false）时脱敏——"
							+ "entry_info.tel_no、corp：legal_person/card_no/legal_cert_id；person：user_name/cert_id/"
							+ "bank_card_name/bank_tel_no/bank_card_id/bank_cert_id；entry_apply_info.user_name、"
							+ "dealer_info.mobile、distributor_info.mobile。只读无副作用。"
							+ " 失败：参数/业务 HTTP 200 + data.status_code=422。",
			operationId = "bspay.sub_approve.info",
			parameters =
					@Parameter(
							name = "x-datapass-block",
							in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
							description = "DataPass 屏蔽开关（同名请求属性等价；非空非\"0\"非 false 即生效），生效时敏感字段脱敏",
							example = "1"))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=审批详情 7 键；"
								+ "参数/业务失败也走 HTTP 200：Dingo 信封 data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPaySubApproveInfoSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "企业进件 + 店铺申请（distributor_info 展示代表键，全量 84 键见 schema）",
											value =
																											"{\"code\":200,\"msg\":\"success\",\"data\":{\"entry_apply_info\":{\"id\":1,\"user_name\":"
																+ "\"示例科技有限公司\",\"company_id\":1,\"user_id\":\"1\",\"operator_id\":1,\"operator_type\":\"dist"
																+ "ributor\",\"user_type\":\"ent\",\"address\":\"\",\"comments\":\"\",\"status\":\"APPROVED\""
																+ ",\"created\":1700000000,\"updated\":1700000000},\"entry_info\":{\"id\":1,\"req_seq_id\":\""
																+ "\",\"sys_id\":\"\",\"huifu_id\":\"\",\"company_id\":1,\"is_update\":0,\"reg_name\":\"示例科技有"
																+ "限公司\",\"license_code\":\"\",\"license_validity_type\":0,\"license_begin_date\":\"\",\"lice"
																+ "nse_end_date\":\"\",\"reg_prov_id\":\"310000\",\"reg_area_id\":\"310100\",\"reg_district_i"
																+ "d\":\"310114\",\"reg_detail\":\"\",\"legal_name\":\"李四\",\"legal_cert_no\":\"\",\"legal_ce"
																+ "rt_validity_type\":0,\"legal_cert_begin_date\":\"\",\"legal_cert_end_date\":\"\",\"contact"
																+ "_name\":\"李四\",\"contact_mobile\":\"13800138000\",\"ent_type\":3,\"audit_state\":\"\",\"au"
																+ "dit_desc\":\"\",\"error_info\":\"\",\"created\":1700000000,\"updated\":1700000000,\"ent_ty"
																+ "pe_value\":\"私营企业\",\"reg_area\":\"上海-上海市-嘉定区\",\"user_type\":\"ent\",\"approved_time\":17"
																+ "00000000,\"member_type\":\"corp\",\"legal_person\":\"李四\",\"legal_cert_id\":\"\",\"tel_no"
																+ "\":\"13800138000\"},\"distributor_info\":{\"distributor_id\":1,\"name\":\"示例店铺\",\"mobile"
																+ "\":\"13800138000\",\"merchant_id\":0,\"dealer_id\":0,\"regionauth_id\":\"\",\"lat\":\"\","
																+ "\"lng\":\"\",\"business_list\":{\"1\":\"食品小吃\",\"2\":\"饮料\",\"5\":\"其他\"},\"company_dada_o"
																+ "pen\":false,\"qqmapimg\":\"http://apis.map.qq.com/ws/staticmap/v2/?key=&size=500x249&zoom="
																+ "16&center=39.908739,116.397513&markers=color:blue|label:A|39.908739,116.397513\",\"dealer_"
																+ "info\":null},\"is_rel_dealer\":false,\"is_rel_merchant\":false}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "id 空白/非整数（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "查无申请/KYC 主体",
											value = "{\"data\":{\"message\":\"没有开户详情\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-user-type",
											summary = "进件主体类型非法",
											value = "{\"data\":{\"message\":\"获取用户进件信息失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-store",
											summary = "店铺查无",
											value = "{\"data\":{\"message\":\"请选择店铺\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-account",
											summary = "关联账号查无",
											value = "{\"data\":{\"message\":\"没有账号信息\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失/company_id 非正数字经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.sub_approve.info】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.sub_approve.info")
	@GetMapping(value = "/sub_approve/info/{id}", name = "子商户审批详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> subApproveInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							description = "入网申请记录 id（路径参数；空白/非整数报「参数错误」）",
							required = true,
							example = "1")
					@PathVariable("id") String id) {
		long companyId = resolveCompanyId(request);
		String requestLang = RequestLangTag.current(langueProperties);
		Map<String, Object> result = bsPaySubUserSubApproveInfoService.subApproveInfo(companyId, id, requestLang);
		if (parseDatapassBlock(request)) {
			applySubApproveDatapassMask(result);
		}
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "斗拱子商户审批保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 非正数字均按「未登录」401 包装）。"
							+ "入参 6 键（见 body schema）：仅取 @FlexibleBody body，不合并 query。"
							+ " 校验：status 必填非空白；split_ledger_info 必填对象/JSON 对象字符串且分账比例 ≤100；"
							+ "id 定位本公司申请（查无「未找到用户进件信息」）；user_type 非 ent/indv「用户类型错误！」。"
							+ " 分支：status=APPROVED → （distributor 时先写店铺分账配置，save_id 键必填）"
							+ "**同步调用汇付 SDK** basicdata 用户进件（新增/修改按 is_update）→ 取回 huifu_id 后 busi 绑卡"
							+ "（结算卡 audit_state B 成功/C 失败，resp_business type=1 逐项判定），KYC 主体 audit_state"
							+ "（E 成功/B 失败/D 绑卡失败）与申请状态落库；非 APPROVED → KYC audit_state=B、audit_desc=comments。"
							+ "最后写申请 status/comments。汇付调用失败异常透传（BasePayException）。"
							+ " 成功 data 固定 {status:true}（进件结果见详情接口 audit_state）。失败 HTTP 200 + 422。",
			operationId = "bspay.sub_approve.save_audit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "审批保存字段（仅取 body；status/id/split_ledger_info 必填）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = BsPaySubApproveSaveAuditBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "approve-distributor",
														summary = "通过店铺申请并配置分账",
														value =
																"{\"status\":\"APPROVED\",\"id\":1,\"operator_type\":\"distributor\","
																		+ "\"save_id\":1,\"comments\":\"资料齐全，通过\","
																		+ "\"split_ledger_info\":{\"headquarters_proportion\":\"10\","
																		+ "\"dealer_proportion\":\"0\",\"merchant_proportion\":\"5\"}}"),
												@ExampleObject(
														name = "reject",
														summary = "驳回申请",
														value =
																"{\"status\":\"REJECT\",\"id\":1,\"comments\":\"证照不清晰\","
																		+ "\"split_ledger_info\":{\"headquarters_proportion\":\"0\"}}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "参数/业务失败也走 HTTP 200：Dingo 信封 data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPaySubApproveSaveAuditSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "审批保存成功（APPROVED 已同步提交汇付）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-param",
											summary = "status/split_ledger_info/save_id 参数错误（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-apply",
											summary = "id 缺失/非法/申请或 KYC 查无",
											value = "{\"data\":{\"message\":\"未找到用户进件信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-user-type",
											summary = "进件主体类型非法",
											value = "{\"data\":{\"message\":\"用户类型错误！\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-split-sum",
											summary = "分账比例合计超 100",
											value = "{\"data\":{\"message\":\"分账占比合必须小于等于100%\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-split-hq",
											summary = "总部比例超 100",
											value = "{\"data\":{\"message\":\"分账占比必须小于等于100%\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失/company_id 非正数字经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.sub_approve.save_audit】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（含汇付 SDK BasePayException 透传）：GlobalExceptionHandler.handleException"
								+ " → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.sub_approve.save_audit")
	@PostMapping(value = "/sub_approve/save_audit", name = "斗拱子商户审批保存")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveAudit(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = resolveCompanyId(request);
		bsPaySubUserSaveAuditService.saveAudit(companyId, body == null ? Map.of() : body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "保存子商户提现限额",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 非正数字均按「未登录」401 包装）。"
							+ "单键接口：仅取 @FlexibleBody body 的 draw_limit 键（不合并 query；body 缺省=清空为 0）。"
							+ "元数字/数字字符串 ×100 存 Redis draw_limit{sha1(company_id)}（{draw_limit:分字符串}）；"
							+ "null/空白按 0；对象/数组或布尔 true 等非数字报「暂冻金额参数错误」。"
							+ "不触碰覆盖列表与自动提现配置（与 draw_cash_config POST 的区别）。"
							+ " 成功 data 固定 {status:true}。失败 HTTP 200 + data.status_code=422。",
			operationId = "bspay.sub_approve.draw_limit_set.legacy",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "单键保存（仅 draw_limit；body 缺省=清空为 0）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = BsPayDrawLimitSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-limit",
															summary = "设置全公司暂冻额度（元）",
															value = "{\"draw_limit\":\"100.00\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "参数失败也走 HTTP 200：Dingo 信封 data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayDrawLimitSetSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-draw-limit",
											summary = "非数字（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"暂冻金额参数错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失/company_id 非正数字经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.sub_approve.draw_limit_set】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.sub_approve.draw_limit_set")
	@PostMapping(value = "/sub_approve/draw_limit", name = "保存子商户提现限额")
	public ResponseEntity<ApiResult<Map<String, Object>>> setDrawLimit(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = resolveCompanyId(request);
		bsPaySubMerchantDrawCashConfigService.setDrawLimit(
				companyId, body == null ? null : body.get("draw_limit"));
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "获取子商户提现限额",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 非正数字均按「未登录」401 包装）。"
							+ "无业务入参。委托 AdapaySubMerchantDrawCashConfigService.getDrawLimit：读取 Redis "
							+ "draw_limit{sha1(company_id)} 原始 JSON **透传**——正常写入形态 {draw_limit:\"分字符串\"}"
							+ "（写入端元×100）；无键/空值/非法 JSON 为 []。只读无副作用。"
							+ "与 draw_cash_config GET 的区别：本接口不做元换算/不含自动配置与覆盖列表。",
			operationId = "bspay.sub_approve.draw_limit_get.legacy")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={draw_limit:分字符串} 或 []。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayDrawLimitGetSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置（分字符串透传）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"draw_limit\":\"10000\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无键/空值/非法 JSON",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失/company_id 非正数字经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.sub_approve.draw_limit_get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.sub_approve.draw_limit_get")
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

		Object payload = bsPaySubMerchantDrawCashConfigService.getDrawLimit(companyId);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "保存子商户提现限额",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 非正数字均按「未登录」401 包装）。"
							+ "入参 8 键（见 body schema，全部可选；body 整体缺省=全部默认/清空）：仅取 @FlexibleBody body，"
							+ "不合并 query 参数。规则与 adapay 对齐（bspay 本地实现，同一 Redis 键）："
							+ "draw_limit 元×100 存分（非数字「暂冻金额参数错误」）；draw_limit_list 须 JSON 数组字符串"
							+ " [{id,draw_limit}]（非 0，格式错「指定商户暂冻金额参数错误」/值错「暂冻金额设置错误!」）；"
							+ "auto_draw_cash=Y 时 auto_time H:mm 必填可解析（「自动提现时间错误」）、auto_type 仅 day/month"
							+ "（「自动提现类型错误」）、month 须 auto_day 1~31 合法日期（「自动提现日期错误」），"
							+ "next_time 按 Asia/Shanghai 计算下次触发（过期顺延次日/次月）；N/缺省时 next_time=-1。"
							+ " 副作用：写 Redis 三键（全公司额度/按会员覆盖 map/自动提现 7 键配置）。无异步/第三方调用。"
							+ " 成功 data 固定 {status:true}。参数/业务失败 HTTP 200 + data.status_code=422。",
			operationId = "bspay.sub_approve.draw_limit_set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "提现限额配置字段（8 键全部可选；body 缺省=全部默认/清空）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = BsPayDrawCashConfigSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-config",
															summary = "全公司额度 + 会员覆盖 + 每日自动提现",
															value =
																	"{\"draw_limit\":\"100.00\","
																			+ "\"draw_limit_list\":\"[{\\\"id\\\":1,\\\"draw_limit\\\":\\\"100.00\\\"}]\","
																			+ "\"auto_draw_cash\":\"Y\",\"auto_type\":\"day\",\"auto_time\":\"9:00\","
																			+ "\"min_cash\":\"1\",\"cash_type\":\"T1\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "参数/业务失败也走 HTTP 200：Dingo 信封 data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayDrawCashConfigSetSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-draw-limit",
											summary = "全公司额度非数字（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"暂冻金额参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-list-format",
											summary = "覆盖列表格式错误",
											value = "{\"data\":{\"message\":\"指定商户暂冻金额参数错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-list-value",
											summary = "覆盖行 id/金额缺失或 0",
											value = "{\"data\":{\"message\":\"暂冻金额设置错误!\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-auto-time",
											summary = "自动提现时间错误",
											value = "{\"data\":{\"message\":\"自动提现时间错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-auto-type",
											summary = "自动提现类型错误",
											value = "{\"data\":{\"message\":\"自动提现类型错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-auto-day",
											summary = "自动提现日期错误",
											value = "{\"data\":{\"message\":\"自动提现日期错误\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT 缺失/company_id 非正数字经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.sub_approve.draw_limit_set】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.sub_approve.draw_limit_set")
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

		bsPaySubMerchantDrawCashConfigService.setDrawCashConfig(companyId, body == null ? Map.of() : body);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "获取子商户提现限额",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 非正数字均按「未登录」，"
							+ "unauthorized=true 包装为 401 固定英文句 + code 401001）。无业务入参。"
							+ "**完全委托 AdapaySubMerchantDrawCashConfigService.getDrawCashConfig**（与 adapay "
							+ "sub_approve.draw_cash_config 同一实现/同一 Redis 键），只读无副作用。"
							+ " data 固定 4 键：draw_limit（0 配置为数值 0，否则元两位小数字符串）、"
							+ "auto_config（未配置 []，否则 7 键对象）、draw_limit_list（按会员覆盖行 7 键数组，未配置 []）、"
							+ "cash_type_options（固定 T1/D1/D0 三项下拉）。",
			operationId = "bspay.sub_approve.draw_limit_get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：ApiResult code=200、msg=success、data=提现限额配置 4 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayDrawCashConfigGetSuccessEnvelopeDoc.class,
													BsPayBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-configured",
											summary = "已配置（全公司额度 + 1 条会员覆盖）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"draw_limit\":\"100.00\","
															+ "\"auto_config\":{\"auto_draw_cash\":\"N\",\"auto_type\":\"\",\"auto_day\":\"\","
															+ "\"auto_time\":\"\",\"min_cash\":\"\",\"cash_type\":\"\",\"next_time\":0},"
															+ "\"draw_limit_list\":[{\"id\":1,\"member_id\":1,\"user_name\":\"李四\","
															+ "\"merchant_name\":\"示例科技有限公司\",\"location\":\"\",\"contact_name\":\"李四\","
															+ "\"draw_limit\":\"100.00\"}],"
															+ "\"cash_type_options\":[{\"label\":\"T+1取现\",\"value\":\"T1\"},"
															+ "{\"label\":\"D+1取现\",\"value\":\"D1\"},{\"label\":\"即时取现\",\"value\":\"D0\"}]}}"),
									@ExampleObject(
											name = "success-default",
											summary = "未配置（draw_limit 数值 0，列表/自动配置为 []）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"draw_limit\":0,\"auto_config\":[],"
															+ "\"draw_limit_list\":[],"
															+ "\"cash_type_options\":[{\"label\":\"T+1取现\",\"value\":\"T1\"},"
															+ "{\"label\":\"D+1取现\",\"value\":\"D1\"},{\"label\":\"即时取现\",\"value\":\"D0\"}]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 JWT 缺失/company_id 非正数字经 unauthorized=true 包装为"
								+ "「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													BsPayAuthFailDingoEnvelopeDoc.class,
													BsPayAuthFailPlainEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials"
															+ " or an invalid authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "auth-no-jwt",
											summary = "控制器未登录（GlobalExceptionHandler 包装）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,"
															+ "\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"激活/权限校验失败（拦截器阶段）：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【bspay.sub_approve.draw_limit_get】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = BsPayServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "bspay.sub_approve.draw_limit_get")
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

		Map<String, Object> data = bsPaySubMerchantDrawCashConfigService.getDrawCashConfig(companyId);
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
