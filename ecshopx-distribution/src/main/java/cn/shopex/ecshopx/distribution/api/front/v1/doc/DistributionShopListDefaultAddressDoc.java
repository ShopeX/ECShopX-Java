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
 * 仅 OpenAPI 文档；defualt_address（**拼写原样**）会员默认地址行（MemberAddressResponseMaps.toRow 恒 17 键；未登录/无默认地址 → {} 空对象）。
 */
@Schema(name = "DistributionShopListDefaultAddress")
public class DistributionShopListDefaultAddressDoc {

	@Schema(description = "地址 id")
	public Long address_id;

	@Schema(description = "企业 id")
	public Long company_id;

	@Schema(description = "用户 id")
	public Long user_id;

	@Schema(description = "收货人")
	public String username;

	@Schema(description = "电话")
	public String telephone;

	@Schema(description = "区域文本")
	public String area;

	@Schema(description = "省")
	public String province;

	@Schema(description = "市")
	public String city;

	@Schema(description = "区县")
	public String county;

	@Schema(description = "详细地址")
	public String adrdetail;

	@Schema(description = "邮编（**camelCase 原样**）")
	public String postalCode;

	@Schema(description = "是否默认")
	public Boolean is_def;

	@Schema(description = "创建时间")
	public Object created;

	@Schema(description = "更新时间")
	public Object updated;

	@Schema(description = "第三方数据")
	public String third_data;

	@Schema(description = "经度（字符串）")
	public String lng;

	@Schema(description = "纬度（字符串）")
	public String lat;
}
