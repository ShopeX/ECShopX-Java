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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；会员群发短信成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * SmsController.smsSends:75）。data 恒 8 键。
 * 证据：{@code AdminMemberSmsSendService.smsSends}（:102-113）INSERT members_msmsend_log 后回读：
 * log_id（回填自增，null/≤0 → 422「写入短信日志失败」）/company_id/send_to_phones（**手机号数组**，非入库逗号串）/
 * sms_content（null→空串）/operator（固定「管理员」）/status（null→1）/created/updated（Unix 秒）。
 * 副作用：INSERT members_msmsend_log + {@code dispatchFanOutAfterPersist} 异步群发扇出（第三方短信）。
 * @Activated(routeAlias="member.smssend")。
 */
@Schema(name = "MembersSmsSendSuccessEnvelope")
public class MembersSmsSendSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "群发短信日志（恒 8 键）")
	public MembersSmsSendDataDoc data;

	@Schema(name = "MembersSmsSendData")
	public static class MembersSmsSendDataDoc {

		@Schema(description = "短信日志主键 ID（自增回填）", example = "1")
		public Long log_id;

		@Schema(description = "公司 ID（取自 JWT）", example = "1")
		public Long company_id;

		@Schema(description = "收信手机号数组（元素为 trim 后的非空字符串）")
		public List<String> send_to_phones;

		@Schema(description = "短信内容（入库 null → 空串）", example = "您好，这是一条群发短信")
		public String sms_content;

		@Schema(description = "操作员（固定「管理员」）", example = "管理员")
		public String operator;

		@Schema(description = "状态（固定 1；null → 1）", example = "1")
		public Integer status;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Long created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Long updated;
	}
}