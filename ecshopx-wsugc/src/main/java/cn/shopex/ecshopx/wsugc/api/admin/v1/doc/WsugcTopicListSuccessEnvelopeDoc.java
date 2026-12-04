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
 * 仅 OpenAPI 文档；话题列表成功信封（标准 ApiResult）。
 * 仅过滤 company_id（**无 enabled=1，与标签列表不同**）；topic_name 先查语言表 contains（命中 → topic_id IN），否则**前缀 LIKE（escapeLike(name)+"%"）**；
 * is_top 非空才生效（整数解析失败按 0）；mobile 优先 nickname；status/source 整数（非数字忽略）。
 * sort 白名单 12 字段（p_order/created/updated/topic_id/user_id/status/source/is_top/enabled/operator_id/company_id/topic_name；非法 → 422；非 p_order 追加 p_order asc）；缺省 p_order asc + created desc。
 * @Activated(routeAlias="ugc.topic.list")；类级 DINGO/DINGO_422；GET 不触发类级 @ShopLog。
 */
@Schema(name = "WsugcTopicListSuccessEnvelope")
public class WsugcTopicListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "空 → []；命中 → {list,total_count}（见 WsugcTopicListData）")
	public Object data;
}
