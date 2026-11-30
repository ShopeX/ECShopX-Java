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
 * 仅 OpenAPI 文档；按活动生成企业购口令请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code PassphraseAdminController.generateByActivity}（:79-87）→ {@code mergeInput}（body 覆盖 + query putIfAbsent）→
 * {@code PassphraseGenerateService.parseEnterpriseIds}（:188-203，仅接受 List，元素 longVal>0 保留）/
 * {@code readInt}（count 默认 1）/ {@code generate}（:68-80 校验）。
 * 活动 ID 走路径 {activityId}（不在 body）；company_id/distributor_id 由 Operator JWT 注入（非请求字段）。
 * 双通道：count 可 query 等价（body 优先）；enterprise_ids 须为 JSON 数组（query 同名仅传字符串时 parseEnterpriseIds 不解析 → 空 → 422）。
 */
@Schema(
		name = "PassphraseGenerateByActivityBody",
		description = "按活动生成企业购口令请求体（enterprise_ids 必填非空、count 可选默认 1；query 与 body 同名键 body 优先）")
public class PassphraseGenerateByActivityBodyDoc {

	@Schema(
			description = "企业 ID 列表（必填非空，否则 422「请传入企业ID」；最多 100 个，否则 422「单次最多选择 100 个企业」；"
					+ "元素 >0 有效，非数字/≤0 被忽略；须为本活动参与企业且属当前公司，否则 422「企业须为本活动参与企业」/「公司参数无效」）",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public List<Long> enterprise_ids;

	@Schema(
			description = "每企业生成条数（可选，默认 1；范围 1～50，否则 422「每企业生成条数须在 1～50 之间」；"
					+ "企业数×条数 ≤500，否则 422「单次生成口令总数不能超过 500，请减少企业数量或每企业条数」）",
			example = "1",
			defaultValue = "1")
	public Integer count;
}