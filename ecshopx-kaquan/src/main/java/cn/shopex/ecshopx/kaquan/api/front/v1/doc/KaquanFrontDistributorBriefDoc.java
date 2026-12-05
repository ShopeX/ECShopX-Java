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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 卡券列表行店铺简要（DistributorCouponListAppendService.toBriefRow）。
 * 证据：distributor_id/company_id 均 String.valueOf（**字符串**，区别自营占位的 Long）；logo/name null → ""。
 * 用于 distributor_list 数组元素与 distributor_info（distributor_id>0 命中店铺时）。
 */
@Schema(name = "KaquanFrontDistributorBrief", description = "店铺简要 4 键（id/company_id 为字符串）")
public class KaquanFrontDistributorBriefDoc {

	@Schema(description = "店铺 ID（字符串；null → \"0\"）", example = "9")
	public String distributor_id;

	@Schema(description = "公司 ID（字符串）", example = "38")
	public String company_id;

	@Schema(description = "店铺 logo（null → 空串）", example = "")
	public String logo;

	@Schema(description = "店铺名（null → 空串）", example = "旗舰店")
	public String name;
}