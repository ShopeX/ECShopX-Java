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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导出结算汇总请求体（StatementsController.exportSummarized，merged=query/form+body，body 覆盖）。
 * 仅读 7 键（StatementsSummarizedAdminFilterAssembler.assembleListFilter，与结算汇总列表共用）：
 * merchant_type（缺省 distributor，真值覆盖任意值）、supplier_id（PHP floatval 前缀取整，非法 → 0）、
 * distributor_id/merchant_id（parseLong 严格，非法忽略）、statement_status（ready → IN(ready,confirmed)，其他精确）、
 * start_time&gt;/end_time&lt;（parseLong，int 夹边界，非数字忽略）。0/空白视为未传（isTruthyFilterParam）。
 * **JWT operator_type 越权收敛覆盖请求过滤**：distributor/merchant → 强制 JWT distributor_id/merchant_id（缺省 0）；
 * supplier → 按 company_id+operator_id 查供应商得 supplier_id（缺失/查无 → 0）。
 * page/pageSize 不读取（导出全量）。**无 count 闸门**（0 条也入队）。
 */
@Schema(name = "OrdersStatementSummarizedExportBody")
public class OrdersStatementSummarizedExportBodyDoc {

	@Schema(description = "结算主体类型（可选；缺省 distributor；真值可覆盖为任意字符串精确匹配，如 supplier）", example = "distributor")
	public Object merchant_type;

	@Schema(description = "供应商 ID（可选；真值 → PHP floatval 前缀取整，如 \"12abc\"→12，非法 → 0；0/空白视为未传；operator_type=supplier 会话被覆盖）",
			example = "1")
	public Object supplier_id;

	@Schema(description = "店铺 ID（可选；真值且 parseLong 成功才精确匹配；非法忽略；0/空白视为未传；operator_type=distributor 会话被 JWT 值覆盖）",
			example = "1")
	public Object distributor_id;

	@Schema(description = "商户 ID（可选；真值且 parseLong 成功才精确匹配；非法忽略；0/空白视为未传；operator_type=merchant 会话被 JWT 值覆盖）",
			example = "0")
	public Object merchant_id;

	@Schema(description = "结算状态（可选；ready → IN(ready,confirmed)；confirmed/done 等其他值精确匹配；0/空白视为未传）", example = "ready")
	public Object statement_status;

	@Schema(description = "结算周期起下限（可选；Unix 秒；start_time > 值；超 int 夹边界；非数字/0/空白忽略）", example = "1698768000")
	public Object start_time;

	@Schema(description = "结算周期止上限（可选；Unix 秒；end_time < 值；同 start_time 解析）", example = "1701360000")
	public Object end_time;
}