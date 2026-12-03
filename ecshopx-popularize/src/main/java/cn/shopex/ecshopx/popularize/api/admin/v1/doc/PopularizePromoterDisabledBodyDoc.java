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
 * 仅 OpenAPI 文档；禁用/激活推广员请求体（PromoterController.updatePromoterDisabled:1049，@FlexibleBody Map）。
 * **双通道：同名 query 非空白值优先于 body**。仅读取 user_id/active 两键。
 * user_id：query 与 body 均空白 → 嵌入 422「参数错误」（PromoterDisabledService:42-53 parseLong>0）。
 * active：query 与 body 均缺失 → 默认 "true"（激活）；trim 严格 =="true" → disabled=0，其余任意值 → disabled=1。
 */
@Schema(name = "PopularizePromoterDisabledBody", description = "禁用/激活请求体（query 同名非空白值优先）")
public class PopularizePromoterDisabledBodyDoc {

	@Schema(description = "会员用户 ID（query 空白时取 body；parseLong>0，否则嵌入 422「参数错误」）", example = "2")
	public Object user_id;

	@Schema(
			description = "激活开关（query 空白时取 body；均缺失默认 \"true\"；trim 严格 ==\"true\" → 激活 disabled=0，其余值 → 禁用 disabled=1）",
			example = "false")
	public Object active;
}