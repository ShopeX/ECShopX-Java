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

package cn.shopex.ecshopx.kaquan.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardCreateRequestMergeService;
import cn.shopex.ecshopx.kaquan.service.membercard.MemberCardGradeQueryService;
import cn.shopex.ecshopx.kaquan.service.membercard.MemberCardGradeUpdateService;
import cn.shopex.ecshopx.kaquan.service.membercard.MemberCardSetService;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.MemberCardDefaultGradeActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.MemberCardDefaultGradeEmptyEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.MemberCardDefaultGradeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.MemberCardGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.MemberCardGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.MemberCardGradeListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.MemberCardGradeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.MemberCardGradeUpdateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.MemberCardGradeUpdateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.MemberCardGradeUpdateBodyDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.MemberCardGradeUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.MemberCardGradeUpdateValidationFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.MemberCardSetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.MemberCardSetBodyDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.MemberCardSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.MemberCardSetValidationFailDoc;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
@Tag(name = "管理端-会员卡", description = "会员卡设置/信息/等级管理（kaquan member card）")
@RestController("kaquanMemberCardAdminV1")
@RequestMapping("/api/v1")
public class MemberCardController {

	private final DiscountCardCreateRequestMergeService discountCardCreateRequestMergeService;
	private final MemberCardSetService memberCardSetService;
	private final MemberCardGradeUpdateService memberCardGradeUpdateService;
	private final MemberCardGradeQueryService memberCardGradeQueryService;
	private final ObjectMapper objectMapper;

