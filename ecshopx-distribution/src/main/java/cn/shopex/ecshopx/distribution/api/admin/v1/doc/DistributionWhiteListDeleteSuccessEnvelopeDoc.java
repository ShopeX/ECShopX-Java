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
 * 仅 OpenAPI 文档；删除白名单成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * DistributorWhiteListController:264-266）。data 恒 1 键 status=true。
 * 副作用（{@code DistributorWhiteListDeleteService.deleteWhiteList}，@Transactional）：type=id → 按主键取行后按 mobile 同租户批量删除
 * （distributor 操作员限定自身 distributor_id）；否则按 distributor_id 同租户删除。id 空 → 不删除仍 status:true。
 * 本方法无 @Activated。
 */
@Schema(name = "DistributionWhiteListDeleteSuccessEnvelope")
public class DistributionWhiteListDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public DistributionWhiteListDeleteDataDoc data;

	@Schema(name = "DistributionWhiteListDeleteData")
	public static class DistributionWhiteListDeleteDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}