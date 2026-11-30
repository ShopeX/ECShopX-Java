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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除店铺售后地址成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * DistributorAftersalesAddressController:306）。data 恒 1 键 status=true。
 * 副作用（{@code DistributorAftersalesAddressWriteService.deleteDistributorAfterSalesAddress:197-204}，@Transactional）：
 * 按 company_id + address_id 删除 distribution_distributor_aftersales_address 行；**无存在性校验**（不存在也 status:true）。
 * 本方法无 @Activated。
 */
@Schema(name = "DistributionAftersalesAddressDeleteSuccessEnvelope")
public class DistributionAftersalesAddressDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public DistributionAftersalesAddressDeleteDataDoc data;

	@Schema(name = "DistributionAftersalesAddressDeleteData")
	public static class DistributionAftersalesAddressDeleteDataDoc {

		@Schema(description = "固定 true（不存在也 true）", example = "true")
		public Boolean status;
	}
}