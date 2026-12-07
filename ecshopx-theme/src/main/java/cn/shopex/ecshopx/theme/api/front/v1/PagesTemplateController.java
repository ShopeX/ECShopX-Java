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
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.distribution.service.DistributorRepositoryGetInfoSimpleService;
import cn.shopex.ecshopx.tdkset.service.TdkGivenSaveService;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontPagesTemplateDetailBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontPagesTemplateDetailBizFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontPagesTemplateDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontPagesTemplateSetInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontPagesTemplateShopDetailFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontPagesTemplateShopDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontServerErrorEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontUnauthorized401EnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontWidgetItemsBadRequestEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontWidgetItemsBodyDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontTdkFailEnvelopeDoc;
import cn.shopex.ecshopx.theme.api.front.v1.doc.ThemeFrontTdkSuccessEnvelopeDoc;
import cn.shopex.ecshopx.theme.service.PagesTemplateFrontDetailService;
import cn.shopex.ecshopx.theme.service.PagesTemplateFrontShopDetailService;
import cn.shopex.ecshopx.theme.service.PagesTemplateSetGetInfoService;
import cn.shopex.ecshopx.theme.service.PagesTemplateWidgetItemsService;
import cn.shopex.ecshopx.theme.service.dto.PagesTemplateFrontDetailQuery;
import cn.shopex.ecshopx.theme.service.dto.PagesTemplateFrontShopDetailQuery;
import cn.shopex.ecshopx.theme.service.dto.PagesTemplateWidgetItemsQuery;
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

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "H5-页面模板", description = "H5/wxapp 页面装修模板详情、组件商品与门店模板")
@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@RequiredArgsConstructor
@RestController("themeFrontV1PagesTemplate")
@RequestMapping("/api/v1/h5app/wxapp/pagestemplate")
public class PagesTemplateController {

	private final PagesTemplateSetGetInfoService pagesTemplateSetGetInfoService;
	private final PagesTemplateFrontDetailService pagesTemplateFrontDetailService;
	private final PagesTemplateFrontShopDetailService pagesTemplateFrontShopDetailService;
	private final DistributorRepositoryGetInfoSimpleService distributorRepositoryGetInfoSimpleService;
	private final LangueProperties langueProperties;
	private final TdkGivenSaveService tdkGivenSaveService;
	private final PagesTemplateWidgetItemsService pagesTemplateWidgetItemsService;

