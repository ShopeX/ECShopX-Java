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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；修改商户禁用状态成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status", true))}，
 * MerchantController.updateMerchantDisabled:487）。data 恒 1 键 status（布尔，固定 true）。
 * 副作用：UPDATE merchant SET disabled WHERE id（MerchantRepository.updateDisabledById:112-116，无 @Transactional，
 * 不校验 company 归属、不检查影响行数——findById 存在即更新）。
 * 商户查无 → 422「未查询到更新数据」。@Activated(routeAlias="merchant.disabled.update")。
 */
@Schema(name = "MerchantDisabledUpdateSuccessEnvelope")
public class MerchantDisabledUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果（恒 1 键）")
	public MerchantDisabledUpdateDataDoc data;

	@Schema(name = "MerchantDisabledUpdateData")
	public static class MerchantDisabledUpdateDataDoc {

		@Schema(description = "固定布尔 true", example = "true")
		public Boolean status;
	}
}