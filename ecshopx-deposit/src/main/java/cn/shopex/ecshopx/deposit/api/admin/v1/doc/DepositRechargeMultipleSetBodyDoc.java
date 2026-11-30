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

package cn.shopex.ecshopx.deposit.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置充值送积分请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code RechargeController.setRechargeMultiple} + {@code DepositAdminFlexibleInputMerge.merge}
 * （application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body）。
 * start_time/end_time（{@code DateExpressionParser.parseToEpochSecond}）：数值/@epoch/关键字(now/today/tomorrow/yesterday)/
 * 相对偏移(+1day)/日期格式/ISO/数字字符串 → epoch 秒；缺失/null/无法解析 → null。
 * is_open：缺失/null → false，否则 !"false".equals(String.valueOf)；multiple：缺失/null/非数值 → 1。
 */
@Schema(
		name = "DepositRechargeMultipleSetBody",
		description = "设置充值送积分请求体（application/json 时 query 与 body 双通道，其他 Content-Type 仅 body；4 键均可选）")
public class DepositRechargeMultipleSetBodyDoc {

	@Schema(description = "开始时间（可选；日期表达式 → epoch 秒；缺失/null/无法解析 → null）", example = "today")
	public Object start_time;

	@Schema(description = "结束时间（可选；日期表达式 → epoch 秒；缺失/null/无法解析 → null）", example = "+30day")
	public Object end_time;

	@Schema(description = "是否开启（可选；缺失/null → false，否则 !\"false\".equals(值)）", example = "true")
	public Object is_open;

	@Schema(description = "充值倍数（可选；Integer.parseInt，缺失/null/非数值 → 1）", example = "2")
	public Object multiple;
}