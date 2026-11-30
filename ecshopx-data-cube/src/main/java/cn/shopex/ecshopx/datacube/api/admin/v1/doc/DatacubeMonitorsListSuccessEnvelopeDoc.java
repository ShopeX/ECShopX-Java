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
 * 仅 OpenAPI 文档；页面监控列表成功信封（**Dingo 信封仅 data 键，无 code/msg**）。
 * 对应 {@code ResponseEntity.ok(Map.of("data", result))}（SourcesMonitorsController:151），
 * result 恒 2 键 total_count（**Integer**，超 Integer.MAX 截断）+ list
 * （{@code MonitorsListService.getMonitorsList}:51-145）。
 * 行恒 11 键（toListRow:228-242，**驼峰命名**，仅 regionauth_name 为下划线）：
 * monitorId/companyId/wxappid/nickName/monitorPath/monitorPathParams/created/updated/pageName/regionauthId/regionauth_name。
 * monitor_id 倒序；regionauth_name 按 regionauthId 关联 Regionauth 回填（缺省 ""）。
 */
@Schema(name = "DatacubeMonitorsListSuccessEnvelope")
public class DatacubeMonitorsListSuccessEnvelopeDoc {

	@Schema(description = "列表数据（Dingo 信封，仅 data 键）")
	public DatacubeMonitorsListDataDoc data;

	@Schema(name = "DatacubeMonitorsListData")
	public static class DatacubeMonitorsListDataDoc {

		@Schema(description = "总条数（**Integer**，超 Integer.MAX_VALUE 截断）", example = "1")
		public Integer total_count;

		@Schema(description = "监控行（monitorId 倒序）")
		public List<DatacubeMonitorsListRowDoc> list;
	}

	@Schema(name = "DatacubeMonitorsListRow", description = "监控行（恒 11 键，驼峰命名）")
	public static class DatacubeMonitorsListRowDoc {

		@Schema(description = "监控 id", example = "1")
		public Long monitorId;

		@Schema(description = "公司 id", example = "1")
		public Long companyId;

		@Schema(description = "小程序 appid（可 null）", example = "wx1234567890abcdef")
		public String wxappid;

		@Schema(description = "小程序昵称（可 null）")
		public String nickName;

		@Schema(description = "监控页面路径（可 null）", example = "pages/index")
		public String monitorPath;

		@Schema(description = "监控页面参数（原始字符串，可 null）", example = "id=1")
		public String monitorPathParams;

		@Schema(description = "创建时间（Unix 秒，可 null）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，可 null）", example = "1700086400")
		public Integer updated;

		@Schema(description = "页面名称（可 null）", example = "首页")
		public String pageName;

		@Schema(description = "区域权限 id（原始字符串，可 null）", example = "0")
		public String regionauthId;

		@Schema(description = "区域权限名（按 regionauthId 关联回填，缺省 \"\"）", example = "华东区")
		public String regionauth_name;
	}
}