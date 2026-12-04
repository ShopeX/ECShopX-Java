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


package cn.shopex.ecshopx.community.api.front.v1.member.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；会员端活动列表 data（恒 2 键；order_by=order_num → 订单数排序；否则 created_at DESC）。
 */
@Schema(name = "CommunityMemberActivityListData")
public class CommunityMemberActivityListDataDoc {

	@Schema(description = "过滤后总数", example = "1")
	public Long total_count;

	@Schema(description = "活动行数组（34 键上限；见 chief 端 CommunityActivityListRow）")
	public java.util.List<cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityActivityListRowDoc> list;
}
