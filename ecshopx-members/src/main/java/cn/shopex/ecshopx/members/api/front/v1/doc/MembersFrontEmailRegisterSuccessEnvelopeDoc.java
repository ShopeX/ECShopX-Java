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
 * 仅 OpenAPI 文档；H5 邮箱注册成功信封（标准 ApiResult，front MemberEmailFrontController.registerByEmail）。
 * 证据：控制器恒 data 2 键 message（固定文案）+ activation_email_queued（Boolean；服务成功恒 true）。
 * **不返回 user_id/token**（须邮件激活后密码登录）。
 * 副作用：members/members_info 插入（合成占位手机号、email_verified_at=null）；
 * afterCommit 建号成功事件（Redis dispatch）+ 当日活跃 Redis 集合；激活邮件异步入队（job:195 Redis dispatch）。
 */
@Schema(name = "MembersFrontEmailRegisterSuccessEnvelope")
public class MembersFrontEmailRegisterSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "注册结果（恒 2 键）")
	public MembersFrontEmailRegisterDataDoc data;

	@Schema(name = "MembersFrontEmailRegisterData")
	public static class MembersFrontEmailRegisterDataDoc {

		@Schema(description = "固定文案", example = "注册成功，请查收邮件中的激活链接完成验证后再登录")
		public String message;

		@Schema(description = "激活邮件已入队（成功恒 true；入队失败抛 422 而非返回 false）", example = "true")
		public Boolean activation_email_queued;
	}
}
