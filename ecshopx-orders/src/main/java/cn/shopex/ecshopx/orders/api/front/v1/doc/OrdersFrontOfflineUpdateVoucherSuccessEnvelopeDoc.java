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
 * 仅 OpenAPI 文档；H5 修改线下付款凭证成功信封（标准 ApiResult，front WxappOrderController.updateOfflineVoucher）。
 * 证据：WxappOfflinePaymentUpdateVoucherService.updateOfflineVoucher → toResponseRow(updated) ——
 * data=更新后重读凭证行 **24 键**（与获取凭证端点同构，复用 OrdersFrontOfflineVoucherData；
 * check_status 重置 0 待处理、bank_account 四键取所选账户快照、pay_fee 决议值、voucher_pic 解码数组）。
 * 副作用：UPDATE offline_payment（账户快照/check_status=0/pay_fee/凭证图/备注/条件付款账户四键/update_time；
 * 0 行 → 422 未查询到更新数据）；UPDATE normal_orders.offline_payment_status=0（0 行 → 422 未查询到更新数据）；
 * 流程日志 publish「线下转账提交」（operator_type=user，operator_id=order.user_id）。无异步第三方调用（日志经端口发布）。
 */
@Schema(name = "OrdersFrontOfflineUpdateVoucherSuccessEnvelope")
public class OrdersFrontOfflineUpdateVoucherSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后凭证行（24 键；check_status=0；voucher_pic 解码数组）")
	public OrdersFrontOfflineVoucherDataDoc data;
}