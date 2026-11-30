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
 * 仅 OpenAPI 文档；获取门店列表背景图成功信封（**标准 ApiResult**，{@code ApiResult.ok({background_url})}，
 * DistributorController:3228-3229）。data 恒 1 键 background_url（String）。
 * 来源 {@code DistributorListBackgroundRedisService.getBackgroundUrl}：读 Redis {@code distributor_list_background:{companyId}}，
 * 空/字面 null → 空串，否则 trim 返回。只读无副作用；本方法无 @Activated。
 */
@Schema(name = "DistributionListBackgroundGetSuccessEnvelope")
public class DistributionListBackgroundGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "背景图结果（恒 1 键）")
	public DistributionListBackgroundGetDataDoc data;

	@Schema(name = "DistributionListBackgroundGetData")
	public static class DistributionListBackgroundGetDataDoc {

		@Schema(description = "背景图 URL（未设置 → 空串）", example = "")
		public String background_url;
	}
}