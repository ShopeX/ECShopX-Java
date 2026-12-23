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

package cn.shopex.ecshopx.goods.api.front.v1;

import cn.shopex.ecshopx.common.annotation.DingoResponse;
import cn.shopex.ecshopx.common.annotation.FrontAuth;
import cn.shopex.ecshopx.common.annotation.FrontNoAuth;
import cn.shopex.ecshopx.common.core.domain.ApiResult;
import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.UnauthorizedException;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.common.web.locale.RequestLangTag;
import cn.shopex.ecshopx.common.web.FlexibleHttpServletParameterMap;
import cn.shopex.ecshopx.common.web.H5FrontAuthAttributes;
import cn.shopex.ecshopx.goods.service.cart.WxappScanCodeAddCartService;
import cn.shopex.ecshopx.goods.service.items.ItemsUserItemShareCheckService;
import cn.shopex.ecshopx.goods.service.items.WxappItemIntroService;
import cn.shopex.ecshopx.goods.service.items.WxappItemsFavStatusService;
import cn.shopex.ecshopx.goods.service.keywords.GoodsKeywordsQueryService;
import cn.shopex.ecshopx.goods.service.memberprice.MemberPriceListQueryService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsBatchService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsDetailOrchestratorService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsPriceAndStoreService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsFilterRequestParser;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemShareInfoService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsFilterService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappGoodsItemsListService;
import cn.shopex.ecshopx.goods.service.wxapp.WxappShopItemsListService;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontCheckShareSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontItemsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontShopItemsListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontPriceStoreSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontItemsDetailSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontItemFavSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontBatchItemsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontItemsFilterSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontKeywordsSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsScancodeAddcartBodyDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsScancodeAddcartSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontShareInfoSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsRecommendParam400EnvelopeDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsMemberPriceListSuccessEnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontParam422EnvelopeDoc;
import cn.shopex.ecshopx.goods.api.front.v1.doc.GoodsFrontBizFailEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontUnauthorizedDingoEnvelopeDoc;
import cn.shopex.ecshopx.espier.api.front.v1.doc.EspierFrontDisabled403EnvelopeDoc;
import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysServerErrorEnvelopeDoc;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@DingoResponse(
		resource = DingoResponse.ResourceStyle.DINGO,
		badRequest = DingoResponse.BadRequestStyle.DINGO_400,
		unauthorized = true,
		notFound = false)
@FrontNoAuth
@Tag(name = "H5-商品", description = "wxapp 商品列表/详情/筛选/关键词/收藏/分享（goods items front）")
@RestController("goodsFrontV1Items")
@RequestMapping("/api/v1/h5app/wxapp/goods")
public class ItemsController {

	private final WxappScanCodeAddCartService wxappScanCodeAddCartService;
	private final ItemsUserItemShareCheckService itemsUserItemShareCheckService;
	private final WxappItemIntroService wxappItemIntroService;
	private final WxappGoodsItemsListService wxappGoodsItemsListService;
	private final WxappShopItemsListService wxappShopItemsListService;
	private final WxappGoodsItemsFilterRequestParser wxappGoodsItemsFilterRequestParser;
	private final WxappGoodsItemsFilterService wxappGoodsItemsFilterService;
	private final GoodsKeywordsQueryService goodsKeywordsQueryService;
	private final WxappGoodsItemsBatchService wxappGoodsItemsBatchService;
	private final WxappGoodsItemsDetailOrchestratorService wxappGoodsItemsDetailOrchestratorService;
	private final WxappGoodsItemsPriceAndStoreService wxappGoodsItemsPriceAndStoreService;
	private final WxappItemsFavStatusService wxappItemsFavStatusService;
	private final MemberPriceListQueryService memberPriceListQueryService;
	private final WxappGoodsItemShareInfoService wxappGoodsItemShareInfoService;
	private final LangueProperties langueProperties;

	public ItemsController(
			WxappScanCodeAddCartService wxappScanCodeAddCartService,
			ItemsUserItemShareCheckService itemsUserItemShareCheckService,
			WxappItemIntroService wxappItemIntroService,
			WxappGoodsItemsListService wxappGoodsItemsListService,
			WxappShopItemsListService wxappShopItemsListService,
			WxappGoodsItemsFilterRequestParser wxappGoodsItemsFilterRequestParser,
			WxappGoodsItemsFilterService wxappGoodsItemsFilterService,
			GoodsKeywordsQueryService goodsKeywordsQueryService,
			WxappGoodsItemsBatchService wxappGoodsItemsBatchService,
			WxappGoodsItemsDetailOrchestratorService wxappGoodsItemsDetailOrchestratorService,
			WxappGoodsItemsPriceAndStoreService wxappGoodsItemsPriceAndStoreService,
			WxappItemsFavStatusService wxappItemsFavStatusService,
			MemberPriceListQueryService memberPriceListQueryService,
			WxappGoodsItemShareInfoService wxappGoodsItemShareInfoService,
			LangueProperties langueProperties) {
		this.wxappScanCodeAddCartService = wxappScanCodeAddCartService;
		this.itemsUserItemShareCheckService = itemsUserItemShareCheckService;
		this.wxappItemIntroService = wxappItemIntroService;
		this.wxappGoodsItemsListService = wxappGoodsItemsListService;
		this.wxappShopItemsListService = wxappShopItemsListService;
		this.wxappGoodsItemsFilterRequestParser = wxappGoodsItemsFilterRequestParser;
		this.wxappGoodsItemsFilterService = wxappGoodsItemsFilterService;
		this.goodsKeywordsQueryService = goodsKeywordsQueryService;
		this.wxappGoodsItemsBatchService = wxappGoodsItemsBatchService;
		this.wxappGoodsItemsDetailOrchestratorService = wxappGoodsItemsDetailOrchestratorService;
		this.wxappGoodsItemsPriceAndStoreService = wxappGoodsItemsPriceAndStoreService;
		this.wxappItemsFavStatusService = wxappItemsFavStatusService;
		this.memberPriceListQueryService = memberPriceListQueryService;
		this.wxappGoodsItemShareInfoService = wxappGoodsItemShareInfoService;
		this.langueProperties = langueProperties;
	}

