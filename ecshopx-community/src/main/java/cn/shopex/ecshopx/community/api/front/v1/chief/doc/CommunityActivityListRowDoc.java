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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；团购活动列表行（主表 17 键〔start/end_time 非 0 转文本〕+ 17 附加键 = 34 键上限；activity_process 条件键）。
 * 排序：order_by=order_num → 订单数 SQL 排序分页；否则 created_at DESC。**仅过滤 chief_id（无 company_id 条件）**+activity_status 精确。
 */
@Schema(name = "CommunityActivityListRow")
public class CommunityActivityListRowDoc {

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object activity_id;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object company_id;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object distributor_id;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object chief_id;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object activity_name;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object activity_pics;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object activity_desc;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object activity_intro;

	@Schema(description = "开始/结束时间（**非 0 时被 yyyy-MM-dd HH:mm:ss 文本覆盖**；0/null 原样）", nullable = true)
	public Object start_time;

	@Schema(description = "开始/结束时间（**非 0 时被 yyyy-MM-dd HH:mm:ss 文本覆盖**；0/null 原样）", nullable = true)
	public Object end_time;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object activity_status;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object delivery_status;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object delivery_time;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object aftersales_setting;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object created_at;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object updated_at;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Object share_image_url;

	@Schema(description = "活动商品数组（本活动过滤；见 CommunityActivityListItem）")
	public java.util.List<CommunityActivityListItemDoc> items;

	@Schema(description = "最低价（分；无商品 → 0）", example = "0")
	public Integer min_price;

	@Schema(description = "最高价（分）", example = "0")
	public Integer max_price;

	@Schema(description = "价格区间文本（¥ x.xx[ - ¥ y.yy]）", example = "¥ 1.00")
	public String price_range;

	@Schema(description = "自提点数组（见 CommunityActivityListZiti）")
	public java.util.List<CommunityActivityListZitiDoc> ziti;

	@Schema(description = "状态文案（private 草稿箱/public 跟团中/protected 暂停中/success 已成团/fail 成团失败/其他 数据错误；public 按时间覆盖 未开始/已结束）", example = "跟团中")
	public String activity_status_msg;

	@Schema(description = "发货状态文案（PENDING 未发货/DONE 已发货/SUCCESS 已收货/其他 数据错误）", example = "未发货")
	public String activity_delivery_status_msg;

	@Schema(description = "成交总额（聚合 BigDecimal；无 → 0）", example = "0", nullable = true)
	public Object total_fee;

	@Schema(description = "订单数（聚合；无 → 0）", example = "0")
	public Long order_num;

	@Schema(description = "参团人数（聚合；无 → 0）", example = "0")
	public Long user_num;

	@Schema(description = "距结束秒数（public 且未结束 → end-now；否则 0）", example = "0")
	public Integer last_second;

	@Schema(description = "创建时间文本（created_at>0 yyyy-MM-dd HH:mm:ss；否则 null）", example = "2026-01-01 00:00:00")
	public String created_at_time;

	@Schema(description = "相对时间（n小时前；>24h → n天前）", example = "1小时前")
	public String save_time;

	@Schema(description = "进程文案（=status_msg；public 按时间覆盖 已结束/进行中/未开始）", example = "跟团中")
	public String activity_process_msg;

	@Schema(description = "进程标记（**条件键：仅 public 出现** end/ongoing/waiting）", example = "ongoing")
	public String activity_process;

	@Schema(description = "已支付可核销订单数（countPayedWritable；无 → 0）", example = "0")
	public Long payed_order_num;

	@Schema(description = "可一键核销（delivery_status=SUCCESS 且 payed_order_num>0）", example = "false")
	public Boolean can_writeoff;
}
