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
 * 仅 OpenAPI 文档；撤回导购员通知请求体（@FlexibleBody(required=false) Map；query 同名键合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。店铺上下文守卫：请求层 distributorIds 显式非空 → 422「您没有此操作的权限」。
 */
@Schema(name = "SalespersonNoticeWithdrawBody")
public class SalespersonNoticeWithdrawBodyDoc {

	@Schema(description = "通知 ID（**必填非 0 整数**；缺失/空白/0/非数字 → 422「请选择要撤回的通知」；**查无不报错仍成功**（UPDATE 0 行））",
			example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object notice_id;
}
