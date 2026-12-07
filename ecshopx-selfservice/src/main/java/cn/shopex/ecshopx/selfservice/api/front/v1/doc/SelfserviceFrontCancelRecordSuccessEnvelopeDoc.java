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

package cn.shopex.ecshopx.selfservice.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；取消报名记录成功信封（**标准 ApiResult**，selfservice front
 * RegistrationActivityController.cancelRecord → RegistrationActivityFrontCancelRecordService
 * → RegistrationRecordRowMapAssembler.toApiRow）。
 *
 * <p>data 恒 **24 键**报名记录回读行；**status 恒 "canceled"**、updated 为取消时刻。
 * mobile / form_mobile **解密后输出**。
 *
 * <p>**副作用**：UPDATE registration_record 的 status=canceled 与 updated
 * （条件 record_id + user_id）；影响 0 行或回读为空 → 422「未查询到更新数据」。
 */
@Schema(
		name = "SelfserviceFrontCancelRecordSuccessEnvelope",
		description = "取消报名记录成功信封（标准 ApiResult；data 恒 24 键，status=canceled）")
public class SelfserviceFrontCancelRecordSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "取消后的报名记录（恒 24 键）")
	public SelfserviceFrontCancelRecordDataDoc data;

	@Schema(name = "SelfserviceFrontCancelRecordData", description = "报名记录回读行（24 键）")
	public static class SelfserviceFrontCancelRecordDataDoc {

		@Schema(description = "报名记录 ID", example = "9001")
		public Long record_id;

		@Schema(description = "报名活动 ID", example = "12")
		public Long activity_id;

		@Schema(description = "会员用户 ID", example = "102")
		public Long user_id;

		@Schema(description = "会员手机号（**解密后输出**；null → 空串）", example = "13800000000")
		public String mobile;

		@Schema(description = "小程序 appid", example = "wx1234567890abcdef")
		public String wxapp_appid;

		@Schema(description = "微信 openid", example = "oABC1234567890")
		public String open_id;

		@Schema(description = "报名状态（**本接口成功后恒 canceled**）", example = "canceled")
		public String status;

		@Schema(description = "报名内容（可 null）", example = "", nullable = true)
		public String content;

		@Schema(description = "审核不通过原因（可 null）", example = "", nullable = true)
		public String reason;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；**取消时刷新为当前时间**）", example = "1765209600")
		public Integer updated;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "审核时间（缺省 0）", example = "0")
		public Long verify_time;

		@Schema(description = "审核人（缺省空串）", example = "")
		public String verify_operator;

		@Schema(description = "真实姓名（缺省空串）", example = "张三")
		public String true_name;

		@Schema(description = "表单手机号（**解密后输出**；null → 空串）", example = "13800000000")
		public String form_mobile;

		@Schema(description = "分组编号（缺省空串）", example = "")
		public String group_no;

		@Schema(description = "门店 ID（缺省 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "报名编号（缺省 0）", example = "0")
		public Long record_no;

		@Schema(description = "表单 ID（可 null）", example = "1", nullable = true)
		public Long form_id;

		@Schema(description = "获得积分（可 null）", example = "0", nullable = true)
		public Long get_points;

		@Schema(description = "核销码（可 null）", example = "0", nullable = true)
		public Long verify_code;

		@Schema(description = "是否白名单（可 null）", example = "0", nullable = true)
		public Long is_white_list;

		@Schema(description = "备注（可 null）", example = "", nullable = true)
		public String remark;
	}
}
