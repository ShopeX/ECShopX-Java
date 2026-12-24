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
 * 仅 OpenAPI 文档；标签关联商品成功信封（标准 ApiResult，ItemsTagsController.getTagItems）。
 * 证据：{@code ItemsTagsQueryService.getTagItems}——data 恒 4 键 tag_id/tag_name/total_count/list；
 * total_count 与标签列表页「关联商品 N 件」同口径（items_rel_tags 计数）；无关联 list=[]、total_count=0。
 */
@Schema(name = "GoodsTagsItemsSuccessEnvelope")
public class GoodsTagsItemsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页数据（恒 4 键）")
	public GoodsTagsItemsDataDoc data;

	@Schema(name = "GoodsTagsItemsData")
	public static class GoodsTagsItemsDataDoc {

		@Schema(description = "标签 ID", example = "1")
		public Long tag_id;

		@Schema(description = "标签名称", example = "New")
		public String tag_name;

		@Schema(description = "关联商品总条数（Long；无关联 0）", example = "12")
		public Long total_count;

		@Schema(description = "关联商品行（关联 id 升序；见 GoodsTagsItemsRow；无关联 []）")
		public List<GoodsTagsItemsRowDoc> list;
	}
}
