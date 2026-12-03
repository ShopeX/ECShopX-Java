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
 * 仅 OpenAPI 文档；创建秒杀返回行（SeckillActivityCreateService.buildResponseMap，恒 26 键）。
 * 类型证据 SeckillActivity 域。distributor_id ",csv," 包装；member_tag_ids 已解析数组；otherext 原始字符串。
 */
@Schema(name = "PromotionsSeckillCreateRow")
public class PromotionsSeckillCreateRowDoc {

	@Schema(description = "秒杀活动 ID", example = "1")
	public Long seckill_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "活动名称（DB 原值）", example = "双12秒杀")
	public String activity_name;

	@Schema(description = "开始时间（Unix 秒）", example = "1765332000")
	public Integer activity_start_time;

	@Schema(description = "结束时间（Unix 秒）", example = "1765339200")
	public Integer activity_end_time;

	@Schema(description = "发布时间（Unix 秒）", example = "1765328400")
	public Integer activity_release_time;

	@Schema(description = "店铺 CSV（**\",csv,\" 包装**；无 → null）", example = ",5,6,")
	public String distributor_id;

	@Schema(description = "类型（normal/limited_time_sale）", example = "normal")
	public String seckill_type;

	@Schema(description = "人群标签（**已解析数组**；空/非法 []）")
	public java.util.List<Long> member_tag_ids;

	@Schema(description = "人群模式（仅特惠且标签非空；否则 null）", example = "null")
	public String member_tag_mode;

	@Schema(description = "活动总限额（分）", example = "0")
	public Long limit_total_money;

	@Schema(description = "单人限额（分）", example = "0")
	public Long limit_money;

	@Schema(description = "有效期（分钟 >1）", example = "30")
	public Integer validity_period;

	@Schema(description = "活动图（可 null）", example = "https://cdn.example.com/seckill.jpg")
	public String ad_pic;

	@Schema(description = "描述（可 null）", example = "限时秒杀")
	public String description;

	@Schema(description = "是否返佣", example = "false")
	public Boolean is_activity_rebate;

	@Schema(description = "是否包邮", example = "true")
	public Boolean is_free_shipping;

	@Schema(description = "商品类型（缺省 normal）", example = "normal")
	public String item_type;

	@Schema(description = "适用范围（缺省 1）", example = "1")
	public Integer use_bound;

	@Schema(description = "扩展 JSON（**原始字符串**；可 null）", example = "null")
	public String otherext;

	@Schema(description = "来源类型（JWT operator_type；可 null）", example = "admin")
	public String source_type;

	@Schema(description = "来源 ID（JWT distributor_id）", example = "0")
	public Long source_id;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Integer updated;

	@Schema(description = "是否禁用（新建 false）", example = "false")
	public Boolean disabled;

	@Schema(description = "写入的商品行数组（目录命中行，恒 21 键；见 PromotionsSeckillCreateItemRow）")
	public java.util.List<PromotionsSeckillCreateItemRowDoc> items;
}
