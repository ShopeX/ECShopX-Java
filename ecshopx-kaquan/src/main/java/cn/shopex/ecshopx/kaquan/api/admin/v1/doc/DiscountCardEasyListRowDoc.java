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
 * 仅 OpenAPI 文档；获取优惠券简易列表行（DiscountCardController.getEasyDiscountList）。
 * 证据：{@code DiscountCardEasyListService.list}——select card_id/title/card_type/created/end_date，
 * 行固定写 card_id/title/card_type；created>0 时追加 created_date（yyyy-MM-dd HH:mm:ss 系统时区）；
 * {@code DiscountCardsMultiLangReadService.overlay} 以 zh-CN 分表值覆盖 title，分表存在非空 description 时**追加 description 键**。
 * 排序 end_date ASC, card_id DESC。
 */
@Schema(name = "DiscountCardEasyListRow", description = "优惠券简易列表行（3 固定键 + 条件键 created_date/description）")
public class DiscountCardEasyListRowDoc {

	@Schema(description = "卡券 ID", example = "1")
	public Long card_id;

	@Schema(description = "卡券名；存在 zh-CN 多语言分表值时被覆盖", example = "满减券")
	public String title;

	@Schema(description = "卡券类型（cash/discount/money/gift/new_gift）", example = "cash")
	public String card_type;

	@Schema(description = "创建时间（yyyy-MM-dd HH:mm:ss 系统时区；仅库 created>0 时存在）", example = "2026-06-08 00:00:00")
	public String created_date;

	@Schema(description = "卡券使用说明（仅 zh-CN 多语言分表存在非空值时追加）", example = "满100减10，全场通用")
	public String description;
}