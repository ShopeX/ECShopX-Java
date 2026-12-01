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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；同步药品请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsController.syncMedicine}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body）；company_id 经 JWT readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）。
 * {@code parseRequiredGoodsIdList}：goods_id 必填，多形态（数字 → 单值；逗号串 → 拆分，空白段跳过；Collection/对象数组 → 全部）；
 * null/空白串/空集合/空数组/解析空 → 请选择要同步的商品；非数字段/元素/其他类型 → goods_id 格式错误。
 * {@code ItemsMedicineService.syncMedicine}：listByGoodsIds（**不按公司过滤**）空 → 商品不存在；
 * 逐行 is_medicine=1 / 药品数据存在 / audit_status≠2 守卫，派发提交审核事件，批量置 audit_status=1。
 */
@Schema(
		name = "GoodsMedicineSyncBody",
		description = "同步药品请求体（goods_id 必填；JSON 时同名 query 键被 body 覆盖）")
public class GoodsMedicineSyncBodyDoc {

	@Schema(
			description =
					"产品 SPU ID（必填；多形态：数字 → 单值；逗号串 → 拆分（空白段跳过）；数组 → 批量；"
							+ "null/空白串/空数组/解析空 → 包装 422「请选择要同步的商品」；非数字段/元素/其他类型 → 包装 422「goods_id 格式错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[11,12]")
	public Object goods_id;
}