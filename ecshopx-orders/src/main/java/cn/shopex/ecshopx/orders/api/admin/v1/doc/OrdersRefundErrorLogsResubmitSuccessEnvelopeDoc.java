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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；重新提交退款成功信封（**标准 ApiResult**，RefundErrorLogsController.resubmitRefund:67-69）。
 * data 恒 14 键 = 更新后错误日志行回显（RefundErrorLogsService.resubmitRefund:258-262 → RefundErrorLogsRowResponseSupport.row，
 * 与列表行同构 OrdersRefundErrorLogsRow；is_resubmit=true，update_time=当前秒）。
 * **渠道退款 FAIL 不阻断本端点成功**：doRefund 记新错误日志 + 退款单置 CHANGE 后照常返回，本行仍标记 is_resubmit=true。
 * 前置校验（嵌入 422）：id 非 ^\d{1,19}$/≤0 →「参数错误」；查无 →「记录不存在」；data_json 缺失/解析失败/缺 refund_bn・company_id
 * 或非正 →「参数错误」；退款单查无 →「退款单不存在」；支付完结异常单（PAY_AFTER_CANCEL/DUP_PAY 等）→
 * 「支付完结异常退款单不支持错误日志重提，请在退款单列表操作」。doRefund 内另有「支付信息未找到！」「0元订单不支持退款」「退款单状态更新失败」。
 * 副作用：渠道退款调用（dispatch 各支付渠道）+ 退款单 UPDATE + 错误日志 UPDATE is_resubmit/update_time
 * + TradeRefundFinish 事件/统计任务/Spring 事件发布 + adapay 订单流程日志；**resubmit=true 跳过积分返还分支**。
 * @ShopLog 非 GET 操作员日志。@Activated(routeAlias="trade.refunderrorlogs.resubmit")。
 */
@Schema(name = "OrdersRefundErrorLogsResubmitSuccessEnvelope")
public class OrdersRefundErrorLogsResubmitSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后错误日志行（恒 14 键，与列表行同构）")
	public OrdersRefundErrorLogsListSuccessEnvelopeDoc.OrdersRefundErrorLogsRowDoc data;
}