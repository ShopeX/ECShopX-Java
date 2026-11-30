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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；入网申请记录（{@code entryApplyToSnakeMap} 12 键，源 bspay_entry_apply）。
 */
@Schema(name = "BsPaySubApproveEntryApplyInfo", description = "入网申请记录（12 键）")
public class BsPaySubApproveEntryApplyInfoDoc {

	@Schema(description = "申请记录 id", example = "1")
	public Long id;

	@Schema(description = "用户名（null→空串；屏蔽态脱敏）", example = "示例商户")
	public String user_name;

	@Schema(description = "公司 id", nullable = true, example = "1")
	public Long company_id;

	@Schema(description = "开户进件 ID（KYC 主体主键字符串）", example = "1")
	public String user_id;

	@Schema(description = "操作者 id", nullable = true, example = "1")
	public Integer operator_id;

	@Schema(description = "操作者类型：distributor 店铺 / dealer 经销 / supplier 供应商 / merchant 商户", example = "distributor")
	public String operator_type;

	@Schema(description = "进件主体类型：ent 企业 / indv 个人", example = "ent")
	public String user_type;

	@Schema(description = "所属地区")
	public String address;

	@Schema(description = "审批意见")
	public String comments;

	@Schema(description = "审批状态：WAIT_APPROVE 待审批 / APPROVED 通过 / REJECT 驳回", example = "APPROVED")
	public String status;

	@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer updated;
}
