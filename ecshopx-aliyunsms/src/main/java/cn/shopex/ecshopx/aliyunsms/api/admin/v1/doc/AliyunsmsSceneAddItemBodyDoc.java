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
 * 仅 OpenAPI 文档；添加场景实例请求体（{@code SceneController.addItem} 消费的 3 键，全部必填整数）。
 * Content-Type 含 application/json 时 query/form 与 body 合并（body 优先）；否则仅取 body。
 */
@Schema(name = "AliyunsmsSceneAddItemBody", description = "添加场景实例入参（3 键全必填整数）")
public class AliyunsmsSceneAddItemBodyDoc {

	@Schema(
			description = "场景 id（必填整数；缺失/null/空白/非整数报「请选择场景」。不校验场景存在性）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object scene_id;

	@Schema(
			description = "签名 id（必填整数；缺失/非法报「请选择签名」；须为本公司已通过（status=1）签名，否则「请选择有效的签名」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object sign_id;

	@Schema(
			description = "模板 id（必填整数；缺失/非法报「请选择模板」；须为本公司已通过（status=1）模板，否则「请选择有效的模板」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object template_id;
}