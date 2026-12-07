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

package cn.shopex.ecshopx.theme.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontMemberCenterShareBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontMemberCenterShareSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.theme.service.MemberCenterShareSetService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Collections;

@Tag(name = "H5-会员中心分享", description = "H5/wxapp 会员中心分享文案与分享图设置查询")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RequiredArgsConstructor
@RestController("themeFrontV1MemberCenterShare")
@RequestMapping("/api/v1/h5app/wxapp/memberCenterShare")
public class MemberCenterShareController {

	private final MemberCenterShareSetService memberCenterShareSetService;

	@Operation(
			summary = "会员中心分享",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（匿名可访问，不校验会员 JWT，也不校验禁用）。无 body。"
							+ "**company_id 双路解析**：请求带 H5 claims 属性时取 H5_COMPANY_ID"
							+ "（缺失/空白/非数字/≤0 → BadRequestException「缺少company_id」→ **嵌入 400**）；"
							+ "**无 claims（匿名）时取 query company_id**（缺省/空白 → 显式 422 的 BadRequestException → "
							+ "**嵌入 422**，同一文案）。类级 badRequest=DINGO_400，两者 **HTTP 均为 200**。"
							+ "**匿名且 company_id 非数字或 ≤0 不报错，直接返回 data=[]**。"
							+ "**成功为标准 ApiResult，data 为联合形态**：按 company_id 命中配置 → **8 键对象**；"
							+ "**查无配置 → 空数组 []**（不是 {}）。"
							+ "share_pic_wechatapp/share_pic_h5 为 null 时归一空串。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.membercentershare.getinfo",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（**仅匿名分支读取**：缺省/空白 → 嵌入 422「缺少company_id」；"
								+ "非数字或 ≤0 → data=[]；带 claims 时本参数被忽略，改用 H5_COMPANY_ID 属性）",
						example = "38", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 为 8 键对象或空数组 []。"
								+ "失败同 200：{data:{message:\"缺少company_id\",status_code:422|400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ThemeFrontMemberCenterShareSuccessEnvelopeDoc.class,
									ThemeFrontMemberCenterShareBadRequestEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中配置（8 键对象）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"theme_member_center_share_id\":3,\"company_id\":38,"
															+ "\"share_title\":\"会员中心\",\"share_description\":\"快来看看我的会员权益\","
															+ "\"share_pic_wechatapp\":\"https://cdn.example.com/share/wxapp.png\","
															+ "\"share_pic_h5\":\"https://cdn.example.com/share/h5.png\","
															+ "\"created\":1764892800,\"updated\":1764892800}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无配置 / 匿名 company_id 非法（**空数组而非 {}**）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-anonymous-missing",
											summary = "匿名未传 company_id（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少company_id\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-claims-no-company",
											summary = "有 claims 但公司属性缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少company_id\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThemeFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/getInfo", name = "会员中心分享")
	public ApiResult<Object> getInfo(@Parameter(hidden = true) HttpServletRequest request) {
		Object payload;
		if (request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS) != null) {
			long companyId = parseCompanyIdForValidator(request);
			payload = memberCenterShareSetService.getInfo(companyId);
		} else {
			String raw = request.getParameter("company_id");
			if (raw == null || !StringUtils.hasText(raw.trim())) {
				throw new BadRequestException("缺少company_id", 422);
			}
			String trimmed = raw.trim();
			try {
				long companyId = Long.parseLong(trimmed);
				payload = companyId <= 0L
						? Collections.emptyList()
						: memberCenterShareSetService.getInfo(companyId);
			} catch (NumberFormatException ex) {
				payload = Collections.emptyList();
			}
		}
		return ApiResult.ok(payload);
	}

	private long parseCompanyIdForValidator(HttpServletRequest request) {
		Object cid = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		if (cid == null) {
			throw new BadRequestException("缺少company_id");
		}
		long result;
		if (cid instanceof Number n) {
			result = n.longValue();
		} else if (cid instanceof String s) {
			if (!StringUtils.hasText(s)) {
				throw new BadRequestException("缺少company_id");
			}
			try {
				result = Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException("缺少company_id");
			}
		} else {
			try {
				result = Long.parseLong(String.valueOf(cid).trim());
			} catch (NumberFormatException ex) {
				throw new BadRequestException("缺少company_id");
			}
		}
		if (result <= 0L) {
			throw new BadRequestException("缺少company_id");
		}
		return result;
	}
}
