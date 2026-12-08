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

package cn.shopex.ecshopx.thirdparty.api.thirdapi.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；SaaS ERP 入站网关请求参数（**JSON body 或 form/query**，控制器自行读取合并）。
 *
 * <p>**合并规则**：JSON Content-Type 时读原始 body（空 body → 空 Map），否则取参数表首值；
 * 随后**用「仅来自 query string 的参数」覆盖同名 body 键**（query 优先）。
 *
 * <p>**签名 ac**：除 ac 外全部键**按字典序拼接其值**（null 跳过；**List/Map 值拼字面量 "Array"**），
 * 追加公司证书 token，整串 trim 后取 MD5 小写；与 ac（trim + 转小写）比较，ac 空即失败。
 *
 * <p>**验签通过后，任何非字符串值（数组/对象/数字/布尔/null）都会导致 HTTP 500 空响应**——
 * 即 JSON 报文里所有值必须是字符串。随后所有值再 trim 后分发给 act 处理器。
 *
 * <p>本类只列出**网关层读取的键**；各 act 的业务字段由对应处理器定义（见 act 枚举说明）。
 */
@Schema(
		name = "ThirdPartySaasErpInboundBody",
		description = "SaaS ERP 入站参数（ac + act + to_node_id；所有值必须是字符串）")
public class ThirdPartySaasErpInboundBodyDoc {

	@Schema(
			description = "签名（**不参与自身拼接**；trim+小写后与 MD5 比较；缺失/空 → result=fail、msg=sign error）",
			example = "9c1f0e2a4b6d8f0a1c3e5b7d9f0a2c4e")
	public String ac;

	@Schema(
			description = "接口名（**决定分发目标**；未注册 → 「接口不存在」；目标配置损坏 → 「方法不存在」）",
			example = "update_store",
			allowableValues = {
				"get_orders_info",
				"ome_create_delivery",
				"update_store",
				"update_order_status",
				"get_return_status",
				"ome_create_reimburse",
				"b2c.invoice.send"
			})
	public String act;

	@Schema(
			description = "目标节点 ID（**须为字符串才生效**；据此查 Redis 定位公司，"
					+ "缺失/非字符串/查不到 → 回落 common.system-companys-id）",
			example = "node-001")
	public String to_node_id;
}