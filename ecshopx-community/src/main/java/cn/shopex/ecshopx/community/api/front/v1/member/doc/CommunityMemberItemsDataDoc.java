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
 * 仅 OpenAPI 文档；会员商品列表 data（恒 2 键；行 90 键复用 admin CommunityItemsListRow；item_id DESC）。
 */
@Schema(name = "CommunityMemberItemsData")
public class CommunityMemberItemsDataDoc {

	@Schema(description = "匹配总数", example = "1")
	public Long total_count;

	@Schema(description = "商品行数组（90 键；见 admin 端 CommunityItemsListRow）")
	public java.util.List<cn.shopex.ecshopx.community.api.admin.v1.doc.CommunityItemsListRowDoc> list;
}
