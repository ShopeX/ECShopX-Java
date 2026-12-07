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

package cn.shopex.ecshopx.wsugc.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；评论列表成功信封（**标准 ApiResult**，wsugc front
 * CommentController.getCommentList → FrontUgcCommentListService.buildList）。
 *
 * <p>data 恒 3 键 {list, pager, total_count}（**键按字母序输出**）；
 * pager 恒 3 键 {count, page_no, page_size}，count 与 total_count 同为分页总数。
 *
 * <p>**分页**：page_no 缺省 1（非正/非数字回落 1）；page_size 缺省 20（**只接受 1..50**，越界/非数字回落 20）。
 *
 * <p>副作用：无（只读 SELECT + 语言分表读 + 会员微信资料查询）。
 */
@Schema(
		name = "WsugcFrontCommentListSuccessEnvelope",
		description = "评论列表成功信封（标准 ApiResult；data={list,pager,total_count}）")
public class WsugcFrontCommentListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页评论数据（恒 3 键）")
	public WsugcFrontCommentListDataDoc data;

	@Schema(name = "WsugcFrontCommentListData", description = "分页评论数据（list/pager/total_count）")
	public static class WsugcFrontCommentListDataDoc {

		@Schema(description = "评论主行（p_order 升序、created 倒序；无命中 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "主行数组"),
				schema = @Schema(implementation = WsugcFrontCommentListRowDoc.class))
		public List<WsugcFrontCommentListRowDoc> list;

		@Schema(description = "分页信息（恒 3 键）")
		public WsugcFrontCommentListPagerDoc pager;

		@Schema(description = "命中总数（与 pager.count 同值）", example = "12")
		public Long total_count;
	}

	@Schema(name = "WsugcFrontCommentListPager", description = "分页信息（count/page_no/page_size）")
	public static class WsugcFrontCommentListPagerDoc {

		@Schema(description = "命中总数", example = "12")
		public Long count;

		@Schema(description = "当前页码（生效值）", example = "1")
		public Integer page_no;

		@Schema(description = "每页条数（生效值，1..50）", example = "20")
		public Integer page_size;
	}
}
