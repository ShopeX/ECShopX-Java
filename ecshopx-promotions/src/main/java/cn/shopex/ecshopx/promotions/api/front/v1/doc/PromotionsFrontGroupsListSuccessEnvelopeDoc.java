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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；拼团列表成功信封（标准 ApiResult，promotions front
 * PromotionGroupsActivityController.getPromotionGroupsActivityList
 * → PromotionGroupsActivityListService.getPromotionGroupsActivityList）。
 *
 * <p>证据：data 恒 **2 键 {total_count, list}**（无 cur、无分页元信息）。
 * 查询条件：company_id + disabled=false（+ 可选 act_name **等值**匹配 keywords、
 * group_goods_type 等值、view 时间窗），**created DESC**。total_count 由独立 selectCount 得到。
 *
 * <p>行 = {@code PromotionGroupsActivityAdminRowAssembler.toRow} **24 键**
 * + 列表服务追加 **goods_name** 与 **activity_status** = **26 键**。
 * act_name / pics / share_desc 按请求语言从 {@code item_multi_lang_mod_lang_{suffix}} 非空覆盖。
 *
 * <p>**两套状态口径并存**（同一行内）：
 * <ul>
 *   <li>{@code show_status}（装配器）：begin&gt;now → nostart，否则 noend（**已结束也是 noend**）；</li>
 *   <li>{@code activity_status}（列表服务）：begin&gt;now → 1 未开始；end&lt;now → 3 已结束；否则 2 进行中。</li>
 * </ul>
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "PromotionsFrontGroupsListSuccessEnvelope",
		description = "拼团列表成功信封（data 恒 2 键 total_count/list；行 26 键）")
public class PromotionsFrontGroupsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "拼团活动分页（恒 2 键）")
	public PromotionsFrontGroupsListDataDoc data;

	@Schema(name = "PromotionsFrontGroupsListData")
	public static class PromotionsFrontGroupsListDataDoc {

		@Schema(description = "符合条件的活动总数（分页前 selectCount）", example = "2")
		public Long total_count;

		@Schema(description = "活动行（26 键，created DESC；无数据 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "活动行（26 键，created DESC；无数据 → []）"),
				schema = @Schema(implementation = PromotionsFrontGroupsListRowDoc.class))
		public List<PromotionsFrontGroupsListRowDoc> list;
	}

	/** 行 24 键（toRow）+ goods_name + activity_status。 */
	@Schema(name = "PromotionsFrontGroupsListRow", description = "拼团活动行（26 键）")
	public static class PromotionsFrontGroupsListRowDoc {

		@Schema(description = "拼团活动 ID", example = "1")
		public Long groups_activity_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "活动名称（**按请求语言非空覆盖**；keywords 为对该列的等值匹配）", example = "双12拼团")
		public String act_name;

		@Schema(description = "主商品 ID（**注意：按 items.item_id 查名**，非 goods_id）", example = "1001")
		public Long goods_id;

		@Schema(description = "团购商品类型（缺省 services；等于入参 group_goods_type）", example = "services")
		public String group_goods_type;

		@Schema(description = "活动封面（**按请求语言非空覆盖**）", example = "https://cdn.example.com/cover.jpg")
		public String pics;

		@Schema(description = "活动价格（**分**）", example = "9900")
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

		@Schema(description = "分享描述（**按请求语言非空覆盖**）", example = "快来拼团")
		public String share_desc;

		@Schema(description = "是否禁用（**查询已过滤 disabled=false，恒 false**）", example = "false")
		public Boolean disabled;

		@Schema(description = "创建时间（Unix 秒；**列表排序键 DESC**）", example = "1764806400")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764806400")
		public Integer updated;

		@Schema(description = "剩余秒数：未开始 = begin-now；已开始 = max(end-now, 0)", example = "259200")
		public Integer remaining_time;

		@Schema(description = "剩余秒数（**与 remaining_time 同值**）", example = "259200")
		public Integer last_seconds;

		@Schema(
				description = "展示状态：nostart 未开始（begin>now）/ noend 已开始（**含已结束**）；与 activity_status 口径不同",
				example = "noend",
				allowableValues = {"nostart", "noend"})
		public String show_status;

		@Schema(description = "拼团 SKU 行数组（**恒非空**：无关联行时为 1 条合成旧版行；有关联行按 item_id ASC）")
		@ArraySchema(
				arraySchema = @Schema(description = "拼团 SKU 行数组（恒非空；无关联行时为 1 条合成旧版行）"),
				schema = @Schema(implementation = PromotionsFrontGroupsListItemDoc.class))
		public List<PromotionsFrontGroupsListItemDoc> items;

		@Schema(
				description =
						"主商品名称：按 (company_id, items.item_id = 活动 goods_id) 查 items.item_name；"
								+ "**查无或为空 → i18n「无效商品」**（zh_CN；默认 messages.properties 为 \"Invalid product\"）",
				example = "示例商品")
		public String goods_name;

		@Schema(
				description = "活动状态（列表口径）：1 未开始（begin>now）/ 2 进行中 / 3 已结束（end<now）",
				example = "2",
				allowableValues = {"1", "2", "3"})
		public Integer activity_status;
	}

	/** items 行 6 键：{@code toItemMap} / {@code syntheticLegacyItem}。 */
	@Schema(name = "PromotionsFrontGroupsListItem", description = "拼团 SKU 行（6 键）")
	public static class PromotionsFrontGroupsListItemDoc {

		@Schema(description = "SKU item ID（合成行 = 活动 goods_id）", example = "1001")
		public Long item_id;

		@Schema(description = "拼团活动价（**分**；rel.activity_price，合成行 = 活动 act_price）", example = "9900")
		public Long act_price;

		@Schema(description = "拼团库存（rel.activity_store，合成行 = 活动 store）", example = "100")
		public Long store;

		@Schema(description = "规格描述（null → \"\"；合成行恒 \"\"）", example = "红色 L")
		public String item_spec_desc;

		@Schema(description = "SKU 标题（null → \"\"；合成行恒 \"\"）", example = "示例商品 红色 L")
		public String item_title;

		@Schema(description = "SKU 图片 URL（null → \"\"；合成行恒 \"\"）", example = "https://cdn.example.com/sku.jpg")
		public String item_pic;
	}
}