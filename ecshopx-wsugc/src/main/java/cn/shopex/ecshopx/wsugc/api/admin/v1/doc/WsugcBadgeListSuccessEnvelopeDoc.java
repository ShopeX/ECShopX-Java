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
 * 仅 OpenAPI 文档；角标列表成功信封（标准 ApiResult）。
 * data 多态：空 → []；命中 → {list,total_count}。
 * 过滤：badge_name（语言表命中 → 仅 data_id IN，否则主表 LIKE 转义）、badge_memo LIKE、is_top 整数（非法→0）、mobile 优先于 nickname（各自解析 user_id IN）。
 * sort："field asc|desc"（白名单 p_order/created/updated/badge_id/user_id/is_top/status；非法 → 422「sort 参数格式无效」；非 p_order 追加 p_order asc）；缺省 p_order asc + created desc。
 * @Activated(routeAlias="ugc.badge.list")；类级 DINGO/DINGO_422；GET 不触发类级 @ShopLog。
 */
@Schema(name = "WsugcBadgeListSuccessEnvelope")
public class WsugcBadgeListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "空 → []；命中 → {list,total_count}（见 WsugcBadgeListData）")
	public Object data;
}
