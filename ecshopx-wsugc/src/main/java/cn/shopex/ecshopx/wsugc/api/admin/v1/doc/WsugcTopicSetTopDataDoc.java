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
 * 仅 OpenAPI 文档；话题置顶成功 data（恒 2 键，LinkedHashMap 顺序 allUpdate → message）。
 * 副作用（**无事务**）：先清本租户全部 is_top=1 → is_top=0/p_order=0（**先于逐 id 校验，失败时清置顶与已处理行仍持久化**）；再逐 id 本租户 select LIMIT 1（无行 → 422 未查询到更新数据，**拒绝式守卫，与删除的静默跳过不同**），命中 → is_top=1、p_order=(n-k)*-1、updated=now。
 */
@Schema(name = "WsugcTopicSetTopData")
public class WsugcTopicSetTopDataDoc {

	@Schema(description = "置顶结果数组（每个输入 id 一项；见 WsugcTopicSetTopAllUpdateRow）")
	public java.util.List<WsugcTopicSetTopAllUpdateRowDoc> allUpdate;

	@Schema(description = "固定文案", example = "置顶成功")
	public String message;
}
