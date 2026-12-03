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
 * 仅 OpenAPI 文档；修改销售方请求体（{@code @FlexibleBody(required=false) Map}，部分更新）。
 * 证据：{@code InvoiceSellerController.updateSeller}（:493-505）：merged = query/form 参数先入，
 * JSON body 后入（**同名键 body 覆盖 query/form**）；**控制器不读取 JWT**，company_id 是用户可更新白名单列。
 * 服务（InvoiceSellerAdminUpdateService.updateSeller:55-107）：仅更新 WHITELIST 11 列中出现的键
 * （company_id/seller_name/payee/reviewer/seller_company_name/seller_tax_no/seller_bank_name/
 * seller_bank_account/seller_phone/seller_address/created_at）；
 * 脏比较（targetValueForColumn:127-142）：无白名单键或全部等值 → 原样返回当前行（不写库不改 updated_at）；
 * 字符串列 String.valueOf 原样存储（null → null）；**更新无必填/税号唯一校验**（区别于新增）；
 * company_id 宽松解析（parseCompanyIdLoose:165-174，非数字 NumberFormatException 未捕获 → 真实 500）；
 * created_at 宽松解析（parseCreatedAtLoose:176-196，Unix 秒数字或 DateExpressionParser 日期表达式〔系统默认时区〕，
 * 无法解析 → IllegalStateException「无法解析创建时间」→ 真实 500；int 溢出 → 真实 500）。
 */
@Schema(
		name = "OrdersInvoiceSellerUpdateBody",
		description = "修改销售方请求体（部分更新，11 白名单键均可选，仅更新出现且值有变化的键；可改经 query/form 传递，JSON body 同名键覆盖 query/form）")
public class OrdersInvoiceSellerUpdateBodyDoc {

	@Schema(description = "公司 ID（可选；**用户可更新列**，非 JWT 覆写；数字或数字字符串，null → 置 null；非数字 → 真实 500）", example = "1")
	public Object company_id;

	@Schema(description = "开票人（可选；String.valueOf 原样存储，null → 置 null）", example = "张三")
	public Object seller_name;

	@Schema(description = "收款人（可选；String.valueOf 原样存储，null → 置 null）", example = "李四")
	public Object payee;

	@Schema(description = "复核人（可选；String.valueOf 原样存储，null → 置 null）", example = "王五")
	public Object reviewer;

	@Schema(description = "销售方名称（可选；String.valueOf 原样存储，null → 置 null；更新无必填校验）", example = "示例科技有限公司")
	public Object seller_company_name;

	@Schema(description = "销售方税号（可选；String.valueOf 原样存储，null → 置 null；**更新无唯一性校验**，区别于新增）", example = "91310000MA1FL0000X")
	public Object seller_tax_no;

	@Schema(description = "销售方开户行（可选；String.valueOf 原样存储，null → 置 null）", example = "示例银行上海分行")
	public Object seller_bank_name;

	@Schema(description = "销售方银行账号（可选；String.valueOf 原样存储，null → 置 null）", example = "6222000000000000")
	public Object seller_bank_account;

	@Schema(description = "销售方电话（可选；String.valueOf 原样存储，null → 置 null）", example = "021-00000000")
	public Object seller_phone;

	@Schema(description = "销售方地址（可选；String.valueOf 原样存储，null → 置 null）", example = "上海市示例路 1 号")
	public Object seller_address;

	@Schema(description = "创建时间（可选；Unix 秒数字或日期表达式〔DateExpressionParser，系统默认时区〕；null/空白 → 置 null；"
			+ "无法解析 → 真实 500「无法解析创建时间」；超 int 范围 → 真实 500）", example = "1700000000")
	public Object created_at;
}