	@Operation(
			summary = "商品列表",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）；user_id 可选（claims 缺失回落 0，cart_num/is_fav/会员价按登录态）。"
					+ "**全部入参经 request.getParameter 读取（签名仅 request）**。page/pageSize 必填 int（缺失/非数字/<1 → 嵌入 422 获取商品列表出错.；pageSize>50 → 422）；keywords 特殊字符 → 嵌入 400 系统当前不支特殊字符搜索。"
					+ "默认模式 is_default 缺省 true（false 走 SKU 全量不分页）；默认模式可走 ES（失败按配置回落 DB 或空列表）。"
					+ "过滤键：item_id 多值/goods_id CSV/approve_status 逗号（无白名单项回落 onsale,only_show）/category 别名与 category_id（销售分类树展开）/main_category（主类目展开）/keywords（名称/简介/货号/条码/标签合并召回）/item_name/tag_id/item_params 多值/regions_id 多值合并/start_price·end_price（元×100）/brand_id/type 0|1/item_type 缺省 services/distributor_id（CSV 多值或单值；≠0 加 is_can_sale；false 忽略）/goodsSort/is_promoter（1/true → 平台+佣金价）/rebate_type CSV/card_id（折扣卡商品圈定）/store_status/is_tdk=1/isShopScreen=1（store 加物流仓）/promoter_shop_id+promoter_onsale（导购在售圈定，空/非法 → 空列表）/country_code。"
					+ "data：total_count/list/cur 恒在；默认模式附 newFilter（26 列回显）/brand_list/select_tags_list；is_tdk=1 附 tdk_data；导购 gate 判空附 nosalestore。"
					+ "行富化：库存汇总/多语言/药品/门店 SKU replace/distributor_info/会员价或推广佣金/促销标签/收藏购物车/跨境税/type 字符串化/logistics_store。副作用：cur 缺省插 CNY 行；其余只读。",
			operationId = "h5app.wxapp.goods.items.list",
			parameters = {
				@Parameter(name = "page", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, required = true,
						description = "页码（必填 int ≥1；缺失/非法 → 嵌入 422）", example = "1", schema = @Schema(type = "integer")),
				@Parameter(name = "pageSize", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY, required = true,
						description = "每页条数（必填 int 1..50；>50 → 嵌入 422）", example = "20", schema = @Schema(type = "integer")),
				@Parameter(name = "keywords", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "关键词（名称/简介/货号/条码/标签合并召回；特殊字符 → 嵌入 400）", example = "口罩", schema = @Schema(type = "string")),
				@Parameter(name = "item_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "SKU id 多值（非数字段忽略）", example = "101", schema = @Schema(type = "string")),
				@Parameter(name = "goods_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "SPU id CSV", example = "11", schema = @Schema(type = "string")),
				@Parameter(name = "approve_status", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "状态逗号多值（无 onsale/only_show 项 → 回落二者）", example = "onsale", schema = @Schema(type = "string")),
				@Parameter(name = "category", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "销售分类别名（等价 category_id）", example = "10", schema = @Schema(type = "string")),
				@Parameter(name = "category_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "销售分类 id（分类树展开商品集；覆盖 category 别名）", example = "10", schema = @Schema(type = "string")),
				@Parameter(name = "main_category", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "主类目 id（展开 item_category keys；非数字忽略）", example = "1", schema = @Schema(type = "string")),
				@Parameter(name = "item_name", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "商品名过滤", example = "口罩", schema = @Schema(type = "string")),
				@Parameter(name = "tag_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "标签 id（关联商品交集）", example = "5", schema = @Schema(type = "string")),
				@Parameter(name = "item_params", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "商品参数多值", schema = @Schema(type = "string")),
				@Parameter(name = "regions_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "区域 id（多值合并逗号串）", example = "310000", schema = @Schema(type = "string")),
				@Parameter(name = "start_price", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "起价（元；×100 转分 gte；0/非法忽略）", example = "10", schema = @Schema(type = "string")),
				@Parameter(name = "end_price", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "止价（元；×100 转分 lte）", example = "100", schema = @Schema(type = "string")),
				@Parameter(name = "brand_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "品牌 id（非零 int）", example = "20", schema = @Schema(type = "string")),
				@Parameter(name = "type", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "商品类型（仅 0/1 生效）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "item_type", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "货品类型（缺省 services）", example = "normal", schema = @Schema(type = "string", defaultValue = "services")),
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（CSV 多值或单值；≠0 加 is_can_sale；false 字面量忽略；is_promoter 时强制 0）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "goodsSort", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "排序 token（缺省空串）", example = "sales", schema = @Schema(type = "string")),
				@Parameter(name = "is_promoter", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "推广模式（1/true → distributor_id=0 + 佣金价三键；select 模式加 rebate=1）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "rebate_type", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "佣金类型 CSV", schema = @Schema(type = "string")),
				@Parameter(name = "is_default", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "默认商品维度（缺省 true；false → SKU 全量不分页无 newFilter/brand_list）", example = "true", schema = @Schema(type = "string", defaultValue = "true")),
				@Parameter(name = "card_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "折扣卡 id（卡适用商品圈定）", schema = @Schema(type = "string")),
				@Parameter(name = "is_tdk", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "TDK 开关（1 → data.tdk_data）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "store_status", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "库存状态过滤", schema = @Schema(type = "string")),
				@Parameter(name = "isShopScreen", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "门店大屏（1 → store 累加 logistics_store）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "promoter_shop_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "导购门店 id（与 promoter_onsale 联用；无在售/非法 → 空列表）", schema = @Schema(type = "string")),
				@Parameter(name = "promoter_onsale", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "导购在售开关（1/true）", schema = @Schema(type = "string")),
				@Parameter(name = "country_code", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "语种（多语言/TDK 切片）", example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list,cur,+条件键}（example 节选，行完整键集见 GoodsFrontItemsListRow allOf GoodsItemsListRow）。业务失败同 200：嵌入 422（分页校验 获取商品列表出错.）或嵌入 400（keywords 特殊字符），无 code 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsFrontItemsListSuccessEnvelopeDoc.class,
													GoodsFrontParam422EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行节选 + cur + 默认模式附加键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"item_id\":101,\"goods_id\":11,\"item_name\":\"口罩\",\"price\":10000,\"store\":100,\"nospec\":\"true\",\"approve_status\":\"onsale\",\"type\":\"0\",\"cart_num\":0,\"is_fav\":false,\"logistics_store\":0,\"cross_border_tax\":0,\"cross_border_tax_rate\":0,\"distributor_info\":{\"distributor_id\":\"0\",\"company_id\":\"11\",\"name\":\"平台自营\",\"logo\":\"\"},\"promotion_activity\":[]}],\"cur\":{\"id\":\"1\",\"company_id\":\"11\",\"currency\":\"CNY\",\"title\":\"中国人民币\",\"symbol\":\"￥\",\"rate\":1,\"is_default\":true,\"use_platform\":\"normal\"},\"newFilter\":{\"distributor_id\":[0],\"approve_status\":[\"onsale\",\"only_show\"],\"audit_status\":\"approved\"},\"brand_list\":{\"total_count\":0,\"list\":[]},\"select_tags_list\":[]}}"),
									@ExampleObject(
											name = "success-empty",
											summary = "空态（导购无在售等）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[],\"cur\":{\"company_id\":\"11\",\"currency\":\"CNY\",\"title\":\"中国人民币\",\"symbol\":\"￥\",\"rate\":1,\"is_default\":true}}}"),
									@ExampleObject(
											name = "fail-paging",
											summary = "pageSize 缺失（嵌入 422）",
											value = "{\"data\":{\"message\":\"获取商品列表出错.\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/ES/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/items", name = "商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsList(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseOptionalUserIdFromRequest(request);
		Map<String, Object> data = wxappGoodsItemsListService.execute(companyId, userId, request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "商品筛选条件",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）。"
					+ "**入参三通道**：query filter=JSON 对象串（{col:value, col|op:value, or:{...}}；解析失败回落）→ filter[col] / filter[col][] bracket 键（重复键合并数组）→ 其余键忽略；is_default 被移除。"
					+ "条件格式 col 或 col|op（op：contains/like/gt/lt/gte/lte/neq/direct；col 须在 items 82 列白名单，非法列忽略）；or 子对象为 OR 组；标量/数组=等值或 IN。"
					+ "data 4 固定键 main_category_ids/distributor_ids/item_params/item_spec（3 键属性组+2 键值行）+ 条件 main_category_list（5 键顶级类目行）/distributor_list（3 键店铺名行前 10）。只读。",
			operationId = "h5app.wxapp.goods.items.filter",
			parameters = {
				@Parameter(name = "filter", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "筛选 JSON 对象串（优先；键 col 或 col|op；or 子对象 OR 组）",
						example = "{\"approve_status\":\"onsale\",\"price|gte\":1000}", schema = @Schema(type = "string")),
				@Parameter(name = "filter[approve_status]", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "bracket 形式条件键（示例：状态等值；任意白名单 col 均可，重复键/[]后缀合并数组）",
						example = "onsale", schema = @Schema(type = "string")),
				@Parameter(name = "filter[price|gte]", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "bracket 形式操作符键（示例：价格下限，分）", example = "1000", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data=筛选聚合（4 固定键+2 条件键；无命中各数组 []）。本方法无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsFrontItemsFilterSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"main_category_ids\":[1],\"distributor_ids\":[9],\"item_params\":[{\"attribute_id\":20,\"attribute_name\":\"颜色\",\"values\":[{\"attribute_value_id\":30,\"attribute_value_name\":\"红色\"}]}],\"item_spec\":[],\"main_category_list\":[{\"category_id\":1,\"category_name\":\"服装\",\"is_main_category\":1,\"parent_id\":0,\"sort\":0}],\"distributor_list\":[{\"name\":\"示例店铺\",\"shop_code\":\"S001\",\"distributor_id\":9}]}}"),
									@ExampleObject(
											name = "success-empty",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"main_category_ids\":[],\"distributor_ids\":[],\"item_params\":[],\"item_spec\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/items/filter", name = "商品筛选条件")
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsFilter(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		Map<String, Object> filterMap = wxappGoodsItemsFilterRequestParser.parseFilter(request);
		Map<String, Object> data = wxappGoodsItemsFilterService.buildFilterResult(companyId, filterMap);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "小店商品列表",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）；user_id 可选。"
					+ "**全部入参经 request 读取**。shop_user_id 推广范围 user（Long 非法→0，缺省登录会员）；goodsMode=all 全部推广商品否则 select rebate=1；推广 JOIN 计数 0/goods 集空 → **早退 {total_count:0,list:[]} 无附加键**。"
					+ "page/pageSize 宽松（缺省 1/20；非法/≤0 归一；**无 422 分页校验**，区别 /goods/items）；keywords 同时写 item_name+keywords；distributor_id 原样串（false 忽略）；category_id 宽松 Long 树展开；goodsSort；country_code。"
					+ "恒 is_default=true/approve_status=onsale,only_show。data：total_count/list/goods_total/brand_list/select_tags_list + 条件 nosalestore（gate 判空时仅前三键）。"
					+ "行富化：会员价+促销标签+无标签去 activity_price+**store 三级回填**（行 store>0 保留 → 店铺 distributor_items.store → 平台在售 SKU；is_total_store=true 禁平台回填）；无 cur/newFilter/tdk_data/cart_num/is_fav/跨境税。只读。",
			operationId = "h5app.wxapp.goods.shopitems.list",
			parameters = {
				@Parameter(name = "shop_user_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "推广范围会员 id（Long；非法→0；缺省登录会员）", example = "101", schema = @Schema(type = "string")),
				@Parameter(name = "page", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "页码（宽松 int；缺省 1；非法/<1 归一 1）", example = "1", schema = @Schema(type = "integer", defaultValue = "1")),
				@Parameter(name = "pageSize", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "每页条数（宽松 int；缺省 20；非法/≤0 归一 20；无上限校验）", example = "20", schema = @Schema(type = "integer", defaultValue = "20")),
				@Parameter(name = "keywords", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "关键词（同时写 item_name+keywords）", example = "口罩", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（原样串透传；false 忽略）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "category_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "销售分类 id（宽松 Long；>0 树展开 item_id 集）", example = "10", schema = @Schema(type = "string")),
				@Parameter(name = "goodsSort", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "排序 token", schema = @Schema(type = "string")),
				@Parameter(name = "country_code", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "语种（多语言；缺省请求语种/JWT/zh-CN）", example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data=小店列表（example 节选，行键集见 GoodsFrontItemsListRow；早退/gate 空态键集缩减）。本方法无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsFrontShopItemsListSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "命中（行节选+附加键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"item_id\":101,\"item_name\":\"口罩\",\"price\":10000,\"store\":50,\"approve_status\":\"onsale\",\"promotion_activity\":[]}],\"goods_total\":1,\"brand_list\":{\"total_count\":0,\"list\":[]},\"select_tags_list\":[]}}"),
									@ExampleObject(
											name = "success-early-empty",
											summary = "推广集空早退（无附加键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":0,\"list\":[]}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/shopitems", name = "小店商品列表")
	public ResponseEntity<ApiResult<Map<String, Object>>> getShopItemsList(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseOptionalUserIdFromRequest(request);
		Map<String, Object> data = wxappShopItemsListService.execute(companyId, userId, request);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "商品文描",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）；匿名须可识别租户来源（claims / query company_id / query appid / header authorizer-appid / Origin / Referer 之一，全缺 → 真实 401 Dingo 401001）。"
					+ "item_id（path）必填正 Long（空白 → 422 商品ID无效〔validation.required〕；<1 → validation.min.numeric；非数字 → validation.integer；BadRequest embedded 422 + DINGO_400 → HTTP 200 嵌入 422，errors 键不展开）。"
					+ "**成功返回 text/html;charset=UTF-8 纯文描体**（非 JSON 信封）：平台行存在走 platform 详情否则 supplier 详情；intro null → 空串；String 原样；Map/List → JSON 序列化。"
					+ "商品不存在/详情空 → 嵌入 422 商品不存在或已下架（JSON）。claims.woa_appid 透传详情富化。只读。",
			operationId = "h5app.wxapp.goods.itemintro",
			parameters = {
				@Parameter(name = "item_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, required = true,
						description = "商品 SKU id（必填正 Long；空白/<1/非数字 → 嵌入 422 商品ID无效）", example = "101", schema = @Schema(type = "string")),
				@Parameter(name = "company_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "租户来源兜底（匿名无 claims 时可作租户识别依据之一）", example = "11", schema = @Schema(type = "string")),
				@Parameter(name = "appid", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "小程序 appid（租户识别依据之一）", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200 双形态：成功 text/html 纯文描体（intro 字符串/JSON 序列化/空串）；参数或业务失败 application/json 嵌入 422 {data:{message,status_code}}（商品ID无效/商品不存在或已下架，无 code 键）。",
				content = {
					@Content(
							mediaType = "text/html",
							schema = @Schema(type = "string", description = "商品文描 HTML/文本（intro null → 空串）"),
							examples = @ExampleObject(name = "intro-html", value = "<p>商品详情文描</p>")),
					@Content(
							mediaType = "application/json",
							schema = @Schema(oneOf = {GoodsFrontParam422EnvelopeDoc.class, GoodsFrontBizFailEnvelopeDoc.class}),
							examples = {
								@ExampleObject(
										name = "fail-item-id",
										summary = "item_id 非法（嵌入 422）",
										value = "{\"data\":{\"message\":\"商品ID无效\",\"status_code\":422}}"),
								@ExampleObject(
										name = "fail-not-found",
										summary = "商品不存在（嵌入 422）",
										value = "{\"data\":{\"message\":\"商品不存在或已下架\",\"status_code\":422}}")
							})
				}),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：匿名租户来源全缺（无 claims/company_id/appid/authorizer-appid/Origin/Referer）或 company 属性缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(
			value = "/itemintro/{item_id}",
			name = "商品文描",
			produces = "text/html;charset=UTF-8")
	public ResponseEntity<String> getItemsIntro(
			@Parameter(hidden = true) @PathVariable("item_id") String itemIdStr,
			@Parameter(hidden = true) HttpServletRequest request) {
		long itemId = parsePathItemIdForWxappIntro(itemIdStr);
		requireWxappIntroAccessContextOrUnauthorized(request);
		long companyId = parseCompanyIdFromRequest(request);
		String authorizerAppId = parseOptionalWoaAppidFromRequest(request);
		String body = wxappItemIntroService.buildIntroBody(companyId, itemId, authorizerAppId);
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
				.body(body);
	}

	@Operation(
			summary = "商品会员价",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）。"
					+ "item_id（path）必填正 Long（空白 → 422 获取会员价详情出错.〔validation.required〕；<1 → min.numeric；非数字 → integer；BadRequest embedded 422，errors 不展开）。"
					+ "商品行不存在 → 嵌入 422 商品获取失败。多规格（nospec false/0）取全部 SKU 否则单 SKU；不分页。"
					+ "data 恒 2 键 total_count/list（**复用 admin GoodsMemberPriceListSuccessEnvelope 同源**：基础行+富化+药品条件键+item_spec/item_spec_desc+memberGrade 两桶等级模板 mprice 回填）；请求语种多语言。只读。",
			operationId = "h5app.wxapp.goods.memberprice",
			parameters = {
				@Parameter(name = "item_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, required = true,
						description = "商品 SKU id（必填正 Long；空白/<1/非数字 → 嵌入 422 获取会员价详情出错.）", example = "101", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data={total_count,list}（行键集见 GoodsMemberPriceListRow）。业务失败：嵌入 422（获取会员价详情出错./商品获取失败，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsMemberPriceListSuccessEnvelopeDoc.class,
													GoodsFrontParam422EnvelopeDoc.class,
													GoodsFrontBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "单规格（行节选 + memberGrade）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"item_id\":101,\"item_name\":\"口罩\",\"price\":10000,\"memberGrade\":{\"vipGrade\":{},\"grade\":{\"1\":{\"vip_grade_id\":1,\"grade_name\":\"VIP1\",\"mprice\":\"9000\"}}}}]}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "商品不存在（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品获取失败\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/memberprice/{item_id}", name = "商品会员价")
	public ResponseEntity<ApiResult<Map<String, Object>>> getMemberPriceList(
			@Parameter(hidden = true) @PathVariable("item_id") String itemIdStr,
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		long itemId = parsePathItemIdForMemberPrice(itemIdStr);
		Map<String, Object> data =
				memberPriceListQueryService.getMemberPriceList(companyId, itemId, RequestLangTag.current(langueProperties));
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "店铺热门关键词",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）。"
					+ "distributor_id（签名外 request 读取）：空白 → 0；**含小数点/非数字 → 嵌入 422 参数错误.**（fieldErrors distributor_id=validation.integer 内部携带不展开）；负数按原值查询。"
					+ "店铺无命中且 ≠0 → 回落平台（0）重查。data 3 固定键 total_count/list（4 键行 id ASC）/content（list.content 字符串投影，null → 空串）。只读。",
			operationId = "h5app.wxapp.goods.keywords",
			parameters = {
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（空白 → 0；小数/非数字 → 嵌入 422 参数错误.；无命中回落平台）", example = "0", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data={total_count,list,content}。业务失败：嵌入 422 参数错误.（distributor_id 非法，无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsFrontKeywordsSuccessEnvelopeDoc.class,
													GoodsFrontParam422EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"total_count\":1,\"list\":[{\"id\":1,\"company_id\":11,\"distributor_id\":0,\"content\":\"口罩\"}],\"content\":[\"口罩\"]}}"),
									@ExampleObject(
											name = "fail-distributor",
											summary = "distributor_id 非法（嵌入 422）",
											value = "{\"data\":{\"message\":\"参数错误.\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/keywords", name = "店铺热门关键词")
	public ResponseEntity<ApiResult<Map<String, Object>>> getKeywords(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		long distributorId = parseOptionalIntegerDistributorIdForKeywords(request);
		Map<String, Object> data = goodsKeywordsQueryService.listByShopForWxapp(companyId, distributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "商品收藏",
			description =
					"鉴权面 front：方法级 @FrontAuth 覆盖类级 @FrontNoAuth（沿用分组默认 FrontToken；拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；claims.user_id 缺失/≤0 → 真实 401。"
					+ "item_id（path）宽松 Long（空白/非数字 → **fav=0 不抛错**；负数也按原值查询）。data 恒 1 键 fav（0/1；按 user_id+item_id 查 member_items_fav，**不筛 company_id**）。只读。",
			operationId = "h5app.wxapp.goods.items.fav",
			parameters = {
				@Parameter(name = "item_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, required = true,
						description = "商品 SKU id（宽松 Long；非法 → fav=0）", example = "101", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data={fav:0|1}。本方法无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsFrontItemFavSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(name = "success-faved", value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"fav\":1}}"),
									@ExampleObject(name = "success-not-faved", value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"fav\":0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 JWT 缺失/非法或方法内 user_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/items/{item_id}/fav", name = "商品收藏")
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsFav(
			@Parameter(hidden = true) @PathVariable("item_id") String itemIdStr,
			@Parameter(hidden = true) HttpServletRequest request) {
		long userId = parseRequiredUserIdFromRequest(request);
		Long parsed = parsePathItemIdSoft(itemIdStr);
		int fav = parsed == null ? 0 : wxappItemsFavStatusService.isFavorited(userId, parsed.longValue());
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("fav", fav);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "检查是否可分享",
			description =
					"鉴权面 front：方法级 @FrontAuth 覆盖类级 @FrontNoAuth（沿用分组默认 FrontToken；拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；claims.user_id 缺失/≤0 → 真实 401（unauthorized=true → Dingo 401001）。"
					+ "无入参。data：status 恒在（Boolean）——ItemShareSetting 未开启恒 true；开启则会员 grade_id 或 VIP 等级键命中 valid_grade → true；否则 false 并附 msg（提示文案）/page（跳转页，Object 原样）。只读 Redis 设置 + 会员/VIP 查询。",
			operationId = "h5app.wxapp.goods.checkshare.items")
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data={status}（可分享）或 {status:false,msg,page}（拒绝）。本方法无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsFrontCheckShareSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success-allowed",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true}}"),
									@ExampleObject(
											name = "success-denied",
											summary = "拒绝（附 msg/page）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":false,\"msg\":\"暂无分享权限\",\"page\":\"\"}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 JWT 缺失/非法或方法内 company/user_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/checkshare/items", name = "检查是否可分享")
	public ResponseEntity<ApiResult<Map<String, Object>>> checkShare(
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseRequiredUserIdFromRequest(request);
		Map<String, Object> data = itemsUserItemShareCheckService.checkUserItemShare(companyId, userId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "分享商品信息",
			description =
					"鉴权面 front：方法级 @FrontAuth 覆盖类级 @FrontNoAuth（沿用分组默认 FrontToken；拦截器 401 Dingo 401001 / disabled 403 Dingo 403001）；claims.user_id 缺失/≤0 → 真实 401。"
					+ "item_id（path）宽松 Long（非法/<1 → 嵌入 422 商品不存在或者已下架）；分享轻量行不存在 → 422 同文案。"
					+ "data 5 固定键 item_id/item_name/brief/price（null 保留）/pics（url+isCode 2 键行；pics_create_qrcode JSON 数组下标对齐，文本 true/布尔 true 才 isCode=true）。只读。",
			operationId = "h5app.wxapp.goods.share.items",
			parameters = {
				@Parameter(name = "item_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, required = true,
						description = "商品 SKU id（宽松正 Long；非法/<1 → 嵌入 422）", example = "101", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data=5 固定键分享信息。业务失败：嵌入 422 商品不存在或者已下架（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsFrontShareInfoSuccessEnvelopeDoc.class,
													GoodsFrontBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_id\":101,\"item_name\":\"口罩\",\"brief\":null,\"price\":10000,\"pics\":[{\"url\":\"https://cdn.example.com/p1.jpg\",\"isCode\":false}]}}"),
									@ExampleObject(
											name = "fail-not-found",
											value = "{\"data\":{\"message\":\"商品不存在或者已下架\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：FrontAuth 拦截器 JWT 缺失/非法或方法内 company/user_id 缺陷 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@FrontAuth
	@GetMapping(value = "/share/items/{item_id}", name = "分享商品信息")
	public ResponseEntity<ApiResult<Map<String, Object>>> getShareInfo(
			@Parameter(hidden = true) @PathVariable("item_id") String itemIdStr,
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		Long parsed = parsePathItemIdSoft(itemIdStr);
		if (parsed == null || parsed < 1L) {
			throw new ResourceException("商品不存在或者已下架");
		}
		Map<String, Object> data = wxappGoodsItemShareInfoService.buildSharePayload(companyId, parsed);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "批量获取商品基本信息",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）。"
					+ "item_ids CSV（PHP intval 语义：Long 失败回退 Double 截断；≤0 忽略；去重保序；空/全非法 → data=[] 不查库）。"
					+ "distributor_id 宽松 Long（undefined/null → 0；standard 云店且 &gt;0 时 merge 门店销售价到 price，与列表一致）。"
					+ "**data 为行数组**（5 固定键 item_id/item_name/itemName/price/pics；多语言覆盖后 itemName 同步；price null → 0）；轻量查询**不校验上架/审核态**。只读。",
			operationId = "h5app.wxapp.goods.items.batch",
			parameters = {
				@Parameter(name = "item_ids", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "SKU id CSV（intval 语义去重保序；空 → []）", example = "101,102", schema = @Schema(type = "string", defaultValue = "")),
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（宽松 Long；undefined/null → 0；standard 且 &gt;0 时覆盖 price 为门店价）", example = "0",
						schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data=行数组（5 键；空/全非法 → []）。本方法无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsFrontBatchItemsSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[{\"item_id\":101,\"item_name\":\"口罩\",\"itemName\":\"口罩\",\"price\":10000,\"pics\":null}]}"),
									@ExampleObject(
											name = "success-empty",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":[]}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/items/batch", name = "批量获取商品基本信息")
	public ResponseEntity<ApiResult<List<Map<String, Object>>>> getBatchItems(
			@Parameter(hidden = true) @RequestParam(value = "item_ids", required = false, defaultValue = "") String itemIdsStr,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		String countryCode = RequestLangTag.current(langueProperties);
		long distributorId = parseDistributorIdRaw(distributorIdRaw);
		List<Map<String, Object>> data = wxappGoodsItemsBatchService.execute(companyId, itemIdsStr, countryCode, distributorId);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "商品详情",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）；user_id/woa_appid/grade_id 可选（claims 优先）。"
					+ "goods_id>0 优先反查默认 SKU（preview 走 supplier approved 默认）；否则 path item_id（宽松 Long；无效且无 goods_id → 422 商品不存在或下架）；行缺失/audit_status≠approved → 422 同文案。"
					+ "view_mode=preview 供应商预览（跳过物流富化）；distributor_id 宽松 Long（undefined/null → 0；>0 店铺 merge，详情无效 → data={item_id:0}）；isShopScreen=1 store 加物流仓；is_tdk=1 附 tdk_data；country_code TDK 语种。"
					+ "活动限定 SKU 集换 id；limited_time_sale/seckill/group 活动分支（act_price/limit_num/sales_store/seckill_id/groups_list/activity_info；spec 仅活动 SKU 按 act_price 升序首行覆写主行）；否则 normal（activity_type=normal/会员价含动态 {lv_type}_price/promotion_activity/promoter_price/cur）。"
					+ "后置：memberpreference_activity/kaquan_list/no_post/limited_buy 等级命中 activity_info/store·sales 对齐/拼团 min/rate_status/sales_setting/store_setting/TDK/药品/custom_spec/itemName/design_works。**is_total_store 剔除**。"
					+ "standard 非大屏非活动非供应商 → 云店可售合并。副作用：cur 缺省插 CNY 行；其余只读。",
			operationId = "h5app.wxapp.goods.items.detail",
			parameters = {
				@Parameter(name = "item_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, required = true,
						description = "商品 SKU id 或商品 URL 别名 url_key（数字按 item_id 解析；非数字按 [a-z0-9-] slug 反查同公司默认 SKU，不合法/保留词/未命中 → 422）", example = "101", schema = @Schema(type = "string")),
				@Parameter(name = "view_mode", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "视图模式（preview → 供应商 approved 预览，跳过物流富化）", example = "", schema = @Schema(type = "string")),
				@Parameter(name = "goods_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "SPU id（原生 Long >0 优先反查默认 SKU；非数字 → Spring 转换失败）", example = "11", schema = @Schema(type = "integer")),
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（宽松 Long；undefined/null/非数字 → 0；>0 店铺 merge）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "isShopScreen", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "门店大屏（1 → store 累加物流仓；云店合并不生效）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "is_tdk", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "TDK 开关（1 → data.tdk_data）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "country_code", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "TDK 语种（缺省请求语种/JWT country_code）", example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=详情行+前台覆盖（example 节选，完整键集见 GoodsFrontItemsDetailData allOf GoodsItemsDetailRow）；详情无效 → {item_id:0}。业务失败：嵌入 422 商品不存在或下架（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsFrontItemsDetailSuccessEnvelopeDoc.class,
													GoodsFrontBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-normal",
											summary = "normal 分支（节选）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_id\":101,\"goods_id\":11,\"item_name\":\"口罩\",\"itemName\":\"口罩\",\"price\":10000,\"store\":50,\"sales\":12,\"nospec\":\"true\",\"approve_status\":\"onsale\",\"activity_type\":\"normal\",\"promoter_price\":0,\"promotion_activity\":[],\"cur\":{\"currency\":\"CNY\",\"title\":\"中国人民币\",\"symbol\":\"￥\",\"rate\":1.0,\"is_default\":true,\"use_platform\":\"normal\"},\"kaquan_list\":{\"total_count\":\"0\",\"pagers\":{\"total\":\"0\"},\"list\":[]},\"no_post\":[],\"rate_status\":false,\"sales_setting\":true,\"store_setting\":true,\"design_works\":[],\"spec_items\":[]}}"),
									@ExampleObject(
											name = "success-invalid-detail",
											summary = "详情无效（仅 item_id:0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_id\":0}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "商品不存在/未审核（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品不存在或下架\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/items/{item_id}", name = "商品详情")
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsDetail(
			@Parameter(hidden = true) @PathVariable("item_id") String itemIdStr,
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "view_mode", required = false) String viewMode,
			@Parameter(hidden = true) @RequestParam(value = "goods_id", required = false) Long goodsId,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "isShopScreen", required = false) String isShopScreenRaw,
			@Parameter(hidden = true) @RequestParam(value = "is_tdk", required = false) String isTdkRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseOptionalUserIdFromRequest(request);
		String authorizerAppId = parseOptionalWoaAppidFromRequest(request);
		Long pathItemParsed = parsePathItemIdSoft(itemIdStr);
		boolean goodsIdOverride = goodsId != null && goodsId > 0L;
		long pathItem = 0L;
		if (!goodsIdOverride) {
			if (pathItemParsed != null) {
				if (pathItemParsed < 1L) {
					throw new ResourceException("商品不存在或下架");
				}
				pathItem = pathItemParsed;
			} else {
				pathItem =
						wxappGoodsItemsDetailOrchestratorService.resolveItemIdByUrlKeyOrThrow(
								companyId, itemIdStr, viewMode);
			}
		}
		long distributorId = parseDistributorIdRaw(distributorIdRaw);
		boolean needTdk = "1".equals(isTdkRaw == null ? "" : isTdkRaw.trim());
		Map<String, Object> data = wxappGoodsItemsDetailOrchestratorService.execute(request, pathItem, companyId, userId, authorizerAppId, viewMode, goodsId,
				distributorId, needTdk);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "商品详情新",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）；user_id/woa_appid/grade_id 可选。"
					+ "**与 /items/{item_id} 同一 orchestrator，仅 item_id 改 query 传递**。goods_id>0 优先反查默认 SKU（preview 走 supplier）；否则 query item_id（宽松 Long；无效且无 goods_id → 422 商品不存在或下架）；行缺失/未 approved → 422 同文案。"
					+ "view_mode=preview 供应商预览；distributor_id 宽松 Long（undefined/null → 0；>0 店铺 merge，详情无效 → data={item_id:0}）；isShopScreen=1 store 加物流仓；is_tdk=1 附 tdk_data；country_code TDK 语种。"
					+ "活动/normal 分支、后置 16-28 步、is_total_store 剔除、standard 云店可售合并均同 /items/{item_id}（键集见 GoodsFrontItemsDetailData）。副作用：cur 缺省插 CNY 行；其余只读。",
			operationId = "h5app.wxapp.goods.newitems",
			parameters = {
				@Parameter(name = "item_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "商品 SKU id（query 宽松 Long；goods_id 缺省时必填有效否则 422）", example = "101", schema = @Schema(type = "string")),
				@Parameter(name = "view_mode", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "视图模式（preview → 供应商 approved 预览，跳过物流富化）", schema = @Schema(type = "string")),
				@Parameter(name = "goods_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "SPU id（原生 Long >0 优先反查默认 SKU；非数字 → Spring 转换失败）", example = "11", schema = @Schema(type = "integer")),
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（宽松 Long；undefined/null/非数字 → 0；>0 店铺 merge）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "isShopScreen", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "门店大屏（1 → store 累加物流仓；云店合并不生效）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "is_tdk", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "TDK 开关（1 → data.tdk_data）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "country_code", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "TDK 语种（缺省请求语种/JWT country_code）", example = "zh-CN", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功：标准 ApiResult data=详情行+前台覆盖（example 节选，完整键集见 GoodsFrontItemsDetailData）；详情无效 → {item_id:0}。业务失败：嵌入 422 商品不存在或下架（无 code 键）。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsFrontItemsDetailSuccessEnvelopeDoc.class,
													GoodsFrontBizFailEnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-normal",
											summary = "normal 分支（节选）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_id\":101,\"goods_id\":11,\"item_name\":\"口罩\",\"itemName\":\"口罩\",\"price\":10000,\"store\":50,\"activity_type\":\"normal\",\"promoter_price\":0,\"promotion_activity\":[],\"kaquan_list\":{\"total_count\":\"0\",\"pagers\":{\"total\":\"0\"},\"list\":[]},\"no_post\":[],\"rate_status\":false,\"sales_setting\":true,\"store_setting\":true,\"design_works\":[],\"spec_items\":[]}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "商品不存在/未审核（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品不存在或下架\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB/Redis 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/newitems", name = "商品详情新")
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsDetailNew(
			@Parameter(hidden = true) @RequestParam(value = "item_id", required = false) String itemIdStr,
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(value = "view_mode", required = false) String viewMode,
			@Parameter(hidden = true) @RequestParam(value = "goods_id", required = false) Long goodsId,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) @RequestParam(value = "isShopScreen", required = false) String isShopScreenRaw,
			@Parameter(hidden = true) @RequestParam(value = "is_tdk", required = false) String isTdkRaw) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseOptionalUserIdFromRequest(request);
		String authorizerAppId = parseOptionalWoaAppidFromRequest(request);
		Long pathItemParsed = parsePathItemIdSoft(itemIdStr);
		boolean goodsIdOverride = goodsId != null && goodsId > 0L;
		if (!goodsIdOverride && (pathItemParsed == null || pathItemParsed < 1L)) {
			throw new ResourceException("商品不存在或下架");
		}
		long pathItem = pathItemParsed != null ? pathItemParsed : 0L;
		long distributorId = parseDistributorIdRaw(distributorIdRaw);
		boolean needTdk = "1".equals(isTdkRaw == null ? "" : isTdkRaw.trim());
		Map<String, Object> data = wxappGoodsItemsDetailOrchestratorService.execute(request, pathItem, companyId, userId, authorizerAppId, viewMode, goodsId,
				distributorId, needTdk);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	@Operation(
			summary = "商品价格库存",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）；user_id/woa_appid 可选。"
					+ "item_id（path）宽松解析（空白/非数字/<1 → **data={item_id:0} 不抛错**）；distributor_id 宽松 Long（undefined/null 字面量 → 0；>0 店铺 merge 否则 platform）；isShopScreen=1 → store 累加物流仓。"
					+ "活动限定 SKU 集不含 path id → 改用首个限定 id；limited_time_sale/seckill/group 活动分支（act_price/activity_price）否则 normal 分支（member_price/vip_price/svip_price 会员条件键）。"
					+ "data 为 10 键白名单投影（containsKey 才输出）+ 条件 spec_items（每 SKU 同白名单）；store：item_total_store 优先 → 拼团 min → standard 云店可售合并。只读。",
			operationId = "h5app.wxapp.goods.items.price.store",
			parameters = {
				@Parameter(name = "item_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.PATH, required = true,
						description = "商品 SKU id（宽松正 Long；非法 → data={item_id:0}）", example = "101", schema = @Schema(type = "string")),
				@Parameter(name = "distributor_id", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "店铺 id（宽松 Long；undefined/null/非数字 → 0；>0 走店铺 merge）", example = "0", schema = @Schema(type = "string")),
				@Parameter(name = "isShopScreen", in = io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY,
						description = "门店大屏（1 → store 累加 logistics_store；standard 云店合并不生效）", example = "0", schema = @Schema(type = "string"))
			})
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description = "HTTP 200。成功：标准 ApiResult data=白名单 10 键（+条件 spec_items）；非法 item_id/详情无效 → {item_id:0}。本方法无业务 422 分支。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = GoodsFrontPriceStoreSuccessEnvelopeDoc.class),
								examples = {
									@ExampleObject(
											name = "success",
											summary = "单规格（价格库存键）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_id\":101,\"price\":10000,\"market_price\":12000,\"cost_price\":8000,\"store\":50,\"spec_items\":[]}}"),
									@ExampleObject(
											name = "success-invalid-id",
											summary = "非法 item_id（仅 item_id:0）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_id\":0}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@GetMapping(value = "/items_price_store/{item_id}", name = "商品价格库存")
	public ResponseEntity<ApiResult<Map<String, Object>>> getItemsPriceAndStore(
			@Parameter(hidden = true) @PathVariable("item_id") String itemIdStr,
			@Parameter(hidden = true) @RequestParam(value = "distributor_id", required = false) String distributorIdRaw,
			@Parameter(hidden = true) HttpServletRequest request) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseOptionalUserIdFromRequest(request);
		String authorizerAppId = parseOptionalWoaAppidFromRequest(request);
		long distributorId = parseDistributorIdRaw(distributorIdRaw);
		Map<String, Object> body =
				wxappGoodsItemsPriceAndStoreService.execute(request, itemIdStr, companyId, userId, authorizerAppId, distributorId);
		return ResponseEntity.ok(ApiResult.ok(body));
	}

	@Operation(
			summary = "扫码加购",
			description =
					"鉴权面公开：类级 @FrontNoAuth（security=[]）。company 取拦截器属性（缺失/≤0 → 真实 401 Dingo 401001）；user_id 可选（≤0 仅解析不落购物车）。"
					+ "@FlexibleBody Map + query/form 合并后 body 覆盖；**显式 @RequestParam barcode/distributor_id/isShopScreen 非 null 时最终覆写**。"
					+ "barcode 必填（Number 0/空 → 嵌入 400 条码不能为空；Number 归一 long 串）；按 company+distributor_id（宽松 Long 非法→0）精确匹配 items.barcode → items_barcode 扩展表；多行/id 无效 → 422 商品数据异常；无 → 422 商品未找到。"
					+ "加购核心固定 shop_type=distributor/item_type=normal/num=1/is_checked=true；核心失败 → 422（店铺失效/商品未上架/库存不足/药品上限/起订量等）。"
					+ "data 三形态：未登录 {item_id}；登录成功 {status:true,msg:加入购物车成功}；核心无 cart_id {status:false,msg:加入购物车失败}。副作用：登录时 INSERT/UPDATE 分销购物车。",
			operationId = "h5app.wxapp.goods.scancode.addcart",
			requestBody =
					@io.swagger.v3.oas.annotations.parameters.RequestBody(
							required = false,
							description = "扫码加购入参（@FlexibleBody；query/form 等价；显式同名 @RequestParam 优先）",
							content =
									@Content(
											mediaType = "application/json",
											schema = @Schema(implementation = GoodsScancodeAddcartBodyDoc.class),
											examples =
													@ExampleObject(
															name = "body",
															value = "{\"barcode\":\"6901234567890\",\"distributor_id\":0,\"isShopScreen\":\"0\"}"))))
	@ApiResponses({
		@ApiResponse(
				responseCode = "200",
				description =
						"HTTP 200。成功三形态（未登录 {item_id} / status true / status false）。业务失败同 200：嵌入 422（条码解析/加购核心文案）或嵌入 400（条码不能为空），无 code 键。",
				content =
						@Content(
								mediaType = "application/json",
								schema =
										@Schema(
												oneOf = {
													GoodsScancodeAddcartSuccessEnvelopeDoc.class,
													GoodsFrontBizFailEnvelopeDoc.class,
													GoodsRecommendParam400EnvelopeDoc.class
												}),
								examples = {
									@ExampleObject(
											name = "success-added",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"status\":true,\"msg\":\"加入购物车成功\"}}"),
									@ExampleObject(
											name = "success-anonymous",
											summary = "未登录（仅解析 SKU）",
											value = "{\"code\":200,\"msg\":\"success\",\"data\":{\"item_id\":101}}"),
									@ExampleObject(
											name = "fail-barcode",
											summary = "条码空（嵌入 400）",
											value = "{\"data\":{\"message\":\"条码不能为空\",\"status_code\":400}}"),
									@ExampleObject(
											name = "fail-not-found",
											summary = "条码无匹配（嵌入 422）",
											value = "{\"data\":{\"message\":\"商品未找到\",\"status_code\":422}}")
								})),
		@ApiResponse(
				responseCode = "401",
				description =
						"真实 HTTP 401：拦截器匿名公司解析失败直写，或方法内 company 属性缺失/≤0 → Dingo {data:{message:Unable to authenticate user.,code:401001,status_code:401}}。",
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
				description =
						"未处理异常（GlobalExceptionHandler.handleException），固定文案；DB 异常未捕获走此形态。",
				content =
						@Content(
								mediaType = "application/json",
								schema = @Schema(implementation = CompanysServerErrorEnvelopeDoc.class),
								examples =
										@ExampleObject(
												name = "server-error",
												value = "{\"code\":500,\"msg\":\"服务器内部错误\"}")))
	})
	@SecurityRequirements
	@PostMapping(value = "/scancodeAddcart", name = "扫码加购")
	public ResponseEntity<ApiResult<Map<String, Object>>> scanCodeSales(
			@Parameter(hidden = true) HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(required = false) String barcode,
			@Parameter(hidden = true) @RequestParam(required = false) String distributor_id,
			@Parameter(hidden = true) @RequestParam(required = false) String isShopScreen,
			@Parameter(hidden = true) @FlexibleBody(required = false) Map<String, Object> body) {
		long companyId = parseCompanyIdFromRequest(request);
		long userId = parseOptionalUserIdFromRequest(request);
		Map<String, Object> merged = mergeScancodeParams(request, barcode, distributor_id, isShopScreen, body);
		Map<String, Object> data = wxappScanCodeAddCartService.execute(companyId, userId, merged);
		return ResponseEntity.ok(ApiResult.ok(data));
	}

	private static Map<String, Object> mergeScancodeParams(
			HttpServletRequest request,
			String barcodeParam,
			String distributorIdParam,
			String isShopScreenParam,
			Map<String, Object> body) {
		Map<String, Object> merged = new LinkedHashMap<>(FlexibleHttpServletParameterMap.toObjectMap(request));
		if (body != null) {
			merged.putAll(body);
		}
		if (barcodeParam != null) {
			merged.put("barcode", barcodeParam);
		}
		if (distributorIdParam != null) {
			merged.put("distributor_id", distributorIdParam);
		}
		if (isShopScreenParam != null) {
			merged.put("isShopScreen", isShopScreenParam);
		}
		return merged;
	}

	/**
	 * 文描接口：匿名访问时须具备可识别的租户来源（登录态、显式 company_id、小程序 appid 或浏览器 Origin/Referer 之一）。
	 */
	private static void requireWxappIntroAccessContextOrUnauthorized(HttpServletRequest request) {
		Object claims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (claims instanceof Map<?, ?> m && !m.isEmpty()) {
			return;
		}
		if (StringUtils.hasText(request.getParameter("company_id"))) {
			return;
		}
		if (StringUtils.hasText(request.getParameter("appid"))) {
			return;
		}
		if (StringUtils.hasText(request.getHeader("authorizer-appid"))) {
			return;
		}
		if (StringUtils.hasText(request.getHeader("Origin")) || StringUtils.hasText(request.getHeader("Referer"))) {
			return;
		}
		throw new UnauthorizedException("无权访问该API,非法访问！");
	}

	private static long parsePathItemIdForMemberPrice(String itemIdStr) {
		String t = itemIdStr == null ? "" : itemIdStr.trim();
		if (!StringUtils.hasText(t)) {
			throw new BadRequestException(
					"获取会员价详情出错.", Map.of("item_id", List.of("validation.required")), 422);
		}
		try {
			long itemId = Long.parseLong(t);
			if (itemId < 1L) {
				throw new BadRequestException(
						"获取会员价详情出错.", Map.of("item_id", List.of("validation.min.numeric")), 422);
			}
			return itemId;
		} catch (NumberFormatException e) {
			throw new BadRequestException(
					"获取会员价详情出错.", Map.of("item_id", List.of("validation.integer")), 422);
		}
	}

	private static long parsePathItemIdForWxappIntro(String itemIdStr) {
		String t = itemIdStr == null ? "" : itemIdStr.trim();
		if (!StringUtils.hasText(t)) {
			throw new BadRequestException(
					"商品ID无效", Map.of("item_id", List.of("validation.required")), 422);
		}
		try {
			long itemId = Long.parseLong(t);
			if (itemId < 1L) {
				throw new BadRequestException(
						"商品ID无效", Map.of("item_id", List.of("validation.min.numeric")), 422);
			}
			return itemId;
		} catch (NumberFormatException e) {
			throw new BadRequestException(
					"商品ID无效", Map.of("item_id", List.of("validation.integer")), 422);
		}
	}

	@SuppressWarnings("unchecked")
	private static String parseOptionalWoaAppidFromRequest(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawClaims instanceof Map<?, ?> rawMap)) {
			return "";
		}
		Map<String, Object> claims = (Map<String, Object>) rawMap;
		Object woa = claims.get("woa_appid");
		if (woa == null) {
			return "";
		}
		String s = woa.toString().trim();
		return s;
	}

	private static Long parsePathItemIdSoft(String itemIdStr) {
		if (itemIdStr == null) {
			return null;
		}
		String t = itemIdStr.trim();
		if (!StringUtils.hasText(t)) {
			return null;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static long parseDistributorIdRaw(String raw) {
		if (raw == null) {
			return 0L;
		}
		String t = raw.trim();
		if ("undefined".equals(t) || "null".equals(t)) {
			return 0L;
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			return 0L;
		}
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

	@SuppressWarnings("unchecked")
	private static long parseOptionalUserIdFromRequest(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawClaims instanceof Map<?, ?> rawMap)) {
			return 0L;
		}
		Map<String, Object> claims = (Map<String, Object>) rawMap;
		Object uid = claims.get("user_id");
		if (uid == null) {
			return 0L;
		}
		if (uid instanceof Number n) {
			long v = n.longValue();
			return v > 0L ? v : 0L;
		}
		String s = uid.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			return 0L;
		}
		try {
			long v = Long.parseLong(s);
			return v > 0L ? v : 0L;
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	@SuppressWarnings("unchecked")
	private static long parseRequiredUserIdFromRequest(HttpServletRequest request) {
		Object rawClaims = request.getAttribute(H5FrontAuthAttributes.H5_AUTH_CLAIMS);
		if (!(rawClaims instanceof Map<?, ?> rawMap)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		Map<String, Object> claims = (Map<String, Object>) rawMap;
		Object uid = claims.get("user_id");
		if (uid == null) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		if (uid instanceof Number n) {
			long v = n.longValue();
			if (v <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return v;
		}
		String s = uid.toString().trim();
		if (!StringUtils.hasText(s) || "0".equals(s)) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
		try {
			long v = Long.parseLong(s);
			if (v <= 0L) {
				throw new UnauthorizedException("无权访问该API,非法访问！");
			}
			return v;
		} catch (NumberFormatException e) {
			throw new UnauthorizedException("无权访问该API,非法访问！");
		}
	}

	private static long parseOptionalIntegerDistributorIdForKeywords(HttpServletRequest request) {
		String raw = request.getParameter("distributor_id");
		if (raw == null || !StringUtils.hasText(raw.trim())) {
			return 0L;
		}
		String t = raw.trim();
		if (t.contains(".")) {
			throw new BadRequestException(
					"参数错误.",
					Map.of("distributor_id", List.of("validation.integer")),
					422);
		}
		try {
			return Long.parseLong(t);
		} catch (NumberFormatException e) {
			throw new BadRequestException(
					"参数错误.",
					Map.of("distributor_id", List.of("validation.integer")),
					422);
		}
	}
}
