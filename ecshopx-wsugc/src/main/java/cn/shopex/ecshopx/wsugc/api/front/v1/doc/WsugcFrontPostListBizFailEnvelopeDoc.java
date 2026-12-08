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
 * 仅 OpenAPI 文档；笔记列表**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>唯一可证文案：**排序不合法** —— sort 非空白且不等于 "likes desc" / "created desc"。
 *
 * <p>其余入参非法均不报错：source 非数字 → 原样 SQL 比较；user_id 非数字 → 0；
 * is_draft 非数字 → 忽略；searchType 非 like/favorite → 不触发搜索覆盖。
 */
@Schema(
		name = "WsugcFrontPostListBizFailEnvelope",
		description = "笔记列表业务失败信封（HTTP 200，data.status_code=422）")
public class WsugcFrontPostListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WsugcFrontPostListBizFailDataDoc data;

	@Schema(name = "WsugcFrontPostListBizFailData")
	public static class WsugcFrontPostListBizFailDataDoc {

		@Schema(description = "错误文案，固定「排序不合法」", example = "排序不合法")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
