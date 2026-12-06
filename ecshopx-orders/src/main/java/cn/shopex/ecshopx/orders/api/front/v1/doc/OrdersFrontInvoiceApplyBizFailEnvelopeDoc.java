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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 申请发票业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（UserInvoiceCreateService / UserInvoiceCreateTxService）：
 * 参数错误（claims company_id/user_id 缺失或非数字；invoice_limit 非 order/item）；
 * 您有发票申请正在处理，请稍后再试（Redis 防重锁计数>1）；您有发票申请正在处理（同单已有 success/pending/fail/inProgress 申请）；
 * 开票申请有误：{开票类型不能为空|开票类型无效|发票抬头不能为空|企业税号不能为空|请填写电子邮箱或手机号|请选择需要开票的商品}（取第一条）；
 * 订单商品信息不能为空（invoice_item null/空白/解析失败/空数组；多订单模式全部订单无有效行）；
 * 发票申请已关闭，无法开票（租户 invoice_status 关）；订单已取消，无法开票（CANCEL/cancel_status=WAIT_PROCESS，含 NOTPAY 超时合成取消）；
 * 订单未支付，无法开票（NOTPAY 且租户 apply_type=2）；商品已经全部售后，无法开票（无净额>0 行）；
 * 您有售后申请未完成，请完成后申请开票。（aftersales_status 0/1 计数>0）；发票重试次数超过限制，无法继续开票（try_times≥5）；
 * 订单号为{N}的订单不存在（多订单模式 tx 内非 Long/查无/非本人）；
 * 生成发票失败:{原因}（单订单模式兜底，含 未获得发票主键）；开票申请失败：{原因}（多订单模式兜底）。
 * **嵌入 500**：订单号为{N}的订单不存在（单订单模式 getOrderInfo，ResourceException(msg,500)，见 BizFail500 信封）。
 */
@Schema(
		name = "OrdersFrontInvoiceApplyBizFailEnvelope",
		description = "申请发票业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontInvoiceApplyBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontInvoiceApplyBizFailDataDoc data;

	@Schema(name = "OrdersFrontInvoiceApplyBizFailData")
	public static class OrdersFrontInvoiceApplyBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "您有发票申请正在处理")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}