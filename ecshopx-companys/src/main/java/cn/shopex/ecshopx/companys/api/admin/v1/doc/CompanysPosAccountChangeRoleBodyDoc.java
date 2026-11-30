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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；变更POS账号角色请求体（{@code @FlexibleBody Map}，**仅 body 通道**）。
 * 证据：{@code PosStoreAccountController.changeRole} 仅取 str(body,"role")（null 归 ""）→
 * {@code PosStoreAccountWriteService.changeRole}（:157-164）→
 * {@code PosStoreAccountRules.requireRole}（:95-101）：trim 后须
 * store_manager/supervisor/clerk，否则（含缺失/空白）→ 422「请选择新角色」。其余键忽略。
 */
@Schema(
		name = "CompanysPosAccountChangeRoleBody",
		description = "变更POS账号角色请求体（仅 role 一键生效，必填；其余键忽略；仅 body 通道）")
public class CompanysPosAccountChangeRoleBodyDoc {

	@Schema(
			description = "新角色（**必填**；store_manager 店长 / supervisor 督导 / clerk 店员；"
					+ "缺失/空白/非法 → 422 请选择新角色）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "store_manager")
	public Object role;
}