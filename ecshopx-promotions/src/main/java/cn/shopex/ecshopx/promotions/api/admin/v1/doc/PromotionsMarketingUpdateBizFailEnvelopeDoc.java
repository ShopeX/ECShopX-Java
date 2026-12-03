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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；修改满减满折业务失败信封（HTTP 仍 200）：类级 DINGO_422 → {"data":{message,status_code:422}}。
 * 文案族 = 创建全部文案（见 PromotionsMarketingCreateBizFailEnvelope javadoc）
 * + marketing_id 必填 / 编辑的活动不存在 / **活动已结束，不允许修改**（now>end_time）/
 * 活动数据不一致（updateInTransaction 参数与实体不符）/ 未查询到更新数据（updateById 0 行）。
 */
@Schema(name = "PromotionsMarketingUpdateBizFailEnvelope", description = "参数/规则/冲突/状态失败（HTTP 200，data.status_code=422）")
public class PromotionsMarketingUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsMarketingUpdateBizFailDataDoc data;

	@Schema(name = "PromotionsMarketingUpdateBizFailData")
	public static class PromotionsMarketingUpdateBizFailDataDoc {

		@Schema(description = "错误文案（创建文案族 + marketing_id 必填/编辑的活动不存在/活动已结束，不允许修改/活动数据不一致/未查询到更新数据）", example = "活动已结束，不允许修改")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}
