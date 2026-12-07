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
 * 仅 OpenAPI 文档；发布/编辑笔记**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <ul>
 *   <li>**只有会员才可以发布笔记** —— claims 无有效 user_id（**本端点无 local 兜底**）</li>
 *   <li>**封面图不能为空** / **images参数不能为空** / **image_path参数不能为空** —— 非草稿时的必填校验</li>
 *   <li>**笔记不存在** —— post_id 查无</li>
 *   <li>**非法操作：不能编辑别人的笔记** —— post_id 属于他人</li>
 *   <li>**未查询到更新数据** —— UPDATE 影响 0 行 / trace 回写影响 0 行 / 回读为空</li>
 *   <li>**参数格式无效** —— 图片送审 trace 序列化失败</li>
 * </ul>
 */
@Schema(
		name = "WsugcFrontPostCreateBizFailEnvelope",
		description = "发布/编辑笔记业务失败信封（HTTP 200，data.status_code=422）")
public class WsugcFrontPostCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WsugcFrontPostCreateBizFailDataDoc data;

	@Schema(name = "WsugcFrontPostCreateBizFailData")
	public static class WsugcFrontPostCreateBizFailDataDoc {

		@Schema(
				description = "错误文案",
				example = "封面图不能为空",
				allowableValues = {
					"只有会员才可以发布笔记", "封面图不能为空", "images参数不能为空", "image_path参数不能为空",
					"笔记不存在", "非法操作：不能编辑别人的笔记", "未查询到更新数据", "参数格式无效"
				})
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
