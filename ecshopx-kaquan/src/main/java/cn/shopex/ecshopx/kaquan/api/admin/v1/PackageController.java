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
import cn.shopex.ecshopx.common.annotation.DataPass;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import cn.shopex.ecshopx.kaquan.service.cardpackage.CardPackageCreateService;
import cn.shopex.ecshopx.kaquan.service.cardpackage.CardPackageDetailQueryService;
import cn.shopex.ecshopx.kaquan.service.cardpackage.CardPackageEditService;
import cn.shopex.ecshopx.kaquan.service.cardpackage.CardPackageGradeLimitCheckService;
import cn.shopex.ecshopx.kaquan.service.cardpackage.CardPackageListQueryService;
import cn.shopex.ecshopx.kaquan.service.cardpackage.PackageReceivesLogQueryService;
import cn.shopex.ecshopx.kaquan.service.discount.DiscountCardCreateRequestMergeService;
import cn.shopex.ecshopx.kaquan.service.discount.KaquanDiscountCardMessages;
import cn.shopex.ecshopx.kaquan.web.VipGradeOrderDatapassSupport;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageCheckGradeLimitActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageCheckGradeLimitBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageCheckGradeLimitBodyDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageCheckGradeLimitSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageCheckGradeLimitValidationFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageCreateActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageCreateBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageCreateBodyDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageCreateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageCreateValidationFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageDeleteActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageDeleteBodyDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageDeleteValidationFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageDetailsActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageDetailsBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageDetailsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageDetailsValidationFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageEditActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageEditBizFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageEditBodyDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageEditSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageEditValidationFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageListActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageListValidationFailDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageReceivesLogActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageReceivesLogSuccessEnvelopeDoc;
import cn.shopex.ecshopx.kaquan.api.admin.v1.doc.PackageReceivesLogValidationFailDoc;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@Tag(name = "管理端-卡券包", description = "卡券包创建/编辑/删除/列表/详情/领取记录（kaquan card package）")
@RestController("kaquanPackageAdminV1")
@RequestMapping("/api/v1")
public class PackageController {

	private final DiscountCardCreateRequestMergeService discountCardCreateRequestMergeService;
	private final CardPackageCreateService cardPackageCreateService;
	private final CardPackageEditService cardPackageEditService;
	private final CardPackageGradeLimitCheckService cardPackageGradeLimitCheckService;
	private final CardPackageDetailQueryService cardPackageDetailQueryService;
	private final CardPackageListQueryService cardPackageListQueryService;
	private final PackageReceivesLogQueryService packageReceivesLogQueryService;

	public PackageController(DiscountCardCreateRequestMergeService discountCardCreateRequestMergeService,
			CardPackageCreateService cardPackageCreateService, CardPackageEditService cardPackageEditService,
			CardPackageGradeLimitCheckService cardPackageGradeLimitCheckService,
			CardPackageDetailQueryService cardPackageDetailQueryService,
			CardPackageListQueryService cardPackageListQueryService,
			PackageReceivesLogQueryService packageReceivesLogQueryService) {
		this.discountCardCreateRequestMergeService = discountCardCreateRequestMergeService;
		this.cardPackageCreateService = cardPackageCreateService;
		this.cardPackageEditService = cardPackageEditService;
		this.cardPackageGradeLimitCheckService = cardPackageGradeLimitCheckService;
		this.cardPackageDetailQueryService = cardPackageDetailQueryService;
		this.cardPackageListQueryService = cardPackageListQueryService;
		this.packageReceivesLogQueryService = packageReceivesLogQueryService;
	}

