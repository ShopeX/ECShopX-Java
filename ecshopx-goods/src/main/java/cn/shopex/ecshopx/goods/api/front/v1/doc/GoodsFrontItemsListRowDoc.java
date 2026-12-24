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

import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsListRowDoc;
import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsAdminListRowDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；wxapp 商品列表行（allOf 基础 GoodsItemsListRow〔toRow 全量键 + type_labels〕+ 前台覆盖/条件键）。
 * 富化链：dealListStore 库存汇总 → 店存展示 → type_labels → 多语言 → medicine_data（22 键：item_id/company_id/medicine_type/common_name/dosage/spec/packing_spec/manufacturer/approval_number/unit/is_prescription/special_common_name/special_spec/audit_status/audit_reason/item_type/use_tip/symptom/max_num/created/updated）/medicine_spec →
 * 门店 SKU replace（standard）→ distributor_info（默认模式；0 → GoodsFrontDistributorSelfInfo 73 键）→ 会员价 member_price/member_grade_name + 动态 {lv_type}_price 键（VIP 等级 lv_type 拼接，如 vip_price；键名运行时决定，证据 WxappGoodsItemsListMemberPriceApplyService:130-137）或推广 promoter_price/promoter_point/commission_type →
 * promotion_activity/activity_price（无标签移除）→ cart_num/is_fav → 跨境税（价字段优先级 activity_price>member_price>price，税额回写该字段）→ type 字符串化 → logistics_store（isShopScreen=1 时 store 累加）。ES 默认路径 price 已写销售价。
 */
@Schema(name = "GoodsFrontItemsListRow", allOf = {GoodsItemsListRowDoc.class})
public class GoodsFrontItemsListRowDoc {

	@Schema(description = "商品类型（**覆写为字符串**；null → 0）", example = "0")
	public String type;

	@Schema(description = "库存（dealListStore 汇总+店存展示；isShopScreen=1 再加 logistics_store）", example = "100")
	public Long store;

	@Schema(description = "物流仓库存（无 → 0）", example = "0")
	public Integer logistics_store;

	@Schema(description = "当前用户购物车数量（未登录恒 0）", example = "0")
	public Integer cart_num;

	@Schema(description = "当前用户已收藏（未登录恒 false）", example = "false")
	public Boolean is_fav;

	@Schema(description = "跨境税（分；type≠1 恒 0；type=1 计税后回写价字段）", example = "0")
	public Integer cross_border_tax;

	@Schema(description = "跨境税率百分比（type≠1 恒 0；否则 BigDecimal）", example = "0")
	public Object cross_border_tax_rate;

	@Schema(description = "会员价（分；条件：登录会员等级折扣/自定义价）", example = "9000")
	public Long member_price;

	@Schema(description = "会员等级名（条件：登录会员有等级）", example = "VIP1")
	public String member_grade_name;

	@Schema(description = "推广佣金（分；**仅 is_promoter**）", example = "500")
	public Object promoter_price;

	@Schema(description = "推广佣金积分等值（**仅 is_promoter**）", example = "50")
	public Long promoter_point;

	@Schema(description = "佣金类型（**仅 is_promoter**；缺省 money）", example = "money")
	public String commission_type;

	@Schema(description = "店铺信息（默认模式；>0 brief 4 键字符串；0 平台自营 73 键；无匹配 {}）", example = "{\"distributor_id\":\"9\",\"company_id\":\"11\",\"logo\":\"\",\"name\":\"示例店铺\"}")
	public java.util.Map<String, Object> distributor_info;

	@Schema(description = "促销活动标签（覆写恒 []；6 条件键；无活动价标签时行 activity_price 移除）")
	public java.util.List<GoodsItemsAdminListRowDoc.GoodsItemsPromotionActivityDoc> promotion_activity;

	@Schema(description = "药品信息（**条件**：is_medicine=1 有药品行；22 键见 javadoc）", example = "{\"max_num\":2,\"is_prescription\":0}")
	public java.util.Map<String, Object> medicine_data;

	@Schema(description = "药品规格（**条件**：药品且 nospec 真值）", example = "10mg")
	public String medicine_spec;

	@Schema(description = "商品卖点（C 端列表恒为数组；按 country_code/Accept-Language 覆盖，未配置为 []；最多 10 条、单条 ≤100 字）", example = "[\"开放双耳设计\",\"轻量舒适佩戴\"]")
	public java.util.List<String> selling_points;

	@Schema(description = "商品前台标签列表（仅 front_show=1，按 sort DESC、created DESC 排序并按请求语种覆盖；无标签为 []）")
	public java.util.List<GoodsFrontSelectTagRowDoc> tagList;
}
