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
 * 仅 OpenAPI 文档；更新拼团返回行（PromotionGroupsActivityUpdateWritesService.applyUpdateWrites →
 * PromotionGroupsActivityAdminRowAssembler.toRow(fresh)，**恒 24 键，无 goods 键**——与详情 25 键不同）。
 * 类型证据 PromotionGroupsActivity 域。act_price=SKU 最小分值、store=SKU 库存和、group_goods_type=主商品 item_type（查无回退 services）。
 * 返回行为 DB 原值（多语言已写请求语种表，但本行不做翻译覆盖）。items 恒非空（rel_goods 行；见 PromotionsGroupsDetailItemRow）。
 * show_status：begin_time>now → nostart（remaining_time=begin-now）；否则 noend（remaining_time=max(end-now,0)）；last_seconds 同值。
 */
@Schema(name = "PromotionsGroupsUpdateRow")
public class PromotionsGroupsUpdateRowDoc {

	@Schema(description = "拼团活动 ID", example = "1")
	public Long groups_activity_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "活动名称（本次更新值，DB 原值）", example = "双12拼团")
	public String act_name;

	@Schema(description = "主商品 ID", example = "11")
	public Long goods_id;

	@Schema(description = "团购商品类型（=主商品 item_type；查无回退 services；**客户端传值无效**）", example = "normal")
	public String group_goods_type;

	@Schema(description = "活动封面（本次更新值）", example = "https://cdn.example.com/cover.jpg")
	public String pics;

	@Schema(description = "活动价格（分，=SKU 拼团价最小值）", example = "9900")
	public Long act_price;

	@Schema(description = "成团人数（null → 0）", example = "3")
	public Integer person_num;

	@Schema(description = "开始时间（Unix 秒；未开始活动取 max(date[0],now)）", example = "1765296000")
	public Long begin_time;

	@Schema(description = "结束时间（Unix 秒）", example = "1765555200")
	public Long end_time;

	@Schema(description = "限购数量", example = "2")
	public Long limit_buy_num;

	@Schema(description = "成团时效（小时）", example = "24")
	public Integer limit_time;

	@Schema(description = "拼团库存（=SKU store 求和）", example = "100")
	public Long store;

	@Schema(description = "是否包邮（键缺省 true）", example = "true")
	public Boolean free_post;

	@Schema(description = "是否展示开团列表（键缺省 true）", example = "true")
	public Boolean rig_up;

	@Schema(description = "是否成团机器人（键缺省 true）", example = "true")
	public Boolean robot;

	@Schema(description = "分享描述（本次更新值）", example = "快来拼团")
	public String share_desc;

	@Schema(description = "是否禁用（更新不改动此列）", example = "false")
	public Boolean disabled;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，本次=now）", example = "1764892800")
	public Integer updated;

	@Schema(description = "剩余秒数：未开始=begin-now；已开始=max(end-now,0)", example = "259200")
	public Integer remaining_time;

	@Schema(description = "剩余秒数（=remaining_time，同值）", example = "259200")
	public Integer last_seconds;

	@Schema(description = "展示状态：nostart 未开始 / noend 已开始（含已结束）", example = "nostart")
	public String show_status;

	@Schema(description = "拼团 SKU 行数组（恒非空；更新后的 rel_goods 行，文本键来自商品目录快照）")
	public List<PromotionsGroupsDetailItemRowDoc> items;
}