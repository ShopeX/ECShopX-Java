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
 * 仅 OpenAPI 文档；H5 设计师方案列表行（front KuController.desginWorkList → KujialeDesignerWorksH5ListService）。
 * 证据：SQL selectPageByFilter 24 库列 → toRowDto（@JsonProperty snake 命名）+ **is_like 恒 false** + taginfo（selectRelTagsByDesignIds 9 键）。
 * **无 design_mesh_url/pano 替换**（区别详情端）；平台级作品表无 company 过滤。
 */
@Schema(name = "KujialeFrontDesignListRow", description = "方案列表行 26 键（24 库列 + is_like + taginfo）")
public class KujialeFrontDesignListRowDoc {

	@Schema(description = "记录 ID", example = "1", nullable = true)
	public Long id;

	@Schema(description = "方案名称", nullable = true)
	public String design_name;

	@Schema(description = "封面图 URL", nullable = true)
	public String cover_pic;

	@Schema(description = "是否原创（库 Long）", example = "1", nullable = true)
	public Long is_origin;

	@Schema(description = "是否精选（库 Long）", example = "1", nullable = true)
	public Long is_excellent;

	@Schema(description = "是否真实精选（库 Long）", example = "1", nullable = true)
	public Long is_real_excellent;

	@Schema(description = "是否置顶（库 Long）", example = "1", nullable = true)
	public Long is_top;

	@Schema(description = "酷家乐方案 ID", nullable = true)
	public String design_id;

	@Schema(description = "户型 ID", nullable = true)
	public String plan_id;

	@Schema(description = "小区名称", nullable = true)
	public String comm_name;

	@Schema(description = "城市", nullable = true)
	public String city;

	@Schema(description = "设计师姓名", nullable = true)
	public String name;

	@Schema(description = "标签 ID（库串）", nullable = true)
	public String tag_id;

	@Schema(description = "全景图 URL（库值原样，列表端不做 pano 替换）", nullable = true)
	public String design_pano_url;

	@Schema(description = "设计师头像", nullable = true)
	public String user_avatar;

	@Schema(description = "设计师邮箱", nullable = true)
	public String email;

	@Schema(description = "设计师用户名", nullable = true)
	public String user_name;

	@Schema(description = "设计师用户 ID（库串）", nullable = true)
	public String user_id;

	@Schema(description = "组织 ID", nullable = true)
	public String organization_id;

	@Schema(description = "创建时间（epoch 秒）", example = "1780848000", nullable = true)
	public Integer created;

	@Schema(description = "更新时间（epoch 秒）", example = "1780848000", nullable = true)
	public Integer updated;

	@Schema(description = "浏览量", example = "0", nullable = true)
	public Integer view_count;

	@Schema(description = "点赞数", example = "0", nullable = true)
	public Integer like_count;

	@Schema(description = "酷家乐创建时间（epoch 秒）", example = "1780848000", nullable = true)
	public Integer ku_created;
	@Schema(description = "当前用户是否已点赞（**列表端恒 false**，不查点赞表）", example = "false")
	public Boolean is_like;

	@io.swagger.v3.oas.annotations.media.ArraySchema(arraySchema = @Schema(description = "方案标签行数组（9 键，rel_tags 按 design_id 关联；无 → []）"),
			schema = @Schema(implementation = KujialeFrontWorksTagDoc.class))
	public java.util.List<KujialeFrontWorksTagDoc> taginfo;
}
