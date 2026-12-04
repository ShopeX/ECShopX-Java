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


package cn.shopex.ecshopx.adapay.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；编辑分销员认证业务失败信封（HTTP 仍 200）：ResourceException → 类级 DINGO {"data":{message,status_code:422}}。
 * **事务重置已提交后再校验/出站，失败时重置不回滚**。
 */
@Schema(name = "AdapayPromoterUpdateCertBizFailEnvelope")
public class AdapayPromoterUpdateCertBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public AdapayPromoterUpdateCertBizFailDataDoc data;
}
