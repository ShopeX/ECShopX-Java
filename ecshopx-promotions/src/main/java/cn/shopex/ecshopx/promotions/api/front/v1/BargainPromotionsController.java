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

package cn.shopex.ecshopx.promotions.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontBargainListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontBargainListParam400EnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontBargainListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.BargainPromotionsListService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-砍价活动", description = "H5/wxapp 砍价活动列表")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontAuth
@RestController("promotionsFrontV1BargainPromotions")
@RequestMapping("/api/v1/h5app/wxapp/promotion")
public class BargainPromotionsController {

	private final BargainPromotionsListService bargainPromotionsListService;
	private final LangueProperties langueProperties;

	public BargainPromotionsController(
			BargainPromotionsListService bargainPromotionsListService, LangueProperties langueProperties) {
		this.bargainPromotionsListService = bargainPromotionsListService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "砍价列表",
			description =
					"鉴权面 front：类级 @FrontAuth（分组默认 FrontToken；拦截器 JWT 缺失/非法 → 真实 401 Dingo 401001；claims.disabled → 真实 403 Dingo 403001）；"
							+ "company 请求属性缺失/非数字/≤0 → 真实 401（固定英文文案）。**不读 claims.user_id**。无 body。"
							+ "page 缺省 1、pageSize 缺省 50（**声明为 Integer，无上限、无下限校验**；"
							+ "传非整数 → **真实 HTTP 400** 标准 ApiResult「参数类型错误: page/pageSize」）。"
							+ "查询：promotions_bargain 按 company_id + **begin_time ≤ now < end_time**（仅进行中活动），"
							+ "created DESC，LIMIT offset,pageSize；total_count=0 → list=[]。"
							+ "行 23 键；**title/ad_pic 按请求语言从多语言表覆盖**（命中才覆盖）；"
							+ "people_range/help_pics 列存非法 JSON → 嵌入 422「数据解析失败」（bargain_range 非法则回落 []）。"
							+ "**因只取进行中活动，is_expired 恒 false**。副作用：无（只读）。",
			operationId = "h5app.wxapp.promotion.bargains",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（可选；缺省 1；**非整数 → 真实 400「参数类型错误: page」**；无下限校验）",
						schema = @Schema(type = "integer", defaultValue = "1"), example = "1"),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（可选；缺省 50；非整数 → 真实 400；**无上限校验**）",
						schema = @Schema(type = "integer", defaultValue = "50"), example = "50")
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行 23 键；无进行中活动 → list=[]）。"
								+ "数据失败同 200：{data:{message:数据解析失败,status_code:422}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontBargainListSuccessEnvelopeDoc.class,
									PromotionsFrontBargainListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"bargain_id\":12,\"company_id\":38,\"title\":\"双十一砍价\","
															+ "\"ad_pic\":\"https://cdn.example.com/ad.jpg\",\"item_name\":\"示例商品\","
															+ "\"item_pics\":\"https://cdn.example.com/item.jpg\",\"item_intro\":\"商品介绍\","
															+ "\"mkt_price\":19900,\"price\":9900,\"limit_num\":1,\"order_num\":0,"
															+ "\"bargain_rules\":\"邀请好友助力砍价\",\"bargain_range\":[],"
															+ "\"people_range\":{\"min\":2,\"max\":5},\"min_price\":100,"
															+ "\"begin_time\":1765296000,\"end_time\":1765555200,"
															+ "\"share_msg\":\"快来帮我砍价\",\"help_pics\":[\"https://cdn.example.com/flop1.jpg\"],"
															+ "\"created\":1765123200,\"updated\":1765123200,"
															+ "\"is_expired\":false,\"item_id\":\"1001\"}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无进行中活动",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-parse",
											summary = "people_range/help_pics 非法 JSON（嵌入 422）",
											value = "{\"data\":{\"message\":\"数据解析失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "400",
				description =
						"真实 HTTP 400：page/pageSize 非整数 → MethodArgumentTypeMismatchException → "
								+ "标准 ApiResult {code:400,msg:\"参数类型错误: page\"}（data 省略，非 Dingo 包装）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = PromotionsFrontBargainListParam400EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "type-mismatch",
												value = "{\"code\":400,\"msg\":\"参数类型错误: page\"}"))),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器直写（401001），或 company 请求属性缺失/非数字/非正 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}（固定文案）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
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
								schema = @Schema(implementation = EspierFrontDisabled403EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "disabled",
												value = "{\"data\":{\"message\":\"该账号已被禁用.\",\"code\":403001,\"status_code\":403}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@GetMapping(value = "/bargains", name = "砍价列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getBargainList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "page", required = false) Integer page,
			@RequestParam(name = "pageSize", required = false) Integer pageSize) {
		long companyId = parseCompanyIdFromRequest(request);
		int p = page == null ? 1 : page;
		int s = pageSize == null ? 50 : pageSize;
		Map<String, Object> body =
				bargainPromotionsListService.getBargainList(
						companyId, p, s, RequestLangTag.current(langueProperties));
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	private static long parseCompanyIdFromRequest(HttpServletRequest request) {
		Object companyAttr = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		long companyId;
		if (companyAttr instanceof Number n) {
			companyId = n.longValue();
		} else if (companyAttr instanceof String s && StringUtils.hasText(s)) {
			try {
				companyId = Long.parseLong(s.trim());
			} catch (NumberFormatException e) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (companyId <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return companyId;
	}
}
