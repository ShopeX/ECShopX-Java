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


package cn.shopex.ecshopx.comments.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；评论列表 data（恒 2 键 total_count → list；空页 list=[] 无 enrich）。排序 stuck DESC + created DESC。
 */
@Schema(name = "CommentsFrontListData")
public class CommentsFrontListDataDoc {

	@Schema(description = "过滤后总数", example = "1")
	public Integer total_count;

	@Schema(description = "评论行数组（见 CommentsFrontListRow）")
	public java.util.List<CommentsFrontListRowDoc> list;
}
