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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除笔记请求体（@FlexibleBody(required=false) Map；JSON CT：query 非空白先入、body 覆盖；form：合并后 post_id/post_id[] **可解析 long 去重覆盖**（多值 → 数组，单值 → Long））。
 * post_id：必填（null/空白串/空集合 → 422「post_id参数不能为空」）；标量或数组。
 * 数组：可解析元素去重须非空（全不可解析 → 422）；**待删 id 无行/行数不匹配/他租户/companyId≤0 → 422「无权访问该笔记」**（拒绝式守卫）。
 * 标量：可解析 → 同上守卫；**不可解析串 → 不删除直接成功回显 trim 串**。
 * 副作用：**软删除 UPDATE post.disabled=1**（非物理删除）。
 */
@Schema(name = "WsugcPostDeleteBody")
public class WsugcPostDeleteBodyDoc {

	@Schema(description = "笔记 id（标量或数组；数组全元素须至少一个可解析；标量不可解析仅回显）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[10,11]")
	public Object post_id;
}
