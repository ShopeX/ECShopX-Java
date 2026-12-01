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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取关键词成功信封（标准 ApiResult，ItemsController.getKeywords）。
 * 证据：{@code GoodsKeywordsQueryService.listKeywords}——data 恒 2 键 total_count/list；
 * company_id eq + distributor_id eq（query 非 0 时）+ content LIKE（trim），id 升序，MyBatis-Plus 分页；
 * 行 toRow：id/company_id/distributor_id（null → 0）/content。只读，无写库。
 */
@Schema(name = "GoodsKeywordsListSuccessEnvelope")
public class GoodsKeywordsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public GoodsKeywordsListDataDoc data;

	@Schema(name = "GoodsKeywordsListData")
	public static class GoodsKeywordsListDataDoc {

		@Schema(description = "总条数（Long；无命中 0）", example = "1")
		public Long total_count;

		@Schema(description = "关键词行（id 升序；无命中 []）")
		public List<GoodsKeywordsListRowDoc> list;
	}

	@Schema(name = "GoodsKeywordsListRow", description = "关键词行（item_keywords；toRow 4 键）")
	public static class GoodsKeywordsListRowDoc {

		@Schema(description = "关键词 ID", example = "1")
		public Long id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "店铺 ID（null → 0；0 全店默认）", example = "0")
		public Long distributor_id;

		@Schema(description = "关键词内容", example = "口罩")
		public String content;
	}
}