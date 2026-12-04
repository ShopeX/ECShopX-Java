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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；通知模板保存请求体（@FlexibleBody(required=false) Map；仅 body 5 键白名单，containsKey 保留否则 null）。
 * **双分支**：title 非 null → 全量保存（title/description 须 String trim 后 4-12 字符；disabled/emphasis_first_item 必填非 null，值 String 化 trim=="true" 才 true；content 非 null 时须合法 JSON 串或 Map/List）；
 * title null/缺席 → **部分更新（仅 disabled 生效**，须已有行否则 422「未查询到更新数据」；其余键被忽略）。
 * templateId 枚举外 → 422「没有该通知模版类型」。
 */
@Schema(name = "WorkWechatMsgTemplateSaveBody")
public class WorkWechatMsgTemplateSaveBodyDoc {

	@Schema(description = "模板标题（非 null 走全量保存；String 4-12 字符；null/缺席走部分更新）", example = "待发货通知")
	public Object title;

	@Schema(description = "模板内容描述（全量分支必填；String 4-12 字符）", example = "您有新的待发货订单")
	public Object description;

	@Schema(description = "通知主体（全量分支可选；JSON 字符串或 Map/List；null 不写 content 列）", example = "[{\"keyname\":\"订单编号\",\"value\":\"202612040001\"}]")
	public Object content;

	@Schema(description = "是否放大第一项（全量分支必填非 null；字符串 true 才 true）", example = "false")
	public Object emphasis_first_item;

	@Schema(description = "是否关闭（全量分支必填非 null；部分更新唯一生效键；字符串 true 才 true）", example = "false")
	public Object disabled;
}
