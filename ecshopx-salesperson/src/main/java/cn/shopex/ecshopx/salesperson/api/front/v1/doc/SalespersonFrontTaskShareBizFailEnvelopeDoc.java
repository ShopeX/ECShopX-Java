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
 * 仅 OpenAPI 文档；完成导购分享任务**业务失败**信封（**HTTP 仍 200**，方法级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}，无 errors）。
 *
 * <p>唯一可证文案：**任务记录保存失败** —— upsert 任务记录或写分享日志抛异常
 * （事务回滚，afterCommit 通知不会派发）。
 *
 * <p>**无进行中任务不属失败**：返回 {@code data.status=false}。
 */
@Schema(
		name = "SalespersonFrontTaskShareBizFailEnvelope",
		description = "导购分享任务业务失败信封（HTTP 200，data.status_code=422）")
public class SalespersonFrontTaskShareBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontTaskShareBizFailEnvelopeDataDoc data;

	@Schema(name = "SalespersonFrontTaskShareBizFailData")
	public static class SalespersonFrontTaskShareBizFailEnvelopeDataDoc {

		@Schema(description = "错误文案，固定「任务记录保存失败」", example = "任务记录保存失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
