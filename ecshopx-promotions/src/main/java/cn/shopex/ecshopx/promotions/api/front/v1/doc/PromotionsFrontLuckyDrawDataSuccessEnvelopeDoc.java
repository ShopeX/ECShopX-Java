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
 * 仅 OpenAPI 文档；大转盘活动数据成功信封（标准 ApiResult，promotions front
 * TurntableController.getLuckyDrawData → TurntableFrontLuckyDrawActInfoService.getLuckyDrawActInfo）。
 *
 * <p>证据：data 恒 **18 键**。要点：
 * <ul>
 *   <li>company_id 优先取 claims.company_id，**≤0 时回退积分账户 point_member.company_id**；仍 ≤0 → 422</li>
 *   <li>status = notstart/online/expire（按 begin/end 与当前秒）</li>
 *   <li>**limit=0 表示不限**：remain_total/remain_day 为 **null**，limit_*_unlimited 为 true</li>
 *   <li>prize_data 经 {@code sanitizePrizesForPublic}：**同时输出 snake_case 与 camelCase 别名**，
 *       **剔除 probability/prize_probability/dailyStock/daily_stock/stock**</li>
 *   <li>activity_name/intro 按请求语言从多语言表覆盖</li>
 *   <li>**user_info：userId≤0 或无积分账户 → 空数组 []**，否则 3 键对象</li>
 * </ul>
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(name = "PromotionsFrontLuckyDrawDataSuccessEnvelope")
public class PromotionsFrontLuckyDrawDataSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "大转盘活动数据（恒 18 键）")
	public PromotionsFrontLuckyDrawDataDoc data;

	@Schema(name = "PromotionsFrontLuckyDrawData", description = "大转盘活动数据（18 键）")
	public static class PromotionsFrontLuckyDrawDataDoc {

		@Schema(description = "活动 ID", example = "12")
		public Long id;

		@Schema(description = "公司 ID（claims 优先，≤0 回退积分账户公司）", example = "38")
		public Long company_id;

		@Schema(description = "开始时间（Unix 秒；可 null）", example = "1765296000")
		public Long begin_time;

		@Schema(description = "结束时间（Unix 秒；可 null）", example = "1765555200")
		public Long end_time;

		@Schema(description = "单次消耗值（积分数；可 null）", example = "10")
		public Long cost_value;

		@Schema(description = "活动类型", example = "wheel")
		public String activity_type;

		@Schema(description = "活动名称（**按请求语言多语言覆盖**）", example = "双十一大转盘")
		public String activity_name;

		@Schema(description = "活动模板配置（**DB 字符串列原样**，可 null）", example = "{}")
		public String activity_template_config;

		@Schema(description = "活动说明（**按请求语言多语言覆盖**；可 null）", example = "每人每天 3 次")
		public String intro;

		@Schema(description = "总次数上限（**0 表示不限**；null 归一为 0）", example = "0")
		public Long limit_total;

		@Schema(description = "每日次数上限（**0 表示不限**）", example = "3")
		public Long limit_day;

		@Schema(
				description = "活动状态（now<begin → notstart；now≥end → expire；否则 online）",
				example = "online",
				allowableValues = {"notstart", "online", "expire"})
		public String status;

		@Schema(description = "剩余总次数（**limit_total=0 时为 null**；否则 max(0, limit-used)）", example = "0")
		public Long remain_total;

		@Schema(description = "剩余当日次数（**limit_day=0 时为 null**；按公司业务时区的自然日统计）", example = "2")
		public Long remain_day;

		@Schema(description = "总次数是否不限（limit_total==0）", example = "true")
		public Boolean limit_total_unlimited;

		@Schema(description = "每日次数是否不限（limit_day==0）", example = "false")
		public Boolean limit_day_unlimited;

		@ArraySchema(
				arraySchema = @Schema(description = "奖项数组（已按 sort 排序并脱敏概率/库存；无奖项 → []）"),
				schema = @Schema(implementation = PromotionsFrontLuckyDrawPrizeDoc.class))
		public List<PromotionsFrontLuckyDrawPrizeDoc> prize_data;

		@Schema(description = "积分账户摘要（**userId≤0 或无积分账户 → 空数组 []**，否则 3 键对象）")
		public PromotionsFrontLuckyDrawUserInfoDoc user_info;
	}

	/**
	 * prize_data 元素：{@code TurntablePublicConfigRules.sanitizePrizesForPublic}。
	 * 10 个固定键（snake_case 与 camelCase 别名成对）+ 2 个条件键；
	 * **probability/prize_probability/dailyStock/daily_stock/stock 一律剔除**。
	 */
	@Schema(
			name = "PromotionsFrontLuckyDrawPrize",
			description = "奖项（10 固定键 + backgroundColor/image 条件键；概率与库存已剔除）")
	public static class PromotionsFrontLuckyDrawPrizeDoc {

		@Schema(description = "奖项 ID（字符串；缺失 → 空串）", example = "1")
		public String prize_id;

		@Schema(description = "奖项 ID 别名（同 prize_id）", example = "1")
		public String prizeId;

		@Schema(description = "排序值（原 sort，缺失 → 序号 i+1）", example = "1")
		public Object sort;

		@Schema(description = "扇区下标（排序后从 0 开始）", example = "0")
		public Integer sector_index;

		@Schema(description = "奖项名（取 name 或 prize_title；均无 → 空串）", example = "10 积分")
		public String name;

		@Schema(description = "奖项名别名（同 name）", example = "10 积分")
		public String prize_title;

		@Schema(description = "奖项类型（取 type 或 prize_type，**转小写**）", example = "point")
		public String type;

		@Schema(description = "奖项类型别名（同 type）", example = "point")
		public String prize_type;

		@Schema(description = "奖项值（取 value，缺失回退 prize_value）", example = "10")
		public Object value;

		@Schema(description = "奖项值别名（同 value）", example = "10")
		public Object prize_value;

		@Schema(description = "扇区背景色（**条件键**：原奖项含 backgroundColor 才出现）", example = "#FFCC00")
		public Object backgroundColor;

		@Schema(description = "奖项图（**条件键**：原奖项含 image 才出现）", example = "https://cdn.example.com/p.png")
		public Object image;
	}

	/** user_info：point_member 行 3 键。 */
	@Schema(name = "PromotionsFrontLuckyDrawUserInfo", description = "积分账户摘要（3 键）")
	public static class PromotionsFrontLuckyDrawUserInfoDoc {

		@Schema(description = "会员 ID", example = "102")
		public Long user_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "当前积分", example = "1000")
		public Long point;
	}
}