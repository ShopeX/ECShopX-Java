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

package cn.shopex.ecshopx.selfservice.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；报名内容表单行（RegistrationRecord.content 的 JSON 解码元素）。
 *
 * <p>报名提交（registrationSubmit / joinActivity）把客户端 formdata.content 原样回存，
 * 服务端仅读取 card.title、card.formdata 与行内 field_name/field_title/is_required/answer，
 * 并把行内数组答案逗号拼接为字符串；**其余键透传**，不在契约中臆造。
 *
 * <p>顶层独立类（非嵌套）：由上层 {@code @ArraySchema(schema = @Schema(implementation = ...))} 引用，
 * springdoc 据此把本类注册进 components.schemas（纯 {@code ref=} 字符串不会触发注册）。
 */
@Schema(
		name = "SelfserviceFrontRegistrationContentLine",
		description = "报名内容表单行（field_name/field_title/is_required/answer；其余键由提交方透传）")
public class SelfserviceFrontRegistrationContentLineDoc {

	@Schema(description = "字段 ID（提交方透传；CSV 导出按 row{id} 取列）", example = "1")
	public Long id;

	@Schema(description = "字段标题（必填校验失败时用于报错文案）", example = "姓名")
	public String field_title;

	@Schema(
			description = "字段标识（username 回填 true_name；mobile 校验中国手机号并回填 form_mobile）",
			example = "username")
	public String field_name;

	@Schema(
			description = "是否必填（**字符串 \"true\"（trim 后）才触发必填校验**；"
					+ "答案为空/null/false/\"\"/\"0\"/0/空集合视为空）",
			example = "false")
	public String is_required;

	@Schema(
			description = "答案（**提交时数组会被逗号拼接为字符串后入库**，故回读恒为标量；"
					+ "本端点不脱敏，与后管 x-datapass-block 无关）",
			example = "张三")
	public Object answer;
}
