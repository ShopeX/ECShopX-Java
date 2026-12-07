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
 * 仅 OpenAPI 文档；评论列表**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>唯一可证文案：**笔记id不能为空！** —— post_id 空白或解析 ≤0。
 *
 * <p>**本端点免登**：JWT 缺失/非法不报错（按匿名处理）；分页与 parent_comment_id 非法均回落缺省，不报错。
 */
@Schema(
		name = "WsugcFrontCommentListBizFailEnvelope",
		description = "评论列表业务失败信封（HTTP 200，data.status_code=422）")
public class WsugcFrontCommentListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WsugcFrontCommentListBizFailDataDoc data;

	@Schema(name = "WsugcFrontCommentListBizFailData")
	public static class WsugcFrontCommentListBizFailDataDoc {

		@Schema(description = "错误文案，固定「笔记id不能为空！」", example = "笔记id不能为空！")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
