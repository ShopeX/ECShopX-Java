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

package cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；分账失败列表成功信封，对应 {@code DivisionErrorLogListService.query}：
 * 顶层仅 {data:{total_count,list}}（无 code/msg 包装）；行 12 键（10 实体键 + error_code=error_desc 原值、
 * error_desc=中文映射），id 倒序；无匹配 {total_count:0,list:[]}。
 */
@Schema(name = "ChinaumsDivisionErrorLogListSuccessEnvelope")
public class ChinaumsDivisionErrorLogListSuccessEnvelopeDoc {

	@Schema(description = "分页结果（total_count + list 两键）")
	public ChinaumsDivisionErrorLogListDataDoc data;

	@Schema(name = "ChinaumsDivisionErrorLogListData")
	public static class ChinaumsDivisionErrorLogListDataDoc {

		@Schema(description = "匹配总数（全量计数，不受分页影响）", example = "1")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = ChinaumsDivisionErrorLogListRowDoc.class),
				arraySchema = @Schema(description = "分账错误日志行（12 键；id 倒序；无匹配为 []）"))
		public List<ChinaumsDivisionErrorLogListRowDoc> list;
	}

	@Schema(name = "ChinaumsDivisionErrorLogListRow", description = "分账错误日志行（10 实体键 + 2 错误文案键）")
	public static class ChinaumsDivisionErrorLogListRowDoc {

		@Schema(description = "错误日志 id", example = "1")
		public Long id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "分账流水 id", example = "1")
		public Long division_id;

		@Schema(description = "上传明细 id", example = "1")
		public Long upload_detail_id;

		@Schema(description = "类型：division 分账 / transfer 划付", example = "division")
		public String type;

		@Schema(description = "店铺 id", example = "0")
		public Long distributor_id;

		@Schema(description = "错误状态（字符串列）：0 未处理 / 1 处理中 / 2 成功 / 3 部分成功 / 4 失败", nullable = true, example = "4")
		public String status;

		@Schema(description = "是否重新提交：0 未提交 / 1 已提交 / 2 等待执行", nullable = true, example = "0")
		public Integer is_resubmit;

		@Schema(description = "订单创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "订单更新时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer update_time;

		@Schema(description = "错误码（**库 error_desc 列原值**，如 NOT_ENOUGH；未命中映射时与 error_desc 相同）", nullable = true, example = "NOT_ENOUGH")
		public String error_code;

		@Schema(
				description =
						"错误描述（已知 11 个错误码映射中文：COMPANYNO_INVALID/ORDER_NOT_EXIST/STL_TYPE_INVALID/"
								+ "AMOUNT_INVALID/FEE_ERROR/NOT_ENOUGH/SPLIT_ACCOUNT_INVALID/MER_DETAIL_NO_REPEAT/"
								+ "MULTIAPP_ERROR/EXCEED_LIMIT/UNKNOWN_ERROR；未命中原样返回；null → null）",
				nullable = true,
				example = "余额不足")
		public String error_desc;
	}
}