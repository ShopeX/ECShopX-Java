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

package cn.shopex.ecshopx.hfpay.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；银行卡详情行（HfpayBankCardRowConverter.toDetailMap，13 固定键；created_at/updated_at 格式化 yyyy-MM-dd HH:mm:ss null 保留）。
 * 类型证据 HfpayBankCard 域；card_num DB 原样。
 */
@Schema(name = "HfpayFrontBankCardRow", description = "银行卡行（toDetailMap 13 固定键）")
public class HfpayFrontBankCardRowDoc {

	@Schema(description = "银行卡行 id", example = "1")
	public Long hfpay_bank_card_id;

	@Schema(description = "公司 id", example = "11")
	public Long company_id;

	@Schema(description = "店铺 id（可 null）", nullable = true)
	public Long distributor_id;

	@Schema(description = "用户 id（可 null）", nullable = true)
	public Long user_id;

	@Schema(description = "汇付用户号（可 null）", nullable = true)
	public String user_cust_id;

	@Schema(description = "卡类型（可 null）", nullable = true)
	public String card_type;

	@Schema(description = "银行 id（可 null）", nullable = true)
	public String bank_id;

	@Schema(description = "银行名（可 null）", example = "工商银行", nullable = true)
	public String bank_name;

	@Schema(description = "银行卡号（**DB 原样明文**）", example = "6222020000000000000")
	public String card_num;

	@Schema(description = "汇付绑卡 id（可 null）", nullable = true)
	public String bind_card_id;

	@Schema(description = "是否提现卡（DB 原样，可 null）", example = "1", nullable = true)
	public String is_cash;

	@Schema(description = "创建时间（yyyy-MM-dd HH:mm:ss；null 保留）", example = "2026-12-06 10:00:00", nullable = true)
	public String created_at;

	@Schema(description = "更新时间（格式化；null 保留）", example = "2026-12-06 10:00:00", nullable = true)
	public String updated_at;
}
