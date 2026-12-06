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
 * 仅 OpenAPI 文档；方案基础信息（worksToSnakeMap 24 键；方案详情端另派生 design_mesh_url = 25 键，viewcount 端仅 24 键无该键）。
 * design_pano_url 在存在 pano_link 且 pic_type 非 0 的图片时被替换（www.kujiale.com → pano53.p.kujiale.com）。
 */
@Schema(name = "KujialeFrontWorksBasicInfo", description = "方案基础信息 25 键")
public class KujialeFrontWorksBasicInfoDoc {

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

	@Schema(description = "全景图 URL（命中 pano 图片时被替换为 pano53 域名链接）", nullable = true)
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

	@Schema(description = "浏览量（详情命中时服务端 +1 后返回原读值）", example = "0", nullable = true)
	public Integer view_count;

	@Schema(description = "点赞数", example = "0", nullable = true)
	public Integer like_count;

	@Schema(description = "酷家乐创建时间（epoch 秒）", example = "1780848000", nullable = true)
	public Integer ku_created;

	@Schema(description = "3D 模型展示 URL（**仅方案详情端派生恒在**：design_pano_url 非空 → https://pano572.p.kujiale.com/design/{design_id}/show 否则空串；viewcount 端无本键）", example = "")
	public String design_mesh_url;
}
