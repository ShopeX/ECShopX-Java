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
import java.util.List;

/**
 * 仅 OpenAPI 文档；交易列表成功信封（**标准 ApiResult**，TradeController.getTradelist:55）。
 * data 恒 3 键 total_count/list/datapass_block（AdminTradeListQueryService.getTradelist:255-259）。
 * **JWT company_id ≤0/非法 → 直接空信封（仍 200，不抛 401）**；JWT 属性缺失/非 Map/空 Map → 401 包装信封。
 * 行 camelCase：基础恒 51 键（tradeToListRow:402-456，Trade 域字符串 ID/时间列；
 * discountInfo/couponInfo/initalRequest JSON 解码失败 → null；initalResponse 原文 trim；payDate=timeExpire 格式化 Asia/Shanghai）。
 * 条件键：+6 订单/自配送键（orderId 可 parseLong 且 normal 订单存在，enrichOrderAndOperators:369-399）
 * + distributor_name（distributorId>0 且本公司查有，enrichDistributorNames:309-321）→ 上限 58 键。
 * mobile 遮罩（applyMobileMask:262-276）：datapass_block≠0 → 前3+"******"+第10位起（长度<3 → 全值+"******"，≤9 → 前3+"******"）；
 * 原值 null/空白/"null"/"undefined" → block≠0 空串、block=0 null。
 * total_count 恒 Long（selectCount）；datapass_block 恒 int 0/1。
 * 副作用：无（只读 + 会员手机号 lookup/订单/操作员/店铺名查询）；GET 不触发 @ShopLog。@Activated(routeAlias="order.trade.list")。
 */
