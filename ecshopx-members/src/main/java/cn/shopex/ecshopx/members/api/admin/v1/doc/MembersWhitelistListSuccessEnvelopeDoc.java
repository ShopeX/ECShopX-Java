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
 * 仅 OpenAPI 文档；白名单列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * MembersWhitelistController.getLists）。data 恒 3 键：total_count（long）/ list（行数组，复用 MembersWhitelistInfoRow，6 键）/
 * datapass_block（**固定 0**）。
 * 证据：{@code MembersWhitelistGetListsService.getLists}（:44-84）——page 缺省 1 最小 1（否则 422「分页参数错误」）；
 * pageSize 缺省 20 最小 1 上限 100（否则 422「每页显示数量最大100」）；mobile 键存在但空白/非 CN 手机号 → 422「请填写正确的手机号」，
 * 有效 → fixedEncryptMobile 精确；ORDER created DESC, whitelist_id DESC；mobile/name 解密回显。
 * 副作用：无（只读；@DataPass 拦截器审计）。@Activated(routeAlias="member.whitelist.list")。
 */
@Schema(name = "MembersWhitelistListSuccessEnvelope")
public class MembersWhitelistListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 3 键）")
	public MembersWhitelistListDataDoc data;

	/** data（恒 3 键）。证据：MembersWhitelistGetListsService.getLists:79-83。 */
	@Schema(name = "MembersWhitelistListData")
	public static class MembersWhitelistListDataDoc {

		@Schema(description = "总数（long）", example = "100")
		public Long total_count;

		@Schema(description = "白名单行数组（created DESC, whitelist_id DESC；每行 6 键，mobile/name 解密；无数据 []）")
		public List<MembersWhitelistInfoRowDoc> list;

		@Schema(description = "datapass 阻断标记（**本端点固定 0**）", example = "0")
		public Integer datapass_block;
	}
}