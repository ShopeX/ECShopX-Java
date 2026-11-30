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

package cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；场景列表行 itemList 元素（{@code AliyunsmsSceneItemService.getItemRowsGroupedBySceneId}
 * 5 键；跨本页场景合计最多取前 100 条实例再按 scene_id 分组）。
 */
@Schema(name = "AliyunsmsSceneItemRow", description = "场景短信实例（5 键）")
public class AliyunsmsSceneItemRowDoc {

	@Schema(description = "实例 id", example = "1")
	public Long id;

	@Schema(description = "模板内容快照（添加实例时从模板拷贝）", nullable = true, example = "验证码：${验证码}，30分钟内有效，如非本人操作请忽略！")
	public String template_content;

	@Schema(description = "签名名称快照", nullable = true, example = "示例签名")
	public String sign_name;

	@Schema(description = "所属场景 id", example = "1")
	public Integer scene_id;

	@Schema(description = "实例状态：0 停用 / 1 启用（同场景互斥单选）", example = "1")
	public Integer status;
}