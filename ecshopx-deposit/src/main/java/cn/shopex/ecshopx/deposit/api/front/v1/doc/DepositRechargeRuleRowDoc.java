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


package cn.shopex.ecshopx.deposit.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；充值规则行（getRechargeRuleListPageForWxapp:71-87，恒 6 键 **camelCase**）。**money 分→元**（/100 保留 2 位 HALF_UP toPlainString；DB null/空白 → null）；ruleType 枚举 gift/money/point（RechargeRuleMergedFieldParser.requireRuleType）；ruleData 字符串（money/point 为非负整数字符串，gift 原样）。**仅 total_count>0 时行被映射；total=0 时 list 为原始实体数组（空）**。
 */
@Schema(name = "DepositRechargeRuleRow")
public class DepositRechargeRuleRowDoc {

	@Schema(description = "规则 id（自增 Integer）", example = "3")
	public Integer id;

	@Schema(description = "企业 id（字符串）", example = "11")
	public String companyId;

	@Schema(description = "充值固定金额（元，2 位小数字符串；DB null/空白 → null）", example = "100.00")
	public String money;

	@Schema(description = "赠送类型（gift 送礼品 / money 送钱 / point 送积分）", example = "money")
	public String ruleType;

	@Schema(description = "规则数据（money/point 非负整数字符串；gift 原样文本）", example = "1000")
	public String ruleData;

	@Schema(description = "创建时间（字符串原样，排序键 DESC）", example = "2026-01-01 12:00:00")
	public String createTime;
}
