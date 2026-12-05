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
 * 仅 OpenAPI 文档；内购购物车列表 data（getCartDataList）。活动不存在/cancel·pending·over/无购物车/SKU 全失效 → 空态 {invalid_cart:[],valid_cart:[],purchase_mode:null}（无 purchase_mode_desc）。
 * 副作用：SKU 不存在的购物车行 DELETE；失效行批量 UPDATE is_checked=false；数量≤0 且有库存的行 UPDATE num=1。
 */
@Schema(name = "EmployeeCartListData", description = "内购购物车列表 data（4 键；空态缺 purchase_mode_desc）")
public class EmployeeCartListDataDoc {

	@Schema(description = "失效行列表（无 → []）")
	public java.util.List<EmployeeCartInvalidRowDoc> invalid_cart;

	@Schema(description = "有效分组列表（命中恒 1 元素；空态 → []）")
	public java.util.List<EmployeeCartValidGroupDoc> valid_cart;

	@Schema(description = "活动购买方式（cash/prepaid_point；空态/旧活动 → null）", example = "cash", nullable = true)
	public String purchase_mode;

	@Schema(description = "模式文案（现金/预充点数/空串；**仅非空态存在**）", example = "现金")
	public String purchase_mode_desc;
}
