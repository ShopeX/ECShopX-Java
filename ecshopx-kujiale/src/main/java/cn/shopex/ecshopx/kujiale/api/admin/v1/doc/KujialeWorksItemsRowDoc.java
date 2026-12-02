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
import java.util.List;

/**
 * 仅 OpenAPI 文档；查询关联了 design 的商品列表行（KuController.getDesignerWorksItems）。
 * 证据：{@code DesignerWorksItemListRowDto}（@JsonProperty 16 键）+ {@code KujialeDesignerWorksItemsListService.toRowDto}：
 * SQL rel INNER JOIN items（i.company_id 过滤）LEFT JOIN kujiale_designer_works，rel.created DESC；
 * goods_bn 优先 rel.goods_bn（非空白）否则 items.goods_bn（null → 空串）；stock 取 items.store（非数字/null → null）；
 * itemCatName 为销售类目名逗号拼接（goods_items_rel_cats + items_category is_main_category=0，空 → 空串）；
 * tagList 公司范围商品标签；pics JSON 列解析（null/空白/非法 → []）；design.tags 作品标签名逗号拼接（空 → 空串）。
 */
@Schema(name = "KujialeWorksItemsRow", description = "关联商品行（固定 16 键，含 design/bind_info 嵌套）")
public class KujialeWorksItemsRowDoc {

	@Schema(description = "商品 ID（库原样）", example = "7")
	public Object item_id;

	@Schema(description = "商品名（null → 空串）", example = "北欧沙发")
	public String item_name;

	@Schema(description = "商品货号 item_bn（null → 空串）", example = "IB-7")
	public String item_bn;

	@Schema(description = "货品货号：优先绑定 rel.goods_bn（非空白），否则 items.goods_bn（null → 空串）", example = "BN-7")
	public String goods_bn;

	@Schema(description = "商品状态（库原样）：onsale 前台可销售 / offline_sale 前端不展示 / instock 不可销售 / only_show 前台仅展示", example = "onsale")
	public Object approve_status;

	@Schema(description = "商品主类目（库原样字符串，主类目 ID）", example = "10")
	public Object item_category;

	@Schema(description = "库存（items.store；null/非数字 → null）", nullable = true, example = "10")
	public Integer stock;

	@Schema(description = "销售类目名逗号拼接（is_main_category=0；无 → 空串）", example = "客厅,沙发")
	public String itemCatName;

	@Schema(description = "商品标签（公司范围；无 → 空数组）")
	public List<TagEntryDoc> tagList;

	@Schema(description = "售价（库原样数值）", example = "199900")
	public Object price;

	@Schema(description = "市场价（库原样数值）", example = "299900")
	public Object market_price;

	@Schema(description = "商品图片（pics JSON 列解析结果，通常数组；null/空白/非法 JSON → []）", example = "[]")
	public Object pics;

	@Schema(description = "商品创建时间（库原样，epoch 秒）", example = "1780848000")
	public Object created;

	@Schema(description = "商品更新时间（库原样，epoch 秒）", example = "1780848000")
	public Object updated;

	@Schema(description = "关联作品信息")
	public DesignBlockDoc design;

	@Schema(description = "绑定信息")
	public BindInfoDoc bind_info;

	@Schema(name = "KujialeWorksItemsTagEntry")
	public static class TagEntryDoc {

		@Schema(description = "标签 ID（库原样）", example = "1")
		public Object tag_id;

		@Schema(description = "标签名（null → 空串）", example = "新品")
		public String tag_name;

		@Schema(description = "标签颜色（库原样）", nullable = true, example = "#FF0000")
		public Object tag_color;

		@Schema(description = "字体颜色（库原样）", nullable = true, example = "#FFFFFF")
		public Object font_color;
	}

	@Schema(name = "KujialeWorksItemsDesignBlock")
	public static class DesignBlockDoc {

		@Schema(description = "作品 ID（null → 空串）", example = "design-1")
		public String design_id;

		@Schema(description = "作品名（LEFT JOIN 未命中 → null）", nullable = true, example = "现代客厅")
		public String design_name;

		@Schema(description = "作品封面图（库原样，可 null）", nullable = true)
		public Object cover_pic;

		@Schema(description = "作品标签名逗号拼接（kujiale_designer_works_rel_tags；无 → 空串）", example = "客厅,现代")
		public String tags;
	}

	@Schema(name = "KujialeWorksItemsBindInfo")
	public static class BindInfoDoc {

		@Schema(description = "绑定关联记录 ID（rel.id）", example = "1")
		public Object rel_id;

		@Schema(description = "绑定创建时间（rel.created，epoch 秒）", example = "1780848000")
		public Object bind_created;
	}
}