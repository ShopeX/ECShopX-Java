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
 * 仅 OpenAPI 文档；类目分润保存请求体（{@code @FlexibleBody Map} required；JSON body 或 form 双通道）。
 * 证据：{@code ItemsCategoryProfitSaveService.save}（@Transactional）：
 * profit_conf 须为 String（否则 BadRequest「profit_conf 必须为 JSON 字符串」，类级 DINGO_422 → 200+422）；
 * trim 空/解析失败/非对象 → Resource「导购分润配置错误」（200+422）；
 * 内层 profit_conf_profit/profit_conf_popularize_profit 必填（数字或数字串；缺失/null/空白/非法 → 「导购分润配置错误」）；
 * category_id null/非数字 → 0，≤0 → 「主类目id不存在」（200+422）。
 * 持久化：DELETE 旧配置 + INSERT items_category_profit（profit_type="1"，profit_conf 存 {profit,popularize_profit}）
 * + UPDATE 该类目商品 popularize 分润比例（popularize_profit/100，4 位小数）；insert≠1 → 「保存商品分类导购分润配置失败」。
 */
@Schema(
		name = "GoodsCategoryProfitSaveBody",
		description = "类目分润保存请求体（profit_conf JSON 字符串与 category_id 必填）")
public class GoodsCategoryProfitSaveBodyDoc {

	@Schema(
			description = "分润配置 **JSON 字符串**（必填；非字符串 → 嵌入 422「profit_conf 必须为 JSON 字符串」；"
					+ "空/非法/非对象 → 「导购分润配置错误」；内层须含 profit_conf_profit 与 profit_conf_popularize_profit，数字或数字串）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "{\"profit_conf_profit\":\"10\",\"profit_conf_popularize_profit\":\"5\"}")
	public String profit_conf;

	@Schema(
			description = "主类目 ID（必填；null/非数字按 0，≤0 → 嵌入 422「主类目id不存在」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object category_id;
}