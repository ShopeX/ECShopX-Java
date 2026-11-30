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
 * 仅 OpenAPI 文档；生成企业购口令请求体（{@code @FlexibleBody(required=false) Map}，无活动路径兄弟端点）。
 * 证据：{@code PassphraseAdminController.generate}（:55-69）→ {@code mergeInput}（body 覆盖 + query putIfAbsent）→
 * {@code PassphraseGenerateService.parseEnterpriseIds}（仅接受 List）/ {@code readInt}（count 默认 1）/ {@code readNullableLong}（activity_id ≤0/非数字/null → null）/
 * {@code generate}（:62-115）。activity_id>0 时按活动校验（活动存在 + 企业须参与），否则按公司生成。
 * company_id/distributor_id 由 Operator JWT 注入（缺失按 0，非请求字段）。双通道：同名 query 与 body 等价，body 优先。
 */
@Schema(
		name = "PassphraseGenerateBody",
		description = "生成企业购口令请求体（enterprise_ids 必填非空、count 可选默认 1、activity_id 可选；query 与 body 同名键 body 优先）")
public class PassphraseGenerateBodyDoc {

	@Schema(
			description = "企业 ID 列表（必填非空，否则 422「请传入企业ID」；最多 100 个，否则 422「单次最多选择 100 个企业」；"
					+ "元素 >0 有效，非数字/≤0 被忽略；须属当前公司，否则 422「公司参数无效」；activity_id>0 时须为本活动参与企业，否则 422「企业须为本活动参与企业」）",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public List<Long> enterprise_ids;

	@Schema(
			description = "每企业生成条数（可选，默认 1；范围 1～50，否则 422「每企业生成条数须在 1～50 之间」；"
					+ "企业数×条数 ≤500，否则 422「单次生成口令总数不能超过 500，请减少企业数量或每企业条数」）",
			example = "1",
			defaultValue = "1")
	public Integer count;

	@Schema(
			description = "活动 ID（可选；字符串或数字；>0 时按活动生成并校验活动存在/企业参与（活动不存在 → 422「活动不存在」）；"
					+ "null/≤0/非数字 → 按公司生成，不限活动）",
			example = "1")
	public Object activity_id;
}