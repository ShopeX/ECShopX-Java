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
 * 仅 OpenAPI 文档；满减满折详情的活动商品行（MarketingActivityInfoService.activityItemRowToMap:292-322 + status）。
 * id/marketing_id/item_id/goods_id/company_id 仅在非 null 时写入（条件键）；其余恒在。pics 解码为数组（空/非法 → 单元素字符串 null 数组）。
 * status：item_id 命中在售 SKU → valid，否则 invalid。
 */
@Schema(name = "PromotionsMarketingInfoItem")
public class PromotionsMarketingInfoItemDoc {

	@Schema(description = "【非 null 才出】活动商品关联 ID", example = "1")
	public Long id;

	@Schema(description = "【非 null 才出】活动 ID", example = "1")
	public Long marketing_id;

	@Schema(description = "【非 null 才出】SKU 商品 ID", example = "101")
	public Long item_id;

	@Schema(description = "【非 null 才出】商品 ID", example = "100")
	public Long goods_id;

	@Schema(description = "是否展示", example = "true")
	public Boolean is_show;

	@Schema(description = "规格描述（可 null）", example = "")
	public String item_spec_desc;

	@Schema(description = "活动类型", example = "full_minus")
	public String marketing_type;

	@Schema(description = "商品类型（normal 等）", example = "normal")
	public String item_type;

	@Schema(description = "商品名称（可 null）", example = "示例商品")
	public String item_name;

	@Schema(description = "价格（分）", example = "1234")
	public Integer price;

	@Schema(description = "商品简介（可 null）", example = "")
	public String item_brief;

	@Schema(description = "图片数组（pics JSON 解码；空/非法 → 单元素字符串 null 数组）", example = "[]")
	public java.util.List<Object> pics;

	@Schema(description = "促销标签（可 null）", example = "null")
	public String promotion_tag;

	@Schema(description = "开始时间（Unix 秒，可 null）", example = "1765296000")
	public Integer start_time;

	@Schema(description = "结束时间（Unix 秒，可 null）", example = "1765555200")
	public Integer end_time;

	@Schema(description = "【非 null 才出】公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "创建时间（Unix 秒，可 null）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764806400")
	public Integer updated;

	@Schema(description = "有效状态（valid 在售 / invalid 下架或不存在）", example = "valid")
	public String status;

}
