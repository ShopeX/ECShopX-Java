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
 * 仅 OpenAPI 文档；修改签名请求体（{@code SignController.modifySign} 消费的 8 键）。
 * Content-Type 含 application/json 时 query/form 与 body 合并（body 优先）；否则仅取 body。
 * 仅审核失败（status=2）的签名可修改；sign_name 键必填但不更新名称（云端沿用原名称）。
 */
@Schema(name = "AliyunsmsSignModifyBody", description = "修改签名入参（8 键；仅 status=2 审核失败签名可改）")
public class AliyunsmsSignModifyBodyDoc {

	@Schema(
			description =
					"签名 id（truthy 判定：null/0/\"0\"/空串/false 为假。真值时按 id+本公司+status=2 定位；"
							+ "假值时先做重名检查再按 id 数字化（非法归 0）定位。查无报「未审核通过的签名才能修改」"
							+ "——文案与条件相反，实际仅审核失败可改，按代码原样）",
			example = "1")
	public Object id;

	@Schema(
			description =
					"签名名称（**键必填**：缺失/null/空白报「缺少必填字段: sign_name」；"
							+ "但不更新库内名称，云端修改沿用原名；id 假值时以本值做本公司重名检查，命中报「签名不能重复」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "示例签名")
	public String sign_name;

	@Schema(
			description = "签名来源（必填整数 0~5；缺失/null/布尔/小数/科学计数法字符串/越界均报「签名来源有误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object sign_source;

	@Schema(
			description = "申请说明（必填非空白「申请说明必填」；trim 后码点数 ≤200，否则「申请说明长度不超过200个字符」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "用于会员注册验证码短信")
	public String remark;

	@Schema(
			description = "签名用途（必填；仅接受字符串 \"true\"/\"false\"，否则「签名用途必填」；true=他用/false=自用）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "false")
	public String third_party;

	@Schema(description = "资质 ID（必填非空白，否则「资质ID必填」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public String qualification_id;

	@Schema(description = "资质证明文件路径（可选；trim 后空串视为未填不更新）", example = "")
	public String sign_file;

	@Schema(description = "委托授权书文件路径（可选；trim 后空串视为未填不更新）", example = "")
	public String delegate_file;
}