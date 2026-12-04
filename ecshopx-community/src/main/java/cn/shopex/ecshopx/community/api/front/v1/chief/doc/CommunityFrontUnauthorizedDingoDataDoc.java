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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；401 data：方法内 company_id 无效/claims 非 Map/user_id・sub 均 0 → UnauthorizedException(无权访问该API,非法访问！)，unauthorized=true + passMessage=false → 固定英文 + 401001；拦截器 401 同形态。
 */
@Schema(name = "CommunityFrontUnauthorizedDingoData")
public class CommunityFrontUnauthorizedDingoDataDoc {

	@Schema(description = "固定文案（原文不透传）", example = "Unable to authenticate user.")
	public String message;

	@Schema(description = "业务码，固定 401001", example = "401001")
	public Integer code;

	@Schema(description = "固定 401（真实 HTTP 401）", example = "401")
	public Integer status_code;
}
