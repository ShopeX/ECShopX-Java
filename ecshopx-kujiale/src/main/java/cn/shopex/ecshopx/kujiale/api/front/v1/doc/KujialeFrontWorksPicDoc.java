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
 * 仅 OpenAPI 文档；方案渲染图行（picToSnakeMap 12 键；id 升序）。
 */
@Schema(name = "KujialeFrontWorksPic", description = "渲染图行 12 键")
public class KujialeFrontWorksPicDoc {

	@Schema(description = "记录 ID", example = "1", nullable = true)
	public Long id;

	@Schema(description = "渲染图 ID", nullable = true)
	public String pic_id;

	@Schema(description = "图片类型（库串；非 0 视为全景）", nullable = true)
	public String pic_type;

	@Schema(description = "图片细分类型（Long）", example = "1", nullable = true)
	public Long pic_detail_type;

	@Schema(description = "房间名", nullable = true)
	public String room_name;

	@Schema(description = "图片 URL", nullable = true)
	public String img;

	@Schema(description = "全景链接（首行可能被替换为 pano53 域名）", nullable = true)
	public String pano_link;

	@Schema(description = "方案 ID", nullable = true)
	public String design_id;

	@Schema(description = "户型 ID", nullable = true)
	public String plan_id;

	@Schema(description = "楼层（正地上/负地下，无 0 层；库串）", nullable = true)
	public String level;

	@Schema(description = "创建时间（epoch 秒）", example = "1780848000", nullable = true)
	public Integer created;

	@Schema(description = "更新时间（epoch 秒）", example = "1780848000", nullable = true)
	public Integer updated;
}
