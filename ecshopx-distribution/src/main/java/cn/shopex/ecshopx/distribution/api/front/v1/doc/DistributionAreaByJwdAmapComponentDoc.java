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
 * 仅 OpenAPI 文档；高德逆解析 address_component（CompanyMapGeocodeService.reverseAmapPositionRaw，恒 6 键全字符串；city 空回落 province、street=township 优先、street_number=street+number 拼接）。
 */
@Schema(name = "DistributionAreaByJwdAmapComponent")
public class DistributionAreaByJwdAmapComponentDoc {

	@Schema(description = "国家", example = "中国")
	public String nation;

	@Schema(description = "省", example = "上海市")
	public String province;

	@Schema(description = "市（空回落 province）", example = "上海市")
	public String city;

	@Schema(description = "区/县", example = "浦东新区")
	public String district;

	@Schema(description = "街道（township 优先）", example = "陆家嘴街道")
	public String street;

	@Schema(description = "门牌（street+number 拼接）", example = "世纪大道100号")
	public String street_number;
}
