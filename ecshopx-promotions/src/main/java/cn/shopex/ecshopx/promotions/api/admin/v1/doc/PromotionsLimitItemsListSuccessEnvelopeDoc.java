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
 * 仅 OpenAPI 文档；限购商品列表成功信封（标准 ApiResult，LimitPromotionsController.getLimitItems）。
 * data 恒 2 键 total_count/list；行恒 9 键（见 PromotionsLimitItemsListRow）。
 * 只查 item_type=normal 且 distributor_id>0；item_id ASC；page=max(1,前导数字)、pageSize≤0 → 20。
 * item_bn 模糊筛选：items LIKE %值%（转义）取 item_id ASC **前 100 个** → IN 过滤；无命中 → 恒空结果。
 * 副作用：无（只读 + 商品/分销员 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.limit_items.list.get")。
 */
@Schema(name = "PromotionsLimitItemsListSuccessEnvelope")
public class PromotionsLimitItemsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PromotionsLimitItemsListDataDoc data;

	@Schema(name = "PromotionsLimitItemsListData")
	public static class PromotionsLimitItemsListDataDoc {

		@Schema(description = "总条数（Long，同筛选条件 COUNT，含分页）", example = "2")
		public Long total_count;

		@Schema(description = "限购商品行数组（恒 9 键；无数据 []）")
		public List<PromotionsLimitItemsListRowDoc> list;
	}
}