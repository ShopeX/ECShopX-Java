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
 * 仅 OpenAPI 文档；监控详情成功信封（**Dingo 信封仅 data 键，无 code/msg**）。
 * 对应 {@code ResponseEntity.ok(Map.of("data", result))}（SourcesMonitorsController:201），
 * data 恒 10 键（{@code MonitorsDetailService.getDetailMapByMonitorId}:40-53，下划线命名）：
 * monitor_id/company_id（≤Integer.MAX 为 Integer，否则 Long）/wxappid/nick_name/monitor_path/page_name
 * （null 归 ""）/monitor_path_params/created/updated/regionauth_id（后两者原始可 null）。
 * 行不存在 → 422 monitor_id={id}的跟踪链接不存在；JWT company_id 与行不符 → 422 获取监控页面信息有误，请确认您的监控页面的ID.。
 */
@Schema(name = "DatacubeMonitorsDetailSuccessEnvelope")
public class DatacubeMonitorsDetailSuccessEnvelopeDoc {

	@Schema(description = "监控详情（Dingo 信封，仅 data 键）")
	public DatacubeMonitorsDetailDataDoc data;

	@Schema(name = "DatacubeMonitorsDetailData", description = "监控详情（恒 10 键）")
	public static class DatacubeMonitorsDetailDataDoc {

		@Schema(description = "监控 id（≤Integer.MAX_VALUE 为 Integer，否则 Long）", example = "1")
		public Integer monitor_id;

		@Schema(description = "公司 id（≤Integer.MAX_VALUE 为 Integer，否则 Long）", example = "1")
		public Integer company_id;

		@Schema(description = "小程序 appid（null 归 \"\"）", example = "wx1234567890abcdef")
		public String wxappid;

		@Schema(description = "小程序昵称（null 归 \"\"）", example = "商城")
		public String nick_name;

		@Schema(description = "监控页面路径（null 归 \"\"）", example = "pages/index")
		public String monitor_path;

		@Schema(description = "页面名称（null 归 \"\"）", example = "首页")
		public String page_name;

		@Schema(description = "监控页面参数（原始字符串，可 null）", example = "id=1")
		public String monitor_path_params;

		@Schema(description = "创建时间（Unix 秒，可 null）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，可 null）", example = "1700086400")
		public Integer updated;

		@Schema(description = "区域权限 id（原始字符串，可 null）", example = "0")
		public String regionauth_id;
	}
}