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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；支付完结异常退款响应实体（运行时直接序列化 {@code AftersalesRefund} 实体，
 * Jackson camelCase 字段名，此处按序列化输出名声明文档字段；33 字段与实体一一对应）。
 * 成功打款后 refund_status=SUCCESS、refunded_fee/refunded_point=应退值、refund_success_time/refund_id 写入；
 * 已 SUCCESS 幂等返回原行。
 */
@Schema(name = "RefundAbnormalEntity", description = "退款单实体（33 字段，Jackson camelCase 原样）")
public class RefundAbnormalEntityDoc {

	@Schema(description = "申请退款单号", example = "202311270000001")
	public Long refundBn;

	@Schema(description = "售后单号（异常退款单可为 null）", nullable = true, example = "202311270000001")
	public Long aftersalesBn;

	@Schema(description = "订单号", example = "1001")
	public Long orderId;

	@Schema(description = "支付单号", example = "tx1")
	public String tradeId;

	@Schema(description = "公司 id", example = "1")
	public Long companyId;

	@Schema(description = "供应商 id", example = "0")
	public Long supplierId;

	@Schema(description = "用户 id", example = "5")
	public Long userId;

	@Schema(description = "门店 id", nullable = true, example = "0")
	public Long shopId;

	@Schema(description = "店铺 id（0=平台自营）", example = "0")
	public Long distributorId;

	@Schema(description = "退款类型：0 售后申请退款 / 1 取消订单退款 / 2 拒收订单退款", example = "1")
	public String refundType;

	@Schema(description = "退款渠道：offline 线下退款 / original 原路返回", example = "original")
	public String refundChannel;

	@Schema(description = "退款状态：READY 未审核 / AUDIT_SUCCESS 审核成功待退款 / SUCCESS 退款成功 / REFUSE 退款驳回 / CANCEL 撤销退款 / REFUNDCLOSE 退款关闭 / PROCESSING 处理中或等待到账 / CHANGE 退款异常 / PAY_AFTER_CANCEL 逾期支付待人工审批 / DUP_PAY 重复支付待人工审批。本接口成功后为 SUCCESS", example = "SUCCESS")
	public String refundStatus;

	@Schema(description = "应退金额（分，非积分支付）", example = "100")
	public Integer refundFee;

	@Schema(description = "实退金额（分；成功后=应退金额）", example = "100")
	public Integer refundedFee;

	@Schema(description = "应退积分", example = "0")
	public Integer refundPoint;

	@Schema(description = "实退积分（成功后=应退积分）", example = "0")
	public Integer refundedPoint;

	@Schema(description = "退还（下单获得的）积分", example = "0")
	public Integer returnPoint;

	@Schema(description = "是否退运费：0 不退 / 1 退", example = "0")
	public Integer returnFreight;

	@Schema(description = "支付方式（同对应支付单，可为空）", nullable = true, example = "")
	public String payType;

	@Schema(description = "货币类型", nullable = true, example = "CNY")
	public String currency;

	@Schema(description = "退款备注", nullable = true)
	public String refundsMemo;

	@Schema(description = "退款成功时间（Unix 秒；成功时写入）", nullable = true, example = "1700000000")
	public Long refundSuccessTime;

	@Schema(description = "商户/渠道返回退款单号（成功时写入，可为空串）", nullable = true, example = "")
	public String refundId;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer createTime;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer updateTime;

	@Schema(description = "系统配置货币类型", nullable = true, example = "CNY")
	public String curFeeType;

	@Schema(description = "系统配置货币汇率（4 位小数）", example = "1.0")
	public Double curFeeRate;

	@Schema(description = "系统配置货币符号", nullable = true, example = "￥")
	public String curFeeSymbol;

	@Schema(description = "系统货币支付金额（字符串）", example = "100")
	public String curPayFee;

	@Schema(description = "汇付订单 id", nullable = true)
	public String hfOrderId;

	@Schema(description = "商户 id", example = "0")
	public Long merchantId;

	@Schema(description = "退运费（分）", example = "0")
	public Integer freight;

	@Schema(description = "运费类型", example = "cash")
	public String freightType;
}
