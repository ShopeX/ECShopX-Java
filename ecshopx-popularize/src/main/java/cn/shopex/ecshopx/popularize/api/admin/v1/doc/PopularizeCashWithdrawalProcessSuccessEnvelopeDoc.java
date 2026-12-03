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

/**
 * 仅 OpenAPI 文档；处理佣金提现成功信封（**标准 ApiResult**，BrokerageController.processCashWithdrawal:140）。
 * data 恒 1 键 status（Boolean true）。
 * 副作用（PopularizeCashWithdrawalProcessService.process:66-236）：
 * argee——申请置 process → 按 pay_type 渠道打款（wechat 商家转账/hfpay 汇付提现/bankcard 银行卡/其他直接 SUCCESS）→
 * SUCCESS：事务内置 success + 推广员统计 agreeCashWithdrawal（异常 →「付款成功，服务器异常，请通过异常处理重试」）；
 * PROCESS：保持 process；失败：回退 apply + 渠道 error_desc（缺省微信/汇付/支付失败文案）。
 * reject——事务内置 reject（remarks 非空白 trim 写库）+ rejectCashWithdrawal 统计（异常 →「系统错误，请稍后再试」）。
 * 前置：申请须 status=apply（否则「当前佣金提现正在处理或已完成」）；@ShopLog 非 GET 操作员日志。
 * @Activated(routeAlias="popularize.cash_withdrawals.process")。
 */
@Schema(name = "PopularizeCashWithdrawalProcessSuccessEnvelope")
public class PopularizeCashWithdrawalProcessSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "处理结果（恒 1 键）")
	public PopularizeCashWithdrawalProcessDataDoc data;

	@Schema(name = "PopularizeCashWithdrawalProcessData")
	public static class PopularizeCashWithdrawalProcessDataDoc {

		@Schema(description = "固定布尔 true（同意打款成功/受理中 或 拒绝完成）", example = "true")
		public Boolean status;
	}
}