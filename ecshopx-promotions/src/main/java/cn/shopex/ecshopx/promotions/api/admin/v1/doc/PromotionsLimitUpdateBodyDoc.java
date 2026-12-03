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
 * 仅 OpenAPI 文档；更新限购请求体（PUT /limit/{limitId}，@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * 证据 LimitPromotionsController.update + LimitPromotionUpdateService + LimitPromotionUpdateWritesService.applyUpdateWrites。
 * company_id/source_id/source_type 由 JWT 覆盖；limit_id 由 path 解析值覆盖（正整数否则 422「未查询到更新数据」）；
 * total_count 控制器 parseIntDefault(0)。**start≤now → 422（已开始活动不可改）**。
 * global：error_desc/total_item_num/valid_item_num 清零 + 商品行全删重建；goods_import：保留 DB use_bound/tag/brand 列且不清商品行。
 */
@Schema(name = "PromotionsLimitUpdateBody")
public class PromotionsLimitUpdateBodyDoc {

	@Schema(description = "限购类型（缺省 global（控制器兜底）；**shop：强制 day=0/limit=1/use_bound=goods_import，total_count+既有商品行数=0 → 422「请上传活动商品」；shop 另 DELETE 平台行并同步全部商品行起止时间**）",
			example = "global", allowableValues = {"global", "shop"})
	public String limit_type;

	@Schema(description = "活动名称（**必填非空**；缺失 → 422「活动名称必填」；写多语言表 limit_name）",
			example = "双12限购", requiredMode = Schema.RequiredMode.REQUIRED)
	public String limit_name;

	@Schema(description = "购买间隔天数（**必填 ≥0 整数**；缺失/负数/非整数 → 422「购买间隔天数格式不正确,请输入整数」；0=不限间隔；shop 强制 0）",
			example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
	public Integer day;

	@Schema(description = "限购数量（**必填 ≥1 整数**；否则 422「限购数量格式错误」；shop 强制 1；写入 rule JSON 与逐商品 limit_num）",
			example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
	public Integer limit;

	@Schema(description = "活动开始时间（epoch 秒/毫秒（≥1e12 自动 ÷1000）、yyyy-MM-dd、yyyy-MM-dd HH:mm:ss（**均系统时区**）；"
			+ "is_long 键缺省时**必填非空**否则 422「活动开始时间必填」；解析 null/空白 → 422「请填写活动时间」，bool/对象/数组/非法 → 422「活动时间格式不正确」；"
			+ "**start≤now → 422「活动生效时间必须大于当前时间」**；start=0 → 422「活动时间必填」；start>end → 422「开始不能大于结束」）",
			example = "2026-12-10 00:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object start_time;

	@Schema(description = "活动结束时间（格式同 start_time；is_long 缺省时必填非空否则 422「活动结束时间必填」）",
			example = "2026-12-13 00:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object end_time;

	@Schema(description = "长期活动标记（可选；**仅校验类型**：bool/数字/字符串合法，Map/数组 → 422「is_long 参数类型不正确」；"
			+ "键存在且非 null 时跳过 start/end 非空预检（仍须可解析且 start>now）；**值不影响落库时间**）",
			example = "false")
	public Object is_long;

	@Schema(description = "适用会员等级（**必填非空列表**，数组或逗号分隔字符串；空 → 422「请选择适用会员」；落库逗号串，响应为数组）",
			example = "[\"1\",\"2\"]", requiredMode = Schema.RequiredMode.REQUIRED)
	public List<Object> valid_grade;

	@Schema(description = "适用范围（goods/category/tag/brand → 1/2/3/4 并覆盖 use_bound/tag_ids/brand_ids 列；**goods_import → 保留 DB 原 use_bound/tag/brand 列**；其他/缺省 → 1；shop 强制 goods_import）",
			example = "goods", allowableValues = {"goods", "category", "tag", "brand", "goods_import"})
	public String use_bound;

	@Schema(description = "商品 ID 列表（use_bound=goods 时**必填非空**否则 422「无活动商品」；含赠品 → 422「存在赠品商品，请检查后再提交」；"
			+ "同时段同商品已限购 → 422「商品已在限购{名称}」；数组或逗号分隔）",
			example = "[101,102]")
	public List<Object> items;

	@Schema(description = "主类目 ID 列表（use_bound=category 时必填非空否则 422「请选择主类目」；写 limit_category 行 + items 关系行 item_type=category）",
			example = "[10]")
	public List<Object> item_category;

	@Schema(description = "标签 ID 列表（use_bound=tag 时必填非空否则 422「请选择标签」；落库 JSON 数组串）",
			example = "[1,2]")
	public List<Object> tag_ids;

	@Schema(description = "品牌 ID 列表（use_bound=brand 时必填非空否则 422「请选择品牌」；落库 JSON 数组串）",
			example = "[3]")
	public List<Object> brand_ids;

	@Schema(description = "导入商品总数（shop：**total_count+既有 promotions_limit_item 行数须 ≥1**（非数字回退 0）；global 忽略）",
			example = "10")
	public Integer total_count;

	@Schema(description = "多语言语言标签（可选；非空优先于请求 locale；决定 limit_name 多语言写读表后缀）",
			example = "zh-CN")
	public String country_code;
}
