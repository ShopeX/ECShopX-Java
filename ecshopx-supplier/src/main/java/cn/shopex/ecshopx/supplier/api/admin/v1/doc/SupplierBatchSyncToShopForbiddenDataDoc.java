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
 * 仅 OpenAPI 文档；店铺同步 403 嵌入 data（ForbiddenException 经类级 DINGO → HTTP 200，status_code=403）。
 */
@Schema(name = "SupplierBatchSyncToShopForbiddenData")
public class SupplierBatchSyncToShopForbiddenDataDoc {

	@Schema(description = "错误文案：仅店铺可同步供应商商品（JWT operator_type≠distributor）/ 仅 Platform 版店铺可同步供应商商品（公司产品模型非 platform）",
			example = "仅店铺可同步供应商商品")
	public String message;

	@Schema(description = "嵌入状态码，固定 403（**HTTP 仍为 200**）", example = "403")
	public Integer status_code;
}
