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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导购员促销单**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案（结算链路专有，1978 列表链路不会抛前三条）：
 * <ul>
 *   <li>**您的账号有误** —— session_salesperson_id 或 salesperson_id ≤0</li>
 *   <li>**购物车为空** —— 无 is_checked=true 的购物车行</li>
 *   <li>**商品已失效** —— SKU 加载 total_count≤0 或 list 为空</li>
 *   <li>**购物车商品已失效或不存在** —— SKU 行无有效 item_id</li>
 *   <li>**{商品名}库存不足** —— 结算二次校验 store &lt; num（**动态前缀为商品名**）</li>
 *   <li>**未查询到更新数据** —— 促销单 upsert 后回读为空</li>
 *   <li>**促销单数据解析失败** —— promotion_items JSON 解析失败</li>
 * </ul>
 */
@Schema(
		name = "SalespersonFrontSalesPromotionBizFailEnvelope",
		description = "导购员促销单业务失败信封（HTTP 200，data.status_code=422）")
public class SalespersonFrontSalesPromotionBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontSalesPromotionBizFailDataDoc data;

	@Schema(name = "SalespersonFrontSalesPromotionBizFailData")
	public static class SalespersonFrontSalesPromotionBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举的可达分支）", example = "购物车为空")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}