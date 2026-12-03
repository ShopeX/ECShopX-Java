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

/**
 * 仅 OpenAPI 文档；创建满减满折响应行（MarketingActivityCreatePersistenceService.entityToResponseMap:345-392，
 * **41 键基础 + 条件 last_seconds（ongoing）= 上限 42**）。类型证据 MarketingActivity 域。
 * marketing_id/company_id 为字符串；shop_ids 为逗号分段字符串数组（保留空段）；日期 yyyy/MM/dd HH:mm:ss Shanghai。
 */
@Schema(name = "PromotionsMarketingCreateRow")
public class PromotionsMarketingCreateRowDoc {

	@Schema(description = "活动 ID（**字符串**）", example = "1")
	public String marketing_id;

	@Schema(description = "活动类型（8 枚举）", example = "full_minus")
	public String marketing_type;

	@Schema(description = "关联营销 ID（缺省 0）", example = "0")
	public Long rel_marketing_id;

	@Schema(description = "活动名称", example = "双12满减")
	public String marketing_name;

	@Schema(description = "活动描述", example = "满100减10")
	public String marketing_desc;

	@Schema(description = "开始时间（Unix 秒）", example = "1765296000")
	public Integer start_time;

	@Schema(description = "结束时间（Unix 秒）", example = "1765555200")
	public Integer end_time;

	@Schema(description = "开始日期时间（yyyy/MM/dd HH:mm:ss Asia/Shanghai）", example = "2026/12/10 00:00:00")
	public String start_date;

	@Schema(description = "结束日期时间（同格式）", example = "2026/12/13 00:00:00")
	public String end_date;

	@Schema(description = "发布时间（创建时恒 null；0 也归 null）", example = "null")
	public Integer release_time;

	@Schema(description = "适用平台（0 全场 1 PC 2 小程序 3 H5）", example = "0")
	public Integer used_platform;

	@Schema(description = "适用范围（0-4）", example = "1")
	public Integer use_bound;

	@Schema(description = "适用店铺（0/1）", example = "0")
	public Integer use_shop;

	@Schema(description = "店铺 ID 分段（持久化 ,0, 按逗号切分**保留首尾空串** → [\"\",\"0\",\"\"]；无店铺 []）", example = "[\"\",\"0\",\"\"]")
	public java.util.List<String> shop_ids;

	@Schema(description = "公司 ID（**字符串**）", example = "1")
	public String company_id;

	@Schema(description = "规则条件类型（totalfee/quantity）", example = "totalfee")
	public String condition_type;

	@Schema(description = "活动规则（优先请求归一值；整数值 Double 归一 int；结构随活动类型见请求体）", example = "[{\"full\":\"100.00\",\"minus\":\"10.00\"}]")
	public Object condition_value;

	@Schema(description = "审核状态（未提供 null）", example = "null")
	public String check_status;

	@Schema(description = "审核原因（未提供 null）", example = "null")
	public String reason;

	@Schema(description = "商品标签 ID 数组（请求优先，否则解析持久化 JSON；缺省 []）", example = "[]")
	public java.util.List<Object> tag_ids;

	@Schema(description = "品牌 ID 数组（同上）", example = "[]")
	public java.util.List<Object> brand_ids;

	@Schema(description = "会员等级数组（请求/持久化解析；缺省 []）", example = "[]")
	public java.util.List<Object> valid_grade;

	@Schema(description = "会员人群标签数组（仅 full_minus/full_discount/full_gift 写入；其余 null→[]）", example = "[]")
	public java.util.List<Object> member_tag_ids;

	@Schema(description = "人群标签模式（include/exclude；无标签时 null）", example = "null")
	public String member_tag_mode;

	@Schema(description = "活动广告图（未提供 null）", example = "null")
	public String ad_pic;

	@Schema(description = "商品类型（未提供 null）", example = "null")
	public String item_type;

	@Schema(description = "按比例多次赠送（缺省 false）", example = "false")
	public Boolean in_proportion;

	@Schema(description = "上不封顶（缺省 false）", example = "false")
	public Boolean canjoin_repeat;

	@Schema(description = "包邮（缺省 false）", example = "false")
	public Boolean free_postage;

	@Schema(description = "导航栏颜色（未提供 null）", example = "null")
	public String navbar_color;

	@Schema(description = "活动背景图（未提供 null）", example = "null")
	public String activity_background;

	@Schema(description = "时间背景颜色（未提供 null）", example = "null")
	public String timeBackgroundColor;

	@Schema(description = "加价购标记（缺省 false）", example = "false")
	public Boolean is_increase_purchase;

	@Schema(description = "促销标签（≤15 字符；未提供 null）", example = "null")
	public String promotion_tag;

	@Schema(description = "参与次数限制（缺省 0）", example = "0")
	public Integer join_limit;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "创建日期时间（yyyy/MM/dd HH:mm:ss Shanghai）", example = "2026/12/04 08:00:00")
	public String created_date;

	@Schema(description = "更新时间（Unix 秒）", example = "1764806400")
	public Integer updated;

	@Schema(description = "来源 ID（JWT distributor_id，非 Number → 0）", example = "0")
	public Long source_id;

	@Schema(description = "来源类型（JWT operator_type，缺失空串）", example = "admin")
	public String source_type;

	@Schema(description = "运行时状态（now≥end → end；start≤now<end → ongoing；now<start → waiting）", example = "waiting")
	public String status;

	@Schema(description = "【条件键：status=ongoing】距结束剩余秒数", example = "3600")
	public Integer last_seconds;

}
