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
 * 仅 OpenAPI 文档；绑定用户导购关系**业务失败**信封（**HTTP 仍 200**，方法级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}，无 errors）。
 *
 * <p>唯一可证文案：**未查询到更新数据** —— 目标绑定行存在但 UPDATE 影响行数为 0（事务回滚）。
 *
 * <p>**已有绑定关系不属失败**：返回 {@code data.success=false}。
 */
@Schema(
		name = "SalespersonFrontUserRelBindBizFailEnvelope",
		description = "绑定用户导购关系业务失败信封（HTTP 200，data.status_code=422）")
public class SalespersonFrontUserRelBindBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontUserRelBindBizFailEnvelopeDataDoc data;

	@Schema(name = "SalespersonFrontUserRelBindBizFailData")
	public static class SalespersonFrontUserRelBindBizFailEnvelopeDataDoc {

		@Schema(description = "错误文案，固定「未查询到更新数据」", example = "未查询到更新数据")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
