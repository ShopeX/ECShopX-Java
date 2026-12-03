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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导出推广员业绩（static）参数失败信封（HTTP 仍 200）：
 * date_start / date_end 任一空白（query 与 body 均未提供非空白值）→ BadRequestException →
 * 方法级 DINGO_422 → {@code {"data":{message:"请选择【下载日期】开始结束时间",status_code:422}}}。
 */
@Schema(
		name = "PopularizeStaticExportEnqueueBizFailEnvelope",
		description = "日期范围缺失（HTTP 200，data.status_code=422）")
public class PopularizeStaticExportEnqueueBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeStaticExportEnqueueBizFailDataDoc data;

	@Schema(name = "PopularizeStaticExportEnqueueBizFailData")
	public static class PopularizeStaticExportEnqueueBizFailDataDoc {

		@Schema(description = "错误文案，固定「请选择【下载日期】开始结束时间」", example = "请选择【下载日期】开始结束时间")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}