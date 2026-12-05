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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；加购/改数成功行（toResponseRow，10 固定键；INSERT 或 UPDATE employee_purchase_cart 后回读）。
 */
@Schema(name = "EmployeeCartAddRow", description = "购物车行（10 固定键）")
public class EmployeeCartAddRowDoc {

	@Schema(description = "购物车行 id", example = "1001")
	public Long cart_id;

	@Schema(description = "公司 id", example = "11")
	public Long company_id;

	@Schema(description = "企业 id", example = "2")
	public Long enterprise_id;

	@Schema(description = "活动 id", example = "5")
	public Long activity_id;

	@Schema(description = "用户 id", example = "101")
	public Long user_id;

	@Schema(description = "店铺类型（null → distributor）", example = "distributor")
	public String shop_type;

	@Schema(description = "店铺 id（null → 0；=distributor_id 入参）", example = "0")
	public Long shop_id;

	@Schema(description = "商品 SKU id", example = "101")
	public Long item_id;

	@Schema(description = "数量（null → 0；累加或覆盖后终值）", example = "2")
	public Long num;

	@Schema(description = "选中态（Boolean.TRUE 严格判定）", example = "true")
	public Boolean is_checked;
}
