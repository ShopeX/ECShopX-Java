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
 * 仅 OpenAPI 文档；供应商信息 supplier_info 命中形态（SupplierInfoService.toSnakeCaseResponseMap，**恒 15 键**，
 * 与审核供应商响应行同构；add_time/modify_time 为 Carbon 风格对象（复用 SupplierCheckTime））。
 * **未命中形态为另一组 9 键**（id/supplier_name/contact/mobile/business_license/wechat_qrcode/service_tel/bank_name/bank_account 全部空串，
 * **id 为空串非数值**；无 company_id/is_check/audit_remark/operator_id/时间键），见 SupplierInfoEmptyDoc。
 */
@Schema(name = "SupplierInfoRow")
public class SupplierInfoRowDoc {

	@Schema(description = "供应商ID", example = "5")
	public Long id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "供应商名称", example = "示例供应商")
	public String supplier_name;

	@Schema(description = "联系人（默认空串）", example = "李四")
	public String contact;

	@Schema(description = "联系电话（明文）", example = "13700137000")
	public String mobile;

	@Schema(description = "营业执照", example = "https://cdn.example.com/lic/5.jpg")
	public String business_license;

	@Schema(description = "微信二维码 URL")
	public String wechat_qrcode;

	@Schema(description = "客服电话")
	public String service_tel;

	@Schema(description = "开户行")
	public String bank_name;

	@Schema(description = "银行账号（明文）")
	public String bank_account;

	@Schema(description = "审核状态（0 待审/1 通过/2 拒绝；库内原值）", example = "1")
	public Long is_check;

	@Schema(description = "审核备注")
	public String audit_remark;

	@Schema(description = "操作员ID（=JWT operator_id）", example = "5")
	public Long operator_id;

	@Schema(description = "入驻时间（Carbon 对象；null → null）")
	public SupplierCheckTimeDoc add_time;

	@Schema(description = "修改时间（Carbon 对象；null → null）")
	public SupplierCheckTimeDoc modify_time;
}
