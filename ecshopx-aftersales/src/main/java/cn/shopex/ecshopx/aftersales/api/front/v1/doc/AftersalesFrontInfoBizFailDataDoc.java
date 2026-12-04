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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；详情业务失败 data（message + status_code 422；HTTP 仍 200）。
 * 文案：售后单号必填 / 企业id必填 / 会员id必填（矩阵全角逗号拼接或 parseLongStrictResource）/ 没有售后信息（无行/多行/他会员）。
 */
@Schema(name = "AftersalesFrontInfoBizFailData")
public class AftersalesFrontInfoBizFailDataDoc {

	@Schema(description = "错误文案（四种固定/拼接）", example = "没有售后信息")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
