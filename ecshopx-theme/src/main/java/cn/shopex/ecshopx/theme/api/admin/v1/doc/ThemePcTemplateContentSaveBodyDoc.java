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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存 PC 模板内容请求体（@FlexibleBody 类型化 DTO PcTemplateContentSaveRequest，2 键均 String，未知键忽略）。
 * JSON 与表单/query 双通道；body 整体缺失 → 422「请求体不能为空」；JSON body 非法 JSON/字段类型不匹配 → 真实 400「请求体格式错误」。
 * config 为 **JSON 字符串**（非内嵌对象）：trim 后 readTree；根须为数组（元素仅 null/对象）或对象（含「{}」→ 视为空块列表）；其他 → 422「页面装修内容不合法」。
 * 块元素 id>0（整数或正整数字符串）→ UPDATE 既有行；否则 INSERT 新行并回填 id；null 槽位插入 {id}。旧行差集物理删除。
 */
@Schema(name = "ThemePcTemplateContentSaveBody")
public class ThemePcTemplateContentSaveBodyDoc {

	@Schema(description = "PC 模板ID（字符串必填；缺失/空白 → 422「缺少 theme_pc_template_id」；非整数 → 422「theme_pc_template_id 无效」；不存在/跨公司 → 422「页面不存在」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "201")
	public String theme_pc_template_id;

	@Schema(description = "装修内容 JSON 字符串（根数组：元素仅 null/对象，带 id 更新、无 id 新增；根对象 → 空块列表仅清孤儿行；缺失/空白/非法 → 422「页面装修内容不合法」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[{\"id\":3001,\"type\":\"W0002\",\"data\":[{\"item_id\":4001}]}]")
	public String config;
}
