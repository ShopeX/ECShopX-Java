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

package cn.shopex.ecshopx.onecode.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取物品列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * ThingsController.getThingsList:264）。data 恒 2 键：list（行数组，见 OneCodeThingsListRow，10 键）/ total_count（**int**）。
 * 证据：ThingsListService.list:39-62——company_id 过滤 + thing_name 精确匹配（trim 非空时 eq）；created DESC；MP 分页。
 * 失败：分页校验（page/pageSize 必填、签名整数、≥1，pageSize≤50）→ **真实 422**「获取商品列表出错.」（方法级 resource=PLAIN）；
 * gate Forbidden → HTTP 200 Dingo 403；operator_type 空白 → HTTP 200 嵌入 422；@Activated 失败 → **真实 422**（PLAIN 分支，嵌入码不透出）。
 * 副作用：无（只读）。@Activated(routeAlias="onecode.things.lists")。
 */
@Schema(name = "OneCodeThingsListSuccessEnvelope")
public class OneCodeThingsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public OneCodeThingsListDataDoc data;

	/** data（恒 2 键）。证据：ThingsListService.list:58-61。 */
	@Schema(name = "OneCodeThingsListData")
	public static class OneCodeThingsListDataDoc {

		@Schema(description = "物品行数组（created DESC；每行恒 10 键；无数据 []）")
		public List<OneCodeThingsListRowDoc> list;

		@Schema(description = "总数（**int**，(int) result.getTotal()）", example = "100")
		public Integer total_count;
	}
}