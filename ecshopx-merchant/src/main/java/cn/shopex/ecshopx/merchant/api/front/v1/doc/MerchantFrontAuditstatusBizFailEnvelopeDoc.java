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
 * 仅 OpenAPI 文档；H5 商户入驻审核结果业务失败信封（**HTTP 仍 200**，类级 DINGO → {"data":{message,status_code:422}}）。
 * 固定文案（证据 AuditstatusService / DetailQueryService / LoginInfoService / 会员申请 resolve）：
 * 入驻申请查询失败（申请行缺失）；商户数据不存在（过审但 merchant 行缺失）；操作员信息不完整（主操作员缺失）；
 * 未查询到更新数据（初始密码写入 0 行）；平台不支持商户入驻 / 提交失败，请重试（会员通道自动新建）。
 */
@Schema(
		name = "MerchantFrontAuditstatusBizFailEnvelope",
		description = "商户入驻审核结果业务失败信封（HTTP 200，data.status_code=422）")
public class MerchantFrontAuditstatusBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MerchantFrontAuditstatusBizFailDataDoc data;

	@Schema(name = "MerchantFrontAuditstatusBizFailData")
	public static class MerchantFrontAuditstatusBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 6 条）", example = "商户数据不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
