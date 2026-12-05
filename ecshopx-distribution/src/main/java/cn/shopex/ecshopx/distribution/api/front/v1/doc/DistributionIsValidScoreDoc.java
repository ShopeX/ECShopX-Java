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

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；show_score 附加 scoreList（avg_star 字符串 1 位小数，无评价缺省 5.0；default 1 无评价/0 有评价）。
 */
@Schema(name = "DistributionIsValidScore")
public class DistributionIsValidScoreDoc {

	@Schema(description = "平均星级（字符串 %.1f；无评价 5.0）", example = "4.8")
	public String avg_star;

	@JsonProperty("default")
	@Schema(description = "缺省标记（1 无评价 / 0 有评价；JSON 键为 default）", example = "0")
	public Integer default_;
}
