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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；storeInfo（店铺信息，恒 13 键；shop_id 无效/查无 → **仅 {name:""} 1 键**）。
 * mobile/contact 解密明文；is_distributor null/true → 1。
 */
@Schema(name = "SalespersonSalesmansStoreInfo")
public class SalespersonSalesmansStoreInfoDoc {

	@Schema(description = "地址（null → 空串）", example = "示例路 1 号")
	public String address;

	@Schema(description = "店铺名（null → 空串；查无时仅此键）", example = "示例门店")
	public String name;

	@Schema(description = "店铺编码（null → 空串）", example = "S001")
	public String shop_code;

	@Schema(description = "店铺手机号（解密明文）", example = "02100000000")
	public String mobile;

	@Schema(description = "联系人（解密明文）", example = "王店长")
	public String contact;

	@Schema(description = "店铺 ID", example = "5")
	public Long distributor_id;

	@Schema(description = "logo（可 null）", example = "null")
	public String logo;

	@Schema(description = "营业时段（null → 空串）", example = "09:00-18:00")
	public String hour;

	@Schema(description = "父店铺 ID（null → 0）", example = "0")
	public Long parent_distributor_id;

	@Schema(description = "经度（null → 空串）", example = "")
	public String lng;

	@Schema(description = "纬度（null → 空串）", example = "")
	public String lat;

	@Schema(description = "是否门店（null/true → 1，false → 0）", example = "1")
	public Integer is_distributor;

	@Schema(description = "是否默认店（null → 0）", example = "0")
	public Integer is_default;
}
