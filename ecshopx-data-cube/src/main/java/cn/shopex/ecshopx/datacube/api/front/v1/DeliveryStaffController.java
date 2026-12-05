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

package cn.shopex.ecshopx.datacube.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.datacube.service.FrontDeliveryStaffDataService;
import cn.shopex.ecshopx.members.service.h5.H5BearerJwtClaimsService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import cn.shopex.ecshopx.datacube.api.front.v1.doc.DatacubeDeliveryStaffSuccessEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.front.v1.doc.DatacubeDeliveryStaffParam400EnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.front.v1.doc.DatacubeDeliveryStaffBizFailEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.front.v1.doc.DatacubeFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.front.v1.doc.DatacubeFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.datacube.api.front.v1.doc.DatacubeFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@FrontAuth
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		unauthorized = true)
@Tag(name = "H5-配送员统计", description = "配送员数据统计（datacube front）")
@RestController("datacubeFrontV1DeliveryStaff")
@RequestMapping("/api/v1/h5app")
public class DeliveryStaffController {

	private final FrontDeliveryStaffDataService frontDeliveryStaffDataService;

	private final H5BearerJwtClaimsService h5BearerJwtClaimsService;

	public DeliveryStaffController(
			FrontDeliveryStaffDataService frontDeliveryStaffDataService,
			H5BearerJwtClaimsService h5BearerJwtClaimsService) {
		this.frontDeliveryStaffDataService = frontDeliveryStaffDataService;
		this.h5BearerJwtClaimsService = h5BearerJwtClaimsService;
	}

	@Operation(
			summary = "配送员统计",
			description =
					"鉴权面 front：类级 @FrontAuth（拦截器 401 Dingo 401001 / 403 disabled 403001）；方法内 verify 失败或 compa"
					+ "ny_id≤0 → 401 Dingo 401001。**类级 badRequest 缺省 NONE → BadRequest 真实 HTTP 400 标准 ApiResult"
					+ "**（六种 datetype/date 校验文案）；Resource → Dingo 嵌入 422（结束日期要大于等于开始日期）。datetype 必填 y/m/d；date "
					+ "配对必填（y 整数年/m yyyy-MM/d ISO 或 yyyy-M-d、yyyy/M/d、yyyy.M.d）；Asia/Shanghai 日界。self_delivery_"
					+ "operator_id 多值（非 Long 元素跳过）；distributor_id>0 单店，否则按配送员解析店铺集合。data 恒 5 键（order_count/tota"
					+ "l_fee_count/self_delivery_fee_count/aftersales_count/refund_fee_count；BigDecimal 金额）。只读。",
			operationId = "h5app.wxapp.datacube.Deliverystaffdata",
			parameters = {
				@Parameter(name = "distributor_id", in = ParameterIn.QUERY,
						description = "店铺 id（>0 单店；否则按配送员解析店铺集合）", example = "10", schema = @Schema(type = "integer")),
				@Parameter(name = "datetype", in = ParameterIn.QUERY, required = true,
						description = "统计粒度（y/m/d；缺失 → 真实 400）", example = "d", schema = @Schema(type = "string")),
				@Parameter(name = "date", in = ParameterIn.QUERY, required = true,
						description = "日期（y 整数年；m yyyy-MM；d ISO/yyyy-M-d/yyyy/M/d/yyyy.M.d）", example = "2026-01-01", schema = @Schema(type = "string")),
				@Parameter(name = "self_delivery_operator_id", in = ParameterIn.QUERY,
						description = "配送员 id 多值（非 Long 元素跳过）", example = "1", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=统计恒 5 键。业务失败：data.status_code=422（结束日期要大于等于开始日期）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													DatacubeDeliveryStaffSuccessEnvelopeDoc.class,
													DatacubeDeliveryStaffBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "统计结果（5 键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"order_count\":3,\"total_fee_count\":300,\"self_delivery_fee_count\":15,\"aftersales_count\":1,\"refund_fee_count\":100}}"),
									@ExampleObject(
											name = "fail-range",
											summary = "日期区间非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"结束日期要大于等于开始日期\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400（**badRequest=NONE 标准 ApiResult**）：datetype/date 六种校验文案。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DatacubeDeliveryStaffParam400EnvelopeDoc.class),
								examples = {
										@ExampleObject(
												name = "fail-datetype",
												value = "{\"code\":400,\"msg\":\"缺少必填字段: datetype\"}"),
										@ExampleObject(
												name = "fail-date-format",
												value = "{\"code\":400,\"msg\":\"date 与 datetype=m 不匹配，应为 yyyy-MM 格式\"}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器或方法内 verify/company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DatacubeFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器）：JWT claims.disabled → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DatacubeFrontDisabled403EnvelopeDoc.class),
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
								schema = @Schema(implementation = DatacubeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/datacube/Deliverystaffdata", name = "配送员统计")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDeliveryStaffData(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) Long distributorId,
			@Parameter(hidden = true) @RequestParam(required = false) String datetype,
			@Parameter(hidden = true) @RequestParam(required = false) String date,
			@Parameter(hidden = true) @RequestParam(name = "self_delivery_operator_id", required = false) List<String> selfDeliveryOperatorId) {
		h5BearerJwtClaimsService.verifyAndExtractClaims(request)
				.orElseThrow(() -> new UnauthorizedException("Unable to authenticate user."));
		long companyId = resolveCompanyId(request);
		if (companyId <= 0) {
			throw new UnauthorizedException("Unable to authenticate user.");
		}
		List<Long> operatorIds = parseOperatorIds(selfDeliveryOperatorId);
		Long distributorParam = (distributorId != null && distributorId > 0) ? distributorId : null;
		return ResponseEntity.ok(
				frontDeliveryStaffDataService.getDeliveryStaffData(companyId, operatorIds, datetype, date, distributorParam));
	}

	private static long resolveCompanyId(HttpServletRequest request) {
		Object cidAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		if (cidAttr instanceof Number n) {
			return n.longValue();
		}
		if (cidAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				return Long.parseLong(s.trim());
			} catch (NumberFormatException ignored) {
				return 0L;
			}
		}
		return 0L;
	}

	private static List<Long> parseOperatorIds(List<String> raw) {
		if (raw == null || raw.isEmpty()) {
			return List.of();
		}
		List<Long> out = new ArrayList<>();
		for (String s : raw) {
			if (s == null) {
				continue;
			}
			String t = s.trim();
			if (t.isEmpty()) {
				continue;
			}
			try {
				out.add(Long.parseLong(t));
			} catch (NumberFormatException ignored) {
				// skip tokens that do not parse as Long
			}
		}
		return out;
	}

	@Operation(
			summary = "配送员统计详情",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（缺失/无效 → 真实 401 Dingo {code:401001}；claims.disabled → 真实 403 Dingo {code:403001}）。"
					+ "**桩端点**：方法体仅返回 HTTP 200 空响应体（ResponseEntity<Void>），无入参、不读取 JWT 属性、无任何业务逻辑/副作用。"
					+ "类级 DINGO/unauthorized=true、badRequest 缺省 NONE（本方法均不触发）。",
			operationId = "h5app.wxapp.datacube.DeliverystaffdataDetail"
			)
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200 **空响应体**（桩端点，无 JSON）。"),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：H5 Bearer JWT 缺失/无效/过期 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DatacubeFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = DatacubeFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案「服务器内部错误」。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = DatacubeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/datacube/DeliverystaffdataDetail", name = "配送员统计详情")
	public ResponseEntity<Void> getDeliverystaffdataDetail() {
		return ResponseEntity.ok().build();
	}
}
