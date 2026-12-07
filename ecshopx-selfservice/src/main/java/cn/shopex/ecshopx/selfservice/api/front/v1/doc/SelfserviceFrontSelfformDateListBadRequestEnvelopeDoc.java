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
 * 仅 OpenAPI 文档；自助表单日期列表**参数错误**信封（**HTTP 仍 200**，类级
 * {@code badRequest = DINGO_400} → {@code {"data":{message,status_code:400}}}，**无 code 键**）。
 *
 * <p>可证文案仅两条：**page 格式不正确** / **pageSize 格式不正确**
 * （{@code Integer.parseInt(trim)} 失败即抛；page ≤0 归 1、pageSize ≤0 表示不分页，均不报错）。
 */
@Schema(
		name = "SelfserviceFrontSelfformDateListBadRequestEnvelope",
		description = "分页参数错误信封（HTTP 200，data.status_code=400）")
public class SelfserviceFrontSelfformDateListBadRequestEnvelopeDoc {

	@Schema(description = "错误详情")
	public SelfserviceFrontSelfformDateListBadRequestDataDoc data;

	@Schema(name = "SelfserviceFrontSelfformDateListBadRequestData")
	public static class SelfserviceFrontSelfformDateListBadRequestDataDoc {

		@Schema(
				description = "错误文案（page 格式不正确 / pageSize 格式不正确）",
				example = "page 格式不正确",
				allowableValues = {"page 格式不正确", "pageSize 格式不正确"})
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}