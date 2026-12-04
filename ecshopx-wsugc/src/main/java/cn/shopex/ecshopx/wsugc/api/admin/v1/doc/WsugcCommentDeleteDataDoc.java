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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除评论成功 data（恒 2 键）。
 * comment_id：请求 token 原样回显数组（可解析 → Long，否则 trim 字符串；标量输入也回显单元素数组）；message 恒「删除成功」（他租户 id 跳过也成功）。
 */
@Schema(name = "WsugcCommentDeleteData")
public class WsugcCommentDeleteDataDoc {

	@Schema(description = "请求 token 回显数组（Long 或 trim 字符串）", example = "[101,102]")
	public java.util.List<Object> comment_id;

	@Schema(description = "结果文案，固定 删除成功", example = "删除成功")
	public String message;
}
