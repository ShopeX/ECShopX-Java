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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；商户入驻申请列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(body)}，
 * MerchantSettlementApplyController.getList:157）。data 恒 2 键：**list**（行数组，见 MerchantSettlementApplyListRow，26 键）/
 * **count**（long；注意键名为 count，非 total_count）。证据：MerchantSettlementApplyListQueryService.query:89-92。
 * 分页：page 必填正整数、page_size 必填 1～50（**无 pageSize 别名、无 params JSON 通道**）；created DESC；count=0 → list []。
 * 失败（HTTP 200 Dingo）：422 当前页数为大于0的整数 / 每页数量为1-50的整数 / time_start 校验文案；
 * 403 未激活 / 未激活或者被禁止登入 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加。
 * 副作用：无（只读；无 @DataPass、无脱敏、无 datapass_block）。
 * @Activated(routeAlias="merchant.settlement.apply.list")。
 */
@Schema(name = "MerchantSettlementApplyListSuccessEnvelope")
public class MerchantSettlementApplyListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键 list/count）")
	public MerchantSettlementApplyListDataDoc data;

	/** data（恒 2 键）。证据：MerchantSettlementApplyListQueryService.query:89-92。 */
	@Schema(name = "MerchantSettlementApplyListData")
	public static class MerchantSettlementApplyListDataDoc {

		@Schema(description = "申请行数组（created DESC；每行恒 26 键；无数据 []）")
		public List<MerchantSettlementApplyListRowDoc> list;

		@Schema(description = "总数（long；company_id + 筛选条件计数；键名 count）", example = "100")
		public Long count;
	}
}