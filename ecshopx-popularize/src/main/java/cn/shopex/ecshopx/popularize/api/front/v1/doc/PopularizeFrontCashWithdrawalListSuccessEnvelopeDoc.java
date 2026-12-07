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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；提现列表成功信封（标准 ApiResult，popularize front BrokerageController.getCashWithdrawalList →
 * PopularizeCashWithdrawalListReadService.getCashWithdrawalList(long, long, int, int) 四参重载）。
 *
 * <p>证据：该重载 data 恒 2 键 {total_count,list}，**不含 admin 五参重载的 count 汇总块**。
 * 查询 {@code popularize_cash_withdrawal}：company_id + user_id（**字符串列**，按 String.valueOf(promoterUserId) 等值）
 * created DESC 分页；行 14 键（{@code toListRow}）。
 *
 * <p>**mobile 解密后原样返回，不脱敏**（列 null → null）；wxa_appid null → 空串；
 * created_date 由 created 按 **Asia/Shanghai** 格式化（created null → null）。
 *
 * <p>副作用：无（只读 SELECT + 敏感字段解密）。
 */
@Schema(name = "PopularizeFrontCashWithdrawalListSuccessEnvelope")
public class PopularizeFrontCashWithdrawalListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "提现分页（恒 2 键；**无 count 汇总块**）")
	public PopularizeFrontCashWithdrawalListDataDoc data;

	@Schema(name = "PopularizeFrontCashWithdrawalListData")
	public static class PopularizeFrontCashWithdrawalListDataDoc {

		@Schema(description = "本人提现记录全量计数（Long）", example = "2")
		public Long total_count;

		@ArraySchema(
				arraySchema = @Schema(description = "提现行（14 键，created DESC；无记录 → []）"),
				schema = @Schema(implementation = PopularizeFrontCashWithdrawalRowDoc.class))
		public List<PopularizeFrontCashWithdrawalRowDoc> list;
	}

	/** 行 14 键。证据：{@code PopularizeCashWithdrawalListReadService.toListRow}。 */
	@Schema(name = "PopularizeFrontCashWithdrawalRow", description = "提现记录行（14 键）")
	public static class PopularizeFrontCashWithdrawalRowDoc {

		@Schema(description = "提现记录主键", example = "501")
		public Long id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "推广员会员 ID（**字符串列原样**）", example = "102")
		public String user_id;

		@Schema(description = "提现账号（微信为 openid，支付宝为支付账号；**不脱敏**）", example = "oABC1234567890")
		public String pay_account;

		@Schema(description = "提现账号姓名（可 null；**不脱敏**）", example = "张三")
		public String account_name;

		@Schema(description = "手机号（**解密后原样返回，不脱敏**；列为 null 时该键值为 null）", example = "13800000000")
		public String mobile;

		@Schema(description = "提现金额（**分**）", example = "1000")
		public Integer money;

		@Schema(
				description = "提现状态（apply 待处理 / process 处理中 / success 已到账 / reject 已拒绝）",
				example = "apply",
				allowableValues = {"apply", "process", "success", "reject"})
		public String status;

		@Schema(description = "备注（申请时写 null；审核拒绝时可写入原因）", example = "")
		public String remarks;

		@Schema(description = "提现支付类型（申请入参规范化；缺省 wechat，另见 hfpay）", example = "wechat")
		public String pay_type;

		@Schema(description = "提现小程序 appid（null → 空串）", example = "wx1234567890abcdef")
		public String wxa_appid;

		@Schema(description = "申请时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;

		@Schema(
				description = "申请日期（yyyy-MM-dd HH:mm:ss，**Asia/Shanghai**；created 为 null → null）",
				example = "2026-12-07 20:00:00")
		public String created_date;
	}
}