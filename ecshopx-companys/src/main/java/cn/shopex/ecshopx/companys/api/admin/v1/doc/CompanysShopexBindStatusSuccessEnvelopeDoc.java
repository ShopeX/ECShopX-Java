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
 * 仅 OpenAPI 文档；Shopex 绑定状态成功信封，对应
 * {@code ApiResult.ok(ShopexAdminBindService.getStatusForOperatorId(operatorId))}：data 恒 1 键 bound。
 * bound=true 需 operators 三列（passport_uid/eid/shopex_bind_account）非空且 prism SaasCert JSON 三键非空。
 */
@Schema(name = "CompanysShopexBindStatusSuccessEnvelope")
public class CompanysShopexBindStatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "绑定状态（恒 1 键，CompanysShopexBindStatusData）")
	public CompanysShopexBindStatusDataDoc data;

	@Schema(name = "CompanysShopexBindStatusData")
	public static class CompanysShopexBindStatusDataDoc {

		@Schema(description = "是否已绑定 Shopex（账号三列 + SaasCert 三字段判定）", example = "true")
		public Boolean bound;
	}
}