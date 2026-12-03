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
 * 仅 OpenAPI 文档；新建会员任务成功信封（标准 ApiResult，MemberTaskSaveService.toSaveResponse）。
 * data 恒 8 键（task_id/config_version=1/display_status=draft/name/type_category/type_detail/begin_time/end_time）。
 * 副作用（@Transactional）：INSERT member_task（published=0、off_shelf=0、config_version=1、created/updated=now）；
 * 无异步任务。POST 触发 @ShopLog。@Activated(routeAlias="promotions.member_task.create.post")。
 */
@Schema(name = "PromotionsMemberTaskCreateSuccessEnvelope")
public class PromotionsMemberTaskCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建结果（恒 8 键）")
	public PromotionsMemberTaskSaveDataDoc data;

	@Schema(name = "PromotionsMemberTaskSaveData")
	public static class PromotionsMemberTaskSaveDataDoc {

		@Schema(description = "任务 ID", example = "1")
		public Long task_id;

		@Schema(description = "配置乐观锁版本（新建 1；编辑 +1）", example = "1")
		public Long config_version;

		@Schema(description = "展示态（新建恒 draft）", example = "draft")
		public String display_status;

		@Schema(description = "任务名称", example = "首单奖励")
		public String name;

		@Schema(description = "一级类型码", example = "newcomer")
		public String type_category;

		@Schema(description = "二级类型码", example = "first_order")
		public String type_detail;

		@Schema(description = "开始时间（Unix 秒）", example = "1765296000")
		public Integer begin_time;

		@Schema(description = "结束时间（Unix 秒）", example = "1765555200")
		public Integer end_time;
	}
}