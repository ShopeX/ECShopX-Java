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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；经销商/商户摘要（{@code operatorSummaryFromEntity} 4 键）。
 */
@Schema(name = "BsPaySubApproveOperatorSummary", description = "操作员摘要（4 键）")
public class BsPaySubApproveOperatorSummaryDoc {

	@Schema(description = "操作员 id", nullable = true, example = "2")
	public Long operator_id;

	@Schema(description = "手机号（屏蔽态脱敏）", nullable = true, example = "13800138000")
	public String mobile;

	@Schema(description = "名称", nullable = true, example = "示例商户")
	public String username;

	@Schema(description = "头像", nullable = true)
	public String head_portrait;
}
