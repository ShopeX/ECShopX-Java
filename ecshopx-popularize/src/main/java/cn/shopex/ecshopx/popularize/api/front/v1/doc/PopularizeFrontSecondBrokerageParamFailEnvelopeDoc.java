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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；B级业绩参数失败信封（**HTTP 仍 200**，类级 {@code @DingoResponse(resource = DINGO)}
 * → {@code dingoStyleError(msg, embedded ?? 422)} → {@code {"data":{message,status_code:422}}}，无 code/msg 键）。
 *
 * <p>可证文案（BrokerageController.getSecondBrokerageList 直接抛 ResourceException，**严格校验**）：
 * <ul>
 *   <li>分页参数错误 —— page 缺失/空白/非纯数字（正则 {@code ^[0-9]+$}）/解析失败/&lt;1</li>
 *   <li>每页最多查询50条数据 —— pageSize 同上，或 &lt;1 / &gt;50</li>
 *   <li>推广员的会员ID错误 —— promoter_user_id 缺失/空白/非纯数字/多位且前导 0/解析失败/&lt;1</li>
 * </ul>
 */
@Schema(
		name = "PopularizeFrontSecondBrokerageParamFailEnvelope",
		description = "B级业绩参数失败信封（HTTP 200，data.status_code=422）")
public class PopularizeFrontSecondBrokerageParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeFrontSecondBrokerageParamFailDataDoc data;

	@Schema(name = "PopularizeFrontSecondBrokerageParamFailData")
	public static class PopularizeFrontSecondBrokerageParamFailDataDoc {

		@Schema(
				description = "错误文案（分页参数错误 / 每页最多查询50条数据 / 推广员的会员ID错误）",
				example = "推广员的会员ID错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}