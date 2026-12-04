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
 * 仅 OpenAPI 文档；查看是否绑定 ERP data（恒 1 键 result:Boolean）。
 * 判定：Redis SaasErpBind:{sha1(companyId)} 非空白 → true；缺失 → DB thirdparty_shop_bind（company_id+status=1+node_id 非空，
 * ORDER BY updated DESC,id DESC LIMIT 1）命中 → true 并**回填 Redis（GET 写副作用）**；否则 false。
 */
@Schema(name = "ThirdPartySaasCertIsBindData")
public class ThirdPartySaasCertIsBindDataDoc {

	@Schema(description = "是否已绑定 ERP（Redis 命中或 DB 活跃绑定命中 → true）", example = "true")
	public Boolean result;
}
