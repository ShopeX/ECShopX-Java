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

package cn.shopex.ecshopx.distribution.api.admin.v1;

import cn.shopex.ecshopx.common.annotation.AdminAuth;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.ShopLog;
import cn.shopex.ecshopx.common.auth.OperatorJwtRequestAttributes;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.distribution.service.ShopScreenAdvertisementCreateService;
import cn.shopex.ecshopx.distribution.service.ShopScreenAdvertisementDeleteService;
import cn.shopex.ecshopx.distribution.service.ShopScreenAdvertisementListService;
import cn.shopex.ecshopx.distribution.service.ShopScreenAdvertisementUpdateService;
import cn.shopex.ecshopx.distribution.service.ShopScreenSliderGetService;
import cn.shopex.ecshopx.distribution.service.ShopScreenSliderSaveService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysAuthFailWrappedEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysForbiddenPlainEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionShopScreenAdListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionShopScreenAdAddBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionShopScreenAdAddFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionShopScreenAdAddSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionShopScreenAdUpdateBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionShopScreenAdUpdateSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionShopScreenAdDeleteSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionShopScreenSliderGetFailEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionShopScreenSliderGetRowDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionShopScreenSliderGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionShopScreenSliderSaveBodyDoc;
import cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionShopScreenSliderSaveSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_422,
		unauthorized = true,
		notFound = true)
@AdminAuth
@ShopLog
@Tag(name = "管理端-店铺开屏", description = "开屏广告增删改查/轮播图（distribution shop screen）")
@RestController("distributionAdminV1ShopScreen")
@RequestMapping("/api/v1/shopScreen")
public class ShopScreenController {

	private final ShopScreenAdvertisementCreateService shopScreenAdvertisementCreateService;

	private final ShopScreenAdvertisementUpdateService shopScreenAdvertisementUpdateService;

	private final ShopScreenAdvertisementListService shopScreenAdvertisementListService;

	private final ShopScreenAdvertisementDeleteService shopScreenAdvertisementDeleteService;

	private final ShopScreenSliderSaveService shopScreenSliderSaveService;

	private final ShopScreenSliderGetService shopScreenSliderGetService;

	private final MessageSource messageSource;

	public ShopScreenController(
			ShopScreenAdvertisementCreateService shopScreenAdvertisementCreateService,
			ShopScreenAdvertisementUpdateService shopScreenAdvertisementUpdateService,
			ShopScreenAdvertisementListService shopScreenAdvertisementListService,
			ShopScreenAdvertisementDeleteService shopScreenAdvertisementDeleteService,
			ShopScreenSliderSaveService shopScreenSliderSaveService,
			ShopScreenSliderGetService shopScreenSliderGetService,
			MessageSource messageSource) {
		this.shopScreenAdvertisementCreateService = shopScreenAdvertisementCreateService;
		this.shopScreenAdvertisementUpdateService = shopScreenAdvertisementUpdateService;
		this.shopScreenAdvertisementListService = shopScreenAdvertisementListService;
		this.shopScreenAdvertisementDeleteService = shopScreenAdvertisementDeleteService;
		this.shopScreenSliderSaveService = shopScreenSliderSaveService;
		this.shopScreenSliderGetService = shopScreenSliderGetService;
		this.messageSource = messageSource;
	}

	/**
	 * DINGO Resource 默认响应不含 {@code errors}；携带 {@link ResourceException#getFieldErrors()} 时在此写出
	 * {@code message}、{@code errors}、{@code status_code} 信封（HTTP 200），与 {@link
	 * cn.shopex.ecshopx.companys.api.front.v1.ShopsController} 一致。
	 */
	@ExceptionHandler(ResourceException.class)
	public ResponseEntity<?> handleResourceException(ResourceException ex) {
		Map<String, List<String>> fe = ex.getFieldErrors();
		if (fe != null && !fe.isEmpty()) {
			int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
			return dingoValidationEnvelope(ex.getMessage(), fe, statusCode);
		}
		int statusCode = ex.getEmbeddedStatusCode() != null ? ex.getEmbeddedStatusCode() : 422;
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", ex.getMessage());
		if (ex.getEmbeddedBusinessCode() != null) {
			data.put("code", ex.getEmbeddedBusinessCode());
		}
		data.put("status_code", statusCode);
		return ResponseEntity.ok(Map.of("data", data));
	}

