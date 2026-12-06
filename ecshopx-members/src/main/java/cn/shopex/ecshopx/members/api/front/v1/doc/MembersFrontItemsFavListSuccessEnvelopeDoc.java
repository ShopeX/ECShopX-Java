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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 商品收藏列表成功信封（标准 ApiResult，front MembersController.getItemsFavList）。
 * 证据：{@code MemberItemsFavListService.getItemsFavList}——member_items_fav 按 company_id+user_id
 * fav_id 倒序分页；data 恒 2 键 total_count（收藏总数）/list。
 * 行=**收藏快照 11 固定键**（favEntityToBaseRowMap：fav_id/company_id/user_id/item_id/item_name/item_image/
 * item_price/item_type/point/created/updated）+ **3 个条件键**（商品富化命中时：distributor_id/market_price/price；
 * distributor_id 亦在 query distributor_id 有效且行无值时回填）。
 * price 显示优先级：activity_price&gt;0 → member_price&gt;0 → 商品 price（分）。
 * market_price：整数 → Long；小数 → Double（stripTrailingZeros）；解析失败原样。
 * **商品已删除时行仍在**（仅快照键，无富化键）。只读（DB + 商品富化 lookup），无副作用。
 */
@Schema(name = "MembersFrontItemsFavListSuccessEnvelope")
public class MembersFrontItemsFavListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（恒 2 键）")
	public MembersFrontItemsFavListDataDoc data;

	@Schema(name = "MembersFrontItemsFavListData")
	public static class MembersFrontItemsFavListDataDoc {

		@Schema(description = "收藏总数（company_id+user_id 全量计数，不受分页影响）", example = "1")
		public Long total_count;

		@Schema(description = "收藏行数组（fav_id 倒序；无记录 []；商品已删除行仍在，仅快照键）")
		public List<MembersFrontItemsFavListRowDoc> list;
	}

	@Schema(name = "MembersFrontItemsFavListRow", description = "收藏行（快照 11 固定键 + 富化条件键 distributor_id/market_price/price）")
	public static class MembersFrontItemsFavListRowDoc {

		@Schema(description = "收藏记录 ID", example = "1")
		public Long fav_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "会员 user_id", example = "99")
		public Long user_id;

		@Schema(description = "商品 SKU ID", example = "101")
		public Long item_id;

		@Schema(description = "商品名称（**收藏时快照**，非实时）", example = "口罩", nullable = true)
		public String item_name;

		@Schema(description = "商品图片（收藏时快照）", nullable = true)
		public String item_image;

		@Schema(description = "商品价格（收藏时快照，单位分）", example = "10000", nullable = true)
		public Integer item_price;

		@Schema(description = "商品类型（快照；缺省 normal）", example = "normal")
		public String item_type;

		@Schema(description = "积分（快照；缺省 0）", example = "0", nullable = true)
		public Integer point;

		@Schema(description = "收藏时间（Unix 秒）", example = "1700000000")
		public Long created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000", nullable = true)
		public Long updated;

		@Schema(description = "店铺 ID（**条件键**：商品富化命中且有值时覆写；query distributor_id 有效且行无值时回填该 query 值）", example = "0")
		public Long distributor_id;

		@Schema(description = "原价（**条件键**：商品富化命中且非 null；整数 → Long，小数 → Double，解析失败原样）", example = "12000")
		public Object market_price;

		@Schema(description = "展示价（**条件键**：商品富化命中；单位分；优先级 activity_price>0 → member_price>0 → 商品 price）", example = "10000")
		public Long price;
	}
}
