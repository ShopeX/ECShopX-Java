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
 * 仅 OpenAPI 文档；限购列表行（LimitPromotionsListService.entityToRow 19 键 + source_name/edit_btn，恒 21 键）。
 * 类型证据 LimitPromotions 域。**rule/tag_ids/brand_ids 为原始 DB 字符串（未解析）**；error_desc 为 "{n}个错误" 摘要非原文。
 * 筛选 SQL：status waiting=start>now / ongoing=start<now<end / end=end<now（严格不等）；
 * distributor 操作员且 source_id>0 → 仅本店铺 distributor 行；created DESC。
 */
@Schema(name = "PromotionsLimitListRow")
public class PromotionsLimitListRowDoc {

	@Schema(description = "限购活动 ID", example = "1")
	public Long limit_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "限购活动名称（多语言 limit_name 非空覆盖）", example = "双12限购")
	public String limit_name;

	@Schema(description = "限购商品总数", example = "10")
	public Integer total_item_num;

	@Schema(description = "已导入的限购商品数", example = "8")
	public Integer valid_item_num;

	@Schema(description = "导入错误摘要（DB error_desc 空白 → \"\"；否则按分号分段计数 → \"{n}个错误\"，**不返回原文**）", example = "2个错误")
	public String error_desc;

	@Schema(description = "限购类型（global 全局 / shop 店铺；可 null）", example = "global")
	public String limit_type;

	@Schema(description = "会员级别集合（**逗号分隔字符串**，如 \"1,2\"；空=全部）", example = "1,2")
	public String valid_grade;

	@Schema(description = "限购规则（**DB JSON 字符串** {day,limit}，未解析）", example = "{\"day\":1,\"limit\":2}")
	public String rule;

	@Schema(description = "起始时间（Unix 秒）", example = "1765296000")
	public Integer start_time;

	@Schema(description = "截止时间（Unix 秒）", example = "1765555200")
	public Integer end_time;

	@Schema(description = "适用范围（null → 1）：1 指定商品 / 2 指定分类 / 3 指定标签 / 4 指定品牌", example = "1")
	public Integer use_bound;

	@Schema(description = "标签 id 集合（**原始 JSON 数组字符串**；null → \"[]\"）", example = "[1,2]")
	public String tag_ids;

	@Schema(description = "品牌 id 集合（**原始 JSON 数组字符串**；null → \"[]\"）", example = "[]")
	public String brand_ids;

	@Schema(description = "创建时间（Unix 秒；排序键 DESC）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764806400")
	public Integer updated;

	@Schema(description = "添加者类型（admin/staff/distributor；可 null）", example = "admin")
	public String source_type;

	@Schema(description = "添加者 ID（null → 0；distributor 时为店铺 ID）", example = "0")
	public Long source_id;

	@Schema(description = "店铺名（仅 source_type=distributor 查分销员名 + 多语言覆盖；否则/查无 \"\"）")
	public String source_name;

	@Schema(description = "展示状态（计算）：now<start → waiting；start<now<end → ongoing；now≥end → end；now==start → waiting", example = "ongoing")
	public String status;

	@Schema(description = "可编辑标记（计算）：行 source_id==请求 source_id → Y；否则 staff 行且请求 source_id=0 → Y；其余 N", example = "Y")
	public String edit_btn;
}
