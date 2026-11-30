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

package cn.shopex.ecshopx.aftersales.api.admin.v1;

import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesListAuthFailEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesListForbiddenEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesListServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesReasonListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesReasonSaveBodyDoc;
import cn.shopex.ecshopx.aftersales.api.admin.v1.doc.AftersalesReasonSaveSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.service.AftersalesReasonSaveService;
import cn.shopex.ecshopx.common.annotation.Activated;
import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.DualJwtSupport;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Aftersales 售后原因（管理端）", description = "商家自定义售后原因列表的获取与保存（按语言切片存 Redis）")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = false)
@AdminAuth
@ShopLog
@RestController("reasonAdminV1")
@RequestMapping("/api/v1")
public class ReasonController {

	private final AftersalesReasonSaveService aftersalesReasonSaveService;

	public ReasonController(AftersalesReasonSaveService aftersalesReasonSaveService) {
		this.aftersalesReasonSaveService = aftersalesReasonSaveService;
	}

	@Operation(
			summary = "售后原因列表获取",
			description =
					"鉴权面 admin：Operator/POS 双 JWT（AdminAuth 拦截器）。只读 Redis，无写库/异步/第三方副作用。"
							+ " 按 JWT company_id + 语言读取商家自定义售后原因（Redis aftersalesreason_{lang}{company_id}；"
							+ "lang=zh 时键为 aftersalesreason_{company_id}）。country_code 缺省/空白按 zh-CN。"
							+ " 管理端形态（isAdmin=true）：未配置/值空/\"null\"/\"0\"/非 JSON 数组/含非字符串元素/解析失败均返回 []"
							+ "（不返回前台默认原因）。data 为字符串数组。"
							+ " 失败：JWT 缺失 401（「未登录」不透传，固定英文句 + code 401001）；company_id 缺失 HTTP 200 +"
							+ " data.status_code=422「企业id必填」。",
			operationId = "aftersales.reason.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=原因文案数组（未配置为 []）；"
								+ "company_id 缺失也走 HTTP 200：Dingo 信封 data.message + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesReasonListSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "已配置自定义原因",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":[\"物流破损\",\"产品描述与实物不符\",\"质量问题\",\"皮肤过敏\"]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未配置（管理端恒 []，不回退默认原因）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 缺 company_id（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"企业id必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 JWT 缺失经 unauthorized=true 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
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
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【aftersales.reason.list】」；NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aftersales.reason.list】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aftersales.reason.list")
	@GetMapping(value = "/aftersales/reason/list", name = "售后原因列表获取")
	public ApiResult<List<String>> getSreasonList(
			@Parameter(
							description = "语言切片（如 zh-CN/en-US；缺省/空白按 zh-CN；zh 使用无语言后缀的历史键）",
							example = "zh-CN")
					@RequestParam(value = "country_code", required = false) String countryCode,
			@Parameter(hidden = true) HttpServletRequest request) {
		String lang;
		if (countryCode == null || countryCode.trim().isEmpty()) {
			lang = "zh-CN";
		} else {
			lang = countryCode.trim();
		}

		Map<String, Object> jwt = DualJwtSupport.claims(request);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("企业id必填");
		}
		long companyId = longVal(companyIdObj);

		List<String> list = aftersalesReasonSaveService.getSreasonList(companyId, lang, true);
		return ApiResult.ok(list);
	}

	@Operation(
			summary = "售后原因列表保存",
			description =
					"鉴权面 admin：Operator/POS 双 JWT（AdminAuth 拦截器）。入参 2 键（reason/country_code）："
							+ "query/form 与 JSON body 双通道合并（body 优先）。"
							+ " 副作用：reason 原样 JSON 序列化覆盖写 Redis aftersalesreason_{lang}{company_id}"
							+ "（lang=zh 时键为 aftersalesreason_{company_id}；country_code 缺省/空白按 zh-CN）；"
							+ "SET 失败时回读比对，仍不一致或 Redis 异常报「保存失败」（HTTP 200 + data.status_code=422）。"
							+ " 服务端不校验 reason 形状（缺失写 null；非字符串数组读取端按 [] 处理，见列表接口）。"
							+ " 成功 data 恒为空数组 []。"
							+ " 失败：JWT 缺失 401（「未登录」不透传，固定英文句 + code 401001）；company_id 缺失 HTTP 200 +"
							+ " data.status_code=422「企业id必填」。",
			operationId = "aftersales.reason.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							description = "售后原因字段（JSON body 或 query/form 双通道，body 优先）",
							required = true,
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AftersalesReasonSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "save",
															summary = "保存 4 条自定义原因（zh-CN 切片）",
															value =
																	"{\"reason\":[\"物流破损\",\"产品描述与实物不符\",\"质量问题\",\"皮肤过敏\"],"
																			+ "\"country_code\":\"zh-CN\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：ApiResult code=200、msg=success、data=[]；"
								+ "业务失败也走 HTTP 200：Dingo 信封 data.message + data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesReasonSaveSuccessEnvelopeDoc.class,
													AftersalesListBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 恒 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-save",
											summary = "Redis 写入失败（HTTP 仍 200）",
											value = "{\"data\":{\"message\":\"保存失败\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT 缺 company_id",
											value = "{\"data\":{\"message\":\"企业id必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"鉴权失败：拦截器 401 Dingo 信封（缺失/非法 Bearer 固定英文句、过期/校验失败「登录验证错误」）；"
								+ "控制器 JWT 缺失经 unauthorized=true 包装为「Unable to authenticate user.」+ code=401001。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListAuthFailEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "auth-missing",
											summary = "缺失/非法 Authorization（拦截器）",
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
						"激活/权限校验失败：AdminAuthInterceptor.writeForbidden 写出 ApiResult.fail(403, msg)"
								+ "（如「您没有操作权限【aftersales.reason.save】」；NON_NULL，data 省略）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListForbiddenEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "forbidden-route",
												summary = "路由权限不足",
												value = "{\"code\":403,\"msg\":\"您没有操作权限【aftersales.reason.save】\"}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常：GlobalExceptionHandler.handleException → ApiResult.fail(500, \"服务器内部错误\")。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesListServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@Activated(routeAlias = "aftersales.reason.save")
	@PostMapping(value = "/aftersales/reason/save", name = "售后原因列表保存")
	public ApiResult<List<Object>> Saveset(
			@Parameter(hidden = true)
					@FlexibleBody(required = false) Map<String, Object> body,
			@Parameter(hidden = true) HttpServletRequest request) {
		LinkedHashMap<String, Object> merged = new LinkedHashMap<>();
		merged.putAll(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}

		Object reasonPayload = merged.get("reason");
		Object cc = merged.get("country_code");
		String lang;
		if (cc == null || String.valueOf(cc).trim().isEmpty()) {
			lang = "zh-CN";
		} else {
			lang = String.valueOf(cc).trim();
		}

		Map<String, Object> jwt = DualJwtSupport.claims(request);
		if (jwt == null || jwt.isEmpty()) {
			throw new UnauthorizedException("未登录");
		}
		Object companyIdObj = jwt.get("company_id");
		if (companyIdObj == null) {
			throw new BadRequestException("企业id必填");
		}
		long companyId = longVal(companyIdObj);

		aftersalesReasonSaveService.Saveset(companyId, reasonPayload, lang);
		return ApiResult.ok(new ArrayList<>());
	}

	private static long longVal(Object o) {
		if (o == null) {
			return 0L;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(String.valueOf(o).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
