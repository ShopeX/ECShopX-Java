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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；行级 promotions 数组元素 = 营销活动对象去掉 items
 * （{@code WxappH5DistributorCartPromotionService.attachPromotions} 的 activityCopy），
 * 键集来自 {@code SkuValidMarketingActivityService.buildActivityRow}。
 * 主要为满减 full_minus / 满折 full_discount（full_gift/plus_price_buy 走 id 列表不入本数组）。
 * condition_value / valid_grade / tag_ids / brand_ids 为 JSON 解码后的动态结构，见各字段说明。
 */
@Schema(name = "CompanysOperatorCartListPromotion", description = "命中的营销活动对象（buildActivityRow 键集，去除 items）")
public class CompanysOperatorCartListPromotionDoc {

	@Schema(description = "营销活动 ID（字符串）", example = "301")
	public String marketing_id;

	@Schema(description = "营销类型（full_minus / full_discount 等）", example = "full_minus")
	public String marketing_type;

	@Schema(description = "活动名称", example = "满100减10")
	public String marketing_name;

	@Schema(description = "活动描述")
	public String marketing_desc;

	@Schema(description = "开始时间（epoch 秒）", example = "1764000000")
	public Integer start_time;

	@Schema(description = "结束时间（epoch 秒）", example = "1766592000")
	public Integer end_time;

	@Schema(description = "预告时间（epoch 秒；未配置为 null）")
	public Integer release_time;

	@Schema(description = "适用平台（used_platform）")
	public Integer used_platform;

	@Schema(description = "绑定范围（0 全场 / >0 指定商品）")
	public Integer use_bound;

	@Schema(description = "适用店铺范围标记（use_shop）")
	public Integer use_shop;

	@Schema(description = "适用店铺 ID 列表（字符串；全场为 [\"all\"]）")
	@ArraySchema(schema = @Schema(type = "string"))
	public List<Object> shop_ids;

	@Schema(description = "适用会员等级（valid_grade JSON 解码列表；空为 []）")
	@ArraySchema(schema = @Schema(type = "object"))
	public List<Object> valid_grade;

	@Schema(description = "条件类型（totalfee 按金额 / quantity 按件数）", example = "totalfee")
	public String condition_type;

	@Schema(
			description =
					"条件值（condition_value JSON 解码，动态结构：阶梯数组 [{full,minus}] / [{full,discount}] "
							+ "或 {门槛:优惠} 映射；空/非法为 []）",
			example = "[{\"full\":100,\"minus\":10}]")
	public Object condition_value;

	@Schema(description = "是否可重复参与")
	public Boolean canjoin_repeat;

	@Schema(description = "参与次数上限（0 不限）")
	public Integer join_limit;

	@Schema(description = "是否包邮")
	public Boolean free_postage;

	@Schema(description = "促销标签", example = "满减")
	public String promotion_tag;

	@Schema(description = "审核状态（缺省 agree）", example = "agree")
	public String check_status;

	@Schema(description = "审核备注")
	public String reason;

	@Schema(description = "商品类型（缺省 normal）", example = "normal")
	public String item_type;

	@Schema(description = "是否加价购关联")
	public Boolean is_increase_purchase;

	@Schema(description = "广告图 URL")
	public String ad_pic;

	@Schema(description = "人群标签 ID 列表（tag_ids JSON 解码；空为 []）")
	@ArraySchema(schema = @Schema(type = "object"))
	public List<Object> tag_ids;

	@Schema(description = "品牌 ID 列表（brand_ids JSON 解码；空为 []）")
	@ArraySchema(schema = @Schema(type = "object"))
	public List<Object> brand_ids;

	@Schema(description = "是否按倍数累加（满赠/加价购）")
	public Boolean in_proportion;

	@Schema(description = "关联营销活动 ID（字符串；无则 \"0\"）", example = "0")
	public String rel_marketing_id;

	@Schema(description = "活动背景图")
	public String activity_background;

	@Schema(description = "导航栏颜色")
	public String navbar_color;

	@Schema(description = "时间区背景色")
	public String timeBackgroundColor;

	@Schema(description = "租户 ID（字符串）", example = "38")
	public String company_id;

	@Schema(description = "创建时间（epoch 秒）")
	public Integer created;

	@Schema(description = "更新时间（epoch 秒）")
	public Integer updated;

	@Schema(description = "来源类型（账号 operator_type）")
	public String source_type;

	@Schema(description = "来源店铺 ID（字符串；无则 \"0\"）", example = "0")
	public String source_id;

	@Schema(description = "适用会员等级名称列表（valid_grade 对应 grade_name）")
	@ArraySchema(schema = @Schema(type = "string"))
	public List<Object> member_grade;

	@Schema(
			description =
					"条件规则文案（SkuMarketingActivityRuleFormatterRegistry.formatRules；"
							+ "如「满100元减10元」/「消费满100元，减10元;」）",
			example = "满100元减10元")
	public String condition_rules;

	@Schema(description = "开始日期（yyyy-MM-dd HH:mm:ss Asia/Shanghai；未配置空串）")
	public String start_date;

	@Schema(description = "结束日期（同上格式）")
	public String end_date;

	@Schema(description = "活动状态：ongoing 进行中 / waiting 未开始 / end 已结束", example = "ongoing")
	public String status;

	@Schema(description = "距结束剩余秒数（仅 ongoing）")
	public Integer last_seconds;

	@Schema(description = "当前用户已参与次数（仅 userId>0；Redis MarketingUserJoinNum）")
	public Integer usedCount;
}