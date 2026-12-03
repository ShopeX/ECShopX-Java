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
 * 仅 OpenAPI 文档；满减满折列表成功信封（标准 ApiResult，MarketingActivityController.getMarketingActivityList）。
 * data 恒 2 键 total_count（Long）/list（行 47 键基础，上限 48）。
 * 过滤：company_id+marketing_type 精确 + marketing_id>0 + marketing_name LIKE（转义）+ status waiting/ongoing/end（未知忽略）
 * + item_type（非空白非0）+ 店铺（distributor：query distributor_id 优先 JWT 兜底，shop_ids LIKE + source 限定；
 * 其他：store_id≥0 → shop_ids LIKE）+ start_time/end_time 成对解析 created ≥/≤（前导数字，非法忽略）。
 * marketing_id DESC，DB 分页。副作用：无（只读 + 多语言/店铺名/等级名 lookup）；GET 不触发 @ShopLog。
 * @Activated(routeAlias="marketing.list")。
 */
@Schema(name = "PromotionsMarketingListSuccessEnvelope")
public class PromotionsMarketingListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PromotionsMarketingListDataDoc data;

	@Schema(name = "PromotionsMarketingListData")
	public static class PromotionsMarketingListDataDoc {

		@Schema(description = "总条数（Long）", example = "1")
		public Long total_count;

		@Schema(description = "活动行数组（47 键基础，上限 48；无数据 []）")
		public List<PromotionsMarketingListRowDoc> list;
	}
}
