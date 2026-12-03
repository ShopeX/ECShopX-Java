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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；组合商品详情行（PackagePromotionInfoService.info，恒 24 键）。
 * 类型证据 PackagePromotions 域。**id 非法（空白/前导数字≤0）/查无 → data 为空数组 []（无 422）**。
 * items/mainItem/itemTreeLists 复用去富化 SKU 行（loadSkuItemsListForPromotionDetail，同限购详情）。
 */
@Schema(name = "PromotionsPackageInfoRow")
public class PromotionsPackageInfoRowDoc {

	@Schema(description = "组合促销 ID", example = "1")
	public Long package_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "组合货品 ID", example = "11")
	public Long goods_id;

	@Schema(description = "主商品 SKU ID（可 null）", example = "101")
	public Long main_item_id;

	@Schema(description = "主商品价格（分；null → 0）", example = "9900")
	public Integer main_item_price;

	@Schema(description = "组合促销名称", example = "口罩套装")
	public String package_name;

	@Schema(description = "使用平台（0 全场/1 PC/2 WAP/3 APP；可 null）", example = "0")
	public Integer used_platform;

	@Schema(description = "是否包邮（可 null）", example = "true")
	public Boolean free_postage;

	@Schema(description = "组合各商品总价（分；可 null）", example = "19800")
	public Integer package_total_price;

	@Schema(description = "起始时间（Unix 秒）", example = "1765296000")
	public Integer start_time;

	@Schema(description = "截止时间（Unix 秒）", example = "1765555200")
	public Integer end_time;

	@Schema(description = "状态（NO_REVIEWED 未审核/PENDING 待审核/AGREE 通过/REFUSE 拒绝/CANCEL 已取消；可 null）", example = "AGREE")
	public String package_status;

	@Schema(description = "审核不通过原因（可 null）")
	public String reason;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764806400")
	public Integer updated;

	@Schema(description = "添加者类型（admin/distributor 等；可 null）", example = "admin")
	public String source_type;

	@Schema(description = "添加者 ID（null → 0）", example = "0")
	public Long source_id;

	@Schema(description = "适用会员等级（逗号串 split 数组；空 []）")
	public java.util.List<String> valid_grade;

	@Schema(description = "组合子商品 SKU ID 数组（rel created DESC LIMIT 1000）")
	public java.util.List<Long> package_items;

	@Schema(description = "子商品组合价映射（**动态键 {item_id 字符串: 价格分 int}**；来自 rel.package_price，null → 0；无子商品 {}）")
	public Object new_price;

	@Schema(description = "SKU 行（子商品+主商品合并加载，去富化 SKU 行；**子商品行附加 new_price**；复用 PromotionsMarketingInfoSkuRow）")
	public java.util.List<PromotionsMarketingInfoSkuRowDoc> items;

	@Schema(description = "主商品行（恒 0/1 元素；SKU 行 **price 覆盖为 main_item_price**；主商品查无 []）")
	public java.util.List<PromotionsMarketingInfoSkuRowDoc> mainItem;

	@Schema(description = "子商品多规格树（rel 序 → formatItemsList；无 []）")
	public java.util.List<PromotionsMarketingInfoSkuRowDoc> itemTreeLists;

	@Schema(description = "主商品关联行（package_main_item rel main_item_id ASC LIMIT 1000，恒 5 键）")
	public java.util.List<PromotionsPackageMainItemDoc> main_items;
}
