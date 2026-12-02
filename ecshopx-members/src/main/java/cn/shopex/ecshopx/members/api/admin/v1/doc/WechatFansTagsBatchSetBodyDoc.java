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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；批量打标签请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code WechatFansTagsController.batchSetUserTags}（:676-725）merged=query+body（body 覆盖）。读取 2 键：
 * openIds（必填；逗号分隔 open_id 串；null/false/0/空串/"0"/拆分后空 → 嵌入 411「用户标识必填」）、
 * tagIds（可选；逗号分隔标签 ID；null/false/0/空串/"0" → 空列表〔单用户=清空标签〕；非数字元素 → 嵌入 411「标签参数格式错误」）。
 * **单 openId 且三元组（openId+company+appid 可空探测）无粉丝行 → 短路返回 {status:true}**（不校验 appid、不调微信）。
 * 双通道：query 与 body 等价，body 覆盖。
 */
@Schema(name = "WechatFansTagsBatchSetBody", description = "批量打标签请求体（openIds 必填；tagIds 可选逗号串）")
public class WechatFansTagsBatchSetBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "用户 open_id 串（必填；逗号分隔；null/false/0/空串/\"0\"/拆分后空 → 嵌入 411「用户标识必填」）",
			example = "oABC,oDEF")
	public String openIds;

	@Schema(description = "标签 ID 串（可选；逗号分隔；空 → 单用户清空标签；非数字元素 → 嵌入 411「标签参数格式错误」）", example = "100,101")
	public String tagIds;
}