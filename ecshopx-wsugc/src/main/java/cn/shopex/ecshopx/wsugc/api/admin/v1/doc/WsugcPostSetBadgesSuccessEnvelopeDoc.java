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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；批量角标成功信封（标准 ApiResult）。
 * 副作用：逐 post DELETE+INSERT post_badge + UPDATE post.badges（全部元素逗号串）/updated；无事务注解。
 * **无 @Activated、无类级 @ShopLog**；类级 DINGO/DINGO_422。
 */
@Schema(name = "WsugcPostSetBadgesSuccessEnvelope")
public class WsugcPostSetBadgesSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 3 键，原值回显）")
	public WsugcPostSetBadgesDataDoc data;
}
