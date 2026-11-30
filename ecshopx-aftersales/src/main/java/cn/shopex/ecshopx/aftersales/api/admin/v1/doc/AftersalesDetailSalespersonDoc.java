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
 * 仅 OpenAPI 文档；售后详情 salesman（{@code AdminOrderDetailSalespersonLookupPortImpl.loadSalespersonForOrderDetail}，
 * 5 键，源 shop_salesperson）。salesman_id≤0 时外层为空数组 []；>0 但查无时为空对象 {}。
 */
@Schema(name = "AftersalesDetailSalesperson", description = "导购信息（5 键；查无为 {}）")
public class AftersalesDetailSalespersonDoc {

	@Schema(description = "导购 id", example = "3")
	public Long salesperson_id;

	@Schema(description = "导购姓名", nullable = true, example = "张三")
	public String name;

	@Schema(description = "导购手机号", nullable = true, example = "13800138000")
	public String mobile;

	@Schema(description = "导购编号", nullable = true, example = "SP001")
	public String number;

	@Schema(description = "所属门店名", nullable = true, example = "示例门店")
	public String shop_name;
}