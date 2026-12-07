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

package cn.shopex.ecshopx.selfservice.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；自助表单分析**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>唯一可证文案：**只能获取10天以内的统计数据** —— days 解析结果 &gt;10
 * （**负数不报错**，落到 limit=0；claims 无 user_id 时先返回空结果，不触发本校验）。
 */
@Schema(
		name = "SelfserviceFrontSelfformStatisticalAnalysisBizFailEnvelope",
		description = "自助表单分析业务失败信封（HTTP 200，data.status_code=422）")
public class SelfserviceFrontSelfformStatisticalAnalysisBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SelfserviceFrontSelfformStatisticalAnalysisBizFailDataDoc data;

	@Schema(name = "SelfserviceFrontSelfformStatisticalAnalysisBizFailData")
	public static class SelfserviceFrontSelfformStatisticalAnalysisBizFailDataDoc {

		@Schema(description = "错误文案，固定「只能获取10天以内的统计数据」", example = "只能获取10天以内的统计数据")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}