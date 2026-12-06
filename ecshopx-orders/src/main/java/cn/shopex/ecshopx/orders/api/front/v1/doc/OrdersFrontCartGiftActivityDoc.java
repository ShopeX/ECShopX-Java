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
 * 仅 OpenAPI 文档；店铺块 gift_activity 元素（恒 5 键 + check_gift_store 条件 gift_unavailable_tip）。
 * 证据：MarketingActivityApplyRulesService.buildFullGiftResult:390-393（discount_desc/activity_id/gifts/discount_fee）
 * + WxappH5DistributorCartPromotionService.computeTotals:662（activity_item_ids=勾选主品 item_id 数组）
 * + GiftActivityStoreAdjustService.adjustGiftActivities（check_gift_store 开启：gifts 行 gift_num clamp/store=剩余可用/
 * original_gift_num；全部无货 → gift_unavailable_tip「赠品「名」暂时无货」，多赠品顿号连接，无名「赠品暂时无货」）。
 * gifts 元素=赠品实体 16 键 + 去富化 SKU 行（PromotionsMarketingInfoSkuRow，gift_num 保留赠品配置值）+ 条件 itemName/original_gift_num。
 */
@Schema(name = "OrdersFrontCartGiftActivity", description = "满赠活动（恒 5 键；check_gift_store 开启且全部赠品无货 +gift_unavailable_tip）")
public class OrdersFrontCartGiftActivityDoc {

	@Schema(description = "优惠说明（恒 7 键：type=full_gift/id/rule/info/discount_fee/max_limit；rule=消费满N元/件，送赠品：名 x N；）")
	public OrdersFrontCartGiftDiscountDescDoc discount_desc;

	@Schema(description = "活动 ID（gifts 空 → 0，但此时整条不入列表）", example = "12")
	public Long activity_id;

	@Schema(description = "赠品行数组（赠品实体 16 键 + SKU 行合并；gift_num 保留配置值；check_gift_store 开启时 clamp）")
	public List<OrdersFrontCartGiftItemDoc> gifts;

	@Schema(description = "赠品售价合计（分 Long；in_proportion 不放大此值）", example = "1000")
	public Long discount_fee;

	@Schema(description = "勾选主品 item_id 数组（触发该活动的行）")
	public List<Long> activity_item_ids;

	@Schema(description = "赠品无货提示（**条件**：check_gift_store 开启且全部赠品 gift_num=0）", example = "赠品「示例赠品」暂时无货")
	public String gift_unavailable_tip;

	@Schema(name = "OrdersFrontCartGiftDiscountDesc", description = "满赠 discount_desc（恒 6 键）")
	public static class OrdersFrontCartGiftDiscountDescDoc {

		@Schema(description = "恒 full_gift", example = "full_gift")
		public String type;

		@Schema(description = "活动 ID", example = "12")
		public Long id;

		@Schema(description = "规则文案（消费满N元，送赠品：名 x N；/ 消费满N件，送赠品：…；未达门槛 \"\"）", example = "消费满100元，送赠品：示例赠品 x 1；")
		public String rule;

		@Schema(description = "活动名", example = "满100送赠品")
		public Object info;

		@Schema(description = "赠品售价合计（分 Long）", example = "1000")
		public Long discount_fee;

		@Schema(description = "参与上限（join_limit=0 → Long.MAX_VALUE）", example = "9223372036854775807")
		public Long max_limit;
	}

	@Schema(name = "OrdersFrontCartGiftItem", allOf = {OrdersFrontCartMarketingGiftSkuRowDoc.class},
			description = "赠品行（赠品实体键 + 去富化 SKU 行合并；SKU 覆盖同名键，gift_num 保留赠品配置；本路径无多规格树 spec_items）")
	public static class OrdersFrontCartGiftItemDoc {

		@Schema(description = "赠品配置行 ID（marketing_gift_items.id）", example = "1")
		public Long id;

		@Schema(description = "活动 ID", example = "12")
		public Long marketing_id;

		@Schema(description = "公司 ID（SKU 覆盖为 Long）", example = "38")
		public Long company_id;

		@Schema(description = "赠品 SKU ID（SKU 覆盖为 Long）", example = "1002")
		public Long item_id;

		@Schema(description = "商品类型（SKU 覆盖；空 → services）", example = "normal")
		public Object item_type;

		@Schema(description = "商品名（SKU 覆盖）", example = "示例赠品")
		public Object item_name;

		@Schema(description = "售价（分；SKU 覆盖为 Long；check_gift_store clamp 不改此键）", example = "1000")
		public Object price;

		@Schema(description = "库存（SKU 覆盖；check_gift_store 开启时覆写为剩余可用 Int）", example = "50")
		public Object store;

		@Schema(description = "赠送数量（**保留赠品配置值**；in_proportion 按倍数放大；check_gift_store 开启时 clamp 至剩余可用，可为 0）", example = "1")
		public Integer gift_num;

		@Schema(description = "图片数组（SKU pics 解码数组覆盖；赠品原值为空时 [\"null\"]）")
		public List<Object> pics;

		@Schema(description = "退货不退赠品（缺省 false）", example = "false")
		public Boolean without_return;

		@Schema(description = "条件类型（totalfee/quantity）", example = "totalfee")
		public String condition_type;

		@Schema(description = "门槛（totalfee=元字符串两位小数；quantity=件字符串；null → \"\"）", example = "100.00")
		public String filter_full;

		@Schema(description = "规格描述（SKU 覆盖）", example = "")
		public Object item_spec_desc;

		@Schema(description = "创建时间（Unix 秒；SKU 覆盖为 Long）", example = "1764892800")
		public Object created;

		@Schema(description = "更新时间（Unix 秒；SKU 覆盖）", example = "1764892800")
		public Object updated;

		@Schema(description = "商品名镜像（SKU 行 camel 镜像；赠品名非 null 时兜底写入）", example = "示例赠品")
		public String itemName;

		@Schema(description = "原始赠送数量（**条件**：check_gift_store 开启时写入 clamp 前 gift_num）", example = "1")
		public Integer original_gift_num;
	}
}