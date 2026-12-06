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
 * 仅 OpenAPI 文档；H5 修改线下付款凭证请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：WxappOrderController.updateOfflineVoucher → WxappOfflinePaymentUpdateVoucherService.updateOfflineVoucher:66-207。
 * 读取 11 用户键（见字段）。company_id/user_id 由 claims 覆写（≤0 → 真实 401）。
 * **前置校验链**：凭证 selectById 查无/company_id/order_id 不匹配 → 422 凭证不存在；订单查无 → 422 订单不存在；
 * order_status≠NOTPAY → 422 订单已支付，请勿重复操作；pay_type≠offline_pay → 422 订单支付方式错误；
 * 归属（promoter_user_id truthy → order.salesman_id 须等值；否则 order.user_id 须等于 claims.user_id）→ 422 订单用户错误；
 * 凭证 check_status≠2（已拒绝）→ 422 不能修改凭证；收款账户查无 → 422 收款账户不存在。
 * 全部失败 ResourceException → DINGO 嵌入 422（HTTP 仍 200）。
 */
@Schema(
		name = "OrdersFrontOfflineUpdateVoucherBody",
		description = "修改凭证入参（id/order_id/bank_account_id/voucher_pic 必填；仅 check_status=2 已拒绝凭证可改；query/body 等价合并，body 优先）")
public class OrdersFrontOfflineUpdateVoucherBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "凭证自增 ID（**必填**；缺失/空白/\"0\"/非 Long/≤0 → 嵌入 422 凭证id缺少！；查无/租户或订单不匹配 → 422 凭证不存在）",
			example = "1")
	public Object id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "订单号（**必填**；缺失/空白/\"0\"/非 Long/≤0 → 422 订单号缺少！；须与凭证行 order_id 一致）",
			example = "202612070001")
	public Object order_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "收款账户 ID（**必填**；缺失/空白/\"0\"/非 Long/≤0 → 422 收款账户id缺少！；查无（company_id+id）→ 422 收款账户不存在；"
					+ "账户四键快照回写凭证行）",
			example = "1")
	public Object bank_account_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "付款凭证图片（**必填**；数组或 JSON 数组字符串（form 通道）；null/空数组/解析失败/任一元素空白 → 422 凭证图片缺少！；"
					+ "序列化后存储，响应回读为解码数组）",
			example = "[\"https://example.com/voucher/2.jpg\"]")
	public Object voucher_pic;

	@Schema(description = "转账备注（可选；null → 空串；按码点截断 100 字符）", example = "已重新转账")
	public Object transfer_remark;

	@Schema(
			description = "支付金额（分；可选；缺失/空白/非数字（BigDecimal HALF_UP 取整）/≤0/与订单 total_fee 不一致 → **回退订单 total_fee**，不报错）",
			example = "20500")
	public Object pay_fee;

	@Schema(
			description = "推广员 user_id（可选；truthy（非 null/非 0/非空白/非 \"0\"）时归属校验改比 order.salesman_id，"
					+ "不等 → 422 订单用户错误；falsy 时比 order.user_id 与 claims.user_id）",
			example = "0")
	public Object promoter_user_id;

	@Schema(description = "付款账户名（可选；**键出现才更新**；null → 空串，trim）", example = "张三")
	public Object pay_account_name;

	@Schema(description = "付款银行（可选；键出现才更新；null → 空串，trim）", example = "招商银行")
	public Object pay_account_bank;

	@Schema(description = "付款账号（可选；键出现才更新；null → 空串，trim）", example = "6225880000000000")
	public Object pay_account_no;

	@Schema(description = "付款流水单号（可选；键出现才更新；null → 空串，trim）", example = "20261207123456")
	public Object pay_sn;
}