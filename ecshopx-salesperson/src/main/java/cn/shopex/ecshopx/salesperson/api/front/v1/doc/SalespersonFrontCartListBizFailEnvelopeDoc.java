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
 * 仅 OpenAPI 文档；导购购物车列表**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案：**您的账号有误** —— session_salesperson_id 或 salesperson_id 宽松解析后 ≤0。
 *
 * <p>**本端点（非结算链路）不会抛「购物车为空」/「商品已失效」**：
 * 那两条只在 {@code isSubmit=true} 的结算链路出现；本端点对应情形返回空车形态
 * {@code {invalid_cart:[],valid_cart:[]}}。
 */
@Schema(
		name = "SalespersonFrontCartListBizFailEnvelope",
		description = "导购购物车列表业务失败信封（HTTP 200，data.status_code=422）")
public class SalespersonFrontCartListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontCartListBizFailDataDoc data;

	@Schema(name = "SalespersonFrontCartListBizFailData")
	public static class SalespersonFrontCartListBizFailDataDoc {

		@Schema(description = "错误文案，固定「您的账号有误」", example = "您的账号有误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}