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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （subApproveInfo：data 固定 7 键，NON_NULL 下 null 值键省略）。
 */
@Schema(name = "AdapaySubApproveInfoSuccessEnvelope")
public class AdapaySubApproveInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "审批详情")
	public AdapaySubApproveInfoDataDoc data;

	@Schema(name = "AdapaySubApproveInfoData")
	public static class AdapaySubApproveInfoDataDoc {

		@Schema(description = "入网申请记录")
		public AdapaySubApproveEntryApplyInfoDoc entry_apply_info;

		@Schema(description = "开户详情（member/corp/settle 合并）")
		public AdapaySubApproveEntryInfoDoc entry_info;

		@Schema(
				description = "店铺详情（apply_type=distributor 才非 null；否则 null，NON_NULL 下键省略）",
				nullable = true)
		public AdapaySubApproveDistributorInfoDoc distributor_info;

		@Schema(description = "店铺是否已关联经销商（dealer_id≠0）", example = "false")
		public Boolean is_rel_dealer;

		@Schema(
				description =
						"经销商摘要（apply_type=dealer 或关联店铺的经销商；否则 null，NON_NULL 下键省略）",
				nullable = true)
		public AdapaySubApproveDealerSummaryDoc dealer_info;

		@Schema(description = "总部手续费模式（代码现状固定占位 \"to do..\"）", example = "to do..")
		public String headquarters_adapay_fee_mode;

		@Schema(
				description = "上次短信提醒选择（Redis 原值字符串；未写过为 null，NON_NULL 下键省略）",
				nullable = true,
				example = "1")
		public String last_is_sms;
	}
}