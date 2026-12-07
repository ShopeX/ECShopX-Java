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
 * 仅 OpenAPI 文档；投诉详情**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>证据：服务层 catch 到查询异常时，**原样透传异常 message**；
 * message 为空则用固定文案 **查询失败**。
 *
 * <p>**查无记录不走本形态**（返回 {@code data:[]}）。
 */
@Schema(
		name = "SalespersonFrontComplaintsDetailBizFailEnvelope",
		description = "投诉详情业务失败信封（HTTP 200，data.status_code=422）")
public class SalespersonFrontComplaintsDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontComplaintsDetailBizFailDataDoc data;

	@Schema(name = "SalespersonFrontComplaintsDetailBizFailData")
	public static class SalespersonFrontComplaintsDetailBizFailDataDoc {

		@Schema(
				description = "错误文案（查询异常 message 原样透传；为空时固定「查询失败」）",
				example = "查询失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}