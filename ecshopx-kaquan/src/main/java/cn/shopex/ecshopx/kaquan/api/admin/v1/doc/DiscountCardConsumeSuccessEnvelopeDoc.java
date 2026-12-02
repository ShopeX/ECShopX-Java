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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；兑换券核销成功信封（标准 ApiResult，DiscountCardController.consumeExCard）。
 * data 固定 {status:true, order_info:订单Map}；order_info 由 {@code ExcardNormalOrderCreateFacadeService.createThenComplete}
 * 末尾构造：order_id/company_id/pay_type/items（单行：item_id/item_name/pic/item_spec_desc/num）。
 * 副作用（事务）：校验 CRC/有效期/店铺后，excardInventoryPort.minusItemStore(-1) 与订单内扣减 num=1；
 * 插入 normal_orders（order_class=excard、receipt_type=ziti、total_fee=0，创建后置 DONE/PAYED）、order_associations、normal_orders_items；
 * user_discount.status 10→2；插入 user_discount_logs（used_status=consume、used_order=order_id）；
 * 延时 300s 调度 SendPayOrdersRemindRunner（当前为日志 stub）；发布 NormalOrderAddSpringEvent 与 OrderProcessLogSpringEvent（订单核销）；
 * 类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "DiscountCardConsumeSuccessEnvelope")
public class DiscountCardConsumeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "核销结果")
	public DiscountCardConsumeDataDoc data;

	@Schema(name = "DiscountCardConsumeData")
	public static class DiscountCardConsumeDataDoc {

		@Schema(description = "核销成功固定 true", example = "true")
		public Boolean status;

		@Schema(description = "核销生成的订单信息")
		public DiscountCardConsumeOrderInfoDoc order_info;
	}

	@Schema(name = "DiscountCardConsumeOrderInfo", description = "核销订单（ExcardNormalOrderCreateFacadeService.createThenComplete 返回）")
	public static class DiscountCardConsumeOrderInfoDoc {

		@Schema(description = "订单 ID（NormalOrderNumericIdService 生成）", example = "2026120200001")
		public Long order_id;

		@Schema(description = "公司 ID（取 JWT company_id）", example = "38")
		public Long company_id;

		@Schema(description = "支付方式（核销路径恒空串）", example = "")
		public String pay_type;

		@Schema(description = "订单商品行（固定单行）")
		public List<DiscountCardConsumeOrderItemDoc> items;
	}

	@Schema(name = "DiscountCardConsumeOrderItem")
	public static class DiscountCardConsumeOrderItemDoc {

		@Schema(description = "商品 ID（券面 rel_item_ids）", example = "6938")
		public Long item_id;

		@Schema(description = "商品名（库存快照 item_name）", example = "兑换商品")
		public String item_name;

		@Schema(description = "商品图（库存快照 pic）", example = "https://cdn.example.com/item.png")
		public String pic;

		@Schema(description = "规格描述（核销路径恒空串）", example = "")
		public String item_spec_desc;

		@Schema(description = "数量（核销固定 1）", example = "1")
		public Integer num;
	}
}