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
 * 仅 OpenAPI 文档；orders_purchase_info（OrdersRelActivityMapper.selectDetailForOrder 行 → 7 键；仅 detail 行存在时出现）。
 */
@Schema(name = "EmployeeOrderPurchaseInfo", description = "内购关联信息（7 固定键）")
public class EmployeeOrderPurchaseInfoDoc {

	@Schema(description = "订单号（toLong 归一，非法 → 0）", example = "202311010001")
	public Long order_id;

	@Schema(description = "用户 id（toLong 归一）", example = "101")
	public Long user_id;

	@Schema(description = "企业 id（toLong 归一）", example = "2")
	public Long enterprise_id;

	@Schema(description = "活动 id（toLong 归一）", example = "5")
	public Long activity_id;

	@Schema(description = "企业名（可 null）", example = "示例企业", nullable = true)
	public String enterprise_name;

	@Schema(description = "参与类型（null → 空串；employee/relative）", example = "employee")
	public String type;

	@Schema(description = "员工名（可 null）", example = "张三", nullable = true)
	public String employee_name;
}
