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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 内购活动商品列表 data（getActivityItemListForFront）。purchase_mode 取自活动行（putPurchaseModeRoot；活动不存在 → null，不报错）。
 */
@Schema(name = "EmployeeActivityItemsListData", description = "H5 活动商品列表 data（3 固定键）")
public class EmployeeActivityItemsListDataDoc {

	@Schema(description = "命中 SPU 总数（COUNT DISTINCT goods_id）", example = "1")
	public Long total_count;

	@Schema(description = "活动购买方式（cash/prepaid_point；活动不存在或旧活动 → null）", example = "cash", nullable = true)
	public String purchase_mode;

	@Schema(description = "SPU 主行列表（行键见 EmployeeActivityItemsListRow；total_count=0 或页超界 → []）")
	public java.util.List<EmployeeActivityItemsListRowDoc> list;
}
