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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；参与大转盘（POST）请求体。
 *
 * <p>证据：{@code @FlexibleBody(required = false) Map<String,Object> body} →
 * {@code mergeQueryAndBody}：先放入**全部非空白 query 参数**（取每键第一个值），再 {@code putAll(body)}，
 * 因此 **body 覆盖同名 query**。随后 {@code firstPresent(merged, "activity_id", "id")} 与
 * {@code firstPresent(merged, "requestId", "request_id")} 取值 —— **别名按此优先级，且只判 key 存在且非 null**。
 *
 * <p>**只有这 4 个键被读取**（其余键透传进 merged 但无人消费）。
 * {@code required=false}：空体或非法 JSON 都解析为 null（**不报「请求体不能为空」**），
 * 此时完全依赖 query；query 也没有 requestId → 嵌入 400。
 *
 * <p>非 JSON Content-Type 时走 {@code FlexibleHttpServletParameterMap.toObjectMap}（form/multipart，
 * 与 query 同源），故 JSON / form-urlencoded / multipart 三种通道等价。
 */
@Schema(
		name = "PromotionsFrontTurntableJoinBody",
		description = "参与大转盘请求体（4 个可读键；body 覆盖同名 query；activity_id 优先于 id，requestId 优先于 request_id）")
public class PromotionsFrontTurntableJoinBodyDoc {

	@Schema(
			description =
					"大转盘活动 ID（**优先别名**；缺失/空白/非 long → 嵌入 400「错误，活动不存在或id错误」；"
							+ "按 id+company_id 查无 → 嵌入 422 同文案）。**同名 query 等价，body 优先**",
			example = "12")
	public Object activity_id;

	@Schema(
			description = "活动 ID 别名（**仅当 activity_id 键不存在或为 null 时才取用**）；同名 query 等价",
			example = "12")
	public Object id;

	@Schema(
			description =
					"幂等请求号（**优先别名，必填语义**；空白或 trim 后 >64 字符 → 嵌入 400「requestId 缺失或格式不正确」）。"
							+ "同 requestId 重复调用回放首次结果，**不会连抽**。同名 query 等价，body 优先",
			example = "req-20261207-0001")
	public Object requestId;

	@Schema(
			description = "幂等请求号别名（**仅当 requestId 键不存在或为 null 时才取用**）；同名 query 等价",
			example = "req-20261207-0001")
	public Object request_id;
}