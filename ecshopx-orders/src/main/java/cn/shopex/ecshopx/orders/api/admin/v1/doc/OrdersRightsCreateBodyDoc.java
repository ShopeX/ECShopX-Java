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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新增权益请求体（RightsController.createRights:236-263，merged=query/form+body，body 覆盖）。仅读 2 键：
 * mobile（trim；空白/\"0\" → **嵌入 412「请填写手机号」**；非会员 → 412「当前手机号不是会员」）；
 * itemids（parseItemIds:387-420——Number 单值 / List 逐元素 Long / 字符串单数字或 **JSON 数组串 \"[1,2]\"**；
 * **裸逗号串 \"1,2\" 返回空 → 412「请选择新增权益的商品」**；非法元素/JSON 解析失败 → 422「商品ID格式错误」；空 → 412）。
 * 应用（AdminManualRightsAddByItemPortImpl.addRightsByItemId）：商品查无 → 422「商品不存在」；
 * **item_type≠services 静默跳过（仍返回成功）**；consume_type=all → 单条权益（日期配置不完整 → 422「商品权益日期配置不完整」）；
 * every → 按标签逐条权益；其他 consume_type 静默跳过。
 */
@Schema(name = "OrdersRightsCreateBody")
public class OrdersRightsCreateBodyDoc {

	@Schema(description = "会员手机号（**必填**；trim 空白/\"0\" → 412「请填写手机号」；公司内非会员 → 412「当前手机号不是会员」）", example = "13800000000")
	public Object mobile;

	@Schema(
			description = "商品 ID 集合（**必填**；Number 单值 / JSON 数组 / JSON 数组字符串 \"[1,2]\" / 单数字字符串；"
					+ "**裸逗号串 \"1,2\" 视为空 → 412「请选择新增权益的商品」**；非法元素 → 422「商品ID格式错误」；"
					+ "仅 services 类型商品生效，其他类型静默跳过）",
			example = "[1,2]")
	public Object itemids;
}