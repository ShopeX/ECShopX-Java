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
 * 仅 OpenAPI 文档；秒杀列表成功信封（标准 ApiResult，promotions front
 * SeckillActivityController.getSeckillList → WxappSeckillActivityListService.getSeckillList）。
 *
 * <p>证据：{@code data} 恒 **3 键 {total_count, list, cur}**。
 * <ul>
 *   <li>{@code total_count} 为**分页查询的库内总数**（人群过滤前）；</li>
 *   <li>{@code list} 为**人群过滤后**的本页活动行 —— 过滤发生在分页之后，
 *       因此 {@code list.size()} 可能小于 pageSize 甚至为 0，而 {@code total_count} 不会随之调整。</li>
 * </ul>
 *
 * <p>行结构 = {@code buildResponseMap} 26 键 + {@code applySeckillListingStatusAndDates}
 * （覆写 distributor_id/otherext，追加 status、条件 last_seconds 与 5 个 *_date）= **32 键**
 * （in_sale / in_the_notice 时 **33 键**）。**行内无 total_count**（与 getinfo 的扁平 data 不同）。
 *
 * <p>关联商品查询**不过滤 is_show**（与 getinfo 不同），且**不分页**：一次取回本页所有活动的全部关联行，
 * 按 sort DESC → item_id DESC → activity_start_time DESC 排序；随后统一叠加 C 端商品列表行
 * （内部固定第 1 页、**上限 50**，超出部分只保留关联侧字段）。
 *
 * <p>副作用：只读 SELECT；**默认币种缺失时 {@code getCur} 会 INSERT 一条 CNY 默认币种**；
 * 初始化后仍查不到 → ResourceException「默认货币初始化失败」→ HTTP 200 Dingo 422。
 */
@Schema(
		name = "PromotionsFrontSeckillListSuccessEnvelope",
		description = "秒杀列表成功信封（data 恒 3 键 total_count/list/cur；total_count 为人群过滤前总数）")
public class PromotionsFrontSeckillListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "秒杀列表数据（恒 3 键）")
	public PromotionsFrontSeckillListDataDoc data;

	@Schema(name = "PromotionsFrontSeckillListData", description = "秒杀列表数据（恒 3 键）")
	public static class PromotionsFrontSeckillListDataDoc {

		@Schema(
				description = "活动总数（**分页查询库内总数，人群过滤前**；可能大于 list 实际可返回条数）",
				example = "2")
		public Long total_count;

		@Schema(description = "本页活动行（**人群过滤后**；按 activity_start_time ASC；无数据 → []）")
		@ArraySchema(
				arraySchema =
						@Schema(description = "本页活动行（**人群过滤后**；按 activity_start_time ASC；无数据 → []）"),
				schema = @Schema(implementation = PromotionsFrontSeckillListRowDoc.class))
		public List<PromotionsFrontSeckillListRowDoc> list;

		@Schema(description = "公司默认币种（恒存在；8 键上限，null 键省略）")
		public PromotionsFrontSeckillInfoSuccessEnvelopeDoc.PromotionsFrontSeckillInfoCurDoc cur;
	}

	/**
	 * 活动行：{@code SeckillActivityCreateService.assembleWxappH5GetListRowPayload}
	 * = buildResponseMap 26 键 + applySeckillListingStatusAndDates；**无 total_count**。
	 */
	@Schema(
			name = "PromotionsFrontSeckillListRow",
			description = "秒杀活动行（32 键；in_sale/in_the_notice 时含 last_seconds 共 33 键；无 total_count）")
	public static class PromotionsFrontSeckillListRowDoc {

		@Schema(description = "秒杀活动 ID", example = "12")
		public Long seckill_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "活动名称（**多语言覆盖 activity_name**）", example = "双十二秒杀")
		public String activity_name;

		@Schema(description = "活动开始时间（Unix 秒；**列表排序键 ASC**）", example = "1764806400")
		public Integer activity_start_time;

		@Schema(description = "活动结束时间（Unix 秒）", example = "1764892800")
		public Integer activity_end_time;

		@Schema(description = "活动预告时间（Unix 秒）", example = "1764720000")
		public Integer activity_release_time;

		@Schema(
				description = "适用门店（**字符串数组**：库内 \",\" 分隔串去首尾逗号后 split；空/空白 → null）",
				example = "[\"1\",\"2\"]",
				nullable = true)
		public List<String> distributor_id;

		@Schema(description = "秒杀类型（等于入参 seckill_type；normal / limited_time_sale）", example = "normal")
		public String seckill_type;

		@Schema(description = "会员人群标签 ID（库内 JSON 数组解析；空/非法 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "会员人群标签 ID（库内 JSON 数组解析；空/非法 → []）"),
				schema = @Schema(type = "integer", format = "int64", implementation = Long.class))
		public List<Long> member_tag_ids;

		@Schema(description = "人群模式（include 适用 / exclude 不适用；可 null）", example = "include", nullable = true)
		public String member_tag_mode;

		@Schema(description = "活动总额上限（分；可 null）", example = "0", nullable = true)
		public Long limit_total_money;

		@Schema(description = "单笔金额上限（分；可 null）", example = "0", nullable = true)
		public Long limit_money;

		@Schema(description = "有效期（可 null）", example = "0", nullable = true)
		public Integer validity_period;

		@Schema(description = "活动广告图（**多语言覆盖 ad_pic**）", example = "https://cdn.example.com/ad.jpg")
		public String ad_pic;

		@Schema(description = "活动描述（**多语言覆盖 description**）", example = "限时秒杀")
		public String description;

		@Schema(
				description = "是否活动返利（**字符串 \"true\"/\"false\"**，非布尔）",
				example = "false",
				allowableValues = {"true", "false"})
		public String is_activity_rebate;

		@Schema(
				description = "是否包邮（**字符串 \"true\"/\"false\"**，非布尔）",
				example = "true",
				allowableValues = {"true", "false"})
		public String is_free_shipping;

		@Schema(description = "活动商品类型（等于入参 item_type；normal 实体 / services 服务）", example = "normal")
		public String item_type;

		@Schema(description = "适用范围（1 指定商品可用）", example = "1")
		public Integer use_bound;

		@Schema(
				description =
						"扩展（库内字符串 **JSON 解析为对象**；空/非法 → null）。"
								+ "**键由创建/更新接口的调用方决定，无固定枚举**（原样字符串落库）",
				example = "{\"subtitle\":\"限时特惠\"}",
				nullable = true)
		public Object otherext;

		@Schema(description = "来源类型（创建时 JWT operator_type；可 null）", example = "admin", nullable = true)
		public String source_type;

		@Schema(description = "来源 ID（创建时 JWT distributor_id）", example = "0")
		public Long source_id;

		@Schema(description = "创建时间（Unix 秒）", example = "1764720000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1764720000", nullable = true)
		public Integer updated;

		@Schema(description = "是否禁用（**查询已过滤 disabled=false，本列表恒 false**）", example = "false")
		public Boolean disabled;

		@Schema(description = "该活动的**全部**关联商品行（**不过滤 is_show、不分页**；无关联 → []）")
		@ArraySchema(
				arraySchema =
						@Schema(description = "该活动的**全部**关联商品行（不过滤 is_show、不分页；无关联 → []）"),
				schema = @Schema(implementation = PromotionsFrontSeckillInfoItemDoc.class))
		public List<PromotionsFrontSeckillInfoItemDoc> items;

		@Schema(
				description =
						"活动状态：now≥end 或 disabled → it_has_ended；start≤now<end → in_sale；"
								+ "release≤now<start → in_the_notice；now<release → waiting。"
								+ "**本列表查询已限定 release≤now 且 end>now 且 disabled=false，"
								+ "故实际只出现 in_sale / in_the_notice**（status=notice 只有 in_the_notice，status=valid 只有 in_sale）",
				example = "in_sale",
				allowableValues = {"it_has_ended", "in_sale", "in_the_notice", "waiting"})
		public String status;

		@Schema(
				description =
						"**条件键（仅 in_sale / in_the_notice）**：in_sale 为距结束秒数，in_the_notice 为距开始秒数（均 ≥0）。"
								+ "本列表两种可达状态都会带该键",
				example = "3600")
		public Integer last_seconds;

		@Schema(description = "活动开始时间文本（Asia/Shanghai yyyy-MM-dd HH:mm:ss；时间戳 ≤0 → 空串）", example = "2025-12-04 08:00:00")
		public String activity_start_date;

		@Schema(description = "活动结束时间文本（同上规则）", example = "2025-12-05 08:00:00")
		public String activity_end_date;

		@Schema(description = "活动预告时间文本（同上规则）", example = "2025-12-03 08:00:00")
		public String activity_release_date;

		@Schema(description = "创建时间文本（同上规则）", example = "2025-12-03 08:00:00")
		public String created_date;

		@Schema(description = "更新时间文本（同上规则）", example = "2025-12-03 08:00:00")
		public String updated_date;
	}
}