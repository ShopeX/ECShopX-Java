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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；提交投诉导购员成功信封（salesperson front
 * SalespersonController.sendSalespersonComplaints → SendSalespersonComplaintsService
 * → SalemanCustomerComplaintSwgRowConverter.toRow）。
 *
 * <p>**外层不是标准 ApiResult**：返回 {@code Map.of("data", row)} —— **只有 data，无 code/msg**。
 *
 * <p>data 恒 **21 键**投诉记录回读行；新建时回复相关字段为缺省值（reply_status=0、reply_time/operator_id=0、
 * reply_operator_name/mobile 空串、reply_content 为 null）。
 *
 * <p>**副作用（@Transactional rollbackFor=Exception）**：INSERT saleman_customer_complaint；
 * 被投诉导购姓名/手机号**解密后落库**；任何失败回滚。
 */
@Schema(
		name = "SalespersonFrontComplaintsCreateSuccessEnvelope",
		description = "提交投诉成功信封（**外层只有 data**；data 恒 21 键投诉记录）")
public class SalespersonFrontComplaintsCreateSuccessEnvelopeDoc {

	@Schema(description = "投诉记录（恒 21 键）")
	public SalespersonFrontComplaintsCreateDataDoc data;

	@Schema(name = "SalespersonFrontComplaintsCreateData", description = "投诉记录回读行（21 键）")
	public static class SalespersonFrontComplaintsCreateDataDoc {

		@Schema(description = "投诉记录 ID", example = "6001")
		public Integer id;

		@Schema(description = "投诉人会员 ID（取自 claims.user_id）", example = "102")
		public Integer user_id;

		@Schema(description = "公司 ID", example = "38")
		public Integer company_id;

		@Schema(description = "投诉人名（claims username / user_name / name 首个非空白；都无 → 空串）", example = "张三")
		public String user_name;

		@Schema(description = "投诉人手机号（claims mobile / phone / cellphone 首个非空白；都无 → 空串）", example = "13800000000")
		public String user_mobile;

		@Schema(description = "被投诉导购 ID（取自绑定关系）", example = "301")
		public Integer saleman_id;

		@Schema(description = "被投诉导购姓名（**解密后落库并回显**；null → 空串）", example = "张导购")
		public String saleman_name;

		@Schema(description = "被投诉导购头像（null → 空串）", example = "https://cdn.example.com/a.jpg")
		public String saleman_avatar;

		@Schema(description = "被投诉导购手机号（**解密后落库并回显**；null → 空串）", example = "13900000000")
		public String saleman_mobile;

		@Schema(description = "店铺 ID（导购首个 distributor 关联；无 → 0）", example = "12")
		public Long distributor_id;

		@Schema(description = "店铺名（按首个 distributor 查 easylist；无 → 空串）", example = "示例店铺")
		public String saleman_distribution_name;

		@Schema(description = "投诉内容（入参 trim 后原样）", example = "服务态度不佳")
		public String complaints_content;

		@Schema(description = "投诉图片（入参 trim 后原样；缺省空串）", example = "")
		public String complaints_images;

		@Schema(description = "回复状态（**数值 0/1**，新建恒 0）", example = "0", allowableValues = {"0", "1"})
		public Integer reply_status;

		@Schema(description = "回复内容（新建为 null）", example = "", nullable = true)
		public String reply_content;

		@Schema(description = "回复时间（Unix 秒；新建缺省 0）", example = "0")
		public Integer reply_time;

		@Schema(description = "回复操作员 ID（新建缺省 0）", example = "0")
		public Integer reply_operator_id;

		@Schema(description = "回复操作员名（新建缺省空串）", example = "")
		public String reply_operator_name;

		@Schema(description = "回复操作员手机号（新建缺省空串）", example = "")
		public String reply_operator_mobile;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;
	}
}
