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


package cn.shopex.ecshopx.supplier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；批量同步商品池业务/参数失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "SupplierBatchSyncToPoolBizFailData")
public class SupplierBatchSyncToPoolBizFailDataDoc {

	@Schema(description = "错误文案：请求体不能为空（body null）/ company_id 无效（JWT）/ 请选择需要同步的商品 / item_ids 格式错误 / 商品不存在或无权（ID 不存在或跨公司）/ 仅审核通过的商品可同步到商品池（audit_status≠approved）/ 规格数据解析失败 / 规格图片数据解析失败（同步过程；**每 ID 独立事务，失败前已同步的不回滚**）",
			example = "仅审核通过的商品可同步到商品池")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
