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
 * 仅 OpenAPI 文档；秒杀详情行（buildResponseMap 26 键经 assembleAdminSeckillReadPayload/InfoService 覆写 + 追加，恒 35-36 键）。
 * 覆写：distributor_id → 字符串数组、otherext → 解析对象、is_activity_rebate/is_free_shipping → 字符串、activity_name/ad_pic/description 多语言覆盖；
 * 追加：status/last_seconds(条件)/5 个 *_date/total_count/distributor_info/itemTreeLists(有商品时)。
 */
@Schema(name = "PromotionsSeckillInfoRow")
public class PromotionsSeckillInfoRowDoc {

	@Schema(description = "秒杀活动 ID", example = "1")
	public Long seckill_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "活动名称（多语言非空覆盖）", example = "双12秒杀")
	public String activity_name;

	@Schema(description = "开始时间（Unix 秒）", example = "1765332000")
	public Integer activity_start_time;

	@Schema(description = "结束时间（Unix 秒）", example = "1765339200")
	public Integer activity_end_time;

	@Schema(description = "发布时间（Unix 秒）", example = "1765328400")
	public Integer activity_release_time;

	@Schema(description = "店铺 ID 数组（**CSV 拆分为字符串数组**；无 → null）", example = "[\"5\",\"6\"]")
	public java.util.List<String> distributor_id;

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

	@Schema(description = "活动图（多语言非空覆盖；可 null）", example = "https://cdn.example.com/seckill.jpg")
	public String ad_pic;

	@Schema(description = "描述（多语言非空覆盖；可 null）", example = "限时秒杀")
	public String description;

	@Schema(description = "是否返佣（**详情转字符串 \"true\"/\"false\"**）", example = "false")
	public String is_activity_rebate;

	@Schema(description = "是否包邮（**详情转字符串**）", example = "true")
	public String is_free_shipping;

	@Schema(description = "商品类型（缺省 normal）", example = "normal")
	public String item_type;

	@Schema(description = "适用范围（缺省 1）", example = "1")
	public Integer use_bound;

	@Schema(description = "扩展（**详情 JSON 解析为对象**；空/非法 → null）")
	public Object otherext;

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

	@Schema(description = "关联商品行数组（rel sort/item_id/start DESC 前 10000；行=21 键基础 **-id +status/last_seconds 条件/created_date/updated_date、activity_price 转元 BigDecimal**；见 PromotionsSeckillInfoItemRow）")
	public java.util.List<PromotionsSeckillInfoItemRowDoc> items;

	@Schema(description = "活动状态（计算）：now≥end 或 disabled → it_has_ended；start≤now<end → in_sale；release≤now<start → in_the_notice；now<release → waiting",
			example = "in_sale")
	public String status;

	@Schema(description = "【条件键：in_sale】距结束秒数（≥0）", example = "3600")
	public Integer last_seconds;

	@Schema(description = "开始时间文本（yyyy-MM-dd HH:mm:ss **固定 Asia/Shanghai**；0 → \"\"）", example = "2026-12-10 10:00:00")
	public String activity_start_date;

	@Schema(description = "结束时间文本（同上）", example = "2026-12-10 12:00:00")
	public String activity_end_date;

	@Schema(description = "发布时间文本（同上）", example = "2026-12-10 09:00:00")
	public String activity_release_date;

	@Schema(description = "创建时间文本（同上）", example = "2026-12-04 08:00:00")
	public String created_date;

	@Schema(description = "更新时间文本（同上）", example = "2026-12-04 08:00:00")
	public String updated_date;

	@Schema(description = "关联商品总数（Long，rel 分页 total）", example = "1")
	public Long total_count;

	@Schema(description = "店铺详情数组（distributor_id 有效时逐 ID formatStoreRow（DistributionAdminListRow 形态 + selfDeliveryRule）；否则 []）")
	public java.util.List<cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionAdminListRowDoc> distributor_info;

	@Schema(description = "商品多规格树（SKU 去富化行 + **tagList**（items_rel_tags join 标签 13 键，多规格子行继承）；复用 PromotionsMarketingInfoSkuRow；无商品不写此键）")
	public java.util.List<PromotionsMarketingInfoSkuRowDoc> itemTreeLists;
}
