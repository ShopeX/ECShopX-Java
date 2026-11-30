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

package cn.shopex.ecshopx.datacube.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；添加来源请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SourcesController.createSources} +
 * {@code DatacubeAdminFlexibleInputMerge.merge}（application/json → query 首个非空白值并入 + body 覆盖；其他 CT → 仅 body）。
 * source_name 必填（trim 非空，否则 422 添加来源出错: source_name 不能为空）；
 * tags_id 可选（{@code SourcesCreateService.applyTagsIdColumn}：集合/数组 → JSON 字符串，标量 → String.valueOf，null → ""；
 * 序列化失败 → 422 tags_id 格式无效）。无重名检查。
 */
@Schema(
		name = "DatacubeSourcesCreateBody",
		description = "添加来源请求体（application/json 时 query 与 body 双通道，其他 Content-Type 仅 body）")
public class DatacubeSourcesCreateBodyDoc {

	@Schema(
			description = "来源名称（**必填**；trim 非空，否则 422 添加来源出错: source_name 不能为空）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "扫码")
	public String source_name;

	@Schema(
			description = "会员标签 id（可选；集合/数组 → JSON 字符串存储，标量 → 原样字符串，null → \"\"；序列化失败 → 422 tags_id 格式无效）",
			example = "[1,2]")
	public Object tags_id;
}