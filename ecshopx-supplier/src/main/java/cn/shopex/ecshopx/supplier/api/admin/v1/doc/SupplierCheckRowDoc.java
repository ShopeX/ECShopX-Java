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


package cn.shopex.ecshopx.supplier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；审核供应商成功 data 行形态（SupplierCheckService.toSnakeCaseResponseMap，**恒 15 键**）。
 * **data 双形态**：更新命中且重查存在 → 本行对象；**UPDATE 影响 0 行（ID 不存在/跨公司）或重查 null → data=true（布尔，仍成功）**。
 */
@Schema(name = "SupplierCheckRow")
public class SupplierCheckRowDoc {

	@Schema(description = "供应商ID", example = "5")
	public Long id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "供应商名称", example = "示例供应商")
	public String supplier_name;

	@Schema(description = "联系人（默认空串）", example = "李四")
	public String contact;

	@Schema(description = "联系电话（**明文返回**；默认空串）", example = "13700137000")
	public String mobile;

	@Schema(description = "营业执照（URL/编号原值）", example = "https://cdn.example.com/lic/5.jpg")
	public String business_license;

	@Schema(description = "微信二维码 URL", example = "")
	public String wechat_qrcode;

	@Schema(description = "客服电话", example = "400-000-0000")
	public String service_tel;

	@Schema(description = "开户行", example = "示例银行")
	public String bank_name;

	@Schema(description = "银行账号（**明文返回**）", example = "6222000000000000")
	public String bank_account;

	@Schema(description = "审核结果（本次写入值原样）", example = "1")
	public Long is_check;

	@Schema(description = "审核备注（本次写入值）", example = "资质齐全")
	public String audit_remark;

	@Schema(description = "操作员ID", example = "1")
	public Long operator_id;

	@Schema(description = "入驻时间（Carbon 风格对象；null → null）")
	public SupplierCheckTimeDoc add_time;

	@Schema(description = "修改时间（**本次写入时刻**（非重查库值），Carbon 风格对象）")
	public SupplierCheckTimeDoc modify_time;
}
