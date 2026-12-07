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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；广告列表**参数错误**信封（**HTTP 仍 200**，类级 {@code badRequest = DINGO_400}
 * → {@code {"data":{message,status_code:400}}}，**无 code 键**；文案为硬编码英文）。
 *
 * <p>可证文案三条：
 * <ul>
 *   <li>**The regionauth id must be an integer.** —— regionauth_id 非整数</li>
 *   <li>**The regionauth id must be non-negative.** —— regionauth_id 为负数</li>
 *   <li>**The distributor id must be an integer.** —— distributor_id 非整数（空白/≤0 合法，表示不筛门店）</li>
 * </ul>
 *
 * <p>另有会员标签服务返回非数字 tag_id 时的 "The tag id must be an integer."（脏数据分支）。
 */
@Schema(
		name = "ThemeFrontAdListBadRequestEnvelope",
		description = "广告列表参数错误信封（HTTP 200，data.status_code=400）")
public class ThemeFrontAdListBadRequestEnvelopeDoc {

	@Schema(description = "错误详情")
	public ThemeFrontAdListBadRequestDataDoc data;

	@Schema(name = "ThemeFrontAdListBadRequestData")
	public static class ThemeFrontAdListBadRequestDataDoc {

		@Schema(
				description = "错误文案（硬编码英文）",
				example = "The regionauth id must be an integer.",
				allowableValues = {
					"The regionauth id must be an integer.",
					"The regionauth id must be non-negative.",
					"The distributor id must be an integer.",
					"The tag id must be an integer."
				})
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}
