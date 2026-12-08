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
 * 仅 OpenAPI 文档；分享笔记**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <ul>
 *   <li>**只有会员才可以分享笔记** —— claims 无有效 user_id（local 下可 body 兜底）</li>
 *   <li>**post_id参数不能为空** —— 键缺失或解析 ≤0</li>
 *   <li>**未查询到更新数据** —— UPDATE post.share_nums 影响 0 行（含笔记不存在）</li>
 * </ul>
 */
@Schema(
		name = "WsugcFrontPostShareBizFailEnvelope",
		description = "分享笔记业务失败信封（HTTP 200，data.status_code=422）")
public class WsugcFrontPostShareBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WsugcFrontPostShareBizFailDataDoc data;

	@Schema(name = "WsugcFrontPostShareBizFailData")
	public static class WsugcFrontPostShareBizFailDataDoc {

		@Schema(
				description = "错误文案",
				example = "post_id参数不能为空",
				allowableValues = {"只有会员才可以分享笔记", "post_id参数不能为空", "未查询到更新数据"})
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
