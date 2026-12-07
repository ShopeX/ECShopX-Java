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
 * 仅 OpenAPI 文档；供应商信息**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>唯一可证文案：**供应商ID错误**（**硬编码中文，不走 i18n**）——
 * supplier_id 缺省/空白 / 非纯数字（Long.parseLong 失败）/ ≤0。
 *
 * <p>**查无供应商不属于失败**：返回三键空串的成功信封。
 */
@Schema(
		name = "SupplierFrontSupplierInfoBizFailEnvelope",
		description = "供应商信息业务失败信封（HTTP 200，data.status_code=422）")
public class SupplierFrontSupplierInfoBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SupplierFrontSupplierInfoBizFailDataDoc data;

	@Schema(name = "SupplierFrontSupplierInfoBizFailData")
	public static class SupplierFrontSupplierInfoBizFailDataDoc {

		@Schema(description = "错误文案，固定「供应商ID错误」（硬编码中文）", example = "供应商ID错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
