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

package cn.shopex.ecshopx.employeepurchase.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.employeepurchase.service.StoreHomePageFrontDetailService;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeStoreHomeDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeActivityBizFailEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.employeepurchase.api.front.v1.doc.EmployeeFrontServerErrorEnvelopeDoc;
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
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-内购店铺主页", description = "内购店铺主页装修详情（employee-purchase store-home-page front）")
@RestController("employeepurchaseStoreHomePageFrontV1")
@RequestMapping("/api/v1/h5app")
public class StoreHomePageFrontController {

	private final H5BearerJwtClaimsService h5BearerJwtClaimsService;
	private final StoreHomePageFrontDetailService storeHomePageFrontDetailService;

	public StoreHomePageFrontController(
			H5BearerJwtClaimsService h5BearerJwtClaimsService,
			StoreHomePageFrontDetailService storeHomePageFrontDetailService) {
		this.h5BearerJwtClaimsService = h5BearerJwtClaimsService;
		this.storeHomePageFrontDetailService = storeHomePageFrontDetailService;
	}

	@Operation(
			summary = "获取内购店铺主页装修详情",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）+ 方法内 verify 失败/company_id 缺陷 → 真实 401 401001；claims.disabled → 真实 401 401002；**user_id 缺失/非法回落 0 不报错**。"
					+ "id（path）必填正 Long（缺失/非数字/≤0 → 嵌入 422 id 无效）；行不存在或 distributor_id>0 且与行店铺不符 → 422 未查询到数据。"
					+ "distributor_id/e_activity_id 宽松解析（非法 → 0）。data 15 固定键：基础行 10 键（字符串 null → 空串；page_share_imageUrl 混合大小写键名）+ weapp_customize_page_id（可 null）+ 模板解析三键（resolved_pages_template_id/template_meta 4 键/pages_template_record 20 键，未命中均 null）+ page_template_detail（恒 {list,config}；组件行 6 键，params 动态键恒追加 user_id/distributor_id/e_activity_id）。"
					+ "模板解析候选：原名+yykweishop 兜底 × 店铺 distributor_index/店铺 index/平台 index，status=1 优先；装修分支：自定义页（wechat v1.0.1/shop_N）优先，其次模板装修（theme v1.0.2）。"
					+ "下游失败（嵌入 422）：模版ID错误 / 装修配置格式无效。只读。",
			operationId = "h5app.wxapp.employeepurchase.store.home.page.detail",
			parameters = {
				@Parameter(name = "id", in = ParameterIn.PATH, required = true,
						description = "店铺主页 id（必填正 Long；缺失/非数字/≤0 → 嵌入 422 id 无效）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "访问店铺 id（宽松 int 非法→0；>0 且与行店铺不符 → 422 未查询到数据）", example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(name = "e_activity_id", in = ParameterIn.QUERY,
						description = "内购活动 id（宽松 Long 非法→0；透传装修组件 params.e_activity_id）", example = "5", schema = @Schema(type = "string", defaultValue = "0"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=15 固定键（模板未命中三键 null；装修空态双空数组）。业务失败：HTTP 200 嵌入 422 {data:{message,status_code}}（id 无效/未查询到数据/模版ID错误/装修配置格式无效，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													EmployeeStoreHomeDetailSuccessEnvelopeDoc.class,
													EmployeeActivityBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中模板（record 20 键全量；装修空态）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"store_home_page_id\":1,\"company_id\":11,\""
											+ "distributor_id\":0,\"page_name\":\"内购首页\",\"page_description\":\"\",\"page_share_title\""
											+ ":\"\",\"page_share_desc\":\"\",\"page_share_imageUrl\":\"\",\"template_name\":\"yykweis"
											+ "hop\",\"is_open\":1,\"weapp_customize_page_id\":null,\"resolved_pages_template_id\":101,"
											+ "\"template_meta\":{\"template_title\":\"默认首页模板\",\"template_pic\":\"\",\"weapp_pages\":\""
											+ "index\",\"status\":1},\"pages_template_record\":{\"pages_template_id\":101,\"company_id"
											+ "\":11,\"regionauth_id\":0,\"distributor_id\":0,\"template_name\":\"yykweishop\",\"templa"
											+ "te_title\":\"默认首页模板\",\"template_pic\":\"\",\"template_type\":0,\"element_edit_status\":"
											+ "2,\"status\":1,\"timer_status\":2,\"timer_time\":0,\"template_status_modify_time\":0,\"w"
											+ "eapp_pages\":\"index\",\"template_content\":\"[]\",\"lang\":\"zh-CN\",\"template_name_la"
											+ "ng\":{\"zh-CN\":\"yykweishop\"},\"template_title_lang\":{\"zh-CN\":\"默认首页模板\"},\"templat"
											+ "e_content_lang\":{\"zh-CN\":\"[]\"},\"regionauth_name\":\"\"},\"page_template_detail\":{"
											+ "\"list\":[],\"config\":[]}}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "行不存在/店铺不符（嵌入 422）",
											value = "{\"data\":{\"message\":\"未查询到数据\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两形态：FrontAuth 拦截器/方法内 verify/company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}；方法内 claims.disabled → Dingo {data:{message:该账号已被禁用.,code:401002,status_code:401}}。user_id 缺失不产生 401。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"),
										@ExampleObject(
												name = "disabled-401",
												summary = "方法内 disabled（401002）",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":401002,\"status_code\":401}}")
								})),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EmployeeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping("/wxapp/employeepurchase/store-home-page/{id}")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @PathVariable("id") String id,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false, defaultValue = "0") String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "e_activity_id", required = false, defaultValue = "0") String eActivityIdRaw) {
		Map<String, Object> claims =
				h5BearerJwtClaimsService
						.verifyAndExtractClaims(request)
						.orElseThrow(() -> new UnauthorizedException("无权访问该API,非法访问！"));
		if (isAccountDisabled(claims.get("disabled"))) {
			throw new UnauthorizedException("该账号已被禁用.");
		}

		long companyId = parseCompanyIdFromClaims(claims);
		long userId = parseUserIdFromClaims(claims);
		long storeHomePageId = parseRequiredPositiveLong(id, "id 无效");
		int authDistributorId = parseIntFlexible(distributorIdRaw, 0);
		long eActivityId = parseLongFlexible(eActivityIdRaw, 0L);

		Map<String, Object> data =
				storeHomePageFrontDetailService.getDetailForFront(
						companyId, authDistributorId, storeHomePageId, userId, eActivityId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long parseCompanyIdFromClaims(Map<String, Object> claims) {
		Object co = claims.get("company_id");
		if (co instanceof Number n) {
			long v = n.longValue();
			if (v <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return v;
		}
		try {
			long v = Long.parseLong(co.toString().trim());
			if (v <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
	}

	private static long parseUserIdFromClaims(Map<String, Object> claims) {
		Object claimUid = claims.get("user_id");
		if (claimUid == null) {
			return 0L;
		}
		if (claimUid instanceof Number n) {
			return Math.max(0L, n.longValue());
		}
		try {
			return Math.max(0L, Long.parseLong(claimUid.toString().trim()));
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static boolean isAccountDisabled(Object v) {
		if (v == null) {
			return false;
		}
		if (Boolean.TRUE.equals(v)) {
			return true;
		}
		String s = v.toString().trim();
		return "1".equals(s) || "true".equalsIgnoreCase(s);
	}

	private static long parseRequiredPositiveLong(String raw, String message) {
		if (!StringUtils.hasText(raw)) {
			throw new ResourceException(message);
		}
		try {
			long v = Long.parseLong(raw.trim());
			if (v <= 0L) {
				throw new ResourceException(message);
			}
			return v;
		} catch (NumberFormatException e) {
			throw new ResourceException(message);
		}
	}

	private static long parseLongFlexible(String raw, long defaultVal) {
		if (!StringUtils.hasText(raw)) {
			return defaultVal;
		}
		try {
			return Long.parseLong(raw.trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	private static int parseIntFlexible(String raw, int defaultVal) {
		if (!StringUtils.hasText(raw)) {
			return defaultVal;
		}
		try {
			return Integer.parseInt(raw.trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}
}
