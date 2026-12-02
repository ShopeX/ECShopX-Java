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

import cn.shopex.ecshopx.common.util.DataMasking;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardCreateRequestMergeService;
import cn.shopex.ecshopx.kaquan.service.vipgrade.VipGradeBatchActiveDelayService;
import cn.shopex.ecshopx.kaquan.service.vipgrade.VipGradeCreateService;
import cn.shopex.ecshopx.kaquan.service.vipgrade.VipGradeGradeInfoParser;
import cn.shopex.ecshopx.kaquan.service.vipgrade.VipGradeListQueryService;
import cn.shopex.ecshopx.kaquan.service.vipgrade.VipGradeOrderListQueryService;
import cn.shopex.ecshopx.kaquan.service.vipgrade.VipGradeOrderReceiveService;
import cn.shopex.ecshopx.kaquan.service.vipgrade.VipGradeUserUseListService;
import cn.shopex.ecshopx.kaquan.web.VipGradeOrderDatapassSupport;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeActiveDelayActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeActiveDelayBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeActiveDelayBodyDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeActiveDelaySuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeActiveDelayValidationFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeBatchActiveDelayActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeBatchActiveDelayBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeBatchActiveDelayBodyDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeBatchActiveDelaySuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeBatchActiveDelayValidationFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeOrderListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeOrderListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeOrderListValidationFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeSaveActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeSaveBodyDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeSaveValidationFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeUseListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.VipGradeUseListSuccessEnvelopeDoc;
import com.fasterxml.jackson.core.JsonProcessingException;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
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
@Tag(name = "管理端-付费会员等级", description = "付费会员等级卡/购买记录/使用记录管理（kaquan vip grade）")
@RestController("kaquanVipGradeAdminV1")
@RequestMapping("/api/v1")
public class VipGradeController {

	private final DiscountCardCreateRequestMergeService discountCardCreateRequestMergeService;
	private final VipGradeCreateService vipGradeCreateService;
	private final VipGradeOrderReceiveService vipGradeOrderReceiveService;
	private final VipGradeBatchActiveDelayService vipGradeBatchActiveDelayService;
	private final VipGradeListQueryService vipGradeListQueryService;
	private final VipGradeOrderListQueryService vipGradeOrderListQueryService;
	private final VipGradeUserUseListService vipGradeUserUseListService;
	private final ObjectMapper objectMapper;

	public VipGradeController(DiscountCardCreateRequestMergeService discountCardCreateRequestMergeService,
			VipGradeCreateService vipGradeCreateService,
			VipGradeOrderReceiveService vipGradeOrderReceiveService,
			VipGradeBatchActiveDelayService vipGradeBatchActiveDelayService,
			VipGradeListQueryService vipGradeListQueryService,
			VipGradeOrderListQueryService vipGradeOrderListQueryService,
			VipGradeUserUseListService vipGradeUserUseListService,
			ObjectMapper objectMapper) {
		this.discountCardCreateRequestMergeService = discountCardCreateRequestMergeService;
		this.vipGradeCreateService = vipGradeCreateService;
		this.vipGradeOrderReceiveService = vipGradeOrderReceiveService;
		this.vipGradeBatchActiveDelayService = vipGradeBatchActiveDelayService;
		this.vipGradeListQueryService = vipGradeListQueryService;
		this.vipGradeOrderListQueryService = vipGradeOrderListQueryService;
		this.vipGradeUserUseListService = vipGradeUserUseListService;
		this.objectMapper = objectMapper;
	}