	@Operation(
			summary = "模板详情",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（匿名可访问）；claims 有 user_id 时用于会员标签过滤与会员价。"
							+ "**company 上下文必需**：H5_COMPANY_ID 缺失/非数字/≤0 → 嵌入 400「缺少company_id」。无 body。"
							+ "**template_name 必填**（缺省/空白 → 嵌入 422「缺少模板展示类型」）；"
							+ "**distributor_id 不传视为 0，但传了空白或非整数 → 嵌入 400「缺少门店id」**。"
							+ "regionauth_id / pages_template_id / e_activity_id 宽松解析（非数字 → 0）；"
							+ "weapp_setting_id / goods_grid_tab_id 非数字 → 视为未传；"
							+ "page 缺省 1、page_size 缺省 50（非数字取缺省，<1 归 1）；version 缺省 v1.0.2；weapp_pages 缺省 index。"
							+ "**模板解析**：pages_template_id>0 时直接按该 ID 查（查无 → 嵌入 422「模版ID错误」）；"
							+ "否则按公司 index_type 与门店是否虚拟决定走平台模板池（regionauth_id + distributor_id=0）"
							+ "还是门店模板（distributor_id=请求值），均要求 status=1、未删除；查无 → data=[]。"
							+ "**data 双形态**：公司无设置行或 index_type 为 0/null → **空数组 []**；"
							+ "否则对象 **list/config 恒在**，**tab_bar / tab_bar_lang 为条件键**"
							+ "（非默认语种命中语言分表时 tab_bar 用分表值并追加 tab_bar_lang）。"
							+ "组件按 weapp_setting.sort_by → id 升序，恒限定 page_name=index；"
							+ "params 解码非对象 → 嵌入 422「装修配置格式无效」；"
							+ "**config 只收 params 同时含 name 与 base 的组件的深拷贝**（coupon 组件补 data、过滤 voucher_package）。"
							+ "副作用：无（只读 SELECT + 语言分表读）。",
			operationId = "h5app.wxapp.pagestemplate.detail",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "template_name", required = true,
						description = "模板展示类型（**必填**，trim 后精确匹配 weapp_setting.template_name；缺省 → 嵌入 422）",
						example = "default", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "门店 ID（**不传 → 0**；传空白/非整数 → 嵌入 400「缺少门店id」；>0 且非虚拟门店时走门店模板）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "regionauth_id", required = false,
						description = "区域 ID（缺省 0；非数字宽松归 0；平台模板池按其精确匹配）",
						example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "weapp_pages", required = false,
						description = "页面标识（缺省 index；平台池/门店模板各有 DB 值映射）",
						example = "index", schema = @Schema(type = "string", defaultValue = "index")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "version", required = false,
						description = "装修版本（缺省 v1.0.2；空白同样回落 v1.0.2）",
						example = "v1.0.2", schema = @Schema(type = "string", defaultValue = "v1.0.2")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "商品分页页码（缺省 1；非数字取缺省；<1 归 1；作用于 goodsScroll/goodsGrid/goodsGridTab）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page_size", required = false,
						description = "商品分页条数（缺省 50；非数字取缺省；<1 归 1）",
						example = "50", schema = @Schema(type = "string", defaultValue = "50")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "weapp_setting_id", required = false,
						description = "装修配置行 ID（>0 时只取该组件；**goodsGridTab 同时进入单 tab 过滤模式**；非数字视为未传）",
						example = "5001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "goods_grid_tab_id", required = false,
						description = "goodsGridTab 的 tab 标识（**仅在 weapp_setting_id>0 时生效**：只保留键等于本值的 tab）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pages_template_id", required = false,
						description = "模板 ID（缺省 0；>0 时直接按该 ID 查，查无 → 嵌入 422「模版ID错误」）",
						example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "e_activity_id", required = false,
						description = "员工购活动 ID（缺省 0；>0 时用活动价覆盖商品 activity_price）",
						example = "0", schema = @Schema(type = "string", defaultValue = "0"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 为对象（list/config + 条件 tab_bar/tab_bar_lang）或空数组 []。"
								+ "参数失败同 200：data.status_code=400 或 422；业务失败同 200：data.status_code=422。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ThemeFrontPagesTemplateDetailSuccessEnvelopeDoc.class,
									ThemeFrontPagesTemplateDetailBadRequestEnvelopeDoc.class,
									ThemeFrontPagesTemplateDetailBizFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "goodsScroll 组件（list 与 config 同序）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"tab_bar\":\"{\\\"list\\\":[{\\\"text\\\":\\\"首页\\\","
															+ "\\\"pagePath\\\":\\\"/pages/index\\\"}]}\",\"list\":[{"
															+ "\"id\":5001,\"template_name\":\"default\",\"company_id\":38,"
															+ "\"name\":\"goodsScroll\",\"page_name\":\"index\",\"params\":{"
															+ "\"name\":\"goodsScroll\",\"base\":{\"title\":\"推荐商品\"},"
															+ "\"user_id\":102,\"distributor_id\":0,\"e_activity_id\":0,"
															+ "\"more\":false,\"data\":[{\"goods_id\":3001,\"item_id\":4001,"
															+ "\"price\":9900,\"imgUrl\":\"https://cdn.example.com/g/1.jpg\","
															+ "\"title\":\"示例商品\",\"brand\":\"示例品牌\",\"nospec\":false,"
															+ "\"special_type\":\"normal\",\"member_price\":9000,"
															+ "\"market_price\":12900,\"act_price\":null,\"vip_price\":null,"
															+ "\"svip_price\":null,\"promotion_activity\":[],"
															+ "\"promotionActivity\":[],\"cross_border_tax\":0,"
															+ "\"cross_border_tax_rate\":0,\"distributor_id\":0}]}}],"
															+ "\"config\":[{\"name\":\"goodsScroll\",\"base\":{\"title\":\"推荐商品\"},"
															+ "\"user_id\":102,\"distributor_id\":0,\"e_activity_id\":0,"
															+ "\"more\":false,\"data\":[]}]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "无模板设置 / index_type=0 / 查无模板（**空数组**）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-template-name",
											summary = "template_name 缺省（嵌入 422）",
											value = "{\"data\":{\"message\":\"缺少模板展示类型\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-distributor-id",
											summary = "distributor_id 传了非整数（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少门店id\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-template-id",
											summary = "pages_template_id 查无（嵌入 422）",
											value = "{\"data\":{\"message\":\"模版ID错误\",\"status_code\":422}}")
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
	@GetMapping(value = "/detail", name = "模板详情")
	public ApiResult<Object> detail(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "distributor_id", required = false) String distributorIdParam,
			@RequestParam(name = "regionauth_id", required = false, defaultValue = "0") String regionauthIdParam,
			@RequestParam(name = "weapp_pages", required = false, defaultValue = "index") String weappPages,
			@RequestParam(name = "template_name", required = false) String templateName,
			@RequestParam(name = "version", required = false, defaultValue = "v1.0.2") String version,
			@RequestParam(name = "page", required = false, defaultValue = "1") String pageParam,
			@RequestParam(name = "page_size", required = false, defaultValue = "50") String pageSizeParam,
			@RequestParam(name = "weapp_setting_id", required = false) String weappSettingIdParam,
			@RequestParam(name = "goods_grid_tab_id", required = false) String goodsGridTabIdParam,
			@RequestParam(name = "pages_template_id", required = false, defaultValue = "0") String pagesTemplateIdParam,
			@RequestParam(name = "e_activity_id", required = false, defaultValue = "0") String eActivityIdParam) {
		long companyId = parseCompanyIdForValidator(request);
		if (!StringUtils.hasText(templateName)) {
			throw new BadRequestException("缺少模板展示类型", 422);
		}
		int distributorId = parseDistributorIdQuery(distributorIdParam);
		int page = parsePositiveIntWithDefault(pageParam, 1);
		int pageSize = parsePositiveIntWithDefault(pageSizeParam, 50);
		if (page < 1) {
			page = 1;
		}
		if (pageSize < 1) {
			pageSize = 1;
		}
		PagesTemplateFrontDetailQuery query =
				new PagesTemplateFrontDetailQuery(
						companyId,
						parseH5UserId(request),
						parseQueryLongDefaultZero(regionauthIdParam),
						distributorId,
						weappPages,
						templateName.trim(),
						version,
						page,
						pageSize,
						parseOptionalLongParam(weappSettingIdParam),
						parseOptionalLongParam(goodsGridTabIdParam),
						parseQueryLongDefaultZero(pagesTemplateIdParam),
						parseQueryLongDefaultZero(eActivityIdParam));
		Object body = pagesTemplateFrontDetailService.detail(query, RequestLangTag.current(langueProperties));
		if (body instanceof List<?> list && list.isEmpty()) {
			return ApiResult.ok(Collections.emptyList());
		}
		if (body instanceof Map<?, ?>) {
			@SuppressWarnings("unchecked")
			Map<String, Object> typedMap = (Map<String, Object>) body;
			return ApiResult.ok(typedMap);
		}
		return ApiResult.ok(body);
	}

