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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；分销商统计 data 命中形态（DistributeCountReadService.getDistributorCount，恒 5 键 **camelCase Long 分**）。Redis promoterPopularizeCount:{distributorId/20} hash field={metric}-{distributorId}；缺失/非法 JSON/非数字 → 0。无店铺时 data 为空数组 []（非本对象）。
 */
@Schema(name = "DistributionDistributorCountData")
public class DistributionDistributorCountDataDoc {

	@Schema(description = "订单商品总额（分）", example = "10000")
	public Long itemTotalPrice;

	@Schema(description = "佣金总额（分）", example = "1000")
	public Long rebateTotal;

	@Schema(description = "未结算佣金（分）", example = "500")
	public Long noCloseRebate;

	@Schema(description = "可提现佣金（分）", example = "400")
	public Long cashWithdrawalRebate;

	@Schema(description = "提现冻结佣金（分）", example = "100")
	public Long freezeCashWithdrawalRebate;
}
