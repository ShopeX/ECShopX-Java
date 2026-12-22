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

package cn.shopex.ecshopx.point.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.point.api.front.v1.doc.PointFrontMemberListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.point.api.front.v1.doc.PointFrontMemberInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.point.service.PointMemberInfoService;
import cn.shopex.ecshopx.point.service.PointMemberListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-会员积分", description = "H5/wxapp 会员积分明细与总数")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("pointMemberFrontV1")
@RequestMapping("/api/v1/h5app")
public class PointMemberController {

	private final PointMemberListService pointMemberListService;
	private final PointMemberInfoService pointMemberInfoService;

	public PointMemberController(
			PointMemberListService pointMemberListService, PointMemberInfoService pointMemberInfoService) {
		this.pointMemberListService = pointMemberListService;
		this.pointMemberInfoService = pointMemberInfoService;
	}

	@Operation(
			summary = "获取会员积分记录列表",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "H5_COMPANY_ID 缺失/非数字/≤0 或 claims.user_id 缺失解析失败/≤0 → 真实 401 固定文案。无 body。"
							+ "page_no 默认 1、page_size 默认 10（<1 归一 1；**int 绑定，非数字 → Spring 400**）；"
							+ "outin_type 可选（outcome → 支出；其余非空 → 收入；Hope 分支仅 outcome/income 精确匹配页内过滤）。"
							+ "**行双分支**：对接开关关 → 本地 point_member_log 17 键行（created DESC）；"
							+ "开关开 → Hope/DmCrm 第三方分页 17 键行（effect_time→effectTime、未生效行剔除、updated 空串）。"
							+ "data 恒 {total_count,list}。副作用：无（只读；Hope 分支第三方 HTTP 查询）。",
			operationId = "h5app.wxapp.point.member",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_no", required = false,
						description = "页码（可选；默认 1；<1 归一 1；int 绑定）",
						schema = @Schema(type = "integer", defaultValue = "1"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_size", required = false,
						description = "每页条数（可选；默认 10；<1 归一 1；无上限）",
						schema = @Schema(type = "integer", defaultValue = "10"), example = "10"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "outin_type", required = false,
						description = "收支过滤（可选；outcome → 支出>0；其余非空 → 收入>0；Hope 分支仅 outcome/income 生效）",
						schema = @Schema(type = "string"), example = "income")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。data 恒 {total_count,list}（行双分支 oneOf：本地 17 键 / Hope 17 键差集）。无业务失败信封。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PointFrontMemberListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-local",
											summary = "本地行（17 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":20,\"list\":[{\"id\":1,\"user_id\":101,"
															+ "\"company_id\":38,\"journal_type\":\"order\",\"point_desc\":\"购物赠送\",\"income\":100,\"outcome\":0,"
															+ "\"order_id\":\"202612070001\",\"outin_type\":\"in\",\"point\":100,\"created\":1765123200,"
															+ "\"updated\":1765123200,\"operater\":\"\",\"operater_remark\":\"\",\"external_id\":\"\","
															+ "\"journal_type_desc\":\"购物赠送\",\"s_point\":0}]}}"),
									@ExampleObject(
											name = "success-hope",
											summary = "Hope 行（effectTime/updated 空串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":20,\"list\":[{\"user_id\":101,\"company_id\":38,"
															+ "\"journal_type\":\"购物赠送\",\"point_desc\":\"购物赠送\",\"income\":100,\"outcome\":0,"
															+ "\"order_id\":\"202612070001\",\"created\":1765123200,\"updated\":\"\",\"external_id\":\"\","
															+ "\"operater\":\"\",\"operater_remark\":\"\",\"s_point\":0,\"point\":100,"
															+ "\"effectTime\":1765123200,\"order_remark\":\"202612070001--R1\",\"remark\":\"\"}]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 H5_COMPANY_ID/claims.user_id 缺失/非法/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/point/member", name = "获取会员积分记录列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> lists(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "page_no", defaultValue = "1") int pageNo,
			@Parameter(hidden = true) @RequestParam(value = "page_size", defaultValue = "10") int pageSize,
			@Parameter(hidden = true) @RequestParam(value = "outin_type", required = false) String outinType) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseUserIdFromRequest(request);
		int pn = pageNo < 1 ? 1 : pageNo;
		int ps = pageSize < 1 ? 1 : pageSize;
		Map<String, Object> data = pointMemberListService.lists(companyId, userId, pn, ps, outinType);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取会员积分总数",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "H5_COMPANY_ID 缺失/非数字/≤0 或 claims.user_id 缺失解析失败/≤0 → 真实 401 固定文案。无入参。"
								+ "data 恒 4 键 {company_id,user_id,point,frozen_point}。point 为可用积分=余额−冻结；余额来源优先级：开放平台积分启用 → 远程有效积分（null 回退本地）；"
								+ "否则数云 OEM → 数云余额；否则本地余额；达摩对接开且开放平台未启用 → 达摩当前积分覆盖"
								+ "（第三方异常保留先前余额不报错）。frozen_point 为本地冻结积分。副作用：无 DB 写（可能第三方积分查询）。",
			operationId = "h5app.wxapp.point.member.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
					description = "HTTP 200。data 恒 {company_id,user_id,point,frozen_point}。point 为可用积分。无业务失败信封。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PointFrontMemberInfoSuccessEnvelopeDoc.class),
								examples = @ExampleObject(
										name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"company_id\":38,\"user_id\":101,\"point\":1200,\"frozen_point\":100}}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 H5_COMPANY_ID/claims.user_id 缺失/非法/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/point/member/info", name = "获取会员积分总数")
	public ResponseEntity<ApiResult<Map<String, Object>>> info(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseUserIdFromRequest(request);
		Map<String, Object> data = pointMemberInfoService.info(companyId, userId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return companyId;
	}

	@SuppressWarnings("unchecked")
	private static long parseUserIdFromRequest(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawClaims instanceof Map<?, ?> rawMap)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		Map<String, Object> claims = (Map<String, Object>) rawMap;
		Object v = claims.get("user_id");
		long userId;
		if (v instanceof Number n) {
			userId = n.longValue();
		} else if (v != null) {
			try {
				userId = Long.parseLong(v.toString().trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			userId = 0L;
		}
		if (userId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return userId;
	}
}
