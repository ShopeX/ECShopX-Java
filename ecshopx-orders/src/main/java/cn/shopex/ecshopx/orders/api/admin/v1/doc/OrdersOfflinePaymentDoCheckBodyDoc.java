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
 * 仅 OpenAPI 文档；线下转账审核请求体（OfflinePaymentController.doCheck:114-133——**仅读 @FlexibleBody body，
 * query/form 参数不参与**，与同控制器其他端点不同）。校验证据 OfflinePaymentDoCheckService.doCheck:103-145：
 * id 宽松 parseLong ≤0 → 422「审核参数错误」；order_id trim 空白/\"0\"/非数字 → 422「审核参数错误」；
 * check_status 宽松 parseInt 须 1（通过）/2（拒绝），否则 422「审核状态错误」；
 * check_status=2 时 remark 必填（空白 → 422「请输入审核说明」；按码点截断 500）；
 * bank_account_id 宽松 parseLong ≤0/非法 → 422「请输入收款账户id」；pay_fee **键必须存在**且可 BigDecimal（否则 422「转账金额必须是数字」；
 * 通过时 HALF_UP 取整存分）。bank_account_name/bank_account_no/bank_name/china_ums_no 即使传入也会被收款账户行覆写（:174-177），不列为请求字段。
 * 其余 6 键仅通过（cs=1）时按 containsKey 持久化（null → 置 null；Map/Collection/数组 → JSON 字符串）。
 */
@Schema(name = "OrdersOfflinePaymentDoCheckBody")
public class OrdersOfflinePaymentDoCheckBodyDoc {

	@Schema(description = "线下转账单 ID（**必填**；宽松 parseLong，缺失/非法/≤0 → 422「审核参数错误」）", example = "1")
	public Object id;

	@Schema(description = "订单号（**必填**；trim 空白/\"0\"/非数字 → 422「审核参数错误」；须与转账单 order_id 一致，否则 422「审核数据不存在」）", example = "202311010001")
	public Object order_id;

	@Schema(description = "审核状态（**必填**；1 通过 / 2 拒绝；宽松 parseInt，其他值 → 422「审核状态错误」）", example = "1")
	public Object check_status;

	@Schema(description = "审核说明（check_status=2 时**必填**，空白 → 422「请输入审核说明」，按码点截断 500；cs=1 时可选持久化）", example = "凭证不清晰")
	public Object remark;

	@Schema(description = "收款账户 ID（**必填**；宽松 parseLong，缺失/非法/≤0 → 422「请输入收款账户id」；公司内查无 → 422「收款账户不存在」）", example = "1")
	public Object bank_account_id;

	@Schema(
			description = "转账金额（**键必须存在**；可 BigDecimal 解析，缺失/null/空白/非法 → 422「转账金额必须是数字」；通过时 HALF_UP 取整以分存储）",
			example = "9900")
	public Object pay_fee;

	@Schema(description = "付款账户名（可选；仅通过时持久化；null → 置 null）", example = "张三")
	public Object pay_account_name;

	@Schema(description = "付款银行（可选；仅通过时持久化）", example = "招商银行")
	public Object pay_account_bank;

	@Schema(description = "付款账号（可选；仅通过时持久化）", example = "6222020200112233445")
	public Object pay_account_no;

	@Schema(description = "付款流水单号（可选；仅通过时持久化）", example = "20231101123456")
	public Object pay_sn;

	@Schema(description = "付款凭证图片（可选；仅通过时持久化；数组/Map → JSON 字符串存储）", example = "[\"https://cdn.example.com/voucher.jpg\"]")
	public Object voucher_pic;

	@Schema(description = "转账备注（可选；仅通过时持久化）", example = "货款")
	public Object transfer_remark;
}