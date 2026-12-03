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
 * 仅 OpenAPI 文档；额外积分列表成功信封（标准 ApiResult，ExtraPointActivityController.getActivityList）。
 * data 恒 2 键 total_count（Long）/list（行 16 键基础，复用 PromotionsExtraPointInfoRow；**列表无 storeLists**）。
 * 过滤（参数经 request.getParameter 读取）：company_id + title LIKE（loose-empty 忽略，%_/\\ 转义）；
 * **begin_time 非 loose-empty 才生效**：begin_time ≥ 归一秒（纯数字毫秒≥1e12 除 1000，否则前导数字）
 * 且 **end_time <= endBound——end_time 缺失/loose-empty 时 endBound=null → SQL end_time <= NULL 恒假 → 空结果**；
 * created DESC；page 最小 1、pageSize 缺省 10 钳制 [1,500]（controller 非数字回退缺省）。
 * 副作用：无（只读）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.extrapoints.lists")。
 */
@Schema(name = "PromotionsExtraPointListSuccessEnvelope")
public class PromotionsExtraPointListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PromotionsExtraPointListDataDoc data;

	@Schema(name = "PromotionsExtraPointListData")
	public static class PromotionsExtraPointListDataDoc {

		@Schema(description = "总条数（Long）", example = "1")
		public Long total_count;

		@Schema(description = "活动行数组（16 键基础；无数据 []）")
		public List<PromotionsExtraPointInfoRowDoc> list;
	}
}
