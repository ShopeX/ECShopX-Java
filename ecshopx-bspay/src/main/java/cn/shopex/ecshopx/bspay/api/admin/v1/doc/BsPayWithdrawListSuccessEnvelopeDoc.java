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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；提现记录列表成功信封，对应 {@code WithdrawApplyService.lists}：
 * data={list:[行 22 实体键 + distributor_name/merchant_name 派生 = 24 键], total_count}；
 * 无匹配时 {list:[],total_count:0}。行序 created 倒序。
 */
@Schema(name = "BsPayWithdrawListSuccessEnvelope")
public class BsPayWithdrawListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（list + total_count 两键）")
	public BsPayWithdrawListDataDoc data;

	@Schema(name = "BsPayWithdrawListData")
	public static class BsPayWithdrawListDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = BsPayWithdrawListRowDoc.class),
				arraySchema = @Schema(description = "提现申请行（24 键；created 倒序；无匹配为 []）"))
		public List<BsPayWithdrawListRowDoc> list;

		@Schema(description = "匹配总数（全量计数，不受分页影响）", example = "1")
		public Long total_count;
	}

	@Schema(name = "BsPayWithdrawListRow", description = "提现申请行（22 实体键 + 2 派生名称键）")
	public static class BsPayWithdrawListRowDoc {

		@Schema(description = "提现申请 id", example = "1")
		public Long id;

		@Schema(description = "公司 id", nullable = true, example = "1")
		public Long company_id;

		@Schema(description = "商户 id（非商户申请为 0/null）", nullable = true, example = "0")
		public Long merchant_id;

		@Schema(description = "店铺 id（非店铺申请为 0/null）", nullable = true, example = "0")
		public Long distributor_id;

		@Schema(description = "操作者类型：distributor 店铺 / merchant 商户 / admin 超级管理员 / staff 员工", example = "admin")
		public String operator_type;

		@Schema(description = "操作账号 id", nullable = true, example = "1")
		public Long operator_id;

		@Schema(description = "申请人账号（申请时 JWT mobile）", example = "13800138000")
		public String operator;

		@Schema(description = "汇付 id（申请时解析：admin/staff 为 sys_id，其他为进件用户 huifu_id）", example = "6666000123456789")
		public String huifu_id;

		@Schema(description = "申请金额（分）", example = "10000")
		public Integer amount;

		@Schema(description = "提现类型（当前仅 T1）", example = "T1")
		public String withdraw_type;

		@Schema(description = "发票文件 URL", example = "https://cdn.example.com/invoice/20261128-0001.pdf")
		public String invoice_file;

		@Schema(description = "申请状态：0 审核中 1 审核通过 2 已拒绝 3 处理中 4 处理成功 5 处理失败", example = "0")
		public Integer status;

		@Schema(description = "审核时间（Unix 秒；未审核 null）", nullable = true, example = "1700000000")
		public Integer audit_time;

		@Schema(description = "审核人（审核时 JWT mobile；未审核空串）", example = "")
		public String auditor;

		@Schema(description = "审核人操作账号 id（未审核 null）", nullable = true, example = "1")
		public Long auditor_operator_id;

		@Schema(description = "审核备注（未审核 null）", nullable = true, example = "资料齐全，通过")
		public String audit_remark;

		@Schema(description = "汇付全局流水号（打款后写入；未打款空串）", example = "")
		public String hf_seq_id;

		@Schema(description = "请求流水号（打款时生成；未打款空串）", example = "")
		public String req_seq_id;

		@Schema(description = "请求汇付时间（Unix 秒；未打款 null）", nullable = true, example = "1700000000")
		public Integer request_time;

		@Schema(description = "失败原因（处理失败时写入；否则 null）", nullable = true)
		public String failure_reason;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer updated;

		@Schema(
				description =
						"店铺名称派生：distributor_id>0 查店铺名（查无空串）；=0/null 取自营店名（查无「平台自营」），"
								+ "但非 admin/staff JWT 时置空串",
				example = "平台自营")
		public String distributor_name;

		@Schema(description = "商户名称派生（merchant_id>0 查 merchant_name，查无/≤0 空串）", example = "")
		public String merchant_name;
	}
}