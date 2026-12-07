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
 * 仅 OpenAPI 文档；报名提交成功信封（**标准 ApiResult**，selfservice front
 * RegistrationActivityController.registrationSubmit
 * → RegistrationActivityFrontRegistrationSubmitService.registrationSubmitCore）。
 *
 * <p>data 恒 2 键 {record_data, activity_info}，与 joinActivity **同一形状**（复用其 schema）：
 * record_data = 写入后回读的报名记录 24 键（**DB 原值**：record_no 为数字、content 为 JSON 字符串，
 * 与详情/列表端点的字符串化/数组化覆盖不同）；activity_info = 活动 31 键 DB 原值（无多语言覆盖、无派生状态字段）。
 *
 * <p>record_data.status：活动 is_need_check=1 → pending，否则 passed；
 * passed 分支会同步发放 gift_points 积分并回写 get_points、按 is_white_list+enterprise_ids 申请企业白名单，
 * 因此回读行的 get_points/is_white_list 可能已非 0。
 *
 * <p>副作用：Redis 抢锁 registrationSubmit:{userId}（3s）与 genRecordNo:{activityId}:{groupNo}（10s）；
 * INSERT/UPDATE registration_record；passed 时积分发放与白名单申请。
 */
@Schema(
		name = "SelfserviceFrontRegistrationSubmitSuccessEnvelope",
		description = "报名提交成功信封（标准 ApiResult；data={record_data,activity_info}）")
public class SelfserviceFrontRegistrationSubmitSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "报名结果（恒 2 键）")
	public SelfserviceFrontRegistrationSubmitDataDoc data;

	@Schema(name = "SelfserviceFrontRegistrationSubmitData", description = "报名结果（2 键）")
	public static class SelfserviceFrontRegistrationSubmitDataDoc {

		@Schema(
				description = "写入后回读的报名记录（24 键，**DB 原值**：record_no 数字、content JSON 字符串；"
						+ "status 取决于活动 is_need_check）")
		public SelfserviceFrontCancelRecordSuccessEnvelopeDoc.SelfserviceFrontCancelRecordDataDoc record_data;

		@Schema(description = "活动信息（31 键 DB 原值，与 joinActivity 同一转换器）")
		public SelfserviceFrontJoinActivitySuccessEnvelopeDoc.SelfserviceFrontJoinActivityInfoDoc activity_info;
	}
}