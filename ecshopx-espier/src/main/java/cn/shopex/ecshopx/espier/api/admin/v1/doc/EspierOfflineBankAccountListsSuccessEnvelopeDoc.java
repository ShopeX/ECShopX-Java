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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取线下收款账户列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(out)}，
 * OfflineBankAccountController.getLists）。data 恒 2 键 total_count/list，证据：
 * {@code OfflineBankAccountApplicationService.lists}：COUNT WHERE company_id；total_count=0 → list=[]；
 * 否则 ORDER BY created DESC，pageSize&gt;0 时 LIMIT pageSize OFFSET max(page-1,0)（pageSize≤0 不分页返回全量）；
 * 行恒 11 键（与 getInfo 同形）：bank_account_name 为 null 时置 ""；
 * {@code OfflineBankAccountMultiLangReadService.applyToRows} 按 country_code 覆盖 bank_account_name/bank_name/remark（不新增键）；
 * is_default 由 Boolean/1/"1" 归一为字符串 "true"/"false"；created/updated 为 Unix 秒。
 * @Activated(routeAlias="espier.offline.backaccount.lists")。
 */
@Schema(name = "EspierOfflineBankAccountListsSuccessEnvelope")
public class EspierOfflineBankAccountListsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（恒 2 键 total_count/list）")
	public EspierOfflineBankAccountListsDataDoc data;

	@Schema(name = "EspierOfflineBankAccountListsData")
	public static class EspierOfflineBankAccountListsDataDoc {

		@Schema(description = "本公司账户总数（COUNT，不受分页影响）", example = "2")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = EspierOfflineBankAccountListsRowDoc.class),
				arraySchema =
						@Schema(description = "账户行数组（created 倒序；每行恒 11 键；total_count=0 时空数组）"))
		public List<EspierOfflineBankAccountListsRowDoc> list;
	}

	@Schema(name = "EspierOfflineBankAccountListsRow")
	public static class EspierOfflineBankAccountListsRowDoc {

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