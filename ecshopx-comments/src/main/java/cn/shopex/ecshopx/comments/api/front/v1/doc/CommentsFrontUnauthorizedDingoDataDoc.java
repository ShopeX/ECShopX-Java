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


package cn.shopex.ecshopx.comments.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；401 data：方法内 JWT 无效 → UnauthorizedException(无权访问该API,非法访问！)，unauthorized=true + passMessage 缺省 false → 固定英文 + 401001；disabled → **该账号已被禁用. + 401002（仍 401，与 FrontAuth 拦截器 403 不同来源）**；拦截器 401 同 401001 形态。
 */
@Schema(name = "CommentsFrontUnauthorizedDingoData")
public class CommentsFrontUnauthorizedDingoDataDoc {

	@Schema(description = "文案（Unable to authenticate user. 或 该账号已被禁用.）", example = "Unable to authenticate user.")
	public String message;

	@Schema(description = "业务码（401001 未认证 / 401002 禁用）", example = "401001")
	public Integer code;

	@Schema(description = "固定 401（真实 HTTP 401）", example = "401")
	public Integer status_code;
}
