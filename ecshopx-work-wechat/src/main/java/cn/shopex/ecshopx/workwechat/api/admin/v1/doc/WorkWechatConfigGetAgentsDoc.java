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
 * 仅 OpenAPI 文档；企业微信配置 data.agents（4 应用子对象；Redis 配置其余键透传）。
 */
@Schema(name = "WorkWechatConfigGetAgents")
public class WorkWechatConfigGetAgentsDoc {

	@Schema(description = "自建应用")
	public WorkWechatConfigGetAppDoc app;

	@Schema(description = "客户联系（URL/token/aes_key 服务端补键）")
	public WorkWechatConfigGetCustomerDoc customer;

	@Schema(description = "汇报应用")
	public WorkWechatConfigGetReportDoc report;

	@Schema(description = "店务应用（h5_url/h5_host/verify_file_name 恒追加）")
	public WorkWechatConfigGetDianwuDoc dianwu;
}
