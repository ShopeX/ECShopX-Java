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
 * 仅 OpenAPI 文档；H5 分销商购物车聚合成功信封（标准 ApiResult，front CartController.getDistributorCartList，@FrontNoAuth）。
 * 证据链：WxappCartListPortImpl.getDistributorCartList → WxappH5DistributorCartListService ——
 * 外层恒 {valid_cart:[],invalid_cart:[]}；cart_type=offline 且 items 空 / DB 计数 0 → **仅 2 键提前返回**；
 * 否则按店铺循环调 WxappH5CartListService.getCartList（isCheckout=false）逐店取首块合并
 * （剥离每店 cart_total_goods_fee/total_fee/discount_fee 聚合键）→ putCrossborderShow（crossborder_show，
 * cross_border_set 配置缺失/null → 0）→ WxappH5DistributorCartListPostProcessor.apply：
 * 每块补 PHP 形态缺省（is_ziti=false/is_delivery=true/used_activity 等 5 数组 []/vipgrade_guide_title）+
 * **重算合计**（勾选行 price*num、discount_fee/member_discount 求和；total_fee=行 total_fee 求和否则 item_fee-discount_fee，
 * 分 Long；total_fee 恒字符串）+ type=1 行 total_fee 加 cross_border_taxation（本仓库无写入方，恒 0）+
 * 加价购 plus_item 加价调整 + 满减分组 discount_fee 回调。
 * user_id falsy 且非 offline → data=[]（匿名兼容）。
 * **GET 写副作用**：每店回读中失效行回写 cart.is_checked=false。
 */
@Schema(name = "OrdersFrontDistributorCartListSuccessEnvelope")
public class OrdersFrontDistributorCartListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "多店聚合（对象）或 []（匿名 user_id falsy 且非 offline）",
			oneOf = {OrdersFrontDistributorCartListDataDoc.class})
	public Object data;

	@Schema(name = "OrdersFrontDistributorCartListData",
			description = "多店聚合（恒 valid_cart/invalid_cart；有行时 +crossborder_show；空购物车仅 2 键）")
	public static class OrdersFrontDistributorCartListDataDoc {

		@Schema(description = "店铺块数组（每店首块；PHP 缺省键补齐 + 合计重算；块键集见 OrdersFrontDistributorCartShopBlock）")
		public List<OrdersFrontDistributorCartShopBlockDoc> valid_cart;

		@Schema(description = "失效行数组（各店 invalid_cart 拼接；行结构同 OrdersFrontCartLine）")
		public List<OrdersFrontCartLineDoc> invalid_cart;

		@Schema(description = "跨境展示开关（**条件**：走到聚合路径恒在；cross_border_set.crossborder_show，配置缺失/null → 0）", example = "0")
		public Integer crossborder_show;
	}
}