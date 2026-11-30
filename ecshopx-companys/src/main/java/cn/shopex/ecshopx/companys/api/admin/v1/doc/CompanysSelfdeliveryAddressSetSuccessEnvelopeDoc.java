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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；配置固定的自提地址成功信封，对应
 * {@code ApiResult.ok(Map.of("status", true))}：data 恒 1 键 status=true（不回显保存值）。
 * 整表覆盖写 Redis selfDeliveryAddress:{companyId}；序列化/写入异常吞掉仍返回 status=true。
 */
@Schema(name = "CompanysSelfdeliveryAddressSetSuccessEnvelope")
public class CompanysSelfdeliveryAddressSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（恒 1 键，CompanysSelfdeliveryAddressSetData）")
	public CompanysSelfdeliveryAddressSetDataDoc data;

	@Schema(name = "CompanysSelfdeliveryAddressSetData")
	public static class CompanysSelfdeliveryAddressSetDataDoc {

		@Schema(description = "保存成功标记（布尔 true；Redis 写入异常被忽略仍 true）", example = "true")
		public Boolean status;
	}
}