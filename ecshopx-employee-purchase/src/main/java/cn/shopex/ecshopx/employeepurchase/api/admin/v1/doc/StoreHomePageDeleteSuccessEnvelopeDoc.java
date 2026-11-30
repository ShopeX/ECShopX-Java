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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除内购模版成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * StoreHomePageAdminController:146-147）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code StoreHomePageService.deleteRow}（:210-212）out.put("status", Boolean.TRUE)。
 * 前置：requireRow（不存在 → 422「未查询到数据」）+ assertRowMatchesDealer（分销商越权 → 422「未查询到数据」）。
 * 副作用（@Transactional）：weapp_customize_page_id>0 时 deleteCustomizePage + deleteById employee_purchase_store_home_page。
 * @Activated(routeAlias="employeepurchase.store_home_page.delete")。
 */
@Schema(name = "StoreHomePageDeleteSuccessEnvelope")
public class StoreHomePageDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public StoreHomePageDeleteDataDoc data;

	@Schema(name = "StoreHomePageDeleteData")
	public static class StoreHomePageDeleteDataDoc {

		@Schema(description = "固定 true（删除完成）", example = "true")
		public Boolean status;
	}
}