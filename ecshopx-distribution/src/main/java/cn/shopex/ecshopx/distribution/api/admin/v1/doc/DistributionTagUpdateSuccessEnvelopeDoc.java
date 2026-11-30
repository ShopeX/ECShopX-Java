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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新店铺标签成功信封（**标准 ApiResult**，{@code ApiResult.ok(row)}，
 * DistributorTagsController:589）。data 为更新后标签行（恒 10 键，复用 {@code DistributionTagListRow}）。
 * 副作用（{@code DistributorTagsUpdateService.updateOneByCompanyAndTagId}，@Transactional）：按 company_id + tag_id 命中后
 * 条件更新 tag_name/tag_color/font_color/description/front_show、updated=当前 Unix 秒 + 多语言写入；
 * 标签不存在 → ResourceException「未查询到更新数据」（控制器捕获 → 200 嵌入 422）；DataIntegrityViolationException →「数据保存失败」（再抛 → 200 嵌入 422）；
 * 成功后写操作日志（log_type=operator）。
 */
@Schema(name = "DistributionTagUpdateSuccessEnvelope")
public class DistributionTagUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "更新后标签行（恒 10 键）",
			implementation = DistributionTagListSuccessEnvelopeDoc.DistributionTagListRowDoc.class)
	public DistributionTagListSuccessEnvelopeDoc.DistributionTagListRowDoc data;
}