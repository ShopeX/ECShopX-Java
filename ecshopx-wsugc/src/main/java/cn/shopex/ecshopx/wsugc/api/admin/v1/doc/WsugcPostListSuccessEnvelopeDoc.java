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
 * 仅 OpenAPI 文档；笔记列表成功信封（标准 ApiResult）。
 * 恒过滤 is_draft=0、disabled=0；source/status 整数（非数字忽略）；topics/badges（含 [] 变体，可解析 long 去重 → 关联表解析 post_id IN，无命中 → IN(-1) 空结果；**badges 提供时覆盖 topics 约束**）；mobile 优先 nickname；content 语言表命中走 post_id IN 否则 LIKE。
 * sort 白名单 21 字段；组合次序 p_order asc → 用户字段 → created desc（用户字段非 created 时）→ mobile asc；缺省 p_order asc + created desc + mobile asc。
 * @Activated(routeAlias="ugc.post.list")；类级 DINGO/DINGO_422；无类级 @ShopLog。
 */
@Schema(name = "WsugcPostListSuccessEnvelope")
public class WsugcPostListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "空 → []；命中 → {list,total_count}（见 WsugcPostListData）")
	public Object data;
}
