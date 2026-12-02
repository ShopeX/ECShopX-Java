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
 * 仅 OpenAPI 文档；修改备注请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code WechatFansController.wxremark}（:349-387）merged=query+body（body 覆盖）。读取 2 键：
 * open_id（必填；null/false/数字 0/空串/"0" → 嵌入 411「用户标识必填」）、
 * remark（可选；null → ""；**UTF-8 字节长度 >30 → 嵌入 411「备注长度必须小于30个字符!」**）。
 * 双通道：query 与 body 等价，body 覆盖。
 */
@Schema(name = "WechatFansRemarkBody", description = "修改备注请求体（open_id 必填；remark 可选 ≤30 UTF-8 字节）")
public class WechatFansRemarkBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "微信 open_id（必填；null/false/0/空串/\"0\" → 嵌入 411「用户标识必填」）",
			example = "oABC")
	public String open_id;

	@Schema(description = "备注（可选；null → \"\"；UTF-8 字节长度 >30 → 嵌入 411「备注长度必须小于30个字符!」）", example = "重点客户")
	public String remark;
}