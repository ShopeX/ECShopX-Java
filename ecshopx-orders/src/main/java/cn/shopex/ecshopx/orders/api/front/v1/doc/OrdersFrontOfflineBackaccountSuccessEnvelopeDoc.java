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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import cn.shopex.ecshopx.payment.api.admin.v1.doc.PaymentSettingOfflineDataDoc;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 线下收款账户成功信封（标准 ApiResult，front WxappOrderController.getOfflineAccount）。
 * 证据：WxappOrderOfflineBackaccountService.getOfflineAccount —— data 恒 2 键 {setting,list}：
 * setting=FrontPaymentSettingReadService.getPaymentSetting(companyId,"offline_pay",lang)
 * （Redis offline_pay 配置 5 键，pay_name 可被语言覆盖键覆写；未配置/解析为空 → **[] 空数组**，
 * 与后台 PaymentSettingOfflineData 同构）；
 * list=OfflineBankAccountApplicationService.getOfflineAccount(companyId,lang)
 * （offline_bank_account 全量，is_default DESC + created DESC；行 11 键；
 * bank_account_name/bank_name/remark 可被多语言切片覆盖；无账户 → []）。
 * lang：country_code 空白/\"0\" → zh-CN，否则原值。
 * 副作用：无（只读 Redis + SELECT；无异步/第三方）。
 */
@Schema(name = "OrdersFrontOfflineBackaccountSuccessEnvelope")
public class OrdersFrontOfflineBackaccountSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "线下收款配置与账户列表（恒 2 键）")
	public OrdersFrontOfflineBackaccountDataDoc data;

	@Schema(name = "OrdersFrontOfflineBackaccountData")
	public static class OrdersFrontOfflineBackaccountDataDoc {

		@Schema(
				description = "offline_pay 支付配置（5 键，见 PaymentSettingOfflineData；pay_name 语言覆盖；**未配置/解析为空 → [] 空数组**）",
				oneOf = {PaymentSettingOfflineDataDoc.class})
		public PaymentSettingOfflineDataDoc setting;

		@ArraySchema(
				schema = @Schema(implementation = OrdersFrontOfflineBackaccountRowDoc.class),
				arraySchema = @Schema(description = "收款账户列表（is_default DESC + created DESC；无账户 → []）"))
		public List<OrdersFrontOfflineBackaccountRowDoc> list;
	}

	/**
	 * 收款账户行 11 键。证据：OfflineBankAccountApplicationService.getOfflineAccount:110-127 +
	 * OfflineBankAccountMultiLangReadService.applyToRows（bank_account_name/bank_name/remark 语言切片覆盖）。
	 * 注意：列表端点 is_default 为域 Boolean **原样输出**（不同于后台列表/详情的 "true"/"false" 字符串归一）。
	 */
	@Schema(name = "OrdersFrontOfflineBackaccountRow")
	public static class OrdersFrontOfflineBackaccountRowDoc {

		@Schema(description = "账户主键 ID", example = "1")
		public Long id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "收款账户名称（主表 null → 空串；非默认语种可被多语言切片覆盖）", example = "示例科技有限公司")
		public String bank_account_name;

		@Schema(description = "银行账号", example = "6222020000000000000")
		public String bank_account_no;

		@Schema(description = "开户银行（非默认语种可被多语言切片覆盖）", example = "中国工商银行")
		public String bank_name;

		@Schema(description = "银联号（可 null）", example = "102100000013")
		public String china_ums_no;

		@Schema(description = "图片（可 null）", example = "")
		public String pic;

		@Schema(description = "备注（可 null；非默认语种可被多语言切片覆盖）", example = "")
		public String remark;

		@Schema(description = "是否默认账户（域 Boolean 原样 true/false，列表端点不做字符串归一）", example = "true")
		public Boolean is_default;

		@Schema(description = "创建时间（Unix 秒）", example = "1764500000")
		public Long created;

		@Schema(description = "更新时间（Unix 秒）", example = "1764500000")
		public Long updated;
	}
}