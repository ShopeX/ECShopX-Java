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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取导购任务详情成功信封（**非 ApiResult：控制器直接返回 {"data":payload}，无 code/msg 键**）。
 * data：**任务命中 → 13 基础键 + distributor_info/distributor_id = 15 键；查无 → 仅 {distributor_info:[],distributor_id:[]} 2 键（不报错）**。
 * pics DB JSON 解析（空白 → []；非法 → 原样字符串）；distributor_info=关联店铺（前 1000 关联，created DESC）
 * formatStoreRow（DistributionAdminListRow 81 键 + selfDeliveryRule）；distributor_id 平行 ID 数组。只读；GET 不触发 @ShopLog。
 * @Activated(routeAlias="salesperson.task.info")。
 */
@Schema(name = "SalespersonTaskInfoSuccessEnvelope")
public class SalespersonTaskInfoSuccessEnvelopeDoc {

	@Schema(description = "任务详情（命中 15 键；查无仅 2 空数组键）")
	public SalespersonTaskInfoDataDoc data;

	@Schema(name = "SalespersonTaskInfoData")
	public static class SalespersonTaskInfoDataDoc {

		@Schema(description = "【条件键：任务命中】任务 ID", example = "6")
		public Long task_id;

		@Schema(description = "【条件键】公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "【条件键】开始时间（Unix 秒）", example = "1765332000")
		public Long start_time;

		@Schema(description = "【条件键】结束时间（Unix 秒）", example = "1765418400")
		public Long end_time;

		@Schema(description = "【条件键】任务名", example = "双12推广任务")
		public String task_name;

		@Schema(description = "【条件键】任务类型（Integer）", example = "1")
		public Integer task_type;

		@Schema(description = "【条件键】任务指标（Integer）", example = "10")
		public Integer task_quota;

		@Schema(description = "【条件键】图片（DB JSON 解析；空白 → []；非法 → 原样字符串）", example = "[]")
		public Object pics;

		@Schema(description = "【条件键】任务内容", example = "推广商品")
		public String task_content;

		@Schema(description = "【条件键】是否全部门店（Boolean，缺省 false）", example = "false")
		public Boolean use_all_distributor;

		@Schema(description = "【条件键】取消标记（DISABLED=已取消；可 null）", example = "null")
		public String disabled;

		@Schema(description = "【条件键】创建时间（Unix 秒）", example = "1764892800")
		public Integer created;

		@Schema(description = "【条件键】更新时间（Unix 秒，可 null）", example = "null")
		public Integer updated;

		@Schema(description = "关联店铺详情数组（恒有；formatStoreRow=DistributionAdminListRow 81 键+selfDeliveryRule；created DESC；无 → []）")
		public java.util.List<cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionAdminListRowDoc> distributor_info;

		@Schema(description = "关联店铺 ID 数组（恒有；与 distributor_info 平行；无 → []）", example = "[5]")
		public java.util.List<Long> distributor_id;
	}
}
