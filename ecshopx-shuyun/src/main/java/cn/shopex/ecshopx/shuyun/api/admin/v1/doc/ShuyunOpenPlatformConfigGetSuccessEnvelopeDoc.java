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


package cn.shopex.ecshopx.shuyun.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；数云开放网关配置获取成功信封（标准 ApiResult）。只读，无写副作用。
 * 类级 @DingoResponse(notFound=true) 仅影响静态资源 404 形态（本映射触达不到）。
 * @Activated(routeAlias="shuyun.open_platform.config.get")；类级 @ShopLog。
 */
@Schema(name = "ShuyunOpenPlatformConfigGetSuccessEnvelope")
public class ShuyunOpenPlatformConfigGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "配置视图（恒 7 键）")
	public ShuyunOpenPlatformConfigGetDataDoc data;
}
