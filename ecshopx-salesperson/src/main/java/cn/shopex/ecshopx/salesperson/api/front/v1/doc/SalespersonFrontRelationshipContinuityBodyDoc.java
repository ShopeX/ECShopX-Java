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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；关系延续埋点请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**双通道无条件合并**（与按 Content-Type 分叉的端点不同）：
 * 先 {@code toObjectMap(request)}（query/form），再 {@code putAll(body)} —— **body 覆盖同名 query**。
 *
 * <p>**四个键必填**：event_type / event_id / user_type / user_id。
 * 缺失判定为 **{@code toString()} 后等于空串或字面 "0"**；
 * **不做 trim，纯空白串视为有效**（会通过校验）。
 *
 * <p>**其余键原样透传进异步 Job payload**（服务端只追加 company_id），
 * 因此本请求体是开放集合，上表四键为唯一被校验的固定键。
 */
@Schema(
		name = "SalespersonFrontRelationshipContinuityBody",
		description = "关系延续埋点请求体（4 个必填键；其余键原样透传进 Job payload）")
public class SalespersonFrontRelationshipContinuityBodyDoc {

	@Schema(
			description = "事件类型（**必填**；空串或字面 \"0\" → 嵌入 400「参数不正确」；**不 trim，纯空白视为有效**）",
			example = "view",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Object event_type;

	@Schema(
			description = "事件 ID（**必填**；判定同 event_type）",
			example = "12",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Object event_id;

	@Schema(
			description = "用户类型（**必填**；判定同 event_type）",
			example = "member",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Object user_type;

	@Schema(
			description = "用户 ID（**必填**；判定同 event_type）",
			example = "102",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Object user_id;
}