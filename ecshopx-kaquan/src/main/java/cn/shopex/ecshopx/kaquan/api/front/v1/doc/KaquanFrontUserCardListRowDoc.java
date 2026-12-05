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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 用户券列表行（allOf 用户券记录 19 键 + 列表追加键）。
 * 证据：{@code UserDiscountWxappUserCardListService}——enrichPageRows：title/description 取券模板（zh-CN 多语言覆盖；
 * 模板缺失 → description=""，title 保留券记录原值）；use_all_items=rel_item_ids 为 "all" 的布尔；
 * distributor_info=适用店铺完整行数组（toApiRow 73 键，按 rel_distributor_ids 命中）。
 * assembleForResponse：coupon 摘要（cash → least_cost/reduce_cost；discount → discount 字符串；其余仅 4 基础键）；
 * begin_date/end_date **epoch>0 → yyyy-MM-dd（Asia/Shanghai）字符串，≤0 → ""**；
 * storeList/ifall **仅本页有券记录时存在**（storeList=rel_shops_ids 映射微信门店 storeName；ifall=空或数量等于全部有效门店数）。
 */
@Schema(
		name = "KaquanFrontUserCardListRow",
		description = "H5 用户券列表行（记录 19 键 + 追加键；日期输出 yyyy-MM-dd 字符串）",
		allOf = {KaquanFrontUserCardRecordDoc.class})
public class KaquanFrontUserCardListRowDoc {

	@Schema(description = "券说明（券模板值，zh-CN 多语言覆盖；模板缺失 → 空串）", example = "满100减10")
	public String description;

	@Schema(description = "是否全场商品（rel_item_ids 为 all → true；布尔）", example = "true")
	public Boolean use_all_items;

	@ArraySchema(arraySchema = @Schema(description = "适用店铺完整行数组（73 键 toApiRow；无适用/未命中 → []）"),
			schema = @Schema(implementation = KaquanFrontDistributorApiRowDoc.class))
	public List<KaquanFrontDistributorApiRowDoc> distributor_info;

	@Schema(description = "券摘要（card_id/title/code/card_type 恒在；cash 加 least_cost/reduce_cost（分）；discount 加 discount（字符串，null → 空串））")
	public CouponDoc coupon;

	@ArraySchema(arraySchema = @Schema(description = "适用微信门店名列表（**仅本页有券记录时存在**；rel_shops_ids=all 时为 []）"))
	public List<String> storeList;

	@Schema(description = "是否全部门店（**仅本页有券记录时存在**；storeList 空或数量=全部有效门店数 → true）", example = "true")
	public Boolean ifall;

	@Schema(name = "KaquanFrontUserCardCoupon", description = "券摘要（类型条件键）")
	public static class CouponDoc {

		@Schema(description = "券模板 ID", example = "1", nullable = true)
		public Long card_id;

		@Schema(description = "券名称（多语言覆盖后）", example = "满减券", nullable = true)
		public String title;

		@Schema(description = "券码", example = "900123456789", nullable = true)
		public String code;

		@Schema(description = "卡券类型", example = "cash", nullable = true)
		public String card_type;

		@Schema(description = "起用金额（分；**仅 card_type=cash**）", example = "10000")
		public Integer least_cost;

		@Schema(description = "减免金额（分；**仅 card_type=cash**）", example = "1000")
		public Integer reduce_cost;

		@Schema(description = "折扣（**仅 card_type=discount**；字符串，null → 空串）", example = "15")
		public String discount;
	}
}