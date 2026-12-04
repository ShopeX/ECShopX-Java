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


package cn.shopex.ecshopx.thirdparty.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；OMS 对接配置对象（存储为调用方任意 JSON，readValue 原样透传；**非固定契约**）。
 * 已证消费键（InvoicePushOmsJobService.omsConnectionParamsPresent）：host / node（或 node_id 回退）/ secret，三者 trim 非空才推送发票。
 * 其余键由调用方自定义透传；样例仅含已证键。
 */
@Schema(name = "ThirdPartyOmsSettingRow")
public class ThirdPartyOmsSettingRowDoc {

	@Schema(description = "OMS 接口地址（消费方 trim 非空校验）", example = "https://oms.example.com/api")
	public String host;

	@Schema(description = "节点标识（空白时回退 node_id）", example = "node-001")
	public String node;

	@Schema(description = "节点标识（node 空白时的回退键）", example = "node-001")
	public String node_id;

	@Schema(description = "对接秘钥（消费方 trim 非空校验）", example = "oms-demo-secret")
	public String secret;
}
