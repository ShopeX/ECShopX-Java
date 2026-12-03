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
import java.util.List;

/**
 * 仅 OpenAPI 文档；取消组合商品返回行（PackagePromotionCancelService.buildCancelWireMap，恒 18 键）。
 * **id 类字符串化**（package_id/company_id/goods_id/main_item_id/source_id）；valid_grade 逗号串 split 数组；reason null → ""。
 * end_time=now-1（updated=now）；**package_status 不改动**（与 limit cancel 同风格）。
 */
@Schema(name = "PromotionsPackageCancelRow")
public class PromotionsPackageCancelRowDoc {

	@Schema(description = "组合促销 ID（**字符串化 bigint**）", example = "1")
	public String package_id;

	@Schema(description = "公司 ID（**字符串**）", example = "1")
	public String company_id;

	@Schema(description = "组合货品 ID（**字符串**；可 null）", example = "11")
	public String goods_id;

	@Schema(description = "主商品 SKU ID（**字符串**；可 null）", example = "101")
	public String main_item_id;

	@Schema(description = "主商品价格（分；Long，可 null）", example = "9900")
	public Long main_item_price;

	@Schema(description = "组合促销名称", example = "口罩套装")
	public String package_name;

	@Schema(description = "适用会员等级（**已解析数组**；空 []）")
	public List<String> valid_grade;

	@Schema(description = "使用平台（0/1/2/3；可 null）", example = "0")
	public Integer used_platform;

	@Schema(description = "是否包邮（可 null）", example = "true")
	public Boolean free_postage;

	@Schema(description = "组合总价（分；可 null）", example = "9900")
	public Integer package_total_price;

	@Schema(description = "起始时间（Unix 秒；取消不改动）", example = "1765296000")
	public Integer start_time;

	@Schema(description = "截止时间（Unix 秒，本次=now-1）", example = "1764892799")
	public Integer end_time;

	@Schema(description = "状态（**取消不改动**；NO_REVIEWED/PENDING/AGREE/REFUSE/CANCEL）", example = "AGREE")
	public String package_status;

	@Schema(description = "审核原因（null → \"\"）", example = "")
	public String reason;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，本次=now）", example = "1764892800")
	public Integer updated;

	@Schema(description = "添加者类型（可 null）", example = "admin")
	public String source_type;

	@Schema(description = "添加者 ID（**字符串**；可 null）", example = "0")
	public String source_id;
}