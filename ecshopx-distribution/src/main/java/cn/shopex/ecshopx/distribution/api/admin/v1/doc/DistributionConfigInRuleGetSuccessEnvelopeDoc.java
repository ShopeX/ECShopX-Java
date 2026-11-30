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
 * 仅 OpenAPI 文档；获取店铺进店规格成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * DistributionConfigController:329-330），对应 {@code DistributionStoreEntryRuleRedisService.getInRule}：
 * 读 Redis {@code distribution:config:inRule:{sha1(companyId)}}，命中且可解析 → 返回保存的 payload（8 键，含 shop_lbs）；
 * 空/null/解析失败 → {@code defaultInRuleMap}（**7 键，无 shop_lbs**）并回写 Redis。
 * 固定键证据：{@code saveInRule} payload 与 {@code defaultInRuleMap}。各 block status 为 Boolean、sort/express_time 为 Integer。
 * 副作用：默认形态会回写 Redis（写失败 → ResourceException「服务暂不可用」→ 200 嵌入 422）。
 */
@Schema(name = "DistributionConfigInRuleGetSuccessEnvelope")
public class DistributionConfigInRuleGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "进店规格（保存态 8 键；默认态 7 键，无 shop_lbs）")
	public DistributionConfigInRuleDataDoc data;

	@Schema(name = "DistributionConfigInRuleData")
	public static class DistributionConfigInRuleDataDoc {

		@Schema(description = "分销员进店码开关块")
		public DistributionConfigInRuleDistributorCodeDoc distributor_code;

		@Schema(description = "店员进店开关块（含 express_time）")
		public DistributionConfigInRuleShopAssistantDoc shop_assistant;

		@Schema(description = "白名单进店开关块")
		public DistributionConfigInRuleShopWhiteDoc shop_white;

		@Schema(description = "店员进店 Pro 开关块")
		public DistributionConfigInRuleShopAssistantProDoc shop_assistant_pro;

		@Schema(
				description = "LBS 定位开关（Boolean）。**默认态无此键**，保存（saveInRule）后出现",
				example = "false")
		public Boolean shop_lbs;

		@Schema(description = "进店方式（Integer，缺省 1）", example = "1")
		public Integer radio_type;

		@Schema(description = "默认店铺（缺省 0；保存时原样透传，可为数字/字符串）", example = "0")
		public Integer default_shop;

		@Schema(description = "介绍页（String，缺省空串）", example = "")
		public String intro_page;
	}

	@Schema(name = "DistributionConfigInRuleDistributorCode")
	public static class DistributionConfigInRuleDistributorCodeDoc {

		@Schema(description = "开关（Boolean，缺省 true）", example = "true")
		public Boolean status;

		@Schema(description = "排序（Integer，缺省 1）", example = "1")
		public Integer sort;
	}

	@Schema(name = "DistributionConfigInRuleShopAssistant")
	public static class DistributionConfigInRuleShopAssistantDoc {

		@Schema(description = "开关（Boolean，缺省 false）", example = "false")
		public Boolean status;

		@Schema(description = "快递时效（Integer，缺省 0）", example = "0")
		public Integer express_time;

		@Schema(description = "排序（Integer，缺省 2）", example = "2")
		public Integer sort;
	}

	@Schema(name = "DistributionConfigInRuleShopWhite")
	public static class DistributionConfigInRuleShopWhiteDoc {

		@Schema(description = "开关（Boolean，缺省 false）", example = "false")
		public Boolean status;

		@Schema(description = "排序（Integer，缺省 3）", example = "3")
		public Integer sort;
	}

	@Schema(name = "DistributionConfigInRuleShopAssistantPro")
	public static class DistributionConfigInRuleShopAssistantProDoc {

		@Schema(description = "开关（Boolean，缺省 true）", example = "true")
		public Boolean status;

		@Schema(description = "排序（Integer，缺省 4）", example = "4")
		public Integer sort;
	}
}