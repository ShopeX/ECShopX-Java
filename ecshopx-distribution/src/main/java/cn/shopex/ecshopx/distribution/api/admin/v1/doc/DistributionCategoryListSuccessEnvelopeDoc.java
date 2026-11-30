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
 * 仅 OpenAPI 文档；店铺分类列表成功信封（**标准 ApiResult**，{@code ApiResult.ok({total_count,list})}，
 * DistributorCategoryController:74-76），对应 {@code DistributorCategoryService.list} →
 * {@code DistributorCategoryRowMapper.toRow}（行恒 6 键）。
 * 按 company_id 过滤；category_name 非空时 LIKE 模糊（转义 %/_）；created 倒序；
 * 分页 page/pageSize（MyBatis-Plus Page，total_count 为全量计数）。
 * 字段类型证据：distribution {@code DistributorCategory} 域 @MpField（均非 nullable）。
 */
@Schema(name = "DistributionCategoryListSuccessEnvelope")
public class DistributionCategoryListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分类列表结果（total_count + list 两键）")
	public DistributionCategoryListDataDoc data;

	@Schema(name = "DistributionCategoryListData")
	public static class DistributionCategoryListDataDoc {

		@Schema(description = "匹配总数（全量计数）", example = "1")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = DistributionCategoryListRowDoc.class),
				arraySchema = @Schema(description = "店铺分类行（6 键；created 倒序；无匹配为 []）"))
		public List<DistributionCategoryListRowDoc> list;
	}

	@Schema(name = "DistributionCategoryListRow", description = "店铺分类行（distribution_distributor_category 6 键）")
	public static class DistributionCategoryListRowDoc {

		@Schema(description = "分类 ID（自增）", example = "1")
		public Long category_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "店铺分类名称", example = "服装")
		public String category_name;

		@Schema(description = "分类编号（创建时随机生成）", example = "DC123456")
		public String category_code;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Long created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Long updated;
	}
}