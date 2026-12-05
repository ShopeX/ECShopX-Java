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
 * 仅 OpenAPI 文档；立即购买（cart_type=fastbuy）成功 data=setFastBuyCart 返回的 mergedParams 原样（filter+params 合并）。
 * 11 固定键；cart_id 恒 0（setFastBuyCart 覆写）；enterprise_id/activity_id/item_id 入参原样透传（可为字符串）。
 * 副作用：写 Redis employee_purchase_fastbuy:sha1(companyId+enterpriseId+activityId+userId)，TTL 600 秒；不落库；序列化失败 → 422 购物车数据序列化失败。
 */
@Schema(name = "EmployeeCartFastBuyData", description = "立即购买缓存回显（11 固定键）")
public class EmployeeCartFastBuyDataDoc {

	@Schema(description = "公司 id（JWT）", example = "11")
	public Long company_id;

	@Schema(description = "用户 id（JWT）", example = "101")
	public Long user_id;

	@Schema(description = "企业 id（入参原样透传，可为字符串）", example = "2")
	public Object enterprise_id;

	@Schema(description = "活动 id（入参原样透传，可为字符串）", example = "5")
	public Object activity_id;

	@Schema(description = "商品 SKU id（入参原样或 cart_id 反查；可字符串）", example = "101")
	public Object item_id;

	@Schema(description = "购物车行 id（setFastBuyCart 恒覆写 0）", example = "0")
	public Long cart_id;

	@Schema(description = "店铺 id（=distributor_id 宽松解析）", example = "0")
	public Long shop_id;

	@Schema(description = "购物车类型（恒 fastbuy）", example = "fastbuy")
	public String cart_type;

	@Schema(description = "店铺类型（缺省 distributor）", example = "distributor")
	public String shop_type;

	@Schema(description = "数量（parseNumForCart 归一 Long）", example = "2")
	public Long num;

	@Schema(description = "选中态（fastbuy 强制 true）", example = "true")
	public Boolean is_checked;
}
