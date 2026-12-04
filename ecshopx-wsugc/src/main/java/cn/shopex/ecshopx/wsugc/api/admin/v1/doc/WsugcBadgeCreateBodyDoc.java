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
 * 仅 OpenAPI 文档；新建角标请求体（@FlexibleBody(required=false) Map；**Content-Type 含 application/json 时 query 非空白值先入、body 全键覆盖；否则仅 body**）。
 * badge_id：缺席/null/空白 → 新建；整数 → 更新（行不存在 → 422「未查询到更新数据」；他租户 → 422「无权访问该角标」）；非整数 → 422「badge_id 格式无效」。
 * badge_name：必填（null/trim 空白 → 422「角标名称不能为空」）；本租户同名且非本行 → 422「同名角标已存在」。badge_memo：可 null 原样。
 * 新建/更新恒重置 p_order=0/source=2/is_top=0/status=1（enabled 新建=1 更新保留）；operator_id/mobile/company_id 取 JWT。
 * 副作用：INSERT/UPDATE badge + 操作日志（失败忽略）。**无 @Activated**。
 */
@Schema(name = "WsugcBadgeCreateBody")
public class WsugcBadgeCreateBodyDoc {

	@Schema(description = "角标 id（缺席/空白=新建；整数=更新；非整数 → 422）", example = "1")
	public Object badge_id;

	@Schema(description = "角标名称（必填；本租户唯一）", requiredMode = Schema.RequiredMode.REQUIRED, example = "新品")
	public Object badge_name;

	@Schema(description = "角标备注（可 null）", example = "新品上架角标")
	public Object badge_memo;
}
