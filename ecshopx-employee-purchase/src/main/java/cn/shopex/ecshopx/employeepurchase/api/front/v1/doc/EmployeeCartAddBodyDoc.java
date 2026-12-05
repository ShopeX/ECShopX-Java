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
 * 仅 OpenAPI 文档；H5 内购加购请求体（@FlexibleBody Map；query/form 同名键合并，JSON 时 body 优先）。
 * 控制器读键：distributor_id/enterprise_id/activity_id/item_id/cart_id/cart_type/shop_type/num/is_checked/is_accumulate；company_id/user_id 来自 JWT 不可由请求覆盖。
 * 校验链：企业ID必填(422) → item_id/cart_id 至少一有效(422 商品ID必填) → 店铺失效(422) → 活动状态/企业参与/口令/员工或亲友时段/商品有效性/药品单次上限/活动库存(422) → 每人限购限额(422)。
 */
@Schema(name = "EmployeeCartAddBody", description = "加购请求（10 键）")
public class EmployeeCartAddBodyDoc {

	@Schema(description = "企业 id（必填正 Long；缺失/非数字/≤0 → 嵌入 422 企业ID必填）", example = "2")
	public Long enterprise_id;

	@Schema(description = "活动 id（必填正 Long；防御性 BadRequest → 嵌入 400 活动ID必填）", example = "5")
	public Long activity_id;

	@Schema(description = "商品 SKU id（与 cart_id 至少一有效正 Long；否则嵌入 422 商品ID必填；仅 cart_id 时反查行得 item_id）", example = "101")
	public Long item_id;

	@Schema(description = "购物车行 id（可选正 Long；item_id 缺失时用于反查；行不存在 → 422 加入购物车的数据有误）", example = "1001")
	public Long cart_id;

	@Schema(description = "数量（缺省 0；Boolean→1/0；小数串/非法→0；0 且已有行 → 删除返回 []；0 且无行 → 422）", example = "2")
	public Long num;

	@Schema(description = "选中态（缺省 true；false/0/no/off/空串 → false，其余含非法串 → true）", example = "true")
	public Object is_checked;

	@Schema(description = "累加开关（缺省 true=已有行数量累加；false/0 → 覆盖数量）", example = "true")
	public Object is_accumulate;

	@Schema(description = "购物车类型（缺省 cart；fastbuy → 立即购买走 Redis 600s 缓存不落库）", example = "cart")
	public String cart_type;

	@Schema(description = "店铺类型（缺省 distributor；shop_id≠0 且 distributor 时校验店铺 is_valid）", example = "distributor")
	public String shop_type;

	@Schema(description = "店铺 id（宽松 Long 非法→0；作为 shop_id 写入）", example = "0")
	public Long distributor_id;
}
