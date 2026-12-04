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
 * 仅 OpenAPI 文档；发表评论业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200；ResourceException）。
 * 文案：评论内容必须大于5个汉字或15个字母！（UTF-8 <15 字节）/ 评论内容不超过500个汉字！（>15000 字节）/ 最多添加三张评论图片！
 */
@Schema(name = "CommentsFrontCreateBizFailData")
public class CommentsFrontCreateBizFailDataDoc {

	@Schema(description = "错误文案（三种固定）", example = "评论内容必须大于5个汉字或15个字母！")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
