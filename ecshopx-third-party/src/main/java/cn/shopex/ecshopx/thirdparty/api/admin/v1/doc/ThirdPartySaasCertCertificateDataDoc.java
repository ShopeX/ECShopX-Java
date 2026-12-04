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
 * 仅 OpenAPI 文档；证书节点 data（buildCertificatePayload：cert_id/node_id/shopex_uid 恒有；**company_id 条件键**——node_id 非空白才输出，String 型）。
 * **绝不输出 token**。来源 Redis prism:{sha1(passportUid_companyId_SaasCert)}（cert_id/node_id/token；缺失/非法 JSON → 空串默认）。
 * shopex_uid = CompanyPassportUidByCompanyIdPort（缺失 → 空串，trim）。
 */
@Schema(name = "ThirdPartySaasCertCertificateData")
public class ThirdPartySaasCertCertificateDataDoc {

	@Schema(description = "证书ID（未配置 → 空串）", example = "cert-001")
	public String cert_id;

	@Schema(description = "节点ID（未配置 → 空串）", example = "node-001")
	public String node_id;

	@Schema(description = "公司ID（**条件键**：node_id 非空白才输出；String 型）", example = "1")
	public String company_id;

	@Schema(description = "ShopEx passport uid（缺失 → 空串）", example = "10001")
	public String shopex_uid;
}
