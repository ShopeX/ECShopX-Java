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
 * 仅 OpenAPI 文档；更新报名记录请求体（**@FlexibleBody(required=false) JsonNode，仅读取 record_id 与 remark 两键**，其余键忽略）。
 * record_id：JSON body 含该键时优先（null/空对象/空数组/空白字符串 → 422「报名记录id不能为空」；布尔→1/0、数字截断、
 * 字符串 intval 前缀解析、非空对象/数组→0）；body 无该键时读 query/form 参数（缺失/空串 → 同 422；intval 前缀解析）。
 * remark：JSON 请求 body 含非 null 值才写（对象/数组序列化为 JSON 文本，标量 asText）；非 JSON 请求按参数存在性写（空串也写）。
 * company_id 取 Operator JWT，不接受请求方传入。
 */
@Schema(name = "SelfserviceRegistrationRecordUpdateBody")
public class SelfserviceRegistrationRecordUpdateBodyDoc {

	@Schema(description = "报名记录ID（**必填**；缺失/空值 → 422「报名记录id不能为空」（Locale 消息）；intval 风格解析；与 company_id 联查未命中或影响 0 行 → 422「未查询到更新数据」）", example = "501",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Object record_id;

	@Schema(description = "备注（**唯一可更新业务字段**；提供时落库并写多语言表（请求语言分表 UPSERT）；未提供保留原值；其余字段不可经本接口修改）",
			example = "电话确认参加")
	public Object remark;
}
