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
 * 仅 OpenAPI 文档；签到记录列表成功信封（标准 ApiResult，CheckInController.getCheckInList）。
 * data 恒 2 键 total_count（**Integer**，Long.intValue）/list（行 6 键基础 + 条件 user_name）。
 * 过滤：company_id + user_id>0 精确（优先）；否则 mobile 查会员（查有 → uid 过滤；**查无 → user_id IS NULL 匿名行**）；
 * start_date/end_date yyyy-MM-dd → create_time yyyyMMdd 整数 ≥/≤（**任一格式非法 → 直接成功空列表**）；
 * create_time DESC；page/pageSize 缺省 1/20，**<1 → list=[] 但 total_count 仍真实计数**。
 * 副作用：无（只读 + 会员摘要 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="Promotions.checkin.list")。
 */
@Schema(name = "PromotionsCheckInListSuccessEnvelope")
public class PromotionsCheckInListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PromotionsCheckInListDataDoc data;

	@Schema(name = "PromotionsCheckInListData")
	public static class PromotionsCheckInListDataDoc {

		@Schema(description = "总条数（**Integer**；分页 <1 时仍真实计数）", example = "1")
		public Integer total_count;

		@Schema(description = "签到行数组（6 键基础 + 条件 user_name；无数据 []）")
		public List<PromotionsCheckInListRowDoc> list;
	}
}
