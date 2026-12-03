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
 * 仅 OpenAPI 文档；导出结算明细请求体（StatementsController.exportDetail，merged=query/form+body，body 覆盖）。仅读 3 键：
 * statement_id（StatementsAdminExportDetailService.statementIdLooksPresent:137-147——真值且可 parseLong>0 才生效，
 * **非法/≤0 静默忽略**；有效 → 查结算单 merchant_type〔查无缺省 distributor〕入 filter；缺失 → merchant_type=distributor）；
 * start_time/end_time（真值且可 parseLong → created >/&lt;，超 int 夹边界；非数字忽略）。
 * 角色维度：distributor/merchant/supplier 会话分别加 distributor_id/merchant_id/supplier_id；admin/staff 全租户。
 * **无 count 闸门**（0 条也入队）。
 */
@Schema(name = "OrdersStatementDetailExportBody")
public class OrdersStatementDetailExportBodyDoc {

	@Schema(description = "结算单 ID（可选；真值且 parseLong>0 才生效，**非法/≤0 静默忽略**；有效 → 按结算单 merchant_type 导出，缺失 → distributor 维度）", example = "1")
	public Object statement_id;

	@Schema(description = "创建时间起（可选；真值且可 parseLong → created > 值；超 int 夹边界；非数字忽略）", example = "1698768000")
	public Object start_time;

	@Schema(description = "创建时间止（可选；created < 值；同 start_time 解析）", example = "1701360000")
	public Object end_time;
}