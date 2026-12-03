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
 * 仅 OpenAPI 文档；调整推广员上下级关系请求体（PromoterController.updatePromoterRemove，@FlexibleBody Map）。
 * **双通道：同名 query 非空白值优先于 body**。读取 user_id/new_user_id 两键。
 * user_id 均空白或 ≤0 → 422「参数错误」；**非数字 → 422「当前不是推广员-」**（parseRequiredUserIdForPromoterRemove）。
 * new_user_id 可选：空白 → 0（**顶级化**）；非数字或 <0 → 422「参数错误」；0 也走顶级化。
 */
@Schema(name = "PopularizePromoterRemoveBody", description = "调整上下级请求体（query 同名非空白值优先；new_user_id 缺省顶级化）")
public class PopularizePromoterRemoveBodyDoc {

	@Schema(description = "被调整推广员的会员用户 ID（query 空白时取 body；空白/≤0 → 422「参数错误」；非数字 → 422「当前不是推广员-」）", example = "2")
	public Object user_id;

	@Schema(
			description = "新上级的会员用户 ID（可选；空白或 0 → 顶级化：pid/pmobile/pname 置 null；非数字或 <0 → 422「参数错误」；>0 → 换绑上级）",
			example = "1")
	public Object new_user_id;
}