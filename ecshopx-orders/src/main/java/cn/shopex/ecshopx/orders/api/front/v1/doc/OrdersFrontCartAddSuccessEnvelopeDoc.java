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
 * 仅 OpenAPI 文档；H5 加购成功信封（标准 ApiResult，front CartController.addCart）。
 * 证据链：WxappCartAddPortImpl.addCart —— h5CartAddService.addCart 结果 truthy（CartResultTruthiness）时
 * **返回购物车列表聚合**（WxappH5CartListService.getCartList，cart_type 缺省 cart；**含 total_count**，与 GET /cart 不同不移除；
 * 随后 resetPlusBuyCart 删除列表中 marketing_id 对应的 Redis 加价购勾选键）。
 * data 形态：
 * ① 登录持久化成功 → 列表聚合 {valid_cart,invalid_cart,is_check_store,total_count}（fastbuy 请求且 Redis 有行时 is_check_store=true；
 *    drug 等分支另加 cart_total_goods_fee/total_fee/discount_fee 元字符串键）；
 * ② cart_type=fastbuy → formatted 快照（恒 cart_id=0/is_checked=true + 商品/活动键 + promotion_activity/activity_price 富化；pointsmall 另含 point/is_plus_buy/isAccumulate=false）；
 * ③ num≤0 且已有行 → {status:true}（删除该行，**不返回列表**）；
 * ④ user_id≤0（匿名 claims）→ Boolean true（跳过落库，**不返回列表**）；
 * ⑤ 批量 items → 每行单品结果数组（元素为 {cart_id} / {status:true} / fastbuy 快照 / true）。
 */
@Schema(name = "OrdersFrontCartAddSuccessEnvelope")
public class OrdersFrontCartAddSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**五形态**：列表聚合（登录持久化）/ fastbuy 快照 / {status:true}（删行）/ true（匿名跳过）/ 批量结果数组",
			oneOf = {
				OrdersFrontCartAddListDataDoc.class,
				OrdersFrontCartAddFastbuyDataDoc.class,
				OrdersFrontCartAddStatusDataDoc.class
			})
	public Object data;

	@Schema(name = "OrdersFrontCartAddListData",
			description = "购物车列表聚合（恒 4 键，**含 total_count**；drug 等分支 +3 金额元字符串键；行/块结构同 GET /cart）")
	public static class OrdersFrontCartAddListDataDoc {

		@Schema(description = "有效行店铺块数组（结构同 OrdersFrontCartShopBlock）")
		public List<OrdersFrontCartShopBlockDoc> valid_cart;

		@Schema(description = "失效行数组（结构同 OrdersFrontCartLine）")
		public List<OrdersFrontCartLineDoc> invalid_cart;

		@Schema(description = "是否校验门店库存（pointsmall/fastbuy 命中/含 package 行 → true）", example = "false")
		public Boolean is_check_store;

		@Schema(description = "购物车行总数（**本端点保留**，GET /cart 已移除）", example = "1")
		public Long total_count;

		@Schema(description = "商品总额（元字符串两位小数；仅非 distributor/pointsmall 分支聚合器）", example = "200.00")
		public String cart_total_goods_fee;

		@Schema(description = "应付合计（元字符串；同上）", example = "200.00")
		public String total_fee;

		@Schema(description = "优惠合计（元字符串；同上恒 \"0.00\"）", example = "0.00")
		public String discount_fee;
	}

	@Schema(name = "OrdersFrontCartAddFastbuyData",
			description = "fastbuy 快照（Redis fastbuy:sha1(companyId+userId) 600s；恒 cart_id=0/is_checked=true；键集随分支）")
	public static class OrdersFrontCartAddFastbuyDataDoc {

		@Schema(description = "恒 0（fastbuy 不落库）", example = "0")
		public Long cart_id;

		@Schema(description = "公司 ID（claims）", example = "38")
		public Long company_id;

		@Schema(description = "会员 ID（claims）", example = "101")
		public Long user_id;

		@Schema(description = "SKU ID", example = "1001")
		public Long item_id;

		@Schema(description = "店铺 ID", example = "9")
		public Long shop_id;

		@Schema(description = "店铺类型", example = "distributor")
		public String shop_type;

		@Schema(description = "商品名（SKU/门店解析）", example = "示例商品")
		public String item_name;

		@Schema(description = "首图 URL（规格图优先）", example = "https://cdn.example.com/a.jpg")
		public String pics;

		@Schema(description = "单价（分；门店价 >0 覆盖）", example = "10000")
		public Integer price;

		@Schema(description = "数量（isAccumulate 累加后）", example = "2")
		public Integer num;

		@Schema(description = "活动类型（缺省 normal）", example = "normal")
		public String activity_type;

		@Schema(description = "活动 ID（**条件**：入参非 null）", example = "0")
		public Long activity_id;

		@Schema(description = "子 SKU 逗号串（**条件**：入参 items_id 非 null）", example = "1002,1003")
		public String items_id;

		@Schema(description = "小程序 appid（**条件**：claims wxapp_appid 非空）", example = "wx123")
		public String wxapp_appid;

		@Schema(description = "营销类型（**条件**：命中秒杀/拼团/限购活动 activity_type）", example = "limited_time_sale")
		public String marketing_type;

		@Schema(description = "营销活动 ID（**条件**：info.seckill_id/groups_activity_id）", example = "7")
		public Long marketing_id;

		@Schema(description = "恒 true", example = "true")
		public Boolean is_checked;

		@Schema(description = "积分（**仅 pointsmall**）", example = "0")
		public Integer point;

		@Schema(description = "恒 false（**仅 pointsmall**）", example = "false")
		public Boolean is_plus_buy;

		@Schema(description = "恒 false（**仅 pointsmall**）", example = "false")
		public Boolean isAccumulate;

		@Schema(description = "促销标签数组（enrich 恒写；6 条件键，同 OrdersFrontCartPromotionTag）")
		public List<OrdersFrontCartPromotionTagDoc> promotion_activity;

		@Schema(description = "活动价（分；**条件**：single_group/normal/limited_time_sale 标签命中）", example = "8000")
		public Long activity_price;
	}

	@Schema(name = "OrdersFrontCartAddStatusData", description = "删行结果（num≤0 且已有行；恒 1 键）")
	public static class OrdersFrontCartAddStatusDataDoc {

		@Schema(description = "恒 true", example = "true")
		public Boolean status;
	}
}