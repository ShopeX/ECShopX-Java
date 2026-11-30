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
 * 仅 OpenAPI 文档；店铺与店铺标签解绑成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:1})}，
 * DistributorTagsController:520）。data 恒 1 键 status=**1（Integer）**。
 * 副作用（{@code DistributorTagsRelWriteService.deleteRelTags}）：按公司收窄店铺/标签 id 后，事务内删除
 * distributor_rel_tags 中所有 (distributorId, tagId) 组合（任一侧为空或无有效行则不启事务、直接返回）；成功后写操作日志（log_type=operator）。
 */
@Schema(name = "DistributionDelTagSuccessEnvelope")
public class DistributionDelTagSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "解绑结果（恒 1 键）")
	public DistributionDelTagDataDoc data;

	@Schema(name = "DistributionDelTagData")
	public static class DistributionDelTagDataDoc {

		@Schema(description = "固定 1（Integer）", example = "1")
		public Integer status;
	}
}