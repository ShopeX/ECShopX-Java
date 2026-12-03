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
 * 仅 OpenAPI 文档；线下转账详情 data（OfflinePaymentGetInfoService.getInfo:81-175）。
 * 基底 = offline_payment 行 SNAKE_CASE 全 24 键（同 OrdersOfflinePaymentRow），但 **voucher_pic 覆写为解码数组**
 * （null/空串/解码失败 → []），并追加 2 键：order_info / tradeInfo（**camelCase 键名，PHP parity**）。
 * order_info = buildOrderBundle(checkaftersales=false) orderInfo（153 键，与 OrdersFapiaolistOrderInfo 同源）
 * + parity  enrichment：distributor_name/distributor_info（店铺 73 键 simple 行或自营占位；平台 is_refund_freight=0 覆写；
 * review_status Boolean→0/1）、offline_pay_name（条件 pay_type=offline_pay，Redis zh-CN 设置）、
 * app_pay_type_desc 覆写（配置映射优先，空/{} → 「微信小程序」）、delivery_type=new 三键兜底。
 * tradeInfo = 最新交易行 **camelCase 51 键**（OrderTradeInfoPhpParityMaps.tradeSnakeToPhpCamel，见 OrdersOrderDetailTradeRow）；
 * **无交易 → []（空数组，非 {}）**。
 * 注意：service 形参 companyId @SuppressWarnings("unused")——数据公司取转账单行 company_id（JWT company 仅鉴权）。
 */
@Schema(name = "OrdersOfflinePaymentGetInfoData", description = "线下转账详情（26 键 = 24 行键〔voucher_pic 数组化〕+ order_info + tradeInfo）")
public class OrdersOfflinePaymentGetInfoDataDoc {

	@Schema(description = "自增 ID", example = "1")
	public Long id;

	@Schema(description = "订单号", example = "202311010001")
	public Long order_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "用户 ID", example = "1")
	public Long user_id;

	@Schema(description = "门店 ID（缺省 0）", example = "0")
	public Long shop_id;

	@Schema(description = "分销商 ID（缺省 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "订单金额（分）", example = "9900")
	public Long total_fee;

	@Schema(description = "支付金额（分）", example = "9900")
	public Long pay_fee;

	@Schema(description = "审核状态：0 待处理 / 1 已审核 / 2 已拒绝 / 9 已取消", example = "0")
	public Integer check_status;

	@Schema(description = "收款账户 ID", example = "1")
	public Long bank_account_id;

	@Schema(description = "收款账户名称", example = "示例公司")
	public String bank_account_name;

	@Schema(description = "银行账号", example = "6222020200112233445")
	public String bank_account_no;

	@Schema(description = "开户银行", example = "招商银行上海分行")
	public String bank_name;

	@Schema(description = "银联号（可 null）", example = "102290000000")
	public String china_ums_no;

	@Schema(description = "付款账户名（可 null）", example = "张三")
	public String pay_account_name;

	@Schema(description = "付款银行（可 null）", example = "招商银行")
	public String pay_account_bank;

	@Schema(description = "付款账号（可 null）", example = "6222020200112233445")
	public String pay_account_no;

	@Schema(description = "付款流水单号（可 null）", example = "20231101123456")
	public String pay_sn;

	@Schema(description = "付款凭证图片（**解码数组**；存储 null/空串/解码失败 → []）", example = "[\"https://cdn.example.com/voucher.jpg\"]")
	public List<Object> voucher_pic;

	@Schema(description = "转账备注（可 null）", example = "货款")
	public String transfer_remark;

	@Schema(description = "审核人（可 null）", example = "13800000000")
	public String operator_name;

	@Schema(description = "审核备注（可 null）", example = "凭证不清晰")
	public String remark;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒；可 null）", example = "1700000000")
	public Integer update_time;

	@Schema(
			description =
					"订单信息（156 键上限，见 OrdersOfflinePaymentGetInfoOrderInfo：153 同源 + distributor_name/distributor_info/offline_pay_name）")
	public OrdersOfflinePaymentGetInfoOrderInfoDoc order_info;

	@Schema(
			description = "最新交易行（**camelCase 51 键**，见 OrdersOrderDetailTradeRow；time_expire/time_start 倒序首条；**无交易 → []**）")
	public OrdersOrderDetailTradeRowDoc tradeInfo;
}