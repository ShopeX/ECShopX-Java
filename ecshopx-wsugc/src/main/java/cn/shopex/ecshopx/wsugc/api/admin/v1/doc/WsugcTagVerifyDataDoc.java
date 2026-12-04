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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；审核标签成功 data（恒 5 键）。
 * tag_id 回显形态：**数组输入 → 规范化 Long 数组；标量输入 → 单个 Long**；**status=请求原值回显（字符串输入回显字符串，非 int）**；refuse_reason 原值（缺席 null）；manual_refuse_reason 落库值；message 恒「审核成功」。
 */
@Schema(name = "WsugcTagVerifyData")
public class WsugcTagVerifyDataDoc {

	@Schema(description = "标签 id 回显（数组 → Long 数组；标量 → Long）", example = "[1,2]")
	public Object tag_id;

	@Schema(description = "请求 status 原值回显（可为字符串）", example = "1")
	public Object status;

	@Schema(description = "请求 refuse_reason 原值（缺席 → null）", example = "包含违规内容", nullable = true)
	public Object refuse_reason;

	@Schema(description = "落库拒绝原因（null → 空串）", example = "包含违规内容")
	public String manual_refuse_reason;

	@Schema(description = "结果文案，固定 审核成功", example = "审核成功")
	public String message;
}
