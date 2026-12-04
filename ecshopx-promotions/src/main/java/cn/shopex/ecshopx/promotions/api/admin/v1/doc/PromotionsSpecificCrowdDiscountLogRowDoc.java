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
 * 仅 OpenAPI 文档；定向促销日志行（specific_crowd_discount_rel_user，恒 12 键；**无 updated**）。
 * 类型证据 SpecificCrowdDiscountRelUser 域。discount_fee 为分（Long）。
 * user_mobile：mobile 筛选分支=该会员解密手机号（null → 空串）；普通分支=批量解密联系方式 mobile（**查无 → \"-\"**）；
 * datapass 屏蔽时 maskMobile（前 3 + ****** + 第 10 位起；\"-\" 不掩码）。
 */
@Schema(name = "PromotionsSpecificCrowdDiscountLogRow")
public class PromotionsSpecificCrowdDiscountLogRowDoc {

	@Schema(description = "日志 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "会员用户 ID（可 null）", example = "1001")
	public Long user_id;

	@Schema(description = "订单号（可 null）", example = "202612040001")
	public String order_id;

	@Schema(description = "优惠金额（**分**，可 null）", example = "1000")
	public Long discount_fee;

	@Schema(description = "活动 ID（可 null）", example = "1")
	public Long activity_id;

	@Schema(description = "人群 ID（可 null）", example = "5")
	public Long specific_id;

	@Schema(description = "人群名称快照（可 null）", example = "高价值会员")
	public String specific_name;

	@Schema(description = "活动月份（字符串，可 null）", example = "2026-12")
	public String activity_month;

	@Schema(description = "动作类型（缺省 plus）", example = "plus")
	public String action_type;

	@Schema(description = "创建时间（Unix 秒，可 null）", example = "1764892800")
	public Integer created;

	@Schema(description = "会员手机号（解密明文；普通分支查无 → \"-\"；datapass 屏蔽 → 前3+******+第10位起，如 138******00）",
			example = "13800138000")
	public String user_mobile;
}
