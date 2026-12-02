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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；更新会员基础信息请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MembersController.updateMember}（:1977-2067）merged=query+body（body 覆盖）+
 * {@code AdminMemberMembersInfoUpdateService.updateMember}（:56-166）。读取 11 键：
 * user_id（必填；缺失/null/空白 → 422「用户ID必传」；非数字 → 422「用户ID格式错误」）、
 * username（可选；hasEffectiveValue 才生效：null/空串/"0"/0/false/空集合跳过；trim）、
 * sex（可选；键存在即生效：bool→1/0，Number→int，数字串→int，非数字→0，空白/null→null）、
 * birthday（可选；hasEffectiveValue → ISO 日期/日期时间/带时区日期时间 → yyyy-MM-dd；全失败 → 422「生日格式错误」）、
 * address/email/industry/income/edu_background（可选；键存在且非 null → String.valueOf 原样，不 trim）、
 * habbit（可选；选中名称数组或 JSON 数组字符串，否则 422「爱好参数格式错误」；按公司注册设置 habbit 模板生成全量 {name,ischecked} 行，模板外名称丢弃）、
 * other_params（可选；JSON 对象或对象字符串，否则 422「其他参数格式错误」；浅合并入既有值；**键缺省时既有 other_params 重置为 "[]"**）。
 * postdata 为空 → 422「请填写数据!」。company_id 由 Operator JWT 注入。双通道：query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MembersMemberBasicUpdateBody",
		description = "更新会员基础信息请求体（user_id 必填；其余 10 键可选，至少一项有效否则 422「请填写数据!」）")
public class MembersMemberBasicUpdateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "会员 user_id（必填；缺失/null/空白 → 422「用户ID必传」；非数字 → 422「用户ID格式错误」）",
			example = "1001")
	public Long user_id;

	@Schema(description = "用户名（可选；null/空串/\"0\"/0/false/空集合跳过不更新；trim 后入库）", example = "张三")
	public String username;

	@Schema(description = "性别（可选；键存在即生效：bool→1/0，数字→int，非数字串→0，空白/null→null）", example = "1")
	public Integer sex;

	@Schema(description = "生日（可选；ISO 日期/日期时间/带时区日期时间 → yyyy-MM-dd；解析失败 → 422「生日格式错误」）", example = "1990-01-01")
	public String birthday;

	@Schema(description = "地址（可选；键存在且非 null → 原样入库，不 trim）", example = "上海市")
	public String address;

	@Schema(description = "邮箱（可选；键存在且非 null → 原样入库）", example = "a@example.com")
	public String email;

	@Schema(description = "行业（可选；键存在且非 null → 原样入库）", example = "互联网")
	public String industry;

	@Schema(description = "收入（可选；键存在且非 null → 原样入库）", example = "10000")
	public String income;

	@Schema(description = "学历（可选；键存在且非 null → 原样入库）", example = "本科")
	public String edu_background;

	@Schema(
			description = "爱好选中名称（可选；名称数组或 JSON 数组字符串，否则 422「爱好参数格式错误」；"
					+ "按公司注册设置 habbit 模板生成全量行，选中项 ischecked=true，模板外名称丢弃）",
			example = "[\"阅读\",\"运动\"]")
	public List<String> habbit;

	@Schema(
			description = "其他参数（可选；JSON 对象或对象字符串，否则 422「其他参数格式错误」；浅合并入既有 other_params；"
					+ "**键缺省时既有 other_params 重置为 \"[]\"**）",
			example = "{\"custom_data\":{}}")
	public Map<String, Object> other_params;
}