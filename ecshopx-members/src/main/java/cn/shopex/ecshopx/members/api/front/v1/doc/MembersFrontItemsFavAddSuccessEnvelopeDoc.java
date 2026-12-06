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

/**
 * 仅 OpenAPI 文档；H5 收藏商品成功信封（标准 ApiResult，front MembersController.addItemsFav）。
 * 证据：{@code MemberItemsFavAddService.addItemsFav}/{@code toRowMap}——
 * **上限 100**（当前用户收藏数 ≥100 → 422 最多可以收藏100个商品，先于幂等判定）；
 * **幂等**：已收藏返回既有行；未收藏按 SKU 快照插入（普通 items / pointsmall 积分商城；
 * 首图=pics JSON 首元素，多规格取首个 item_spec 规格图）。data 恒 11 键收藏行（快照）。
 * 副作用：member_items_fav 插入（仅首次）；会员任务 favorite 完成回调（同步事务，进行中任务规则匹配 → tryComplete）。
 */
@Schema(name = "MembersFrontItemsFavAddSuccessEnvelope")
public class MembersFrontItemsFavAddSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "收藏行（恒 11 键快照；已收藏返回既有行）")
	public MembersFrontItemsFavAddDataDoc data;

	@Schema(name = "MembersFrontItemsFavAddData")
	public static class MembersFrontItemsFavAddDataDoc {

		@Schema(description = "收藏记录 ID", example = "1")
		public Long fav_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "会员 user_id", example = "99")
		public Long user_id;

		@Schema(description = "商品 SKU ID（请求路径原值）", example = "101")
		public Long item_id;

		@Schema(description = "商品名称（收藏时快照；null → \"\"）", example = "口罩")
		public String item_name;

		@Schema(description = "商品首图（快照：pics 首元素；多规格取首个规格图；无 → \"\"）", example = "")
		public String item_image;

		@Schema(description = "商品价格（快照，单位分；null → 0）", example = "10000")
		public Integer item_price;

		@Schema(description = "商品类型（入参归一值：normal/pointsmall/其他原样）", example = "normal")
		public String item_type;

		@Schema(description = "积分（pointsmall 快照值；普通商品恒 0）", example = "0")
		public Integer point;

		@Schema(description = "收藏时间（Unix 秒；已收藏时为原收藏时间）", example = "1700000000")
		public Long created;

		@Schema(description = "更新时间（Unix 秒；新建=created）", example = "1700000000")
		public Long updated;
	}
}
