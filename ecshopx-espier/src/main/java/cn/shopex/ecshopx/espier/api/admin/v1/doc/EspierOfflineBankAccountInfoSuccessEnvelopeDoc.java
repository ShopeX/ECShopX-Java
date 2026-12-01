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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取线下收款账户信息成功信封（**标准 ApiResult**，{@code ApiResult.ok(row)}，
 * OfflineBankAccountController.getInfo）。data 恒 11 键，证据：
 * {@code OfflineBankAccountApplicationService.getInfo}（按 id + company_id selectOne，无行 → ResourceException「未查询到更新数据」）：
 * id/company_id/bank_account_name/bank_account_no/bank_name/china_ums_no/pic/remark/is_default/created/updated；
 * bank_account_name 为 null 时置 ""；{@code OfflineBankAccountMultiLangReadService.applyToRows} 按 country_code
 * 对 bank_account_name/bank_name/remark 做非默认语种覆盖（不新增键）；is_default 由 Boolean/1/"1" 归一为字符串 "true"/"false"。
 * created/updated 为 Unix 秒（{@code OfflineBankAccountApplicationService.create} setCreated(now)）。
 * @Activated(routeAlias="espier.offline.backaccount.info")。
 */
@Schema(name = "EspierOfflineBankAccountInfoSuccessEnvelope")
public class EspierOfflineBankAccountInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "线下收款账户详情（恒 11 键）")
	public EspierOfflineBankAccountInfoDataDoc data;

	@Schema(name = "EspierOfflineBankAccountInfoData")
	public static class EspierOfflineBankAccountInfoDataDoc {

		@Schema(description = "账户主键 ID", example = "1")
		public Long id;

		@Schema(description = "公司 ID（来自 JWT，与查询条件一致）", example = "1")
		public Long company_id;

		@Schema(
				description = "收款账户名称（主表为 null 时返回空串；非默认语种可被多语言切片覆盖）",
				example = "户名1")
		public String bank_account_name;

		@Schema(description = "银行账号", example = "12313123123")
		public String bank_account_no;

		@Schema(description = "开户银行（非默认语种可被多语言切片覆盖）", example = "中国工商银行")
		public String bank_name;

		@Schema(description = "银联号", example = "102100000013")
		public String china_ums_no;

		@Schema(description = "图片（创建时空白归一为空串）", example = "")
		public String pic;

		@Schema(description = "备注（创建时空白归一为空串；非默认语种可被多语言切片覆盖）", example = "")
		public String remark;

		@Schema(
				description = "是否默认账户（Boolean/1/\"1\" 归一为字符串 \"true\"，其余 \"false\"）",
				allowableValues = {"true", "false"},
				example = "true")
		public String is_default;

		@Schema(description = "创建时间（Unix 秒）", example = "1764500000")
		public Long created;

		@Schema(description = "更新时间（Unix 秒）", example = "1764500000")
		public Long updated;
	}
}