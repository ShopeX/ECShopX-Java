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


package cn.shopex.ecshopx.datacube.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；401 data：FrontAuth 拦截器或方法内 verify/company_id≤0 → UnauthorizedException，unauthorized=true → 固定英文 + 401001。
 */
@Schema(name = "DatacubeFrontUnauthorizedDingoData")
public class DatacubeFrontUnauthorizedDingoDataDoc {

	@Schema(description = "固定文案", example = "Unable to authenticate user.")
	public String message;

	@Schema(description = "业务码，固定 401001", example = "401001")
	public Integer code;

	@Schema(description = "固定 401（真实 HTTP 401）", example = "401")
	public Integer status_code;
}
