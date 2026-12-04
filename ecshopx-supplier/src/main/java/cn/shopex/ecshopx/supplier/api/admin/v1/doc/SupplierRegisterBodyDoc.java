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
 * 仅 OpenAPI 文档；供应商入驻请求体（**类型化 @FlexibleBody SupplierRegisterRequest DTO，8 键全必填**，未知键忽略）。
 * **校验为服务内手动 Validator（非 @Valid）→ 违规经 BadRequestException 走类级 DINGO_422 → HTTP 200 嵌入 422**；
 * 多字段违规按固定顺序（supplier_name→contact→mobile→business_license→wechat_qrcode→service_tel→bank_name→bank_account）取第一条文案。
 * company_id/operator_id 取 Operator JWT。**upsert 语义**：同名属本人或本 operator 已有记录 → 覆盖更新并重置 is_check=0；否则新建。
 */
@Schema(name = "SupplierRegisterBody")
public class SupplierRegisterBodyDoc {

	@Schema(description = "供应商名称（@NotBlank「供应商名称必填」；同公司已存在同名且属他人 → 422「供应商名称不能重复」；属本人 → 覆盖更新）", requiredMode = Schema.RequiredMode.REQUIRED, example = "示例供应商")
	public String supplier_name;

	@Schema(description = "联系人（@NotBlank「联系人必填」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
	public String contact;

	@Schema(description = "手机号（@NotBlank+11 位纯数字，违规均「请输入手机号」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "13700137000")
	public String mobile;

	@Schema(description = "营业执照图片 URL（@NotBlank+≤512，违规均「营业执照有误(图片地址过长)」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://cdn.example.com/lic/5.jpg")
	public String business_license;

	@Schema(description = "企微二维码 URL（@NotBlank+≤512，违规均「请上传企微二维码」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://cdn.example.com/qr/5.png")
	public String wechat_qrcode;

	@Schema(description = "客服电话（@NotBlank+≤50，违规均「请输入客服电话」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "400-000-0000")
	public String service_tel;

	@Schema(description = "开户行（@NotBlank+≤100，违规均「请输入银行名称」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "示例银行")
	public String bank_name;

	@Schema(description = "银行账号（@NotBlank+≤100，违规均「请输入银行账号」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "6222000000000000")
	public String bank_account;
}