	@Operation(
			summary = "获取卡券包列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "入参：page 必填正整数（null/空白/非 Long/＜1 → BadRequest「查询页码必填」）；"
							+ "page_size 必填正整数（否则「每页条数必填且必须大于0」）；pageSize 兼容别名：trim 后可解析为 >0 Long 时优先于 page_size；"
							+ "title 可选（trim 后非空时模糊匹配，源码 like(\"%\"+t+\"%\") 经 MP 再包一层 %，效果仍为包含匹配）；"
							+ "country_code 可选（空/blank → zh-CN；语言分表覆盖行 title/package_describe，仅非空值）。"
							+ "过滤：company_id + row_status=1 + title 模糊；created DESC 分页；total_count=0 时不执行分页查询。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{total_count,list}}**；行固定 5 键"
							+ " package_id/title/package_describe/limit_count/get_num（数值 null → 0，字符串 null → 空串）。"
							+ "**BadRequest 经 GlobalExceptionHandler 类级 Dingo（badRequest=DINGO_422）包装为 HTTP 200"
							+ " {data:{message,status_code:422}}（无 errors 键；本控制器不在专属 Advice 范围）**；"
							+ "@Activated(voucher.package.list) 失败 → 包装 500 + 业务码 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "副作用：无（只读；GET 不触发类级 @ShopLog 写日志）。",
			operationId = "voucher.package.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={total_count,list}（行 5 键）；"
								+ "入参校验失败 → {data:{message:\"查询页码必填\"|\"每页条数必填且必须大于0\",status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PackageListSuccessEnvelopeDoc.class,
													PackageListValidationFailDoc.class,
													PackageListActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"package_id\":1,"
															+ "\"title\":\"新人券包\",\"package_describe\":\"注册即送\",\"limit_count\":1,"
															+ "\"get_num\":0}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无符合条件券包（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "validation-missing-page",
											summary = "page 缺失/非正整数（包装 422，无 errors）",
											value = "{\"data\":{\"message\":\"查询页码必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "validation-missing-page-size",
											summary = "page_size 缺失/非正整数且无有效 pageSize（包装 422）",
											value = "{\"data\":{\"message\":\"每页条数必填且必须大于0\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【voucher.package.list】\","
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
	@Activated(routeAlias = "voucher.package.list")
	@GetMapping(value = "/voucher/package/list", name = "获取卡券包列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "页码（必填；正整数串；null/空白/非 Long/＜1 → 包装 422「查询页码必填」）",
					required = true, example = "1", schema = @Schema(type = "string"))
			@RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(description = "每页条数（必填正整数串，除非 pageSize 兼容值有效；否则包装 422「每页条数必填且必须大于0」）",
					required = true, example = "10", schema = @Schema(type = "string"))
			@RequestParam(value = "page_size", required = false) String pageSizeRaw,
			@Parameter(description = "每页条数兼容别名（可选；trim 后可解析为 >0 Long 时优先于 page_size，否则忽略回退 page_size）",
					example = "10", schema = @Schema(type = "string"))
			@RequestParam(value = "pageSize", required = false) String pageSizeCompatRaw,
			@Parameter(description = "券包标题模糊筛选（可选；trim 后非空时包含匹配）",
					example = "新人", schema = @Schema(type = "string"))
			@RequestParam(value = "title", required = false) String title,
			@Parameter(description = "多语言 locale（可选；空/blank → zh-CN；语言分表覆盖行 title/package_describe）",
					example = "zh-CN", schema = @Schema(type = "string"))
			@RequestParam(value = "country_code", required = false) String countryCode) {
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
		String effectivePageSizeRaw = resolveEffectivePageSizeRaw(pageSizeRaw, pageSizeCompatRaw);
		long page = parseRequiredPositiveLong(pageRaw, KaquanDiscountCardMessages.PAGE_REQUIRED);
		long pageSize = parseRequiredPositiveLong(effectivePageSizeRaw, KaquanDiscountCardMessages.PAGE_SIZE_REQUIRED);
		Map<String, Object> data = cardPackageListQueryService.getList(companyId, page, pageSize, title, countryCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取卡券包详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "入参：package_id 必填 ≥1 Long（null/空白/非 Long/＜1 → BadRequest「卡券包ID必填」）；country_code 可选（多语言覆盖 locale）。"
							+ "包查无（row_status=1）→ Resource「未找到该卡券包信息」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{package_id,company_id,title,package_describe,limit_count,get_num,discount_cards}}**；"
							+ "discount_cards 行 = snake_case 基础 72 键 + get_num/takeEffect/give_num/begin_day_type(条件)；"
							+ "begin_date/end_date 格式化 yyyy-MM-dd HH:mm:ss、begin_time/end_time epoch 字符串；FIX_TERM/LONG 先重写 begin/end_date；"
							+ "grade_ids/vip_grade_ids 空 → 空串；kq_status/receive/card_type/date_type 字符串化；**send_end_time 回显 send_begin_time 值（源码如此）**；"
							+ "title/description 多语言覆盖；无券时 discount_cards=[]。"
							+ "**BadRequest/Resource 均经 GlobalExceptionHandler 类级 Dingo（badRequest=DINGO_422/resource=DINGO）包装为 HTTP 200"
							+ " {data:{message,status_code:422}}（无 errors 键；本控制器不在专属 Advice 范围）**；"
							+ "@Activated(voucher.package.details) 失败 → 包装 500 + 业务码 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "副作用：无（只读；GET 不触发类级 @ShopLog 写日志）。",
			operationId = "voucher.package.details")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：成功 → 标准 ApiResult data=券包详情 7 键；"
								+ "package_id 校验失败 → {data:{message:\"卡券包ID必填\",status_code:422}}；"
								+ "包查无 → {data:{message:\"未找到该卡券包信息\",status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PackageDetailsSuccessEnvelopeDoc.class,
													PackageDetailsValidationFailDoc.class,
													PackageDetailsBizFailEnvelopeDoc.class,
													PackageDetailsActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（discount_cards 行字段节选，完整字段见 schema）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"package_id\":1,\"company_id\":38,"
															+ "\"title\":\"新人券包\",\"package_describe\":\"注册即送\",\"limit_count\":1,"
															+ "\"get_num\":0,\"discount_cards\":[{\"give_num\":1,\"takeEffect\":\"\","
															+ "\"card_id\":1,\"title\":\"满减券\",\"card_type\":\"cash\","
															+ "\"date_type\":\"DATE_TYPE_FIX_TIME_RANGE\",\"description\":\"满100减10\","
															+ "\"begin_date\":\"2026-06-08 00:00:00\",\"end_date\":\"2026-07-09 00:00:00\","
															+ "\"begin_time\":\"1780848000\",\"end_time\":\"1783526400\",\"fixed_term\":0,"
															+ "\"quantity\":100,\"receive\":\"1\",\"kq_status\":\"0\",\"grade_ids\":\"\","
															+ "\"vip_grade_ids\":\"\",\"get_limit\":1,\"discount\":0,\"least_cost\":10000,"
															+ "\"reduce_cost\":1000,\"get_num\":10,\"send_begin_time\":0,\"send_end_time\":0}]}}"),
									@ExampleObject(
											name = "success-empty-cards",
											summary = "包内无券（discount_cards=[]）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"package_id\":1,\"company_id\":38,"
															+ "\"title\":\"新人券包\",\"package_describe\":\"\",\"limit_count\":1,"
															+ "\"get_num\":0,\"discount_cards\":[]}}"),
									@ExampleObject(
											name = "validation-missing",
											summary = "package_id 缺失/非法（包装 422，无 errors）",
											value = "{\"data\":{\"message\":\"卡券包ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-not-found",
											summary = "包查无（包装 422）",
											value = "{\"data\":{\"message\":\"未找到该卡券包信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【voucher.package.details】\","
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
	@Activated(routeAlias = "voucher.package.details")
	@GetMapping(value = "/voucher/package/details", name = "获取卡券包详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDetails(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "卡券包 ID（必填；≥1 整数串；null/空白/非 Long/＜1 → 包装 422「卡券包ID必填」）",
					required = true, example = "1", schema = @Schema(type = "string"))
			@RequestParam(value = "package_id", required = false) String packageIdRaw,
			@Parameter(description = "多语言 locale（可选；覆盖券包 title/package_describe 与券 title/description）",
					example = "zh-CN", schema = @Schema(type = "string"))
			@RequestParam(value = "country_code", required = false) String countryCode) {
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
		long packageId = parsePackageIdForDetails(packageIdRaw);
		Map<String, Object> data = cardPackageDetailQueryService.getDetails(companyId, packageId, countryCode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parsePackageIdForDetails(String packageIdRaw) {
		if (packageIdRaw == null || packageIdRaw.isBlank()) {
			throw new BadRequestException(KaquanDiscountCardMessages.PACKAGE_ID_REQUIRED);
		}
		try {
			long v = Long.parseLong(packageIdRaw.trim());
			if (v < 1L) {
				throw new BadRequestException(KaquanDiscountCardMessages.PACKAGE_ID_REQUIRED);
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException(KaquanDiscountCardMessages.PACKAGE_ID_REQUIRED);
		}
	}

	@Operation(
			summary = "校验卡券包等级限制",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：**直接读取 JSON body，不经 merge，query/form 不读取**。"
							+ "package_id_list 必填非空数组（元素数值/整数串，否则 BadRequest「卡券包ID列表必填」）；set_type 必填 grade/vip_grade（否则「卡券包ID必填」）；"
							+ "grade_id 必填 ≥1 Long（否则「等级ID必填」）。"
							+ "逐包校验：包查无（row_status=1）→ Resource「未找到该卡券包信息」；包内券 grade_ids（set_type=grade）/vip_grade_ids（vip_grade）CSV"
							+ "（null/空串/\"0\" 视为不限）含 ≠grade_id 的值 → 冲突行 {package_title,title,grade_id(字符串),grade_name}，按 包标题_cardId 去重；"
							+ "grade_name 取对应等级表名称（查无 → 空串）。"
							+ "**BadRequest/Resource 均经 GlobalExceptionHandler 类级 Dingo（badRequest=DINGO_422/resource=DINGO）包装为 HTTP 200"
							+ " {data:{message,status_code:422}}（无 errors 键；本控制器不在专属 Advice 范围）**；"
							+ "@Activated(voucher.package.check_grade_limit) 失败 → 包装 500 + 业务码 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:[冲突行数组]}**（无冲突时空数组）。"
							+ "副作用：只读校验；POST 触发类级 @ShopLog 写操作员日志。",
			operationId = "voucher.package.check_grade_limit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "校验卡券包等级限制入参（@FlexibleBody；仅 JSON body 被读取）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PackageCheckGradeLimitBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "check-grade",
														summary = "会员等级校验",
														value = "{\"package_id_list\":[1],\"set_type\":\"grade\",\"grade_id\":1}"),
												@ExampleObject(
														name = "check-vip-grade",
														summary = "付费会员等级校验",
														value = "{\"package_id_list\":[1,2],\"set_type\":\"vip_grade\",\"grade_id\":1}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：成功 → 标准 ApiResult data=[冲突行数组]（无冲突时空数组）；"
								+ "参数校验失败 → {data:{message:\"卡券包ID列表必填\"/\"卡券包ID必填\"/\"等级ID必填\",status_code:422}}；"
								+ "包查无 → {data:{message:\"未找到该卡券包信息\",status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PackageCheckGradeLimitSuccessEnvelopeDoc.class,
													PackageCheckGradeLimitValidationFailDoc.class,
													PackageCheckGradeLimitBizFailEnvelopeDoc.class,
													PackageCheckGradeLimitActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-conflict",
											summary = "存在等级限制冲突",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[{\"package_title\":\"新人券包\","
															+ "\"title\":\"满减券\",\"grade_id\":\"1\",\"grade_name\":\"普通会员\"}]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无冲突（空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "validation-list",
											summary = "package_id_list 非法（包装 422，无 errors）",
											value = "{\"data\":{\"message\":\"卡券包ID列表必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "validation-set-type",
											summary = "set_type 非法（包装 422）",
											value = "{\"data\":{\"message\":\"卡券包ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "validation-grade",
											summary = "grade_id 非法（包装 422）",
											value = "{\"data\":{\"message\":\"等级ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-not-found",
											summary = "包查无（包装 422）",
											value = "{\"data\":{\"message\":\"未找到该卡券包信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【voucher.package.check_grade_limit】\","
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
	@Activated(routeAlias = "voucher.package.check_grade_limit")
	@PostMapping(value = "/voucher/package/check_grade_limit", name = "校验卡券包等级限制")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> checkCardPackageGradeLimit(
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

		List<Long> packageIds = parsePackageIdList(body != null ? body.get("package_id_list") : null);
		String setType = parseSetType(body);
		long gradeId = parseGradeId(body);

		List<Map<String, Object>> list =
				cardPackageGradeLimitCheckService.checkGradeLimit(companyId, packageIds, setType, gradeId);
		return ResponseEntity.ok(ApiResult.ok(list));
	}

	private static List<Long> parsePackageIdList(Object raw) {
		if (!(raw instanceof List<?> list) || list.isEmpty()) {
			throw new BadRequestException(KaquanDiscountCardMessages.PACKAGE_ID_LIST_REQUIRED);
		}
		List<Long> out = new ArrayList<>(list.size());
		for (Object o : list) {
			if (o instanceof Number n) {
				out.add(n.longValue());
			} else if (o instanceof String s) {
				try {
					out.add(Long.parseLong(s.trim()));
				} catch (NumberFormatException e) {
					throw new BadRequestException(KaquanDiscountCardMessages.PACKAGE_ID_LIST_REQUIRED);
				}
			} else {
				throw new BadRequestException(KaquanDiscountCardMessages.PACKAGE_ID_LIST_REQUIRED);
			}
		}
		return out;
	}

	private static String parseSetType(Map<String, Object> body) {
		if (body == null) {
			throw new BadRequestException(KaquanDiscountCardMessages.SET_TYPE_REQUIRED);
		}
		Object st = body.get("set_type");
		if (!(st instanceof String setType) || setType.isEmpty()) {
			throw new BadRequestException(KaquanDiscountCardMessages.SET_TYPE_REQUIRED);
		}
		if (!"grade".equals(setType) && !"vip_grade".equals(setType)) {
			throw new BadRequestException(KaquanDiscountCardMessages.SET_TYPE_REQUIRED);
		}
		return setType;
	}

	private static long parseGradeId(Map<String, Object> body) {
		if (body == null) {
			throw new BadRequestException(KaquanDiscountCardMessages.GRADE_ID_REQUIRED);
		}
		Object gid = body.get("grade_id");
		long gradeId;
		if (gid instanceof Number n) {
			gradeId = n.longValue();
		} else if (gid instanceof String s) {
			try {
				gradeId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new BadRequestException(KaquanDiscountCardMessages.GRADE_ID_REQUIRED);
			}
		} else {
			throw new BadRequestException(KaquanDiscountCardMessages.GRADE_ID_REQUIRED);
		}
		if (gradeId < 1L) {
			throw new BadRequestException(KaquanDiscountCardMessages.GRADE_ID_REQUIRED);
		}
		return gradeId;
	}

	@Operation(
			summary = "卡券包领取日志",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "入参：package_id 必填 ≥1 Long（null/空白/非 Long/＜1 → BadRequest「卡券包ID必填」）；page 必填正整数（否则「查询页码必填」）；"
							+ "page_size 必填正整数（否则「每页条数必填且必须大于0」）；pageSize 兼容别名：trim 后可解析为 >0 Long 时优先于 page_size。"
							+ "**x-datapass-block**（query/form → URI 模板变量 → request 属性 → 0；不读 HTTP 头；本路由无路径变量）："
							+ "truthy（非 0/非 false/非空）时 list 行 username 脱敏（(n-1)×*+末字符，单字符原样）、mobile 脱敏（前 3 位+******+第 10 位起）；"
							+ "解析值不回显；方法级 @DataPass 授权通过时写审计日志。"
							+ "过滤：company_id + package_id + receive_status=2（成功领取），receive_time DESC 分页；"
							+ "**包不存在不报错（无 Resource 校验）→ list=[]**。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{list,count}}**；行固定 5 键 user_id/receive_type/receive_time/username/mobile；"
							+ "receive_type 翻译：template → 模板领取送优惠券包 / grade → 等级会员送优惠券包 / vip_grade → 购买会员送优惠券包 / 其他 → 未知；"
							+ "receive_time epoch 秒 → yyyy-MM-dd HH:mm:ss（null/≤0 → 空串）；username 取 MembersInfo.username（缺失 → 空串）；"
							+ "mobile 取 Members.mobile AES 解密明文（空白回退 region_mobile，再缺 → 空串）；count 为分页 total。"
							+ "**BadRequest 经 GlobalExceptionHandler 类级 Dingo（badRequest=DINGO_422）包装为 HTTP 200"
							+ " {data:{message,status_code:422}}（无 errors 键；本控制器不在专属 Advice 范围）**；"
							+ "@Activated(voucher.package.receives_log) 失败 → 包装 500 + 业务码 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "副作用：只读；datapass 授权通过时写审计日志；GET 不触发类级 @ShopLog 写日志。",
			operationId = "voucher.package.receives_log",
			parameters =
					@Parameter(
							in = ParameterIn.QUERY,
							name = "x-datapass-block",
							description =
									"脱敏开关（query/form → URI 模板变量 → request 属性 → 0；truthy 时 username/mobile 脱敏；解析值不回显）",
							schema = @Schema(type = "string")))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={list,count}（行 5 键，datapass truthy 时脱敏）；"
								+ "入参校验失败 → {data:{message:\"卡券包ID必填\"|\"查询页码必填\"|\"每页条数必填且必须大于0\",status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PackageReceivesLogSuccessEnvelopeDoc.class,
													PackageReceivesLogValidationFailDoc.class,
													PackageReceivesLogActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "查询成功（datapass falsy，明文）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"user_id\":1001,"
															+ "\"receive_type\":\"模板领取送优惠券包\",\"receive_time\":\"2026-06-08 12:00:00\","
															+ "\"username\":\"张三\",\"mobile\":\"13800138000\"}],\"count\":1}}"),
									@ExampleObject(
											name = "success-masked",
											summary = "x-datapass-block=1（username/mobile 脱敏）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"user_id\":1001,"
															+ "\"receive_type\":\"购买会员送优惠券包\",\"receive_time\":\"2026-06-08 12:00:00\","
															+ "\"username\":\"*三\",\"mobile\":\"138******00\"}],\"count\":1}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无成功领取记录或包不存在（list=[]，不报错）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"count\":0}}"),
									@ExampleObject(
											name = "validation-missing-package",
											summary = "package_id 缺失/非法（包装 422，无 errors）",
											value = "{\"data\":{\"message\":\"卡券包ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "validation-missing-page",
											summary = "page 缺失/非正整数（包装 422）",
											value = "{\"data\":{\"message\":\"查询页码必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "validation-missing-page-size",
											summary = "page_size 缺失/非正整数且无有效 pageSize（包装 422）",
											value = "{\"data\":{\"message\":\"每页条数必填且必须大于0\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【voucher.package.receives_log】\","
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
	@DataPass
	@Activated(routeAlias = "voucher.package.receives_log")
	@GetMapping(value = "/voucher/package/get_receives_log", name = "卡券包领取日志")
	public ResponseEntity<ApiResult<Map<String, Object>>> getPackageReceivesLog(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "卡券包 ID（必填；≥1 整数串；null/空白/非 Long/＜1 → 包装 422「卡券包ID必填」；包不存在 → 空列表）",
					required = true, example = "1", schema = @Schema(type = "string"))
			@RequestParam(value = "package_id", required = false) String packageIdRaw,
			@Parameter(description = "页码（必填；正整数串；null/空白/非 Long/＜1 → 包装 422「查询页码必填」）",
					required = true, example = "1", schema = @Schema(type = "string"))
			@RequestParam(value = "page", required = false) String pageRaw,
			@Parameter(description = "每页条数（必填正整数串，除非 pageSize 兼容值有效；否则包装 422「每页条数必填且必须大于0」）",
					required = true, example = "10", schema = @Schema(type = "string"))
			@RequestParam(value = "page_size", required = false) String pageSizeRaw,
			@Parameter(description = "每页条数兼容别名（可选；trim 后可解析为 >0 Long 时优先于 page_size，否则忽略回退 page_size）",
					example = "10", schema = @Schema(type = "string"))
			@RequestParam(value = "pageSize", required = false) String pageSizeCompatRaw) {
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
		long packageId = parsePackageIdForDetails(packageIdRaw);
		long page = parseRequiredPositiveLong(pageRaw, KaquanDiscountCardMessages.PAGE_REQUIRED);
		String effectivePageSizeRaw = resolveEffectivePageSizeRaw(pageSizeRaw, pageSizeCompatRaw);
		long pageSize = parseRequiredPositiveLong(effectivePageSizeRaw, KaquanDiscountCardMessages.PAGE_SIZE_REQUIRED);
		Object datapassBlock = VipGradeOrderDatapassSupport.resolveXDatapassBlock(request);
		boolean needEncode = VipGradeOrderDatapassSupport.isTruthyForMasking(datapassBlock);
		Map<String, Object> data =
				packageReceivesLogQueryService.getReceivesLog(companyId, packageId, page, pageSize, needEncode);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static String resolveEffectivePageSizeRaw(String pageSizeRaw, String pageSizeCompatRaw) {
		if (StringUtils.hasText(pageSizeCompatRaw)) {
			try {
				long v = Long.parseLong(pageSizeCompatRaw.trim());
				if (v > 0L) {
					return pageSizeCompatRaw.trim();
				}
			} catch (NumberFormatException ignored) {
			}
		}
		return pageSizeRaw;
	}

	private static long parseRequiredPositiveLong(String raw, String errorMessage) {
		if (raw == null || raw.isBlank()) {
			throw new BadRequestException(errorMessage);
		}
		try {
			long v = Long.parseLong(raw.trim());
			if (v < 1L) {
				throw new BadRequestException(errorMessage);
			}
			return v;
		} catch (NumberFormatException e) {
			throw new BadRequestException(errorMessage);
		}
	}

	@Operation(
			summary = "创建卡券包",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回。"
							+ "**读取 title/package_describe/limit_count/package_content 四键**：title 必填字符串 trim 非空 ≤10 字（否则「券包标题必填且最多10字」）；"
							+ "package_describe 字符串 ＞20 字 →「券包描述最多20字」（非字符串字符串化，null → 空串）；"
							+ "limit_count 缺省/null/0 → 1、＞int max → int max、非数值/空白 →「限领次数必需大于0」（负数原样写入）；"
							+ "package_content 必填非空数组（否则「卡券包内容必传」），＞20 项 → Resource「请选择小于20张优惠券」，元素须对象（否则「参数错误」），"
							+ "逐项 card_id/give_num 必填 Long（否则「参数错误」）；券查无 → Resource「优惠券信息不存在」；give_num＞券 get_limit（null→0）→「{券标题}发送数量不能大于领券限制」。"
							+ "**BadRequest/Resource 均经 GlobalExceptionHandler 类级 Dingo（badRequest=DINGO_422/resource=DINGO）包装为 HTTP 200"
							+ " {data:{message,status_code:422}}（无 errors 键；本控制器不在专属 Advice 范围）**；"
							+ "@Activated(voucher.package.create) 失败 → 包装 500 + 业务码 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（事务）：插入 card_package（get_num=0、row_status=1）+ 多语言切片 + 逐项插入 card_package_items；"
							+ "插入后无有效 package_id → Resource「数据创建失败，请稍后重试」（回滚）；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "voucher.package.create",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "创建卡券包入参（@FlexibleBody；读取 title/package_describe/limit_count/package_content）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PackageCreateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "create",
															summary = "创建含 1 张券的券包",
															value =
																	"{\"title\":\"新人券包\",\"package_describe\":\"注册即送\",\"limit_count\":1,"
																			+ "\"package_content\":[{\"card_id\":1,\"give_num\":1}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：成功 → 标准 ApiResult data={status:true}；"
								+ "参数校验失败 → {data:{message:\"券包标题必填且最多10字\"/\"券包描述最多20字\"/\"卡券包内容必传\"/\"限领次数必需大于0\"/\"参数错误\",status_code:422}}；"
								+ "业务失败 → {data:{message:\"请选择小于20张优惠券\"/\"优惠券信息不存在\"/\"{券标题}发送数量不能大于领券限制\"/\"数据创建失败，请稍后重试\",status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PackageCreateSuccessEnvelopeDoc.class,
													PackageCreateValidationFailDoc.class,
													PackageCreateBizFailEnvelopeDoc.class,
													PackageCreateActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "创建成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "validation-title",
											summary = "title 非法（包装 422，无 errors）",
											value = "{\"data\":{\"message\":\"券包标题必填且最多10字\",\"status_code\":422}}"),
									@ExampleObject(
											name = "validation-content",
											summary = "package_content 缺失/空（包装 422）",
											value = "{\"data\":{\"message\":\"卡券包内容必传\",\"status_code\":422}}"),
									@ExampleObject(
											name = "validation-limit",
											summary = "limit_count 非数值（包装 422）",
											value = "{\"data\":{\"message\":\"限领次数必需大于0\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-too-many",
											summary = "内容超 20 项（包装 422）",
											value = "{\"data\":{\"message\":\"请选择小于20张优惠券\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-card-missing",
											summary = "券查无（包装 422）",
											value = "{\"data\":{\"message\":\"优惠券信息不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-give-limit",
											summary = "give_num 超领券限制（包装 422，动态文案）",
											value = "{\"data\":{\"message\":\"满减券发送数量不能大于领券限制\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【voucher.package.create】\","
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
	@Activated(routeAlias = "voucher.package.create")
	@PostMapping(value = "/voucher/package", name = "创建卡券包")
	public ResponseEntity<ApiResult<Map<String, Object>>> createPackage(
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
		Map<String, Object> inputData = discountCardCreateRequestMergeService.merge(request, body);
		cardPackageCreateService.create(companyId, inputData);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "编辑卡券包",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回。"
							+ "**仅读取 package_id/title/package_describe 三键**：package_id 必填 ≥1 Long（否则 BadRequest「卡券包ID必填」）；"
							+ "title 必填字符串、trim 非空 ≤10 字（否则「券包标题必填且最多10字」）；package_describe 键存在且非 null 时须字符串 ≤20 字"
							+ "（否则「券包描述最多20字」；null → 空串）。company_id 取 JWT。"
							+ "查无 row_status=1 行或更新 0 行 → Resource「未找到该卡券包信息」。"
							+ "**BadRequest/Resource 均经 GlobalExceptionHandler 类级 Dingo（badRequest=DINGO_422/resource=DINGO）包装为 HTTP 200"
							+ " {data:{message,status_code:422}}（无 errors 键；本控制器不在专属 Advice 范围）**；"
							+ "@Activated(voucher.package.edit) 失败 → 包装 500 + 业务码 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用：card_package 更新 title/package_describe（row_status=1）；多语言切片同步；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "voucher.package.edit",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "编辑卡券包入参（@FlexibleBody；仅 package_id/title/package_describe 被读取；query/form 与 JSON body 合并，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PackageEditBodyDoc.class),
											examples =
													@ExampleObject(
															name = "edit",
															summary = "修改标题与描述",
															value =
																	"{\"package_id\":1,\"title\":\"新人券包\",\"package_describe\":\"注册即送\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 四形态：成功 → 标准 ApiResult data={status:true}；"
								+ "参数校验失败 → {data:{message:\"卡券包ID必填\"/\"券包标题必填且最多10字\"/\"券包描述最多20字\",status_code:422}}；"
								+ "查无/更新 0 行 → {data:{message:\"未找到该卡券包信息\",status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PackageEditSuccessEnvelopeDoc.class,
													PackageEditValidationFailDoc.class,
													PackageEditBizFailEnvelopeDoc.class,
													PackageEditActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "编辑成功",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "validation-title",
											summary = "title 非法（包装 422，无 errors）",
											value = "{\"data\":{\"message\":\"券包标题必填且最多10字\",\"status_code\":422}}"),
									@ExampleObject(
											name = "validation-desc",
											summary = "package_describe 超 20 字（包装 422）",
											value = "{\"data\":{\"message\":\"券包描述最多20字\",\"status_code\":422}}"),
									@ExampleObject(
											name = "biz-not-found",
											summary = "查无 row_status=1 行（包装 422）",
											value = "{\"data\":{\"message\":\"未找到该卡券包信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【voucher.package.edit】\","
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
	@Activated(routeAlias = "voucher.package.edit")
	@PatchMapping(value = "/voucher/package", name = "编辑卡券包")
	public ResponseEntity<ApiResult<Map<String, Object>>> editPackage(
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
		Map<String, Object> inputData = discountCardCreateRequestMergeService.merge(request, body);
		cardPackageEditService.editPackage(companyId, inputData);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "删除卡券包",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法/过期/黑名单 → 真实 401 Dingo 信封 {data:{message,status_code:401}}；"
							+ "checkUserAuth 失败 → 真实 403 plain）；方法内 JWT 属性缺失/空 map，或 company_id 非 Number/≤0 → UnauthorizedException「未登录」，"
							+ "类级 @DingoResponse(unauthorized=true) → 真实 401 包装信封 {data:{message:\"Unable to authenticate user.\",code:401001,status_code:401}}（原文案不透出）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回。"
							+ "**仅读取 package_id**（字符串化后须为 ≥1 的 Long；null/空白/非 Long/＜1 → BadRequest「卡券包ID必填」）；company_id 取 JWT。"
							+ "**软删除幂等**：card_package 按 package_id+company_id 置 row_status=0（事务），无存在性检查，行不存在（更新 0 行）亦成功。"
							+ "**BadRequest 不在专属 Advice 范围（assignableTypes 仅 DiscountCard*Controller），经 GlobalExceptionHandler 类级 Dingo(badRequest=DINGO_422)"
							+ " 包装为 HTTP 200 {data:{message,status_code:422}}（无 errors 键）**；本方法无 Resource 路径；"
							+ "@Activated(voucher.package.delete) 失败 → 包装 500 + 业务码 400002/42014/400500（后者需 common.check-superadmin-permission=true）；无真实 400/422。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data:{status:true}}**。"
							+ "副作用（事务）：card_package 软删除 row_status=0；类级 @ShopLog 于非 GET 完成后写操作员日志。",
			operationId = "voucher.package.delete",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "删除卡券包入参（@FlexibleBody；仅 package_id 被读取；query/form 与 JSON body 合并，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = PackageDeleteBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "delete",
														summary = "按卡券包 ID 删除",
														value = "{\"package_id\":1}"),
												@ExampleObject(
														name = "delete-string",
														summary = "ID 数字串形态",
														value = "{\"package_id\":\"1\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200 三形态：成功 → 标准 ApiResult data={status:true}（幂等：行不存在亦成功）；"
								+ "package_id 校验失败 → {data:{message:\"卡券包ID必填\",status_code:422}}；"
								+ "@Activated 失败 → {data:{message,status_code:500,code}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													PackageDeleteSuccessEnvelopeDoc.class,
													PackageDeleteValidationFailDoc.class,
													PackageDeleteActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（行不存在亦此形态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "validation-missing",
											summary = "package_id 缺失/非法（包装 422，无 errors）",
											value = "{\"data\":{\"message\":\"卡券包ID必填\",\"status_code\":422}}"),
									@ExampleObject(
											name = "activated-not-active",
											summary = "@Activated 未激活（包装 500+400002）",
											value = "{\"data\":{\"message\":\"未激活\",\"status_code\":500,\"code\":400002}}"),
									@ExampleObject(
											name = "activated-no-permission",
											summary = "@Activated 菜单权限（包装 500+400500，需开启 check-superadmin-permission）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【voucher.package.delete】\","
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
	@Activated(routeAlias = "voucher.package.delete")
	@DeleteMapping(value = "/voucher/package", name = "删除卡券包")
	public ResponseEntity<ApiResult<Map<String, Object>>> deletePackage(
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
		long packageId = parsePackageIdForDetails(packageIdToString(merged.get("package_id")));
		cardPackageEditService.deletePackage(companyId, packageId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	private static String packageIdToString(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof String s) {
			return s;
		}
		return String.valueOf(raw);
	}
}
