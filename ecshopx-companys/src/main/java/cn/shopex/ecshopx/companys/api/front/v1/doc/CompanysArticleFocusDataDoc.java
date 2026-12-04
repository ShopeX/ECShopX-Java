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
 * 仅 OpenAPI 文档；文章关注 data（恒 1 键 count）。**GET 但有副作用**：Redis HINCRBY articleFocus:{companyId} field=article_id +1（每次调用递增）。
 */
@Schema(name = "CompanysArticleFocusData")
public class CompanysArticleFocusDataDoc {

	@Schema(description = "递增后关注计数", example = "1")
	public Long count;
}
