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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；券包弹窗券行（{@code PackageReceivesShowCardPackageService.toCardSubset} 白名单 20 键 + 明细 receive_status = 21 键）。
 * 基础行 snake_case → FIX_TERM/LONG 日期改写（begin=now、end=now+fixed_term 天或原值）+ takeEffect 文案 + zh-CN 多语言覆盖 →
 * **toCardSubset 白名单**：字符串化键（card_type/date_type/description/receive/title/kq_status/gift/default_detail，null → ""）；
 * grade_ids/vip_grade_ids → **逗号拼接字符串**（空 → ""）；整型键 fixed_term/quantity/get_limit/discount/least_cost/reduce_cost（null → 0）；
 * card_id **Integer**；begin_date/end_date → **yyyy-MM-dd 字符串**（系统时区）。
 * 明细追加 receive_status（in_progress/success/fail；本查询仅 1/2 → in_progress/success）。
 */
@Schema(name = "KaquanFrontPackageShowCard", description = "券包弹窗券行（21 键白名单）")
public class KaquanFrontPackageShowCardDoc {

	@Schema(description = "生效说明（FIX_TERM/LONG → 领取后{N|当}天生效,{fixed_term}天有效；其余空串）", example = "")
	public String takeEffect;

	@Schema(description = "券模板 ID（Integer）", example = "1")
	public Integer card_id;

	@Schema(description = "卡券类型（字符串化；null → 空串）", example = "cash")
	public String card_type;

	@Schema(description = "有效期类型（字符串化）", example = "DATE_TYPE_FIX_TIME_RANGE")
	public String date_type;

	@Schema(description = "券说明（zh-CN 多语言覆盖；null → 空串）", example = "满100减10")
	public String description;

	@Schema(description = "有效期开始（**yyyy-MM-dd 字符串**；FIX_TERM/LONG 改写为当天）", example = "2026-12-06")
	public String begin_date;

	@Schema(description = "有效期结束（**yyyy-MM-dd 字符串**；FIX_TERM/LONG 且原值≤0 → 当天+fixed_term 天）", example = "2027-01-05")
	public String end_date;

	@Schema(description = "固定有效天数（null → 0）", example = "30")
	public Integer fixed_term;

	@Schema(description = "发行量（null → 0）", example = "100")
	public Integer quantity;

	@Schema(description = "是否可领取（字符串化）", example = "1")
	public String receive;

	@Schema(description = "券名称（zh-CN 多语言覆盖；null → 空串）", example = "满减券")
	public String title;

	@Schema(description = "新兑换券状态（字符串化）", example = "0")
	public String kq_status;

	@Schema(description = "指定会员等级（**逗号拼接字符串**；空 → 空串）", example = "")
	public String grade_ids;

	@Schema(description = "指定付费会员等级（逗号拼接字符串；空 → 空串）", example = "")
	public String vip_grade_ids;

	@Schema(description = "每人限领（null → 0）", example = "1")
	public Integer get_limit;

	@Schema(description = "兑换券商品说明（字符串化）", example = "")
	public String gift;

	@Schema(description = "默认详情（字符串化）", example = "")
	public String default_detail;

	@Schema(description = "折扣（百分比原值；null → 0）", example = "0")
	public Integer discount;

	@Schema(description = "起用金额（分；null → 0）", example = "10000")
	public Integer least_cost;

	@Schema(description = "减免金额（分；null → 0）", example = "1000")
	public Integer reduce_cost;

	@Schema(description = "明细领取状态（in_progress/success/fail；本查询仅 in_progress/success）", example = "success")
	public String receive_status;
}