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
 * 仅 OpenAPI 文档；拼团详情行（PromotionGroupsActivityAdminRowAssembler.toRow 恒 24 键 + DetailService 追加 goods，共 25 键）。
 * 类型证据 PromotionGroupsActivity 域。act_name/pics/share_desc 经 PromotionGroupsActivityItemMultiLangReadService 按 langTag 非空覆盖。
 * **show_status 与列表口径不同**：begin_time>now → "nostart"（remaining_time=begin-now）；否则 → "noend"（remaining_time=max(end-now,0)）。
 * last_seconds=remaining_time（同值）。items 恒非空数组（见 PromotionsGroupsDetailItemRow）。
 * goods：goods_id 有效且商品详情查有 → 商品详情行（复用 GoodsItemsDetailRow）；否则（goods_id 缺失/＜1、详情错误体、异常）→ 空数组 []。
 */
@Schema(name = "PromotionsGroupsDetailRow")
public class PromotionsGroupsDetailRowDoc {

	@Schema(description = "拼团活动 ID", example = "1")
	public Long groups_activity_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "活动名称（多语言非空覆盖）", example = "双12拼团")
	public String act_name;

	@Schema(description = "主商品 ID", example = "11")
	public Long goods_id;

	@Schema(description = "团购商品类型（缺省 services）", example = "services")
	public String group_goods_type;

	@Schema(description = "活动封面（多语言非空覆盖）", example = "https://cdn.example.com/cover.jpg")
	public String pics;

	@Schema(description = "活动价格（分）", example = "9900")
	public Long act_price;

	@Schema(description = "成团人数（null → 0）", example = "3")
	public Integer person_num;

	@Schema(description = "开始时间（Unix 秒）", example = "1765296000")
	public Long begin_time;

	@Schema(description = "结束时间（Unix 秒）", example = "1765555200")
	public Long end_time;

	@Schema(description = "限购数量", example = "2")
	public Long limit_buy_num;

	@Schema(description = "成团时效（小时）", example = "24")
	public Integer limit_time;

	@Schema(description = "拼团库存", example = "100")
	public Long store;

	@Schema(description = "是否包邮（缺省 true）", example = "true")
	public Boolean free_post;

	@Schema(description = "是否展示开团列表（缺省 true）", example = "true")
	public Boolean rig_up;

	@Schema(description = "是否成团机器人（缺省 true）", example = "true")
	public Boolean robot;

	@Schema(description = "分享描述（多语言非空覆盖）", example = "快来拼团")
	public String share_desc;

	@Schema(description = "是否禁用（详情只查 disabled=false，恒 false）", example = "false")
	public Boolean disabled;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764806400")
	public Integer updated;

	@Schema(description = "剩余秒数：未开始=begin-now；已开始=max(end-now,0)", example = "259200")
	public Integer remaining_time;

	@Schema(description = "剩余秒数（=remaining_time，同值）", example = "259200")
	public Integer last_seconds;

	@Schema(description = "展示状态：nostart 未开始（begin>now）/ noend 已开始（含已结束）；**与列表 notstart/online/expire 口径不同**", example = "noend")
	public String show_status;

	@Schema(description = "拼团 SKU 行数组（恒非空；无 rel_goods 时 1 条合成旧版行）")
	public List<PromotionsGroupsDetailItemRowDoc> items;

	@Schema(
			ref = "#/components/schemas/GoodsItemsDetailRow",
			description = "商品详情：查有为商品详情行对象（全量键见 GoodsItemsDetailRow）；goods_id 缺失/＜1、详情错误体、构建异常 → **空数组 []**")
	public Object goods;
}