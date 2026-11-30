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
 * 仅 OpenAPI 文档；监控页面关联来源成功信封（**标准 ApiResult**，{@code ApiResult.ok(rows)}，
 * SourcesMonitorsController:536；data 直接为数组）。
 * 行恒 3 键（{@code MonitorsRelSourcesService.REL_ROW_MAPPER}:40-50）：monitor_id/source_id/company_id（JDBC 数值）。
 * 副作用（replaceRelSources:97-122，@Transactional）：先 DELETE 公司+监控全部关联，再逐条 INSERT sourceIds，
 * 最后 SELECT 回读（source_id 升序）；DataAccessException → 422（驱动错误文案截断 2000 字符）。
 */
@Schema(name = "DatacubeMonitorsRelSourcesSuccessEnvelope")
public class DatacubeMonitorsRelSourcesSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "关联行数组（source_id 升序；行恒 3 键）")
	public List<DatacubeMonitorsRelSourcesRowDoc> data;

	@Schema(name = "DatacubeMonitorsRelSourcesRow", description = "关联行（恒 3 键）")
	public static class DatacubeMonitorsRelSourcesRowDoc {

		@Schema(description = "监控 id（JDBC 数值）", example = "1")
		public Long monitor_id;

		@Schema(description = "来源 id（JDBC 数值）", example = "1")
		public Long source_id;

		@Schema(description = "公司 id（JDBC 数值）", example = "1")
		public Long company_id;
	}
}