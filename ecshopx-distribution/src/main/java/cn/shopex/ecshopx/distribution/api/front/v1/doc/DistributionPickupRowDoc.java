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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；附近自提点行（selectH5NearByRelDistributorIds SELECT pl.* 18 列 + distance（无 geo 时 NULL 键仍在）；
 * **首行可为店铺地址合成行**（anchor 店铺 address 非空时插入：id=-distributor_id 字符串、数值键字符串化、hours/workdays 数组、is_store_address=true、created/updated=当前秒）。
 * hours JSON 解码（非法 → null）、workdays CSV 解码数组。geo 时按 distance ASC 混合排序（无 distance 排最后）。
 */
@Schema(name = "DistributionPickupRow", description = "自提点行（18 列 + distance + 条件 is_store_address）")
public class DistributionPickupRowDoc {

	@Schema(description = "自提点 id（店铺地址行 = **负 distributor_id 字符串**）")
	public Object id;

	@Schema(description = "企业 id（店铺地址行为字符串）")
	public Object company_id;

	@Schema(description = "店铺 id（店铺地址行为字符串）")
	public Object distributor_id;

	@Schema(description = "关联店铺 id（店铺地址行为字符串）")
	public Object rel_distributor_id;

	@Schema(description = "name")
	public String name;

	@Schema(description = "lng")
	public String lng;

	@Schema(description = "lat")
	public String lat;

	@Schema(description = "province")
	public String province;

	@Schema(description = "city")
	public String city;

	@Schema(description = "area")
	public String area;

	@Schema(description = "address")
	public String address;

	@Schema(description = "联系电话（自提点行 DB 原样；店铺地址行 = 解密 mobile）")
	public String contract_phone;

	@Schema(description = "营业时间（**JSON 解码为数组**；非法 JSON → null；店铺地址行 = 格式化 [[...]] 数组）")
	public Object hours;

	@Schema(description = "营业日（**CSV 解码为字符串数组**；店铺地址行 = 提取数组）")
	public Object workdays;

	@Schema(description = "待取天数（字符串；店铺地址行恒 0）")
	public String wait_pickup_days;

	@Schema(description = "最晚取货时间（店铺地址行恒 null）", nullable = true)
	public String latest_pickup_time;

	@Schema(description = "创建时间（店铺地址行 = 当前秒字符串）")
	public Object created;

	@Schema(description = "更新时间（店铺地址行 = 当前秒字符串）")
	public Object updated;

	@Schema(description = "距离（公里；lng/lat 均传非 0 → SQL haversine ASC；否则 **键存在值 null**；店铺地址行仅计算成功时出现，2 位 HALF_UP Double）", nullable = true, example = "1.25")
	public Double distance;

	@Schema(description = "店铺地址行标记（**仅店铺地址行出现，恒 true**）", example = "true")
	public Boolean is_store_address;
}
