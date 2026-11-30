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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取提现设置 data，对应 {@code AdapayWithdrawSetSaveService.index}：
 * 查无记录仅 {cash_types}；有记录 8 键（rule 为 PHP serialize 反序列化的对象，
 * 固定键 type/filter 来自保存端与序列化测试向量，其余键透传）。
 */
@Schema(name = "AdapayWithdrawSetGetData", description = "提现设置（查无记录仅 cash_types 一键）")
public class AdapayWithdrawSetGetDataDoc {

	@Schema(description = "设置记录 id（adapay_withdraw_set.id；条件键：有记录才出现）", example = "1")
	public Long id;

	@Schema(description = "是否自动提现（条件键）", example = "true")
	public Boolean isAuto;

	@Schema(description = "公司 id（条件键）", example = "1")
	public Long company_id;

	@Schema(description = "店铺 id（条件键；取 JWT distributor_id）", example = "1")
	public Long distributor_id;

	@Schema(description = "提现类型（条件键；null → 空串）", example = "T1")
	public String cash_type;

	@Schema(description = "提现金额（元，两位小数字符串；库分值 /100，空白按 0.00；条件键）", example = "1.00")
	public String cash_amt;

	@Schema(
			description =
					"自动提现规则（条件键；PHP serialize 反序列化对象；空/a:0:{} 为 {}）。"
							+ "固定键 type（如 month，保存端 isAuto 时必填）与 filter（如 {day:\"1\"}，"
							+ "来源序列化测试向量）；其余键透传",
			example = "{\"type\":\"month\",\"filter\":{\"day\":\"1\"}}")
	public Object rule;

	@Schema(
			description = "提现类型下拉，固定 [\"T0\",\"T1\",\"D1\"]（恒有；注意与提现申请接口 D0/D1/T1 枚举不同）",
			example = "[\"T0\",\"T1\",\"D1\"]")
	public Object cash_types;
}