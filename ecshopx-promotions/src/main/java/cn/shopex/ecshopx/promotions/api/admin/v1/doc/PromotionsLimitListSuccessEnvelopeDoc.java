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
 * 仅 OpenAPI 文档；限购列表成功信封（标准 ApiResult，LimitPromotionsController.lists）。
 * data 恒 2 键 total_count/list；行恒 21 键（见 PromotionsLimitListRow）。created DESC，LIMIT offset,max(pageSize,0)。
 * page/pageSize/distributor_id 均前导数字解析（非数字 → 0；空白 → 缺省 1/20/0）。
 * source_id=0 时回退 JWT distributor_id；distributor 操作员且 source_id>0 → 仅本店铺行。
 * 副作用：无（只读 + 多语言/分销员名 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.limit.list.get")。
 */
@Schema(name = "PromotionsLimitListSuccessEnvelope")
public class PromotionsLimitListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PromotionsLimitListDataDoc data;

	@Schema(name = "PromotionsLimitListData")
	public static class PromotionsLimitListDataDoc {

		@Schema(description = "总条数（Long，同筛选条件 COUNT）", example = "1")
		public Long total_count;

		@Schema(description = "限购行数组（恒 21 键；无数据 []）")
		public List<PromotionsLimitListRowDoc> list;
	}
}