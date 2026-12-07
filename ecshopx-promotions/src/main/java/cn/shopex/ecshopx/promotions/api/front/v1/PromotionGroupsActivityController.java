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
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.util.LeadingNumberParser;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.companys.language.CompanyLanguageResolver;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.common.web.locale.RequestMessageLocale;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontGroupsListBizFailEnvelopeDoc;
import cn.shopex.ecshopx.promotions.api.front.v1.doc.PromotionsFrontGroupsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.promotions.service.PromotionGroupsActivityListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Locale;
import java.util.Map;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-拼团", description = "H5/wxapp 拼团活动列表")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RestController("promotionsFrontV1PromotionGroupsActivity")
@RequestMapping("/api/v1/h5app/wxapp/promotions")
public class PromotionGroupsActivityController {

	private final PromotionGroupsActivityListService promotionGroupsActivityListService;
	private final MessageSource messageSource;
	private final LangueProperties langueProperties;
	private final CompanyLanguageResolver companyLanguageResolver;

	public PromotionGroupsActivityController(
			PromotionGroupsActivityListService promotionGroupsActivityListService,
			MessageSource messageSource,
			LangueProperties langueProperties,
			CompanyLanguageResolver companyLanguageResolver) {
		this.promotionGroupsActivityListService = promotionGroupsActivityListService;
		this.messageSource = messageSource;
		this.langueProperties = langueProperties;
		this.companyLanguageResolver = companyLanguageResolver;
	}

