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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；添加导购员通知请求体（@FlexibleBody(required=false) Map；query 同名键合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。**店铺上下文守卫：JWT distributor_ids 非空 或 输入 distributorIds/distributor_ids 显式非空 → 422「您没有此操作的权限」**。
 */
@Schema(name = "SalespersonNoticeAddBody")
public class SalespersonNoticeAddBodyDoc {

	@Schema(description = "标题（**必填非空**（trim）；否则 422「标题不能为空」）", example = "上新通知", requiredMode = Schema.RequiredMode.REQUIRED)
	public String title;

	@Schema(description = "内容（**必填非空**（trim）；否则 422「内容不能为空」）", example = "新品已上架", requiredMode = Schema.RequiredMode.REQUIRED)
	public String content;
}
