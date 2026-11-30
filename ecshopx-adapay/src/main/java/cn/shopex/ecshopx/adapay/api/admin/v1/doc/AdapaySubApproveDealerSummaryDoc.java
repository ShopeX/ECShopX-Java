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
 * 仅 OpenAPI 文档；经销商摘要（dealer_info / distributor_info.dealer_info），对应
 * {@code AdapaySubMerchantSubApproveInfoService.buildDealerSummary}（5 键，operators 原值）。
 */
@Schema(name = "AdapaySubApproveDealerSummary", description = "经销商摘要（5 键）")
public class AdapaySubApproveDealerSummaryDoc {

	@Schema(description = "经销商 operator_id", example = "1")
	public Long operator_id;

	@Schema(description = "手机号（operators 原值，密文形态；屏蔽态脱敏）", example = "13800138000")
	public String mobile;

	@Schema(description = "账号名称", example = "示例经销商")
	public String username;

	@Schema(description = "头像", nullable = true)
	public String head_portrait;

	@Schema(description = "分账信息（operators 原值字符串/null）", nullable = true)
	public String split_ledger_info;
}