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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；提现申请业务失败 data（message + status_code 422；HTTP 仍 200）。
 * 文案：只有团长才能操作（**resolveChiefIdForCashWithdrawalApply 拒绝为 ResourceException 422，非列表端点的 Forbidden 403**）/ 当前团长没有配置店铺 / 佣金提现最少为1元（<100 分）/ 佣金单次最多提现800元（wechat >80000 分）/ 不是团长，不可以申请（锁行无）/ 请先设置提现支付宝账号信息 / 请先设置提现银行卡信息 / 申请提现金额额度超出限制（可提现佣金不足）/ 申请失败（INSERT 无 id）。
 */
@Schema(name = "CommunityWithdrawalApplyBizFailData")
public class CommunityWithdrawalApplyBizFailDataDoc {

	@Schema(description = "错误文案（九种固定）", example = "佣金提现最少为1元")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
