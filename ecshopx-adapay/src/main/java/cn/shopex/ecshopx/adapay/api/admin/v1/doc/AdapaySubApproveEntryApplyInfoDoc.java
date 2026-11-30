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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；子商户审批详情 entry_apply_info，对应
 * {@code AdapaySubMerchantSubApproveInfoService.entryApplyToSnakeMap}（11 键；部分键 null 时省略）。
 */
@Schema(name = "AdapaySubApproveEntryApplyInfo", description = "入网申请记录（adapay_entry_apply）")
public class AdapaySubApproveEntryApplyInfoDoc {

	@Schema(description = "申请记录 id", example = "1")
	public Long id;

	@Schema(description = "申请人名称（DataPass 屏蔽态脱敏）", example = "示例科技有限公司")
	public String user_name;

	@Schema(description = "公司 id（字符串）", example = "1")
	public String company_id;

	@Schema(description = "关联开户会员主键（字符串）", example = "1")
	public String entry_id;

	@Schema(description = "申请类型：dealer / distributor", example = "distributor")
	public String apply_type;

	@Schema(description = "地址（省名-市名；可为 null）", nullable = true, example = "北京市-北京市")
	public String address;

	@Schema(description = "审批备注", nullable = true)
	public String comments;

	@Schema(description = "是否短信提醒", nullable = true, example = "1")
	public String is_sms;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "申请状态：WAIT_APPROVE / APPROVED / REJECT", example = "WAIT_APPROVE")
	public String status;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer update_time;
}