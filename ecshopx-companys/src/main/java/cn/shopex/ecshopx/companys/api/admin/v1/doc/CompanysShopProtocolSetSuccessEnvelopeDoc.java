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
 * 仅 OpenAPI 文档；更新协议信息成功信封，对应
 * {@code ApiResult.ok(Map.of("status", Boolean.TRUE))}：data 恒 1 键 status=true。
 * 副作用：Redis hash 写入（正式保存重置 type_draft 为 "[]"）；正式非 config 行 digest 变化时
 * 插 protocol_update_log。Redis 写异常/序列化失败未捕获 → HTTP 500（非静默）。
 */
@Schema(name = "CompanysShopProtocolSetSuccessEnvelope")
public class CompanysShopProtocolSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（恒 1 键）")
	public CompanysShopProtocolSetDataDoc data;

	@Schema(name = "CompanysShopProtocolSetData")
	public static class CompanysShopProtocolSetDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}