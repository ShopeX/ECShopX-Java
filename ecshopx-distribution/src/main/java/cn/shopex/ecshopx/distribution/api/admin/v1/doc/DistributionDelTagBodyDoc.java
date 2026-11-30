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
 * 仅 OpenAPI 文档；店铺与店铺标签解绑请求体（{@code @FlexibleBody Map}，DistributorTagsController:471-497 →
 * {@code DistributorTagsDelInputNormalizer.normalize}）。读取 distributor_ids 与 tag_ids：
 * 均须**数组语义**（List/数组/Collection/JSON 数组字符串），否则 BadRequestException「店铺参数有误！」/「店铺标签参数有误！」；
 * 元素经 parseRequiredLong（null/空白/非数值 →「X 含非法元素」）；各列表 >50 →「店铺最多只能选择50个！」/「店铺标签最多只能选择50个！」；
 * JSON 字符串解析失败 →「X 格式错误」。类级 badRequest=DINGO_422 → 上述均 HTTP 200 嵌入 422。去重后按公司收窄删除关联。
 */
@Schema(name = "DistributionDelTagBody")
public class DistributionDelTagBodyDoc {

	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	@ArraySchema(
			schema = @Schema(type = "integer", format = "int64", description = "店铺（分销员）ID"),
			maxItems = 50,
			arraySchema = @Schema(description = "店铺 ID 列表（必填，数组语义；最多 50 个；元素 Long，去重）"))
	public List<Long> distributor_ids;

	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	@ArraySchema(
			schema = @Schema(type = "integer", format = "int64", description = "店铺标签 ID"),
			maxItems = 50,
			arraySchema = @Schema(description = "店铺标签 ID 列表（必填，数组语义；最多 50 个；元素 Long，去重）"))
	public List<Long> tag_ids;
}