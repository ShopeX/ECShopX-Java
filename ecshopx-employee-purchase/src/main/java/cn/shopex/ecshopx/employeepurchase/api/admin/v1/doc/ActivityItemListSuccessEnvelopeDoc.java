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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取活动商品列表成功信封（**标准 ApiResult**，{@code ApiResult.ok({total_count,list})}，
 * ActivityController:228-231）。data 恒 2 键 total_count（去重 goods 总数）+ list（按 goods_id 分组的头行数组）。
 * 证据：{@code EmployeePurchaseActivityItemListService.getActivityItemList}（:100-184）result.put("total_count"/"list")；
 * total_count=0 或翻页越界 → list=[]。只读查询，无写库。@Activated(routeAlias="employeepurchase.activity.items.list")。
 */
@Schema(name = "ActivityItemListSuccessEnvelope")
public class ActivityItemListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键 total_count + list）")
	public ActivityItemListDataDoc data;

	@Schema(name = "ActivityItemListData")
	public static class ActivityItemListDataDoc {

		@Schema(description = "去重 goods 总数（countDistinctGoods）", example = "1")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = ActivityItemListRowDoc.class),
				arraySchema = @Schema(description = "活动商品头行数组（按 goods_id 分组；空则 []）"))
		public List<ActivityItemListRowDoc> list;
	}
}