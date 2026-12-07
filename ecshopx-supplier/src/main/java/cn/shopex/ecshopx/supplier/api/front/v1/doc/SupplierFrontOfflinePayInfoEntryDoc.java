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

package cn.shopex.ecshopx.supplier.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

/**
 * 仅 OpenAPI 文档；线下支付信息条目（**响应根为数组，无 ApiResult 信封**，supplier front
 * SupplierOrderController.getOfflinePayInfo → SupplierOrderOfflinePayInfoServiceImpl）。
 *
 * <p>按订单行的 supplier_id 归并（**行 id 升序决定数组顺序**，supplier_id 为 null 归入 0）：
 * total_fee = 该供应商所有行金额（分 → 元，HALF_UP 2 位）**加上首行时一次性计入的该供应商运费**
 * （normal_orders_rel_supplier.freight_fee &gt;0 时；后续行不再重复加运费）。
 *
 * <p>bank_name/bank_account 取 supplier 表（按 operator_id = supplier_id 匹配）；
 * **供应商查无或字段空白时分别回落 i18n「未知银行」/「未知账号」**。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "SupplierFrontOfflinePayInfoEntry",
		description = "线下支付信息条目（按供应商归并；total_fee 含一次性运费）")
public class SupplierFrontOfflinePayInfoEntryDoc {

	@Schema(
			description = "应付金额（**元，BigDecimal 2 位小数**；该供应商行金额合计 + 一次性运费；行金额为 null 记 0.00）",
			example = "128.50")
	public BigDecimal total_fee;

	@Schema(description = "供应商 ID（订单行 supplier_id；**为 null 时归并为 0**）", example = "3")
	public Integer supplier_id;

	@Schema(description = "收款银行（supplier.bank_name；查无/空白 → 「未知银行」）", example = "示例银行")
	public String bank_name;

	@Schema(description = "收款账号（supplier.bank_account；查无/空白 → 「未知账号」）", example = "6222000000000000")
	public String bank_account;
}