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
 * 仅 OpenAPI 文档；H5 添加发票入参（front MembersController.createInvoice，@FlexibleBody Map）。
 * **不走 merge，仅读 body**（query 不参与）。
 * invoices_type 枚举 personal/corporate；corporate 时 telephone/tax_number/business_address/bank/bank_account 全必填。
 * is_def 归一：Boolean/0/1/"0"/"1" → 0/1，其他 → 422 默认地址开启错误；
 * 首张发票强制 is_def=1；is_def=1 时旧默认全部清 0（事务内）。
 */
@Schema(name = "MembersFrontInvoiceCreateBody", description = "添加发票入参（invoices_type/name 必填；corporate 另 5 键必填）")
public class MembersFrontInvoiceCreateBodyDoc {

	@Schema(description = "抬头类型（必填；personal 个人 / corporate 企业；其他/缺失 → 422 请选择抬头类型）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "personal")
	public String invoices_type;

	@Schema(description = "发票抬头（必填；trim 后非空，否则 → 422 请填写发票抬头）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
	public String name;

	@Schema(description = "电话（corporate 必填，缺失 → 422 请填写正确的手机号；personal 可选，缺省 null；**无格式校验**）",
			example = "13800000000")
	public String telephone;

	@Schema(description = "税号（corporate 必填，缺失 → 422 请填写税号；personal 可选）")
	public String tax_number;

	@Schema(description = "详细地址（corporate 必填，缺失 → 422 请填写详细地址；personal 可选）")
	public String business_address;

	@Schema(description = "开户银行（corporate 必填，缺失 → 422 请填写银行；personal 可选）")
	public String bank;

	@Schema(description = "银行账号（corporate 必填，缺失 → 422 请填写银行账号；personal 可选）")
	public String bank_account;

	@Schema(description = "设为默认（可选；Boolean/0/1/\"0\"/\"1\" 归一 0/1，其他 → 422 默认地址开启错误；缺省 0；"
			+ "**首张发票强制 1**；置 1 时旧默认全部清 0）",
			example = "1")
	public Object is_def;
}
