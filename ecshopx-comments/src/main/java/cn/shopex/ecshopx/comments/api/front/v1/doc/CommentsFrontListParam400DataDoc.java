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


package cn.shopex.ecshopx.comments.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；评论列表参数失败 data（BadRequestException → DINGO_400 嵌入 400；HTTP 仍 200）。
 * 文案：页码必须大于 0 / 页码格式无效（page_no 优先 pageNo）/ 每页条数必须大于 0 / 每页条数格式无效（pageSize；>0 裁剪上限 50）/ is_hide 参数无效（非 0/1/true/false）。
 */
@Schema(name = "CommentsFrontListParam400Data")
public class CommentsFrontListParam400DataDoc {

	@Schema(description = "错误文案（五种固定）", example = "页码格式无效")
	public String message;

	@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
	public Integer status_code;
}
