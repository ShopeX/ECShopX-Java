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
 * 仅 OpenAPI 文档；批量角标成功 data（恒 3 键：post_id/badges **请求原值回显（未规范化）** + message=批量设置角标成功）。
 */
@Schema(name = "WsugcPostSetBadgesData")
public class WsugcPostSetBadgesDataDoc {

	@Schema(description = "请求 post_id 原值回显", example = "[10,11]")
	public Object post_id;

	@Schema(description = "请求 badges 原值回显", example = "[1,2]")
	public Object badges;

	@Schema(description = "结果文案，固定 批量设置角标成功", example = "批量设置角标成功")
	public String message;
}
