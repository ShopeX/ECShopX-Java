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
 * 仅 OpenAPI 文档；OMS 对接配置保存请求体（@FlexibleBody(required=false) Map + mergeInputLikeFlexibleResolver）。
 * jsonLike → query/表单参数与 body 合并（body 覆盖）；否则 body 优先，body null 用参数表。**仅读取 config 键**，其余键忽略。
 * config 任意类型：null → 存空串（查询回 []）；字符串原样存；数字/布尔 String.valueOf；Map/List/数组/其他对象序列化（失败 → 422「配置序列化失败」）。
 * 消费方已证键（InvoicePushOmsJobService）：host / node（空白回退 node_id）/ secret。副作用：Redis SET OmsSettingReidsId:{sha1(companyId)}（无 TTL）。
 */
@Schema(name = "ThirdPartyOmsSettingSetBody")
public class ThirdPartyOmsSettingSetBodyDoc {

	@Schema(description = "OMS 配置（任意 JSON；对象/数组序列化存，字符串原样，null → 空串；消费键 host/node/node_id/secret）", example = "{\"host\":\"https://oms.example.com/api\",\"node\":\"node-001\",\"secret\":\"oms-demo-secret\"}")
	public Object config;
}
