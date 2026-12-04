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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；评论列表成功 data（恒 3 键 list/pager/total_count，键排序；**空结果仍返回结构非 []**，与角标列表不同）。
 */
@Schema(name = "WsugcCommentListData")
public class WsugcCommentListDataDoc {

	@Schema(description = "评论行数组（可空；见 WsugcCommentListRow）")
	public java.util.List<WsugcCommentListRowDoc> list;

	@Schema(description = "分页信息（恒 3 键）")
	public WsugcCommentListPagerDoc pager;

	@Schema(description = "总数（与 pager.count 同值）", example = "1")
	public Long total_count;
}
