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
 * 仅 OpenAPI 文档；删除笔记**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <ul>
 *   <li>**post_id参数不能为空** —— null/空串/空数组/空数组对象/非正整数/非数字</li>
 *   <li>**此笔记{post_id}不属于您，不能删除** —— 查得到的行中存在他人笔记（**运行时拼接 ID**）</li>
 * </ul>
 *
 * <p>另有「未登录不可以删除笔记」：抛 UnauthorizedException → **真实 401 固定英文文案**（原文案不出现）。
 */
@Schema(
		name = "WsugcFrontPostDeleteBizFailEnvelope",
		description = "删除笔记业务失败信封（HTTP 200，data.status_code=422）")
public class WsugcFrontPostDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WsugcFrontPostDeleteBizFailDataDoc data;

	@Schema(name = "WsugcFrontPostDeleteBizFailData")
	public static class WsugcFrontPostDeleteBizFailDataDoc {

		@Schema(
				description = "错误文案（**归属失败为运行时拼接「此笔记{id}不属于您，不能删除」**）",
				example = "post_id参数不能为空")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