	@Operation(
			summary = "保存付费会员等级卡",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回。"
							+ "**仅读取 grade_info**（对象数组或 JSON 数组串；缺失/null → BadRequest「grade_info 无效」，非数组/非法 →「grade_info 格式无效」）；"
							+ "query 参数 card_id（@Deprecated）已声明但被忽略。company_id 恒取 JWT 覆盖每元素；default_grade 键不读取。"
							+ "**全量替换语义**：未出现在 grade_info（按 vip_grade_id）的既有等级被删除（仍有会员关联 → Resource「该等级下仍有会员，无法删除」）；"
							+ "vip_grade_id>0 且在本公司快照 → 更新（行不存在 →「要更新的等级不存在」），0/null/不可解析 → 新建（写入后无有效 ID →「等级保存失败」），"
							+ ">0 但不在快照 → 静默跳过该行。privileges.discount 归一：数值且 ≠10 → 100-折扣×10 + discount_desc=原值；否则 discount=0、discount_desc=\"10\"。"
							+ "**BadRequest/Resource 均经 GlobalExceptionHandler 类级 Dingo（badRequest=DINGO_422/resource=DINGO）包装为 HTTP 200"
							+ " {data:{message,status_code:422}}（无 errors 键；本控制器不在专属 Advice 范围）**；"
							+ "@Activated(membercard.vipgrade.add) 失败 → 包装 500 + 业务码 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用：vip_grade 删除+逐条 insert/update（方法无事务注解）；券包 vip_grade 触发绑定删除/重建并清空对应领取记录；类级 @ShopLog 写操作员日志。",
			operationId = "membercard.vipgrade.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存付费会员等级卡入参（@FlexibleBody；仅 grade_info 被读取；全量替换语义）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = VipGradeSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "grade-array",
															summary = "对象数组（保留等级 1 + 新建年度会员）",
															value =
																	"{\"grade_info\":[{\"vip_grade_id\":1,\"grade_name\":\"月度会员\","
																			+ "\"lv_type\":\"vip\",\"is_disabled\":false,"
																			+ "\"price_list\":[{\"price\":100,\"days\":30}],"
																			+ "\"privileges\":{\"discount\":10},\"voucher_package\":[1]},"
																			+ "{\"grade_name\":\"年度会员\","
																			+ "\"price_list\":[{\"price\":900,\"days\":365}]}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：成功 → 标准 ApiResult data={status:true}；"
								+ "grade_info 校验失败 → {data:{message:\"grade_info 无效\"/\"grade_info 格式无效\",status_code:422}}；"
								+ "业务失败 → {data:{message:\"该等级下仍有会员，无法删除\"/\"要更新的等级不存在\"/\"等级保存失败\",status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													VipGradeSaveSuccessEnvelopeDoc.class,
													VipGradeSaveValidationFailDoc.class,
													VipGradeSaveBizFailEnvelopeDoc.class,
													VipGradeSaveActivatedFailEnvelopeDoc.class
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
											name = "biz-has-members",
											summary = "待删除等级仍有会员（包装 422）",
											value = "{\"data\":{\"message\":\"该等级下仍有会员，无法删除\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-update-missing",
											summary = "要更新的等级不存在（包装 422）",
											value = "{\"data\":{\"message\":\"要更新的等级不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【membercard.vipgrade.add】\","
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
	@Activated(routeAlias = "membercard.vipgrade.add")
	@PutMapping(value = "/membercard/vipgrade", name = "保存付费会员等级卡")
	@SuppressWarnings("unused")
	public ResponseEntity<ApiResult<Map<String, Object>>> addDataVipGrade(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body,
			@Parameter(description = "已声明但被忽略的 query 参数（@Deprecated，不影响任何逻辑）", schema = @Schema(type = "string"))
			@Deprecated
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
		List<Map<String, Object>> gradeInfoList =
				VipGradeGradeInfoParser.parseGradeInfoList(merged.get("grade_info"), objectMapper);
		vipGradeCreateService.createVipGrades(companyId, gradeInfoList);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "获取付费会员等级卡列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "**入参仅 is_disabled**（query；**仅字面 \"false\" 时过滤未禁用行**，其他值/缺省 → 全部行）。"
							+ "分页固定第 1 页、每页 100 条、created 升序（无分页参数）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:[行数组]}**（data 直接为数组；无数据时空数组）；"
							+ "行 = 基础 15 键 + voucher_package（vip_grade 触发且 row_status=1 券包摘要 5 键）；"
							+ "price_list/privileges JSON 列解析（null/空白/非法 → null）；external_id null → 空串。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；@Activated(membercard.vipgrade.list) 失败经 GlobalExceptionHandler 类级 Dingo(resource=DINGO)"
							+ " 包装为 HTTP 200 {data:{message,status_code:500,code}}（400002/42014/400500，后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "副作用：无（只读；GET 不触发类级 @ShopLog 写日志）。",
			operationId = "membercard.vipgrade.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data=[行数组]（无数据时空数组）；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													VipGradeListSuccessEnvelopeDoc.class,
													VipGradeListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（行字段节选，完整字段见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"vip_grade_id\":1,\"company_id\":38,"
															+ "\"grade_name\":\"月度会员\",\"lv_type\":\"vip\",\"default_grade\":false,"
															+ "\"is_disabled\":false,\"background_pic_url\":null,\"description\":null,"
															+ "\"price_list\":[{\"price\":100,\"days\":30}],\"privileges\":null,"
															+ "\"created\":1780848000,\"updated\":1780848000,\"guide_title\":null,"
															+ "\"is_default\":false,\"external_id\":\"\","
															+ "\"voucher_package\":[{\"package_id\":1,\"title\":\"会员券包\","
															+ "\"package_describe\":\"开通即送\",\"limit_count\":1,\"get_num\":0}]}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【membercard.vipgrade.list】\","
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
	@Activated(routeAlias = "membercard.vipgrade.list")
	@GetMapping(value = "/membercard/vipgrade", name = "获取付费会员等级卡列表")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> listDataVipGrade(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "禁用过滤（仅字面 \"false\" 时仅返回未禁用行；其他值/缺省 → 全部行）", example = "false",
					schema = @Schema(type = "string"))
			@RequestParam(name = "is_disabled", required = false) String isDisabled) {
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
		boolean filterOnlyNonDisabled = isDisabled != null && "false".equals(isDisabled);
		List<Map<String, Object>> list = vipGradeListQueryService.listDataVipGrade(companyId, filterOnlyNonDisabled);
		return ResponseEntity.ok(ApiResult.ok(list));
	}

	@Operation(
			summary = "获取会员卡购买记录",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "入参：page（缺省 1）/pageSize（缺省 100）宽松标量解析（空白 → 0；double 取整；否则前导数字钳制 int 范围；**无 <1 归一**，"
							+ "page=0/负数 → 负 offset 可致 SQL 错误 → 真实 500；pageSize=0 → 空页但 total_count 仍计数）；"
							+ "user_id 非空但非 Long → BadRequest「user_id 无效」经全局 Dingo(DINGO_422) 包装 HTTP 200 {data:{message,status_code:422}}（无 errors 键）。"
							+ "**x-datapass-block**（query/form → URI 模板变量 → request 属性 → 0；不读 HTTP 头）：解析值回显 data.datapass_block；"
							+ "truthy（非 0/非 false/非空）时 list 行 mobile 脱敏（前 3 位+******+第 10 位起）；方法级 @DataPass 授权通过时写审计日志。"
							+ "过滤：company_id + order_status=DONE + user_id（可选）；created DESC。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{total_count,list,datapass_block}}**；行 21 固定键，"
							+ "mobile 解密明文（失败回退原值），card_type JSON 列解析（null/空白/非法 → null）。"
							+ "@Activated(vipgrade.order.list) 失败 → 包装 500 + 业务码 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "副作用：只读；datapass 授权通过时写审计日志；GET 不触发类级 @ShopLog 写日志。",
			operationId = "vipgrade.order.list",
			parameters =
					@Parameter(
							in = ParameterIn.QUERY,
							name = "x-datapass-block",
							description =
									"脱敏开关（query/form → URI 模板变量 → request 属性 → 0；truthy 时 mobile 脱敏；解析值回显 data.datapass_block）",
							schema = @Schema(type = "string")))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={total_count,list,datapass_block}；"
								+ "user_id 非法 → {data:{message:\"user_id 无效\",status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													VipGradeOrderListSuccessEnvelopeDoc.class,
													VipGradeOrderListValidationFailDoc.class,
													VipGradeOrderListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（行字段节选，完整字段见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"order_id\":1,\"vip_grade_id\":1,\"lv_type\":\"vip\",\"company_id\":38,"
															+ "\"user_id\":10,\"mobile\":\"13800000000\",\"title\":\"月度会员\",\"price\":100,"
															+ "\"card_type\":null,\"discount\":0,\"shop_id\":0,\"distributor_id\":0,"
															+ "\"source_id\":null,\"source_type\":\"sale\",\"monitor_id\":null,"
															+ "\"order_status\":\"DONE\",\"created\":1780848000,\"updated\":1780848000,"
															+ "\"fee_type\":\"CNY\",\"fee_rate\":1.0,\"fee_symbol\":\"￥\"}],\"datapass_block\":0}}"),
									@ExampleObject(
											name = "success-masked",
											summary = "x-datapass-block=1（mobile 脱敏，解析值回显）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"order_id\":1,\"mobile\":\"138******00\",\"order_status\":\"DONE\"}],"
															+ "\"datapass_block\":\"1\"}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无数据（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[],\"datapass_block\":0}}"),
									@ExampleObject(
											name = "validation-user-id",
											summary = "user_id 非 Long（包装 422，无 errors）",
											value = "{\"data\":{\"message\":\"user_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【vipgrade.order.list】\","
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
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；含 page/pageSize 传 0/负数导致的负 offset SQL 错误。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DataPass
	@Activated(routeAlias = "vipgrade.order.list")
	@GetMapping(value = "/vipgrade/order", name = "获取会员卡购买记录")
	public ResponseEntity<ApiResult<Map<String, Object>>> listDataVipGradeOrder(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（宽松标量解析；缺省 1，空白 → 0；无 <1 归一，0/负数可致负 offset SQL 错误 → 真实 500）",
					example = "1", schema = @Schema(type = "string"))
			@RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(description = "每页条数（宽松标量解析；缺省 100，空白 → 0；0 → 空页但 total_count 仍计数；负数可致 SQL 错误）",
					example = "100", schema = @Schema(type = "string"))
			@RequestParam(value = "pageSize", required = false) String pageSizeRaw,
			@Parameter(description = "会员用户 ID 过滤（非空但非 Long → 包装 422「user_id 无效」）", example = "10",
					schema = @Schema(type = "string"))
			@RequestParam(value = "user_id", required = false) String userIdRaw) {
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
		int pageNum = parsePageScalarLoose(pageRaw, 1);
		int pageSizeNum = parsePageScalarLoose(pageSizeRaw, 100);
		Long userIdFilter = null;
		if (StringUtils.hasText(userIdRaw)) {
			try {
				userIdFilter = Long.parseLong(userIdRaw.trim());
			} catch (NumberFormatException e) {
				throw new BadRequestException("user_id 无效");
			}
		}
		Map<String, Object> result = new LinkedHashMap<>(
				vipGradeOrderListQueryService.listDoneOrders(companyId, userIdFilter, pageNum, pageSizeNum));
		Object datapassBlock = VipGradeOrderDatapassSupport.resolveXDatapassBlock(request);
		result.put("datapass_block", datapassBlock);
		if (VipGradeOrderDatapassSupport.isTruthyForMasking(datapassBlock)) {
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> rows = (List<Map<String, Object>>) result.get("list");
			if (rows != null && !rows.isEmpty()) {
				for (Map<String, Object> row : rows) {
					Object m = row.get("mobile");
					if (m != null) {
						row.put("mobile", DataMasking.maskMobile(m.toString()));
					}
				}
			}
		}
		return ResponseEntity.ok(ApiResult.ok(result));
	}

