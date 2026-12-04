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
 * 仅 OpenAPI 文档；报名记录核销请求体（**@FlexibleBody(required=false) JsonNode，仅读取 record_id/verify_code 两键**，其余键忽略）。
 * 各键 body 含该键时优先，否则读 query/form 参数（**同名 query 与 body 等价，body 优先**）。
 * 两键均必填：null/空对象/空数组/空白串 → 各自 422（「报名记录id不能为空」/「核销码必填」）；intval 风格解析
 * （布尔→1/0、数字截断、字符串数字前缀、非空对象/数组→0）。company_id 与核销操作员手机号取 Operator JWT，不接受请求方传入。
 */
@Schema(name = "SelfserviceRegistrationVerifyBody")
public class SelfserviceRegistrationVerifyBodyDoc {

	@Schema(description = "报名记录ID（**必填**；缺失/空值 → 422「报名记录id不能为空」；intval 解析；**selectById 直查后校验租户**：不存在 → 422「报名记录不存在」，跨租户 → 422「无权访问该报名记录」）",
			example = "501", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object record_id;

	@Schema(description = "核销码（**必填**；缺失/空值 → 422「核销码必填」；intval 解析后与记录 verify_code 严格相等，否则 422「核销码错误」；记录须为 passed 状态，否则 422「报名记录不可核销」）",
			example = "888666", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object verify_code;
}
