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
 * 仅 OpenAPI 文档；商品统计导出成功信封（**export 真分支**，Dingo 信封仅 data 键，无 code/msg）。
 * 对应 {@code ResponseEntity.ok(Map.of("data", {status:true}))}（GoodsDataController:101-103）。
 * export 真值判定（GoodsDataExportRequestParams.isExportTrue）：null/空白/"0" → false；
 * 整数 ≠0 → true；非数值 → true。副作用：GoodsDataExportFacadeService.submitExport 受理导出（异步生成文件）。
 */
@Schema(name = "DatacubeGoodsDataExportSuccessEnvelope")
public class DatacubeGoodsDataExportSuccessEnvelopeDoc {

	@Schema(description = "受理结果（Dingo 信封，仅 data 键）")
	public DatacubeGoodsDataExportDataDoc data;

	@Schema(name = "DatacubeGoodsDataExportData")
	public static class DatacubeGoodsDataExportDataDoc {

		@Schema(description = "固定 true（已受理导出）", example = "true")
		public Boolean status;
	}
}