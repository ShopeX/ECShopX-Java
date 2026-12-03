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
 * 仅 OpenAPI 文档；保存推广员身份请求体（PromoterIdentityController.savePromoteridentity，@FlexibleBody Map）。
 * **双通道：同名 query 非空白值优先于 body**（mergeWhitelistField）。读取 id/name/is_subordinates 三键。
 * name 均空白 → 422「推广员身份名称错误」。
 * 分支判定（PromoterIdentitySaveService.savePromoteridentity:78-98）：id 空白 **或 ≤0 → 新建**；
 * 非数字 → 422「id 格式错误」；>0 → 更新（查无 → 422「未查询到更新数据」；仅更新 name+updated，is_subordinates 不改）。
 * 新建：is_subordinates 空白→0；非整数 → 422「is_subordinates 格式错误」；整数值原样存储（不校验 0/1）；
 * 值==0 且公司尚无 is_default=1 且 is_subordinates=0 的行 → is_default=1（首个非一级身份自动默认）。
 */
@Schema(name = "PopularizePromoterIdentitySaveBody", description = "保存身份请求体（query 同名非空白值优先；id>0 更新，否则新建）")
public class PopularizePromoterIdentitySaveBodyDoc {

	@Schema(
			description = "推广员身份 ID（可选；query 空白时取 body；空白或 ≤0 → 新建分支；非数字 → 422「id 格式错误」；>0 → 更新分支）",
			example = "1")
	public Object id;

	@Schema(description = "身份名称（**必填非空白**，否则 422「推广员身份名称错误」；trim 后存储/更新）", example = "普通推广员")
	public Object name;

	@Schema(
			description =
					"是否可发展下级（仅新建分支读取；空白→0；非整数 → 422「is_subordinates 格式错误」；整数值原样存储；"
							+ "==0 且公司无默认非一级身份时该行自动 is_default=1；更新分支忽略本键）",
			example = "0")
	public Object is_subordinates;
}