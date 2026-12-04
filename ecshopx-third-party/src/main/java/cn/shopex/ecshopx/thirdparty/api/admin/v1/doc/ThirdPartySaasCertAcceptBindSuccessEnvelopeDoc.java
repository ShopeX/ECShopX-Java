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
 * 仅 OpenAPI 文档；查看绑定节点成功信封（**裸 {data:{url}}，无 code/msg**）。
 * **副作用（best-effort）**：证书 node_id 非空时回写 Redis prism:{sha1(node_id_SaasCert)}（cert_id/node_id/token/company_id JSON）。
 * 无 @Activated；类级 @AdminAuth+@ShopLog。
 */
@Schema(name = "ThirdPartySaasCertAcceptBindSuccessEnvelope")
public class ThirdPartySaasCertAcceptBindSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键 url）")
	public ThirdPartySaasCertAcceptBindDataDoc data;
}
