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

package cn.shopex.ecshopx.aftersales.api.front.v1;

import cn.shopex.ecshopx.aftersales.service.AftersalesReasonSaveService;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.WxappMemberAuthAttributes;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontReasonListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontReasonCompany400EnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontDisabledDingoEnvelopeDoc;
import cn.shopex.ecshopx.aftersales.api.front.v1.doc.AftersalesFrontServerErrorEnvelopeDoc;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
@Tag(name = "H5-售后原因", description = "售后原因配置读取（aftersales reason front）")
@RestController("reasonFrontV1")
@RequestMapping("/api/v1/h5app")
public class ReasonController {

	private final AftersalesReasonSaveService aftersalesReasonSaveService;

	public ReasonController(AftersalesReasonSaveService aftersalesReasonSaveService) {
		this.aftersalesReasonSaveService = aftersalesReasonSaveService;
	}

	@Operation(
			summary = "获取售后原因列表",
			description =
					"鉴权面 front：类级 @FrontAuth H5 Bearer JWT（401 Dingo 401001 / 403 disabled 403001）；身份 WxappMe"
					+ "mberAuthAttributes 优先、H5_AUTH_CLAIMS 兜底（非 Map → 401）；JWT company_id 缺失/非数字 → BadRequestE"
					+ "xception → **嵌入 400 企业id必填**（DINGO_400）。country_code 缺省 zh-CN（trim；**zh 值走无语言后缀 Redis ke"
					+ "y** aftersalesreason_{companyId}，其他 → aftersalesreason_{lang}{companyId}）。**data 直接为字符串数"
					+ "组**：Redis 无值/空白/null串/0串/空数组 → front 缺省 4 条（物流破损/产品描述与实物不符/质量问题/皮肤过敏）；非数组/含非文本元素/非法 JSON"
					+ " → []。只读无副作用；无业务 422。",
			operationId = "h5app.wxapp.aftersales.reason.list",
			parameters = {
				@Parameter(name = "country_code", in = ParameterIn.QUERY,
						description = "语言标签（缺省 zh-CN；zh → 无语言后缀 key；其他值拼接进 Redis key）", example = "zh-CN", schema = @Schema(type = "string", defaultValue = "zh-CN"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=字符串数组（配置或缺省 4 条或 []）。业务失败：data.status_code=400（企业id必填，DINGO_400）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													AftersalesFrontReasonListSuccessEnvelopeDoc.class,
													AftersalesFrontReasonCompany400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-default",
											summary = "无配置（front 缺省 4 条）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[\"物流破损\",\"产品描述与实物不符\",\"质量问题\",\"皮肤过敏\"]}"),
									@ExampleObject(
											name = "success-empty",
											summary = "配置非法/非文本元素（data=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-company",
											summary = "JWT company_id 缺失/非数字（嵌入 400）",
											value = "{\"data\":{\"message\":\"企业id必填\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401 两来源：FrontAuth 拦截器；controller mergeAuth 属性非 Map。均为 Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = AftersalesFrontDisabledDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；Redis 连接异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AftersalesFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(
			value = "/wxapp/aftersales/reason/list",
			name = "获取售后原因列表",
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<List<String>>> getSreasonList(
			@Parameter(hidden = true) @RequestParam(value = "country_code", required = false) String countryCode,
			@Parameter(hidden = true) HttpServletRequest request) {
		String lang;
		if (countryCode == null || countryCode.trim().isEmpty()) {
			lang = "zh-CN";
		} else {
			lang = countryCode.trim();
		}
		Map<String, Object> auth = mergeAuth(request);
		long companyId = parseLongStrict(auth.get("company_id"), "企业id必填");
		List<String> list = aftersalesReasonSaveService.getSreasonList(companyId, lang, false);
		return ResponseEntity.ok(ApiResult.ok(list));
	}

	private Map<String, Object> mergeAuth(HttpServletRequest request) {
		Object rawAuth = request.getAttribute(WxappMemberAuthAttributes.REQUEST_ATTR);
		if (rawAuth == null) {
			rawAuth = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		}
		if (!(rawAuth instanceof Map<?, ?> authRaw)) {
			throw new UnauthorizedException("未登录");
		}
		Map<String, Object> auth = new LinkedHashMap<>();
		for (Map.Entry<?, ?> e : authRaw.entrySet()) {
			auth.put(String.valueOf(e.getKey()), e.getValue());
		}
		return auth;
	}

	private static long parseLongStrict(Object o, String absentMessage) {
		if (o == null) {
			throw new BadRequestException(absentMessage);
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		String s = String.valueOf(o).trim();
		if (!StringUtils.hasText(s)) {
			throw new BadRequestException(absentMessage);
		}
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			throw new BadRequestException(absentMessage);
		}
	}
}
