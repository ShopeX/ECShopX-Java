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
 * 仅 OpenAPI 文档；保存门店列表背景图成功信封（**标准 ApiResult**，{@code ApiResult.ok({status,background_url})}，
 * DistributorController:3348-3351）。data 恒 2 键 status（Boolean 恒 true）+ background_url（String，trim 后回显）。
 * 副作用（{@code DistributorListBackgroundRedisService.setBackgroundUrl}）：写 Redis {@code distributor_list_background:{companyId}}；
 * 返回 false → ResourceException「背景图保存失败」（200 嵌入 422，防御分支）。本方法无 @Activated。
 */
@Schema(name = "DistributionListBackgroundSaveSuccessEnvelope")
public class DistributionListBackgroundSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（status + background_url 两键）")
	public DistributionListBackgroundSaveDataDoc data;

	@Schema(name = "DistributionListBackgroundSaveData")
	public static class DistributionListBackgroundSaveDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;

		@Schema(description = "背景图 URL（trim 后回显）", example = "https://cdn.example.com/bg.png")
		public String background_url;
	}
}