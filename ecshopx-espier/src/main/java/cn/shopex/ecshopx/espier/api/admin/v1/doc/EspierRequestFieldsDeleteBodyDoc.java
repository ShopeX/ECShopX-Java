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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除配置的请求字段请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ConfigRequestFieldsController.delete}（:507-524）merged(query+body) → parseUpdateInfoIdFromMerged（:414-443，id 缺失/null/空白 → 0，Number/String 钳位 int）→
 * {@code ConfigRequestFieldsApplicationService.deleteForChiefApplyField}（:623-652）：行不存在 → 幂等返回；默认配置项 key → 422「操作失败！该模块下【%s】是默认项，无法删除！」。
 * company_id 由 Operator JWT 注入（允许 0，非请求字段）。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "EspierRequestFieldsDeleteBody",
		description = "删除配置的请求字段请求体（id 可选；缺失/无效 → 幂等无操作）")
public class EspierRequestFieldsDeleteBodyDoc {

	@Schema(
			description = "配置字段主键 ID（可选；字符串或数字，钳位 int；缺失/null/空白 → 0 → 无匹配行幂等返回 status:true；默认项 key 不可删 → 422）",
			example = "1")
	public Object id;
}