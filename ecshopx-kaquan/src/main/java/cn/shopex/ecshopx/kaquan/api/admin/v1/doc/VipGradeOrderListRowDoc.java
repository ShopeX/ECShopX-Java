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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取会员卡购买记录行（VipGradeController.listDataVipGradeOrder）。
 * 证据：{@code VipGradeOrderListQueryService.entityToRow} 21 固定键（仅 order_status=DONE 行）；
 * mobile 为敏感字段解密明文（解密失败回退原存储值），x-datapass-block truthy 时脱敏（前 3 位+******+第 10 位起）；
 * card_type 为库 JSON 列解析（null/空白/非法 → null）。排序 created DESC。
 */
@Schema(name = "VipGradeOrderListRow", description = "会员卡购买记录行（DONE 订单，21 固定键）")
public class VipGradeOrderListRowDoc {

	@Schema(description = "订单 ID", example = "1")
	public Long order_id;

	@Schema(description = "付费会员等级 ID", example = "1")
	public Integer vip_grade_id;

	@Schema(description = "等级类型", example = "vip")
	public String lv_type;

	@Schema(description = "公司 ID（库内整型）", example = "38")
	public Integer company_id;

	@Schema(description = "会员用户 ID", example = "10")
	public Long user_id;

	@Schema(description = "手机号（解密明文；x-datapass-block truthy 时脱敏）", example = "13800000000")
	public String mobile;

	@Schema(description = "订单标题", example = "月度会员")
	public String title;

	@Schema(description = "价格（分）", example = "100")
	public Integer price;

	@Schema(description = "卡类型（库 JSON 列解析；null/空白/非法 → null）", nullable = true)
	public Object card_type;

	@Schema(description = "折扣（存库值，实体默认 0）", example = "0")
	public Integer discount;

	@Schema(description = "门店 ID（实体默认 0）", example = "0")
	public Long shop_id;

	@Schema(description = "店铺 ID（实体默认 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "来源 ID", nullable = true)
	public Long source_id;

	@Schema(description = "来源类型（实体默认 sale）", example = "sale")
	public String source_type;

	@Schema(description = "监控 ID", nullable = true)
	public Long monitor_id;

	@Schema(description = "订单状态（本端点恒 DONE）", example = "DONE")
	public String order_status;

	@Schema(description = "创建时间（epoch 秒；列表按此 DESC 排序）", example = "1780848000")
	public Integer created;

	@Schema(description = "更新时间（epoch 秒）", example = "1780848000")
	public Integer updated;

	@Schema(description = "币种（实体默认 CNY）", example = "CNY")
	public String fee_type;

	@Schema(description = "汇率（实体默认 1.0）", example = "1.0")
	public Double fee_rate;

	@Schema(description = "货币符号（实体默认 ￥）", example = "￥")
	public String fee_symbol;
}