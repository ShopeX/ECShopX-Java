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

package cn.shopex.ecshopx.wsugc.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；发表评论**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}；文案硬编码中文）。
 *
 * <ul>
 *   <li>**会员id不能为空！** —— claims 无有效 user_id/company_id（local profile 下可用 body user_id 兜底）</li>
 *   <li>**笔记id不能为空！** —— post_id 缺失/非正整数</li>
 *   <li>**评论内容不能为空！** —— content 非字符串或 UTF-8 字节数 &lt;1</li>
 *   <li>**评论内容不超过500个汉字！** —— UTF-8 字节数 &gt;15000</li>
 *   <li>**关联数据不存在** —— 笔记查无</li>
 *   <li>**回复的评论不存在** / **父评论不存在** —— 目标评论查无或不属于该笔记</li>
 * </ul>
 */
@Schema(
		name = "WsugcFrontCommentCreateBizFailEnvelope",
		description = "发表评论业务失败信封（HTTP 200，data.status_code=422）")
public class WsugcFrontCommentCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WsugcFrontCommentCreateBizFailDataDoc data;

	@Schema(name = "WsugcFrontCommentCreateBizFailData")
	public static class WsugcFrontCommentCreateBizFailDataDoc {

		@Schema(
				description = "错误文案",
				example = "笔记id不能为空！",
				allowableValues = {
					"会员id不能为空！", "笔记id不能为空！", "评论内容不能为空！",
					"评论内容不超过500个汉字！", "关联数据不存在", "回复的评论不存在", "父评论不存在"
				})
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
