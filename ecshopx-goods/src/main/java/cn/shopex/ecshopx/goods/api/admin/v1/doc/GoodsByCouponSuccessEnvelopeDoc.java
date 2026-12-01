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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；优惠券商品成功信封（标准 ApiResult，ItemsController.getGoodsByCoupon）。
 * 证据：{@code GoodsItemsByCouponService.getGoodsByCoupon}——data 恒 2 键 total_count（Long）+ list（GoodsItemsListRowMapper.toRow 标准行）。
 * coupon_id 空白/0/非数字、rel_items 无关联 → {total_count:0,list:[]}；
 * 关联行 item_id 全 ≤0/null → 公司全量前 1000（item_id 升序，total_count 为公司商品总数）；
 * 否则按关联 item_id 升序去重（rel 取前 1000 行），total_count 为命中 ID 计数。
 * 行富化：多语言覆盖 item_name/brief/intro（RequestLangTag）+ type_labels（items_rel_type，created 倒序）。
 */
@Schema(name = "GoodsByCouponSuccessEnvelope")
public class GoodsByCouponSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "优惠券商品数据（恒 2 键）")
	public GoodsByCouponDataDoc data;

	@Schema(name = "GoodsByCouponData")
	public static class GoodsByCouponDataDoc {

		@Schema(description = "总条数（Long；无命中恒 0；公司全量形态为公司商品总数）", example = "1")
		public Long total_count;

		@Schema(description = "商品标准行（toRow 全量键 + 多语言 + type_labels；无命中恒 []）")
		public List<GoodsItemsListRowDoc> list;
	}
}