@Schema(name = "OrdersTradeListSuccessEnvelope")
public class OrdersTradeListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 3 键）")
	public OrdersTradeListDataDoc data;

	@Schema(name = "OrdersTradeListData")
	public static class OrdersTradeListDataDoc {

		@Schema(description = "总条数（Long；company_id 非法时 0）", example = "1")
		public Long total_count;

		@Schema(description = "交易行数组（camelCase；基础 51 键 + 条件 6 订单键 + 条件 distributor_name；无数据 []）")
		public List<OrdersTradeListRowDoc> list;

		@Schema(description = "DataPass 遮罩开关回显（int 0/1；属性/query x-datapass-block 真值解析）", example = "0")
		public Integer datapass_block;
	}

	/** 交易行（camelCase 基础 51 键 + 条件 7 键）。证据：tradeToListRow:402-456 + Trade 域 + enrich*:324-400/278-322。 */
	@Schema(name = "OrdersTradeListRow", description = "交易行（camelCase；基础恒 51 键，订单命中 +6 键，店铺名查有 +1 键，上限 58 键）")
	public static class OrdersTradeListRowDoc {

		@Schema(description = "优惠信息（**JSON 解码为对象/数组**；null/空白/解码失败 → null）", example = "null")
		public Object discountInfo;

		@Schema(description = "优惠券信息（JSON 解码；null/空白/解码失败 → null）", example = "null")
		public Object couponInfo;

		@Schema(description = "下单原始请求（JSON 解码；null/空白/解码失败 → null）", example = "null")
		public Object initalRequest;

		@Schema(description = "下单原始响应（**字符串原文 trim，不解码**；null/空白 → null）", example = "")
		public String initalResponse;

		@Schema(description = "支付参数（字符串原样，可 null）", example = "")
		public String paymentParams;

		@Schema(description = "交易单号（字符串）", example = "1001")
		public String tradeId;

		@Schema(description = "订单号（字符串）", example = "202311010001")
		public String orderId;

		@Schema(description = "公司 ID（字符串）", example = "1")
		public String companyId;

		@Schema(description = "门店 ID（字符串）", example = "0")
		public String shopId;

		@Schema(description = "店铺 ID（字符串）", example = "1")
		public String distributorId;

		@Schema(description = "经销商 ID（字符串；缺省 \"0\"）", example = "0")
		public String dealerId;

		@Schema(description = "交易来源类型（normal/normal_groups/normal_seckill/normal_community/service/groups/seckill/diposit/order_pay 等）",
				example = "normal")
		public String tradeSourceType;

		@Schema(description = "用户 ID（字符串）", example = "1")
		public String userId;

		@Schema(description = "手机号（加密存储；datapass_block≠0 → 前3+******+第10位起；原值 null/空白/null・undefined 字面量 → block≠0 空串、block=0 null）",
				example = "138******78")
		public String mobile;

		@Schema(description = "openid（可 null）", example = "")
		public String openId;

		@Schema(description = "商户号（可 null）", example = "")
		public String mchId;

		@Schema(description = "货币类型（可 null）", example = "CNY")
		public String feeType;

		@Schema(description = "渠道交易号（缺省 \"0\"）", example = "1101-1")
		public String tradeNo;

		@Schema(description = "交易状态：NOTPAY/SUCCESS/PAYERROR/REFUND 等（大写存储）", example = "SUCCESS")
		public String tradeState;

		@Schema(description = "支付方式（可 null）", example = "wxpayjs")
		public String payType;

		@Schema(description = "支付渠道（缺省空串）", example = "")
		public String payChannel;

		@Schema(description = "渠道 transaction_id（可 null）", example = "")
		public String transactionId;

		@Schema(description = "公众号 appid（可 null）", example = "")
		public String authorizerAppid;

		@Schema(description = "小程序 appid（可 null）", example = "wx1234567890")
		public String wxaAppid;

		@Schema(description = "付款银行（可 null）", example = "CFT")
		public String bankType;

		@Schema(description = "商品描述（可 null）", example = "示例商品")
		public String body;

		@Schema(description = "商品详情（可 null）", example = "示例商品")
		public String detail;

		@Schema(description = "交易开始时间（字符串；legacy Unix 秒或日期时间串）", example = "1700000000")
		public String timeStart;

		@Schema(description = "交易结束时间（字符串；可 null）", example = "1700003600")
		public String timeExpire;

		@Schema(description = "分账成员 JSON 字符串（原样；缺省空串）", example = "")
		public String divMembers;

		@Schema(description = "adapay 手续费模式（缺省空串）", example = "")
		public String adapayFeeMode;

		@Schema(description = "adapay 分账状态（可 null）", example = "")
		public String adapayDivStatus;

		@Schema(description = "计价币种（缺省 CNY）", example = "CNY")
		public String curFeeType;

		@Schema(description = "汇率（Float；缺省 1.0）", example = "1.0")
		public Float curFeeRate;

		@Schema(description = "币种符号（缺省 ￥）", example = "￥")
		public String curFeeSymbol;

		@Schema(description = "bspay 请求日期（可 null）", example = "")
		public String bspayReqDate;

		@Schema(description = "bspay 分账成员 JSON 字符串（缺省空串）", example = "")
		public String bspayDivMembers;

		@Schema(description = "bspay 分账状态（可 null）", example = "")
		public String bspayDivStatus;

		@Schema(description = "bspay 手续费模式（可 null）", example = "")
		public String bspayFeeMode;

		@Schema(description = "总金额（分；缺省 0）", example = "90")
		public Integer totalFee;

		@Schema(description = "优惠金额（分；缺省 0）", example = "0")
		public Integer discountFee;

		@Schema(description = "实付金额（分；缺省 0）", example = "90")
		public Integer payFee;

		@Schema(description = "已退款金额（分；缺省 0）", example = "0")
		public Integer refundedFee;

		@Schema(description = "adapay 手续费（分；缺省 0）", example = "0")
		public Integer adapayFee;

		@Schema(description = "优惠券金额（分；缺省 0）", example = "0")
		public Integer couponFee;

		@Schema(description = "计价实付金额（分；缺省 0）", example = "0")
		public Integer curPayFee;

		@Schema(description = "bspay 手续费（分；缺省 0）", example = "0")
		public Integer bspayFee;

		@Schema(description = "商户 ID（Long；缺省 0）", example = "0")
		public Long merchantId;

		@Schema(description = "供应商 ID（Integer；缺省 0）", example = "0")
		public Integer supplierId;

		@Schema(description = "是否已结算（Boolean；缺省 false）", example = "false")
		public Boolean isSettled;

		@Schema(description = "支付时间（timeExpire 格式化 yyyy-MM-dd HH:mm:ss Asia/Shanghai；纯数字 ≥13 位按毫秒否则秒；"
				+ "空白/null・undefined 字面量/解析失败 → 空串）", example = "2023-11-15 07:33:20")
		public String payDate;

		@Schema(description = "【条件键：orderId 可 parseLong 且本公司 normal 订单存在】收货方式（缺省 logistics）", example = "logistics")
		public String receipt_type;

		@Schema(description = "【条件键：同上】自配送配送费（订单 self_delivery_fee；缺省 0）", example = "0")
		public Integer self_delivery_fee;

		@Schema(description = "【条件键：同上】自配送操作员 ID（订单值，null → 0）", example = "0")
		public Long self_delivery_operator_id;

		@Schema(description = "【条件键：同上】自配送操作员手机号（id≤0/查无/字段 null → 空串；不脱敏）", example = "")
		public String self_delivery_operator_mobile;

		@Schema(description = "【条件键：同上】自配送操作员用户名（id≤0/查无/字段 null → 空串）", example = "")
		public String self_delivery_operator_name;

		@Schema(description = "【条件键：同上】订单持有人", example = "self")
		public String order_holder;

		@Schema(description = "【条件键：distributorId>0 且本公司店铺查有】店铺名称（查无则本键缺失）", example = "示例店铺")
		public String distributor_name;
	}
}