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

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；地区权限列表成功信封，对应
 * {@code ApiResult.ok(RegionauthListService.getlist(...))}：data 恒 2 键 total_count/list。
 * 行恒 6 键（companys_regionauth 实体 snake 映射）；created 倒序；
 * state 缺省过滤 in(0,1)（不含 -1 删除），显式 state 参数按等值过滤。
 */
@Schema(name = "CompanysRegionauthListSuccessEnvelope")
public class CompanysRegionauthListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页列表（恒 2 键，CompanysRegionauthListData）")
	public CompanysRegionauthListDataDoc data;

	@Schema(name = "CompanysRegionauthListData")
	public static class CompanysRegionauthListDataDoc {

		@Schema(description = "过滤条件下总条数（Long；含未分页全量计数）", example = "2")
		public Long total_count;

		@Schema(description = "地区权限行数组（created 倒序；pageSize>0 时分页，否则全量；空结果 []）")
		public List<CompanysRegionauthListRowDoc> list;
	}

	@Schema(name = "CompanysRegionauthListRow")
	public static class CompanysRegionauthListRowDoc {

		@Schema(description = "地区权限 ID（companys_regionauth.regionauth_id）", example = "1")
		public Long regionauth_id;

		@Schema(description = "地区名称（可 null）", example = "华东区", nullable = true)
		public String regionauth_name;

		@Schema(description = "数据状态（0 禁用 / 1 正常 / -1 删除；缺省查询不含 -1）", example = "1")
		public Integer state;

		@Schema(description = "公司 ID（JWT company_id）", example = "100")
		public Long company_id;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1700000000", nullable = true)
		public Integer updated;
	}
}