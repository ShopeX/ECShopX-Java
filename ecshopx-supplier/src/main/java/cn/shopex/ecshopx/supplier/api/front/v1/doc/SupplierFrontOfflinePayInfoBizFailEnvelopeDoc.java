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

package cn.shopex.ecshopx.supplier.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；supplier front 线下支付信息**业务失败**信封（**HTTP 仍 200**，类级
 * {@code resource = DINGO} → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案两条：
 * <ul>
 *   <li>**订单号不能为空** —— order_id 缺省/空白</li>
 *   <li>**订单不存在或无权操作** —— order_id 非纯数字（Long.parseLong 失败），
 *       或按 (company_id, user_id, order_id) 查订单行为空</li>
 * </ul>
 */
@Schema(
		name = "SupplierFrontOfflinePayInfoBizFailEnvelope",
		description = "线下支付信息业务失败信封（HTTP 200，data.status_code=422）")
public class SupplierFrontOfflinePayInfoBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SupplierFrontOfflinePayInfoBizFailDataDoc data;

	@Schema(name = "SupplierFrontOfflinePayInfoBizFailData")
	public static class SupplierFrontOfflinePayInfoBizFailDataDoc {

		@Schema(
				description = "错误文案（订单号不能为空 / 订单不存在或无权操作）",
				example = "订单不存在或无权操作",
				allowableValues = {"订单号不能为空", "订单不存在或无权操作"})
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
