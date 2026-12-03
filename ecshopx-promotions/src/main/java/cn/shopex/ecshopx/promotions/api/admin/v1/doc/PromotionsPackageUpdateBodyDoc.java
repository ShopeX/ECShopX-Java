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
 * 仅 OpenAPI 文档；更新组合商品请求体（PUT /package/{packageId}，@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * 证据 PackagePromotionCreateService.update（@Transactional）：validatePackageName → validateUpdateActionRules(main_item) →
 * formatPackageParams → checkPackageRequest(update 序) → path id → 跨活动 guard → 重建关联。company_id 由 JWT 覆盖。
 * 价格均**元**（BigDecimal，2 位 HALF_UP 后 ×100 存分）。
 */
@Schema(name = "PromotionsPackageUpdateBody")
public class PromotionsPackageUpdateBodyDoc {

	@Schema(description = "组合名称（**必填**，trim 后 1-50 字符；Map/List/空白 → 422「请填写组合名称」；超长 → 422「组合名称不能超过50个字」）",
			example = "口罩套装(改)", requiredMode = Schema.RequiredMode.REQUIRED)
	public String package_name;

	@Schema(description = "主商品对象（**update 专属前置校验**：须对象且 item_id 正整数、item_price 非空白；否则 422「活动主商品必填」/「活动主商品价格必填」；"
			+ "**落库值取 main_items[0]，本键仅校验**）",
			example = "{\"item_id\":101,\"item_price\":\"99.00\"}", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object main_item;

	@Schema(description = "主商品行数组（**必填非空**否则 422「活动主商品必填」；每行 item_id 正整数 + item_price 元非空白（BigDecimal 格式化）；"
			+ "首行决定 goods_id/main_item_id/main_item_price；SKU 查无 → 422「主商品SKU不存在或无效」）",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public List<PromotionsPackageUpdateMainItemDoc> main_items;

	@Schema(description = "子商品行数组（**必填非空**否则 422「请添加活动商品」；每行 item_id 正整数 + new_price 元非空白；"
			+ "**不得含首个主商品 SKU**（422「组合商品不能包含主商品」）；SKU 查无 → 422「部分商品SKU不存在」；"
			+ "普通/跨境混组 → 422「普通商品与跨境商品不能组合」；special_type=drug → 422「处方药不能参加组合促销」；"
			+ "**去重货品数 >10 → 422「组合商品最多关联10个商品」**；default_item_id 可选（同 default 首行 is_show=true 并计总价））",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public List<PromotionsPackageUpdateChildItemDoc> items;

	@Schema(description = "适用会员等级（**必填非空数组或 JSON 数组字符串**；空/非法 → 422「请选择适用会员」；update 中非数组形先于 used_platform 校验；落库逗号串）",
			example = "[\"1\",\"2\"]", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object valid_grade;

	@Schema(description = "使用平台（**必填** 0 全场/1 PC/2 WAP/3 APP；缺失 → 422「使用平台必选」；非整数/越界 → 422「使用平台参数不正确」）",
			example = "0", requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = {"0", "1", "2", "3"})
	public Object used_platform;

	@Schema(description = "开始时间（**必填 Unix 秒正整数** ≤Integer.MAX；缺失/非法 → 422「活动时间必填」；start>end → 422「开始时间不能大于结束时间」；**不校验与 now 关系**）",
			example = "1765296000", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object start_time;

	@Schema(description = "结束时间（**必填 Unix 秒正整数**，校验同 start_time）",
			example = "1765555200", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object end_time;

	@Schema(description = "多语言语言标签（可选；非空优先于请求 locale；update 不落多语言表）", example = "zh-CN")
	public String country_code;

	@Schema(name = "PromotionsPackageUpdateMainItem", description = "主商品行")
	public static class PromotionsPackageUpdateMainItemDoc {

		@Schema(description = "主商品 SKU ID（正整数；非法 → 422「活动主商品必填」）", example = "101",
				requiredMode = Schema.RequiredMode.REQUIRED)
		public Object item_id;

		@Schema(description = "主商品价格（元，非空白 BigDecimal；非法 → 422「活动主商品价格必填」；×100 HALF_UP 存分）",
				example = "99.00", requiredMode = Schema.RequiredMode.REQUIRED)
		public Object item_price;
	}

	@Schema(name = "PromotionsPackageUpdateChildItem", description = "子商品行")
	public static class PromotionsPackageUpdateChildItemDoc {

		@Schema(description = "子商品 SKU ID（正整数；非法 → 422「商品SKU不能为空」）", example = "102",
				requiredMode = Schema.RequiredMode.REQUIRED)
		public Object item_id;

		@Schema(description = "组合价（元，非空白 BigDecimal；非法 → 422「请填写组合价」；×100 存分）",
				example = "99.00", requiredMode = Schema.RequiredMode.REQUIRED)
		public Object new_price;

		@Schema(description = "默认展示 SKU ID（可选正整数；缺省=item_id；同 default 仅首行 is_show=true 且计入 package_total_price）",
				example = "102")
		public Object default_item_id;
	}
}