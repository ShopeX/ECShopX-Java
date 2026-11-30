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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取单条文章栏目成功信封。**路径 category_id 被忽略**：
 * 控制器实际返回 {@code ArticleCategoryQueryService.getCategory} 的**整棵栏目树数组**
 * （按 category_type 过滤，缺省 bring；单页最多 1000 行）；无匹配 data=[]。
 */
@Schema(name = "CompanysArticleCategoryInfoSuccessEnvelope")
public class CompanysArticleCategoryInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@ArraySchema(
			schema = @Schema(implementation = CompanysArticleCategoryNodeDoc.class),
			arraySchema = @Schema(description = "栏目树根节点数组（路径 id 不参与过滤；sort 倒序→created 升序→id 升序；无匹配 []）"))
	public List<CompanysArticleCategoryNodeDoc> data;
}