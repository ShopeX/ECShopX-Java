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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；生成企业购口令成功信封（**标准 ApiResult**，{@code ApiResult.ok({list})}，
 * PassphraseAdminController:68）。data 恒 1 键 list（按企业分组的口令行数组；每行 enterprise_id + passphrase_codes）。
 * 证据：{@code PassphraseGenerateService.generate}（:112-114）result.put("list")。
 * 无写库副作用：只读校验企业（activity_id>0 时含活动）+ 生成随机口令返回，不落库。@Activated(routeAlias="employeepurchase.passphrase.generate")。
 */
@Schema(name = "PassphraseGenerateSuccessEnvelope")
public class PassphraseGenerateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "生成结果（恒 1 键 list）")
	public PassphraseGenerateDataDoc data;

	@Schema(name = "PassphraseGenerateData")
	public static class PassphraseGenerateDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = PassphraseGenerateRowDoc.class),
				arraySchema = @Schema(description = "按企业分组的口令行数组（去重后的每个企业一行；空企业列表会先 422，不会到此）"))
		public List<PassphraseGenerateRowDoc> list;
	}
}