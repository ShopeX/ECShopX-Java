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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；发送测试邮件成功信封（**标准 ApiResult**，{@code ApiResult.ok({status})}，
 * EnterpriseController:1069-1070）。data 恒 1 键 status（boolean：true 发送成功；false 发件配置无效或 SMTP 失败）。
 * 证据：{@code EnterpriseSendTestEmailService.sendTestEmail}（:70/76/82/116/124）smtp_port/relay_host/user 无效或 SMTP 异常 → status:false；发送成功 → status:true。
 * 副作用：SMTP 发送测试邮件（第三方），无写库。@Activated(routeAlias="employeepurchase.enterprise.sendtestemail")。
 */
@Schema(name = "EnterpriseSendTestEmailSuccessEnvelope")
public class EnterpriseSendTestEmailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发送结果（恒 1 键）")
	public EnterpriseSendTestEmailDataDoc data;

	@Schema(name = "EnterpriseSendTestEmailData")
	public static class EnterpriseSendTestEmailDataDoc {

		@Schema(description = "true 发送成功；false 发件配置无效（端口/主机/用户）或 SMTP 失败", example = "true")
		public Boolean status;
	}
}