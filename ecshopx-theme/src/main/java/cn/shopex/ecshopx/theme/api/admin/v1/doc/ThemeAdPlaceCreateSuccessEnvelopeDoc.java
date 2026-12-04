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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；广告位创建成功信封（标准 ApiResult）。data=新增行恒 21 键。
 * 副作用（@Transactional）：INSERT pages_ad_place（audit_status=submitting、use_bound 按店铺关联）
 * + 逐条 INSERT rel_member_tags（rel_tags）+ rel_distributors（剔除 null/0 后的店铺ID）。
 * **服务内 catch(Exception) 统一包装 ResourceException(e.getMessage()) → HTTP 200 嵌入 422（DB 异常文案透传）**。
 * POST 触发 @ShopLog。@Activated(routeAlias="pages.adplace.popup.create")；**同方法服务 /adplace/popup 与 /adplace/carousel**。
 */
@Schema(name = "ThemeAdPlaceCreateSuccessEnvelope")
public class ThemeAdPlaceCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新增行（恒 21 键）")
	public ThemeAdPlaceRowDoc data;
}
