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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 浏览记录成功信封（标准 ApiResult，front MembersController.getBrowseHistory）。
 * 证据：{@code MemberBrowseHistoryListService.getBrowseHistory}——member_browse_history 按
 * company_id+user_id 过滤、updated 倒序分页；data 恒 2 键 total_count/list；
 * 行恒 7 键（history_id/company_id/user_id/item_id/created/updated/itemData）；
 * itemData=商品行（MembersFrontBrowseHistoryItemRow，103 键）或 **[]（商品未命中/已删除）**。
 * 无记录 → total_count=0、list=[]。只读，无副作用。
 */
@Schema(name = "MembersFrontBrowseHistoryListSuccessEnvelope")
public class MembersFrontBrowseHistoryListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "浏览记录分页结果（恒 total_count/list 2 键）")
	public MembersFrontBrowseHistoryListDataDoc data;

	@Schema(name = "MembersFrontBrowseHistoryListData")
	public static class MembersFrontBrowseHistoryListDataDoc {

		@Schema(description = "总条数（company_id+user_id 全量计数，不受分页影响）", example = "1")
		public Long total_count;

		@Schema(description = "浏览记录行数组（updated 倒序；无记录 []）")
		public List<MembersFrontBrowseHistoryRowDoc> list;
	}

	@Schema(name = "MembersFrontBrowseHistoryRow")
	public static class MembersFrontBrowseHistoryRowDoc {

		@Schema(description = "浏览记录 ID（null → 0）", example = "1")
		public Long history_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "会员 user_id", example = "99")
		public Long user_id;

		@Schema(description = "商品 SKU ID", example = "101")
		public Long item_id;

		@Schema(description = "首次浏览时间（Unix 秒）", example = "1700000000")
		public Long created;

		@Schema(description = "最近浏览时间（Unix 秒，排序键）", example = "1700000000")
		public Long updated;

		@Schema(description = "商品行（103 键，见 MembersFrontBrowseHistoryItemRow）；**商品未命中/已删除 → []（空数组）**",
				oneOf = {MembersFrontBrowseHistoryItemRowDoc.class})
		public Object itemData;
	}
}
