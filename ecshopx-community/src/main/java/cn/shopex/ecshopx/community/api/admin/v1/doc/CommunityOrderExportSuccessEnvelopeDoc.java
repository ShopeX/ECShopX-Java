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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导出团购订单成功信封，对应运行时
 * {@code ApiResult.ok(Map.of("status", true))}（导出任务受理即 true，无条数守卫）。
 */
@Schema(name = "CommunityOrderExportSuccessEnvelope")
public class CommunityOrderExportSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "导出受理结果（单键 status）")
	public CommunityOrderExportDataDoc data;

	@Schema(name = "CommunityOrderExportData")
	public static class CommunityOrderExportDataDoc {

		@Schema(description = "受理成功恒为 true（文件异步生成，不在本响应返回；无条数上限守卫）", example = "true")
		public Boolean status;
	}
}