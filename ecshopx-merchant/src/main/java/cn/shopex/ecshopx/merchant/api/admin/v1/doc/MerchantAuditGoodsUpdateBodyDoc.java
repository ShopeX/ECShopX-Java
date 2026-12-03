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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；修改审核商品状态请求体（{@code MerchantController.readAuditGoodsRaw}，仅读 audit_goods 1 键）。
 * 双通道：query/form 参数 audit_goods（取首值）与 application/json body 同名键等价，JSON body 覆盖（显式 null 也覆盖为 null）。
 * 校验（{@code MerchantAuditGoodsUpdateService.updateByMerchantId:33-50}）：**必填**——缺失/null/空白/非 true|false 标量 →
 * 422「审核商品状态必填」；JSON 布尔 true/false 或字符串 "true"/"false" 有效；JSON 数字/对象/数组 → String.valueOf 非 true|false → 422。
 * JSON 非对象 → 422「请求体须为JSON对象」；解析失败 → 422「请求体JSON格式错误」。
 */
@Schema(name = "MerchantAuditGoodsUpdateBody")
public class MerchantAuditGoodsUpdateBodyDoc {

	@Schema(
			description =
					"是否审核商品（**必填**）：布尔 true/false 或字符串 \"true\"/\"false\"；缺失/null/空白/其他值（含数字 1/0）→ 422「审核商品状态必填」",
			example = "true")
	public Object audit_goods;
}