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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；导出权益空店铺形态（**标准 ApiResult 信封**，ExportDataController.exportRightData:564-568）：
 * shop_id 有效但店铺会员交集为空（RightsExportFilterAssembler:117-127）→ {code:200,msg:success,data:{list:[],total_count:0}}。
 * 与入队形态（裸 {"status":true}）互斥。
 */
@Schema(name = "OrdersRightsExportEmptyShop")
public class OrdersRightsExportEmptyShopDoc {

	@Schema(description = "业务码，固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "空列表数据（恒 2 键）")
	public OrdersRightsExportEmptyShopDataDoc data;

	@Schema(name = "OrdersRightsExportEmptyShopData")
	public static class OrdersRightsExportEmptyShopDataDoc {

		@Schema(description = "恒空数组", example = "[]")
		public List<Object> list;

		@Schema(description = "恒 0", example = "0")
		public Integer total_count;
	}
}