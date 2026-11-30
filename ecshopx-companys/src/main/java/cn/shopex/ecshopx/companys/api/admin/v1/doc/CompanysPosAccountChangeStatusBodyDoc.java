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
 * 仅 OpenAPI 文档；变更POS账号状态请求体（{@code @FlexibleBody Map}，**仅 body 通道**）。
 * 证据：{@code PosStoreAccountController.changeStatus} 仅取 str(body,"action")（null 归 ""）→
 * {@code PosStoreAccountStatusService.targetStatus}（:109-117）：trim 后
 * enable → enabled / disable → disabled / resign → resigned，
 * 其余（含缺失/空白）→ 422「状态无效」。其余键忽略。
 */
@Schema(
		name = "CompanysPosAccountChangeStatusBody",
		description = "变更POS账号状态请求体（仅 action 一键生效，必填；其余键忽略；仅 body 通道）")
public class CompanysPosAccountChangeStatusBodyDoc {

	@Schema(
			description = "状态动作（**必填**；enable 启用 / disable 禁用 / resign 离职；"
					+ "缺失/空白/非法 → 422 状态无效；离职账号不可恢复（resigned → enable/disable → 422））",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"enable", "disable", "resign"},
			example = "disable")
	public Object action;
}