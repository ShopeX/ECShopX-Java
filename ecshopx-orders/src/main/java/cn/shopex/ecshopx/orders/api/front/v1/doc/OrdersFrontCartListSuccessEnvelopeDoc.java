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
 * 仅 OpenAPI 文档；H5 购物车列表成功信封（标准 ApiResult，front CartController.getCartList）。
 * 证据链：CartController.getCartList → WxappCartListPortImpl.getCartList（cartType=cart、isCheckout=false、
 * iscrossborder=0、isShopScreen=0、userDevice=null、inputData=null）→ WxappH5CartListService.getCartList，
 * 返回前 **remove("total_count")**。data 基础恒 3 键 {valid_cart,invalid_cart,is_check_store}；
 * 非 distributor/pointsmall（drug）分支聚合器另加 cart_total_goods_fee/total_fee/discount_fee（元字符串两位小数，
 * discount_fee 恒 "0.00"）；store_quantity_adjustments 仅 isCheckout=true 才可能写入，本端点恒不出现。
 * is_check_store：pointsmall 恒 true；含 package 有效行 true；否则 false。
 * user_id falsy（null/≤0/空白/非数字）→ data=[]（匿名兼容形态）。
 * 空购物车（distributor）：valid_cart/invalid_cart=[]、is_check_store=false（无聚合器键）。
 */
@Schema(name = "OrdersFrontCartListSuccessEnvelope")
public class OrdersFrontCartListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "购物车聚合（对象）或 []（user_id falsy 匿名兼容）",
			oneOf = {OrdersFrontCartListDataDoc.class})
	public Object data;

	@Schema(name = "OrdersFrontCartListData",
			description = "购物车聚合（恒 valid_cart/invalid_cart/is_check_store；drug 等分支 +3 金额元字符串键）")
	public static class OrdersFrontCartListDataDoc {

		@Schema(description = "有效行店铺块数组（按 shop_id 分组，cart_id 降序；空 []）")
		public List<OrdersFrontCartShopBlockDoc> valid_cart;

		@Schema(description = "失效行数组（approve_status 非 onsale/offline_sale、会员优选不合格原始行、可用库存 0 行、组合商品校验失败行；空 []）")
		public List<OrdersFrontCartLineDoc> invalid_cart;

		@Schema(description = "是否校验门店库存（pointsmall 或含 package 有效行 → true；否则 false）", example = "false")
		public Boolean is_check_store;

		@Schema(description = "商品总额（**元字符串两位小数**；仅非 distributor/pointsmall 分支聚合器；勾选无关，全部有效行 price*num 求和/100）", example = "200.00")
		public String cart_total_goods_fee;

		@Schema(description = "应付合计（**元字符串**；同上，恒等于 cart_total_goods_fee）", example = "200.00")
		public String total_fee;

		@Schema(description = "优惠合计（**元字符串**；同上，恒 \"0.00\"）", example = "0.00")
		public String discount_fee;
	}
}