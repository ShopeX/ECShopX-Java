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
 * 仅 OpenAPI 文档；删除推广员身份请求体（PromoterIdentityController.deletePromoteridentity:129，@FlexibleBody Map）。
 * **双通道：query id 非空白优先于 body id**（mergeWhitelistField）。仅读取 id 一键。
 * id 均空白/非数字/<1 → 嵌入 422「ID错误」。
 */
@Schema(name = "PopularizePromoterIdentityDeleteBody", description = "删除身份请求体（query id 非空白值优先）")
public class PopularizePromoterIdentityDeleteBodyDoc {

	@Schema(description = "推广员身份 ID（query 空白时取 body；parseLong≥1，否则嵌入 422「ID错误」）", example = "1")
	public Object id;
}