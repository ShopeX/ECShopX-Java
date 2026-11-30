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
import java.util.ArrayList;

/**
 * 仅 OpenAPI 文档；获取店铺统计成功信封（**标准 ApiResult**，DistributorController:1199-1200）。
 * data 两形态：
 * 1) 命中店铺 → {@code DistributeCountReadService.getDistributorCount} 恒 5 键指标（均 Long，缺省 0，
 *    读 Redis hash promoterPopularizeCount:{id/20} 字段 {metric}-{id}）；
 * 2) distributorId 溢出 Long（NumberFormatException）或 resolveStoreDetail 命中空 →
 *    {@code ApiResult.ok(Collections.emptyList())} → **[]（空数组）**。
 */
@Schema(name = "DistributionDistributorCountSuccessEnvelope")
public class DistributionDistributorCountSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "统计指标（5 键对象）或 []（id 溢出 Long/店铺不存在）",
			oneOf = {DistributionDistributorCountDataDoc.class, DistributionDistributorCountEmptyArrayDoc.class})
	public Object data;

	@Schema(name = "DistributionDistributorCountData", description = "店铺统计指标（恒 5 键，均 Long，缺省 0）")
	public static class DistributionDistributorCountDataDoc {

		@Schema(description = "商品总价（itemTotalPrice，缺省 0）", example = "0")
		public Long itemTotalPrice;

		@Schema(description = "佣金总额（rebateTotal，缺省 0）", example = "0")
		public Long rebateTotal;

		@Schema(description = "未关闭佣金（noCloseRebate，缺省 0）", example = "0")
		public Long noCloseRebate;

		@Schema(description = "已提现佣金（cashWithdrawalRebate，缺省 0）", example = "0")
		public Long cashWithdrawalRebate;

		@Schema(description = "冻结提现佣金（freezeCashWithdrawalRebate，缺省 0）", example = "0")
		public Long freezeCashWithdrawalRebate;
	}

	@Schema(
			name = "DistributionDistributorCountEmptyArray",
			description = "空数组形态：**恒 []**（distributorId 溢出 Long 或店铺不存在）")
	public static class DistributionDistributorCountEmptyArrayDoc extends ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}