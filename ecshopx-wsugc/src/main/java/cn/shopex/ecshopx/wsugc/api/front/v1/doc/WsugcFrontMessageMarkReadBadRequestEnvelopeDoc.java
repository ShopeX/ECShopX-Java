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
 * 仅 OpenAPI 文档；设置已读**失败**信封（**HTTP 仍 200**，Dingo 形态）。
 *
 * <ul>
 *   <li>**只有会员才可以设置已读** —— claims 无有效 user_id（local 下可 body 兜底）；
 *       抛 UnauthorizedException 且未开 passMessage → **真实 HTTP 401 固定英文文案 + 401001**（原文案不出现）</li>
 *   <li>**消息类型type不能为空**（嵌入 **400**）—— type 缺失/trim 后空白</li>
 * </ul>
 *
 * <p>本 schema 描述嵌入 400 形态；401 形态见 WsugcFrontUnauthorized401Envelope。
 */
@Schema(
		name = "WsugcFrontMessageMarkReadBadRequestEnvelope",
		description = "设置已读参数错误信封（HTTP 200，data.status_code=400）")
public class WsugcFrontMessageMarkReadBadRequestEnvelopeDoc {

	@Schema(description = "错误详情")
	public WsugcFrontMessageMarkReadBadRequestDataDoc data;

	@Schema(name = "WsugcFrontMessageMarkReadBadRequestData")
	public static class WsugcFrontMessageMarkReadBadRequestDataDoc {

		@Schema(description = "错误文案，固定「消息类型type不能为空」", example = "消息类型type不能为空")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}