	@Operation(
			summary = "拼团列表",
			description =
					"鉴权面**公开**：类级 @FrontNoAuth（security=[]；匿名可访问但须能解析 company_id）。"
							+ "company 请求属性缺失/非正 → 真实 401 Dingo 401001（固定英文文案）。无 body。"
							+ "**view 是唯一会校验的入参**：**不传（null）→ 不加任何时间过滤**（返回全部未禁用活动）；"
							+ "传空白串、或前导数字解析后不是 1/2（**非数字串解析为 0，同样非法**）→ 嵌入 422「获取拼团活动列表失败」；"
							+ "view=1 → begin_time>now 且 end_time>now（未开始）；view=2 → begin_time≤now 且 end_time≥now（进行中）。"
							+ "**page/pageSize 非整数静默回落 1/20**（不报错、无上限校验）；"
							+ "**keywords 是活动名称 act_name 的等值匹配（非模糊搜索）**；"
							+ "**group_goods_type 空白 → services**（等值过滤，无枚举校验，无匹配 → list=[]）。"
							+ "查询恒限定 disabled=false，按 **created DESC** 分页。"
							+ "data 恒 2 键 {total_count,list}；行 26 键 = 装配器 24 键 + goods_name + activity_status。"
							+ "**两套状态口径并存**：show_status（nostart/noend，**已结束也是 noend**）与 "
							+ "activity_status（1 未开始 / 2 进行中 / 3 已结束）。"
							+ "**goods_name 按 (company_id, items.item_id = 活动 goods_id) 查商品名**，查无 → i18n「无效商品」。"
							+ "act_name/pics/share_desc 按请求语言非空覆盖；items 恒非空（无关联行时 1 条合成旧版行）。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.promotions.groups.list",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（缺省 1；非整数**静默按 1**，无下限校验）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "每页条数（缺省 20；非整数**静默按 20**，无上限校验）",
						example = "20", schema = @Schema(type = "string", defaultValue = "20")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "keywords", required = false,
						description = "活动名称筛选（**对 act_name 等值匹配，非模糊搜索**；空白视为不筛选）",
						example = "双12拼团", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "view", required = false,
						description = "时间窗（**不传 → 不加时间过滤**；1 未开始 / 2 进行中；"
								+ "**传空白或非 1/2（含非数字串）→ 嵌入 422「获取拼团活动列表失败」**）",
						example = "2", schema = @Schema(type = "string", allowableValues = {"1", "2"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "group_goods_type", required = false,
						description = "团购商品类型等值筛选（**空白 → services**；无枚举校验，无匹配 → list=[]）",
						example = "services", schema = @Schema(type = "string", defaultValue = "services")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "appid", required = false,
						description = "小程序/生活号 appid（**仅匿名分支**参与公司解析；本方法不读取其业务值）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "匿名公司解析③：公司 id 兜底（正整数；排在固定系统公司配置之后、Origin 域名之前）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "authorizer-appid", required = false,
						description = "appid 的 header 等价来源（query appid 优先；仅匿名分支）",
						example = "wx1234567890abcdef", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.HEADER, name = "Accept-Language", required = false,
						description = "请求语言（决定 act_name/pics/share_desc 多语言分片与错误文案语言；缺省取公司默认语言）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@SecurityRequirements
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行 26 键）。"
								+ "失败同 200：{data:{message,status_code:422}}（获取拼团活动列表失败〔view 非法〕）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									PromotionsFrontGroupsListSuccessEnvelopeDoc.class,
									PromotionsFrontGroupsListBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"groups_activity_id\":1,\"company_id\":38,\"act_name\":\"双12拼团\","
															+ "\"goods_id\":1001,\"group_goods_type\":\"services\","
															+ "\"pics\":\"https://cdn.example.com/cover.jpg\",\"act_price\":9900,"
															+ "\"person_num\":3,\"begin_time\":1765296000,\"end_time\":1765555200,"
															+ "\"limit_buy_num\":2,\"limit_time\":24,\"store\":100,\"free_post\":true,"
															+ "\"rig_up\":true,\"robot\":true,\"share_desc\":\"快来拼团\","
															+ "\"disabled\":false,\"created\":1764806400,\"updated\":1764806400,"
															+ "\"remaining_time\":259200,\"last_seconds\":259200,"
															+ "\"show_status\":\"noend\",\"items\":[{\"item_id\":1001,"
															+ "\"act_price\":9900,\"store\":100,\"item_spec_desc\":\"红色 L\","
															+ "\"item_title\":\"示例商品 红色 L\","
															+ "\"item_pic\":\"https://cdn.example.com/sku.jpg\"}],"
															+ "\"goods_name\":\"示例商品\",\"activity_status\":2}]}}"),
									@ExampleObject(
											name = "success-legacy-item",
											summary = "无关联 SKU：items 为 1 条合成旧版行（三个文本键恒空串）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{"
															+ "\"groups_activity_id\":2,\"company_id\":38,\"act_name\":\"旧版拼团\","
															+ "\"goods_id\":1002,\"group_goods_type\":\"services\",\"pics\":\"\","
															+ "\"act_price\":8800,\"person_num\":2,\"begin_time\":1765296000,"
															+ "\"end_time\":1765555200,\"limit_buy_num\":1,\"limit_time\":24,"
															+ "\"store\":50,\"free_post\":true,\"rig_up\":true,\"robot\":true,"
															+ "\"share_desc\":\"\",\"disabled\":false,\"created\":1764806400,"
															+ "\"updated\":1764806400,\"remaining_time\":259200,"
															+ "\"last_seconds\":259200,\"show_status\":\"noend\","
															+ "\"items\":[{\"item_id\":1002,\"act_price\":8800,\"store\":50,"
															+ "\"item_spec_desc\":\"\",\"item_title\":\"\",\"item_pic\":\"\"}],"
															+ "\"goods_name\":\"无效商品\",\"activity_status\":2}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无匹配活动",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}"),
									@ExampleObject(
											name = "fail-view",
											summary = "view 空白或非 1/2（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取拼团活动列表失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontNoAuth 拦截器匿名公司解析全失败直写，或 company 请求属性缺失/非正 → "
								+ "类级 unauthorized=true → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = EspierFrontUnauthorizedDingoEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "unauthorized",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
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
	@GetMapping(value = "/groups", name = "拼团列表", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ApiResult<Map<String, Object>>> getPromotionGroupsActivityList(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(value = "page", required = false, defaultValue = "1") String pageRaw,
			@RequestParam(value = "pageSize", required = false, defaultValue = "20") String pageSizeRaw,
			@RequestParam(value = "keywords", required = false) String keywords,
			@RequestParam(value = "view", required = false) String viewRaw,
			@RequestParam(value = "group_goods_type", required = false) String groupGoodsTypeRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		Locale locale = RequestMessageLocale.messageLocale(
				langueProperties, request, null, companyLanguageResolver.getDefaultLanguage(companyId));
		int viewCheck;
		if (viewRaw == null) {
			viewCheck = 1;
		} else if (!StringUtils.hasText(viewRaw.trim())) {
			throw new ResourceException(
					messageSource.getMessage(
							"promotions.groups.activity_list_failed", null, locale));
		} else {
			try {
				viewCheck = Integer.parseInt(LeadingNumberParser.parseAsString(viewRaw.trim()));
			} catch (NumberFormatException e) {
				throw new ResourceException(
						messageSource.getMessage(
								"promotions.groups.activity_list_failed", null, locale));
			}
			if (viewCheck != 1 && viewCheck != 2) {
				throw new ResourceException(
						messageSource.getMessage(
								"promotions.groups.activity_list_failed", null, locale));
			}
		}
		Integer viewForTimeFilter = viewRaw == null ? null : Integer.valueOf(viewCheck);
		String effectiveType =
				StringUtils.hasText(groupGoodsTypeRaw) ? groupGoodsTypeRaw.trim() : "services";
		String requestLangTag = RequestLangTag.current(langueProperties);
		Map<String, Object> data =
				promotionGroupsActivityListService.getPromotionGroupsActivityList(
						companyId, pageRaw, pageSizeRaw, keywords, viewForTimeFilter, effectiveType, requestLangTag);
		return ResponseEntity.ok(ApiResult.ok(data));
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
