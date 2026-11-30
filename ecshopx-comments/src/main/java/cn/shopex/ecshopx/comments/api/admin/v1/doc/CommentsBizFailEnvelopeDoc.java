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

package cn.shopex.ecshopx.comments.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；业务失败 Dingo 信封（HTTP 200），类注解 resource=DINGO / badRequest=DINGO_400：
 * ResourceException → data.status_code=422；BadRequestException → 400（嵌入码覆盖，如
 * 「无相关企业信息！」=411）；ForbiddenException → 403。
 */
@Schema(name = "CommentsBizFailEnvelope")
public class CommentsBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public CommentsBizFailDataDoc data;

	@Schema(name = "CommentsBizFailData")
	public static class CommentsBizFailDataDoc {

		@Schema(description = "错误文案（业务失败原因）", example = "评论内容必须大于5个汉字或15个字母！")
		public String message;

		@Schema(
				description = "业务状态码（HTTP 仍为 200）：400 参数错误 / 411 无相关企业信息 / 422 业务失败 / 403 未激活或越权",
				example = "422")
		public Integer status_code;
	}
}