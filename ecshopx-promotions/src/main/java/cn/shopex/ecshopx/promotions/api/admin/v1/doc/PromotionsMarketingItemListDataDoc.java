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
import java.util.List;

/**
 * 仅 OpenAPI 文档；活动商品列表 data（MarketingActivityItemListService.getActivityItemList:145-160）。
 * 恒 3 键 total_count/list/activity + 全场分支 3 键 newFilter/select_tags_list/brand_list。
 */
@Schema(name = "PromotionsMarketingItemListData")
public class PromotionsMarketingItemListDataDoc {

	@Schema(description = "总条数（Long；tag 分支为标签命中商品总数）", example = "1")
	public Long total_count;

	@Schema(description = "活动商品行数组（SKU + 活动 merge，见 PromotionsMarketingItemListRow；无数据 []）")
	public List<PromotionsMarketingItemListRowDoc> list;

	@Schema(description = "活动 payload（40 键，同删除快照结构，见 PromotionsMarketingDeleteSnapshotRow；**活动查无 → 空数组 []**）",
			oneOf = {PromotionsMarketingDeleteSnapshotRowDoc.class})
	public Object activity;

	@Schema(description = "【全场分支】过滤快照（company_id 字符串 + distributor_id 恒 0）")
	public PromotionsMarketingItemListNewFilterDoc newFilter;

	@Schema(description = "【全场分支】已选标签（恒 []）")
	public List<Object> select_tags_list;

	@Schema(description = "【全场分支】品牌列表（恒 {total_count:0,list:[]}）")
	public PromotionsMarketingItemListBrandListDoc brand_list;

	@Schema(name = "PromotionsMarketingItemListNewFilter")
	public static class PromotionsMarketingItemListNewFilterDoc {

		@Schema(description = "公司 ID（字符串）", example = "1")
		public String company_id;

		@Schema(description = "店铺 ID（恒 0）", example = "0")
		public Long distributor_id;
	}

	@Schema(name = "PromotionsMarketingItemListBrandList")
	public static class PromotionsMarketingItemListBrandListDoc {

		@Schema(description = "总数（恒 0）", example = "0")
		public Integer total_count;

		@Schema(description = "品牌数组（恒 []）")
		public List<Object> list;
	}
}
