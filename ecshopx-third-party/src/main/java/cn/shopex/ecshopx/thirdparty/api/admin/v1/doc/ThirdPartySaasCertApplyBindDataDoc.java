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
 * 仅 OpenAPI 文档；申请绑定节点 data（恒 1 键 url）。与 accept 版差异：source=apply 且多 bind_type=shopex。
 * url = common.matrix-relation-url（缺省 https://iframe.shopex.cn/?）+ query：certi_id/node_id/sess_id(md5(node_id))/
 * certi_ac(md5(字典序值拼接+token))/source=apply/bind_type=shopex/api_url={certi-base-url}/api/thirdparty/saaserp/callback={certi-base-url}/api/third/saascert/matrix/callback/{company_id}。
 * 证书来源 Redis prism:{sha1(passportUid_companyId_SaasCert)}（cert_id/node_id/token；缺失/非法 → 全空串仍生成 URL）。
 */
@Schema(name = "ThirdPartySaasCertApplyBindData")
public class ThirdPartySaasCertApplyBindDataDoc {

	@Schema(description = "矩阵申请绑定页 URL（含签名 query；证书未配置时参数为空串）", example = "https://iframe.shopex.cn/?certi_id=cert-001&node_id=node-001&sess_id=bff592972f6e688a5db9ca819d70355a&certi_ac=74e481c8f7754579c19797dad5901db9&source=apply&bind_type=shopex&api_url=https%3A%2F%2Fcerti.example.com%2Fapi%2Fthirdparty%2Fsaaserp&callback=https%3A%2F%2Fcerti.example.com%2Fapi%2Fthird%2Fsaascert%2Fmatrix%2Fcallback%2F1")
	public String url;
}
