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
 * 仅 OpenAPI 文档；新增白名单成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * DistributorWhiteListController:93-95）。data 恒 1 键 status=true。
 * 副作用（{@code DistributorWhiteListAddService.addWhiteList}）：id 存在时先删旧 mobile 行；按 distributor_id 逐个插入
 * distributor_white_list（mobile trim、username、created/updated=当前 Unix 秒）+ 多语言写入；distributor_id 空数组 → 仅删旧不插入仍 status:true。
 * 本方法无 @Activated。
 */
@Schema(name = "DistributionWhiteListAddSuccessEnvelope")
public class DistributionWhiteListAddSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新增结果（恒 1 键）")
	public DistributionWhiteListAddDataDoc data;

	@Schema(name = "DistributionWhiteListAddData")
	public static class DistributionWhiteListAddDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}