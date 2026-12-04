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
 * 仅 OpenAPI 文档；新建话题请求体（@FlexibleBody(required=false) Map；JSON CT：query 非空白先入、body 覆盖；否则仅 body）。
 * topic_name：必填（null/trim 空白 → 422「话题名称不能为空」）；**本租户同名且非本行 → 422「同名话题已存在」**。
 * topic_id：缺席/null/空白/≤0 → 新建；正整数 → 更新（无行 → 422「未查询到更新数据」；他租户 → 422「无权访问该话题」）；非整数 → 422「topic_id 格式无效」。
 * 新建/更新恒重置 user_id=0/p_order=0/is_top=0/source=2；operator_id/company_id 取 JWT。**无 @Activated**。
 * 副作用：INSERT/UPDATE topic + 操作日志（失败忽略）。
 */
@Schema(name = "WsugcTopicCreateBody")
public class WsugcTopicCreateBodyDoc {

	@Schema(description = "话题 id（正整数=更新；缺席/≤0=新建；非整数 → 422）", example = "1")
	public Object topic_id;

	@Schema(description = "话题名称（必填；本租户唯一）", requiredMode = Schema.RequiredMode.REQUIRED, example = "秋季穿搭")
	public Object topic_name;
}
