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
import java.util.List;

/**
 * 仅 OpenAPI 文档；来源列表成功信封（**Dingo 信封仅 data 键，无 code/msg**）。
 * 对应 {@code ResponseEntity.ok(Map.of("data", result))}（SourcesController:195），
 * data 恒 3 键 total_count（Integer）+ list + checkTags（{@code SourcesListService.getSourcesList}:59-127）。
 * 行恒 6 键（toListRowRawTags:181-192，**驼峰命名**）：sourceId/companyId（≤Integer.MAX 为 Integer，否则 Long）/
 * sourceName/created/updated/tagsId（解码为数组或 null）。sourceId 倒序。
 * checkTags：合并所有行标签 id 关联 MemberTags 的 {tagId:tagName} 对象（created 倒序）；无标签时恒 []。
 */
@Schema(name = "DatacubeSourcesListSuccessEnvelope")
public class DatacubeSourcesListSuccessEnvelopeDoc {

	@Schema(description = "列表数据（Dingo 信封，仅 data 键）")
	public DatacubeSourcesListDataDoc data;

	@Schema(name = "DatacubeSourcesListData")
	public static class DatacubeSourcesListDataDoc {

		@Schema(description = "总条数（**Integer**，超 Integer.MAX_VALUE 截断）", example = "1")
		public Integer total_count;

		@Schema(description = "来源行（sourceId 倒序）")
		public List<DatacubeSourcesListRowDoc> list;

		@Schema(
				description = "标签字典（非空时为 {tagId:tagName} 对象，键为标签 id 字符串；无标签时恒 []）",
				example = "{\"1\":\"新客\"}")
		public Object checkTags;
	}

	@Schema(name = "DatacubeSourcesListRow", description = "来源行（恒 6 键，驼峰命名）")
	public static class DatacubeSourcesListRowDoc {

		@Schema(description = "来源 id（≤Integer.MAX_VALUE 为 Integer，否则 Long）", example = "1")
		public Integer sourceId;

		@Schema(description = "公司 id（≤Integer.MAX_VALUE 为 Integer，否则 Long）", example = "1")
		public Integer companyId;

		@Schema(description = "来源名称（可 null）", example = "扫码")
		public String sourceName;

		@Schema(description = "创建时间（Unix 秒，可 null）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，可 null）", example = "1700086400")
		public Integer updated;

		@Schema(description = "会员标签 id（tags_id 解码为数组；空/解析失败 → null）", example = "[1,2]")
		public List<Object> tagsId;
	}
}