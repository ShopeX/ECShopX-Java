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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；SKU 行 medicine_data（ItemsMedicineService.toMedicineDataMap:122-138，药品行恒 17 键；
 * 非药品兜底对象仅 max_num/is_prescription 条件键）。类型证据 ItemsMedicine 域。
 */
@Schema(name = "PromotionsMarketingInfoSkuMedicine")
public class PromotionsMarketingInfoSkuMedicineDoc {

	@Schema(description = "药品类型", example = "1")
	public Integer medicine_type;

	@Schema(description = "通用名", example = "示例药")
	public String common_name;

	@Schema(description = "剂型", example = "")
	public String dosage;

	@Schema(description = "规格", example = "")
	public String spec;

	@Schema(description = "包装规格", example = "")
	public String packing_spec;

	@Schema(description = "生产厂家", example = "")
	public String manufacturer;

	@Schema(description = "批准文号", example = "")
	public String approval_number;

	@Schema(description = "单位", example = "盒")
	public String unit;

	@Schema(description = "是否处方药", example = "0")
	public Integer medicine_is_prescription;

	@Schema(description = "特殊通用名", example = "")
	public String special_common_name;

	@Schema(description = "特殊规格", example = "")
	public String special_spec;

	@Schema(description = "药品审核状态", example = "1")
	public Integer medicine_audit_status;

	@Schema(description = "审核原因", example = "")
	public String medicine_audit_reason;

	@Schema(description = "药品商品类型", example = "normal")
	public String medicine_item_type;

	@Schema(description = "用法提示", example = "")
	public String use_tip;

	@Schema(description = "症状", example = "")
	public String symptom;

	@Schema(description = "最大购买数", example = "0")
	public Integer max_num;

}
