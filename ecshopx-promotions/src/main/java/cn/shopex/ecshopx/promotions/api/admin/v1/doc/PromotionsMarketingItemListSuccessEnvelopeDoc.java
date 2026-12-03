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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；活动商品列表成功信封（标准 ApiResult，MarketingActivityController.getActivityItemList）。
 * data：total_count（Long）/list（SKU+活动 merge 行）/activity（活动 payload 40 键对象；**查无 → []**）
 * + 全场分支（use_bound null/0）恒 3 键 newFilter{company_id 字符串,distributor_id:0}/select_tags_list:[]/brand_list{total_count:0,list:[]}。
 * 分支：use_bound=0/null 全场（distributor 范围解析）；tag/brand/category 按关联展开（category/brand 分页、tag 全量）；normal 关联分页。
 * SKU 页上限 2000，item_id DESC。副作用：无（只读）；GET 不触发 @ShopLog。@Activated(routeAlias="marketing.item.list")。
 */
@Schema(name = "PromotionsMarketingItemListSuccessEnvelope")
public class PromotionsMarketingItemListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据", example = "")
	public PromotionsMarketingItemListDataDoc data;

}
