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
 * 仅 OpenAPI 文档；内购购物车有效分组（getCartDataList 恒构造单个 validCart；合计仅统计 is_checked 真值行）。
 */
@Schema(name = "EmployeeCartValidGroup", description = "有效购物车分组（10 键；内购恒单分组）")
public class EmployeeCartValidGroupDoc {

	@Schema(description = "活动店铺 id（activity.distributor_id；null → 0）", example = "0")
	public Long shop_id;

	@Schema(description = "店铺名（distributor.name；无 → 空串）", example = "")
	public String shop_name;

	@Schema(description = "是否自提（恒 false）", example = "false")
	public Boolean is_ziti;

	@Schema(description = "是否配送（恒 true）", example = "true")
	public Boolean is_delivery;

	@Schema(description = "选中行金额合计（分）", example = "18000")
	public Long item_fee;

	@Schema(description = "选中行金额合计（分；同 item_fee）", example = "18000")
	public Long cart_total_price;

	@Schema(description = "选中行数量合计", example = "2")
	public Long cart_total_num;

	@Schema(description = "选中行数合计", example = "1")
	public Long cart_total_count;

	@Schema(description = "总金额（分；同 item_fee）", example = "18000")
	public Long total_fee;

	@Schema(description = "有效行列表（行键见 EmployeeCartValidRow）")
	public java.util.List<EmployeeCartValidRowDoc> list;
}
