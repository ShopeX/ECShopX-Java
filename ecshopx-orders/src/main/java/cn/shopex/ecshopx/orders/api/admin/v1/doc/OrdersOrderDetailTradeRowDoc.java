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
 * 仅 OpenAPI 文档；订单详情交易行（**PHP parity camelCase 终态 51 键**）。
 * 证据：AdminOrderDetailPayloadMaps.tradeToMap（trade 表 50 snake 键，类型见 CommunityOrderTradeRow 同源验证）
 * → OrderTradeInfoPhpParityMaps.tradeSnakeToPhpCamel:36-95（50 键 camel 重写 + payDate 追加；
 * discountInfo/couponInfo JSON 解码〔字符串→任意 JSON，空白/失败→null〕；merchantId 字符串化 null→"0"；
 * curFeeRate 整数值→int；payDate=time_expire 格式化 yyyy-MM-dd HH:mm:ss，null/≤0→""，毫秒自动/1000）。
 * tradeInfo=time_expire/time_start 倒序首条（无交易 {}）；tradeList=trade_state=SUCCESS 子集。
 */
@Schema(name = "OrdersOrderDetailTradeRow", description = "交易行（camelCase 51 键；tradeInfo 无交易时 {}）")
public class OrdersOrderDetailTradeRowDoc {

	@Schema(description = "交易单号（trade_id）", example = "tx1")
	public String tradeId;

	@Schema(description = "订单号（字符串）", example = "202311010001")
	public String orderId;

	@Schema(description = "门店 ID（字符串）", example = "0")
	public String shopId;

	@Schema(description = "用户 ID（字符串）", example = "1")
	public String userId;

	@Schema(description = "手机号", example = "13800000000")
	public String mobile;

	@Schema(description = "openid", example = "")
	public String openId;

	@Schema(description = "优惠信息（discount_info 存储 JSON 解码为任意 JSON；空白/解码失败 → null）", example = "[]")
	public Object discountInfo;

	@Schema(description = "商户号", example = "")
	public String mchId;

	@Schema(description = "总金额（分）", example = "90")
	public Integer totalFee;

	@Schema(description = "优惠金额（分）", example = "0")
	public Integer discountFee;

	@Schema(description = "货币类型", example = "CNY")
	public String feeType;

	@Schema(description = "实付金额（分）", example = "90")
	public Integer payFee;

	@Schema(description = "渠道交易号", example = "")
	public String tradeNo;

	@Schema(description = "交易状态：NOTPAY/SUCCESS/PAYERROR 等", example = "SUCCESS")
	public String tradeState;

	@Schema(description = "支付方式", example = "wechat")
	public String payType;

	@Schema(description = "渠道 transaction_id", example = "")
	public String transactionId;

	@Schema(description = "小程序 appid", example = "wx1234567890")
	public String wxaAppid;

	@Schema(description = "银行类型", example = "")
	public String bankType;

	@Schema(description = "商品描述", example = "")
	public String body;

	@Schema(description = "商品详情", example = "")
	public String detail;

	@Schema(description = "交易开始时间（字符串）", example = "20231101120000")
	public String timeStart;

	@Schema(description = "交易完成/过期时间（字符串）", example = "20231101120100")
	public String timeExpire;

	@Schema(description = "公司 ID（字符串）", example = "1")
	public String companyId;

	@Schema(description = "公众号 appid", example = "")
	public String authorizerAppid;

	@Schema(description = "当前币种类型", example = "CNY")
	public String curFeeType;

	@Schema(description = "当前币种汇率（整数值归一 int，否则原浮点）", example = "1")
	public Object curFeeRate;

	@Schema(description = "当前币种符号", example = "￥")
	public String curFeeSymbol;

	@Schema(description = "当前币种实付（分）", example = "90")
	public Integer curPayFee;

	@Schema(description = "分销商 ID（字符串）", example = "0")
	public String distributorId;

	@Schema(description = "交易来源类型", example = "")
	public String tradeSourceType;

	@Schema(description = "券金额（分）", example = "0")
	public Integer couponFee;

	@Schema(description = "券信息（coupon_info 存储 JSON 解码为任意 JSON；空白/解码失败 → null）", example = "[]")
	public Object couponInfo;

	@Schema(description = "渠道原始请求（原样透传）", example = "")
	public String initalRequest;

	@Schema(description = "渠道原始响应（原样透传）", example = "")
	public String initalResponse;

	@Schema(description = "支付渠道", example = "wx_lite")
	public String payChannel;

	@Schema(description = "分账成员（存储原样）", example = "")
	public String divMembers;

	@Schema(description = "已退金额（分）", example = "0")
	public Integer refundedFee;

	@Schema(description = "adapay 费用模式", example = "")
	public String adapayFeeMode;

	@Schema(description = "adapay 分账状态", example = "")
	public String adapayDivStatus;

	@Schema(description = "adapay 费用（分）", example = "0")
	public Integer adapayFee;

	@Schema(description = "经销商 ID（字符串）", example = "0")
	public String dealerId;

	@Schema(description = "商户 ID（**字符串化**，null → \"0\"）", example = "0")
	public String merchantId;

	@Schema(description = "是否已结算", example = "false")
	public Boolean isSettled;

	@Schema(description = "支付参数（存储原样）", example = "")
	public String paymentParams;

	@Schema(description = "供应商 ID", example = "0")
	public Integer supplierId;

	@Schema(description = "bspay 分账状态", example = "")
	public String bspayDivStatus;

	@Schema(description = "bspay 请求日期", example = "")
	public String bspayReqDate;

	@Schema(description = "bspay 分账成员（存储原样）", example = "")
	public String bspayDivMembers;

	@Schema(description = "bspay 费用模式", example = "")
	public String bspayFeeMode;

	@Schema(description = "bspay 费用（分）", example = "0")
	public Integer bspayFee;

	@Schema(description = "支付日期（time_expire 格式化 yyyy-MM-dd HH:mm:ss；null/≤0 → 空串；毫秒自动 /1000）", example = "2023-11-01 12:01:00")
	public String payDate;
}
