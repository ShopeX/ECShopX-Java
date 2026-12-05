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

package cn.shopex.ecshopx.kujiale.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；方案标签行（relTagToSnakeMap 9 键；id 升序）。
 */
@Schema(name = "KujialeFrontWorksTag", description = "方案标签行 9 键")
public class KujialeFrontWorksTagDoc {

	@Schema(description = "记录 ID", example = "1", nullable = true)
	public Long id;

	@Schema(description = "标签分类 ID", nullable = true)
	public String tag_category_id;

	@Schema(description = "标签分类名", nullable = true)
	public String tag_category_name;

	@Schema(description = "标签 ID", nullable = true)
	public String tag_id;

	@Schema(description = "标签名", nullable = true)
	public String tag_name;

	@Schema(description = "方案 ID", nullable = true)
	public String design_id;

	@Schema(description = "户型 ID", nullable = true)
	public String plan_id;

	@Schema(description = "创建时间（epoch 秒）", example = "1780848000", nullable = true)
	public Integer created;

	@Schema(description = "更新时间（epoch 秒）", example = "1780848000", nullable = true)
	public Integer updated;
}
