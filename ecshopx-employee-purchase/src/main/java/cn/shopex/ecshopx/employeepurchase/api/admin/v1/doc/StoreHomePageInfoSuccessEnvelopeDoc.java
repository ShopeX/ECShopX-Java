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
 * 仅 OpenAPI 文档；内购模版详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(toRowMap(row))}，
 * StoreHomePageAdminController:119-120）。data 即模版行（13 键，复用 {@link StoreHomePageListRowDoc}）。
 * 证据：{@code StoreHomePageService.getById}（:193-197）requireRow + assertRowMatchesDealer → return toRowMap(row)。
 * 前置：模版不存在或分销商越权 → 422「未查询到数据」。只读查询，无写库。
 * @Activated(routeAlias="employeepurchase.store_home_page.info")。
 */
@Schema(name = "StoreHomePageInfoSuccessEnvelope")
public class StoreHomePageInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "模版行（13 键）")
	public StoreHomePageListRowDoc data;
}