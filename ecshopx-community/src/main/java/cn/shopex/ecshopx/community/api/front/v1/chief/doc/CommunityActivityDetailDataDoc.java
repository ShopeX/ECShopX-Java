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
 * 仅 OpenAPI 文档；团长活动详情 data（主表 17 键〔epoch 原样，无列表文本转换〕+ setting 5 键 putAll〔可含 Redis 动态键〕+ 21 附加键 = 39 键上限）。
 * **与列表形态差异**：can_writeoff 为数值（列表 boolean）、order_num/user_num int、无 min/max_price/price_range/created_at_time/activity_process；chief_info regions 字符串原样。
 * controller 追加覆盖：distributor_id（chief 首个绑定店铺）、is_activity_author（chief_id==viewer）。守卫仅本租户（**不校验活动归属，他人活动可看**）。只读。
 */
@Schema(name = "CommunityActivityDetailData")
public class CommunityActivityDetailDataDoc {

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public Long activity_id;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public Long company_id;

	@Schema(description = "主表原值；**controller 覆盖为活动 chief 首个绑定店铺 id（无 → 0）**")
	public Integer distributor_id;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public Long chief_id;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public String activity_name;

	@Schema(description = "落库值（空白输入 → []）", nullable = true)
	public String activity_pics;

	@Schema(description = "落库值（空白输入 → 空串）", nullable = true)
	public String activity_desc;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public String activity_intro;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public Integer start_time;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public Integer end_time;

	@Schema(description = "DB 落库原值（缺省 \"public\"）")
	public String activity_status;

	@Schema(description = "DB 落库原值（缺省 \"PENDING\"）")
	public String delivery_status;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public Integer delivery_time;

	@Schema(description = "DB 落库原值（缺省 \"ban\"）")
	public String aftersales_setting;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public Integer created_at;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public Integer updated_at;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public String share_image_url;

	@Schema(description = "成团条件类型（setting；缺省 num；money 按金额）", example = "num")
	public String condition_type;

	@Schema(description = "成团金额门槛（setting；缺省 0）", example = "0", nullable = true)
	public Object condition_money;

	@Schema(description = "协议（setting；缺省空串；**拼写原样**）", example = "")
	public String aggrement;

	@Schema(description = "说明（setting；缺省空串）", example = "")
	public String explanation;

	@Schema(description = "佣金比例（setting；缺省 0）", example = "0", nullable = true)
	public Object rebate_ratio;

	@Schema(description = "团长信息（22 键 DB 原样；chief_id≤0/无行 → null）")
	public CommunityActivityDetailChiefInfoDoc chief_info;

	@Schema(description = "商品数组（merge 行 + buy_num + 模式条件键；见 CommunityActivityDetailItem）")
	public java.util.List<CommunityActivityDetailItemDoc> items;

	@Schema(description = "自提点数组（22 键，同列表）")
	public java.util.List<CommunityActivityListZitiDoc> ziti;

	@Schema(description = "成交总额（BigDecimal；无 → 0）", example = "0", nullable = true)
	public Object total_fee;

	@Schema(description = "订单数（**详情为 int，列表为 long**）", example = "0")
	public Integer order_num;

	@Schema(description = "参团人数（int）", example = "0")
	public Integer user_num;

	@Schema(description = "已支付可核销订单数", example = "0")
	public Long payed_order_num;

	@Schema(description = "**详情为 payed_order_num 数值原样（列表为 boolean，形态不同）**", example = "0", nullable = true)
	public Object can_writeoff;

	@Schema(description = "距结束秒数（public → max(0,end-now)；否则 0）", example = "0")
	public Integer last_second;

	@Schema(description = "相对时间（created≤0 → 0小时前；≤24h n小时前；否则 n天前）", example = "1小时前")
	public String save_time;

	@Schema(description = "附加字段（恒 2 项：楼号/房号）")
	public java.util.List<CommunityActivityDetailExtraFieldDoc> extra_data;

	@Schema(description = "最新 20 条关联订单（见 CommunityActivityDetailOrderRow）")
	public java.util.List<CommunityActivityDetailOrderRowDoc> orders;

	@Schema(description = "是否本人活动（service 恒 false；**controller 覆盖为 chief_id==viewer 比较结果**）", example = "true")
	public Boolean is_activity_author;

	@Schema(description = "操作按钮（private/public/protected → update；public 追加 success/fail）")
	public java.util.List<String> buttons;

	@Schema(description = "状态文案（5 枚举；public 按时间覆盖 未开始/已结束；其他 数据错误）", example = "跟团中")
	public String activity_status_msg;

	@Schema(description = "发货状态文案（PENDING/DONE/SUCCESS；其他 数据错误）", example = "未发货")
	public String activity_delivery_status_msg;

	@Schema(description = "可购买（public 且 start<now<end）", example = "true")
	public Boolean show_buy;
}
