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
 * 仅 OpenAPI 文档；取消限购返回行（LimitPromotionPersistenceDelegate.buildLimitPromotionCancelWireMap，恒 18 键，**无 items**）。
 * 类型证据 LimitPromotions 域。id 类字符串化（wireBigint）；valid_grade 逗号串 split 数组；tag_ids/brand_ids JSON 解析数组（非法 []）；
 * rule 原始 JSON 串；error_desc 原文（空白 null）；start_time/end_time 为 **Unix 秒整数**（end_time=now-1）；不做多语言覆盖。
 */
@Schema(name = "PromotionsLimitCancelRow")
public class PromotionsLimitCancelRowDoc {

	@Schema(description = "限购活动 ID（**字符串化 bigint**）", example = "1")
	public String limit_id;

	@Schema(description = "公司 ID（**字符串**）", example = "1")
	public String company_id;

	@Schema(description = "活动名称（DB 原值，不多语言覆盖）", example = "双12限购")
	public String limit_name;

	@Schema(description = "限购类型（global/shop；可 null）", example = "global")
	public String limit_type;

	@Schema(description = "限购商品总数（取消不改动）", example = "10")
	public Integer total_item_num;

	@Schema(description = "已导入商品数（取消不改动）", example = "8")
	public Integer valid_item_num;

	@Schema(description = "导入错误描述（原文；空白 → null）", example = "null")
	public String error_desc;

	@Schema(description = "适用会员等级（**已解析数组**；空 []）")
	public List<String> valid_grade;

	@Schema(description = "限购规则（**DB JSON 字符串** {day,limit}，未解析）", example = "{\"day\":1,\"limit\":2}")
	public String rule;

	@Schema(description = "开始时间（**Unix 秒整数**，取消不改动；null → null）", example = "1765296000")
	public Integer start_time;

	@Schema(description = "结束时间（**Unix 秒整数**，本次=now-1）", example = "1764892799")
	public Integer end_time;

	@Schema(description = "适用范围数值（1 商品 / 2 分类 / 3 标签 / 4 品牌）", example = "1")
	public Integer use_bound;

	@Schema(description = "标签 ID（**已解析数组**；null/非法 JSON → []）")
	public List<Object> tag_ids;

	@Schema(description = "品牌 ID（**已解析数组**；空 []）")
	public List<Object> brand_ids;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，本次=now）", example = "1764892800")
	public Integer updated;

	@Schema(description = "添加者类型（admin/staff/distributor；可 null）", example = "admin")
	public String source_type;

	@Schema(description = "添加者 ID（**字符串**；null → null）", example = "0")
	public String source_id;
}