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
 * 仅 OpenAPI 文档；图文详情成功信封（标准 ApiResult）。data=微信响应对象（透传）或 []（失败静默）或 {down_url}（URL 形态 id）。
 * materialId 取自 **URI /news/ 后剩余段**（URL 解码 + trim；缺失 → 422「缺少图文素材ID」）。
 * @Activated(routeAlias="wechat.material.news.get")；类级 @ShopLog。
 */
@Schema(name = "WechatNewsDetailSuccessEnvelope")
public class WechatNewsDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "详情（微信透传对象 / [] / {down_url}）",
			oneOf = {WechatNewsDetailDataDoc.class, java.util.List.class})
	public Object data;
}
