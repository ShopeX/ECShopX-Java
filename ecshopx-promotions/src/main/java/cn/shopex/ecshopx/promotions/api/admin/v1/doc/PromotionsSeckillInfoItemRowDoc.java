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
 * 仅 OpenAPI 文档；秒杀详情 items 行（relGoodsToMap 21 键 **- id** + status/last_seconds(条件)/created_date/updated_date，
 * activity_price 转元 BigDecimal；恒 24-25 键）。
 */
@Schema(name = "PromotionsSeckillInfoItemRow")
public class PromotionsSeckillInfoItemRowDoc {

	@Schema(description = "秒杀活动 ID", example = "1")
	public Long seckill_id;

	@Schema(description = "类型", example = "normal")
	public String seckill_type;

	@Schema(description = "SKU ID", example = "101")
	public Long item_id;

	@Schema(description = "商品类型（目录 type；空白 normal）", example = "normal")
	public String item_type;

	@Schema(description = "是否展示（同 default_item_id 首行 true）", example = "true")
	public Boolean is_show;

	@Schema(description = "规格描述（**创建未设置 → null**）", example = "null")
	public String item_spec_desc;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "开始时间（=活动）", example = "1765332000")
	public Integer activity_start_time;

	@Schema(description = "结束时间（=活动）", example = "1765339200")
	public Integer activity_end_time;

	@Schema(description = "发布时间（=活动）", example = "1765328400")
	public Integer activity_release_time;

	@Schema(description = "标题（请求值；空回退目录 item_name）", example = "口罩")
	public String item_title;

	@Schema(description = "图片（请求值；空回退目录 pics）", example = "https://cdn.example.com/item.jpg")
	public String item_pic;

	@Schema(description = "秒杀价（**元 BigDecimal 2 位 HALF_UP**，分÷100；0 → 0.00）", example = "9.90")
	public java.math.BigDecimal activity_price;

	@Schema(description = "秒杀库存", example = "100")
	public Integer activity_store;

	@Schema(description = "每人限购", example = "2")
	public Integer limit_num;

	@Schema(description = "已购买库存（新建 0）", example = "0")
	public Integer sales_store;

	@Schema(description = "排序（缺省 0）", example = "0")
	public Integer sort;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Integer updated;

	@Schema(description = "是否禁用（新建 false）", example = "false")
	public Boolean disabled;

	@Schema(description = "行状态（计算）：now≥end → it_has_ended；start≤now<end → in_sale；release≤now<start → in_the_notice；now<release → waiting",
			example = "in_sale")
	public String status;

	@Schema(description = "【条件键：in_sale】距结束秒数 / 【in_the_notice】距开始秒数（≥0）", example = "3600")
	public Integer last_seconds;

	@Schema(description = "创建时间文本（yyyy-MM-dd HH:mm:ss 固定 Asia/Shanghai；0 → \"\"）", example = "2026-12-04 08:00:00")
	public String created_date;

	@Schema(description = "更新时间文本（同上）", example = "2026-12-04 08:00:00")
	public String updated_date;
}
