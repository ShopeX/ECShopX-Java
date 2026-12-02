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
import java.util.List;

/**
 * 仅 OpenAPI 文档；会员群发短信请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SmsController.smsSends}（:53-76）+ {@code AdminMemberSmsSendService.smsSends}（:48-113）
 * merged=query+body（body 覆盖）。仅读取 2 键：
 * mobile **必填非空数组**（缺失/null/字符串/字符串数组/非 List/逐元素 trim 后为空 → 422「mobile 必须为非空数组」；
 * 元素经 String.valueOf(o).trim() 转字符串，空串丢弃）；sms_content 可选（null/空白 → null，入库 null，响应回显空串）。
 * company_id 由 JWT 注入（缺失/非数字/≤0 → 401 包装）。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MembersSmsSendBody",
		description = "会员群发短信请求体（mobile 必填非空字符串数组；sms_content 可选）")
public class MembersSmsSendBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "收信手机号数组（必填；须非空数组，元素转字符串并 trim，空串丢弃；非法 → 422「mobile 必须为非空数组」）",
			example = "[\"13800138000\",\"13900139000\"]")
	public List<String> mobile;

	@Schema(description = "短信内容（可选；null/空白 → 不写入，响应回显空串）", example = "您好，这是一条群发短信")
	public String sms_content;
}