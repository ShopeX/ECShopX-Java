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
 * 仅 OpenAPI 文档；商户详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * MerchantController.getDetail:279-286）。data 为详情行（见 MerchantDetailGetRow）：
 * 默认模式 30 固定键 + 2 条件键（mobile/contact_mobile）；action=edit 时 29 固定 + 2 条件（无 datapass_block、不脱敏）。
 * 失败（HTTP 200 Dingo）：403 未激活 / 未激活或者被禁止登入；422 商户数据查询失败 / 商户类目格式不正确 /
 * 商户类目必填 / 商户类目级别不正确。path id 非法 → 真实 400「无效的商户ID」。
 * 副作用：datapass 审计——非豁免账号（admin / 商户主号 / 自配送员工豁免）校验通过时 INSERT operator_data_pass_log；
 * 未通过置 request 属性 x-datapass-block=1（触发脱敏）。其余只读。
 * @Activated(routeAlias="merchant.detail.get") + @DataPass。
 */
@Schema(name = "MerchantDetailGetSuccessEnvelope")
public class MerchantDetailGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "商户详情行（默认 30 固定 + 2 条件键；edit 模式无 datapass_block）")
	public MerchantDetailGetRowDoc data;
}