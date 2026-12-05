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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsDetailRowDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导购商品详情 data（allOf GoodsItemsDetailRow〔含基础 GoodsItemsListRow〕+ 导购覆盖/条件键）。
 * **区别 wxapp /items/{item_id}**：无活动/normal 分支切换（不写 activity_type/activity_info/act_price 等）、无后置 16-28 步（无 kaquan_list/no_post/三开关/TDK/design_works/itemName）、**不剔除 is_total_store**、无物流富化/云店合并；
 * 仅会员价（含动态 {lv_type}_price 键）+ promoter_price 归一 + cur（rate Double）+ store 对齐 + promotion_activity enrich（首条 activity_name）。
 * goods_id>0 反查 approved 默认 SKU（缺失回落 item_id）；item 缺失/未 approved/详情无效 → data={item_id:0}。
 */
@Schema(name = "GoodsSalespersonItemDetailData", allOf = {GoodsItemsDetailRowDoc.class})
public class GoodsSalespersonItemDetailDataDoc {

	@Schema(description = "会员价（分；条件：登录会员等级折扣/自定义价）", example = "9000")
	public Long member_price;

	@Schema(description = "会员等级名（条件：登录会员有等级）", example = "VIP1")
	public String member_grade_name;

	@Schema(description = "推广佣金（分；rebate_conf 原值 <1 → 0；**恒在**）", example = "0")
	public Long promoter_price;

	@Schema(description = "默认货币（恒在；7 键+条件 id/use_platform；rate Double 原样）", example = "{\"currency\":\"CNY\",\"title\":\"中国人民币\",\"symbol\":\"￥\",\"rate\":1.0,\"is_default\":true}")
	public java.util.Map<String, Object> cur;

	@Schema(description = "库存（**覆写**：item_total_store 优先否则 store）", example = "50")
	public Object store;

	@Schema(description = "促销标签（enrich 覆写；**首条附 activity_name**：上架活动名解析，缺省「未知活动」）")
	public java.util.List<java.util.Map<String, Object>> promotion_activity;
}
