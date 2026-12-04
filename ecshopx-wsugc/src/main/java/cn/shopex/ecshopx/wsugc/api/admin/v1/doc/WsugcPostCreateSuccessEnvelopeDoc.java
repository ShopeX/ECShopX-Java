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
 * 仅 OpenAPI 文档；发布笔记成功信封（标准 ApiResult）。
 * 副作用：INSERT/UPDATE post + 重建 post_topic/post_badge 关联 + is_top=1 时置顶上限淘汰（保留 created 最新 2 篇）；无事务注解（代码原样）。
 * **无 @Activated、无类级 @ShopLog**；类级 DINGO/DINGO_422（unauthorized 未开）。
 */
@Schema(name = "WsugcPostCreateSuccessEnvelope")
public class WsugcPostCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "笔记行 42 键 + message（恒 43 键）")
	public WsugcPostCreateDataDoc data;
}
