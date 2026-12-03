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
 * 仅 OpenAPI 文档；积分升值列表成功信封（标准 ApiResult，PointupvaluationActivityController.getActivityList）。
 * data 恒 2 键 total_count/list；行恒 16 键（见 PromotionsPointupvaluationListRow）。activity_id DESC，DB 分页。
 * 筛选：title LIKE **%值%（未转义）**；activity_status waiting/ongoing/it_has_ended SQL 分支（其他值仅时间过滤）；
 * begin_time+end_time **须同时非空才生效**（纯数字秒/毫秒 ≥1e12 ÷1000；非法 → 422「时间格式不正确」）。
 * 副作用：无（只读 + 多语言 lookup，@Transactional(readOnly)）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.pointupvaluation.list")。
 */
@Schema(name = "PromotionsPointupvaluationListSuccessEnvelope")
public class PromotionsPointupvaluationListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PromotionsPointupvaluationListDataDoc data;

	@Schema(name = "PromotionsPointupvaluationListData")
	public static class PromotionsPointupvaluationListDataDoc {

		@Schema(description = "总条数（Long，同筛选条件 COUNT）", example = "1")
		public Long total_count;

		@Schema(description = "活动行数组（恒 16 键；无数据 []）")
		public List<PromotionsPointupvaluationListRowDoc> list;
	}
}