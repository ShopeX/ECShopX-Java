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
 * 仅 OpenAPI 文档；扫条形码加入购物车**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}，无 errors）。
 *
 * <p>可证文案：
 * <ul>
 *   <li>**商品找不到.** —— 条码查无商品，或按解析出的 item_id 查 items 无行</li>
 *   <li>**导购员信息有误** / **店铺信息有误** / **企业信息有误** / **购物车商品有误** —— 加购服务 requirePresent 校验</li>
 *   <li>**无效商品** —— 跨公司或门店商品行缺失且不匹配</li>
 *   <li>**库存不足** —— 校验库存 &lt; 1</li>
 *   <li>**未查询到更新数据** —— 更新时行丢失或影响行数 ≤0</li>
 * </ul>
 */
@Schema(
		name = "SalespersonFrontScancodeAddcartBizFailEnvelope",
		description = "扫码加购业务失败信封（HTTP 200，data.status_code=422）")
public class SalespersonFrontScancodeAddcartBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontScancodeAddcartBizFailEnvelopeDataDoc data;

	@Schema(name = "SalespersonFrontScancodeAddcartBizFailData")
	public static class SalespersonFrontScancodeAddcartBizFailEnvelopeDataDoc {

		@Schema(description = "错误文案（见类注释）", example = "商品找不到.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
