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


package cn.shopex.ecshopx.systemlink.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；OMS 通信日志 result（**响应 JSON 解析为对象**；解析失败/非对象（如空数组文本）/空 → null）。
 * 固定可证键（消费端 SaasErpMatrixOutboundClient）：data（对象，内含 rsp=succ 判成功；字符串形态会再解析）、msg_id；其余键运行时透传。
 */
@Schema(name = "SystemLinkOmsQueueLogResult")
public class SystemLinkOmsQueueLogResultDoc {

	@Schema(description = "响应数据（rsp=succ 表示成功；其余键透传）", example = "{\"rsp\":\"succ\"}")
	public java.util.Map<String, Object> data;

	@Schema(description = "消息ID", example = "msg-20261204-0001")
	public String msg_id;

	@Schema(description = "其余响应键运行时透传", example = "{\"res\":\"succ\"}")
	public java.util.Map<String, Object> extra;
}
