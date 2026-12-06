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

package cn.shopex.ecshopx.kujiale.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 方案点赞真实 HTTP 401 **plain** 信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：{@code KuController.updateDesignLikeCount}——专属 claims 属性缺失/claims.user_id 非正 Int
 * → UnauthorizedException「无权访问该API,非法访问！」；类级 @DingoResponse 仅 resource=DINGO（unauthorized 缺省 false）
 * → GlobalExceptionHandler 默认分支 → 真实 401 {code:401,msg:无权访问该API,非法访问！}。
 * 区别专属过滤器直写的 Dingo 401001 形态（见 401 响应另一 schema）。kujiale 无 im 依赖，本包重建（同型 ImFrontEchatUnauthorizedPlainEnvelope）。
 */
@Schema(name = "KujialeFrontLikeUnauthorizedPlain", description = "真实 HTTP 401 标准 ApiResult（无 data；unauthorized 缺省 false）")
public class KujialeFrontLikeUnauthorizedPlainDoc {

	@Schema(description = "与真实 HTTP 状态一致：401", example = "401")
	public Integer code;

	@Schema(description = "错误文案（固定）", example = "无权访问该API,非法访问！")
	public String msg;
}
