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
 * 仅 OpenAPI 文档；微信标签更新请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code WechatFansTagsController.wxtagUpdate}（:334-370）merged=query+body（body 覆盖）。读取 2 键：
 * tag_id（必填；null/false/0/空串/"0" → 嵌入 411「标签Id必填」；**严格 Long.parseLong（无 trim）** 非数字 → 嵌入 400「标签Id格式不正确」）、
 * tag_name（必填；null/false/0/空串/"0" → 嵌入 411「用户标签名必填」；UTF-8 字节 >30 → 嵌入 411「标签名长度必须小于30个字符!」）。
 * 双通道：query 与 body 等价，body 覆盖。
 */
@Schema(name = "WechatFansTagsUpdateBody", description = "微信标签更新请求体（tag_id/tag_name 均必填）")
public class WechatFansTagsUpdateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "微信标签 ID（必填；null/false/0/空串/\"0\" → 嵌入 411「标签Id必填」；严格 parseLong 非数字 → 嵌入 400「标签Id格式不正确」）",
			example = "100")
	public Long tag_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "新标签名（必填；null/false/0/空串/\"0\" → 嵌入 411「用户标签名必填」；UTF-8 字节 >30 → 嵌入 411「标签名长度必须小于30个字符!」；同公司同 appid 重名 → 嵌入 500「标签名称已存在，请重新输入」）",
			example = "高价值")
	public String tag_name;
}