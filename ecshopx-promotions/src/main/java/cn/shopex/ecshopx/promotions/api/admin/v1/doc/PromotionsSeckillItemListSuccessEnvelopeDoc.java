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
 * 仅 OpenAPI 文档；秒杀商品列表成功信封（标准 ApiResult，SeckillActivityController.getSeckillItemList）。
 * data 形态：**查无 → 恒 2 键 {list:"",activity:""}（空字符串非数组）**；查有 → total_count/list(+seckill_id 非 null 时 activity)。
 * activity=末行活动摘要（8 键，last_seconds 恒数字缺省 0；无摘要 null）。
 * is_sku=false → 固定页大小 2000、goods_id 去重、sort ASC、total_count=去重后行数。
 * 副作用：无（只读 + SKU lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="Promotions.seckill.item.list")。
 */
@Schema(name = "PromotionsSeckillItemListSuccessEnvelope")
public class PromotionsSeckillItemListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（查无 {list:\"\",activity:\"\"}；查有 total_count/list/activity）")
	public PromotionsSeckillItemListDataDoc data;

	@Schema(name = "PromotionsSeckillItemListData")
	public static class PromotionsSeckillItemListDataDoc {

		@Schema(description = "总条数（is_sku=true → rel 分页 total；false → 去重后行数）", example = "1")
		public Long total_count;

		@Schema(description = "商品行数组（23-33 键；**查无时为空字符串 \"\" 非数组**）")
		public List<PromotionsSeckillItemListRowDoc> list;

		@Schema(description = "末行活动摘要（seckill_id/activity_price/activity_store/三时间/status/last_seconds 恒数字；查无 \"\"；无摘要 null）")
		public Object activity;
	}
}