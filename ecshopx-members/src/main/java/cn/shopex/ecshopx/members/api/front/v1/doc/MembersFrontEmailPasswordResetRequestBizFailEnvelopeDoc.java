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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 重置密码请求业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * **仅 2 条对外文案**（证据 MemberEmailFrontController.requestMemberPasswordResetEmail）：
 * 请提供激活链接中的 company_id（与邮件 URL 中一致）（租户全缺，共用解析器文案）；邮箱格式不正确。
 * 发送链路错误（请配置重置页基础地址/店铺邮件未配置，无法发送/重置链接无效，请重新申请/邮件发送失败）
 * **被防枚举 catch 吞掉，不透出**。
 */
@Schema(
		name = "MembersFrontEmailPasswordResetRequestBizFailEnvelope",
		description = "重置密码请求业务失败信封（HTTP 200，data.status_code=422，仅租户/格式 2 条）")
public class MembersFrontEmailPasswordResetRequestBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontEmailPasswordResetRequestBizFailDataDoc data;

	@Schema(name = "MembersFrontEmailPasswordResetRequestBizFailData")
	public static class MembersFrontEmailPasswordResetRequestBizFailDataDoc {

		@Schema(description = "错误文案：请提供激活链接中的 company_id（与邮件 URL 中一致）/ 邮箱格式不正确", example = "邮箱格式不正确")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
