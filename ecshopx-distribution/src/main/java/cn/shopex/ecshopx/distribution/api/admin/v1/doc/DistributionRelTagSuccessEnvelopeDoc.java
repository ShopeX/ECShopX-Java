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
 * 仅 OpenAPI 文档；店铺关联标签成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * DistributorTagsController:483）。data 恒 1 键 status=true。
 * 副作用（{@code DistributorTagsRelWriteService.applyRelTags}，事务内）：按公司收窄后写入 distributor_rel_tags 关联
 * （店铺数组×标签数组笛卡尔积去重插入；单店铺替换其标签；单标签替换其店铺）；成功后写操作日志（log_type=operator，operator_name=关联店铺标签）。
 */
@Schema(name = "DistributionRelTagSuccessEnvelope")
public class DistributionRelTagSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "关联结果（恒 1 键）")
	public DistributionRelTagDataDoc data;

	@Schema(name = "DistributionRelTagData")
	public static class DistributionRelTagDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}