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
 * 仅 OpenAPI 文档；删除店铺标签成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * DistributorTagsController:403）。data 恒 1 键 status=true。
 * 副作用（{@code DistributorTagsDeleteService.deleteByCompanyAndTagId}）：按 company_id + tag_id 删除 distributor_tags 行；
 * 路径 tagId 无效（tryParseTagId empty）→ no-op 仍 status:true；DataIntegrityViolationException → ResourceException「数据保存失败」（200 嵌入 422）；
 * 成功后写操作日志（log_type=operator，operator_name=删除店铺标签）。
 */
@Schema(name = "DistributionTagDeleteSuccessEnvelope")
public class DistributionTagDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public DistributionTagDeleteDataDoc data;

	@Schema(name = "DistributionTagDeleteData")
	public static class DistributionTagDeleteDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}