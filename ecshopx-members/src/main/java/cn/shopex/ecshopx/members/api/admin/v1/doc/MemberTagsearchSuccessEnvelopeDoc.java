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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；标签筛选会员成功信封（**标准 ApiResult**，{@code ApiResult.ok(List<Long>)}，
 * MemberTagsController.getUserIdsByTagids:1271-1278）。data 为去重会员 user_id 数组（int64，可为空 []）。
 * 证据：{@code AdminMemberRelTagsUserIdsQueryService.getUserIdsByTagids}（:37-63）——query tagid 空白/"0" → []；
 * 逗号拆分 trim，跳过空白/"0"/非数字，仅 long>0；无有效 ID → []；
 * {@code listUserIdsByTagIds}（:65-76）selectList members_rel_tags（company_id + tag_id IN，select user_id）→ distinct。
 * 本方法无 BadRequest/Resource 路径（无 422 形态）；DB 异常未捕获 → 真实 500。副作用：无（只读）。
 * @Activated(routeAlias="member.tagsearch")。
 */
@Schema(name = "MemberTagsearchSuccessEnvelope")
public class MemberTagsearchSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "去重会员 user_id 数组（int64；tagid 空白/0/全无效或无关联会员时恒 []）", example = "[1001,1002]")
	public List<Long> data;
}