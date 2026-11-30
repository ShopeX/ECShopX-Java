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
 * 仅 OpenAPI 文档；保存分润配置请求体（{@code @Valid @FlexibleBody SetDistributionConfigRequest}）。
 * 证据：{@code DistributionConfigController.setConfig} + {@code DistributionConfigSetService.setConfig}:63-112。
 * distributor 对象 6 键均必填（服务校验，缺失 → BadRequestException → badRequest=DINGO_422 → 嵌入 422）：
 * show（是否开启分润配置）/distributor（拉新店铺分润配置必填）/seller（拉新导购分润配置必填）/
 * popularize_seller（推广导购分润配置必填）/distributor_seller（门店开单分润配置必填）/plan_limit_time（结算时间必填）。
 * DTO 无 bean-validation 注解，@Valid 不产生字段约束；校验均在服务层。
 */
@Schema(name = "DistributionConfigSetBody", description = "保存分润配置请求体（distributor 6 键均必填）")
public class DistributionConfigSetBodyDoc {

	@Schema(description = "分销分润配置（**必填**；6 键均必填）", requiredMode = Schema.RequiredMode.REQUIRED)
	public DistributorDoc distributor;

	@Schema(name = "DistributionConfigSetDistributor", description = "分销分润配置（6 键均必填）")
	public static class DistributorDoc {

		@Schema(description = "是否开启分润配置（**必填**；缺失 → 嵌入 422 是否开启分润配置）",
				requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
		public Object show;

		@Schema(description = "拉新店铺分润比例（**必填**；缺失 → 嵌入 422 拉新店铺分润配置必填）",
				requiredMode = Schema.RequiredMode.REQUIRED, example = "5")
		public Object distributor;

		@Schema(description = "拉新导购分润比例（**必填**；缺失 → 嵌入 422 拉新导购分润配置必填）",
				requiredMode = Schema.RequiredMode.REQUIRED, example = "5")
		public Object seller;

		@Schema(description = "推广导购分润比例（**必填**；缺失 → 嵌入 422 推广导购分润配置必填）",
				requiredMode = Schema.RequiredMode.REQUIRED, example = "5")
		public Object popularize_seller;

		@Schema(description = "门店开单分润比例（**必填**；缺失 → 嵌入 422 门店开单分润配置必填）",
				requiredMode = Schema.RequiredMode.REQUIRED, example = "5")
		public Object distributor_seller;

		@Schema(description = "结算时间（**必填**；缺失 → 嵌入 422 结算时间必填）",
				requiredMode = Schema.RequiredMode.REQUIRED, example = "7")
		public Object plan_limit_time;
	}
}