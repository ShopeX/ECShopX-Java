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
 * 仅 OpenAPI 文档；配送方式行（2 或 3 键）。ziti 行 {delivery_name:自提,delivery_type:ziti,address:店铺地址(null→空串)}；delivery 行 {delivery_name:快递配送,delivery_type:delivery}（**无 address 键**）。quick 分支（distributor_id 缺失/空白/字面 undefined）恒单元素 delivery 行。
 */
@Schema(name = "DistributionDeliveryTypeRow")
public class DistributionDeliveryTypeRowDoc {

	@Schema(description = "配送名称（自提 / 快递配送）", example = "快递配送")
	public String delivery_name;

	@Schema(description = "配送类型（ziti / delivery）", example = "delivery")
	public String delivery_type;

	@Schema(description = "店铺地址（**仅 ziti 行出现**；null → 空串）", example = "世纪大道100号")
	public String address;
}
