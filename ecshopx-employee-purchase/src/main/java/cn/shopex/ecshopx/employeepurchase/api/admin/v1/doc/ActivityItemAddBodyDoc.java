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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；添加活动商品请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ActivityController.addActivityItems}（:380-393）→ {@code mergeInputLikeFlexibleResolver}（query + body，body 覆盖）→
 * {@code ActivityCreateService.addActivityItems}（:491-620）：activity_id 必填（parseRequiredActivityPk）；
 * 三个互不互斥的添加分支 item_id / main_cat_id / cat_id（branchKeyTruthy 真值门控 + normalize*IdList）；distributor_id 宽松解析（仅 standard+distributor 生效）。
 * company_id/operator_type/JWT distributor_id 由 Operator JWT 注入（非请求字段）。双通道：同名 query 与 body 等价，body 优先。
 */
@Schema(
		name = "ActivityItemAddBody",
		description = "添加活动商品请求体（activity_id 必填；item_id/main_cat_id/cat_id 三分支可任选/组合；query 与 body 同名键 body 优先）")
public class ActivityItemAddBodyDoc {

	@Schema(
			description = "活动 ID（必填；字符串或数字；缺失/空白/非数字 → 422「活动ID必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object activity_id;

	@Schema(description = "直接添加的 SKU ID 列表（可选分支；数组或单值，元素 >0 有效；非空时按 item_id 批量写入；商品不属当前公司 → 422「请选择活动商品」）")
	public List<Long> item_id;

	@Schema(description = "主分类 ID 列表（可选分支；展开为 item_category 键后分页扫描商品批量写入；非空真值生效）")
	public List<Long> main_cat_id;

	@Schema(description = "销售分类 ID 列表（可选分支；两级展开 → items_rel_cats → 默认 SKU 批量写入；非空真值生效）")
	public List<Long> cat_id;

	@Schema(
			description = "分销商 ID（可选，宽松解析；仅 productModel=standard 且 JWT operator_type=distributor 且 >0 时生效，限制只添加该分销商可见商品）",
			example = "0")
	public Object distributor_id;
}