	private static int parsePageScalarLoose(String raw, int defaultWhenParamAbsent) {
		if (raw == null) {
			return defaultWhenParamAbsent;
		}
		String s = raw.trim();
		if (s.isEmpty()) {
			return 0;
		}
		try {
			double d = Double.parseDouble(s);
			if (!Double.isFinite(d)) {
				return 0;
			}
			return (int) d;
		} catch (NumberFormatException e) {
			long v = LeadingNumberParser.parseAsLong(s);
			if (v > Integer.MAX_VALUE) {
				return Integer.MAX_VALUE;
			}
			if (v < Integer.MIN_VALUE) {
				return Integer.MIN_VALUE;
			}
			return (int) v;
		}
	}

	@Operation(
			summary = "获取指定用户所有的付费会员等级到期时间",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "**入参仅 user_id**（query；null/空白 → 关系条件 user_id IS NULL；纯非负数字串 → Long（溢出按 0）；其他值 → 0）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{is_open,list}}**：is_open=是否存在未禁用等级（无 → false 且 list=[]）；"
							+ "list 为未禁用等级行（第 1 页 100 条、created 升序，17 键）附 end_time（有效关系 end_date 的 yyyy-MM-dd Asia/Shanghai，无匹配 → 空串）"
							+ "与 is_had_vip；有效关系按 user_id（或 IS NULL）+ CAST(end_date AS UNSIGNED)>now、id DESC、第 1 页 100 条，按 lv_type 匹配。"
							+ "本方法无 BadRequest/Resource 路径（无 422 形态）；@Activated(vipgrade.use.list) 失败经 GlobalExceptionHandler 类级 Dingo(resource=DINGO)"
							+ " 包装为 HTTP 200 {data:{message,status_code:500,code}}（400002/42014/400500，后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "副作用：无（只读；GET 不触发类级 @ShopLog 写日志）。",
			operationId = "vipgrade.use.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 双形态：成功 → 标准 ApiResult data={is_open,list}（无未禁用等级 → is_open=false、list=[]）；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													VipGradeUseListSuccessEnvelopeDoc.class,
													VipGradeUseListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（行字段节选，完整字段见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":true,\"list\":[{"
															+ "\"vip_grade_id\":1,\"company_id\":38,\"grade_name\":\"月度会员\","
															+ "\"lv_type\":\"vip\",\"default_grade\":false,\"is_disabled\":false,"
															+ "\"background_pic_url\":null,\"description\":null,"
															+ "\"price_list\":[{\"price\":100,\"days\":30}],\"privileges\":null,"
															+ "\"created\":1780848000,\"updated\":1780848000,\"guide_title\":null,"
															+ "\"is_default\":false,\"external_id\":\"\","
															+ "\"end_time\":\"2026-07-09\",\"is_had_vip\":true}]}}"),
									@ExampleObject(
											name = "success-no-open",
											summary = "无未禁用等级（is_open=false，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"is_open\":false,\"list\":[]}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【vipgrade.use.list】\","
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
	@Activated(routeAlias = "vipgrade.use.list")
	@GetMapping(value = "/vipgrades/uselist", name = "获取指定用户所有的付费会员等级到期时间")
	public ResponseEntity<ApiResult<Map<String, Object>>> getAllUserVipGrade(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "会员用户 ID（null/空白 → 关系 user_id IS NULL；纯非负数字串 → Long（溢出按 0）；其他值 → 0）",
					example = "10", schema = @Schema(type = "string"))
			@RequestParam(name = "user_id", required = false) String userIdRaw) {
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
		Long userId = parseUserIdForUseList(userIdRaw);
		Map<String, Object> data = vipGradeUserUseListService.buildUseList(companyId, userId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	/**
	 * uselist 查询参数：空白为 null（关系条件 IS NULL）；纯非负数字串为 Long；否则为 0L。
	 */
	private static Long parseUserIdForUseList(String userIdRaw) {
		if (userIdRaw == null) {
			return null;
		}
		String t = userIdRaw.trim();
		if (t.isEmpty()) {
			return null;
		}
		if (t.matches("^[0-9]+$")) {
			try {
				return Long.parseLong(t);
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		return 0L;
	}

	@Operation(
			summary = "主动延期付费会员",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回。"
							+ "**仅读取 user_id/mobile/vipGradeAddDay 三键**：user_id 必填（null/非 Long → BadRequest「user_id 无效」）；mobile 可选（null → 空串，非空 trim 加密存订单）；"
							+ "vipGradeAddDay 必填（null/空白/非法 JSON/非数组对象 → BadRequest「vipGradeAddDay 格式错误」；字符串原样、其他类型 JSON 序列化）。"
							+ "**vipGradeAddDay 形态**：JSON 数组 → 逐对象元素；JSON 对象 → 键名任意、逐对象值；每行 {day, vip_grade_id}——"
							+ "day ≤0/缺失/非法 → 静默跳过该行；vip_grade_id 超 int → BadRequest「vip_grade_id 超出允许范围」；等级查无 → Resource「没有该会员卡」；已禁用 →「会员卡已禁用」。"
							+ "**BadRequest/Resource 均经 GlobalExceptionHandler 类级 Dingo（badRequest=DINGO_422/resource=DINGO）包装为 HTTP 200"
							+ " {data:{message,status_code:422}}（无 errors 键；本控制器不在专属 Advice 范围）**；"
							+ "@Activated(vipgrade.use.active.delay) 失败 → 包装 500 + 业务码 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（逐行，无事务注解）：插入 vip_grade_order（price=0、DONE、source_type=admin、card_type={day,desc:\"后台手动赠送N天\",name:\"custom\",price:0}）；"
							+ "应用会员付费等级关系；Redis Set MemberCard:{companyId}:{vip_type}:{yyyyMMdd(Asia/Shanghai)} 加入 userId；类级 @ShopLog 写操作员日志。",
			operationId = "vipgrade.use.active.delay",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "主动延期付费会员入参（@FlexibleBody；仅 user_id/mobile/vipGradeAddDay 被读取）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = VipGradeActiveDelayBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "delay-array",
														summary = "数组形态（等级 1 延期 30 天）",
														value =
																"{\"user_id\":10,\"mobile\":\"13800000000\","
																		+ "\"vipGradeAddDay\":[{\"vip_grade_id\":1,\"day\":30}]}"),
												@ExampleObject(
														name = "delay-object",
														summary = "对象形态（键名任意，逐对象值处理）",
														value =
																"{\"user_id\":10,\"vipGradeAddDay\":{\"1\":{\"vip_grade_id\":1,\"day\":30}}}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：成功 → 标准 ApiResult data={status:true}；"
								+ "参数校验失败 → {data:{message:\"user_id 无效\"/\"vipGradeAddDay 格式错误\"/\"vip_grade_id 超出允许范围\",status_code:422}}；"
								+ "业务失败 → {data:{message:\"没有该会员卡\"/\"会员卡已禁用\",status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													VipGradeActiveDelaySuccessEnvelopeDoc.class,
													VipGradeActiveDelayValidationFailDoc.class,
													VipGradeActiveDelayBizFailEnvelopeDoc.class,
													VipGradeActiveDelayActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "延期成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "validation-user-id",
											summary = "user_id 缺失/非 Long（包装 422，无 errors）",
											value = "{\"data\":{\"message\":\"user_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "validation-format",
											summary = "vipGradeAddDay 非法（包装 422）",
											value = "{\"data\":{\"message\":\"vipGradeAddDay 格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-no-card",
											summary = "等级查无（包装 422）",
											value = "{\"data\":{\"message\":\"没有该会员卡\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-disabled",
											summary = "会员卡已禁用（包装 422）",
											value = "{\"data\":{\"message\":\"会员卡已禁用\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【vipgrade.use.active.delay】\","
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
	@Activated(routeAlias = "vipgrade.use.active.delay")
	@PutMapping(value = "/vipgrades/active_delay", name = "主动延期付费会员")
	public ResponseEntity<ApiResult<Map<String, Object>>> receiveMemberCard(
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
		long userId = parseUserId(merged.get("user_id"));
		String mobileRaw = merged.get("mobile") != null ? merged.get("mobile").toString() : "";
		String vipGradeAddDayJson = stringifyVipGradeAddDay(merged.get("vipGradeAddDay"));
		vipGradeOrderReceiveService.receiveMemberCard(companyId, userId, mobileRaw, vipGradeAddDayJson);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private long parseUserId(Object userIdRaw) {
		if (userIdRaw == null) {
			throw new BadRequestException("user_id 无效");
		}
		if (userIdRaw instanceof Number) {
			return ((Number) userIdRaw).longValue();
		}
		if (userIdRaw instanceof String s) {
			try {
				return Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new BadRequestException("user_id 无效");
			}
		}
		try {
			return Long.parseLong(userIdRaw.toString().trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("user_id 无效");
		}
	}

	private String stringifyVipGradeAddDay(Object raw) {
		if (raw == null) {
			return "";
		}
		if (raw instanceof String s) {
			return s;
		}
		try {
			return objectMapper.writeValueAsString(raw);
		} catch (JsonProcessingException e) {
			throw new BadRequestException("vipGradeAddDay 格式错误");
		}
	}

	@Operation(
			summary = "批量主动延期付费会员",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回。"
							+ "**读取 vip_grade_id/add_day/filter/users**：vip_grade_id 必填（null/非 Long → BadRequest「vip_grade_id 无效」）；"
							+ "add_day 必填正整数（null/非整数/≤0 →「延期天数无效」）；等级查无 → Resource「无效会员卡等级」。"
							+ "**filter 分支**：expired → 按等级 lv_type（null→vip）统计过期会员（vip_grade_rel_user.end_date<now）：≤50 同步延期（取前 100 条），"
							+ ">50 派发 job:193:KaquanBundle\\Jobs\\batchReceiveMemberCard 异步任务（单事务全量分页延期），接口立即成功；"
							+ "users → users 数组/JSON 数组串逐行 {user_id 必填, mobile 可选}（行 user_id 缺失/非法 → BadRequest「users 格式错误」；非数组 JSON → 静默无操作）；"
							+ "其他 filter 值/缺省 → 无操作仍成功。"
							+ "**BadRequest/Resource 均经 GlobalExceptionHandler 类级 Dingo（badRequest=DINGO_422/resource=DINGO）包装为 HTTP 200"
							+ " {data:{message,status_code:422}}（无 errors 键；本控制器不在专属 Advice 范围）**；"
							+ "@Activated(vipgrade.use.batch.active.delay) 失败 → 包装 500 + 业务码 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**（含无操作与异步入队情形）。"
							+ "副作用：同步分支事务内逐用户插入 vip_grade_order（price=0、DONE、source_type=admin）+ 会员等级关系 + Redis Set MemberCard 键；"
							+ "逐用户延期时等级查无/禁用 → Resource「没有该会员卡」/「会员卡已禁用」（事务回滚）；类级 @ShopLog 写操作员日志。",
			operationId = "vipgrade.use.batch.active.delay",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "批量主动延期付费会员入参（@FlexibleBody；读取 vip_grade_id/add_day/filter/users）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = VipGradeBatchActiveDelayBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "delay-users",
														summary = "指定会员列表延期",
														value =
																"{\"vip_grade_id\":1,\"add_day\":30,\"filter\":\"users\","
																		+ "\"users\":[{\"user_id\":10,\"mobile\":\"13800000000\"}]}"),
												@ExampleObject(
														name = "delay-expired",
														summary = "过期会员批量延期（>50 转异步）",
														value = "{\"vip_grade_id\":1,\"add_day\":30,\"filter\":\"expired\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：成功 → 标准 ApiResult data={status:true}（含无操作/异步入队）；"
								+ "参数校验失败 → {data:{message:\"vip_grade_id 无效\"/\"延期天数无效\"/\"users 格式错误\",status_code:422}}；"
								+ "业务失败 → {data:{message:\"无效会员卡等级\"/\"没有该会员卡\"/\"会员卡已禁用\",status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													VipGradeBatchActiveDelaySuccessEnvelopeDoc.class,
													VipGradeBatchActiveDelayValidationFailDoc.class,
													VipGradeBatchActiveDelayBizFailEnvelopeDoc.class,
													VipGradeBatchActiveDelayActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "批量延期成功（含无操作/异步入队）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "validation-grade",
											summary = "vip_grade_id 缺失/非 Long（包装 422，无 errors）",
											value = "{\"data\":{\"message\":\"vip_grade_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "validation-day",
											summary = "add_day 非法（包装 422）",
											value = "{\"data\":{\"message\":\"延期天数无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "validation-users",
											summary = "users 行 user_id 非法（包装 422）",
											value = "{\"data\":{\"message\":\"users 格式错误\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-invalid-grade",
											summary = "等级查无（包装 422）",
											value = "{\"data\":{\"message\":\"无效会员卡等级\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-disabled",
											summary = "逐用户延期时会员卡已禁用（包装 422，事务回滚）",
											value = "{\"data\":{\"message\":\"会员卡已禁用\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【vipgrade.use.batch.active.delay】\","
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
	@Activated(routeAlias = "vipgrade.use.batch.active.delay")
	@PutMapping(value = "/vipgrades/batch_active_delay", name = "批量主动延期付费会员")
	public ResponseEntity<ApiResult<Map<String, Object>>> batchReceiveMemberCard(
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
		long vipGradeId = parseVipGradeId(merged.get("vip_grade_id"));
		int addDay = parseAddDay(merged.get("add_day"));
		String filter = merged.get("filter") == null ? "" : merged.get("filter").toString();
		String usersJson = null;
		if ("users".equals(filter)) {
			Object usersRaw = merged.get("users");
			if (usersRaw != null) {
				if (usersRaw instanceof String s) {
					usersJson = s;
				} else {
					try {
						usersJson = objectMapper.writeValueAsString(usersRaw);
					} catch (JsonProcessingException e) {
						throw new BadRequestException("users 格式错误");
					}
				}
			}
		}
		vipGradeBatchActiveDelayService.processBatchActiveDelay(companyId, vipGradeId, addDay, filter, usersJson);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	private long parseVipGradeId(Object raw) {
		if (raw == null) {
			throw new BadRequestException("vip_grade_id 无效");
		}
		if (raw instanceof Number) {
			return ((Number) raw).longValue();
		}
		if (raw instanceof String s) {
			try {
				return Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new BadRequestException("vip_grade_id 无效");
			}
		}
		try {
			return Long.parseLong(raw.toString().trim());
		} catch (NumberFormatException e) {
			throw new BadRequestException("vip_grade_id 无效");
		}
	}

	private int parseAddDay(Object raw) {
		if (raw == null) {
			throw new BadRequestException("延期天数无效");
		}
		int day;
		if (raw instanceof Number n) {
			day = n.intValue();
		} else {
			try {
				day = Integer.parseInt(raw.toString().trim());
			} catch (NumberFormatException e) {
				throw new BadRequestException("延期天数无效");
			}
		}
		if (day <= 0) {
			throw new BadRequestException("延期天数无效");
		}
		return day;
	}
}
