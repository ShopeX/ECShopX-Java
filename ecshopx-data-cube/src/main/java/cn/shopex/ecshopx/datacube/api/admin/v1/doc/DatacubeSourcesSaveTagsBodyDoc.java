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

package cn.shopex.ecshopx.datacube.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；来源绑定会员标签请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SourcesController.saveSourceTags} +
 * {@code DatacubeAdminFlexibleInputMerge.mergeQueryThenBody}（**body 先并入、query 覆盖**，无 CT 区分）。
 * tags_id/source_ids 均可选、形态宽松（{@code SourcesPatchSaveTagsService.normalizeNewTags/normalizeSourceIds}）：
 * 数组/集合/Map values/Java 数组/JSON 字符串/标量均可；source_ids 归一为 Long 列表（非数值丢弃），
 * 空列表 → 直接 no-op 成功；tags_id 归一为标量列表，与来源已有标签去重合并（保序）写回。
 * 写回 JSON 序列化失败 → 422 tags_id 格式无效。
 */
@Schema(
		name = "DatacubeSourcesSaveTagsBody",
		description = "来源绑定会员标签请求体（body 先并入、query 覆盖；tags_id/source_ids 均可选、形态宽松）")
public class DatacubeSourcesSaveTagsBodyDoc {

	@Schema(
			description = "会员标签 id（可选；数组/集合/Map values/JSON 字符串/标量均可，归一为标量列表；"
					+ "与来源已有标签去重合并保序写回；null → 空列表）",
			example = "[1,2]")
	public Object tags_id;

	@Schema(
			description = "来源 id（可选；数组/集合/Map values/JSON 字符串/标量均可，归一为 Long 列表，非数值丢弃；"
					+ "空列表 → no-op 成功；按 company_id+source_id 批量更新）",
			example = "[1,2]")
	public Object source_ids;
}