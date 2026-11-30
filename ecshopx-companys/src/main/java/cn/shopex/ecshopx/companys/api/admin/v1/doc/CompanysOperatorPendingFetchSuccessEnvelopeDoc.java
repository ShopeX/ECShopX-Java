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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；管理员取单成功信封，对应
 * {@code ApiResult.ok(OperatorPendingOrderService.buildPendingFetchResultMap(row, decoded))}：data 恒 9 键。
 * pending_data 为<b>解码后</b>载荷（区别于挂单创建接口的字符串）：order 类型 → {order_id} 对象；
 * cart 类型 → 10 键购物车行数组。cart 取单副作用：先快照当前购物车（非空时 INSERT 新挂单 + DELETE 当前车），
 * 再 INSERT 取单行到购物车 + DELETE 被取挂单行；order 取单只读（不删挂单行）。
 */
@Schema(name = "CompanysOperatorPendingFetchSuccessEnvelope")
public class CompanysOperatorPendingFetchSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "取单结果（恒 9 键，CompanysOperatorPendingFetchData）")
	public CompanysOperatorPendingFetchDataDoc data;

	@Schema(name = "CompanysOperatorPendingFetchData")
	public static class CompanysOperatorPendingFetchDataDoc {

		@Schema(description = "挂单 ID", example = "1")
		public Long pending_id;

		@Schema(description = "租户 ID", example = "100")
		public Long company_id;

		@Schema(description = "店铺 ID", example = "0")
		public Long distributor_id;

		@Schema(description = "操作员 ID（JWT 当前 acting）", example = "1")
		public Long operator_id;

		@Schema(description = "会员 ID", example = "5")
		public Long user_id;

		@Schema(description = "挂单类型（cart / order）", example = "cart")
		public String pending_type;

		@Schema(
				description = "解码后挂单载荷：order → {order_id} 对象；cart → 10 键行数组",
				oneOf = {
					CompanysOperatorPendingFetchOrderPayloadDoc.class,
					CompanysOperatorPendingFetchCartRowListDoc.class
				})
		public Object pending_data;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;
	}

	@Schema(name = "CompanysOperatorPendingFetchOrderPayload", description = "order 类型载荷（对象）")
	public static class CompanysOperatorPendingFetchOrderPayloadDoc {

		@Schema(description = "订单号", example = "202411300001")
		public String order_id;
	}

	@Schema(name = "CompanysOperatorPendingFetchCartRowList", description = "cart 类型载荷（10 键行数组）")
	public static class CompanysOperatorPendingFetchCartRowListDoc
			extends java.util.ArrayList<CompanysOperatorPendingFetchCartRowDoc> {}

	@Schema(name = "CompanysOperatorPendingFetchCartRow")
	public static class CompanysOperatorPendingFetchCartRowDoc {

		@Schema(description = "购物车行 ID", example = "10")
		public Long cart_id;

		@Schema(description = "租户 ID", example = "100")
		public Long company_id;

		@Schema(description = "店铺 ID", example = "0")
		public Long distributor_id;

		@Schema(description = "操作员 ID", example = "1")
		public Long operator_id;

		@Schema(description = "货品 ID", example = "1001")
		public Long item_id;

		@Schema(description = "数量", example = "2")
		public Long num;

		@Schema(description = "是否勾选（0/1，源布尔归一）", example = "1")
		public Integer is_checked;

		@Schema(description = "商品特殊类型（原样）", example = "normal")
		public String special_type;

		@Schema(description = "店铺 ID（=distributor_id）", example = "0")
		public Long shop_id;

		@Schema(description = "店铺类型，固定 shop_offline", example = "shop_offline")
		public String shop_type;
	}
}