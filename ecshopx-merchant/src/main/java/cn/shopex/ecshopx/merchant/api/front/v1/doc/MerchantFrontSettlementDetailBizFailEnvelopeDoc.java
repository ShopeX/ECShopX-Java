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

package cn.shopex.ecshopx.merchant.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 商户入驻详情业务失败信封（**HTTP 仍 200**，类级 DINGO → {"data":{message,status_code:422}}）。
 * 固定文案：入驻申请查询失败（申请行缺失，DetailQueryService）；
 * 平台不支持商户入驻 / 提交失败，请重试（会员通道自动新建，MemberResolveService）。
 */
@Schema(
		name = "MerchantFrontSettlementDetailBizFailEnvelope",
		description = "商户入驻详情业务失败信封（HTTP 200，data.status_code=422）")
public class MerchantFrontSettlementDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MerchantFrontSettlementDetailBizFailDataDoc data;

	@Schema(name = "MerchantFrontSettlementDetailBizFailData")
	public static class MerchantFrontSettlementDetailBizFailDataDoc {

		@Schema(description = "错误文案（3 条，见类注释）", example = "入驻申请查询失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
