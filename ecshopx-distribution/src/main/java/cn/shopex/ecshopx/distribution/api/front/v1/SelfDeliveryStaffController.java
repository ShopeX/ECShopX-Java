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

package cn.shopex.ecshopx.distribution.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.distribution.service.SelfDeliveryStaffDistributorService;
import cn.shopex.ecshopx.distribution.service.SelfDeliveryStaffListService;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionSelfDeliveryShopsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionSelfDeliveryListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.distribution.api.front.v1.doc.DistributionFrontServerErrorEnvelopeDoc;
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
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@Tag(name = "H5-自配送员", description = "自配送员店铺/配送单列表（distribution selfdelivery front）")
@RestController("distributionFrontV1SelfDeliveryStaff")
@RequestMapping("/api/v1/h5app")
public class SelfDeliveryStaffController {

	private final SelfDeliveryStaffDistributorService selfDeliveryStaffDistributorService;
	private final SelfDeliveryStaffListService selfDeliveryStaffListService;
	private final LangueProperties langueProperties;

	public SelfDeliveryStaffController(
			SelfDeliveryStaffDistributorService selfDeliveryStaffDistributorService,
			SelfDeliveryStaffListService selfDeliveryStaffListService,
			LangueProperties langueProperties) {
		this.selfDeliveryStaffDistributorService = selfDeliveryStaffDistributorService;
		this.selfDeliveryStaffListService = selfDeliveryStaffListService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "自配送员店铺列表",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / disabled 403 Dingo "
					+ "403001）；H5_COMPANY_ID/claims.company_id 均无效 → 401。self_delivery_operator_id 多值（正"
					+ " Long 去重保序；非法/非正跳过）；**解析后为空 → data=[]**。链路：ids → self_delivery_staff 账号（≤500，cre"
					+ "ated DESC）→ distributor_ids JSON 收集店铺集合（空 → {list:[],total_count:0}）→ 店铺查询（**LIM"
					+ "IT 100**，created DESC+distributor_id ASC；total_count 为 count 可超 100）。行=原始 toApiR"
					+ "ow 73 键（**mobile/contact 解密明文**；rate Integer/is_* 未归一）+ 条件 *_lang。类级 DINGO_400：c"
					+ "ompanyId≤0 → 嵌入 400 参数company_id错误（resolveCompanyId 已拦，防御性）。只读。",
			operationId = "h5app.wxapp.selfdelivery.getDistributorList",
			parameters = {
				@Parameter(name = "self_delivery_operator_id", in = ParameterIn.QUERY,
						description = "自配送员 operator id 多值（正 Long 去重；全非法/缺失 → data=[]）", example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 二态（{list,total_count} / ids 空 []）。行 example 为节选代表键（完整 73 键见 DistributionRawDistributorInfoRow，本路径 mobile/contact 解密）。业务失败：data.status_code=400（参数company_id错误，防御性）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionSelfDeliveryShopsSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "店铺命中（行节选）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[{\"distributor_id\":1,\"name\":\"示"
											+ "例店铺\",\"mobile\":\"13800138000\",\"contact\":\"张三\",\"rate\":5,\"is_ziti\":1,\"is_valid"
											+ "\":\"true\"}],\"total_count\":1}}"),
									@ExampleObject(
											name = "success-empty-ids",
											summary = "ids 缺失/全非法（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "success-empty-shops",
											summary = "无关联店铺（{list:[],total_count:0}）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":[],\"total_count\":0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或 company_id 解析失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = DistributionFrontDisabled403EnvelopeDoc.class),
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
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/selfdelivery/getDistributorList", name = "自配送员店铺列表")
	public ResponseEntity<ApiResult<Object>> getSelfDeliveryStaffDistributor(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "self_delivery_operator_id", required = false) List<String> selfDeliveryOperatorIdRaw) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		String requestLangTag = RequestLangTag.current(langueProperties);
		List<Long> parsed = parseSelfDeliveryOperatorIds(selfDeliveryOperatorIdRaw);
		if (CollectionUtils.isEmpty(parsed)) {
			return ResponseEntity.ok(ApiResult.ok(List.of()));
		}
		Map<String, Object> body =
				selfDeliveryStaffDistributorService.getSelfDeliveryStaffDistributor(companyId, parsed, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "自配送列表",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（拦截器 401 Dingo 401001 / disabled 403 Dingo "
					+ "403001）；company_id 解析失败 → 401。self_delivery_operator_id 多值（正 Long 去重；**空 → 查全部 s"
					+ "elf_delivery_staff**，区别 getDistributorList 的空 []）。账号 ≤500 created DESC（total_cou"
					+ "nt 为 count 可超 500）。行=operatorToResponseRow 24 键（**mobile/contact 加密原样、password 哈"
					+ "希原样透出**）+ role_data 恒在（8 键角色行，permission JSON 解码）+ self_delivery 合并条件 7 键（distri"
					+ "butor_id/shop_id/staff_attribute/staff_no/staff_type/payment_method/payment_fee；"
					+ "created/updated 覆盖）+ 条件 *_lang 3 种（username/contact/split_ledger_info，主字段同时覆盖）。恒"
					+ " {total_count,list}。类级 DINGO_400：companyId≤0 → 嵌入 400 参数 company_id 错误（防御性）。只读。",
			operationId = "h5app.wxapp.selfdelivery.list",
			parameters = {
				@Parameter(name = "self_delivery_operator_id", in = ParameterIn.QUERY,
						description = "自配送员 operator id 多值（正 Long 去重；空 → 全部 self_delivery_staff）", example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data 恒 {total_count,list}。行 example 为节选代表键（完整键集见 DistributionSelfDeliveryStaffRow）。业务失败：data.status_code=400（参数 company_id 错误，防御性）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionSelfDeliveryListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "账号命中（行节选含 role_data 与合并键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"operator_id\""
											+ ":1,\"login_name\":\"staff01\",\"operator_type\":\"self_delivery_staff\",\"company_id\":1"
											+ "1,\"username\":\"张三\",\"distributor_ids\":[{\"distributor_id\":1}],\"role_data\":[{\"rol"
											+ "e_id\":3,\"company_id\":11,\"distributor_id\":1,\"role_name\":\"配送员\",\"role_source\":\""
											+ "custom\",\"permission\":null,\"created\":1767225600,\"updated\":1767225600}],\"distribut"
											+ "or_id\":1,\"shop_id\":0,\"staff_no\":\"SD001\",\"staff_type\":\"full_time\",\"payment_me"
											+ "thod\":\"monthly\",\"payment_fee\":300,\"created\":1767225600,\"updated\":1767225600}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无账号（{total_count:0,list:[]}）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或 company_id 解析失败 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DistributionFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = DistributionFrontDisabled403EnvelopeDoc.class),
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
								schema = @Schema(implementation = DistributionFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/selfdelivery/list", name = "自配送列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getSelfDeliveryList(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "self_delivery_operator_id", required = false) List<String> selfDeliveryOperatorIdRaw) {
		Map<String, Object> claims = readH5AuthClaimsMap(request);
		long companyId = resolveCompanyId(request, claims);
		String requestLangTag = RequestLangTag.current(langueProperties);
		List<Long> parsed = parseSelfDeliveryOperatorIds(selfDeliveryOperatorIdRaw);
		Map<String, Object> body =
				selfDeliveryStaffListService.getSelfDeliveryList(companyId, parsed, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	private static List<Long> parseSelfDeliveryOperatorIds(List<String> raw) {
		if (CollectionUtils.isEmpty(raw)) {
			return List.of();
		}
		LinkedHashSet<Long> set = new LinkedHashSet<>();
		for (String s : raw) {
			if (s == null) {
				continue;
			}
			String t = s.trim();
			if (t.isEmpty()) {
				continue;
			}
			try {
				long v = Long.parseLong(t);
				if (v > 0L) {
					set.add(v);
				}
			} catch (NumberFormatException ignored) {
				// skip invalid entries
			}
		}
		return new ArrayList<>(set);
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> readH5AuthClaimsMap(HttpServletRequest request) {
		Object attr = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (attr instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		return Collections.emptyMap();
	}

	private static long resolveCompanyId(HttpServletRequest request, Map<String, Object> claims) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long fromAttr = parsePositiveLongOrZero(companyAttr);
		if (fromAttr > 0L) {
			return fromAttr;
		}
		long fromClaims = parsePositiveLongOrZero(claims != null ? claims.get("company_id") : null);
		if (fromClaims > 0L) {
			return fromClaims;
		}
		throw new UnauthorizedException("Unable to authenticate user.");
	}

	private static long parsePositiveLongOrZero(Object v) {
		if (v == null) {
			return 0L;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		if (v instanceof String s && StringUtils.hasText(s)) {
			try {
				return Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				return 0L;
			}
		}
		try {
			return Long.parseLong(String.valueOf(v).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}
}
