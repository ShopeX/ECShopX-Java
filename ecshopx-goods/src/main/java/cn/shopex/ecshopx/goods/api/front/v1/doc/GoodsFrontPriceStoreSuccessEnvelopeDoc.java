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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商品价格库存成功信封（标准 ApiResult）。WxappGoodsItemsPriceAndStoreService.execute：
 * path item_id 非法（空白/非数字/<1）或详情无效 → **data 恒 {item_id:0}（不抛错）**；活动限定 SKU 集不含 path id 时改用首个限定 id。
 * distributor_id>0 走店铺 merge 否则 platform 详情；limited_time_sale/seckill/group 走活动分支否则 normal 分支（会员/VIP 价）；
 * store：item_total_store 优先 → 物流富化（isShopScreen=1 累加）→ 拼团 min(baseline) → standard 非大屏非活动非供应商时云店可售合并。只读。
 */
@Schema(name = "GoodsFrontPriceStoreSuccessEnvelope")
public class GoodsFrontPriceStoreSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "价格库存 data（白名单 10 键 + 条件 spec_items；非法 item_id → 仅 {item_id:0}）")
	public GoodsFrontPriceStoreData data;

	@Schema(name = "GoodsFrontPriceStoreData", allOf = {GoodsFrontPriceStoreRowDoc.class})
	public static class GoodsFrontPriceStoreData {

		@Schema(description = "多规格 SKU 价格库存（**条件**：详情 spec_items 为 List 才输出；每行同 10 键白名单投影；单规格 []）")
		public java.util.List<GoodsFrontPriceStoreRowDoc> spec_items;
	}
}
