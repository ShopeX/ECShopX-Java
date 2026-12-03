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
 * 仅 OpenAPI 文档；导出线下转账请求体（OfflinePaymentController.exportData:142-158，merged=query/form+body，body 覆盖；全部可选过滤键）。
 * 过滤构建 OfflinePaymentAdminQueryFilterBuilder.buildFilter:39-94：check_status 非空白即解析（非数字 → 0 待处理）；
 * 其余键 null/空白/\"0\"/0/false 跳过；begin_date/end_date 走 DateExpressionParser（Asia/Shanghai：日期/日期时间/@epoch/
 * now/today/yesterday/tomorrow/相对偏移如 -7days，非法 → 忽略）→ create_time ≥/≤；
 * user_mobile → 公司内明文手机号查 user_id（查无 → user_id=0 精确匹配 → 通常空结果）；
 * order_id 非数字 → 不加条件（OfflinePaymentExportQuerySupport.applyOrderIdEq）；pay_sn/pay_account_no/pay_account_bank/bank_account_name trim 精确匹配。
 */
@Schema(name = "OrdersOfflinePaymentExportBody")
public class OrdersOfflinePaymentExportBodyDoc {

	@Schema(description = "审核状态过滤（可选；0 待处理 / 1 已审核 / 2 已拒绝 / 9 已取消；非数字解析为 0；空白/null 忽略）", example = "1")
	public Object check_status;

	@Schema(description = "订单号过滤（可选；trim 后 parseLong 精确匹配；非数字 → 忽略该条件；\"0\"/0 跳过）", example = "202311010001")
	public Object order_id;

	@Schema(description = "创建时间起（可选；日期/日期时间/@epoch/now/today/yesterday/相对偏移〔如 -7days〕，Asia/Shanghai；非法忽略）", example = "2023-11-01")
	public Object begin_date;

	@Schema(description = "创建时间止（可选；同 begin_date 解析；create_time ≤ 解析秒）", example = "2023-11-30 23:59:59")
	public Object end_date;

	@Schema(description = "会员手机号过滤（可选；公司内明文手机号查 user_id 精确匹配；查无 → user_id=0 → 通常空结果）", example = "13800000000")
	public Object user_mobile;

	@Schema(description = "付款流水单号（可选；trim 精确匹配）", example = "20231101123456")
	public Object pay_sn;

	@Schema(description = "付款账号（可选；trim 精确匹配）", example = "6222020200112233445")
	public Object pay_account_no;

	@Schema(description = "付款银行（可选；trim 精确匹配）", example = "招商银行")
	public Object pay_account_bank;

	@Schema(description = "收款账户名称（可选；trim 精确匹配）", example = "示例公司")
	public Object bank_account_name;
}