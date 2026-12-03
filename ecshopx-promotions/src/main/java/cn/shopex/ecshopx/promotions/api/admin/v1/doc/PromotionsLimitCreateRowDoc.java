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
 * 仅 OpenAPI 文档；创建限购返回行（LimitPromotionPersistenceDelegate.buildResponseMap，恒 19 键）。
 * **与列表 21 键行不同**：limit_id/company_id/source_id 字符串化；valid_grade/tag_ids/brand_ids 为**已解析数组**；
 * error_desc 原文（null）；无 source_name/status/edit_btn；多 items 键。rule 仍为原始 JSON 字符串。
 */
@Schema(name = "PromotionsLimitCreateRow")
public class PromotionsLimitCreateRowDoc {

	@Schema(description = "限购活动 ID（**字符串化 bigint**）", example = "1")
	public String limit_id;

	@Schema(description = "公司 ID（**字符串**）", example = "1")
	public String company_id;

	@Schema(description = "活动名称（本次创建值，DB 原值）", example = "双12限购")
	public String limit_name;

	@Schema(description = "限购类型（global/shop）", example = "global")
	public String limit_type;

	@Schema(description = "限购商品总数（新建缺省 0）", example = "0")
	public Integer total_item_num;

	@Schema(description = "已导入商品数（新建缺省 0）", example = "0")
	public Integer valid_item_num;

	@Schema(description = "导入错误描述（新建 null）", example = "null")
	public String error_desc;

	@Schema(description = "适用会员等级（**数组**，与列表逗号串不同）")
	public java.util.List<String> valid_grade;

	@Schema(description = "限购规则（**DB JSON 字符串** {day,limit}，未解析）", example = "{\"day\":1,\"limit\":2}")
	public String rule;

	@Schema(description = "起始时间（Unix 秒）", example = "1765296000")
	public Integer start_time;

	@Schema(description = "截止时间（Unix 秒）", example = "1765555200")
	public Integer end_time;

	@Schema(description = "适用范围数值（1 商品 / 2 分类 / 3 标签 / 4 品牌）", example = "1")
	public Integer use_bound;

	@Schema(description = "标签 ID（**已解析数组**，与列表字符串不同；空 []）")
	public java.util.List<Long> tag_ids;

	@Schema(description = "品牌 ID（**已解析数组**；空 []）")
	public java.util.List<Long> brand_ids;

	@Schema(description = "创建时间（Unix 秒，=now）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，=now）", example = "1764892800")
	public Integer updated;

	@Schema(description = "添加者类型（JWT operator_type，缺省 admin）", example = "admin")
	public String source_type;

	@Schema(description = "添加者 ID（**字符串**；JWT distributor_id，缺省 \"0\"）", example = "0")
	public String source_id;

	@Schema(description = "限购商品关系行（goods/category/tag/brand 写入行；goods_import/其他 []）")
	public java.util.List<PromotionsLimitCreateItemRowDoc> items;
}
