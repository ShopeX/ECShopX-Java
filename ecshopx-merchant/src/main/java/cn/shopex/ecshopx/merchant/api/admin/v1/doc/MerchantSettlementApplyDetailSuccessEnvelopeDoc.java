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

/**
 * 仅 OpenAPI 文档；商户入驻申请详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * MerchantSettlementApplyController.getDetail:185）。data 为详情行（见 MerchantSettlementApplyDetailRow，31 属性）。
 * **selectById 无 company 范围过滤**；path id 非法或申请查无 → 嵌入 422「入驻申请查询失败」。
 * 失败（HTTP 200 Dingo）：403 未激活 / 未激活或者被禁止登入 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加。
 * 副作用：datapass 审计——非豁免账号校验通过时 INSERT operator_data_pass_log；未通过置 request 属性
 * x-datapass-block=1（触发 7 键脱敏）。其余只读。
 * @DataPass + @Activated(routeAlias="merchant.settlement.apply.detail")。
 */
@Schema(name = "MerchantSettlementApplyDetailSuccessEnvelope")
public class MerchantSettlementApplyDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "入驻申请详情行（30 固定键 + datapass_block）")
	public MerchantSettlementApplyDetailRowDoc data;
}