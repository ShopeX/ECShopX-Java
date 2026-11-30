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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；子商户审批详情成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （{@code BsPaySubUserSubApproveInfoService.subApproveInfo}：data 固定 7 键，
 * NON_NULL 下 null 值键省略——distributor_info/dealer_info/merchant_info 按操作者类型条件出现）。
 */
@Schema(name = "BsPaySubApproveInfoSuccessEnvelope")
public class BsPaySubApproveInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "审批详情")
	public BsPaySubApproveInfoDataDoc data;

	@Schema(name = "BsPaySubApproveInfoData")
	public static class BsPaySubApproveInfoDataDoc {

		@Schema(description = "入网申请记录（12 键）")
		public BsPaySubApproveEntryApplyInfoDoc entry_apply_info;

		@Schema(description = "开户详情（ent/indv 合并视图 + 条件结算卡键）")
		public BsPaySubApproveEntryInfoDoc entry_info;

		@Schema(
				description = "店铺详情（operator_type=distributor 才非 null；否则 null，NON_NULL 下键省略）",
				nullable = true)
		public BsPaySubApproveDistributorInfoDoc distributor_info;

		@Schema(description = "店铺是否已关联经销商（店铺 dealer_id≠0 且无关联商户）", example = "false")
		public Boolean is_rel_dealer;

		@Schema(description = "店铺是否已关联商户（店铺 merchant_id≠0）", example = "false")
		public Boolean is_rel_merchant;

		@Schema(
				description = "经销商摘要（operator_type=dealer/supplier 或关联店铺的经销商；否则 null，NON_NULL 下键省略）",
				nullable = true)
		public BsPaySubApproveOperatorSummaryDoc dealer_info;

		@Schema(
				description = "商户摘要（operator_type=merchant 或关联店铺的商户；否则 null，NON_NULL 下键省略）",
				nullable = true)
		public BsPaySubApproveOperatorSummaryDoc merchant_info;
	}
}
