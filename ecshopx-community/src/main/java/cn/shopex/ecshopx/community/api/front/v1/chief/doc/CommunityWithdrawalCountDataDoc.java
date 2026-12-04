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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；提现统计 data（恒 4 键 long 分；聚合无行 → 全 0）。只读。
 */
@Schema(name = "CommunityWithdrawalCountData")
public class CommunityWithdrawalCountDataDoc {

	@Schema(description = "累计成交额（分）", example = "0")
	public Long total_fee;

	@Schema(description = "累计佣金（分）", example = "0")
	public Long rebate_total;

	@Schema(description = "可提现佣金（分）", example = "0")
	public Long cash_withdrawal_rebate;

	@Schema(description = "已提现佣金（分）", example = "0")
	public Long payed_rebate;
}
