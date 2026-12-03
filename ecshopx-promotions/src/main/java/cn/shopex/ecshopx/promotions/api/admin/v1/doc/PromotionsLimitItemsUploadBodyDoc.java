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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；上传限购商品 multipart 请求（POST /limit_items/upload，无 @RequestPart——
 * 控制器经 MultipartHttpServletRequest.getFile("file") 手工取 part）。
 * 证据 LimitPromotionsController.extractOptionalMultipartFile + LimitSaleItemUploadService.uploadLimitItems。
 * file 缺失/空文件/扩展名非 xlsx（大小写敏感）→ 422「请上传 xlsx 文件」。
 */
@Schema(name = "PromotionsLimitItemsUploadBody", description = "multipart/form-data：file 文件 part")
public class PromotionsLimitItemsUploadBodyDoc {

	@Schema(description = "xlsx 文件（**必填**；part 名固定 file；扩展名须小写 xlsx；首行为表头（跳过），数据行 1-20000；"
			+ "列约定 [店铺码,商品货号,限购数量]（本端点仅解析回显，不校验列内容）",
			type = "string", format = "binary", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object file;
}