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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存企业微信配置 agents（4 子对象均可缺席；缺席子对象按全空串落库）。
 */
@Schema(name = "WorkWechatConfigSetAgents")
public class WorkWechatConfigSetAgentsDoc {

	@Schema(description = "自建应用")
	public WorkWechatConfigSetAppDoc app;

	@Schema(description = "客户联系")
	public WorkWechatConfigSetCustomerDoc customer;

	@Schema(description = "汇报应用")
	public WorkWechatConfigSetReportDoc report;

	@Schema(description = "店务应用")
	public WorkWechatConfigSetDianwuDoc dianwu;
}
