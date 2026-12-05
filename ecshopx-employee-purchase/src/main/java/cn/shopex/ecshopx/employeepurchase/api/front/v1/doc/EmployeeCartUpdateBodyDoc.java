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
 * 仅 OpenAPI 文档；H5 内购购物车改数请求体（@FlexibleBody Map；query/form 同名键合并，JSON 时 body 优先）。
 * 控制器读键：enterprise_id/activity_id/cart_id/item_id/num/is_checked + 条件 shop_id/shop_type；company_id/user_id 取 JWT。
 * **无 is_accumulate/cart_type 语义**（数量恒覆盖；无 fastbuy 分支）；行定位 company+user+enterprise+activity（+可选 cart_id/item_id）LIMIT 1；行不存在或 num≤0 → 422 更新购物车的数据有误。
 * 校验链同加购：店铺失效/活动状态/企业参与/口令/员工亲友时段/无效商品/药品上限/活动在架/库存/每人限购限额 → 422。
 */
@Schema(name = "EmployeeCartUpdateBody", description = "改数请求（8 键）")
public class EmployeeCartUpdateBodyDoc {

	@Schema(description = "企业 id（必填正 Long；缺失/非数字/≤0 → 嵌入 422 企业ID必填）", example = "2")
	public Long enterprise_id;

	@Schema(description = "活动 id（必填正 Long；防御性 BadRequest → 嵌入 400 活动ID必填）", example = "5")
	public Long activity_id;

	@Schema(description = "购物车行 id（可选正 Long 作定位等值；与 item_id 至少一有效否则 422 商品ID必填）", example = "1001")
	public Long cart_id;

	@Schema(description = "商品 SKU id（可选正 Long 作定位等值；实际校验用定位到的行 item_id）", example = "101")
	public Long item_id;

	@Schema(description = "新数量（**覆盖非累加**；缺省 0；≤0 → 422 更新购物车的数据有误，不删除）", example = "3")
	public Long num;

	@Schema(description = "选中态（缺省 true；false/0/no/off/空串 → false，其余 → true）", example = "true")
	public Object is_checked;

	@Schema(description = "店铺 id（可选；提供时宽松 Long 非法→0 并回写行；≠0 且 distributor 校验店铺）", example = "0")
	public Long shop_id;

	@Schema(description = "店铺类型（可选；提供时原样回写行）", example = "distributor")
	public String shop_type;
}
