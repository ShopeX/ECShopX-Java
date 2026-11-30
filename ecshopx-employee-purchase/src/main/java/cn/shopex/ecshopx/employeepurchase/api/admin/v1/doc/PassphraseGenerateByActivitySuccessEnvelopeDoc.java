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
 * 仅 OpenAPI 文档；按活动生成企业购口令成功信封（**标准 ApiResult**，{@code ApiResult.ok({list})}，
 * PassphraseAdminController:88）。data 恒 1 键 list（按企业分组的口令行数组；每行 enterprise_id + passphrase_codes）。
 * 证据：{@code PassphraseGenerateService.generate}（:106-114）row.put("enterprise_id"/"passphrase_codes")、result.put("list")；
 * 口令为 8 位随机码（CODE_LENGTH=8，CODE_ALPHABET 数字+大小写字母，SecureRandom，活动内/公司内去重）。
 * 无写库副作用：只读校验活动/企业 + 生成口令返回，不落库。@Activated(routeAlias="employeepurchase.passphrase.generate.by_activity")。
 */
@Schema(name = "PassphraseGenerateByActivitySuccessEnvelope")
public class PassphraseGenerateByActivitySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "生成结果（恒 1 键 list）")
	public PassphraseGenerateByActivityDataDoc data;

	@Schema(name = "PassphraseGenerateByActivityData")
	public static class PassphraseGenerateByActivityDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = PassphraseGenerateByActivityRowDoc.class),
				arraySchema = @Schema(description = "按企业分组的口令行数组（去重后的每个企业一行；空企业列表会先 422，不会到此）"))
		public List<PassphraseGenerateByActivityRowDoc> list;
	}

	@Schema(name = "PassphraseGenerateByActivityRow")
	public static class PassphraseGenerateByActivityRowDoc {

		@Schema(description = "企业 ID（去重后保留顺序）", example = "1")
		public Long enterprise_id;

		@Schema(description = "该企业生成的口令数组（条数=count，1～50；每项 8 位随机码，数字+大小写字母）")
		public List<String> passphrase_codes;
	}
}