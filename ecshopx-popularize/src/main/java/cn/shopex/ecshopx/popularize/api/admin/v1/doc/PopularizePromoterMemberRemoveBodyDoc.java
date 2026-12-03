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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；调整会员上级关系请求体（PromoterController.updateMemberPromoterRemove，@FlexibleBody Map）。
 * **双通道：同名 query 非空白值优先于 body**。读取 user_id/new_user_id 两键。
 * user_id 均空白/非数字/<1 → 422「会员ID错误」；new_user_id 同规则 → 422「推广员ID错误」。
 */
@Schema(name = "PopularizePromoterMemberRemoveBody", description = "调整会员上级请求体（query 同名非空白值优先）")
public class PopularizePromoterMemberRemoveBodyDoc {

	@Schema(description = "被调整会员的用户 ID（query 空白时取 body；parseLong≥1，否则嵌入 422「会员ID错误」；须为非推广员且已有上级）", example = "3")
	public Object user_id;

	@Schema(description = "新上级推广员的会员用户 ID（query 空白时取 body；parseLong≥1，否则嵌入 422「推广员ID错误」；不能等于 user_id）", example = "2")
	public Object new_user_id;
}