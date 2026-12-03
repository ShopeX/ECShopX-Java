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


package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；佣金提现列表行（**恒 14 键**，PopularizeCashWithdrawalListReadService.toListRow:143-169）。
 * mobile 解密明文透出（控制器 DataPass 属性真值时掩码）；created_date Asia/Shanghai 格式化。
 * 类型证据 PromoterCashWithdrawal 域（user_id 字符串）。
 */
@Schema(name = "PopularizeCashWithdrawalRow", description = "提现申请行（恒 14 键）")
public class PopularizeCashWithdrawalRowDoc {

	@Schema(description = "提现申请 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "推广员用户 ID（**字符串存储**）", example = "1")
	public String user_id;

	@Schema(description = "收款账号（openid/银行卡等，可 null）", example = "")
	public String pay_account;

	@Schema(description = "收款人姓名（可 null）", example = "张三")
	public String account_name;

	@Schema(description = "手机号（**解密明文**；null → null；DataPass 属性真值 → 前3+******+第10位起）", example = "13800138000")
	public String mobile;

	@Schema(description = "提现金额（分；缺省 0）", example = "1000")
	public Integer money;

	@Schema(description = "状态（apply/process/success/reject）", example = "apply")
	public String status;

	@Schema(description = "备注（可 null）", example = "")
	public String remarks;

	@Schema(description = "收款方式（wechat/hfpay/bankcard 等）", example = "wechat")
	public String pay_type;

	@Schema(description = "小程序 appid（null → 空串）", example = "wx1234567890")
	public String wxa_appid;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer updated;

	@Schema(description = "创建日期（yyyy-MM-dd HH:mm:ss Asia/Shanghai；created null → null）", example = "2023-11-15 06:13:20")
	public String created_date;

}
