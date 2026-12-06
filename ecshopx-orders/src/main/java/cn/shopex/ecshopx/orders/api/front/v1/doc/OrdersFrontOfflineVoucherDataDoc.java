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
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 获取线下付款凭证 data 行（**24 键**）。
 * 证据：WxappOfflinePaymentUploadVoucherService.toResponseRow:285-304 ——
 * OfflinePayment 域（offline_payment 表）经 SNAKE_CASE Jackson 转换全字段输出（24 列，类型见域声明），
 * voucher_pic 覆写为**解码后的数组**（存储 JSON 数组字符串；null/空串/解析失败 → []）。
 * 与后台订单线下支付行（OrdersOfflinePaymentRow，voucher_pic 原始字符串）不同，本行 voucher_pic 恒数组。
 */
@Schema(name = "OrdersFrontOfflineVoucherData", description = "线下付款凭证行（24 键；voucher_pic 解码数组）")
public class OrdersFrontOfflineVoucherDataDoc {

	@Schema(description = "自增 ID", example = "1")
	public Long id;

	@Schema(description = "订单号", example = "202612070001")
	public Long order_id;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "用户 ID（订单买家）", example = "101")
	public Long user_id;

	@Schema(description = "门店 ID（缺省 0）", example = "0")
	public Long shop_id;

	@Schema(description = "分销商 ID（缺省 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "订单金额（分）", example = "20500")
	public Long total_fee;

	@Schema(description = "支付金额（分）", example = "20500")
	public Long pay_fee;

	@Schema(description = "审核状态：0 待处理 / 1 已审核 / 2 已拒绝 / 9 已取消", allowableValues = {"0", "1", "2", "9"}, example = "0")
	public Integer check_status;

	@Schema(description = "收款账户 ID", example = "1")
	public Long bank_account_id;

	@Schema(description = "收款账户名称", example = "示例科技有限公司")
	public String bank_account_name;

	@Schema(description = "银行账号", example = "6222020000000000000")
	public String bank_account_no;

	@Schema(description = "开户银行", example = "中国工商银行")
	public String bank_name;

	@Schema(description = "银联号", example = "102100000013")
	public String china_ums_no;

	@Schema(description = "付款账户名（可 null）", example = "张三")
	public String pay_account_name;

	@Schema(description = "付款银行（可 null）", example = "招商银行")
	public String pay_account_bank;

	@Schema(description = "付款账号（可 null）", example = "6225880000000000")
	public String pay_account_no;

	@Schema(description = "付款流水单号（可 null）", example = "20261207123456")
	public String pay_sn;

	@Schema(
			description = "付款凭证图片（**解码后的数组**；存储 JSON 数组字符串，null/空串/解析失败 → []）",
			example = "[\"https://example.com/voucher/1.jpg\"]")
	public List<Object> voucher_pic;

	@Schema(description = "转账备注（可 null）", example = "")
	public String transfer_remark;

	@Schema(description = "审核人（可 null）", example = "")
	public String operator_name;

	@Schema(description = "审核备注（可 null）", example = "")
	public String remark;

	@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒；可 null）", example = "1765123200")
	public Integer update_time;
}