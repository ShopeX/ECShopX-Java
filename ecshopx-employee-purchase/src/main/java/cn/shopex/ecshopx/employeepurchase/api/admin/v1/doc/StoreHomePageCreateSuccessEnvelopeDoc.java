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
 * 仅 OpenAPI 文档；创建内购模版成功信封（**标准 ApiResult**，{@code ApiResult.ok(toRowMap(entity))}，
 * StoreHomePageAdminController:107-108）。data 即新增模版行（13 键，复用 {@link StoreHomePageListRowDoc}）。
 * 证据：{@code StoreHomePageService.createRow}（:132-134）insert entity → return toRowMap(entity)。
 * 副作用（@Transactional）：createCustomizePage（小程序装修页）+ INSERT employee_purchase_store_home_page。
 * @Activated(routeAlias="employeepurchase.store_home_page.create")。
 */
@Schema(name = "StoreHomePageCreateSuccessEnvelope")
public class StoreHomePageCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新增模版行（13 键）")
	public StoreHomePageListRowDoc data;
}