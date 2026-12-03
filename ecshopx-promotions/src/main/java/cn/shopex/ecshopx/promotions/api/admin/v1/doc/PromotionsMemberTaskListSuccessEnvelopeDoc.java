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
 * 仅 OpenAPI 文档；会员任务列表成功信封（标准 ApiResult，MemberTasksController.list）。
 * data 恒 4 键 total_count/page/page_size/list（**total=0 时 list 在末位，否则同序**）；行恒 11 键。
 * 筛选：task_id CAST CHAR LIKE / name LIKE（**未转义 %/_**）/ type_detail 精确 / filter_begin+filter_end 区间相交（须成对）/
 * display_status 4 枚举 SQL 分支；task_id DESC；page≥1、page_size 钳制 1-100。
 * 副作用：无（只读 + 券名 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.member_task.list.get")。
 */
@Schema(name = "PromotionsMemberTaskListSuccessEnvelope")
public class PromotionsMemberTaskListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 4 键）")
	public PromotionsMemberTaskListDataDoc data;

	@Schema(name = "PromotionsMemberTaskListData")
	public static class PromotionsMemberTaskListDataDoc {

		@Schema(description = "总条数（Long，同筛选条件 COUNT）", example = "1")
		public Long total_count;

		@Schema(description = "页码回显（≥1）", example = "1")
		public Integer page;

		@Schema(description = "每页条数回显（1-100，缺省 20）", example = "20")
		public Integer page_size;

		@Schema(description = "任务行数组（恒 11 键；无数据 []）")
		public List<PromotionsMemberTaskListRowDoc> list;
	}
}