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

import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersRightsListSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 权益列表成功信封（标准 ApiResult，front RightsController.getRightsList）。
 * 证据：RightsFrontWxappGetRightsListService.getRightsList —— data 恒 2 键 {total_count,list}：
 * rights 按 company_id+user_id 过滤（valid=1 → 有效〔end_time≥now 或不限次/剩余>0〕；valid=0 → 失效），
 * 行=RightsTimesCardRowFactory.toTimesCardRow 19 键 + operator_desc/created/updated = **22 键**
 * （与后台 OrdersRightsListRow 同源，**order_id 差异：本入口 String，null → 空串**，见 allOf 差量段）。
 * is_valid：end_time null/≥now；is_not_limit_num=2 且剩余≤0 → false；total_surplus_num：不限次(1) → -1。
 * mobile 为解密明文。
 * **user_id falsy 早退**：{list:[],total_count:[]}（total_count **空数组**，见 EarlyEmpty 信封）。
 * 副作用：无（只读 SELECT）。
 */
@Schema(name = "OrdersFrontRightsListSuccessEnvelope")
public class OrdersFrontRightsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "权益分页（恒 2 键）")
	public OrdersFrontRightsListDataDoc data;

	@Schema(name = "OrdersFrontRightsListData")
	public static class OrdersFrontRightsListDataDoc {

		@Schema(description = "过滤后全量计数", example = "3")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = OrdersFrontRightsListRowDoc.class),
				arraySchema = @Schema(description = "权益行（22 键；allOf 后台基底 + order_id String 覆写）"))
		public List<OrdersFrontRightsListRowDoc> list;
	}

	/** H5 权益行：allOf 后台 22 键基底，order_id 类型覆写 String。 */
	@Schema(
			name = "OrdersFrontRightsListRow",
			allOf = {OrdersRightsListSuccessEnvelopeDoc.OrdersRightsListRowDoc.class},
			description = "H5 权益行（基底 OrdersRightsListRow 22 键；**order_id 覆写为 String**，null → 空串）")
	public static class OrdersFrontRightsListRowDoc {

		@Schema(description = "订单号（**字符串**；null → 空串；区别于后台 Long 覆写）", example = "202612070001")
		public String order_id;
	}

	/** 早退空形态：claims.user_id 宽松 falsy。 */
	@Schema(name = "OrdersFrontRightsListEarlyEmptyEnvelope", description = "权益列表早退信封（user_id falsy，data 恒 {list:[],total_count:[]}）")
	public static class OrdersFrontRightsListEarlyEmptyEnvelopeDoc {

		@Schema(description = "业务码，成功固定 200", example = "200")
		public Integer code;

		@Schema(description = "提示文案，成功固定 success", example = "success")
		public String msg;

		@Schema(description = "早退空数据（恒 2 键，total_count 为**空数组**非数字）")
		public OrdersFrontRightsListEarlyEmptyDataDoc data;
	}

	@Schema(name = "OrdersFrontRightsListEarlyEmptyData")
	public static class OrdersFrontRightsListEarlyEmptyDataDoc {

		@Schema(description = "恒 [] 空数组", example = "[]")
		public List<Object> list;

		@Schema(description = "恒 [] 空数组（非数字）", example = "[]")
		public List<Object> total_count;
	}
}