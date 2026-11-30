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
 * 仅 OpenAPI 文档；店铺关联标签请求体（{@code @FlexibleBody Map}，DistributorTagsController:426-460 →
 * {@code DistributorTagsRelInputNormalizer.normalize}）。读取 distributor_id 与 tag_ids（均**单值 Long 或数组**）。
 * 无店铺选择 → HTTP 200 {data:{message:请选择店铺,status_code:422}}；无标签选择 →「请选择标签」。
 * 非法元素 → BadRequestException「distributor_id/tag_ids 含非法元素」；JSON 数组解析失败 →「X 格式错误」（badRequest=DINGO_422 → 200 嵌入 422）。
 * 关联分支：店铺数组×标签数组 → 笛卡尔积插入；单店铺 → 替换该店铺标签；单标签 → 替换该标签店铺。
 */
@Schema(name = "DistributionRelTagBody")
public class DistributionRelTagBodyDoc {

	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	@ArraySchema(
			schema = @Schema(type = "integer", format = "int64", description = "店铺（分销员）ID"),
			arraySchema = @Schema(description = "店铺 ID（数组；亦接受单值 Long；空/0 → 422「请选择店铺」）"))
	public List<Long> distributor_id;

	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	@ArraySchema(
			schema = @Schema(type = "integer", format = "int64", description = "标签 ID"),
			arraySchema = @Schema(description = "标签 ID（数组；亦接受单值 Long；空/0 → 422「请选择标签」）"))
	public List<Long> tag_ids;
}