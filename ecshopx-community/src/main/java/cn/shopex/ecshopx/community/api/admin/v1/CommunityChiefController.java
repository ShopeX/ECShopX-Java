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

package cn.shopex.ecshopx.community.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityAuthFailPlainEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityBizFailEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityChiefApplyInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityChiefApplyListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityChiefApplyWxaCodeSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityChiefApproveBodyDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityChiefWriteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunitySetMemberChiefBodyDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityChiefInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityChiefListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.community.service.CommunityChiefApplyInfoQueryService;
import cn.shopex.ecshopx.community.service.CommunityChiefApplyWxaCodeService;
import cn.shopex.ecshopx.community.service.CommunityChiefApprovalService;
import cn.shopex.ecshopx.community.service.CommunityChiefService;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.espier.security.OperatorJwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Collections;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Community 团长管理（管理端）", description = "团长申请/审批/列表/详情与设置团长")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RestController("communityAdminV1Chief")
@RequestMapping("/api/v1/community")
public class CommunityChiefController {

	private final CommunityChiefApprovalService communityChiefApprovalService;
	private final CommunityChiefService communityChiefService;
	private final CommunityChiefApplyInfoQueryService communityChiefApplyInfoQueryService;
	private final CommunityChiefApplyWxaCodeService communityChiefApplyWxaCodeService;
	private final ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;

	public CommunityChiefController(
			CommunityChiefApprovalService communityChiefApprovalService,
			CommunityChiefService communityChiefService,
			CommunityChiefApplyInfoQueryService communityChiefApplyInfoQueryService,
			CommunityChiefApplyWxaCodeService communityChiefApplyWxaCodeService,
			ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver) {
		this.communityChiefApprovalService = communityChiefApprovalService;
		this.communityChiefService = communityChiefService;
		this.communityChiefApplyInfoQueryService = communityChiefApplyInfoQueryService;
		this.communityChiefApplyWxaCodeService = communityChiefApplyWxaCodeService;
		this.itemsCategoryDistributorIdResolver = itemsCategoryDistributorIdResolver;
	}

