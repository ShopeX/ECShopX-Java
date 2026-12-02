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

package cn.shopex.ecshopx.kujiale.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取设计师作品列表行（KuController.getDesignerWorksList）。
 * 证据：{@code DesignerWorksListRowDto}（@JsonProperty 14 键）+ {@code KujialeDesignerWorksListService.toRowDto}：
 * design_id/design_name null → 空串；view_count/like_count null/非数字 → 0；
 * is_bound = design_id 命中 kujiale_designer_works_item_rel（无 company 过滤；同 design 多条关联取最后一条）；
 * bound_item 仅绑定且商品查得到时非 null（item_id/item_name/item_bn/goods_bn；goods_bn 优先 rel.goods_bn）；
 * 其余键库原样透传。
 */
@Schema(name = "KujialeWorksListRow", description = "设计师作品行（固定 14 键，含 bound_item 嵌套可 null）")
public class KujialeWorksListRowDoc {

	@Schema(description = "作品记录 ID（库原样）", example = "1")
	public Object id;

	@Schema(description = "作品 ID（null → 空串）", example = "design-1")
	public String design_id;

	@Schema(description = "作品名（null → 空串）", example = "现代客厅")
	public String design_name;

	@Schema(description = "封面图（库原样，可 null）", nullable = true)
	public Object cover_pic;

	@Schema(description = "方案 ID（库原样）", nullable = true, example = "plan-1")
	public Object plan_id;

	@Schema(description = "小区名（库原样）", nullable = true, example = "某某小区")
	public Object comm_name;

	@Schema(description = "城市（库原样）", nullable = true, example = "上海")
	public Object city;

	@Schema(description = "设计师名（库原样）", nullable = true, example = "设计师A")
	public Object name;

	@Schema(description = "浏览量（null/非数字 → 0）", example = "10")
	public Integer view_count;

	@Schema(description = "点赞数（null/非数字 → 0）", example = "2")
	public Integer like_count;

	@Schema(description = "创建时间（库原样，epoch 秒）", example = "1780848000")
	public Object created;

	@Schema(description = "更新时间（库原样，epoch 秒）", example = "1780848000")
	public Object updated;

	@Schema(description = "是否已绑定商品（design_id 命中关联表）", example = "true")
	public Boolean is_bound;

	@Schema(description = "绑定商品（未绑定或商品查无 → null）", nullable = true)
	public BoundItemDoc bound_item;

	@Schema(name = "KujialeWorksListBoundItem")
	public static class BoundItemDoc {

		@Schema(description = "商品 ID（rel.item_id 库原样）", example = "7")
		public Object item_id;

		@Schema(description = "商品名（null → 空串）", example = "北欧沙发")
		public String item_name;

		@Schema(description = "商品货号 item_bn（null → 空串）", example = "IB-7")
		public String item_bn;

		@Schema(description = "货品货号：优先 rel.goods_bn（非空白），否则 items.goods_bn（null → 空串）", example = "BN-7")
		public String goods_bn;
	}
}