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
 * 仅 OpenAPI 文档；更新组合商品返回行（PackagePromotionCreateService.toSnakeCaseRow(persisted)，恒 18 键，**无 items/main_items 等复合键**）。
 * valid_grade 为逗号串（详情为数组）；free_postage/package_status/reason 被 update 重置。
 */
@Schema(name = "PromotionsPackageUpdateRow")
public class PromotionsPackageUpdateRowDoc {

	@Schema(description = "组合促销 ID", example = "1")
	public Long package_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "组合货品 ID（=首主商品 SKU 的 goods_id）", example = "11")
	public Long goods_id;

	@Schema(description = "主商品 SKU ID（=main_items[0].item_id）", example = "101")
	public Long main_item_id;

	@Schema(description = "主商品价格（分；元×100 HALF_UP）", example = "9900")
	public Long main_item_price;

	@Schema(description = "组合促销名称", example = "口罩套装(改)")
	public String package_name;

	@Schema(description = "适用会员等级（**逗号分隔字符串**，与详情数组不同）", example = "1,2")
	public String valid_grade;

	@Schema(description = "使用平台（0/1/2/3）", example = "0")
	public Integer used_platform;

	@Schema(description = "是否包邮（**update 恒写 true**）", example = "true")
	public Boolean free_postage;

	@Schema(description = "组合总价（分；is_show 首行 new_price 求和元 DOWN 取整；重建后更新）", example = "9900")
	public Integer package_total_price;

	@Schema(description = "起始时间（Unix 秒）", example = "1765296000")
	public Integer start_time;

	@Schema(description = "截止时间（Unix 秒）", example = "1765555200")
	public Integer end_time;

	@Schema(description = "状态（**update 恒写 AGREE**）", example = "AGREE")
	public String package_status;

	@Schema(description = "审核原因（**update 恒写 \"\"**）", example = "")
	public String reason;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，本次=now）", example = "1764892800")
	public Integer updated;

	@Schema(description = "添加者类型（update 不改动；可 null）", example = "admin")
	public String source_type;

	@Schema(description = "添加者 ID（update 不改动；可 null）", example = "0")
	public Long source_id;
}