	@Operation(
			summary = "团长申请页小程序码",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失经 unauthorized=true"
							+ " 包装为 401001；company_id 非数字 NFE → HTTP 500）。"
							+ " path 缺省 pages/index（trim；前导 / 去除）；scene 固定 did={suffix}"
							+ "（distributor JWT suffix=query distributor_id **原样字符串**、缺失空串；其他类型固定 0）。"
							+ " **wxaAppId query 参数被声明但未使用**（appid 取公司 yykweishop 模板授权绑定，"
							+ "查无报「没有绑定小程序」HTTP 200+422）。"
							+ " 副作用：**同步调微信 getwxacodeunlimit** 生成小程序码（失败统一报"
							+ "「小程序还从未通过审核，无法生成小程序码，请查看体验二维码」200+422）。"
							+ "成功 data={base64Image}（data:image/jpg;base64,… data URI）。",
			operationId = "community.chief.apply.wxaCode",
			parameters = {
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（仅 distributor JWT 读取；原样字符串拼 scene did=，缺失空串；其他类型忽略、固定 did=0）",
						example = "12")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={base64Image}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（没有绑定小程序 /"
								+ " 小程序还从未通过审核，无法生成小程序码，请查看体验二维码）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityChiefApplyWxaCodeSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "小程序码生成成功（Base64 截断示意）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"base64Image\":"
															+ "\"data:image/jpg;base64,/9j/4AAQSkZJRgABAQAAAQABAAD\"}}"),
									@ExampleObject(
											name = "fail-unbound",
											summary = "未绑定小程序（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"没有绑定小程序\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-wxa",
											summary = "微信生成失败（未过审等）",
											value =
													"{\"data\":{\"message\":\"小程序还从未通过审核，无法生成小程序码，请查看体验二维码\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.chief.apply.wxaCode】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JWT company_id 非数字（Long.parseLong NFE）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SuppressWarnings("unused")
	@Activated(routeAlias = "community.chief.apply.wxaCode")
	@GetMapping(value = "/chief/apply/wxaCode", name = "团长申请页小程序码")
	public ResponseEntity<ApiResult<Map<String, Object>>> getWxaCode(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "小程序页面路径（缺省 pages/index；trim 后去前导 /；作 getwxacodeunlimit page）",
					example = "pages/index")
					@RequestParam(value = "path", required = false, defaultValue = "pages/index") String path,
			@Parameter(description = "小程序 AppId（**声明但未使用**：实际取公司 yykweishop 模板授权绑定的 appid）")
					@RequestParam(value = "wxaAppId", required = false) String wxaAppIdQueryUnused) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLongCompany(cid);
		String operatorType = stringVal(ud.get("operator_type"));
		String distributorIdQueryRaw =
				"distributor".equals(operatorType) ? request.getParameter("distributor_id") : null;
		Map<String, Object> data =
				communityChiefApplyWxaCodeService.buildChiefApplyWxaCode(
						companyId, operatorType, distributorIdQueryRaw, path);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "团长申请列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失经 unauthorized=true"
							+ " 包装为 401001；company_id 非数字 NFE → HTTP 500）。过滤/分页从 query 读取"
							+ "（方法签名无 @RequestParam）：page 缺省/空/非整数按 1、＜1 归 1；"
							+ "pageSize 缺省/空/非整数按 10、≤0 归 10（无上限）；"
							+ "approve_status **仅字面 \"0\" 时限定未审批**（其他值/缺省不过滤）；"
							+ "name/mobile trim 后非空才生效（**精确等值匹配**，非模糊）；"
							+ "distributor JWT 读 distributor_id（缺失/空白/非整数 → distributor_id IS NULL，"
							+ "整数等值可为 0），非 distributor 固定 0 平台申请。"
							+ " data={total_count,list:[行 6 键]}；created_at 倒序；无匹配 {total_count:0,list:[]}。"
							+ "只读无副作用。",
			operationId = "community.chief.apply.list",
			parameters = {
				@Parameter(name = "page", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "页码（缺省/空/非整数按 1；＜1 归 1）", example = "1"),
				@Parameter(name = "pageSize", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "每页条数（缺省/空/非整数按 10；≤0 归 10；无上限）", example = "10"),
				@Parameter(name = "approve_status", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "审批状态过滤（仅字面 \"0\" 限定未审批；其他值/缺省不过滤）", example = "0"),
				@Parameter(name = "name", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "团长名称（trim 后非空才生效；精确等值匹配）", example = "张三"),
				@Parameter(name = "mobile", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "团长手机号（trim 后非空才生效；精确等值匹配）", example = "13800138000"),
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（仅 distributor JWT 读取；缺失/空白/非整数 → 匹配 IS NULL；整数等值可为 0；其他类型固定 0）",
						example = "12")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list}（行 6 键见"
								+ " CommunityChiefApplyListRow）；本方法无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityChiefApplyListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 条未审批申请（行 6 键全量）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"apply_id\":1,\"user_id\":5,"
															+ "\"chief_name\":\"张三\",\"chief_mobile\":\"13800138000\","
															+ "\"approve_status\":0,\"created_at\":1700000000}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.chief.apply.list】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JWT company_id 非数字（Long.parseLong NFE）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.chief.apply.list")
	@GetMapping(value = "/chief/apply/list", name = "团长申请列表")
	public ResponseEntity<ApiResult<Object>> getApplyList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLongCompany(cid);

		String operatorType = stringVal(ud.get("operator_type"));

		Integer distributorIdFilter;
		if (!"distributor".equals(operatorType)) {
			distributorIdFilter = 0;
		} else {
			String p = request.getParameter("distributor_id");
			if (p == null || !StringUtils.hasText(p.trim())) {
				distributorIdFilter = null;
			} else {
				distributorIdFilter = parseIntFromStringLooseOrNull(p.trim());
			}
		}

		int page = parseIntQueryOrDefault(request.getParameter("page"), 1);
		int pageSize = parseIntQueryOrDefault(request.getParameter("pageSize"), 10);

		boolean restrictToPendingApproval = "0".equals(request.getParameter("approve_status"));

		String nameParam = request.getParameter("name");
		String chiefNameOrNull =
				(nameParam != null && StringUtils.hasText(nameParam.trim())) ? nameParam.trim() : null;
		String mobileParam = request.getParameter("mobile");
		String chiefMobileOrNull =
				(mobileParam != null && StringUtils.hasText(mobileParam.trim())) ? mobileParam.trim() : null;

		Map<String, Object> data =
				communityChiefApplyInfoQueryService.listApplyForAdmin(
						companyId,
						operatorType,
						distributorIdFilter,
						page,
						pageSize,
						restrictToPendingApproval,
						chiefNameOrNull,
						chiefMobileOrNull);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "团长申请信息",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失经 unauthorized=true"
							+ " 包装为 401001；company_id 非数字 NFE → HTTP 500）。"
							+ " 路径 apply_id trim 解析 Long（**非数字直接返回 data=[]**，先于 JWT 校验，不报错）。"
							+ " 归属过滤：非 distributor JWT 固定 distributor_id=0（平台申请）；"
							+ "distributor JWT 读 query distributor_id（缺失/空白/非整数 → 条件为 distributor_id IS NULL；"
							+ "整数则等值匹配，可为 0）。"
							+ " 查询 company_id+apply_id+归属 LIMIT 1；**查无返回 data=[]**（成功空数组）。"
							+ " data=申请对象 9 键：apply_id/company_id/distributor_id/user_id/chief_name/chief_mobile/"
							+ "extra_data（库 JSON 解析回任意值，动态字段键值；空/非法 null，空对象 {} 归一 []）/"
							+ "approve_status（0 未审批/1 同意/2 驳回）/refuse_reason。只读无副作用。",
			operationId = "community.chief.apply.info",
			parameters = {
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（仅 distributor JWT 读取；缺失/空白/非整数 → 匹配 distributor_id IS NULL；整数等值匹配可为 0；其他类型忽略、固定 0）",
						example = "12")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=申请对象 9 键或空数组 []"
								+ "（apply_id 非数字/查无）；本方法无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityChiefApplyInfoSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（9 键全量，extra_data 为动态字段对象）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"apply_id\":1,"
															+ "\"company_id\":1,\"distributor_id\":0,\"user_id\":5,"
															+ "\"chief_name\":\"张三\",\"chief_mobile\":\"13800138000\","
															+ "\"extra_data\":{\"紧急联系人\":\"李四\"},"
															+ "\"approve_status\":0,\"refuse_reason\":null}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "apply_id 非数字或查无（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.chief.apply.info】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JWT company_id 非数字（Long.parseLong NFE）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.chief.apply.info")
	@GetMapping(value = "/chief/apply/info/{apply_id}", name = "团长申请信息")
	public ResponseEntity<ApiResult<Object>> getApplyInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "申请 id（trim 解析 Long；非数字直接返回 data=[]，先于 JWT 校验）", required = true, example = "1")
					@PathVariable("apply_id") String applyId) {
		final long applyIdLong;
		try {
			applyIdLong = Long.parseLong(applyId.trim());
		} catch (NumberFormatException e) {
			return ResponseEntity.ok(ApiResult.ok(Collections.emptyList()));
		}

		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLongCompany(cid);

		String operatorType = stringVal(ud.get("operator_type"));

		Integer distributorIdFilter;
		if (!"distributor".equals(operatorType)) {
			distributorIdFilter = 0;
		} else {
			String p = request.getParameter("distributor_id");
			if (p == null || !StringUtils.hasText(p.trim())) {
				distributorIdFilter = null;
			} else {
				distributorIdFilter = parseIntFromStringLooseOrNull(p.trim());
			}
		}

		Object payload =
				communityChiefApplyInfoQueryService.getApplyInfoForAdmin(
						companyId, operatorType, distributorIdFilter, applyIdLong);
		return ResponseEntity.ok(ApiResult.ok(payload));
	}

	@Operation(
			summary = "团长申请审批",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失经 unauthorized=true"
							+ " 包装为 401001；company_id 非数字 NFE → HTTP 500）。"
							+ " 路径 apply_id trim 解析 Long（非数字报「处理的申请不存在」HTTP 200+422）。"
							+ "双通道：@FlexibleBody(required=false)，JSON 时 query 与 body 合并（body 同名键优先），"
							+ "distributor_id 缺失兜底读 query（仅 distributor JWT 宽松解析缺省 0；非 distributor 恒 0）。"
							+ " 校验：approve_status 必填仅 1 同意/2 驳回（否则「审批状态必填」200+422）；"
							+ "=2 时 refuse_reason trim 非空（否则「拒绝原因必填」）。"
							+ " 仅 approve_status=0 未审批的申请可审（company+distributor+apply_id 定位，"
							+ "查无/已审报「找不到申请信息」200+422）。"
							+ " 副作用（@Transactional）：更新申请 approve_status/updated_at（驳回加 refuse_reason）；"
							+ "同意时按申请信息建团长（会员查无报「无效的用户」/「无效的会员」，姓名/手机号缺省取会员资料，"
							+ "upsert 团长/店铺绑定关系）；其他异常转 ResourceException（原文案）回滚。成功 data={status:true}。",
			operationId = "community.chief.approve",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"审批字段（approve_status 必填 1/2；=2 时 refuse_reason 必填；"
											+ "JSON 时同名 query 与 body 等价、body 优先）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunityChiefApproveBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "approve",
														summary = "同意（自动建团长）",
														value = "{\"approve_status\":1}"),
												@ExampleObject(
														name = "reject",
														summary = "驳回（须拒绝原因）",
														value = "{\"approve_status\":\"2\",\"refuse_reason\":\"资料不完整\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（处理的申请不存在 / 审批状态必填 /"
								+ " 拒绝原因必填 / 找不到申请信息 / 参数错误 / 无效的用户 / 无效的会员）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityChiefWriteSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "审批成功（同意建团长/驳回记原因）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "申请不存在/已审（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"找不到申请信息\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-reason",
											summary = "驳回缺原因",
											value = "{\"data\":{\"message\":\"拒绝原因必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.chief.approve】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败与 JWT company_id 非数字。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.chief.approve")
	@PostMapping(value = "/chief/approve/{apply_id}", name = "团长申请审批")
	public ResponseEntity<ApiResult<Map<String, Object>>> approve(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "申请 id（trim 解析 Long；非数字报「处理的申请不存在」HTTP 200+422）", required = true, example = "1")
					@PathVariable("apply_id") String applyId,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		final long applyIdLong;
		try {
			applyIdLong = Long.parseLong(applyId.trim());
		} catch (Exception e) {
			throw new ResourceException("处理的申请不存在");
		}

		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLongCompany(cid);

		String operatorType = stringVal(ud.get("operator_type"));
		Map<String, Object> merged = CommunityAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		int distributorId = 0;
		if ("distributor".equals(operatorType)) {
			Object d = merged.get("distributor_id");
			if (d == null && StringUtils.hasText(request.getParameter("distributor_id"))) {
				d = request.getParameter("distributor_id");
			}
			distributorId = parseIntLoose(d, 0);
		}

		communityChiefApprovalService.approve(companyId, distributorId, applyIdLong, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "设置团长",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失经 unauthorized=true"
							+ " 包装为 401001；company_id 非数字 NFE → HTTP 500）。"
							+ "双通道：@FlexibleBody(required=false)，JSON 时 query 与 body 合并（body 同名键优先），"
							+ "distributor_id 缺失兜底读 query（仅 distributor JWT 且必须 >0，否则「参数错误」200+422；"
							+ "非 distributor 恒 0 平台团长）。"
							+ " 会员定位：user_id 与 mobile 至少一个（否则「user_id和mobile必须选一个」）；"
							+ "mobile 命中会员时覆盖 user_id；无效报「无效的用户」/「无效的会员」（均 200+422）。"
							+ " 资料：chief_name/chief_avatar/chief_mobile/chief_desc/chief_intro trim 非空生效，"
							+ "缺省取会员资料。"
							+ " 副作用（@Transactional upsert）：按 user_id **跨公司**查既有团长——存在则更新资料并"
							+ "**删除重建全部店铺绑定**（仅保留本次 distributor_id）；不存在则新建；"
							+ "distributor_id>0 时补建会员店铺关系（shop_rel_member，shop_type=distributor，已存在跳过）。"
							+ "成功 data={status:true}。",
			operationId = "community.setting.chief",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description =
									"设置团长字段（8 个被读取键；user_id 与 mobile 至少一个；资料键缺省取会员信息；"
											+ "JSON 时同名 query 与 body 等价、body 优先）",
							required = false,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = CommunitySetMemberChiefBodyDoc.class),
											examples = {
												@ExampleObject(
														name = "by-user-id",
														summary = "按会员 id 设置（资料缺省取会员）",
														value = "{\"user_id\":5}"),
												@ExampleObject(
														name = "by-mobile-shop",
														summary = "按手机号定位 + 店铺团长（distributor JWT）",
														value =
																"{\"mobile\":\"13800138000\",\"distributor_id\":\"12\",\"chief_name\":\"张三\",\"chief_desc\":\"社区团长\"}")
											})))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={status:true}；"
								+ "业务失败也走 HTTP 200：data.status_code=422（参数错误 / user_id和mobile必须选一个 /"
								+ " 无效的用户 / 无效的会员 / 未查询到更新数据 / 团长创建失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityChiefWriteSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（upsert 团长与绑定）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-identity",
											summary = "user_id/mobile 均缺（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"user_id和mobile必须选一个\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-member",
											summary = "会员查无",
											value = "{\"data\":{\"message\":\"无效的会员\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.setting.chief】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JSON body 解析失败与 JWT company_id 非数字。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.setting.chief")
	@PostMapping(value = "/chief/setMemberCommunity", name = "设置团长")
	public ResponseEntity<ApiResult<Map<String, Object>>> setMemberCommunity(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLongCompany(cid);

		String operatorType = stringVal(ud.get("operator_type"));
		Map<String, Object> merged = CommunityAdminRequestMerge.mergeInputLikeFlexibleResolver(request, body);
		int distributorId = 0;
		if ("distributor".equals(operatorType)) {
			Object d = merged.get("distributor_id");
			if (d == null && StringUtils.hasText(request.getParameter("distributor_id"))) {
				d = request.getParameter("distributor_id");
			}
			distributorId = parseIntLoose(d, 0);
		}

		communityChiefService.createChiefFromAdmin(companyId, operatorType, distributorId, merged);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", true)));
	}

	@Operation(
			summary = "团长列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失经 unauthorized=true"
							+ " 包装为 401001；company_id 非数字 NFE → HTTP 500）。过滤/分页从 query 读取："
							+ "page 缺省/空/非整数按 1、＜1 归 1；pageSize 缺省/空/非整数按 10、≤0 归 10（无上限）；"
							+ "name/mobile trim 后非空才生效（**精确等值匹配**）。"
							+ " 归属过滤：distributor JWT 读 distributor_id（缺失/空白/非整数 → **不限店铺**；整数等值）；"
							+ "非 distributor 按公司产品模式（companys.menu_type 映射，缺省 platform）："
							+ "platform → 仅 distributor_id=0 平台团长，其他模式 → 不限店铺。"
							+ " data={total_count,list:[行 27 键（同团长详情 CommunityChiefRow，null 键保留）]}；"
							+ "community_chief LEFT JOIN 店铺绑定/申请（同一团长多店铺绑定可出现多行）；"
							+ "created_at 倒序；无匹配 {total_count:0,list:[]}。只读无副作用。",
			operationId = "community.chief.list",
			parameters = {
				@Parameter(name = "page", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "页码（缺省/空/非整数按 1；＜1 归 1）", example = "1"),
				@Parameter(name = "pageSize", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "每页条数（缺省/空/非整数按 10；≤0 归 10；无上限）", example = "10"),
				@Parameter(name = "name", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "团长名称（trim 后非空才生效；精确等值匹配）", example = "张三"),
				@Parameter(name = "mobile", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "团长手机号（trim 后非空才生效；精确等值匹配）", example = "13800138000"),
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（仅 distributor JWT 读取；缺失/空白/非整数 → 不限店铺；整数等值；非 distributor 按产品模式 platform=0/其他不限）",
						example = "12")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data={total_count,list}（行 27 键见"
								+ " CommunityChiefRow）；本方法无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityChiefListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "1 个团长（行 27 键全量，null 键保留）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,"
															+ "\"list\":[{\"chief_id\":5,\"company_id\":1,"
															+ "\"chief_name\":\"张三\",\"chief_avatar\":null,"
															+ "\"chief_mobile\":\"13800138000\",\"chief_desc\":null,"
															+ "\"chief_intro\":null,\"province\":\"上海市\",\"city\":\"上海市\","
															+ "\"area\":\"黄浦区\","
															+ "\"regions_id\":\"[\\\"310000\\\",\\\"310100\\\",\\\"310101\\\"]\","
															+ "\"regions\":\"[\\\"上海市\\\",\\\"上海市\\\",\\\"黄浦区\\\"]\","
															+ "\"address\":\"示例路100号\",\"lng\":null,\"lat\":null,"
															+ "\"user_id\":5,\"created_at\":1700000000,\"updated_at\":1700000000,"
															+ "\"alipay_name\":\"张三\",\"alipay_account\":null,"
															+ "\"bank_name\":null,\"bankcard_no\":null,"
															+ "\"apply_time\":1700000000,\"approve_time\":1700000000,"
															+ "\"distributor_id\":12,\"source\":1,\"extra_data\":null}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.chief.list】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JWT company_id 非数字（Long.parseLong NFE）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.chief.list")
	@GetMapping(value = "/chief/list", name = "团长列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getChiefList(
			@Parameter(hidden = true) HttpServletRequest request) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLongCompany(cid);
		String operatorType = stringVal(ud.get("operator_type"));

		String productModel = itemsCategoryDistributorIdResolver.resolveProductModel(companyId);

		Long distributorFilter;
		if ("distributor".equals(operatorType)) {
			Integer parsed = parseIntFromStringLooseOrNull(request.getParameter("distributor_id"));
			distributorFilter = parsed == null ? null : parsed.longValue();
		} else {
			distributorFilter = "platform".equals(productModel) ? 0L : null;
		}

		int page = parseIntQueryOrDefault(request.getParameter("page"), 1);
		int pageSize = parseIntQueryOrDefault(request.getParameter("pageSize"), 10);

		String nameParam = request.getParameter("name");
		String chiefNameOrNull =
				(nameParam != null && StringUtils.hasText(nameParam.trim())) ? nameParam.trim() : null;
		String mobileParam = request.getParameter("mobile");
		String chiefMobileOrNull =
				(mobileParam != null && StringUtils.hasText(mobileParam.trim())) ? mobileParam.trim() : null;

		Map<String, Object> data =
				communityChiefService.listChiefsByDistributorJoin(
						distributorFilter, companyId, chiefNameOrNull, chiefMobileOrNull, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "团长详情",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + 控制器 Operator JWT（缺失/company_id 缺失经 unauthorized=true"
							+ " 包装为 401001；company_id 非数字 NFE → HTTP 500）。"
							+ " 路径 chief_id trim 后**作字符串与 CAST(chief_id AS CHAR) 精确比较**（不解析整数）；"
							+ "query distributor_id **必填**（缺失/空白报「所属店铺ID必填」、非整数报「所属店铺ID格式错误」，"
							+ "均 HTTP 200+422；可为 0 表示平台）。"
							+ " 查询：company_id + chief_id + 绑定行 distributor_id 联表 LIMIT 1"
							+ "（created_at 倒序, chief_id 倒序）；**查无返回 data=[]**（成功空数组，非错误）。"
							+ " data=团长行 27 键（CommunityChiefListRowDto，SnakeCase + ALWAYS：null 键保留）："
							+ "22 团长实体键 + apply_time（申请单 created_at）/approve_time（绑定 bound_time）/"
							+ "distributor_id（绑定行）/source（有申请=1 无=0）/extra_data（申请附加数据）；"
							+ "chief_mobile 明文输出无遮罩。只读无副作用。",
			operationId = "community.chief.info",
			parameters = {
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						required = true,
						description = "所属店铺 id（必填整数，可为 0 平台；缺失/空白报「所属店铺ID必填」、非整数报「所属店铺ID格式错误」，均 HTTP 200+422）",
						example = "12")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=团长行 27 键或查无空数组 []；"
								+ "参数校验失败也走 HTTP 200：data.status_code=422（所属店铺ID必填 / 所属店铺ID格式错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityChiefInfoSuccessEnvelopeDoc.class,
													CommunityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（27 键全量，null 键保留）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"chief_id\":5,\"company_id\":1,"
															+ "\"chief_name\":\"张三\",\"chief_avatar\":null,"
															+ "\"chief_mobile\":\"13800138000\",\"chief_desc\":null,"
															+ "\"chief_intro\":null,\"province\":\"上海市\",\"city\":\"上海市\","
															+ "\"area\":\"黄浦区\","
															+ "\"regions_id\":\"[\\\"310000\\\",\\\"310100\\\",\\\"310101\\\"]\","
															+ "\"regions\":\"[\\\"上海市\\\",\\\"上海市\\\",\\\"黄浦区\\\"]\","
															+ "\"address\":\"示例路100号\",\"lng\":null,\"lat\":null,"
															+ "\"user_id\":5,\"created_at\":1700000000,\"updated_at\":1700000000,"
															+ "\"alipay_name\":\"张三\",\"alipay_account\":null,"
															+ "\"bank_name\":null,\"bankcard_no\":null,"
															+ "\"apply_time\":1700000000,\"approve_time\":1700000000,"
															+ "\"distributor_id\":12,\"source\":1,\"extra_data\":null}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无（data 为空数组）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-distributor",
											summary = "distributor_id 缺失（HTTP 仍 200，data.status_code=422）",
											value = "{\"data\":{\"message\":\"所属店铺ID必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败双形态：拦截器 401 Dingo 信封；控制器 JWT/company_id 缺失经 unauthorized=true"
								+ " 包装为「Unable to authenticate user.」+ code=401001（原文案「未登录」不透出）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CommunityAuthFailDingoEnvelopeDoc.class,
													CommunityAuthFailPlainEnvelopeDoc.class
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
								schema = @Schema(implementation = CommunityForbiddenPlainEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足（拦截器）",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【community.chief.info】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")；"
								+ "含 JWT company_id 非数字（Long.parseLong NFE）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CommunityServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "community.chief.info")
	@GetMapping(value = "/chief/{chief_id}", name = "团长详情")
	public ResponseEntity<ApiResult<Object>> getChiefInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(description = "团长 id（trim 后作字符串与 CAST(chief_id AS CHAR) 精确比较，不解析整数；查无 data=[]）",
					required = true, example = "5")
					@PathVariable("chief_id") String chiefId) {
		Object raw = request.getAttribute(OperatorJwtAuthenticationFilter.OPERATOR_JWT_USER_DATA);
		if (!(raw instanceof Map<?, ?> ud)) {
			throw new UnauthorizedException("未登录");
		}
		Object cid = ud.get("company_id");
		if (cid == null) {
			throw new UnauthorizedException("未登录");
		}
		long companyId = toLongCompany(cid);

		String distributorIdRaw = request.getParameter("distributor_id");
		if (distributorIdRaw == null || !StringUtils.hasText(distributorIdRaw.trim())) {
			throw new BadRequestException("所属店铺ID必填");
		}
		Integer distributorParsed = parseIntFromStringLooseOrNull(distributorIdRaw.trim());
		if (distributorParsed == null) {
			throw new BadRequestException("所属店铺ID格式错误");
		}
		long distributorId = distributorParsed.longValue();

		String chiefIdTrimmed = chiefId == null ? "" : chiefId.trim();

		Object data =
				communityChiefService.getChiefInfoByDistributorJoin(distributorId, companyId, chiefIdTrimmed);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long toLongCompany(Object o) {
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}

	private static int parseIntLoose(Object v, int defaultVal) {
		if (v == null) {
			return defaultVal;
		}
		if (v instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(v.toString().trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	private static String stringVal(Object v) {
		return v == null ? "" : String.valueOf(v);
	}

	/**
	 * 与 {@link #parseIntLoose(Object, int)} 类似的宽松解析；失败返回 {@code null}（用于 GET query，与未传同义）。
	 */
	private static Integer parseIntFromStringLooseOrNull(String s) {
		if (s == null || !StringUtils.hasText(s.trim())) {
			return null;
		}
		try {
			return Integer.parseInt(s.trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/** Query 整数：缺省、空白或非数字时返回 defaultVal（与 GET query 解析一致）。 */
	private static int parseIntQueryOrDefault(String raw, int defaultVal) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			return defaultVal;
		}
		try {
			return Integer.parseInt(raw.trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}
}
