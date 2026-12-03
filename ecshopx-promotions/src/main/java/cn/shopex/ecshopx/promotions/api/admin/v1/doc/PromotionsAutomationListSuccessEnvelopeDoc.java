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
 * 仅 OpenAPI 文档；自动化营销列表成功信封（标准 ApiResult，ActivityPromotionsController.getActivityList）。
 * data 恒 2 键 total_count（Long）/list（行恒 15 键，复用 PromotionsAutomationCreateRow；title 经多语言覆盖）。
 * **Tab 语义**：activity_status=valid（trim 精确）→ status=valid 且 end_time>now；**其余任意值（含缺失）→ status=invalid 全部**。
 * created DESC，DB 分页（page 缺省 1、pageSize 缺省 10；非空白严格正整数否则 422「分页参数格式不正确」）。
 * country_code 非空白优先作为多语言 langTag（缺省 zh-CN）。
 * 副作用：无（只读 + 多语言 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.activity.lists")。
 */
@Schema(name = "PromotionsAutomationListSuccessEnvelope")
public class PromotionsAutomationListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PromotionsAutomationListDataDoc data;

	@Schema(name = "PromotionsAutomationListData")
	public static class PromotionsAutomationListDataDoc {

		@Schema(description = "总条数（Long）", example = "1")
		public Long total_count;

		@Schema(description = "活动行数组（恒 15 键；无数据 []）")
		public List<PromotionsAutomationCreateRowDoc> list;
	}
}
