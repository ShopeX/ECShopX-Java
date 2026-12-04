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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；文章点赞 data（恒 2 键 count/status）。**GET 但副作用为切换**：已赞 → HINCRBY -1 + 删用户标记（status=false）；未赞 → +1 + 写时间戳标记（status=true）。
 */
@Schema(name = "CompanysArticlePraiseData")
public class CompanysArticlePraiseDataDoc {

	@Schema(description = "切换后点赞计数（取消可能为负，代码无下限）", example = "1")
	public Long count;

	@Schema(description = "切换后状态（true 已赞 / false 已取消）", example = "true")
	public Boolean status;
}
