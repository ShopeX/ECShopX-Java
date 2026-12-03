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
 * 仅 OpenAPI 文档；满减满折详情的赠品行（MarketingActivityInfoService.giftEntityToMap:339-365 + status）。
 * id/marketing_id/company_id/item_id 仅非 null 时写入；其余恒在。status：命中赠品 SKU → valid 否则 invalid。
 * full_gift：gifts=价 0 桶的赠品行数组；plus_price_buy：gifts=[{price,gift_item:[本行]}] 按价分组。
 */
@Schema(name = "PromotionsMarketingInfoGift")
public class PromotionsMarketingInfoGiftDoc {

	@Schema(description = "【非 null 才出】赠品关联 ID", example = "1")
	public Long id;

	@Schema(description = "【非 null 才出】活动 ID", example = "1")
	public Long marketing_id;

	@Schema(description = "【非 null 才出】公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "【非 null 才出】赠品 SKU ID", example = "201")
	public Long item_id;

	@Schema(description = "商品类型（normal）", example = "normal")
	public String item_type;

	@Schema(description = "赠品名称（可 null）", example = "赠品")
	public String item_name;

	@Schema(description = "加价（分；满赠为 0）", example = "0")
	public Integer price;

	@Schema(description = "库存（可 null）", example = "0")
	public Integer store;

	@Schema(description = "赠送数量（可 null）", example = "1")
	public Integer gift_num;

	@Schema(description = "图片（原样字符串，可 null）", example = "null")
	public String pics;

	@Schema(description = "退货不退赠品（可 null）", example = "false")
	public Boolean without_return;

	@Schema(description = "门槛类型（totalfee/quantity）", example = "totalfee")
	public String condition_type;

	@Schema(description = "门槛值（可 null）", example = "100")
	public Integer filter_full;

	@Schema(description = "规格描述（可 null）", example = "")
	public String item_spec_desc;

	@Schema(description = "创建时间（Unix 秒，可 null）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764806400")
	public Integer updated;

	@Schema(description = "有效状态（valid/invalid）", example = "valid")
	public String status;

}
