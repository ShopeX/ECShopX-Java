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
 * 仅 OpenAPI 文档；话题置顶请求体（@FlexibleBody(required=false) Map；JSON CT：query 非空白先入、body 覆盖；非 JSON CT：form/query 参数折叠（topic_id[]/topic_id[0] → 数组，重复键合并））。
 * topic_id：必填（缺失/null/空白串/空集合 → 422「topic_id参数不能为空」）；标量或数组；**无去重**（重复 id 重复处理）。
 * 元素：正整数（Number longValue 截断小数）；≤0/非字符串非数字 → 422「topic_id 参数格式错误」；字符串非数字 → 422「未查询到更新数据」。
 * **非法 JSON body 不产生真实 400**（required=false → null，落到 topic_id 缺失 422）。
 */
@Schema(name = "WsugcTopicSetTopBody")
public class WsugcTopicSetTopBodyDoc {

	@Schema(description = "话题 id（标量或数组；正整数；按输入顺序置顶，首个 p_order=-n … 末个 -1；无去重）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1,2]")
	public Object topic_id;
}
