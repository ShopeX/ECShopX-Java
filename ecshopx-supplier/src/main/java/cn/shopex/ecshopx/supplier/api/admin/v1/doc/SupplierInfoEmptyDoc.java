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
 * 仅 OpenAPI 文档；供应商信息未命中形态（**恒 9 键全部空串**；id 为空串非数值；仍算成功 200）。
 */
@Schema(name = "SupplierInfoEmpty")
public class SupplierInfoEmptyDoc {

	@Schema(description = "恒空串（**字符串非数值**）", example = "")
	public String id;

	@Schema(description = "恒空串", example = "")
	public String supplier_name;

	@Schema(description = "恒空串", example = "")
	public String contact;

	@Schema(description = "恒空串", example = "")
	public String mobile;

	@Schema(description = "恒空串", example = "")
	public String business_license;

	@Schema(description = "恒空串", example = "")
	public String wechat_qrcode;

	@Schema(description = "恒空串", example = "")
	public String service_tel;

	@Schema(description = "恒空串", example = "")
	public String bank_name;

	@Schema(description = "恒空串", example = "")
	public String bank_account;
}
