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
 * 仅 OpenAPI 文档；更新内购模版成功信封（**标准 ApiResult**，{@code ApiResult.ok(toRowMap(row))}，
 * StoreHomePageAdminController:135-136）。data 即更新后模版行（13 键，复用 {@link StoreHomePageListRowDoc}）。
 * 证据：{@code StoreHomePageService.updateRow}（:160-190）applyUpdateFields + updateById + updateCustomizePage → return toRowMap(row)。
 * 副作用（@Transactional）：UPDATE employee_purchase_store_home_page + weapp_customize_page_id>0 时 updateCustomizePage（同步装修页）。
 * @Activated(routeAlias="employeepurchase.store_home_page.update")。
 */
@Schema(name = "StoreHomePageUpdateSuccessEnvelope")
public class StoreHomePageUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后模版行（13 键）")
	public StoreHomePageListRowDoc data;
}