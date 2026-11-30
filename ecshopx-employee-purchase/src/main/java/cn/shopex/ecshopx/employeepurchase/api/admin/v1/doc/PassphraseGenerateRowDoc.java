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

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；生成企业购口令结果行（data.list 元素，按企业分组）。
 * 证据：{@code PassphraseGenerateService.generate}（:106-109）row.put("enterprise_id"/"passphrase_codes")；
 * 口令为 8 位随机码（CODE_LENGTH=8，CODE_ALPHABET 数字+大小写字母，SecureRandom，公司内/活动内去重）。
 */
@Schema(name = "PassphraseGenerateRow")
public class PassphraseGenerateRowDoc {

	@Schema(description = "企业 ID（去重后保留顺序）", example = "1")
	public Long enterprise_id;

	@Schema(description = "该企业生成的口令数组（条数=count，1～50；每项 8 位随机码，数字+大小写字母）")
	public List<String> passphrase_codes;
}