	private static ResponseEntity<?> dingoValidationEnvelope(
			String message, Map<String, List<String>> errors, int statusCode) {
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("message", message);
		if (errors != null && !errors.isEmpty()) {
			data.put("errors", errors);
		}
		data.put("status_code", statusCode);
		return ResponseEntity.ok(Map.of("data", data));
	}

	@Operation(
			summary = "添加广告",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException → 200 嵌入 422「company_id 无效」（类级 badRequest=DINGO_422）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：title/media_url/thumb_img 必填、media_type 必填（image/video）、distributor_id 可选（默认 0）、release_status 可选。"
							+ "全空 → 422「广告参数出错」；title 缺 → 422「广告必填」；字段校验失败 → 422「参数错误.」+ errors（title/media_url/thumb_img/media_type）；distributor_id 非数字 → 422；保存冲突 → 422「保存失败」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 即新增广告行（11 键）。"
							+ "副作用：插入 distribution_shopscreen_advertisement 行。本方法无 @Activated。",
			operationId = "distribution.shopscreen.advertisement.add",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "添加广告入参（@FlexibleBody；title/media_url/thumb_img/media_type 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionShopScreenAdAddBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"title\":\"示例广告\",\"media_url\":\"https://cdn.example.com/media.jpg\","
																			+ "\"thumb_img\":\"https://cdn.example.com/thumb.jpg\",\"media_type\":\"image\",\"release_status\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 即新增广告行（11 键）。"
								+ "失败也走 HTTP 200（plain Dingo {data:{message,status_code,errors?}}）：422（参数错误.+errors / 广告参数出错 / 广告必填 / distributor_id 格式错误 / company_id 无效 / 保存失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionShopScreenAdAddSuccessEnvelopeDoc.class,
													DistributionShopScreenAdAddFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "添加成功（data 11 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"title\":\"示例广告\",\"company_id\":1,"
															+ "\"media_type\":\"image\",\"release_status\":true,\"distributor_id\":0,\"created\":1700000000}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "字段校验失败（plain Dingo 422 + errors）",
											value =
													"{\"data\":{\"message\":\"参数错误.\",\"status_code\":422,"
															+ "\"errors\":{\"title\":[\"请填写标题\"],\"media_type\":[\"必须是 image 或 video\"]}}}"),
									@ExampleObject(
											name = "fail-required",
											summary = "广告必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"广告必填\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/advertisement", name = "添加广告")
	public ResponseEntity<ApiResult<Map<String, Object>>> addAdvertisement(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeBasicConfig(request, body);
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Map<String, Object> data = shopScreenAdvertisementCreateService.addAdvertisement(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private Map<String, Object> mergeInputLikeBasicConfig(HttpServletRequest request, Map<String, Object> body) {
		String ct = request.getContentType();
		boolean jsonLike = ct != null && ct.toLowerCase().contains("application/json");
		if (jsonLike) {
			LinkedHashMap<String, Object> input = new LinkedHashMap<>(parameterMapToMap(request));
			if (body != null) {
				input.putAll(body);
			}
			return input;
		}
		return body != null ? body : new LinkedHashMap<>();
	}

	private static Map<String, Object> parameterMapToMap(HttpServletRequest request) {
		Map<String, Object> m = new LinkedHashMap<>();
		request.getParameterMap().forEach((k, v) -> {
			if (v != null && v.length > 0 && StringUtils.hasText(v[0])) {
				m.put(k, v[0]);
			}
		});
		return m;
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

	@Operation(
			summary = "删除广告",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException → 200 嵌入 422「company_id 无效」（类级 badRequest=DINGO_422）。"
							+ "路径 id：空白/非数字 → BadRequestException → 200 嵌入 422「广告 id 无效」；删除 0 行 → ResourceException → 200 嵌入 422「要删除的数据不存在」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用（@Transactional）：按 company_id + id 删除 distribution_shopscreen_advertisement 行。本方法无 @Activated。",
			operationId = "distribution.shopscreen.advertisement.delete")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true。"
								+ "失败也走 HTTP 200（plain Dingo {data:{message,status_code}}）：422（company_id 无效 / 广告 id 无效 / 要删除的数据不存在）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionShopScreenAdDeleteSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "删除成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-notexist",
											summary = "要删除的数据不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"要删除的数据不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-id",
											summary = "广告 id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"广告 id 无效\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@DeleteMapping(value = "/advertisement/{id}", name = "删除广告")
	public ResponseEntity<ApiResult<Map<String, Object>>> deleteAdvertisement(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.PATH,
							name = "id",
							required = true,
							description = "广告 ID（空白/非数字 → 422「广告 id 无效」）",
							example = "1",
							schema = @Schema(type = "string"))
					@PathVariable("id") String idRaw) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");

		String trimmed = idRaw == null ? "" : idRaw.trim();
		if (!StringUtils.hasText(trimmed)) {
			throw new BadRequestException("广告 id 无效");
		}
		long advertisementId;
		try {
			advertisementId = Long.parseLong(trimmed);
		} catch (NumberFormatException ex) {
			throw new BadRequestException("广告 id 无效");
		}

		shopScreenAdvertisementDeleteService.deleteAdvertisement(companyId, advertisementId);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "排序发布撤回",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException → 200 嵌入 422「company_id 无效」（类级 badRequest=DINGO_422）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：inputdata 必填（对象数组；非数组/元素非对象 → 422「请求体 inputdata 须为 JSON 数组，元素为对象」；空数组 → 直接成功）。"
							+ "每元素 id 必填（缺 → 422「参数有误」；不存在/更新 0 行 → 422「未查询到更新数据」）；release_status/sort 至少其一（均缺 → 422「参数有误」）；发布时已发布数 ≥3 → 422「已发布广告不能超过3条」。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 1 键 status=true。"
							+ "副作用：逐项更新 release_status/release_time/sort。本方法无 @Activated。",
			operationId = "distribution.shopscreen.advertisement.update",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "排序发布撤回入参（@FlexibleBody；inputdata 对象数组，元素 id 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionShopScreenAdUpdateBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"inputdata\":[{\"id\":1,\"release_status\":true,\"sort\":1}]}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 1 键 status=true（inputdata 空数组也成功）。"
								+ "失败也走 HTTP 200（plain Dingo {data:{message,status_code}}）：422（company_id 无效 / 请求体 inputdata 须为 JSON 数组，元素为对象 / 参数有误 / 未查询到更新数据 / 已发布广告不能超过3条）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionShopScreenAdUpdateSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "更新成功（data.status=true）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "fail-limit",
											summary = "已发布广告超限（嵌入 422）",
											value = "{\"data\":{\"message\":\"已发布广告不能超过3条\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-inputdata",
											summary = "inputdata 格式错误（嵌入 422）",
											value = "{\"data\":{\"message\":\"请求体 inputdata 须为 JSON 数组，元素为对象\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PutMapping(value = "/advertisement", name = "排序发布撤回")
	public ResponseEntity<ApiResult<Map<String, Object>>> updateAdvertisement(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Locale locale = LocaleContextHolder.getLocale();
		Map<String, Object> merged = mergeInputLikeBasicConfig(request, body);
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");

		Object raw = merged.get("inputdata");
		if (raw == null || !(raw instanceof List<?> list)) {
			throw new BadRequestException(
					messageSource.getMessage("distribution.shop_screen.advertisement.inputdata_bad_format", null, locale));
		}
		List<Map<String, Object>> items = new ArrayList<>();
		for (Object el : list) {
			if (!(el instanceof Map<?, ?> mm)) {
				throw new BadRequestException(
						messageSource.getMessage(
								"distribution.shop_screen.advertisement.inputdata_bad_format", null, locale));
			}
			items.add(toStringKeyMap(mm));
		}
		if (list.isEmpty()) {
			return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
		}
		shopScreenAdvertisementUpdateService.updateAdvertisement(companyId, items);
		return ResponseEntity.ok(ApiResult.ok(Map.of("status", Boolean.TRUE)));
	}

	@Operation(
			summary = "开屏广告列表",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException → 200 嵌入 422「company_id 无效」（类级 badRequest=DINGO_422）。"
							+ "GET query（全可选，宽松解析）：distributor_id（默认 0，非数字归 0）、page（默认 1，非法/<1 归 1）、pageSize（默认 20，非法/<1 归 20）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 恒 2 键 total_count（int）/list（广告行 11 键数组）；按 company_id + distributor_id 过滤，sort/created 倒序。"
							+ "只读查询。本方法无 @Activated。",
			operationId = "distribution.shopscreen.advertisement.list")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 恒 2 键 total_count/list（广告行 11 键）。"
								+ "失败也走 HTTP 200（Dingo {data:{message,status_code}}）：422（company_id 无效）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionShopScreenAdListSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "列表成功（data 2 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"title\":\"示例广告\","
															+ "\"company_id\":1,\"media_type\":\"image\",\"release_status\":true,\"sort\":1,\"distributor_id\":0,\"created\":1700000000}]}}"),
									@ExampleObject(
											name = "fail-company",
											summary = "company_id 无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"company_id 无效\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/advertisement", name = "开屏广告列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getAdvertisement(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(in = ParameterIn.QUERY, name = "distributor_id", required = false,
					description = "店铺 ID（默认 0；非数字归 0）", schema = @Schema(type = "string"), example = "0")
					@RequestParam(name = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(in = ParameterIn.QUERY, name = "page", required = false,
					description = "页码（默认 1；非法/<1 归 1）", schema = @Schema(type = "string"), example = "1")
					@RequestParam(name = "page", required = false) String pageRaw,
			@Parameter(in = ParameterIn.QUERY, name = "pageSize", required = false,
					description = "每页条数（默认 20；非法/<1 归 20）", schema = @Schema(type = "string"), example = "20")
					@RequestParam(name = "pageSize", required = false) String pageSizeRaw) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		long distributorId = parseQueryLongDefaultZero(distributorIdRaw);
		int page = parseQueryIntWithDefault(pageRaw, 1, 1);
		int pageSize = parseQueryIntWithDefault(pageSizeRaw, 20, 1);
		Map<String, Object> data =
				shopScreenAdvertisementListService.getAdvertisement(companyId, distributorId, page, pageSize);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseQueryLongDefaultZero(String raw) {
		if (raw == null) {
			return 0L;
		}
		String t = raw.trim();
		if (!StringUtils.hasText(t)) {
			return 0L;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException ex) {
			return 0L;
		}
	}

	private static int parseQueryIntWithDefault(String raw, int defaultValue, int minimumPositive) {
		if (raw == null) {
			return defaultValue;
		}
		String t = raw.trim();
		if (!StringUtils.hasText(t)) {
			return defaultValue;
		}
		try {
			int v = Integer.parseInt(t);
			if (v < minimumPositive) {
				return defaultValue;
			}
			return v;
		} catch (NumberFormatException ex) {
			return defaultValue;
		}
	}

	@Operation(
			summary = "保存轮播",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id（JWT）缺失/空白/非数值/≤0 → BadRequestException → 200 嵌入 422「company_id 无效」（类级 badRequest=DINGO_422）。"
							+ "请求体 @FlexibleBody Map（操作级 requestBody 声明，参数 hidden）：title/sub_title/style_params/image_list 必填（依次校验 → 422 请填写标题/请填写副标题/请填写样式参数/请选择图片）；"
							+ "style_params/image_list 接受 JSON 对象/数组或字符串（非法 JSON → 422「JSON 格式无效」）；distributor_id 可选（默认 0，非数字 → 422）；desc_status 可选；company_id/slide_id 仅更新分支可选。"
							+ "按 company_id + distributor_id 命中已有则更新（不存在 → 422「未查询到更新数据」）、否则新增。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 即保存后的轮播行（8 键）。本方法无 @Activated。",
			operationId = "distribution.shopscreen.slider.save",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "保存轮播入参（@FlexibleBody；title/sub_title/style_params/image_list 必填）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = DistributionShopScreenSliderSaveBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value =
																	"{\"title\":\"示例轮播\",\"sub_title\":\"副标题\",\"style_params\":{\"shape\":\"circle\"},"
																			+ "\"image_list\":[\"https://cdn.example.com/1.jpg\"],\"distributor_id\":1,\"desc_status\":true}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 即保存后的轮播行（8 键）。"
								+ "失败也走 HTTP 200（plain Dingo {data:{message,status_code}}）：422（company_id 无效 / 请填写标题 / 请填写副标题 / 请填写样式参数 / 请选择图片 / JSON 格式无效 / distributor_id 格式错误 / 未查询到更新数据 / slide_id 格式错误）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionShopScreenSliderSaveSuccessEnvelopeDoc.class,
													CompanysBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "保存成功（data 8 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"slide_id\":1,\"title\":\"示例轮播\",\"sub_title\":\"副标题\","
															+ "\"company_id\":1,\"distributor_id\":1,\"desc_status\":true,\"image_list\":[],\"style_params\":{\"shape\":\"circle\"}}}"),
									@ExampleObject(
											name = "fail-title",
											summary = "标题必填（嵌入 422）",
											value = "{\"data\":{\"message\":\"请填写标题\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-json",
											summary = "JSON 格式无效（嵌入 422）",
											value = "{\"data\":{\"message\":\"JSON 格式无效\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/slider", name = "保存轮播")
	public ResponseEntity<ApiResult<Map<String, Object>>> saveSlider(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = mergeInputLikeBasicConfig(request, body);
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");
		Map<String, Object> data = shopScreenSliderSaveService.saveSlider(companyId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "轮播图",
			description =
					"鉴权面 admin：AdminAuth 拦截器 + Operator JWT 过滤器（缺失/非法 → 真实 401 Dingo 信封）；"
							+ "**类级 unauthorized=true** → 控制器 JWT 属性非 Map/空 → 真实 401 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。"
							+ "company_id 缺失/空白/非数值/≤0 → BadRequestException → 200 嵌入 422「company_id 无效」（类级 badRequest=DINGO_422）。"
							+ "query distributor_id 必填（空白 → 422「distributor_id 不能为空」；非整数 → 422「distributor_id 必须为整数」；<0 → 422「distributor_id 不能小于 0」；校验失败 → plain Dingo「参数错误.」+ errors）。"
							+ "**成功为标准 ApiResult {code:200,msg:success,data}**，data 即轮播图数据行（8 键；无记录时默认载荷 7 键，无 slide_id）。"
							+ "只读查询。本方法无 @Activated。",
			operationId = "distribution.shopscreen.slider.get")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data 即轮播图数据行（8 键，slide_id 条件出现）。"
								+ "失败也走 HTTP 200（plain Dingo {data:{message,status_code,errors?}}）：422（参数错误.+errors / company_id 无效）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DistributionShopScreenSliderGetSuccessEnvelopeDoc.class,
													DistributionShopScreenSliderGetFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "轮播图成功（data 8 键行）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"slide_id\":1,\"title\":\"示例轮播\",\"sub_title\":\"\","
															+ "\"company_id\":1,\"distributor_id\":1,\"desc_status\":true,\"image_list\":[],\"style_params\":{\"shape\":\"circle\"}}}"),
									@ExampleObject(
											name = "fail-validation",
											summary = "distributor_id 校验失败（plain Dingo 422 + errors）",
											value =
													"{\"data\":{\"message\":\"参数错误.\",\"status_code\":422,"
															+ "\"errors\":{\"distributor_id\":[\"distributor_id 不能为空\"]}}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 双形态：过滤器 Dingo 信封（无 code 键，缺失/非法 Authorization 固定英文句）；"
								+ "控制器 JWT 属性非 Map/空（类级 unauthorized=true）→ 包装信封 {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
											summary = "缺失/非法 Authorization（过滤器 Dingo）",
											value =
													"{\"data\":{\"message\":\"Failed to authenticate because of bad credentials or an invalid authorization header.\","
															+ "\"status_code\":401}}"),
									@ExampleObject(
											name = "unauthorized-wrapped",
											summary = "控制器 JWT 属性非 Map/空（包装 code=401001）",
											value =
													"{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（AdminAuth 拦截器 writeForbidden）：checkUserAuth 失败"
								+ "「用户信息错误，checkUserAuth」/「登录验证错误」→ 标准 ApiResult（NON_NULL，data 省略）。",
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
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获也走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/slider", name = "轮播图")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSlider(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(
							in = ParameterIn.QUERY,
							name = "distributor_id",
							required = true,
							description = "店铺 ID（必填；空白/非整数/<0 → 422 校验失败 + errors）",
							example = "1",
							schema = @Schema(type = "string"))
					@RequestParam(name = "distributor_id", required = false) String distributorIdRaw) {
		Object rawJwt = request.getAttribute(OperatorJwtRequestAttributes.OPERATOR_JWT_USER_DATA);
		if (!(rawJwt instanceof Map<?, ?> m) || m.isEmpty()) {
			throw new UnauthorizedException(
					"Failed to authenticate because of bad credentials or an invalid authorization header.");
		}
		Map<String, Object> jwt = toStringKeyMap(m);
		long companyId = parsePositiveLongClaim(jwt, "company_id", "company_id 无效");

		Locale locale = LocaleContextHolder.getLocale();
		Map<String, List<String>> fieldErrors = new LinkedHashMap<>();
		if (distributorIdRaw == null || !StringUtils.hasText(distributorIdRaw.trim())) {
			fieldErrors.put(
					"distributor_id",
					List.of(
							messageSource.getMessage(
									"distribution.shop_screen.validation.distributor_id_required", null, locale)));
		} else {
			String t = distributorIdRaw.trim();
			if (!t.matches("^-?\\d+$")) {
				fieldErrors.put(
						"distributor_id",
						List.of(
								messageSource.getMessage(
										"distribution.shop_screen.validation.distributor_id_integer", null, locale)));
			} else {
				try {
					long v = Long.parseLong(t);
					if (v < 0L) {
						fieldErrors.put(
								"distributor_id",
								List.of(
										messageSource.getMessage(
												"distribution.shop_screen.validation.distributor_id_min", null, locale)));
					}
				} catch (NumberFormatException ex) {
					fieldErrors.put(
							"distributor_id",
							List.of(
									messageSource.getMessage(
											"distribution.shop_screen.validation.distributor_id_integer", null, locale)));
				}
			}
		}
		if (!fieldErrors.isEmpty()) {
			throw new ResourceException(
					messageSource.getMessage("distribution.shop_screen.params_error", null, locale), fieldErrors);
		}
		long distributorId = Long.parseLong(distributorIdRaw.trim());
		Map<String, Object> data = shopScreenSliderGetService.getSlider(companyId, distributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}
}
