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
 * 仅 OpenAPI 文档；秒杀详情成功信封（标准 ApiResult，promotions front
 * SeckillActivityController.getSeckillInfo → WxappSeckillActivityInfoService.getSeckillInfo）。
 *
 * <p>证据：{@code data} 为**扁平活动对象**（非 {@code {activity:...}} 包装）：
 * <ul>
 *   <li>活动命中：{@code buildResponseMap} 26 键 → {@code applySeckillListingStatusAndDates} 覆写
 *       distributor_id / otherext 并追加 status（+ 条件 last_seconds）与 5 个 *_date → {@code total_count}
 *       → 多语言覆盖 activity_name/ad_pic/description → is_activity_rebate/is_free_shipping 转字符串
 *       → 最后 {@code cur}。共 **33 键**（in_sale / in_the_notice 时 **34 键**）。</li>
 *   <li>活动未命中（seckill_id 缺失/非正 long/查无，或限时特惠人群不匹配）：{@code data} **只有 cur 一键**，
 *       **HTTP 仍 200、code 仍 200**，不报错。</li>
 * </ul>
 *
 * <p>{@code items} = 关联商品分页（{@code is_show=true}，sort DESC → item_id DESC → activity_start_time DESC），
 * 每行再叠加 C 端商品列表行；富化内部固定第 1 页、**上限 50**（{@code wxappQueryDefaultItemList} 截断 pageSize），
 * 超出部分只保留关联侧字段。
 *
 * <p>副作用：只读 SELECT；**默认币种缺失时 {@code getCur} 会 INSERT 一条 CNY 默认币种**；
 * 初始化后仍查不到 → ResourceException「默认货币初始化失败」→ HTTP 200 Dingo 422。
 */
@Schema(
		name = "PromotionsFrontSeckillInfoSuccessEnvelope",
		description = "秒杀详情成功信封（data 为扁平活动对象 33/34 键；活动未命中时 data 只有 cur）")
public class PromotionsFrontSeckillInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "秒杀详情（活动未命中时仅含 cur）")
	public PromotionsFrontSeckillInfoDataDoc data;

	@Schema(
			name = "PromotionsFrontSeckillInfoData",
			description = "扁平活动对象（33 键；in_sale/in_the_notice 时含 last_seconds 共 34 键）。活动未命中时只有 cur")
	public static class PromotionsFrontSeckillInfoDataDoc {

		@Schema(description = "秒杀活动 ID", example = "12")
		public Long seckill_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "活动名称（**多语言覆盖 activity_name**）", example = "双十二秒杀")
		public String activity_name;

		@Schema(description = "活动开始时间（Unix 秒）", example = "1764806400")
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

		@Schema(description = "秒杀类型（normal 普通秒杀 / limited_time_sale 限时特惠）", example = "normal")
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

		@Schema(description = "活动商品类型（normal 实体 / services 服务）", example = "normal")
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

		@Schema(description = "是否禁用（true 时 status 恒 it_has_ended）", example = "false")
		public Boolean disabled;

		@Schema(description = "本页秒杀商品行（无关联商品 → []；活动未命中时本键不存在）")
		@ArraySchema(
				arraySchema =
						@Schema(description = "本页秒杀商品行（无关联商品 → []；活动未命中时本键不存在）"),
				schema = @Schema(implementation = PromotionsFrontSeckillInfoItemDoc.class))
		public List<PromotionsFrontSeckillInfoItemDoc> items;

		@Schema(
				description =
						"活动状态：now≥end 或 disabled → it_has_ended；start≤now<end → in_sale；"
								+ "release≤now<start → in_the_notice；now<release → waiting",
				example = "in_sale",
				allowableValues = {"it_has_ended", "in_sale", "in_the_notice", "waiting"})
		public String status;

		@Schema(
				description =
						"**条件键（仅 in_sale / in_the_notice）**：in_sale 为距结束秒数，in_the_notice 为距开始秒数（均 ≥0）",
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

		@Schema(description = "关联商品全量计数（is_show=true 的关联行总数，非本页条数）", example = "2")
		public Long total_count;

		@Schema(description = "公司默认币种（**恒存在**，活动未命中时为 data 唯一键；8 键上限，null 键省略）")
		public PromotionsFrontSeckillInfoCurDoc cur;
	}

	/** cur：{@code CompanyDefaultCurrencyService.toCurResponseMap}，putIfNonNull（null 键省略）。 */
	@Schema(name = "PromotionsFrontSeckillInfoCur", description = "默认币种（8 键上限，null 键省略）")
	public static class PromotionsFrontSeckillInfoCurDoc {

		@Schema(description = "币种记录 ID", example = "1")
		public Long id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "币种代码", example = "CNY")
		public String currency;

		@Schema(description = "币种名称", example = "中国人民币")
		public String title;

		@Schema(description = "币种符号", example = "￥")
		public String symbol;

		@Schema(description = "汇率（整值时输出整数，否则小数）", example = "1")
		public Object rate;

		@Schema(description = "是否默认币种（本查询只取 is_default=true 的行）", example = "true")
		public Boolean is_default;

		@Schema(description = "适用平台（缺省 normal）", example = "normal")
		public String use_platform;
	}
}