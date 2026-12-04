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
 * 仅 OpenAPI 文档；批量点赞状态单元（count 恒有；status 条件键：登录用户才出现）。
 */
@Schema(name = "CompanysArticlePraiseBatchCell")
public class CompanysArticlePraiseBatchCellDoc {

	@Schema(description = "点赞计数（无 → 0）", example = "0")
	public Long count;

	@Schema(description = "当前用户已赞（**条件键：JWT user_id>0**）", example = "false")
	public Boolean status;
}
