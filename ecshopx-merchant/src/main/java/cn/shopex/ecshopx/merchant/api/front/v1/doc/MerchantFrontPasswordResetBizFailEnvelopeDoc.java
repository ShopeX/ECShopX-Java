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

package cn.shopex.ecshopx.merchant.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 重置商户登录密码业务失败信封（**HTTP 仍 200**，类级 DINGO →
 * {"data":{message,status_code:422}}，无 code/msg 键）。
 * 固定文案（证据 MerchantSettlementApplyMemberResolveService / MerchantWxappPasswordResetService /
 * CompanysMerchantOperatorPasswordResetService）：
 * 平台不支持商户入驻（会员 JWT 无申请行且平台关闭）；提交失败，请重试（自动新建插入失败）；
 * 商户数据不存在（merchant 行缺失）；操作员信息不完整（主操作员缺失）；该账号不存在；未查询到更新数据。
 * claims/申请行校验失败 → 真实 401 标准 ApiResult（MerchantFrontUnauthorizedPlainEnvelope）。
 */
@Schema(
		name = "MerchantFrontPasswordResetBizFailEnvelope",
		description = "重置商户密码业务失败信封（HTTP 200，data.status_code=422）")
public class MerchantFrontPasswordResetBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MerchantFrontPasswordResetBizFailDataDoc data;

	@Schema(name = "MerchantFrontPasswordResetBizFailData")
	public static class MerchantFrontPasswordResetBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 6 条）", example = "商户数据不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
