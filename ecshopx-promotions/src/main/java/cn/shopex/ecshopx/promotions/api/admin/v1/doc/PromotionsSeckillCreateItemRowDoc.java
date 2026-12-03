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
 * 仅 OpenAPI 文档；创建秒杀返回 items 行（SeckillActivityCreateService.relGoodsToMap，恒 21 键）。
 * 类型证据 SeckillRelGoods 域。
 */
@Schema(name = "PromotionsSeckillCreateItemRow")
public class PromotionsSeckillCreateItemRowDoc {

	@Schema(description = "关联行自增 ID", example = "1")
	public Long id;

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

	@Schema(description = "秒杀价（分，元×100 DOWN）", example = "990")
	public Integer activity_price;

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
}
