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
 * 仅 OpenAPI 文档；更新来源成功信封（**标准 ApiResult**，{@code ApiResult.ok(dataRow)}，
 * SourcesController:391）。data 恒 6 键（{@code SourcesUpdateService.updateSources}:60-69，下划线命名）：
 * source_id/company_id（≤Integer.MAX 为 Integer，否则 Long）/source_name/tags_id（解码对象或 null）/created/updated。
 * 副作用（@Transactional）：行不存在 → 422 source_id={id}的来源不存在；跨公司 → 422 请确认您的门店信息后再提交.；
 * 更新 name/tags_id/updated（当前秒），0 行 → 422 来源不存在；操作日志写库失败吞掉。
 */
@Schema(name = "DatacubeSourcesUpdateSuccessEnvelope")
public class DatacubeSourcesUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后来源行（恒 6 键）")
	public DatacubeSourcesUpdateDataDoc data;

	@Schema(name = "DatacubeSourcesUpdateData")
	public static class DatacubeSourcesUpdateDataDoc {

		@Schema(description = "来源 id（≤Integer.MAX_VALUE 为 Integer，否则 Long）", example = "1")
		public Integer source_id;

		@Schema(description = "来源名称", example = "扫码")
		public String source_name;

		@Schema(description = "公司 id（≤Integer.MAX_VALUE 为 Integer，否则 Long）", example = "1")
		public Integer company_id;

		@Schema(description = "会员标签 id（tags_id 解码对象；空/解析失败 → null）", example = "[1,2]")
		public Object tags_id;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，更新为当前秒）", example = "1700086400")
		public Integer updated;
	}
}