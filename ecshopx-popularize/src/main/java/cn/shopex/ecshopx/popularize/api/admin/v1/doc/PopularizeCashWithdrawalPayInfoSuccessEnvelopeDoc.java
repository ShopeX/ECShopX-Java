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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取佣金提现支付信息成功信封（**标准 ApiResult**，BrokerageController.getMerchantTradeList:337）。
 * data 恒 2 键 total_count（**int**，超 Integer.MAX_VALUE 截断）/list（行恒 32 键，见 PopularizeCashWithdrawalPayInfoRow）。
 * 过滤：company_id + rel_scene_id=path id（trim 字符串原样，**不校验数字**）+ rel_scene_name=popularize_rebate_cash_withdrawal；
 * create_time DESC，**固定第 1 页 100 条**。查无 total_count=0/list=[]（不报错）。
 * 副作用：无（只读 merchant_payment_trade）；GET 不触发 @ShopLog。
 * @Activated(routeAlias="popularize.cash_withdrawals.pay.list.get")。
 */
@Schema(name = "PopularizeCashWithdrawalPayInfoSuccessEnvelope")
public class PopularizeCashWithdrawalPayInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "支付信息（恒 2 键）")
	public PopularizeCashWithdrawalPayInfoDataDoc data;

	@Schema(name = "PopularizeCashWithdrawalPayInfoData")
	public static class PopularizeCashWithdrawalPayInfoDataDoc {

		@Schema(description = "总条数（int 截断；list 固定上限 100 可小于此值）", example = "1")
		public Integer total_count;

		@Schema(description = "商家转账行数组（每行恒 32 键；create_time DESC 前 100；无数据 []）")
		public List<PopularizeCashWithdrawalPayInfoRowDoc> list;
	}
}