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
 * 仅 OpenAPI 文档；改收货地址成功 data（allOf 基础 126 键订单视图 EmployeeOrderReceiverBaseData + 内购覆写/新增）。
 * EmployeePurchaseOrderUpdateReceiverService：detail 行（selectDetailForOrder）存在 → 覆写 order_id/company_id/user_id + 新增 enterprise_id/activity_id/if_share_store/close_modify_time/orders_purchase_info；缺失 → 仅基础 126 键。
 * 副作用：UPDATE orders_normal_orders 七收货字段（前置：关联存在/未超 close_modify_time/本人订单/order_class=employee_purchase/receipt_type=logistics/新旧运费一致）。
 */
@Schema(name = "EmployeeOrderReceiverData", allOf = {EmployeeOrderReceiverBaseDataDoc.class})
public class EmployeeOrderReceiverDataDoc {

	@Schema(description = "订单号（**覆写为 Long**：detail 行 order_id toLong；detail 缺失时保留基础 Long 原样）", example = "202311010001")
	public Long order_id;

	@Schema(description = "公司 id（**条件覆写**：detail 行存在时 toLong）", example = "11")
	public Long company_id;

	@Schema(description = "企业 id（**条件新增**：detail 行存在时）", example = "2")
	public Long enterprise_id;

	@Schema(description = "活动 id（**条件新增**：detail 行存在时）", example = "5")
	public Long activity_id;

	@Schema(description = "用户 id（**条件覆写**：detail 行 toLong）", example = "101")
	public Long user_id;

	@Schema(description = "共享库存（**条件新增**：detail 行 if_share_store 布尔归一）", example = "false")
	public Boolean if_share_store;

	@Schema(description = "关闭修改时间（秒；**条件新增**：null/非数字 → null）", example = "1767830400", nullable = true)
	public Integer close_modify_time;

	@Schema(description = "内购关联信息（**条件新增**：detail 行存在时；7 键）")
	public EmployeeOrderPurchaseInfoDoc orders_purchase_info;
}
