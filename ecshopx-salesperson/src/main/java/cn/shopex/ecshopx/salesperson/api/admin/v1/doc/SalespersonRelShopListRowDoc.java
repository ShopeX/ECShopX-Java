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
 * 仅 OpenAPI 文档；管理员管理的门店行（toOutputRow，本端点 includeTagname=true 恒 10 键；全部字符串，**缺失统一「未知」**）。
 * store_type=shop → 微信门店（logo 取公司统一设置，hour 恒未知）；distributor → 店铺简表。
 */
@Schema(name = "SalespersonRelShopListRow")
public class SalespersonRelShopListRowDoc {

	@Schema(description = "标签（shop → 门店；其他 → 店铺）", example = "门店")
	public String tagname;

	@Schema(description = "门店/店铺 ID（**字符串**；查无 → 未知）", example = "101")
	public String shop_id;

	@Schema(description = "人员 ID（字符串；null → 未知）", example = "12")
	public String salesperson_id;

	@Schema(description = "公司 ID（字符串；null → 未知）", example = "1")
	public String company_id;

	@Schema(description = "关联类型（shop/distributor；null → 空串）", example = "shop")
	public String store_type;

	@Schema(description = "地址（空白/查无 → 未知）", example = "示例路 1 号")
	public String address;

	@Schema(description = "门店名（空白/查无 → 未知）", example = "示例门店")
	public String store_name;

	@Schema(description = "关联店铺 ID（字符串；查无 → 未知）", example = "5")
	public String distributor_id;

	@Schema(description = "logo（shop=公司统一 logo；查无 → 未知）", example = "未知")
	public String shop_logo;

	@Schema(description = "营业时段（**store_type=shop 恒未知**；distributor 取简表 hour）", example = "未知")
	public String hour;
}
