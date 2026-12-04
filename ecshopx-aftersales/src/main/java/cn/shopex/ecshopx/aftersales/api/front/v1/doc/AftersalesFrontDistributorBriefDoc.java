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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；distributor_info（distributor_id>0 命中门店行时）：恒 4 键，**distributor_id/company_id 为字符串**。未命中 → {}；distributor_id=0 → 平台自营占位行（见 AftersalesFrontDistributorSelfInfo）。
 */
@Schema(name = "AftersalesFrontDistributorBrief")
public class AftersalesFrontDistributorBriefDoc {

	@Schema(description = "门店 id（字符串）", example = "10")
	public String distributor_id;

	@Schema(description = "公司 id（字符串）", example = "1")
	public String company_id;

	@Schema(description = "门店 logo（null → 空串）", example = "")
	public String logo;

	@Schema(description = "门店名（null → 空串）", example = "示例门店")
	public String name;
}
