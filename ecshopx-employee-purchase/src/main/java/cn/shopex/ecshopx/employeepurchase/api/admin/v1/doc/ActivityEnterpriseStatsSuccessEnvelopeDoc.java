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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取活动企业行为统计成功信封（**标准 ApiResult**，{@code ApiResult.ok({list})}，
 * ActivityController:622-623）。data 恒 1 键 list（企业行为统计行数组，7 键；无数据则 []）。
 * 只读查询。@Activated(routeAlias="employeepurchase.activity.enterprise_behavior_stats")。
 */
@Schema(name = "ActivityEnterpriseStatsSuccessEnvelope")
public class ActivityEnterpriseStatsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "统计列表（恒 1 键 list）")
	public ActivityEnterpriseStatsDataDoc data;

	@Schema(name = "ActivityEnterpriseStatsData")
	public static class ActivityEnterpriseStatsDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = ActivityEnterpriseStatsRowDoc.class),
				arraySchema = @Schema(description = "企业行为统计行数组（7 键；空则 []）"))
		public List<ActivityEnterpriseStatsRowDoc> list;
	}
}