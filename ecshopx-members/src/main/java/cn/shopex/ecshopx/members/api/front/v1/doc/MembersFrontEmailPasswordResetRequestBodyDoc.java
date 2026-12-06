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
 * 仅 OpenAPI 文档；H5 重置密码请求入参（front MemberEmailFrontController.requestMemberPasswordResetEmail，@FlexibleBody Map）。
 * 合并：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin。
 * 读取键：email（必填，trim+小写归一，InternetAddress 校验）、reset_base_url（重置页 base，回退 common.h5_base_url）、
 * company_id（租户覆盖）。
 * **防枚举**：邮箱未注册或发送链路任何 RuntimeException（base 未配置/邮件未配置/SMTP 失败/链接协议非法）
 * 均吞掉仅告警，响应恒统一文案。
 */
@Schema(name = "MembersFrontEmailPasswordResetRequestBody", description = "重置密码请求入参（email 必填；reset_base_url/company_id 可选）")
public class MembersFrontEmailPasswordResetRequestBodyDoc {

	@Schema(description = "邮箱（必填；trim+小写归一后 InternetAddress 校验，非法 → 422 邮箱格式不正确；未注册不报错——防枚举统一文案）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "user@example.com")
	public String email;

	@Schema(description = "重置页基础地址（可选；回退 common.h5_base_url；全空时内部抛错被防枚举吞掉，仍返回统一文案但邮件不发送）",
			example = "https://h5.example.com")
	public String reset_base_url;

	@Schema(description = "公司 ID（可选；>0 时覆盖 claims/拦截器租户；均无效 → 422 请提供激活链接中的 company_id（与邮件 URL 中一致））",
			example = "1")
	public Object company_id;
}
