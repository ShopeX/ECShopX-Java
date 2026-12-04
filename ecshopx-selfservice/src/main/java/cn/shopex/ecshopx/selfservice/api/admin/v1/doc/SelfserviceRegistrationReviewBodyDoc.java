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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；报名审核请求体（**@FlexibleBody(required=false) JsonNode，仅读取 record_id/status/reason 三键**，其余键忽略）。
 * 各键 body 含该键时优先，否则读 query/form 参数（**同名 query 与 body 等价，body 优先**）。
 * record_id：null/空对象/空数组/空白串 → 422「报名记录id不能为空」；intval 风格解析。
 * status：审核结果（**仅字符串 true（忽略大小写）或布尔 true 判通过，其余一律拒绝**；数字 1 也判拒绝）；缺失/空值 → 422「审核结果必填」。
 * reason：拒绝时必填非空（否则 422「拒绝原因必填」）；trim 后落库并写多语言表；通过时可省（落库空串）。
 * company_id 取 Operator JWT，不接受请求方传入。
 */
@Schema(name = "SelfserviceRegistrationReviewBody")
public class SelfserviceRegistrationReviewBodyDoc {

	@Schema(description = "报名记录ID（**必填**；缺失/空值 → 422「报名记录id不能为空」；intval 前缀解析；须属当前公司且状态 pending）",
			example = "501", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object record_id;

	@Schema(description = "审核结果（**必填**；true/\"true\"（忽略大小写）→ 通过（passed）；其余值（含 1/\"1\"/false）→ 拒绝（rejected）；缺失/空值 → 422「审核结果必填」）",
			example = "true", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object status;

	@Schema(description = "审核原因（拒绝时**必填非空**，否则 422「拒绝原因必填」；trim 后落库 reason 并写多语言表；通过时缺省空串）",
			example = "信息不完整")
	public String reason;
}
