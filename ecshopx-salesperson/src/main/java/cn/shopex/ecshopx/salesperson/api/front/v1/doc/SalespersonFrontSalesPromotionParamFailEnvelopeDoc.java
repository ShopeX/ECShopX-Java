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
 * 仅 OpenAPI 文档；导购员促销单**参数失败**信封（**HTTP 仍 200**，类级 {@code badRequest = DINGO_400}
 * → {@code {"data":{message,status_code:400}}}，无 errors）。
 *
 * <p>可证文案：
 * <ul>
 *   <li>**导购身份无效** —— 鉴权属性非 Map</li>
 *   <li>**企业信息有误** —— auth.company_id ≤0</li>
 *   <li>**商品 item_id 不能为空** / **商品 item_id 格式错误** —— 促销单 unique_key 计算时行内 item_id 缺失/非数字</li>
 *   <li>**促销单参数格式错误** —— 购物车行序列化 JSON 失败</li>
 * </ul>
 */
@Schema(
		name = "SalespersonFrontSalesPromotionParamFailEnvelope",
		description = "导购员促销单参数失败信封（HTTP 200，data.status_code=400）")
public class SalespersonFrontSalesPromotionParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontSalesPromotionParamFailDataDoc data;

	@Schema(name = "SalespersonFrontSalesPromotionParamFailData")
	public static class SalespersonFrontSalesPromotionParamFailDataDoc {

		@Schema(description = "错误文案（见类注释列举的可达分支）", example = "企业信息有误")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}