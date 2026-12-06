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
 * 仅 OpenAPI 文档；H5 上传线下付款凭证成功信封（标准 ApiResult，front WxappOrderController.uploadOfflineVoucher）。
 * 证据：WxappOfflinePaymentUploadVoucherService.uploadOfflineVoucher → toResponseRow(entity) ——
 * data=新建凭证行 **24 键**（与获取/修改凭证同构，复用 OrdersFrontOfflineVoucherData；
 * id=INSERT 自增回填、check_status=0 待处理、user_id/shop_id/distributor_id/total_fee 取订单行、
 * bank_account 四键取所选账户快照、pay_fee 决议值、voucher_pic 解码数组）。
 * 副作用：INSERT offline_payment；UPDATE normal_orders.offline_payment_status=0（0 行 → 422 未查询到更新数据）；
 * 流程日志 publish「线下转账提交」（operator_type=user，operator_id=order.user_id）。
 */
@Schema(name = "OrdersFrontOfflineUploadVoucherSuccessEnvelope")
public class OrdersFrontOfflineUploadVoucherSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建凭证行（24 键；check_status=0；voucher_pic 解码数组）")
	public OrdersFrontOfflineVoucherDataDoc data;
}