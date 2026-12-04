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
 * 仅 OpenAPI 文档；distributorList 元素（toEasylistsRow，恒 13 键）。
 * **mobile/contact 为 DB 原样（此路径未解密）**；is_distributor/is_default 为 Boolean（与列表 int 形态不同）。
 */
@Schema(name = "SalespersonShopsGetinfoEasyRow")
public class SalespersonShopsGetinfoEasyRowDoc {

	@Schema(description = "地址（null → 空串）", example = "示例路 1 号")
	public String address;

	@Schema(description = "店铺名（null → 空串）", example = "示例门店")
	public String name;

	@Schema(description = "店铺编码（null → 空串）", example = "S001")
	public String shop_code;

	@Schema(description = "手机号（**DB 原样，此路径未解密**）", example = "")
	public String mobile;

	@Schema(description = "联系人（DB 原样）", example = "")
	public String contact;

	@Schema(description = "店铺 ID（null → 0）", example = "5")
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

	@Schema(description = "是否门店（**Boolean**；null/true → true）", example = "true")
	public Boolean is_distributor;

	@Schema(description = "是否默认店（**Boolean**；is_default != 0）", example = "false")
	public Boolean is_default;
}
