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
 * 仅 OpenAPI 文档；来源详情成功信封（**Dingo 信封仅 data 键，无 code/msg**）。
 * 对应 {@code ResponseEntity.ok(Map.of("data", result))}（SourcesController:243）。
 * data 基础恒 6 键（{@code SourcesDetailService.buildDetailMap}:58-67）：
 * source_id/company_id（≤Integer.MAX 为 Integer，否则 Long）/source_name/tags_id（解码对象或 null）/created/updated；
 * tags_id truthy 时追加 checkTags（{@code appendCheckTagsIfTruthy}:70-90，会员标签行 14 键，第 1 页/100、created 倒序）。
 * 行不存在 → 422 source_id={id}的来源不存在；跨公司 → 422 获取门店信息有误，请确认您的门店的ID.。
 */
@Schema(name = "DatacubeSourcesDetailSuccessEnvelope")
public class DatacubeSourcesDetailSuccessEnvelopeDoc {

	@Schema(description = "来源详情（Dingo 信封，仅 data 键）")
	public DatacubeSourcesDetailDataDoc data;

	@Schema(name = "DatacubeSourcesDetailData")
	public static class DatacubeSourcesDetailDataDoc {

		@Schema(description = "来源 id（≤Integer.MAX_VALUE 为 Integer，否则 Long）", example = "1")
		public Integer source_id;

		@Schema(description = "来源名称（可 null）", example = "扫码")
		public String source_name;

		@Schema(description = "公司 id（≤Integer.MAX_VALUE 为 Integer，否则 Long）", example = "1")
		public Integer company_id;

		@Schema(description = "会员标签 id（tags_id 解码对象；空/解析失败 → null）", example = "[1,2]")
		public Object tags_id;

		@Schema(description = "创建时间（Unix 秒，可 null）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，可 null）", example = "1700086400")
		public Integer updated;

		@Schema(description = "会员标签详情（**仅 tags_id truthy 时出现**；行恒 14 键，第 1 页/100、created 倒序）")
		public List<DatacubeSourcesDetailCheckTagRowDoc> checkTags;
	}

	@Schema(name = "DatacubeSourcesDetailCheckTagRow", description = "会员标签行（恒 14 键，memberTagToSnakeRow:184-206）")
	public static class DatacubeSourcesDetailCheckTagRowDoc {

		@Schema(description = "标签 id（≤Integer.MAX_VALUE 为 Integer，否则 Long）", example = "1")
		public Integer tag_id;

		@Schema(description = "公司 id（≤Integer.MAX_VALUE 为 Integer，否则 Long）", example = "1")
		public Integer company_id;

		@Schema(description = "标签名（可 null）", example = "新客")
		public String tag_name;

		@Schema(description = "描述（可 null）")
		public String description;

		@Schema(description = "标签图标（可 null）")
		public String tag_icon;

		@Schema(description = "业务员 id（缺省 0）", example = "0")
		public Integer saleman_id;

		@Schema(description = "标签状态（缺省 online）", example = "online")
		public String tag_status;

		@Schema(description = "分类 id（缺省 0）", example = "0")
		public Integer category_id;

		@Schema(description = "自有标签计数（缺省 0）", example = "0")
		public Integer self_tag_count;

		@Schema(description = "标签颜色（缺省 #ff1939）", example = "#ff1939")
		public String tag_color;

		@Schema(description = "字体颜色（缺省 #ffffff）", example = "#ffffff")
		public String font_color;

		@Schema(description = "分销员 id（≤Integer.MAX_VALUE 为 Integer，否则 Long；缺省 0）", example = "0")
		public Integer distributor_id;

		@Schema(description = "创建时间（Unix 秒，≤Integer.MAX_VALUE 为 Integer，否则 Long；可 null）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，≤Integer.MAX_VALUE 为 Integer，否则 Long；可 null）", example = "1700086400")
		public Integer updated;
	}
}