	@Operation(
			summary = "模板组件商品",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（匿名可访问；claims user_id 用于会员价）。"
							+ "**company 上下文必需**：H5_COMPANY_ID 缺失/空白/非数字/≤0 → **真实 401**（固定英文文案）。无 body。"
							+ "**响应为裸 {data,filter,goodsSort}，无 code/msg**。"
							+ "**data_type 分支**：main_category/category/sales/items/distributor/items_group/seckill/group/price/"
							+ "pointsmall_items；**未知类型或非 sales 且 data_value 空/全 0 → {data:[],filter:[],goodsSort:null}**。"
							+ "**data_value 多形态**：标量（逗号分隔）、重复 data_value、data_value[]、data_value[0..n] 索引键；"
							+ "任一分段非数字 → 嵌入 400「data_value 无效」。"
							+ "**分页**：page 缺省 1（<1 或非整数 → 400）；num 缺省 10（≤0 归 10）；"
							+ "pageSize 传了才覆盖 num（≤0/非整数 → 400）；**goods 分支 page_size 上限截断 50**，pointsmall 不截断。"
							+ "sort_gte **传了就必须是整数**（空白也报错）；regionauth_id 传了须为整数；distributor_id 传了非整数 → 400。"
							+ "e_activity_id>0 时用活动门店覆盖 distributor_id 并覆盖活动价。"
							+ "**seckill 分支**：活动查无/已结束/无关联商品 → 空结果；命中时每行追加 activity_start_time/activity_end_time。"
							+ "**filter**：sales 与空结果恒 []，否则按分支回显（见 ThemeFrontWidgetItemsFilter）；"
							+ "**goodsSort：sales=1，其余 null**。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.pagestemplate.widget.items",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "data_type", required = false,
						description = "组件数据类型（未知值 → 空结果，不报错）",
						example = "items",
						schema = @Schema(type = "string", allowableValues = {
							"main_category", "category", "sales", "items", "distributor", "items_group",
							"seckill", "group", "price", "pointsmall_items"})),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "data_value", required = false,
						description = "分支取值（标量或逗号分隔；非 sales 且空/全 0 → 空结果；非数字分段 → 嵌入 400）",
						example = "3001,3002", schema = @Schema(type = "string")),
				@Parameter(name = "data_value[]", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						required = false,
						description = "分支取值的数组写法（可重复；与标量、索引写法合并去重，保持出现顺序）",
						example = "3001", schema = @Schema(type = "string")),
				@Parameter(name = "data_value[0]", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						required = false,
						description = "分支取值的索引写法（**任意非负下标 data_value[n]**，按下标升序合并）",
						example = "3001", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "门店 ID（传了非整数 → 嵌入 400；≤0 视为未传；>0 且标准模型时叠加门店可售过滤）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "regionauth_id", required = false,
						description = "区域 ID（**传了就必须可精确取长整**，空白视为 0；非法 → 嵌入 400）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "sort_gte", required = false,
						description = "排序下限（**传了就必须是整数，空白也报错** → 嵌入 400）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "num", required = false,
						description = "条数（缺省 10；≤0 归 10；非整数 → 嵌入 400；被 pageSize 覆盖）",
						example = "10", schema = @Schema(type = "string", defaultValue = "10")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "page", required = false,
						description = "页码（缺省 1；<1 或非整数 → 嵌入 400）",
						example = "1", schema = @Schema(type = "string", defaultValue = "1")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "pageSize", required = false,
						description = "条数覆盖（**传了才生效**；≤0/非整数 → 嵌入 400；goods 分支最终截断 50）",
						example = "20", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "e_activity_id", required = false,
						description = "员工购活动 ID（非数字/≤0 归 0；>0 时用活动门店与活动价覆盖）",
						example = "0", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（商品多语言与会员价文案；缺省取默认语种）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：**裸 {data,filter,goodsSort}**（无 code/msg）。"
								+ "参数失败同 200：{data:{message,status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ThemeFrontWidgetItemsBodyDoc.class,
									ThemeFrontWidgetItemsBadRequestEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success-items",
											summary = "data_type=items（filter 回显字符串数组）",
											value =
													"{\"data\":[{\"item_id\":4001,\"item_name\":\"示例商品\",\"price\":9900,"
															+ "\"company_id\":38}],\"filter\":{\"goods_id\":[\"3001\"]},"
															+ "\"goodsSort\":null}"),
									@ExampleObject(
											name = "success-sales",
											summary = "data_type=sales（filter 恒 []，goodsSort=1）",
											value = "{\"data\":[],\"filter\":[],\"goodsSort\":1}"),
									@ExampleObject(
											name = "success-empty",
											summary = "未知类型 / data_value 空（三键空态）",
											value = "{\"data\":[],\"filter\":[],\"goodsSort\":null}"),
									@ExampleObject(
											name = "fail-data-value",
											summary = "data_value 含非数字（嵌入 400）",
											value = "{\"data\":{\"message\":\"data_value 无效\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：company 上下文缺失/非数字/≤0 → "
								+ "Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = ThemeFrontUnauthorized401EnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "no-company",
												value = "{\"data\":{\"message\":\"Unable to authenticate user.\",\"code\":401001,\"status_code\":401}}"))),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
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
	@GetMapping(value = "/widget/items", name = "模板组件商品")
	public ResponseEntity<Map<String, Object>> getWidgetItems(@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = requireH5CompanyIdOrUnauthorized(request);
		long userId = parseH5UserId(request);
		String acceptLanguage = RequestLangTag.current(langueProperties);
		PagesTemplateWidgetItemsQuery q = PagesTemplateWidgetItemsQuery.fromH5FrontHttpServletRequest(request);
		Map<String, Object> body =
				pagesTemplateWidgetItemsService.getWidgetItems(companyId, acceptLanguage, q, Long.valueOf(userId));
		return ResponseEntity.ok(body);
	}

	@Operation(
			summary = "店铺模板详情",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（匿名可访问；claims 有 user_id 时用于会员标签过滤）。"
							+ "**company 上下文必需**（缺失/非数字/≤0 → 嵌入 400「缺少company_id」）。无 body。"
							+ "**distributor_id 宽松解析**：缺省/空白/非数字/<1 一律归 0 → 门店查无 → 嵌入 422「当前店铺不存在」；"
							+ "门店 is_valid 非字符串 \"true\" → 嵌入 422「当前店铺已失效」；"
							+ "**template_name 缺省/空白 → 嵌入 400「缺少模板展示类型」（注意 /detail 同情形是 422）**。"
							+ "weapp_pages 缺省 index，**index 在库内按 distributor_index 匹配**；version 缺省 v1.0.2。"
							+ "模板解析：先门店模板（distributor_id=请求值），查无回落平台模板"
							+ "（regionauth_id 取门店行的区域、distributor_id=0），均要求 status=1 且未删除。"
							+ "**与 /detail 的差异**：无模板或模板 ID≤0 → **data={list:\"\",config:\"\"}（空字符串）**；"
							+ "**config 为 params 原引用且不经 templateFilter**；组件走无分页重载"
							+ "（user_id/distributor_id/e_activity_id 恒 0、page=1、page_size=int 上限），"
							+ "**不做 templateHandler**；tab_bar 取设置行主表值（null → 空串），"
							+ "**无语言分表覆盖、无 tab_bar_lang**。"
							+ "副作用：无（只读 SELECT）。",
			operationId = "h5app.wxapp.pagestemplate.shopdetail",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "distributor_id", required = false,
						description = "门店 ID（**必填语义**：缺省/空白/非数字/<1 归 0 → 嵌入 422「当前店铺不存在」）",
						example = "12", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "template_name", required = true,
						description = "模板展示类型（**必填**；缺省/空白 → 嵌入 400「缺少模板展示类型」）",
						example = "default", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "weapp_pages", required = false,
						description = "页面标识（缺省 index；**index 在库内映射为 distributor_index**）",
						example = "index", schema = @Schema(type = "string", defaultValue = "index")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "version", required = false,
						description = "装修版本（缺省 v1.0.2；空白同样回落 v1.0.2）",
						example = "v1.0.2", schema = @Schema(type = "string", defaultValue = "v1.0.2")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（组件 params 的语言分表覆盖；缺省取默认语种）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 含 list/config（+条件 tab_bar）；"
								+ "无模板时 list/config 为空字符串。失败同 200：data.status_code=422 或 400。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ThemeFrontPagesTemplateShopDetailSuccessEnvelopeDoc.class,
									ThemeFrontPagesTemplateShopDetailFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "门店模板命中（组件 user_id/distributor_id 恒 0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{"
															+ "\"tab_bar\":\"{\\\"list\\\":[]}\",\"list\":[{"
															+ "\"id\":5002,\"template_name\":\"default\",\"company_id\":38,"
															+ "\"name\":\"goodsGrid\",\"page_name\":\"index\",\"params\":{"
															+ "\"name\":\"goodsGrid\",\"base\":{\"title\":\"门店商品\"},"
															+ "\"user_id\":0,\"distributor_id\":0,\"e_activity_id\":0,"
															+ "\"more\":false,\"data\":[]}}],\"config\":[{"
															+ "\"name\":\"goodsGrid\",\"base\":{\"title\":\"门店商品\"},"
															+ "\"user_id\":0,\"distributor_id\":0,\"e_activity_id\":0,"
															+ "\"more\":false,\"data\":[]}]}}"),
									@ExampleObject(
											name = "success-no-template",
											summary = "无模板：**list/config 为空字符串**（不是 []）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"list\":\"\",\"config\":\"\"}}"),
									@ExampleObject(
											name = "fail-shop-not-found",
											summary = "distributor_id 缺省或查无门店（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前店铺不存在\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-shop-invalid",
											summary = "门店已失效（嵌入 422）",
											value = "{\"data\":{\"message\":\"当前店铺已失效\",\"status_code\":422}}"),
									@ExampleObject(
											name = "fail-template-name",
											summary = "template_name 缺省（**嵌入 400**）",
											value = "{\"data\":{\"message\":\"缺少模板展示类型\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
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
	@GetMapping(value = "/shopDetail", name = "店铺模板详情")
	public ApiResult<Map<String, Object>> shopDetail(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "distributor_id", required = false) String distributorIdParam,
			@RequestParam(name = "weapp_pages", required = false, defaultValue = "index") String weappPages,
			@RequestParam(name = "template_name", required = false) String templateName,
			@RequestParam(name = "version", required = false, defaultValue = "v1.0.2") String version) {
		long companyId = parseCompanyIdForValidator(request);
		long userId = parseH5UserId(request);
		long distributorLookupId = parseDistributorIdForShopDetailLookup(distributorIdParam);
		Optional<Map<String, Object>> shopOpt =
				distributorRepositoryGetInfoSimpleService.getDistributorApiRowByCompanyAndDistributorId(
						companyId, distributorLookupId);
		if (shopOpt.isEmpty()) {
			throw new ResourceException("当前店铺不存在");
		}
		Map<String, Object> shopRow = shopOpt.get();
		Object isValidRaw = shopRow.get("is_valid");
		if (isValidRaw == null || !"true".equals(String.valueOf(isValidRaw).trim())) {
			throw new ResourceException("当前店铺已失效");
		}
		if (!StringUtils.hasText(templateName)) {
			throw new BadRequestException("缺少模板展示类型");
		}
		long regionauthId = parseRegionauthIdFromShopRow(shopRow.get("regionauth_id"));
		PagesTemplateFrontShopDetailQuery query =
				new PagesTemplateFrontShopDetailQuery(
						companyId,
						userId,
						distributorLookupId,
						regionauthId,
						weappPages,
						templateName.trim(),
						version);
		Map<String, Object> body = pagesTemplateFrontShopDetailService.shopDetail(query, RequestLangTag.current(langueProperties));
		return ApiResult.ok(body);
	}

	@Operation(
			summary = "模板设置信息",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（匿名可访问）。"
							+ "**company 上下文必需**：H5_COMPANY_ID 缺失/空白/非数字/≤0 → 嵌入 400「缺少company_id」。无 body。"
							+ "regionauth_id 缺省 0，非数字宽松归 0。语言取自 country_code / Accept-Language。"
							+ "按 (company_id, regionauth_id, **pages_template_id=0**) 查公司级设置行："
							+ "**命中 → 11 键对象（null 字段省略）+ 条件键 tab_bar_lang；查无 → 空数组 []**（仍成功）。"
							+ "tab_bar 默认语种取主表；非默认语种且语言分表值非宽松空时取分表值并追加 tab_bar_lang。"
							+ "副作用：无（只读 SELECT + 语言分表读）。",
			operationId = "h5app.wxapp.pagestemplate.setinfo",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "regionauth_id", required = false,
						description = "区域授权 ID（缺省 0；非数字宽松归 0；精确匹配设置行）",
						example = "0", schema = @Schema(type = "string", defaultValue = "0")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（决定 tab_bar 是否取语言分表覆盖与 tab_bar_lang；缺省取默认语种）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 为 11 键设置行（+条件 tab_bar_lang）或空数组 []。"
								+ "失败同 200：{data:{message:\"缺少company_id\",status_code:400}}。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ThemeFrontPagesTemplateSetInfoSuccessEnvelopeDoc.class,
									ThemeFrontPagesTemplateDetailBadRequestEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中公司级设置行（pages_template_id 恒 0）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"id\":7,\"company_id\":38,"
															+ "\"regionauth_id\":0,\"index_type\":1,\"pages_template_id\":0,"
															+ "\"is_enforce_sync\":2,\"is_open_recommend\":2,"
															+ "\"is_open_wechatapp_location\":1,\"is_open_scan_qrcode\":2,"
															+ "\"tab_bar\":\"{\\\"list\\\":[{\\\"text\\\":\\\"首页\\\","
															+ "\\\"pagePath\\\":\\\"/pages/index\\\"}]}\","
															+ "\"is_open_official_account\":2}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "查无设置行（**空数组而非 {}**）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-no-company",
											summary = "company 上下文缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少company_id\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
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
	@GetMapping(value = "/setInfo", name = "模板设置信息")
	public ApiResult<Object> setInfo(
			@Parameter(hidden = true) HttpServletRequest request,
			@RequestParam(name = "regionauth_id", required = false, defaultValue = "0") String regionauthIdParam) {
		long companyId = parseCompanyIdForValidator(request);
		String requestLang = RequestLangTag.current(langueProperties);
		long regionauthId = parseQueryLongDefaultZero(regionauthIdParam);
		Optional<Map<String, Object>> row =
				pagesTemplateSetGetInfoService.setInfo(companyId, requestLang, regionauthId);
		return row.isPresent()
				? ApiResult.<Object>ok(row.get())
				: ApiResult.<Object>ok(Collections.emptyList());
	}

	@Operation(
			summary = "tdk配置",
			description =
					"鉴权面：**类级 @FrontNoAuth → security=[]**（匿名可访问）。无 body。"
							+ "**company 后缀三态**：query company_id 非空白 → **原样作为 Redis 键后缀（不校验数字）**；"
							+ "否则请求带 H5 claims → 用解析出的 company_id（缺失/非数字/≤0 → 嵌入 400「缺少company_id」）；"
							+ "两者都无 → **空后缀**（读 TdkGlobal_ 键，不报错）。"
							+ "语言取自 country_code query（CountryCodeLocaleFilter 设置）或 Accept-Language，缺省公司默认语种。"
							+ "**成功为标准 ApiResult，data 三形态**：命中语言切片 → 4 键对象"
							+ "（title/mate_description/mate_keywords/update_time）；"
							+ "**Redis 键缺失/空/\"null\"/非法 JSON → 3 键空串对象（无 update_time）**；"
							+ "**键存在但该语言切片缺失或为空 → 空数组 []**。"
							+ "键命中且 JSON 合法但服务未配置多语言列表 → 嵌入 422「不存在的多语言配置…」。"
							+ "副作用：无（只读 Redis）。",
			operationId = "h5app.wxapp.pagestemplate.gettdk",
			parameters = {
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "company_id", required = false,
						description = "公司 ID（**优先于 claims**，原样拼进 Redis 键 TdkGlobal_{值}，不做数字校验；"
								+ "不传且有 claims 时用 claims 公司；都不传用空后缀）",
						example = "38", schema = @Schema(type = "string")),
				@Parameter(in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, name = "country_code", required = false,
						description = "语言标签（由 CountryCodeLocaleFilter 解析；缺省回落 Accept-Language 或默认语种）",
						example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult，data 为 4 键切片 / 3 键空串对象 / 空数组 []。"
								+ "失败同 200：data.status_code=400（缺 company）或 422（多语言未配置）。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(oneOf = {
									ThemeFrontTdkSuccessEnvelopeDoc.class,
									ThemeFrontTdkFailEnvelopeDoc.class
								}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中语言切片（4 键）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"title\":\"示例商城\","
															+ "\"mate_description\":\"精选好物\",\"mate_keywords\":\"好物,精选\","
															+ "\"update_time\":1764892800}}"),
									@ExampleObject(
											name = "success-default",
											summary = "Redis 键缺失/非法（3 键空串，无 update_time）",
											value =
													"{\"code\":200,\"msg\":\"success\",\"data\":{\"title\":\"\","
															+ "\"mate_description\":\"\",\"mate_keywords\":\"\"}}"),
									@ExampleObject(
											name = "success-empty-slice",
											summary = "键存在但该语言切片缺失（**空数组**）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}"),
									@ExampleObject(
											name = "fail-no-company",
											summary = "有 claims 但公司属性缺失（嵌入 400）",
											value = "{\"data\":{\"message\":\"缺少company_id\",\"status_code\":400}}")
								})),
		@ApiResponse(
				responseCode = "500",
				description = "未处理异常（GlobalExceptionHandler.handleException），固定文案。",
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
	@GetMapping(value = "/gettdk", name = "tdk配置")
	public ApiResult<Object> getTdk(@Parameter(hidden = true) HttpServletRequest request) {
		String cc = RequestLangTag.current(langueProperties);
		String suffix;
		String q = request.getParameter("company_id");
		if (StringUtils.hasText(q)) {
			suffix = q;
		} else if (request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS) != null) {
			suffix = Long.toString(parseCompanyIdForValidator(request));
		} else {
			suffix = "";
		}
		Object payload = tdkGivenSaveService.getGlobalSetInfo(suffix, cc);
		return ApiResult.ok(payload);
	}

	private static long requireH5CompanyIdOrUnauthorized(HttpServletRequest request) {
		Object cid = request.getAttribute(H5FrontAuthAttributes.H5_COMPANY_ID);
		if (cid == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		long result;
		if (cid instanceof Number n) {
			result = n.longValue();
		} else if (cid instanceof String s) {
			if (!StringUtils.hasText(s)) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			try {
				result = Long.parseLong(s.trim());
			} catch (NumberFormatException ex) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		} else {
			try {
				result = Long.parseLong(String.valueOf(cid).trim());
			} catch (NumberFormatException ex) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
		}
		if (result <= 0L) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		return result;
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

	private static long parseQueryLongDefaultZero(String raw) {
		if (raw == null) {
			return 0L;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return 0L;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static long parseH5UserId(HttpServletRequest request) {
		Object raw = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(raw instanceof Map<?, ?> m)) {
			return 0L;
		}
		Object uid = m.get("user_id");
		if (uid == null) {
			return 0L;
		}
		if (uid instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(String.valueOf(uid).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static int parseDistributorIdQuery(String raw) {
		if (raw == null) {
			return 0;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			throw new BadRequestException("缺少门店id");
		}
		try {
			return Integer.parseInt(t);
		} catch (NumberFormatException e) {
			throw new BadRequestException("缺少门店id");
		}
	}

	/**
	 * For {@code /shopDetail}: invalid or missing {@code distributor_id} maps to {@code 0L} so repository lookup is
	 * empty and the caller surfaces {@link ResourceException}「当前店铺不存在」.
	 */
	private static long parseDistributorIdForShopDetailLookup(String distributorIdParam) {
		if (distributorIdParam == null) {
			return 0L;
		}
		String t = distributorIdParam.trim();
		if (t.isEmpty()) {
			return 0L;
		}
		try {
			long v = Long.parseLong(t);
			return v < 1L ? 0L : v;
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static long parseRegionauthIdFromShopRow(Object raw) {
		if (raw == null) {
			return 0L;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(String.valueOf(raw).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static int parsePositiveIntWithDefault(String raw, int defaultVal) {
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			return defaultVal;
		}
		try {
			return Integer.parseInt(raw.trim());
		} catch (NumberFormatException e) {
			return defaultVal;
		}
	}

	private static Long parseOptionalLongParam(String raw) {
		if (raw == null) {
			return null;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return null;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
