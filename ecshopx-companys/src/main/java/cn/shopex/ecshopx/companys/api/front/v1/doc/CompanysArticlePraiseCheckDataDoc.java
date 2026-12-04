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
 * 仅 OpenAPI 文档；文章点赞校验 data（恒 1 键 status）。只读 HGET articlePraiseUser:{companyId}:{article_id原串} field=user_id（非空白值 → true）。**不校验文章存在、path 非数字不拦截**。
 */
@Schema(name = "CompanysArticlePraiseCheckData")
public class CompanysArticlePraiseCheckDataDoc {

	@Schema(description = "当前用户是否已赞", example = "false")
	public Boolean status;
}
