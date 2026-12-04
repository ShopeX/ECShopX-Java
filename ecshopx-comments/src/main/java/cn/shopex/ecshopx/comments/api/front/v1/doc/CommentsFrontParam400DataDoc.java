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
 * 仅 OpenAPI 文档；发表评论参数失败 data（BadRequestException → DINGO_400；HTTP 仍 200）。
 * 文案与嵌入码：content 必填（400）/ pics 参数无效（400）/ 无相关企业信息！（**嵌入 411，无 code 键**）/ 成为会员才能评论！（**嵌入 411，无 code 键**）。
 */
@Schema(name = "CommentsFrontParam400Data")
public class CommentsFrontParam400DataDoc {

	@Schema(description = "错误文案（四种固定）", example = "无相关企业信息！")
	public String message;

	@Schema(description = "嵌入状态码（400 或 **411**；HTTP 仍为 200；无 code 键——BadRequest 嵌入码仅写 status_code）", example = "411")
	public Integer status_code;
}
