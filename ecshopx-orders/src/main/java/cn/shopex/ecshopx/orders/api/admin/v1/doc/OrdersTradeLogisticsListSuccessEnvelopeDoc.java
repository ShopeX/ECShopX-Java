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
 * 仅 OpenAPI 文档；可用物流列表成功信封（**标准 ApiResult**，CompanyRelLogisticsController.getLogisticsList:496）。
 * data 恒 2 键 total_count/list（CompanyRelLogisticsTradeListService.getLogisticsList:41-73）。
 * total_count 恒 Long（COUNT(*) company_rel_logistics，company_id+distributor_id+supplier_id；**不含虚拟其他行**）。
 * list **恒前插虚拟行 {value:"OTHER",name:"其他"}**，后接 DB 行（id DESC LIMIT 100，**可少于 total_count**）。
 * DB 行恒 2 键 value/name：Redis kuaidiTypeOpenConfig=kuaidi100 → value=kuaidi_code，否则 value=corp_code；name=corp_name。
 * supplier 会话（operator_type=supplier 且 operator_id 非 null）supplier_id=operator_id，否则 0。
 * 副作用：无（只读 Redis + SELECT）；GET 不触发 @ShopLog。@Activated(routeAlias="trade.logistics.list")。
 */
@Schema(name = "OrdersTradeLogisticsListSuccessEnvelope")
public class OrdersTradeLogisticsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public OrdersTradeLogisticsListDataDoc data;

	@Schema(name = "OrdersTradeLogisticsListData")
	public static class OrdersTradeLogisticsListDataDoc {

		@Schema(description = "关联总数（Long；COUNT 不含虚拟其他行；list DB 行上限 100 可少于此值）", example = "1")
		public Long total_count;

		@Schema(description = "物流选项数组（**首元素恒虚拟 {value:OTHER,name:其他}**，后接 DB 行 id DESC 上限 100；无关联时仅虚拟行）")
		public List<OrdersTradeLogisticsOptionDoc> list;
	}

	/** 物流选项行恒 2 键。证据：getLogisticsList:63-68 + CompanyRelLogisticsMapper @Select 别名。 */
	@Schema(name = "OrdersTradeLogisticsOption", description = "物流选项（恒 2 键 value/name）")
	public static class OrdersTradeLogisticsOptionDoc {

		@Schema(description = "编码（虚拟行恒 OTHER；DB 行：启用渠道=kuaidi100 → kuaidi_code，否则 corp_code）", example = "SF")
		public String value;

		@Schema(description = "名称（虚拟行恒 其他；DB 行 corp_name）", example = "顺丰")
		public String name;
	}
}