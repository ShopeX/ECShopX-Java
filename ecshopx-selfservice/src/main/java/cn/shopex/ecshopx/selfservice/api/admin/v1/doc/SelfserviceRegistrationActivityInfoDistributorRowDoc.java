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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；报名活动详情 distributor_list 元素（恒 3 键；rel_shop 关联店铺查询**不带公司过滤（实现如此）**）。
 */
@Schema(name = "SelfserviceRegistrationActivityInfoDistributorRow")
public class SelfserviceRegistrationActivityInfoDistributorRowDoc {

	@Schema(description = "店铺ID", example = "12")
	public Long distributor_id;

	@Schema(description = "店铺名称（null → 空串）", example = "城东门店")
	public String name;

	@Schema(description = "店铺地址（null → 空串）", example = "科苑路 15 号")
	public String address;
}
