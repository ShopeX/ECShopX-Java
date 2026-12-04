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
 * 仅 OpenAPI 文档；删除评论请求体（@FlexibleBody(required=false) Map；JSON CT：query 非空白先入、body 覆盖；form：query+body 合并后 **comment_id/comment_id[] 原始非空串去重覆盖**（多值 → 数组，单值 → 标量））。
 * comment_id：必填（null/空数组 → 422「comment_id参数不能为空」）；标量或数组；可解析 long 去重后**仅删除本租户拥有的行（他租户/不存在 id 静默跳过不报错）**；不可解析元素仅回显。
 * 副作用：删除评论多语言行 + DELETE comment 批量 + 操作日志（失败忽略）。
 */
@Schema(name = "WsugcCommentDeleteBody")
public class WsugcCommentDeleteBodyDoc {

	@Schema(description = "评论 id（标量或数组；仅本租户可解析 id 被删除，其余静默跳过/回显）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[101,102]")
	public Object comment_id;
}
