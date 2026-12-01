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
 * 仅 OpenAPI 文档；商品关联标签请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsTagsController.tagsRelItem}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body）；company_id 经 readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）。
 * {@code ItemsTagsRelService.relateTags}（事务）：item_ids/tag_ids 多形态（数字 → 单值；逗号串 → 拆分，空白段跳过；集合/数组 → 元素；
 * 非数字段/非法元素 → 参数格式错误）；item_ids 空 → 请选择商品；tag_ids 非空且商品存在 → 活动冲突校验（失败 → 商品标签导致活动冲突/活动侧文案）。
 * 写入分支：双数组 → 逐商品差量同步（增缺失/删多余）；item_ids 单值（非数组须恰 1 个，否则 参数格式错误）→ 先删该商品全部关联再插 tag_ids；
 * item_ids 数组 + tag_ids 单值（非数组且 >1 → 参数格式错误；空 → 0 清空）→ 逐商品先删全部再插单标签。
 * 提交后派发 ItemTagEditEvent（{company_id}）。
 */
@Schema(
		name = "GoodsTagsRelItemBody",
		description = "商品关联标签请求体（item_ids 必填；tag_ids 可选，空清空；JSON 时同名 query 键被 body 覆盖）")
public class GoodsTagsRelItemBodyDoc {

	@Schema(
			description =
					"商品 ID 列表（必填；多形态：数字 → 单值；逗号串 → 拆分（空白段跳过）；数组 → 批量；null/空 → 包装 422「请选择商品」；"
							+ "非数字段/非法元素 → 包装 422「参数格式错误」；非数组形态须恰 1 个 ID，否则 参数格式错误）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[101,102]")
	public Object item_ids;

	@Schema(
			description =
					"标签 ID 列表（可选；多形态同 item_ids；缺省/空 → 清空关联（单值分支 tagId=0）；非数组形态至多 1 个 ID，否则 包装 422「参数格式错误」；"
							+ "非空且商品存在 → 活动冲突校验，失败 → 包装 422「商品标签导致活动冲突」或活动侧文案）",
			example = "[1,2]")
	public Object tag_ids;
}