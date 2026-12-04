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

package cn.shopex.ecshopx.companys.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.companys.domain.CurrencyExchangeRate;
import cn.shopex.ecshopx.companys.service.currency.CompanyDefaultCurrencyService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysDefaultCurrencySuccessEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysDefaultCurrencyBizFailEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.companys.api.front.v1.doc.CompanysFrontServerErrorEnvelopeDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = true)
@FrontNoAuth
@Tag(name = "H5-货币", description = "H5 默认货币配置（companys currency front）")
@RestController("companysFrontV1CurrencyWxapp")
@RequestMapping("/api/v1/h5app")
public class CurrencyController {

	private static final String MSG_H5_COMPANY_UNAUTHORIZED = "无权访问该API,非法访问！";

	private final CompanyDefaultCurrencyService companyDefaultCurrencyService;

	public CurrencyController(CompanyDefaultCurrencyService companyDefaultCurrencyService) {
		this.companyDefaultCurrencyService = companyDefaultCurrencyService;
	}

	@Operation(
			summary = "默认货币配置",
			description =
					"鉴权面 front 公开（类级 @FrontNoAuth，security=[]）：H5_COMPANY_ID 缺陷 → 401 Dingo 401001。无业务入参。本租户 "
					+ "is_default=true 货币行 LIMIT 1；**GET 但含初始化副作用**：无行 → INSERT CNY/中国人民币/￥/rate 1.0 后重查（仍无 → 4"
					+ "22 默认货币初始化失败）。data 8 键上限（putIfNonNull：null 键省略；rate 整值 → 整数 JSON）。",
			operationId = "h5app.wxapp.currencyGetDefault",
			parameters = {
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=默认货币 8 键上限（null 键省略）。失败：data.status_code=422（默认货币初始化失败）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													CompanysDefaultCurrencySuccessEnvelopeDoc.class,
													CompanysDefaultCurrencyBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "默认 CNY（rate 整数化；use_platform null 省略）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":1,\"company_id\":1,\"currency\":\"CNY\",\"title\":\"中国人民币\",\"symbol\":\"￥\",\"rate\":1,\"is_default\":true}}"),
									@ExampleObject(
											name = "fail-init",
											summary = "初始化失败（嵌入 422）",
											value = "{\"data\":{\"message\":\"默认货币初始化失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名解析失败或方法内 company_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/wxapp/currencyGetDefault", name = "默认货币配置")
	public ResponseEntity<ApiResult<Map<String, Object>>> getDefaultCurrency(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requirePositiveH5CompanyId(request);
		CurrencyExchangeRate row = companyDefaultCurrencyService.getCur(companyId);
		Map<String, Object> data = companyDefaultCurrencyService.toCurResponseMap(row);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static long requirePositiveH5CompanyId(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
			}
		} else {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException(MSG_H5_COMPANY_UNAUTHORIZED);
		}
		return companyId;
	}
}
