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
 * 仅 OpenAPI 文档；验证进店规则命中 data（DistributionCheckInRulePortImpl，恒 3 键：distributor_id 命中店铺 id、distributor_ids 导购关联店铺集合原样、salesperson_id）。
 */
@Schema(name = "DistributionCheckInRuleSuccessData")
public class DistributionCheckInRuleSuccessDataDoc {

	@Schema(description = "命中店铺 id", example = "1")
	public Long distributor_id;

	@Schema(description = "导购关联店铺 id 集合（服务原样，JSON/CSV 字符串或列表）", example = "[1,2]")
	public Object distributor_ids;

	@Schema(description = "导购 id", example = "10")
	public Long salesperson_id;
}
