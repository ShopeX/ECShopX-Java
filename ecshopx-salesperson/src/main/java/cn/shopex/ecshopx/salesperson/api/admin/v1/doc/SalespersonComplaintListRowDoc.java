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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导购员客诉行（SalemanCustomerComplaintSwgRowConverter.toRow，恒 21 键，下划线）。
 * 类型证据 SalemanCustomerComplaint 域（id/user_id/company_id/saleman_id Integer；distributor_id Long）。
 * reply_status 归一 0/1（Boolean → int）；complaints_images 为 DB 原样字符串；**无 @DataPass，手机号明文**。
 */
@Schema(name = "SalespersonComplaintListRow")
public class SalespersonComplaintListRowDoc {

	@Schema(description = "客诉 ID", example = "1")
	public Integer id;

	@Schema(description = "会员用户 ID", example = "1001")
	public Integer user_id;

	@Schema(description = "公司 ID", example = "1")
	public Integer company_id;

	@Schema(description = "会员名（明文）", example = "张三")
	public String user_name;

	@Schema(description = "会员手机号（**明文**）", example = "13800138000")
	public String user_mobile;

	@Schema(description = "导购员 ID", example = "5")
	public Integer saleman_id;

	@Schema(description = "导购员名", example = "李四")
	public String saleman_name;

	@Schema(description = "导购员头像 URL", example = "https://cdn.example.com/avatar.jpg")
	public String saleman_avatar;

	@Schema(description = "导购员手机号（明文）", example = "13900139000")
	public String saleman_mobile;

	@Schema(description = "店铺 ID（缺省 0）", example = "5")
	public Long distributor_id;

	@Schema(description = "店铺名快照（缺省空串）", example = "示例门店")
	public String saleman_distribution_name;

	@Schema(description = "投诉内容", example = "服务态度差")
	public String complaints_content;

	@Schema(description = "投诉图片（DB 原样字符串，可 null）", example = "")
	public String complaints_images;

	@Schema(description = "回复状态（0 未回复 / 1 已回复）", example = "0")
	public Integer reply_status;

	@Schema(description = "回复内容（可 null）", example = "null")
	public String reply_content;

	@Schema(description = "回复时间（Unix 秒，缺省 0）", example = "0")
	public Integer reply_time;

	@Schema(description = "回复操作员 ID（缺省 0）", example = "0")
	public Integer reply_operator_id;

	@Schema(description = "回复操作员名（缺省空串）", example = "")
	public String reply_operator_name;

	@Schema(description = "回复操作员手机号（缺省空串）", example = "")
	public String reply_operator_mobile;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "null")
	public Integer updated;
}
