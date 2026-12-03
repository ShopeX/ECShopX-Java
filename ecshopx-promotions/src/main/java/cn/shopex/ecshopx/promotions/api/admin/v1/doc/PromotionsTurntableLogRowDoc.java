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
 * 仅 OpenAPI 文档；大转盘日志行（TurntableLuckyDrawLogListService.getLogStatistics:88-106，8 键基础 + 条件 user_card_code/mobile）。
 * 类型证据 TurntableLog 域。user_card_code/mobile 仅在 user_id 非 null 且会员摘要查有时写入（null 值 → 空串）。
 */
@Schema(name = "PromotionsTurntableLogRow")
public class PromotionsTurntableLogRowDoc {

	@Schema(description = "日志 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "会员用户 ID（可 null）", example = "2")
	public Long user_id;

	@Schema(description = "奖项名（可 null）", example = "满100减10券")
	public String prize_title;

	@Schema(description = "奖项类型（coupon/coupons/point/thanks；可 null）", example = "coupon")
	public String prize_type;

	@Schema(description = "奖项值（可 null）", example = "10")
	public String prize_value;

	@Schema(description = "抽奖时间（Unix 秒，可 null）", example = "1764806400")
	public Integer created;

	@Schema(description = "活动 ID", example = "1")
	public Long act_id;

	@Schema(description = "【条件键：会员查有】会员卡号（null → 空串）", example = "C0001")
	public String user_card_code;

	@Schema(description = "【条件键：会员查有】会员手机号（null → 空串；本端点不掩码）", example = "13800138000")
	public String mobile;

}
