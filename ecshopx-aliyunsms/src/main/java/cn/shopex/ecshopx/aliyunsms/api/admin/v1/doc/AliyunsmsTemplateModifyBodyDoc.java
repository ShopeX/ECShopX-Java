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
 * 仅 OpenAPI 文档；修改模板请求体（{@code TemplateController.modifyTemplate} 消费的 7 键）。
 * Content-Type 含 application/json 时 query/form 与 body 合并（body 优先）；否则仅取 body。
 * 审核中（status=0）不可修改；须已同步 template_code；修改后重置审核中。
 */
@Schema(name = "AliyunsmsTemplateModifyBody", description = "修改模板入参（7 键；6 键同新增 + id）")
public class AliyunsmsTemplateModifyBodyDoc {

	@Schema(
			description = "模板 id（必填整数；缺失/非法报「id必填」；本公司查无报「未查询到模板」；status=0 报「审核中的模板不可修改」；template_code 空报「当前模板code未同步」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object id;

	@Schema(
			description = "模板名称（必填非空白「模板名称必填」；trim 后码点数 1~30，否则「模板名称有效长度1-30个字符」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "注册验证码模板")
	public String template_name;

	@Schema(
			description = "模板类型（必填整数 0~2：0 验证码 / 1 短信通知 / 2 推广短信；非法报「模板类型有误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object template_type;

	@Schema(
			description = "模板内容（必填非空白；码点数 1~500；${变量} 校验同新增：推广场景禁变量/重复/未定义报错）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "验证码：${code}，30分钟内有效，如非本人操作请忽略！")
	public String template_content;

	@Schema(
			description = "申请说明（必填非空白；trim 后码点数 1~100，否则「申请说明有效长度1-100个字符」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "用于会员注册验证码短信")
	public String remark;

	@Schema(
			description = "短信场景 id（必填整数 ≥1：缺失/空「短信场景必填」、<1「场景id必须是大于等于1的整数」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object scene_id;

	@Schema(
			description = "关联签名名称（必填非空白，否则「关联签名必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "示例签名")
	public String related_sign_name;
}