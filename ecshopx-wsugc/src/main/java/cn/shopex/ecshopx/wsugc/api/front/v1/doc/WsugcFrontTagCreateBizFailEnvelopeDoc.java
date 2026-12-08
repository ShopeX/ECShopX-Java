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
 * 仅 OpenAPI 文档；创建图片标签**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <ul>
 *   <li>**只有会员才可以发布图片标签** —— claims 无有效 user_id（local 下可 body 兜底）</li>
 *   <li>**标签名称不能为空** —— tag_name 缺失或 trim 后空白</li>
 *   <li>**同名标签已存在** —— **全表按 tag_name 计数（不带 company_id 条件）**</li>
 * </ul>
 */
@Schema(
		name = "WsugcFrontTagCreateBizFailEnvelope",
		description = "创建图片标签业务失败信封（HTTP 200，data.status_code=422）")
public class WsugcFrontTagCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WsugcFrontTagCreateBizFailDataDoc data;

	@Schema(name = "WsugcFrontTagCreateBizFailData")
	public static class WsugcFrontTagCreateBizFailDataDoc {

		@Schema(
				description = "错误文案",
				example = "标签名称不能为空",
				allowableValues = {"只有会员才可以发布图片标签", "标签名称不能为空", "同名标签已存在"})
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
