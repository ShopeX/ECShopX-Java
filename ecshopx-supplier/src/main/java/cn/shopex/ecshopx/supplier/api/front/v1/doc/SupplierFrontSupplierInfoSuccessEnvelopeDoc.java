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

/**
 * 仅 OpenAPI 文档；供应商信息成功信封（**裸 {"data":{...}}，无 code/msg**，supplier front
 * SupplierController.getSupplierInfo → SupplierInfoService.getWxappSupplierPublicInfo）。
 *
 * <p>data 恒 3 键 {wechat_qrcode, service_tel, supplier_name}，**查无供应商或列为 null 时均为空串**
 * （不报错、不返回 404）。按 (company_id, operator_id=supplier_id) LIMIT 1 查询。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "SupplierFrontSupplierInfoSuccessEnvelope",
		description = "供应商信息成功信封（裸 data，无 code/msg；data 恒 3 键）")
public class SupplierFrontSupplierInfoSuccessEnvelopeDoc {

	@Schema(description = "供应商公开信息（恒 3 键）")
	public SupplierFrontSupplierInfoDataDoc data;

	@Schema(name = "SupplierFrontSupplierInfoData", description = "供应商公开信息（3 键，缺失均回落空串）")
	public static class SupplierFrontSupplierInfoDataDoc {

		@Schema(description = "微信二维码（supplier.wechat_qrcode；查无/null → 空串）", example = "https://example.com/qrcode.png")
		public String wechat_qrcode;

		@Schema(description = "客服电话（supplier.service_tel；查无/null → 空串）", example = "4000000000")
		public String service_tel;

		@Schema(description = "供应商名称（supplier.supplier_name；查无/null → 空串）", example = "示例供应商")
		public String supplier_name;
	}
}
