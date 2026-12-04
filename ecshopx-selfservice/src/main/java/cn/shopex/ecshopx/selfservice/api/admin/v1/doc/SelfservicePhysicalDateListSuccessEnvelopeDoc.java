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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取所有记录的日期列表成功信封（标准 ApiResult，UserDailyRecordDateListService.getRecordDateList）。
 * data 恒 2 键 list（2 键行，DISTINCT record_date）+ total_count。pageSize ≤0 → 全量；>0 分页（page ≤0 归一 1）。
 * form_type 非 physical / Redis 无 temp_id → tempId=0 查询（通常空）。只读（含 Redis）。
 * @Activated(routeAlias="selfhelp.physical.datelist")。
 */
@Schema(name = "SelfservicePhysicalDateListSuccessEnvelope")
public class SelfservicePhysicalDateListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键）")
	public SelfservicePhysicalDateListDataDoc data;

	@Schema(name = "SelfservicePhysicalDateListData")
	public static class SelfservicePhysicalDateListDataDoc {

		@Schema(description = "日期行数组（2 键；空 []）")
		public java.util.List<SelfservicePhysicalDateListRowDoc> list;

		@Schema(description = "日期总数（DISTINCT record_date）", example = "1")
		public Long total_count;
	}
}
