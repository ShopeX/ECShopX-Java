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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；报名内容卡片（RegistrationRecord.content 的 JSON 解码元素）。
 *
 * <p>报名提交（registrationSubmit / joinActivity）把客户端 formdata.content 原样回存，
 * 服务端仅读取 card.title、card.formdata 与行内 field_name/field_title/is_required/answer，
 * 并把行内数组答案逗号拼接为字符串；**其余键透传**，不在契约中臆造。
 *
 * <p>顶层独立类（非嵌套）：由上层 {@code @ArraySchema(schema = @Schema(implementation = ...))} 引用，
 * springdoc 据此把本类注册进 components.schemas（纯 {@code ref=} 字符串不会触发注册）。
 */
@Schema(
		name = "SelfserviceFrontRegistrationContentCard",
		description = "报名内容卡片（title 可选 + formdata 必填数组；其余键由提交方透传）")
public class SelfserviceFrontRegistrationContentCardDoc {

	@Schema(description = "卡片标题（**可选**；必填项报错时用于拼接「{卡片}-{字段}」文案）", example = "报名信息")
	public String title;

	@Schema(description = "卡片内表单行（提交时必须为数组，否则整条报名被拒）")
	@ArraySchema(
			arraySchema = @Schema(description = "表单行数组"),
			schema = @Schema(implementation = SelfserviceFrontRegistrationContentLineDoc.class))
	public List<Object> formdata;
}
