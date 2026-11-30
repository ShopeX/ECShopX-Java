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

package cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新增模板请求体（{@code TemplateController.addTemplate} 消费的 6 键，全部必填）。
 * Content-Type 含 application/json 时 query/form 与 body 合并（body 优先）；否则仅取 body。
 */
@Schema(name = "AliyunsmsTemplateAddBody", description = "新增模板入参（6 键全必填）")
public class AliyunsmsTemplateAddBodyDoc {

	@Schema(
			description = "模板名称（必填非空白「模板名称必填」；trim 后码点数 1~30，否则「模板名称有效长度1-30个字符」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "注册验证码模板")
	public String template_name;

	@Schema(
			description = "模板类型（必填整数 0~2：0 验证码 / 1 短信通知 / 2 推广短信；缺失/null/布尔/小数/科学计数法/越界报「模板类型有误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object template_type;

	@Schema(
			description = "模板内容（必填非空白「模板内容必填」；码点数 1~500「模板内容有效长度1-500个字符」；${变量} 占位须匹配场景变量表：推广场景禁变量「推广类模板不能包含变量」、重复「变量不能重复」、未定义「${xx} 无效变量」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "验证码：${code}，30分钟内有效，如非本人操作请忽略！")
	public String template_content;

	@Schema(
			description = "申请说明（必填非空白「申请说明必填」；trim 后码点数 1~100，否则「申请说明有效长度1-100个字符」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "用于会员注册验证码短信")
	public String remark;

	@Schema(
			description = "短信场景 id（必填整数 ≥1：缺失/空「短信场景必填」、<1「场景id必须是大于等于1的整数」；场景查无时跳过变量校验）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object scene_id;

	@Schema(
			description = "关联签名名称（必填非空白，否则「关联签名必填」；随云端申请提交）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "示例签名")
	public String related_sign_name;
}