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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存店铺进店规格成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * DistributionConfigController:338-339）。**data 恒 8 键**（保存归一化后的 payload，含 shop_lbs）。
 * 副作用（{@code DistributionStoreEntryRuleRedisService.saveInRule}）：归一化 4 必填块 + 4 可选标量后
 * 写 Redis {@code distribution:config:inRule:{sha1(companyId)}}；DataAccessException → ResourceException「服务暂不可用」
 * （resource=DINGO → HTTP 200 嵌入 422）。data schema 复用 {@code DistributionConfigInRuleData}（与读取端点同一形状）。
 */
@Schema(name = "DistributionConfigInRuleSaveSuccessEnvelope")
public class DistributionConfigInRuleSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "保存归一化后的进店规格（恒 8 键）",
			implementation = DistributionConfigInRuleGetSuccessEnvelopeDoc.DistributionConfigInRuleDataDoc.class)
	public DistributionConfigInRuleGetSuccessEnvelopeDoc.DistributionConfigInRuleDataDoc data;
}