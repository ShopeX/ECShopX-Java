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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；新增白名单请求体（{@code @FlexibleBody Map}，DistributorWhiteListController:83-95 →
 * {@code buildAddCommand} + {@code DistributorWhiteListAddService.addWhiteList}）。
 * distributor_id 必填（数组或单个数字；缺失 → 422「distributor_id 不能为空」；元素 ≤0 → 「distributor_id 无效」）；
 * mobile 必填 trim 非空（空白 → 422「mobile 不能为空」）；id 可选（编辑既有记录；≤0 → 「id 无效」；不存在 → 「白名单记录不存在」；越权 → 403「无权操作该白名单记录」）；username 可选。
 * 格式错误（NumberFormatException/非数组非数字）→ 422「请求参数格式错误」。均 badRequest=DINGO_422 → HTTP 200 嵌入 422。
 */
@Schema(name = "DistributionWhiteListAddBody")
public class DistributionWhiteListAddBodyDoc {

	@Schema(description = "白名单记录 ID（可选；编辑既有记录，先删旧 mobile 行再插入）", nullable = true, example = "1")
	public Long id;

	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	@ArraySchema(
			schema = @Schema(type = "integer", format = "int64", description = "店铺（分销员）ID"),
			arraySchema = @Schema(description = "店铺 ID（必填，数组或单个数字；缺失 → 422「distributor_id 不能为空」；空数组 → 仅删旧不插入）"))
	public List<Long> distributor_id;

	@Schema(
			description = "手机号（必填，trim 非空；空白 → 422「mobile 不能为空」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13800000000")
	public String mobile;

	@Schema(description = "用户名（可选，多语言写入）", nullable = true, example = "张三")
	public String username;
}