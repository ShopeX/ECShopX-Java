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
 * 仅 OpenAPI 文档；关注回复查询 data（恒 2 键，键序两种，与默认回复同构）。
 * 命中有效配置（Redis subscribeReply:{sha1(appid+message_subscribe_autoreply_info)}，reply_content PHP 真值，null 视为 []）→ {reply_type,reply_content}：
 * text/image 字符串；voice/news {content,media_id}（调微信素材；appid 空白 → 422 未绑定文案）；其他 → []。
 * 未配置/无效 → {reply_content:"",reply_type:"news"}（content 在前）。appid 本端点不 trim（代码原样）。
 */
@Schema(name = "WechatSubscribeReplyData")
public class WechatSubscribeReplyDataDoc {

	@Schema(description = "回复类型（text/image/voice/news；未配置恒 news）", example = "text")
	public String reply_type;

	@Schema(description = "回复内容（text/image 字符串；voice/news {content,media_id}；其他 []；未配置空串）", example = "欢迎关注！")
	public Object reply_content;
}
