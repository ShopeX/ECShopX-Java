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
 * 仅 OpenAPI 文档；满促活动信息对象（promotions
 * {@code MarketingActivityItemListActivityQuerySupport.buildActivityPayloadForItemList}）。
 *
 * <p>证据：39 个固定键 + 运行期状态键：**status 恒有**（end/ongoing/waiting），
 * **last_seconds 仅 ongoing 分支追加**。marketing_id / rel_marketing_id / company_id / source_id
 * 为**字符串化**；start_date/end_date/created_date 按 Asia/Shanghai 格式化。
 *
 * <p>本对象在满促商品端点里出现在 data.activity（活动行缺失时该处为空数组 []）。
 */
@Schema(name = "PromotionsFrontMarketingActivity", description = "满促活动信息（39 固定键 + status/条件 last_seconds）")
public class PromotionsFrontMarketingActivityDoc {

	@Schema(description = "活动 ID（**字符串**）", example = "12")
	public String marketing_id;

	@Schema(description = "活动类型", example = "full_discount")
	public String marketing_type;

	@Schema(description = "关联活动 ID（**字符串**，null → \"0\"）", example = "0")
	public String rel_marketing_id;

	@Schema(description = "活动名称", example = "双十一满减")
	public String marketing_name;

	@Schema(description = "活动描述", example = "满 100 减 10")
	public String marketing_desc;

	@Schema(description = "开始时间（Unix 秒；null → 0）", example = "1765296000")
	public Integer start_time;

	@Schema(description = "结束时间（Unix 秒；null → 0）", example = "1765555200")
	public Integer end_time;

	@Schema(description = "开始日期时间（Asia/Shanghai 格式化）", example = "2026-12-10 00:00:00")
	public String start_date;

	@Schema(description = "结束日期时间（同上）", example = "2026-12-13 00:00:00")
	public String end_date;

	@Schema(description = "发布时间（原值或归一值）", example = "0")
	public Object release_time;

	@Schema(description = "适用平台", example = "0")
	public Integer used_platform;

	@Schema(description = "商品范围（**0/null → 全店分支**）", example = "0")
	public Integer use_bound;

	@ArraySchema(
				arraySchema = @Schema(description = "标签 ID 数组（DB JSON 解析）"),
				schema = @Schema(type = "object", implementation = Object.class))
	@Schema(description = "标签 ID 数组（DB JSON 解析）")
	public List<Object> tag_ids;

	@ArraySchema(
				arraySchema = @Schema(description = "品牌 ID 数组（DB JSON 解析）"),
				schema = @Schema(type = "object", implementation = Object.class))
	@Schema(description = "品牌 ID 数组（DB JSON 解析）")
	public List<Object> brand_ids;

	@Schema(description = "适用门店范围", example = "0")
	public Integer use_shop;

	@ArraySchema(
				arraySchema = @Schema(description = "门店 ID 分段"),
				schema = @Schema(type = "object", implementation = Object.class))
	@Schema(description = "门店 ID 分段数组")
	public List<Object> shop_ids;

	@ArraySchema(
				arraySchema = @Schema(description = "适用会员等级"),
				schema = @Schema(type = "object", implementation = Object.class))
	@Schema(description = "适用会员等级数组")
	public List<Object> valid_grade;

	@ArraySchema(
				arraySchema = @Schema(description = "适用人群标签 ID"),
				schema = @Schema(type = "object", implementation = Object.class))
	@Schema(description = "适用人群标签 ID 数组")
	public List<Object> member_tag_ids;

	@Schema(description = "人群标签模式", example = "include")
	public String member_tag_mode;

	@Schema(description = "条件类型", example = "totalfee")
	public String condition_type;

	@Schema(description = "条件值（DB JSON 解析并做数值归一）", example = "[{\"totalfee\":\"100\",\"discount\":\"10\"}]")
	public Object condition_value;

	@Schema(description = "是否按比例", example = "false")
	public Boolean in_proportion;

	@Schema(description = "是否可重复参与", example = "false")
	public Boolean canjoin_repeat;

	@Schema(description = "参与次数限制", example = "0")
	public Integer join_limit;

	@Schema(description = "是否包邮", example = "false")
	public Boolean free_postage;

	@Schema(description = "促销标签", example = "满减")
	public String promotion_tag;

	@Schema(description = "审核状态", example = "agree")
	public String check_status;

	@Schema(description = "活动背景图", example = "")
	public String activity_background;

	@Schema(description = "导航栏颜色", example = "")
	public String navbar_color;

	@Schema(description = "倒计时背景色（**camelCase 键**）", example = "")
	public String timeBackgroundColor;

	@Schema(description = "审核原因", example = "")
	public String reason;

	@Schema(description = "关联商品类型（normal/tag/brand/category）", example = "normal")
	public String item_type;

	@Schema(description = "是否加价购（可 null）", example = "false")
	public Boolean is_increase_purchase;

	@Schema(description = "公司 ID（**字符串**）", example = "38")
	public String company_id;

	@Schema(description = "创建时间（Unix 秒；null → 0）", example = "1765123200")
	public Integer created;

	@Schema(description = "创建日期时间（Asia/Shanghai）", example = "2026-12-07 20:00:00")
	public String created_date;

	@Schema(description = "更新时间（Unix 秒；可 null）", example = "1765123200")
	public Integer updated;

	@Schema(description = "来源类型", example = "")
	public String source_type;

	@Schema(description = "来源 ID（**字符串**，null → \"0\"）", example = "0")
	public String source_id;

	@Schema(
			description = "运行期状态（now ≥ end → end；start ≤ now < end → ongoing；now < start → waiting）",
			example = "ongoing",
			allowableValues = {"end", "ongoing", "waiting"})
	public String status;

	@Schema(description = "剩余秒数（**条件键**：仅 status=ongoing 时出现）", example = "86400")
	public Integer last_seconds;
}