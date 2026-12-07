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
 * 仅 OpenAPI 文档；SKU 营销成功信封（标准 ApiResult，promotions front
 * MarketingActivityController.getValidMarketingActivityByItemId → SkuValidMarketingActivityService）。
 *
 * <p>证据：data 恒 **1 键 promotion_activity**，值为活动行数组，**无命中时为 null（键仍在，值 null）**。
 *
 * <p>筛选链（逐条 continue）：排除 member_preference；item_id 命中校验（use_bound>0）；
 * 门店 shop_ids 匹配；platform 模式下 distributor_id 须等于 source_id；会员等级 valid_grade；人群标签匹配。
 * item_id 缺省时不做 SKU 命中过滤，返回该公司当前时间窗内全部可展示活动。
 *
 * <p>副作用：无写库（读 Redis 参与次数 MarketingUserJoinNum:{companyId}:{marketingId}）。
 */
@Schema(name = "PromotionsFrontSkuMarketingSuccessEnvelope")
public class PromotionsFrontSkuMarketingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsFrontSkuMarketingDataDoc data;

	@Schema(name = "PromotionsFrontSkuMarketingData")
	public static class PromotionsFrontSkuMarketingDataDoc {

		@Schema(description = "命中的营销活动行数组（**无命中时该键值为 null**，不是 []）")
		@ArraySchema(
				arraySchema = @Schema(description = "命中的营销活动行（无命中时整个键值为 null）"),
				schema = @Schema(implementation = PromotionsFrontSkuMarketingActivityRowDoc.class))
		public List<PromotionsFrontSkuMarketingActivityRowDoc> promotion_activity;
	}

	/**
	 * 活动行：{@code buildActivityRow} 43 个固定键 + 条件键
	 * last_seconds（ongoing）/ usedCount（userId>0）/ gifts（full_gift、plus_price_buy）/
	 * giftsItemLists、plusitems（plus_price_buy）。
	 */
	@Schema(name = "PromotionsFrontSkuMarketingActivityRow", description = "SKU 营销活动行")
	public static class PromotionsFrontSkuMarketingActivityRowDoc {

		@Schema(description = "活动 ID（**字符串**）", example = "12")
		public String marketing_id;

		@Schema(description = "活动类型（member_preference 已被排除）", example = "full_discount")
		public String marketing_type;

		@Schema(description = "活动名称", example = "双十一满减")
		public String marketing_name;

		@Schema(description = "活动描述", example = "满 100 减 10")
		public String marketing_desc;

		@Schema(description = "开始时间（Unix 秒；null → 0）", example = "1765296000")
		public Integer start_time;

		@Schema(description = "结束时间（Unix 秒；null → 0）", example = "1765555200")
		public Integer end_time;

		@Schema(description = "发布时间", example = "0")
		public Object release_time;

		@Schema(description = "适用平台", example = "0")
		public Integer used_platform;

		@Schema(description = "商品范围（0 全店）", example = "1")
		public Integer use_bound;

		@Schema(description = "适用门店范围", example = "0")
		public Integer use_shop;

		@ArraySchema(
				arraySchema = @Schema(description = "门店 ID 列表（可含 all）"),
				schema = @Schema(type = "string", implementation = String.class))
		public List<String> shop_ids;

		@ArraySchema(
				arraySchema = @Schema(description = "适用会员等级 ID（空 → []）"),
				schema = @Schema(type = "object", implementation = Object.class))
		public List<Object> valid_grade;

		@Schema(description = "条件类型", example = "totalfee")
		public String condition_type;

		@Schema(description = "条件值（DB JSON 解析）", example = "[{\"totalfee\":\"100\",\"discount\":\"10\"}]")
		public Object condition_value;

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

		@Schema(description = "审核原因", example = "")
		public String reason;

		@Schema(description = "关联商品类型", example = "normal")
		public String item_type;

		@Schema(description = "是否加价购", example = "false")
		public Boolean is_increase_purchase;

		@Schema(description = "活动广告图", example = "")
		public String ad_pic;

		@ArraySchema(
				arraySchema = @Schema(description = "标签 ID 数组"),
				schema = @Schema(type = "object", implementation = Object.class))
		public List<Object> tag_ids;

		@ArraySchema(
				arraySchema = @Schema(description = "品牌 ID 数组"),
				schema = @Schema(type = "object", implementation = Object.class))
		public List<Object> brand_ids;

		@Schema(description = "是否按比例", example = "false")
		public Boolean in_proportion;

		@Schema(description = "关联活动 ID（**字符串**，null → \"0\"）", example = "0")
		public String rel_marketing_id;

		@Schema(description = "活动背景图", example = "")
		public String activity_background;

		@Schema(description = "导航栏颜色", example = "")
		public String navbar_color;

		@Schema(description = "倒计时背景色（**camelCase 键**）", example = "")
		public String timeBackgroundColor;

		@Schema(description = "公司 ID（**字符串**）", example = "38")
		public String company_id;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1765123200")
		public Integer updated;

		@Schema(description = "来源类型", example = "")
		public String source_type;

		@Schema(description = "来源 ID（**字符串**，null → \"0\"）", example = "0")
		public String source_id;

		@Schema(
				description =
						"关联商品映射：**键为商品 ID 字符串（动态键）**，值为活动商品行；无关联时为 **空数组 []**。"
								+ "样例 {\"1001\":{\"item_id\":\"1001\",\"marketing_id\":\"12\",\"price\":\"9900\",…}}",
				example = "{\"1001\":{\"item_id\":\"1001\",\"marketing_id\":\"12\",\"price\":\"9900\"}}")
		public Object items;

		@ArraySchema(
				arraySchema = @Schema(description = "适用会员等级名称列表"),
				schema = @Schema(type = "string", implementation = String.class))
		public List<String> member_grade;

		@Schema(description = "规则文案（按活动类型与条件格式化；无规则 → 空串）", example = "满100元减10元")
		public String condition_rules;

		@Schema(description = "开始日期时间（Asia/Shanghai）", example = "2026-12-10 00:00:00")
		public String start_date;

		@Schema(description = "结束日期时间（Asia/Shanghai）", example = "2026-12-13 00:00:00")
		public String end_date;

		@Schema(
				description = "运行期状态（now≥end → end；start≤now<end → ongoing；now<start → waiting）",
				example = "ongoing",
				allowableValues = {"end", "ongoing", "waiting"})
		public String status;

		@Schema(description = "剩余秒数（**条件键**：仅 ongoing）", example = "86400")
		public Integer last_seconds;

		@Schema(
				description = "本人已参与次数（**条件键**：仅 userId>0；读 Redis MarketingUserJoinNum:{companyId}:{marketingId}）",
				example = "0")
		public Integer usedCount;

		@ArraySchema(
				arraySchema = @Schema(description = "赠品分组（**条件键**：full_gift / plus_price_buy 命中时出现）"),
				schema = @Schema(implementation = PromotionsFrontSkuMarketingGiftGroupDoc.class))
		public List<PromotionsFrontSkuMarketingGiftGroupDoc> gifts;

		@ArraySchema(
				arraySchema = @Schema(description = "赠品 SKU 分组（**条件键**：仅 plus_price_buy）"),
				schema = @Schema(implementation = PromotionsFrontSkuMarketingGiftGroupDoc.class))
		public List<PromotionsFrontSkuMarketingGiftGroupDoc> giftsItemLists;

		@ArraySchema(
				arraySchema = @Schema(description = "加价购分组（**条件键**：仅 plus_price_buy；内容同 gifts）"),
				schema = @Schema(implementation = PromotionsFrontSkuMarketingGiftGroupDoc.class))
		public List<PromotionsFrontSkuMarketingGiftGroupDoc> plusitems;
	}

	/**
	 * 赠品分组：plus_price_buy 分支恒 {price, gift_item}；
	 * full_gift 分支的 gifts 元素是**关联赠品配置行**（giftEntityToMap 16 键）并可能附 gift（SKU 摘要）。
	 */
	@Schema(
			name = "PromotionsFrontSkuMarketingGiftGroup",
			description =
					"赠品分组：plus_price_buy 为 {price,gift_item}；full_gift 为赠品配置行（16 键）+ 条件 gift。"
							+ "样例 {\"price\":100,\"gift_item\":[{\"item_id\":1002,\"item_name\":\"赠品\",\"gift_num\":1}]}")
	public static class PromotionsFrontSkuMarketingGiftGroupDoc {

		@Schema(
				description = "档位价格（plus_price_buy 分支为档位键值；full_gift 分支为赠品价格，null → 0）",
				example = "100")
		public Object price;

		@ArraySchema(
				arraySchema = @Schema(description = "该档位的赠品列表（plus_price_buy：gifts 为配置行，giftsItemLists 为 SKU 摘要行）"),
				schema = @Schema(type = "object", implementation = Object.class))
		public List<Object> gift_item;

		@Schema(description = "赠品记录 ID（full_gift 分支）", example = "701")
		public Long id;

		@Schema(description = "活动 ID（full_gift 分支）", example = "12")
		public Long marketing_id;

		@Schema(description = "公司 ID（full_gift 分支）", example = "38")
		public Long company_id;

		@Schema(description = "赠品商品 ID（full_gift 分支）", example = "1002")
		public Long item_id;

		@Schema(description = "商品类型", example = "normal")
		public String item_type;

		@Schema(description = "赠品名称", example = "赠品")
		public String item_name;

		@Schema(description = "库存（null → 0）", example = "100")
		public Integer store;

		@Schema(description = "赠送数量", example = "1")
		public Integer gift_num;

		@Schema(description = "赠品图（JSON 解析；空 → [\"null\"]）", example = "[\"https://cdn.example.com/g.jpg\"]")
		public Object pics;

		@Schema(description = "是否不可退", example = "false")
		public Boolean without_return;

		@Schema(description = "条件类型", example = "totalfee")
		public String condition_type;

		@Schema(description = "门槛文案", example = "满100元")
		public String filter_full;

		@Schema(description = "规格描述", example = "")
		public String item_spec_desc;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;

		@Schema(description = "赠品 SKU 摘要（**条件键**：full_gift 且该商品有 SKU 行时出现）")
		public Object gift;
	}
}