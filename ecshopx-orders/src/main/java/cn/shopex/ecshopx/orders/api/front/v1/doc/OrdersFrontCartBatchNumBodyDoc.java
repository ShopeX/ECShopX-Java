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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 批量改数量请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：CartController.batchUpdateCartNum → WxappBatchUpdateCartNumService.batchUpdateCartNum ——
 * 仅读取 cart 键（必填 List；缺失/null/非 List → 嵌入 400 参数非法；空数组 → data=[]）；
 * company_id/user_id 取自 JWT claims（body 传值无效）。
 * 每行：cart_id 必填（Number/数字串；缺失/空白/非数字 → 嵌入 400 购物车id必填）；
 * num 必填（缺失/null/空白串 → 嵌入 400 购物车商品数量必填；严格 Int 归一：Long 钳位、小数截断、Boolean true→1、
 * 字符串取前导数字段（无 → 0）；**负数不更新**返回原行）；item_id 可选附加匹配（0/空/false 忽略；非数字串 → 嵌入 400 参数非法）。
 * 行未命中/更新 0 行 → 嵌入 422 未查询到更新数据。副作用：UPDATE orders_cart.num/updated。
 */
@Schema(name = "OrdersFrontCartBatchNumBody", description = "批量改数量入参（query/body 等价合并，body 优先；仅 cart 键）")
public class OrdersFrontCartBatchNumBodyDoc {

	@Schema(description = "购物车行数组（**必填** List；缺失/非 List → 嵌入 400；空数组 → data=[]；元素非对象 → 嵌入 400）",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public List<OrdersFrontCartBatchNumItemDoc> cart;

	@Schema(name = "OrdersFrontCartBatchNumItem", description = "批量改数量行（cart_id/num 必填；item_id 可选附加匹配）")
	public static class OrdersFrontCartBatchNumItemDoc {

		@Schema(description = "购物车行 ID（**必填**；Number/数字串；缺失/空白/非数字 → 嵌入 400 购物车id必填）",
				requiredMode = Schema.RequiredMode.REQUIRED, example = "9001")
		public Object cart_id;

		@Schema(description = "新数量（**必填**；严格 Int 归一：小数截断/Boolean true→1/字符串前导数字（无→0）/Long 钳位；负数不更新返回原行）",
				requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
		public Object num;

		@Schema(description = "SKU ID 附加匹配（可选；0/空串/false 忽略；Number/数字串精确匹配 item_id；非数字串 → 嵌入 400 参数非法）", example = "1001")
		public Object item_id;
	}
}