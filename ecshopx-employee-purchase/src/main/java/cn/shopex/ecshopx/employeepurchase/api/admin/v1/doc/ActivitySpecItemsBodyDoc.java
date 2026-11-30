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
 * 仅 OpenAPI 文档；选择活动商品规格请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ActivityController.selectActivitySpecItems}（:655-668）→ {@code mergeInputLikeFlexibleResolver}（query + body，body 覆盖）→
 * {@code ActivityCreateService.selectActivitySpecItems}（:622-664）：activity_id（parseRequiredActivityPk）、goods_id（parseRequiredGoodsId）、item_id（branchKeyTruthy + normalizeItemIdList）均必填；
 * 删除该 goods 下未选中的 SKU 后调用 addActivityItems(activityStoreOverride=0) 写入选中 SKU。
 * company_id/JWT distributor_id 由 Operator JWT 注入（非请求字段）。双通道：同名 query 与 body 等价，body 优先。
 */
@Schema(
		name = "ActivitySpecItemsBody",
		description = "选择活动商品规格请求体（activity_id、goods_id、item_id 均必填；按 goods 重置选中 SKU 集合；query 与 body 同名键 body 优先）")
public class ActivitySpecItemsBodyDoc {

	@Schema(
			description = "活动 ID（必填；字符串或数字；缺失/空白/非数字 → 422「活动ID必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object activity_id;

	@Schema(
			description = "商品 SPU ID（必填；字符串或数字；缺失/空白/非数字 → 422「商品ID必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "50")
	public Object goods_id;

	@Schema(
			description = "选中的 SKU ID 列表（必填；数组或单值，元素 >0 有效；缺失/非真值 → 422「规格ID必填」；归一化后为空 → 422「请选择活动商品」）",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public List<Long> item_id;
}