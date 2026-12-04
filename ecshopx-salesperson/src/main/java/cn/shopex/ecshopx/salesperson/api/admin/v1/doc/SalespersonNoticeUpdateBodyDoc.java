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
 * 仅 OpenAPI 文档；修改导购员通知请求体（@FlexibleBody(required=false) Map；query 同名键合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。**店铺上下文守卫：请求层 distributorIds（属性/query）显式非空 → 422「您没有此操作的权限」**。
 * 校验顺序：title/content 先于 notice_id。
 */
@Schema(name = "SalespersonNoticeUpdateBody")
public class SalespersonNoticeUpdateBodyDoc {

	@Schema(description = "标题（**必填非空**（trim）；否则 422「标题不能为空」）", example = "上新通知（改）", requiredMode = Schema.RequiredMode.REQUIRED)
	public String title;

	@Schema(description = "内容（**必填非空**（trim）；否则 422「内容不能为空」）", example = "新品已上架，欢迎推广", requiredMode = Schema.RequiredMode.REQUIRED)
	public String content;

	@Schema(description = "通知 ID（**必填非 0 整数**；缺失/空白/0/非数字 → 422「请选择通知」；查无/0 行 → success=false 不报错）",
			example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object notice_id;
}
