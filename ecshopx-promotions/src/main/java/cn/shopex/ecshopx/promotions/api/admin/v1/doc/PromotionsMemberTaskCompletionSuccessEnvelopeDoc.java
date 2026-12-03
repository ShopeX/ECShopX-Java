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
import java.util.List;

/**
 * 仅 OpenAPI 文档；会员任务完成明细成功信封（标准 ApiResult，MemberTasksController.completions）。
 * data 恒 6 键 task_id/grant_status_filter/total_count/page/page_size/list；行恒 9 键。
 * grant_status_filter 归一 all/granted/failed（其他/空 → all）；voided=0，completion_id DESC；page≥1、page_size 1-100。
 * 副作用：无（只读 + 会员摘要 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.member_task.completions.get")。
 */
@Schema(name = "PromotionsMemberTaskCompletionSuccessEnvelope")
public class PromotionsMemberTaskCompletionSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "明细数据（恒 6 键）")
	public PromotionsMemberTaskCompletionDataDoc data;

	@Schema(name = "PromotionsMemberTaskCompletionData")
	public static class PromotionsMemberTaskCompletionDataDoc {

		@Schema(description = "任务 ID（path 回显）", example = "1")
		public Long task_id;

		@Schema(description = "发奖状态筛选回显（归一 all/granted/failed）", example = "all")
		public String grant_status_filter;

		@Schema(description = "总条数（Long，同筛选 COUNT）", example = "1")
		public Long total_count;

		@Schema(description = "页码回显（≥1）", example = "1")
		public Integer page;

		@Schema(description = "每页条数回显（1-100，缺省 20）", example = "20")
		public Integer page_size;

		@Schema(description = "完成明细行数组（恒 9 键；无数据 []）")
		public List<PromotionsMemberTaskCompletionRowDoc> list;
	}
}