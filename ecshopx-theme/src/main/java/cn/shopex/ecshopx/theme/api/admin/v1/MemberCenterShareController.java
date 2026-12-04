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

package cn.shopex.ecshopx.theme.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.MemberCenterShareSetRequest;
import cn.shopex.ecshopx.theme.service.MemberCenterShareSetService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeMemberCenterShareGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeMemberCenterShareGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeMemberCenterShareGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeMemberCenterShareSetBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeMemberCenterShareSetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeMemberCenterShareSetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeMemberCenterShareSetActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RequiredArgsConstructor
@Tag(name = "管理端-会员中心分享", description = "会员中心分享配置获取/设置（theme memberCenterShare）")
@RestController("themeAdminV1MemberCenterShare")
@RequestMapping("/api/v1/memberCenterShare")
public class MemberCenterShareController {

	private final MemberCenterShareSetService memberCenterShareSetService;

	@Operation(
			summary = "设置会员中心分享",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**类型化 @FlexibleBody DTO（4 键，未知键忽略）**：share_title trim 必填（422「缺少分享标题」）；share_description "
					+ "trim 必填（422「缺少模板展示类型」——历史文案，实为分享描述）；**落库为原始值（未 trim）**；两图片键 null → 空串。**upsert：每公司一行**——"
					+ "不存在 INSERT（created=updated=now）；存在覆盖 UPDATE（updated=now；0 行 → 422「未查询到更新数据」）。成功为标准 ApiRe"
					+ "sult {code:200,msg:success,data}（行恒 8 键）。副作用 @Transactional。POST 触发 @ShopLog。@Activated("
					+ "memberCenterShare.set) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42"
					+ "014）。",
			operationId = "memberCenterShare.set",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemeMemberCenterShareSetBodyDoc.class),
											examples =
													@ExampleObject(
															name = "set-body",
															summary = "设置分享标题/描述/双端图片",
													value =
													"{\"share_title\":\"会员中心\",\"share_description\":\"欢迎来到会员中心\",\"share_pic_wechatapp\":\"h"
													+ "ttps://cdn.example.com/share/wx.png\",\"share_pic_h5\":\"https://cdn.example.com/share/h"
													+ "5.png\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 8 键设置后行。"
								+ "业务/参数失败：data.status_code=422（缺少分享标题 / 缺少模板展示类型 / company_id 无效 / 未查询到更新数据）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemeMemberCenterShareSetSuccessEnvelopeDoc.class,
													ThemeMemberCenterShareSetBizFailEnvelopeDoc.class,
													ThemeMemberCenterShareSetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "设置成功（8 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"theme_member_center_share_id\":1,\"company"
													+ "_id\":1,\"share_title\":\"会员中心\",\"share_description\":\"欢迎来到会员中心\",\"share_pic_wechatap"
													+ "p\":\"https://cdn.example.com/share/wx.png\",\"share_pic_h5\":\"https://cdn.example.com/"
													+ "share/h5.png\",\"created\":1764892800,\"updated\":1764979200}}"),
									@ExampleObject(
											name = "fail-title",
											summary = "share_title 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少分享标题\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-description",
											summary = "share_description 缺失（嵌入 422 历史文案）",
											value = "{\"data\":{\"message\":\"缺少模板展示类型\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【memberCenterShare.set】\",\"status_code\":500,\"code\":4"
													+ "00500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常（事务回滚后）未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "memberCenterShare.set")
	@PostMapping(value = "/set", name = "设置会员中心分享")
	public ApiResult<Map<String, Object>> set(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody MemberCenterShareSetRequest body) {
		long companyId = requireCompanyIdFromOperatorJwt(request);

		String title = body.getShareTitle() == null ? "" : body.getShareTitle().trim();
		if (!StringUtils.hasText(title)) {
			throw new BadRequestException("缺少分享标题");
		}
		String description = body.getShareDescription() == null ? "" : body.getShareDescription().trim();
		if (!StringUtils.hasText(description)) {
			throw new BadRequestException("缺少模板展示类型");
		}

		return ApiResult.ok(memberCenterShareSetService.set(companyId, body));
	}

	@Operation(
			summary = "获取会员中心分享",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "无业务入参；只读，无写副作用。查询 theme_member_center_share WHERE company_id（每公司至多一行）。成功为标准 ApiResult {c"
					+ "ode:200,msg:success,data}：命中 → 行恒 8 键（图片键 null → 空串）；**未设置 → data=[]（仍成功）**。@Activated(m"
					+ "emberCenterShare.getInfo) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002"
					+ "/42014）。类级 @ShopLog。",
			operationId = "memberCenterShare.getInfo")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data=行（8 键）或 []（未设置）。"
								+ "业务失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemeMemberCenterShareGetSuccessEnvelopeDoc.class,
													ThemeMemberCenterShareGetBizFailEnvelopeDoc.class,
													ThemeMemberCenterShareGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已设置（8 键）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"theme_member_center_share_id\":1,\"company"
													+ "_id\":1,\"share_title\":\"会员中心\",\"share_description\":\"欢迎来到会员中心\",\"share_pic_wechatap"
													+ "p\":\"https://cdn.example.com/share/wx.png\",\"share_pic_h5\":\"https://cdn.example.com/"
													+ "share/h5.png\",\"created\":1764892800,\"updated\":1764892800}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未设置（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【memberCenterShare.getInfo】\",\"status_code\":500,\"code"
													+ "\":400500}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：AdminAuth 拦截器 → Dingo {data:{message,status_code:401}}（无 code 键）；"
								+ "方法内 JWT 属性缺失/空 Map → unauthorized=true 包装 "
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
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid"
													+ " authorization header.\",\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":"
											+ "401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败 →"
								+ " 标准 ApiResult {code:403,msg:异常文案}（NON_NULL，data 省略；空文案时「未登录」）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "memberCenterShare.getInfo")
	@GetMapping(value = "/getInfo", name = "获取会员中心分享")
	public ApiResult<Object> getInfo(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requireCompanyIdFromOperatorJwt(request);
		return ApiResult.ok(memberCenterShareSetService.getInfo(companyId));
	}

	private long requireCompanyIdFromOperatorJwt(HttpServletRequest request) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		return parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
	}

	private static Map<String, Object> toStringKeyMap(Map<?, ?> m) {
		Map<String, Object> out = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : m.entrySet()) {
			out.put(String.valueOf(e.getKey()), e.getValue());
		}
		return out;
	}

	private static long parsePositiveLongClaim(Map<String, Object> jwt, String key, String invalidMsg) {
		Object cid = jwt.get(key);
		if (cid == null) {
			throw new BadRequestException(invalidMsg);
		}
		long result;
		if (cid instanceof Number n) {
			result = n.longValue();
		} else if (cid instanceof String s) {
			if (!StringUtils.hasText(s)) {
				throw new BadRequestException(invalidMsg);
			}
			try {
				result = Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(invalidMsg);
			}
		} else {
			try {
				result = Long.parseLong(String.valueOf(cid).trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException(invalidMsg);
			}
		}
		if (result <= 0L) {
			throw new BadRequestException(invalidMsg);
		}
		return result;
	}
}
