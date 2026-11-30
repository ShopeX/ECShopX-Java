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
 * 仅 OpenAPI 文档；POS账号调店请求体（{@code @FlexibleBody Map}，**仅 body 通道**）。
 * 证据：{@code PosStoreAccountController.changeShop} 仅取 body.get("distributor_id") →
 * {@code PosStoreAccountWriteService.changeShop}（:166-175）→
 * {@code PosStoreAccountRules.requireDistributorId}（:132-149）：Number &gt;0 或可解析 &gt;0 字符串，
 * 否则（含缺失/null/0/负数/非数值）→ 422「请选择调入门店」。其余键忽略。
 */
@Schema(
		name = "CompanysPosAccountChangeShopBody",
		description = "POS账号调店请求体（仅 distributor_id 一键生效，必填 >0；其余键忽略；仅 body 通道）")
public class CompanysPosAccountChangeShopBodyDoc {

	@Schema(
			description = "调入门店 id（**必填**；Number >0 或可解析 >0 字符串；"
					+ "缺失/null/0/负数/非数值 → 422 请选择调入门店；"
					+ "门店不存在/越公司 → 422 请选择调入门店；非 admin 须在 JWT distributor_ids 内，否则 403）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "10")
	public Object distributor_id;
}