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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；敏感数据申请列表成功信封，对应
 * {@code ApiResult.ok(OperatorDataPassListService.listDataPass(...))}：
 * data={total_count,list:[行 19 键]}；create_time 倒序；
 * 行=operator_data_pass LEFT JOIN operators + ExPassFormatter 5 个派生键。
 */
@Schema(name = "CompanysDataPassListSuccessEnvelope")
public class CompanysDataPassListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（total_count + list 两键）")
	public CompanysDataPassListDataDoc data;

	@Schema(name = "CompanysDataPassListData")
	public static class CompanysDataPassListDataDoc {

		@Schema(description = "匹配总数（COUNT，不受分页影响）", example = "5")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = CompanysDataPassListRowDoc.class),
				arraySchema = @Schema(description = "申请行（19 键；create_time 倒序；无匹配为 []）"))
		public List<CompanysDataPassListRowDoc> list;
	}

	/**
	 * 行字段证据：{@code OperatorDataPassListService.toResponseRow}（14 键）+
	 * {@code OperatorDataPassExPassFormatter.applyExPassItemToMap}（range/date_type/start_time/end_time/ex 5 键）。
	 * 列语义见 {@code OperatorDataPass} 实体与 {@code OperatorDataPassMapper.xml}。
	 */
	@Schema(name = "CompanysDataPassListRow", description = "敏感数据申请行（19 键）")
	public static class CompanysDataPassListRowDoc {

		@Schema(description = "审核 id（null 归 0）", example = "10")
		public Long pass_id;

		@Schema(description = "公司 id（null 归 0）", example = "1")
		public Long company_id;

		@Schema(description = "申请者操作员 id", example = "3")
		public Integer operator_id;

		@Schema(description = "审批状态：0 未审批 / 1 同意 / 2 驳回", example = "1")
		public Integer status;

		@Schema(description = "关闭状态：0 未关闭 / 1 关闭", example = "0")
		public Integer is_closed;

		@Schema(description = "申请理由（null 归空串）", example = "客服需要联系会员")
		public String reason;

		@Schema(description = "审批备注（null 归空串）", example = "同意，限本周")
		public String remarks;

		@Schema(description = "创建时间（Unix 秒；倒序排序键）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "审批时间（Unix 秒；未审批 0）", example = "1700003600")
		public Integer approve_time;

		@Schema(description = "商户 id（null 归 0；0=总部）", example = "0")
		public Long merchant_id;

		@Schema(description = "生效规则原串（如 \"8:00-18:00 1-5\"；'*' 表示全天/每天；null 归空串）", example = "8:00-18:00 1-5")
		public String rule;

		@Schema(description = "时间段（rule 首段；'*' 归空串=全天）", example = "8:00-18:00")
		public String range;

		@Schema(description = "日期类型（rule 次段：'*'→0 每天；其他→1 每周一到周五）", example = "1")
		public Integer date_type;

		@Schema(description = "生效开始日期（start_time 秒格式化 yyyy-MM-dd 系统时区；0→1970-01-01）", example = "2023-11-15")
		public String start_time;

		@Schema(description = "生效结束日期（end_time 同上格式化）", example = "2023-11-22")
		public String end_time;

		@Schema(
				description = "权限说明文案（拼接：每天/每周一到周五 + 时间段「到」+ 生效/结束日期）",
				example = "每周一到周五 8:00 到 18:00 有权限，生效时间：2023-11-15，结束时间：2023-11-22")
		public String ex;

		@Schema(description = "申请者登录名（LEFT JOIN operators；null 归空串）", example = "staff01")
		public String login_name;

		@Schema(description = "申请者头像（null 归空串）", example = "https://cdn.example.com/images/avatar.jpg")
		public String head_portrait;

		@Schema(description = "申请者类型（如 staff/merchant/admin；null 归空串）", example = "staff")
		public String operator_type;
	}
}