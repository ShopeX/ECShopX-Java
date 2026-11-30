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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取店铺标签列表成功信封（**标准 ApiResult**，{@code ApiResult.ok({total_count,list})}，
 * DistributorTagsController:381-382），对应 {@code DistributorTagsListCoreService.buildList} → {@code DistributorTagsRowMapper.toRow}（行恒 10 键）。
 * data 恒 2 键 total_count（Integer）+ list；按 company_id 过滤，tag_name LIKE、front_show eq（query 存在时），created 倒序；
 * page/pageSize 分页（缺省 1/20）。applyTagFields 按语言覆盖 tag_name 等。类型证据：distribution {@code DistributorTags} 域。
 */
@Schema(name = "DistributionTagListSuccessEnvelope")
public class DistributionTagListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "标签列表结果（total_count + list 两键）")
	public DistributionTagListDataDoc data;

	@Schema(name = "DistributionTagListData")
	public static class DistributionTagListDataDoc {

		@Schema(description = "匹配总数（全量计数）", example = "1")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = DistributionTagListRowDoc.class),
				arraySchema = @Schema(description = "标签行（10 键；created 倒序；无匹配为 []）"))
		public List<DistributionTagListRowDoc> list;
	}

	@Schema(name = "DistributionTagListRow", description = "店铺标签行（恒 10 键）")
	public static class DistributionTagListRowDoc {

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "标签 ID", example = "3")
		public Long tag_id;

		@Schema(description = "标签名称（多语言可覆盖）", nullable = true, example = "优质")
		public String tag_name;

		@Schema(description = "标签颜色（缺省 #ff1939）", example = "#ff1939")
		public String tag_color;

		@Schema(description = "字体颜色（缺省 #ffffff）", example = "#ffffff")
		public String font_color;

		@Schema(description = "标签描述", nullable = true)
		public String description;

		@Schema(description = "标签图标", nullable = true)
		public String tag_icon;

		@Schema(description = "前端展示（缺省 0）", example = "0")
		public Integer front_show;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Long created;

		@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
		public Long updated;
	}
}