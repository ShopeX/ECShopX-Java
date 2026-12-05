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

package cn.shopex.ecshopx.kujiale.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 方案标签类目分组行（{@code KujialeDesignerTagsH5ListService.getTagsListTree}）。
 * 查询：kujiale_designer_tags WHERE is_disabled=0，tag_category_id ASC, id ASC；按类目分组——
 * 组头 8 键取**该类目首行**的库值（id/tag_category_id/tag_category_name/type/is_multiple_selected/is_disabled/created/updated），
 * tags=组内全部标签 {tag_id,tag_name} 数组（2 键）。无标签 → data=[]。
 */
@Schema(name = "KujialeFrontTagCategory", description = "标签类目分组行（组头 8 键 + tags）")
public class KujialeFrontTagCategoryDoc {

	@Schema(description = "组头记录 ID（该类目首行 id）", example = "1")
	public Long id;

	@Schema(description = "标签类目 ID（null 归空串分组）", example = "C1", nullable = true)
	public String tag_category_id;

	@Schema(description = "标签类目名", example = "风格", nullable = true)
	public String tag_category_name;

	@Schema(description = "类型（库值）", example = "1", nullable = true)
	public Integer type;

	@Schema(description = "是否支持多选（库值）", example = "1", nullable = true)
	public Integer is_multiple_selected;

	@Schema(description = "是否禁用（本查询恒 0）", example = "0", nullable = true)
	public Integer is_disabled;

	@Schema(description = "创建时间（epoch 秒）", example = "1780848000")
	public Integer created;

	@Schema(description = "更新时间（epoch 秒）", example = "1780848000", nullable = true)
	public Integer updated;

	@ArraySchema(arraySchema = @Schema(description = "组内标签数组（tag_id/tag_name 2 键；id 升序）"),
			schema = @Schema(implementation = TagEntryDoc.class))
	public List<TagEntryDoc> tags;

	@Schema(name = "KujialeFrontTagEntry", description = "标签项 2 键")
	public static class TagEntryDoc {

		@Schema(description = "标签 ID", example = "T1", nullable = true)
		public String tag_id;

		@Schema(description = "标签名", example = "现代简约", nullable = true)
		public String tag_name;
	}
}