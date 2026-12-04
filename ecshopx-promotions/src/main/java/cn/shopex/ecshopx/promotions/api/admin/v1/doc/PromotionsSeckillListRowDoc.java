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
 * 仅 OpenAPI 文档；秒杀列表行（assembleAdminSeckillReadPayload 覆写后 **- items** + source_name/edit_btn/distributor_info，恒 35-36 键）。
 * 覆写同详情（distributor_id 数组/otherext 对象/bool 字符串/多语言 3 字段/status/last_seconds/5 *_date）；**无 total_count/itemTreeLists**。
 */
@Schema(name = "PromotionsSeckillListRow")
public class PromotionsSeckillListRowDoc {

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

	@Schema(description = "来源店铺名（source_type=distributor 时查分销员名；否则/查无 \"\"）", example = "")
	public String source_name;

	@Schema(description = "可编辑标记（计算）：行 source_id==请求 source_id → Y；否则 staff 行且请求 0 → Y；其余 N", example = "Y")
	public String edit_btn;

	@Schema(description = "店铺详情数组（distributor_id 数组逐 ID formatStoreRow（DistributionAdminListRow 形态 + selfDeliveryRule）；无 → []）")
	public java.util.List<cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionAdminListRowDoc> distributor_info;
}
