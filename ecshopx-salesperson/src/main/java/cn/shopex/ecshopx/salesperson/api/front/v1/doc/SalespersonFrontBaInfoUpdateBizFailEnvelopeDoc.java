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
 * 仅 OpenAPI 文档；更新导购敏感信息**业务失败**信封（**HTTP 仍 200**，方法级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案（服务内硬编码）：
 * <ul>
 *   <li>**没有要更新的信息** —— avatar/qrcode/mobile 三者 trim 后全为空白（含都不传）</li>
 *   <li>**未查询到更新数据** —— 按 salesperson_id 查无行，或更新后回读为空</li>
 * </ul>
 */
@Schema(
		name = "SalespersonFrontBaInfoUpdateBizFailEnvelope",
		description = "更新导购敏感信息业务失败信封（HTTP 200，data.status_code=422）")
public class SalespersonFrontBaInfoUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontBaInfoUpdateBizFailDataDoc data;

	@Schema(name = "SalespersonFrontBaInfoUpdateBizFailData")
	public static class SalespersonFrontBaInfoUpdateBizFailDataDoc {

		@Schema(description = "错误文案（没有要更新的信息 / 未查询到更新数据）", example = "没有要更新的信息")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}