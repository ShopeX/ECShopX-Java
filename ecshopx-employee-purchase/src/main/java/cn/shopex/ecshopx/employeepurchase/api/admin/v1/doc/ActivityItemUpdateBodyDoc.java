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
 * 仅 OpenAPI 文档；更新活动商品价格库存等请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ActivityController.updateActivityItems}（:539-552）→ {@code mergeInputLikeFlexibleResolver}（query + body，body 覆盖）→
 * {@code ActivityCreateService.updateActivityItems}（:666-750）：activity_id/item_id 必填；shelf_status 可选（0/1）；all 标志（与 shelf_status 同用时按 goods_id 整 SPU 更新）；
 * activity_price/activity_store/limit_fee/limit_num/sort 可选补丁（branchKeyTruthy 真值门控，parseIntForActivityItemPatch）；至少一个补丁否则 422「更新内容不能为空」。
 * company_id/JWT distributor_id 由 Operator JWT 注入（非请求字段）。双通道：同名 query 与 body 等价，body 优先。
 */
@Schema(
		name = "ActivityItemUpdateBody",
		description = "更新活动商品价格库存等请求体（activity_id、item_id 必填；至少一个补丁字段；query 与 body 同名键 body 优先）")
public class ActivityItemUpdateBodyDoc {

	@Schema(
			description = "活动 ID（必填；字符串或数字；缺失/空白/非数字 → 422「活动ID必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object activity_id;

	@Schema(
			description = "商品 SKU ID 列表（必填；数组或单值，元素 >0 有效；缺失/空 → 422「商品ID必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public List<Long> item_id;

	@Schema(description = "活动价（可选补丁，单位：分；数字或数字字符串，非数字 → 422「活动价格格式错误」）", example = "1000")
	public Integer activity_price;

	@Schema(description = "活动库存（可选补丁；数字或数字字符串，非数字 → 422「活动库存格式错误」）", example = "99")
	public Integer activity_store;

	@Schema(description = "每人限额（可选补丁，单位：分；非数字 → 422「每人限额格式错误」）", example = "0")
	public Integer limit_fee;

	@Schema(description = "每人限购数量（可选补丁；非数字 → 422「限购数量格式错误」）", example = "0")
	public Integer limit_num;

	@Schema(description = "排序值（可选补丁；非数字 → 422「排序格式错误」）", example = "0")
	public Integer sort;

	@Schema(description = "上下架状态（可选补丁；0 下架/1 上架；空白忽略；非数字 → 422「上下架状态格式错误」；非 0/1 → 422「上下架状态无效」）", example = "1")
	public Integer shelf_status;

	@Schema(
			description = "整 SPU 标志（可选；true/1/\"1\"/\"true\" 为真；**仅与 shelf_status 补丁同用时**按 goods_id 更新该 SPU 全部 SKU，否则按 item_id 更新；无匹配行 → 422「活动商品不存在」）",
			example = "0")
	public Object all;
}