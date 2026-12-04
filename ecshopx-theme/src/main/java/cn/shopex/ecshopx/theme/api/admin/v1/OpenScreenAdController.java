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
import cn.shopex.ecshopx.theme.api.admin.v1.dto.OpenScreenAdSaveRequest;
import cn.shopex.ecshopx.theme.service.OpenScreenAdSaveService;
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
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeOpenScreenAdGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeOpenScreenAdGetBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeOpenScreenAdGetActivatedFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeOpenScreenAdSaveBodyDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeOpenScreenAdSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeOpenScreenAdSaveBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.admin.v1.doc.ThemeOpenScreenAdSaveActivatedFailEnvelopeDoc;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@RequiredArgsConstructor
@Tag(name = "管理端-开屏广告", description = "开屏广告设置查询/保存（theme openscreenad）")
@RestController("themeAdminV1OpenScreenAd")
@RequestMapping("/api/v1/openscreenad")
public class OpenScreenAdController {

	private final OpenScreenAdSaveService openScreenAdSaveService;

	@Operation(
			summary = "开屏广告设置查询",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "无业务入参；只读，无写副作用。查询 open_screen_ad WHERE company_id（每公司至多一行）。成功为标准 ApiResult {code:200,msg"
					+ ":success,data}：命中 → 行恒 15 键（**ad_url 二次处理：非空 JSON 文本解析为任意 JSON 值；解析失败 → null；空白保留原文**；st"
					+ "art_time/end_time 缺省 0/2147483647）；**未设置 → data=[]（仍成功）**。@Activated(openscreenad.set.in"
					+ "fo) 失败 → HTTP 200 + data.status_code=500 + data.code（400500/400002/42014）。类级 @ShopLog。",
			operationId = "openscreenad.set.info")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success；data=行（15 键，ad_url 已解析）或 []（未设置）。"
								+ "业务失败：data.status_code=422（company_id 无效）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemeOpenScreenAdGetSuccessEnvelopeDoc.class,
													ThemeOpenScreenAdGetBizFailEnvelopeDoc.class,
													ThemeOpenScreenAdGetActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已设置（15 键，ad_url 为对象）",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"ad_material\":\""
													+ "https://cdn.example.com/ad/splash.jpg\",\"is_enable\":1,\"show_time\":\"first\",\"positi"
													+ "on\":\"0\",\"is_jump\":1,\"material_type\":1,\"waiting_time\":3,\"ad_url\":{\"type\":\"g"
													+ "oods\",\"id\":3001},\"app\":\"0\",\"start_time\":0,\"end_time\":2147483647,\"created\":1"
													+ "764892800,\"updated\":1764892800}}"),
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
													"{\"data\":{\"message\":\"您没有操作权限【openscreenad.set.info】\",\"status_code\":500,\"code\":4"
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
	@Activated(routeAlias = "openscreenad.set.info")
	@GetMapping(value = "/set", name = "开屏广告设置查询")
	public ApiResult<Object> getInfo(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requireCompanyIdFromOperatorJwt(request);
		return ApiResult.ok(openScreenAdSaveService.getInfo(companyId));
	}

	@Operation(
			summary = "开屏广告设置保存",
			description =
					"鉴权面 admin：AdminAuth 拦截器（真实 401 Dingo / 403 标准 ApiResult）+ Operator JWT（属性缺失/空 Map → **un"
					+ "authorized=true → 真实 401 包装 code=401001**；company_id 缺失/空白/非数字/≤0 → 422「company_id 无效」）。"
					+ "**类型化 @FlexibleBody DTO（11 键，标量均 String，ad_url 任意 JSON；未知键忽略）**：ad_material trim 必填（「请上传"
					+ "广告素材」）；is_enable 纯数字必填（「请选择是否启用」，**非 0/1 数字也落库**）；show_time 仅 always/first（「请选择曝光时间」）；wa"
					+ "iting_time 纯数字必填（「请设置秒数」）；start_time/end_time 可选纯数字（非法 → 各自文案；缺省 0/2147483647）；material_"
					+ "type/is_jump 可选整数（非法 → 「操作失败」）。**upsert：每公司一行**（INSERT/UPDATE 失败 → 422「操作失败」；**方法无 @Tran"
					+ "sactional**）。成功为标准 ApiResult {code:200,msg:success,data:{status:true}}。POST 触发 @ShopLog。"
					+ "@Activated(openscreenad.set.save) 失败 → HTTP 200 + data.status_code=500 + data.code（40050"
					+ "0/400002/42014）。",
			operationId = "openscreenad.set.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = ThemeOpenScreenAdSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save-body",
															summary = "启用开屏广告（首次曝光 3 秒，跳转商品）",
													value =
													"{\"ad_material\":\"https://cdn.example.com/ad/splash.jpg\",\"is_enable\":\"1\",\"show_ti"
													+ "me\":\"first\",\"position\":\"0\",\"is_jump\":\"1\",\"material_type\":\"1\",\"waiting_ti"
													+ "me\":\"3\",\"ad_url\":{\"type\":\"goods\",\"id\":3001},\"app\":\"0\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={status:true}。"
								+ "业务/参数失败：data.status_code=422（文案清单见 ThemeOpenScreenAdSaveBizFailData）。"
								+ "@Activated 失败：data.status_code=500 + code（400500/400002/42014）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													ThemeOpenScreenAdSaveSuccessEnvelopeDoc.class,
													ThemeOpenScreenAdSaveBizFailEnvelopeDoc.class,
													ThemeOpenScreenAdSaveActivatedFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功",
													value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-material",
											summary = "素材缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"请上传广告素材\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-showtime",
											summary = "曝光时间非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"请选择曝光时间\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-activated",
											summary = "@Activated 菜单权限失败（status_code=500 + code）",
											value =
													"{\"data\":{\"message\":\"您没有操作权限【openscreenad.set.save】\",\"status_code\":500,\"code\":4"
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态（方法无 @Transactional）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "openscreenad.set.save")
	@PostMapping(value = "/set", name = "开屏广告设置保存")
	public ApiResult<Map<String, Object>> save(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody OpenScreenAdSaveRequest body) {
		long companyId = requireCompanyIdFromOperatorJwt(request);
		return ApiResult.ok(openScreenAdSaveService.save(companyId, body));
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
