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
 * 仅 OpenAPI 文档；微信标签创建请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code WechatFansTagsController.wxtagCreate}（:103-138）merged=query+body（body 覆盖）。仅读取 1 键：
 * tag_name（必填；null/false/数字 0/空串/"0" → 嵌入 411「用户标签必填」；**UTF-8 字节长度 >30 → 嵌入 411「标签名长度必须小于30个字符!」**）。
 * 双通道：query 与 body 等价，body 覆盖。
 */
@Schema(name = "WechatFansTagsCreateBody", description = "微信标签创建请求体（仅 tag_name 键，必填 ≤30 UTF-8 字节）")
public class WechatFansTagsCreateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "标签名（必填；null/false/0/空串/\"0\" → 嵌入 411「用户标签必填」；UTF-8 字节 >30 → 嵌入 411「标签名长度必须小于30个字符!」；同公司同 appid 重复 → 422「标签名不能重复！」）",
			example = "高价值")
	public String tag_name;
}