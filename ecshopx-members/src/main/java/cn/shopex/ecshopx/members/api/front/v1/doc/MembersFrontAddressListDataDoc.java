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
 * 仅 OpenAPI 文档；H5 地址列表分页 data（MemberAddressListService.getAddressList 恒 2 键）。
 * 证据：total_count=selectCount（company_id+user_id[=登录者]+address_id 可选 eq+city 可选 LIKE）；
 * list=LIMIT pageSize*(page-1),pageSize（order is_def DESC,updated DESC），行=toRow 17 键（复用 MembersFrontAddressRow）。
 * page 显式空/非整数 → 0（offset=-pageSize）、pageSize 显式空/非整数 → 0（LIMIT offset,0）→ list=[] 但 total_count 照常。
 */
@Schema(name = "MembersFrontAddressListData", description = "地址列表分页（2 键）")
public class MembersFrontAddressListDataDoc {

	@Schema(description = "满足过滤条件的总数（Long；与分页参数无关）", example = "2")
	public Long total_count;

	@Schema(description = "当前页地址行（17 键/行；默认地址优先、更新时间倒序）")
	public List<MembersFrontAddressRowDoc> list;
}