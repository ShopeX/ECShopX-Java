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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；装修组件内的商品元素（**服务端写入/覆写恒 16 键**，
 * PagesTemplateDecoratorContentService.mergeGoodsPresentation；元素其余键为装修配置透传）。
 *
 * <p>取值来自 PagesTemplateItemsInfoService.getItemsInfo（商品列表行 + 秒杀覆盖 + 员工购活动价 + 会员价 + 跨境税）。
 * **查不到商品数据的元素会被整条剔除**（不保留占位）。
 *
 * <p>goods_id / goodsId / item_id 为查找优先级（前两个非 0 优先，最后回落 item_id），属配置透传键。
 */
@Schema(
		name = "ThemeFrontPagesTemplateGoodsDatum",
		description = "装修商品元素（16 个服务端写入键 + 配置透传键如 goods_id/item_id）")
public class ThemeFrontPagesTemplateGoodsDatumDoc {

	@Schema(description = "商品 ID（配置透传；查找优先于 goodsId/item_id）", example = "3001")
	public Long goods_id;

	@Schema(description = "SKU ID（配置透传；查找兜底键）", example = "4001")
	public Long item_id;

	@Schema(description = "销售价（分）", example = "9900")
	public Long price;

	@Schema(description = "展示图（**pics 首元素优先，否则 imgUrl**；都无 → 空串）", example = "https://cdn.example.com/g/1.jpg")
	public String imgUrl;

	@Schema(description = "商品名（来自 item_name）", example = "示例商品")
	public String title;

	@Schema(description = "品牌（Items.goods_brand；无 → 空串）", example = "示例品牌")
	public String brand;

	@Schema(description = "是否无规格（商品行原值）", example = "false")
	public Boolean nospec;

	@Schema(description = "特殊商品类型（商品行原值）", example = "normal")
	public String special_type;

	@Schema(description = "会员价（分；无会员折扣时可为 null）", example = "9000", nullable = true)
	public Long member_price;

	@Schema(description = "市场价（分）", example = "12900")
	public Long market_price;

	@Schema(description = "活动价（**来自 activity_price**；秒杀/员工购覆盖后值；无 → null）", example = "8900", nullable = true)
	public Object act_price;

	@Schema(description = "VIP 价（**动态会员等级键 {lv_type}_price**，未命中该等级时为 null）", example = "8800", nullable = true)
	public Long vip_price;

	@Schema(description = "SVIP 价（同上动态键规则）", example = "8700", nullable = true)
	public Long svip_price;

	@Schema(description = "促销活动标签数组（商品行原值；无活动 → []）", example = "[]")
	public List<Object> promotion_activity;

	@Schema(description = "促销活动标签驼峰镜像（**恒等于 promotion_activity**）", example = "[]")
	public List<Object> promotionActivity;

	@Schema(description = "跨境税（分；非跨境商品恒 0）", example = "0")
	public Object cross_border_tax;

	@Schema(description = "跨境税率（非跨境恒 0；否则 BigDecimal 字符串）", example = "0")
	public Object cross_border_tax_rate;

	@Schema(description = "门店 ID（**商品自带非 0 时用商品值，否则用组件 distributor_id**）", example = "0")
	public Integer distributor_id;
}
