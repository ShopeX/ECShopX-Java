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
 * 仅 OpenAPI 文档；上传限购商品业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsLimitItemsUploadBizFailData")
public class PromotionsLimitItemsUploadBizFailDataDoc {

	@Schema(
			description =
					"错误文案（本地化/原始）：请上传 xlsx 文件（file 缺失/空/扩展名非 xlsx）/ 导入文件无法识别（含表头总行数＜2）/"
							+ " 一次最多导入 20000 行（含表头＞20001）/ ERROR 单元格 → POI FormulaError 字符串（如 #DIV/0!）/"
							+ " 其他解析异常 → 原始异常 message",
			example = "请上传 xlsx 文件")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}