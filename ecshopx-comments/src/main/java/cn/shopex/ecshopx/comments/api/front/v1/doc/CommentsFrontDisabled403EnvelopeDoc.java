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
 * 仅 OpenAPI 文档；FrontAuth 拦截器真实 HTTP 403（claims.disabled）：{data:{message:该账号已被禁用.,code:403001,status_code:403}}。
 * 注：方法内 disabled 检查实际不可达（拦截器先拒），401 401002 形态仅理论保留。
 */
@Schema(name = "CommentsFrontDisabled403Envelope")
public class CommentsFrontDisabled403EnvelopeDoc {

	@Schema(description = "错误详情")
	public CommentsFrontDisabled403DataDoc data;
}
