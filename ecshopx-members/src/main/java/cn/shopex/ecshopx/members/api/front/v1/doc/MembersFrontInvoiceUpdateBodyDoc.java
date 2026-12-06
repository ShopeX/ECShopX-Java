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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 修改发票入参（front MembersController.updateInvoice，@FlexibleBody Map）。
 * **不走 merge，仅读 body**；path invoice_id 经 BigDecimal 整数校验（null/空白/小数/<1/非数字 → 422 缺少发票信息id）。
 * invoices_type/name 必填（同添加）；corporate 时 5 键全必填并**全部覆盖**；
 * personal 时 5 键**containsKey 才更新**（可显式传 null 清空，未传保持原值）。
 * is_def：containsKey 且非 null 才处理（Boolean/0/1/"0"/"1" 归一，其他 → 422 默认地址开启错误）；
 * **宽松等于 1（true/1/1.0/"1"/"1.0"）时先把当前用户全部发票 is_def 清 0（含本行，事务内）再置本行**。
 */
@Schema(name = "MembersFrontInvoiceUpdateBody", description = "修改发票入参（invoices_type/name 必填；corporate 5 键必填；personal 按 containsKey 部分更新）")
public class MembersFrontInvoiceUpdateBodyDoc {

	@Schema(description = "抬头类型（必填；personal/corporate；其他/缺失 → 422 请选择抬头类型）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "personal")
	public String invoices_type;

	@Schema(description = "发票抬头（必填；trim 后非空，否则 → 422 请填写发票抬头）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
	public String name;

	@Schema(description = "电话（corporate 必填全覆盖；personal containsKey 才更新，可传 null 清空；无格式校验）",
			nullable = true, example = "13800000000")
	public String telephone;

	@Schema(description = "税号（corporate 必填；personal containsKey 才更新）", nullable = true)
	public String tax_number;

	@Schema(description = "详细地址（corporate 必填；personal containsKey 才更新）", nullable = true)
	public String business_address;

	@Schema(description = "开户银行（corporate 必填；personal containsKey 才更新）", nullable = true)
	public String bank;

	@Schema(description = "银行账号（corporate 必填；personal containsKey 才更新）", nullable = true)
	public String bank_account;

	@Schema(description = "设为默认（可选；containsKey 且非 null 才处理；Boolean/0/1/\"0\"/\"1\" 归一，其他 → 422 默认地址开启错误；"
			+ "宽松等于 1（true/1/1.0/\"1\"/\"1.0\"）→ 先清当前用户全部默认再置本行）",
			example = "1")
	public Object is_def;
}
