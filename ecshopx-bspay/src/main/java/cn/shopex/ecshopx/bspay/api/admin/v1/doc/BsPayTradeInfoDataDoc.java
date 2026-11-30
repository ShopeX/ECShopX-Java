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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；交易单详情 data，对应 {@code BspayTradeInfoService.getTradeInfo}：
 * trade 48 键（移除 inital_request/inital_response 后 46）+ username/refund_list/div_fee_info/
 * distributor_name/mer_name。查无交易时 data 为 []。
 */
@Schema(name = "BsPayTradeInfoData", description = "交易单详情（46 trade 键 + 5 派生键；查无时整个 data 为 []）")
public class BsPayTradeInfoDataDoc {

	@Schema(description = "交易单号", example = "tx1")
	public String trade_id;

	@Schema(description = "订单 id", example = "1001")
	public String order_id;

	@Schema(description = "公司 id（字符串）", example = "1")
	public String company_id;

	@Schema(description = "门店 id（字符串）", example = "0")
	public String shop_id;

	@Schema(description = "店铺 id（字符串）", example = "0")
	public String distributor_id;

	@Schema(description = "经销商 id（字符串，缺省 \"0\"）", example = "0")
	public String dealer_id;

	@Schema(description = "交易来源类型（如 membercard/depositRecharge）", example = "shop")
	public String trade_source_type;

	@Schema(description = "会员 id（字符串）", example = "5")
	public String user_id;

	@Schema(description = "手机号", nullable = true, example = "13800138000")
	public String mobile;

	@Schema(description = "open_id", nullable = true)
	public String open_id;

	@Schema(description = "优惠信息", nullable = true)
	public String discount_info;

	@Schema(description = "商户号", nullable = true)
	public String mch_id;

	@Schema(description = "总金额（分）", example = "100")
	public Integer total_fee;

	@Schema(description = "优惠金额（分）", example = "0")
	public Integer discount_fee;

	@Schema(description = "币种", nullable = true, example = "CNY")
	public String fee_type;

	@Schema(description = "实付金额（分）", example = "100")
	public Integer pay_fee;

	@Schema(description = "交易流水号（MMdd-序号；缺省 \"0\"）", example = "1127-1")
	public String trade_no;

	@Schema(
			description =
					"交易状态：有聚合支付行时取聚合派生态（SUCCESS/部分退款/全额退款等），否则库值"
							+ "（NOTPAY/SUCCESS/PAYERROR）",
			example = "SUCCESS")
	public String trade_state;

	@Schema(description = "支付方式（bspay 等）", example = "bspay")
	public String pay_type;

	@Schema(description = "支付渠道（wx_lite/wx_pub/alipay/alipay_wap/alipay_qr）", example = "wx_lite")
	public String pay_channel;

	@Schema(description = "渠道交易号", nullable = true, example = "tx1")
	public String transaction_id;

	@Schema(description = "授权 appid", nullable = true)
	public String authorizer_appid;

	@Schema(description = "小程序 appid", nullable = true)
	public String wxa_appid;

	@Schema(description = "付款银行", nullable = true, example = "ALIPAY")
	public String bank_type;

	@Schema(description = "商品描述", nullable = true)
	public String body;

	@Schema(description = "商品详情", nullable = true)
	public String detail;

	@Schema(description = "交易开始时间（字符串）", nullable = true)
	public String time_start;

	@Schema(description = "交易完成/过期时间（Unix 秒字符串）", nullable = true, example = "1700000000")
	public String time_expire;

	@Schema(description = "分账方 JSON（字符串原样）", example = "")
	public String div_members;

	@Schema(description = "已退金额（分）", example = "0")
	public Integer refunded_fee;

	@Schema(description = "adapay 手续费模式 I/O", example = "I")
	public String adapay_fee_mode;

	@Schema(description = "adapay 手续费（分）", example = "0")
	public Integer adapay_fee;

	@Schema(description = "adapay 分账状态（如 DIVED）", nullable = true)
	public String adapay_div_status;

	@Schema(description = "当前币种（缺省 CNY）", example = "CNY")
	public String cur_fee_type;

	@Schema(description = "汇率（缺省 1.0）", example = "1.0")
	public Float cur_fee_rate;

	@Schema(description = "币种符号（缺省 ￥）", example = "￥")
	public String cur_fee_symbol;

	@Schema(description = "当前币种实付（分）", example = "100")
	public Integer cur_pay_fee;

	@Schema(description = "券金额（分）", example = "0")
	public Integer coupon_fee;

	@Schema(description = "券信息", nullable = true)
	public String coupon_info;

	@Schema(description = "商户 id", example = "0")
	public Long merchant_id;

	@Schema(description = "是否已结算", example = "false")
	public Boolean is_settled;

	@Schema(description = "支付参数（JSON 字符串原样）", nullable = true)
	public String payment_params;

	@Schema(description = "供应商 id", example = "0")
	public Integer supplier_id;

	@Schema(description = "BSPay 请求日期", nullable = true)
	public String bspay_req_date;

	@Schema(description = "BSPay 分账方 JSON", example = "")
	public String bspay_div_members;

	@Schema(description = "BSPay 分账状态", nullable = true)
	public String bspay_div_status;

	@Schema(description = "BSPay 手续费模式", nullable = true)
	public String bspay_fee_mode;

	@Schema(description = "BSPay 手续费（分）", example = "0")
	public Integer bspay_fee;

	// ── 派生键 ──

	@Schema(description = "会员姓名（members_info.username；查无空串）", example = "李四")
	public String username;

	@ArraySchema(
			schema = @Schema(implementation = BsPayTradeInfoRefundRowDoc.class),
			arraySchema = @Schema(description = "退款片段列表（aftersales_refund 按 trade_id）；无为 []"))
	public List<BsPayTradeInfoRefundRowDoc> refund_list;

	@Schema(
			description =
					"分账汇总（BspayDivFeeInfoAssembler）：无分账行 {total_div_fee:0,list:[]}；有行 {total_div_fee,"
							+ "created,list:{total_count,list:[行 13 键 + 条件 username，见 BsPayTradeInfoDivFeeRow]}}；"
							+ "非 admin JWT 仅看本 operator_type 分账行；total_div_fee 为该交易全部分账行求和（不受 JWT 过滤）",
			example = "{\"total_div_fee\":1,\"created\":1700000000,\"list\":{\"total_count\":1,"
					+ "\"list\":[{\"id\":1,\"trade_id\":\"tx1\",\"order_id\":\"1001\","
					+ "\"company_id\":\"1\",\"distributor_id\":\"0\",\"supplier_id\":0,"
					+ "\"operator_type\":\"admin\",\"pay_fee\":100,\"div_fee\":1,\"huifu_id\":null,"
					+ "\"merchant_id\":\"0\",\"created\":1700000000,\"updated\":1700000000,"
					+ "\"username\":\"总部\"}]}}")
	public Object div_fee_info;

	@Schema(description = "店铺名称（distributor_id≤0/查无为「自营」）", example = "自营")
	public String distributor_name;

	@Schema(description = "主商户名称（租户进件 mer_name；查无 \"-\"）", example = "示例科技有限公司")
	public String mer_name;
}