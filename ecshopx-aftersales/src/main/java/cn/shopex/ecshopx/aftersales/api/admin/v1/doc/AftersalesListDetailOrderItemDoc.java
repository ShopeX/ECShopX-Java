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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；detail.orderItem（{@code orderItemRowToMap} 7 键 + supplier_name）。
 * supplier_name 为 {operator_id, supplier_name} 对象（供应商查无时空串）。
 */
@Schema(name = "AftersalesListDetailOrderItem", description = "订单商品行（7 键 + supplier_name）")
public class AftersalesListDetailOrderItemDoc {

	@Schema(description = "订单商品记录 id", example = "1")
	public Long id;

	@Schema(description = "订单 id", example = "1001")
	public Long order_id;

	@Schema(description = "商品 item id", example = "1")
	public Long item_id;

	@Schema(description = "商品货号", example = "BN001")
	public String item_bn;

	@Schema(description = "商品名称", example = "示例商品")
	public String item_name;

	@Schema(description = "供应商 id（operator_id）", example = "0")
	public Integer supplier_id;

	@Schema(description = "数量", example = "1")
	public Integer num;

	@Schema(
			description = "供应商信息：{operator_id, supplier_name} 对象；供应商≤0 或查无为空串",
			example = "{\"operator_id\":2,\"supplier_name\":\"示例供应商\"}")
	public Object supplier_name;
}