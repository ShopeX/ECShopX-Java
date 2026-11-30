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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；团长佣金提现列表成功信封，对应
 * {@code CommunityChiefCashWithdrawalQueryService.buildListResponse}：
 * data={total_count,list:[行 17 键],count:{4 聚合键}}；created 倒序；
 * mobile 解密后按 DataPass 遮罩（前3+******+第10位起）。
 */
@Schema(name = "CommunityCashWithdrawalListSuccessEnvelope")
public class CommunityCashWithdrawalListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（total_count + list + count 三键）")
	public CommunityCashWithdrawalListDataDoc data;

	@Schema(name = "CommunityCashWithdrawalListData")
	public static class CommunityCashWithdrawalListDataDoc {

		@Schema(description = "匹配总数（受 mobile/status 过滤影响）", example = "1")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = CommunityCashWithdrawalListRowDoc.class),
				arraySchema = @Schema(description = "提现申请行（17 键；created 倒序；无匹配为 []）"))
		public List<CommunityCashWithdrawalListRowDoc> list;

		@Schema(description = "汇总统计（4 键；**不受 mobile/status 过滤影响**，按 company+distributor 全量）")
		public CommunityCashWithdrawalCountDoc count;
	}

	@Schema(name = "CommunityCashWithdrawalCount")
	public static class CommunityCashWithdrawalCountDoc {

		@Schema(
				description =
						"佣金总额（分；已支付未取消社区团订单 Σ FLOOR((total_fee−refund_fee)×rebate_ratio/100)；"
								+ "无订单为 null）",
				nullable = true,
				example = "1000")
		public Long rebate_total;

		@Schema(description = "冻结佣金（分；status=apply 待处理提现金额合计，COALESCE 0）", example = "100")
		public Long freeze_cash_withdrawal_rebate;

		@Schema(description = "已提佣金（分；status=success 提现金额合计，COALESCE 0）", example = "500")
		public Long payed_rebate;

		@Schema(description = "申请团长数（DISTINCT chief_id 计数）", example = "3")
		public Long apply_chief_num;
	}

	@Schema(name = "CommunityCashWithdrawalListRow", description = "提现申请行（15 实体键 + created_date/cash_withdrawal_rebate 派生）")
	public static class CommunityCashWithdrawalListRowDoc {

		@Schema(description = "提现申请 id", example = "1")
		public Long id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "店铺 id（0 表示平台团长申请）", example = "0")
		public Integer distributor_id;

		@Schema(description = "团长 id", nullable = true, example = "5")
		public Long chief_id;

		@Schema(description = "提现账号（微信 openid / 支付宝账号 / 银行卡号）", nullable = true, example = "oX1234567890")
		public String pay_account;

		@Schema(description = "提现账号姓名", nullable = true, example = "张三")
		public String account_name;

		@Schema(description = "银行名称", nullable = true)
		public String bank_name;

		@Schema(
				description =
						"手机号（库内加密存储，输出解密明文；DataPass 遮罩开启时（X-Datapass-Block 头/属性/query 真值）"
								+ "输出 前3位+******+第10位起，如 138******0000）",
				nullable = true,
				example = "13800138000")
		public String mobile;

		@Schema(description = "提现金额（分）", example = "100")
		public Integer money;

		@Schema(description = "提现状态：apply 待处理 / reject 拒绝 / success 提现成功 / process 处理中 / failed 提现失败", example = "apply")
		public String status;

		@Schema(description = "备注", nullable = true)
		public String remarks;

		@Schema(description = "提现支付类型", nullable = true, example = "wechat")
		public String pay_type;

		@Schema(description = "提现的小程序 appid", nullable = true)
		public String wxa_appid;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer updated;

		@Schema(description = "创建日期时间（created 按系统时区格式化 yyyy-MM-dd HH:mm:ss；null 按 0 → 1970-01-01）", example = "2023-11-15 06:13:20")
		public String created_date;

		@Schema(
				description =
						"该团长可提佣金（分）=已过售后关闭期订单佣金 − 已提(success) − 冻结(apply)；查无聚合为 0（可为负）",
				example = "400")
		public Long cash_withdrawal_rebate;
	}
}