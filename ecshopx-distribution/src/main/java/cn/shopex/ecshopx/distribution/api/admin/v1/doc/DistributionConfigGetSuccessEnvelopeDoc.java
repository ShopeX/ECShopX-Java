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
 * 仅 OpenAPI 文档；获取分润配置成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * DistributionConfigController:73）。data 恒 2 键 company_id + distributor
 * （{@code DistributionConfigRedisReadService.getMergedDistributionConfig}:48-63，默认结构合并 Redis）。
 * distributor 默认 6 键（show/distributor/seller/popularize_seller/distributor_seller/plan_limit_time，缺省 0）；
 * Redis 深合并可覆盖/追加键（透传）。
 */
@Schema(name = "DistributionConfigGetSuccessEnvelope")
public class DistributionConfigGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分润配置（恒 2 键）")
	public DistributionConfigGetDataDoc data;

	@Schema(name = "DistributionConfigGetData")
	public static class DistributionConfigGetDataDoc {

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "分销分润配置（默认 6 键；Redis 深合并可覆盖/追加键）")
		public DistributionConfigDistributorDoc distributor;
	}

	@Schema(name = "DistributionConfigDistributor", description = "分销分润配置（默认 6 键，缺省 0）")
	public static class DistributionConfigDistributorDoc {

		@Schema(description = "是否展示（缺省 0）", example = "0")
		public Integer show;

		@Schema(description = "分销员分润比例（缺省 0）", example = "0")
		public Integer distributor;

		@Schema(description = "卖家分润比例（缺省 0）", example = "0")
		public Integer seller;

		@Schema(description = "推广卖家分润比例（百分比，缺省 0）", example = "0")
		public Integer popularize_seller;

		@Schema(description = "分销员卖家分润比例（缺省 0）", example = "0")
		public Integer distributor_seller;

		@Schema(description = "计划限制时间（缺省 0）", example = "0")
		public Integer plan_limit_time;
	}
}