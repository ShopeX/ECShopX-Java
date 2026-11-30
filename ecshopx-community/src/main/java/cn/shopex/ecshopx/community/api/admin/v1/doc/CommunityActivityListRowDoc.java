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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

/**
 * 仅 OpenAPI 文档；活动列表行：toColumnNamesMap 17 键（start_time/end_time 非 0 时**覆盖为格式化字符串**）
 * + buildActivityListRow 17 装饰键 = 33 键 + 条件 activity_process（仅 public 活动出现）= 34。
 */
@Schema(name = "CommunityActivityListRow", description = "活动列表行（33 键 + 条件 activity_process = 34；时间键为格式化字符串覆盖）")
public class CommunityActivityListRowDoc {

	@Schema(description = "活动 id", example = "1")
	public Long activity_id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "店铺 id（0 平台活动）", nullable = true, example = "0")
	public Integer distributor_id;

	@Schema(description = "团长 id", nullable = true, example = "5")
	public Long chief_id;

	@Schema(description = "活动名称", example = "示例社区团购活动")
	public String activity_name;

	@Schema(description = "活动图片", nullable = true)
	public String activity_pics;

	@Schema(description = "活动简介", nullable = true)
	public String activity_desc;

	@Schema(description = "活动详细介绍", nullable = true)
	public String activity_intro;

	@Schema(
			description = "开始时间（**非 0 时覆盖为 yyyy-MM-dd HH:mm:ss 字符串**（系统时区）；0/null 保留整型秒）",
			example = "2023-11-15 06:13:20")
	public Object start_time;

	@Schema(
			description = "结束时间（非 0 时覆盖为格式化字符串；0/null 保留整型秒）",
			example = "2023-11-16 06:13:20")
	public Object end_time;

	@Schema(description = "活动状态：private 私有 / public 公开 / protected 隐藏 / success 确认成团 / fail 成团失败", example = "public")
	public String activity_status;

	@Schema(description = "发货状态：PENDING 待发货 / DONE 已发货 / SUCCESS 已收货", example = "PENDING")
	public String delivery_status;

	@Schema(description = "发货时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer delivery_time;

	@Schema(description = "售后配置（ban 禁止售后）", example = "ban")
	public String aftersales_setting;

	@Schema(description = "创建时间（Unix 秒，整型保留）", example = "1700000000")
	public Integer created_at;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer updated_at;

	@Schema(description = "分享图片 URL", nullable = true)
	public String share_image_url;

	// ── 装饰键 ──

	@io.swagger.v3.oas.annotations.media.ArraySchema(
			schema = @Schema(implementation = CommunityActivityItemRowDoc.class),
			arraySchema = @Schema(description = "活动商品（默认商品行 + 多规格 spec_items 聚合；无商品 []）"))
	public List<CommunityActivityItemRowDoc> items;

	@Schema(description = "最低售价（分；无商品 0）", example = "100")
	public Integer min_price;

	@Schema(description = "最高售价（分；无商品 0）", example = "120")
	public Integer max_price;

	@Schema(description = "价格区间展示（¥ 元两位小数；max>min 时「¥ x - ¥ y」）", example = "¥ 1.00 - ¥ 1.20")
	public String price_range;

	@ArraySchema(
			schema = @Schema(implementation = CommunityActivityZitiRowDoc.class),
			arraySchema = @Schema(description = "活动自提点（22 键合并行；团长自提点查无剔除；无 []）"))
	public List<CommunityActivityZitiRowDoc> ziti;

	@Schema(
			description = "活动状态文案：private 草稿箱 / public 跟团中（未开始/已结束按时间覆盖）/ protected 暂停中 /"
					+ " success 已成团 / fail 成团失败；未知「数据错误」",
			example = "跟团中")
	public String activity_status_msg;

	@Schema(description = "发货状态文案：PENDING 未发货 / DONE 已发货 / SUCCESS 已收货；未知「数据错误」", example = "未发货")
	public String activity_delivery_status_msg;

	@Schema(description = "订单总额（订单聚合 total_fee；无订单 0）", example = "1000")
	public BigDecimal total_fee;

	@Schema(description = "订单数（聚合；无订单 0）", example = "10")
	public Long order_num;

	@Schema(description = "参团人数（聚合去重；无订单 0）", example = "8")
	public Long user_num;

	@Schema(description = "距结束剩余秒（仅 public 且未结束为正；其余 0）", example = "86400")
	public Integer last_second;

	@Schema(description = "创建时间描述（yyyy-MM-dd HH:mm:ss；created≤0 为 null）", nullable = true, example = "2023-11-15 06:13:20")
	public String created_at_time;

	@Schema(description = "创建距今展示（≤24h「N小时前」，>24h「N天前」）", example = "3小时前")
	public String save_time;

	@Schema(
			description = "活动进程文案（默认=activity_status_msg；public 按时间覆盖 未开始/进行中/已结束）",
			example = "进行中")
	public String activity_process_msg;

	@Schema(
			description = "活动进程（**条件键：仅 public 活动出现**）：waiting 未开始 / ongoing 进行中 / end 已结束",
			example = "ongoing")
	public String activity_process;

	@Schema(description = "已支付可核销订单数（countPayedWritable 聚合；无 0）", example = "6")
	public Long payed_order_num;

	@Schema(description = "可核销（delivery_status=SUCCESS 且 payed_order_num>0 才 true）", example = "false")
	public Boolean can_writeoff;
}