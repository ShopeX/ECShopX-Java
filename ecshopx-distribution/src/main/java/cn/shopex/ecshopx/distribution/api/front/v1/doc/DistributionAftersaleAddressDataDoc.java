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
 * 仅 OpenAPI 文档；店铺售后地址 data 正常形态（恒 2 键 address/distributor_info）。distributor_info：店铺存在 → 原始 73 键行（**未格式化未解密**）+ 条件 *_lang；不存在 → []。
 */
@Schema(name = "DistributionAftersaleAddressData")
public class DistributionAftersaleAddressDataDoc {

	@Schema(description = "售后地址分页（total_count/list）")
	public DistributionAftersaleAddressPageDoc address;

	@Schema(description = "店铺信息（原始 73 键行 / 无行 []）", oneOf = {DistributionRawDistributorInfoRowDoc.class, java.util.List.class})
	public Object distributor_info;
}
