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
 * 仅 OpenAPI 文档；发券失败记录行（CouponGiveErrorLogListService.normalizeRow:92-105 + 联系人合并，恒 11 键）。
 * SQL：coupon_give_error_log LEFT JOIN kaquan_discount_cards（title）；created DESC。
 * 数值列宽松解析（非法 → null）；note/title null → 空串。
 * username/mobile：会员联系人解密查有 → 原值；**查无 → 字符串 null**（非 JSON null）。
 * DataPass 真值（Header X-Datapass-Block > 属性 > query x-datapass-block）→ mobile maskMobile、username maskTruename（字符串 null 跳过）。
 */
@Schema(name = "PromotionsGiveErrorLogRow")
public class PromotionsGiveErrorLogRowDoc {

	@Schema(description = "失败记录 ID（可 null）", example = "1")
	public Long give_log_id;

	@Schema(description = "发券批次 ID（可 null）", example = "1")
	public Long give_id;

	@Schema(description = "会员用户 ID（可 null）", example = "2")
	public Long uid;

	@Schema(description = "公司 ID（可 null）", example = "1")
	public Long company_id;

	@Schema(description = "优惠券卡 ID（可 null）", example = "10")
	public Long card_id;

	@Schema(description = "失败原因（null → 空串）", example = "优惠券已过期")
	public String note;

	@Schema(description = "创建时间（Unix 秒，可 null）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764806400")
	public Integer updated;

	@Schema(description = "优惠券名（kaquan_discount_cards.title 联查；null → 空串）", example = "满100减10")
	public String title;

	@Schema(description = "会员用户名（解密；查无 → **字符串 null**；DataPass 真值 → maskTruename）", example = "user2")
	public String username;

	@Schema(description = "会员手机号（解密；查无 → **字符串 null**；DataPass 真值 → maskMobile）", example = "13800138000")
	public String mobile;

}
