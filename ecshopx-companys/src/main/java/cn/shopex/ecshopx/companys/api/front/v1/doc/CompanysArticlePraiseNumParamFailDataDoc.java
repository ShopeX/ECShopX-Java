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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；点赞数参数失败 data：**path=0 → ResourceException 嵌入 422**；path 空白/company 双源无效 → BadRequest 嵌入 400（同文案「参数错误」双形态）。
 */
@Schema(name = "CompanysArticlePraiseNumParamFailData")
public class CompanysArticlePraiseNumParamFailDataDoc {

	@Schema(description = "错误文案，固定", example = "参数错误")
	public String message;

	@Schema(description = "嵌入状态码（**422：path=0；400：path 空白/company 无效**）", example = "422")
	public Integer status_code;
}
