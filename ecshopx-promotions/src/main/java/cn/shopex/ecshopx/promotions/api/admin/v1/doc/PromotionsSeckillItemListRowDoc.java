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
 * 仅 OpenAPI 文档；秒杀商品列表行（SeckillRelGoodsListRowMapper.toRow 20 基础 + status/last_seconds(条件)/2 *_date
 * + 目录命中 9 覆盖/追加键，23-33 键）。is_sku=false 时按 goods_id 去重后 sort ASC 稳定排序。
 */
@Schema(name = "PromotionsSeckillItemListRow")
public class PromotionsSeckillItemListRowDoc {

	@Schema(description = "秒杀活动 ID", example = "1")
	public Long seckill_id;

	@Schema(description = "SKU ID", example = "101")
	public Long item_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "类型（normal/limited_time_sale）", example = "normal")
	public String seckill_type;

	@Schema(description = "商品标题", example = "口罩")
	public String item_title;

	@Schema(description = "秒杀价（分；null → 0）", example = "990")
	public Integer activity_price;

	@Schema(description = "**剩余库存**（目录命中行=activity_store-sales_store；未命中=原值；null → 0）", example = "100")
	public Integer activity_store;

	@Schema(description = "开始时间（Unix 秒；null → 0）", example = "1765332000")
	public Integer activity_start_time;

	@Schema(description = "结束时间（Unix 秒；null → 0）", example = "1765339200")
	public Integer activity_end_time;

	@Schema(description = "发布时间（Unix 秒；null → 0）", example = "1765328400")
	public Integer activity_release_time;

	@Schema(description = "已购买库存（null → 0）", example = "0")
	public Integer sales_store;

	@Schema(description = "每人限购（null → 0）", example = "2")
	public Integer limit_num;

	@Schema(description = "商品类型", example = "normal")
	public String item_type;

	@Schema(description = "商品图（目录命中覆盖为 pics 首元素；否则 rel 原值）", example = "https://cdn.example.com/item.jpg")
	public String item_pic;

	@Schema(description = "排序（null → 0）", example = "0")
	public Integer sort;

	@Schema(description = "是否展示", example = "true")
	public Boolean is_show;

	@Schema(description = "规格描述（可 null）", example = "null")
	public String item_spec_desc;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Integer updated;

	@Schema(description = "是否禁用", example = "false")
	public Boolean disabled;

	@Schema(description = "行状态（计算）：it_has_ended/in_sale/in_the_notice/waiting", example = "in_sale")
	public String status;

	@Schema(description = "【条件键：in_sale/in_the_notice】剩余秒数（≥0）", example = "3600")
	public Integer last_seconds;

	@Schema(description = "创建时间文本（yyyy-MM-dd HH:mm:ss **系统时区**；null → \"\"）", example = "2026-12-04 08:00:00")
	public String created_date;

	@Schema(description = "更新时间文本（同上）", example = "2026-12-04 08:00:00")
	public String updated_date;

	@Schema(description = "【条件键：目录命中】商品图数组（目录原值）")
	public Object pics;

	@Schema(description = "【条件键：目录命中】售价（分；非法 → 0）", example = "10000")
	public Integer price;

	@Schema(description = "【条件键：目录命中】市场价（分）", example = "12000")
	public Integer market_price;

	@Schema(description = "【条件键：目录命中】商品名", example = "口罩")
	public String item_name;

	@Schema(description = "【条件键：目录命中】规格标记", example = "true")
	public Object nospec;

	@Schema(description = "【条件键：目录命中】品牌 logo（null → \"\"）")
	public String brand_logo;

	@Schema(description = "【条件键：目录命中】特殊类型（null → normal）", example = "normal")
	public String special_type;

	@Schema(description = "【条件键：目录命中】货品 ID", example = "11")
	public Integer goods_id;

	@Schema(description = "【条件键：目录命中】店铺 ID", example = "0")
	public Integer distributor_id;
}
