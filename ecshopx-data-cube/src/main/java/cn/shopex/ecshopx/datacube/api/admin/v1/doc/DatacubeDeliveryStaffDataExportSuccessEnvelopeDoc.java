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
 * 仅 OpenAPI 文档；配送员统计导出成功信封（**Dingo 信封仅 data 键，无 code/msg**）。
 * 对应 {@code ResponseEntity.ok(Map.of("data", {status:true}))}（DeliveryStaffDataController:173-175）。
 * 副作用（{@code DeliveryStaffDataExportFacadeService.submitExport}:43-52）：
 * 缺省异步入队导出任务（DeliveryStaffDataExportFileJobDispatchPublisher）；
 * datacube.cron.delivery-staff-export.sync-inline=true 时改为同步内联 CSV 导出。
 * 成功仅表示已受理，文件经导出任务异步生成。
 */
@Schema(name = "DatacubeDeliveryStaffDataExportSuccessEnvelope")
public class DatacubeDeliveryStaffDataExportSuccessEnvelopeDoc {

	@Schema(description = "受理结果（Dingo 信封，仅 data 键）")
	public DatacubeDeliveryStaffDataExportDataDoc data;

	@Schema(name = "DatacubeDeliveryStaffDataExportData")
	public static class DatacubeDeliveryStaffDataExportDataDoc {

		@Schema(description = "固定 true（已受理导出）", example = "true")
		public Boolean status;
	}
}