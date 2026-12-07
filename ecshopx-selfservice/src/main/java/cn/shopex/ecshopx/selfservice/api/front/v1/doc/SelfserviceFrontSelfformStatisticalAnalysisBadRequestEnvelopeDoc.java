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
 * 仅 OpenAPI 文档；自助表单分析**参数错误**信封（**HTTP 仍 200**，类级
 * {@code badRequest = DINGO_400} → {@code {"data":{message,status_code:400}}}，**无 code 键**）。
 *
 * <p>可证文案三条：
 * <ul>
 *   <li>**days 格式不正确** —— 非空白且非 "0" 的值无法 Integer.parseInt</li>
 *   <li>**timeChoosed 格式不正确** —— 非空白、非字面 "undefined" 的值长度≠8 / 非整数 / 非合法 yyyyMMdd</li>
 *   <li>**shop_id 格式不正确** —— 非空白值无法 Long.parseLong（"0" 合法，表示不筛门店）</li>
 * </ul>
 */
@Schema(
		name = "SelfserviceFrontSelfformStatisticalAnalysisBadRequestEnvelope",
		description = "自助表单分析参数错误信封（HTTP 200，data.status_code=400）")
public class SelfserviceFrontSelfformStatisticalAnalysisBadRequestEnvelopeDoc {

	@Schema(description = "错误详情")
	public SelfserviceFrontSelfformStatisticalAnalysisBadRequestDataDoc data;

	@Schema(name = "SelfserviceFrontSelfformStatisticalAnalysisBadRequestData")
	public static class SelfserviceFrontSelfformStatisticalAnalysisBadRequestDataDoc {

		@Schema(
				description = "错误文案（days / timeChoosed / shop_id 格式不正确）",
				example = "days 格式不正确",
				allowableValues = {"days 格式不正确", "timeChoosed 格式不正确", "shop_id 格式不正确"})
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}