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
 * 仅 OpenAPI 文档；商户信息成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * MerchantController.getInfo）。data 为详情行（见 MerchantInfoGetRow）：29 固定键 + 2 条件键
 * （mobile/contact_mobile：settlement_apply_id 非空且申请 mobile 非空时才有，列原值不解密）；
 * **无 datapass_block、不脱敏**（本方法无 @DataPass）。merchant_id 取 Operator JWT。
 * 失败（HTTP 200 Dingo）：403 未激活 / 未激活或者被禁止登入；422 商户ID不能为空 / 商户数据查询失败 /
 * 商户类目格式不正确 / 商户类目必填 / 商户类目级别不正确。JWT merchant_id 非数字 → 真实 400「无效的商户ID」。
 * 副作用：无（只读）。@Activated(routeAlias="merchant.info.get")。
 */
@Schema(name = "MerchantInfoGetSuccessEnvelope")
public class MerchantInfoGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "商户信息行（29 固定 + 2 条件键；无 datapass_block）")
	public MerchantInfoGetRowDoc data;
}