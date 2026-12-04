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
 * 仅 OpenAPI 文档；话题置顶 allUpdate 元素（每个输入 id 一项，按输入顺序）。
 */
@Schema(name = "WsugcTopicSetTopAllUpdateRow")
public class WsugcTopicSetTopAllUpdateRowDoc {

	@Schema(description = "恒 1（置顶）", example = "1")
	public Integer is_top;

	@Schema(description = "落库排序（(n-k)*-1：首个 -n … 末个 -1）", example = "-2")
	public Integer p_order;
}
