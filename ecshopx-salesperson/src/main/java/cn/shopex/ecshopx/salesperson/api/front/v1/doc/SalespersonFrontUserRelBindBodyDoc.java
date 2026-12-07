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
 * 仅 OpenAPI 文档；绑定用户导购关系请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**双通道无条件合并**：先 {@code toObjectMap(request)}（query/form）再 {@code putAll(body)}，
 * **body 覆盖同名 query**。
 *
 * <p>**只读 salesperson_id 一个键**（取前导数字，非数字 → 0，**不校验、不报错**）。
 * **unionid 只取 claims.unionid / union_id，入参 unionid 无效**。
 */
@Schema(
		name = "SalespersonFrontUserRelBindBody",
		description = "绑定用户导购关系请求体（只读 salesperson_id；unionid 仅取 claims）")
public class SalespersonFrontUserRelBindBodyDoc {

	@Schema(
			description = "导购员 ID（取前导数字，非数字/缺省 → 0；**不校验**，会按该值建立或更新绑定关系）",
			example = "301")
	public Object salesperson_id;
}