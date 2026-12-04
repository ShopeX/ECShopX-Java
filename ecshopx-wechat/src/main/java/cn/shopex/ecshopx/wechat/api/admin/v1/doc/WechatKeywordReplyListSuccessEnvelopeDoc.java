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
 * 仅 OpenAPI 文档；关键字回复列表成功信封（标准 ApiResult）。读 Redis；voice/news 内容时调微信永久素材接口（第三方只读）。
 * @Activated(routeAlias="wechat.keyword.messagereply.get")；类级 @ShopLog；produces=application/json。
 */
@Schema(name = "WechatKeywordReplyListSuccessEnvelope")
public class WechatKeywordReplyListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表（恒 1 键）")
	public WechatKeywordReplyListDataDoc data;
}
