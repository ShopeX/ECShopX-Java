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
 * 仅 OpenAPI 文档；获取体测数据所有会员成功信封（标准 ApiResult，UserDailyRecordAllUserListService.getAllUserList）。
 * data 恒 3 键：list（12 固定键 + 动态字段键）+ total_count（DISTINCT user_id 计数）+ colstitle（列定义数组）。
 * **固定第 1 页 20 条（page/pageSize 入参被忽略）**；form_type 非 physical 或 Redis settingPhysical:{company} 无 temp_id → 空三键结果。
 * mobile/username 筛选为加密精确 eq（username 覆盖 mobile 筛选）。只读（含 Redis 读）。
 * @Activated(routeAlias="selfhelp.physical.alluserlist")。
 */
@Schema(name = "SelfservicePhysicalAllUserListSuccessEnvelope")
public class SelfservicePhysicalAllUserListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 3 键）")
	public SelfservicePhysicalAllUserListDataDoc data;

	@Schema(name = "SelfservicePhysicalAllUserListData")
	public static class SelfservicePhysicalAllUserListDataDoc {

		@Schema(description = "会员行数组（12 固定键 + 动态字段键；空 []）")
		public java.util.List<SelfservicePhysicalAllUserRowDoc> list;

		@Schema(description = "会员总数（DISTINCT user_id）", example = "1")
		public Long total_count;

		@Schema(description = "列定义（prop/label；空 []）")
		public java.util.List<SelfservicePhysicalAllUserColsTitleDoc> colstitle;
	}
}
