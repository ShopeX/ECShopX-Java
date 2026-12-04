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

package cn.shopex.ecshopx.adapay.api.front.v1;

import cn.shopex.ecshopx.adapay.service.AdapayBankCodesQueryService;
import cn.shopex.ecshopx.adapay.web.AdapayPromoterFrontRequestMerge;
import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayBankListGetSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayFrontNoAuthUnauthorizedEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayBankListPostBodyDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayBankListPostSuccessEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayFrontAuthUnauthorizedEnvelopeDoc;
import cn.shopex.ecshopx.adapay.api.front.v1.doc.AdapayFrontAuthDisabledEnvelopeDoc;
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
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@Tag(name = "H5-AdaPay账户", description = "AdaPay 支付账户与银行列表（adapay front）")
@RestController("adapayAccountFrontV1")
@RequestMapping("/api/v1/h5app/wxapp/adapay")
public class AccountController {

	private final AdapayBankCodesQueryService adapayBankCodesQueryService;

	public AccountController(AdapayBankCodesQueryService adapayBankCodesQueryService) {
		this.adapayBankCodesQueryService = adapayBankCodesQueryService;
	}

	@Operation(
			summary = "获取银行列表",
			description =
					"鉴权面 front 公开（@FrontNoAuth，security=[] 覆盖分组默认 FrontToken）：有效 H5 Bearer JWT → 放行（无效 JWT 静默"
					+ "降级匿名）；否则匿名 company_id 解析链：appid（query 或 authorizer-appid header；wx 前缀查微信授权方，否则支付宝小程序）→ 非"
					+ " saas 固定 system-companys-id / saas 主租户 → query company_id（正整数）→ Origin 域名解析；全失败 → 真实 401"
					+ " Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（类级 unau"
					+ "thorized=true）。本端点业务**不消费 company_id（银行码表全表，无租户过滤）**，解析仅拦截器门槛。page/page_size 非数字/空白 → 缺省"
					+ " 1/20（宽松解析不报错）；**page_size≤0 → 全量返回**。bank_name trim 非空 → **contains LIKE %name%（不转义）**。"
					+ "data 恒 2 键 {total_count,list}，行 3 键 {id,bank_name,bank_code}；无排序。只读无副作用；无 @ShopLog；无业务失败"
					+ "分支（类级 DINGO_400 本端点不触发）。",
			operationId = "h5app.wxapp.adapay.bank.list.get",
			parameters = {
				@Parameter(name = "page", in = ParameterIn.QUERY,
						description = "页码（非数字/空白 → 1；page_size≤0 时忽略）", example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(name = "page_size", in = ParameterIn.QUERY,
						description = "每页条数（非数字/空白 → 20；≤0 → 全量返回）", example = "20", schema = @Schema(type = "string", defaultValue = "20")),
				@Parameter(name = "bank_name", in = ParameterIn.QUERY,
						description = "银行名过滤（trim 非空 → contains LIKE %name%，不转义）", example = "工商", schema = @Schema(type = "string")),
				@Parameter(name = "appid", in = ParameterIn.QUERY,
						description = "鉴权隐含：小程序 appid（匿名 company_id 解析第一优先；也可用 authorizer-appid header）", example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = ParameterIn.QUERY,
						description = "鉴权隐含：公司 id（正整数；appid 与固定公司配置缺席时生效；本端点业务不消费）", example = "1", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}（行 3 键）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayBankListGetSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（total_count + list 3 键行）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"bank"
					+ "_name\":\"中国工商银行\",\"bank_code\":\"01020000\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontNoAuth 拦截器）：匿名 company_id 解析全失败（appid 查不到公司 / 无固定公司配置且 query company_id 无效且 Origin 域名解析失败）→ Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayFrontNoAuthUnauthorizedEnvelopeDoc.class),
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
								schema = @Schema(implementation = AdapayFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/bank/list", name = "获取银行列表")
	@FrontNoAuth
	public ResponseEntity<ApiResult<Map<String, Object>>> getBanksListsGet(
			@Parameter(hidden = true) @RequestParam(value = "page", required = false) String page,
			@Parameter(hidden = true) @RequestParam(value = "page_size", required = false) String pageSize,
			@Parameter(hidden = true) @RequestParam(value = "bank_name", required = false) String bankName) {
		ParsedBankListInputs in = parseQueryBankListInputs(page, pageSize, bankName);
		Map<String, Object> data =
				adapayBankCodesQueryService.getBanksListsPost(in.bankName(), in.page(), in.pageSize());
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "获取银行列表",
			description =
					"鉴权面 front：@FrontAuth H5 Bearer JWT（分组默认 FrontToken）：缺失/无效 → 真实 401 Dingo {code:401001}；c"
					+ "laims.disabled=true/\"1\"/\"true\" → 真实 403 Dingo {code:403001,message:该账号已被禁用.}（拦截器直写）。"
					+ "**业务不消费 JWT company_id（银行码表全表，无租户过滤）**。@FlexibleBody(required=false) Map：任何 CT query/for"
					+ "m 参数折叠先入、body putAll 覆盖（null 值也覆盖）；非法 JSON body 不产生真实 400（→ null）。page/page_size 可选（非数字/"
					+ "空白/null → 1/20；Number intValue 截断；**page_size≤0 → 全量返回**）；bank_name trim 非空 → contains L"
					+ "IKE %name%（不转义）。与 GET 版共用查询服务：data 恒 2 键 {total_count,list}，行 3 键 {id,bank_name,bank_cod"
					+ "e}；无排序；无业务失败分支。只读无副作用；无 @ShopLog。",
			operationId = "h5app.wxapp.adapay.bank.list.post",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "page/page_size/bank_name 全部可选（query/form 等价，body 覆盖）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = AdapayBankListPostBodyDoc.class),
											examples =
													@ExampleObject(
															name = "bank-list-body",
															summary = "按银行名过滤",
															value = "{\"page\":1,\"page_size\":20,\"bank_name\":\"工商\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult code=200、msg=success，data={total_count,list}（行 3 键）。无业务失败分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayBankListPostSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（total_count + list 3 键行）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"bank"
					+ "_name\":\"中国工商银行\",\"bank_code\":\"01020000\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配（total_count=0，list=[]）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401（FrontAuth 拦截器直写）：H5 Bearer JWT 缺失/无效/过期 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayFrontAuthUnauthorizedEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "403",
				description =
						"真实 HTTP 403（FrontAuth 拦截器直写）：JWT claims.disabled=true/\"1\"/\"true\" → Dingo {data:{message:该账号已被禁用.,code:403001,status_code:403}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = AdapayFrontAuthDisabledEnvelopeDoc.class),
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
								schema = @Schema(implementation = AdapayFrontServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@PostMapping(value = "/bank/list", name = "获取银行列表")
	@FrontAuth
	public ResponseEntity<ApiResult<Map<String, Object>>> getBanksListsPost(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		Map<String, Object> merged = AdapayPromoterFrontRequestMerge.mergeRequestAll(request, body);
		ParsedBankListInputs in = parseMergedBankListInputs(merged);
		Map<String, Object> data =
				adapayBankCodesQueryService.getBanksListsPost(in.bankName(), in.page(), in.pageSize());
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private record ParsedBankListInputs(String bankName, Integer page, Integer pageSize) {}

	private static ParsedBankListInputs parseQueryBankListInputs(String page, String pageSize, String bankName) {
		int pageInt = parsePositiveIntLoose((Object) page, 1);
		int pageSizeInt = parsePositiveIntLoose((Object) pageSize, 20);
		String bankNameFilter = parseBankNameFilter(bankName);
		return new ParsedBankListInputs(bankNameFilter, Integer.valueOf(pageInt), Integer.valueOf(pageSizeInt));
	}

	private static ParsedBankListInputs parseMergedBankListInputs(Map<String, Object> merged) {
		int page = parsePositiveIntLoose(merged.get("page"), 1);
		int pageSize = parsePositiveIntLoose(merged.get("page_size"), 20);
		String bankName = parseBankNameFilter(merged.get("bank_name"));
		return new ParsedBankListInputs(bankName, page, pageSize);
	}

	private static String parseBankNameFilter(Object raw) {
		if (raw == null) {
			return null;
		}
		String trimmed = String.valueOf(raw).trim();
		return StringUtils.hasText(trimmed) ? trimmed : null;
	}

	private static int parsePositiveIntLoose(Object raw, int fallback) {
		if (raw == null) {
			return fallback;
		}
		if (raw instanceof Number n) {
			return n.intValue();
		}
		if (raw instanceof String s) {
			String t = s.trim();
			if (!StringUtils.hasText(t)) {
				return fallback;
			}
			try {
				return Integer.parseInt(t);
			} catch (NumberFormatException ex) {
				return fallback;
			}
		}
		try {
			return Integer.parseInt(String.valueOf(raw).trim());
		} catch (NumberFormatException ex) {
			return fallback;
		}
	}
}
