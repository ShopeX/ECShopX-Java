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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；@Activated(routeAlias="wechat.wxa.stats.summarytrend") 中间件失败信封（HTTP 仍 200，与 /summarytrend 共用 alias）：
 * ActivatedMiddlewareService 抛带嵌入码的 ResourceException（500 + 业务码），方法级 DINGO → {"data":{message,status_code:500,code}}。
 * 菜单权限码 400500 仅 common.check-superadmin-permission=true 时可能出现（缺省 false）。
 */
@Schema(name = "WechatWxaStatsSummaryByDateActivatedFailEnvelope")
public class WechatWxaStatsSummaryByDateActivatedFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WechatWxaStatsSummaryByDateActivatedFailDataDoc data;
}
