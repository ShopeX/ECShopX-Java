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
 * 仅 OpenAPI 文档；删除角标请求体（@FlexibleBody(required=false) Map；JSON CT 时 query 非空白值先入、body 全键覆盖；否则仅 body）。
 * badge_id：必填（null/空数组 → 422「badge_id参数不能为空」）；标量或数组均可；**可解析为 long 的元素参与删除（去重），不可解析元素仅回显不删除**；
 * 待删 id 有无行或他租户行 → 422「无权访问该角标」（行数不匹配也同文案）。全部元素不可解析 → 不删除仍返回删除成功。
 */
@Schema(name = "WsugcBadgeDeleteBody")
public class WsugcBadgeDeleteBodyDoc {

	@Schema(description = "角标 id（标量或数组；可解析整数参与删除，其余仅回显）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1,2]")
	public Object badge_id;
}
