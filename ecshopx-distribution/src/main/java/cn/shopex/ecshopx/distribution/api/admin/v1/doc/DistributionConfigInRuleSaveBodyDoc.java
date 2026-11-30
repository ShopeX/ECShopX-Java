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
 * 仅 OpenAPI 文档；保存店铺进店规格请求体（{@code @FlexibleBody Map}，DistributionConfigController:333-340 →
 * {@code DistributionStoreEntryRuleRedisService.saveInRule}）。
 * 4 个嵌套块**必填**（{@code requireNestedMap}：缺失 → BadRequestException「缺少 X」；非对象 →「X 格式错误，应为对象」；
 * 类级 badRequest=DINGO_422 → HTTP 200 嵌入 422）。块内 status/sort/express_time 宽松强制（缺省 sort 1/2/3/4、express_time 0）；
 * status 接受 Boolean 或「true」字符串，sort/express_time/radio_type 接受数字或数字字符串。
 * shop_lbs/radio_type/default_shop/intro_page 可选（缺省 false/0/0/""）。block schema 复用读取端点同一实体形状。
 */
@Schema(name = "DistributionConfigInRuleSaveBody")
public class DistributionConfigInRuleSaveBodyDoc {

	@Schema(
			description = "分销员进店码开关块（必填对象；status/sort 可选，宽松强制）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			implementation = DistributionConfigInRuleGetSuccessEnvelopeDoc.DistributionConfigInRuleDistributorCodeDoc.class)
	public DistributionConfigInRuleGetSuccessEnvelopeDoc.DistributionConfigInRuleDistributorCodeDoc distributor_code;

	@Schema(
			description = "店员进店开关块（必填对象；status/express_time/sort 可选，宽松强制）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			implementation = DistributionConfigInRuleGetSuccessEnvelopeDoc.DistributionConfigInRuleShopAssistantDoc.class)
	public DistributionConfigInRuleGetSuccessEnvelopeDoc.DistributionConfigInRuleShopAssistantDoc shop_assistant;

	@Schema(
			description = "白名单进店开关块（必填对象；status/sort 可选，宽松强制）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			implementation = DistributionConfigInRuleGetSuccessEnvelopeDoc.DistributionConfigInRuleShopWhiteDoc.class)
	public DistributionConfigInRuleGetSuccessEnvelopeDoc.DistributionConfigInRuleShopWhiteDoc shop_white;

	@Schema(
			description = "店员进店 Pro 开关块（必填对象；status/sort 可选，宽松强制）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			implementation = DistributionConfigInRuleGetSuccessEnvelopeDoc.DistributionConfigInRuleShopAssistantProDoc.class)
	public DistributionConfigInRuleGetSuccessEnvelopeDoc.DistributionConfigInRuleShopAssistantProDoc shop_assistant_pro;

	@Schema(description = "LBS 定位开关（可选，Boolean 或「true」字符串，缺省 false）", example = "false")
	public Boolean shop_lbs;

	@Schema(description = "进店方式（可选，数字或数字字符串，缺省 0）", example = "1")
	public Integer radio_type;

	@Schema(description = "默认店铺（可选，原样透传，缺省 0）", example = "0")
	public Integer default_shop;

	@Schema(description = "介绍页（可选，String.valueOf 强制，缺省空串）", example = "")
	public String intro_page;
}