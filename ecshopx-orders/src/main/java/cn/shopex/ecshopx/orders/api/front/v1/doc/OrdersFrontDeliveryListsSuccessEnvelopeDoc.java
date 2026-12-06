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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 发货单列表成功信封（标准 ApiResult，front DeliveryController.lists）。
 * 证据：WxappDeliveryListsService.lists —— orders_delivery 按 company（order_id 给定精确 / 缺省 IS NULL）升序；
 * 每单 8 键行（items=发货明细 pic 单键行数组；items_num=明细 num 求和；status_msg 恒「已发货」；
 * delivery_info=物流首条 AcceptStation（trackerpull 异常 → 「暂无物流信息」；空 → ""））。
 * 另聚合 normal_orders_items 未发货余量（delivery_status≠DONE 且 num-cancel_item_num-delivery_item_num>0）
 * 合成一条「未发货」行（delivery_id 等 4 键空串、delivery_info ""）追加末尾。
 * data 恒 2 键 {delivery_num（已发货单数，不含合成行）, list}。只读 + 第三方物流查询（kuaidi100/快递鸟）。
 */
@Schema(name = "OrdersFrontDeliveryListsSuccessEnvelope")
public class OrdersFrontDeliveryListsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发货单聚合（恒 2 键）")
	public OrdersFrontDeliveryListsDataDoc data;

	@Schema(name = "OrdersFrontDeliveryListsData")
	public static class OrdersFrontDeliveryListsDataDoc {

		@Schema(description = "已发货单数（orders_delivery 行数，**不含未发货合成行**）", example = "1")
		public Integer delivery_num;

		@Schema(description = "发货单行数组（升序 orders_delivery_id；末尾可能追加 1 条未发货合成行）")
		public List<OrdersFrontDeliveryListRowDoc> list;
	}

	@Schema(name = "OrdersFrontDeliveryListRow", description = "发货单行（恒 8 键；未发货合成行 delivery_id/corp/corp_name/code/delivery_info 为空串）")
	public static class OrdersFrontDeliveryListRowDoc {

		@Schema(description = "发货单 ID（Long；**未发货合成行为空串 \"\"**）", example = "501")
		public Object delivery_id;

		@Schema(description = "快递公司编码（null → \"\"；合成行 \"\"）", example = "shunfeng")
		public String delivery_corp;

		@Schema(description = "快递公司名（null → \"\"；合成行 \"\"）", example = "顺丰速运")
		public String delivery_corp_name;

		@Schema(description = "快递单号（null → \"\"；合成行 \"\"）", example = "SF1234567890")
		public String delivery_code;

		@Schema(description = "商品图行数组（恒 1 键 pic；null → \"\"）")
		public List<OrdersFrontDeliveryPicDoc> items;

		@Schema(description = "商品件数（已发货=明细 num 求和；未发货=num-cancel_item_num-delivery_item_num 求和）", example = "2")
		public Integer items_num;

		@Schema(description = "状态文案（已发货 / 未发货）", example = "已发货")
		public String status_msg;

		@Schema(description = "物流首条描述（trackerpull 首条 AcceptStation；空 \"\"；异常「暂无物流信息」；合成行 \"\"）", example = "快件已揽收")
		public String delivery_info;
	}

	@Schema(name = "OrdersFrontDeliveryPic", description = "商品图行（恒 1 键）")
	public static class OrdersFrontDeliveryPicDoc {

		@Schema(description = "商品图 URL（null → \"\"）", example = "https://cdn.example.com/a.jpg")
		public String pic;
	}
}