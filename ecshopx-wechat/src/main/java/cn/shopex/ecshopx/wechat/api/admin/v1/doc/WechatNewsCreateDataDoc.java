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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建图文成功 data（恒 1 键 media_id，微信返回 trim；缺失/空白 → 422「微信接口调用失败」）。
 */
@Schema(name = "WechatNewsCreateData")
public class WechatNewsCreateDataDoc {

	@Schema(description = "图文素材 media_id", example = "NEWS_MEDIA_ID_DEMO")
	public String media_id;
}