	public MemberCardController(DiscountCardCreateRequestMergeService discountCardCreateRequestMergeService,
			MemberCardSetService memberCardSetService,
			MemberCardGradeUpdateService memberCardGradeUpdateService,
			MemberCardGradeQueryService memberCardGradeQueryService,
			ObjectMapper objectMapper) {
		this.discountCardCreateRequestMergeService = discountCardCreateRequestMergeService;
		this.memberCardSetService = memberCardSetService;
		this.memberCardGradeUpdateService = memberCardGradeUpdateService;
		this.memberCardGradeQueryService = memberCardGradeQueryService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "更新会员卡设置",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回。"
							+ "**仅读取 6 键**：brand_name/logo_url/title/color/code_type 必填（缺失/null/空白 → BadRequest 缺失项文案以「，」拼接："
							+ "商户名称必填/商户logo必传/会员卡名称必填/会员卡背景颜色必填/会员卡code类型必选）；background_pic_url 可选（null → 存 null）。"
							+ "company_id 恒取 JWT（membercard 表主键；查无 → insert 并写 created/updated，已有 → update 刷新 updated）。"
							+ "**BadRequest 不在专属 Advice 范围（assignableTypes 仅 DiscountCard*Controller），经 GlobalExceptionHandler 类级 Dingo(badRequest=DINGO_422)"
							+ " 包装为 HTTP 200 {data:{message,status_code:422}}（无 errors 键）**；@Activated(membercard.setting) 失败 → 包装 500 + 业务码"
							+ " 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:写入后行 9 键}**（与获取端点同形）。"
							+ "副作用：membercard 表 insert/update；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "membercard.setting",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新会员卡设置入参（@FlexibleBody；仅 6 键被读取；query/form 与 JSON body 合并，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MemberCardSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set",
															summary = "设置会员卡（5 必填 + 可选背景图）",
															value =
																	"{\"brand_name\":\"商户\",\"logo_url\":\"https://cdn.example.com/logo.png\","
																			+ "\"title\":\"会员卡\",\"color\":\"Color010\","
																			+ "\"code_type\":\"CODE_TYPE_QRCODE\","
																			+ "\"background_pic_url\":\"https://cdn.example.com/bg.png\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data=写入后行 9 键；"
								+ "必填校验失败（全局 Dingo DINGO_422）→ {data:{message:拼接文案,status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberCardSetSuccessEnvelopeDoc.class,
													MemberCardSetValidationFailDoc.class,
													MemberCardSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "写入成功（data 为写入后行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":38,\"brand_name\":\"商户\","
															+ "\"logo_url\":\"https://cdn.example.com/logo.png\",\"title\":\"会员卡\","
															+ "\"color\":\"Color010\",\"code_type\":\"CODE_TYPE_QRCODE\","
															+ "\"background_pic_url\":\"https://cdn.example.com/bg.png\","
															+ "\"created\":1780848000,\"updated\":1780934400}}"),
									@ExampleObject(
											name = "validation-required",
											summary = "必填缺失（包装 422，拼接文案，无 errors）",
											value = "{\"data\":{\"message\":\"商户名称必填，会员卡名称必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【membercard.setting】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "membercard.setting")
	@PutMapping(value = "/membercard", name = "更新会员卡设置")
	public ResponseEntity<ApiResult<Map<String, Object>>> setMemberCard(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Map<String, Object> merged = discountCardCreateRequestMergeService.merge(request, body);
		Map<String, Object> result = memberCardSetService.setMemberCard(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "获取会员卡信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "**无业务入参**（GET；company_id 取 JWT，按主键查 membercard 表）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{company_id,brand_name,logo_url,title,color,code_type,background_pic_url,created,updated}}**；"
							+ "**未配置（查无行）时 data={}（仍成功 200）**。code_type 取值：CODE_TYPE_TEXT/CODE_TYPE_BARCODE/CODE_TYPE_QRCODE/"
							+ "CODE_TYPE_ONLY_QRCODE/CODE_TYPE_ONLY_BARCODE/CODE_TYPE_NONE。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；@Activated(membercard.info) 失败经 GlobalExceptionHandler 类级 Dingo(resource=DINGO)"
							+ " 包装为 HTTP 200 {data:{message,status_code:500,code}}（400002/42014/400500，后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "副作用：无（只读；GET 不触发类级 @ShopLog 写日志）。",
			operationId = "membercard.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data=会员卡信息 9 键（未配置时 {}）；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberCardGetSuccessEnvelopeDoc.class,
													MemberCardGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置会员卡",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":38,\"brand_name\":\"商户\","
															+ "\"logo_url\":\"https://cdn.example.com/logo.png\",\"title\":\"会员卡\","
															+ "\"color\":\"Color010\",\"code_type\":\"CODE_TYPE_QRCODE\","
															+ "\"background_pic_url\":null,\"created\":1780848000,\"updated\":1780848000}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未配置（data 为空对象，仍成功）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【membercard.info】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "membercard.info")
	@GetMapping(value = "/membercard", name = "获取会员卡信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> getMemberCard(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Map<String, Object> result = memberCardSetService.getMemberCard(companyId);
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	@Operation(
			summary = "更新会员卡等级",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回。"
							+ "**仅读取 grade_info**（对象数组或 JSON 数组串；缺失/null → BadRequest「grade_info 无效」，非数组/非法 →「grade_info 格式无效」）；"
							+ "query 参数 card_id 已声明但被忽略。company_id 恒取 JWT 覆盖每元素。"
							+ "**全量替换语义**：未出现在 grade_info（按 grade_id）的既有等级被删除（删除目标不存在 → Resource「要删除的等级不存在或已变更」）；"
							+ "元素含 grade_id → 更新（不存在/非本公司 →「要更新的等级不存在」），否则新建；写入后无有效 grade_id →「等级保存失败」。"
							+ "privileges.discount 归一：数值且 ≠10 → 100-折扣×10 + discount_desc=原值；否则 discount=0、discount_desc=\"10\"。"
							+ "**BadRequest/Resource 均经 GlobalExceptionHandler 类级 Dingo（badRequest=DINGO_422/resource=DINGO）包装为 HTTP 200"
							+ " {data:{message,status_code:422}}（无 errors 键；本控制器不在专属 Advice 范围）**；"
							+ "@Activated(membercard.grade.add) 失败 → 包装 500 + 业务码 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（事务）：membercard_grade 删除+逐条 insert/update；每等级同步多语言默认语言切片；"
							+ "事务外重建券包 grade 触发绑定（voucher_package 非空时）并清空对应领取记录；类级 @ShopLog 写操作员日志。",
			operationId = "membercard.grade.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "更新会员卡等级入参（@FlexibleBody；仅 grade_info 被读取；全量替换语义）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = MemberCardGradeUpdateBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "grade-array",
														summary = "对象数组（保留等级 1 + 新建银卡）",
														value =
																"{\"grade_info\":[{\"grade_id\":1,\"grade_name\":\"普通会员\","
																		+ "\"default_grade\":true,\"promotion_condition\":{\"total_consumption\":0},"
																		+ "\"privileges\":{\"discount\":10},\"voucher_package\":[1]},"
																		+ "{\"grade_name\":\"银卡\",\"default_grade\":false,"
																		+ "\"promotion_condition\":{\"total_consumption\":1000},"
																		+ "\"privileges\":{\"discount\":9.5}}]}"),
												@ExampleObject(
														name = "grade-json-string",
														summary = "JSON 数组串形态",
														value =
																"{\"grade_info\":\"[{\\\"grade_name\\\":\\\"金卡\\\",\\\"default_grade\\\":false}]\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：成功 → 标准 ApiResult data={status:true}；"
								+ "grade_info 校验失败 → {data:{message:\"grade_info 无效\"/\"grade_info 格式无效\",status_code:422}}；"
								+ "业务失败 → {data:{message:\"要删除的等级不存在或已变更\"/\"要更新的等级不存在\"/\"等级保存失败\",status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberCardGradeUpdateSuccessEnvelopeDoc.class,
													MemberCardGradeUpdateValidationFailDoc.class,
													MemberCardGradeUpdateBizFailEnvelopeDoc.class,
													MemberCardGradeUpdateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "全量替换成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "validation-missing",
											summary = "grade_info 缺失/null（包装 422，无 errors）",
											value = "{\"data\":{\"message\":\"grade_info 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "validation-format",
											summary = "grade_info 非数组/非法（包装 422）",
											value = "{\"data\":{\"message\":\"grade_info 格式无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-update-missing",
											summary = "要更新的等级不存在（包装 422，事务回滚）",
											value = "{\"data\":{\"message\":\"要更新的等级不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-delete-missing",
											summary = "要删除的等级不存在或已变更（包装 422）",
											value = "{\"data\":{\"message\":\"要删除的等级不存在或已变更\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【membercard.grade.add】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案（事务回滚）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "membercard.grade.add")
	@PutMapping(value = "/membercard/grade", name = "更新会员卡等级")
	@SuppressWarnings("unused")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateMembercardGrade(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body,
			@Parameter(description = "已声明但被忽略的 query 参数（不影响任何逻辑）", schema = @Schema(type = "string"))
			@RequestParam(name = "card_id", required = false) String ignoredCardId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Map<String, Object> merged = discountCardCreateRequestMergeService.merge(request, body);
		if (!merged.containsKey("grade_info") || merged.get("grade_info") == null) {
			throw new BadRequestException("grade_info 无效");
		}
		Object gradeInfoRaw = merged.get("grade_info");
		List<Map<String, Object>> gradeInfoList = parseGradeInfoList(gradeInfoRaw);
		memberCardGradeUpdateService.updateGrades(companyId, gradeInfoList);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private List<Map<String, Object>> parseGradeInfoList(Object gradeInfoRaw) {
		if (gradeInfoRaw instanceof String s) {
			try {
				JsonNode node = objectMapper.readTree(s);
				if (node == null || !node.isArray()) {
					throw new BadRequestException("grade_info 格式无效");
				}
				List<Map<String, Object>> list = new ArrayList<>();
				for (JsonNode el : node) {
					list.add(objectMapper.convertValue(el, new TypeReference<Map<String, Object>>() {}));
				}
				return list;
			} catch (BadRequestException e) {
				throw e;
			} catch (Exception e) {
				throw new BadRequestException("grade_info 格式无效");
			}
		}
		if (gradeInfoRaw instanceof List<?> rawList) {
			List<Map<String, Object>> list = new ArrayList<>();
			for (Object el : rawList) {
				if (el instanceof Map<?, ?> mm) {
					Map<String, Object> row = new LinkedHashMap<>();
					for (Map.Entry<?, ?> e : mm.entrySet()) {
						if (e.getKey() != null) {
							row.put(String.valueOf(e.getKey()), e.getValue());
						}
					}
					list.add(row);
				} else {
					try {
						list.add(objectMapper.convertValue(el, new TypeReference<Map<String, Object>>() {}));
					} catch (IllegalArgumentException e) {
						throw new BadRequestException("grade_info 格式无效");
					}
				}
			}
			return list;
		}
		throw new BadRequestException("grade_info 格式无效");
	}

	@Operation(
			summary = "获取会员卡默认等级",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "**无业务入参**（GET；company_id 取 JWT，按 company_id+default_grade=true LIMIT 1 查 membercard_grade）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:等级行 8 键}**（grade_id/company_id(字符串)/grade_name/default_grade/"
							+ "background_pic_url/promotion_condition/privileges/description；promotion_condition/privileges 为库 JSON 列解析，null/空白 → []，非法 → null）；"
							+ "**无默认等级行时 data=[]（空数组，仍成功 200）**。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；@Activated(membercard.default.grade) 失败经 GlobalExceptionHandler 类级 Dingo(resource=DINGO)"
							+ " 包装为 HTTP 200 {data:{message,status_code:500,code}}（400002/42014/400500，后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "副作用：无（只读；GET 不触发类级 @ShopLog 写日志）。",
			operationId = "membercard.default.grade")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：命中 → 标准 ApiResult data=等级行 8 键；无默认等级 → data=[]（空数组）；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberCardDefaultGradeSuccessEnvelopeDoc.class,
													MemberCardDefaultGradeEmptyEnvelopeDoc.class,
													MemberCardDefaultGradeActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中默认等级",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"grade_id\":1,\"company_id\":\"38\","
															+ "\"grade_name\":\"普通会员\",\"default_grade\":true,"
															+ "\"background_pic_url\":null,\"promotion_condition\":[],"
															+ "\"privileges\":[],\"description\":null}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无默认等级（data 为空数组，仍成功）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【membercard.default.grade】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "membercard.default.grade")
	@GetMapping(value = "/membercard/defaultGrade", name = "获取会员卡默认等级")
	public ResponseEntity<ApiResult<Object>> getDefaultGrade(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		Object data = memberCardGradeQueryService.getDefaultGradeData(companyId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取会员等级列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "**无业务入参**（GET；company_id 取 JWT，查全部等级）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:[行数组]}**（data 直接为数组；无等级时空数组）；"
							+ "行 = 基础 13 键 + member_count/default_grade/crm_open(恒\"false\")/voucher_package(券包摘要 5 键)；"
							+ "promotion_condition/privileges JSON 列解析（null/空白/非法 → null）；grade_name/description/background_pic_url/grade_background "
							+ "zh-CN 多语言覆盖；按 promotion_condition.total_consumption 升序排序。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；@Activated(membercard.grade.list) 失败经 GlobalExceptionHandler 类级 Dingo(resource=DINGO)"
							+ " 包装为 HTTP 200 {data:{message,status_code:500,code}}（400002/42014/400500，后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "副作用：无（只读；GET 不触发类级 @ShopLog 写日志）。",
			operationId = "membercard.grade.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data=[等级行数组]（无等级时空数组）；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													MemberCardGradeListSuccessEnvelopeDoc.class,
													MemberCardGradeListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（行字段节选，完整字段见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"company_id\":\"38\",\"grade_id\":1,"
															+ "\"grade_name\":\"普通会员\",\"background_pic_url\":null,\"grade_background\":null,"
															+ "\"promotion_condition\":{\"total_consumption\":0},"
															+ "\"privileges\":{\"discount\":0,\"discount_desc\":\"10\"},"
															+ "\"created\":1780848000,\"updated\":1780848000,\"third_data\":null,"
															+ "\"external_id\":\"\",\"description\":null,\"dm_grade_code\":\"\","
															+ "\"member_count\":10,\"default_grade\":true,\"crm_open\":\"false\","
															+ "\"voucher_package\":[{\"package_id\":1,\"title\":\"新人券包\","
															+ "\"package_describe\":\"注册即送\",\"limit_count\":1,\"get_num\":0}]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无等级（空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【membercard.grade.list】\","
															+ "\"status_code\":500,\"code\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器/拦截器缺失/非法 Authorization 或过期/黑名单 → Dingo 信封 {data:{message,status_code:401}}；"
								+ "方法内 JWT 属性缺失/空或 company_id 非 Number/≤0 → UnauthorizedException，unauthorized=true → 包装信封"
								+ " {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}。",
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
											name = "bad-credentials",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "expired",
											value = "{\"data\":{\"message\":\"登录验证错误\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（过滤器/拦截器 writeForbidden，标准 ApiResult 无 data）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」。",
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "membercard.grade.list")
	@GetMapping(value = "/membercard/grades", name = "获取会员等级列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getGradeList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> jwtMap) || jwtMap.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> operatorJwt = (Map<String, Object>) raw;
		Object companyIdRaw = operatorJwt.get("company_id");
		if (!(companyIdRaw instanceof Number) || ((Number) companyIdRaw).longValue() <= 0L) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = ((Number) companyIdRaw).longValue();
		List<Map<String, Object>> list = memberCardGradeQueryService.getGradeListByCompanyId(companyId, true);
		return ResponseEntity.ok(ApiResult.ok(list));
	}
}
