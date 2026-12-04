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


package cn.shopex.ecshopx.adapay.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；company_id 无效 data（H5_COMPANY_ID 属性缺失/非数字串/≤0 → UnauthorizedException，类级 unauthorized=true → 真实 401 Dingo 固定英文 + code 401001）。
 */
@Schema(name = "AdapayPromoterCompanyFailData")
public class AdapayPromoterCompanyFailDataDoc {

	@Schema(description = "固定文案（原文「无权访问该API,非法访问！」不透传）", example = "Unable to authenticate user.")
	public String message;

	@Schema(description = "业务码，固定 401001", example = "401001")
	public Integer code;

	@Schema(description = "固定 401（真实 HTTP 401）", example = "401")
	public Integer status_code;
}
