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
import java.util.List;

/**
 * 仅 OpenAPI 文档；添加监控链接请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SourcesMonitorsController.addMonitors} +
 * {@code DatacubeAdminFlexibleInputMerge.merge}（**Content-Type 依赖**：application/json →
 * query 首个非空白值并入 + body 覆盖；其他 Content-Type → 仅 body）。
 * wxappid/monitor_path 必填（trim 非空，否则 422 添加监控链接出错: 缺少必填字段）；
 * monitor_id **键必须存在**（值不被使用；缺失 → 真实 400 缺少必填字段: monitor_id）；
 * monitor_path_params 可选数组（元素 param_name 必填 + value 必填，否则 422 添加监控链接出错.；合法 → urlencode 拼接）；
 * page_name/regionauth_id 可选 String。
 */
@Schema(
		name = "DatacubeMonitorsAddBody",
		description = "添加监控链接请求体（application/json 时 query 与 body 双通道，其他 Content-Type 仅 body）")
public class DatacubeMonitorsAddBodyDoc {

	@Schema(
			description = "小程序 appid（**必填**；trim 非空，否则 422 添加监控链接出错: 缺少必填字段 wxappid）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "wx1234567890abcdef")
	public String wxappid;

	@Schema(
			description = "监控页面路径（**必填**；trim 非空，否则 422 添加监控链接出错: 缺少必填字段 monitor_path）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "pages/index")
	public String monitor_path;

	@Schema(
			description = "监控 id（**键必须存在**，值不被本端点使用；缺失 → 真实 400 缺少必填字段: monitor_id）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object monitor_id;

	@Schema(description = "监控页面参数（可选数组；元素 param_name/value 均必填，否则 422 添加监控链接出错.；合法 → urlencode 拼接存储）")
	public List<DatacubeMonitorsAddPathParamDoc> monitor_path_params;

	@Schema(description = "页面名称（可选；null 归 \"\"）", example = "首页")
	public String page_name;

	@Schema(description = "区域权限 id（可选；null 归 \"\"）", example = "0")
	public String regionauth_id;

	@Schema(name = "DatacubeMonitorsAddPathParam", description = "监控页面参数元素（恒 2 键，均必填）")
	public static class DatacubeMonitorsAddPathParamDoc {

		@Schema(
				description = "参数名（**必填**；trim 非空）",
				requiredMode = Schema.RequiredMode.REQUIRED,
				example = "id")
		public String param_name;

		@Schema(
				description = "参数值（**param_name 存在时必填**；trim 非空）",
				requiredMode = Schema.RequiredMode.REQUIRED,
				example = "1")
		public String value;
	}
}